package com.exitcreations.exit.core.designsystem

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.exitcreations.exit.core.model.Role

private val ExitLightColorScheme = lightColorScheme(
    primary = ExitColors.Night,
    onPrimary = ExitColors.White,
    background = ExitColors.Chalk,
    onBackground = ExitColors.Ink,
    surface = ExitColors.White,
    onSurface = ExitColors.Ink,
    error = ExitColors.Danger,
    onError = ExitColors.White
)

private val ExitDarkColorScheme = darkColorScheme(
    primary = ExitColors.Acid,
    onPrimary = ExitColors.Night,
    background = ExitColors.Night,
    onBackground = ExitColors.Chalk,
    surface = ExitColors.Pine,
    onSurface = ExitColors.Chalk,
    error = ExitColors.Danger,
    onError = ExitColors.White
)

@Composable
fun ExitTheme(
    role: Role = Role.PASSENGER,
    darkTheme: Boolean = false,
    content: @Composable () -> Unit
) {
    val roleColors = when (role) {
        Role.PASSENGER -> PassengerRoleColors
        Role.DRIVER -> DriverRoleColors
    }
    val colorScheme = if (darkTheme) ExitDarkColorScheme else ExitLightColorScheme

    CompositionLocalProvider(
        LocalRole provides role,
        LocalRoleColors provides roleColors
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            content = content
        )
    }
}
