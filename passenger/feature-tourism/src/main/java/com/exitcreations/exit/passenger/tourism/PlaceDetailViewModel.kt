package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.Outcome
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PlaceDetailUiState(
    val placeDetail: PlaceDetail? = null,
    val ratingsPage: RatingsPage? = null,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val userRating: Int? = null,
    val snackbarMessage: String? = null
)

@HiltViewModel
class PlaceDetailViewModel @Inject constructor(
    private val tourismRepository: TourismRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val placeUuid: String = savedStateHandle.get<String>("uuid") ?: ""

    private val _uiState = MutableStateFlow(PlaceDetailUiState())
    val uiState: StateFlow<PlaceDetailUiState> = _uiState.asStateFlow()

    init {
        loadDetailAndRatings()
    }

    fun loadDetailAndRatings() {
        if (placeUuid.isEmpty()) return
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }

            val detailDeferred = async { tourismRepository.getPlaceDetail(placeUuid) }
            val ratingsDeferred = async { tourismRepository.getPlaceRatings(placeUuid, page = 1) }

            val detailOutcome = detailDeferred.await()
            val ratingsOutcome = ratingsDeferred.await()

            var detailData: PlaceDetail? = null
            var ratingsData: RatingsPage? = null
            var errMsg: String? = null

            when (detailOutcome) {
                is Outcome.Success -> detailData = detailOutcome.data
                is Outcome.Error -> errMsg = "Failed to load place details"
            }

            if (ratingsOutcome is Outcome.Success) {
                ratingsData = ratingsOutcome.data
            }

            val mineRating = ratingsData?.ratings?.firstOrNull { it.isMine }?.rating

            _uiState.update {
                it.copy(
                    placeDetail = detailData,
                    ratingsPage = ratingsData,
                    isLoading = false,
                    errorMessage = errMsg,
                    userRating = mineRating
                )
            }
        }
    }

    fun onToggleSave() {
        val currentDetail = _uiState.value.placeDetail ?: return
        val newSaveState = !currentDetail.isSaved

        // Optimistic update
        _uiState.update {
            it.copy(placeDetail = currentDetail.copy(isSaved = newSaveState))
        }

        viewModelScope.launch {
            val result = if (newSaveState) {
                tourismRepository.savePlace(currentDetail.uuid)
            } else {
                tourismRepository.deleteSavedPlace(currentDetail.uuid)
            }

            if (result is Outcome.Error) {
                // Rollback and notify
                _uiState.update {
                    it.copy(
                        placeDetail = currentDetail.copy(isSaved = !newSaveState),
                        snackbarMessage = "Failed to update saved place."
                    )
                }
            }
        }
    }

    fun onSnackbarShown() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }
}
