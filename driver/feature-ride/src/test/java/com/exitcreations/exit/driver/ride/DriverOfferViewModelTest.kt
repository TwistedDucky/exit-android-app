package com.exitcreations.exit.driver.ride

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.network.api.DeclineResponseDto
import com.exitcreations.exit.core.network.dto.DriverOfferDto
import com.exitcreations.exit.core.network.dto.MyRequestDto
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.toDomain
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverOfferViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRideRepository: FakeRideRepository
    private lateinit var activeRideStore: ActiveRideStore

    private val offerDto = DriverOfferDto(
        ride_id = 100L,
        status = "REQUESTED",
        my_request = MyRequestDto(state = "PENDING", expires_in_s = 30),
        pickup_distance_km = 0.4,
        dropoff_name = "Backwaters",
        total_distance_km = 6.4
    )

    @Before
    fun setup() {
        fakeRideRepository = FakeRideRepository()
        activeRideStore = ActiveRideStore(
            rideRepository = fakeRideRepository,
            appRole = Role.DRIVER,
            rideEventBus = RideEventBus()
        )
    }

    private fun createViewModel(rideId: Long = 100L): DriverOfferViewModel {
        val savedStateHandle = SavedStateHandle().apply {
            set("rideId", rideId)
        }
        return DriverOfferViewModel(
            savedStateHandle = savedStateHandle,
            rideRepository = fakeRideRepository,
            activeRideStore = activeRideStore
        )
    }

    @Test
    fun testD10OfferCountdownAndAcceptDecline() = runTest {
        val offerRideView = offerDto.toDomain()
        fakeRideRepository.getRideResult = Outcome.Success(offerRideView)
        fakeRideRepository.acceptRideResult = Outcome.Success(offerRideView)
        fakeRideRepository.declineRideResult = Outcome.Success(DeclineResponseDto(100L, "OFFLINE"))

        val viewModel = createViewModel(100L)
        viewModel.stopPollingAndTicking()

        viewModel.uiEvent.test {
            val vibeEvent = awaitItem()
            assertEquals(DriverOfferUiEvent.VibrateOnce, vibeEvent)

            viewModel.acceptOffer()
            
            val stopEvent = awaitItem()
            assertEquals(DriverOfferUiEvent.StopServiceLocally, stopEvent)

            val acceptNavEvent = awaitItem() as DriverOfferUiEvent.NavigateToRide
            assertEquals(100L, acceptNavEvent.rideId)

            viewModel.declineOffer()
            val snackbarEvent = awaitItem() as DriverOfferUiEvent.ShowSnackbar
            assertEquals("Offer declined", snackbarEvent.message)

            val declineNavEvent = awaitItem() as DriverOfferUiEvent.NavigateToHome
            assertEquals(DriverOfferUiEvent.NavigateToHome, declineNavEvent)
        }
        viewModel.onCleared()
    }
}
