package com.exitcreations.exit.driver.ride

import android.content.ActivityNotFoundException
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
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
import com.exitcreations.exit.core.designsystem.ExitBottomBar
import com.exitcreations.exit.core.designsystem.SpaceGrotesk
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.StatsRow
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.model.DistanceFormatter
import com.exitcreations.exit.core.model.Role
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
                is DriverRideUiEvent.StopService -> {
                    val stopIntent = Intent().apply {
                        setClassName(context, "com.exitcreations.exit.driver.home.DriverOnlineService")
                        action = "com.exitcreations.exit.driver.STOP_ONLINE"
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
    SystemBars(
        tone = when (uiState.rideStatus) {
            RideStatus.ACCEPTED -> StatusBarTone.Dark
            RideStatus.COMPLETED -> StatusBarTone.Sky
            else -> StatusBarTone.Chalk
        }
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                if (uiState.rideStatus == RideStatus.ACCEPTED) ExitColors.Night else ExitColors.Chalk
            )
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
    val context = LocalContext.current
    val passengerName = uiState.passengerFirstName.ifEmpty { "Passenger" }
    val headlineText = remember(passengerName) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = ExitColors.White)) {
                append("Head to\n")
            }
            withStyle(SpanStyle(color = ExitColors.Orange)) {
                append("$passengerName.")
            }
        }
    }
    val subtitle = remember(uiState.pickupDistanceKm, uiState.dropoffName) {
        "${uiState.pickupDistanceKm} KM AWAY · TO ${uiState.dropoffName.uppercase()}"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(top = 16.dp, start = 18.dp, end = 18.dp, bottom = 18.dp)
    ) {
        Text(
            text = "PICKING UP",
            style = ExitTypography.FieldLabel,
            color = ExitColors.Orange
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = headlineText,
            style = ExitTypography.ScreenHeadline
        )
        Spacer(modifier = Modifier.height(16.dp))

        // Passenger Info Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Pine, RectangleShape)
                .padding(16.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .clip(CircleShape)
                        .background(ExitColors.Orange),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = passengerName.firstOrNull()?.uppercase() ?: "P",
                        style = ExitTypography.CardTitle.copy(
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = ExitColors.Night
                        )
                    )
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = passengerName,
                        style = ExitTypography.CardTitle.copy(
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Bold,
                            color = ExitColors.White
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = subtitle,
                        style = ExitTypography.MonoSmall.copy(
                            color = ExitColors.PineTextMuted,
                            lineHeight = 15.sp
                        ),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(ExitColors.Night)
                        .border(1.dp, Color(0xFF2B463C), CircleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            if (uiState.passengerPhone.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${uiState.passengerPhone}"))
                                context.startActivity(intent)
                            }
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = ExitIcons.Phone,
                        contentDescription = "Call Passenger",
                        tint = ExitColors.Acid,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // "NAVIGATE TO PICKUP" Button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp)
                .background(ExitColors.Pine, RectangleShape)
                .border(1.dp, Color(0xFF2B463C), RectangleShape)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onNavigateToPickup
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = ExitIcons.Navigation,
                    contentDescription = null,
                    tint = ExitColors.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "NAVIGATE TO PICKUP",
                    style = ExitTypography.ButtonLabel,
                    color = ExitColors.White
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = ExitIcons.ArrowUpRight,
                    contentDescription = null,
                    tint = ExitColors.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Fare to Collect strip
        Text(
            text = "FARE TO COLLECT · ₹${uiState.fare} CASH",
            style = ExitTypography.MonoBold.copy(fontSize = 13.sp),
            color = ExitColors.Acid,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Dashed-border OTP Prompt Box
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    val strokeWidth = 1.dp.toPx()
                    val dashEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f), 0f)
                    drawRect(
                        color = Color(0xFF47645A),
                        style = Stroke(width = strokeWidth, pathEffect = dashEffect)
                    )
                }
                .padding(16.dp)
        ) {
            Column(
                horizontalAlignment = Alignment.Start
            ) {
                Text(
                    text = "ENTER CODE FROM PASSENGER",
                    style = ExitTypography.CardTitle.copy(
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color = ExitColors.White
                    )
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "ASK THEM TO READ IT ALOUD",
                    style = ExitTypography.MonoSmall,
                    color = ExitColors.PineTextMuted
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 4-Digit OTP Boxes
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

        // VERIFY CODE & CANCEL RIDE buttons
        ExitButton(
            text = "VERIFY CODE",
            onClick = onVerifyOtp,
            variant = ButtonVariant.Acid,
            enabled = uiState.otpValue.length == 4 && !uiState.isSubmitting && !uiState.isOtpLocked,
            isLoading = uiState.isSubmitting
        )

        Spacer(modifier = Modifier.height(12.dp))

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
    val destName = uiState.dropoffName.ifBlank { "DESTINATION" }.uppercase()
    val formattedDistance = DistanceFormatter.formatKm(uiState.totalDistanceKm)

    Column(
        modifier = Modifier.fillMaxSize()
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            CompleteHead(
                title = "CODE VERIFIED",
                subtitle = "COLLECT IN CASH · $destName",
                kicker = "✓ CODE VERIFIED",
                fare = uiState.fare
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(ExitColors.White, RectangleShape)
                            .border(1.dp, Color(0xFFE0E6E3), RectangleShape)
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = formattedDistance,
                            style = ExitTypography.CardTitle.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = SpaceGrotesk
                            ),
                            color = ExitColors.Night
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "TRIP DISTANCE",
                            style = ExitTypography.MonoSmall.copy(fontSize = 11.sp),
                            color = ExitColors.Muted
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .background(ExitColors.White, RectangleShape)
                            .border(1.dp, Color(0xFFE0E6E3), RectangleShape)
                            .padding(vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Cash",
                            style = ExitTypography.CardTitle.copy(
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = SpaceGrotesk
                            ),
                            color = ExitColors.Night
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PAYMENT",
                            style = ExitTypography.MonoSmall.copy(fontSize = 11.sp),
                            color = ExitColors.Muted
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(ExitColors.Night, RectangleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onNavigateToDestination
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = ExitIcons.Navigation,
                            contentDescription = null,
                            tint = ExitColors.White,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "NAVIGATE TO DESTINATION",
                            style = ExitTypography.ButtonLabel.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            ),
                            color = ExitColors.White
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Icon(
                            imageVector = ExitIcons.ArrowUpRight,
                            contentDescription = null,
                            tint = ExitColors.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .background(ExitColors.White, RectangleShape)
                        .border(1.dp, Color(0xFFBFC9C5), RectangleShape)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                            onClick = onGoHome
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "GO HOME",
                        style = ExitTypography.ButtonLabel.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        ),
                        color = ExitColors.Night
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }

        ExitBottomBar(
            currentRoute = "home",
            onTabSelected = { _ -> onGoHome() },
            role = Role.DRIVER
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
            .statusBarsPadding()
            .navigationBarsPadding()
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
            color = ExitColors.Night,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = uiState.cancelledCopyText,
            style = ExitTypography.Body,
            color = ExitColors.Muted,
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
