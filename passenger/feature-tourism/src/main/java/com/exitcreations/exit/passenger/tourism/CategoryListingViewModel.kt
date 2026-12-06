package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Paginator
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class CategoryListingUiState(
    val selectedFilter: String = "ALL", // ALL, FOOD, STAY, HOTELS, SPOTS, ACTIVITY
    val paginatorState: Paginator.State<PlaceCard> = Paginator.State(),
    val location: LatLng = LatLng(12.1045, 75.5647)
)

@HiltViewModel
class CategoryListingViewModel @Inject constructor(
    private val tourismRepository: TourismRepository,
    private val locationProvider: LocationProvider,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val initialFilter: String = savedStateHandle.get<String>("filter") ?: "ALL"

    private val _uiState = MutableStateFlow(CategoryListingUiState(selectedFilter = initialFilter))
    val uiState: StateFlow<CategoryListingUiState> = _uiState.asStateFlow()

    private var paginator: Paginator<PlaceCard>? = null
    private var loadJob: Job? = null
    private var observeJob: Job? = null

    init {
        initLocationAndLoad()
    }

    private fun initLocationAndLoad() {
        viewModelScope.launch {
            val loc = locationProvider.getCurrentLocation() ?: LatLng(12.1045, 75.5647)
            _uiState.update { it.copy(location = loc) }
            startPaginator(initialFilter, loc)
        }
    }

    fun onSelectFilter(chipName: String) {
        val rawFilter = when (chipName.uppercase()) {
            "STAYS" -> "STAY"
            else -> chipName.uppercase()
        }
        if (_uiState.value.selectedFilter == rawFilter) return

        _uiState.update { it.copy(selectedFilter = rawFilter) }
        startPaginator(rawFilter, _uiState.value.location)
    }

    private fun startPaginator(filter: String, location: LatLng) {
        loadJob?.cancel()
        observeJob?.cancel()
        paginator?.reset()

        val newPaginator = tourismRepository.getPlacesPaginator(location.lat, location.lng, filter)
        paginator = newPaginator

        observeJob = viewModelScope.launch {
            newPaginator.state.collectLatest { pState ->
                _uiState.update { it.copy(paginatorState = pState) }
            }
        }

        loadJob = viewModelScope.launch {
            newPaginator.loadInitial()
        }
    }

    fun loadNextPage() {
        viewModelScope.launch {
            paginator?.loadNextPage()
        }
    }
}
