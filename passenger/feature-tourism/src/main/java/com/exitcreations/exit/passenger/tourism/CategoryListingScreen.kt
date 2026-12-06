package com.exitcreations.exit.passenger.tourism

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.CircularProgressIndicator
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

    val shouldLoadMore by remember {
        derivedStateOf {
            val totalItems = state.paginatorState.items.size
            val lastVisibleItemIndex = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            totalItems > 0 && lastVisibleItemIndex >= totalItems - 3
        }
    }

    LaunchedEffect(shouldLoadMore) {
        if (shouldLoadMore) {
            onLoadNextPage()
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
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Orange)
                .padding(horizontal = 18.dp, vertical = 12.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BackButton(onClick = onBackClick, dark = false)
                }
                Spacer(modifier = Modifier.height(10.dp))
                ServiceHeader(
                    title = "Good places.\nGood people.",
                    kicker = "THE NEIGHBOURHOOD GUIDE"
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Local kitchens, small stays, and spots worth the detour.",
                    style = ExitTypography.Body,
                    color = ExitColors.Night,
                    modifier = Modifier.padding(horizontal = 0.dp)
                )
            }
        }

        FilterChipRow(
            chips = CHIP_OPTIONS,
            selectedChip = selectedChipName,
            onChipSelected = onSelectFilter,
            modifier = Modifier.padding(horizontal = 18.dp)
        )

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
            FullMessage(
                title = "No places found.",
                message = "Try selecting a different filter or expanding your search area.",
                actionText = null,
                onAction = null,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                itemsIndexed(
                    items = items,
                    key = { _, place -> place.uuid }
                ) { _, place ->
                    PlaceRow(
                        name = place.name,
                        category = place.categoryDisplay,
                        imageUrl = place.thumbnail,
                        rating = place.averageRating,
                        distanceMeters = place.distanceMeters,
                        onClick = { onPlaceClick(place.uuid) }
                    )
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
