package com.exitcreations.exit.driver.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitIcons
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.HeroCircle
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

@Composable
fun DriverWelcomeRoute(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit
) {
    DriverWelcomeScreen(
        onLoginClick = onLoginClick,
        onRegisterClick = onRegisterClick
    )
}

@Composable
fun DriverWelcomeScreen(
    onLoginClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Overlay)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            HeroCircle(
                icon = ExitIcons.Auto,
                bg = ExitColors.Pine,
                tint = ExitColors.Orange
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "Drive with\nthe locals.",
                style = ExitTypography.ScreenHeadline,
                color = ExitColors.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Join your stand, pick up nearby riders, and collect fare directly.",
                style = ExitTypography.Body,
                color = ExitColors.PineTextMuted
            )

            Spacer(modifier = Modifier.height(32.dp))

            ExitButton(
                text = "LOG IN",
                onClick = onLoginClick,
                variant = ButtonVariant.Role,
                fullWidth = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitOutlineButton(
                text = "REGISTER AS A DRIVER",
                onClick = onRegisterClick,
                fullWidth = true,
                borderColor = ExitColors.PineBorder,
                contentColor = ExitColors.White
            )
        }
    }
}
