"""Flipp flyer sync: pack parsing, conservative matching, SKU updates."""

import httpx
from sqlalchemy import select

from app.models import GroceryStore, Ingredient, StoreSKU
from app.services.flipp_sync import parse_pack_size, sync_flyer_prices


def test_parse_pack_size_units():
    assert parse_pack_size("Chicken Thighs 1.2 kg", "g") == 1200.0
    assert parse_pack_size("Basmati Rice 4.54 kg", "g") == 4540.0
    assert parse_pack_size("Olive Oil 750 ml", "ml") == 750.0
    assert parse_pack_size("Milk 2 L", "ml") == 2000.0
    assert parse_pack_size("Ground Beef 1 lb", "g") == 453.592
    assert parse_pack_size("Tortillas 10 pack", "each") == 10.0
    assert parse_pack_size("Large Eggs 12 eggs", "each") == 12.0
    assert parse_pack_size("Eggs dozen", "each") == 12.0
    assert parse_pack_size("Yogurt 4 x 100 g", "g") == 400.0
    assert parse_pack_size("Chicken Thighs family pack", "g") is None
    assert parse_pack_size("Olive Oil 750 ml", "g") is None


def _mock_client(payloads):
    def handler(request):
        query = request.url.params.get("q", "")
        return httpx.Response(200, json=payloads.get(query, {"items": [], "ecom_items": []}))

    return httpx.Client(transport=httpx.MockTransport(handler))


def test_sync_updates_only_conservative_matches(db_session):
    payloads = {
        "chicken thighs": {
            "items": [
                {
                    "merchant": "FreshCo",
                    "name": "Boneless Skinless Chicken Thighs 1 kg",
                    "current_price": 8.99,
                    "original_price": 12.99,
                    "valid_to": "2026-12-17T23:59:59Z",
                },
                {
                    "merchant": "Walmart",
                    "name": "Chicken Thighs 1 kg",
                    "current_price": 10.97,
                    "original_price": None,
                    "valid_to": None,
                },
                {
                    "merchant": "FreshCo",
                    "name": "Smoked Chicken Thighs Deli Sliced 300 g",
                    "current_price": 2.99,
                    "original_price": None,
                    "valid_to": None,
                },
                {
                    "merchant": "Some Other Store",
                    "name": "Chicken Thighs 1 kg",
                    "current_price": 1.99,
                    "original_price": None,
                    "valid_to": None,
                },
            ],
            "ecom_items": [],
        }
    }
    report = sync_flyer_prices(db_session, "L7A 0N5", client=_mock_client(payloads))
    assert report.errors == []
    freshco = db_session.execute(
        select(GroceryStore).where(GroceryStore.chain_code == "freshco")
    ).scalar_one()
    thighs = db_session.execute(
        select(Ingredient).where(Ingredient.name == "Boneless Chicken Thighs")
    ).scalar_one()
    sku = db_session.execute(
        select(StoreSKU).where(
            StoreSKU.store_id == freshco.id, StoreSKU.ingredient_id == thighs.id
        )
    ).scalar_one()
    assert float(sku.flyer_price) == 8.99
    assert float(sku.regular_price) == 12.99
    assert sku.pack_size == 1000.0
    assert sku.flyer_valid_until.isoformat() == "2026-12-17"
    assert report.skus_updated >= 1
