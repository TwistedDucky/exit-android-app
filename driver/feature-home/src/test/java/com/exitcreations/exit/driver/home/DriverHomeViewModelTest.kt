package com.exitcreations.exit.driver.home

import app.cash.turbine.test
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.push.RideEventBus
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.toDomain
import com.exitcreations.exit.core.testing.FakeDriverRepository
import com.exitcreations.exit.core.testing.FakeRideRepository
import com.exitcreations.exit.core.testing.FakeStandsRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class FakeLocationProvider : LocationProvider(object : android.content.ContextWrapper(null) {}) {
    var gpsEnabled = true
    var currentLocation: LatLng? = LatLng(11.8745, 75.3704)

    override fun isGpsEnabled(): Boolean = gpsEnabled
    override suspend fun getCurrentLocation(): LatLng? = currentLocation
}

@OptIn(ExperimentalCoroutinesApi::class)
class DriverHomeViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var fakeDriverRepository: FakeDriverRepository
    private lateinit var fakeStandsRepository: FakeStandsRepository
    private lateinit var fakeLocationProvider: FakeLocationProvider
    private lateinit var fakeRideRepository: FakeRideRepository
    private lateinit var activeRideStore: ActiveRideStore
    private lateinit var viewModel: DriverHomeViewModel

    @Before
    fun setup() {
        fakeDriverRepository = FakeDriverRepository()
        fakeStandsRepository = FakeStandsRepository()
        fakeLocationProvider = FakeLocationProvider()
        fakeRideRepository = FakeRideRepository()
        activeRideStore = ActiveRideStore(
            rideRepository = fakeRideRepository,
            appRole = Role.DRIVER,
            rideEventBus = RideEventBus()
        )
        viewModel = DriverHomeViewModel(
            driverRepository = fakeDriverRepository,
            standsRepository = fakeStandsRepository,
            locationProvider = fakeLocationProvider,
            activeRideStore = activeRideStore
        )
    }

    @Test
    fun testGeofenceNotInsideStandError() = runTest {
        fakeStandsRepository.enterStandResult = Outcome.Error(
            AppError.Api(
                httpCode = 403,
                code = ApiErrorCode.NOT_INSIDE_STAND,
                message = "Not inside stand geofence"
            )
        )

        viewModel.uiEvent.test {
            viewModel.toggleOnline(
                hasNotificationPermission = true,
                hasLocationPermission = true
            )

            val snackbarEvent = awaitItem() as DriverHomeUiEvent.ShowSnackbar
            assertTrue(snackbarEvent.message.contains("Must be inside"))
        }

        val state = viewModel.uiState.value
        assertFalse(state.isOnline)
        assertTrue(state.isGeofenceError)
    }

    @Test
    fun testToggleOnAndOffServiceLifecycle() = runTest {
        fakeStandsRepository.enterStandResult = Outcome.Success(Unit)
        fakeStandsRepository.leaveStandResult = Outcome.Success(Unit)

        viewModel.uiEvent.test {
            // Toggle ON
            viewModel.toggleOnline(
                hasNotificationPermission = true,
                hasLocationPermission = true
            )

            val startEvent = awaitItem()
            assertEquals(DriverHomeUiEvent.StartService, startEvent)
            assertTrue(viewModel.uiState.value.isOnline)

            // Toggle OFF
            viewModel.toggleOnline(
                hasNotificationPermission = true,
                hasLocationPermission = true
            )

            val stopEvent = awaitItem()
            assertEquals(DriverHomeUiEvent.StopService, stopEvent)
            assertFalse(viewModel.uiState.value.isOnline)
        }
    }

    @Test
    fun testOnStartResumeDriverStatusFalse() = runTest {
        fakeStandsRepository.enterStandResult = Outcome.Success(Unit)

        viewModel.uiEvent.test {
            // Initially toggle online
            viewModel.toggleOnline(
                hasNotificationPermission = true,
                hasLocationPermission = true
            )
            assertEquals(DriverHomeUiEvent.StartService, awaitItem())
            assertTrue(viewModel.uiState.value.isOnline)

            // Backend reports status is false
            fakeStandsRepository.getDriverStatusResult = Outcome.Success(false)
            viewModel.onResumeCheck()

            val stopEvent = awaitItem()
            assertEquals(DriverHomeUiEvent.StopServiceLocally, stopEvent)

            val snackbarEvent = awaitItem() as DriverHomeUiEvent.ShowSnackbar
            assertEquals("You went offline", snackbarEvent.message)
        }

        assertFalse(viewModel.uiState.value.isOnline)
    }

    @Test
    fun testRestoringAcceptedRideStopsServiceLocally() = runTest {
        val assignedDto = com.exitcreations.exit.core.network.dto.DriverAssignedDto(
            ride_id = 101L,
            status = "ACCEPTED",
            passenger_first_name = "A",
            passenger_phone = "1",
            pickup = com.exitcreations.exit.core.network.dto.LatLngDto(0.0, 0.0),
            dropoff = com.exitcreations.exit.core.network.dto.LatLngDto(0.0, 0.0),
            pickup_distance_km = 0.0,
            dropoff_name = "",
            total_distance_km = 0.0,
            est_fare = "1"
        )
        fakeRideRepository.getActiveRideResult = Outcome.Success(assignedDto.toDomain())
        
        viewModel.uiEvent.test {
            viewModel.loadInitialData()
            val stopEvent = awaitItem()
            assertEquals(DriverHomeUiEvent.StopServiceLocally, stopEvent)
            
            val navEvent = awaitItem() as DriverHomeUiEvent.NavigateToRide
            assertEquals(101L, navEvent.rideId)
        }
        
        assertFalse(viewModel.uiState.value.isOnline)
    }
}
