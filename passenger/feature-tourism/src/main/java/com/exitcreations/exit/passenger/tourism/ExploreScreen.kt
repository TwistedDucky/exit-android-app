package com.exitcreations.exit.passenger.tourism

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.CategoryRow
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.NearbyRideCard
import com.exitcreations.exit.core.designsystem.icons.ExitIcons

@Composable
fun PassengerHomeRoute(
    onCategoryClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onRideFabClick: (Long?) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: ExploreViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    ExploreScreen(
        state = state,
        onCategoryClick = onCategoryClick,
        onSearchClick = onSearchClick,
        onRideFabClick = {
            val activeRideId = state.activeRide?.id?.toLongOrNull()
            onRideFabClick(activeRideId)
        },
        modifier = modifier
    )
}

@Composable
fun ExploreScreen(
    state: ExploreUiState,
    onCategoryClick: (String) -> Unit,
    onSearchClick: () -> Unit,
    onRideFabClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.White)
            .verticalScroll(rememberScrollState())
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Kicker(text = "THE LOCAL INDEX / 01–04", variant = KickerVariant.Orange)
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "What are\nyou after?",
                style = ExitTypography.ListHeadline,
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(16.dp))
            Surface(
                onClick = onSearchClick,
                shape = com.exitcreations.exit.core.designsystem.ExitShapes.ButtonShape,
                color = ExitColors.White,
                border = BorderStroke(1.dp, ExitColors.Line),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ExitIcons.Search,
                        contentDescription = "Search",
                        tint = ExitColors.Night,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search places, food, stays…",
                        style = ExitTypography.Body,
                        color = Color(0xFF5B6A62),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = ExitIcons.ArrowUpRight,
                        contentDescription = null,
                        tint = ExitColors.Night,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
        ) {
            CategoryMapping.categories.forEach { categorySpec ->
                CategoryRow(
                    number = categorySpec.number,
                    title = categorySpec.title,
                    countText = CategoryMapping.formatCount(state.categoryCounts, categorySpec.countKey),
                    onClick = { onCategoryClick(categorySpec.listingFilter) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        val nearbyTitle: String
        val nearbySubtitle: String

        if (state.activeRide != null) {
            nearbyTitle = "Active ride in progress"
            nearbySubtitle = "Status: ${state.activeRide.status.name} · Tap to track"
        } else if (state.nearbyStand != null) {
            nearbyTitle = "Need a ride?"
            nearbySubtitle = "${state.nearbyStand.name} · ${state.nearbyStand.availableDrivers ?: 0} drivers ready"
        } else if (state.locationDenied) {
            nearbyTitle = "Need a ride?"
            nearbySubtitle = "Turn on location to find nearby drivers"
        } else {
            nearbyTitle = "Need a ride?"
            nearbySubtitle = "Checking nearby drivers..."
        }

        NearbyRideCard(
            title = nearbyTitle,
            subtitle = nearbySubtitle,
            onFabClick = onRideFabClick,
            modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)
        )

        Spacer(modifier = Modifier.height(24.dp))
    }
}
