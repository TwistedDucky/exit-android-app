package com.exitcreations.exit.driver.account

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.ListHeader
import com.exitcreations.exit.core.designsystem.RideHistoryCard
import com.exitcreations.exit.core.designsystem.Skeleton
import com.exitcreations.exit.core.model.ExitDateTimeFormatter
import com.exitcreations.exit.core.model.FareFormatter

@Composable
fun DriverRidesRoute(
    modifier: Modifier = Modifier,
    viewModel: DriverRidesViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DriverRidesScreen(
        uiState = uiState,
        onLoadNextPage = viewModel::loadNextPage,
        modifier = modifier
    )
}

@Composable
fun DriverRidesScreen(
    uiState: DriverRidesUiState,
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
                    ListHeader(title = "Your\nrides.", count = null)
                    Spacer(modifier = Modifier.height(16.dp))
                    repeat(4) {
                        Skeleton(modifier = Modifier.fillMaxWidth().height(72.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else if (uiState.rides.isEmpty()) {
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
                        text = "Your completed and cancelled driver rides will appear here.",
                        style = ExitTypography.Body,
                        color = ExitColors.Muted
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
                                text = "Your\nrides.",
                                style = ExitTypography.ListHeadline,
                                color = ExitColors.Night
                            )
                        }
                    }

                    items(
                        items = uiState.rides,
                        key = { it.ride_id }
                    ) { ride ->
                        val titleText = if (!ride.counterpart_first_name.isNull_or_blank()) {
                            "${ride.dropoff_name} · ${ride.counterpart_first_name}"
                        } else {
                            ride.dropoff_name
                        }

                        val dateFormatted = ExitDateTimeFormatter.formatIso(ride.created_at)
                        val fareFormatted = FareFormatter.format(ride.est_fare)

                        RideHistoryCard(
                            dateFormatted = dateFormatted,
                            title = titleText,
                            status = ride.status,
                            fare = fareFormatted,
                            onClick = {}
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

private fun String?.isNull_or_blank(): Boolean = this.isNullOrBlank()
