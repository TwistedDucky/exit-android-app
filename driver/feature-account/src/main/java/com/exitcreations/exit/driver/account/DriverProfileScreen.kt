package com.exitcreations.exit.driver.account

import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.DialogVariant
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitDialog
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.ProfileMenuRow
import com.exitcreations.exit.core.designsystem.ProfileTop
import com.exitcreations.exit.core.designsystem.Skeleton
import com.exitcreations.exit.core.designsystem.StatusBarTone

@Composable
fun DriverProfileRoute(
    onRatingsClick: () -> Unit,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: DriverProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            // Stop DriverOnlineService if running
            try {
                val intent = Intent().apply {
                    setClassName(context, "com.exitcreations.exit.driver.home.DriverOnlineService")
                }
                context.stopService(intent)
            } catch (e: Exception) {
                // Best effort
            }
            onLogoutSuccess()
        }
    }

    DriverProfileScreen(
        uiState = uiState,
        onRatingsClick = onRatingsClick,
        onShowLogoutDialog = viewModel::showLogoutDialog,
        onDismissLogoutDialog = viewModel::dismissLogoutDialog,
        onConfirmLogout = viewModel::logout,
        modifier = modifier
    )
}

@Composable
fun DriverProfileScreen(
    uiState: DriverProfileUiState,
    onRatingsClick: () -> Unit,
    onShowLogoutDialog: () -> Unit,
    onDismissLogoutDialog: () -> Unit,
    onConfirmLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExitScreenScaffold(
        modifier = modifier,
        statusBarTone = StatusBarTone.OverlayDark
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.White)
                .padding(innerPadding)
        ) {
            if (uiState.isLoading && uiState.details == null) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Skeleton(modifier = Modifier.fillMaxWidth().height(120.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    repeat(4) {
                        Skeleton(modifier = Modifier.fillMaxWidth().height(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else if (uiState.details != null) {
                val details = uiState.details
                val ratingVal = String.format("%.1f", details.average_rating)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    ProfileTop(
                        name = details.driver_name,
                        phone = "${details.vehicle_number} · ${details.home_stand_name.uppercase()}",
                        subtitle = "DRIVER PARTNER / APPROVED"
                    )

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        ProfileMenuRow(
                            label = "Ratings & reviews",
                            value = "★ $ratingVal",
                            showArrow = true,
                            onClick = onRatingsClick
                        )

                        ProfileMenuRow(
                            label = "Vehicle",
                            value = details.vehicle_number,
                            showArrow = false,
                            onClick = {}
                        )

                        ProfileMenuRow(
                            label = "Home stand",
                            value = details.home_stand_name,
                            showArrow = false,
                            onClick = {}
                        )

                        ProfileMenuRow(
                            label = "Log out",
                            isDanger = true,
                            showArrow = true,
                            onClick = onShowLogoutDialog
                        )
                    }
                }
            } else if (uiState.error != null) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(
                        text = uiState.error,
                        style = ExitTypography.Body,
                        color = ExitColors.Danger
                    )
                }
            }

            if (uiState.showLogoutDialog) {
                ExitDialog(
                    title = "Log out?",
                    message = "Are you sure you want to log out of driver partner account?",
                    onConfirm = onConfirmLogout,
                    onDismiss = onDismissLogoutDialog,
                    confirmText = "LOG OUT",
                    dismissText = "CANCEL",
                    variant = DialogVariant.Danger
                )
            }
        }
    }
}
