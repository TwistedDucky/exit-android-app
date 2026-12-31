package com.exitcreations.exit.passenger.auth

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
import com.exitcreations.exit.core.designsystem.ExitOutlineButton
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.Kicker
import com.exitcreations.exit.core.designsystem.KickerVariant

import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

@Composable
fun WelcomeRoute(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit
) {
    WelcomeScreen(
        onLoginClick = onLoginClick,
        onCreateAccountClick = onCreateAccountClick
    )
}

@Composable
fun WelcomeScreen(
    onLoginClick: () -> Unit,
    onCreateAccountClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Overlay)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .padding(24.dp),
        contentAlignment = Alignment.BottomStart
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.Bottom
        ) {
            Kicker(text = "EXIT / KERALA", variant = KickerVariant.Acid)

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "exit",
                style = ExitTypography.SplashDisplay,
                color = ExitColors.White
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "Local places, honest directions, and a fair ride to get there.",
                style = ExitTypography.Body,
                color = ExitColors.PineTextMuted
            )

            Spacer(modifier = Modifier.height(32.dp))

            ExitButton(
                text = "LOG IN",
                onClick = onLoginClick,
                variant = ButtonVariant.Acid,
                fullWidth = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitOutlineButton(
                text = "CREATE ACCOUNT",
                onClick = onCreateAccountClick,
                fullWidth = true,
                borderColor = ExitColors.PineBorder,
                contentColor = ExitColors.White
            )
        }
    }
}
