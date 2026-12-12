from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.database import get_db
from app.models import Ingredient, UserFridgeItem
from app.schemas import FridgeBulkUpsertRequest, FridgeItemOut, IngredientOut

router = APIRouter(tags=["fridge"])


def _to_fridge_out(item: UserFridgeItem) -> FridgeItemOut:
    return FridgeItemOut(
        id=item.id,
        user_id=item.user_id,
        ingredient_id=item.ingredient_id,
        ingredient_name=item.ingredient.name,
        category=item.ingredient.category,
        base_unit=item.ingredient.base_unit,
        default_step=item.ingredient.default_step,
        quantity=float(item.quantity),
        updated_at=item.updated_at,
    )


@router.get("/v1/ingredients", response_model=list[IngredientOut])
def list_ingredients(db: Session = Depends(get_db)) -> list[IngredientOut]:
    rows = db.execute(select(Ingredient).order_by(Ingredient.category, Ingredient.name)).scalars().all()
    return [IngredientOut.model_validate(row) for row in rows]


@router.get("/v1/fridge/{user_id}", response_model=list[FridgeItemOut])
def get_fridge(user_id: UUID, db: Session = Depends(get_db)) -> list[FridgeItemOut]:
    rows = (
        db.execute(
            select(UserFridgeItem)
            .where(UserFridgeItem.user_id == user_id)
            .options(selectinload(UserFridgeItem.ingredient))
        )
        .scalars()
        .all()
    )
    rows.sort(key=lambda r: (r.ingredient.category, r.ingredient.name))
    return [_to_fridge_out(r) for r in rows]


@router.post("/v1/fridge/{user_id}/items", response_model=list[FridgeItemOut])
def upsert_fridge_items(
    user_id: UUID,
    payload: FridgeBulkUpsertRequest,
    db: Session = Depends(get_db),
) -> list[FridgeItemOut]:
    for entry in payload.items:
        ingredient: Ingredient | None = None
        if entry.ingredient_id is not None:
            ingredient = db.get(Ingredient, entry.ingredient_id)
            if ingredient is None:
                raise HTTPException(status_code=404, detail=f"Ingredient {entry.ingredient_id} not found")
        elif entry.ingredient_name:
            name_clean = entry.ingredient_name.strip()
            ingredient = db.execute(
                select(Ingredient).where(Ingredient.name.ilike(name_clean))
            ).scalar_one_or_none()
            if ingredient is None:
                ingredient = Ingredient(
                    name=name_clean,
                    category=entry.category,
                    base_unit=entry.base_unit,
                    default_step=entry.default_step,
                )
                db.add(ingredient)
                db.flush()
        else:
            raise HTTPException(
                status_code=422,
                detail="Each item must provide either ingredient_id or ingredient_name",
            )

        existing = db.execute(
            select(UserFridgeItem).where(
                UserFridgeItem.user_id == user_id,
                UserFridgeItem.ingredient_id == ingredient.id,
            )
        ).scalar_one_or_none()

        if existing is None:
            db.add(
                UserFridgeItem(
                    user_id=user_id,
                    ingredient_id=ingredient.id,
                    quantity=max(0.0, float(entry.quantity)),
                )
            )
        else:
            existing.quantity = max(0.0, float(entry.quantity))

    db.commit()
    return get_fridge(user_id=user_id, db=db)
