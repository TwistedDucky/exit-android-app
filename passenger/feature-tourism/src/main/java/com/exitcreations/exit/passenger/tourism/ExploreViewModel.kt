package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.NearbyStand
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.ride.StandsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ExploreUiState(
    val categoryCounts: Map<String, Int>? = null,
    val nearbyStand: NearbyStand? = null,
    val locationDenied: Boolean = false,
    val activeRide: RideView? = null,
    val isLoading: Boolean = false
)

@HiltViewModel
class ExploreViewModel @Inject constructor(
    private val tourismRepository: TourismRepository,
    private val standsRepository: StandsRepository,
    private val locationProvider: LocationProvider,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExploreUiState())
    val uiState: StateFlow<ExploreUiState> = _uiState.asStateFlow()

    init {
        observeActiveRide()
        loadData()
    }

    private fun observeActiveRide() {
        viewModelScope.launch {
            activeRideStore.ride.collect { ride ->
                _uiState.update { it.copy(activeRide = ride) }
            }
        }
    }

    fun loadData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val isGpsOn = locationProvider.isGpsEnabled()
            val location = locationProvider.getCurrentLocation()
            if (location == null && !isGpsOn) {
                _uiState.update { it.copy(locationDenied = true, isLoading = false) }
            }

            val targetLoc = location ?: LatLng(12.1045, 75.5647)

            launch {
                when (val result = tourismRepository.getCategoryCounts(targetLoc.lat, targetLoc.lng)) {
                    is Outcome.Success -> _uiState.update { it.copy(categoryCounts = result.data) }
                    is Outcome.Error -> { /* fail independently */ }
                }
            }

            launch {
                when (val result = standsRepository.getNearbyStand(targetLoc.lat, targetLoc.lng)) {
                    is Outcome.Success -> _uiState.update { it.copy(nearbyStand = result.data) }
                    is Outcome.Error -> { /* fail independently */ }
                }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }
}
