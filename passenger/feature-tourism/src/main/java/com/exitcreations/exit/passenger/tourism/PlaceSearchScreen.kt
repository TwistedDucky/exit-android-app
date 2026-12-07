package com.exitcreations.exit.passenger.tourism

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.PlaceRow
import com.exitcreations.exit.core.designsystem.icons.ExitIcons

@Composable
fun PlaceSearchRoute(
    onBackClick: () -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlaceSearchViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    PlaceSearchScreen(
        state = state,
        onQueryChange = viewModel::onQueryChanged,
        onClearClick = viewModel::onClearQuery,
        onBackClick = onBackClick,
        onPlaceClick = onPlaceClick,
        modifier = modifier
    )
}

@Composable
fun PlaceSearchScreen(
    state: PlaceSearchUiState,
    onQueryChange: (String) -> Unit,
    onClearClick: () -> Unit,
    onBackClick: () -> Unit,
    onPlaceClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        focusRequester.requestFocus()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.White)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(ExitColors.Night)
                .statusBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                BackButton(
                    onClick = onBackClick,
                    dark = true
                )

                Spacer(modifier = Modifier.width(12.dp))

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(ExitColors.Chalk)
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(
                            imageVector = ExitIcons.Search,
                            contentDescription = "Search",
                            tint = ExitColors.Orange,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(8.dp))

                        Box(modifier = Modifier.weight(1f)) {
                            if (state.query.isEmpty()) {
                                Text(
                                    text = "Search places, food, stays...",
                                    style = ExitTypography.Body.copy(fontSize = 13.sp),
                                    color = ExitColors.Muted
                                )
                            }
                            BasicTextField(
                                value = state.query,
                                onValueChange = onQueryChange,
                                singleLine = true,
                                textStyle = ExitTypography.BodyMedium.copy(
                                    color = ExitColors.Night,
                                    fontSize = 13.sp
                                ),
                                cursorBrush = SolidColor(ExitColors.Orange),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .focusRequester(focusRequester)
                            )
                        }

                        if (state.query.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Box(
                                modifier = Modifier
                                    .size(20.dp)
                                    .clickable(onClick = onClearClick),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = ExitIcons.Close,
                                    contentDescription = "Clear search",
                                    tint = ExitColors.Night,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        when {
            state.isLocationUnavailable -> {
                FullMessage(
                    title = "Location required.",
                    message = "Please enable location to search for places near you.",
                    icon = ExitIcons.LocateOff,
                    actionText = null,
                    onAction = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            state.isLoading -> {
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
            }
            state.hasSearched && state.results.isEmpty() -> {
                FullMessage(
                    title = "No places found.",
                    message = "Try searching for something else like food, stays, or spots.",
                    icon = ExitIcons.Search,
                    actionText = null,
                    onAction = null,
                    modifier = Modifier.fillMaxSize()
                )
            }
            state.results.isNotEmpty() -> {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(
                        items = state.results,
                        key = { it.uuid }
                    ) { place ->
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
            }
            else -> {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Type at least 2 characters to search.",
                        style = ExitTypography.Body,
                        color = ExitColors.Muted
                    )
                }
            }
        }
    }
}
