package com.exitcreations.exit.passenger.tourism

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTextArea
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.StarRow
import com.exitcreations.exit.core.designsystem.icons.ExitIcons
import kotlinx.coroutines.flow.collectLatest

@Composable
fun RatePlaceRoute(
    onDismiss: () -> Unit,
    onSuccess: (String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RatePlaceViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(viewModel) {
        viewModel.effects.collectLatest { effect ->
            when (effect) {
                is RatePlaceEffect.Success -> onSuccess("Rating submitted successfully!")
                is RatePlaceEffect.AlreadyRated -> onSuccess("You have already rated this place.")
                is RatePlaceEffect.Error -> snackbarHostState.showSnackbar(effect.message)
            }
        }
    }

    RatePlaceScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onRatingChanged = { viewModel.onRatingChanged(it) },
        onReviewChanged = { viewModel.onReviewChanged(it) },
        onSubmitClick = { viewModel.submitRating() },
        onDismiss = onDismiss,
        modifier = modifier
    )
}

@Composable
fun RatePlaceScreen(
    state: RatePlaceUiState,
    snackbarHostState: SnackbarHostState,
    onRatingChanged: (Int) -> Unit,
    onReviewChanged: (String) -> Unit,
    onSubmitClick: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .background(ExitColors.White)
                .verticalScroll(rememberScrollState())
        ) {
            // Sky header
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExitColors.Sky)
                    .padding(horizontal = 18.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "RATE PLACE / ${state.placeName.uppercase()}",
                        style = ExitTypography.FieldLabel,
                        color = ExitColors.Night
                    )
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clickable(onClick = onDismiss),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = ExitIcons.X,
                            contentDescription = "Close",
                            tint = ExitColors.Night,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = "How was it?",
                    style = ExitTypography.ScreenHeadline.copy(fontSize = 30.sp, lineHeight = 30.sp),
                    color = ExitColors.Night
                )
            }

            // Form container
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp)
            ) {
                StarRow(
                    rating = state.rating,
                    onRatingChanged = onRatingChanged,
                    modifier = Modifier.padding(vertical = 12.dp)
                )

                Spacer(modifier = Modifier.height(16.dp))

                ExitTextArea(
                    value = state.review,
                    onValueChange = onReviewChanged,
                    label = "ADD A NOTE (OPTIONAL)",
                    placeholder = "Share what stood out, for the next traveller…",
                    maxLength = 500
                )

                Spacer(modifier = Modifier.height(24.dp))

                ExitButton(
                    text = "SUBMIT RATING",
                    onClick = onSubmitClick,
                    variant = ButtonVariant.Dark,
                    enabled = state.rating in 1..5,
                    isLoading = state.isSubmitting,
                    trailingIcon = ExitIcons.ArrowUpRight,
                    fullWidth = true
                )

                Spacer(modifier = Modifier.height(16.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Not now",
                        style = ExitTypography.MonoSmall,
                        color = ExitColors.Muted,
                        modifier = Modifier.padding(8.dp)
                    )
                }
            }
        }
    }
}
