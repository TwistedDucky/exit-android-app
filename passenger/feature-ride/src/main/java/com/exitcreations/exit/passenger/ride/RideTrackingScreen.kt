/** P11–P15 · Ride tracking flow — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

import android.content.Intent
import android.net.Uri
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
import com.exitcreations.exit.core.designsystem.FareStrip
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.PersonCard
import com.exitcreations.exit.core.designsystem.RateDriverSheet
import com.exitcreations.exit.core.designsystem.StandBox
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
                        onDoneClick = onNavigateToHome,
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
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Sky)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CompleteHead(
            title = "RIDE COMPLETE",
            subtitle = "PAY DRIVER IN CASH"
        )

        Spacer(modifier = Modifier.height(16.dp))

        FareStrip(
            fare = ride.fare,
            distanceKm = ride.totalDistanceKm,
            dark = false
        )

        Spacer(modifier = Modifier.height(20.dp))

        PersonCard(
            name = ride.driverName,
            roleTitle = "${ride.vehicleNumber} · ${ride.seatCapacity} SEATS",
            rating = ride.driverRating,
            dark = false
        )

        Spacer(modifier = Modifier.height(24.dp))

        ExitButton(
            text = "DONE ↗",
            onClick = onDoneClick,
            variant = ButtonVariant.Dark
        )

        Spacer(modifier = Modifier.height(12.dp))

        ExitOutlineButton(
            text = "RATE DRIVER ↗",
            onClick = onRateDriverClick,
            borderColor = ExitColors.Night,
            contentColor = ExitColors.Night
        )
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
