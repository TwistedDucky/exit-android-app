/** P10 · Ride estimate — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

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
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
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
import com.exitcreations.exit.core.designsystem.TripLine
import com.exitcreations.exit.core.maps.ExitRouteMapView
import com.exitcreations.exit.core.model.DistanceFormatter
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
    SystemBars(tone = StatusBarTone.Dark)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        if (state.isEstimating) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        } else if (state.estimateError != null) {
            FullMessage(
                title = "Unable to estimate",
                message = state.estimateError,
                actionText = "RETRY",
                onAction = onRetryEstimateClick
            )
        } else {
            val estimate = state.estimate
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 16.dp)
            ) {
                // 1. Back button & Kicker
                BackButton(
                    onClick = onBackClick,
                    dark = true
                )
                Spacer(modifier = Modifier.height(8.dp))

                Kicker(
                    text = "LOCAL MOBILITY / FARE ESTIMATE",
                    variant = KickerVariant.Acid
                )
                Spacer(modifier = Modifier.height(8.dp))

                // 2. Headline with AnnotatedString: "Ready\nto " (White), "go." (Acid)
                val headlineText = buildAnnotatedString {
                    withStyle(style = SpanStyle(color = ExitColors.White)) {
                        append("Ready\nto ")
                    }
                    withStyle(style = SpanStyle(color = ExitColors.Acid)) {
                        append("go.")
                    }
                }
                Text(
                    text = headlineText,
                    style = ExitTypography.ScreenHeadline
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (estimate != null) {
                    // 3. ExitRouteMapView inside full-width 230.dp Box
                    val toPickupPath = estimate.toPickupGeometry
                    val toDestinationPath = estimate.toDestinationGeometry
                    val driverLoc = estimate.stand.latLng
                    val pickupLoc = state.pickupLocation
                    val destLoc = state.destinationLocation ?: toDestinationPath.lastOrNull()

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .background(ExitColors.Pine)
                    ) {
                        val density = LocalContext.current.resources.displayMetrics.density
                        val legendHeightPx = (40 * density).toInt()

                        ExitRouteMapView(
                            driverLocation = driverLoc,
                            pickupLocation = pickupLoc,
                            destinationLocation = destLoc,
                            toPickupPolyline = toPickupPath,
                            toDestinationPolyline = toDestinationPath,
                            modifier = Modifier.fillMaxSize(),
                            bottomMarginPx = legendHeightPx
                        )

                        // Translucent legend strip overlay
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .align(Alignment.BottomCenter)
                                .background(Color(0xB3070B0B))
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

                    // 4. Pickup & Destination timeline block
                    TripLine(
                        pickupName = state.pickupName.ifBlank { "Current location" },
                        dropoffName = state.destinationName.ifBlank { "Destination" }
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    // 5. Fare & Total Trip cards row (matching D10's Pine card style)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            color = ExitColors.Pine,
                            shape = RectangleShape,
                            shadowElevation = 2.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = FareFormatter.format(estimate.fare),
                                    style = ExitTypography.SectionTitle.copy(fontSize = 28.sp, fontWeight = FontWeight.Bold),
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
                            color = ExitColors.Pine,
                            shape = RectangleShape,
                            shadowElevation = 2.dp,
                            modifier = Modifier.weight(1f)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = DistanceFormatter.formatKm(estimate.totalDistanceKm),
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
                    Spacer(modifier = Modifier.height(16.dp))

                    // 6. Stand & Payment card
                    Surface(
                        color = ExitColors.Pine,
                        shape = RectangleShape,
                        shadowElevation = 2.dp,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = estimate.stand.name.ifBlank { "Assigned Stand" },
                                style = ExitTypography.CardTitle.copy(fontSize = 20.sp, fontWeight = FontWeight.Bold),
                                color = ExitColors.White
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            val caption = if (estimate.pickupDistanceKm > 0.0) {
                                "${DistanceFormatter.formatKm(estimate.pickupDistanceKm).uppercase()} PICKUP · PAY DRIVER IN CASH"
                            } else {
                                "PAY DRIVER IN CASH"
                            }
                            Text(
                                text = caption,
                                style = ExitTypography.MonoSmall,
                                color = ExitColors.PineTextMuted
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(20.dp))

                    // 7. BOOK RIDE CTA & countdown
                    val min = state.estimateExpirySeconds / 60
                    val sec = state.estimateExpirySeconds % 60
                    val timerStr = "%02d:%02d".format(min, sec)

                    ExitButton(
                        text = "BOOK RIDE",
                        onClick = onBookRideClick,
                        isLoading = state.isBooking,
                        variant = ButtonVariant.Acid,
                        trailingIcon = ExitIcons.ArrowUpRight,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                    )

                    Spacer(modifier = Modifier.height(14.dp))
                    Text(
                        text = "Estimate valid for $timerStr",
                        style = ExitTypography.MonoSmall,
                        color = ExitColors.PineTextMuted,
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    )
                }
            }
        }
    }
}
