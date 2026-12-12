package com.mealmap.app.data.remote

import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface MealMapApi {

    @GET("v1/ingredients")
    suspend fun listIngredients(): List<IngredientDto>

    @GET("v1/fridge/{user_id}")
    suspend fun getFridge(@Path("user_id") userId: String): List<FridgeItemDto>

    @POST("v1/fridge/{user_id}/items")
    suspend fun upsertFridgeItems(
        @Path("user_id") userId: String,
        @Body request: FridgeBulkUpsertRequestDto
    ): List<FridgeItemDto>

    @GET("v1/recipes/netflix-feed")
    suspend fun getNetflixFeed(
        @Query("user_id") userId: String,
        @Query("q") query: String? = null
    ): NetflixFeedDto

    @GET("v1/recipes/{recipe_id}")
    suspend fun getRecipeDetail(
        @Path("recipe_id") recipeId: String,
        @Query("user_id") userId: String? = null
    ): RecipeDto

    @POST("v1/recipes/ingest-url")
    suspend fun ingestRecipeUrl(@Body request: IngestUrlRequestDto): IngestUrlResponseDto

    @GET("v1/cookbook/{user_id}")
    suspend fun getCookbook(@Path("user_id") userId: String): List<RecipeDto>

    @POST("v1/cookbook/{user_id}/{recipe_id}")
    suspend fun toggleCookbookRecipe(
        @Path("user_id") userId: String,
        @Path("recipe_id") recipeId: String
    ): CookbookToggleResponseDto

    @GET("v1/schedule/{user_id}")
    suspend fun getSchedule(
        @Path("user_id") userId: String,
        @Query("start_date") startDate: String,
        @Query("end_date") endDate: String
    ): List<ScheduleBlockDto>

    @POST("v1/schedule")
    suspend fun createScheduleBlock(@Body request: ScheduleBlockCreateDto): ScheduleBlockDto

    @PATCH("v1/schedule/{schedule_id}")
    suspend fun updateScheduleBlock(
        @Path("schedule_id") scheduleId: String,
        @Body request: ScheduleBlockUpdateDto
    ): ScheduleBlockDto

    @DELETE("v1/schedule/{schedule_id}")
    suspend fun deleteScheduleBlock(@Path("schedule_id") scheduleId: String)

    @POST("v1/schedule/{schedule_id}/mark-cooked")
    suspend fun markScheduleCooked(@Path("schedule_id") scheduleId: String): MarkCookedResponseDto

    @POST("v1/basket/optimize")
    suspend fun optimizeBasket(@Body request: BasketOptimizeRequestDto): BasketOptimizeResponseDto

    @POST("v1/basket/restock")
    suspend fun restockFridge(@Body request: RestockRequestDto): RestockResponseDto
}
