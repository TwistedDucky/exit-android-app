package com.exitcreations.exit.core.designsystem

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
    val roleColors = LocalRoleColors.current
    val tabs = if (role == Role.PASSENGER) ExitNavTabs.PassengerTabs else ExitNavTabs.DriverTabs

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = ExitColors.Night,
        tonalElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .height(64.dp)
                .padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            tabs.forEach { tab ->
                val selected = currentRoute == tab.route

                if (tab.isCenterFab) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(roleColors.accent)
                            .clickable { onTabSelected(tab.route) },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = roleColors.onAccent,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    val activeColor = roleColors.accent
                    val inactiveColor = ExitColors.PineTextMuted

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .weight(1f)
                            .clickable { onTabSelected(tab.route) }
                            .padding(vertical = 4.dp)
                    ) {
                        Icon(
                            imageVector = tab.icon,
                            contentDescription = tab.label,
                            tint = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = tab.label,
                            style = ExitTypography.FieldLabel,
                            color = if (selected) activeColor else inactiveColor,
                            modifier = Modifier.padding(top = 2.dp)
                        )
                    }
                }
            }
        }
    }
}
