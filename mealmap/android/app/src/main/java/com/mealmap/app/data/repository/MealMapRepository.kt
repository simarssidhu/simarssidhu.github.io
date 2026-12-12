package com.mealmap.app.data.repository

import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mealmap.app.BuildConfig
import com.mealmap.app.data.local.FridgeDao
import com.mealmap.app.data.local.FridgeItemEntity
import com.mealmap.app.data.local.RecipeDao
import com.mealmap.app.data.local.RecipeEntity
import com.mealmap.app.data.local.ScheduleBlockEntity
import com.mealmap.app.data.local.ScheduleDao
import com.mealmap.app.data.remote.BasketOptimizeRequestDto
import com.mealmap.app.data.remote.BasketOptimizeResponseDto
import com.mealmap.app.data.remote.FridgeBulkUpsertRequestDto
import com.mealmap.app.data.remote.FridgeItemDto
import com.mealmap.app.data.remote.FridgeItemUpsertDto
import com.mealmap.app.data.remote.IngestUrlRequestDto
import com.mealmap.app.data.remote.IngestUrlResponseDto
import com.mealmap.app.data.remote.MealMapApi
import com.mealmap.app.data.remote.NetflixFeedDto
import com.mealmap.app.data.remote.RecipeDto
import com.mealmap.app.data.remote.RecipeIngredientDto
import com.mealmap.app.data.remote.RestockItemDto
import com.mealmap.app.data.remote.RestockRequestDto
import com.mealmap.app.data.remote.RestockResponseDto
import com.mealmap.app.data.remote.ScheduleBlockCreateDto
import com.mealmap.app.data.remote.ScheduleBlockDto
import com.mealmap.app.data.remote.ScheduleBlockUpdateDto
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class MealMapRepository @Inject constructor(
    private val api: MealMapApi,
    private val fridgeDao: FridgeDao,
    private val recipeDao: RecipeDao,
    private val scheduleDao: ScheduleDao,
    private val gson: Gson
) {
    val defaultUserId: String = BuildConfig.DEMO_USER_ID

    fun observeFridge(): Flow<List<FridgeItemEntity>> = fridgeDao.observeAll()

    fun observeCookbook(): Flow<List<RecipeDto>> = recipeDao.observeSaved().map { list ->
        list.map { it.toDto(gson) }
    }

    fun observeSchedule(startDate: String, endDate: String): Flow<List<ScheduleBlockEntity>> =
        scheduleDao.observeRange(startDate, endDate)

    suspend fun refreshFridge(userId: String = defaultUserId): List<FridgeItemDto> {
        val remote = api.getFridge(userId)
        fridgeDao.replaceAll(remote.map { it.toEntity() })
        return remote
    }

    suspend fun upsertFridgeItems(
        items: List<FridgeItemUpsertDto>,
        userId: String = defaultUserId
    ): List<FridgeItemDto> {
        val remote = api.upsertFridgeItems(userId, FridgeBulkUpsertRequestDto(items))
        fridgeDao.replaceAll(remote.map { it.toEntity() })
        return remote
    }

    suspend fun getNetflixFeed(userId: String = defaultUserId, query: String? = null): NetflixFeedDto {
        val feed = api.getNetflixFeed(userId, query)
        val distinctRecipes = feed.carousels.flatMap { it.recipes }.distinctBy { it.id }
        recipeDao.upsertAll(distinctRecipes.map { it.toEntity(gson) })
        return feed
    }

    suspend fun refreshCookbook(userId: String = defaultUserId): List<RecipeDto> {
        val remote = api.getCookbook(userId)
        recipeDao.upsertAll(remote.map { it.toEntity(gson) })
        return remote
    }

    suspend fun toggleCookbook(recipeId: String, userId: String = defaultUserId): Boolean {
        val res = api.toggleCookbookRecipe(userId, recipeId)
        refreshCookbook(userId)
        return res.saved
    }

    suspend fun ingestRecipeUrl(url: String, userId: String = defaultUserId): IngestUrlResponseDto {
        val res = api.ingestRecipeUrl(IngestUrlRequestDto(userId = userId, url = url))
        recipeDao.upsert(res.recipe.toEntity(gson))
        return res
    }

    suspend fun refreshSchedule(
        startDate: String,
        endDate: String,
        userId: String = defaultUserId
    ): List<ScheduleBlockDto> {
        val remote = api.getSchedule(userId, startDate, endDate)
        scheduleDao.replaceRange(startDate, endDate, remote.map { it.toEntity() })
        return remote
    }

    suspend fun createScheduleBlock(request: ScheduleBlockCreateDto): ScheduleBlockDto {
        val created = api.createScheduleBlock(request)
        scheduleDao.upsertAll(listOf(created.toEntity()))
        return created
    }

    suspend fun updateScheduleBlock(id: String, request: ScheduleBlockUpdateDto): ScheduleBlockDto {
        val updated = api.updateScheduleBlock(id, request)
        scheduleDao.upsertAll(listOf(updated.toEntity()))
        return updated
    }

    suspend fun deleteScheduleBlock(id: String) {
        api.deleteScheduleBlock(id)
        scheduleDao.deleteById(id)
    }

    suspend fun markScheduleCooked(id: String, userId: String = defaultUserId) {
        api.markScheduleCooked(id)
        refreshFridge(userId)
    }

    suspend fun optimizeBasket(
        startDate: String,
        endDate: String,
        splitThresholdCad: Double = 5.00,
        userId: String = defaultUserId
    ): BasketOptimizeResponseDto {
        return api.optimizeBasket(
            BasketOptimizeRequestDto(
                userId = userId,
                startDate = startDate,
                endDate = endDate,
                splitThresholdCad = splitThresholdCad
            )
        )
    }

    suspend fun restockFridge(
        items: List<RestockItemDto>,
        userId: String = defaultUserId
    ): RestockResponseDto {
        val res = api.restockFridge(RestockRequestDto(userId = userId, items = items))
        fridgeDao.replaceAll(res.updatedFridgeItems.map { it.toEntity() })
        return res
    }
}

private fun FridgeItemDto.toEntity() = FridgeItemEntity(
    ingredientId = ingredientId,
    id = id,
    userId = userId,
    ingredientName = ingredientName,
    category = category,
    baseUnit = baseUnit,
    defaultStep = defaultStep,
    quantity = quantity,
    updatedAt = updatedAt
)

private fun RecipeDto.toEntity(gson: Gson) = RecipeEntity(
    id = id,
    title = title,
    cuisine = cuisine,
    prepMins = prepMins,
    cookMins = cookMins,
    totalMins = totalMins,
    servings = servings,
    defaultMealTag = defaultMealTag,
    imageUrl = imageUrl,
    sourceUrl = sourceUrl,
    sourcePlatform = sourcePlatform,
    genresCsv = genres.joinToString("|"),
    ingredientsJson = gson.toJson(ingredients),
    missingCount = missingCount,
    isSaved = isSaved,
    createdAt = createdAt
)

private fun RecipeEntity.toDto(gson: Gson): RecipeDto {
    val type = object : TypeToken<List<RecipeIngredientDto>>() {}.type
    val parsedIngredients: List<RecipeIngredientDto> =
        gson.fromJson(ingredientsJson, type) ?: emptyList()
    return RecipeDto(
        id = id,
        title = title,
        cuisine = cuisine,
        prepMins = prepMins,
        cookMins = cookMins,
        totalMins = totalMins,
        servings = servings,
        defaultMealTag = defaultMealTag,
        imageUrl = imageUrl,
        sourceUrl = sourceUrl,
        sourcePlatform = sourcePlatform,
        genres = if (genresCsv.isBlank()) emptyList() else genresCsv.split("|"),
        ingredients = parsedIngredients,
        missingCount = missingCount,
        isSaved = isSaved,
        createdAt = createdAt
    )
}

private fun ScheduleBlockDto.toEntity() = ScheduleBlockEntity(
    id = id,
    userId = userId,
    recipeId = recipeId,
    recipeTitle = recipeTitle,
    recipeImageUrl = recipeImageUrl,
    scheduledDate = scheduledDate,
    startHour = startHour,
    durationMins = durationMins,
    mealTag = mealTag,
    isLeftover = isLeftover,
    isCooked = isCooked,
    createdAt = createdAt
)
