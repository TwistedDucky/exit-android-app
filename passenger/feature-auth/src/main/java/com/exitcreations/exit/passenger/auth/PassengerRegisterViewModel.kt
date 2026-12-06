package com.exitcreations.exit.passenger.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PhoneFormatter
import com.exitcreations.exit.core.network.api.LoginRequestDto
import com.exitcreations.exit.core.network.api.RegisterPassengerRequestDto
import com.exitcreations.exit.core.push.FcmTokenManager
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PassengerRegisterUiState(
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val password: String = "",
    val age: String = "",
    val sex: String? = null,
    val firstNameError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,
    val ageError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val isRegisteredAndLoggedIn: Boolean = false
)

@HiltViewModel
class PassengerRegisterViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val fcmTokenManager: FcmTokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(PassengerRegisterUiState())
    val uiState: StateFlow<PassengerRegisterUiState> = _uiState.asStateFlow()

    fun onFirstNameChanged(firstName: String) {
        _uiState.update { it.copy(firstName = firstName, firstNameError = null, generalError = null) }
    }

    fun onLastNameChanged(lastName: String) {
        _uiState.update { it.copy(lastName = lastName, generalError = null) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(phone = phone, phoneError = null, generalError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun onAgeChanged(age: String) {
        _uiState.update { it.copy(age = age, ageError = null, generalError = null) }
    }

    fun onSexSelected(sex: String?) {
        _uiState.update { it.copy(sex = sex, generalError = null) }
    }

    fun register() {
        val current = _uiState.value
        val cleanPhone = PhoneFormatter.toApi(current.phone)

        var hasError = false
        var fnameErr: String? = null
        var phoneErr: String? = null
        var passErr: String? = null
        var ageErr: String? = null

        if (current.firstName.isBlank()) {
            fnameErr = "First name is required"
            hasError = true
        }

        if (cleanPhone.length != 10) {
            phoneErr = "Enter a valid 10-digit number"
            hasError = true
        }

        if (current.password.isBlank()) {
            passErr = "Enter your password"
            hasError = true
        }

        val ageInt = current.age.trim().let {
            if (it.isEmpty()) null
            else {
                val parsed = it.toIntOrNull()
                if (parsed == null || parsed <= 0) {
                    ageErr = "Enter a valid age"
                    hasError = true
                    null
                } else {
                    parsed
                }
            }
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    firstNameError = fnameErr,
                    phoneError = phoneErr,
                    passwordError = passErr,
                    ageError = ageErr
                )
            }
            return
        }

        _uiState.update {
            it.copy(
                isLoading = true,
                generalError = null,
                firstNameError = null,
                phoneError = null,
                passwordError = null,
                ageError = null
            )
        }

        viewModelScope.launch {
            val registerResult = authRepository.registerPassenger(
                RegisterPassengerRequestDto(
                    first_name = current.firstName.trim(),
                    last_name = current.lastName.trim().ifBlank { null },
                    phone_number = cleanPhone,
                    password = current.password,
                    age = ageInt,
                    sex = current.sex
                )
            )

            when (registerResult) {
                is Outcome.Success -> {
                    // Auto-login on registration success
                    val loginResult = authRepository.loginPassenger(
                        LoginRequestDto(
                            phone_number = cleanPhone,
                            password = current.password
                        )
                    )
                    when (loginResult) {
                        is Outcome.Success -> {
                            fcmTokenManager.uploadToken()
                            _uiState.update { it.copy(isLoading = false, isRegisteredAndLoggedIn = true) }
                        }
                        is Outcome.Error -> {
                            _uiState.update { state ->
                                state.copy(
                                    isLoading = false,
                                    generalError = "Account created. Please log in."
                                )
                            }
                        }
                    }
                }
                is Outcome.Error -> {
                    val appErr = registerResult.error
                    _uiState.update { state ->
                        when (appErr) {
                            is AppError.Api -> {
                                if (appErr.code == ApiErrorCode.VALIDATION_ERROR) {
                                    state.copy(
                                        isLoading = false,
                                        firstNameError = appErr.fieldErrors?.get("first_name")?.firstOrNull(),
                                        phoneError = appErr.fieldErrors?.get("phone_number")?.firstOrNull(),
                                        passwordError = appErr.fieldErrors?.get("password")?.firstOrNull(),
                                        ageError = appErr.fieldErrors?.get("age")?.firstOrNull()
                                    )
                                } else {
                                    state.copy(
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
