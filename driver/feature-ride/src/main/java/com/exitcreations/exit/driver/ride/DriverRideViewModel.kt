package com.exitcreations.exit.driver.ride

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.navigation.toRoute
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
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
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverRideUiState(
    val rideId: Long = 0L,
    val rideStatus: RideStatus = RideStatus.ACCEPTED,
    val passengerFirstName: String = "",
    val passengerPhone: String = "",
    val pickupLatLng: LatLng? = null,
    val dropoffLatLng: LatLng? = null,
    val pickupDistanceKm: Double = 0.0,
    val totalDistanceKm: Double = 0.0,
    val fare: String = "0",
    val dropoffName: String = "",
    val otpValue: String = "",
    val isOtpError: Boolean = false,
    val isOtpLocked: Boolean = false,
    val attemptsLeftText: String = "",
    val cancelledCopyText: String = "You're back at the front of the queue.",
    val showCancelDialog: Boolean = false,
    val isSubmitting: Boolean = false,
    val isLoading: Boolean = true
)

sealed interface DriverRideUiEvent {
    data class ShowSnackbar(val message: String) : DriverRideUiEvent
    object NavigateToHome : DriverRideUiEvent
    object PerformHapticFeedback : DriverRideUiEvent
    object StopService : DriverRideUiEvent
}

@HiltViewModel
class DriverRideViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rideRepository: RideRepository,
    private val standsRepository: StandsRepository,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    val rideId: Long = try {
        savedStateHandle.toRoute<DriverRideRoute>().rideId
    } catch (e: Throwable) {
        savedStateHandle.get<Long>("rideId")
            ?: (savedStateHandle.get<String>("rideId")?.toLongOrNull() ?: 0L)
    }

    private val _uiState = MutableStateFlow(DriverRideUiState(rideId = rideId))
    val uiState: StateFlow<DriverRideUiState> = _uiState.asStateFlow()

    private val _uiEvent = MutableSharedFlow<DriverRideUiEvent>(replay = 1, extraBufferCapacity = 5)
    val uiEvent: SharedFlow<DriverRideUiEvent> = _uiEvent.asSharedFlow()

    private var pollJob: Job? = null

    init {
        val activeRide = activeRideStore.ride.value
        if (activeRide != null && (activeRide.id == rideId.toString() || rideId == 0L)) {
            updateFromRideView(activeRide)
        }
        loadRideDetails()
        observeActiveRide()
    }

    private fun observeActiveRide() {
        viewModelScope.launch {
            activeRideStore.ride.collect { rideView ->
                if (rideView != null && (rideView.id == rideId.toString() || rideId == 0L)) {
                    updateFromRideView(rideView)
                }
            }
        }
    }

    fun loadRideDetails() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }
            val outcome = rideRepository.getRide(rideId)
            if (outcome is Outcome.Success) {
                updateFromRideView(outcome.data)
                startPolling()
            } else if (outcome is Outcome.Error) {
                _uiEvent.emit(DriverRideUiEvent.ShowSnackbar("Could not load ride details"))
            }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

    private fun updateFromRideView(rideView: RideView) {
        when (rideView) {
            is RideView.DriverAssignedRide -> {
                _uiState.update {
                    val newStatus = if (it.rideStatus == RideStatus.COMPLETED && rideView.status == RideStatus.ACCEPTED) {
                        RideStatus.COMPLETED
                    } else {
                        rideView.status
                    }
                    it.copy(
                        rideStatus = newStatus,
                        passengerFirstName = rideView.passengerFirstName,
                        passengerPhone = rideView.passengerPhone,
                        pickupLatLng = rideView.pickupLatLng,
                        dropoffLatLng = rideView.dropoffLatLng,
                        pickupDistanceKm = rideView.pickupDistanceKm,
                        totalDistanceKm = rideView.totalDistanceKm,
                        fare = rideView.fare,
                        dropoffName = rideView.dropoffName.ifBlank { it.dropoffName }
                    )
                }
                if (rideView.status == RideStatus.COMPLETED) {
                    _uiEvent.tryEmit(DriverRideUiEvent.StopService)
                } else if (rideView.status == RideStatus.CANCELLED) {
                    checkPassengerCancelledCopy()
                }
            }
            is RideView.PassengerRide -> {
                _uiState.update {
                    it.copy(
                        rideStatus = rideView.status,
                        dropoffName = rideView.dropoffName.ifBlank { it.dropoffName },
                        fare = rideView.fare.ifBlank { it.fare }
                    )
                }
                if (rideView.status == RideStatus.COMPLETED) {
                    _uiEvent.tryEmit(DriverRideUiEvent.StopService)
                } else if (rideView.status == RideStatus.CANCELLED) {
                    checkPassengerCancelledCopy()
                }
            }
            else -> {}
        }
    }

    fun stopPolling() {
        pollJob?.cancel()
    }

    private fun startPolling() {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (isActive) {
                delay(10000L)
                val outcome = rideRepository.getRide(rideId)
                if (outcome is Outcome.Success) {
                    updateFromRideView(outcome.data)
                }
            }
        }
    }

    fun onOtpChange(newOtp: String) {
        if (_uiState.value.isOtpLocked || _uiState.value.isSubmitting) return
        val digits = newOtp.filter { it.isDigit() }.take(4)
        _uiState.update { it.copy(otpValue = digits, isOtpError = false) }

        if (digits.length == 4) {
            verifyOtp(digits)
        }
    }

    fun verifyOtp(otp: String = _uiState.value.otpValue) {
        if (otp.length != 4 || _uiState.value.isSubmitting || _uiState.value.isOtpLocked) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, isOtpError = false) }
            val outcome = rideRepository.verifyOtp(rideId, otp)
            when (outcome) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(
                            rideStatus = RideStatus.COMPLETED,
                            isSubmitting = false
                        )
                    }
                    viewModelScope.launch {
                        activeRideStore.refresh(rideId.toString())
                    }
                    _uiEvent.emit(DriverRideUiEvent.StopService)
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val err = outcome.error
                    if (err is AppError.Api) {
                        if (err.httpCode == 429 || err.code == ApiErrorCode.OTP_LOCKED) {
                            _uiState.update { it.copy(isOtpLocked = true) }
                            _uiEvent.emit(DriverRideUiEvent.ShowSnackbar("Too many failed attempts. Code locked."))
                        } else if (err.httpCode == 400 || err.code == ApiErrorCode.WRONG_OTP) {
                            val attemptsText = (err.message ?: "").ifEmpty { "Wrong OTP" }
                            _uiState.update {
                                it.copy(
                                    otpValue = "",
                                    isOtpError = true,
                                    attemptsLeftText = attemptsText
                                )
                            }
                            _uiEvent.emit(DriverRideUiEvent.PerformHapticFeedback)
                            _uiEvent.emit(DriverRideUiEvent.ShowSnackbar(attemptsText))
                        } else if (err.httpCode == 409 || err.code == ApiErrorCode.INVALID_STATE) {
                            loadRideDetails()
                        } else {
                            val msg = (err.message ?: "").ifEmpty { "Verification failed" }
                            _uiEvent.emit(DriverRideUiEvent.ShowSnackbar(msg))
                        }
                    } else {
                        _uiEvent.emit(DriverRideUiEvent.ShowSnackbar("Network error verifying code"))
                    }
                }
            }
        }
    }

    fun showCancelDialog(show: Boolean) {
        _uiState.update { it.copy(showCancelDialog = show) }
    }

    fun cancelRide() {
        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, showCancelDialog = false) }
            val outcome = rideRepository.cancelRide(rideId)
            when (outcome) {
                is Outcome.Success -> {
                    activeRideStore.clear()
                    _uiEvent.emit(DriverRideUiEvent.ShowSnackbar("Ride cancelled"))
                    _uiEvent.emit(DriverRideUiEvent.NavigateToHome)
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val msg = (outcome.error.message ?: "").ifEmpty { "Cancel failed" }
                    _uiEvent.emit(DriverRideUiEvent.ShowSnackbar(msg))
                }
            }
        }
    }

    private fun checkPassengerCancelledCopy() {
        viewModelScope.launch {
            val statusOutcome = standsRepository.getDriverStatus()
            val isDriverOnline = statusOutcome is Outcome.Success && statusOutcome.data
            val copy = if (isDriverOnline) {
                "You're back at the front of the queue."
            } else {
                "Go online again to receive rides."
            }
            _uiState.update { it.copy(cancelledCopyText = copy) }
        }
    }

    fun goHome() {
        viewModelScope.launch {
            activeRideStore.clear()
            _uiEvent.emit(DriverRideUiEvent.NavigateToHome)
        }
    }

    public override fun onCleared() {
        pollJob?.cancel()
        super.onCleared()
    }
}
