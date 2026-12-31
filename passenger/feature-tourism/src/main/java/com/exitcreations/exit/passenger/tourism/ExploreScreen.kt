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
import com.exitcreations.exit.core.designsystem.ExploreHeader
import com.exitcreations.exit.core.designsystem.NearbyRideCard
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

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
    SystemBars(StatusBarTone.OverlayDark)

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.White)
            .verticalScroll(rememberScrollState())
    ) {
        ExploreHeader(onSearchClick = onSearchClick)

        Spacer(modifier = Modifier.height(4.dp))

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
