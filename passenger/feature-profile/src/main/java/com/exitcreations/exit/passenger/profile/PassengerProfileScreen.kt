package com.exitcreations.exit.passenger.profile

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
fun PassengerProfileRoute(
    onYourRidesClick: () -> Unit,
    onSavedPlacesClick: () -> Unit,
    onLogoutSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PassengerProfileViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isLoggedOut) {
        if (uiState.isLoggedOut) {
            onLogoutSuccess()
        }
    }

    PassengerProfileScreen(
        uiState = uiState,
        onYourRidesClick = onYourRidesClick,
        onSavedPlacesClick = onSavedPlacesClick,
        onShowLogoutDialog = viewModel::showLogoutDialog,
        onDismissLogoutDialog = viewModel::dismissLogoutDialog,
        onConfirmLogout = viewModel::logout,
        modifier = modifier
    )
}

@Composable
fun PassengerProfileScreen(
    uiState: PassengerProfileUiState,
    onYourRidesClick: () -> Unit,
    onSavedPlacesClick: () -> Unit,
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
            if (uiState.isLoading && uiState.profile == null) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Skeleton(modifier = Modifier.fillMaxWidth().height(120.dp))
                    Spacer(modifier = Modifier.height(24.dp))
                    repeat(3) {
                        Skeleton(modifier = Modifier.fillMaxWidth().height(48.dp))
                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            } else if (uiState.profile != null) {
                val p = uiState.profile
                val nameStr = "${p.first_name} ${p.last_name ?: ""}".trim()

                val subtitleDetails = buildList {
                    p.age?.let { if (it > 0) add("$it") }
                    p.sex?.let { if (it.isNotBlank()) add(it) }
                }.joinToString(" · ")

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                ) {
                    ProfileTop(
                        name = nameStr,
                        phone = p.phone_number,
                        subtitle = subtitleDetails.ifBlank { null }
                    )

                    Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                        ProfileMenuRow(
                            label = "Your rides",
                            showArrow = true,
                            onClick = onYourRidesClick
                        )

                        ProfileMenuRow(
                            label = "Saved places",
                            showArrow = true,
                            onClick = onSavedPlacesClick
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
                    message = "Are you sure you want to log out of your account?",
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
