package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color

@Composable
fun ExitScreenScaffold(
    modifier: Modifier = Modifier,
    statusBarTone: StatusBarTone = StatusBarTone.Chalk,
    topBar: @Composable () -> Unit = {},
    bottomBar: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    floatingActionButton: @Composable () -> Unit = {},
    containerColor: Color = when (statusBarTone) {
        StatusBarTone.Dark -> ExitColors.Night
        StatusBarTone.Orange -> ExitColors.Orange
        StatusBarTone.Sky -> ExitColors.Sky
        StatusBarTone.Chalk -> ExitColors.Chalk
        StatusBarTone.Overlay -> ExitColors.Night
        StatusBarTone.OverlayDark -> ExitColors.Chalk
    },
    content: @Composable (PaddingValues) -> Unit
) {
    SystemBars(tone = statusBarTone)
    Scaffold(
        modifier = modifier.fillMaxSize(),
        topBar = topBar,
        bottomBar = bottomBar,
        snackbarHost = snackbarHost,
        floatingActionButton = floatingActionButton,
        containerColor = containerColor,
        content = content
    )
}
