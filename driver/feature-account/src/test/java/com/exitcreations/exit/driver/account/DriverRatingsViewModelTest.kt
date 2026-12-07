package com.exitcreations.exit.driver.account

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.RatingDto
import com.exitcreations.exit.core.network.api.RatingsResponseDto
import com.exitcreations.exit.core.testing.FakeDriverRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverRatingsViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var driverRepository: FakeDriverRepository
    private lateinit var viewModel: DriverRatingsViewModel

    @Before
    fun setup() {
        driverRepository = FakeDriverRepository()
    }

    @Test
    fun `loads ratings on init`() = runTest {
        val ratings = listOf(
            RatingDto(
                id = 8L,
                ride_id = 53L,
                rating = 5,
                review = "Smooth ride",
                reviewer = "Anjali",
                created_at = "2026-12-06T04:53:23Z",
                updated_at = "2026-12-06T04:53:23Z"
            )
        )
        driverRepository.getRatingsResult = Outcome.Success(
            RatingsResponseDto(ratings = ratings, total = 1, page = 1, totalPages = 1, pageSize = 10)
        )

        viewModel = DriverRatingsViewModel(driverRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        val state = viewModel.uiState.value
        assertEquals(1, state.ratings.size)
        assertEquals(5, state.ratings.first().rating)
        assertEquals("Smooth ride", state.ratings.first().review)
        assertFalse(state.isLoadingInitial)
    }

    @Test
    fun `loadNextPage appends ratings from page 2`() = runTest {
        val rating1 = RatingDto(8L, 53L, 5, "Smooth ride", "Anjali", false, "2026-12-06T04:53:23Z", "2026-12-06T04:53:23Z")
        val rating2 = RatingDto(9L, 54L, 4, "Good driver", "Rahul", false, "2026-12-06T05:00:00Z", "2026-12-06T05:00:00Z")

        driverRepository.getRatingsHandler = { page ->
            val ratings = if (page == 1) listOf(rating1) else listOf(rating2)
            Outcome.Success(
                RatingsResponseDto(ratings = ratings, total = 2, page = page, totalPages = 2, pageSize = 1)
            )
        }

        viewModel = DriverRatingsViewModel(driverRepository)
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
            viewModel.uiState.collect()
        }

        assertEquals(1, viewModel.uiState.value.ratings.size)

        viewModel.loadNextPage()

        val state = viewModel.uiState.value
        assertEquals(2, state.ratings.size)
        assertEquals(8L, state.ratings[0].id)
        assertEquals(9L, state.ratings[1].id)
        assertEquals(2, state.page)
    }
}
