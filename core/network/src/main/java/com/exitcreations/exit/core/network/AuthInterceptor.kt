package com.exitcreations.exit.core.network

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

class AuthInterceptor(
    private val tokenProvider: TokenProvider
) : Interceptor {
    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val url = request.url
        val requestBuilder = request.newBuilder()

        // Detach Authorization header for MinIO public media requests (port 9000 or /public-media/)
        val isPublicMedia = url.encodedPath.contains("/public-media/") || url.port == 9000
        if (!isPublicMedia) {
            val token = runBlocking { tokenProvider.getAccessToken() }
            if (!token.isNullOrBlank()) {
                requestBuilder.addHeader("Authorization", "Bearer $token")
            }
        }
        return chain.proceed(requestBuilder.build())
    }
}
