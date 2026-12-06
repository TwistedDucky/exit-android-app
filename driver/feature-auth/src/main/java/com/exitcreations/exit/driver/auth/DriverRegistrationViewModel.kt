package com.exitcreations.exit.driver.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PhoneFormatter
import com.exitcreations.exit.core.network.api.DistrictDto
import com.exitcreations.exit.core.network.api.LoginRequestDto
import com.exitcreations.exit.core.network.api.StandDto
import com.exitcreations.exit.core.network.api.StateDto
import com.exitcreations.exit.core.push.FcmTokenManager
import com.exitcreations.exit.core.ride.StandsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.toRequestBody
import javax.inject.Inject

data class DocumentFile(
    val fileName: String,
    val sizeFormatted: String,
    val bytes: ByteArray
) {
    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as DocumentFile
        if (fileName != other.fileName) return false
        if (sizeFormatted != other.sizeFormatted) return false
        if (!bytes.contentEquals(other.bytes)) return false
        return true
    }

    override fun hashCode(): Int {
        var result = fileName.hashCode()
        result = 31 * result + sizeFormatted.hashCode()
        result = 31 * result + bytes.contentHashCode()
        return result
    }
}

data class DriverRegistrationUiState(
    val currentStep: Int = 1,

    // Step 1: Personal
    val firstName: String = "",
    val lastName: String = "",
    val phone: String = "",
    val password: String = "",
    val firstNameError: String? = null,
    val phoneError: String? = null,
    val passwordError: String? = null,

    // Step 2: Vehicle
    val vehicleNumber: String = "",
    val licenseNumber: String = "",
    val capacity: Int = 3,
    val vehicleNumberError: String? = null,
    val licenseNumberError: String? = null,

    // Step 3: Documents
    val driverPhoto: DocumentFile? = null,
    val licensePhoto: DocumentFile? = null,
    val vehiclePhoto: DocumentFile? = null,
    val driverPhotoError: String? = null,
    val licensePhotoError: String? = null,
    val vehiclePhotoError: String? = null,

    // Step 4: Stand cascade
    val states: List<StateDto> = emptyList(),
    val isLoadingStates: Boolean = false,
    val selectedStateId: Long? = null,

    val districts: List<DistrictDto> = emptyList(),
    val isLoadingDistricts: Boolean = false,
    val selectedDistrictId: Long? = null,

    val stands: List<StandDto> = emptyList(),
    val isLoadingStands: Boolean = false,
    val selectedStandId: Long? = null,

    val standError: String? = null,

    // Status
    val isSubmitting: Boolean = false,
    val generalError: String? = null,
    val isSubmittedAndApprovedOrPending: Boolean = false,
    val redirectToLoginWithSnackbar: String? = null
)

@HiltViewModel
class DriverRegistrationViewModel @Inject constructor(
    private val authRepository: AuthRepository,
    private val standsRepository: StandsRepository,
    private val fcmTokenManager: FcmTokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(DriverRegistrationUiState())
    val uiState: StateFlow<DriverRegistrationUiState> = _uiState.asStateFlow()

    // ── Step 1 Handlers ────────────────────────────────────────────────────────

    fun onFirstNameChanged(name: String) {
        _uiState.update { it.copy(firstName = name, firstNameError = null, generalError = null) }
    }

    fun onLastNameChanged(name: String) {
        _uiState.update { it.copy(lastName = name, generalError = null) }
    }

    fun onPhoneChanged(phone: String) {
        _uiState.update { it.copy(phone = phone, phoneError = null, generalError = null) }
    }

    fun onPasswordChanged(password: String) {
        _uiState.update { it.copy(password = password, passwordError = null, generalError = null) }
    }

    fun validateAndGoToStep2(): Boolean {
        val current = _uiState.value
        val cleanPhone = PhoneFormatter.toApi(current.phone)

        var hasError = false
        var fnameErr: String? = null
        var phoneErr: String? = null
        var passErr: String? = null

        if (current.firstName.isBlank()) {
            fnameErr = "First name is required"
            hasError = true
        }

        if (cleanPhone.length != 10) {
            phoneErr = "Enter a valid 10-digit number"
            hasError = true
        }

        if (current.password.isBlank()) {
            passErr = "Password is required"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    firstNameError = fnameErr,
                    phoneError = phoneErr,
                    passwordError = passErr
                )
            }
            return false
        }

        _uiState.update { it.copy(currentStep = 2, firstNameError = null, phoneError = null, passwordError = null) }
        return true
    }

    // ── Step 2 Handlers ────────────────────────────────────────────────────────

    fun onVehicleNumberChanged(number: String) {
        _uiState.update { it.copy(vehicleNumber = number.uppercase(), vehicleNumberError = null, generalError = null) }
    }

    fun onLicenseNumberChanged(number: String) {
        _uiState.update { it.copy(licenseNumber = number.uppercase(), licenseNumberError = null, generalError = null) }
    }

    fun onCapacityChanged(capacity: Int) {
        _uiState.update { it.copy(capacity = capacity, generalError = null) }
    }

    fun validateAndGoToStep3(): Boolean {
        val current = _uiState.value

        var hasError = false
        var vehErr: String? = null
        var licErr: String? = null

        if (current.vehicleNumber.isBlank()) {
            vehErr = "Vehicle number is required"
            hasError = true
        }

        if (current.licenseNumber.isBlank()) {
            licErr = "License number is required"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    vehicleNumberError = vehErr,
                    licenseNumberError = licErr
                )
            }
            return false
        }

        _uiState.update { it.copy(currentStep = 3, vehicleNumberError = null, licenseNumberError = null) }
        return true
    }

    // ── Step 3 Handlers ────────────────────────────────────────────────────────

    fun onDriverPhotoSelected(bytes: ByteArray, fileName: String, sizeFormatted: String) {
        _uiState.update {
            it.copy(
                driverPhoto = DocumentFile(fileName, sizeFormatted, bytes),
                driverPhotoError = null,
                generalError = null
            )
        }
    }

    fun onLicensePhotoSelected(bytes: ByteArray, fileName: String, sizeFormatted: String) {
        _uiState.update {
            it.copy(
                licensePhoto = DocumentFile(fileName, sizeFormatted, bytes),
                licensePhotoError = null,
                generalError = null
            )
        }
    }

    fun onVehiclePhotoSelected(bytes: ByteArray, fileName: String, sizeFormatted: String) {
        _uiState.update {
            it.copy(
                vehiclePhoto = DocumentFile(fileName, sizeFormatted, bytes),
                vehiclePhotoError = null,
                generalError = null
            )
        }
    }

    fun validateAndGoToStep4(): Boolean {
        val current = _uiState.value

        var hasError = false
        var dErr: String? = null
        var lErr: String? = null
        var vErr: String? = null

        if (current.driverPhoto == null) {
            dErr = "Driver photo is required"
            hasError = true
        }

        if (current.licensePhoto == null) {
            lErr = "License photo is required"
            hasError = true
        }

        if (current.vehiclePhoto == null) {
            vErr = "Vehicle photo is required"
            hasError = true
        }

        if (hasError) {
            _uiState.update {
                it.copy(
                    driverPhotoError = dErr,
                    licensePhotoError = lErr,
                    vehiclePhotoError = vErr
                )
            }
            return false
        }

        _uiState.update {
            it.copy(
                currentStep = 4,
                driverPhotoError = null,
                licensePhotoError = null,
                vehiclePhotoError = null
            )
        }
        loadStates()
        return true
    }

    // ── Step 4 Handlers ────────────────────────────────────────────────────────

    fun loadStates() {
        if (_uiState.value.states.isNotEmpty() || _uiState.value.isLoadingStates) return

        _uiState.update { it.copy(isLoadingStates = true, generalError = null) }
        viewModelScope.launch {
            when (val result = standsRepository.getStates()) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(states = result.data, isLoadingStates = false) }
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isLoadingStates = false, generalError = "Failed to load states") }
                }
            }
        }
    }

    fun selectState(stateId: Long) {
        _uiState.update {
            it.copy(
                selectedStateId = stateId,
                selectedDistrictId = null,
                districts = emptyList(),
                selectedStandId = null,
                stands = emptyList(),
                standError = null,
                generalError = null
            )
        }
        loadDistricts(stateId)
    }

    private fun loadDistricts(stateId: Long) {
        _uiState.update { it.copy(isLoadingDistricts = true) }
        viewModelScope.launch {
            when (val result = standsRepository.getDistricts(stateId)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(districts = result.data, isLoadingDistricts = false) }
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isLoadingDistricts = false, generalError = "Failed to load districts") }
                }
            }
        }
    }

    fun selectDistrict(districtId: Long) {
        _uiState.update {
            it.copy(
                selectedDistrictId = districtId,
                selectedStandId = null,
                stands = emptyList(),
                standError = null,
                generalError = null
            )
        }
        loadStands(districtId)
    }

    private fun loadStands(districtId: Long) {
        _uiState.update { it.copy(isLoadingStands = true) }
        viewModelScope.launch {
            when (val result = standsRepository.getStands(districtId)) {
                is Outcome.Success -> {
                    _uiState.update { it.copy(stands = result.data, isLoadingStands = false) }
                }
                is Outcome.Error -> {
                    _uiState.update { it.copy(isLoadingStands = false, generalError = "Failed to load stands") }
                }
            }
        }
    }

    fun selectStand(standId: Long) {
        _uiState.update { it.copy(selectedStandId = standId, standError = null, generalError = null) }
    }

    fun goToStep(step: Int) {
        if (step in 1..4) {
            _uiState.update { it.copy(currentStep = step) }
        }
    }

    fun submitRegistration() {
        val current = _uiState.value

        val standId = current.selectedStandId
        if (standId == null) {
            _uiState.update { it.copy(standError = "Please select a home stand") }
            return
        }

        val driverPhoto = current.driverPhoto
        val licensePhoto = current.licensePhoto
        val vehiclePhoto = current.vehiclePhoto

        if (driverPhoto == null || licensePhoto == null || vehiclePhoto == null) {
            _uiState.update { it.copy(currentStep = 3, generalError = "Please upload all required photos") }
            return
        }

        val cleanPhone = PhoneFormatter.toApi(current.phone)

        _uiState.update { it.copy(isSubmitting = true, generalError = null) }

        viewModelScope.launch {
            val textPlainMediaType = "text/plain".toMediaTypeOrNull()

            val parts = mapOf(
                "first_name" to current.firstName.trim().toRequestBody(textPlainMediaType),
                "last_name" to current.lastName.trim().toRequestBody(textPlainMediaType),
                "phone_number" to cleanPhone.toRequestBody(textPlainMediaType),
                "password" to current.password.toRequestBody(textPlainMediaType),
                "vehicle_number" to current.vehicleNumber.trim().uppercase().toRequestBody(textPlainMediaType),
                "license_number" to current.licenseNumber.trim().uppercase().toRequestBody(textPlainMediaType),
                "capacity" to current.capacity.toString().toRequestBody(textPlainMediaType),
                "home_stand" to standId.toString().toRequestBody(textPlainMediaType)
            )

            val imageJpegMediaType = "image/jpeg".toMediaTypeOrNull()

            val driverPhotoPart = MultipartBody.Part.createFormData(
                "driver_photo",
                driverPhoto.fileName,
                driverPhoto.bytes.toRequestBody(imageJpegMediaType)
            )

            val licensePhotoPart = MultipartBody.Part.createFormData(
                "license_photo",
                licensePhoto.fileName,
                licensePhoto.bytes.toRequestBody(imageJpegMediaType)
            )

            val vehiclePhotoPart = MultipartBody.Part.createFormData(
                "vehicle_photo",
                vehiclePhoto.fileName,
                vehiclePhoto.bytes.toRequestBody(imageJpegMediaType)
            )

            val result = authRepository.registerDriver(
                parts = parts,
                driverPhoto = driverPhotoPart,
                licensePhoto = licensePhotoPart,
                vehiclePhoto = vehiclePhotoPart
            )

            when (result) {
                is Outcome.Success -> {
                    // Try auto-login
                    val loginResult = authRepository.loginDriver(
                        LoginRequestDto(
                            phone_number = cleanPhone,
                            password = current.password
                        )
                    )
                    when (loginResult) {
                        is Outcome.Success -> {
                            fcmTokenManager.uploadToken()
                            _uiState.update { it.copy(isSubmitting = false, isSubmittedAndApprovedOrPending = true) }
                        }
                        is Outcome.Error -> {
                            // If auto-login fails (e.g. existing passenger account with different password)
                            _uiState.update {
                                it.copy(
                                    isSubmitting = false,
                                    redirectToLoginWithSnackbar = "Application submitted. Log in to check status."
                                )
                            }
                        }
                    }
                }
                is Outcome.Error -> {
                    val appErr = result.error
                    _uiState.update { state ->
                        if (appErr is AppError.Api && appErr.code == ApiErrorCode.VALIDATION_ERROR) {
                            val fields = appErr.fieldErrors ?: emptyMap()

                            // Check step 1 fields
                            val fnameErr = fields["first_name"]?.firstOrNull()
                            val phoneErr = fields["phone_number"]?.firstOrNull()
                            val passErr = fields["password"]?.firstOrNull()

                            val vehErr = fields["vehicle_number"]?.firstOrNull()
                            val licErr = fields["license_number"]?.firstOrNull()

                            val dErr = fields["driver_photo"]?.firstOrNull()
                            val lErr = fields["license_photo"]?.firstOrNull()
                            val vErr = fields["vehicle_photo"]?.firstOrNull()

                            val standErr = fields["home_stand"]?.firstOrNull()

                            val targetStep = when {
                                fnameErr != null || phoneErr != null || passErr != null -> 1
                                vehErr != null || licErr != null -> 2
                                dErr != null || lErr != null || vErr != null -> 3
                                else -> 4
                            }

                            state.copy(
                                isSubmitting = false,
                                currentStep = targetStep,
                                firstNameError = fnameErr,
                                phoneError = phoneErr,
                                passwordError = passErr,
                                vehicleNumberError = vehErr,
                                licenseNumberError = licErr,
                                driverPhotoError = dErr,
                                licensePhotoError = lErr,
                                vehiclePhotoError = vErr,
                                standError = standErr,
                                generalError = appErr.message
                            )
                        } else {
                            state.copy(
                                isSubmitting = false,
                                generalError = appErr.message
                            )
                        }
                    }
                }
            }
        }
    }
}
