package com.exitcreations.exit.driver.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.ride.DriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverPendingUiState(
    val isLoading: Boolean = false,
    val isApproved: Boolean = false,
    val isLoggedOut: Boolean = false,
    val errorMessage: String? = null
)

@HiltViewModel
class DriverPendingViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverPendingUiState())
    val uiState: StateFlow<DriverPendingUiState> = _uiState.asStateFlow()

    fun checkStatus() {
        _uiState.update { it.copy(isLoading = true, errorMessage = null) }
        viewModelScope.launch {
            val result = driverRepository.getDriverDetails()
            val details = result.getOrNull()
            if (details != null) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        isApproved = details.is_approved
                    )
                }
            } else {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = result.errorOrNull()?.message ?: "Failed to check status."
                    )
                }
            }
        }
    }

    fun logout() {
        _uiState.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }
}
