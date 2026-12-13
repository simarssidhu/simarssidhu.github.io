from fastapi import APIRouter, Depends, HTTPException
from sqlalchemy import select
from sqlalchemy.orm import Session

from app.database import get_db
from app.models import GroceryStore, Ingredient, UserFridgeItem
from app.routers.fridge import get_fridge
from app.schemas import BasketOptimizeRequest, BasketOptimizeResponse, RestockRequest, RestockResponse
from app.config import settings
from app.services.basket_optimizer import optimize_basket
from app.services.flipp_sync import sync_flyer_prices

router = APIRouter(tags=["basket"])


@router.get("/v1/stores")
def list_stores(db: Session = Depends(get_db)) -> list[dict]:
    stores = db.execute(select(GroceryStore).order_by(GroceryStore.detour_mins)).scalars().all()
    return [
        {
            "id": str(s.id),
            "chain_code": s.chain_code,
            "name": s.name,
            "address": s.address,
            "postal_code": s.postal_code,
            "lat": s.lat,
            "lng": s.lng,
            "detour_mins": s.detour_mins,
        }
        for s in stores
    ]


@router.post("/v1/basket/optimize", response_model=BasketOptimizeResponse)
def optimize_grocery_basket(
    payload: BasketOptimizeRequest,
    db: Session = Depends(get_db),
) -> BasketOptimizeResponse:
    return optimize_basket(
        db=db,
        user_id=payload.user_id,
        start_date=payload.start_date,
        end_date=payload.end_date,
        store_ids=payload.store_ids,
        split_threshold_cad=payload.split_threshold_cad,
    )


@router.post("/v1/basket/restock", response_model=RestockResponse)
def restock_fridge_from_basket(
    payload: RestockRequest,
    db: Session = Depends(get_db),
) -> RestockResponse:
    for item in payload.items:
        ing = db.get(Ingredient, item.ingredient_id)
        if ing is None:
            raise HTTPException(status_code=404, detail=f"Ingredient {item.ingredient_id} not found")

        added_qty = round(float(item.pack_size) * item.packs, 3)
        existing = db.execute(
            select(UserFridgeItem).where(
                UserFridgeItem.user_id == payload.user_id,
                UserFridgeItem.ingredient_id == item.ingredient_id,
            )
        ).scalar_one_or_none()

        if existing is None:
            db.add(
                UserFridgeItem(
                    user_id=payload.user_id,
                    ingredient_id=item.ingredient_id,
                    quantity=added_qty,
                )
            )
        else:
            existing.quantity = round(float(existing.quantity) + added_qty, 3)

    db.commit()
    updated = get_fridge(user_id=payload.user_id, db=db)
    return RestockResponse(
        user_id=payload.user_id,
        restocked_count=len(payload.items),
        updated_fridge_items=updated,
    )


@router.api_route("/v1/stores/sync-flyer-prices", methods=["GET", "POST"])
def sync_store_flyer_prices(postal_code: str | None = None, db: Session = Depends(get_db)) -> dict:
    """Refresh flyer prices from Flipp for the given (or configured) postal code."""
    report = sync_flyer_prices(db, postal_code or settings.flipp_postal_code)
    return {
        "postal_code": report.postal_code,
        "ingredients_searched": report.ingredients_searched,
        "skus_updated": report.skus_updated,
        "updates": report.updates,
        "errors": report.errors,
    }
