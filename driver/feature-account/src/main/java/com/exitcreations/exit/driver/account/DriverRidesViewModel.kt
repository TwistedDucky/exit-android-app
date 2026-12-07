package com.exitcreations.exit.driver.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PageEnvelope
import com.exitcreations.exit.core.model.Paginator
import com.exitcreations.exit.core.network.api.HistoryRideDto
import com.exitcreations.exit.core.ride.RideRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverRidesUiState(
    val rides: List<HistoryRideDto> = emptyList(),
    val isLoadingInitial: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val totalRides: Int = 0
)

@HiltViewModel
class DriverRidesViewModel @Inject constructor(
    private val rideRepository: RideRepository
) : ViewModel() {

    private val _isRefreshing = MutableStateFlow(false)

    private val paginator = Paginator<HistoryRideDto>(
        initialPage = 1,
        keySelector = { it.ride_id },
        onRequest = { nextPage ->
            when (val result = rideRepository.getHistory(role = "driver", page = nextPage)) {
                is Outcome.Success -> {
                    val dto = result.data
                    Outcome.Success(
                        PageEnvelope(
                            items = dto.rides,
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

    val uiState: StateFlow<DriverRidesUiState> = combine(
        paginator.state,
        _isRefreshing
    ) { pState, refreshing ->
        DriverRidesUiState(
            rides = pState.items,
            isLoadingInitial = pState.isLoadingInitial,
            isLoadingMore = pState.isLoadingMore,
            isRefreshing = refreshing,
            error = pState.error?.message,
            page = pState.currentPage,
            totalPages = pState.totalPages,
            totalRides = pState.totalItems
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.Lazily,
        initialValue = DriverRidesUiState()
    )

    init {
        loadInitial()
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

    fun refresh() {
        viewModelScope.launch {
            _isRefreshing.value = true
            paginator.reset()
            paginator.loadInitial()
            _isRefreshing.value = false
        }
    }
}
