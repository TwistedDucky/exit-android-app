package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.Outcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaceSearchUiState(
    val query: String = "",
    val results: List<PlaceCard> = emptyList(),
    val isLoading: Boolean = false,
    val isLocationUnavailable: Boolean = false,
    val hasSearched: Boolean = false
)

@OptIn(FlowPreview::class)
@HiltViewModel
class PlaceSearchViewModel @Inject constructor(
    private val tourismRepository: TourismRepository,
    private val locationProvider: LocationProvider
) : ViewModel() {

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _uiState = MutableStateFlow(PlaceSearchUiState())
    val uiState: StateFlow<PlaceSearchUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            _query
                .debounce(300L)
                .collectLatest { rawQuery ->
                    val trimmed = rawQuery.trim()
                    if (trimmed.length < 2) {
                        _uiState.update {
                            it.copy(
                                results = emptyList(),
                                isLoading = false,
                                isLocationUnavailable = false,
                                hasSearched = false
                            )
                        }
                    } else {
                        _uiState.update { it.copy(isLoading = true, isLocationUnavailable = false) }
                        val location = locationProvider.getCurrentLocation()
                        if (location == null) {
                            _uiState.update {
                                it.copy(
                                    results = emptyList(),
                                    isLoading = false,
                                    isLocationUnavailable = true,
                                    hasSearched = false
                                )
                            }
                        } else {
                            when (val outcome = tourismRepository.searchPlaces(trimmed, location.lat, location.lng)) {
                                is Outcome.Success -> {
                                    _uiState.update {
                                        it.copy(
                                            results = outcome.data,
                                            isLoading = false,
                                            isLocationUnavailable = false,
                                            hasSearched = true
                                        )
                                    }
                                }
                                is Outcome.Error -> {
                                    _uiState.update {
                                        it.copy(
                                            results = emptyList(),
                                            isLoading = false,
                                            isLocationUnavailable = false,
                                            hasSearched = true
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
        }
    }

    fun onQueryChanged(newQuery: String) {
        _query.value = newQuery
        _uiState.update { it.copy(query = newQuery) }
    }

    fun onClearQuery() {
        onQueryChanged("")
    }
}
