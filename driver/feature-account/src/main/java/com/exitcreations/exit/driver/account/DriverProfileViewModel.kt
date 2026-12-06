package com.exitcreations.exit.driver.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.ride.DriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class DriverProfileUiState(
    val details: DriverDetailsDto? = null,
    val isLoading: Boolean = true,
    val error: String? = null,
    val showLogoutDialog: Boolean = false,
    val isLoggedOut: Boolean = false
)

@HiltViewModel
class DriverProfileViewModel @Inject constructor(
    private val driverRepository: DriverRepository,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverProfileUiState())
    val uiState: StateFlow<DriverProfileUiState> = _uiState.asStateFlow()

    init {
        loadDetails()
    }

    fun loadDetails() {
        _uiState.update { it.copy(isLoading = true, error = null) }
        viewModelScope.launch {
            when (val result = driverRepository.getDriverDetails()) {
                is Outcome.Success -> {
                    _uiState.update {
                        it.copy(details = result.data, isLoading = false)
                    }
                }
                is Outcome.Error -> {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = result.error.message ?: "Failed to load driver details"
                        )
                    }
                }
            }
        }
    }

    fun showLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = true) }
    }

    fun dismissLogoutDialog() {
        _uiState.update { it.copy(showLogoutDialog = false) }
    }

    fun logout() {
        _uiState.update { it.copy(showLogoutDialog = false, isLoading = true) }
        viewModelScope.launch {
            authRepository.logout()
            _uiState.update { it.copy(isLoading = false, isLoggedOut = true) }
        }
    }
}
