/** P11–P15 · Ride tracking flow — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.CodeTicket
import com.exitcreations.exit.core.designsystem.CompleteHead
import com.exitcreations.exit.core.designsystem.DialogVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitDialog
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitSnackbarHost
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.PersonCard
import com.exitcreations.exit.core.designsystem.RateDriverSheet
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
import java.util.Locale

@Composable
fun RideTrackingRoute(
    rideId: Long,
    onNavigateToHome: () -> Unit,
    onNavigateToEstimate: () -> Unit,
    onNavigateToExploreHome: () -> Unit,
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
                is RideTrackingEffect.NavigateToExploreHome -> onNavigateToExploreHome()
                is RideTrackingEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        val ride = state.rideView
        if (state.isLoading) {
            SystemBars(tone = StatusBarTone.Dark)
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (ride == null) {
            SystemBars(tone = StatusBarTone.Chalk)
            val status = state.error
            if (status != null) {
                FullMessage(
                    title = "Ride status",
                    message = status,
                    actionText = "HOME",
                    onAction = viewModel::onDoneCompletedRide,
                    secondaryActionText = "GO HOME",
                    onSecondaryAction = viewModel::onGoHome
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
                    SystemBars(tone = StatusBarTone.Dark)
                    WaitingForDriverContent(
                        ride = ride,
                        onCancelClick = viewModel::showCancelDialog
                    )
                }
                RideStatus.ACCEPTED -> { // P12 ACCEPTED
                    SystemBars(tone = StatusBarTone.Dark)
                    DriverAssignedContent(
                        ride = ride,
                        onCallDriverClick = {
                            val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:9876543210"))
                            context.startActivity(intent)
                        },
                        onCancelClick = viewModel::showCancelDialog
                    )
                }
                RideStatus.COMPLETED -> { // P13 COMPLETED
                    SystemBars(tone = StatusBarTone.Sky)
                    RideCompletedContent(
                        ride = ride,
                        onDoneClick = viewModel::onDoneCompletedRide,
                        onRateDriverClick = viewModel::openRateDriverSheet
                    )
                }
                RideStatus.TIMED_OUT -> { // P14 TIMED_OUT
                    SystemBars(tone = StatusBarTone.Chalk)
                    NoDriverContent(
                        onTryAgainClick = viewModel::onBookAnotherRide,
                        onGoHomeClick = viewModel::onGoHome
                    )
                }
                RideStatus.CANCELLED -> { // P15 CANCELLED
                    SystemBars(tone = StatusBarTone.Chalk)
                    PassengerCancelledContent(
                        ride = ride,
                        onBookAnotherRideClick = viewModel::onBookAnotherRide,
                        onGoHomeClick = viewModel::onGoHome
                    )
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
            val driverName = ride?.driverName ?: "Rajesh K."
            val vehicleInfo = if (ride?.vehicleNumber != null) {
                "${ride.vehicleNumber} · ${ride.capacity ?: 3} SEATS"
            } else {
                "KL-13 AB 4521 · 3 SEATS"
            }
            RateDriverSheet(
                driverName = driverName,
                vehicleInfo = vehicleInfo,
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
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

        val driverName = ride.driverName ?: "Rajesh K."
        val vehicleNumber = ride.vehicleNumber ?: "KL-13 AB 4521"
        val capacity = ride.capacity ?: 3
        val rating = ride.driverRating ?: 4.8

        PersonCard(
            name = driverName,
            roleTitle = "$vehicleNumber · $capacity SEATS",
            rating = rating,
            dark = true
        )
        Spacer(modifier = Modifier.height(12.dp))

        StandBox(
            standName = "${ride.dropoffName} · ${FareFormatter.format(ride.fare)} Cash",
            distanceMeters = 400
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Chalk)
    ) {
        CompleteHead(
            kicker = "✓ CODE VERIFIED",
            fare = ride.fare,
            subtitle = "PAY DRIVER IN CASH",
            title = "RIDE COMPLETE"
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Your pickup → ${ride.dropoffName}",
                style = ExitTypography.BodyBold.copy(fontSize = 13.sp),
                color = ExitColors.Night,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val distanceKm = if (ride.totalDistanceKm > 0.0) ride.totalDistanceKm else 6.4
                val formattedDistance = String.format(Locale.US, "%.1f", distanceKm)

                StatBox(
                    value = "$formattedDistance km",
                    label = "Distance",
                    modifier = Modifier.weight(1f)
                )
                StatBox(
                    value = "Cash",
                    label = "Payment",
                    modifier = Modifier.weight(1f)
                )
            }

            val driverName = ride.driverName ?: "Rajesh K."
            val vehicleNumber = ride.vehicleNumber ?: "KL-13 AB 4521"
            val capacity = ride.capacity ?: 3
            val rating = ride.driverRating ?: 4.8

            PersonCard(
                name = driverName,
                roleTitle = "$vehicleNumber · $capacity SEATS",
                rating = rating,
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExitButton(
                text = "DONE",
                onClick = onDoneClick,
                variant = ButtonVariant.Dark,
                trailingIcon = ExitIcons.ArrowUpRight
            )

            Spacer(modifier = Modifier.height(9.dp))

            ExitOutlineButton(
                text = "RATE DRIVER",
                onClick = onRateDriverClick,
                borderColor = ExitColors.Night,
                contentColor = ExitColors.Night,
                trailingIcon = ExitIcons.ArrowUpRight
            )
        }
    }
}

@Composable
private fun StatBox(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .background(ExitColors.White)
            .border(1.dp, ExitColors.Line)
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = value,
                style = ExitTypography.CardTitle.copy(fontSize = 19.sp),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 8.5.sp),
                color = ExitColors.Muted
            )
        }
    }
}

/** P14 · No driver — see PLAN §8.3 */
@Composable
fun NoDriverContent(
    onTryAgainClick: () -> Unit,
    onGoHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    FullMessage(
        title = "No driver\navailable.",
        message = "Every nearby driver was busy or declined. Try again in a moment.",
        icon = ExitIcons.Auto,
        iconBg = ExitColors.Soft,
        iconTint = ExitColors.Night,
        actionText = "BOOK ANOTHER RIDE",
        onAction = onTryAgainClick,
        secondaryActionText = "GO HOME",
        onSecondaryAction = onGoHomeClick,
        fullWidthButtons = true,
        modifier = modifier
    )
}

/** P15 · Driver cancelled — see PLAN §8.3 */
@Composable
fun PassengerCancelledContent(
    ride: RideView.PassengerRide?,
    onBookAnotherRideClick: () -> Unit,
    onGoHomeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDriverCancelled = ride?.cancelledBy == "DRIVER"
    val driverFirstName = ride?.driverName?.split(" ")?.firstOrNull() ?: "Your driver"
    val title = if (isDriverCancelled) "$driverFirstName had\nto cancel." else "Ride\ncancelled."
    val message = if (isDriverCancelled) "Nothing was charged. You can request another driver." else "This ride was cancelled."

    FullMessage(
        title = title,
        message = message,
        icon = ExitIcons.AlertTriangle,
        iconBg = ExitColors.Soft,
        iconTint = ExitColors.Orange,
        actionText = "BOOK ANOTHER RIDE",
        onAction = onBookAnotherRideClick,
        secondaryActionText = "GO HOME",
        onSecondaryAction = onGoHomeClick,
        fullWidthButtons = true,
        modifier = modifier
    )
}
