package com.mealmap.app.data.repository

import com.google.gson.Gson
import com.mealmap.app.data.local.FridgeDao
import com.mealmap.app.data.local.RecipeDao
import com.mealmap.app.data.local.ScheduleDao
import com.mealmap.app.data.remote.IngestUrlRequestDto
import com.mealmap.app.data.remote.IngestUrlResponseDto
import com.mealmap.app.data.remote.MealMapApi
import com.mealmap.app.data.remote.RecipeDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MealMapRepositoryTest {

    private val api: MealMapApi = mockk()
    private val fridgeDao: FridgeDao = mockk(relaxed = true)
    private val recipeDao: RecipeDao = mockk(relaxed = true)
    private val scheduleDao: ScheduleDao = mockk(relaxed = true)
    private val repository = MealMapRepository(api, fridgeDao, recipeDao, scheduleDao, Gson())

    @Test
    fun ingestRecipeUrlCallsApiAndCachesRecipeInRoom() = runTest {
        val sampleRecipe = RecipeDto(
            id = "11111111-1111-1111-1111-111111111111",
            title = "Viral TikTok Garlic Butter Pasta",
            cuisine = "Canadian Fusion",
            prepMins = 8,
            cookMins = 12,
            totalMins = 20,
            servings = 2,
            sourceUrl = "https://www.tiktok.com/@chef/video/123",
            sourcePlatform = "tiktok",
            genres = listOf("Trending on Social"),
            isSaved = true,
            createdAt = "2026-12-12T12:00:00Z"
        )
        coEvery {
            api.ingestRecipeUrl(IngestUrlRequestDto(repository.defaultUserId, "https://www.tiktok.com/@chef/video/123"))
        } returns IngestUrlResponseDto(
            recipe = sampleRecipe,
            savedToCookbook = true,
            parserUsed = "deterministic_fallback"
        )

        val result = repository.ingestRecipeUrl("https://www.tiktok.com/@chef/video/123")

        assertTrue(result.savedToCookbook)
        assertEquals("tiktok", result.recipe.sourcePlatform)
        coVerify(exactly = 1) { recipeDao.upsert(match { it.id == sampleRecipe.id && it.isSaved }) }
    }
}
