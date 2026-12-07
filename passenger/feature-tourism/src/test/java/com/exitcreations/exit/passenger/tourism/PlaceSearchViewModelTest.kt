package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.advanceTimeBy
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaceSearchViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule(StandardTestDispatcher())

    private val tourismRepository: TourismRepository = mockk(relaxed = true)
    private val locationProvider: LocationProvider = mockk(relaxed = true)

    private val sampleLocation = LatLng(12.1045, 75.5647)
    private val samplePlace = PlaceCard(
        uuid = "p1",
        name = "Kavvayi Island",
        category = "SPOTS",
        categoryDisplay = "PLACES TO SEE",
        thumbnail = "https://example.com/thumb.jpg",
        averageRating = 4.8,
        distanceMeters = 1200.0
    )

    @Before
    fun setUp() {
        every { locationProvider.isGpsEnabled() } returns true
        coEvery { locationProvider.getCurrentLocation() } returns sampleLocation
    }

    @Test
    fun debounce_delaysSearchExecution() = runTest {
        coEvery {
            tourismRepository.searchPlaces("beach", sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Success(listOf(samplePlace))

        val viewModel = PlaceSearchViewModel(tourismRepository, locationProvider)

        viewModel.onQueryChanged("beach")

        // Before 300ms, searchPlaces should not have been called
        coVerify(exactly = 0) { tourismRepository.searchPlaces(any(), any(), any()) }

        // Advance time past 300ms
        advanceTimeBy(301L)

        coVerify(exactly = 1) {
            tourismRepository.searchPlaces("beach", sampleLocation.lat, sampleLocation.lng)
        }
    }

    @Test
    fun minTwoChars_doesNotTriggerSearch() = runTest {
        val viewModel = PlaceSearchViewModel(tourismRepository, locationProvider)

        viewModel.onQueryChanged("a")
        advanceTimeBy(350L)

        coVerify(exactly = 0) { tourismRepository.searchPlaces(any(), any(), any()) }

        val state = viewModel.uiState.value
        assertEquals(emptyList<PlaceCard>(), state.results)
        assertEquals(false, state.isLoading)
        assertEquals(false, state.hasSearched)
    }

    @Test
    fun missingLocationGuard_showsLocationPromptAndSkipsBackendCall() = runTest {
        coEvery { locationProvider.getCurrentLocation() } returns null

        val viewModel = PlaceSearchViewModel(tourismRepository, locationProvider)

        viewModel.onQueryChanged("beach")
        advanceTimeBy(350L)

        // Ensure searchPlaces was NOT called to prevent 400 VALIDATION_ERROR
        coVerify(exactly = 0) { tourismRepository.searchPlaces(any(), any(), any()) }

        val state = viewModel.uiState.value
        assertEquals(true, state.isLocationUnavailable)
        assertEquals(emptyList<PlaceCard>(), state.results)
        assertEquals(false, state.isLoading)
    }

    @Test
    fun resultsMapping_populatesUiStateWithResults() = runTest {
        coEvery {
            tourismRepository.searchPlaces("beach", sampleLocation.lat, sampleLocation.lng)
        } returns Outcome.Success(listOf(samplePlace))

        val viewModel = PlaceSearchViewModel(tourismRepository, locationProvider)

        viewModel.onQueryChanged("beach")
        advanceTimeBy(350L)

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals(false, state.isLocationUnavailable)
        assertEquals(true, state.hasSearched)
        assertEquals(1, state.results.size)
        assertEquals("Kavvayi Island", state.results.first().name)
    }
}
