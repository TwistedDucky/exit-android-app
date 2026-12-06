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
            RatingsResponseDto(ratings = ratings, total = 1, page = 1, total_pages = 1, page_size = 10)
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
}
