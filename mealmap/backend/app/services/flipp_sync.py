"""Live flyer-price sync from Flipp's public web endpoints.

Flipp has no official public API; this uses the same unauthenticated JSON
endpoint flipp.com's web client uses (backflipp.wishabi.com). It is
undocumented and may change without notice, so every failure is soft: the
sync reports what it could not fetch and leaves existing prices untouched.

Matching is deliberately conservative. A flyer item only updates a StoreSKU
when the merchant matches one of our chains, the product name contains the
ingredient's required keywords, none of the excluded (processed/prepared)
keywords appear, and a pack size can be parsed into the ingredient's
canonical base unit (g / ml / each). Among candidates the cheapest unit
price wins. Flyer prices are sale prices: they land in flyer_price with an
expiry, never overwriting regular_price unless Flipp reports an original
price.
"""

from __future__ import annotations

import re
from concurrent.futures import ThreadPoolExecutor
from dataclasses import dataclass, field
from datetime import date, datetime

import httpx
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import GroceryStore, Ingredient, StoreSKU

SEARCH_URL = "https://backflipp.wishabi.com/flipp/items/search"
USER_AGENT = "MealMap/0.2 (personal meal-planning app; flyer price sync)"

# chain_code -> substrings that identify the merchant in Flipp results
MERCHANT_MATCH = {
    "freshco": ("freshco",),
    "nofrills": ("no frills", "nofrills"),
    "walmart": ("walmart",),
    "metro": ("metro",),
}

# ingredient name -> (search query, required keywords, excluded keywords)
SEARCH_TERMS: dict[str, tuple[str, tuple[str, ...], tuple[str, ...]]] = {
    "Yellow Onion": ("yellow onions", ("onion",), ("powder", "rings", "soup", "dip", "flakes")),
    "Garlic Cloves": ("garlic", ("garlic",), ("powder", "bread", "sauce", "butter", "salt", "spread")),
    "Baby Spinach": ("baby spinach", ("spinach",), ("dip", "pizza", "pasta", "frozen", "baby", "purée", "puree", "cereal", "oatmeal")),
    "Roma Tomatoes": ("roma tomatoes", ("tomato",), ("sauce", "paste", "canned", "soup", "diced", "crushed")),
    "Avocado": ("avocado", ("avocado",), ("oil", "dip", "guacamole", "spread")),
    "Broccoli Crowns": ("broccoli", ("broccoli",), ("soup", "salad", "frozen", "cheese")),
    "Large Eggs": ("large eggs", ("egg",), ("chocolate", "candy", "white", "liquid", "nog")),
    "Heavy Cream 35%": ("whipping cream 35%", ("cream",), ("ice", "sour", "cheese", "whipped topping")),
    "Salted Butter": ("salted butter", ("butter",), ("peanut", "almond", "cookies", "popcorn", "margarine", "plant", "dairy free", "becel")),
    "Shredded Mozzarella": ("shredded mozzarella", ("mozzarella",), ("sticks", "pizza", "pasta")),
    "Greek Yogurt": ("greek yogurt", ("yogurt",), ("drink", "bar", "covered", "frozen")),
    "Boneless Chicken Thighs": ("chicken thighs", ("chicken", "thigh"), ("smoked", "deli", "breaded", "nuggets", "wings", "soup", "sliced")),
    "Atlantic Salmon Fillet": ("atlantic salmon fillet", ("salmon",), ("smoked", "canned", "burger", "spread", "jerky")),
    "Extra Lean Ground Beef": ("extra lean ground beef", ("ground beef",), ("burger", "patties", "meatballs", "jerky")),
    "Smoked Tofu": ("tofu", ("tofu",), ("soup", "noodle")),
    "Basmati Rice": ("basmati rice", ("basmati",), ("meal", "bowl", "microwave", "seasoned")),
    "Spaghetti Pasta": ("spaghetti", ("spaghetti",), ("sauce", "meal", "canned", "squash")),
    "Rolled Oats": ("rolled oats", ("oats",), ("bar", "cookies", "cereal", "milk", "granola")),
    "Chickpeas": ("chickpeas", ("chickpea",), ("hummus", "snack", "flour", "pasta")),
    "Whole Wheat Tortillas": ("whole wheat tortillas", ("tortilla",), ("chips", "meal kit")),
    "Extra Virgin Olive Oil": ("extra virgin olive oil", ("olive oil",), ("spray", "soap", "tuna")),
    "Soy Sauce": ("soy sauce", ("soy sauce",), ("marinade", "noodle")),
    "Pure Maple Syrup": ("maple syrup", ("maple syrup",), ("flavoured", "flavored", "cookies", "candy", "bacon", "beans", "style")),
    "Garam Masala": ("garam masala", ("garam masala",), ()),
    "Crushed Tomatoes": ("crushed tomatoes", ("crushed", "tomato"), ("sauce", "soup")),
}

_PACK_RE = re.compile(
    r"(\d+(?:\.\d+)?)\s*(kg|g|ml|l|lb|oz|pack|count|ct|each)\b", re.IGNORECASE
)
_MULTIPACK_RE = re.compile(r"(\d+)\s*(?:x|×)\s*(\d+(?:\.\d+)?)\s*(kg|g|ml|l|lb|oz)\b", re.IGNORECASE)

# conversion to canonical base units
_TO_GRAMS = {"g": 1.0, "kg": 1000.0, "lb": 453.592, "oz": 28.3495}
_TO_ML = {"ml": 1.0, "l": 1000.0}


def parse_pack_size(name: str, base_unit: str) -> float | None:
    """Parse a pack size from a product name into the canonical base unit."""
    text = name.lower()
    multi = _MULTIPACK_RE.search(text)
    if multi:
        count, qty, unit = int(multi.group(1)), float(multi.group(2)), multi.group(3).lower()
        total = count * qty
        if base_unit == "g" and unit in _TO_GRAMS:
            return total * _TO_GRAMS[unit]
        if base_unit == "ml" and unit in _TO_ML:
            return total * _TO_ML[unit]
        return None
    for match in _PACK_RE.finditer(text):
        qty, unit = float(match.group(1)), match.group(2).lower()
        if base_unit == "g" and unit in _TO_GRAMS:
            return qty * _TO_GRAMS[unit]
        if base_unit == "ml" and unit in _TO_ML:
            return qty * _TO_ML[unit]
        if base_unit == "each" and unit in ("pack", "count", "ct", "each"):
            return qty
    # "12 eggs" / "dozen" style counts for each-based ingredients
    if base_unit == "each":
        if "dozen" in text:
            return 12.0
        count = re.search(r"\b(\d+)\s*(?:eggs?|onions?|tomatoes|avocados?|tortillas?|cloves?|bulbs?)\b", text)
        if count:
            return float(count.group(1))
    return None


def _merchant_chain(merchant: str) -> str | None:
    lowered = merchant.lower()
    for chain, needles in MERCHANT_MATCH.items():
        if any(n in lowered for n in needles):
            return chain
    return None


def _parse_valid_to(raw: object) -> date | None:
    if not raw or not isinstance(raw, str):
        return None
    try:
        return datetime.fromisoformat(raw.replace("Z", "+00:00")).date()
    except ValueError:
        return None


@dataclass
class SyncReport:
    postal_code: str
    ingredients_searched: int = 0
    skus_updated: int = 0
    updates: list[dict] = field(default_factory=list)
    errors: list[str] = field(default_factory=list)


def fetch_flipp_items(query: str, postal_code: str, client: httpx.Client) -> list[dict]:
    response = client.get(
        SEARCH_URL,
        params={"q": query, "postal_code": postal_code.replace(" ", ""), "locale": "en-ca"},
        headers={"User-Agent": USER_AGENT, "Accept": "application/json"},
        timeout=20.0,
    )
    response.raise_for_status()
    data = response.json()
    items = []
    for raw in data.get("items") or []:
        if isinstance(raw, dict):
            items.append({**raw, "_source": "flyer"})
    for raw in data.get("ecom_items") or []:
        if isinstance(raw, dict):
            items.append({**raw, "_source": "ecom"})
    return items


def sync_flyer_prices(
    db: Session,
    postal_code: str,
    client: httpx.Client | None = None,
) -> SyncReport:
    """Refresh flyer_price on StoreSKUs from current Flipp flyer deals."""
    report = SyncReport(postal_code=postal_code)
    stores = {s.chain_code: s for s in db.execute(select(GroceryStore)).scalars()}
    ingredients = {i.name: i for i in db.execute(select(Ingredient)).scalars()}
    own_client = client is None
    client = client or httpx.Client()
    # Fetch all searches concurrently; flyer sync must fit a serverless budget.
    def _fetch(entry):
        name, (query, _req, _exc) = entry
        try:
            return name, fetch_flipp_items(query, postal_code, client), None
        except Exception as exc:  # undocumented endpoint: fail soft
            return name, [], exc.__class__.__name__

    try:
        with ThreadPoolExecutor(max_workers=8) as pool:
            fetched = dict()
            for name, items, error in pool.map(_fetch, SEARCH_TERMS.items()):
                fetched[name] = items
                if error:
                    report.errors.append(f"{name}: {error}")
        for name, (query, required, excluded) in SEARCH_TERMS.items():
            ingredient = ingredients.get(name)
            if ingredient is None:
                continue
            report.ingredients_searched += 1
            items = fetched.get(name, [])
            # best[chain] = (unit_price, price, pack_size, product_name, valid_to, original)
            best: dict[str, tuple] = {}
            for item in items:
                merchant = str(item.get("merchant") or "")
                chain = _merchant_chain(merchant)
                if chain is None or chain not in stores:
                    continue
                product = str(item.get("name") or "").strip()
                lowered = product.lower()
                if not all(k in lowered for k in required):
                    continue
                if any(k in lowered for k in excluded):
                    continue
                price = item.get("current_price")
                if not isinstance(price, (int, float)) or price <= 0:
                    continue
                pack = parse_pack_size(product, ingredient.base_unit)
                if not pack or pack <= 0:
                    continue
                unit_price = float(price) / pack
                candidate = (
                    unit_price,
                    item.get("_source", "flyer"),
                    float(price),
                    pack,
                    product[:250],
                    _parse_valid_to(item.get("valid_to")),
                    item.get("original_price"),
                )
                if chain not in best or unit_price < best[chain][0]:
                    best[chain] = candidate
            for chain, (_, source, price, pack, product, valid_to, original) in best.items():
                sku = db.execute(
                    select(StoreSKU).where(
                        StoreSKU.store_id == stores[chain].id,
                        StoreSKU.ingredient_id == ingredient.id,
                    )
                ).scalar_one_or_none()
                if sku is None:
                    continue
                sku.pack_size = pack
                sku.product_name = product
                if source == "ecom":
                    # Regular online shelf price, not a flyer deal.
                    sku.regular_price = round(price, 2)
                    sku.flyer_price = None
                    sku.flyer_valid_until = None
                else:
                    sku.flyer_price = round(price, 2)
                    sku.flyer_valid_until = valid_to
                    if isinstance(original, (int, float)) and original > price:
                        sku.regular_price = round(float(original), 2)
                report.skus_updated += 1
                report.updates.append(
                    {
                        "ingredient": name,
                        "chain": chain,
                        "product_name": product,
                        "pack_size": pack,
                        "base_unit": ingredient.base_unit,
                        "price_cad": round(price, 2),
                        "source": source,
                        "valid_until": valid_to.isoformat() if valid_to else None,
                    }
                )
        db.commit()
    finally:
        if own_client:
            client.close()
    return report
