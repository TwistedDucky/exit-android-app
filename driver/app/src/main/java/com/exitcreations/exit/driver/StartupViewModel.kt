package com.exitcreations.exit.driver

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.DriverRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class DriverStartupAuthState {
    Loading,
    AuthenticatedApproved,
    AuthenticatedPending,
    Unauthenticated
}

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val driverRepository: DriverRepository,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    private val _authState = MutableStateFlow(DriverStartupAuthState.Loading)
    val authState: StateFlow<DriverStartupAuthState> = _authState.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            if (sessionManager.isLoggedIn()) {
                val outcome = driverRepository.getDriverDetails()
                val details = outcome.getOrNull()
                if (details != null && details.is_approved) {
                    activeRideStore.restore()
                    _authState.value = DriverStartupAuthState.AuthenticatedApproved
                } else {
                    val error = outcome.errorOrNull()
                    if (error is AppError.Api && (error.httpCode == 401 || error.httpCode == 403)) {
                        _authState.value = DriverStartupAuthState.Unauthenticated
                    } else {
                        _authState.value = DriverStartupAuthState.AuthenticatedPending
                    }
                }
            } else {
                _authState.value = DriverStartupAuthState.Unauthenticated
            }
        }
    }
}
