package com.exitcreations.exit.passenger.history

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PageEnvelope
import com.exitcreations.exit.core.model.Paginator
import com.exitcreations.exit.core.network.api.HistoryRideDto
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideView
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PassengerHistoryUiState(
    val rides: List<HistoryRideDto> = emptyList(),
    val activeRide: RideView? = null,
    val isLoadingInitial: Boolean = false,
    val isLoadingMore: Boolean = false,
    val isRefreshing: Boolean = false,
    val error: String? = null,
    val page: Int = 1,
    val totalPages: Int = 1,
    val totalRides: Int = 0
)

@HiltViewModel
class PassengerHistoryViewModel @Inject constructor(
    private val rideRepository: RideRepository
) : ViewModel() {

    private val _activeRide = MutableStateFlow<RideView?>(null)
    private val _isRefreshing = MutableStateFlow(false)

    private val paginator = Paginator<HistoryRideDto>(
        initialPage = 1,
        keySelector = { it.ride_id },
        onRequest = { nextPage ->
            when (val result = rideRepository.getHistory(role = "passenger", page = nextPage)) {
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

    val uiState: StateFlow<PassengerHistoryUiState> = combine(
        paginator.state,
        _activeRide,
        _isRefreshing
    ) { pState, activeRide, refreshing ->
        PassengerHistoryUiState(
            rides = pState.items,
            activeRide = activeRide,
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
        initialValue = PassengerHistoryUiState()
    )

    init {
        loadInitial()
        checkActiveRide()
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
            checkActiveRide()
            _isRefreshing.value = false
        }
    }

    fun checkActiveRide() {
        viewModelScope.launch {
            when (val result = rideRepository.getActiveRide("passenger")) {
                is Outcome.Success -> {
                    _activeRide.value = result.data
                }
                is Outcome.Error -> {}
            }
        }
    }
}
