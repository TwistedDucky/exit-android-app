package com.exitcreations.exit.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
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
import com.exitcreations.exit.core.designsystem.InAppNotificationBanner
import com.exitcreations.exit.core.designsystem.OfflineBanner
import com.exitcreations.exit.core.network.ConnectivityObserver
import com.exitcreations.exit.core.push.AppNavigator
import com.exitcreations.exit.core.push.NavCommand
import com.exitcreations.exit.core.ride.ActiveRideStore
import com.exitcreations.exit.core.ride.RideNotice
import com.exitcreations.exit.driver.account.DriverProfileRoute
import com.exitcreations.exit.driver.account.DriverRatingsRoute
import com.exitcreations.exit.driver.account.DriverRidesRoute
import com.exitcreations.exit.driver.auth.DriverLoginRoute
import com.exitcreations.exit.driver.auth.DriverPendingRoute
import com.exitcreations.exit.driver.auth.DriverRegistrationGraphRoute
import com.exitcreations.exit.driver.auth.DriverWelcomeRoute
import com.exitcreations.exit.driver.auth.DriverWelcomeScreen
import com.exitcreations.exit.driver.auth.driverRegistrationNavGraph
import com.exitcreations.exit.driver.home.DriverHomeRoute
import com.exitcreations.exit.driver.ride.DriverOfferRoute
import com.exitcreations.exit.driver.ride.DriverRideRoute
import com.exitcreations.exit.driver.auth.DriverLoginRoute as DriverLoginScreenRoute
import com.exitcreations.exit.driver.auth.DriverPendingRoute as DriverPendingScreenRoute
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.serialization.Serializable

@Serializable
object DriverMainShellRoute

@Composable
fun DriverNavHost(
    startupAuthState: DriverStartupAuthState,
    connectivityObserver: ConnectivityObserver,
    sessionManager: SessionManager,
    activeRideStore: ActiveRideStore,
    appNavigator: AppNavigator,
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
                RideNotice.STATUS_CHANGED -> "Ride status changed"
                RideNotice.CANCELLED -> "Ride cancelled"
            }
        }
    }

    LaunchedEffect(Unit) {
        appNavigator.commands.collectLatest { command ->
            when (command) {
                is NavCommand.OpenOffer -> {
                    command.rideId.toLongOrNull()?.let { rideId ->
                        navController.navigate(DriverOfferRoute(rideId))
                    }
                }
                is NavCommand.OpenRide -> {
                    command.rideId.toLongOrNull()?.let { rideId ->
                        navController.navigate(DriverRideRoute(rideId))
                    }
                }
            }
        }
    }

    val startDestination: Any = when (startupAuthState) {
        DriverStartupAuthState.AuthenticatedApproved -> DriverMainShellRoute
        DriverStartupAuthState.AuthenticatedPending -> DriverPendingRoute
        DriverStartupAuthState.Unauthenticated, DriverStartupAuthState.Loading -> DriverWelcomeRoute
    }

    Box(modifier = modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable<DriverWelcomeRoute> {
                DriverWelcomeScreen(
                    onLoginClick = { navController.navigate(DriverLoginRoute) },
                    onRegisterClick = { navController.navigate(DriverRegistrationGraphRoute) }
                )
            }

            composable<DriverLoginRoute> {
                DriverLoginScreenRoute(
                    onBackClick = { navController.popBackStack() },
                    onLoginHome = {
                        navController.navigate(DriverMainShellRoute) {
                            popUpTo(DriverWelcomeRoute) { inclusive = true }
                        }
                    },
                    onLoginPending = {
                        navController.navigate(DriverPendingRoute) {
                            popUpTo(DriverWelcomeRoute) { inclusive = true }
                        }
                    },
                    onRegisterClick = { navController.navigate(DriverRegistrationGraphRoute) }
                )
            }

            driverRegistrationNavGraph(
                rootNavController = navController,
                onRegistrationCompletePending = {
                    navController.navigate(DriverPendingRoute) {
                        popUpTo(DriverWelcomeRoute) { inclusive = true }
                    }
                },
                onRegistrationCompleteLoginWithSnackbar = { snackbarMsg ->
                    navController.navigate(DriverLoginRoute) {
                        popUpTo(DriverWelcomeRoute) { inclusive = true }
                    }
                    scope.launch { snackbarHostState.showSnackbar(snackbarMsg) }
                },
                onBackFromStep1 = { navController.popBackStack() }
            )

            composable<DriverPendingRoute> {
                DriverPendingScreenRoute(
                    onApproved = {
                        navController.navigate(DriverMainShellRoute) {
                            popUpTo(DriverPendingRoute) { inclusive = true }
                        }
                    },
                    onLoggedOut = {
                        navController.navigate(DriverWelcomeRoute) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }

            composable<DriverMainShellRoute> {
                DriverMainShell(
                    onLogout = {
                        navController.navigate(DriverWelcomeRoute) {
                            popUpTo(DriverMainShellRoute) { inclusive = true }
                        }
                    },
                    onNavigateToOffer = { rideId ->
                        navController.navigate(DriverOfferRoute(rideId))
                    },
                    onNavigateToRide = { rideId ->
                        navController.navigate(DriverRideRoute(rideId))
                    },
                    onNavigateToPending = {
                        navController.navigate(DriverPendingRoute) {
                            popUpTo(DriverMainShellRoute) { inclusive = true }
                        }
                    },
                    onShowSnackbar = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            }

            composable<DriverOfferRoute> {
                DriverOfferRoute(
                    onNavigateToRide = { rideId ->
                        navController.navigate(DriverRideRoute(rideId)) {
                            popUpTo(DriverOfferRoute::class) { inclusive = true }
                        }
                    },
                    onNavigateToHome = {
                        navController.navigate(DriverMainShellRoute) {
                            popUpTo(DriverOfferRoute::class) { inclusive = true }
                        }
                    },
                    onShowSnackbar = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    }
                )
            }

            composable<DriverRideRoute> {
                DriverRideRoute(
                    onNavigateToHome = {
                        navController.navigate(DriverMainShellRoute) {
                            popUpTo(DriverRideRoute::class) { inclusive = true }
                        }
                    },
                    onShowSnackbar = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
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
                    navController.navigate(DriverWelcomeRoute) {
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
fun DriverMainShell(
    onLogout: () -> Unit,
    onNavigateToOffer: (Long) -> Unit,
    onNavigateToRide: (Long) -> Unit,
    onNavigateToPending: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("home") }
    val accountNavController = rememberNavController()

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ExitColors.Night,
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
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
                .padding(bottom = innerPadding.calculateBottomPadding())
        ) {
            when (selectedTab) {
                "home" -> {
                    DriverHomeRoute(
                        onNavigateToOffer = onNavigateToOffer,
                        onNavigateToRide = onNavigateToRide,
                        onNavigateToPending = onNavigateToPending,
                        onShowSnackbar = onShowSnackbar
                    )
                }
                "rides" -> {
                    DriverRidesRoute()
                }
                "account" -> {
                    NavHost(
                        navController = accountNavController,
                        startDestination = DriverProfileRoute
                    ) {
                        composable<DriverProfileRoute> {
                            com.exitcreations.exit.driver.account.DriverProfileRoute(
                                onRatingsClick = {
                                    accountNavController.navigate(DriverRatingsRoute)
                                },
                                onLogoutSuccess = onLogout
                            )
                        }

                        composable<DriverRatingsRoute> {
                            com.exitcreations.exit.driver.account.DriverRatingsRoute(
                                onBackClick = { accountNavController.popBackStack() }
                            )
                        }
                    }
                }
                else -> {
                    DriverHomeRoute(
                        onNavigateToOffer = onNavigateToOffer,
                        onNavigateToRide = onNavigateToRide,
                        onNavigateToPending = onNavigateToPending,
                        onShowSnackbar = onShowSnackbar
                    )
                }
            }
        }
    }
}
