from uuid import UUID

from fastapi.testclient import TestClient
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.models import GroceryStore, Ingredient, Recipe
from seed_data import DEMO_USER_ID


def test_seed_data_counts(db_session: Session):
    ingredients = db_session.execute(select(Ingredient)).scalars().all()
    stores = db_session.execute(select(GroceryStore)).scalars().all()
    recipes = db_session.execute(select(Recipe)).scalars().all()

    assert len(ingredients) == 25
    assert len(stores) == 4
    assert {s.chain_code for s in stores} == {"freshco", "nofrills", "walmart", "metro"}
    assert len(recipes) == 12
    for ing in ingredients:
        assert ing.base_unit in ("g", "ml", "each")


def test_fridge_get_and_upsert(client: TestClient):
    res = client.get(f"/v1/fridge/{DEMO_USER_ID}")
    assert res.status_code == 200
    items = res.json()
    assert len(items) > 0

    # Upsert a new item by ingredient_name and update existing
    eggs = next(i for i in items if i["ingredient_name"] == "Large Eggs")
    upsert_res = client.post(
        f"/v1/fridge/{DEMO_USER_ID}/items",
        json={
            "items": [
                {"ingredient_id": eggs["ingredient_id"], "quantity": 18.0},
                {"ingredient_name": "Basmati Rice", "quantity": 500.0},
            ]
        },
    )
    assert upsert_res.status_code == 200
    updated = {i["ingredient_name"]: i["quantity"] for i in upsert_res.json()}
    assert updated["Large Eggs"] == 18.0
    assert updated["Basmati Rice"] == 500.0


def test_netflix_feed_cook_tonight_updates_dynamically(client: TestClient):
    # Fresh user with empty fridge should have 0 Cook Tonight recipes
    fresh_user = UUID("00000000-0000-0000-0000-000000000099")
    res_empty = client.get(f"/v1/recipes/netflix-feed?user_id={fresh_user}")
    assert res_empty.status_code == 200
    carousels = res_empty.json()["carousels"]
    assert carousels[0]["genre"] == "Cook Tonight (0 Missing)"
    assert len(carousels[0]["recipes"]) == 0

    # Stock ingredients for Maple Greek Yogurt Overnight Oats (80g Oats, 150g Yogurt, 15ml Maple Syrup)
    client.post(
        f"/v1/fridge/{fresh_user}/items",
        json={
            "items": [
                {"ingredient_name": "Rolled Oats", "quantity": 100.0},
                {"ingredient_name": "Greek Yogurt", "quantity": 200.0},
                {"ingredient_name": "Pure Maple Syrup", "quantity": 20.0},
            ]
        },
    )
    res_stocked = client.get(f"/v1/recipes/netflix-feed?user_id={fresh_user}")
    assert res_stocked.status_code == 200
    cook_tonight = res_stocked.json()["carousels"][0]
    titles = [r["title"] for r in cook_tonight["recipes"]]
    assert "Maple Greek Yogurt Overnight Oats" in titles


def test_cookbook_toggle_save_and_unsave(client: TestClient):
    feed = client.get(f"/v1/recipes/netflix-feed?user_id={DEMO_USER_ID}").json()
    all_recipes = [r for c in feed["carousels"] for r in c["recipes"]]
    unsaved = next(r for r in all_recipes if not r["is_saved"])

    # Save
    res_save = client.post(f"/v1/cookbook/{DEMO_USER_ID}/{unsaved['id']}")
    assert res_save.status_code == 200
    assert res_save.json()["saved"] is True

    cookbook_ids = {r["id"] for r in client.get(f"/v1/cookbook/{DEMO_USER_ID}").json()}
    assert unsaved["id"] in cookbook_ids

    # Unsave
    res_unsave = client.post(f"/v1/cookbook/{DEMO_USER_ID}/{unsaved['id']}")
    assert res_unsave.status_code == 200
    assert res_unsave.json()["saved"] is False

    cookbook_ids_after = {r["id"] for r in client.get(f"/v1/cookbook/{DEMO_USER_ID}").json()}
    assert unsaved["id"] not in cookbook_ids_after
