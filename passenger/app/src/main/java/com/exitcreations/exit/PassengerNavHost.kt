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
import com.exitcreations.exit.passenger.auth.PassengerRegisterRoute
import com.exitcreations.exit.passenger.auth.RegisterRoute
import com.exitcreations.exit.passenger.auth.WelcomeRoute
import com.exitcreations.exit.passenger.auth.WelcomeScreen
import com.exitcreations.exit.passenger.history.RideDetailRoute
import com.exitcreations.exit.passenger.history.RidesHistoryRoute
import com.exitcreations.exit.passenger.profile.PassengerProfileRoute
import com.exitcreations.exit.passenger.profile.PassengerProfileScreen
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.currentBackStackEntryAsState
import com.exitcreations.exit.passenger.ride.ChooseDestinationRoute
import com.exitcreations.exit.passenger.ride.EstimateRoute
import com.exitcreations.exit.passenger.ride.RideHomeRoute
import com.exitcreations.exit.passenger.ride.RideRequestGraph
import com.exitcreations.exit.passenger.ride.RideTrackingRoute
import com.exitcreations.exit.passenger.ride.rideRequestNavGraph
import com.exitcreations.exit.passenger.tourism.ListingRoute
import com.exitcreations.exit.passenger.tourism.PassengerHomeRoute
import com.exitcreations.exit.passenger.tourism.SavedRoute
import com.exitcreations.exit.passenger.tourism.tourismNavGraph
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
                    onCreateAccountClick = { navController.navigate(RegisterRoute) }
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
                    onCreateAccountClick = { navController.navigate(RegisterRoute) }
                )
            }

            composable<RegisterRoute> {
                PassengerRegisterRoute(
                    onBackClick = { navController.popBackStack() },
                    onRegisterSuccess = {
                        navController.navigate(MainShellRoute) {
                            popUpTo(WelcomeRoute) { inclusive = true }
                        }
                    }
                )
            }

            composable<MainShellRoute> {
                PassengerMainShell(
                    activeRideStore = activeRideStore,
                    onShowSnackbar = { msg ->
                        scope.launch { snackbarHostState.showSnackbar(msg) }
                    },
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
    activeRideStore: ActiveRideStore,
    onShowSnackbar: (String) -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableStateOf("home") }

    val homeNavController = rememberNavController()
    val exploreNavController = rememberNavController()
    val rideNavController = rememberNavController()
    val savedNavController = rememberNavController()
    val profileNavController = rememberNavController()

    fun bookRideWithPreset(lat: Double, lng: Double, name: String) {
        selectedTab = "ride"
        rideNavController.navigate(ChooseDestinationRoute(presetLat = lat, presetLng = lng, presetName = name))
    }

    val rideNavBackStackEntry by rideNavController.currentBackStackEntryAsState()
    val isEstimateScreen = selectedTab == "ride" && rideNavBackStackEntry?.destination?.hasRoute<EstimateRoute>() == true

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = ExitColors.Night,
        bottomBar = {
            if (!isEstimateScreen) {
                ExitBottomBar(
                    currentRoute = selectedTab,
                    onTabSelected = { tab ->
                        if (tab == "ride") {
                            val activeRide = activeRideStore.ride.value
                            val isTerminal = activeRide != null && (
                                activeRide.status == com.exitcreations.exit.core.ride.RideStatus.COMPLETED ||
                                activeRide.status == com.exitcreations.exit.core.ride.RideStatus.CANCELLED ||
                                activeRide.status == com.exitcreations.exit.core.ride.RideStatus.TIMED_OUT
                            )
                            if (isTerminal) {
                                activeRideStore.clear()
                            }
                            if (selectedTab == "ride" || isTerminal) {
                                rideNavController.popBackStack(RideHomeRoute, inclusive = false)
                            }
                        }
                        selectedTab = tab
                    }
                )
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.Night)
                .padding(bottom = if (isEstimateScreen) 0.dp else innerPadding.calculateBottomPadding())
        ) {
            when (selectedTab) {
                "home" -> {
                    NavHost(
                        navController = homeNavController,
                        startDestination = PassengerHomeRoute
                    ) {
                        tourismNavGraph(
                            navController = homeNavController,
                            onNavigateToRideHome = { selectedTab = "ride" },
                            onNavigateToRideTracking = { rideId ->
                                selectedTab = "ride"
                                rideNavController.navigate(RideTrackingRoute(rideId))
                            },
                            onBookRideWithPreset = { lat, lng, name ->
                                bookRideWithPreset(lat, lng, name)
                            },
                            onShowSnackbar = onShowSnackbar
                        )
                    }
                }
                "explore" -> {
                    NavHost(
                        navController = exploreNavController,
                        startDestination = ListingRoute("ALL")
                    ) {
                        tourismNavGraph(
                            navController = exploreNavController,
                            onNavigateToRideHome = { selectedTab = "ride" },
                            onNavigateToRideTracking = { rideId ->
                                selectedTab = "ride"
                                rideNavController.navigate(RideTrackingRoute(rideId))
                            },
                            onBookRideWithPreset = { lat, lng, name ->
                                bookRideWithPreset(lat, lng, name)
                            },
                            onShowSnackbar = onShowSnackbar
                        )
                    }
                }
                "ride" -> {
                    NavHost(
                        navController = rideNavController,
                        startDestination = RideRequestGraph
                    ) {
                        rideRequestNavGraph(
                            navController = rideNavController,
                            onYourRidesClick = {
                                selectedTab = "profile"
                                profileNavController.navigate(RidesHistoryRoute)
                            },
                            onNavigateToExploreHome = {
                                selectedTab = "home"
                            }
                        )
                    }
                }
                "saved" -> {
                    NavHost(
                        navController = savedNavController,
                        startDestination = SavedRoute
                    ) {
                        tourismNavGraph(
                            navController = savedNavController,
                            onNavigateToRideHome = { selectedTab = "ride" },
                            onNavigateToRideTracking = { rideId ->
                                selectedTab = "ride"
                                rideNavController.navigate(RideTrackingRoute(rideId))
                            },
                            onBookRideWithPreset = { lat, lng, name ->
                                bookRideWithPreset(lat, lng, name)
                            },
                            onShowSnackbar = onShowSnackbar
                        )
                    }
                }
                "profile" -> {
                    NavHost(
                        navController = profileNavController,
                        startDestination = PassengerProfileRoute
                    ) {
                        composable<PassengerProfileRoute> {
                            com.exitcreations.exit.passenger.profile.PassengerProfileRoute(
                                onYourRidesClick = {
                                    profileNavController.navigate(RidesHistoryRoute)
                                },
                                onSavedPlacesClick = {
                                    selectedTab = "saved"
                                },
                                onLogoutSuccess = onLogout
                            )
                        }

                        composable<RidesHistoryRoute> {
                            RidesHistoryRoute(
                                onRideClick = { rideId, myRating, canRate ->
                                    profileNavController.navigate(
                                        RideDetailRoute(rideId, myRating, canRate)
                                    )
                                },
                                onRequestRideClick = {
                                    selectedTab = "ride"
                                },
                                onActiveRideClick = { rideId ->
                                    selectedTab = "ride"
                                    rideNavController.navigate(RideTrackingRoute(rideId))
                                }
                            )
                        }

                        composable<RideDetailRoute> {
                            com.exitcreations.exit.passenger.history.RideDetailRoute(
                                onBackClick = { profileNavController.popBackStack() }
                            )
                        }
                    }
                }
                else -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Home",
                            style = ExitTypography.ScreenHeadline,
                            color = ExitColors.White
                        )
                    }
                }
            }
        }
    }
}
