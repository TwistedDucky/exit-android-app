package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.Outcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SavedPlacesUiState(
    val savedPlaces: List<PlaceCard> = emptyList(),
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class SavedPlacesViewModel @Inject constructor(
    private val tourismRepository: TourismRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SavedPlacesUiState())
    val uiState: StateFlow<SavedPlacesUiState> = _uiState.asStateFlow()

    init {
        loadSavedPlaces()
    }

    fun loadSavedPlaces() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            when (val result = tourismRepository.getSavedPlaces()) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(
                            savedPlaces = result.data,
                            isLoading = false
                        )
                    }
                }
                is Outcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            errorMessage = result.error.message ?: "Failed to load saved places."
                        )
                    }
                }
            }
        }
    }

    fun onUnsavePlace(place: PlaceCard) {
        val currentList = _uiState.value.savedPlaces
        val index = currentList.indexOfFirst { it.uuid == place.uuid }
        if (index == -1) return

        // Optimistic remove
        val newList = currentList.toMutableList().apply { removeAt(index) }
        _uiState.update { it.copy(savedPlaces = newList) }

        viewModelScope.launch {
            when (tourismRepository.deleteSavedPlace(place.uuid)) {
                is Outcome.Success -> { /* success */ }
                is Outcome.Error -> {
                    // Rollback
                    val rollbackList = _uiState.value.savedPlaces.toMutableList().apply {
                        add(index.coerceAtMost(size), place)
                    }
                    _uiState.update {
                        it.copy(
                            savedPlaces = rollbackList,
                            snackbarMessage = "Failed to remove saved place."
                        )
                    }
                }
            }
        }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
