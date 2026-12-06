package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PlaceDetailViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tourismRepository: TourismRepository = mockk(relaxed = true)

    private val sampleDetail = PlaceDetail(
        uuid = "uuid-123",
        name = "Paithalmala View Point",
        category = "TOURIST_SPOT",
        categoryDisplay = "TOURIST SPOT",
        description = "Misty trails",
        address = "Chemperi",
        phone = "9656768850",
        lat = 12.096,
        lng = 75.560,
        thumbnail = null,
        images = emptyList(),
        averageRating = 4.5,
        totalRatings = 27,
        isSaved = false
    )

    @Before
    fun setUp() {
        coEvery { tourismRepository.getPlaceDetail("uuid-123") } returns Outcome.Success(sampleDetail)
        coEvery { tourismRepository.getPlaceRatings("uuid-123", any()) } returns Outcome.Success(
            RatingsPage(ratings = emptyList(), total = 0, page = 1, totalPages = 1)
        )
    }

    @Test
    fun loadDetailAndRatings_populatesUiState() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("uuid" to "uuid-123"))

        val viewModel = PlaceDetailViewModel(
            tourismRepository = tourismRepository,
            savedStateHandle = savedStateHandle
        )

        val state = viewModel.uiState.value
        assertNotNull(state.placeDetail)
        assertEquals("Paithalmala View Point", state.placeDetail?.name)
        assertFalse(state.placeDetail?.isSaved == true)
    }

    @Test
    fun optimisticSaveToggle_rollsBackOnError() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("uuid" to "uuid-123"))

        coEvery { tourismRepository.savePlace("uuid-123") } returns Outcome.Error(
            AppError.Api(ApiErrorCode.UNKNOWN, "Save failed")
        )

        val viewModel = PlaceDetailViewModel(
            tourismRepository = tourismRepository,
            savedStateHandle = savedStateHandle
        )

        viewModel.onToggleSave()

        val state = viewModel.uiState.value
        assertFalse(state.placeDetail?.isSaved == true)
        assertEquals("Failed to update saved place.", state.snackbarMessage)
    }
}
