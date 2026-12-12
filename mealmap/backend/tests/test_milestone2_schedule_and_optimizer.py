from datetime import date, timedelta
from unittest.mock import patch
from uuid import UUID

from fastapi.testclient import TestClient
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import GroceryStore, Ingredient, Recipe, RecipeIngredient, StoreSKU
from app.services.basket_optimizer import compute_packs_needed
from app.services.url_ingestor import normalize_ingredient_line


def test_url_ingestion_offline_fallback_and_json_ld(client: TestClient):
    user_id = UUID("00000000-0000-0000-0000-000000000010")

    # 1. Offline fallback for TikTok URL
    with patch("app.services.url_ingestor.httpx.Client.get", side_effect=RuntimeError("offline")):
        res = client.post(
            "/v1/recipes/ingest-url",
            json={"user_id": str(user_id), "url": "https://www.tiktok.com/@chef/video/987654321"},
        )
    assert res.status_code == 200
    body = res.json()
    assert body["saved_to_cookbook"] is True
    assert body["recipe"]["source_platform"] == "tiktok"
    assert body["recipe"]["source_url"] == "https://www.tiktok.com/@chef/video/987654321"
    for ing in body["recipe"]["ingredients"]:
        assert ing["base_unit"] in ("g", "ml", "each")

    # Verify auto-added to cookbook
    cookbook = client.get(f"/v1/cookbook/{user_id}").json()
    assert any(r["id"] == body["recipe"]["id"] for r in cookbook)

    # 2. Unit normalization checks for JSON-LD parsing
    tbsp_line = normalize_ingredient_line("2 tbsp Soy Sauce")
    assert tbsp_line.base_unit == "ml"
    assert tbsp_line.quantity == 30.0

    lb_line = normalize_ingredient_line("1 lb Boneless Chicken Thighs")
    assert lb_line.base_unit == "g"
    assert lb_line.quantity == 453.6

    cloves_line = normalize_ingredient_line("4 cloves Garlic Cloves")
    assert cloves_line.base_unit == "each"
    assert cloves_line.quantity == 4.0


def test_sku_pack_rounding_090_tolerance():
    # 250 ml needed vs 237 ml carton: ceil((250 * 0.90) / 237) = ceil(225 / 237) = 1 pack
    assert compute_packs_needed(250.0, 237.0, 0.90) == 1
    # 300 ml needed vs 237 ml carton: ceil((300 * 0.90) / 237) = ceil(270 / 237) = 2 packs
    assert compute_packs_needed(300.0, 237.0, 0.90) == 2
    # 0 ml needed -> 0 packs
    assert compute_packs_needed(0.0, 237.0, 0.90) == 0


def test_schedule_mark_cooked_and_leftovers_zero_deduction(client: TestClient, db_session: Session):
    user_id = UUID("00000000-0000-0000-0000-000000000020")
    oats_recipe = db_session.execute(
        select(Recipe).where(Recipe.title == "Maple Greek Yogurt Overnight Oats")
    ).scalar_one()

    # Stock 200g Rolled Oats, 150g Greek Yogurt, 50ml Pure Maple Syrup
    client.post(
        f"/v1/fridge/{user_id}/items",
        json={
            "items": [
                {"ingredient_name": "Rolled Oats", "quantity": 200.0},
                {"ingredient_name": "Greek Yogurt", "quantity": 150.0},
                {"ingredient_name": "Pure Maple Syrup", "quantity": 50.0},
            ]
        },
    )

    today = date.today()
    # Schedule Day 1 (normal meal)
    sched_res = client.post(
        "/v1/schedule",
        json={
            "user_id": str(user_id),
            "recipe_id": str(oats_recipe.id),
            "scheduled_date": today.isoformat(),
            "start_hour": 8.0,
            "meal_tag": "Breakfast",
        },
    )
    assert sched_res.status_code == 201
    block_id = sched_res.json()["id"]

    # Duplicate as Leftovers on Day 2
    leftover_res = client.patch(
        f"/v1/schedule/{block_id}",
        json={"duplicate_as_leftover_date": (today + timedelta(days=1)).isoformat()},
    )
    assert leftover_res.status_code == 200
    leftover_block = leftover_res.json()
    assert leftover_block["is_leftover"] is True
    assert leftover_block["duration_mins"] == 0

    # Mark Day 1 cooked -> deducts 80g oats (200->120), 150g yogurt (150->0), 15ml syrup (50->35)
    cook1 = client.post(f"/v1/schedule/{block_id}/mark-cooked")
    assert cook1.status_code == 200
    assert cook1.json()["is_cooked"] is True
    fridge_after_1 = {i["ingredient_name"]: i["quantity"] for i in client.get(f"/v1/fridge/{user_id}").json()}
    assert fridge_after_1["Rolled Oats"] == 120.0
    assert fridge_after_1["Greek Yogurt"] == 0.0
    assert fridge_after_1["Pure Maple Syrup"] == 35.0

    # Mark Day 2 Leftover cooked -> deducts 0!
    cook2 = client.post(f"/v1/schedule/{leftover_block['id']}/mark-cooked")
    assert cook2.status_code == 200
    assert cook2.json()["deducted_ingredients"] == []
    fridge_after_2 = {i["ingredient_name"]: i["quantity"] for i in client.get(f"/v1/fridge/{user_id}").json()}
    assert fridge_after_2["Rolled Oats"] == 120.0
    assert fridge_after_2["Pure Maple Syrup"] == 35.0


def test_basket_pooling_fridge_deduction_leftover_skip_and_restock(client: TestClient, db_session: Session):
    user_id = UUID("00000000-0000-0000-0000-000000000030")
    chicken_recipe = db_session.execute(
        select(Recipe).where(Recipe.title == "Creamy Garlic Butter Chicken")
    ).scalar_one()

    # Stock 4 Garlic Cloves (exactly what recipe needs) and 50g Baby Spinach (recipe needs 100g -> 50g missing)
    client.post(
        f"/v1/fridge/{user_id}/items",
        json={
            "items": [
                {"ingredient_name": "Garlic Cloves", "quantity": 4.0},
                {"ingredient_name": "Baby Spinach", "quantity": 50.0},
            ]
        },
    )

    today = date.today()
    # Schedule 1 normal meal + 1 leftover meal of the same recipe
    r1 = client.post(
        "/v1/schedule",
        json={
            "user_id": str(user_id),
            "recipe_id": str(chicken_recipe.id),
            "scheduled_date": today.isoformat(),
            "start_hour": 18.0,
        },
    ).json()
    client.post(
        "/v1/schedule",
        json={
            "user_id": str(user_id),
            "recipe_id": str(chicken_recipe.id),
            "scheduled_date": (today + timedelta(days=1)).isoformat(),
            "start_hour": 12.0,
            "is_leftover": True,
        },
    )

    opt_res = client.post(
        "/v1/basket/optimize",
        json={
            "user_id": str(user_id),
            "start_date": today.isoformat(),
            "end_date": (today + timedelta(days=2)).isoformat(),
            "split_threshold_cad": 5.00,
        },
    )
    assert opt_res.status_code == 200
    opt = opt_res.json()
    assert opt["pooled_meals_count"] == 1
    assert opt["leftover_meals_skipped"] == 1

    best_store = opt["single_store_rankings"][0]
    items_by_name = {i["ingredient_name"]: i for i in best_store["items"]}

    # Garlic Cloves was 100% in fridge -> not in shopping list
    assert "Garlic Cloves" not in items_by_name
    # Baby Spinach needed 100g, 50g in fridge -> 50g missing
    assert items_by_name["Baby Spinach"]["missing_qty"] == 50.0
    # Heavy Cream 35% needed 250ml, pack_size=237ml -> 1 pack due to 0.90 tolerance!
    assert items_by_name["Heavy Cream 35%"]["needed_qty"] == 250.0
    assert items_by_name["Heavy Cream 35%"]["packs"] == 1

    # Restock Fridge with purchased items
    restock_res = client.post(
        "/v1/basket/restock",
        json={
            "user_id": str(user_id),
            "items": [
                {
                    "ingredient_id": it["ingredient_id"],
                    "pack_size": it["pack_size"],
                    "packs": it["packs"],
                }
                for it in best_store["items"]
            ],
        },
    )
    assert restock_res.status_code == 200
    fridge_map = {i["ingredient_name"]: i["quantity"] for i in restock_res.json()["updated_fridge_items"]}
    # Baby Spinach had 50g + 1 pack * 142g = 192g
    assert fridge_map["Baby Spinach"] == 192.0
    assert fridge_map["Heavy Cream 35%"] == 237.0

    # Clean up unused r1 variable lint
    assert r1["duration_mins"] > 0


def test_two_store_split_threshold_math(client: TestClient, db_session: Session):
    user_id = UUID("00000000-0000-0000-0000-000000000040")
    stores = db_session.execute(select(GroceryStore)).scalars().all()
    freshco = next(s for s in stores if s.chain_code == "freshco")
    metro = next(s for s in stores if s.chain_code == "metro")

    # Create a custom 2-ingredient recipe where FreshCo is $6 cheaper on Chicken
    # and Metro is $6 cheaper on Salmon -> splitting saves $6.00 >= $5.00 threshold
    chicken = db_session.execute(select(Ingredient).where(Ingredient.name == "Boneless Chicken Thighs")).scalar_one()
    salmon = db_session.execute(select(Ingredient).where(Ingredient.name == "Atlantic Salmon Fillet")).scalar_one()

    # Ensure deterministic prices on FreshCo vs Metro for this test
    freshco_chicken = db_session.execute(
        select(StoreSKU).where(StoreSKU.store_id == freshco.id, StoreSKU.ingredient_id == chicken.id)
    ).scalar_one()
    metro_chicken = db_session.execute(
        select(StoreSKU).where(StoreSKU.store_id == metro.id, StoreSKU.ingredient_id == chicken.id)
    ).scalar_one()
    freshco_salmon = db_session.execute(
        select(StoreSKU).where(StoreSKU.store_id == freshco.id, StoreSKU.ingredient_id == salmon.id)
    ).scalar_one()
    metro_salmon = db_session.execute(
        select(StoreSKU).where(StoreSKU.store_id == metro.id, StoreSKU.ingredient_id == salmon.id)
    ).scalar_one()

    # FreshCo: Chicken $5.99, Salmon $13.99 (total $19.98)
    # Metro:   Chicken $11.99, Salmon $7.99 (total $19.98)
    # Split (FreshCo Chicken $5.99 + Metro Salmon $7.99) = $13.98 -> saves $6.00!
    freshco_chicken.flyer_price = 5.99
    metro_chicken.regular_price = 11.99
    metro_chicken.flyer_price = None
    freshco_salmon.regular_price = 13.99
    freshco_salmon.flyer_price = None
    metro_salmon.flyer_price = 7.99

    custom_recipe = Recipe(
        title="Split Test Surf & Turf",
        cuisine="Canadian",
        prep_mins=10,
        cook_mins=15,
        servings=2,
        source_platform="manual",
        genres=["Healthy & Fresh"],
    )
    db_session.add(custom_recipe)
    db_session.flush()
    db_session.add(RecipeIngredient(recipe_id=custom_recipe.id, ingredient_id=chicken.id, quantity=500.0))
    db_session.add(RecipeIngredient(recipe_id=custom_recipe.id, ingredient_id=salmon.id, quantity=350.0))
    db_session.commit()

    today = date.today()
    client.post(
        "/v1/schedule",
        json={
            "user_id": str(user_id),
            "recipe_id": str(custom_recipe.id),
            "scheduled_date": today.isoformat(),
            "start_hour": 19.0,
        },
    )

    # With $5.00 threshold -> recommended = True (savings = $6.00)
    res_rec = client.post(
        "/v1/basket/optimize",
        json={
            "user_id": str(user_id),
            "start_date": today.isoformat(),
            "end_date": today.isoformat(),
            "store_ids": [str(freshco.id), str(metro.id)],
            "split_threshold_cad": 5.00,
        },
    ).json()
    split = res_rec["two_store_split"]
    assert split is not None
    assert split["net_savings_cad"] == 6.00
    assert split["recommended"] is True

    # With $7.00 threshold -> recommended = False (savings $6.00 < $7.00)
    res_not_rec = client.post(
        "/v1/basket/optimize",
        json={
            "user_id": str(user_id),
            "start_date": today.isoformat(),
            "end_date": today.isoformat(),
            "store_ids": [str(freshco.id), str(metro.id)],
            "split_threshold_cad": 7.00,
        },
    ).json()
    assert res_not_rec["two_store_split"]["recommended"] is False
