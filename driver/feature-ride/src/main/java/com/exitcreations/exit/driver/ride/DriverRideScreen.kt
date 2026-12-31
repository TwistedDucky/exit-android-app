package com.exitcreations.exit.driver.ride

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.CompleteHead
import com.exitcreations.exit.core.designsystem.DialogVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitDialog
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.OtpInput
import com.exitcreations.exit.core.designsystem.PersonCard
import com.exitcreations.exit.core.designsystem.StatsRow
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.ride.RideStatus

@Composable
fun DriverRideRoute(
    onNavigateToHome: () -> Unit,
    onShowSnackbar: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverRideViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val hapticFeedback = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        viewModel.uiEvent.collect { event ->
            when (event) {
                is DriverRideUiEvent.ShowSnackbar -> onShowSnackbar(event.message)
                is DriverRideUiEvent.NavigateToHome -> onNavigateToHome()
                is DriverRideUiEvent.PerformHapticFeedback -> {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                is DriverRideUiEvent.StopServiceLocally -> {
                    val stopIntent = Intent().apply {
                        setClassName(context, "com.exitcreations.exit.driver.home.DriverOnlineService")
                        action = "com.exitcreations.exit.driver.STOP_ONLINE_LOCALLY"
                    }
                    context.startService(stopIntent)
                }
            }
        }
    }

    DriverRideScreen(
        uiState = uiState,
        onOtpChange = { viewModel.onOtpChange(it) },
        onVerifyOtp = { viewModel.verifyOtp() },
        onShowCancelDialog = { viewModel.showCancelDialog(it) },
        onConfirmCancel = { viewModel.cancelRide() },
        onGoHome = { viewModel.goHome() },
        onNavigateToPickup = {
            val pickup = uiState.pickupLatLng
            if (pickup != null) {
                val uri = Uri.parse("google.navigation:q=${pickup.lat},${pickup.lng}&mode=d")
                val intent = Intent(Intent.ACTION_VIEW, uri)
                try {
                    context.startActivity(intent)
                } catch (e: ActivityNotFoundException) {
                    val fallbackUri = Uri.parse("geo:${pickup.lat},${pickup.lng}?q=${pickup.lat},${pickup.lng}")
                    context.startActivity(Intent(Intent.ACTION_VIEW, fallbackUri))
                }
            }
        },
        onNavigateToDestination = {
            val dropoff = uiState.dropoffLatLng
            if (dropoff != null) {
                val uri = Uri.parse("geo:${dropoff.lat},${dropoff.lng}?q=${dropoff.lat},${dropoff.lng}")
                context.startActivity(Intent(Intent.ACTION_VIEW, uri))
            }
        },
        modifier = modifier
    )
}

@Composable
fun DriverRideScreen(
    uiState: DriverRideUiState,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit,
    onShowCancelDialog: (Boolean) -> Unit,
    onConfirmCancel: () -> Unit,
    onGoHome: () -> Unit,
    onNavigateToPickup: () -> Unit,
    onNavigateToDestination: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isCompleted = uiState.rideStatus == RideStatus.COMPLETED
    SystemBars(if (isCompleted) StatusBarTone.OverlayDark else StatusBarTone.Dark)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(if (isCompleted) ExitColors.Sky else ExitColors.Night)
            .statusBarsPadding()
    ) {
        when (uiState.rideStatus) {
            RideStatus.ACCEPTED -> {
                DriverRidePickupContent(
                    uiState = uiState,
                    onOtpChange = onOtpChange,
                    onVerifyOtp = onVerifyOtp,
                    onShowCancelDialog = onShowCancelDialog,
                    onNavigateToPickup = onNavigateToPickup
                )
            }
            RideStatus.COMPLETED -> {
                DriverRideCompletedContent(
                    uiState = uiState,
                    onNavigateToDestination = onNavigateToDestination,
                    onGoHome = onGoHome
                )
            }
            RideStatus.CANCELLED -> {
                DriverRideCancelledContent(
                    uiState = uiState,
                    onGoHome = onGoHome
                )
            }
            else -> {
                DriverRidePickupContent(
                    uiState = uiState,
                    onOtpChange = onOtpChange,
                    onVerifyOtp = onVerifyOtp,
                    onShowCancelDialog = onShowCancelDialog,
                    onNavigateToPickup = onNavigateToPickup
                )
            }
        }

        if (uiState.isLoading) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        }

        if (uiState.showCancelDialog) {
            ExitDialog(
                title = "Cancel this ride?",
                message = "${uiState.passengerFirstName.ifEmpty { "Passenger" }} will be notified and this ride will end.",
                onConfirm = onConfirmCancel,
                onDismiss = { onShowCancelDialog(false) },
                confirmText = "CANCEL RIDE",
                dismissText = "KEEP RIDE",
                variant = DialogVariant.Danger
            )
        }
    }
}

@Composable
private fun DriverRidePickupContent(
    uiState: DriverRideUiState,
    onOtpChange: (String) -> Unit,
    onVerifyOtp: () -> Unit,
    onShowCancelDialog: (Boolean) -> Unit,
    onNavigateToPickup: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState())
    ) {
        Text(
            text = "PICKING UP",
            style = ExitTypography.FieldLabel,
            color = ExitColors.Acid
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Head to\n${uiState.passengerFirstName.ifEmpty { "Passenger" }}.",
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White
        )
        Spacer(modifier = Modifier.height(16.dp))

        PersonCard(
            name = uiState.passengerFirstName.ifEmpty { "Passenger" },
            roleTitle = "${uiState.pickupDistanceKm} KM AWAY · TO ${uiState.dropoffName.uppercase()}",
            phone = uiState.passengerPhone,
            dark = true
        )

        Spacer(modifier = Modifier.height(12.dp))

        ExitButton(
            text = "NAVIGATE TO PICKUP ↗",
            onClick = onNavigateToPickup,
            variant = ButtonVariant.Pine
        )

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "FARE TO COLLECT · ₹${uiState.fare} CASH",
            style = ExitTypography.MonoBold.copy(fontSize = 13.sp),
            color = ExitColors.Acid,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Pine)
                .padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "ENTER CODE FROM PASSENGER",
                style = ExitTypography.FieldLabel,
                color = ExitColors.PineTextMuted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "ASK THEM TO READ IT ALOUD",
                style = ExitTypography.MonoSmall,
                color = ExitColors.PineTextMuted
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            OtpInput(
                otpValue = uiState.otpValue,
                onOtpChange = onOtpChange,
                dark = true,
                isError = uiState.isOtpError
            )
        }

        if (uiState.attemptsLeftText.isNotEmpty()) {
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = uiState.attemptsLeftText,
                style = ExitTypography.MonoSmall,
                color = ExitColors.Orange,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        ExitButton(
            text = "VERIFY CODE",
            onClick = onVerifyOtp,
            variant = ButtonVariant.Acid,
            enabled = uiState.otpValue.length == 4 && !uiState.isSubmitting && !uiState.isOtpLocked,
            isLoading = uiState.isSubmitting
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExitButton(
            text = "CANCEL RIDE",
            onClick = { onShowCancelDialog(true) },
            variant = ButtonVariant.Danger,
            enabled = !uiState.isSubmitting
        )
    }
}

@Composable
private fun DriverRideCompletedContent(
    uiState: DriverRideUiState,
    onNavigateToDestination: () -> Unit,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        CompleteHead(
            title = "CODE VERIFIED",
            subtitle = "COLLECT IN CASH · ${uiState.dropoffName.uppercase()}",
            kicker = "✓ CODE VERIFIED",
            fare = uiState.fare
        )

        Spacer(modifier = Modifier.height(24.dp))

        StatsRow(
            stat1Value = "${uiState.totalDistanceKm} km",
            stat1Label = "Trip distance",
            stat2Value = "Cash",
            stat2Label = "Payment"
        )

        Spacer(modifier = Modifier.height(20.dp))

        ExitButton(
            text = "NAVIGATE TO DESTINATION ↗",
            onClick = onNavigateToDestination,
            variant = ButtonVariant.Dark
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExitOutlineButton(
            text = "GO HOME",
            onClick = onGoHome
        )
    }
}

@Composable
private fun DriverRideCancelledContent(
    uiState: DriverRideUiState,
    onGoHome: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = ExitIcons.AlertTriangle,
            contentDescription = null,
            tint = ExitColors.Orange,
            modifier = Modifier.size(48.dp)
        )
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Passenger\ncancelled.",
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = uiState.cancelledCopyText,
            style = ExitTypography.Body,
            color = ExitColors.PineTextMuted,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        ExitButton(
            text = "OK",
            onClick = onGoHome,
            variant = ButtonVariant.Dark
        )

        Spacer(modifier = Modifier.height(10.dp))

        ExitOutlineButton(
            text = "GO HOME",
            onClick = onGoHome
        )
    }
}
