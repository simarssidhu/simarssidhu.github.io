package com.mealmap.app.data.remote

import com.google.gson.annotations.SerializedName

data class IngredientDto(
    val id: String,
    val name: String,
    val category: String,
    @SerializedName("base_unit") val baseUnit: String,
    @SerializedName("default_step") val defaultStep: Double
)

data class FridgeItemDto(
    val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("ingredient_id") val ingredientId: String,
    @SerializedName("ingredient_name") val ingredientName: String,
    val category: String,
    @SerializedName("base_unit") val baseUnit: String,
    @SerializedName("default_step") val defaultStep: Double,
    val quantity: Double,
    @SerializedName("updated_at") val updatedAt: String
)

data class FridgeItemUpsertDto(
    @SerializedName("ingredient_id") val ingredientId: String? = null,
    @SerializedName("ingredient_name") val ingredientName: String? = null,
    val category: String = "Pantry & Grains",
    @SerializedName("base_unit") val baseUnit: String = "g",
    @SerializedName("default_step") val defaultStep: Double = 50.0,
    val quantity: Double
)

data class FridgeBulkUpsertRequestDto(
    val items: List<FridgeItemUpsertDto>
)

data class RecipeIngredientDto(
    @SerializedName("ingredient_id") val ingredientId: String,
    @SerializedName("ingredient_name") val ingredientName: String,
    val category: String,
    @SerializedName("base_unit") val baseUnit: String,
    @SerializedName("required_qty") val requiredQty: Double,
    @SerializedName("fridge_qty") val fridgeQty: Double,
    @SerializedName("missing_qty") val missingQty: Double
)

data class RecipeDto(
    val id: String,
    @SerializedName("author_id") val authorId: String? = null,
    val title: String,
    val cuisine: String,
    @SerializedName("prep_mins") val prepMins: Int,
    @SerializedName("cook_mins") val cookMins: Int,
    @SerializedName("total_mins") val totalMins: Int,
    val servings: Int,
    @SerializedName("default_meal_tag") val defaultMealTag: String? = null,
    @SerializedName("image_url") val imageUrl: String? = null,
    @SerializedName("source_url") val sourceUrl: String? = null,
    @SerializedName("source_platform") val sourcePlatform: String,
    val genres: List<String>,
    val ingredients: List<RecipeIngredientDto> = emptyList(),
    @SerializedName("missing_count") val missingCount: Int = 0,
    @SerializedName("is_saved") val isSaved: Boolean = false,
    @SerializedName("created_at") val createdAt: String
)

data class GenreCarouselDto(
    val genre: String,
    val recipes: List<RecipeDto>
)

data class NetflixFeedDto(
    @SerializedName("user_id") val userId: String,
    val carousels: List<GenreCarouselDto>
)

data class IngestUrlRequestDto(
    @SerializedName("user_id") val userId: String,
    val url: String
)

data class IngestUrlResponseDto(
    val recipe: RecipeDto,
    @SerializedName("saved_to_cookbook") val savedToCookbook: Boolean,
    @SerializedName("parser_used") val parserUsed: String,
    @SerializedName("needs_review") val needsReview: Boolean = false
)

data class CookbookToggleResponseDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("recipe_id") val recipeId: String,
    val saved: Boolean
)

data class ScheduleBlockCreateDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("recipe_id") val recipeId: String,
    @SerializedName("scheduled_date") val scheduledDate: String,
    @SerializedName("start_hour") val startHour: Double,
    @SerializedName("duration_mins") val durationMins: Int? = null,
    @SerializedName("meal_tag") val mealTag: String? = null,
    @SerializedName("is_leftover") val isLeftover: Boolean = false
)

data class ScheduleBlockUpdateDto(
    @SerializedName("scheduled_date") val scheduledDate: String? = null,
    @SerializedName("start_hour") val startHour: Double? = null,
    @SerializedName("duration_mins") val durationMins: Int? = null,
    @SerializedName("meal_tag") val mealTag: String? = null,
    @SerializedName("clear_meal_tag") val clearMealTag: Boolean = false,
    @SerializedName("is_leftover") val isLeftover: Boolean? = null,
    @SerializedName("duplicate_as_leftover_date") val duplicateAsLeftoverDate: String? = null
)

data class ScheduleBlockDto(
    val id: String,
    @SerializedName("user_id") val userId: String,
    @SerializedName("recipe_id") val recipeId: String,
    @SerializedName("recipe_title") val recipeTitle: String,
    @SerializedName("recipe_image_url") val recipeImageUrl: String? = null,
    @SerializedName("scheduled_date") val scheduledDate: String,
    @SerializedName("start_hour") val startHour: Double,
    @SerializedName("duration_mins") val durationMins: Int,
    @SerializedName("meal_tag") val mealTag: String? = null,
    @SerializedName("is_leftover") val isLeftover: Boolean,
    @SerializedName("is_cooked") val isCooked: Boolean,
    @SerializedName("created_at") val createdAt: String
)

data class MarkCookedResponseDto(
    @SerializedName("schedule_id") val scheduleId: String,
    @SerializedName("is_cooked") val isCooked: Boolean
)

data class BasketOptimizeRequestDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("store_ids") val storeIds: List<String>? = null,
    @SerializedName("split_threshold_cad") val splitThresholdCad: Double = 5.00
)

data class BasketLineItemDto(
    @SerializedName("ingredient_id") val ingredientId: String,
    @SerializedName("ingredient_name") val ingredientName: String,
    val category: String,
    @SerializedName("base_unit") val baseUnit: String,
    @SerializedName("needed_qty") val neededQty: Double,
    @SerializedName("fridge_qty") val fridgeQty: Double,
    @SerializedName("missing_qty") val missingQty: Double,
    @SerializedName("store_id") val storeId: String,
    @SerializedName("store_name") val storeName: String,
    @SerializedName("chain_code") val chainCode: String,
    @SerializedName("product_name") val productName: String,
    @SerializedName("pack_size") val packSize: Double,
    val packs: Int,
    @SerializedName("unit_price_cad") val unitPriceCad: Double,
    @SerializedName("regular_unit_price_cad") val regularUnitPriceCad: Double,
    @SerializedName("line_total_cad") val lineTotalCad: Double,
    @SerializedName("flyer_savings_cad") val flyerSavingsCad: Double,
    @SerializedName("is_flyer_deal") val isFlyerDeal: Boolean,
    val upc: String? = null
)

data class StoreBasketSummaryDto(
    @SerializedName("store_id") val storeId: String,
    @SerializedName("chain_code") val chainCode: String,
    val name: String,
    val address: String,
    @SerializedName("postal_code") val postalCode: String,
    @SerializedName("detour_mins") val detourMins: Int,
    @SerializedName("total_cad") val totalCad: Double,
    @SerializedName("flyer_savings_cad") val flyerSavingsCad: Double,
    val items: List<BasketLineItemDto>
)

data class TwoStoreSplitDto(
    val recommended: Boolean,
    val reason: String,
    @SerializedName("split_threshold_cad") val splitThresholdCad: Double,
    @SerializedName("cheapest_single_store_id") val cheapestSingleStoreId: String,
    @SerializedName("cheapest_single_store_name") val cheapestSingleStoreName: String,
    @SerializedName("cheapest_single_store_total_cad") val cheapestSingleStoreTotalCad: Double,
    @SerializedName("split_total_cad") val splitTotalCad: Double,
    @SerializedName("net_savings_cad") val netSavingsCad: Double,
    @SerializedName("total_flyer_savings_cad") val totalFlyerSavingsCad: Double,
    val stores: List<StoreBasketSummaryDto>
)

data class BasketOptimizeResponseDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("start_date") val startDate: String,
    @SerializedName("end_date") val endDate: String,
    @SerializedName("pooled_meals_count") val pooledMealsCount: Int,
    @SerializedName("leftover_meals_skipped") val leftoverMealsSkipped: Int,
    @SerializedName("cooked_meals_skipped") val cookedMealsSkipped: Int,
    @SerializedName("single_store_rankings") val singleStoreRankings: List<StoreBasketSummaryDto>,
    @SerializedName("two_store_split") val twoStoreSplit: TwoStoreSplitDto? = null
)

data class RestockItemDto(
    @SerializedName("ingredient_id") val ingredientId: String,
    @SerializedName("pack_size") val packSize: Double,
    val packs: Int
)

data class RestockRequestDto(
    @SerializedName("user_id") val userId: String,
    val items: List<RestockItemDto>
)

data class RestockResponseDto(
    @SerializedName("user_id") val userId: String,
    @SerializedName("restocked_count") val restockedCount: Int,
    @SerializedName("updated_fridge_items") val updatedFridgeItems: List<FridgeItemDto>
)
