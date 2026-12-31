package com.exitcreations.exit.driver.home

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitToggle
import com.exitcreations.exit.core.designsystem.GeofenceNote
import com.exitcreations.exit.core.designsystem.HomeHeader
import com.exitcreations.exit.core.designsystem.QueueBanner
import com.exitcreations.exit.core.designsystem.StatsRow
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

@Composable
fun DriverHomeRoute(
    onNavigateToOffer: (Long) -> Unit,
    onNavigateToRide: (Long) -> Unit,
    onNavigateToPending: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverHomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val notificationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val hasLoc = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
            viewModel.toggleOnline(
                hasNotificationPermission = true,
                hasLocationPermission = hasLoc
            )
        } else {
            onShowSnackbar("Notification permission required to receive requests")
        }
    }

    val locationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
            viewModel.toggleOnline(
                hasNotificationPermission = hasNotif,
                hasLocationPermission = true
            )
        } else {
            onShowSnackbar("Location permission required to enter stand queue")
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.onResumeCheck()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DriverHomeUiEvent.ShowSnackbar -> onShowSnackbar(event.message)
                is DriverHomeUiEvent.NavigateToPending -> onNavigateToPending()
                is DriverHomeUiEvent.NavigateToOffer -> onNavigateToOffer(event.rideId)
                is DriverHomeUiEvent.NavigateToRide -> onNavigateToRide(event.rideId)
                is DriverHomeUiEvent.RequestNotificationPermission -> {
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    }
                }
                is DriverHomeUiEvent.RequestLocationPermission -> {
                    locationLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                }
                is DriverHomeUiEvent.EnableGps -> {
                    onShowSnackbar("Please enable location services (GPS)")
                }
                is DriverHomeUiEvent.StartService -> {
                    DriverOnlineService.start(context)
                }
                is DriverHomeUiEvent.StopService -> {
                    DriverOnlineService.stop(context)
                }
                is DriverHomeUiEvent.StopServiceLocally -> {
                    DriverOnlineService.stopLocally(context)
                }
            }
        }
    }

    DriverHomeScreen(
        uiState = uiState,
        onToggleClick = {
            val hasNotif = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else true
            val hasLoc = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED

            viewModel.toggleOnline(
                hasNotificationPermission = hasNotif,
                hasLocationPermission = hasLoc
            )
        },
        modifier = modifier
    )
}

@Composable
fun DriverHomeScreen(
    uiState: DriverHomeUiState,
    onToggleClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Overlay)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(bottom = 24.dp)
        ) {
            HomeHeader(
                greeting = "",
                kicker = "${uiState.homeStandName.uppercase()} STAND",
                headline = if (uiState.isOnline) {
                    "Good to see\nyou, ${uiState.driverName.ifEmpty { "Driver" }}."
                } else {
                    "You're\noffline."
                }
            )

            Spacer(modifier = Modifier.height(14.dp))

            ExitToggle(
                checked = uiState.isOnline,
                onCheckedChange = { onToggleClick() },
                title = if (uiState.isOnline) "You're online" else "Go online",
                subtitle = if (uiState.isOnline) "Receiving ride requests" else "Join the queue to receive rides",
                modifier = Modifier.padding(horizontal = 18.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (uiState.isOnline) {
                QueueBanner(
                    title = "IN STAND QUEUE",
                    subtitle = if (uiState.heartbeatState == HeartbeatState.Reconnecting) {
                        "Reconnecting…"
                    } else {
                        "Ready for nearby requests · Heartbeat active"
                    },
                    isConnected = uiState.heartbeatState == HeartbeatState.Active,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            } else {
                GeofenceNote(
                    text = uiState.geofenceErrorText
                        ?: "Must be inside ${uiState.homeStandName} Stand to go online.",
                    isError = uiState.isGeofenceError,
                    modifier = Modifier.padding(horizontal = 18.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            StatsRow(
                stat1Value = "★ ${"%.1f".format(java.util.Locale.US, uiState.rating)}",
                stat1Label = "Rating",
                stat2Value = "${uiState.totalRatings}",
                stat2Label = "Ratings",
                modifier = Modifier.padding(horizontal = 18.dp)
            )
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
