package com.exitcreations.exit.core.designsystem

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.exitcreations.exit.core.model.DistanceFormatter
import com.exitcreations.exit.core.model.FareFormatter

@Composable
fun TripLine(
    pickupName: String,
    dropoffName: String,
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    val textColor = if (dark) ExitColors.White else ExitColors.Night
    val subTextColor = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
    val dividerColor = if (dark) ExitColors.PineBorder else ExitColors.Line

    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Timeline left rail: hollow pickup circle (Acid stroke) -> vertical hairline -> hollow destination circle (Orange stroke)
        Box(
            modifier = Modifier
                .width(20.dp)
                .height(72.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val circleRadius = 4.5.dp.toPx()
                val strokeWidth = 1.5.dp.toPx()
                val centerX = size.width / 2f
                val topY = circleRadius + strokeWidth + 4.dp.toPx()
                val bottomY = size.height - circleRadius - strokeWidth - 4.dp.toPx()

                // Continuous thin vertical hairline
                drawLine(
                    color = dividerColor,
                    start = Offset(centerX, topY),
                    end = Offset(centerX, bottomY),
                    strokeWidth = 1.dp.toPx()
                )

                // Pickup hollow circle (Acid stroke)
                drawCircle(
                    color = ExitColors.Acid,
                    radius = circleRadius,
                    center = Offset(centerX, topY),
                    style = Stroke(width = strokeWidth)
                )

                // Destination hollow circle (Orange stroke)
                drawCircle(
                    color = ExitColors.Orange,
                    radius = circleRadius,
                    center = Offset(centerX, bottomY),
                    style = Stroke(width = strokeWidth)
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Content right side
        Column(modifier = Modifier.weight(1f)) {
            // Top row
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "YOUR PICKUP",
                    style = ExitTypography.FieldLabel,
                    color = subTextColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = pickupName.ifBlank { "Current location" },
                    style = ExitTypography.BodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
            }

            // Subtle 1.dp horizontal hairline divider
            Spacer(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(dividerColor)
            )

            // Bottom row
            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                Text(
                    text = "YOUR DESTINATION",
                    style = ExitTypography.FieldLabel,
                    color = subTextColor
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = dropoffName.ifBlank { "Destination" },
                    style = ExitTypography.BodyMedium.copy(fontWeight = FontWeight.Bold),
                    color = textColor
                )
            }
        }
    }
}

@Composable
fun TripField(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    icon: @Composable (() -> Unit)? = null,
    dark: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(if (dark) ExitColors.Pine else ExitColors.Soft)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            icon()
            Spacer(modifier = Modifier.width(10.dp))
        }
        Column {
            Text(
                text = label.uppercase(),
                style = ExitTypography.FieldLabel,
                color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = value,
                style = ExitTypography.BodyMedium,
                color = if (dark) ExitColors.White else ExitColors.Night
            )
        }
    }
}

@Composable
fun StandBox(
    standName: String,
    modifier: Modifier = Modifier,
    queuePosition: Int? = null,
    distanceMeters: Int? = null,
    driverCount: Int? = null,
    dark: Boolean = true
) {
    val roleColors = LocalRoleColors.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(if (dark) ExitColors.Pine else ExitColors.Soft)
            .border(1.dp, if (dark) ExitColors.PineBorder else ExitColors.Line, ExitShapes.CardShape)
            .padding(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = ExitIcons.MapPinFilled,
                    contentDescription = null,
                    tint = ExitColors.Orange,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = standName,
                    style = ExitTypography.CardTitle,
                    color = if (dark) ExitColors.White else ExitColors.Night
                )
            }

            if (queuePosition != null) {
                Box(
                    modifier = Modifier
                        .clip(ExitShapes.PillShape)
                        .background(roleColors.accent)
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = "POS #$queuePosition",
                        style = ExitTypography.ButtonLabel,
                        color = roleColors.onAccent
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (distanceMeters != null) {
                Text(
                    text = DistanceFormatter.formatStandDistance(distanceMeters),
                    style = ExitTypography.Mono,
                    color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
                )
            }

            if (driverCount != null) {
                Text(
                    text = "$driverCount drivers online",
                    style = ExitTypography.Mono,
                    color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
                )
            }
        }
    }
}

@Composable
fun FareStrip(
    fare: String,
    distanceKm: Double,
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    val roleColors = LocalRoleColors.current

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(if (dark) ExitColors.Pine else ExitColors.Soft)
            .padding(16.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "ESTIMATED FARE",
                style = ExitTypography.FieldLabel,
                color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
            )
            Text(
                text = FareFormatter.format(fare),
                style = ExitTypography.FareDisplay,
                color = if (dark) roleColors.accent else ExitColors.Night
            )
        }

        Column(horizontalAlignment = Alignment.End) {
            Text(
                text = "DISTANCE",
                style = ExitTypography.FieldLabel,
                color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
            )
            Text(
                text = DistanceFormatter.formatKm(distanceKm),
                style = ExitTypography.Mono.copy(fontSize = 18.sp),
                color = if (dark) ExitColors.White else ExitColors.Night
            )
        }
    }
}

@Composable
fun MetricPair(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    Column(modifier = modifier) {
        Text(
            text = label.uppercase(),
            style = ExitTypography.FieldLabel,
            color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = ExitTypography.Mono.copy(fontSize = 16.sp),
            color = if (dark) ExitColors.White else ExitColors.Night
        )
    }
}

@Composable
fun CountdownBar(
    remainingSeconds: Int,
    totalSeconds: Int = 30,
    modifier: Modifier = Modifier
) {
    val progress = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 1000, easing = LinearEasing),
        label = "countdownProgress"
    )

    Column(modifier = modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "OFFER EXPIRES IN",
                style = ExitTypography.FieldLabel,
                color = ExitColors.Orange
            )
            Text(
                text = "${remainingSeconds}s",
                style = ExitTypography.Mono,
                color = ExitColors.Orange
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        LinearProgressIndicator(
            progress = { animatedProgress },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(ExitShapes.PillShape),
            color = ExitColors.Orange,
            trackColor = ExitColors.Pine
        )
    }
}

@Composable
fun PersonCard(
    name: String,
    modifier: Modifier = Modifier,
    roleTitle: String? = null,
    phone: String? = null,
    rating: Double? = null,
    vehicleInfo: String? = null,
    photoUrl: Any? = null,
    dark: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(if (dark) ExitColors.Pine else ExitColors.White)
            .border(1.dp, if (dark) ExitColors.PineBorder else ExitColors.Line, ExitShapes.CardShape)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(if (dark) ExitColors.Night else ExitColors.Soft),
            contentAlignment = Alignment.Center
        ) {
            val hasPhoto = photoUrl != null && (photoUrl !is String || photoUrl.isNotBlank())
            if (hasPhoto) {
                ExitAsyncImage(
                    model = photoUrl,
                    contentDescription = name,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Text(
                    text = name.firstOrNull()?.uppercase() ?: "U",
                    style = ExitTypography.CardTitle,
                    color = if (dark) ExitColors.Acid else ExitColors.Night
                )
            }
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = ExitTypography.CardTitle,
                color = if (dark) ExitColors.White else ExitColors.Night
            )
            if (!roleTitle.isNullOrEmpty()) {
                Text(
                    text = roleTitle.uppercase(),
                    style = ExitTypography.FieldLabel,
                    color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
                )
            }
            if (!vehicleInfo.isNullOrEmpty()) {
                Text(
                    text = vehicleInfo,
                    style = ExitTypography.Mono,
                    color = if (dark) ExitColors.White else ExitColors.Night
                )
            }
        }

        if (rating != null) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = ExitIcons.StarFilled,
                    contentDescription = "Rating star",
                    tint = ExitColors.Orange,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "%.1f".format(java.util.Locale.US, rating),
                    style = ExitTypography.Mono,
                    color = if (dark) ExitColors.White else ExitColors.Night
                )
            }
        }

        if (phone != null) {
            Spacer(modifier = Modifier.width(12.dp))
            CallCircle(onClick = {})
        }
    }
}

@Composable
fun CodeTicket(
    otp: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(ExitColors.Pine)
            .border(1.dp, ExitColors.PineBorder, ExitShapes.CardShape)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "SHARE CODE WITH DRIVER",
            style = ExitTypography.FieldLabel,
            color = ExitColors.PineTextMuted
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = otp,
            style = ExitTypography.FareDisplay.copy(
                fontSize = 44.sp,
                letterSpacing = 0.2.sp
            ),
            color = ExitColors.Acid
        )
    }
}

@Composable
fun WaitPanel(
    statusText: String = "Finding your driver...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(ExitColors.Night)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            color = ExitColors.Acid,
            modifier = Modifier.size(48.dp),
            strokeWidth = 3.dp
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = statusText,
            style = ExitTypography.CardTitle,
            color = ExitColors.White
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "Broadcasted to nearest auto stand",
            style = ExitTypography.Body,
            color = ExitColors.PineTextMuted
        )
    }
}

@Composable
fun QueueBanner(
    title: String = "IN STAND QUEUE",
    subtitle: String = "Ready for nearby requests · Heartbeat active",
    modifier: Modifier = Modifier,
    isConnected: Boolean = true
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(ExitColors.Night)
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(10.dp)
                .clip(CircleShape)
                .background(if (isConnected) ExitColors.Acid else ExitColors.Orange)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text = title,
                style = ExitTypography.Mono.copy(
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp,
                    letterSpacing = 0.07.sp
                ),
                color = ExitColors.Acid
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = subtitle,
                style = ExitTypography.SansRegular,
                color = Color(0xFFA6B9AD)
            )
        }
    }
}

@Composable
fun GeofenceNote(
    text: String,
    modifier: Modifier = Modifier,
    isError: Boolean = false
) {
    val bgColor = if (isError) Color(0xFFFDF2F0) else Color(0xFFF0F4F2)
    val borderColor = if (isError) ExitColors.Danger else ExitColors.Line
    val textColor = if (isError) ExitColors.Danger else Color(0xFF4D5C54)
    val iconColor = if (isError) ExitColors.Danger else ExitColors.Orange

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(ExitShapes.CardShape)
            .background(bgColor)
            .border(1.dp, borderColor, ExitShapes.CardShape)
            .padding(horizontal = 13.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = ExitIcons.MapPin,
            contentDescription = null,
            tint = iconColor,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(9.dp))
        Text(
            text = text,
            style = ExitTypography.SansRegular,
            color = textColor
        )
    }
}

@Composable
fun StatsRow(
    stat1Value: String,
    stat1Label: String,
    stat2Value: String,
    stat2Label: String,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .clip(ExitShapes.CardShape)
                .background(ExitColors.White)
                .border(1.dp, ExitColors.Line, ExitShapes.CardShape)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stat1Value,
                style = ExitTypography.CardTitle.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stat1Label.uppercase(),
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
        }

        Column(
            modifier = Modifier
                .weight(1f)
                .clip(ExitShapes.CardShape)
                .background(ExitColors.White)
                .border(1.dp, ExitColors.Line, ExitShapes.CardShape)
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stat2Value,
                style = ExitTypography.CardTitle.copy(fontSize = 19.sp, fontWeight = FontWeight.Bold),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = stat2Label.uppercase(),
                style = ExitTypography.MonoSmall,
                color = ExitColors.Muted
            )
        }
    }
}
