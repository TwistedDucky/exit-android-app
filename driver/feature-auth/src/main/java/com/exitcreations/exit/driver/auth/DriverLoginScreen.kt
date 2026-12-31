package com.exitcreations.exit.driver.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.AuthHeader
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitTextField
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.PasswordField
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.SystemBars

@Composable
fun DriverLoginRoute(
    onBackClick: () -> Unit,
    onLoginHome: () -> Unit,
    onLoginPending: () -> Unit,
    onRegisterClick: () -> Unit,
    viewModel: DriverLoginViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.navigationTarget) {
        when (uiState.navigationTarget) {
            DriverLoginNavigationTarget.Home -> onLoginHome()
            DriverLoginNavigationTarget.Pending -> onLoginPending()
            DriverLoginNavigationTarget.None -> {}
        }
    }

    DriverLoginScreen(
        state = uiState,
        onPhoneChanged = viewModel::onPhoneChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onLoginClick = viewModel::login,
        onBackClick = onBackClick,
        onRegisterClick = onRegisterClick
    )
}

@Composable
fun DriverLoginScreen(
    state: DriverLoginUiState,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onLoginClick: () -> Unit,
    onBackClick: () -> Unit,
    onRegisterClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    SystemBars(StatusBarTone.Overlay)
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(ExitColors.Night)
            .statusBarsPadding()
            .padding(horizontal = 18.dp)
            .imePadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            BackButton(onClick = onBackClick, dark = true)

            Spacer(modifier = Modifier.height(16.dp))

            AuthHeader(
                title = "Welcome\nback.",
                kicker = "SIGN IN / DRIVER ACCESS",
                dark = true
            )

            Spacer(modifier = Modifier.height(24.dp))

            ExitTextField(
                value = state.phone,
                onValueChange = onPhoneChanged,
                label = "PHONE NUMBER",
                placeholder = "+91 98xxx xxxxx",
                error = state.phoneError,
                dark = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            PasswordField(
                value = state.password,
                onValueChange = onPasswordChanged,
                label = "PASSWORD",
                placeholder = "••••••••",
                error = state.passwordError,
                dark = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done
                )
            )

            if (!state.generalError.isNullOrEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = state.generalError,
                    style = ExitTypography.Body,
                    color = ExitColors.Danger
                )
            }

            Spacer(modifier = Modifier.height(40.dp))

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 24.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ExitButton(
                    text = "LOG IN",
                    onClick = onLoginClick,
                    variant = ButtonVariant.Role,
                    fullWidth = true,
                    isLoading = state.isLoading
                )

                Spacer(modifier = Modifier.height(20.dp))

                Row(
                    modifier = Modifier.clickable(onClick = onRegisterClick),
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "New driver? ",
                        style = ExitTypography.Body,
                        color = ExitColors.PineTextMuted
                    )
                    Text(
                        text = "Register",
                        style = ExitTypography.Body.copy(fontWeight = FontWeight.Bold),
                        color = ExitColors.White
                    )
                }
            }
        }
    }
}
