package com.exitcreations.exit.driver.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.DriverRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.ride.StandsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverHomeUiState(
    val isOnline: Boolean = false,
    val driverName: String = "",
    val homeStandName: String = "STAND",
    val rating: Double = 0.0,
    val totalRatings: Int = 0,
    val isApproved: Boolean = true,
    val isGeofenceError: Boolean = false,
    val geofenceErrorText: String? = null,
    val heartbeatState: HeartbeatState = HeartbeatState.Offline,
    val isLoading: Boolean = false
)

sealed interface DriverHomeUiEvent {
    data class ShowSnackbar(val message: String) : DriverHomeUiEvent
    object NavigateToPending : DriverHomeUiEvent
    data class NavigateToOffer(val rideId: Long) : DriverHomeUiEvent
    data class NavigateToRide(val rideId: Long) : DriverHomeUiEvent
    object RequestNotificationPermission : DriverHomeUiEvent
    object RequestLocationPermission : DriverHomeUiEvent
    object EnableGps : DriverHomeUiEvent
    object StartService : DriverHomeUiEvent
    object StopService : DriverHomeUiEvent
    object StopServiceLocally : DriverHomeUiEvent
}

@HiltViewModel
class DriverHomeViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val standsRepository: StandsRepository,
    private val locationProvider: LocationProvider,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverHomeUiState())
    val uiState: StateFlow<DriverHomeUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<DriverHomeUiEvent>(replay = 1, extraBufferCapacity = 5)
    val uiEvent: SharedFlow<DriverHomeUiEvent> = _uiEvent.asSharedFlow()

    init {
        viewModelScope.launch {
            DriverOnlineService.heartbeatState.collect { hbState ->
                _uiState.update { it.copy(heartbeatState = hbState) }
            }
        }
        loadInitialData()
    }

    fun loadInitialData() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // 1. Restore active ride state
            activeRideStore.restore()
            val activeRide = activeRideStore.ride.value
            if (activeRide != null) {
                when (activeRide) {
                    is RideView.DriverOffer -> {
                        _uiEvent.emit(DriverHomeUiEvent.NavigateToOffer(activeRide.id.toLong()))
                        _uiState.update { it.copy(isLoading = false) }
                        return@launch
                    }
                    is RideView.DriverAssignedRide -> {
                        if (activeRide.status == RideStatus.ACCEPTED) {
                            _uiEvent.emit(DriverHomeUiEvent.StopServiceLocally)
                            _uiEvent.emit(DriverHomeUiEvent.NavigateToRide(activeRide.id.toLong()))
                            _uiState.update { it.copy(isLoading = false, isOnline = false) }
                            return@launch
                        }
                    }
                    else -> {}
                }
            }

            // 2. Fetch driver details + status in parallel
            val detailsDeferred = async { driverRepository.getDriverDetails() }
            val statusDeferred = async { standsRepository.getDriverStatus() }

            val detailsOutcome = detailsDeferred.await()
            val statusOutcome = statusDeferred.await()

            if (detailsOutcome is Outcome.Success) {
                val details = detailsOutcome.data
                if (!details.is_approved) {
                    _uiState.update { it.copy(isApproved = false, isLoading = false) }
                    _uiEvent.emit(DriverHomeUiEvent.NavigateToPending)
                    return@launch
                }
                _uiState.update {
                    it.copy(
                        driverName = details.driver_name,
                        homeStandName = details.home_stand_name,
                        rating = details.average_rating,
                        totalRatings = details.total_ratings,
                        isApproved = true
                    )
                }
            } else if (detailsOutcome is Outcome.Error) {
                val err = detailsOutcome.error
                if (err is AppError.Api && err.httpCode == 403) {
                    _uiEvent.emit(DriverHomeUiEvent.NavigateToPending)
                    return@launch
                }
            }

            if (statusOutcome is Outcome.Success) {
                val online = statusOutcome.data
                _uiState.update { it.copy(isOnline = online) }
            }

            _uiState.update { it.copy(isLoading = false) }
        }
    }

    fun toggleOnline(hasNotificationPermission: Boolean, hasLocationPermission: Boolean) {
        viewModelScope.launch {
            if (_uiState.value.isOnline) {
                // Toggle OFF
                _uiState.update { it.copy(isOnline = false, isGeofenceError = false) }
                _uiEvent.emit(DriverHomeUiEvent.StopService)
            } else {
                // Toggle ON preconditions in order
                if (!hasNotificationPermission) {
                    _uiEvent.emit(DriverHomeUiEvent.RequestNotificationPermission)
                    return@launch
                }
                if (!hasLocationPermission) {
                    _uiEvent.emit(DriverHomeUiEvent.RequestLocationPermission)
                    return@launch
                }
                if (!locationProvider.isGpsEnabled()) {
                    _uiEvent.emit(DriverHomeUiEvent.EnableGps)
                    return@launch
                }

                val latLng = locationProvider.getCurrentLocation()
                if (latLng == null) {
                    _uiEvent.emit(DriverHomeUiEvent.ShowSnackbar("Could not obtain GPS location fix"))
                    return@launch
                }

                val outcome = standsRepository.enterStand(latLng.lat, latLng.lng)
                when (outcome) {
                    is Outcome.Success -> {
                        _uiState.update { it.copy(isOnline = true, isGeofenceError = false) }
                        _uiEvent.emit(DriverHomeUiEvent.StartService)
                    }
                    is Outcome.Error -> {
                        val err = outcome.error
                        if (err is AppError.Api) {
                            val isGeofenceMsg = err.message?.contains("stand", ignoreCase = true) == true
                            if (err.httpCode == 403 && (err.code == ApiErrorCode.NOT_INSIDE_STAND || isGeofenceMsg)) {
                                val standName = _uiState.value.homeStandName
                                val errorMsg = "Must be inside $standName Stand to go online."
                                _uiState.update {
                                    it.copy(
                                        isOnline = false,
                                        isGeofenceError = true,
                                        geofenceErrorText = errorMsg
                                    )
                                }
                                _uiEvent.emit(DriverHomeUiEvent.ShowSnackbar(errorMsg))
                            } else if (err.httpCode == 403 && err.code == ApiErrorCode.PERMISSION_DENIED) {
                                val detailsOutcome = driverRepository.getDriverDetails()
                                if (detailsOutcome is Outcome.Success && !detailsOutcome.data.is_approved) {
                                    _uiEvent.emit(DriverHomeUiEvent.NavigateToPending)
                                }
                            } else {
                                val msg = (err.message ?: "").ifEmpty { "Failed to enter stand" }
                                _uiEvent.emit(DriverHomeUiEvent.ShowSnackbar(msg))
                            }
                        } else {
                            _uiEvent.emit(DriverHomeUiEvent.ShowSnackbar("Network error entering stand"))
                        }
                    }
                }
            }
        }
    }

    fun onResumeCheck() {
        viewModelScope.launch {
            if (_uiState.value.isOnline) {
                val heartbeatOutcome = standsRepository.heartbeat()
                val statusOutcome = standsRepository.getDriverStatus()

                val isStillOnline = statusOutcome is Outcome.Success && statusOutcome.data
                if (!isStillOnline) {
                    _uiState.update { it.copy(isOnline = false) }
                    _uiEvent.emit(DriverHomeUiEvent.StopServiceLocally)
                    _uiEvent.emit(DriverHomeUiEvent.ShowSnackbar("You went offline"))
                }
            }
        }
    }
}
