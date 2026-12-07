package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.exitcreations.exit.core.designsystem.icons.ExitIcons
import com.exitcreations.exit.core.model.DistanceFormatter
import com.exitcreations.exit.core.model.RatingFormatter

@Composable
fun CategoryRow(
    number: String,
    title: String,
    countText: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 17.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = number,
                style = ExitTypography.Mono.copy(fontSize = 16.sp),
                color = ExitColors.Orange,
                modifier = Modifier.width(36.dp)
            )
            Text(
                text = title,
                style = ExitTypography.CardTitle.copy(fontSize = 21.sp, letterSpacing = (-0.04).em),
                color = ExitColors.Night,
                modifier = Modifier.weight(1f)
            )
            Text(
                text = countText.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 12.sp),
                color = ExitColors.Muted
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = ExitIcons.ArrowUpRight,
                contentDescription = null,
                tint = Color(0xFF6F7D73),
                modifier = Modifier.size(16.dp)
            )
        }
        HorizontalDivider(color = ExitColors.Line, thickness = 1.dp)
    }
}

@Composable
fun NearbyRideCard(
    subtitle: String,
    onFabClick: () -> Unit,
    modifier: Modifier = Modifier,
    title: String = "Need a ride?"
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 140.dp)
            .background(ExitColors.Sky)
            .padding(horizontal = 20.dp, vertical = 20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = ExitTypography.SectionTitle.copy(fontSize = 26.sp, letterSpacing = (-0.05).em),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle,
                style = ExitTypography.Body.copy(fontSize = 15.sp, lineHeight = 20.sp),
                color = Color(0xFF2C4A46)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        RideFab(onClick = onFabClick)
    }
}

@Composable
fun FilterChipRow(
    chips: List<String>,
    selectedChip: String,
    onChipSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .horizontalScroll(rememberScrollState())
            .padding(vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        chips.forEach { chip ->
            val isActive = chip.equals(selectedChip, ignoreCase = true)
            Surface(
                onClick = { onChipSelected(chip) },
                shape = ExitShapes.ButtonShape,
                color = if (isActive) ExitColors.Night else ExitColors.White,
                contentColor = if (isActive) ExitColors.White else ExitColors.Night,
                border = BorderStroke(1.dp, if (isActive) ExitColors.Night else ExitColors.Line)
            ) {
                Text(
                    text = chip.uppercase(),
                    style = ExitTypography.ButtonLabel,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                )
            }
        }
    }
}

@Composable
fun PlaceRow(
    name: String,
    category: String,
    imageUrl: String?,
    rating: Double,
    distanceMeters: Double? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val imgWidth = if (trailingContent != null) 88.dp else 96.dp
            val imgHeight = if (trailingContent != null) 88.dp else 96.dp

            ExitAsyncImage(
                model = imageUrl,
                contentDescription = name,
                modifier = Modifier
                    .size(width = imgWidth, height = imgHeight)
                    .clip(ExitShapes.CardShape)
                    .background(Color(0xFFDCE8E3))
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = category.uppercase(),
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Orange
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = name,
                    style = ExitTypography.CardTitle.copy(fontSize = 19.sp, lineHeight = 19.sp),
                    color = ExitColors.Night
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (rating > 0) {
                        Icon(
                            imageVector = ExitIcons.StarFilled,
                            contentDescription = null,
                            tint = ExitColors.Orange,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = "%.1f".format(java.util.Locale.US, rating),
                            style = ExitTypography.MonoSmall,
                            color = Color(0xFF46554D)
                        )
                    } else {
                        NewBadge()
                    }

                    if (distanceMeters != null && distanceMeters > 0) {
                        Text(
                            text = "·",
                            style = ExitTypography.MonoSmall,
                            color = Color(0xFF46554D)
                        )
                        Text(
                            text = DistanceFormatter.formatPlaceDistance(distanceMeters.toInt()),
                            style = ExitTypography.MonoSmall,
                            color = Color(0xFF46554D)
                        )
                    }
                }
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(10.dp))
                trailingContent()
            }
        }
        HorizontalDivider(color = ExitColors.Line, thickness = 1.dp)
    }
}

@Composable
fun ActionTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = ExitShapes.ButtonShape,
        color = ExitColors.White,
        border = BorderStroke(1.dp, ExitColors.Line),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = ExitColors.Orange,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(9.dp))
            Column {
                Text(
                    text = title,
                    style = ExitTypography.CardTitle.copy(fontSize = 12.5.sp),
                    color = ExitColors.Night
                )
                Text(
                    text = subtitle,
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Muted
                )
            }
        }
    }
}

@Composable
fun ActionTilePair(
    modifier: Modifier = Modifier,
    callTile: (@Composable () -> Unit)? = null,
    directionsTile: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (callTile != null) {
            Box(modifier = Modifier.weight(1f)) {
                callTile()
            }
        }
        if (directionsTile != null) {
            Box(modifier = Modifier.weight(1f)) {
                directionsTile()
            }
        }
    }
}

@Composable
fun RateSummary(
    averageRating: Double,
    totalRatings: Int,
    userRating: Int? = null,
    onRateClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .border(BorderStroke(0.dp, Color.Transparent))
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = if (averageRating > 0) RatingFormatter.format(averageRating) else "0.0",
                style = ExitTypography.SectionTitle.copy(fontSize = 26.sp),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.width(4.dp))
            Icon(
                imageVector = ExitIcons.StarFilled,
                contentDescription = null,
                tint = ExitColors.Orange,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = "$totalRatings REVIEWS",
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
        }

        if (userRating != null && userRating > 0) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "YOU RATED ",
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Orange
                )
                Icon(
                    imageVector = ExitIcons.StarFilled,
                    contentDescription = null,
                    tint = ExitColors.Orange,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = " $userRating",
                    style = ExitTypography.MonoBold,
                    color = ExitColors.Orange
                )
            }
        } else if (onRateClick != null) {
            Row(
                modifier = Modifier.clickable(onClick = onRateClick),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "RATE PLACE ",
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Orange
                )
                Icon(
                    imageVector = ExitIcons.ArrowUpRight,
                    contentDescription = null,
                    tint = ExitColors.Orange,
                    modifier = Modifier.size(12.dp)
                )
            }
        }
    }
}

@Composable
fun ReviewPreview(
    reviewer: String,
    rating: Int,
    reviewText: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.White)
            .border(BorderStroke(1.dp, ExitColors.Line))
            .padding(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = reviewer,
                style = ExitTypography.CardTitle.copy(fontSize = 12.sp),
                color = ExitColors.Night
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = ExitIcons.StarFilled,
                    contentDescription = null,
                    tint = ExitColors.Orange,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = "$rating",
                    style = ExitTypography.MonoBold,
                    color = ExitColors.Orange
                )
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = "\"$reviewText\"",
            style = ExitTypography.Body.copy(fontSize = 11.sp, lineHeight = 16.5.sp),
            color = Color(0xFF4D5C54)
        )
    }
}

@Composable
fun ReviewCard(
    reviewer: String,
    dateText: String,
    rating: Int,
    reviewText: String? = null,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 14.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = reviewer,
                style = ExitTypography.CardTitle.copy(fontSize = 14.sp),
                color = ExitColors.Night
            )
            Text(
                text = dateText,
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
        }
        Spacer(modifier = Modifier.height(5.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            repeat(5) { index ->
                Icon(
                    imageVector = if (index < rating) ExitIcons.StarFilled else ExitIcons.Star,
                    contentDescription = null,
                    tint = if (index < rating) ExitColors.Orange else ExitColors.Muted,
                    modifier = Modifier.size(12.dp)
                )
                Spacer(modifier = Modifier.width(2.dp))
            }
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = "$rating",
                style = ExitTypography.MonoBold,
                color = ExitColors.Orange
            )
        }
        if (!reviewText.isNullOrBlank()) {
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = reviewText,
                style = ExitTypography.Body,
                color = Color(0xFF4D5C54)
            )
        }
    }
}

@Composable
fun StarRow(
    rating: Int,
    onRatingChanged: (Int) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        (1..5).forEach { starIndex ->
            val isSelected = starIndex <= rating
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clickable(enabled = enabled) { onRatingChanged(starIndex) },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isSelected) ExitIcons.StarFilled else ExitIcons.Star,
                    contentDescription = "Rate $starIndex star",
                    tint = if (isSelected) ExitColors.Orange else Color(0xFFD2DBD5),
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@Composable
fun ExitTextArea(
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    label: String? = null,
    placeholder: String? = null,
    maxLength: Int = 500,
    enabled: Boolean = true
) {
    var isFocused by remember { mutableStateOf(false) }
    val borderColor = if (isFocused) ExitColors.Night else ExitColors.Line

    Column(modifier = modifier.fillMaxWidth()) {
        if (label != null) {
            Text(
                text = label.uppercase(),
                style = ExitTypography.FieldLabel,
                color = ExitColors.Muted
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(100.dp)
                .background(ExitColors.White)
                .border(BorderStroke(1.dp, borderColor))
                .padding(horizontal = 12.dp, vertical = 11.dp)
        ) {
            BasicTextField(
                value = value,
                onValueChange = { newValue ->
                    if (newValue.length <= maxLength) {
                        onValueChange(newValue)
                    }
                },
                enabled = enabled,
                textStyle = ExitTypography.BodyMedium.copy(color = ExitColors.Night),
                cursorBrush = SolidColor(ExitColors.Night),
                modifier = Modifier
                    .fillMaxWidth()
                    .onFocusChanged { isFocused = it.isFocused },
                decorationBox = { innerTextField ->
                    if (value.isEmpty() && placeholder != null) {
                        Text(
                            text = placeholder,
                            style = ExitTypography.BodyMedium,
                            color = ExitColors.Muted
                        )
                    }
                    innerTextField()
                }
            )
        }
    }
}

@Composable
fun SaveToggle(
    isSaved: Boolean,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
    inHero: Boolean = false
) {
    if (inHero) {
        Box(
            modifier = modifier
                .size(38.dp)
                .clip(CircleShape)
                .background(Color(0xB8071D19))
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSaved) ExitIcons.HeartFilled else ExitIcons.Heart,
                contentDescription = if (isSaved) "Unsave place" else "Save place",
                tint = if (isSaved) ExitColors.Orange else ExitColors.White,
                modifier = Modifier.size(18.dp)
            )
        }
    } else {
        Box(
            modifier = modifier
                .size(38.dp)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = onToggle
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isSaved) ExitIcons.HeartFilled else ExitIcons.Heart,
                contentDescription = if (isSaved) "Unsave place" else "Save place",
                tint = if (isSaved) ExitColors.Orange else ExitColors.Night,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
