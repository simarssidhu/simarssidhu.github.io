-- MealMap PostgreSQL / Supabase Initial Migration
CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE IF NOT EXISTS ingredients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    name TEXT NOT NULL UNIQUE,
    category TEXT NOT NULL,
    base_unit TEXT NOT NULL CHECK (base_unit IN ('g', 'ml', 'each')),
    default_step DOUBLE PRECISION NOT NULL DEFAULT 1.0
);

CREATE TABLE IF NOT EXISTS user_fridge_items (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    quantity DOUBLE PRECISION NOT NULL DEFAULT 0.0 CHECK (quantity >= 0.0),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    UNIQUE (user_id, ingredient_id)
);

CREATE TABLE IF NOT EXISTS recipes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    author_id UUID,
    title TEXT NOT NULL,
    cuisine TEXT NOT NULL DEFAULT 'Canadian',
    prep_mins INTEGER NOT NULL DEFAULT 0 CHECK (prep_mins >= 0),
    cook_mins INTEGER NOT NULL DEFAULT 0 CHECK (cook_mins >= 0),
    servings INTEGER NOT NULL DEFAULT 2 CHECK (servings >= 1),
    default_meal_tag TEXT,
    image_url TEXT,
    source_url TEXT,
    source_platform TEXT NOT NULL DEFAULT 'manual' CHECK (source_platform IN ('tiktok', 'instagram', 'youtube', 'web', 'manual')),
    genres TEXT[] NOT NULL DEFAULT '{}',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS recipe_ingredients (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    quantity DOUBLE PRECISION NOT NULL CHECK (quantity > 0.0),
    UNIQUE (recipe_id, ingredient_id)
);

CREATE TABLE IF NOT EXISTS user_cookbook (
    user_id UUID NOT NULL,
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    saved_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    PRIMARY KEY (user_id, recipe_id)
);

CREATE TABLE IF NOT EXISTS meal_schedule (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL,
    recipe_id UUID NOT NULL REFERENCES recipes(id) ON DELETE CASCADE,
    scheduled_date DATE NOT NULL,
    start_hour DOUBLE PRECISION NOT NULL CHECK (start_hour >= 0.0 AND start_hour < 24.0),
    duration_mins INTEGER NOT NULL DEFAULT 30 CHECK (duration_mins >= 0),
    meal_tag TEXT,
    is_leftover BOOLEAN NOT NULL DEFAULT FALSE,
    is_cooked BOOLEAN NOT NULL DEFAULT FALSE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE IF NOT EXISTS grocery_stores (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    chain_code TEXT NOT NULL,
    name TEXT NOT NULL,
    address TEXT NOT NULL,
    postal_code TEXT NOT NULL,
    lat DOUBLE PRECISION NOT NULL,
    lng DOUBLE PRECISION NOT NULL,
    detour_mins INTEGER NOT NULL DEFAULT 0 CHECK (detour_mins >= 0)
);

CREATE TABLE IF NOT EXISTS store_skus (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    store_id UUID NOT NULL REFERENCES grocery_stores(id) ON DELETE CASCADE,
    ingredient_id UUID NOT NULL REFERENCES ingredients(id) ON DELETE CASCADE,
    product_name TEXT NOT NULL,
    pack_size DOUBLE PRECISION NOT NULL CHECK (pack_size > 0.0),
    regular_price NUMERIC(10, 2) NOT NULL CHECK (regular_price >= 0.0),
    flyer_price NUMERIC(10, 2) CHECK (flyer_price IS NULL OR flyer_price >= 0.0),
    flyer_valid_until DATE,
    upc TEXT,
    UNIQUE (store_id, ingredient_id)
);

CREATE INDEX IF NOT EXISTS idx_user_fridge_items_user_id ON user_fridge_items (user_id);
CREATE INDEX IF NOT EXISTS idx_meal_schedule_user_date ON meal_schedule (user_id, scheduled_date);
CREATE INDEX IF NOT EXISTS idx_store_skus_store_ingredient ON store_skus (store_id, ingredient_id);
