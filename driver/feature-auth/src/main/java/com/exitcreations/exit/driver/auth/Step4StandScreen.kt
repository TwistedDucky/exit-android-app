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
import com.exitcreations.exit.core.designsystem.ExitSelect
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.StepDots

@Composable
fun Step4StandScreen(
    uiState: DriverRegistrationUiState,
    onBackClick: () -> Unit,
    onSelectState: (Long) -> Unit,
    onSelectDistrict: (Long) -> Unit,
    onSelectStand: (Long) -> Unit,
    onSubmitClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val selectedStateName = uiState.states.find { it.id == uiState.selectedStateId }?.name ?: ""
    val selectedDistrictName = uiState.districts.find { it.id == uiState.selectedDistrictId }?.name ?: ""
    val selectedStandName = uiState.stands.find { it.id == uiState.selectedStandId }?.name ?: ""

    val canSubmit = uiState.selectedStateId != null &&
            uiState.selectedDistrictId != null &&
            uiState.selectedStandId != null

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
            StepDots(currentStep = 4, totalSteps = 4)

            Spacer(modifier = Modifier.height(12.dp))

            AuthHeader(
                kicker = "STEP 4 OF 4",
                title = "Home\nstand.",
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // State select
            ExitSelect(
                selectedText = selectedStateName,
                options = uiState.states.map { it.name },
                onOptionSelected = { name ->
                    uiState.states.find { it.name == name }?.let { onSelectState(it.id) }
                },
                label = "STATE *",
                placeholder = if (uiState.isLoadingStates) "Loading states..." else "Select State"
            )

            Spacer(modifier = Modifier.height(12.dp))

            // District select (disabled until state chosen)
            ExitSelect(
                selectedText = selectedDistrictName,
                options = if (uiState.selectedStateId != null) uiState.districts.map { it.name } else emptyList(),
                onOptionSelected = { name ->
                    uiState.districts.find { it.name == name }?.let { onSelectDistrict(it.id) }
                },
                label = "DISTRICT *",
                placeholder = when {
                    uiState.selectedStateId == null -> "Select state first"
                    uiState.isLoadingDistricts -> "Loading districts..."
                    else -> "Select District"
                }
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Stand select (disabled until district chosen)
            ExitSelect(
                selectedText = selectedStandName,
                options = if (uiState.selectedDistrictId != null) uiState.stands.map { it.name } else emptyList(),
                onOptionSelected = { name ->
                    uiState.stands.find { it.name == name }?.let { onSelectStand(it.id) }
                },
                label = "HOME STAND *",
                placeholder = when {
                    uiState.selectedDistrictId == null -> "Select district first"
                    uiState.isLoadingStands -> "Loading stands..."
                    else -> "Select Stand"
                }
            )

            if (uiState.standError != null) {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = uiState.standError,
                    style = ExitTypography.SansRegular,
                    color = ExitColors.Danger
                )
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
                text = "COMPLETE REGISTRATION",
                onClick = onSubmitClick,
                variant = ButtonVariant.Role,
                enabled = canSubmit && !uiState.isSubmitting,
                isLoading = uiState.isSubmitting,
                fullWidth = true
            )
        }
    }
}
