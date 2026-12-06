package com.exitcreations.exit.core.model

data class ErrorUiModel(
    val title: String,
    val message: String,
    val code: String? = null,
    val canRetry: Boolean = true,
    val actionText: String? = "RETRY"
)

object ErrorUi {
    fun from(error: AppError): ErrorUiModel {
        return when (error) {
            is AppError.Api -> {
                val msg = error.message ?: defaultApiMessage(error.code)
                ErrorUiModel(
                    title = "Error",
                    message = msg,
                    code = error.rawCode ?: error.code.name,
                    canRetry = isRetryable(error.code),
                    actionText = if (isRetryable(error.code)) "RETRY" else null
                )
            }
            is AppError.Network -> ErrorUiModel(
                title = "No Connection",
                message = error.message ?: "Unable to connect to service. Please check your internet connection.",
                code = "NETWORK_ERROR",
                canRetry = true,
                actionText = "RETRY"
            )
            is AppError.SessionExpired -> ErrorUiModel(
                title = "Session Expired",
                message = error.message ?: "Your session has expired. Please log in again.",
                code = "SESSION_EXPIRED",
                canRetry = false,
                actionText = "LOG IN"
            )
            is AppError.Unknown -> ErrorUiModel(
                title = "Unexpected Error",
                message = error.message ?: "Something went wrong. Please try again.",
                code = "UNKNOWN_ERROR",
                canRetry = true,
                actionText = "RETRY"
            )
        }
    }

    private fun defaultApiMessage(code: ApiErrorCode): String = when (code) {
        ApiErrorCode.INVALID_CREDENTIALS -> "Invalid phone number or password."
        ApiErrorCode.NO_DRIVERS_AVAILABLE -> "No drivers are currently available nearby."
        ApiErrorCode.WRONG_OTP -> "Incorrect code entered."
        ApiErrorCode.OTP_LOCKED -> "Too many failed attempts. Code verification locked."
        ApiErrorCode.NOT_INSIDE_STAND -> "You must be inside your home stand to go online."
        else -> "Request failed. Please try again."
    }

    private fun isRetryable(code: ApiErrorCode): Boolean = when (code) {
        ApiErrorCode.INVALID_CREDENTIALS,
        ApiErrorCode.NO_DRIVER_ACCOUNT,
        ApiErrorCode.NO_PASSENGER_ACCOUNT,
        ApiErrorCode.OTP_LOCKED,
        ApiErrorCode.ALREADY_RATED -> false
        else -> true
    }
}
