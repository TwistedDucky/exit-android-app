/** P9 · Choose destination — see PLAN §8.3 */
package com.exitcreations.exit.passenger.ride

import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitShapes
import com.exitcreations.exit.core.designsystem.ExitTextField
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.maps.ExitMapView
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.api.GeoItemDto

@Composable
fun ChooseDestinationRoute(
    presetLat: Double?,
    presetLng: Double?,
    presetName: String?,
    onBackClick: () -> Unit,
    onSeePriceClick: () -> Unit,
    viewModel: RideRequestViewModel,
    modifier: Modifier = Modifier
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var hasLocationPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        hasLocationPermission = isGranted
        if (isGranted) {
             viewModel.initChooseDestination(presetLat, presetLng, presetName)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasLocationPermission) {
             permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }

    LaunchedEffect(presetLat, presetLng, presetName, hasLocationPermission) {
        if (hasLocationPermission) {
            viewModel.initChooseDestination(presetLat, presetLng, presetName)
        }
    }

    ChooseDestinationScreen(
        state = state,
        onBackClick = onBackClick,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onSelectSuggestion = viewModel::selectSuggestion,
        onCameraIdle = viewModel::onMapCameraIdle,
        onCameraMoveStarted = viewModel::onMapCameraMoveStarted,
        onStyleFailed = { viewModel.setMapStyleFailed(true) },
        onDestinationNameChange = viewModel::onDestinationNameChanged,
        onConfirmMapPin = viewModel::confirmMapPinDestination,
        onSeePriceClick = {
            viewModel.fetchEstimate()
            onSeePriceClick()
        },
        onRecenterClick = viewModel::recenterToCurrentLocation,
        modifier = modifier
    )
}

@Composable
fun ChooseDestinationScreen(
    state: RideRequestUiState,
    onBackClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onSelectSuggestion: (GeoItemDto) -> Unit,
    onCameraIdle: (LatLng) -> Unit,
    onCameraMoveStarted: (Int) -> Unit,
    onStyleFailed: () -> Unit,
    onDestinationNameChange: (String) -> Unit,
    onConfirmMapPin: () -> Unit,
    onSeePriceClick: () -> Unit,
    onRecenterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var recenterTrigger by remember { mutableIntStateOf(0) }
    SystemBars(StatusBarTone.Dark)

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
    ) {
        // Map background
        ExitMapView(
            userLocation = state.pickupLocation,
            centerLocation = state.programmaticCenterLocation,
            recenterTrigger = recenterTrigger,
            onCameraIdle = { loc ->
                onCameraIdle(loc)
                onConfirmMapPin()
            },
            onCameraMoveStarted = onCameraMoveStarted,
            onStyleFailed = onStyleFailed,
            bottomMarginPx = 220,
            modifier = Modifier.fillMaxSize()
        )

        // Map unavailable banner fallback
        if (state.isMapStyleFailed) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp, start = 18.dp, end = 18.dp)
                    .clip(ExitShapes.CardShape)
                    .background(ExitColors.Danger)
                    .padding(12.dp)
            ) {
                Text(
                    text = "Map unavailable — choose from the suggestions below",
                    style = ExitTypography.BodyMedium,
                    color = ExitColors.White
                )
            }
        }

        // Centered Compose pin overlay
        Box(
            modifier = Modifier
                .size(40.dp)
                .align(Alignment.Center)
                .offset(y = (-20).dp)
        ) {
            Icon(
                imageVector = ExitIcons.MapPinFilled,
                contentDescription = "Pin destination",
                tint = ExitColors.Orange,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top Floating Search Bar & Suggestions
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.TopCenter)
                .statusBarsPadding()
                .padding(top = 12.dp)
                .padding(horizontal = 18.dp, vertical = 16.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(ExitShapes.CardShape)
                    .background(ExitColors.Night)
                    .padding(horizontal = 8.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BackButton(onClick = onBackClick, dark = true)
                Spacer(modifier = Modifier.width(8.dp))
                ExitTextField(
                    value = state.searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = "Search destination...",
                    dark = true,
                    modifier = Modifier.weight(1f)
                )
            }

            if (state.isSearching) {
                CircularProgressIndicator(
                    color = ExitColors.Acid,
                    modifier = Modifier
                        .size(24.dp)
                        .padding(top = 8.dp)
                        .align(Alignment.CenterHorizontally)
                )
            }

            if (state.searchSuggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(ExitShapes.CardShape)
                        .background(ExitColors.Pine)
                        .padding(8.dp)
                ) {
                    state.searchSuggestions.take(5).forEach { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectSuggestion(item) }
                                .padding(12.dp)
                        ) {
                            Text(
                                text = item.name,
                                style = ExitTypography.CardTitle,
                                color = ExitColors.White
                            )
                            if (!item.displayAddress.isNullOrBlank()) {
                                Text(
                                    text = item.displayAddress,
                                    style = ExitTypography.FieldLabel,
                                    color = ExitColors.PineTextMuted
                                )
                            }
                        }
                    }
                }
            }
        }

        // GPS Recenter Button
        Surface(
            onClick = {
                recenterTrigger++
                onRecenterClick()
            },
            shape = CircleShape,
            color = ExitColors.White,
            contentColor = ExitColors.Night,
            shadowElevation = 2.dp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 230.dp, end = 18.dp)
                .size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = ExitIcons.Locate,
                    contentDescription = "Recenter GPS",
                    tint = ExitColors.Night,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        // Bottom Confirm Sheet
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .clip(ExitShapes.CardShape)
                .background(ExitColors.Night)
                .padding(horizontal = 18.dp, vertical = 20.dp)
        ) {
            Kicker(
                text = "SELECTED DESTINATION",
                variant = KickerVariant.Orange
            )
            Spacer(modifier = Modifier.height(8.dp))

            ExitTextField(
                value = state.destinationName,
                onValueChange = onDestinationNameChange,
                label = "DESTINATION NAME",
                placeholder = "Alleppey Backwaters...",
                error = state.destinationValidationError,
                dark = true
            )

            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Drag map to adjust pin",
                style = ExitTypography.Body,
                color = ExitColors.PineTextMuted
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExitButton(
                text = "SEE PRICE ↗",
                onClick = onSeePriceClick,
                enabled = state.isDestinationValid,
                variant = ButtonVariant.Acid
            )
        }
    }
}
