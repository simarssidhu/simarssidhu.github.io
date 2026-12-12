# SPEC.md — MealMap Full-Stack Build Specification

## 1. Database Schema (`/backend/migrations/001_init.sql`)

Implement PostgreSQL tables with UUID primary keys:

- `ingredients(id, name UNIQUE, category, base_unit CHECK ('g','ml','each'), default_step)`
- `user_fridge_items(id, user_id, ingredient_id, quantity, updated_at, UNIQUE(user_id, ingredient_id))`
- `recipes(id, author_id, title, cuisine, prep_mins, cook_mins, servings, default_meal_tag, image_url, source_url, source_platform CHECK ('tiktok','instagram','youtube','web','manual'), genres TEXT[], created_at)`
- `recipe_ingredients(id, recipe_id, ingredient_id, quantity, UNIQUE(recipe_id, ingredient_id))`
- `user_cookbook(user_id, recipe_id, saved_at, PRIMARY KEY(user_id, recipe_id))`
- `meal_schedule(id, user_id, recipe_id, scheduled_date, start_hour, duration_mins, meal_tag, is_leftover, is_cooked, created_at)`
- `grocery_stores(id, chain_code, name, address, postal_code, lat, lng, detour_mins)`
- `store_skus(id, store_id, ingredient_id, product_name, pack_size, regular_price, flyer_price, flyer_valid_until, upc, UNIQUE(store_id, ingredient_id))`

Include a realistic Canadian seed script (`/backend/seed_data.py`) with:

- 25 canonical ingredients across Produce, Dairy & Eggs, Meat & Fish, Pantry & Grains, and Condiments.
- 12 diverse recipes across genres (`Trending on Social`, `Under 20-Min Weeknight`, `Comfort & Curries`, `Healthy & Fresh`, `Quick Breakfasts`), including sample TikTok, Instagram Reels, and YouTube Shorts `source_url` links.
- 4 GTA grocery stores along a Brampton-to-Markham commute corridor (`FreshCo`, `No Frills`, `Walmart Supercentre`, `Metro`) with realistic CAD SKU pack sizes and active weekly Flipp-style flyer deals.

## 2. Backend API (`/backend/app/`)

Build a modular FastAPI service with SQLite/PostgreSQL support (defaulting to local SQLite/Postgres via `DATABASE_URL` so tests and local dev run out-of-the-box without external credentials):

- `GET /v1/fridge/{user_id}` & `POST /v1/fridge/{user_id}/items` — List, upsert, or adjust fridge quantities.
- `GET /v1/recipes/netflix-feed?user_id=...` — Dynamically computes `Cook Tonight (0 Missing)` against user's fridge + groups recipes by `genres`.
- `POST /v1/recipes/ingest-url` — Accepts `{ user_id, url }`. Detects platform (`tiktok`, `instagram`, `youtube`, `web`), extracts metadata/JSON-LD (with clean fallback parser when offline/rate-limited), normalizes ingredients into canonical `g`/`ml`/`each` units via structured LLM schema (with deterministic fallback parser for offline tests), saves the recipe with `source_url`, and auto-adds to `user_cookbook`.
- `GET /v1/cookbook/{user_id}` & `POST /v1/cookbook/{user_id}/{recipe_id}` — Manage saved Cookbook recipes.
- `GET /v1/schedule/{user_id}?start_date=...&end_date=...` — Fetch calendar blocks.
- `POST /v1/schedule` & `PATCH /v1/schedule/{id}` — Create, move (drag/drop time or date), tag (`Breakfast`, `Lunch`, `Dinner`, `Snack`, or `null`), or duplicate as leftovers (`is_leftover=true`, `duration_mins=0`).
- `POST /v1/schedule/{id}/mark-cooked` — Marks block cooked and deducts non-leftover ingredients from `user_fridge_items`.
- `POST /v1/basket/optimize` — Accepts `{ user_id, start_date, end_date, store_ids, split_threshold_cad }`. Pools uncooked non-leftover scheduled meals, subtracts fridge stock, snaps missing quantities to retail SKUs (`0.90` tolerance), ranks single stores by total CAD cost & flyer savings, evaluates all 2-store pairs against `split_threshold_cad`, and returns itemized lists + Instacart deep-link payload.
- `POST /v1/basket/restock` — Accepts purchased SKU items and adds `pack_size * packs` to `user_fridge_items`.

## 3. Android App (`/android/`)

Build a clean Jetpack Compose (Material 3) Android app following MVVM + Repository pattern:

- **Bottom Navigation (4 Tabs):** `Fridge`, `Recipes`, `Schedule`, `Drive Home`.
- **Silent Share Receiver:** `SilentShareReceiverActivity` (`Theme.Translucent.NoTitleBar`, `ACTION_SEND` `text/plain`) + `IngestRecipeWorker` (`WorkManager`) + `Toast("Saved to MealMap Cookbook")` + immediate `finish()`.
- **Screen 1 — Fridge & Pantry:** Category filter chips, search bar, +/- quantity steppers (`g`, `ml`, `each`), stocked toggle, and quick-add item sheet.
- **Screen 2 — Recipes (Netflix-Style):** Search bar + inline "Create Custom Dish" fallback, vertical `LazyColumn` of horizontal `LazyRow` genre carousels with clean poster cards (image + title only), and full-screen `RecipeDetailSheet` with "Watch Original Video" (`Intent.ACTION_VIEW`), live Fridge vs. Missing list, and "Save to Cookbook".
- **Screen 3 — Schedule (Teams-Style Calendar):** Real-date header with `< Today >` navigation, `1D / 3D / 7D` switcher, horizontal `My Cookbook` tray (tap-to-place + drag-and-drop), `7 AM – 10 PM` time grid with proportional blocks (`prep + cook mins`), and block action sheet (`Mark Cooked ✓`, `+ Leftovers Next Day`, time/tag editor, delete).
- **Screen 4 — Drive Home Grocery Run:** Date scope filter (`All Planned`, `Next 3 Days`, `Next 7 Days`), ranked Canadian store cards with Flipp deal savings badges, `Smart 2-Store Split` toggle card, interactive in-store aisle checkoff list, `Restock Fridge with Checked Items` button, and `Order via Instacart Canada` preview sheet.

## 4. Phased Execution Plan (Build Piece by Piece)

- **Milestone 1 (Backend Core & Seed Data):** Scaffold `/backend`, database models, seed script, Fridge, Cookbook, and Netflix Feed endpoints + `pytest` suite.
- **Milestone 2 (Schedule & Optimization Engine):** Implement Calendar CRUD, `mark-cooked` inventory deduction, `basket/optimize` (single-store + 2-store split math), `restock`, and `ingest-url` + comprehensive `pytest` tests covering unit rounding, leftovers, and split thresholds.
- **Milestone 3 (Android Foundation & Silent Share):** Scaffold `/android` Gradle project, theme (`#FAF8F5` / `#2E6F5E`), Retrofit API client, Room offline cache, and `SilentShareReceiverActivity` + `IngestRecipeWorker`.
- **Milestone 4 (Android UI Screens):** Build `FridgeScreen`, Netflix-style `RecipesScreen` + full-screen `RecipeDetailSheet`, Teams-style `ScheduleScreen`, and `DriveHomeScreen` + unit tests for ViewModels.
