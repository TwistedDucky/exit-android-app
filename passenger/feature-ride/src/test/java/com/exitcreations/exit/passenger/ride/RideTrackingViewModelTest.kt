package com.exitcreations.exit.passenger.ride

import app.cash.turbine.test
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.network.api.DriverApi
import com.exitcreations.exit.core.network.api.RatingDto
import com.exitcreations.exit.core.network.api.SubmitRatingRequestDto
import com.exitcreations.exit.core.network.api.UpdateRatingRequestDto
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.LastTripStore
import com.exitcreations.exit.core.ride.RatingRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class RideTrackingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRideRepository: FakeRideRepository
    private lateinit var activeRideStore: ActiveRideStore
    private lateinit var ratingRepository: RatingRepository
    private lateinit var lastTripStore: LastTripStore
    private lateinit var viewModel: RideTrackingViewModel

    @Before
    fun setup() {
        fakeRideRepository = FakeRideRepository()
        val eventBus = RideEventBus()
        activeRideStore = ActiveRideStore(fakeRideRepository, Role.PASSENGER, eventBus)

        val mockDriverApi = object : DriverApi {
            override suspend fun getDetails() = throw NotImplementedError()
            override suspend fun submitRating(request: SubmitRatingRequestDto) = RatingDto(
                id = 1L,
                ride_id = 101L,
                rating = 5,
                review = "Great driver",
                reviewer = "Passenger",
                is_mine = true,
                created_at = "2025-01-01T10:00:00Z",
                updated_at = "2025-01-01T10:00:00Z"
            )
            override suspend fun updateRating(id: Long, request: UpdateRatingRequestDto) = throw NotImplementedError()
            override suspend fun getRatings(page: Int) = throw NotImplementedError()
        }

        ratingRepository = RatingRepository(mockDriverApi, Json { ignoreUnknownKeys = true })
        lastTripStore = LastTripStore()

        viewModel = RideTrackingViewModel(
            rideRepository = fakeRideRepository,
            activeRideStore = activeRideStore,
            ratingRepository = ratingRepository,
            lastTripStore = lastTripStore
        )
    }

    @Test
    fun statusTransitionsP11ToP12ToP13() = runTest {
        val rideId = 101L

        // P11: REQUESTED / PENDING
        val p11Ride = RideView.PassengerRide(
            id = "101",
            status = RideStatus.PENDING,
            createdAt = Instant.now(),
            pickupName = "Current location",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = null
        )
        fakeRideRepository.getRideResult = Outcome.Success(p11Ride)

        viewModel.init(rideId)

        assertEquals(RideStatus.PENDING, viewModel.uiState.value.rideView?.status)
        assertNull(viewModel.uiState.value.rideView?.otp)

        // P12: ACCEPTED
        val p12Ride = p11Ride.copy(
            status = RideStatus.ACCEPTED,
            otp = "4821"
        )
        fakeRideRepository.getRideResult = Outcome.Success(p12Ride)

        activeRideStore.refresh("101")
        assertEquals(RideStatus.ACCEPTED, viewModel.uiState.value.rideView?.status)
        assertEquals("4821", viewModel.uiState.value.rideView?.otp)

        // P13: COMPLETED
        val p13Ride = p12Ride.copy(
            status = RideStatus.COMPLETED,
            otp = "4821"
        )
        fakeRideRepository.getRideResult = Outcome.Success(p13Ride)

        activeRideStore.refresh("101")
        assertEquals(RideStatus.COMPLETED, viewModel.uiState.value.rideView?.status)
        assertNull(viewModel.uiState.value.rideView?.otp)
        viewModel.stopPolling()
    }

    @Test
    fun statusTransitionP14TimedOut() = runTest {
        val rideId = 102L
        val p14Ride = RideView.PassengerRide(
            id = "102",
            status = RideStatus.TIMED_OUT,
            createdAt = Instant.now(),
            pickupName = "Current location",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = null
        )
        fakeRideRepository.getRideResult = Outcome.Success(p14Ride)

        viewModel.init(rideId)

        assertEquals(RideStatus.TIMED_OUT, viewModel.uiState.value.rideView?.status)
        viewModel.stopPolling()
    }

    @Test
    fun statusTransitionP15DriverCancelled() = runTest {
        val rideId = 103L
        val p15Ride = RideView.PassengerRide(
            id = "103",
            status = RideStatus.CANCELLED,
            createdAt = Instant.now(),
            pickupName = "Current location",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = "DRIVER"
        )
        fakeRideRepository.getRideResult = Outcome.Success(p15Ride)

        viewModel.init(rideId)

        assertEquals(RideStatus.CANCELLED, viewModel.uiState.value.rideView?.status)
        assertEquals("DRIVER", viewModel.uiState.value.rideView?.cancelledBy)
        viewModel.stopPolling()
    }

    @Test
    fun p13BindsRealDriverAndTripDistanceFields() = runTest {
        val rideId = 104L
        val p13Ride = RideView.PassengerRide(
            id = "104",
            status = RideStatus.COMPLETED,
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = "Alleppey Backwaters",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "120.00",
            otp = null,
            cancelledBy = null,
            driverName = "Suresh M.",
            vehicleNumber = "KL-11 XY 9999",
            capacity = 3,
            driverRating = 4.9,
            totalDistanceKm = 8.5
        )
        fakeRideRepository.getRideResult = Outcome.Success(p13Ride)

        viewModel.init(rideId)

        val ride = viewModel.uiState.value.rideView
        assertEquals("Suresh M.", ride?.driverName)
        assertEquals("KL-11 XY 9999", ride?.vehicleNumber)
        assertEquals(8.5, ride?.totalDistanceKm ?: 0.0, 0.01)
        assertEquals(4.9, ride?.driverRating ?: 0.0, 0.01)
        viewModel.stopPolling()
    }

    @Test
    fun onDoneCompletedRideClearsActiveRideStore() = runTest {
        val ride = RideView.PassengerRide(
            id = "105",
            status = RideStatus.COMPLETED,
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = null
        )
        fakeRideRepository.getActiveRideResult = Outcome.Success(ride)
        activeRideStore.restore()
        assertEquals("105", activeRideStore.ride.value?.id)

        viewModel.effects.test {
            viewModel.onDoneCompletedRide()

            val effect = awaitItem()
            assertTrue(effect is RideTrackingEffect.NavigateToHome)
            assertEquals(null, activeRideStore.ride.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onBookAnotherRideClearsActiveRideStore() = runTest {
        val ride = RideView.PassengerRide(
            id = "106",
            status = RideStatus.CANCELLED,
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = "DRIVER"
        )
        fakeRideRepository.getActiveRideResult = Outcome.Success(ride)
        activeRideStore.restore()
        assertEquals("106", activeRideStore.ride.value?.id)

        viewModel.effects.test {
            viewModel.onBookAnotherRide()

            val effect = awaitItem()
            assertTrue(effect is RideTrackingEffect.NavigateToHome)
            assertEquals(null, activeRideStore.ride.value)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun onGoHomeClearsActiveRideStore() = runTest {
        val ride = RideView.PassengerRide(
            id = "107",
            status = RideStatus.CANCELLED,
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = "PASSENGER"
        )
        fakeRideRepository.getActiveRideResult = Outcome.Success(ride)
        activeRideStore.restore()
        assertEquals("107", activeRideStore.ride.value?.id)

        viewModel.effects.test {
            viewModel.onGoHome()

            val effect = awaitItem()
            assertTrue(effect is RideTrackingEffect.NavigateToExploreHome)
            assertEquals(null, activeRideStore.ride.value)
            cancelAndIgnoreRemainingEvents()
        }
    }
}
