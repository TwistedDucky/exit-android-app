package com.exitcreations.exit.core.designsystem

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
    contentColor: Color = ExitColors.Night,
    leadingIcon: ImageVector? = null,
    trailingIcon: ImageVector? = null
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
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (leadingIcon != null) {
                Icon(
                    imageVector = leadingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text.uppercase(),
                style = ExitTypography.ButtonLabel
            )
            if (trailingIcon != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Icon(
                    imageVector = trailingIcon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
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
    val bg = if (dark) ExitColors.Pine else ExitColors.Soft
    val iconColor = if (dark) ExitColors.White else ExitColors.Night

    Box(
        modifier = modifier
            .size(40.dp)
            .clip(ExitShapes.CardShape)
            .background(bg)
            .clickable(onClick = onClick),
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
            .clickable(onClick = onClick),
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
    val roleColors = LocalRoleColors.current
    Surface(
        onClick = onClick,
        modifier = modifier.size(56.dp),
        shape = CircleShape,
        color = roleColors.accent,
        contentColor = roleColors.onAccent,
        shadowElevation = 4.dp
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = ExitIcons.ArrowUpRight,
                contentDescription = "Ride FAB",
                tint = roleColors.onAccent,
                modifier = Modifier.size(28.dp)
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
            .clickable(onClick = onClick),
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
