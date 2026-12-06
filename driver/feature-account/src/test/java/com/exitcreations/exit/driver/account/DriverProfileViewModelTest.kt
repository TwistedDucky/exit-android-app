package com.exitcreations.exit.driver.account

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
class DriverProfileViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var driverRepository: FakeDriverRepository
    private lateinit var authRepository: FakeAuthRepository
    private lateinit var viewModel: DriverProfileViewModel

    @Before
    fun setup() {
        driverRepository = FakeDriverRepository()
        authRepository = FakeAuthRepository()
    }

    @Test
    fun `loads driver details on init`() = runTest {
        driverRepository.getDriverDetailsResult = Outcome.Success(
            DriverDetailsDto(
                home_stand = 1L,
                home_stand_name = "Chelimparamba Stand",
                driver_name = "Rajesh K.",
                is_approved = true,
                vehicle_number = "KL-13 AB 4521",
                driver_photo = null,
                average_rating = 4.8,
                total_ratings = 8
            )
        )

        viewModel = DriverProfileViewModel(driverRepository, authRepository)

        val state = viewModel.uiState.value
        assertEquals("Rajesh K.", state.details?.driver_name)
        assertEquals("KL-13 AB 4521", state.details?.vehicle_number)
        assertFalse(state.isLoading)
    }

    @Test
    fun `logout updates state and calls auth repository logout`() = runTest {
        viewModel = DriverProfileViewModel(driverRepository, authRepository)

        viewModel.showLogoutDialog()
        assertTrue(viewModel.uiState.value.showLogoutDialog)

        viewModel.logout()
        assertTrue(viewModel.uiState.value.isLoggedOut)
        assertTrue(authRepository.logoutCalled)
    }
}
