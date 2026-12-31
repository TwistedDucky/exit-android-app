package com.exitcreations.exit.passenger.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTextArea
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FactRow
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.PersonCard
import com.exitcreations.exit.core.designsystem.Skeleton
import com.exitcreations.exit.core.designsystem.StarRow
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.model.FareFormatter
import com.exitcreations.exit.core.ride.RideStatus
import com.exitcreations.exit.core.ride.RideView

@Composable
fun RideDetailRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RideDetailViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    RideDetailScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onRatingInputChanged = viewModel::onRatingInputChanged,
        onReviewInputChanged = viewModel::onReviewInputChanged,
        onSubmitRating = viewModel::submitRating,
        modifier = modifier
    )
}

@Composable
fun RideDetailScreen(
    uiState: RideDetailUiState,
    onBackClick: () -> Unit,
    onRatingInputChanged: (Int) -> Unit,
    onReviewInputChanged: (String) -> Unit,
    onSubmitRating: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExitScreenScaffold(
        modifier = modifier,
        statusBarTone = StatusBarTone.Dark,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExitColors.Night)
                    .padding(start = 8.dp, top = 8.dp)
            ) {
                BackButton(
                    onClick = onBackClick,
                    dark = true
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.White)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            if (uiState.isLoading) {
                Skeleton(modifier = Modifier.fillMaxWidth().height(100.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Skeleton(modifier = Modifier.fillMaxWidth().height(60.dp))
            } else if (uiState.ride != null) {
                val ride = uiState.ride

                Kicker(text = "RIDE DETAILS", variant = KickerVariant.Orange)

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "To " + ride.dropoffName,
                    style = ExitTypography.ListHeadline,
                    color = ExitColors.Night
                )

                Spacer(modifier = Modifier.height(16.dp))

                val fareVal = when (ride) {
                    is RideView.PassengerRide -> FareFormatter.format(ride.fare)
                    is RideView.DriverAssignedRide -> FareFormatter.format(ride.fare)
                    is RideView.DriverOffer -> "—"
                }

                val distVal = when (ride) {
                    is RideView.DriverAssignedRide -> "${ride.totalDistanceKm} km"
                    is RideView.DriverOffer -> "${ride.totalDistanceKm} km"
                    else -> "—"
                }

                FactRow(
                    value1 = fareVal,
                    label1 = "Fare",
                    value2 = distVal,
                    label2 = "Distance",
                    value3 = ride.status.name.lowercase().replaceFirstChar { it.uppercase() },
                    label3 = "Status"
                )

                Spacer(modifier = Modifier.height(16.dp))

                if (ride is RideView.DriverAssignedRide) {
                    PersonCard(
                        name = ride.passengerFirstName,
                        roleTitle = "PASSENGER",
                        phone = ride.passengerPhone,
                        dark = false
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Rating section
                if (uiState.myRating != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ExitColors.Chalk)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = "YOU RATED ★ ${uiState.myRating}",
                            style = ExitTypography.MonoBold,
                            color = ExitColors.Orange
                        )
                    }
                } else if (uiState.canRate && ride.status == RideStatus.COMPLETED) {
                    Text(
                        text = "RATE YOUR DRIVER",
                        style = ExitTypography.FieldLabel,
                        color = ExitColors.Night
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    StarRow(
                        rating = uiState.ratingInput,
                        onRatingChanged = onRatingInputChanged
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    ExitTextArea(
                        value = uiState.reviewInput,
                        onValueChange = onReviewInputChanged,
                        label = "COMMENT (OPTIONAL)",
                        placeholder = "Share details about your trip..."
                    )

                    if (uiState.ratingError != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = uiState.ratingError,
                            style = ExitTypography.SansRegular,
                            color = ExitColors.Danger
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    ExitButton(
                        text = "SUBMIT RATING",
                        onClick = onSubmitRating,
                        variant = ButtonVariant.Role,
                        isLoading = uiState.isSubmittingRating,
                        fullWidth = true
                    )
                }
            } else if (uiState.error != null) {
                Text(
                    text = uiState.error,
                    style = ExitTypography.Body,
                    color = ExitColors.Danger
                )
            }
        }
    }
}
