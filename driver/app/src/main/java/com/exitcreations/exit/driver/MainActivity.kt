package com.exitcreations.exit.driver

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Surface
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTheme
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.network.ConnectivityObserver
import com.exitcreations.exit.core.push.AppNavigator
import com.exitcreations.exit.core.ride.ActiveRideStore
import dagger.hilt.android.AndroidEntryPoint
import javax.inject.Inject

@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var connectivityObserver: ConnectivityObserver
    @Inject lateinit var sessionManager: SessionManager
    @Inject lateinit var activeRideStore: ActiveRideStore
    @Inject lateinit var appNavigator: AppNavigator

    private val startupViewModel: StartupViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = androidx.activity.SystemBarStyle.auto(
                android.graphics.Color.TRANSPARENT,
                android.graphics.Color.TRANSPARENT
            )
        )
        handleIntent(intent)

        setContent {
            ExitTheme(role = Role.DRIVER) {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = ExitColors.Night
                ) {
                    val authState by startupViewModel.authState.collectAsStateWithLifecycle()
                    DriverNavHost(
                        startupAuthState = authState,
                        connectivityObserver = connectivityObserver,
                        sessionManager = sessionManager,
                        activeRideStore = activeRideStore,
                        appNavigator = appNavigator
                    )
                }
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        handleIntent(intent)
    }

    private fun handleIntent(intent: Intent?) {
        intent?.let { appNavigator.handleIntent(it) }
    }
}
