package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.dto.TokenRefreshRequestDto
import com.exitcreations.exit.core.network.dto.TokenRefreshResponseDto
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import okhttp3.Authenticator
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import okhttp3.Response
import okhttp3.Route
import timber.log.Timber

class TokenAuthenticator(
    private val tokenProvider: TokenProvider,
    private val bareOkHttpClient: dagger.Lazy<OkHttpClient>,
    private val json: Json
) : Authenticator {

    override fun authenticate(route: Route?, response: Response): Request? {
        if (response.request.header("X-Retried") != null) {
            return null // Already retried
        }

        val bodyString = response.peekBody(Long.MAX_VALUE).string()
        var isTokenExpired = false
        var isTokenInvalid = false

        try {
            val errorEnvelope = json.decodeFromString<ErrorEnvelope>(bodyString)
            val code = errorEnvelope.error.code
            if (code == "TOKEN_EXPIRED") isTokenExpired = true
            if (code == "TOKEN_INVALID" || code == "AUTHENTICATION_REQUIRED" || code == "REFRESH_TOKEN_INVALID") isTokenInvalid = true
        } catch (e: Exception) {
            // Ignored, just 401
        }

        if (isTokenInvalid) {
            runBlocking { tokenProvider.clearTokens() }
            return null
        }

        if (!isTokenExpired) {
            return null
        }

        return synchronized(this) {
            val currentToken = runBlocking { tokenProvider.getAccessToken() }
            val requestToken = response.request.header("Authorization")?.removePrefix("Bearer ")?.trim()

            // Token changed during another thread's refresh
            if (requestToken != null && currentToken != null && requestToken != currentToken) {
                return@synchronized response.request.newBuilder()
                    .header("Authorization", "Bearer $currentToken")
                    .header("X-Retried", "1")
                    .build()
            }

            val refresh = runBlocking { tokenProvider.getRefreshToken() }
            if (refresh == null) {
                runBlocking { tokenProvider.clearTokens() }
                return@synchronized null
            }

            try {
                val refreshRequestDto = TokenRefreshRequestDto(refresh)
                val requestBody = json.encodeToString(TokenRefreshRequestDto.serializer(), refreshRequestDto)
                    .toRequestBody("application/json".toMediaType())

                val refreshCall = Request.Builder()
                    .url(AppConfig.apiBaseUrl + "users/token/refresh/")
                    .post(requestBody)
                    .build()

                val refreshResponse = bareOkHttpClient.get().newCall(refreshCall).execute()

                if (refreshResponse.isSuccessful) {
                    val resBody = refreshResponse.body?.string()
                    if (resBody != null) {
                        val tokenResponse = json.decodeFromString<TokenRefreshResponseDto>(resBody)
                        runBlocking { tokenProvider.saveTokens(tokenResponse.access, refresh) }
                        return@synchronized response.request.newBuilder()
                            .header("Authorization", "Bearer ${tokenResponse.access}")
                            .header("X-Retried", "1")
                            .build()
                    }
                } else {
                    runBlocking { tokenProvider.clearTokens() }
                    return@synchronized null
                }
            } catch (e: Exception) {
                Timber.e(e, "Failed to refresh token")
                runBlocking { tokenProvider.clearTokens() }
                return@synchronized null
            }
            null
        }
    }
}
