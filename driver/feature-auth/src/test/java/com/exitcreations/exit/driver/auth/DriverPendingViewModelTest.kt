package com.exitcreations.exit.driver.auth

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.testing.FakeAuthRepository
import com.exitcreations.exit.core.testing.FakeDriverRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverPendingViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var driverRepository: FakeDriverRepository
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var viewModel: DriverPendingViewModel

    @Before
    fun setup() {
        driverRepository = FakeDriverRepository()
        authRepository = FakeAuthRepository()
        viewModel = DriverPendingViewModel(driverRepository, authRepository)
    }

    @Test
    fun `checkStatus when approved updates state to approved`() = runTest {
        driverRepository.getDriverDetailsResult = Outcome.Success(
            DriverDetailsDto(
                home_stand = 1L,
                home_stand_name = "Kannur",
                driver_name = "Rajesh",
                is_approved = true,
                vehicle_number = "KL 13 AB 1234",
                driver_photo = null,
                average_rating = 5.0,
                total_ratings = 1
            )
        )

        viewModel.checkStatus()

        val state = viewModel.uiState.value
        assertTrue(state.isApproved)
        assertFalse(state.isLoading)
        assertEquals(1, driverRepository.getDriverDetailsCallCount)
    }

    @Test
    fun `logout calls auth repository logout and updates state`() = runTest {
        viewModel.logout()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedOut)
        assertTrue(authRepository.logoutCalled)
    }
}
