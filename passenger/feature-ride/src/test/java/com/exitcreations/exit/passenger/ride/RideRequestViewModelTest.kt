package com.exitcreations.exit.passenger.ride

import app.cash.turbine.test
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.Role
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import com.exitcreations.exit.core.network.api.DistrictDto
import com.exitcreations.exit.core.network.api.DistrictsResponseDto
import com.exitcreations.exit.core.network.api.DriverStatusResponseDto
import com.exitcreations.exit.core.network.api.EnterStandRequestDto
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.network.api.GeoSuggestResponseDto
import com.exitcreations.exit.core.network.api.MessageResponseDto
import com.exitcreations.exit.core.network.api.RideApi
import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.network.api.StandDto
import com.exitcreations.exit.core.network.api.StandsApi
import com.exitcreations.exit.core.network.api.StandsResponseDto
import com.exitcreations.exit.core.network.api.StateDto
import com.exitcreations.exit.core.network.api.StatesResponseDto
import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.network.api.VerifyOtpRequestDto
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.Estimate
import com.exitcreations.exit.core.ride.FareConfig
import com.exitcreations.exit.core.ride.LastTripStore
import com.exitcreations.exit.core.ride.NearbyStand
import com.exitcreations.exit.core.ride.RequestRideResult
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.ride.StandsRepository
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.coroutines.flow.MutableSharedFlow
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import java.time.Instant

@OptIn(ExperimentalCoroutinesApi::class)
class RideRequestViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeRideRepository: FakeRideRepository
    private lateinit var standsRepository: StandsRepository
    private lateinit var tourismApi: TourismApi
    private lateinit var locationProvider: LocationProvider
    private lateinit var activeRideStore: ActiveRideStore
    private lateinit var lastTripStore: LastTripStore
    private lateinit var viewModel: RideRequestViewModel

    private lateinit var locationFlowMock: MutableSharedFlow<android.location.Location>

    private val sampleStand = NearbyStand("1", "Chelimparamba Stand", LatLng(12.10, 75.56), 944, 2)
    private val sampleFareConfig = FareConfig("30.00", "10.00")
    private val sampleEstimate = Estimate("85.00", 6.4, 1.0, sampleStand, emptyList(), emptyList())

    @Before
    fun setup() {
        fakeRideRepository = FakeRideRepository()

        val mockStandsApi = object : StandsApi {
            override suspend fun getNearbyStand(lat: Double, lng: Double) = StandDto(1, "Chelimparamba Stand", 12.10, 75.56, distance_meters = 944, available_drivers = 2)
            override suspend fun enterStand(request: EnterStandRequestDto) = MessageResponseDto("OK")
            override suspend fun leaveStand() = MessageResponseDto("OK")
            override suspend fun heartbeat() = MessageResponseDto("OK")
            override suspend fun getDriverStatus() = DriverStatusResponseDto(true)
            override suspend fun getStates() = StatesResponseDto(emptyList())
            override suspend fun getDistricts(stateId: Long) = DistrictsResponseDto(emptyList())
            override suspend fun getStands(districtId: Long) = StandsResponseDto(emptyList())
        }

        standsRepository = StandsRepository(mockStandsApi, Json { ignoreUnknownKeys = true })

        tourismApi = object : TourismApi {
            override suspend fun getPlaces(lat: Double, lng: Double, filter: String, page: Int) = throw NotImplementedError()
            override suspend fun getCategoryCounts(lat: Double, lng: Double) = throw NotImplementedError()
            override suspend fun searchPlaces(query: String, lat: Double, lng: Double) = throw NotImplementedError()
            override suspend fun suggestGeo(query: String, lat: Double, lng: Double) = GeoSuggestResponseDto(results = emptyList())
            override suspend fun getPlaceDetail(uuid: String) = throw NotImplementedError()
            override suspend fun getSavedPlaces() = throw NotImplementedError()
        }

        locationFlowMock = MutableSharedFlow()

        locationProvider = io.mockk.mockk<LocationProvider>().apply {
            io.mockk.every { isGpsEnabled() } returns true
            io.mockk.every { locationFlow } returns locationFlowMock
            io.mockk.coEvery { getCurrentLocation() } returns LatLng(12.104527, 75.564753)
        }

        val mockEventBus = RideEventBus()
        activeRideStore = ActiveRideStore(fakeRideRepository, Role.PASSENGER, mockEventBus)
        lastTripStore = LastTripStore()

        viewModel = RideRequestViewModel(
            rideRepository = fakeRideRepository,
            standsRepository = standsRepository,
            tourismApi = tourismApi,
            locationProvider = locationProvider,
            activeRideStore = activeRideStore,
            lastTripStore = lastTripStore
        )
    }

    @Test
    fun idempotencyKeyReusedOnNetworkRetry() = runTest {
        // Setup initial estimate
        fakeRideRepository.estimateResult = Outcome.Success(sampleEstimate)
        viewModel.setDestination(LatLng(12.15, 75.60), "Alleppey Backwaters")
        viewModel.fetchEstimate()

        // First attempt fails with network error
        fakeRideRepository.requestRideResult = Outcome.Error(AppError.Network())
        viewModel.bookRide()

        assertEquals(1, fakeRideRepository.requestedKeys.size)
        val firstKey = fakeRideRepository.requestedKeys[0]
        assertNotNull(firstKey)

        // Second attempt succeeds on retry
        fakeRideRepository.requestRideResult = Outcome.Success(RequestRideResult(101L, "REQUESTED"))
        viewModel.bookRide()

        assertEquals(2, fakeRideRepository.requestedKeys.size)
        val secondKey = fakeRideRepository.requestedKeys[1]

        // Verify the exact same Idempotency-Key was reused across network retry!
        assertEquals(firstKey, secondKey)
    }

    @Test
    fun estimateTimerExpiryTriggersAutoRefresh() = runTest {
        fakeRideRepository.estimateResult = Outcome.Success(sampleEstimate)
        viewModel.setDestination(LatLng(12.15, 75.60), "Alleppey Backwaters")
        viewModel.fetchEstimate()

        assertEquals(120, viewModel.uiState.value.estimateExpirySeconds)

        viewModel.effects.test {
            advanceTimeBy(120_001L)

            val effect = awaitItem()
            assertTrue(effect is RideRequestEffect.ShowSnackbar)
            assertEquals("Price refreshed", (effect as RideRequestEffect.ShowSnackbar).message)
            cancelAndIgnoreRemainingEvents()
        }
        viewModel.stopEstimateTimer()
    }

    @Test
    fun activeRideExistsRedirectOnP8Init() = runTest {
        val activeRide = RideView.PassengerRide(
            id = "202",
            status = RideStatus.ACCEPTED,
            createdAt = Instant.now(),
            pickupName = "Current location",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = "4821",
            cancelledBy = null
        )

        fakeRideRepository.getActiveRideResult = Outcome.Success(activeRide)

        viewModel.effects.test {
            viewModel.checkActiveRideAndInitP8()

            val effect = awaitItem()
            assertTrue(effect is RideRequestEffect.NavigateToTracking)
            assertEquals(202L, (effect as RideRequestEffect.NavigateToTracking).rideId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun activeRideExistsRedirectOnBooking409() = runTest {
        fakeRideRepository.estimateResult = Outcome.Success(sampleEstimate)
        viewModel.setDestination(LatLng(12.15, 75.60), "Alleppey Backwaters")
        viewModel.fetchEstimate()

        val activeRideError = AppError.Api(
            code = ApiErrorCode.ACTIVE_RIDE_EXISTS,
            details = mapOf("ride_id" to JsonPrimitive(303L))
        )
        fakeRideRepository.requestRideResult = Outcome.Error(activeRideError)

        viewModel.effects.test {
            viewModel.bookRide()

            val effect = awaitItem()
            assertTrue(effect is RideRequestEffect.NavigateToTracking)
            assertEquals(303L, (effect as RideRequestEffect.NavigateToTracking).rideId)
            cancelAndIgnoreRemainingEvents()
        }
    }

    @Test
    fun completedActiveRideDoesNotRedirectToTrackingOnP8Init() = runTest {
        val completedRide = RideView.PassengerRide(
            id = "202",
            status = RideStatus.COMPLETED,
            createdAt = Instant.now(),
            pickupName = "Current location",
            dropoffName = "Alleppey",
            pickupLatLng = LatLng(12.10, 75.56),
            dropoffLatLng = LatLng(12.15, 75.60),
            fare = "85.00",
            otp = null,
            cancelledBy = null
        )

        fakeRideRepository.getActiveRideResult = Outcome.Success(completedRide)
        fakeRideRepository.getFareConfigResult = Outcome.Success(sampleFareConfig)

        viewModel.effects.test {
            viewModel.checkActiveRideAndInitP8()

            expectNoEvents()
        }

        assertNull(activeRideStore.ride.value)
        assertNull(viewModel.uiState.value.activeRideId)
        assertEquals("", viewModel.uiState.value.destinationName)
        assertNull(viewModel.uiState.value.destinationLocation)
    }

    @Test
    fun initialCamera_prefersPresetOverGPS_andFallsBackToKeralaCenter() = runTest {
        // Initial state before GPS arrives ( Kerala center )
        val initialCenter = viewModel.uiState.value.mapCenterLocation
        assertEquals(11.8745, initialCenter.lat, 0.0001)
        assertEquals(75.3704, initialCenter.lng, 0.0001)

        // User opens screen with preset destination
        viewModel.initChooseDestination(12.5, 76.0, "Wayanad")
        assertEquals(12.5, viewModel.uiState.value.mapCenterLocation.lat, 0.0001)
        assertEquals(76.0, viewModel.uiState.value.mapCenterLocation.lng, 0.0001)

        // GPS finally arrives
        val newGps = io.mockk.mockk<android.location.Location>().apply {
            io.mockk.every { latitude } returns 12.104527
            io.mockk.every { longitude } returns 75.564753
        }
        locationFlowMock.emit(newGps)

        // Since it was preset, it should NOT override the camera
        assertEquals(12.5, viewModel.uiState.value.mapCenterLocation.lat, 0.0001)
        assertEquals(76.0, viewModel.uiState.value.mapCenterLocation.lng, 0.0001)
    }

    @Test
    fun initialCamera_GPSUpdatesCenter_whenNoPreset() = runTest {
        // GPS updates when no preset
        val newGps = io.mockk.mockk<android.location.Location>().apply {
            io.mockk.every { latitude } returns 12.104527
            io.mockk.every { longitude } returns 75.564753
        }
        locationFlowMock.emit(newGps)

        // Need to give time for flow to process
        advanceTimeBy(100)

        // Center should update to GPS
        assertEquals(12.104527, viewModel.uiState.value.mapCenterLocation.lat, 0.0001)
        assertEquals(75.564753, viewModel.uiState.value.mapCenterLocation.lng, 0.0001)
    }
}
