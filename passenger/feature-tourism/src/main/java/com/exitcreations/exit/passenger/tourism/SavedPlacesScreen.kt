package com.exitcreations.exit.passenger.tourism

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.PlaceRow
import com.exitcreations.exit.core.designsystem.SaveToggle
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.designsystem.icons.ExitIcons

@Composable
fun SavedRoute(
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: SavedPlacesViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.loadSavedPlaces()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.onSnackbarShown()
        }
    }

    SavedPlacesScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onUnsavePlace = { viewModel.onUnsavePlace(it) },
        onPlaceClick = onPlaceClick,
        onRetry = { viewModel.loadSavedPlaces() },
        modifier = modifier
    )
}

@Composable
fun SavedPlacesScreen(
    state: SavedPlacesUiState,
    snackbarHostState: SnackbarHostState,
    onUnsavePlace: (PlaceCard) -> Unit,
    onPlaceClick: (String) -> Unit,
    onRetry: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.OverlayDark)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        containerColor = ExitColors.Chalk,
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ExitColors.Chalk)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Kicker(text = "YOUR SAVED PLACES", variant = KickerVariant.Default)
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Saved.",
                    style = ExitTypography.ListHeadline,
                    color = ExitColors.Night
                )
            }

            if (state.isLoading && state.savedPlaces.isEmpty()) {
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
            } else if (state.errorMessage != null && state.savedPlaces.isEmpty()) {
                FullMessage(
                    title = "Could not load saved places.",
                    message = state.errorMessage,
                    icon = ExitIcons.AlertTriangle,
                    actionText = "RETRY",
                    onAction = onRetry,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (state.savedPlaces.isEmpty()) {
                FullMessage(
                    title = "Nothing saved yet.",
                    message = "Heart places while exploring to find them here later.",
                    icon = ExitIcons.Heart,
                    actionText = null,
                    onAction = null,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = state.savedPlaces,
                        key = { it.uuid }
                    ) { place ->
                        PlaceRow(
                            name = place.name,
                            category = place.categoryDisplay,
                            imageUrl = place.thumbnail,
                            rating = place.averageRating,
                            distanceMeters = place.distanceMeters,
                            trailingContent = {
                                SaveToggle(
                                    isSaved = true,
                                    onToggle = { onUnsavePlace(place) }
                                )
                            },
                            onClick = { onPlaceClick(place.uuid) }
                        )
                    }
                }
            }
        }
    }
}
