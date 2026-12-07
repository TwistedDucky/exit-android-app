package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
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
            Kicker(text = kicker, variant = if (dark) KickerVariant.Role else KickerVariant.Orange)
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
    subtitle: String? = null,
    onBackClick: (() -> Unit)? = null,
    bgColor: Color = ExitColors.Orange,
    contentColor: Color = ExitColors.Night
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(bgColor)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Column {
            if (onBackClick != null) {
                BackButton(onClick = onBackClick, dark = false)
                Spacer(modifier = Modifier.height(10.dp))
            }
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
            if (!subtitle.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    style = ExitTypography.Body,
                    color = contentColor
                )
            }
        }
    }
}

@Composable
fun ExploreHeader(
    onSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
    kicker: String = "THE LOCAL INDEX / 01–04",
    headline: String = "What are\nyou after?"
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.Night)
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .padding(top = 18.dp, bottom = 22.dp)
    ) {
        Column {
            Kicker(text = kicker, variant = KickerVariant.Acid)
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = headline,
                style = ExitTypography.ScreenHeadline,
                color = ExitColors.White
            )
            Spacer(modifier = Modifier.height(18.dp))
            Surface(
                onClick = onSearchClick,
                shape = RectangleShape,
                color = ExitColors.Chalk,
                border = null,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 13.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = ExitIcons.Search,
                        contentDescription = "Search",
                        tint = ExitColors.Orange,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "Search places, food, stays…",
                        style = ExitTypography.Body.copy(fontSize = 12.5.sp),
                        color = Color(0xFF142820),
                        modifier = Modifier.weight(1f)
                    )
                    Icon(
                        imageVector = ExitIcons.ArrowUpRight,
                        contentDescription = null,
                        tint = ExitColors.Night,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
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
            .background(ExitColors.Chalk)
            .statusBarsPadding()
            .padding(horizontal = ExitDimens.ScreenHorizontalPadding, vertical = 24.dp)
    ) {
        if (!kicker.isNullOrEmpty()) {
            Kicker(text = kicker, variant = KickerVariant.Role)
            Spacer(modifier = Modifier.height(8.dp))
        }
        if (greeting.isNotEmpty()) {
            Text(
                text = greeting,
                style = ExitTypography.Body.copy(color = ExitColors.Muted)
            )
            Spacer(modifier = Modifier.height(4.dp))
        }
        Text(
            text = headline,
            style = ExitTypography.ScreenHeadline,
            color = ExitColors.Night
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
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.Sky)
            .statusBarsPadding()
            .padding(top = 28.dp, bottom = 28.dp, start = 20.dp, end = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (kicker != null) {
                Text(
                    text = kicker.uppercase(),
                    style = ExitTypography.FieldLabel,
                    color = ExitColors.Night
                )
                Spacer(modifier = Modifier.height(10.dp))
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
                    style = ExitTypography.FareDisplay.copy(fontSize = 54.sp, lineHeight = 48.sp),
                    color = ExitColors.Night
                )
                Spacer(modifier = Modifier.height(8.dp))
            } else {
                Text(
                    text = title,
                    style = ExitTypography.ScreenHeadline,
                    color = ExitColors.Night
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            Text(
                text = subtitle,
                style = ExitTypography.MonoSmall.copy(fontSize = 11.sp),
                color = Color(0xFF3D5551)
            )
        }
    }
}

@Composable
fun ProfileTop(
    name: String,
    phone: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    avatarUrl: Any? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(ExitColors.Sky)
            .statusBarsPadding()
            .padding(horizontal = 18.dp, vertical = 20.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(ExitColors.Pine),
                contentAlignment = Alignment.Center
            ) {
                if (avatarUrl != null && (avatarUrl !is String || avatarUrl.isNotBlank())) {
                    ExitAsyncImage(
                        model = avatarUrl,
                        contentDescription = name,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Text(
                        text = name.firstOrNull()?.uppercase() ?: "U",
                        style = ExitTypography.CardTitle.copy(fontSize = 22.sp),
                        color = ExitColors.Acid
                    )
                }
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = name,
                    style = ExitTypography.ListHeadline.copy(fontSize = 32.sp, lineHeight = 30.sp),
                    color = ExitColors.Night
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = phone,
                    style = ExitTypography.MonoSmall,
                    color = Color(0xFF3D5551)
                )
                if (!subtitle.isNullOrEmpty()) {
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = subtitle.uppercase(),
                        style = ExitTypography.FieldLabel,
                        color = Color(0xFF2C4A46)
                    )
                }
            }
        }
    }
}
