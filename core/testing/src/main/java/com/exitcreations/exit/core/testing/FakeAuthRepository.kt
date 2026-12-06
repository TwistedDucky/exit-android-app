package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.LoginRequestDto

class FakeAuthRepository : AuthRepository(forTesting = true) {
    var loginPassengerResult: Outcome<Unit> = Outcome.Success(Unit)
    var loginDriverResult: Outcome<Unit> = Outcome.Success(Unit)
    var registerPassengerResult: Outcome<com.exitcreations.exit.core.network.api.RegisterPassengerResponseDto> = Outcome.Success(
        com.exitcreations.exit.core.network.api.RegisterPassengerResponseDto("Success", "9796532850")
    )
    var registerDriverResult: Outcome<Unit> = Outcome.Success(Unit)
    var getProfileResult: Outcome<com.exitcreations.exit.core.network.api.ProfileDto> = Outcome.Success(
        com.exitcreations.exit.core.network.api.ProfileDto("Test", "User", "9796532850", 25, "M")
    )
    var logoutResult: Outcome<Unit> = Outcome.Success(Unit)
    var updateFcmResult: Outcome<Unit> = Outcome.Success(Unit)

    var lastRegisterPassengerRequest: com.exitcreations.exit.core.network.api.RegisterPassengerRequestDto? = null
    var lastLoginPassengerRequest: LoginRequestDto? = null
    var lastLoginDriverRequest: LoginRequestDto? = null
    var lastFcmToken: String? = null
    var logoutCalled: Boolean = false

    override suspend fun registerPassenger(request: com.exitcreations.exit.core.network.api.RegisterPassengerRequestDto): Outcome<com.exitcreations.exit.core.network.api.RegisterPassengerResponseDto> {
        lastRegisterPassengerRequest = request
        return registerPassengerResult
    }

    override suspend fun registerDriver(
        parts: Map<String, okhttp3.RequestBody>,
        driverPhoto: okhttp3.MultipartBody.Part,
        licensePhoto: okhttp3.MultipartBody.Part,
        vehiclePhoto: okhttp3.MultipartBody.Part
    ): Outcome<Unit> {
        return registerDriverResult
    }

    override suspend fun getProfile(): Outcome<com.exitcreations.exit.core.network.api.ProfileDto> {
        return getProfileResult
    }

    override suspend fun loginPassenger(request: LoginRequestDto): Outcome<Unit> {
        lastLoginPassengerRequest = request
        return loginPassengerResult
    }

    override suspend fun loginDriver(request: LoginRequestDto): Outcome<Unit> {
        lastLoginDriverRequest = request
        return loginDriverResult
    }

    override suspend fun logout(): Outcome<Unit> {
        logoutCalled = true
        return logoutResult
    }

    override suspend fun updateFcm(token: String): Outcome<Unit> {
        lastFcmToken = token
        return updateFcmResult
    }
}
