package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import com.exitcreations.exit.core.location.LocationProvider
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PageEnvelope
import com.exitcreations.exit.core.model.Paginator
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class CategoryListingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tourismRepository: TourismRepository = mockk(relaxed = true)
    private val locationProvider: LocationProvider = mockk(relaxed = true)
    private val sampleLocation = LatLng(12.1045, 75.5647)

    private val samplePlace = PlaceCard(
        uuid = "p1",
        name = "Vibe Nest",
        category = "RESTAURANT",
        categoryDisplay = "RESTAURANT",
        thumbnail = null,
        averageRating = 4.5,
        distanceMeters = 980.0
    )

    @Before
    fun setUp() {
        every { locationProvider.isGpsEnabled() } returns true
        coEvery { locationProvider.getCurrentLocation() } returns sampleLocation

        every {
            tourismRepository.getPlacesPaginator(any(), any(), any())
        } answers {
            val filter = arg<String>(2)
            Paginator(initialPage = 1) { page ->
                Outcome.Success(
                    PageEnvelope(
                        items = listOf(samplePlace.copy(category = filter)),
                        total = 1,
                        page = page,
                        totalPages = 1,
                        pageSize = 10
                    )
                )
            }
        }
    }

    @Test
    fun initialFilter_loadsPaginatorWithInitialFilter() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("filter" to "SPOTS"))

        val viewModel = CategoryListingViewModel(
            tourismRepository = tourismRepository,
            locationProvider = locationProvider,
            savedStateHandle = savedStateHandle
        )

        val state = viewModel.uiState.value
        assertEquals("SPOTS", state.selectedFilter)
    }

    @Test
    fun onSelectFilter_resetsPaginatorAndLoadsNewFilter() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("filter" to "ALL"))

        val viewModel = CategoryListingViewModel(
            tourismRepository = tourismRepository,
            locationProvider = locationProvider,
            savedStateHandle = savedStateHandle
        )

        viewModel.onSelectFilter("STAYS")

        val state = viewModel.uiState.value
        assertEquals("STAY", state.selectedFilter)
    }
}
