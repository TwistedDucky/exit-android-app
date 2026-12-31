package com.exitcreations.exit.driver.auth

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.exitcreations.exit.core.designsystem.AuthHeader
import com.exitcreations.exit.core.designsystem.BackButton
import com.exitcreations.exit.core.designsystem.ButtonVariant
import com.exitcreations.exit.core.designsystem.ExitButton
import com.exitcreations.exit.core.designsystem.ExitColors
import com.exitcreations.exit.core.designsystem.ExitScreenScaffold
import com.exitcreations.exit.core.designsystem.ExitTypography
import com.exitcreations.exit.core.designsystem.StatusBarTone
import com.exitcreations.exit.core.designsystem.StepDots
import com.exitcreations.exit.core.designsystem.UploadSlot

private enum class ActiveDocSlot {
    DRIVER,
    LICENSE,
    VEHICLE
}

@Composable
fun Step3DocumentsScreen(
    uiState: DriverRegistrationUiState,
    onBackClick: () -> Unit,
    onDriverPhotoSelected: (ByteArray, String, String) -> Unit,
    onLicensePhotoSelected: (ByteArray, String, String) -> Unit,
    onVehiclePhotoSelected: (ByteArray, String, String) -> Unit,
    onNextClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeSlot by remember { mutableStateOf<ActiveDocSlot?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val compressedBytes = ImageCompressor.compressUri(context, uri)
            if (compressedBytes != null) {
                val fileName = when (activeSlot) {
                    ActiveDocSlot.DRIVER -> "driver_photo.jpg"
                    ActiveDocSlot.LICENSE -> "license_photo.jpg"
                    ActiveDocSlot.VEHICLE -> "vehicle_photo.jpg"
                    null -> "photo.jpg"
                }
                val formattedSize = "UPLOADED · ${ImageCompressor.formatFileSize(compressedBytes.size.toLong())}"

                when (activeSlot) {
                    ActiveDocSlot.DRIVER -> onDriverPhotoSelected(compressedBytes, fileName, formattedSize)
                    ActiveDocSlot.LICENSE -> onLicensePhotoSelected(compressedBytes, fileName, formattedSize)
                    ActiveDocSlot.VEHICLE -> onVehiclePhotoSelected(compressedBytes, fileName, formattedSize)
                    null -> {}
                }
            }
        }
    }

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
            StepDots(currentStep = 3, totalSteps = 4)

            Spacer(modifier = Modifier.height(12.dp))

            AuthHeader(
                kicker = "STEP 3 OF 4",
                title = "Required\ndocuments.",
                dark = false
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Driver Photo
            UploadSlot(
                title = "DRIVER PHOTO *",
                subtitle = uiState.driverPhoto?.sizeFormatted ?: (uiState.driverPhotoError ?: "Tap to upload profile photo"),
                isUploaded = uiState.driverPhoto != null,
                onClick = {
                    activeSlot = ActiveDocSlot.DRIVER
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // License Photo
            UploadSlot(
                title = "DRIVING LICENSE *",
                subtitle = uiState.licensePhoto?.sizeFormatted ?: (uiState.licensePhotoError ?: "Tap to upload front photo"),
                isUploaded = uiState.licensePhoto != null,
                onClick = {
                    activeSlot = ActiveDocSlot.LICENSE
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Vehicle Photo
            UploadSlot(
                title = "VEHICLE PHOTO *",
                subtitle = uiState.vehiclePhoto?.sizeFormatted ?: (uiState.vehiclePhotoError ?: "Tap to upload vehicle photo"),
                isUploaded = uiState.vehiclePhoto != null,
                onClick = {
                    activeSlot = ActiveDocSlot.VEHICLE
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                },
                modifier = Modifier.fillMaxWidth()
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
                text = "NEXT: HOME STAND",
                onClick = onNextClick,
                variant = ButtonVariant.Role,
                fullWidth = true
            )
        }
    }
}
