package com.exitcreations.exit.driver.ride

import android.os.SystemClock
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.GeometryDto
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverOfferUiState(
    val rideId: Long = 0L,
    val pickupDistanceKm: Double = 0.0,
    val totalDistanceKm: Double = 0.0,
    val dropoffName: String = "",
    val geometry: GeometryDto? = null,
    val remainingSeconds: Int = 30,
    val totalSeconds: Int = 30,
    val isPending: Boolean = true,
    val isSubmitting: Boolean = false,
    val isLoading: Boolean = true
)

sealed interface DriverOfferUiEvent {
    data class ShowSnackbar(val message: String) : DriverOfferUiEvent
    data class NavigateToRide(val rideId: Long) : DriverOfferUiEvent
    object NavigateToHome : DriverOfferUiEvent
    object VibrateOnce : DriverOfferUiEvent
    object StopServiceLocally : DriverOfferUiEvent
}

@HiltViewModel
class DriverOfferViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rideRepository: RideRepository,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    private val routePickupKm = try { savedStateHandle.toRoute<DriverOfferRoute>().pickupDistanceKm } catch (e: Throwable) { savedStateHandle.get<Double>("pickupDistanceKm") }
    private val routeTotalKm = try { savedStateHandle.toRoute<DriverOfferRoute>().totalDistanceKm } catch (e: Throwable) { savedStateHandle.get<Double>("totalDistanceKm") }
    private val routeExpiresIn = try { savedStateHandle.toRoute<DriverOfferRoute>().expiresInS } catch (e: Throwable) { savedStateHandle.get<Int>("expiresInS") }
    private val routeDropoff = try { savedStateHandle.toRoute<DriverOfferRoute>().dropoffName } catch (e: Throwable) { savedStateHandle.get<String>("dropoffName") }

    val rideId: Long = try {
        savedStateHandle.toRoute<DriverOfferRoute>().rideId
    } catch (e: Throwable) {
        savedStateHandle.get<Long>("rideId")
            ?: (savedStateHandle.get<String>("rideId")?.toLongOrNull() ?: 0L)
    }

    private val _uiState = MutableStateFlow(
        DriverOfferUiState(
            rideId = rideId,
            pickupDistanceKm = routePickupKm ?: 0.0,
            totalDistanceKm = routeTotalKm ?: 0.0,
            dropoffName = routeDropoff ?: "",
            remainingSeconds = routeExpiresIn ?: 30,
            totalSeconds = routeExpiresIn ?: 30
        )
    )
    val uiState: StateFlow<DriverOfferUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<DriverOfferUiEvent>(replay = 1, extraBufferCapacity = 5)
    val uiEvent: SharedFlow<DriverOfferUiEvent> = _uiEvent.asSharedFlow()

    private var deadlineElapsedRealtime: Long = 0L
    private var pollJob: Job? = null
    private var tickJob: Job? = null

    init {
        _uiEvent.tryEmit(DriverOfferUiEvent.VibrateOnce)
        loadOfferAndGeometry()
    }

    fun loadOfferAndGeometry() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            val rideDeferred = async { rideRepository.getRide(rideId) }
            val geomDeferred = async { rideRepository.getGeometry(rideId) }

            val rideOutcome = rideDeferred.await()
            val geomOutcome = geomDeferred.await()

            if (geomOutcome is Outcome.Success) {
                _uiState.update { it.copy(geometry = geomOutcome.data.geometry) }
            } else {
                _uiState.update { it.copy(geometry = null) }
            }

            if (rideOutcome is Outcome.Success) {
                val rideView = rideOutcome.data
                if (rideView is RideView.DriverOffer) {
                    val expiresIn = rideView.expiresInS
                    deadlineElapsedRealtime = currentElapsedRealtime() + expiresIn * 1000L

                    _uiState.update {
                        it.copy(
                            pickupDistanceKm = rideView.pickupDistanceKm,
                            totalDistanceKm = rideView.totalDistanceKm,
                            dropoffName = rideView.dropoffName,
                            remainingSeconds = expiresIn,
                            totalSeconds = expiresIn,
                            isPending = true,
                            isLoading = false
                        )
                    }

                    startPollingAndTicking()
                } else {
                    _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Ride request no longer pending"))
                    _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                }
            } else if (rideOutcome is Outcome.Error) {
                _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Could not fetch offer details"))
                _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
            }
        }
    }

    private fun currentElapsedRealtime(): Long {
        return try {
            SystemClock.elapsedRealtime()
        } catch (e: Throwable) {
            System.currentTimeMillis()
        }
    }

    fun stopPollingAndTicking() {
        pollJob?.cancel()
        tickJob?.cancel()
    }

    private fun startPollingAndTicking() {
        pollJob?.cancel()
        tickJob?.cancel()

        // Tick countdown every 250ms
        tickJob = viewModelScope.launch {
            while (isActive) {
                val remainingMs = deadlineElapsedRealtime - currentElapsedRealtime()
                val remSec = (remainingMs / 1000L).coerceAtLeast(0L).toInt()
                _uiState.update { it.copy(remainingSeconds = remSec) }

                if (remSec <= 0) {
                    _uiState.update { it.copy(isPending = false) }
                    _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Offer expired"))
                    _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                    break
                }
                delay(250L)
            }
        }

        // Poll ride state every 3s
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(3000L)
                val outcome = rideRepository.getRide(rideId)
                if (outcome is Outcome.Success) {
                    val rideView = outcome.data
                    if (rideView !is RideView.DriverOffer || rideView.myRequestState != "PENDING") {
                        _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Offer no longer available"))
                        _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                        break
                    }
                }
            }
        }
    }

    fun acceptOffer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            stopPollingAndTicking()
            val outcome = rideRepository.acceptRide(rideId)
            when (outcome) {
                is Outcome.Success -> {
                    _uiEvent.emit(DriverOfferUiEvent.StopServiceLocally)
                    activeRideStore.refresh(rideId.toString())
                    _uiEvent.emit(DriverOfferUiEvent.NavigateToRide(rideId))
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val err = outcome.error
                    if (err is AppError.Api) {
                        when (err.code) {
                            ApiErrorCode.REQUEST_EXPIRED -> {
                                _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Request expired"))
                                _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                            }
                            ApiErrorCode.INVALID_STATE -> {
                                loadOfferAndGeometry()
                            }
                            ApiErrorCode.ACTIVE_RIDE_EXISTS -> {
                                _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Active ride already exists"))
                                _uiEvent.emit(DriverOfferUiEvent.NavigateToRide(rideId))
                            }
                            ApiErrorCode.NOT_YOUR_RIDE -> {
                                _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Not your ride"))
                                _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                            }
                            else -> {
                                val msg = (err.message ?: "").ifEmpty { "Accept failed" }
                                _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar(msg))
                                startPollingAndTicking()
                            }
                        }
                    } else {
                        _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Network error accepting offer"))
                        startPollingAndTicking()
                    }
                }
            }
        }
    }

    fun declineOffer() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true) }
            stopPollingAndTicking()
            val outcome = rideRepository.declineRide(rideId)
            when (outcome) {
                is Outcome.Success -> {
                    _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Offer declined"))
                    _uiEvent.emit(DriverOfferUiEvent.NavigateToHome)
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _uiEvent.emit(DriverOfferUiEvent.ShowSnackbar("Network error declining offer"))
                    startPollingAndTicking()
                }
            }
        }
    }

    public override fun onCleared() {
        pollJob?.cancel()
        tickJob?.cancel()
        super.onCleared()
    }
}
