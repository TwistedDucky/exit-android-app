package com.exitcreations.exit.passenger.history

import androidx.lifecycle.SavedStateHandle
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.RatingDto
import com.exitcreations.exit.core.ride.RatingRepository
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class RideDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var rideRepository: FakeRideRepository
    private lateinit var ratingRepository: RatingRepository
    private lateinit var viewModel: RideDetailViewModel

    @Before
    fun setup() {
        rideRepository = FakeRideRepository()
        val dummyApi = java.lang.reflect.Proxy.newProxyInstance(
            com.exitcreations.exit.core.network.api.DriverApi::class.java.classLoader,
            arrayOf(com.exitcreations.exit.core.network.api.DriverApi::class.java)
        ) { _, _, _ -> null } as com.exitcreations.exit.core.network.api.DriverApi
        ratingRepository = RatingRepository(dummyApi, kotlinx.serialization.json.Json { ignoreUnknownKeys = true })
    }

    @Test
    fun `loads ride details on init`() = runTest {
        val rideView = RideView.PassengerRide(
            id = "53",
            status = RideStatus.COMPLETED,
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(10.0, 76.0),
            dropoffLatLng = LatLng(10.1, 76.1),
            fare = "100.00",
            otp = null,
            cancelledBy = null
        )
        rideRepository.getRideResult = Outcome.Success(rideView)

        val savedStateHandle = SavedStateHandle(mapOf("rideId" to 53L, "canRate" to true))
        viewModel = RideDetailViewModel(savedStateHandle, rideRepository, ratingRepository)

        val state = viewModel.uiState.value
        assertEquals("Alleppey", state.ride?.dropoffName)
        assertTrue(state.canRate)
        assertFalse(state.isLoading)
    }
}
