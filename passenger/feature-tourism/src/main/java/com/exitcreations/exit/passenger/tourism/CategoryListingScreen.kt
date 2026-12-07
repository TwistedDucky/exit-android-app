package com.exitcreations.exit.passenger.tourism

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.snapshotFlow
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FilterChipRow
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.PlaceRow
import com.exitcreations.exit.core.designsystem.ServiceHeader

val CHIP_OPTIONS = listOf("ALL", "FOOD", "STAYS", "HOTELS", "SPOTS", "ACTIVITY")

@Composable
fun ListingRoute(
    onBackClick: () -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: CategoryListingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    CategoryListingScreen(
        state = state,
        onBackClick = onBackClick,
        onSelectFilter = { viewModel.onSelectFilter(it) },
        onLoadNextPage = { viewModel.loadNextPage() },
        onPlaceClick = onPlaceClick,
        modifier = modifier
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun CategoryListingScreen(
    state: CategoryListingUiState,
    onBackClick: () -> Unit,
    onSelectFilter: (String) -> Unit,
    onLoadNextPage: () -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val items = state.paginatorState.items
    val hasMore = !state.paginatorState.endOfPaginationReached
    val isLoadingMore = state.paginatorState.isLoadingMore

    LaunchedEffect(listState, items.size, hasMore, isLoadingMore) {
        snapshotFlow { listState.layoutInfo }
            .collect { layoutInfo ->
                val lastVisible = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val total = layoutInfo.totalItemsCount
                if (total > 0 && lastVisible >= total - 3 && hasMore && !isLoadingMore) {
                    onLoadNextPage()
                }
            }
    }

    val selectedChipName = when (state.selectedFilter) {
        "STAY" -> "STAYS"
        else -> state.selectedFilter
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.White)
    ) {
        val items = state.paginatorState.items
        val isLoadingInitial = state.paginatorState.isLoadingInitial

        if (isLoadingInitial) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = ExitColors.Orange,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else if (items.isEmpty()) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ServiceHeader(
                        title = "Good places.\nGood people.",
                        kicker = "THE NEIGHBOURHOOD GUIDE",
                        subtitle = "Local kitchens, small stays, and spots worth the detour.",
                        onBackClick = onBackClick
                    )
                }
                stickyHeader(key = "filters") {
                    val isPinned by remember {
                        derivedStateOf {
                            val stickyItem = listState.layoutInfo.visibleItemsInfo.find { it.key == "filters" }
                            stickyItem != null && stickyItem.offset == 0
                        }
                    }
                    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    val topPadding by animateDpAsState(
                        targetValue = if (isPinned) statusBarHeight else 0.dp,
                        label = "sticky_padding"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ExitColors.White)
                    ) {
                        FilterChipRow(
                            chips = CHIP_OPTIONS,
                            selectedChip = selectedChipName,
                            onChipSelected = onSelectFilter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = topPadding)
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                        if (isPinned) {
                            HorizontalDivider(color = ExitColors.Line, thickness = 1.dp)
                        }
                    }
                }
                item {
                    FullMessage(
                        title = "No places found.",
                        message = "Try selecting a different filter or expanding your search area.",
                        actionText = null,
                        onAction = null,
                        modifier = Modifier.fillMaxWidth().height(400.dp)
                    )
                }
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    ServiceHeader(
                        title = "Good places.\nGood people.",
                        kicker = "THE NEIGHBOURHOOD GUIDE",
                        subtitle = "Local kitchens, small stays, and spots worth the detour.",
                        onBackClick = onBackClick
                    )
                }

                stickyHeader(key = "filters") {
                    val isPinned by remember {
                        derivedStateOf {
                            val stickyItem = listState.layoutInfo.visibleItemsInfo.find { it.key == "filters" }
                            stickyItem != null && stickyItem.offset == 0
                        }
                    }
                    val statusBarHeight = WindowInsets.statusBars.asPaddingValues().calculateTopPadding()
                    val topPadding by animateDpAsState(
                        targetValue = if (isPinned) statusBarHeight else 0.dp,
                        label = "sticky_padding"
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(ExitColors.White)
                    ) {
                        FilterChipRow(
                            chips = CHIP_OPTIONS,
                            selectedChip = selectedChipName,
                            onChipSelected = onSelectFilter,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = topPadding)
                                .padding(horizontal = 18.dp, vertical = 6.dp)
                        )
                        if (isPinned) {
                            HorizontalDivider(color = ExitColors.Line, thickness = 1.dp)
                        }
                    }
                }

                item { Spacer(modifier = Modifier.height(8.dp)) }

                itemsIndexed(
                    items = items,
                    key = { _, place -> place.uuid }
                ) { _, place ->
                    Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                        PlaceRow(
                            name = place.name,
                            category = place.categoryDisplay,
                            imageUrl = place.thumbnail,
                            rating = place.averageRating,
                            distanceMeters = place.distanceMeters,
                            onClick = { onPlaceClick(place.uuid) }
                        )
                    }
                }

                if (state.paginatorState.isLoadingMore) {
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            CircularProgressIndicator(
                                color = ExitColors.Orange,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
