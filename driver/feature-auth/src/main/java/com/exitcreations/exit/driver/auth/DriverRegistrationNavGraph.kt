package com.exitcreations.exit.driver.auth

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

fun NavGraphBuilder.driverRegistrationNavGraph(
    rootNavController: NavHostController,
    onRegistrationCompletePending: () -> Unit,
    onRegistrationCompleteLoginWithSnackbar: (String) -> Unit,
    onBackFromStep1: () -> Unit
) {
    composable<DriverRegistrationGraphRoute> { backStackEntry ->
        val nestedNavController = rememberNavController()
        val viewModel: DriverRegistrationViewModel = hiltViewModel(backStackEntry)
        val uiState by viewModel.uiState.collectAsStateWithLifecycle()

        LaunchedEffect(uiState.isSubmittedAndApprovedOrPending) {
            if (uiState.isSubmittedAndApprovedOrPending) {
                onRegistrationCompletePending()
            }
        }

        LaunchedEffect(uiState.redirectToLoginWithSnackbar) {
            val msg = uiState.redirectToLoginWithSnackbar
            if (msg != null) {
                onRegistrationCompleteLoginWithSnackbar(msg)
            }
        }

        NavHost(
            navController = nestedNavController,
            startDestination = Step1PersonalRoute
        ) {
            composable<Step1PersonalRoute> {
                Step1PersonalScreen(
                    uiState = uiState,
                    onBackClick = onBackFromStep1,
                    onFirstNameChanged = viewModel::onFirstNameChanged,
                    onLastNameChanged = viewModel::onLastNameChanged,
                    onPhoneChanged = viewModel::onPhoneChanged,
                    onPasswordChanged = viewModel::onPasswordChanged,
                    onNextClick = {
                        if (viewModel.validateAndGoToStep2()) {
                            nestedNavController.navigate(Step2VehicleRoute)
                        }
                    }
                )
            }

            composable<Step2VehicleRoute> {
                Step2VehicleScreen(
                    uiState = uiState,
                    onBackClick = {
                        viewModel.goToStep(1)
                        nestedNavController.popBackStack()
                    },
                    onVehicleNumberChanged = viewModel::onVehicleNumberChanged,
                    onLicenseNumberChanged = viewModel::onLicenseNumberChanged,
                    onCapacityChanged = viewModel::onCapacityChanged,
                    onNextClick = {
                        if (viewModel.validateAndGoToStep3()) {
                            nestedNavController.navigate(Step3DocumentsRoute)
                        }
                    }
                )
            }

            composable<Step3DocumentsRoute> {
                Step3DocumentsScreen(
                    uiState = uiState,
                    onBackClick = {
                        viewModel.goToStep(2)
                        nestedNavController.popBackStack()
                    },
                    onDriverPhotoSelected = viewModel::onDriverPhotoSelected,
                    onLicensePhotoSelected = viewModel::onLicensePhotoSelected,
                    onVehiclePhotoSelected = viewModel::onVehiclePhotoSelected,
                    onNextClick = {
                        if (viewModel.validateAndGoToStep4()) {
                            nestedNavController.navigate(Step4StandRoute)
                        }
                    }
                )
            }

            composable<Step4StandRoute> {
                Step4StandScreen(
                    uiState = uiState,
                    onBackClick = {
                        viewModel.goToStep(3)
                        nestedNavController.popBackStack()
                    },
                    onSelectState = viewModel::selectState,
                    onSelectDistrict = viewModel::selectDistrict,
                    onSelectStand = viewModel::selectStand,
                    onSubmitClick = viewModel::submitRegistration
                )
            }
        }
    }
}
