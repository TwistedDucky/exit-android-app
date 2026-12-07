package com.exitcreations.exit.core.designsystem

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.runtime.remember
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.model.Role

data class NavTabItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val isCenterFab: Boolean = false
)

object ExitNavTabs {
    val PassengerTabs = listOf(
        NavTabItem("home", "HOME", ExitIcons.Home),
        NavTabItem("explore", "EXPLORE", ExitIcons.Compass),
        NavTabItem("ride", "RIDE", ExitIcons.ArrowUpRight, isCenterFab = true),
        NavTabItem("saved", "SAVED", ExitIcons.Heart),
        NavTabItem("profile", "PROFILE", ExitIcons.User)
    )

    val DriverTabs = listOf(
        NavTabItem("home", "HOME", ExitIcons.Home),
        NavTabItem("rides", "RIDES", ExitIcons.ArrowUpRight),
        NavTabItem("account", "ACCOUNT", ExitIcons.User)
    )
}

@Composable
fun ExitBottomBar(
    currentRoute: String,
    onTabSelected: (String) -> Unit,
    modifier: Modifier = Modifier,
    role: Role = LocalRole.current
) {
    val tabs = if (role == Role.PASSENGER) ExitNavTabs.PassengerTabs else ExitNavTabs.DriverTabs

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ExitColors.Chalk,
        tonalElevation = 0.dp
    ) {
        Box {
            androidx.compose.material3.HorizontalDivider(color = ExitColors.Line, thickness = 1.dp, modifier = Modifier.align(Alignment.TopCenter))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .height(56.dp)
                    .padding(horizontal = 8.dp),
                horizontalArrangement = Arrangement.SpaceAround,
                verticalAlignment = Alignment.CenterVertically
            ) {
                tabs.forEach { tab ->
                    val selected = currentRoute == tab.route

                    val activeColor = ExitColors.Orange
                    val inactiveColor = ExitColors.Muted

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null
                            ) { onTabSelected(tab.route) }
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }
}
