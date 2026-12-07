package com.exitcreations.exit.passenger.ride

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.LastTripStore
import com.exitcreations.exit.core.ride.RatingRepository
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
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
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed interface RideTrackingEffect {
    object NavigateToHome : RideTrackingEffect
    object NavigateToEstimate : RideTrackingEffect
    object NavigateToExploreHome : RideTrackingEffect
    data class ShowSnackbar(val message: String) : RideTrackingEffect
}

data class RideTrackingUiState(
    val rideId: Long = 0L,
    val rideView: RideView.PassengerRide? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val showCancelDialog: Boolean = false,
    val isCancelling: Boolean = false,
    val showRateDriverSheet: Boolean = false,
    val isSubmittingRating: Boolean = false,
    val isRated: Boolean = false
)

@HiltViewModel
class RideTrackingViewModel @Inject constructor(
    private val rideRepository: RideRepository,
    private val activeRideStore: ActiveRideStore,
    private val ratingRepository: RatingRepository,
    private val lastTripStore: LastTripStore
) : ViewModel() {

    private val _uiState = MutableStateFlow(RideTrackingUiState())
    val uiState: StateFlow<RideTrackingUiState> = _uiState.asStateFlow()

    private val _effects = MutableSharedFlow<RideTrackingEffect>(extraBufferCapacity = 5)
    val effects: SharedFlow<RideTrackingEffect> = _effects.asSharedFlow()

    private var pollJob: Job? = null
    private var currentRideId: Long = 0L

    fun init(rideId: Long) {
        currentRideId = rideId
        _uiState.update { it.copy(rideId = rideId, isLoading = true) }

        // Start observing ActiveRideStore and polling
        viewModelScope.launch {
            activeRideStore.ride.collect { ride ->
                if (ride is RideView.PassengerRide && ride.id == rideId.toString()) {
                    updateRideView(ride)
                }
            }
        }

        fetchAndStartPolling(rideId)
    }

    fun stopPolling() {
        pollJob?.cancel()
    }

    private fun fetchAndStartPolling(rideId: Long) {
        pollJob?.cancel()
        pollJob = viewModelScope.launch {
            while (true) {
                val outcome = rideRepository.getRide(rideId)
                if (outcome is Outcome.Success) {
                    val view = outcome.data
                    if (view is RideView.PassengerRide) {
                        updateRideView(view)
                    }
                } else if (outcome is Outcome.Error) {
                    _uiState.update { it.copy(isLoading = false, error = outcome.error.message) }
                }

                val currentStatus = _uiState.value.rideView?.status
                val pollInterval = when (currentStatus) {
                    RideStatus.PENDING -> 4000L // REQUESTED
                    RideStatus.ACCEPTED -> 10000L
                    else -> null
                }

                if (pollInterval == null) {
                    break
                }
                delay(pollInterval)
            }
        }
    }

    private fun updateRideView(ride: RideView.PassengerRide) {
        // Security rule: OTP is present in ride.otp when ACCEPTED, null otherwise.
        val safeOtp = if (ride.status == RideStatus.ACCEPTED) ride.otp else null
        val safeRide = ride.copy(otp = safeOtp)

        _uiState.update {
            it.copy(
                rideView = safeRide,
                isLoading = false
            )
        }
    }

    fun showCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = true) }
    }

    fun dismissCancelDialog() {
        _uiState.update { it.copy(showCancelDialog = false) }
    }

    fun confirmCancelRide() {
        _uiState.update { it.copy(showCancelDialog = false, isCancelling = true) }
        viewModelScope.launch {
            val outcome = rideRepository.cancelRide(currentRideId)
            _uiState.update { it.copy(isCancelling = false) }
            if (outcome is Outcome.Success) {
                activeRideStore.clear()
                _effects.emit(RideTrackingEffect.NavigateToHome)
            } else if (outcome is Outcome.Error) {
                _effects.emit(RideTrackingEffect.ShowSnackbar(outcome.error.message ?: "Failed to cancel ride"))
            }
        }
    }

    fun openRateDriverSheet() {
        _uiState.update { it.copy(showRateDriverSheet = true) }
    }

    fun dismissRateDriverSheet() {
        _uiState.update { it.copy(showRateDriverSheet = false) }
        viewModelScope.launch {
            activeRideStore.clear()
            _effects.emit(RideTrackingEffect.NavigateToHome)
        }
    }

    fun submitDriverRating(rating: Int, comment: String?) {
        _uiState.update { it.copy(isSubmittingRating = true) }
        viewModelScope.launch {
            val outcome = ratingRepository.submitRating(currentRideId, rating, comment)
            _uiState.update { it.copy(isSubmittingRating = false) }

            when (outcome) {
                is Outcome.Success -> {
                    activeRideStore.clear()
                    _uiState.update { it.copy(showRateDriverSheet = false, isRated = true) }
                    _effects.emit(RideTrackingEffect.ShowSnackbar("Thank you for your rating!"))
                    _effects.emit(RideTrackingEffect.NavigateToHome)
                }
                is Outcome.Error -> {
                    val err = outcome.error
                    if (err is AppError.Api && err.code == ApiErrorCode.ALREADY_RATED) {
                        activeRideStore.clear()
                        _uiState.update { it.copy(showRateDriverSheet = false, isRated = true) }
                        _effects.emit(RideTrackingEffect.ShowSnackbar("Already rated"))
                        _effects.emit(RideTrackingEffect.NavigateToHome)
                    } else {
                        _effects.emit(RideTrackingEffect.ShowSnackbar(err.message ?: "Rating failed"))
                    }
                }
            }
        }
    }

    fun onDoneCompletedRide() {
        viewModelScope.launch {
            activeRideStore.clear()
            _effects.emit(RideTrackingEffect.NavigateToHome)
        }
    }

    fun onBookAnotherRide() {
        viewModelScope.launch {
            activeRideStore.clear()
            _effects.emit(RideTrackingEffect.NavigateToHome)
        }
    }

    fun onGoHome() {
        viewModelScope.launch {
            activeRideStore.clear()
            _effects.emit(RideTrackingEffect.NavigateToExploreHome)
        }
    }

    fun onTryAgainOrFindAnotherDriver() {
        viewModelScope.launch {
            activeRideStore.clear()
            if (lastTripStore.lastDestination != null) {
                _effects.emit(RideTrackingEffect.NavigateToEstimate)
            } else {
                _effects.emit(RideTrackingEffect.NavigateToHome)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollJob?.cancel()
    }
}
