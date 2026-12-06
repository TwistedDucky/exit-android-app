package com.exitcreations.exit.core.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import com.exitcreations.exit.core.model.Role

@Immutable
data class RoleColors(
    val accent: Color,
    val onAccent: Color,
    val railTop: Color,
    val railBottom: Color
)

val PassengerRoleColors = RoleColors(
    accent = ExitColors.Acid,
    onAccent = ExitColors.Night,
    railTop = ExitColors.Acid,
    railBottom = ExitColors.Orange
)

val DriverRoleColors = RoleColors(
    accent = ExitColors.Orange,
    onAccent = ExitColors.DriverOnAccent,
    railTop = ExitColors.Orange,
    railBottom = ExitColors.Acid
)

val LocalRoleColors = staticCompositionLocalOf { PassengerRoleColors }
val LocalRole = staticCompositionLocalOf { Role.PASSENGER }
