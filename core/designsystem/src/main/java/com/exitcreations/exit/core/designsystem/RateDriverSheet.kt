package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun StarRow(
    rating: Int,
    onRatingChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    maxStars: Int = 5,
    starSize: Int = 32
) {
    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (i in 1..maxStars) {
            val isSelected = i <= rating
            Icon(
                imageVector = if (isSelected) ExitIcons.StarFilled else ExitIcons.Star,
                contentDescription = "$i stars",
                tint = if (isSelected) ExitColors.Orange else ExitColors.Muted,
                modifier = Modifier
                    .size(starSize.dp)
                    .clickable { onRatingChange(i) }
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RateDriverSheet(
    driverName: String,
    onRatingSubmit: (rating: Int, comment: String) -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
    vehicleInfo: String? = null,
    isLoading: Boolean = false
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedRating by remember { mutableIntStateOf(5) }
    var commentText by remember { mutableStateOf("") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = ExitColors.Night,
        contentColor = ExitColors.White
    ) {
        Column(
            modifier = modifier
                .fillMaxWidth()
                .padding(horizontal = ExitDimens.ScreenHorizontalPadding, vertical = 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Kicker(text = "TRIP COMPLETED", variant = KickerVariant.Role)
            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "Rate your driver",
                style = ExitTypography.ScreenHeadline,
                color = ExitColors.White
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = driverName + if (!vehicleInfo.isNullOrEmpty()) " · $vehicleInfo" else "",
                style = ExitTypography.Body,
                color = ExitColors.PineTextMuted
            )

            Spacer(modifier = Modifier.height(24.dp))

            StarRow(
                rating = selectedRating,
                onRatingChange = { selectedRating = it },
                starSize = 40
            )

            Spacer(modifier = Modifier.height(24.dp))

            ExitTextField(
                value = commentText,
                onValueChange = { commentText = it },
                label = "ADD COMMENTS (OPTIONAL)",
                placeholder = "Clean auto, polite driver...",
                dark = true
            )

            Spacer(modifier = Modifier.height(28.dp))

            ExitButton(
                text = "SUBMIT RATING",
                onClick = { onRatingSubmit(selectedRating, commentText) },
                variant = ButtonVariant.Role,
                isLoading = isLoading,
                enabled = selectedRating > 0
            )

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
