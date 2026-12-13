from unittest.mock import patch
from uuid import UUID

from fastapi.testclient import TestClient

from app.config import Settings
from app.database import normalize_database_url


def test_production_disables_demo_seed_and_auto_create():
    prod = Settings(_env_file=None, environment="production")
    assert prod.is_production
    assert prod.should_seed_demo_data is False
    assert prod.should_auto_create_tables is False

    dev = Settings(_env_file=None, environment="development")
    assert dev.should_seed_demo_data is True
    assert dev.should_auto_create_tables is True

    # Explicit overrides win either way.
    forced = Settings(_env_file=None, environment="production", seed_demo_data=True)
    assert forced.should_seed_demo_data is True


def test_cors_origins_parsing():
    s = Settings(_env_file=None, cors_origins="https://a.example, https://b.example")
    assert s.cors_origin_list == ["https://a.example", "https://b.example"]
    assert Settings(_env_file=None, cors_origins="").cors_origin_list == ["*"]


def test_hosted_postgres_urls_get_psycopg_driver():
    assert normalize_database_url("postgres://u:p@host:5432/db") == \
        "postgresql+psycopg://u:p@host:5432/db"
    assert normalize_database_url("postgresql://u:p@host/db") == \
        "postgresql+psycopg://u:p@host/db"
    assert normalize_database_url("postgresql+psycopg://u:p@host/db") == \
        "postgresql+psycopg://u:p@host/db"
    assert normalize_database_url("sqlite:///./mealmap.db") == "sqlite:///./mealmap.db"


def test_health_and_readiness(client: TestClient):
    assert client.get("/health").json()["status"] == "ok"
    assert client.get("/ready").json() == {"status": "ready"}


def test_fallback_ingest_is_flagged_needs_review(client: TestClient):
    """When a social URL cannot be parsed, the placeholder recipe must be
    flagged so the app can ask the user to review it instead of silently
    presenting invented ingredients as real."""
    user_id = UUID("00000000-0000-0000-0000-000000000099")
    with patch("app.services.url_ingestor.httpx.Client.get", side_effect=RuntimeError("offline")):
        res = client.post(
            "/v1/recipes/ingest-url",
            json={"user_id": str(user_id), "url": "https://www.tiktok.com/@chef/video/111222333"},
        )
    assert res.status_code == 200
    body = res.json()
    assert body["parser_used"] == "deterministic_fallback"
    assert body["needs_review"] is True


def test_create_custom_dish_saves_to_cookbook(client: TestClient):
    user_id = UUID("00000000-0000-0000-0000-000000000077")
    res = client.post(
        "/v1/recipes/custom",
        json={
            "user_id": str(user_id),
            "title": "Weeknight Egg Fried Rice",
            "cuisine": "Chinese",
            "prep_mins": 5,
            "cook_mins": 10,
            "ingredients": [
                {"name": "Basmati Rice", "quantity": 200, "base_unit": "g", "category": "Pantry & Grains"},
                {"name": "Large Eggs", "quantity": 3, "base_unit": "each", "category": "Dairy & Eggs"},
            ],
        },
    )
    assert res.status_code == 201, res.text
    body = res.json()
    assert body["source_platform"] == "manual"
    assert body["is_saved"] is True
    assert {i["ingredient_name"] for i in body["ingredients"]} == {"Basmati Rice", "Large Eggs"}
    cookbook = client.get(f"/v1/cookbook/{user_id}").json()
    assert any(r["id"] == body["id"] for r in cookbook)

    # Canonical-unit invariant: free-text units are rejected.
    bad = client.post(
        "/v1/recipes/custom",
        json={
            "user_id": str(user_id),
            "title": "Bad Units",
            "ingredients": [{"name": "Salt", "quantity": 1, "base_unit": "pinch"}],
        },
    )
    assert bad.status_code == 422
