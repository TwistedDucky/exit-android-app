package com.exitcreations.exit.core.auth

import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.AuthApi
import com.exitcreations.exit.core.network.api.LoginRequestDto
import com.exitcreations.exit.core.network.api.LogoutRequestDto
import com.exitcreations.exit.core.network.api.ProfileDto
import com.exitcreations.exit.core.network.api.RegisterPassengerRequestDto
import com.exitcreations.exit.core.network.api.RegisterPassengerResponseDto
import com.exitcreations.exit.core.network.api.UpdateFcmRequestDto
import com.exitcreations.exit.core.network.safeApiCall
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.tasks.await
import kotlinx.serialization.json.Json
import okhttp3.MultipartBody
import okhttp3.RequestBody
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

@Singleton
class AuthRepository @Inject constructor(
    private val api: AuthApi,
    private val sessionManager: SessionManager,
    private val firebaseMessaging: FirebaseMessaging,
    private val json: Json
) {
    private suspend fun <T> runApi(block: suspend () -> T): Outcome<T> {
        return try {
            Outcome.Success(safeApiCall(json) { block() })
        } catch (e: AppError) {
            Outcome.Error(e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Outcome.Error(AppError.Unknown(cause = e))
        }
    }

    suspend fun loginPassenger(request: LoginRequestDto): Outcome<Unit> = runApi {
        val response = api.loginPassenger(request)
        sessionManager.createSession(response.access, response.refresh, response.user)
    }

    suspend fun loginDriver(request: LoginRequestDto): Outcome<Unit> = runApi {
        val response = api.loginDriver(request)
        sessionManager.createSession(response.access, response.refresh, response.user)
    }

    suspend fun registerPassenger(request: RegisterPassengerRequestDto): Outcome<RegisterPassengerResponseDto> = runApi {
        api.registerPassenger(request)
    }

    suspend fun registerDriver(
        parts: Map<String, RequestBody>,
        driverPhoto: MultipartBody.Part,
        licensePhoto: MultipartBody.Part,
        vehiclePhoto: MultipartBody.Part
    ): Outcome<Unit> = runApi {
        api.registerDriver(parts, driverPhoto, licensePhoto, vehiclePhoto)
    }

    suspend fun getProfile(): Outcome<ProfileDto> = runApi {
        api.getProfile()
    }

    suspend fun logout(): Outcome<Unit> = runApi {
        val refresh = sessionManager.getRefreshToken()
        if (refresh != null) {
            try {
                api.logout(LogoutRequestDto(refresh = refresh))
            } catch (e: Exception) {
                // Best effort
            }
        }
        try {
            firebaseMessaging.deleteToken().await()
        } catch (e: Exception) {
            // Best effort
        }
        sessionManager.clearTokens()
    }
    
    suspend fun updateFcm(token: String): Outcome<Unit> = runApi {
        api.updateFcm(UpdateFcmRequestDto(token))
    }
}
