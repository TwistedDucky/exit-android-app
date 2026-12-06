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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.CountdownBar
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.MetricPair
import com.exitcreations.exit.core.designsystem.RoutePreview
import com.exitcreations.exit.core.designsystem.StandBox
import com.exitcreations.exit.core.model.DistanceFormatter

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
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(18.dp)
                .verticalScroll(rememberScrollState())
        ) {
            // 1. Kicker
            Text(
                text = "NEW RIDE REQUEST",
                style = ExitTypography.FieldLabel,
                color = ExitColors.Acid,
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // 2. MetricPair
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricPair(
                    label = "Pickup from you",
                    value = DistanceFormatter.formatKm(uiState.pickupDistanceKm),
                    dark = true
                )
                MetricPair(
                    label = "Total trip",
                    value = DistanceFormatter.formatKm(uiState.totalDistanceKm),
                    dark = true
                )
            }

            // 3. Destination StandBox
            StandBox(
                standName = uiState.dropoffName.ifEmpty { "Destination" },
                modifier = Modifier.padding(bottom = 12.dp),
                dark = true
            )

            // 4. RoutePreview
            val pickupPath = uiState.geometry?.to_pickup?.mapNotNull {
                if (it.size >= 2) com.exitcreations.exit.core.model.LatLng(it[0], it[1]) else null
            } ?: emptyList()
            val destinationPath = uiState.geometry?.to_destination?.mapNotNull {
                if (it.size >= 2) com.exitcreations.exit.core.model.LatLng(it[0], it[1]) else null
            } ?: emptyList()

            RoutePreview(
                pickup = pickupPath.firstOrNull(),
                destination = destinationPath.lastOrNull(),
                pickupPath = pickupPath,
                destinationPath = destinationPath,
                modifier = Modifier
                    .height(240.dp)
                    .padding(bottom = 12.dp)
            )

            // 5. CountdownBar & Subtext
            CountdownBar(
                remainingSeconds = uiState.remainingSeconds,
                totalSeconds = uiState.totalSeconds,
                modifier = Modifier.padding(bottom = 4.dp)
            )

            Text(
                text = "${uiState.remainingSeconds}s to respond",
                style = ExitTypography.MonoSmall,
                color = Color(0xFFA6B9AD),
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 14.dp)
            )

            Spacer(modifier = Modifier.weight(1f))

            // 6. ButtonRow
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExitButton(
                    text = "DECLINE",
                    onClick = onDecline,
                    variant = ButtonVariant.Danger,
                    enabled = !uiState.isSubmitting && uiState.remainingSeconds > 0,
                    modifier = Modifier.weight(1f)
                )
                ExitButton(
                    text = "ACCEPT",
                    onClick = onAccept,
                    variant = ButtonVariant.Acid,
                    enabled = !uiState.isSubmitting && uiState.remainingSeconds > 0,
                    isLoading = uiState.isSubmitting,
                    modifier = Modifier.weight(1.35f)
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
