package com.exitcreations.exit.core.designsystem

import android.app.Activity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

enum class StatusBarTone {
    Dark,
    Orange,
    Sky,
    Chalk,
    Overlay,
    OverlayDark
}

@Composable
fun SystemBars(tone: StatusBarTone) {
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val controller = WindowCompat.getInsetsController(window, view)

            val (color, useDarkIcons) = when (tone) {
                StatusBarTone.Dark -> ExitColors.Night to false
                StatusBarTone.Orange -> ExitColors.Orange to true
                StatusBarTone.Sky -> ExitColors.Sky to true
                StatusBarTone.Chalk -> ExitColors.Chalk to true
                StatusBarTone.Overlay -> Color.Transparent to false
                StatusBarTone.OverlayDark -> Color.Transparent to true
            }

            window.statusBarColor = color.toArgb()
            controller.isAppearanceLightStatusBars = useDarkIcons
        }
    }
}
