package com.exitcreations.exit.passenger.auth

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.RegisterPassengerResponseDto
import com.exitcreations.exit.core.testing.FakeAuthRepository
import com.exitcreations.exit.core.testing.FakeFcmTokenManager
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PassengerRegisterViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var fcmTokenManager: FakeFcmTokenManager
    private lateinit var viewModel: PassengerRegisterViewModel

    @Before
    fun setup() {
        authRepository = FakeAuthRepository()
        fcmTokenManager = FakeFcmTokenManager()
        viewModel = PassengerRegisterViewModel(authRepository, fcmTokenManager)
    }

    @Test
    fun `register with empty first name shows error`() = runTest {
        viewModel.onFirstNameChanged("")
        viewModel.onPhoneChanged("9796532850")
        viewModel.onPasswordChanged("pass123")
        viewModel.register()

        val state = viewModel.uiState.value
        assertEquals("First name is required", state.firstNameError)
        assertFalse(state.isRegisteredAndLoggedIn)
    }

    @Test
    fun `register with invalid phone number shows error`() = runTest {
        viewModel.onFirstNameChanged("Anjali")
        viewModel.onPhoneChanged("1234")
        viewModel.onPasswordChanged("pass123")
        viewModel.register()

        val state = viewModel.uiState.value
        assertEquals("Enter a valid 10-digit number", state.phoneError)
        assertFalse(state.isRegisteredAndLoggedIn)
    }

    @Test
    fun `register success auto logins and uploads fcm token`() = runTest {
        authRepository.registerPassengerResult = Outcome.Success(RegisterPassengerResponseDto("OK", "9796532850"))
        authRepository.loginPassengerResult = Outcome.Success(Unit)

        viewModel.onFirstNameChanged("Anjali")
        viewModel.onLastNameChanged("Menon")
        viewModel.onPhoneChanged("9796532850")
        viewModel.onPasswordChanged("pass1234")
        viewModel.onAgeChanged("24")
        viewModel.onSexSelected("F")
        viewModel.register()

        val state = viewModel.uiState.value
        assertTrue(state.isRegisteredAndLoggedIn)
        assertFalse(state.isLoading)
        assertTrue(fcmTokenManager.uploadTokenCalled)
        assertEquals("Anjali", authRepository.lastRegisterPassengerRequest?.first_name)
        assertEquals("Menon", authRepository.lastRegisterPassengerRequest?.last_name)
        assertEquals("9796532850", authRepository.lastRegisterPassengerRequest?.phone_number)
        assertEquals(24, authRepository.lastRegisterPassengerRequest?.age)
        assertEquals("F", authRepository.lastRegisterPassengerRequest?.sex)
    }

    @Test
    fun `register validation error maps field errors`() = runTest {
        authRepository.registerPassengerResult = Outcome.Error(
            AppError.Api(
                code = ApiErrorCode.VALIDATION_ERROR,
                message = "Validation failed",
                details = mapOf(
                    "fields" to kotlinx.serialization.json.buildJsonObject {
                        put("phone_number", kotlinx.serialization.json.buildJsonArray { add(kotlinx.serialization.json.JsonPrimitive("A user with this phone number already exists.")) })
                    }
                )
            )
        )

        viewModel.onFirstNameChanged("Anjali")
        viewModel.onPhoneChanged("9796532850")
        viewModel.onPasswordChanged("pass1234")
        viewModel.register()

        val state = viewModel.uiState.value
        assertFalse(state.isRegisteredAndLoggedIn)
        assertEquals("A user with this phone number already exists.", state.phoneError)
    }
}
