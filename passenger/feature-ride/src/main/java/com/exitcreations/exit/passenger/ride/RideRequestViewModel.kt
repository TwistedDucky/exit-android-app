package com.exitcreations.exit.passenger.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.network.api.GeoItemDto
import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.Estimate
import com.exitcreations.exit.core.ride.FareConfig
import com.exitcreations.exit.core.ride.LastTripStore
import com.exitcreations.exit.core.ride.NearbyStand
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.StandsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import javax.inject.Inject
import javax.inject.Named

import android.util.Log

sealed interface RideRequestEffect {
    data class NavigateToTracking(val rideId: Long) : RideRequestEffect
    data class ShowSnackbar(val message: String) : RideRequestEffect
}

data class RideRequestUiState(
    // P8 state
    val activeRideId: Long? = null,
    val pickupLocation: LatLng = LatLng(11.8745, 75.3704),
    val pickupName: String = "Current location",
    val nearbyStand: NearbyStand? = null,
    val fareConfig: FareConfig? = null,
    val p8Error: String? = null,

    // P9 state
    val mapCenterLocation: LatLng = LatLng(11.8745, 75.3704),
    val programmaticCenterLocation: LatLng? = null,
    val destinationLocation: LatLng? = null,
    val destinationName: String = "",
    val searchQuery: String = "",
    val searchSuggestions: List<GeoItemDto> = emptyList(),
    val isSearching: Boolean = false,
    val isMapStyleFailed: Boolean = false,
    val isDestinationValid: Boolean = false,
    val destinationValidationError: String? = null,

    // P10 state
    val estimate: Estimate? = null,
    val isEstimating: Boolean = false,
    val estimateError: String? = null,
    val estimateExpirySeconds: Int = 120,
    val isBooking: Boolean = false,
    val bookingError: String? = null,
    val isNoDriversAvailableP14: Boolean = false
)

@HiltViewModel
class RideRequestViewModel @Inject constructor(
    private val rideRepository: RideRepository,
    private val standsRepository: StandsRepository,
    @Named("tourism") private val tourismApi: TourismApi,
    private val locationProvider: LocationProvider,
    private val activeRideStore: ActiveRideStore,
    private val lastTripStore: LastTripStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(RideRequestUiState())
    val uiState: StateFlow<RideRequestUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<RideRequestEffect>(extraBufferCapacity = 5)
    val effects: SharedFlow<RideRequestEffect> = _effects.asSharedFlow()

    private val searchQueryFlow = MutableStateFlow("")
    private var estimateTimerJob: Job? = null
    private var currentIdempotencyKey: String? = null
    private var hasUserDraggedMap = false

    init {
        setupSearchDebounce()
        observeLiveLocation()
    }

    private fun observeLiveLocation() {
        viewModelScope.launch {
            locationProvider.locationFlow.collectLatest { location ->
                val newLatLng = LatLng(location.latitude, location.longitude)
                _uiState.update { currentState ->
                    var newMapCenter = currentState.mapCenterLocation
                    if (!hasUserDraggedMap) {
                        newMapCenter = newLatLng
                    }
                    currentState.copy(
                        pickupLocation = newLatLng,
                        mapCenterLocation = newMapCenter
                    )
                }
            }
        }
    }

    fun resetBookingState() {
        _uiState.update { currentState ->
            currentState.copy(
                activeRideId = null,
                destinationLocation = null,
                destinationName = "",
                searchQuery = "",
                searchSuggestions = emptyList(),
                isSearching = false,
                isDestinationValid = false,
                destinationValidationError = null,
                estimate = null,
                isEstimating = false,
                estimateError = null,
                isBooking = false,
                bookingError = null,
                isNoDriversAvailableP14 = false
            )
        }
    }

    fun checkActiveRideAndInitP8() {
        viewModelScope.launch {
            activeRideStore.restore()
            val activeRide = activeRideStore.ride.value

            val isNonTerminal = activeRide != null && (
                activeRide.status == RideStatus.PENDING ||
                activeRide.status == RideStatus.ACCEPTED ||
                activeRide.status.rawValue == "REQUESTED" ||
                activeRide.status.rawValue == "PENDING" ||
                activeRide.status.rawValue == "ACCEPTED" ||
                activeRide.status.rawValue == "IN_PROGRESS"
            )

            val isTerminal = activeRide != null && (
                activeRide.status == RideStatus.COMPLETED ||
                activeRide.status == RideStatus.CANCELLED ||
                activeRide.status == RideStatus.TIMED_OUT ||
                activeRide.status.rawValue == "COMPLETED" ||
                activeRide.status.rawValue == "CANCELLED" ||
                activeRide.status.rawValue == "TIMED_OUT"
            )

            if (activeRide != null && isNonTerminal) {
                val rideId = activeRide.id.toLongOrNull() ?: 0L
                _uiState.update { it.copy(activeRideId = rideId) }
                _effects.tryEmit(RideRequestEffect.NavigateToTracking(rideId))
                return@launch
            }

            if (isTerminal || activeRide != null) {
                activeRideStore.clear()
            }
            resetBookingState()

            // Fetch location
            val userLocation = locationProvider.getCurrentLocation() ?: LatLng(12.104527, 75.564753)
            _uiState.update {
                it.copy(
                    pickupLocation = userLocation,
                    mapCenterLocation = userLocation
                )
            }

            // Parallel GET stands/nearby and rides/fare-config
            val standsJob = launch {
                val standOutcome = standsRepository.getNearbyStand(userLocation.lat, userLocation.lng)
                if (standOutcome is Outcome.Success) {
                    _uiState.update { s -> s.copy(nearbyStand = standOutcome.data) }
                }
            }

            val fareJob = launch {
                val fareOutcome = rideRepository.getFareConfig()
                if (fareOutcome is Outcome.Success) {
                    _uiState.update { s -> s.copy(fareConfig = fareOutcome.data) }
                }
            }

            standsJob.join()
            fareJob.join()
        }
    }

    fun initChooseDestination(presetLat: Double?, presetLng: Double?, presetName: String?) {
        try {
            Log.d("ExitMap", "initChooseDestination: lat=$presetLat, lng=$presetLng, source=PLACE_DETAIL")
        } catch (e: Exception) {}
        if (presetLat != null && presetLng != null && !presetName.isNullOrBlank()) {
            hasUserDraggedMap = true
            val presetLoc = LatLng(presetLat, presetLng)
            setDestination(presetLoc, presetName, isProgrammatic = true)
        }
    }

    fun onSearchQueryChanged(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchQueryFlow.value = query
    }

    @OptIn(kotlinx.coroutines.FlowPreview::class)
    private fun setupSearchDebounce() {
        viewModelScope.launch {
            searchQueryFlow
                .debounce(300L)
                .distinctUntilChanged()
                .collectLatest { query ->
                    if (query.trim().length >= 2) {
                        fetchGeoSuggestions(query.trim())
                    } else {
                        _uiState.update { it.copy(searchSuggestions = emptyList(), isSearching = false) }
                    }
                }
        }
    }

    private suspend fun fetchGeoSuggestions(query: String) {
        _uiState.update { it.copy(isSearching = true) }
        try {
            val loc = _uiState.value.pickupLocation
            val response = tourismApi.suggestGeo(query, loc.lat, loc.lng)
            val items = response.allItems
            _uiState.update { it.copy(searchSuggestions = items, isSearching = false) }
        } catch (e: Exception) {
            _uiState.update { it.copy(searchSuggestions = emptyList(), isSearching = false) }
        }
    }

    fun selectSuggestion(item: GeoItemDto) {
        val destLoc = LatLng(item.lat, item.lng)
        val name = item.name
        setDestination(destLoc, name, isProgrammatic = true)
        _uiState.update { it.copy(searchQuery = "", searchSuggestions = emptyList()) }
    }

    fun onMapCameraIdle(centerLoc: LatLng) {
        _uiState.update { it.copy(mapCenterLocation = centerLoc, programmaticCenterLocation = null) }
    }

    fun onMapCameraMoveStarted(reason: Int) {
        // Reason 1 is REASON_API_GESTURE
        if (reason == 1) {
            hasUserDraggedMap = true
        }
    }

    fun recenterToCurrentLocation() {
        hasUserDraggedMap = false
        viewModelScope.launch {
            val freshLoc = locationProvider.getCurrentLocation() ?: return@launch
            _uiState.update {
                it.copy(
                    pickupLocation = freshLoc,
                    mapCenterLocation = freshLoc,
                    programmaticCenterLocation = freshLoc
                )
            }
        }
    }

    fun setMapStyleFailed(failed: Boolean) {
        _uiState.update { it.copy(isMapStyleFailed = failed) }
    }

    fun onDestinationNameChanged(name: String) {
        val currentLoc = _uiState.value.destinationLocation ?: _uiState.value.mapCenterLocation
        validateAndUpdateDestination(currentLoc, name)
    }

    fun confirmMapPinDestination() {
        val center = _uiState.value.mapCenterLocation
        val name = _uiState.value.destinationName.ifBlank { "Selected location" }
        setDestination(center, name)
    }

    fun setDestination(location: LatLng, name: String, isProgrammatic: Boolean = false) {
        validateAndUpdateDestination(location, name, isProgrammatic)
    }

    private fun validateAndUpdateDestination(location: LatLng, name: String, isProgrammatic: Boolean = false) {
        val trimmedName = name.trim()
        val pickupLoc = _uiState.value.pickupLocation
        val distMeters = distanceInMeters(pickupLoc.lat, pickupLoc.lng, location.lat, location.lng)

        val isValid: Boolean
        val errorMsg: String?

        if (trimmedName.isEmpty()) {
            isValid = false
            errorMsg = "Destination cannot be empty"
        } else if (trimmedName.length > 200) {
            isValid = false
            errorMsg = "Destination name too long (max 200 chars)"
        } else if (distMeters < 100.0) {
            isValid = false
            errorMsg = "Destination must be at least 100m from pickup"
        } else {
            isValid = true
            errorMsg = null
        }

        _uiState.update {
            it.copy(
                destinationLocation = location,
                destinationName = name,
                mapCenterLocation = location,
                programmaticCenterLocation = if (isProgrammatic) location else null,
                isDestinationValid = isValid,
                destinationValidationError = errorMsg
            )
        }

        if (isValid) {
            lastTripStore.lastPickup = pickupLoc
            lastTripStore.lastDestination = location
            lastTripStore.lastDestinationName = name
        }
    }

    fun fetchEstimate() {
        val destLoc = _uiState.value.destinationLocation ?: return
        val pickupLoc = _uiState.value.pickupLocation
        val destName = _uiState.value.destinationName

        // Initialize fresh Idempotency-Key for a new booking attempt
        currentIdempotencyKey = UUID.randomUUID().toString()

        viewModelScope.launch {
            _uiState.update { it.copy(isEstimating = true, estimateError = null, isNoDriversAvailableP14 = false) }

            val req = EstimateRequestDto(
                pickup_lat = pickupLoc.lat,
                pickup_lng = pickupLoc.lng,
                destination_lat = destLoc.lat,
                destination_lng = destLoc.lng
            )

            val outcome = rideRepository.estimate(req)
            if (outcome is Outcome.Success) {
                _uiState.update {
                    it.copy(
                        estimate = outcome.data,
                        isEstimating = false,
                        estimateExpirySeconds = 120
                    )
                }
                startEstimateTimer()
            } else if (outcome is Outcome.Error) {
                _uiState.update {
                    it.copy(
                        isEstimating = false,
                        estimateError = outcome.error.message ?: "Failed to load estimate"
                    )
                }
            }
        }
    }

    fun stopEstimateTimer() {
        estimateTimerJob?.cancel()
    }

    private fun startEstimateTimer() {
        estimateTimerJob?.cancel()
        estimateTimerJob = viewModelScope.launch {
            var seconds = 120
            while (seconds > 0) {
                delay(1000L)
                seconds--
                _uiState.update { it.copy(estimateExpirySeconds = seconds) }
            }
            _effects.tryEmit(RideRequestEffect.ShowSnackbar("Price refreshed"))
        }
    }

    fun bookRide() {
        val destLoc = _uiState.value.destinationLocation ?: return
        val pickupLoc = _uiState.value.pickupLocation
        val destName = _uiState.value.destinationName

        // Reuse the SAME idempotency key across network retries for this attempt
        val key = currentIdempotencyKey ?: UUID.randomUUID().toString().also { currentIdempotencyKey = it }

        viewModelScope.launch {
            _uiState.update { it.copy(isBooking = true, bookingError = null, isNoDriversAvailableP14 = false) }

            val request = RideRequestDto(
                pickup_lat = pickupLoc.lat,
                pickup_lng = pickupLoc.lng,
                destination_lat = destLoc.lat,
                destination_lng = destLoc.lng,
                dropoff_address = destName
            )

            val outcome = rideRepository.requestRide(key, request)
            _uiState.update { it.copy(isBooking = false) }

            when (outcome) {
                is Outcome.Success -> {
                    val res = outcome.data
                    if (res.status == "TIMED_OUT") {
                        _uiState.update { it.copy(isNoDriversAvailableP14 = true) }
                    } else {
                        _effects.emit(RideRequestEffect.NavigateToTracking(res.rideId))
                    }
                }
                is Outcome.Error -> {
                    val err = outcome.error
                    if (err is AppError.Api) {
                        when (err.code) {
                            ApiErrorCode.ACTIVE_RIDE_EXISTS -> {
                                val rideId = err.rideId ?: 0L
                                _effects.emit(RideRequestEffect.NavigateToTracking(rideId))
                            }
                            ApiErrorCode.ESTIMATE_EXPIRED -> {
                                _effects.emit(RideRequestEffect.ShowSnackbar("Price refreshed"))
                                fetchEstimate()
                            }
                            ApiErrorCode.NO_DRIVERS_AVAILABLE -> {
                                _uiState.update { it.copy(isNoDriversAvailableP14 = true) }
                            }
                            else -> {
                                _uiState.update { it.copy(bookingError = err.message ?: "Booking failed") }
                            }
                        }
                    } else {
                        _uiState.update { it.copy(bookingError = err.message ?: "Network error. Please try again.") }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        estimateTimerJob?.cancel()
    }
}

fun distanceInMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    val r = 6371000.0
    val dLat = Math.toRadians(lat2 - lat1)
    val dLon = Math.toRadians(lon2 - lon1)
    val a = Math.sin(dLat / 2) * Math.sin(dLat / 2) +
            Math.cos(Math.toRadians(lat1)) * Math.cos(Math.toRadians(lat2)) *
            Math.sin(dLon / 2) * Math.sin(dLon / 2)
    val c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a))
    return r * c
}
