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

    @Test
    fun loadNextPage_appendsItemsFromPage2() = runTest {
        val page1Item = samplePlace.copy(uuid = "p1", name = "Place 1")
        val page2Item = samplePlace.copy(uuid = "p2", name = "Place 2")

        every {
            tourismRepository.getPlacesPaginator(any(), any(), any())
        } answers {
            Paginator(initialPage = 1, keySelector = { it.uuid }) { page ->
                val items = if (page == 1) listOf(page1Item) else listOf(page2Item)
                Outcome.Success(
                    PageEnvelope(
                        items = items,
                        total = 2,
                        page = page,
                        totalPages = 2,
                        pageSize = 1
                    )
                )
            }
        }

        val viewModel = CategoryListingViewModel(
            tourismRepository = tourismRepository,
            locationProvider = locationProvider,
            savedStateHandle = SavedStateHandle()
        )

        assertEquals(1, viewModel.uiState.value.paginatorState.items.size)
        assertEquals("Place 1", viewModel.uiState.value.paginatorState.items[0].name)

        viewModel.loadNextPage()

        val state = viewModel.uiState.value.paginatorState
        assertEquals(2, state.items.size)
        assertEquals("Place 1", state.items[0].name)
        assertEquals("Place 2", state.items[1].name)
        assertEquals(2, state.currentPage)
    }
}
