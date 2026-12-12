# AGENTS.md — MealMap Project Conventions & Guardrails

## Project Overview

MealMap is a Canadian mobile-first meal-planning, fridge-inventory, social-recipe capture, and commute grocery-optimization app.

- **Monorepo Structure:**
  - `/backend` — Python 3.12 + FastAPI + Pydantic v2 + PostgreSQL (Supabase-compatible SQL migrations) + pytest
  - `/android` — Kotlin + Jetpack Compose (Material 3) + Hilt + Room (offline cache) + WorkManager + Retrofit
- **Target Market:** Canadian consumers (prices in CAD; Canadian banners: FreshCo, No Frills, Walmart Supercentre, Metro, Food Basics; Flipp weekly flyer deal structure; Instacart Canada deep-linking).

## Core Domain Invariants (Never Violate)

1. **Canonical Base Units:** Every ingredient MUST normalize to one of three base units: `g` (solids/meats/spices), `ml` (liquids/oils/sauces), or `each` (countable produce/eggs). Never store free-text units like "a splash" or "1 bunch" in `recipe_ingredients`.
2. **Closed-Loop Inventory Math:**
   - **Mark Cooked:** Marking a scheduled meal as cooked (`is_cooked = true`) deducts its `recipe_ingredients` quantities from `user_fridge_items` (clamped at `0`), UNLESS `is_leftover = true`.
   - **Leftovers:** Duplicating a meal as leftovers sets `is_leftover = true`, `prep_mins = 0`, `cook_mins = 0`, and contributes `0` missing ingredients to any grocery basket.
   - **Restock Fridge:** Checking off items on a grocery run and tapping "Restock Fridge" adds the purchased retail SKU `pack_size * packs` back into `user_fridge_items`.
3. **Retail Package Rounding Tolerance:** When computing needed packs for a missing quantity, apply a `0.90` tolerance factor (`max(1, ceil((missing_qty * 0.90) / pack_size))`) so a `250 ml` need snaps cleanly to a `237 ml` cream carton instead of forcing 2 cartons.
4. **2-Store Split Threshold:** Only recommend splitting a grocery run across two nearby stores if `cheapest_single_store_total - split_total >= user_split_threshold_cad` (default `$5.00 CAD`).
5. **Silent Share-to-Cookbook:** On Android, receiving an `ACTION_SEND` (`text/plain`) intent from TikTok, Instagram, YouTube, or Chrome MUST use a translucent no-UI `Activity` that enqueues a `WorkManager` background job, displays a brief `Toast`, and calls `finish()` immediately without opening the main app UI.

## UI & Visual Aesthetic Rules

- **Palette:** Warm, calm, low-stress stone and sage theme:
  - Background: `#FAF8F5` (warm cream/stone)
  - Surface / Cards: `#FFFFFF` with subtle `1dp` `#E7E5E4` borders
  - Primary Accent: `#2E6F5E` (deep sage emerald)
  - Secondary / Deal Highlight: `#D97706` (warm amber for flyer savings)
  - Text Primary: `#1C1917` | Text Secondary: `#57534E`
- **Netflix-Style Discovery:** Vertical scroll of horizontal genre carousels (`LazyColumn` of `LazyRow`s). Poster cards show **ONLY** the dish image and a clean, compact title underneath—no cluttered badges or nutrition walls on the grid. Tapping opens a full-screen detail view with prep/cook time, "Watch Original Video" deep-link button (if `source_url` exists), live Fridge vs. Missing breakdown, and "Save to Cookbook".
- **Teams-Style Calendar Schedule:** Real calendar dates (never generic "Day 1, Day 2"), `< Today >` navigation, `1D / 3D / 7D` column toggles, a saved Cookbook tray above the grid supporting both drag-and-drop and 1-tap slot placement, and event blocks sized proportionally to `prep_mins + cook_mins`.

## Verification Rules

- Never report a milestone complete without running automated verification:
  - Backend: Run `pytest` inside `/backend` and verify all unit/integration tests pass.
  - Android: Run `./gradlew testDebugUnitTest` inside `/android` and fix any compilation or test errors before finishing.
