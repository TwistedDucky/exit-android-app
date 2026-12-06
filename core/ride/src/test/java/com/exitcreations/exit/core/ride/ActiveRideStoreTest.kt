package com.exitcreations.exit.core.ride

import app.cash.turbine.test
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.testing.MainDispatcherRule
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.api.RideApi
import com.exitcreations.exit.core.network.dto.PassengerRideDto
import com.exitcreations.exit.core.network.dto.LatLngDto
import com.exitcreations.exit.core.network.api.ActiveRideResponseDto
import com.exitcreations.exit.core.network.api.CancelResponseDto
import com.exitcreations.exit.core.network.api.DeclineResponseDto
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.network.api.EstimateResponseDto
import com.exitcreations.exit.core.network.api.FareConfigDto
import com.exitcreations.exit.core.network.api.GeometryResponseDto
import com.exitcreations.exit.core.network.api.HistoryResponseDto
import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.network.api.RideRequestResponseDto
import com.exitcreations.exit.core.network.dto.RideViewDto
import com.exitcreations.exit.core.network.api.VerifyOtpRequestDto
import com.exitcreations.exit.core.network.api.VerifyOtpResponseDto
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import java.time.Instant

class ActiveRideStoreTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val rideEventBus = RideEventBus()
    private val json = Json { ignoreUnknownKeys = true }

    private val dummyDto = PassengerRideDto(
        ride_id = 123,
        status = "ACCEPTED",
        dropoff_name = "Dropoff",
        est_fare = "100",
        total_distance_km = 5.0,
        pickup_distance_km = 1.0,
        pickup = LatLngDto(0.0, 0.0),
        dropoff = LatLngDto(0.0, 0.0),
        created_at = "2023-01-01T00:00:00Z"
    )

    private val fakeApi = object : RideApi {
        override suspend fun getActiveRide(role: String) = ActiveRideResponseDto(dummyDto)
        override suspend fun getRide(id: Long) = dummyDto
        
        override suspend fun getFareConfig(): com.exitcreations.exit.core.network.api.FareConfigDto = throw NotImplementedError()
        override suspend fun estimate(request: com.exitcreations.exit.core.network.api.EstimateRequestDto): com.exitcreations.exit.core.network.api.EstimateResponseDto = throw NotImplementedError()
        override suspend fun requestRide(idempotencyKey: String, request: com.exitcreations.exit.core.network.api.RideRequestDto): com.exitcreations.exit.core.network.api.RideRequestResponseDto = throw NotImplementedError()
        override suspend fun getHistory(role: String, page: Int): com.exitcreations.exit.core.network.api.HistoryResponseDto = throw NotImplementedError()
        override suspend fun getGeometry(id: Long): com.exitcreations.exit.core.network.api.GeometryResponseDto = throw NotImplementedError()
        override suspend fun acceptRide(id: Long): RideViewDto = throw NotImplementedError()
        override suspend fun declineRide(id: Long): com.exitcreations.exit.core.network.api.DeclineResponseDto = throw NotImplementedError()
        override suspend fun cancelRide(id: Long): com.exitcreations.exit.core.network.api.CancelResponseDto = throw NotImplementedError()
        override suspend fun verifyOtp(id: Long, request: com.exitcreations.exit.core.network.api.VerifyOtpRequestDto): com.exitcreations.exit.core.network.api.VerifyOtpResponseDto = throw NotImplementedError()
    }

    private val rideRepository = RideRepository(fakeApi, json)

    private fun createStore(role: Role): ActiveRideStore {
        return ActiveRideStore(rideRepository, role, rideEventBus)
    }

    @Test
    fun `restore emits ride and notices on status change`() = runTest {
        val store = createStore(Role.PASSENGER)
        
        store.notices.test {
            store.restore()
            assertEquals(RideNotice.STATUS_CHANGED, awaitItem())
            assertEquals("123", store.ride.value?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `refresh emits ride and notices on status change`() = runTest {
        val store = createStore(Role.PASSENGER)

        store.notices.test {
            store.refresh("123")
            assertEquals(RideNotice.STATUS_CHANGED, awaitItem())
            assertEquals("123", store.ride.value?.id)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun `event bus triggers refresh if ride matches`() = runTest {
        val store = createStore(Role.PASSENGER)
        
        store.notices.test {
            rideEventBus.emitEvent("123")
            assertEquals(RideNotice.STATUS_CHANGED, awaitItem())
            cancelAndIgnoreRemainingEvents()
        }
    }
}
