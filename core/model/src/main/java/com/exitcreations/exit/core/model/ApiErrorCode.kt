package com.exitcreations.exit.core.model

enum class ApiErrorCode {
    VALIDATION_ERROR,
    INVALID_CREDENTIALS,
    NO_DRIVER_ACCOUNT,
    NO_PASSENGER_ACCOUNT,
    TOKEN_EXPIRED,
    TOKEN_INVALID,
    REFRESH_TOKEN_INVALID,
    AUTHENTICATION_REQUIRED,
    PERMISSION_DENIED,
    NOT_YOUR_RIDE,
    RIDE_NOT_FOUND,
    INVALID_STATE,
    REQUEST_EXPIRED,
    ACTIVE_RIDE_EXISTS,
    ESTIMATE_EXPIRED,
    NO_DRIVERS_AVAILABLE,
    DISPATCH_UNAVAILABLE,
    QUEUE_UNAVAILABLE,
    RIDE_SERVICE_UNAVAILABLE,
    ROUTING_UNAVAILABLE,
    FARE_CONFIG_UNAVAILABLE,
    GEOMETRY_UNAVAILABLE,
    WRONG_OTP,
    OTP_LOCKED,
    NOT_INSIDE_STAND,
    NOT_IN_QUEUE,
    ALREADY_RATED,
    RATE_LIMITED,
    UNKNOWN;

    companion object {
        fun fromString(code: String?): ApiErrorCode {
            if (code == null) return UNKNOWN
            return entries.firstOrNull { it.name.equals(code, ignoreCase = true) } ?: UNKNOWN
        }
    }
}
