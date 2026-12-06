package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.auth.AuthRepository
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.LoginRequestDto

class FakeAuthRepository : AuthRepository(forTesting = true) {
    var loginPassengerResult: Outcome<Unit> = Outcome.Success(Unit)
    var loginDriverResult: Outcome<Unit> = Outcome.Success(Unit)
    var logoutResult: Outcome<Unit> = Outcome.Success(Unit)
    var updateFcmResult: Outcome<Unit> = Outcome.Success(Unit)

    var lastLoginPassengerRequest: LoginRequestDto? = null
    var lastLoginDriverRequest: LoginRequestDto? = null
    var lastFcmToken: String? = null
    var logoutCalled: Boolean = false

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
