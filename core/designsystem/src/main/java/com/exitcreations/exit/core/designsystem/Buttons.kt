package com.exitcreations.exit.core.designsystem

import androidx.compose.animation.core.animateDpAsState
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.animation.core.tween
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import android.view.HapticFeedbackConstants
import android.view.SoundEffectConstants
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class ButtonVariant {
    Role,
    Dark,
    Acid,
    Danger,
    Pine
}

@Composable
fun ExitButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    variant: ButtonVariant = ButtonVariant.Role,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null,
    fullWidth: Boolean = true
) {
    val roleColors = LocalRoleColors.current

    val (containerColor, contentColor) = when (variant) {
        ButtonVariant.Role -> roleColors.accent to roleColors.onAccent
        ButtonVariant.Dark -> ExitColors.Night to ExitColors.White
        ButtonVariant.Acid -> ExitColors.Acid to ExitColors.Night
        ButtonVariant.Danger -> ExitColors.Danger to ExitColors.White
        ButtonVariant.Pine -> ExitColors.Pine to ExitColors.White
    }

    val buttonModifier = if (fullWidth) modifier.fillMaxWidth().height(ExitDimens.ButtonHeight)
    else modifier.height(ExitDimens.ButtonHeight)

    Button(
        onClick = onClick,
        modifier = buttonModifier,
        enabled = enabled && !isLoading,
        shape = ExitShapes.ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor,
            disabledContainerColor = ExitColors.Line,
            disabledContentColor = ExitColors.Muted
        ),
        elevation = null
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(20.dp),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            val activeContentColor = if (enabled) contentColor else ExitColors.Muted
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leadingIcon != null) {
                    Icon(
                        imageVector = leadingIcon,
                        contentDescription = null,
                        tint = activeContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text.uppercase(),
                    style = ExitTypography.ButtonLabel,
                    color = activeContentColor
                )
                if (trailingIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        imageVector = trailingIcon,
                        contentDescription = null,
                        tint = activeContentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ExitOutlineButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    fullWidth: Boolean = true,
    borderColor: Color = ExitColors.Night,
    contentColor: Color = ExitColors.Night
) {
    val buttonModifier = if (fullWidth) modifier.fillMaxWidth().height(ExitDimens.ButtonHeight)
    else modifier.height(ExitDimens.ButtonHeight)

    OutlinedButton(
        onClick = onClick,
        modifier = buttonModifier,
        enabled = enabled,
        shape = ExitShapes.ButtonShape,
        border = BorderStroke(1.dp, if (enabled) borderColor else ExitColors.Line),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = contentColor,
            disabledContentColor = ExitColors.Muted
        )
    ) {
        Text(
            text = text.uppercase(),
            style = ExitTypography.ButtonLabel
        )
    }
}

@Composable
fun ButtonRow(
    modifier: Modifier = Modifier,
    content: @Composable RowScope.() -> Unit
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        content = content
    )
}

@Composable
fun BackButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    dark: Boolean = false
) {
    val iconColor = if (dark) ExitColors.White else ExitColors.Night

    Box(
        modifier = modifier
            .size(40.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ExitIcons.ArrowLeft,
            contentDescription = "Back",
            tint = iconColor,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun CallCircle(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(ExitColors.Success)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = ExitIcons.Phone,
            contentDescription = "Call",
            tint = ExitColors.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun RideFab(
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pressProgress = remember { androidx.compose.animation.core.Animatable(0f) }
    
    val yOffset = 5.dp * pressProgress.value

    val haptic = LocalHapticFeedback.current
    val view = LocalView.current
    val coroutineScope = rememberCoroutineScope()
    var isHandlingClick by remember { mutableStateOf(false) }

    val handleTap = {
        if (!isHandlingClick) {
            isHandlingClick = true
            val vibratorManager = view.context.getSystemService(android.content.Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S && vibratorManager != null) {
                vibratorManager.defaultVibrator.vibrate(android.os.VibrationEffect.createPredefined(android.os.VibrationEffect.EFFECT_CLICK))
            } else {
                val vibrator = view.context.getSystemService(android.content.Context.VIBRATOR_SERVICE) as? android.os.Vibrator
                if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.Q && vibrator != null) {
                    vibrator.vibrate(android.os.VibrationEffect.createPredefined(android.os.VibrationEffect.EFFECT_CLICK))
                } else {
                    view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
                }
            }
            view.playSoundEffect(SoundEffectConstants.CLICK)
            coroutineScope.launch {
                pressProgress.animateTo(1f, tween(durationMillis = 85, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                delay(35)
                pressProgress.animateTo(0f, tween(durationMillis = 75, easing = androidx.compose.animation.core.FastOutSlowInEasing))
                onClick()
                isHandlingClick = false
            }
        }
    }

    Box(
        modifier = modifier
            .size(width = 76.dp, height = 81.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = handleTap
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Box(
            modifier = Modifier
                .padding(top = 5.dp)
                .size(76.dp)
                .clip(CircleShape)
                .background(Color(0xFFB8401F))
        )
        Box(
            modifier = Modifier
                .offset(y = yOffset)
                .size(76.dp)
                .clip(CircleShape)
                .background(ExitColors.Orange),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = ExitIcons.ArrowUpRight,
                contentDescription = "Ride FAB",
                tint = ExitColors.Night,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

@Composable
fun IconAction(
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    contentDescription: String? = null,
    tint: Color = ExitColors.Night,
    bg: Color = ExitColors.Soft
) {
    Box(
        modifier = modifier
            .size(40.dp)
            .clip(ExitShapes.CardShape)
            .background(bg)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onClick
            ),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = tint,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
fun HeroCircle(
    icon: ImageVector,
    modifier: Modifier = Modifier,
    bg: Color = ExitColors.Pine,
    tint: Color = ExitColors.Acid
) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(bg),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(36.dp)
        )
    }
}
