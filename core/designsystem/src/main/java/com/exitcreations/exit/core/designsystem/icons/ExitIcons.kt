package com.exitcreations.exit.core.designsystem.icons

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.PathBuilder
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

object ExitIcons {

    // ── Navigation ───────────────────────────────────────────────────────────

    val Home: ImageVector by lazy {
        lucideIcon("Home") {
            moveTo(15f, 21f)
            verticalLineToRelative(-8f)
            arcToRelative(1f, 1f, 0f, false, false, -1f, -1f)
            horizontalLineToRelative(-4f)
            arcToRelative(1f, 1f, 0f, false, false, -1f, 1f)
            verticalLineToRelative(8f)
            moveTo(3f, 10f)
            arcToRelative(2f, 2f, 0f, false, true, 0.709f, -1.528f)
            lineToRelative(7f, -5.999f)
            arcToRelative(2f, 2f, 0f, false, true, 2.582f, 0f)
            lineToRelative(7f, 5.999f)
            arcTo(2f, 2f, 0f, false, true, 21f, 10f)
            verticalLineToRelative(9f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            horizontalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            close()
        }
    }

    val ArrowUpRight: ImageVector by lazy {
        lucideIcon("ArrowUpRight") {
            moveTo(7f, 7f)
            horizontalLineTo(17f)
            verticalLineTo(17f)
            moveTo(7f, 17f)
            lineTo(17f, 7f)
        }
    }

    val ArrowLeft: ImageVector by lazy {
        lucideIcon("ArrowLeft") {
            moveTo(19f, 12f)
            lineTo(5f, 12f)
            moveTo(12f, 19f)
            lineTo(5f, 12f)
            lineTo(12f, 5f)
        }
    }

    val Compass: ImageVector by lazy {
        lucideIcon("Compass") {
            circle(12f, 12f, 10f)
            moveTo(16.24f, 7.76f)
            lineTo(14.12f, 14.12f)
            lineTo(7.76f, 16.24f)
            lineTo(9.88f, 9.88f)
            close()
        }
    }

    val Heart: ImageVector by lazy {
        lucideIcon("Heart") { heartPath() }
    }

    val HeartFilled: ImageVector by lazy {
        lucideFilledIcon("HeartFilled") { heartPath() }
    }

    val Profile: ImageVector by lazy {
        lucideIcon("Profile") {
            circle(12f, 12f, 10f)
            circle(12f, 10f, 3f)
            moveTo(7f, 20.662f)
            verticalLineTo(19f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
            horizontalLineToRelative(6f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, 2f)
            verticalLineToRelative(1.662f)
        }
    }

    val User: ImageVector get() = Profile

    // ── Actions & Controls ───────────────────────────────────────────────────

    val Search: ImageVector by lazy {
        lucideIcon("Search") {
            circle(11f, 11f, 8f)
            moveTo(21f, 21f)
            lineToRelative(-4.3f, -4.3f)
        }
    }

    val ChevronDown: ImageVector by lazy {
        lucideIcon("ChevronDown") {
            moveTo(6f, 9f)
            lineToRelative(6f, 6f)
            lineToRelative(6f, -6f)
        }
    }

    val Phone: ImageVector by lazy {
        lucideIcon("Phone") {
            moveTo(22f, 16.92f)
            verticalLineToRelative(3f)
            arcToRelative(2f, 2f, 0f, false, true, -2.18f, 2f)
            arcToRelative(19.79f, 19.79f, 0f, false, true, -8.63f, -3.07f)
            arcToRelative(19.5f, 19.5f, 0f, false, true, -6f, -6f)
            arcToRelative(19.79f, 19.79f, 0f, false, true, -3.07f, -8.67f)
            arcTo(2f, 2f, 0f, false, true, 4.11f, 2f)
            horizontalLineToRelative(3f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, 1.72f)
            arcToRelative(12.84f, 12.84f, 0f, false, false, 0.7f, 2.81f)
            arcToRelative(2f, 2f, 0f, false, true, -0.45f, 2.11f)
            lineTo(8.09f, 9.91f)
            arcToRelative(16f, 16f, 0f, false, false, 6f, 6f)
            lineToRelative(1.27f, -1.27f)
            arcToRelative(2f, 2f, 0f, false, true, 2.11f, -0.45f)
            arcToRelative(12.84f, 12.84f, 0f, false, false, 2.81f, 0.7f)
            arcTo(2f, 2f, 0f, false, true, 22f, 16.92f)
            close()
        }
    }

    val Navigation: ImageVector by lazy {
        lucideIcon("Navigation") {
            moveTo(3f, 11f)
            lineToRelative(19f, -9f)
            lineToRelative(-9f, 19f)
            lineToRelative(-2f, -8f)
            lineToRelative(-8f, -2f)
            close()
        }
    }

    val Close: ImageVector by lazy {
        lucideIcon("Close") {
            moveTo(18f, 6f)
            lineTo(6f, 18f)
            moveTo(6f, 6f)
            lineTo(18f, 18f)
        }
    }

    val X: ImageVector get() = Close

    val Check: ImageVector by lazy {
        lucideIcon("Check") {
            moveTo(20f, 6f)
            lineTo(9f, 17f)
            lineTo(4f, 12f)
        }
    }

    val Eye: ImageVector by lazy {
        lucideIcon("Eye") {
            moveTo(2.062f, 12.348f)
            arcToRelative(1f, 1f, 0f, false, true, 0f, -0.696f)
            arcToRelative(10.75f, 10.75f, 0f, false, true, 19.876f, 0f)
            arcToRelative(1f, 1f, 0f, false, true, 0f, 0.696f)
            arcToRelative(10.75f, 10.75f, 0f, false, true, -19.876f, 0f)
            circle(12f, 12f, 3f)
        }
    }

    val EyeOff: ImageVector by lazy {
        lucideIcon("EyeOff") {
            moveTo(10.733f, 5.076f)
            arcToRelative(10.744f, 10.744f, 0f, false, true, 11.205f, 6.575f)
            arcToRelative(1f, 1f, 0f, false, true, 0f, 0.696f)
            arcToRelative(10.747f, 10.747f, 0f, false, true, -1.444f, 2.49f)
            moveTo(14.084f, 14.158f)
            arcToRelative(3f, 3f, 0f, false, true, -4.242f, -4.242f)
            moveTo(17.479f, 17.499f)
            arcToRelative(10.75f, 10.75f, 0f, false, true, -15.417f, -5.151f)
            arcToRelative(1f, 1f, 0f, false, true, 0f, -0.696f)
            arcToRelative(10.75f, 10.75f, 0f, false, true, 4.446f, -5.143f)
            moveTo(2f, 2f)
            lineTo(22f, 22f)
        }
    }

    val Camera: ImageVector by lazy {
        lucideIcon("Camera") {
            moveTo(14.5f, 4f)
            horizontalLineToRelative(-5f)
            lineTo(8f, 7f)
            horizontalLineTo(4f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, 2f)
            verticalLineToRelative(10f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
            horizontalLineToRelative(16f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, -2f)
            verticalLineTo(9f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
            horizontalLineToRelative(-4f)
            close()
            circle(12f, 13f, 3f)
        }
    }

    val Upload: ImageVector by lazy {
        lucideIcon("Upload") {
            moveTo(21f, 15f)
            verticalLineToRelative(4f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, 2f)
            horizontalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            verticalLineToRelative(-4f)
            moveTo(17f, 8f)
            lineToRelative(-5f, -5f)
            lineToRelative(-5f, 5f)
            moveTo(12f, 3f)
            verticalLineToRelative(12f)
        }
    }

    val Refresh: ImageVector by lazy {
        lucideIcon("Refresh") {
            moveTo(21f, 12f)
            arcToRelative(9f, 9f, 0f, false, false, -15f, -6.7f)
            lineTo(3f, 8f)
            moveTo(3f, 3f)
            verticalLineToRelative(5f)
            horizontalLineToRelative(5f)
            moveTo(3f, 12f)
            arcToRelative(9f, 9f, 0f, false, false, 15f, 6.7f)
            lineTo(21f, 16f)
            moveTo(21f, 21f)
            verticalLineToRelative(-5f)
            horizontalLineToRelative(-5f)
        }
    }

    // ── Ratings, States & Info ───────────────────────────────────────────────

    val Star: ImageVector by lazy {
        lucideIcon("Star") { starPath() }
    }

    val StarFilled: ImageVector by lazy {
        lucideFilledIcon("StarFilled") { starPath() }
    }

    val MapPin: ImageVector by lazy {
        lucideIcon("MapPin") {
            moveTo(20f, 10f)
            curveToRelative(0f, 4.993f, -5.539f, 10.193f, -7.399f, 11.799f)
            arcToRelative(1f, 1f, 0f, false, true, -1.202f, 0f)
            curveTo(9.539f, 20.193f, 4f, 14.993f, 4f, 10f)
            arcToRelative(8f, 8f, 0f, false, true, 16f, 0f)
            circle(12f, 10f, 3f)
        }
    }

    val MapPinFilled: ImageVector by lazy {
        ImageVector.Builder(
            name = "MapPinFilled",
            defaultWidth = 30.dp,
            defaultHeight = 30.dp,
            viewportWidth = 30f,
            viewportHeight = 30f,
        ).apply {
            path(
                fill = SolidColor(Color(0xFFFF6847)),
                stroke = SolidColor(Color(0xFFFF6847)),
                strokeLineWidth = 1f,
                strokeLineCap = StrokeCap.Round,
                strokeLineJoin = StrokeJoin.Round,
                pathBuilder = {
                    moveTo(25f, 12.5f)
                    curveToRelative(0f, 6.24f, -6.92f, 12.74f, -9.25f, 14.75f)
                    arcToRelative(1f, 1f, 0f, false, true, -1.5f, 0f)
                    curveTo(11.92f, 25.24f, 5f, 18.74f, 5f, 12.5f)
                    arcToRelative(10f, 10f, 0f, true, true, 20f, 0f)
                    close()
                }
            )
            path(
                fill = SolidColor(Color(0xFF071D19)),
                stroke = null,
                pathBuilder = {
                    circle(15f, 12.5f, 4f)
                }
            )
        }.build()
    }

    val Locate: ImageVector by lazy {
        lucideIcon("Locate") {
            moveTo(2f, 12f)
            horizontalLineToRelative(3f)
            moveTo(19f, 12f)
            horizontalLineToRelative(3f)
            moveTo(12f, 2f)
            verticalLineToRelative(3f)
            moveTo(12f, 19f)
            verticalLineToRelative(3f)
            circle(12f, 12f, 7f)
        }
    }

    val LocateOff: ImageVector by lazy {
        lucideIcon("LocateOff") {
            moveTo(2f, 12f)
            horizontalLineToRelative(3f)
            moveTo(19f, 12f)
            horizontalLineToRelative(3f)
            moveTo(12f, 2f)
            verticalLineToRelative(3f)
            moveTo(12f, 19f)
            verticalLineToRelative(3f)
            moveTo(7.11f, 7.11f)
            curveTo(5.83f, 8.39f, 5f, 10.1f, 5f, 12f)
            curveToRelative(0f, 3.87f, 3.13f, 7f, 7f, 7f)
            curveToRelative(1.9f, 0f, 3.61f, -0.83f, 4.89f, -2.11f)
            moveTo(18.71f, 13.96f)
            curveToRelative(0.19f, -0.63f, 0.29f, -1.29f, 0.29f, -1.96f)
            curveToRelative(0f, -3.87f, -3.13f, -7f, -7f, -7f)
            curveToRelative(-0.67f, 0f, -1.33f, 0.1f, -1.96f, 0.29f)
            moveTo(2f, 2f)
            lineTo(22f, 22f)
        }
    }

    val Bell: ImageVector by lazy {
        lucideIcon("Bell") {
            moveTo(10.268f, 21f)
            arcToRelative(2f, 2f, 0f, false, false, 3.464f, 0f)
            moveTo(3.262f, 15.326f)
            arcTo(1f, 1f, 0f, false, false, 4f, 17f)
            horizontalLineToRelative(16f)
            arcToRelative(1f, 1f, 0f, false, false, 0.74f, -1.673f)
            curveTo(19.41f, 13.956f, 18f, 12.499f, 18f, 8f)
            arcTo(6f, 6f, 0f, false, false, 6f, 8f)
            curveToRelative(0f, 4.499f, -1.411f, 5.956f, -2.738f, 7.326f)
        }
    }

    val Hourglass: ImageVector by lazy {
        lucideIcon("Hourglass") {
            moveTo(5f, 22f)
            horizontalLineToRelative(14f)
            moveTo(5f, 2f)
            horizontalLineToRelative(14f)
            moveTo(17f, 22f)
            verticalLineToRelative(-4.172f)
            arcToRelative(2f, 2f, 0f, false, false, -0.586f, -1.414f)
            lineTo(12f, 12f)
            lineToRelative(-4.414f, 4.414f)
            arcTo(2f, 2f, 0f, false, false, 7f, 17.828f)
            verticalLineTo(22f)
            moveTo(7f, 2f)
            verticalLineToRelative(4.172f)
            arcToRelative(2f, 2f, 0f, false, false, 0.586f, 1.414f)
            lineTo(12f, 12f)
            lineToRelative(4.414f, -4.414f)
            arcTo(2f, 2f, 0f, false, false, 17f, 6.172f)
            verticalLineTo(2f)
        }
    }

    val AlertTriangle: ImageVector by lazy {
        lucideIcon("AlertTriangle") {
            moveTo(21.73f, 18f)
            lineToRelative(-8f, -14f)
            arcToRelative(2f, 2f, 0f, false, false, -3.48f, 0f)
            lineToRelative(-8f, 14f)
            arcTo(2f, 2f, 0f, false, false, 4f, 21f)
            horizontalLineToRelative(16f)
            arcToRelative(2f, 2f, 0f, false, false, 1.73f, -3f)
            moveTo(12f, 9f)
            verticalLineToRelative(4f)
            moveTo(12f, 17f)
            horizontalLineToRelative(0.01f)
        }
    }

    val LogOut: ImageVector by lazy {
        lucideIcon("LogOut") {
            moveTo(9f, 21f)
            horizontalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, -2f, -2f)
            verticalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, true, 2f, -2f)
            horizontalLineToRelative(4f)
            moveTo(16f, 17f)
            lineToRelative(5f, -5f)
            lineToRelative(-5f, -5f)
            moveTo(21f, 12f)
            horizontalLineTo(9f)
        }
    }

    val ImageOff: ImageVector by lazy {
        lucideIcon("ImageOff") {
            moveTo(2f, 2f)
            lineTo(22f, 22f)
            moveTo(10.41f, 10.41f)
            arcToRelative(2f, 2f, 0f, true, true, -2.83f, -2.83f)
            moveTo(13.5f, 13.5f)
            lineTo(6f, 21f)
            moveTo(18f, 12f)
            lineToRelative(3f, 3f)
            moveTo(3.59f, 3.59f)
            arcTo(1.99f, 1.99f, 0f, false, false, 3f, 5f)
            verticalLineToRelative(14f)
            arcToRelative(2f, 2f, 0f, false, false, 2f, 2f)
            horizontalLineToRelative(14f)
            curveToRelative(0.55f, 0f, 1.052f, -0.22f, 1.41f, -0.59f)
            moveTo(21f, 15f)
            verticalLineTo(5f)
            arcToRelative(2f, 2f, 0f, false, false, -2f, -2f)
            horizontalLineTo(9f)
        }
    }

    val Auto: ImageVector by lazy {
        lucideIcon("Auto") {
            moveTo(19f, 17f)
            horizontalLineToRelative(2f)
            arcToRelative(1f, 1f, 0f, false, false, 1f, -1f)
            verticalLineToRelative(-3f)
            curveToRelative(0f, -0.9f, -0.7f, -1.7f, -1.5f, -1.9f)
            curveTo(18.7f, 10.6f, 16f, 10f, 12f, 10f)
            curveToRelative(-4f, 0f, -6.7f, 0.6f, -8.5f, 1.1f)
            curveTo(2.7f, 11.3f, 2f, 12.1f, 2f, 13f)
            verticalLineToRelative(3f)
            arcToRelative(1f, 1f, 0f, false, false, 1f, 1f)
            horizontalLineToRelative(2f)
            circle(7f, 17f, 2f)
            circle(17f, 17f, 2f)
            moveTo(5f, 10f)
            lineToRelative(2f, -6f)
            horizontalLineToRelative(10f)
            lineToRelative(2f, 6f)
        }
    }

    val WifiOff: ImageVector by lazy {
        lucideIcon("WifiOff") {
            moveTo(2f, 2f)
            lineTo(22f, 22f)
            moveTo(16.72f, 11.06f)
            arcToRelative(10.94f, 10.94f, 0f, false, true, 2.28f, 1.49f)
            moveTo(5f, 12.55f)
            arcToRelative(10.94f, 10.94f, 0f, false, true, 5.17f, -2.39f)
            moveTo(10.71f, 5.05f)
            arcToRelative(16f, 16f, 0f, false, true, 11.87f, 3.95f)
            moveTo(1.42f, 9f)
            arcToRelative(15.91f, 15.91f, 0f, false, true, 4.7f, -3.16f)
            moveTo(8.53f, 16.11f)
            arcToRelative(6f, 6f, 0f, false, true, 6.95f, 0f)
            moveTo(12f, 20f)
            horizontalLineToRelative(0.01f)
        }
    }

    val Clock: ImageVector by lazy {
        lucideIcon("Clock") {
            circle(12f, 12f, 10f)
            moveTo(12f, 6f)
            verticalLineToRelative(6f)
            lineToRelative(4f, 2f)
        }
    }

    // ── Shared Paths & Builders ──────────────────────────────────────────────

    private fun PathBuilder.heartPath() {
        moveTo(19f, 14f)
        curveToRelative(1.49f, -1.46f, 3f, -3.21f, 3f, -5.5f)
        arcTo(5.5f, 5.5f, 0f, false, false, 16.5f, 3f)
        curveToRelative(-1.76f, 0f, -3f, 0.5f, -4.5f, 2f)
        curveToRelative(-1.5f, -1.5f, -2.74f, -2f, -4.5f, -2f)
        arcTo(5.5f, 5.5f, 0f, false, false, 2f, 8.5f)
        curveToRelative(0f, 2.3f, 1.5f, 4.05f, 3f, 5.5f)
        lineToRelative(7f, 7f)
        close()
    }

    private fun PathBuilder.starPath() {
        moveTo(12f, 2f)
        lineTo(15.09f, 8.26f)
        lineTo(22f, 9.27f)
        lineTo(17f, 14.14f)
        lineTo(18.18f, 21.02f)
        lineTo(12f, 17.77f)
        lineTo(5.82f, 21.02f)
        lineTo(7f, 14.14f)
        lineTo(2f, 9.27f)
        lineTo(8.91f, 8.26f)
        close()
    }

    private fun PathBuilder.circle(cx: Float, cy: Float, r: Float) {
        moveTo(cx + r, cy)
        arcTo(r, r, 0f, true, true, cx - r, cy)
        arcTo(r, r, 0f, true, true, cx + r, cy)
    }

    private fun lucideIcon(
        name: String,
        strokeWidth: Float = 2f,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = null,
            stroke = SolidColor(Color.Black),
            strokeLineWidth = strokeWidth,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()

    private fun lucideFilledIcon(
        name: String,
        block: PathBuilder.() -> Unit,
    ): ImageVector = ImageVector.Builder(
        name = name,
        defaultWidth = 24.dp,
        defaultHeight = 24.dp,
        viewportWidth = 24f,
        viewportHeight = 24f,
    ).apply {
        path(
            fill = SolidColor(Color.Black),
            stroke = SolidColor(Color.Black),
            strokeLineWidth = 1.5f,
            strokeLineCap = StrokeCap.Round,
            strokeLineJoin = StrokeJoin.Round,
            pathBuilder = block,
        )
    }.build()
}

val allIcons = listOf(
    "Home" to ExitIcons.Home,
    "ArrowUpRight" to ExitIcons.ArrowUpRight,
    "ArrowLeft" to ExitIcons.ArrowLeft,
    "Compass" to ExitIcons.Compass,
    "Heart" to ExitIcons.Heart,
    "HeartFilled" to ExitIcons.HeartFilled,
    "Profile" to ExitIcons.Profile,
    "Search" to ExitIcons.Search,
    "ChevronDown" to ExitIcons.ChevronDown,
    "Phone" to ExitIcons.Phone,
    "Navigation" to ExitIcons.Navigation,
    "Close" to ExitIcons.Close,
    "Check" to ExitIcons.Check,
    "Eye" to ExitIcons.Eye,
    "EyeOff" to ExitIcons.EyeOff,
    "Camera" to ExitIcons.Camera,
    "Upload" to ExitIcons.Upload,
    "Refresh" to ExitIcons.Refresh,
    "Star" to ExitIcons.Star,
    "StarFilled" to ExitIcons.StarFilled,
    "MapPin" to ExitIcons.MapPin,
    "MapPinFilled" to ExitIcons.MapPinFilled,
    "Locate" to ExitIcons.Locate,
    "LocateOff" to ExitIcons.LocateOff,
    "Bell" to ExitIcons.Bell,
    "Hourglass" to ExitIcons.Hourglass,
    "AlertTriangle" to ExitIcons.AlertTriangle,
    "LogOut" to ExitIcons.LogOut,
    "ImageOff" to ExitIcons.ImageOff,
    "Auto" to ExitIcons.Auto,
    "WifiOff" to ExitIcons.WifiOff,
    "Clock" to ExitIcons.Clock
)

@Composable
fun ExitIconsGrid(
    backgroundColor: Color,
    iconTint: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(backgroundColor)
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 80.dp),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(allIcons) { (name, icon) ->
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = name,
                        tint = iconTint,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = name,
                        fontSize = 10.sp,
                        fontFamily = FontFamily.Monospace,
                        fontWeight = FontWeight.Medium,
                        color = iconTint
                    )
                }
            }
        }
    }
}

@Preview(name = "Exit Icons Light Grid (Chalk #F7F9F8)")
@Composable
fun ExitIconsLightPreview() {
    ExitIconsGrid(
        backgroundColor = Color(0xFFF7F9F8),
        iconTint = Color(0xFF10231F)
    )
}

@Preview(name = "Exit Icons Dark Grid (Night #071D19)")
@Composable
fun ExitIconsDarkPreview() {
    ExitIconsGrid(
        backgroundColor = Color(0xFF071D19),
        iconTint = Color(0xFFD7F36A)
    )
}
