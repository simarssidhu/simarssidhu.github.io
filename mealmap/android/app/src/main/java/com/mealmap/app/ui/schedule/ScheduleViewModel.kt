package com.mealmap.app.ui.schedule

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mealmap.app.data.local.ScheduleBlockEntity
import com.mealmap.app.data.remote.RecipeDto
import com.mealmap.app.data.remote.ScheduleBlockCreateDto
import com.mealmap.app.data.remote.ScheduleBlockUpdateDto
import com.mealmap.app.data.repository.MealMapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class CalendarSpan(val days: Int, val label: String) {
    ONE_DAY(1, "1D"),
    THREE_DAYS(3, "3D"),
    SEVEN_DAYS(7, "7D")
}

data class ScheduleUiState(
    val anchorDate: LocalDate = LocalDate.now(),
    val span: CalendarSpan = CalendarSpan.THREE_DAYS,
    val blocks: List<ScheduleBlockEntity> = emptyList(),
    val cookbook: List<RecipeDto> = emptyList(),
    val armedRecipeForPlacement: RecipeDto? = null,
    val selectedBlock: ScheduleBlockEntity? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val visibleDates: List<LocalDate>
        get() = (0 until span.days).map { anchorDate.plusDays(it.toLong()) }
}

@OptIn(ExperimentalCoroutinesApi::class)
@HiltViewModel
class ScheduleViewModel @Inject constructor(
    private val repository: MealMapRepository
) : ViewModel() {

    private val anchorDate = MutableStateFlow(LocalDate.now())
    private val span = MutableStateFlow(CalendarSpan.THREE_DAYS)
    private val armedRecipe = MutableStateFlow<RecipeDto?>(null)
    private val selectedBlock = MutableStateFlow<ScheduleBlockEntity?>(null)
    private val isLoading = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    private val blocksFlow = combine(anchorDate, span) { date, sp ->
        date.toString() to date.plusDays((sp.days - 1).toLong()).toString()
    }.flatMapLatest { (start, end) ->
        repository.observeSchedule(start, end)
    }

    val uiState: StateFlow<ScheduleUiState> = combine(
        anchorDate,
        span,
        blocksFlow,
        repository.observeCookbook(),
        armedRecipe,
        selectedBlock,
        isLoading,
        errorMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        ScheduleUiState(
            anchorDate = values[0] as LocalDate,
            span = values[1] as CalendarSpan,
            blocks = values[2] as List<ScheduleBlockEntity>,
            cookbook = values[3] as List<RecipeDto>,
            armedRecipeForPlacement = values[4] as RecipeDto?,
            selectedBlock = values[5] as ScheduleBlockEntity?,
            isLoading = values[6] as Boolean,
            errorMessage = values[7] as String?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ScheduleUiState())

    init {
        refreshAll()
    }

    fun refreshAll() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                val start = anchorDate.value.toString()
                val end = anchorDate.value.plusDays((span.value.days - 1).toLong()).toString()
                repository.refreshCookbook()
                repository.refreshSchedule(start, end)
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to sync schedule"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun setSpan(newSpan: CalendarSpan) {
        span.value = newSpan
        refreshAll()
    }

    fun shiftDays(delta: Long) {
        anchorDate.value = anchorDate.value.plusDays(delta)
        refreshAll()
    }

    fun jumpToToday() {
        anchorDate.value = LocalDate.now()
        refreshAll()
    }

    fun armRecipeForPlacement(recipe: RecipeDto?) {
        armedRecipe.value = if (armedRecipe.value?.id == recipe?.id) null else recipe
    }

    fun placeRecipeAtSlot(recipe: RecipeDto, date: LocalDate, startHour: Double) {
        viewModelScope.launch {
            try {
                repository.createScheduleBlock(
                    ScheduleBlockCreateDto(
                        userId = repository.defaultUserId,
                        recipeId = recipe.id,
                        scheduledDate = date.toString(),
                        startHour = startHour,
                        durationMins = (recipe.prepMins + recipe.cookMins).coerceAtLeast(15),
                        mealTag = recipe.defaultMealTag
                    )
                )
                armedRecipe.value = null
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to schedule meal"
            }
        }
    }

    fun selectBlock(block: ScheduleBlockEntity?) {
        selectedBlock.value = block
    }

    fun markCooked(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            try {
                repository.markScheduleCooked(block.id)
                refreshAll()
                selectedBlock.value = null
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to mark cooked"
            }
        }
    }

    fun duplicateAsLeftoversNextDay(block: ScheduleBlockEntity) {
        val nextDay = LocalDate.parse(block.scheduledDate).plusDays(1).toString()
        viewModelScope.launch {
            try {
                repository.updateScheduleBlock(
                    block.id,
                    ScheduleBlockUpdateDto(duplicateAsLeftoverDate = nextDay)
                )
                refreshAll()
                selectedBlock.value = null
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to add leftovers"
            }
        }
    }

    fun updateBlockTimeAndTag(block: ScheduleBlockEntity, newHour: Double, newTag: String?) {
        viewModelScope.launch {
            try {
                repository.updateScheduleBlock(
                    block.id,
                    ScheduleBlockUpdateDto(
                        startHour = newHour,
                        mealTag = newTag,
                        clearMealTag = newTag == null
                    )
                )
                selectedBlock.value = null
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to update block"
            }
        }
    }

    fun deleteBlock(block: ScheduleBlockEntity) {
        viewModelScope.launch {
            try {
                repository.deleteScheduleBlock(block.id)
                selectedBlock.value = null
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to delete block"
            }
        }
    }
}
