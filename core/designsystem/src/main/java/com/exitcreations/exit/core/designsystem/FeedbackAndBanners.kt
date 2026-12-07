package com.exitcreations.exit.core.designsystem

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.unit.sp
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp

enum class DialogVariant {
    Danger,
    Neutral,
    SessionExpired
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExitDialog(
    title: String,
    message: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    confirmText: String = "CONFIRM",
    dismissText: String? = "CANCEL",
    variant: DialogVariant = DialogVariant.Neutral
) {
    BasicAlertDialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(ExitShapes.CardShape),
            color = ExitColors.Night,
            tonalElevation = 6.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                if (variant == DialogVariant.Danger) {
                    Icon(
                        imageVector = ExitIcons.AlertTriangle,
                        contentDescription = null,
                        tint = ExitColors.Danger,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                }

                Text(
                    text = title,
                    style = ExitTypography.CardTitle,
                    color = ExitColors.White
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = message,
                    style = ExitTypography.Body,
                    color = ExitColors.PineTextMuted
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    if (!dismissText.isNullOrEmpty()) {
                        ExitOutlineButton(
                            text = dismissText,
                            onClick = onDismiss,
                            fullWidth = false,
                            borderColor = ExitColors.PineBorder,
                            contentColor = ExitColors.White,
                            modifier = Modifier.padding(end = 8.dp)
                        )
                    }

                    val buttonVariant = when (variant) {
                        DialogVariant.Danger -> ButtonVariant.Danger
                        DialogVariant.Neutral -> ButtonVariant.Role
                        DialogVariant.SessionExpired -> ButtonVariant.Acid
                    }

                    ExitButton(
                        text = confirmText,
                        onClick = onConfirm,
                        variant = buttonVariant,
                        fullWidth = false
                    )
                }
            }
        }
    }
}

@Composable
fun FullMessage(
    title: String,
    message: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = ExitIcons.AlertTriangle,
    iconTint: Color = ExitColors.Night,
    iconBg: Color = ExitColors.Soft,
    actionText: String? = null,
    onAction: (() -> Unit)? = null,
    secondaryActionText: String? = null,
    onSecondaryAction: (() -> Unit)? = null,
    fullWidthButtons: Boolean = true
) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Chalk)
            .padding(28.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (icon != null) {
                HeroCircle(
                    icon = icon,
                    bg = iconBg,
                    tint = iconTint
                )
                Spacer(modifier = Modifier.height(16.dp))
            }

            Text(
                text = title,
                style = ExitTypography.ScreenHeadline,
                color = ExitColors.Night,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )

            Spacer(modifier = Modifier.height(9.dp))

            Text(
                text = message,
                style = ExitTypography.Body.copy(fontSize = 12.sp, lineHeight = 19.sp),
                color = Color(0xFF5B6A62),
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                modifier = Modifier.widthIn(max = 240.dp)
            )

            if ((!actionText.isNullOrEmpty() && onAction != null) || (!secondaryActionText.isNullOrEmpty() && onSecondaryAction != null)) {
                Spacer(modifier = Modifier.height(22.dp))

                Column(
                    modifier = Modifier.fillMaxWidth(if (fullWidthButtons) 1f else 0.8f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!actionText.isNullOrEmpty() && onAction != null) {
                        ExitButton(
                            text = actionText,
                            onClick = onAction,
                            variant = ButtonVariant.Dark,
                            fullWidth = fullWidthButtons
                        )
                    }

                    if (!secondaryActionText.isNullOrEmpty() && onSecondaryAction != null) {
                        ExitOutlineButton(
                            text = secondaryActionText,
                            onClick = onSecondaryAction,
                            borderColor = ExitColors.Night,
                            contentColor = ExitColors.Night,
                            fullWidth = fullWidthButtons
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExitSnackbarHost(
    hostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val roleColors = LocalRoleColors.current

    SnackbarHost(
        hostState = hostState,
        modifier = modifier
    ) { data: SnackbarData ->
        Snackbar(
            modifier = Modifier
                .padding(12.dp)
                .border(
                    width = 3.dp,
                    color = roleColors.accent,
                    shape = ExitShapes.CardShape
                ),
            containerColor = ExitColors.Night,
            contentColor = ExitColors.White,
            actionContentColor = roleColors.accent,
            content = {
                Text(
                    text = data.visuals.message,
                    style = ExitTypography.BodyMedium
                )
            }
        )
    }
}

@Composable
fun OfflineBanner(
    visible: Boolean,
    modifier: Modifier = Modifier,
    onRetry: () -> Unit = {}
) {
    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(),
        exit = slideOutVertically()
    ) {
        Row(
            modifier = modifier
                .fillMaxWidth()
                .background(ExitColors.AmberBg)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = ExitIcons.WifiOff,
                    contentDescription = null,
                    tint = ExitColors.AmberText,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "No internet connection",
                    style = ExitTypography.BodyMedium,
                    color = ExitColors.AmberText
                )
            }
            Text(
                text = "RETRY",
                style = ExitTypography.ButtonLabel,
                color = ExitColors.AmberText,
                modifier = Modifier.clickable(onClick = onRetry)
            )
        }
    }
}

@Composable
fun InAppNotificationBanner(
    title: String,
    message: String,
    visible: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val roleColors = LocalRoleColors.current

    AnimatedVisibility(
        visible = visible,
        enter = slideInVertically(),
        exit = slideOutVertically()
    ) {
        Surface(
            modifier = modifier
                .fillMaxWidth()
                .padding(12.dp)
                .clip(ExitShapes.CardShape)
                .border(1.dp, roleColors.accent, ExitShapes.CardShape)
                .clickable(onClick = onClick),
            color = ExitColors.Night,
            shadowElevation = 8.dp
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = ExitIcons.Auto,
                    contentDescription = null,
                    tint = roleColors.accent,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = title,
                        style = ExitTypography.CardTitle,
                        color = ExitColors.White
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = message,
                        style = ExitTypography.Body,
                        color = ExitColors.PineTextMuted
                    )
                }
            }
        }
    }
}

@Composable
fun Skeleton(
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    val transition = rememberInfiniteTransition(label = "skeletonPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.3f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "skeletonAlpha"
    )

    Box(
        modifier = modifier
            .alpha(alpha)
            .background(
                color = if (dark) ExitColors.Pine else ExitColors.Line,
                shape = ExitShapes.CardShape
            )
    )
}



@Composable
fun LiveDot(
    modifier: Modifier = Modifier,
    active: Boolean = true,
    color: Color = ExitColors.Success
) {
    val transition = rememberInfiniteTransition(label = "liveDotPulse")
    val alpha by transition.animateFloat(
        initialValue = 0.4f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1000),
            repeatMode = RepeatMode.Reverse
        ),
        label = "liveDotAlpha"
    )

    Box(
        modifier = modifier
            .size(8.dp)
            .alpha(if (active) alpha else 0.3f)
            .clip(CircleShape)
            .background(if (active) color else ExitColors.Muted)
    )
}

@Composable
fun StatusPill(
    text: String,
    modifier: Modifier = Modifier,
    bgColor: Color = ExitColors.Pine,
    textColor: Color = ExitColors.Acid
) {
    Box(
        modifier = modifier
            .clip(ExitShapes.PillShape)
            .background(bgColor)
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text = text.uppercase(),
            style = ExitTypography.FieldLabel,
            color = textColor
        )
    }
}

@Composable
fun StatusPill(
    status: String,
    modifier: Modifier = Modifier
) {
    val (bg, txt) = when (status.uppercase().replace("_", "")) {
        "COMPLETED" -> Color(0xFFDCE3DF) to Color(0xFF3D4D44)
        "CANCELLED", "CANCELLED(PASSENGER)", "CANCELLED(DRIVER)" -> Color(0xFFFDF2F0) to ExitColors.Danger
        "TIMEDOUT" -> Color(0xFFF0F4F8) to Color(0xFF4B5563)
        "ACCEPTED" -> ExitColors.Pine to ExitColors.Acid
        else -> ExitColors.Pine to ExitColors.Acid
    }
    StatusPill(text = status.replace("_", " "), modifier = modifier, bgColor = bg, textColor = txt)
}

@Composable
fun NewBadge(
    modifier: Modifier = Modifier,
    bgColor: Color = ExitColors.Orange,
    textColor: Color = ExitColors.White
) {
    Box(
        modifier = modifier
            .clip(ExitShapes.CardShape)
            .background(bgColor)
            .padding(horizontal = 6.dp, vertical = 2.dp)
    ) {
        Text(
            text = "NEW",
            style = ExitTypography.FieldLabel,
            color = textColor
        )
    }
}
