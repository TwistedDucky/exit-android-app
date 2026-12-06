/** P10 · Ride estimate — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

import androidx.compose.foundation.background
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
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitSnackbarHost
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FareStrip
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.MetricPair
import com.exitcreations.exit.core.designsystem.RoutePreview
import com.exitcreations.exit.core.designsystem.StandBox
import com.exitcreations.exit.core.designsystem.TripLine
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
    ) {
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

                Text(
                    text = "Ready\nto go.",
                    style = ExitTypography.ScreenHeadline,
                    color = ExitColors.White
                )
                Spacer(modifier = Modifier.height(16.dp))

                if (estimate != null) {
                    RoutePreview(
                        pickup = state.pickupLocation,
                        destination = state.destinationLocation,
                        standLocation = estimate.stand.latLng,
                        pickupPath = estimate.toPickupGeometry,
                        destinationPath = estimate.toDestinationGeometry,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(180.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    TripLine(
                        pickupName = state.pickupName,
                        dropoffName = state.destinationName
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MetricPair(
                            label = "Estimated fare",
                            value = FareFormatter.format(estimate.fare),
                            modifier = Modifier.weight(1f)
                        )
                        MetricPair(
                            label = "Total trip",
                            value = "%.1f km".format(estimate.totalDistanceKm),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Spacer(modifier = Modifier.height(16.dp))

                    StandBox(
                        standName = estimate.stand.name,
                        distanceMeters = estimate.stand.distanceMeters,
                        driverCount = estimate.stand.availableDrivers
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    val min = state.estimateExpirySeconds / 60
                    val sec = state.estimateExpirySeconds % 60
                    val timerStr = "%02d:%02d".format(min, sec)

                    ExitButton(
                        text = "BOOK RIDE ↗",
                        onClick = onBookRideClick,
                        isLoading = state.isBooking,
                        variant = ButtonVariant.Acid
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
