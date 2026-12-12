from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.database import get_db
from app.models import Recipe, RecipeIngredient, UserCookbook
from app.schemas import CookbookToggleResponse, RecipeOut
from app.services.recipe_mapper import get_user_cookbook_ids, get_user_fridge_map, recipe_to_out

router = APIRouter(tags=["cookbook"])


@router.get("/v1/cookbook/{user_id}", response_model=list[RecipeOut])
def get_cookbook(user_id: UUID, db: Session = Depends(get_db)) -> list[RecipeOut]:
    fridge_map = get_user_fridge_map(db, user_id)
    saved_entries = (
        db.execute(
            select(UserCookbook)
            .where(UserCookbook.user_id == user_id)
            .order_by(UserCookbook.saved_at.desc())
            .options(
                selectinload(UserCookbook.recipe)
                .selectinload(Recipe.recipe_ingredients)
                .selectinload(RecipeIngredient.ingredient)
            )
        )
        .scalars()
        .all()
    )
    saved_ids = {entry.recipe_id for entry in saved_entries}
    return [recipe_to_out(entry.recipe, fridge_map, saved_ids) for entry in saved_entries]


@router.post("/v1/cookbook/{user_id}/{recipe_id}", response_model=CookbookToggleResponse)
def toggle_cookbook_recipe(
    user_id: UUID,
    recipe_id: UUID,
    db: Session = Depends(get_db),
) -> CookbookToggleResponse:
    recipe = db.get(Recipe, recipe_id)
    if recipe is None:
        raise HTTPException(status_code=404, detail="Recipe not found")

    existing = db.execute(
        select(UserCookbook).where(
            UserCookbook.user_id == user_id,
            UserCookbook.recipe_id == recipe_id,
        )
    ).scalar_one_or_none()

    if existing is None:
        db.add(UserCookbook(user_id=user_id, recipe_id=recipe_id))
        saved = True
    else:
        db.delete(existing)
        saved = False

    db.commit()
    return CookbookToggleResponse(user_id=user_id, recipe_id=recipe_id, saved=saved)
