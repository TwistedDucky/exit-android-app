package com.exitcreations.exit.passenger.history

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.HistoryResponseDto
import com.exitcreations.exit.core.network.api.HistoryRideDto
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PassengerHistoryViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var rideRepository: FakeRideRepository
    private lateinit var viewModel: PassengerHistoryViewModel

    @Before
    fun setup() {
        rideRepository = FakeRideRepository()
    }

    @Test
    fun `loads initial history on init`() = runTest {
        val rides = listOf(
            HistoryRideDto(
                ride_id = 1L,
                status = "COMPLETED",
                dropoff_name = "Alleppey",
                est_fare = "100.00",
                created_at = "2026-12-06T10:00:00Z",
                can_rate = true
            )
        )
        rideRepository.getHistoryResult = Outcome.Success(
            HistoryResponseDto(rides = rides, total = 1, page = 1, total_pages = 1, page_size = 10)
        )

        viewModel = PassengerHistoryViewModel(rideRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertEquals(1, state.rides.size)
        assertEquals("Alleppey", state.rides.first().dropoff_name)
        assertFalse(state.isLoadingInitial)
    }
}
