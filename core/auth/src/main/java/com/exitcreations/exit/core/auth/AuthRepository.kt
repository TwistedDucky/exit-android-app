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
import javax.inject.Named
import javax.inject.Singleton
import kotlin.coroutines.cancellation.CancellationException

private class DummySessionManager : SessionManager(forTesting = true)

@Singleton
open class AuthRepository private constructor(
    private val api: AuthApi?,
    private val sessionManager: SessionManager?,
    private val firebaseMessaging: FirebaseMessaging?,
    private val json: Json,
    dummy: Int
) {
    @Inject
    constructor(
        @Named("api") api: AuthApi,
        sessionManager: SessionManager,
        firebaseMessaging: FirebaseMessaging,
        json: Json
    ) : this(api as AuthApi?, sessionManager as SessionManager?, firebaseMessaging as FirebaseMessaging?, json, 0)

    protected constructor(forTesting: Boolean) : this(
        java.lang.reflect.Proxy.newProxyInstance(
            AuthApi::class.java.classLoader,
            arrayOf(AuthApi::class.java)
        ) { _, _, _ -> null } as AuthApi,
        DummySessionManager(),
        null,
        Json { ignoreUnknownKeys = true },
        1
    )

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

    open suspend fun loginPassenger(request: LoginRequestDto): Outcome<Unit> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        val sm = sessionManager ?: throw IllegalStateException("SessionManager not provided")
        val response = a.loginPassenger(request)
        sm.createSession(response.access, response.refresh, response.user)
    }

    open suspend fun loginDriver(request: LoginRequestDto): Outcome<Unit> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        val sm = sessionManager ?: throw IllegalStateException("SessionManager not provided")
        val response = a.loginDriver(request)
        sm.createSession(response.access, response.refresh, response.user)
    }

    open suspend fun registerPassenger(request: RegisterPassengerRequestDto): Outcome<RegisterPassengerResponseDto> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        a.registerPassenger(request)
    }

    open suspend fun registerDriver(
        parts: Map<String, RequestBody>,
        driverPhoto: MultipartBody.Part,
        licensePhoto: MultipartBody.Part,
        vehiclePhoto: MultipartBody.Part
    ): Outcome<Unit> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        a.registerDriver(parts, driverPhoto, licensePhoto, vehiclePhoto)
    }

    open suspend fun getProfile(): Outcome<ProfileDto> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        a.getProfile()
    }

    open suspend fun logout(): Outcome<Unit> = runApi {
        val refresh = sessionManager?.getRefreshToken()
        if (refresh != null && api != null) {
            try {
                api.logout(LogoutRequestDto(refresh = refresh))
            } catch (e: Exception) {
                // Best effort
            }
        }
        try {
            firebaseMessaging?.deleteToken()?.await()
        } catch (e: Exception) {
            // Best effort
        }
        sessionManager?.clearTokens()
    }
    
    open suspend fun updateFcm(token: String): Outcome<Unit> = runApi {
        val a = api ?: throw IllegalStateException("AuthApi not provided")
        a.updateFcm(UpdateFcmRequestDto(token))
    }
}
