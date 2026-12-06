package com.exitcreations.exit.core.network

import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonElement

@Serializable
data class ErrorEnvelope(
    val error: ErrorDetails
) {
    @Serializable
    data class ErrorDetails(
        val code: String,
        val message: String? = null,
        val details: Map<String, JsonElement>? = null
    )
}
