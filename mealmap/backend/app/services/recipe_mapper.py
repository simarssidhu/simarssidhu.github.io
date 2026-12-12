from uuid import UUID

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.models import Recipe, RecipeIngredient, UserCookbook, UserFridgeItem
from app.schemas import RecipeIngredientOut, RecipeOut


def get_user_fridge_map(db: Session, user_id: UUID) -> dict[UUID, float]:
    rows = db.execute(
        select(UserFridgeItem).where(UserFridgeItem.user_id == user_id)
    ).scalars().all()
    return {row.ingredient_id: float(row.quantity) for row in rows}


def get_user_cookbook_ids(db: Session, user_id: UUID) -> set[UUID]:
    rows = db.execute(
        select(UserCookbook.recipe_id).where(UserCookbook.user_id == user_id)
    ).scalars().all()
    return set(rows)


def recipe_to_out(
    recipe: Recipe,
    fridge_map: dict[UUID, float],
    saved_recipe_ids: set[UUID],
) -> RecipeOut:
    ingredients_out: list[RecipeIngredientOut] = []
    missing_count = 0

    for ri in recipe.recipe_ingredients:
        ing = ri.ingredient
        fridge_qty = fridge_map.get(ri.ingredient_id, 0.0)
        missing_qty = max(0.0, round(float(ri.quantity) - fridge_qty, 3))
        if missing_qty > 0.0:
            missing_count += 1
        ingredients_out.append(
            RecipeIngredientOut(
                ingredient_id=ing.id,
                ingredient_name=ing.name,
                category=ing.category,
                base_unit=ing.base_unit,
                required_qty=float(ri.quantity),
                fridge_qty=fridge_qty,
                missing_qty=missing_qty,
            )
        )

    return RecipeOut(
        id=recipe.id,
        author_id=recipe.author_id,
        title=recipe.title,
        cuisine=recipe.cuisine,
        prep_mins=recipe.prep_mins,
        cook_mins=recipe.cook_mins,
        total_mins=recipe.prep_mins + recipe.cook_mins,
        servings=recipe.servings,
        default_meal_tag=recipe.default_meal_tag,
        image_url=recipe.image_url,
        source_url=recipe.source_url,
        source_platform=recipe.source_platform,
        genres=list(recipe.genres or []),
        ingredients=ingredients_out,
        missing_count=missing_count,
        is_saved=recipe.id in saved_recipe_ids,
        created_at=recipe.created_at,
    )


def load_recipes_with_ingredients(db: Session) -> list[Recipe]:
    stmt = select(Recipe).options(
        selectinload(Recipe.recipe_ingredients).selectinload(RecipeIngredient.ingredient)
    )
    return list(db.execute(stmt).scalars().all())
