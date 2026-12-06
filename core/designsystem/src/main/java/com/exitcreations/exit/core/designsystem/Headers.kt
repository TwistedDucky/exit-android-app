package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

enum class KickerVariant {
    Default,
    Orange,
    Dark,
    Acid,
    Role
}

@Composable
fun Kicker(
    text: String,
    modifier: Modifier = Modifier,
    variant: KickerVariant = KickerVariant.Role
) {
    val roleColors = LocalRoleColors.current

    val (textColor, bgColor) = when (variant) {
        KickerVariant.Default -> ExitColors.Muted to Color.Transparent
        KickerVariant.Orange -> ExitColors.Orange to Color.Transparent
        KickerVariant.Dark -> ExitColors.Night to Color.Transparent
        KickerVariant.Acid -> ExitColors.Acid to Color.Transparent
        KickerVariant.Role -> roleColors.accent to Color.Transparent
    }

    Text(
        text = text.uppercase(),
        style = ExitTypography.Kicker,
        color = textColor,
        modifier = modifier
            .background(bgColor)
            .padding(vertical = 2.dp)
    )
}

@Composable
fun AuthHeader(
    title: String,
    subtitle: String? = null,
    kicker: String? = null,
    modifier: Modifier = Modifier,
    dark: Boolean = true
) {
    Column(modifier = modifier.fillMaxWidth().padding(vertical = 12.dp)) {
        if (!kicker.isNullOrEmpty()) {
            Kicker(text = kicker, variant = KickerVariant.Role)
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = title,
            style = ExitTypography.ScreenHeadline,
            color = if (dark) ExitColors.White else ExitColors.Night
        )

        if (!subtitle.isNullOrEmpty()) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = subtitle,
                style = ExitTypography.Body,
                color = if (dark) ExitColors.PineTextMuted else ExitColors.Muted
            )
        }
    }
}

@Composable
fun ServiceHeader(
    title: String,
    modifier: Modifier = Modifier,
    kicker: String? = null,
    bgColor: Color = ExitColors.Orange,
    contentColor: Color = ExitColors.Night
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .padding(horizontal = ExitDimens.ScreenHorizontalPadding, vertical = 20.dp)
    ) {
        Column {
            if (!kicker.isNullOrEmpty()) {
                Text(
                    text = kicker.uppercase(),
                    style = ExitTypography.Kicker,
                    color = contentColor
                )
                Spacer(modifier = Modifier.height(4.dp))
            }
            Text(
                text = title,
                style = ExitTypography.ListHeadline,
                color = contentColor
            )
        }
    }
}

@Composable
fun ListHeader(
    title: String,
    modifier: Modifier = Modifier,
    count: Int? = null,
    action: (@Composable () -> Unit)? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = title,
                style = ExitTypography.SectionTitle,
                color = ExitColors.Night
            )
            if (count != null) {
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "($count)",
                    style = ExitTypography.Mono,
                    color = ExitColors.Muted
                )
            }
        }
        if (action != null) {
            action()
        }
    }
}

@Composable
fun HomeHeader(
    greeting: String,
    headline: String,
    modifier: Modifier = Modifier,
    kicker: String? = null
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.Night)
            .padding(horizontal = ExitDimens.ScreenHorizontalPadding, vertical = 24.dp)
    ) {
        if (!kicker.isNullOrEmpty()) {
            Kicker(text = kicker, variant = KickerVariant.Role)
            Spacer(modifier = Modifier.height(8.dp))
        }
        Text(
            text = greeting,
            style = ExitTypography.Body.copy(color = ExitColors.PineTextMuted)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = headline,
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.White
        )
    }
}

@Composable
fun CompleteHead(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    kicker: String? = null,
    fare: String? = null
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (kicker != null) {
            Text(
                text = kicker.uppercase(),
                style = ExitTypography.FieldLabel,
                color = Color(0xFF2C4A46)
            )
            Spacer(modifier = Modifier.height(8.dp))
        } else {
            HeroCircle(
                icon = ExitIcons.Check,
                bg = ExitColors.Pine,
                tint = ExitColors.Acid
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (fare != null) {
            Text(
                text = com.exitcreations.exit.core.model.FareFormatter.format(fare),
                style = ExitTypography.FareDisplay.copy(fontSize = 48.sp),
                color = ExitColors.Night
            )
            Spacer(modifier = Modifier.height(4.dp))
        } else {
            Text(
                text = title,
                style = ExitTypography.ScreenHeadline,
                color = ExitColors.White
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Text(
            text = subtitle,
            style = ExitTypography.MonoSmall,
            color = Color(0xFF3D5551)
        )
    }
}

@Composable
fun ProfileTop(
    name: String,
    phone: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null
) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.Night)
            .padding(horizontal = ExitDimens.ScreenHorizontalPadding, vertical = 24.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(ExitColors.Pine),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = name.firstOrNull()?.uppercase() ?: "U",
                style = ExitTypography.CardTitle,
                color = ExitColors.Acid
            )
        }
        Spacer(modifier = Modifier.width(16.dp))
        Column {
            Text(
                text = name,
                style = ExitTypography.CardTitle,
                color = ExitColors.White
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = phone,
                style = ExitTypography.Mono,
                color = ExitColors.PineTextMuted
            )
            if (!subtitle.isNullOrEmpty()) {
                Text(
                    text = subtitle,
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Acid
                )
            }
        }
    }
}
