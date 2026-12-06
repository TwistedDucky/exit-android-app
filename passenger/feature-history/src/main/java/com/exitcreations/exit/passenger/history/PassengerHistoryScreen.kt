package com.exitcreations.exit.passenger.history

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitShapes
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.ListHeader
import com.exitcreations.exit.core.designsystem.RideHistoryCard
import com.exitcreations.exit.core.designsystem.Skeleton
import com.exitcreations.exit.core.designsystem.StatusPill
import com.exitcreations.exit.core.model.ExitDateTimeFormatter
import com.exitcreations.exit.core.model.FareFormatter
import com.exitcreations.exit.core.ride.RideView

@Composable
fun RidesHistoryRoute(
    onRideClick: (Long, Int?, Boolean) -> Unit,
    onRequestRideClick: () -> Unit,
    onActiveRideClick: (Long) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PassengerHistoryViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    PassengerHistoryScreen(
        uiState = uiState,
        onRideClick = onRideClick,
        onRequestRideClick = onRequestRideClick,
        onActiveRideClick = onActiveRideClick,
        onLoadNextPage = viewModel::loadNextPage,
        modifier = modifier
    )
}

@Composable
fun PassengerHistoryScreen(
    uiState: PassengerHistoryUiState,
    onRideClick: (Long, Int?, Boolean) -> Unit,
    onRequestRideClick: () -> Unit,
    onActiveRideClick: (Long) -> Unit,
    onLoadNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    val shouldLoadMore by remember {
        derivedStateOf {
            val layoutInfo = listState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            val lastVisibleItem = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItem >= totalItems - 2
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore && !uiState.isLoadingMore && uiState.page < uiState.totalPages) {
            onLoadNextPage()
        }
    }

    ExitScreenScaffold(
        modifier = modifier
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.White)
                .padding(innerPadding)
        ) {
            if (uiState.isLoadingInitial && uiState.rides.isEmpty()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    ListHeader(title = "Your\njourneys.", count = null)
                    Spacer(modifier = Modifier.height(16.dp))
                    repeat(4) {
                        Skeleton(modifier = Modifier.fillMaxWidth().height(72.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else if (uiState.rides.isEmpty() && uiState.activeRide == null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Kicker(text = "RIDE HISTORY", variant = KickerVariant.Default)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No rides yet.",
                        style = ExitTypography.SectionTitle,
                        color = ExitColors.Night
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your completed and cancelled rides will appear here.",
                        style = ExitTypography.Body,
                        color = ExitColors.Muted
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    ExitButton(
                        text = "REQUEST A RIDE",
                        onClick = onRequestRideClick,
                        variant = ButtonVariant.Acid,
                        fullWidth = false
                    )
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    item {
                        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                            Kicker(text = "RIDE HISTORY", variant = KickerVariant.Orange)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Your\njourneys.",
                                style = ExitTypography.ListHeadline,
                                color = ExitColors.Night
                            )
                        }
                    }

                    if (uiState.activeRide != null) {
                        item {
                            val activeRideId = uiState.activeRide.id.toLongOrNull() ?: 0L
                            ActiveRideCard(
                                activeRide = uiState.activeRide,
                                onClick = { onActiveRideClick(activeRideId) }
                            )
                        }
                    }

                    items(
                        items = uiState.rides,
                        key = { it.ride_id }
                    ) { ride ->
                        val dateFormatted = ExitDateTimeFormatter.formatIso(ride.created_at)
                        val fareFormatted = FareFormatter.format(ride.est_fare)

                        RideHistoryCard(
                            dateFormatted = dateFormatted,
                            title = ride.dropoff_name,
                            status = ride.status,
                            fare = fareFormatted,
                            canRate = ride.can_rate,
                            onRateClick = {
                                onRideClick(ride.ride_id, ride.my_rating, true)
                            },
                            onClick = {
                                onRideClick(ride.ride_id, ride.my_rating, ride.can_rate)
                            }
                        )
                    }

                    if (uiState.isLoadingMore) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(16.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Skeleton(modifier = Modifier.fillMaxWidth().height(48.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ActiveRideCard(
    activeRide: RideView,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 8.dp)
            .clip(ExitShapes.CardShape)
            .background(ExitColors.Night)
            .border(1.5.dp, ExitColors.Acid, ExitShapes.CardShape)
            .clickable(onClick = onClick)
            .padding(16.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Kicker(text = "ACTIVE RIDE", variant = KickerVariant.Acid)
                StatusPill(status = activeRide.status.name)
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "To " + activeRide.dropoffName,
                style = ExitTypography.CardTitle.copy(fontSize = 18.sp),
                color = ExitColors.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "TAP TO TRACK RIDE ↗",
                style = ExitTypography.MonoSmall.copy(fontSize = 10.sp),
                color = ExitColors.Acid
            )
        }
    }
}
