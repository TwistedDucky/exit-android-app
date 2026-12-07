package com.exitcreations.exit.driver.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PageEnvelope
import com.exitcreations.exit.core.model.Paginator
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.network.api.RatingDto
import com.exitcreations.exit.core.ride.DriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverRatingsUiState(
    val ratings: List<RatingDto> = emptyList(),
    val driverDetails: DriverDetailsDto? = null,
    val isLoadingInitial: Boolean = false,
    val isLoadingMore: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val totalRatings: Int = 0
)

@HiltViewModel
class DriverRatingsViewModel @Inject constructor(
    private val driverRepository: DriverRepository
) : ViewModel() {

    private val _details = MutableStateFlow<DriverDetailsDto?>(null)

    private val paginator = Paginator<RatingDto>(
        initialPage = 1,
        keySelector = { it.id },
        onRequest = { nextPage ->
            when (val result = driverRepository.getRatings(page = nextPage)) {
                is Outcome.Success -> {
                    val dto = result.data
                    Outcome.Success(
                        PageEnvelope(
                            items = dto.ratings,
                            total = dto.total,
                            page = dto.page,
                            totalPages = dto.totalPages,
                            pageSize = dto.pageSize
                        )
                    )
                }
                is Outcome.Error -> Outcome.Error(result.error)
            }
        }
    )

    val uiState: StateFlow<DriverRatingsUiState> = combine(
        paginator.state,
        _details
    ) { pState, details ->
        DriverRatingsUiState(
            ratings = pState.items,
            driverDetails = details,
            isLoadingInitial = pState.isLoadingInitial,
            isLoadingMore = pState.isLoadingMore,
            error = pState.error?.message,
            page = pState.currentPage,
            totalPages = pState.totalPages,
            totalRatings = pState.totalItems
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = DriverRatingsUiState()
    )

    init {
        loadInitial()
        loadDriverDetails()
    }

    fun loadInitial() {
        viewModelScope.launch {
            paginator.loadInitial()
        }
    }

    fun loadNextPage() {
        viewModelScope.launch {
            paginator.loadNextPage()
        }
    }

    fun loadDriverDetails() {
        viewModelScope.launch {
            when (val result = driverRepository.getDriverDetails()) {
                is Outcome.Success -> {
                    _details.value = result.data
                }
                is Outcome.Error -> {}
            }
        }
    }
}
