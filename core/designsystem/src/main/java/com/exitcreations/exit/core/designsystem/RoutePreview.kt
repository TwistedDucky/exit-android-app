package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.model.LatLng

@Composable
fun RoutePreview(
    pickup: LatLng?,
    destination: LatLng?,
    modifier: Modifier = Modifier,
    standLocation: LatLng? = null,
    pickupPath: List<LatLng> = emptyList(),
    destinationPath: List<LatLng> = emptyList()
) {
    val allPoints = mutableListOf<LatLng>().apply {
        standLocation?.let { add(it) }
        pickup?.let { add(it) }
        destination?.let { add(it) }
        addAll(pickupPath)
        addAll(destinationPath)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(220.dp)
            .clip(ExitShapes.CardShape)
            .background(ExitColors.Night)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val width = size.width
            val height = size.height

            val gridSpacing = 40.dp.toPx()
            val gridColor = ExitColors.PineDark

            var x = 0f
            while (x < width) {
                drawLine(
                    color = gridColor,
                    start = Offset(x, 0f),
                    end = Offset(x, height),
                    strokeWidth = 1f
                )
                x += gridSpacing
            }

            var y = 0f
            while (y < height) {
                drawLine(
                    color = gridColor,
                    start = Offset(0f, y),
                    end = Offset(width, y),
                    strokeWidth = 1f
                )
                y += gridSpacing
            }

            if (allPoints.isNotEmpty()) {
                val minLat = allPoints.minOf { it.lat }
                val maxLat = allPoints.maxOf { it.lat }
                val minLng = allPoints.minOf { it.lng }
                val maxLng = allPoints.maxOf { it.lng }

                val latDelta = (maxLat - minLat).coerceAtLeast(0.001)
                val lngDelta = (maxLng - minLng).coerceAtLeast(0.001)

                val padding = 40f

                fun LatLng.toOffset(): Offset {
                    val px = padding + ((lng - minLng) / lngDelta * (width - 2 * padding)).toFloat()
                    val py = height - (padding + ((lat - minLat) / latDelta * (height - 2 * padding)).toFloat())
                    return Offset(px, py)
                }

                if (pickupPath.size >= 2) {
                    val path = Path()
                    val first = pickupPath.first().toOffset()
                    path.moveTo(first.x, first.y)
                    for (i in 1 until pickupPath.size) {
                        val pt = pickupPath[i].toOffset()
                        path.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = path,
                        color = ExitColors.Acid,
                        style = Stroke(
                            width = 3.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                        )
                    )
                } else if (standLocation != null && pickup != null) {
                    val p1 = standLocation.toOffset()
                    val p2 = pickup.toOffset()
                    drawLine(
                        color = ExitColors.Acid,
                        start = p1,
                        end = p2,
                        strokeWidth = 3.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(12f, 8f))
                    )
                }

                if (destinationPath.size >= 2) {
                    val path = Path()
                    val first = destinationPath.first().toOffset()
                    path.moveTo(first.x, first.y)
                    for (i in 1 until destinationPath.size) {
                        val pt = destinationPath[i].toOffset()
                        path.lineTo(pt.x, pt.y)
                    }
                    drawPath(
                        path = path,
                        color = ExitColors.Orange,
                        style = Stroke(width = 4.dp.toPx())
                    )
                } else if (pickup != null && destination != null) {
                    val p1 = pickup.toOffset()
                    val p2 = destination.toOffset()
                    drawLine(
                        color = ExitColors.Orange,
                        start = p1,
                        end = p2,
                        strokeWidth = 4.dp.toPx()
                    )
                }

                standLocation?.let {
                    val pos = it.toOffset()
                    drawCircle(color = ExitColors.Acid, radius = 6.dp.toPx(), center = pos)
                }

                pickup?.let {
                    val pos = it.toOffset()
                    drawCircle(color = ExitColors.White, radius = 8.dp.toPx(), center = pos)
                    drawCircle(color = ExitColors.Night, radius = 4.dp.toPx(), center = pos)
                }

                destination?.let {
                    val pos = it.toOffset()
                    drawCircle(color = ExitColors.Orange, radius = 9.dp.toPx(), center = pos)
                    drawCircle(color = ExitColors.White, radius = 3.dp.toPx(), center = pos)
                }
            }
        }

        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(ExitColors.Pine.copy(alpha = 0.85f))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ExitColors.Acid)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TO PICKUP",
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.PineTextMuted
                )
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .clip(CircleShape)
                        .background(ExitColors.Orange)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "TO DESTINATION",
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.PineTextMuted
                )
            }
        }
    }
}
