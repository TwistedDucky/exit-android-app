package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exitcreations.exit.core.designsystem.icons.ExitIcons

/**
 * 4-step progress bar component (StepDots).
 */
@Composable
fun StepDots(
    currentStep: Int,
    modifier: Modifier = Modifier,
    totalSteps: Int = 4
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        for (i in 1..totalSteps) {
            val color = when {
                i < currentStep -> ExitColors.Night
                i == currentStep -> ExitColors.Orange
                else -> ExitColors.Line
            }
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(4.dp)
                    .clip(ExitShapes.CardShape)
                    .background(color)
            )
        }
    }
}

/**
 * Vehicle capacity card selector (SegmentedOption).
 */
@Composable
fun SegmentedOption(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) ExitColors.Night else ExitColors.White
    val borderColor = if (selected) ExitColors.Night else ExitColors.Line
    val titleColor = if (selected) ExitColors.White else ExitColors.Night
    val subtitleColor = if (selected) Color(0xFFA6B9AD) else ExitColors.Muted

    val displayTextStyle = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 12.5.sp
    )

    Box(
        modifier = modifier
            .clip(ExitShapes.CardShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, ExitShapes.CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 13.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title.uppercase(),
                    style = displayTextStyle,
                    color = titleColor
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(if (selected) ExitColors.Orange else Color.Transparent)
                        .border(
                            1.5.dp,
                            if (selected) ExitColors.Orange else Color(0xFFB5C0BA),
                            CircleShape
                        )
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = subtitle.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 8.5.sp, letterSpacing = 0.06.sp),
                color = subtitleColor
            )
        }
    }
}

/**
 * Document upload card with uploaded state (UploadSlot).
 */
@Composable
fun UploadSlot(
    title: String,
    subtitle: String,
    isUploaded: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor = if (isUploaded) Color(0xFFF2F8F4) else ExitColors.Chalk
    val borderColor = if (isUploaded) ExitColors.Success else ExitColors.Line
    val iconBgColor = if (isUploaded) ExitColors.Success else ExitColors.Chalk
    val iconColor = if (isUploaded) ExitColors.White else ExitColors.Night
    val subColor = if (isUploaded) ExitColors.Success else ExitColors.Muted

    val displayTextStyle = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 13.sp
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(bgColor)
            .border(1.5.dp, borderColor, ExitShapes.CardShape)
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = displayTextStyle,
                color = ExitColors.Night,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle.uppercase(),
                style = ExitTypography.MonoSmall.copy(
                    fontSize = 9.sp,
                    fontWeight = if (isUploaded) FontWeight.Medium else FontWeight.Normal
                ),
                color = subColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(iconBgColor)
                .border(1.dp, if (isUploaded) ExitColors.Success else ExitColors.Line, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isUploaded) ExitIcons.Check else ExitIcons.Upload,
                contentDescription = null,
                tint = iconColor,
                modifier = Modifier.size(15.dp)
            )
        }
    }
}

/**
 * Ride history row item card (RideHistoryCard).
 */
@Composable
fun RideHistoryCard(
    dateFormatted: String,
    title: String,
    status: String,
    fare: String? = null,
    canRate: Boolean = false,
    onRateClick: (() -> Unit)? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val displayTextStyle = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.White)
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2
                drawLine(
                    color = ExitColors.Line,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.Top
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = dateFormatted,
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = displayTextStyle,
                color = ExitColors.Night,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (canRate && onRateClick != null) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "RATE DRIVER ↗",
                    style = ExitTypography.MonoSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = ExitColors.Orange
                    ),
                    modifier = Modifier.clickable { onRateClick() }
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(horizontalAlignment = Alignment.End) {
            StatusPill(status = status)
            if (status.uppercase() == "COMPLETED" && !fare.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = fare,
                    style = ExitTypography.MonoSmall.copy(
                        fontSize = 11.sp,
                        color = Color(0xFF46554D)
                    )
                )
            }
        }
    }
}

/**
 * 3-column bordered stats/facts row (FactRow).
 */
@Composable
fun FactRow(
    value1: String,
    label1: String,
    value2: String,
    label2: String,
    value3: String,
    label3: String,
    modifier: Modifier = Modifier
) {
    val displayTextStyle = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 16.sp
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                drawLine(
                    color = ExitColors.Line,
                    start = Offset(0f, strokeWidth / 2),
                    end = Offset(size.width, strokeWidth / 2),
                    strokeWidth = strokeWidth
                )
                val bottomY = size.height - strokeWidth / 2
                drawLine(
                    color = ExitColors.Line,
                    start = Offset(0f, bottomY),
                    end = Offset(size.width, bottomY),
                    strokeWidth = strokeWidth
                )
            }
            .padding(vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value1,
                style = displayTextStyle,
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label1.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 8.sp),
                color = ExitColors.Muted
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value2,
                style = displayTextStyle,
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label2.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 8.sp),
                color = ExitColors.Muted
            )
        }

        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.Start
        ) {
            Text(
                text = value3,
                style = displayTextStyle,
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label3.uppercase(),
                style = ExitTypography.MonoSmall.copy(fontSize = 8.sp),
                color = ExitColors.Muted
            )
        }
    }
}

/**
 * Standard + Danger Profile Menu Row (ProfileMenuRow).
 */
@Composable
fun ProfileMenuRow(
    label: String,
    value: String? = null,
    isDanger: Boolean = false,
    showArrow: Boolean = true,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val textColor = if (isDanger) ExitColors.Danger else ExitColors.Night
    val valueColor = if (isDanger) ExitColors.Danger else if (value?.contains("★") == true || showArrow) ExitColors.Orange else ExitColors.Muted

    val displayTextStyle = TextStyle(
        fontFamily = SpaceGrotesk,
        fontWeight = FontWeight.Bold,
        fontSize = 15.sp
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .drawBehind {
                val strokeWidth = 1.dp.toPx()
                val y = size.height - strokeWidth / 2
                drawLine(
                    color = ExitColors.Line,
                    start = Offset(0f, y),
                    end = Offset(size.width, y),
                    strokeWidth = strokeWidth
                )
            }
            .clickable(onClick = onClick)
            .padding(vertical = 15.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = displayTextStyle,
            color = textColor
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            if (value != null) {
                Text(
                    text = value,
                    style = ExitTypography.MonoSmall.copy(fontSize = 10.5.sp),
                    color = valueColor
                )
            }
            if (showArrow) {
                if (value != null) Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = ExitIcons.ArrowUpRight,
                    contentDescription = null,
                    tint = if (isDanger) ExitColors.Danger else ExitColors.Orange,
                    modifier = Modifier.size(14.dp)
                )
            }
        }
    }
}

/**
 * Section Divider with label (SectionDivider).
 */
@Composable
fun SectionDivider(
    text: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = text.uppercase(),
            style = ExitTypography.MonoSmall.copy(fontSize = 9.sp, letterSpacing = 0.08.sp),
            color = ExitColors.Muted
        )
        Spacer(modifier = Modifier.width(10.dp))
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 1.dp,
            color = ExitColors.Line
        )
    }
}
