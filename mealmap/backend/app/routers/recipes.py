from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.database import get_db
from app.models import Ingredient, Recipe, RecipeIngredient, UserCookbook
from app.schemas import (
    CustomRecipeCreate,
    GenreCarouselOut,
    IngestUrlRequest,
    IngestUrlResponse,
    NetflixFeedOut,
    RecipeOut,
)
from app.services.recipe_mapper import (
    get_user_cookbook_ids,
    get_user_fridge_map,
    load_recipes_with_ingredients,
    recipe_to_out,
)
from app.services.url_ingestor import ingest_url_to_db

router = APIRouter(tags=["recipes"])

CANONICAL_GENRE_ORDER = [
    "Trending on Social",
    "Under 20-Min Weeknight",
    "Comfort & Curries",
    "Healthy & Fresh",
    "Quick Breakfasts",
]


@router.get("/v1/recipes/netflix-feed", response_model=NetflixFeedOut)
def get_netflix_feed(
    user_id: UUID = Query(...),
    q: str | None = Query(default=None),
    db: Session = Depends(get_db),
) -> NetflixFeedOut:
    fridge_map = get_user_fridge_map(db, user_id)
    saved_ids = get_user_cookbook_ids(db, user_id)
    recipes = load_recipes_with_ingredients(db)

    if q:
        needle = q.strip().lower()
        recipes = [
            r
            for r in recipes
            if needle in r.title.lower()
            or needle in r.cuisine.lower()
            or any(needle in g.lower() for g in (r.genres or []))
        ]

    mapped = [recipe_to_out(r, fridge_map, saved_ids) for r in recipes]

    carousels: list[GenreCarouselOut] = []

    cook_tonight = [r for r in mapped if r.missing_count == 0]
    carousels.append(GenreCarouselOut(genre="Cook Tonight (0 Missing)", recipes=cook_tonight))

    genre_buckets: dict[str, list[RecipeOut]] = {}
    for rec in mapped:
        for genre in rec.genres:
            genre_buckets.setdefault(genre, []).append(rec)

    seen_genres: set[str] = set()
    for genre in CANONICAL_GENRE_ORDER:
        if genre in genre_buckets:
            carousels.append(GenreCarouselOut(genre=genre, recipes=genre_buckets[genre]))
            seen_genres.add(genre)

    for genre, items in genre_buckets.items():
        if genre not in seen_genres:
            carousels.append(GenreCarouselOut(genre=genre, recipes=items))

    return NetflixFeedOut(user_id=user_id, carousels=carousels)


@router.get("/v1/recipes/{recipe_id}", response_model=RecipeOut)
def get_recipe_detail(
    recipe_id: UUID,
    user_id: UUID | None = Query(default=None),
    db: Session = Depends(get_db),
) -> RecipeOut:
    recipe = (
        db.execute(
            select(Recipe)
            .where(Recipe.id == recipe_id)
            .options(selectinload(Recipe.recipe_ingredients).selectinload(RecipeIngredient.ingredient))
        )
        .scalar_one_or_none()
    )
    if recipe is None:
        raise HTTPException(status_code=404, detail="Recipe not found")

    fridge_map = get_user_fridge_map(db, user_id) if user_id else {}
    saved_ids = get_user_cookbook_ids(db, user_id) if user_id else set()
    return recipe_to_out(recipe, fridge_map, saved_ids)


@router.post("/v1/recipes/ingest-url", response_model=IngestUrlResponse)
def ingest_recipe_url(payload: IngestUrlRequest, db: Session = Depends(get_db)) -> IngestUrlResponse:
    recipe, parser_used = ingest_url_to_db(db, payload.user_id, payload.url)
    loaded = (
        db.execute(
            select(Recipe)
            .where(Recipe.id == recipe.id)
            .options(selectinload(Recipe.recipe_ingredients).selectinload(RecipeIngredient.ingredient))
        )
        .scalar_one()
    )
    fridge_map = get_user_fridge_map(db, payload.user_id)
    saved_ids = get_user_cookbook_ids(db, payload.user_id)
    return IngestUrlResponse(
        recipe=recipe_to_out(loaded, fridge_map, saved_ids),
        saved_to_cookbook=True,
        parser_used=parser_used,
        needs_review=parser_used == "deterministic_fallback",
    )


@router.post("/v1/recipes/custom", response_model=RecipeOut, status_code=201)
def create_custom_recipe(payload: CustomRecipeCreate, db: Session = Depends(get_db)) -> RecipeOut:
    """Create a manual dish and save it to the creator's cookbook."""
    recipe = Recipe(
        author_id=payload.user_id,
        title=payload.title.strip(),
        cuisine=payload.cuisine.strip() or "Canadian",
        prep_mins=payload.prep_mins,
        cook_mins=payload.cook_mins,
        servings=payload.servings,
        default_meal_tag=payload.default_meal_tag,
        image_url=None,
        source_url=None,
        source_platform="manual",
        genres=payload.genres or ["My Custom Dishes"],
    )
    db.add(recipe)
    db.flush()

    seen: set = set()
    for line in payload.ingredients:
        name = line.name.strip()
        ingredient = db.execute(
            select(Ingredient).where(Ingredient.name.ilike(name))
        ).scalar_one_or_none()
        if ingredient is None:
            ingredient = Ingredient(
                name=name,
                category=line.category,
                base_unit=line.base_unit,
                default_step=1.0 if line.base_unit == "each" else 25.0,
            )
            db.add(ingredient)
            db.flush()
        if ingredient.id in seen:
            continue
        seen.add(ingredient.id)
        db.add(RecipeIngredient(recipe_id=recipe.id, ingredient_id=ingredient.id, quantity=line.quantity))

    db.add(UserCookbook(user_id=payload.user_id, recipe_id=recipe.id))
    db.commit()

    loaded = (
        db.execute(
            select(Recipe)
            .where(Recipe.id == recipe.id)
            .options(selectinload(Recipe.recipe_ingredients).selectinload(RecipeIngredient.ingredient))
        )
        .scalar_one()
    )
    return recipe_to_out(loaded, get_user_fridge_map(db, payload.user_id), {recipe.id})
