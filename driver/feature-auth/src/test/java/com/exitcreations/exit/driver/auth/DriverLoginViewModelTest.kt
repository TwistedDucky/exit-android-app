package com.exitcreations.exit.driver.auth

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.testing.FakeAuthRepository
import com.exitcreations.exit.core.testing.FakeDriverRepository
import com.exitcreations.exit.core.testing.FakeFcmTokenManager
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
class DriverLoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var driverRepository: FakeDriverRepository
    private lateinit var fcmTokenManager: FakeFcmTokenManager
    private lateinit var viewModel: DriverLoginViewModel

    @Before
    fun setup() {
        authRepository = FakeAuthRepository()
        driverRepository = FakeDriverRepository()
        fcmTokenManager = FakeFcmTokenManager()
        viewModel = DriverLoginViewModel(authRepository, driverRepository, fcmTokenManager)
    }

    @Test
    fun `approved driver login navigates to home`() = runTest {
        authRepository.loginDriverResult = Outcome.Success(Unit)
        driverRepository.getDriverDetailsResult = Outcome.Success(
            DriverDetailsDto(
                home_stand = 1L,
                home_stand_name = "Kannur",
                driver_name = "Rajesh",
                is_approved = true,
                vehicle_number = "KL 13 AB 1234",
                driver_photo = null,
                average_rating = 4.9,
                total_ratings = 10
            )
        )

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("password")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(DriverLoginNavigationTarget.Home, state.navigationTarget)
        assertFalse(state.isLoading)
        assertTrue(fcmTokenManager.uploadTokenCalled)
    }

    @Test
    fun `unapproved driver login navigates to pending`() = runTest {
        authRepository.loginDriverResult = Outcome.Success(Unit)
        driverRepository.getDriverDetailsResult = Outcome.Success(
            DriverDetailsDto(
                home_stand = 1L,
                home_stand_name = "Kannur",
                driver_name = "Rajesh",
                is_approved = false,
                vehicle_number = "KL 13 AB 1234",
                driver_photo = null,
                average_rating = 0.0,
                total_ratings = 0
            )
        )

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("password")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(DriverLoginNavigationTarget.Pending, state.navigationTarget)
        assertFalse(state.isLoading)
    }

    @Test
    fun `no driver account shows error`() = runTest {
        authRepository.loginDriverResult = Outcome.Error(
            AppError.Api(code = ApiErrorCode.NO_DRIVER_ACCOUNT, message = "No driver account")
        )

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("password")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals(DriverLoginNavigationTarget.None, state.navigationTarget)
        assertEquals("No driver account found. Register as a driver.", state.phoneError)
    }
}
