package com.exitcreations.exit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.ride.ActiveRideStore
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class StartupAuthState {
    Loading,
    Authenticated,
    Unauthenticated
}

@HiltViewModel
class StartupViewModel @Inject constructor(
    private val sessionManager: SessionManager,
    private val activeRideStore: ActiveRideStore
) : ViewModel() {

    private val _authState = MutableStateFlow(StartupAuthState.Loading)
    val authState: StateFlow<StartupAuthState> = _authState.asStateFlow()

    init {
        checkSession()
    }

    fun checkSession() {
        viewModelScope.launch {
            if (sessionManager.isLoggedIn()) {
                activeRideStore.restore()
                _authState.value = StartupAuthState.Authenticated
            } else {
                _authState.value = StartupAuthState.Unauthenticated
            }
        }
    }
}
