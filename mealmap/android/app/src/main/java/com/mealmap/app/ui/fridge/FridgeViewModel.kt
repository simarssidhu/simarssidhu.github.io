package com.mealmap.app.ui.fridge

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mealmap.app.data.local.FridgeItemEntity
import com.mealmap.app.data.remote.FridgeItemUpsertDto
import com.mealmap.app.data.repository.MealMapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.max

data class FridgeUiState(
    val items: List<FridgeItemEntity> = emptyList(),
    val selectedCategory: String = "All",
    val searchQuery: String = "",
    val stockedOnly: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
) {
    val filteredItems: List<FridgeItemEntity>
        get() = items.filter { item ->
            val matchesCat = selectedCategory == "All" || item.category == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                item.ingredientName.contains(searchQuery.trim(), ignoreCase = true)
            val matchesStocked = !stockedOnly || item.quantity > 0.0
            matchesCat && matchesQuery && matchesStocked
        }
}

@HiltViewModel
class FridgeViewModel @Inject constructor(
    private val repository: MealMapRepository
) : ViewModel() {

    private val selectedCategory = MutableStateFlow("All")
    private val searchQuery = MutableStateFlow("")
    private val stockedOnly = MutableStateFlow(false)
    private val isLoading = MutableStateFlow(false)
    private val errorMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<FridgeUiState> = combine(
        repository.observeFridge(),
        selectedCategory,
        searchQuery,
        stockedOnly,
        isLoading,
        errorMessage
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        FridgeUiState(
            items = values[0] as List<FridgeItemEntity>,
            selectedCategory = values[1] as String,
            searchQuery = values[2] as String,
            stockedOnly = values[3] as Boolean,
            isLoading = values[4] as Boolean,
            errorMessage = values[5] as String?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), FridgeUiState())

    init {
        refresh()
    }

    fun refresh() {
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                repository.refreshFridge()
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Unable to sync fridge"
            } finally {
                isLoading.value = false
            }
        }
    }

    fun selectCategory(category: String) {
        selectedCategory.value = category
    }

    fun updateSearch(query: String) {
        searchQuery.value = query
    }

    fun toggleStockedOnly(enabled: Boolean) {
        stockedOnly.value = enabled
    }

    fun stepQuantity(item: FridgeItemEntity, deltaSteps: Int) {
        val nextQty = max(0.0, item.quantity + deltaSteps * item.defaultStep)
        viewModelScope.launch {
            try {
                repository.upsertFridgeItems(
                    listOf(
                        FridgeItemUpsertDto(
                            ingredientId = item.ingredientId,
                            quantity = nextQty
                        )
                    )
                )
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to update quantity"
            }
        }
    }

    fun quickAddItem(name: String, category: String, baseUnit: String, quantity: Double) {
        val cleanName = name.trim()
        if (cleanName.isBlank()) return
        val step = if (baseUnit == "each") 1.0 else 50.0
        viewModelScope.launch {
            isLoading.value = true
            errorMessage.value = null
            try {
                repository.upsertFridgeItems(
                    listOf(
                        FridgeItemUpsertDto(
                            ingredientName = cleanName,
                            category = category,
                            baseUnit = baseUnit,
                            defaultStep = step,
                            quantity = max(0.0, quantity)
                        )
                    )
                )
            } catch (e: Exception) {
                errorMessage.value = e.message ?: "Failed to add item"
            } finally {
                isLoading.value = false
            }
        }
    }
}
