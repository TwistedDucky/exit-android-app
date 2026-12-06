package com.exitcreations.exit.passenger.tourism

import androidx.lifecycle.SavedStateHandle
import app.cash.turbine.test
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class RatePlaceViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val tourismRepository: TourismRepository = mockk(relaxed = true)

    @Test
    fun submitRating_successEmitsSuccessEffect() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("uuid" to "place-1", "name" to "The Local Table"))

        coEvery {
            tourismRepository.submitRating("place-1", 5, "Lovely place")
        } returns Outcome.Success(Unit)

        val viewModel = RatePlaceViewModel(
            tourismRepository = tourismRepository,
            savedStateHandle = savedStateHandle
        )

        viewModel.onRatingChanged(5)
        viewModel.onReviewChanged("Lovely place")

        viewModel.effects.test {
            viewModel.submitRating()
            val effect = awaitItem()
            assertEquals(RatePlaceEffect.Success, effect)
        }
    }

    @Test
    fun submitRating_alreadyRatedEmitsAlreadyRatedEffect() = runTest {
        val savedStateHandle = SavedStateHandle(mapOf("uuid" to "place-1", "name" to "The Local Table"))

        coEvery {
            tourismRepository.submitRating("place-1", 5, any())
        } returns Outcome.Error(AppError.Api(ApiErrorCode.ALREADY_RATED, "Already rated", 409, "ALREADY_RATED"))

        val viewModel = RatePlaceViewModel(
            tourismRepository = tourismRepository,
            savedStateHandle = savedStateHandle
        )

        viewModel.onRatingChanged(5)

        viewModel.effects.test {
            viewModel.submitRating()
            val effect = awaitItem()
            assertEquals(RatePlaceEffect.AlreadyRated, effect)
        }
    }
}
