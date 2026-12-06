package com.exitcreations.exit

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.exitcreations.exit.core.auth.SessionEvent
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.designsystem.DialogVariant
import com.exitcreations.exit.core.designsystem.ExitBottomBar
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitDialog
import com.exitcreations.exit.core.designsystem.ExitSnackbarHost
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.InAppNotificationBanner
import com.exitcreations.exit.core.designsystem.OfflineBanner
import com.exitcreations.exit.core.network.ConnectivityObserver
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideNotice
import com.exitcreations.exit.passenger.auth.LoginRoute
import com.exitcreations.exit.passenger.auth.PassengerLoginRoute
import com.exitcreations.exit.passenger.auth.WelcomeRoute
import com.exitcreations.exit.passenger.auth.WelcomeScreen
import com.exitcreations.exit.passenger.ride.RideRequestGraph
import com.exitcreations.exit.passenger.ride.rideRequestNavGraph
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object MainShellRoute

@Composable
fun PassengerNavHost(
    startupAuthState: StartupAuthState,
    connectivityObserver: ConnectivityObserver,
    sessionManager: SessionManager,
    activeRideStore: ActiveRideStore,
    navController: NavHostController = rememberNavController(),
    modifier: Modifier = Modifier
) {
    val isOnline by connectivityObserver.isOnline.collectAsStateWithLifecycle(initialValue = true)
    var showSessionExpiredDialog by remember { mutableStateOf(false) }
    var inAppNoticeTitle by remember { mutableStateOf<String?>(null) }
    var inAppNoticeMsg by remember { mutableStateOf<String?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(Unit) {
        sessionManager.sessionEvents.collectLatest { event ->
            if (event == SessionEvent.EXPIRED) {
                showSessionExpiredDialog = true
            }
        }
    }

    LaunchedEffect(Unit) {
        activeRideStore.notices.collectLatest { notice ->
            inAppNoticeTitle = "Ride Update"
            inAppNoticeMsg = when (notice) {
                RideNotice.STATUS_CHANGED -> "Your ride status has changed"
                RideNotice.CANCELLED -> "Ride has been cancelled"
            }
        }
    }

    val startDestination: Any = when (startupAuthState) {
        StartupAuthState.Authenticated -> MainShellRoute
        StartupAuthState.Unauthenticated, StartupAuthState.Loading -> WelcomeRoute
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable<WelcomeRoute> {
                WelcomeScreen(
                    onLoginClick = { navController.navigate(LoginRoute) },
                    onCreateAccountClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Registration coming soon")
                        }
                    }
                )
            }

            composable<LoginRoute> {
                PassengerLoginRoute(
                    onBackClick = { navController.popBackStack() },
                    onLoginSuccess = {
                        navController.navigate(MainShellRoute) {
                            popUpTo(WelcomeRoute) { inclusive = true }
                        }
                    },
                    onCreateAccountClick = {
                        scope.launch {
                            snackbarHostState.showSnackbar("Registration coming soon")
                        }
                    }
                )
            }

            composable<MainShellRoute> {
                PassengerMainShell(
                    onLogout = {
                        navController.navigate(WelcomeRoute) {
                            popUpTo(MainShellRoute) { inclusive = true }
                        }
                    }
                )
            }
        }

        Column(modifier = Modifier.align(Alignment.TopCenter)) {
            OfflineBanner(
                visible = !isOnline,
                onRetry = {}
            )

            InAppNotificationBanner(
                title = inAppNoticeTitle ?: "",
                message = inAppNoticeMsg ?: "",
                visible = inAppNoticeTitle != null,
                onClick = { inAppNoticeTitle = null }
            )
        }

        ExitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )

        if (showSessionExpiredDialog) {
            ExitDialog(
                title = "Session expired.",
                message = "Please log in again to continue.",
                onConfirm = {
                    showSessionExpiredDialog = false
                    navController.navigate(WelcomeRoute) {
                        popUpTo(0) { inclusive = true }
                    }
                },
                onDismiss = { showSessionExpiredDialog = false },
                confirmText = "LOG IN",
                dismissText = null,
                variant = DialogVariant.SessionExpired
            )
        }
    }
}

@Composable
fun PassengerMainShell(
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("home") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        bottomBar = {
            ExitBottomBar(
                currentRoute = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.Night)
                .padding(innerPadding),
            contentAlignment = Alignment.Center
        ) {
            when (selectedTab) {
                "home" -> Text("Explore / Home (WP-07)", style = ExitTypography.ScreenHeadline, color = ExitColors.White)
                "explore" -> Text("Categories (WP-07)", style = ExitTypography.ScreenHeadline, color = ExitColors.White)
                "ride" -> {
                    val rideNavController = rememberNavController()
                    NavHost(
                        navController = rideNavController,
                        startDestination = RideRequestGraph
                    ) {
                        rideRequestNavGraph(
                            navController = rideNavController,
                            onYourRidesClick = {
                                selectedTab = "profile"
                            }
                        )
                    }
                }
                "saved" -> Text("Saved Places (WP-07)", style = ExitTypography.ScreenHeadline, color = ExitColors.White)
                "profile" -> Text("You / Profile (WP-08)", style = ExitTypography.ScreenHeadline, color = ExitColors.White)
                else -> Text("Home", style = ExitTypography.ScreenHeadline, color = ExitColors.White)
            }
        }
    }
}
