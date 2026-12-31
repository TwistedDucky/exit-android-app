package com.exitcreations.exit.passenger.tourism

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ActionTile
import com.exitcreations.exit.core.designsystem.ActionTilePair
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.FullMessage
import com.exitcreations.exit.core.designsystem.HeroCircle
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant
import com.exitcreations.exit.core.designsystem.RateSummary
import com.exitcreations.exit.core.designsystem.ReviewPreview
import com.exitcreations.exit.core.designsystem.SaveToggle
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars
import com.exitcreations.exit.core.designsystem.ExitAsyncImage
import com.exitcreations.exit.core.designsystem.icons.ExitIcons

@Composable
fun PlaceDetailRoute(
    onBackClick: () -> Unit,
    onRateClick: (String, String) -> Unit,
    onBookRideClick: (Double, Double, String) -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PlaceDetailViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.snackbarMessage) {
        state.snackbarMessage?.let { msg ->
            snackbarHostState.showSnackbar(msg)
            viewModel.onSnackbarShown()
        }
    }

    PlaceDetailScreen(
        state = state,
        snackbarHostState = snackbarHostState,
        onBackClick = onBackClick,
        onToggleSave = { viewModel.onToggleSave() },
        onRateClick = {
            state.placeDetail?.let { place ->
                onRateClick(place.uuid, place.name)
            }
        },
        onBookRideClick = onBookRideClick,
        onRetry = { viewModel.loadDetailAndRatings() },
        modifier = modifier
    )
}

@Composable
fun PlaceDetailScreen(
    state: PlaceDetailUiState,
    snackbarHostState: SnackbarHostState,
    onBackClick: () -> Unit,
    onToggleSave: () -> Unit,
    onRateClick: () -> Unit,
    onBookRideClick: (Double, Double, String) -> Unit,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    SystemBars(StatusBarTone.Overlay)

    Scaffold(
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        modifier = modifier.fillMaxSize()
    ) { padding ->
        val place = state.placeDetail

        if (state.isLoading && place == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(ExitColors.White),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    color = ExitColors.Orange,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(32.dp)
                )
            }
        } else if (place == null) {
            FullMessage(
                title = "Place not found.",
                message = state.errorMessage ?: "Could not load place details.",
                actionText = "RETRY",
                onAction = onRetry,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .background(ExitColors.White)
                    .verticalScroll(rememberScrollState())
            ) {
                // Hero section
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(280.dp)
                ) {
                    val heroImage = place.images.firstOrNull() ?: place.thumbnail
                    ExitAsyncImage(
                        model = heroImage,
                        contentDescription = place.name,
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFFDCE8E3))
                    )

                    // Hero actions top bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 18.dp, vertical = 16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HeroCircle(
                            icon = ExitIcons.ArrowLeft,
                            modifier = Modifier.clickable(onClick = onBackClick),
                            bg = Color(0xB8071D19),
                            tint = ExitColors.White
                        )
                        SaveToggle(
                            isSaved = place.isSaved,
                            onToggle = onToggleSave,
                            inHero = true
                        )
                    }

                    // Hero copy bottom left
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = Color(0xCC071D19),
                            contentColor = ExitColors.Acid
                        ) {
                            Text(
                                text = place.categoryDisplay.uppercase(),
                                style = ExitTypography.FieldLabel,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = place.name,
                            style = ExitTypography.ScreenHeadline.copy(fontSize = 28.sp, lineHeight = 30.sp),
                            color = ExitColors.White
                        )
                    }
                }

                // Detail body
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp)
                ) {
                    if (!place.address.isNullOrBlank()) {
                        Kicker(text = place.address.uppercase(), variant = KickerVariant.Dark)
                        Spacer(modifier = Modifier.height(10.dp))
                    }

                    if (!place.description.isNullOrBlank()) {
                        Text(
                            text = place.description,
                            style = ExitTypography.Body.copy(fontSize = 13.sp, lineHeight = 19.sp),
                            color = Color(0xFF4D5C54)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Action tiles (Call & Directions)
                    val callTile: (@Composable () -> Unit)? = if (!place.phone.isNullOrBlank()) {
                        {
                            ActionTile(
                                icon = ExitIcons.Phone,
                                title = "Call",
                                subtitle = place.phone,
                                onClick = {
                                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${place.phone}"))
                                    context.startActivity(intent)
                                }
                            )
                        }
                    } else null

                    val directionsTile: @Composable () -> Unit = {
                        ActionTile(
                            icon = ExitIcons.Navigation,
                            title = "Directions",
                            subtitle = "Get directions",
                            onClick = {
                                val geoUri = Uri.parse("geo:${place.lat},${place.lng}?q=${place.lat},${place.lng}(${Uri.encode(place.name)})")
                                val intent = Intent(Intent.ACTION_VIEW, geoUri)
                                context.startActivity(intent)
                            }
                        )
                    }

                    ActionTilePair(
                        callTile = callTile,
                        directionsTile = directionsTile
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    // Rate Summary
                    RateSummary(
                        averageRating = place.averageRating,
                        totalRatings = place.totalRatings,
                        userRating = state.userRating,
                        onRateClick = onRateClick
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // First review preview if available
                    val reviews = state.ratingsPage?.ratings.orEmpty()
                    if (reviews.isNotEmpty()) {
                        val firstReview = reviews.first()
                        ReviewPreview(
                            reviewer = firstReview.reviewer,
                            rating = firstReview.rating,
                            reviewText = firstReview.review ?: "Great place!"
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Optional price fact row
                    if (place.price != null && place.price > 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(ExitColors.Soft)
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "PRICE:",
                                style = ExitTypography.FieldLabel,
                                color = ExitColors.Muted
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "₹${place.price.toInt()}",
                                style = ExitTypography.MonoBold,
                                color = ExitColors.Night
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Optional horizontal image gallery
                    if (place.images.size > 1) {
                        Kicker(text = "GALLERY", variant = KickerVariant.Dark)
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            place.images.forEach { imgUrl ->
                                ExitAsyncImage(
                                    model = imgUrl,
                                    contentDescription = place.name,
                                    modifier = Modifier
                                        .size(120.dp, 90.dp)
                                        .clip(com.exitcreations.exit.core.designsystem.ExitShapes.CardShape)
                                        .background(Color(0xFFDCE8E3))
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                    }

                    // BOOK A RIDE HERE button
                    ExitButton(
                        text = "BOOK A RIDE HERE",
                        onClick = { onBookRideClick(place.lat, place.lng, place.name) },
                        variant = ButtonVariant.Dark,
                        trailingIcon = ExitIcons.ArrowUpRight,
                        fullWidth = true
                    )

                    Spacer(modifier = Modifier.height(16.dp))
                }
            }
        }
    }
}
