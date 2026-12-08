/** P10 · Ride estimate — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitSnackbarHost
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.maps.ExitRouteMapView
import com.exitcreations.exit.core.model.FareFormatter
import kotlinx.coroutines.flow.collectLatest

@Composable
fun EstimateRoute(
    onBackClick: () -> Unit,
    onNavigateToTracking: (Long) -> Unit,
    viewModel: RideRequestViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is RideRequestEffect.NavigateToTracking -> onNavigateToTracking(effect.rideId)
                is RideRequestEffect.ShowSnackbar -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (state.isNoDriversAvailableP14) {
            FullMessage(
                title = "No driver\navailable.",
                message = "Every nearby driver was busy or declined. Try again in a moment.",
                actionText = "TRY AGAIN",
                onAction = { viewModel.fetchEstimate() }
            )
        } else {
            EstimateScreen(
                state = state,
                onBackClick = onBackClick,
                onBookRideClick = viewModel::bookRide,
                onRetryEstimateClick = viewModel::fetchEstimate
            )
        }

        ExitSnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier.align(Alignment.BottomCenter)
        )
    }
}

@Composable
fun EstimateScreen(
    state: RideRequestUiState,
    onBackClick: () -> Unit,
    onBookRideClick: () -> Unit,
    onRetryEstimateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .statusBarsPadding()
            .navigationBarsPadding()
    ) {
        SystemBars(StatusBarTone.Dark)

        if (state.isEstimating) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (state.estimateError != null) {
            FullMessage(
                title = "Unable to estimate",
                message = state.estimateError ?: "Network error",
                actionText = "RETRY",
                onAction = onRetryEstimateClick
            )
        } else {
            val estimate = state.estimate
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                BackButton(onClick = onBackClick)
                Spacer(modifier = Modifier.height(12.dp))

                Kicker(
                    text = "LOCAL MOBILITY / FARE ESTIMATE",
                    variant = KickerVariant.Role
                )
                Spacer(modifier = Modifier.height(8.dp))

                val headlineText = remember {
                    buildAnnotatedString {
                        withStyle(SpanStyle(color = ExitColors.White)) {
                            append("Ready\nto ")
                        }
                        withStyle(SpanStyle(color = ExitColors.Acid)) {
                            append("go.")
                        }
                    }
                }
                Text(
                    text = headlineText,
                    style = ExitTypography.ScreenHeadline
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (estimate != null) {
                    val density = LocalDensity.current.density
                    val bottomMarginPx = (40 * density).toInt()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(ExitColors.Pine, RectangleShape)
                    ) {
                        ExitRouteMapView(
                            driverLocation = estimate.stand.latLng,
                            pickupLocation = state.pickupLocation,
                            destinationLocation = state.destinationLocation,
                            toPickupPolyline = estimate.toPickupGeometry,
                            toDestinationPolyline = estimate.toDestinationGeometry,
                            modifier = Modifier.fillMaxSize(),
                            bottomMarginPx = bottomMarginPx
                        )

                        Row(
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .fillMaxWidth()
                                .height(40.dp)
                                .background(ExitColors.Night.copy(alpha = 0.85f))
                                .padding(horizontal = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            val pickupLegend = remember {
                                buildAnnotatedString {
                                    withStyle(SpanStyle(color = ExitColors.Acid, fontWeight = FontWeight.Bold)) {
                                        append("--- ")
                                    }
                                    withStyle(SpanStyle(color = ExitColors.White)) {
                                        append("TO PICKUP")
                                    }
                                }
                            }
                            val destLegend = remember {
                                buildAnnotatedString {
                                    withStyle(SpanStyle(color = ExitColors.Orange, fontWeight = FontWeight.Bold)) {
                                        append("— ")
                                    }
                                    withStyle(SpanStyle(color = ExitColors.White)) {
                                        append("TO DESTINATION")
                                    }
                                }
                            }
                            Text(text = pickupLegend, style = ExitTypography.MonoSmall)
                            Text(text = destLegend, style = ExitTypography.MonoSmall)
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    EstimateTimeline(
                        pickupName = state.pickupName,
                        destinationName = state.destinationName
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = ExitColors.Pine,
                            shape = RectangleShape
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = FareFormatter.format(estimate.fare),
                                    style = ExitTypography.FareDisplay.copy(fontSize = 32.sp, lineHeight = 32.sp),
                                    color = ExitColors.Acid
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "ESTIMATED FARE",
                                    style = ExitTypography.FieldLabel,
                                    color = ExitColors.PineTextMuted
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            color = ExitColors.Pine,
                            shape = RectangleShape
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "%.1f km".format(estimate.totalDistanceKm),
                                    style = ExitTypography.FareDisplay.copy(fontSize = 32.sp, lineHeight = 32.sp),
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
                    Spacer(modifier = Modifier.height(14.dp))

                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = ExitColors.Pine,
                        shape = RectangleShape
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = estimate.stand.name,
                                style = ExitTypography.BodyBold,
                                color = ExitColors.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "%.1f KM PICKUP · PAY DRIVER IN CASH".format(estimate.pickupDistanceKm),
                                style = ExitTypography.MonoSmall,
                                color = ExitColors.PineTextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    val min = state.estimateExpirySeconds / 60
                    val sec = state.estimateExpirySeconds % 60
                    val timerStr = "%02d:%02d".format(min, sec)

                    ExitButton(
                        text = "BOOK RIDE",
                        onClick = onBookRideClick,
                        isLoading = state.isBooking,
                        variant = ButtonVariant.Acid,
                        trailingIcon = ExitIcons.ArrowUpRight
                    )

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Estimate valid for $timerStr",
                        style = ExitTypography.Mono,
                        color = ExitColors.PineTextMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}

@Composable
private fun EstimateTimeline(
    pickupName: String,
    destinationName: String,
    modifier: Modifier = Modifier
) {
    val actualDestName = destinationName.ifBlank { "Destination" }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(start = 4.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.padding(top = 4.dp, bottom = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .border(2.dp, ExitColors.Acid, CircleShape)
            )
            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(36.dp)
                    .background(ExitColors.PineBorder)
            )
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .border(2.dp, ExitColors.Orange, CircleShape)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = "YOUR PICKUP",
                style = ExitTypography.FieldLabel,
                color = ExitColors.PineTextMuted
            )
            Text(
                text = pickupName,
                style = ExitTypography.BodyBold,
                color = ExitColors.White
            )

            Spacer(modifier = Modifier.height(8.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(ExitColors.PineBorder)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "YOUR DESTINATION",
                style = ExitTypography.FieldLabel,
                color = ExitColors.PineTextMuted
            )
            Text(
                text = actualDestName,
                style = ExitTypography.BodyBold,
                color = ExitColors.White
            )
        }
    }
}
