package com.exitcreations.exit.driver.account

import androidx.compose.foundation.background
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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.ReviewCard
import com.exitcreations.exit.core.designsystem.Skeleton
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.model.ExitDateTimeFormatter

@Composable
fun DriverRatingsRoute(
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverRatingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    DriverRatingsScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onLoadNextPage = viewModel::loadNextPage,
        modifier = modifier
    )
}

@Composable
fun DriverRatingsScreen(
    uiState: DriverRatingsUiState,
    onBackClick: () -> Unit,
    onLoadNextPage: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val hasMore = uiState.page < uiState.totalPages
    val isLoadingMore = uiState.isLoadingMore

    LaunchedEffect(listState, uiState.ratings.size, hasMore, isLoadingMore) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val total = layoutInfo.totalItemsCount
                if (total > 0 && lastVisible >= total - 3 && hasMore && !isLoadingMore) {
                    onLoadNextPage()
                }
            }
    }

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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.White)
                .padding(innerPadding)
        ) {
            if (uiState.isLoadingInitial && uiState.ratings.isEmpty()) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Skeleton(modifier = Modifier.fillMaxWidth().height(100.dp))
                    Spacer(modifier = Modifier.height(16.dp))
                    repeat(3) {
                        Skeleton(modifier = Modifier.fillMaxWidth().height(80.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else if (uiState.ratings.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Kicker(text = "RATINGS & REVIEWS", variant = KickerVariant.Default)
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "No ratings yet.",
                        style = ExitTypography.SectionTitle,
                        color = ExitColors.Night
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Passenger reviews for your completed rides will appear here.",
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
                            val details = uiState.driverDetails
                            val avgRatingStr = if (details != null) String.format("%.1f", details.average_rating) else "—"
                            val totalCount = details?.total_ratings ?: uiState.totalRatings

                            Kicker(text = "RATINGS & REVIEWS", variant = KickerVariant.Orange)
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = "Passenger\nfeedback.",
                                    style = ExitTypography.ListHeadline,
                                    color = ExitColors.Night
                                )
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "★ $avgRatingStr",
                                        style = ExitTypography.CardTitle.copy(fontSize = 24.sp),
                                        color = ExitColors.Orange
                                    )
                                    Text(
                                        text = "$totalCount RATINGS",
                                        style = ExitTypography.MonoSmall,
                                        color = ExitColors.Muted
                                    )
                                }
                            }
                        }
                    }

                    items(
                        items = uiState.ratings,
                        key = { it.id }
                    ) { rating ->
                        Column(modifier = Modifier.padding(horizontal = 18.dp)) {
                            ReviewCard(
                                reviewer = rating.reviewer ?: "Passenger",
                                dateText = ExitDateTimeFormatter.formatIso(rating.created_at),
                                rating = rating.rating,
                                reviewText = rating.review
                            )
                            HorizontalDivider(thickness = 1.dp, color = ExitColors.Line)
                        }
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
