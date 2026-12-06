package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.NearbyStand
import com.exitcreations.exit.core.ride.StandsRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ExploreViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tourismRepository: TourismRepository = mockk(relaxed = true)
    private val standsRepository: StandsRepository = mockk(relaxed = true)
    private val locationProvider: LocationProvider = mockk(relaxed = true)
    private val activeRideStore: ActiveRideStore = mockk(relaxed = true)

    private val sampleLocation = LatLng(12.1045, 75.5647)
    private val sampleStand = NearbyStand("1", "Chelimparamba Stand", sampleLocation, 500, 2)
    private val sampleCounts = mapOf("PLACES_TO_SEE" to 7, "EAT_DRINK" to 10)

    @Before
    fun setUp() {
        every { locationProvider.isGpsEnabled() } returns true
        coEvery { locationProvider.getCurrentLocation() } returns sampleLocation
        every { activeRideStore.ride } returns MutableStateFlow(null)
    }

    @Test
    fun independentFailure_categoryCountsFails_nearbyStandSucceeds() = runTest {
        coEvery {
            tourismRepository.getCategoryCounts(sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Error(AppError.Api(ApiErrorCode.UNKNOWN, "Counts failed"))

        coEvery {
            standsRepository.getNearbyStand(sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Success(sampleStand)

        val viewModel = ExploreViewModel(
            tourismRepository = tourismRepository,
            standsRepository = standsRepository,
            locationProvider = locationProvider,
            activeRideStore = activeRideStore
        )

        viewModel.loadData()

        val state = viewModel.uiState.value
        assertNull(state.categoryCounts)
        assertNotNull(state.nearbyStand)
        assertEquals("Chelimparamba Stand", state.nearbyStand?.name)
    }

    @Test
    fun independentFailure_nearbyStandFails_categoryCountsSucceeds() = runTest {
        coEvery {
            tourismRepository.getCategoryCounts(sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Success(sampleCounts)

        coEvery {
            standsRepository.getNearbyStand(sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Error(AppError.Api(ApiErrorCode.UNKNOWN, "Stand failed"))

        val viewModel = ExploreViewModel(
            tourismRepository = tourismRepository,
            standsRepository = standsRepository,
            locationProvider = locationProvider,
            activeRideStore = activeRideStore
        )

        viewModel.loadData()

        val state = viewModel.uiState.value
        assertNotNull(state.categoryCounts)
        assertEquals(7, state.categoryCounts?.get("PLACES_TO_SEE"))
        assertNull(state.nearbyStand)
    }
}
