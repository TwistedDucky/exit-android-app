package com.exitcreations.exit.core.model

sealed class AppError : Throwable() {
    data class Api(
        val code: ApiErrorCode,
        override val message: String? = null,
        val httpCode: Int? = null,
        val rawCode: String? = null
    ) : AppError()

    data class Network(
        override val cause: Throwable? = null,
        override val message: String? = "Network error. Please check your connection."
    ) : AppError()

    data class SessionExpired(
        override val message: String? = "Session expired. Please log in again."
    ) : AppError()

    data class Unknown(
        override val cause: Throwable? = null,
        override val message: String? = "An unexpected error occurred."
    ) : AppError()
}
