package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SavedPlacesViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tourismRepository: TourismRepository = mockk(relaxed = true)

    private val samplePlace1 = PlaceCard(
        uuid = "saved-1",
        name = "Paithalmala",
        category = "TOURIST_SPOT",
        categoryDisplay = "TOURIST SPOT",
        thumbnail = null,
        averageRating = 4.5,
        distanceMeters = 5000.0
    )

    private val samplePlace2 = PlaceCard(
        uuid = "saved-2",
        name = "The Local Table",
        category = "RESTAURANT",
        categoryDisplay = "RESTAURANT",
        thumbnail = null,
        averageRating = 4.2,
        distanceMeters = 1200.0
    )

    @Before
    fun setUp() {
        coEvery { tourismRepository.getSavedPlaces() } returns Outcome.Success(
            listOf(samplePlace1, samplePlace2)
        )
    }

    @Test
    fun loadSavedPlaces_populatesList() = runTest {
        val viewModel = SavedPlacesViewModel(tourismRepository = tourismRepository)

        val state = viewModel.uiState.value
        assertEquals(2, state.savedPlaces.size)
        assertEquals("Paithalmala", state.savedPlaces[0].name)
    }

    @Test
    fun onUnsavePlace_optimisticRemove_rollsBackOnError() = runTest {
        coEvery { tourismRepository.deleteSavedPlace("saved-1") } returns Outcome.Error(
            AppError.Api(ApiErrorCode.UNKNOWN, "Delete failed")
        )

        val viewModel = SavedPlacesViewModel(tourismRepository = tourismRepository)

        viewModel.onUnsavePlace(samplePlace1)

        val state = viewModel.uiState.value
        assertEquals(2, state.savedPlaces.size)
        assertEquals("Failed to remove saved place.", state.snackbarMessage)
    }

    @Test
    fun loadSavedPlaces_onFailure_updatesErrorMessage() = runTest {
        coEvery { tourismRepository.getSavedPlaces() } returns Outcome.Error(
            AppError.Api(ApiErrorCode.UNKNOWN, "Failed to load saved places")
        )

        val viewModel = SavedPlacesViewModel(tourismRepository = tourismRepository)

        val state = viewModel.uiState.value
        assertEquals(false, state.isLoading)
        assertEquals("Failed to load saved places", state.errorMessage)
        assertEquals(0, state.savedPlaces.size)
    }
}
