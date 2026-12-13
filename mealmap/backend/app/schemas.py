from datetime import date, datetime
from typing import Literal
from uuid import UUID

from pydantic import BaseModel, ConfigDict, Field


BaseUnit = Literal["g", "ml", "each"]
SourcePlatform = Literal["tiktok", "instagram", "youtube", "web", "manual"]
MealTag = Literal["Breakfast", "Lunch", "Dinner", "Snack"]


class IngredientOut(BaseModel):
    model_config = ConfigDict(from_attributes=True)

    id: UUID
    name: str
    category: str
    base_unit: BaseUnit
    default_step: float


class FridgeItemOut(BaseModel):
    id: UUID
    user_id: UUID
    ingredient_id: UUID
    ingredient_name: str
    category: str
    base_unit: BaseUnit
    default_step: float
    quantity: float
    updated_at: datetime


class FridgeItemUpsert(BaseModel):
    ingredient_id: UUID | None = None
    ingredient_name: str | None = None
    category: str = "Pantry & Grains"
    base_unit: BaseUnit = "g"
    default_step: float = 50.0
    quantity: float = Field(..., ge=0.0)


class FridgeBulkUpsertRequest(BaseModel):
    items: list[FridgeItemUpsert]


class RecipeIngredientOut(BaseModel):
    ingredient_id: UUID
    ingredient_name: str
    category: str
    base_unit: BaseUnit
    required_qty: float
    fridge_qty: float = 0.0
    missing_qty: float = 0.0


class RecipeOut(BaseModel):
    id: UUID
    author_id: UUID | None = None
    title: str
    cuisine: str
    prep_mins: int
    cook_mins: int
    total_mins: int
    servings: int
    default_meal_tag: str | None = None
    image_url: str | None = None
    source_url: str | None = None
    source_platform: SourcePlatform
    genres: list[str]
    ingredients: list[RecipeIngredientOut] = []
    missing_count: int = 0
    is_saved: bool = False
    created_at: datetime


class GenreCarouselOut(BaseModel):
    genre: str
    recipes: list[RecipeOut]


class NetflixFeedOut(BaseModel):
    user_id: UUID
    carousels: list[GenreCarouselOut]


class CustomRecipeIngredientIn(BaseModel):
    name: str = Field(..., min_length=1, max_length=200)
    quantity: float = Field(..., gt=0.0)
    base_unit: BaseUnit
    category: str = "Pantry & Grains"


class CustomRecipeCreate(BaseModel):
    """Manual 'Create Custom Dish' fallback (SPEC Milestone 4)."""

    user_id: UUID
    title: str = Field(..., min_length=1, max_length=300)
    cuisine: str = "Canadian"
    prep_mins: int = Field(default=10, ge=0)
    cook_mins: int = Field(default=20, ge=0)
    servings: int = Field(default=2, ge=1)
    default_meal_tag: MealTag | None = "Dinner"
    genres: list[str] = []
    ingredients: list[CustomRecipeIngredientIn] = Field(..., min_length=1)


class IngestUrlRequest(BaseModel):
    user_id: UUID
    url: str


class IngestUrlResponse(BaseModel):
    recipe: RecipeOut
    saved_to_cookbook: bool = True
    parser_used: str
    # True when parsing fell back to placeholder data; the client must ask
    # the user to review/edit before trusting the ingredients.
    needs_review: bool = False


class CookbookToggleResponse(BaseModel):
    user_id: UUID
    recipe_id: UUID
    saved: bool


class ScheduleBlockCreate(BaseModel):
    user_id: UUID
    recipe_id: UUID
    scheduled_date: date
    start_hour: float = Field(..., ge=0.0, lt=24.0)
    duration_mins: int | None = Field(default=None, ge=0)
    meal_tag: MealTag | None = None
    is_leftover: bool = False


class ScheduleBlockUpdate(BaseModel):
    scheduled_date: date | None = None
    start_hour: float | None = Field(default=None, ge=0.0, lt=24.0)
    duration_mins: int | None = Field(default=None, ge=0)
    meal_tag: MealTag | None = None
    clear_meal_tag: bool = False
    is_leftover: bool | None = None
    duplicate_as_leftover_date: date | None = None


class ScheduleBlockOut(BaseModel):
    id: UUID
    user_id: UUID
    recipe_id: UUID
    recipe_title: str
    recipe_image_url: str | None = None
    scheduled_date: date
    start_hour: float
    duration_mins: int
    meal_tag: str | None = None
    is_leftover: bool
    is_cooked: bool
    created_at: datetime


class MarkCookedResponse(BaseModel):
    schedule_id: UUID
    is_cooked: bool
    deducted_ingredients: list[dict]


class BasketOptimizeRequest(BaseModel):
    user_id: UUID
    start_date: date
    end_date: date
    store_ids: list[UUID] | None = None
    split_threshold_cad: float = Field(default=5.00, ge=0.0)


class BasketLineItemOut(BaseModel):
    ingredient_id: UUID
    ingredient_name: str
    category: str
    base_unit: BaseUnit
    needed_qty: float
    fridge_qty: float
    missing_qty: float
    store_id: UUID
    store_name: str
    chain_code: str
    product_name: str
    pack_size: float
    packs: int
    unit_price_cad: float
    regular_unit_price_cad: float
    line_total_cad: float
    flyer_savings_cad: float
    is_flyer_deal: bool
    upc: str | None = None


class StoreBasketSummaryOut(BaseModel):
    store_id: UUID
    chain_code: str
    name: str
    address: str
    postal_code: str
    detour_mins: int
    total_cad: float
    flyer_savings_cad: float
    items: list[BasketLineItemOut]
    instacart_payload: dict


class TwoStoreSplitOut(BaseModel):
    recommended: bool
    reason: str
    split_threshold_cad: float
    cheapest_single_store_id: UUID
    cheapest_single_store_name: str
    cheapest_single_store_total_cad: float
    split_total_cad: float
    net_savings_cad: float
    total_flyer_savings_cad: float
    stores: list[StoreBasketSummaryOut]


class BasketOptimizeResponse(BaseModel):
    user_id: UUID
    start_date: date
    end_date: date
    pooled_meals_count: int
    leftover_meals_skipped: int
    cooked_meals_skipped: int
    single_store_rankings: list[StoreBasketSummaryOut]
    two_store_split: TwoStoreSplitOut | None = None


class RestockItemIn(BaseModel):
    ingredient_id: UUID
    pack_size: float = Field(..., gt=0.0)
    packs: int = Field(..., ge=1)


class RestockRequest(BaseModel):
    user_id: UUID
    items: list[RestockItemIn]


class RestockResponse(BaseModel):
    user_id: UUID
    restocked_count: int
    updated_fridge_items: list[FridgeItemOut]
