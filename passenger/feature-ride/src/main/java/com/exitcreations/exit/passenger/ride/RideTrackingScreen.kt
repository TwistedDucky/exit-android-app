/** P11–P15 · Ride tracking flow — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.CodeTicket
import com.exitcreations.exit.core.designsystem.DMMono
import com.exitcreations.exit.core.designsystem.DialogVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitDialog
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitSnackbarHost
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FareStrip
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.PersonCard
import com.exitcreations.exit.core.designsystem.RateDriverSheet
import com.exitcreations.exit.core.designsystem.SpaceGrotesk
import com.exitcreations.exit.core.designsystem.StandBox
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.designsystem.TripLine
import com.exitcreations.exit.core.designsystem.WaitPanel
import com.exitcreations.exit.core.model.FareFormatter
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import java.time.Duration
import java.time.Instant
import kotlin.math.roundToInt

@Composable
fun RideTrackingRoute(
    rideId: Long,
    onNavigateToHome: () -> Unit,
    onNavigateToEstimate: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RideTrackingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(rideId) {
        viewModel.init(rideId)
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is RideTrackingEffect.NavigateToHome -> onNavigateToHome()
                is RideTrackingEffect.NavigateToEstimate -> onNavigateToEstimate()
                is RideTrackingEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val ride = state.rideView
        if (state.isLoading) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (ride == null) {
            val status = state.error
            if (status != null) {
                FullMessage(
                    title = "Ride status",
                    message = status,
                    actionText = "HOME",
                    onAction = onNavigateToHome
                )
            } else {
                CircularProgressIndicator(
                    color = ExitColors.Acid,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
        } else {
            when (ride.status) {
                RideStatus.PENDING -> { // P11 REQUESTED
                    WaitingForDriverContent(
                        ride = ride,
                        onCancelClick = viewModel::showCancelDialog
                    )
                }
                RideStatus.ACCEPTED -> { // P12 ACCEPTED
                    DriverAssignedContent(
                        ride = ride,
                        onCallDriverClick = {
                            if (ride.driverPhone.isNotBlank()) {
                                val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${ride.driverPhone}"))
                                context.startActivity(intent)
                            }
                        },
                        onCancelClick = viewModel::showCancelDialog
                    )
                }
                RideStatus.COMPLETED -> { // P13 COMPLETED
                    RideCompletedContent(
                        ride = ride,
                        onDoneClick = viewModel::onDoneClick,
                        onRateDriverClick = viewModel::openRateDriverSheet
                    )
                }
                RideStatus.TIMED_OUT -> { // P14 TIMED_OUT
                    NoDriverContent(
                        onTryAgainClick = viewModel::onTryAgainOrFindAnotherDriver,
                        onHomeClick = onNavigateToHome
                    )
                }
                RideStatus.CANCELLED -> { // P15 CANCELLED
                    if (ride.cancelledBy == "DRIVER") {
                        DriverCancelledContent(
                            onFindAnotherDriverClick = viewModel::onTryAgainOrFindAnotherDriver,
                            onHomeClick = onNavigateToHome
                        )
                    } else {
                        FullMessage(
                            title = "Ride cancelled",
                            message = "This ride was cancelled.",
                            actionText = "HOME",
                            onAction = onNavigateToHome
                        )
                    }
                }
            }
        }

        // S13 Danger Cancel Dialog
        if (state.showCancelDialog) {
            ExitDialog(
                title = "Cancel ride?",
                message = "Are you sure you want to cancel this request?",
                onConfirm = viewModel::confirmCancelRide,
                onDismiss = viewModel::dismissCancelDialog,
                confirmText = "CANCEL RIDE",
                dismissText = "KEEP RIDE",
                variant = DialogVariant.Danger
            )
        }

        // Rate Driver Sheet
        if (state.showRateDriverSheet) {
            RateDriverSheet(
                driverName = ride?.driverName.orEmpty(),
                vehicleInfo = ride?.vehicleNumber.orEmpty(),
                isLoading = state.isSubmittingRating,
                onRatingSubmit = viewModel::submitDriverRating,
                onDismiss = viewModel::dismissRateDriverSheet
            )
        }

        ExitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

/** P11 · Waiting for driver — see PLAN §8.3 */
@Composable
fun WaitingForDriverContent(
    ride: RideView.PassengerRide,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Dark)
    var elapsedSeconds by remember { mutableLongStateOf(0L) }

    LaunchedEffect(ride.createdAt) {
        while (true) {
            val duration = Duration.between(ride.createdAt, Instant.now())
            elapsedSeconds = duration.seconds.coerceAtLeast(0)
            delay(1000L)
        }
    }

    val min = elapsedSeconds / 60
    val sec = elapsedSeconds % 60
    val timerStr = "%02d:%02d".format(min, sec)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Kicker(
            text = "LOCAL MOBILITY / FINDING A DRIVER",
            variant = KickerVariant.Role
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Looking for\nyour auto.",
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White
        )
        Spacer(modifier = Modifier.height(20.dp))

        TripLine(
            pickupName = ride.pickupName,
            dropoffName = ride.dropoffName
        )
        Spacer(modifier = Modifier.height(20.dp))

        WaitPanel(
            statusText = "Finding you a driver... ($timerStr)"
        )

        Spacer(modifier = Modifier.height(24.dp))

        ExitButton(
            text = "CANCEL REQUEST",
            onClick = onCancelClick,
            variant = ButtonVariant.Danger
        )
    }
}

/** P12 · Driver assigned — see PLAN §8.3 */
@Composable
fun DriverAssignedContent(
    ride: RideView.PassengerRide,
    onCallDriverClick: () -> Unit,
    onCancelClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Dark)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp)
    ) {
        Kicker(
            text = "LOCAL MOBILITY / ON THE WAY",
            variant = KickerVariant.Role
        )
        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Your driver\nis coming.",
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White
        )
        Spacer(modifier = Modifier.height(20.dp))

        PersonCard(
            name = ride.driverName,
            roleTitle = "${ride.vehicleNumber} · ${ride.seatCapacity} SEATS",
            rating = ride.driverRating,
            dark = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        StandBox(
            standName = "${ride.dropoffName} · ${FareFormatter.format(ride.fare)} Cash",
            distanceMeters = (ride.pickupDistanceKm * 1000).roundToInt()
        )
        Spacer(modifier = Modifier.height(16.dp))

        val otp = ride.otp ?: "----"
        CodeTicket(otp = otp)

        Spacer(modifier = Modifier.height(20.dp))

        ExitOutlineButton(
            text = "CALL DRIVER",
            onClick = onCallDriverClick,
            borderColor = ExitColors.PineBorder,
            contentColor = ExitColors.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        ExitButton(
            text = "CANCEL RIDE",
            onClick = onCancelClick,
            variant = ButtonVariant.Danger
        )
    }
}

/** P13 · Code verified — see PLAN §8.3 */
@Composable
fun RideCompletedContent(
    ride: RideView.PassengerRide,
    onDoneClick: () -> Unit,
    onRateDriverClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.OverlayDark)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Chalk)
            .verticalScroll(rememberScrollState())
    ) {
        // Top Section: Sky background, bleeding behind status bar via statusBarsPadding()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Sky)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                Icon(
                    imageVector = ExitIcons.Check,
                    contentDescription = null,
                    tint = ExitColors.Night,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "CODE VERIFIED",
                    style = ExitTypography.FieldLabel.copy(fontWeight = FontWeight.Bold),
                    color = ExitColors.Night
                )
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = FareFormatter.format(ride.fare),
                style = TextStyle(
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 48.sp,
                    lineHeight = 48.sp,
                    fontFeatureSettings = "tnum"
                ),
                color = ExitColors.Night,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "PAY DRIVER IN CASH",
                style = ExitTypography.MonoSmall,
                color = ExitColors.Night,
                textAlign = TextAlign.Center
            )
        }

        // Lower Section: Chalk background filling the rest of the screen, 18.dp horizontal padding
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Chalk)
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Text(
                text = "${ride.pickupName.ifBlank { "Your pickup" }} → ${ride.dropoffName}",
                style = TextStyle(
                    fontFamily = SpaceGrotesk,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = ExitColors.Night
                ),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(16.dp))

            // Two equal-width sharp 0.dp White cards (1.dp hairline border, 12.dp gap, 16.dp vertical padding)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Left card: DISTANCE
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(ExitColors.White, RectangleShape)
                        .border(1.dp, ExitColors.Line, RectangleShape)
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "%.1f km".format(ride.totalDistanceKm),
                            style = TextStyle(
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = ExitColors.Night
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "DISTANCE",
                            style = ExitTypography.MonoSmall,
                            color = ExitColors.Muted
                        )
                    }
                }

                // Right card: PAYMENT
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(ExitColors.White, RectangleShape)
                        .border(1.dp, ExitColors.Line, RectangleShape)
                        .padding(vertical = 16.dp, horizontal = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Cash",
                            style = TextStyle(
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 20.sp,
                                color = ExitColors.Night
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "PAYMENT",
                            style = ExitTypography.MonoSmall,
                            color = ExitColors.Muted
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))

            // Full-width sharp 0.dp White driver card (1.dp hairline border, 16.dp padding)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExitColors.White, RectangleShape)
                    .border(1.dp, ExitColors.Line, RectangleShape)
                    .padding(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Left: 44.dp solid ExitColors.Night circle with ExitColors.Acid bold initial letter
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .background(ExitColors.Night, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = ride.driverName.firstOrNull()?.uppercase() ?: "?",
                            style = TextStyle(
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp,
                                color = ExitColors.Acid
                            )
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Middle: bold dark ride.driverName above muted uppercase monospace "${ride.vehicleNumber} · ${ride.seatCapacity} SEATS"
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = ride.driverName,
                            style = TextStyle(
                                fontFamily = SpaceGrotesk,
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = ExitColors.Night
                            )
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "${ride.vehicleNumber} · ${ride.seatCapacity} SEATS",
                            style = ExitTypography.MonoSmall,
                            color = ExitColors.Muted
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Right: star icon + formatted ride.driverRating
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = ExitIcons.StarFilled,
                            contentDescription = null,
                            tint = Color(0xFFFFB800),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "%.1f".format(ride.driverRating),
                            style = TextStyle(
                                fontFamily = DMMono,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = ExitColors.Night
                            )
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(20.dp))

            // Stacked full-width sharp 0.dp buttons (12.dp vertical gap, indication = null)
            P13PrimaryButton(
                text = "DONE",
                onClick = onDoneClick
            )

            Spacer(modifier = Modifier.height(12.dp))

            P13SecondaryButton(
                text = "RATE DRIVER",
                onClick = onRateDriverClick
            )
        }
    }
}

@Composable
private fun P13PrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(ExitColors.Night, RectangleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text.uppercase(),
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
}

@Composable
private fun P13SecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(52.dp)
            .background(ExitColors.White, RectangleShape)
            .border(1.dp, ExitColors.Night, RectangleShape)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Text(
                text = text.uppercase(),
                style = ExitTypography.ButtonLabel,
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = ExitIcons.ArrowUpRight,
                contentDescription = null,
                tint = ExitColors.Night,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

/** P14 · No driver — see PLAN §8.3 */
@Composable
fun NoDriverContent(
    onTryAgainClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FullMessage(
        title = "No driver\navailable.",
        message = "Every nearby driver was busy or declined. Try again in a moment.",
        icon = ExitIcons.Auto,
        actionText = "TRY AGAIN",
        onAction = onTryAgainClick,
        modifier = modifier
    )
}

/** P15 · Driver cancelled — see PLAN §8.3 */
@Composable
fun DriverCancelledContent(
    onFindAnotherDriverClick: () -> Unit,
    onHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FullMessage(
        title = "Driver\ncancelled.",
        message = "Your driver had to cancel this request. You can search for another driver.",
        actionText = "FIND ANOTHER DRIVER",
        onAction = onFindAnotherDriverClick,
        modifier = modifier
    )
}
