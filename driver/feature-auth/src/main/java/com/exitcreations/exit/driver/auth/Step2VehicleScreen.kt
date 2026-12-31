package com.exitcreations.exit.driver.auth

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
import com.exitcreations.exit.core.designsystem.SegmentedOption
import com.exitcreations.exit.core.designsystem.StepDots

@Composable
fun Step2VehicleScreen(
    uiState: DriverRegistrationUiState,
    onBackClick: () -> Unit,
    onVehicleNumberChanged: (String) -> Unit,
    onLicenseNumberChanged: (String) -> Unit,
    onCapacityChanged: (Int) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    ExitScreenScaffold(
        modifier = modifier,
        statusBarTone = com.exitcreations.exit.core.designsystem.StatusBarTone.Dark,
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
            StepDots(currentStep = 2, totalSteps = 4)

            Spacer(modifier = Modifier.height(12.dp))

            AuthHeader(
                kicker = "STEP 2 OF 4",
                title = "Vehicle &\nlicense.",
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            ExitTextField(
                value = uiState.vehicleNumber,
                onValueChange = onVehicleNumberChanged,
                label = "VEHICLE NUMBER *",
                placeholder = "KL 13 AB 1234",
                error = uiState.vehicleNumberError
            )

            Spacer(modifier = Modifier.height(12.dp))

            ExitTextField(
                value = uiState.licenseNumber,
                onValueChange = onLicenseNumberChanged,
                label = "LICENSE NUMBER *",
                placeholder = "DL-1420110012345",
                error = uiState.licenseNumberError
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "VEHICLE CAPACITY *",
                style = ExitTypography.FieldLabel,
                color = ExitColors.Night
            )

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SegmentedOption(
                    title = "3 PASSENGERS",
                    subtitle = "AUTO RICKSHAW",
                    selected = uiState.capacity == 3,
                    onClick = { onCapacityChanged(3) },
                    modifier = Modifier.weight(1f)
                )

                SegmentedOption(
                    title = "5 PASSENGERS",
                    subtitle = "TAXI / CAR",
                    selected = uiState.capacity == 5,
                    onClick = { onCapacityChanged(5) },
                    modifier = Modifier.weight(1f)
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
                text = "NEXT: DOCUMENTS",
                onClick = onNextClick,
                variant = ButtonVariant.Role,
                fullWidth = true
            )
        }
    }
}
