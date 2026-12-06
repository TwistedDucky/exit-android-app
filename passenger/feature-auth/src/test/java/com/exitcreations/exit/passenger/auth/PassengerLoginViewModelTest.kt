package com.exitcreations.exit.passenger.auth

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.testing.FakeAuthRepository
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
class PassengerLoginViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var fcmTokenManager: FakeFcmTokenManager
    private lateinit var viewModel: PassengerLoginViewModel

    @Before
    fun setup() {
        authRepository = FakeAuthRepository()
        fcmTokenManager = FakeFcmTokenManager()
        viewModel = PassengerLoginViewModel(authRepository, fcmTokenManager)
    }

    @Test
    fun `login with invalid phone shows error`() = runTest {
        viewModel.onPhoneChanged("123")
        viewModel.onPasswordChanged("password")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals("Enter a valid 10-digit number", state.phoneError)
        assertFalse(state.isLoading)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `login with empty password shows error`() = runTest {
        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("")
        viewModel.login()

        val state = viewModel.uiState.value
        assertEquals("Enter your password", state.passwordError)
        assertFalse(state.isLoading)
        assertFalse(state.isLoggedIn)
    }

    @Test
    fun `successful login updates state and uploads fcm token`() = runTest {
        authRepository.loginPassengerResult = Outcome.Success(Unit)

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("secret123")
        viewModel.login()

        val state = viewModel.uiState.value
        assertTrue(state.isLoggedIn)
        assertFalse(state.isLoading)
        assertTrue(fcmTokenManager.uploadTokenCalled)
        assertEquals("9876543210", authRepository.lastLoginPassengerRequest?.phone_number)
    }

    @Test
    fun `login failure invalid credentials sets password error`() = runTest {
        authRepository.loginPassengerResult = Outcome.Error(
            AppError.Api(code = ApiErrorCode.INVALID_CREDENTIALS, message = "Invalid phone or password")
        )

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("wrongpass")
        viewModel.login()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertEquals("Invalid phone number or password.", state.passwordError)
    }

    @Test
    fun `login failure no passenger account sets phone error`() = runTest {
        authRepository.loginPassengerResult = Outcome.Error(
            AppError.Api(code = ApiErrorCode.NO_PASSENGER_ACCOUNT, message = "No passenger account")
        )

        viewModel.onPhoneChanged("9876543210")
        viewModel.onPasswordChanged("pass123")
        viewModel.login()

        val state = viewModel.uiState.value
        assertFalse(state.isLoggedIn)
        assertEquals("No passenger account found. Create an account.", state.phoneError)
    }
}
