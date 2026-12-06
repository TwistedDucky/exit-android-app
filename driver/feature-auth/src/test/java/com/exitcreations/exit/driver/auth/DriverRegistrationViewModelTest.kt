package com.exitcreations.exit.driver.auth

import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DistrictDto
import com.exitcreations.exit.core.network.api.StandDto
import com.exitcreations.exit.core.network.api.StateDto
import com.exitcreations.exit.core.testing.FakeAuthRepository
import com.exitcreations.exit.core.testing.FakeFcmTokenManager
import com.exitcreations.exit.core.testing.FakeStandsRepository
import com.exitcreations.exit.core.testing.MainDispatcherRule
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonPrimitive
import kotlinx.serialization.json.buildJsonArray
import kotlinx.serialization.json.buildJsonObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DriverRegistrationViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private lateinit var authRepository: FakeAuthRepository
    private lateinit var standsRepository: FakeStandsRepository
    private lateinit var fcmTokenManager: FakeFcmTokenManager
    private lateinit var viewModel: DriverRegistrationViewModel

    @Before
    fun setup() {
        authRepository = FakeAuthRepository()
        standsRepository = FakeStandsRepository()
        fcmTokenManager = FakeFcmTokenManager()
        viewModel = DriverRegistrationViewModel(authRepository, standsRepository, fcmTokenManager)
    }

    @Test
    fun `step 1 validation fails when required fields are empty`() = runTest {
        viewModel.onFirstNameChanged("")
        viewModel.onPhoneChanged("123")
        viewModel.onPasswordChanged("")

        val valid = viewModel.validateAndGoToStep2()
        assertFalse(valid)

        val state = viewModel.uiState.value
        assertEquals(1, state.currentStep)
        assertEquals("First name is required", state.firstNameError)
        assertEquals("Enter a valid 10-digit number", state.phoneError)
        assertEquals("Password is required", state.passwordError)
    }

    @Test
    fun `step 1 validation passes with valid input`() = runTest {
        viewModel.onFirstNameChanged("John")
        viewModel.onPhoneChanged("9400123456")
        viewModel.onPasswordChanged("secret123")

        val valid = viewModel.validateAndGoToStep2()
        assertTrue(valid)
        assertEquals(2, viewModel.uiState.value.currentStep)
    }

    @Test
    fun `step 2 validation fails when vehicle details are empty`() = runTest {
        viewModel.goToStep(2)
        val valid = viewModel.validateAndGoToStep3()
        assertFalse(valid)

        val state = viewModel.uiState.value
        assertEquals("Vehicle number is required", state.vehicleNumberError)
        assertEquals("License number is required", state.licenseNumberError)
    }

    @Test
    fun `step 3 validation fails when photos missing`() = runTest {
        viewModel.goToStep(3)
        val valid = viewModel.validateAndGoToStep4()
        assertFalse(valid)

        val state = viewModel.uiState.value
        assertEquals("Driver photo is required", state.driverPhotoError)
        assertEquals("License photo is required", state.licensePhotoError)
        assertEquals("Vehicle photo is required", state.vehiclePhotoError)
    }

    @Test
    fun `cascade reset on state and district change`() = runTest {
        standsRepository.getStatesResult = Outcome.Success(listOf(StateDto(1L, "Kerala")))
        standsRepository.getDistrictsResult = Outcome.Success(listOf(DistrictDto(10L, "Kannur")))
        standsRepository.getStandsResult = Outcome.Success(listOf(StandDto(100L, "Kannur Stand", 11.0, 75.0)))

        viewModel.goToStep(4)
        viewModel.loadStates()

        viewModel.selectState(1L)
        assertEquals(1L, viewModel.uiState.value.selectedStateId)
        assertEquals(1, viewModel.uiState.value.districts.size)

        viewModel.selectDistrict(10L)
        assertEquals(10L, viewModel.uiState.value.selectedDistrictId)
        assertEquals(1, viewModel.uiState.value.stands.size)

        // Select state again -> clears district & stand
        viewModel.selectState(1L)
        assertNull(viewModel.uiState.value.selectedDistrictId)
        assertNull(viewModel.uiState.value.selectedStandId)
        assertTrue(viewModel.uiState.value.stands.isEmpty())
    }

    @Test
    fun `submit registration success auto logins`() = runTest {
        authRepository.registerDriverResult = Outcome.Success(Unit)
        authRepository.loginDriverResult = Outcome.Success(Unit)

        viewModel.onFirstNameChanged("John")
        viewModel.onPhoneChanged("9400123456")
        viewModel.onPasswordChanged("pass1234")
        viewModel.validateAndGoToStep2()

        viewModel.onVehicleNumberChanged("KL13AB1234")
        viewModel.onLicenseNumberChanged("DL123456")
        viewModel.onCapacityChanged(3)
        viewModel.validateAndGoToStep3()

        val sampleBytes = "photo".toByteArray()
        viewModel.onDriverPhotoSelected(sampleBytes, "driver.jpg", "10 KB")
        viewModel.onLicensePhotoSelected(sampleBytes, "license.jpg", "10 KB")
        viewModel.onVehiclePhotoSelected(sampleBytes, "vehicle.jpg", "10 KB")
        viewModel.validateAndGoToStep4()

        viewModel.selectStand(100L)
        viewModel.submitRegistration()

        val state = viewModel.uiState.value
        assertTrue(state.isSubmittedAndApprovedOrPending)
        assertFalse(state.isSubmitting)
        assertTrue(fcmTokenManager.uploadTokenCalled)
    }

    @Test
    fun `field error step routing routes back to step owning error`() = runTest {
        authRepository.registerDriverResult = Outcome.Error(
            AppError.Api(
                code = ApiErrorCode.VALIDATION_ERROR,
                message = "Validation failed",
                details = mapOf(
                    "fields" to buildJsonObject {
                        put("vehicle_number", buildJsonArray { add(JsonPrimitive("This field is required.")) })
                    }
                )
            )
        )

        viewModel.onFirstNameChanged("John")
        viewModel.onPhoneChanged("9400123456")
        viewModel.onPasswordChanged("pass1234")
        viewModel.validateAndGoToStep2()

        viewModel.onVehicleNumberChanged("KL13AB1234")
        viewModel.onLicenseNumberChanged("DL123456")
        viewModel.validateAndGoToStep3()

        val sampleBytes = "photo".toByteArray()
        viewModel.onDriverPhotoSelected(sampleBytes, "driver.jpg", "10 KB")
        viewModel.onLicensePhotoSelected(sampleBytes, "license.jpg", "10 KB")
        viewModel.onVehiclePhotoSelected(sampleBytes, "vehicle.jpg", "10 KB")
        viewModel.validateAndGoToStep4()

        viewModel.selectStand(100L)
        viewModel.submitRegistration()

        val state = viewModel.uiState.value
        assertEquals(2, state.currentStep) // Routed back to step 2 for vehicle_number
        assertEquals("This field is required.", state.vehicleNumberError)
    }
}
