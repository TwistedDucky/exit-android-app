package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RatePlaceUiState(
    val placeUuid: String = "",
    val placeName: String = "",
    val rating: Int = 0,
    val review: String = "",
    val isSubmitting: Boolean = false,
    val errorMessage: String? = null
)

sealed interface RatePlaceEffect {
    object Success : RatePlaceEffect
    object AlreadyRated : RatePlaceEffect
    data class Error(val message: String) : RatePlaceEffect
}

@HiltViewModel
class RatePlaceViewModel @Inject constructor(
    private val tourismRepository: TourismRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val placeUuid: String = savedStateHandle.get<String>("uuid") ?: ""
    val placeName: String = savedStateHandle.get<String>("name") ?: "Place"

    private val _uiState = MutableStateFlow(
        RatePlaceUiState(
            placeUuid = placeUuid,
            placeName = placeName
        )
    )
    val uiState: StateFlow<RatePlaceUiState> = _uiState.asStateFlow()

    private val _effects = Channel<RatePlaceEffect>(Channel.BUFFERED)
    val effects = _effects.receiveAsFlow()

    fun onRatingChanged(newRating: Int) {
        _uiState.update { it.copy(rating = newRating) }
    }

    fun onReviewChanged(newReview: String) {
        if (newReview.length <= 500) {
            _uiState.update { it.copy(review = newReview) }
        }
    }

    fun submitRating() {
        val current = _uiState.value
        if (current.rating < 1 || current.isSubmitting) return

        viewModelScope.launch {
            _uiState.update { it.copy(isSubmitting = true, errorMessage = null) }

            when (val result = tourismRepository.submitRating(placeUuid, current.rating, current.review)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    _effects.send(RatePlaceEffect.Success)
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isSubmitting = false) }
                    val err = result.error
                    if (err is AppError.Api && (err.code == ApiErrorCode.ALREADY_RATED || err.rawCode == "ALREADY_RATED")) {
                        _effects.send(RatePlaceEffect.AlreadyRated)
                    } else if (err is AppError.Api && err.code == ApiErrorCode.VALIDATION_ERROR) {
                        val msg = err.message?.ifEmpty { "Validation error." } ?: "Validation error."
                        _effects.send(RatePlaceEffect.Error(msg))
                    } else {
                        _effects.send(RatePlaceEffect.Error(err.message ?: "Failed to submit rating."))
                    }
                }
            }
        }
    }
}
