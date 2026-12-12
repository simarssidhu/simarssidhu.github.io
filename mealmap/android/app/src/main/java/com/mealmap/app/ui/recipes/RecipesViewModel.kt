package com.mealmap.app.ui.recipes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mealmap.app.data.remote.GenreCarouselDto
import com.mealmap.app.data.remote.RecipeDto
import com.mealmap.app.data.repository.MealMapRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipesUiState(
    val carousels: List<GenreCarouselDto> = emptyList(),
    val searchQuery: String = "",
    val selectedRecipe: RecipeDto? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class RecipesViewModel @Inject constructor(
    private val repository: MealMapRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipesUiState())
    val uiState: StateFlow<RecipesUiState> = _uiState.asStateFlow()

    init {
        loadFeed()
    }

    fun loadFeed(query: String? = null) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val feed = repository.getNetflixFeed(query = query?.takeIf { it.isNotBlank() })
                _uiState.update { state ->
                    val refreshedSelected = state.selectedRecipe?.let { sel ->
                        feed.carousels.flatMap { it.recipes }.find { it.id == sel.id } ?: sel
                    }
                    state.copy(
                        carousels = feed.carousels,
                        selectedRecipe = refreshedSelected,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Failed to load recipes") }
            }
        }
    }

    fun updateSearch(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadFeed(query)
    }

    fun selectRecipe(recipe: RecipeDto?) {
        _uiState.update { it.copy(selectedRecipe = recipe) }
    }

    fun toggleSaveToCookbook(recipe: RecipeDto) {
        viewModelScope.launch {
            try {
                val saved = repository.toggleCookbook(recipe.id)
                _uiState.update { state ->
                    val updatedCarousels = state.carousels.map { carousel ->
                        carousel.copy(
                            recipes = carousel.recipes.map {
                                if (it.id == recipe.id) it.copy(isSaved = saved) else it
                            }
                        )
                    }
                    val updatedSelected = state.selectedRecipe?.let {
                        if (it.id == recipe.id) it.copy(isSaved = saved) else it
                    }
                    state.copy(carousels = updatedCarousels, selectedRecipe = updatedSelected)
                }
            } catch (e: Exception) {
                _uiState.update { it.copy(errorMessage = e.message ?: "Failed to update cookbook") }
            }
        }
    }

    fun ingestSocialUrl(url: String) {
        val trimmed = url.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                val res = repository.ingestRecipeUrl(trimmed)
                loadFeed(_uiState.value.searchQuery)
                _uiState.update { it.copy(selectedRecipe = res.recipe, isLoading = false) }
            } catch (e: Exception) {
                _uiState.update { it.copy(isLoading = false, errorMessage = e.message ?: "Failed to import URL") }
            }
        }
    }
}
