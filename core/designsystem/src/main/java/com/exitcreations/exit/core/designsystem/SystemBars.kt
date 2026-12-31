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

            val useDarkIcons = when (tone) {
                StatusBarTone.Dark, StatusBarTone.Overlay -> false
                StatusBarTone.Orange, StatusBarTone.Sky, StatusBarTone.Chalk, StatusBarTone.OverlayDark -> true
            }

            window.statusBarColor = Color.Transparent.toArgb()
            controller.isAppearanceLightStatusBars = useDarkIcons
        }
    }
}
