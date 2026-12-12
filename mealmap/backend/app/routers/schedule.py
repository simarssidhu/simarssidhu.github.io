from datetime import date
from uuid import UUID

from fastapi import APIRouter, Depends, HTTPException, Query
from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.database import get_db
from app.models import MealSchedule, Recipe, RecipeIngredient, UserFridgeItem
from app.schemas import (
    MarkCookedResponse,
    ScheduleBlockCreate,
    ScheduleBlockOut,
    ScheduleBlockUpdate,
)

router = APIRouter(tags=["schedule"])


def _to_schedule_out(block: MealSchedule) -> ScheduleBlockOut:
    return ScheduleBlockOut(
        id=block.id,
        user_id=block.user_id,
        recipe_id=block.recipe_id,
        recipe_title=block.recipe.title,
        recipe_image_url=block.recipe.image_url,
        scheduled_date=block.scheduled_date,
        start_hour=float(block.start_hour),
        duration_mins=block.duration_mins,
        meal_tag=block.meal_tag,
        is_leftover=block.is_leftover,
        is_cooked=block.is_cooked,
        created_at=block.created_at,
    )


def _load_block(db: Session, schedule_id: UUID) -> MealSchedule:
    block = (
        db.execute(
            select(MealSchedule)
            .where(MealSchedule.id == schedule_id)
            .options(selectinload(MealSchedule.recipe))
        )
        .scalar_one_or_none()
    )
    if block is None:
        raise HTTPException(status_code=404, detail="Schedule block not found")
    return block


@router.get("/v1/schedule/{user_id}", response_model=list[ScheduleBlockOut])
def get_schedule(
    user_id: UUID,
    start_date: date = Query(...),
    end_date: date = Query(...),
    db: Session = Depends(get_db),
) -> list[ScheduleBlockOut]:
    rows = (
        db.execute(
            select(MealSchedule)
            .where(
                MealSchedule.user_id == user_id,
                MealSchedule.scheduled_date >= start_date,
                MealSchedule.scheduled_date <= end_date,
            )
            .options(selectinload(MealSchedule.recipe))
            .order_by(MealSchedule.scheduled_date, MealSchedule.start_hour)
        )
        .scalars()
        .all()
    )
    return [_to_schedule_out(r) for r in rows]


@router.post("/v1/schedule", response_model=ScheduleBlockOut, status_code=201)
def create_schedule_block(
    payload: ScheduleBlockCreate,
    db: Session = Depends(get_db),
) -> ScheduleBlockOut:
    recipe = db.get(Recipe, payload.recipe_id)
    if recipe is None:
        raise HTTPException(status_code=404, detail="Recipe not found")

    if payload.is_leftover:
        duration = 0
    elif payload.duration_mins is not None:
        duration = payload.duration_mins
    else:
        duration = max(15, recipe.prep_mins + recipe.cook_mins)

    block = MealSchedule(
        user_id=payload.user_id,
        recipe_id=payload.recipe_id,
        scheduled_date=payload.scheduled_date,
        start_hour=payload.start_hour,
        duration_mins=duration,
        meal_tag=payload.meal_tag if payload.meal_tag is not None else recipe.default_meal_tag,
        is_leftover=payload.is_leftover,
        is_cooked=False,
    )
    db.add(block)
    db.commit()
    return _to_schedule_out(_load_block(db, block.id))


@router.patch("/v1/schedule/{schedule_id}", response_model=ScheduleBlockOut)
def update_schedule_block(
    schedule_id: UUID,
    payload: ScheduleBlockUpdate,
    db: Session = Depends(get_db),
) -> ScheduleBlockOut:
    block = _load_block(db, schedule_id)

    if payload.duplicate_as_leftover_date is not None:
        leftover_block = MealSchedule(
            user_id=block.user_id,
            recipe_id=block.recipe_id,
            scheduled_date=payload.duplicate_as_leftover_date,
            start_hour=payload.start_hour if payload.start_hour is not None else block.start_hour,
            duration_mins=0,
            meal_tag=payload.meal_tag if payload.meal_tag is not None else block.meal_tag,
            is_leftover=True,
            is_cooked=False,
        )
        db.add(leftover_block)
        db.commit()
        return _to_schedule_out(_load_block(db, leftover_block.id))

    if payload.scheduled_date is not None:
        block.scheduled_date = payload.scheduled_date
    if payload.start_hour is not None:
        block.start_hour = payload.start_hour
    if payload.clear_meal_tag:
        block.meal_tag = None
    elif payload.meal_tag is not None:
        block.meal_tag = payload.meal_tag
    if payload.is_leftover is not None:
        block.is_leftover = payload.is_leftover
        if payload.is_leftover:
            block.duration_mins = 0
    if payload.duration_mins is not None and not block.is_leftover:
        block.duration_mins = payload.duration_mins

    db.commit()
    return _to_schedule_out(_load_block(db, block.id))


@router.delete("/v1/schedule/{schedule_id}")
def delete_schedule_block(schedule_id: UUID, db: Session = Depends(get_db)) -> dict:
    block = db.get(MealSchedule, schedule_id)
    if block is None:
        raise HTTPException(status_code=404, detail="Schedule block not found")
    db.delete(block)
    db.commit()
    return {"deleted": True, "id": str(schedule_id)}


@router.post("/v1/schedule/{schedule_id}/mark-cooked", response_model=MarkCookedResponse)
def mark_schedule_cooked(schedule_id: UUID, db: Session = Depends(get_db)) -> MarkCookedResponse:
    block = (
        db.execute(
            select(MealSchedule)
            .where(MealSchedule.id == schedule_id)
            .options(
                selectinload(MealSchedule.recipe)
                .selectinload(Recipe.recipe_ingredients)
                .selectinload(RecipeIngredient.ingredient)
            )
        )
        .scalar_one_or_none()
    )
    if block is None:
        raise HTTPException(status_code=404, detail="Schedule block not found")

    deducted: list[dict] = []
    if not block.is_cooked and not block.is_leftover:
        fridge_rows = (
            db.execute(
                select(UserFridgeItem).where(UserFridgeItem.user_id == block.user_id)
            )
            .scalars()
            .all()
        )
        fridge_by_ing = {row.ingredient_id: row for row in fridge_rows}

        for ri in block.recipe.recipe_ingredients:
            fridge_item = fridge_by_ing.get(ri.ingredient_id)
            if fridge_item is not None and fridge_item.quantity > 0.0:
                before = float(fridge_item.quantity)
                after = max(0.0, round(before - float(ri.quantity), 3))
                fridge_item.quantity = after
                deducted.append(
                    {
                        "ingredient_id": str(ri.ingredient_id),
                        "ingredient_name": ri.ingredient.name,
                        "deducted_qty": round(before - after, 3),
                        "remaining_qty": after,
                        "base_unit": ri.ingredient.base_unit,
                    }
                )

    block.is_cooked = True
    db.commit()
    return MarkCookedResponse(
        schedule_id=block.id,
        is_cooked=True,
        deducted_ingredients=deducted,
    )
