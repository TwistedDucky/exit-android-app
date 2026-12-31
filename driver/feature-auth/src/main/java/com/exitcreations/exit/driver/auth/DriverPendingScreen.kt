package com.exitcreations.exit.driver.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.HeroCircle
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

@Composable
fun DriverPendingRoute(
    onApproved: () -> Unit,
    onLoggedOut: () -> Unit,
    viewModel: DriverPendingViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val lifecycleOwner = LocalLifecycleOwner.current

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_START) {
                viewModel.checkStatus()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    LaunchedEffect(uiState.isApproved) {
        if (uiState.isApproved) {
            onApproved()
        }
    }

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLoggedOut()
        }
    }

    DriverPendingScreen(
        state = uiState,
        onCheckStatusClick = viewModel::checkStatus,
        onLogoutClick = viewModel::logout
    )
}

@Composable
fun DriverPendingScreen(
    state: DriverPendingUiState,
    onCheckStatusClick: () -> Unit,
    onLogoutClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Overlay)
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        HeroCircle(
            icon = ExitIcons.Hourglass,
            bg = ExitColors.Pine,
            tint = ExitColors.Orange
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Under review.",
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Your application is being reviewed. Check back here to see when it's approved.",
            style = ExitTypography.Body,
            color = ExitColors.PineTextMuted
        )

        Spacer(modifier = Modifier.height(32.dp))

        ExitOutlineButton(
            text = if (state.isLoading) "CHECKING..." else "CHECK STATUS",
            onClick = onCheckStatusClick,
            fullWidth = true,
            enabled = !state.isLoading,
            borderColor = ExitColors.PineBorder,
            contentColor = ExitColors.White
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Log out",
            style = ExitTypography.Body,
            color = ExitColors.Muted,
            modifier = Modifier.clickable(onClick = onLogoutClick)
        )
    }
}
