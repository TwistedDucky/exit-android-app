package com.exitcreations.exit.driver.account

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
class DriverRidesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var rideRepository: FakeRideRepository
    private lateinit var viewModel: DriverRidesViewModel

    @Before
    fun setup() {
        rideRepository = FakeRideRepository()
    }

    @Test
    fun `loads driver ride history on init`() = runTest {
        val rides = listOf(
            HistoryRideDto(
                ride_id = 53L,
                status = "COMPLETED",
                dropoff_name = "Alleppey Backwaters",
                est_fare = "85.00",
                created_at = "2026-12-06T10:23:00Z",
                counterpart_first_name = "Anjali"
            )
        )
        rideRepository.getHistoryResult = Outcome.Success(
            HistoryResponseDto(rides = rides, total = 1, page = 1, totalPages = 1, pageSize = 10)
        )

        viewModel = DriverRidesViewModel(rideRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertEquals(1, state.rides.size)
        assertEquals("Alleppey Backwaters", state.rides.first().dropoff_name)
        assertEquals("Anjali", state.rides.first().counterpart_first_name)
        assertFalse(state.isLoadingInitial)
    }

    @Test
    fun `loadNextPage appends driver rides from page 2`() = runTest {
        val ride1 = HistoryRideDto(53L, "COMPLETED", "Alleppey", "85.00", "2026-12-06T10:00:00Z")
        val ride2 = HistoryRideDto(54L, "COMPLETED", "Kochi", "120.00", "2026-12-06T11:00:00Z")

        rideRepository.getHistoryHandler = { _, page ->
            val rides = if (page == 1) listOf(ride1) else listOf(ride2)
            Outcome.Success(
                HistoryResponseDto(rides = rides, total = 2, page = page, totalPages = 2, pageSize = 1)
            )
        }

        viewModel = DriverRidesViewModel(rideRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(1, viewModel.uiState.value.rides.size)

        viewModel.loadNextPage()

        val state = viewModel.uiState.value
        assertEquals(2, state.rides.size)
        assertEquals(53L, state.rides[0].ride_id)
        assertEquals(54L, state.rides[1].ride_id)
        assertEquals(2, state.page)
    }
}
