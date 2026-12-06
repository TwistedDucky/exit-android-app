package com.exitcreations.exit.passenger.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PhoneFormatter
import com.exitcreations.exit.core.network.api.LoginRequestDto
import com.exitcreations.exit.core.push.FcmTokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PassengerLoginUiState(
    val phone: String = "",
    val password: String = "",
    val phoneError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val isLoggedIn: Boolean = false
)

@HiltViewModel
class PassengerLoginViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val fcmTokenManager: FcmTokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PassengerLoginUiState())
    val uiState: StateFlow<PassengerLoginUiState> = _uiState.asStateFlow()

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(phone = phone, phoneError = null, generalError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun login() {
        val current = _uiState.value
        val cleanPhone = PhoneFormatter.toApi(current.phone)

        var hasError = false
        var phoneErr: String? = null
        var passErr: String? = null

        if (cleanPhone.length != 10) {
            phoneErr = "Enter a valid 10-digit number"
            hasError = true
        }

        if (current.password.isBlank()) {
            passErr = "Enter your password"
            hasError = true
        }

        if (hasError) {
            _uiState.update { it.copy(phoneError = phoneErr, passwordError = passErr) }
            return
        }

        _uiState.update { it.copy(isLoading = true, generalError = null, phoneError = null, passwordError = null) }

        viewModelScope.launch {
            val result = authRepository.loginPassenger(
                LoginRequestDto(
                    phone_number = cleanPhone,
                    password = current.password
                )
            )

            when (result) {
                is Outcome.Success -> {
                    fcmTokenManager.uploadToken()
                    _uiState.update { it.copy(isLoading = false, isLoggedIn = true) }
                }
                is Outcome.Error -> {
                    val appErr = result.error
                    _uiState.update { state ->
                        when (appErr) {
                            is AppError.Api -> {
                                when (appErr.code) {
                                    ApiErrorCode.INVALID_CREDENTIALS -> state.copy(
                                        isLoading = false,
                                        passwordError = "Invalid phone number or password."
                                    )
                                    ApiErrorCode.NO_PASSENGER_ACCOUNT -> state.copy(
                                        isLoading = false,
                                        phoneError = "No passenger account found. Create an account."
                                    )
                                    ApiErrorCode.VALIDATION_ERROR -> state.copy(
                                        isLoading = false,
                                        phoneError = appErr.fieldErrors?.get("phone_number")?.firstOrNull(),
                                        passwordError = appErr.fieldErrors?.get("password")?.firstOrNull()
                                    )
                                    else -> state.copy(
                                        isLoading = false,
                                        generalError = appErr.message
                                    )
                                }
                            }
                            is AppError.Network -> state.copy(
                                isLoading = false,
                                generalError = "No internet connection. Try again."
                            )
                            else -> state.copy(
                                isLoading = false,
                                generalError = appErr.message
                            )
                        }
                    }
                }
            }
        }
    }
}
