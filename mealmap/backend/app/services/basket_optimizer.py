"""Commute grocery basket optimizer with 0.90 SKU pack rounding and 2-store split math."""

import math
from datetime import date
from itertools import combinations
from urllib.parse import quote_plus
from uuid import UUID

from sqlalchemy import select
from sqlalchemy.orm import Session, selectinload

from app.config import settings
from app.models import (
    GroceryStore,
    Ingredient,
    MealSchedule,
    Recipe,
    RecipeIngredient,
    StoreSKU,
    UserFridgeItem,
)
from app.schemas import (
    BasketLineItemOut,
    BasketOptimizeResponse,
    StoreBasketSummaryOut,
    TwoStoreSplitOut,
)


def compute_packs_needed(missing_qty: float, pack_size: float, tolerance: float = 0.90) -> int:
    """Apply retail package rounding tolerance: max(1, ceil((missing_qty * 0.90) / pack_size))."""
    if missing_qty <= 0.0:
        return 0
    return max(1, math.ceil((missing_qty * tolerance) / pack_size))


def _effective_price(sku: StoreSKU, today: date) -> tuple[float, float, bool]:
    reg = float(sku.regular_price)
    if sku.flyer_price is not None and (sku.flyer_valid_until is None or sku.flyer_valid_until >= today):
        flyer = float(sku.flyer_price)
        if flyer < reg:
            return flyer, reg, True
    return reg, reg, False


def _build_instacart_payload(store: GroceryStore, items: list[BasketLineItemOut]) -> dict:
    item_query = ",".join(f"{it.packs}x {it.product_name}" for it in items)
    return {
        "retailer": store.chain_code,
        "store_name": store.name,
        "postal_code": store.postal_code,
        "deep_link_url": f"https://www.instacart.ca/store/{store.chain_code}/search/{quote_plus(items[0].product_name)}"
        if items
        else f"https://www.instacart.ca/store/{store.chain_code}",
        "items": [
            {
                "product_name": it.product_name,
                "upc": it.upc,
                "quantity": it.packs,
                "unit_price_cad": it.unit_price_cad,
            }
            for it in items
        ],
        "summary_text": item_query,
    }


def _build_line_item(
    ing: Ingredient,
    needed_qty: float,
    fridge_qty: float,
    missing_qty: float,
    store: GroceryStore,
    sku: StoreSKU,
    today: date,
) -> BasketLineItemOut:
    packs = compute_packs_needed(missing_qty, float(sku.pack_size), settings.pack_rounding_tolerance)
    unit_price, reg_price, is_flyer = _effective_price(sku, today)
    line_total = round(packs * unit_price, 2)
    flyer_savings = round(packs * max(0.0, reg_price - unit_price), 2)
    return BasketLineItemOut(
        ingredient_id=ing.id,
        ingredient_name=ing.name,
        category=ing.category,
        base_unit=ing.base_unit,
        needed_qty=round(needed_qty, 3),
        fridge_qty=round(fridge_qty, 3),
        missing_qty=round(missing_qty, 3),
        store_id=store.id,
        store_name=store.name,
        chain_code=store.chain_code,
        product_name=sku.product_name,
        pack_size=float(sku.pack_size),
        packs=packs,
        unit_price_cad=round(unit_price, 2),
        regular_unit_price_cad=round(reg_price, 2),
        line_total_cad=line_total,
        flyer_savings_cad=flyer_savings,
        is_flyer_deal=is_flyer,
        upc=sku.upc,
    )


def _summarize_store_items(store: GroceryStore, items: list[BasketLineItemOut]) -> StoreBasketSummaryOut:
    sorted_items = sorted(items, key=lambda x: (x.category, x.ingredient_name))
    total_cad = round(sum(i.line_total_cad for i in sorted_items), 2)
    flyer_savings = round(sum(i.flyer_savings_cad for i in sorted_items), 2)
    return StoreBasketSummaryOut(
        store_id=store.id,
        chain_code=store.chain_code,
        name=store.name,
        address=store.address,
        postal_code=store.postal_code,
        detour_mins=store.detour_mins,
        total_cad=total_cad,
        flyer_savings_cad=flyer_savings,
        items=sorted_items,
        instacart_payload=_build_instacart_payload(store, sorted_items),
    )


def optimize_basket(
    db: Session,
    user_id: UUID,
    start_date: date,
    end_date: date,
    store_ids: list[UUID] | None = None,
    split_threshold_cad: float = 5.00,
) -> BasketOptimizeResponse:
    today = date.today()

    blocks = (
        db.execute(
            select(MealSchedule)
            .where(
                MealSchedule.user_id == user_id,
                MealSchedule.scheduled_date >= start_date,
                MealSchedule.scheduled_date <= end_date,
            )
            .options(
                selectinload(MealSchedule.recipe)
                .selectinload(Recipe.recipe_ingredients)
                .selectinload(RecipeIngredient.ingredient)
            )
        )
        .scalars()
        .all()
    )

    pooled_meals_count = 0
    leftover_meals_skipped = 0
    cooked_meals_skipped = 0
    needed_by_ing: dict[UUID, float] = {}
    ing_objects: dict[UUID, Ingredient] = {}

    for block in blocks:
        if block.is_cooked:
            cooked_meals_skipped += 1
            continue
        if block.is_leftover:
            leftover_meals_skipped += 1
            continue
        pooled_meals_count += 1
        for ri in block.recipe.recipe_ingredients:
            needed_by_ing[ri.ingredient_id] = needed_by_ing.get(ri.ingredient_id, 0.0) + float(ri.quantity)
            ing_objects[ri.ingredient_id] = ri.ingredient

    fridge_rows = (
        db.execute(select(UserFridgeItem).where(UserFridgeItem.user_id == user_id))
        .scalars()
        .all()
    )
    fridge_map = {row.ingredient_id: float(row.quantity) for row in fridge_rows}

    missing_needs: list[tuple[Ingredient, float, float, float]] = []
    for ing_id, needed_qty in needed_by_ing.items():
        fridge_qty = fridge_map.get(ing_id, 0.0)
        missing_qty = max(0.0, round(needed_qty - fridge_qty, 3))
        if missing_qty > 0.0:
            missing_needs.append((ing_objects[ing_id], needed_qty, fridge_qty, missing_qty))

    store_stmt = select(GroceryStore).options(selectinload(GroceryStore.skus))
    if store_ids:
        store_stmt = store_stmt.where(GroceryStore.id.in_(store_ids))
    stores = list(db.execute(store_stmt).scalars().all())

    if not stores or not missing_needs:
        empty_rankings = [_summarize_store_items(s, []) for s in stores]
        return BasketOptimizeResponse(
            user_id=user_id,
            start_date=start_date,
            end_date=end_date,
            pooled_meals_count=pooled_meals_count,
            leftover_meals_skipped=leftover_meals_skipped,
            cooked_meals_skipped=cooked_meals_skipped,
            single_store_rankings=empty_rankings,
            two_store_split=None,
        )

    store_sku_map: dict[UUID, dict[UUID, StoreSKU]] = {
        s.id: {sku.ingredient_id: sku for sku in s.skus} for s in stores
    }

    # Build line items per store (only include stores that can fulfill all missing ingredients)
    single_rankings: list[StoreBasketSummaryOut] = []
    store_line_lookup: dict[UUID, dict[UUID, BasketLineItemOut]] = {}

    for store in stores:
        skus_for_store = store_sku_map[store.id]
        items: list[BasketLineItemOut] = []
        lookup: dict[UUID, BasketLineItemOut] = {}
        can_fulfill_all = True
        for ing, needed_qty, fridge_qty, missing_qty in missing_needs:
            sku = skus_for_store.get(ing.id)
            if sku is None:
                can_fulfill_all = False
                continue
            line = _build_line_item(ing, needed_qty, fridge_qty, missing_qty, store, sku, today)
            items.append(line)
            lookup[ing.id] = line
        store_line_lookup[store.id] = lookup
        if can_fulfill_all:
            single_rankings.append(_summarize_store_items(store, items))

    single_rankings.sort(key=lambda s: (s.total_cad, -s.flyer_savings_cad, s.detour_mins))

    two_store_split: TwoStoreSplitOut | None = None
    if len(stores) >= 2 and single_rankings:
        cheapest_single = single_rankings[0]
        best_pair_total: float | None = None
        best_pair_summaries: list[StoreBasketSummaryOut] = []

        for store_a, store_b in combinations(stores, 2):
            lookup_a = store_line_lookup[store_a.id]
            lookup_b = store_line_lookup[store_b.id]
            items_a: list[BasketLineItemOut] = []
            items_b: list[BasketLineItemOut] = []
            feasible = True

            for ing, _needed, _fridge, _missing in missing_needs:
                line_a = lookup_a.get(ing.id)
                line_b = lookup_b.get(ing.id)
                if line_a is None and line_b is None:
                    feasible = False
                    break
                if line_a is not None and (line_b is None or line_a.line_total_cad <= line_b.line_total_cad):
                    items_a.append(line_a)
                else:
                    assert line_b is not None
                    items_b.append(line_b)

            if not feasible:
                continue

            pair_total = round(
                sum(i.line_total_cad for i in items_a) + sum(i.line_total_cad for i in items_b), 2
            )
            if best_pair_total is None or pair_total < best_pair_total:
                best_pair_total = pair_total
                pair_summaries = []
                if items_a:
                    pair_summaries.append(_summarize_store_items(store_a, items_a))
                if items_b:
                    pair_summaries.append(_summarize_store_items(store_b, items_b))
                best_pair_summaries = pair_summaries

        if best_pair_total is not None:
            net_savings = round(cheapest_single.total_cad - best_pair_total, 2)
            recommended = net_savings >= round(split_threshold_cad, 2) and len(best_pair_summaries) == 2
            total_flyer_savings = round(sum(s.flyer_savings_cad for s in best_pair_summaries), 2)
            reason = (
                f"Save ${net_savings:.2f} CAD by splitting across 2 stores (meets ${split_threshold_cad:.2f} threshold)."
                if recommended
                else f"Savings of ${net_savings:.2f} CAD is below your ${split_threshold_cad:.2f} CAD split threshold; single store recommended."
            )
            two_store_split = TwoStoreSplitOut(
                recommended=recommended,
                reason=reason,
                split_threshold_cad=round(split_threshold_cad, 2),
                cheapest_single_store_id=cheapest_single.store_id,
                cheapest_single_store_name=cheapest_single.name,
                cheapest_single_store_total_cad=cheapest_single.total_cad,
                split_total_cad=best_pair_total,
                net_savings_cad=net_savings,
                total_flyer_savings_cad=total_flyer_savings,
                stores=best_pair_summaries,
            )

    return BasketOptimizeResponse(
        user_id=user_id,
        start_date=start_date,
        end_date=end_date,
        pooled_meals_count=pooled_meals_count,
        leftover_meals_skipped=leftover_meals_skipped,
        cooked_meals_skipped=cooked_meals_skipped,
        single_store_rankings=single_rankings,
        two_store_split=two_store_split,
    )
