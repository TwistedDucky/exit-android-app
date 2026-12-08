package com.exitcreations.exit.driver.ride

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.network.api.VerifyOtpResponseDto
import com.exitcreations.exit.core.network.dto.DriverAssignedDto
import com.exitcreations.exit.core.network.dto.LatLngDto
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.toDomain
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.FakeStandsRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverRideViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRideRepository: FakeRideRepository
    private lateinit var fakeStandsRepository: FakeStandsRepository
    private lateinit var activeRideStore: ActiveRideStore

    private val assignedDto = DriverAssignedDto(
        ride_id = 101L,
        status = "ACCEPTED",
        passenger_first_name = "Anjali",
        passenger_phone = "9876543210",
        pickup = LatLngDto(11.87, 75.37),
        dropoff = LatLngDto(11.90, 75.40),
        pickup_distance_km = 0.4,
        dropoff_name = "Backwaters",
        total_distance_km = 6.4,
        est_fare = "85"
    )

    @Before
    fun setup() {
        fakeRideRepository = FakeRideRepository()
        fakeStandsRepository = FakeStandsRepository()
        activeRideStore = ActiveRideStore(
            rideRepository = fakeRideRepository,
            appRole = Role.DRIVER,
            rideEventBus = RideEventBus()
        )
    }

    private fun createViewModel(rideId: Long = 101L): DriverRideViewModel {
        val savedStateHandle = SavedStateHandle().apply {
            set("rideId", rideId)
        }
        return DriverRideViewModel(
            savedStateHandle = savedStateHandle,
            rideRepository = fakeRideRepository,
            standsRepository = fakeStandsRepository,
            activeRideStore = activeRideStore
        )
    }

    @Test
    fun testD11WrongOtpAndOtpLocked() = runTest {
        val assignedRideView = assignedDto.toDomain()
        fakeRideRepository.getRideResult = Outcome.Success(assignedRideView)

        val viewModel = createViewModel(101L)
        viewModel.stopPolling()

        viewModel.uiEvent.test {
            // 1. WRONG_OTP
            fakeRideRepository.verifyOtpResult = Outcome.Error(
                AppError.Api(
                    httpCode = 400,
                    code = ApiErrorCode.WRONG_OTP,
                    message = "2 attempts left"
                )
            )
            viewModel.verifyOtp("1234")

            val hapticEvent = awaitItem()
            assertEquals(DriverRideUiEvent.PerformHapticFeedback, hapticEvent)

            val snackbarEvent = awaitItem() as DriverRideUiEvent.ShowSnackbar
            assertEquals("2 attempts left", snackbarEvent.message)

            val stateAfterWrong = viewModel.uiState.value
            assertTrue(stateAfterWrong.isOtpError)
            assertEquals("", stateAfterWrong.otpValue)

            // 2. OTP_LOCKED
            fakeRideRepository.verifyOtpResult = Outcome.Error(
                AppError.Api(
                    httpCode = 429,
                    code = ApiErrorCode.OTP_LOCKED,
                    message = "Too many attempts"
                )
            )
            viewModel.verifyOtp("5678")

            val lockedSnackbar = awaitItem() as DriverRideUiEvent.ShowSnackbar
            assertTrue(lockedSnackbar.message.contains("locked"))

            val stateAfterLocked = viewModel.uiState.value
            assertTrue(stateAfterLocked.isOtpLocked)
        }
        viewModel.onCleared()
    }

    @Test
    fun testD12CompletionStopsService() = runTest {
        val assignedRideView = assignedDto.toDomain()
        fakeRideRepository.getRideResult = Outcome.Success(assignedRideView)
        fakeRideRepository.verifyOtpResult = Outcome.Success(VerifyOtpResponseDto(101L, "COMPLETED"))

        val viewModel = createViewModel(101L)

        // Count before verifyOtp
        val countBefore = fakeRideRepository.getRideCount

        viewModel.uiEvent.test {
            viewModel.verifyOtp("4821")

            val stopEvent = awaitItem()
            assertEquals(DriverRideUiEvent.StopServiceLocally, stopEvent)
        }

        val state = viewModel.uiState.value
        assertEquals(RideStatus.COMPLETED, state.rideStatus)

        // Ensure polling stopped
        advanceTimeBy(30000L)
        assertEquals(countBefore, fakeRideRepository.getRideCount)

        viewModel.onCleared()
    }

    @Test
    fun testD13PassengerCancelledQueueCheck() = runTest {
        val cancelledDto = assignedDto.copy(status = "CANCELLED")
        val cancelledRideView = cancelledDto.toDomain()
        fakeRideRepository.getRideResult = Outcome.Success(cancelledRideView)
        fakeStandsRepository.getDriverStatusResult = Outcome.Success(true)

        val viewModel = createViewModel(101L)
        viewModel.stopPolling()

        kotlinx.coroutines.delay(100L)

        val state = viewModel.uiState.value
        assertEquals(RideStatus.CANCELLED, state.rideStatus)
        assertEquals("You're back at the front of the queue.", state.cancelledCopyText)
        viewModel.onCleared()
    }

    @Test
    fun testTerminalStateStopsPollingAndNoDuplicates() = runTest {
        val assignedRideView = assignedDto.toDomain()
        fakeRideRepository.getRideResult = Outcome.Success(assignedRideView)

        val viewModel = createViewModel(101L) // starts polling (count = 1)
        
        // Wait for first tick
        advanceTimeBy(10001L)
        // count = 2
        
        // Call loadRideDetails to simulate recomposition / re-entry
        viewModel.loadRideDetails() 
        // count = 3
        advanceTimeBy(10001L)
        // If two loops run, count = 5. If one, count = 4.
        assertEquals(4, fakeRideRepository.getRideCount)
        
        // Mock terminal status
        fakeRideRepository.getRideResult = Outcome.Success(assignedDto.copy(status = "COMPLETED").toDomain())
        advanceTimeBy(10001L)
        // count = 5 (sees COMPLETED and breaks)
        
        val countAfterCompleted = fakeRideRepository.getRideCount
        assertEquals(5, countAfterCompleted)
        
        advanceTimeBy(30000L) // Wait more
        assertEquals(countAfterCompleted, fakeRideRepository.getRideCount) // Should not increase
        
        viewModel.onCleared()
    }
}
