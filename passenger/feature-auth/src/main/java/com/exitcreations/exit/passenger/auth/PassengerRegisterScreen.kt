package com.exitcreations.exit.passenger.auth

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.exitcreations.exit.core.designsystem.AuthHeader
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTextField
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.PasswordField
import com.exitcreations.exit.core.designsystem.SectionDivider
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.UploadSlot

@Composable
fun PassengerRegisterRoute(
    onBackClick: () -> Unit,
    onRegisterSuccess: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: PassengerRegisterViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.isRegisteredAndLoggedIn) {
        if (uiState.isRegisteredAndLoggedIn) {
            onRegisterSuccess()
        }
    }

    PassengerRegisterScreen(
        uiState = uiState,
        onBackClick = onBackClick,
        onFirstNameChanged = viewModel::onFirstNameChanged,
        onLastNameChanged = viewModel::onLastNameChanged,
        onPhoneChanged = viewModel::onPhoneChanged,
        onPasswordChanged = viewModel::onPasswordChanged,
        onAgeChanged = viewModel::onAgeChanged,
        onSexSelected = viewModel::onSexSelected,
        onRegisterClick = viewModel::register,
        modifier = modifier
    )
}

@Composable
fun PassengerRegisterScreen(
    uiState: PassengerRegisterUiState,
    onBackClick: () -> Unit,
    onFirstNameChanged: (String) -> Unit,
    onLastNameChanged: (String) -> Unit,
    onPhoneChanged: (String) -> Unit,
    onPasswordChanged: (String) -> Unit,
    onAgeChanged: (String) -> Unit,
    onSexSelected: (String?) -> Unit,
    onRegisterClick: () -> Unit,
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
            AuthHeader(
                kicker = "PASSENGER",
                title = "Create\naccount.",
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Photo slot disabled / hidden in v1
            UploadSlot(
                title = "PROFILE PHOTO",
                subtitle = "Photo upload disabled in v1",
                isUploaded = false,
                onClick = {},
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExitTextField(
                value = uiState.firstName,
                onValueChange = onFirstNameChanged,
                label = "FIRST NAME *",
                placeholder = "Anjali",
                error = uiState.firstNameError
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.lastName,
                onValueChange = onLastNameChanged,
                label = "LAST NAME",
                placeholder = "Menon"
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.phone,
                onValueChange = onPhoneChanged,
                label = "PHONE NUMBER *",
                placeholder = "94002 23456",
                error = uiState.phoneError
            )

            Spacer(modifier = Modifier.height(12.dp))

            PasswordField(
                value = uiState.password,
                onValueChange = onPasswordChanged,
                label = "PASSWORD *",
                error = uiState.passwordError
            )

            Spacer(modifier = Modifier.height(16.dp))

            SectionDivider(text = "OPTIONAL PROFILE DETAILS")

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.age,
                onValueChange = onAgeChanged,
                label = "AGE",
                placeholder = "24",
                error = uiState.ageError
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = "SEX",
                style = ExitTypography.FieldLabel,
                color = ExitColors.Night
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "M" to "Male",
                    "F" to "Female",
                    "O" to "Other"
                ).forEach { (code, label) ->
                    val selected = uiState.sex == code
                    val chipBg = if (selected) ExitColors.Night else ExitColors.Chalk
                    val chipTextColor = if (selected) ExitColors.White else ExitColors.Night

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(2.dp))
                            .background(chipBg)
                            .clickable {
                                if (selected) onSexSelected(null) else onSexSelected(code)
                            }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = label.uppercase(),
                            style = ExitTypography.MonoSmall.copy(fontWeight = FontWeight.Bold),
                            color = chipTextColor
                        )
                    }
                }
            }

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
                text = "CREATE ACCOUNT",
                onClick = onRegisterClick,
                variant = ButtonVariant.Acid,
                fullWidth = true,
                isLoading = uiState.isLoading
            )
        }
    }
}
