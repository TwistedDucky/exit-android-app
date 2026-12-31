package com.exitcreations.exit.driver.auth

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
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.designsystem.AuthHeader
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTextField
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.PasswordField
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.StepDots

@Composable
fun Step1PersonalScreen(
    uiState: DriverRegistrationUiState,
    onBackClick: () -> Unit,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExitScreenScaffold(
        modifier = modifier,
        statusBarTone = StatusBarTone.Dark,
        topBar = {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(ExitColors.Night)
                    .padding(start = 8.dp, top = 8.dp)
            ) {
                BackButton(
                    onClick = onBackClick,
                    dark = true
                )
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(ExitColors.White)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(18.dp)
        ) {
            StepDots(currentStep = 1, totalSteps = 4)

            Spacer(modifier = Modifier.height(12.dp))

            AuthHeader(
                kicker = "STEP 1 OF 4",
                title = "Personal\ndetails.",
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExitTextField(
                value = uiState.firstName,
                onValueChange = onFirstNameChanged,
                label = "FIRST NAME *",
                placeholder = "John",
                error = uiState.firstNameError
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.lastName,
                onValueChange = onLastNameChanged,
                label = "LAST NAME",
                placeholder = "Doe"
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.phone,
                onValueChange = onPhoneChanged,
                label = "PHONE NUMBER *",
                placeholder = "94001 23456",
                error = uiState.phoneError
            )

            Spacer(modifier = Modifier.height(12.dp))

            PasswordField(
                value = uiState.password,
                onValueChange = onPasswordChanged,
                label = "PASSWORD *",
                error = uiState.passwordError
            )

            if (uiState.generalError != null) {
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = uiState.generalError,
                    style = ExitTypography.SansRegular,
                    color = ExitColors.Danger
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            ExitButton(
                text = "NEXT: VEHICLE",
                onClick = onNextClick,
                variant = ButtonVariant.Role,
                fullWidth = true
            )
        }
    }
}
