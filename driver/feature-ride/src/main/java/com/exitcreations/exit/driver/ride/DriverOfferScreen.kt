package com.exitcreations.exit.driver.ride

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.maps.ExitRouteMapView
import com.exitcreations.exit.core.model.DistanceFormatter
import com.exitcreations.exit.core.model.LatLng

@Composable
fun DriverOfferRoute(
    onNavigateToRide: (Long) -> Unit,
    onNavigateToHome: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverOfferViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current

    BackHandler(enabled = uiState.isPending) {
        // Disable back while offer is pending
    }

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DriverOfferUiEvent.ShowSnackbar -> onShowSnackbar(event.message)
                is DriverOfferUiEvent.NavigateToRide -> onNavigateToRide(event.rideId)
                is DriverOfferUiEvent.NavigateToHome -> onNavigateToHome()
                is DriverOfferUiEvent.StopServiceLocally -> {
                    val stopIntent = android.content.Intent().apply {
                        action = "com.exitcreations.exit.driver.STOP_ONLINE_LOCALLY"
                    }
                    stopIntent.setPackage(context.packageName)
                    context.startService(stopIntent)
                }
                is DriverOfferUiEvent.VibrateOnce -> {
                    try {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
                            vibratorManager.defaultVibrator.vibrate(VibrationEffect.createOneShot(500, VibrationEffect.DEFAULT_AMPLITUDE))
                        } else {
                            @Suppress("DEPRECATION")
                            val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
                            vibrator.vibrate(500)
                        }
                    } catch (e: Exception) {
                        // Ignore if vibration fails
                    }
                }
            }
        }
    }

    DriverOfferScreen(
        uiState = uiState,
        onAccept = { viewModel.acceptOffer() },
        onDecline = { viewModel.declineOffer() },
        modifier = modifier
    )
}

@Composable
fun DriverOfferScreen(
    uiState: DriverOfferUiState,
    onAccept: () -> Unit,
    onDecline: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Dark)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(top = 16.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Kicker
            Text(
                text = "NEW RIDE REQUEST",
                style = ExitTypography.FieldLabel,
                color = ExitColors.Orange,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // 2. Distance cards row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left card
                Surface(
                    color = ExitColors.Pine,
                    shape = RectangleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = DistanceFormatter.formatKm(uiState.pickupDistanceKm),
                            style = ExitTypography.SectionTitle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                            color = ExitColors.Acid
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PICKUP FROM YOU",
                            style = ExitTypography.FieldLabel,
                            color = ExitColors.PineTextMuted
                        )
                    }
                }
                
                // Right card
                Surface(
                    color = ExitColors.Pine,
                    shape = RectangleShape,
                    shadowElevation = 2.dp,
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = DistanceFormatter.formatKm(uiState.totalDistanceKm),
                            style = ExitTypography.SectionTitle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
                            color = ExitColors.White
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "TOTAL TRIP",
                            style = ExitTypography.FieldLabel,
                            color = ExitColors.PineTextMuted
                        )
                    }
                }
            }

            // 3. Destination Card
            Surface(
                color = ExitColors.Pine,
                shape = RectangleShape,
                shadowElevation = 2.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "DESTINATION",
                        style = ExitTypography.FieldLabel,
                        color = ExitColors.PineTextMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = uiState.dropoffName.ifEmpty { "Destination" },
                        style = ExitTypography.CardTitle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                        color = ExitColors.White
                    )
                }
            }

            // 4. Real map container
            val pickupPath = uiState.geometry?.to_pickup?.mapNotNull {
                if (it.size >= 2) LatLng(lat = it[1], lng = it[0]) else null
            }
            val destinationPath = uiState.geometry?.to_destination?.mapNotNull {
                if (it.size >= 2) LatLng(lat = it[1], lng = it[0]) else null
            }
            
            // Just for the sake of plotting, assuming driver is at the first point of to_pickup
            val driverLoc = pickupPath?.firstOrNull()
            val pickupLoc = pickupPath?.lastOrNull() ?: destinationPath?.firstOrNull()
            val destLoc = destinationPath?.lastOrNull()
            
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(ExitColors.Pine)
            ) {
                val density = LocalContext.current.resources.displayMetrics.density
                val legendHeightPx = (40 * density).toInt()
                
                ExitRouteMapView(
                    driverLocation = driverLoc,
                    pickupLocation = pickupLoc,
                    destinationLocation = destLoc,
                    toPickupPolyline = pickupPath,
                    toDestinationPolyline = destinationPath,
                    modifier = Modifier.fillMaxSize(),
                    bottomMarginPx = legendHeightPx
                )
                
                // Legend strip
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(Color(0xB3070B0B)) // Translucent dark
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "--- ", color = ExitColors.Acid, fontWeight = FontWeight.Bold)
                        Text(text = "TO PICKUP", style = ExitTypography.MonoSmall, color = ExitColors.White)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(text = "— ", color = ExitColors.Orange, fontWeight = FontWeight.Bold)
                        Text(text = "TO DESTINATION", style = ExitTypography.MonoSmall, color = ExitColors.White)
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // 5. Countdown progress bar
            val progress = if (uiState.totalSeconds > 0) {
                uiState.remainingSeconds.toFloat() / uiState.totalSeconds.toFloat()
            } else {
                0f
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                color = ExitColors.Orange,
                trackColor = ExitColors.Pine,
                strokeCap = StrokeCap.Butt,
                drawStopIndicator = {},
                gapSize = 0.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
            )

            Text(
                text = "${uiState.remainingSeconds}s to respond",
                style = ExitTypography.MonoSmall,
                color = Color(0xFFA6B9AD),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp, bottom = 22.dp)
            )

            // 6. Action buttons DIRECTLY below the progress bar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                ExitButton(
                    text = "DECLINE",
                    onClick = onDecline,
                    variant = ButtonVariant.Danger,
                    enabled = !uiState.isSubmitting && uiState.remainingSeconds > 0,
                    modifier = Modifier.weight(1f).height(56.dp)
                )
                ExitButton(
                    text = "ACCEPT",
                    onClick = onAccept,
                    variant = ButtonVariant.Acid,
                    enabled = !uiState.isSubmitting && uiState.remainingSeconds > 0,
                    isLoading = uiState.isSubmitting,
                    modifier = Modifier.weight(1f).height(56.dp)
                )
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        }
    }
}
