package com.exitcreations.exit.passenger.history

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.RatingRepository
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RideDetailUiState(
    val rideId: Long = 0L,
    val ride: RideView? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val myRating: Int? = null,
    val canRate: Boolean = false,
    val ratingInput: Int = 5,
    val reviewInput: String = "",
    val isSubmittingRating: Boolean = false,
    val ratingSuccess: Boolean = false,
    val ratingError: String? = null
)

@HiltViewModel
class RideDetailViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val rideRepository: RideRepository,
    private val ratingRepository: RatingRepository
) : ViewModel() {

    private val rideId: Long = savedStateHandle.get<Long>("rideId") ?: 0L
    private val initialMyRating: Int? = savedStateHandle.get<Int>("myRating")
    private val initialCanRate: Boolean = savedStateHandle.get<Boolean>("canRate") ?: false

    private val _uiState = MutableStateFlow(
        RideDetailUiState(
            rideId = rideId,
            myRating = initialMyRating,
            canRate = initialCanRate,
            ratingInput = initialMyRating ?: 5
        )
    )
    val uiState: StateFlow<RideDetailUiState> = _uiState.asStateFlow()

    init {
        loadRideDetail()
    }

    fun loadRideDetail() {
        if (rideId <= 0L) {
            _uiState.update { it.copy(isLoading = false, error = "Invalid ride ID") }
            return
        }

        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = rideRepository.getRide(rideId)) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(
                            ride = result.data,
                            isLoading = false
                        )
                    }
                }
                is Outcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.error.message ?: "Failed to load ride detail"
                        )
                    }
                }
            }
        }
    }

    fun onRatingInputChanged(rating: Int) {
        _uiState.update { it.copy(ratingInput = rating, ratingError = null) }
    }

    fun onReviewInputChanged(review: String) {
        _uiState.update { it.copy(reviewInput = review, ratingError = null) }
    }

    fun submitRating() {
        val current = _uiState.value
        if (current.rideId <= 0L) return

        _uiState.update { it.copy(isSubmittingRating = true, ratingError = null) }
        viewModelScope.launch {
            val result = ratingRepository.submitRating(
                rideId = current.rideId,
                rating = current.ratingInput,
                review = current.reviewInput.ifBlank { null }
            )

            when (result) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(
                            isSubmittingRating = false,
                            myRating = current.ratingInput,
                            canRate = false,
                            ratingSuccess = true
                        )
                    }
                }
                is Outcome.Error -> {
                    val appErr = result.error
                    if (appErr is AppError.Api && appErr.code == ApiErrorCode.ALREADY_RATED) {
                        _uiState.update {
                            it.copy(
                                isSubmittingRating = false,
                                myRating = current.ratingInput,
                                canRate = false,
                                ratingError = "You have already rated this ride."
                            )
                        }
                    } else {
                        _uiState.update {
                            it.copy(
                                isSubmittingRating = false,
                                ratingError = appErr.message ?: "Failed to submit rating"
                            )
                        }
                    }
                }
            }
        }
    }
}
