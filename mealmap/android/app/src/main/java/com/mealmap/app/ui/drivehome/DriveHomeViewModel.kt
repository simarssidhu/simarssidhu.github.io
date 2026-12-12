package com.mealmap.app.ui.drivehome

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mealmap.app.data.remote.BasketLineItemDto
import com.mealmap.app.data.remote.BasketOptimizeResponseDto
import com.mealmap.app.data.remote.RestockItemDto
import com.mealmap.app.data.remote.StoreBasketSummaryDto
import com.mealmap.app.data.repository.MealMapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import javax.inject.Inject

enum class DateScopeFilter(val label: String, val daysAhead: Long) {
    NEXT_3_DAYS("Next 3 Days", 2),
    NEXT_7_DAYS("Next 7 Days", 6),
    ALL_PLANNED("All Planned", 30)
}

data class DriveHomeUiState(
    val dateScope: DateScopeFilter = DateScopeFilter.NEXT_7_DAYS,
    val optimization: BasketOptimizeResponseDto? = null,
    val selectedStoreId: String? = null,
    val useTwoStoreSplit: Boolean = false,
    val checkedItemKeys: Set<String> = emptySet(),
    val restockMessage: String? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val activeStores: List<StoreBasketSummaryDto>
        get() {
            val opt = optimization ?: return emptyList()
            if (useTwoStoreSplit && opt.twoStoreSplit != null) {
                return opt.twoStoreSplit.stores
            }
            val chosen = opt.singleStoreRankings.find { it.storeId == selectedStoreId }
                ?: opt.singleStoreRankings.firstOrNull()
            return listOfNotNull(chosen)
        }

    val activeItems: List<BasketLineItemDto>
        get() = activeStores.flatMap { it.items }
}

@HiltViewModel
class DriveHomeViewModel @Inject constructor(
    private val repository: MealMapRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriveHomeUiState())
    val uiState: StateFlow<DriveHomeUiState> = _uiState.asStateFlow()

    init {
        optimize()
    }

    fun setDateScope(scope: DateScopeFilter) {
        _uiState.update { it.copy(dateScope = scope) }
        optimize()
    }

    fun optimize() {
        val today = LocalDate.now()
        val end = today.plusDays(_uiState.value.dateScope.daysAhead)
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, restockMessage = null) }
            try {
                val res = repository.optimizeBasket(
                    startDate = today.toString(),
                    endDate = end.toString(),
                    splitThresholdCad = 5.00
                )
                _uiState.update { state ->
                    state.copy(
                        optimization = res,
                        selectedStoreId = res.singleStoreRankings.firstOrNull()?.storeId,
                        useTwoStoreSplit = res.twoStoreSplit?.recommended == true,
                        checkedItemKeys = emptySet(),
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Optimization failed") }
            }
        }
    }

    fun selectSingleStore(storeId: String) {
        _uiState.update {
            it.copy(
                selectedStoreId = storeId,
                useTwoStoreSplit = false,
                checkedItemKeys = emptySet()
            )
        }
    }

    fun toggleTwoStoreSplit(enabled: Boolean) {
        _uiState.update { it.copy(useTwoStoreSplit = enabled, checkedItemKeys = emptySet()) }
    }

    fun toggleItemChecked(item: BasketLineItemDto) {
        val key = itemKey(item)
        _uiState.update { state ->
            val next = state.checkedItemKeys.toMutableSet()
            if (!next.add(key)) next.remove(key)
            state.copy(checkedItemKeys = next)
        }
    }

    fun restockCheckedItems() {
        val checked = _uiState.value.activeItems.filter { itemKey(it) in _uiState.value.checkedItemKeys }
        if (checked.isEmpty()) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val payload = checked.map {
                    RestockItemDto(
                        ingredientId = it.ingredientId,
                        packSize = it.packSize,
                        packs = it.packs
                    )
                }
                val res = repository.restockFridge(payload)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        restockMessage = "Restocked ${res.restockedCount} items into Fridge!"
                    )
                }
                optimize()
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Restock failed") }
            }
        }
    }

    companion object {
        fun itemKey(item: BasketLineItemDto): String = "${item.storeId}_${item.ingredientId}"
    }
}
