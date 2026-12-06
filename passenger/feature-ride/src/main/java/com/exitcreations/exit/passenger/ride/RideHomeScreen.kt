/** P8 · Request a ride — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FareStrip
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.StandBox
import com.exitcreations.exit.core.designsystem.TripLine
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RideHomeRoute(
    onChooseDestinationClick: () -> Unit,
    onYourRidesClick: () -> Unit,
    onNavigateToTracking: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RideRequestViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) {
        viewModel.checkActiveRideAndInitP8()
    }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is RideRequestEffect.NavigateToTracking -> onNavigateToTracking(effect.rideId)
                else -> {}
            }
        }
    }

    RideHomeScreen(
        state = state,
        onChooseDestinationClick = onChooseDestinationClick,
        onYourRidesClick = onYourRidesClick,
        modifier = modifier
    )
}

@Composable
fun RideHomeScreen(
    state: RideRequestUiState,
    onChooseDestinationClick: () -> Unit,
    onYourRidesClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        if (state.isLoadingP8) {
            CircularProgressIndicator(
                color = ExitColors.Acid,
                modifier = Modifier.align(Alignment.Center)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp, vertical = 24.dp)
            ) {
                Kicker(
                    text = "LOCAL MOBILITY / LIVE DISPATCH",
                    variant = KickerVariant.Role
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Move with\nthe locals.",
                    style = ExitTypography.ScreenHeadline,
                    color = ExitColors.White
                )

                Spacer(modifier = Modifier.height(24.dp))

                TripLine(
                    pickupName = state.pickupName,
                    dropoffName = if (state.destinationName.isNotEmpty()) state.destinationName else "Choose a place or address"
                )

                Spacer(modifier = Modifier.height(20.dp))

                ExitButton(
                    text = "CHOOSE DESTINATION ↗",
                    onClick = onChooseDestinationClick,
                    variant = ButtonVariant.Acid
                )

                Spacer(modifier = Modifier.height(16.dp))

                state.nearbyStand?.let { stand ->
                    StandBox(
                        standName = stand.name,
                        distanceMeters = stand.distanceMeters,
                        driverCount = stand.availableDrivers
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                state.fareConfig?.let { fare ->
                    FareStrip(
                        fare = fare.baseFare,
                        distanceKm = 0.0
                    )
                    Spacer(modifier = Modifier.height(20.dp))
                }

                Text(
                    text = "Your rides ↗",
                    style = ExitTypography.Mono.copy(textDecoration = TextDecoration.Underline),
                    color = ExitColors.PineTextMuted,
                    modifier = Modifier
                        .clickable { onYourRidesClick() }
                        .padding(vertical = 8.dp)
                )
            }
        }
    }
}
