package com.exitcreations.exit.core.model

sealed class AppError : Throwable() {
    data class Api(
        val code: ApiErrorCode,
        override val message: String? = null,
        val httpCode: Int? = null,
        val rawCode: String? = null,
        val details: Map<String, kotlinx.serialization.json.JsonElement>? = null
    ) : AppError() {
        val attemptsLeft: Int? get() = details?.get("attempts_left")?.let { if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toIntOrNull() else null }
        val rideId: Long? get() = details?.get("ride_id")?.let { if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toLongOrNull() else null }
        val currentStatus: String? get() = details?.get("current_status")?.let { if (it is kotlinx.serialization.json.JsonPrimitive) it.content else null }
        val fieldErrors: Map<String, List<String>>? get() = details?.get("fields")?.let {
            if (it is kotlinx.serialization.json.JsonObject) {
                it.mapValues { (_, v) ->
                    if (v is kotlinx.serialization.json.JsonArray) v.map { e -> if (e is kotlinx.serialization.json.JsonPrimitive) e.content else "" }
                    else emptyList()
                }
            } else null
        }
        val retryAfterS: Int? get() = details?.get("retry_after")?.let { if (it is kotlinx.serialization.json.JsonPrimitive) it.content.toIntOrNull() else null }
    }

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
