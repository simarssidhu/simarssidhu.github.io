"""Realistic Canadian GTA seed data for MealMap."""

from datetime import date, timedelta
from uuid import UUID

from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import Base, SessionLocal, engine
from app.models import (
    GroceryStore,
    Ingredient,
    Recipe,
    RecipeIngredient,
    StoreSKU,
    UserCookbook,
    UserFridgeItem,
)

DEMO_USER_ID = UUID("00000000-0000-0000-0000-000000000001")

# 25 canonical ingredients across Produce, Dairy & Eggs, Meat & Fish, Pantry & Grains, and Condiments
INGREDIENTS_SEED = [
    # Produce (6)
    ("Yellow Onion", "Produce", "each", 1.0),
    ("Garlic Cloves", "Produce", "each", 1.0),
    ("Baby Spinach", "Produce", "g", 50.0),
    ("Roma Tomatoes", "Produce", "each", 1.0),
    ("Avocado", "Produce", "each", 1.0),
    ("Broccoli Crowns", "Produce", "g", 100.0),
    # Dairy & Eggs (5)
    ("Large Eggs", "Dairy & Eggs", "each", 1.0),
    ("Heavy Cream 35%", "Dairy & Eggs", "ml", 50.0),
    ("Salted Butter", "Dairy & Eggs", "g", 15.0),
    ("Shredded Mozzarella", "Dairy & Eggs", "g", 50.0),
    ("Greek Yogurt", "Dairy & Eggs", "g", 50.0),
    # Meat & Fish (4)
    ("Boneless Chicken Thighs", "Meat & Fish", "g", 100.0),
    ("Atlantic Salmon Fillet", "Meat & Fish", "g", 100.0),
    ("Extra Lean Ground Beef", "Meat & Fish", "g", 100.0),
    ("Smoked Tofu", "Meat & Fish", "g", 100.0),
    # Pantry & Grains (5)
    ("Basmati Rice", "Pantry & Grains", "g", 50.0),
    ("Spaghetti Pasta", "Pantry & Grains", "g", 50.0),
    ("Rolled Oats", "Pantry & Grains", "g", 40.0),
    ("Chickpeas", "Pantry & Grains", "g", 100.0),
    ("Whole Wheat Tortillas", "Pantry & Grains", "each", 1.0),
    # Condiments (5)
    ("Extra Virgin Olive Oil", "Condiments", "ml", 15.0),
    ("Soy Sauce", "Condiments", "ml", 15.0),
    ("Pure Maple Syrup", "Condiments", "ml", 15.0),
    ("Garam Masala", "Condiments", "g", 5.0),
    ("Crushed Tomatoes", "Condiments", "ml", 100.0),
]

# 4 GTA grocery stores along a Brampton-to-Markham commute corridor
STORES_SEED = [
    {
        "chain_code": "freshco",
        "name": "FreshCo Brampton",
        "address": "10671 Chinguacousy Rd, Brampton, ON",
        "postal_code": "L7A 0N5",
        "lat": 43.6947,
        "lng": -79.8266,
        "detour_mins": 3,
    },
    {
        "chain_code": "nofrills",
        "name": "No Frills Vaughan",
        "address": "9200 Bathurst St, Thornhill, ON",
        "postal_code": "L4J 8W1",
        "lat": 43.8415,
        "lng": -79.4573,
        "detour_mins": 4,
    },
    {
        "chain_code": "walmart",
        "name": "Walmart Supercentre Richmond Hill",
        "address": "255 Silver Linden Dr, Richmond Hill, ON",
        "postal_code": "L4B 4V5",
        "lat": 43.8453,
        "lng": -79.4198,
        "detour_mins": 6,
    },
    {
        "chain_code": "metro",
        "name": "Metro Markham",
        "address": "4261 Hwy 7, Unionville, ON",
        "postal_code": "L3R 9W6",
        "lat": 43.8576,
        "lng": -79.3189,
        "detour_mins": 5,
    },
]

# Per-ingredient SKU pack size & regular/flyer pricing per chain_code
# Designed so FreshCo & No Frills are generally cheaper, with strategic flyer deals across stores
# so 2-store split math can be meaningfully exercised.
SKU_CATALOG = {
    "Yellow Onion": {
        "pack_size": 3.0,
        "product_name": "Ontario Yellow Onions (3 lb / ~6 each)",
        "prices": {
            "freshco": (2.99, 1.99),
            "nofrills": (2.99, None),
            "walmart": (3.27, None),
            "metro": (3.99, None),
        },
    },
    "Garlic Cloves": {
        "pack_size": 10.0,
        "product_name": "Garlic Bulb Pack (~10 cloves)",
        "prices": {
            "freshco": (1.49, None),
            "nofrills": (1.29, 0.99),
            "walmart": (1.47, None),
            "metro": (1.99, None),
        },
    },
    "Baby Spinach": {
        "pack_size": 142.0,
        "product_name": "Fresh Baby Spinach Clamshell 142g",
        "prices": {
            "freshco": (3.49, None),
            "nofrills": (3.29, 2.49),
            "walmart": (3.47, None),
            "metro": (4.49, None),
        },
    },
    "Roma Tomatoes": {
        "pack_size": 4.0,
        "product_name": "Roma Tomatoes (4 pack)",
        "prices": {
            "freshco": (2.49, 1.79),
            "nofrills": (2.49, None),
            "walmart": (2.67, None),
            "metro": (3.29, None),
        },
    },
    "Avocado": {
        "pack_size": 5.0,
        "product_name": "Hass Avocados Bag (5 each)",
        "prices": {
            "freshco": (4.99, None),
            "nofrills": (4.99, 3.49),
            "walmart": (4.97, None),
            "metro": (5.99, None),
        },
    },
    "Broccoli Crowns": {
        "pack_size": 450.0,
        "product_name": "Broccoli Crowns (~450g)",
        "prices": {
            "freshco": (2.99, 1.88),
            "nofrills": (2.99, None),
            "walmart": (2.97, None),
            "metro": (3.79, None),
        },
    },
    "Large Eggs": {
        "pack_size": 12.0,
        "product_name": "Ontario Grade A Large Eggs (12s)",
        "prices": {
            "freshco": (3.99, None),
            "nofrills": (3.89, 3.29),
            "walmart": (3.97, None),
            "metro": (4.69, None),
        },
    },
    "Heavy Cream 35%": {
        "pack_size": 237.0,
        "product_name": "Lactantia Whipping Cream 35% 237ml",
        "prices": {
            "freshco": (3.49, 2.49),
            "nofrills": (3.49, None),
            "walmart": (3.27, None),
            "metro": (3.99, None),
        },
    },
    "Salted Butter": {
        "pack_size": 454.0,
        "product_name": "Salted Creamery Butter 454g",
        "prices": {
            "freshco": (5.99, None),
            "nofrills": (5.99, 4.77),
            "walmart": (5.77, None),
            "metro": (6.99, None),
        },
    },
    "Shredded Mozzarella": {
        "pack_size": 320.0,
        "product_name": "Saputo Mozzarella Shredded 320g",
        "prices": {
            "freshco": (5.99, 4.49),
            "nofrills": (5.99, None),
            "walmart": (5.97, None),
            "metro": (6.99, None),
        },
    },
    "Greek Yogurt": {
        "pack_size": 650.0,
        "product_name": "Oikos Plain Greek Yogurt 650g",
        "prices": {
            "freshco": (5.49, None),
            "nofrills": (5.29, None),
            "walmart": (5.27, 3.97),
            "metro": (6.29, None),
        },
    },
    "Boneless Chicken Thighs": {
        "pack_size": 600.0,
        "product_name": "Boneless Skinless Chicken Thighs 600g",
        "prices": {
            "freshco": (8.99, 5.99),
            "nofrills": (9.49, None),
            "walmart": (9.27, None),
            "metro": (11.99, None),
        },
    },
    "Atlantic Salmon Fillet": {
        "pack_size": 400.0,
        "product_name": "Fresh Atlantic Salmon Fillet 400g",
        "prices": {
            "freshco": (11.99, None),
            "nofrills": (11.99, None),
            "walmart": (11.47, None),
            "metro": (13.99, 8.99),
        },
    },
    "Extra Lean Ground Beef": {
        "pack_size": 500.0,
        "product_name": "Canadian Extra Lean Ground Beef 500g",
        "prices": {
            "freshco": (7.99, None),
            "nofrills": (7.49, 5.49),
            "walmart": (7.77, None),
            "metro": (9.49, None),
        },
    },
    "Smoked Tofu": {
        "pack_size": 350.0,
        "product_name": "Sunrise Smoked Tofu 350g",
        "prices": {
            "freshco": (3.99, 2.99),
            "nofrills": (3.99, None),
            "walmart": (3.97, None),
            "metro": (4.79, None),
        },
    },
    "Basmati Rice": {
        "pack_size": 900.0,
        "product_name": "Tilda Pure Basmati Rice 900g",
        "prices": {
            "freshco": (4.49, 2.99),
            "nofrills": (4.49, None),
            "walmart": (4.47, None),
            "metro": (5.49, None),
        },
    },
    "Spaghetti Pasta": {
        "pack_size": 900.0,
        "product_name": "Barilla Spaghetti 900g",
        "prices": {
            "freshco": (2.99, None),
            "nofrills": (2.79, 1.49),
            "walmart": (2.77, None),
            "metro": (3.49, None),
        },
    },
    "Rolled Oats": {
        "pack_size": 1000.0,
        "product_name": "Quaker Large Flake Oats 1kg",
        "prices": {
            "freshco": (3.99, None),
            "nofrills": (3.79, None),
            "walmart": (3.77, 2.47),
            "metro": (4.49, None),
        },
    },
    "Chickpeas": {
        "pack_size": 540.0,
        "product_name": "Unico Chickpeas 540ml/540g",
        "prices": {
            "freshco": (1.79, 1.19),
            "nofrills": (1.69, None),
            "walmart": (1.67, None),
            "metro": (2.29, None),
        },
    },
    "Whole Wheat Tortillas": {
        "pack_size": 10.0,
        "product_name": "Dempster's Whole Wheat Tortillas (10s)",
        "prices": {
            "freshco": (3.99, None),
            "nofrills": (3.79, 2.79),
            "walmart": (3.97, None),
            "metro": (4.69, None),
        },
    },
    "Extra Virgin Olive Oil": {
        "pack_size": 500.0,
        "product_name": "Terra Delyssa Olive Oil 500ml",
        "prices": {
            "freshco": (9.99, None),
            "nofrills": (9.49, None),
            "walmart": (9.47, 6.97),
            "metro": (11.49, None),
        },
    },
    "Soy Sauce": {
        "pack_size": 450.0,
        "product_name": "Kikkoman Soy Sauce 450ml",
        "prices": {
            "freshco": (4.49, None),
            "nofrills": (4.29, 2.99),
            "walmart": (4.27, None),
            "metro": (5.29, None),
        },
    },
    "Pure Maple Syrup": {
        "pack_size": 375.0,
        "product_name": "Quebec Pure Amber Maple Syrup 375ml",
        "prices": {
            "freshco": (7.99, None),
            "nofrills": (7.99, None),
            "walmart": (7.47, None),
            "metro": (8.99, 6.49),
        },
    },
    "Garam Masala": {
        "pack_size": 100.0,
        "product_name": "Suraj Garam Masala Spice 100g",
        "prices": {
            "freshco": (2.99, 1.99),
            "nofrills": (2.99, None),
            "walmart": (3.27, None),
            "metro": (3.99, None),
        },
    },
    "Crushed Tomatoes": {
        "pack_size": 796.0,
        "product_name": "Mutti Crushed Tomatoes 796ml",
        "prices": {
            "freshco": (2.99, None),
            "nofrills": (2.79, 1.99),
            "walmart": (2.97, None),
            "metro": (3.79, None),
        },
    },
}

# 12 diverse recipes across the 5 genres
RECIPES_SEED = [
    {
        "title": "Creamy Garlic Butter Chicken",
        "cuisine": "Canadian Comfort",
        "prep_mins": 10,
        "cook_mins": 20,
        "servings": 4,
        "default_meal_tag": "Dinner",
        "image_url": "https://images.unsplash.com/photo-1604908176997-125f25cc6f3d?w=600",
        "source_url": "https://www.tiktok.com/@mealmapca/video/734120118821112",
        "source_platform": "tiktok",
        "genres": ["Trending on Social", "Comfort & Curries"],
        "ingredients": [
            ("Boneless Chicken Thighs", 500.0),
            ("Heavy Cream 35%", 250.0),
            ("Salted Butter", 30.0),
            ("Garlic Cloves", 4.0),
            ("Baby Spinach", 100.0),
        ],
    },
    {
        "title": "15-Min Soy Maple Glazed Salmon",
        "cuisine": "Canadian Asian Fusion",
        "prep_mins": 5,
        "cook_mins": 12,
        "servings": 2,
        "default_meal_tag": "Dinner",
        "image_url": "https://images.unsplash.com/photo-1467003909585-2f8a72700288?w=600",
        "source_url": "https://www.instagram.com/reel/C8xMealMapSalmon01/",
        "source_platform": "instagram",
        "genres": ["Trending on Social", "Under 20-Min Weeknight", "Healthy & Fresh"],
        "ingredients": [
            ("Atlantic Salmon Fillet", 350.0),
            ("Soy Sauce", 30.0),
            ("Pure Maple Syrup", 30.0),
            ("Garlic Cloves", 2.0),
            ("Broccoli Crowns", 250.0),
        ],
    },
    {
        "title": "Brampton Weeknight Chicken Curry",
        "cuisine": "South Asian",
        "prep_mins": 10,
        "cook_mins": 25,
        "servings": 4,
        "default_meal_tag": "Dinner",
        "image_url": "https://images.unsplash.com/photo-1565557623262-b51c2513a641?w=600",
        "source_url": "https://www.youtube.com/shorts/MealMapCurry99",
        "source_platform": "youtube",
        "genres": ["Comfort & Curries", "Trending on Social"],
        "ingredients": [
            ("Boneless Chicken Thighs", 500.0),
            ("Yellow Onion", 2.0),
            ("Crushed Tomatoes", 400.0),
            ("Garam Masala", 15.0),
            ("Basmati Rice", 300.0),
        ],
    },
    {
        "title": "Chana Masala Chickpea Bowl",
        "cuisine": "South Asian",
        "prep_mins": 5,
        "cook_mins": 15,
        "servings": 2,
        "default_meal_tag": "Lunch",
        "image_url": "https://images.unsplash.com/photo-1585937421612-70a008356fbe?w=600",
        "source_url": "https://www.tiktok.com/@plantbasedtoronto/video/73501928371",
        "source_platform": "tiktok",
        "genres": ["Comfort & Curries", "Under 20-Min Weeknight", "Healthy & Fresh"],
        "ingredients": [
            ("Chickpeas", 400.0),
            ("Crushed Tomatoes", 300.0),
            ("Yellow Onion", 1.0),
            ("Garam Masala", 10.0),
            ("Basmati Rice", 200.0),
        ],
    },
    {
        "title": "Crispy Beef & Broccoli Spaghetti",
        "cuisine": "Fusion",
        "prep_mins": 5,
        "cook_mins": 14,
        "servings": 3,
        "default_meal_tag": "Dinner",
        "image_url": "https://images.unsplash.com/photo-1551183053-bf91a1d81141?w=600",
        "source_url": "https://www.instagram.com/reel/C9BeefNoodles22/",
        "source_platform": "instagram",
        "genres": ["Trending on Social", "Under 20-Min Weeknight"],
        "ingredients": [
            ("Extra Lean Ground Beef", 400.0),
            ("Spaghetti Pasta", 300.0),
            ("Broccoli Crowns", 200.0),
            ("Soy Sauce", 45.0),
            ("Garlic Cloves", 3.0),
        ],
    },
    {
        "title": "Avocado Egg Breakfast Wrap",
        "cuisine": "Canadian Breakfast",
        "prep_mins": 5,
        "cook_mins": 6,
        "servings": 1,
        "default_meal_tag": "Breakfast",
        "image_url": "https://images.unsplash.com/photo-1525351484163-7529414344d8?w=600",
        "source_url": "https://www.tiktok.com/@morninggta/video/73900112233",
        "source_platform": "tiktok",
        "genres": ["Quick Breakfasts", "Under 20-Min Weeknight"],
        "ingredients": [
            ("Large Eggs", 2.0),
            ("Avocado", 1.0),
            ("Whole Wheat Tortillas", 1.0),
            ("Shredded Mozzarella", 40.0),
        ],
    },
    {
        "title": "Maple Greek Yogurt Overnight Oats",
        "cuisine": "Canadian Breakfast",
        "prep_mins": 5,
        "cook_mins": 0,
        "servings": 1,
        "default_meal_tag": "Breakfast",
        "image_url": "https://images.unsplash.com/photo-1517673132405-a56a62b18caf?w=600",
        "source_url": "https://www.youtube.com/shorts/MapleOats2026",
        "source_platform": "youtube",
        "genres": ["Quick Breakfasts", "Healthy & Fresh"],
        "ingredients": [
            ("Rolled Oats", 80.0),
            ("Greek Yogurt", 150.0),
            ("Pure Maple Syrup", 15.0),
        ],
    },
    {
        "title": "Spinach & Mozzarella Omelette",
        "cuisine": "French Canadian",
        "prep_mins": 4,
        "cook_mins": 6,
        "servings": 1,
        "default_meal_tag": "Breakfast",
        "image_url": "https://images.unsplash.com/photo-1510693206972-df098062cb71?w=600",
        "source_url": None,
        "source_platform": "manual",
        "genres": ["Quick Breakfasts", "Under 20-Min Weeknight", "Healthy & Fresh"],
        "ingredients": [
            ("Large Eggs", 3.0),
            ("Baby Spinach", 60.0),
            ("Shredded Mozzarella", 50.0),
            ("Salted Butter", 10.0),
        ],
    },
    {
        "title": "15-Min Smoked Tofu Rice Bowl",
        "cuisine": "Plant-Based",
        "prep_mins": 5,
        "cook_mins": 10,
        "servings": 2,
        "default_meal_tag": "Lunch",
        "image_url": "https://images.unsplash.com/photo-1546069901-ba9599a7e63c?w=600",
        "source_url": "https://www.instagram.com/reel/TofuBowlGTA/",
        "source_platform": "instagram",
        "genres": ["Healthy & Fresh", "Under 20-Min Weeknight"],
        "ingredients": [
            ("Smoked Tofu", 300.0),
            ("Basmati Rice", 200.0),
            ("Avocado", 1.0),
            ("Soy Sauce", 30.0),
            ("Baby Spinach", 80.0),
        ],
    },
    {
        "title": "Tomato Basil Garlic Spaghetti",
        "cuisine": "Italian",
        "prep_mins": 5,
        "cook_mins": 15,
        "servings": 3,
        "default_meal_tag": "Dinner",
        "image_url": "https://images.unsplash.com/photo-1621996346565-e3dbc646d9a9?w=600",
        "source_url": "https://www.youtube.com/shorts/QuickPastaCA",
        "source_platform": "youtube",
        "genres": ["Under 20-Min Weeknight", "Comfort & Curries"],
        "ingredients": [
            ("Spaghetti Pasta", 350.0),
            ("Crushed Tomatoes", 450.0),
            ("Garlic Cloves", 4.0),
            ("Extra Virgin Olive Oil", 30.0),
            ("Shredded Mozzarella", 80.0),
        ],
    },
    {
        "title": "Beef & Tomato Quesadillas",
        "cuisine": "Tex-Mex",
        "prep_mins": 5,
        "cook_mins": 12,
        "servings": 2,
        "default_meal_tag": "Lunch",
        "image_url": "https://images.unsplash.com/photo-1599974579688-8dbdd335c77f?w=600",
        "source_url": "https://www.tiktok.com/@tacotuesdayca/video/738123456",
        "source_platform": "tiktok",
        "genres": ["Trending on Social", "Under 20-Min Weeknight"],
        "ingredients": [
            ("Extra Lean Ground Beef", 350.0),
            ("Whole Wheat Tortillas", 4.0),
            ("Shredded Mozzarella", 120.0),
            ("Roma Tomatoes", 2.0),
            ("Yellow Onion", 1.0),
        ],
    },
    {
        "title": "Mediterranean Chickpea Avocado Salad",
        "cuisine": "Mediterranean",
        "prep_mins": 10,
        "cook_mins": 0,
        "servings": 2,
        "default_meal_tag": "Lunch",
        "image_url": "https://images.unsplash.com/photo-1512621776951-a57141f2eefd?w=600",
        "source_url": None,
        "source_platform": "manual",
        "genres": ["Healthy & Fresh", "Under 20-Min Weeknight"],
        "ingredients": [
            ("Chickpeas", 300.0),
            ("Avocado", 1.0),
            ("Roma Tomatoes", 2.0),
            ("Baby Spinach", 100.0),
            ("Extra Virgin Olive Oil", 20.0),
        ],
    },
]

# Initial fridge items for DEMO_USER_ID so "Cook Tonight (0 Missing)" has immediate hits
DEMO_FRIDGE_STOCK = {
    "Rolled Oats": 400.0,
    "Greek Yogurt": 300.0,
    "Pure Maple Syrup": 100.0,
    "Large Eggs": 6.0,
    "Baby Spinach": 140.0,
    "Shredded Mozzarella": 150.0,
    "Salted Butter": 100.0,
    "Extra Virgin Olive Oil": 250.0,
    "Garlic Cloves": 5.0,
}


def seed_database(db: Session) -> dict:
    """Idempotently seed ingredients, GTA stores, SKUs, recipes, and demo fridge/cookbook."""
    existing_ingredients = {
        ing.name: ing for ing in db.execute(select(Ingredient)).scalars().all()
    }
    for name, category, base_unit, default_step in INGREDIENTS_SEED:
        if name not in existing_ingredients:
            ing = Ingredient(
                name=name,
                category=category,
                base_unit=base_unit,
                default_step=default_step,
            )
            db.add(ing)
            db.flush()
            existing_ingredients[name] = ing

    existing_stores = {
        store.chain_code: store for store in db.execute(select(GroceryStore)).scalars().all()
    }
    for store_data in STORES_SEED:
        if store_data["chain_code"] not in existing_stores:
            store = GroceryStore(**store_data)
            db.add(store)
            db.flush()
            existing_stores[store_data["chain_code"]] = store

    flyer_end = date.today() + timedelta(days=6)
    for ing_name, sku_info in SKU_CATALOG.items():
        ing = existing_ingredients[ing_name]
        for chain_code, store in existing_stores.items():
            existing_sku = db.execute(
                select(StoreSKU).where(
                    StoreSKU.store_id == store.id,
                    StoreSKU.ingredient_id == ing.id,
                )
            ).scalar_one_or_none()
            if existing_sku is None:
                reg_price, flyer_price = sku_info["prices"][chain_code]
                upc = f"06{abs(hash((chain_code, ing_name))) % 10**10:010d}"
                db.add(
                    StoreSKU(
                        store_id=store.id,
                        ingredient_id=ing.id,
                        product_name=sku_info["product_name"],
                        pack_size=sku_info["pack_size"],
                        regular_price=reg_price,
                        flyer_price=flyer_price,
                        flyer_valid_until=flyer_end if flyer_price is not None else None,
                        upc=upc,
                    )
                )

    existing_recipes = {
        r.title: r for r in db.execute(select(Recipe)).scalars().all()
    }
    for rec_data in RECIPES_SEED:
        if rec_data["title"] not in existing_recipes:
            recipe = Recipe(
                title=rec_data["title"],
                cuisine=rec_data["cuisine"],
                prep_mins=rec_data["prep_mins"],
                cook_mins=rec_data["cook_mins"],
                servings=rec_data["servings"],
                default_meal_tag=rec_data["default_meal_tag"],
                image_url=rec_data["image_url"],
                source_url=rec_data["source_url"],
                source_platform=rec_data["source_platform"],
                genres=rec_data["genres"],
            )
            db.add(recipe)
            db.flush()
            for ing_name, qty in rec_data["ingredients"]:
                db.add(
                    RecipeIngredient(
                        recipe_id=recipe.id,
                        ingredient_id=existing_ingredients[ing_name].id,
                        quantity=qty,
                    )
                )
            existing_recipes[rec_data["title"]] = recipe

    # Seed demo user's fridge only if empty
    has_fridge = db.execute(
        select(UserFridgeItem).where(UserFridgeItem.user_id == DEMO_USER_ID).limit(1)
    ).scalar_one_or_none()
    if has_fridge is None:
        for ing_name, qty in DEMO_FRIDGE_STOCK.items():
            db.add(
                UserFridgeItem(
                    user_id=DEMO_USER_ID,
                    ingredient_id=existing_ingredients[ing_name].id,
                    quantity=qty,
                )
            )

    # Seed demo user's cookbook with 3 starter recipes if empty
    has_cookbook = db.execute(
        select(UserCookbook).where(UserCookbook.user_id == DEMO_USER_ID).limit(1)
    ).scalar_one_or_none()
    if has_cookbook is None:
        for starter_title in [
            "Creamy Garlic Butter Chicken",
            "15-Min Soy Maple Glazed Salmon",
            "Maple Greek Yogurt Overnight Oats",
        ]:
            db.add(UserCookbook(user_id=DEMO_USER_ID, recipe_id=existing_recipes[starter_title].id))

    db.commit()
    return {
        "ingredients": len(existing_ingredients),
        "stores": len(existing_stores),
        "recipes": len(existing_recipes),
    }


if __name__ == "__main__":
    Base.metadata.create_all(bind=engine)
    with SessionLocal() as session:
        counts = seed_database(session)
        print(f"Seeded MealMap database: {counts}")
