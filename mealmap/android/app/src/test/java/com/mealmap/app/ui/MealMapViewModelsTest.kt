package com.mealmap.app.ui

import com.mealmap.app.data.local.FridgeItemEntity
import com.mealmap.app.data.local.ScheduleBlockEntity
import com.mealmap.app.data.remote.BasketLineItemDto
import com.mealmap.app.data.remote.BasketOptimizeResponseDto
import com.mealmap.app.data.remote.GenreCarouselDto
import com.mealmap.app.data.remote.NetflixFeedDto
import com.mealmap.app.data.remote.RecipeDto
import com.mealmap.app.data.remote.RestockResponseDto
import com.mealmap.app.data.remote.StoreBasketSummaryDto
import com.mealmap.app.data.remote.TwoStoreSplitDto
import com.mealmap.app.data.repository.MealMapRepository
import com.mealmap.app.ui.drivehome.DateScopeFilter
import com.mealmap.app.ui.drivehome.DriveHomeViewModel
import com.mealmap.app.ui.fridge.FridgeViewModel
import com.mealmap.app.ui.recipes.RecipesViewModel
import com.mealmap.app.ui.schedule.CalendarSpan
import com.mealmap.app.ui.schedule.ScheduleViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MealMapViewModelsTest {

    private val testDispatcher = StandardTestDispatcher()
    private lateinit var repository: MealMapRepository

    @Before
    fun setup() {
        Dispatchers.setMain(testDispatcher)
        repository = mockk(relaxed = true)
        every { repository.defaultUserId } returns "00000000-0000-0000-0000-000000000001"
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun fridgeViewModelStepsQuantityAndClampsAtZero() = runTest {
        val eggs = FridgeItemEntity(
            ingredientId = "ing-1",
            id = "f-1",
            userId = "u-1",
            ingredientName = "Large Eggs",
            category = "Dairy & Eggs",
            baseUnit = "each",
            defaultStep = 1.0,
            quantity = 0.0,
            updatedAt = "2026-12-12T00:00:00Z"
        )
        every { repository.observeFridge() } returns flowOf(listOf(eggs))
        coEvery { repository.refreshFridge(any()) } returns emptyList()

        val vm = FridgeViewModel(repository)
        advanceUntilIdle()

        vm.stepQuantity(eggs, -1)
        advanceUntilIdle()
        coVerify { repository.upsertFridgeItems(match { it.first().quantity == 0.0 }, any()) }

        vm.stepQuantity(eggs, +2)
        advanceUntilIdle()
        coVerify { repository.upsertFridgeItems(match { it.first().quantity == 2.0 }, any()) }
    }

    @Test
    fun recipesViewModelTogglesCookbookSaveState() = runTest {
        val sample = RecipeDto(
            id = "rec-1",
            title = "Creamy Garlic Butter Chicken",
            cuisine = "Canadian",
            prepMins = 10,
            cookMins = 20,
            totalMins = 30,
            servings = 4,
            sourcePlatform = "tiktok",
            genres = listOf("Trending on Social"),
            isSaved = false,
            createdAt = "2026-12-12T00:00:00Z"
        )
        coEvery { repository.getNetflixFeed(any(), any()) } returns NetflixFeedDto(
            userId = "u-1",
            carousels = listOf(GenreCarouselDto("Trending on Social", listOf(sample)))
        )
        coEvery { repository.toggleCookbook("rec-1", any()) } returns true

        val vm = RecipesViewModel(repository)
        advanceUntilIdle()
        assertFalse(vm.uiState.value.carousels.first().recipes.first().isSaved)

        vm.toggleSaveToCookbook(sample)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.carousels.first().recipes.first().isSaved)
    }

    @Test
    fun scheduleViewModelDuplicatesLeftoversNextDay() = runTest {
        val block = ScheduleBlockEntity(
            id = "sched-1",
            userId = "u-1",
            recipeId = "rec-1",
            recipeTitle = "Overnight Oats",
            recipeImageUrl = null,
            scheduledDate = "2026-12-12",
            startHour = 8.0,
            durationMins = 5,
            mealTag = "Breakfast",
            isLeftover = false,
            isCooked = false,
            createdAt = "2026-12-12T00:00:00Z"
        )
        every { repository.observeSchedule(any(), any()) } returns flowOf(listOf(block))
        every { repository.observeCookbook() } returns flowOf(emptyList())

        val vm = ScheduleViewModel(repository)
        vm.setSpan(CalendarSpan.ONE_DAY)
        advanceUntilIdle()

        vm.duplicateAsLeftoversNextDay(block)
        advanceUntilIdle()

        coVerify {
            repository.updateScheduleBlock(
                "sched-1",
                match { it.duplicateAsLeftoverDate == "2026-12-13" }
            )
        }
    }

    @Test
    fun driveHomeViewModelEnablesTwoStoreSplitAndRestocksCheckedItems() = runTest {
        val item = BasketLineItemDto(
            ingredientId = "ing-1",
            ingredientName = "Boneless Chicken Thighs",
            category = "Meat & Fish",
            baseUnit = "g",
            neededQty = 500.0,
            fridgeQty = 0.0,
            missingQty = 500.0,
            storeId = "store-1",
            storeName = "FreshCo Brampton",
            chainCode = "freshco",
            productName = "Chicken Thighs 600g",
            packSize = 600.0,
            packs = 1,
            unitPriceCad = 5.99,
            regularUnitPriceCad = 8.99,
            lineTotalCad = 5.99,
            flyerSavingsCad = 3.00,
            isFlyerDeal = true
        )
        val store = StoreBasketSummaryDto(
            storeId = "store-1",
            chainCode = "freshco",
            name = "FreshCo Brampton",
            address = "10671 Chinguacousy Rd",
            postalCode = "L7A 0N5",
            detourMins = 3,
            totalCad = 5.99,
            flyerSavingsCad = 3.00,
            items = listOf(item)
        )
        val opt = BasketOptimizeResponseDto(
            userId = "u-1",
            startDate = "2026-12-12",
            endDate = "2026-12-18",
            pooledMealsCount = 1,
            leftoverMealsSkipped = 0,
            cookedMealsSkipped = 0,
            singleStoreRankings = listOf(store),
            twoStoreSplit = TwoStoreSplitDto(
                recommended = true,
                reason = "Save $6.00 CAD",
                splitThresholdCad = 5.00,
                cheapestSingleStoreId = "store-1",
                cheapestSingleStoreName = "FreshCo Brampton",
                cheapestSingleStoreTotalCad = 19.98,
                splitTotalCad = 13.98,
                netSavingsCad = 6.00,
                totalFlyerSavingsCad = 5.00,
                stores = listOf(store)
            )
        )
        coEvery { repository.optimizeBasket(any(), any(), any(), any()) } returns opt
        coEvery { repository.restockFridge(any(), any()) } returns RestockResponseDto(
            userId = "u-1",
            restockedCount = 1,
            updatedFridgeItems = emptyList()
        )

        val vm = DriveHomeViewModel(repository)
        advanceUntilIdle()
        assertTrue(vm.uiState.value.useTwoStoreSplit)
        assertEquals(DateScopeFilter.NEXT_7_DAYS, vm.uiState.value.dateScope)

        vm.toggleItemChecked(item)
        vm.restockCheckedItems()
        advanceUntilIdle()

        coVerify {
            repository.restockFridge(
                match { it.size == 1 && it.first().ingredientId == "ing-1" && it.first().packs == 1 },
                any()
            )
        }
    }
}
