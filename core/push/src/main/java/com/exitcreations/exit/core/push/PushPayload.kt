package com.exitcreations.exit.core.push

data class PushPayload(
    val type: String?,
    val rideId: String?,
    val expiresInS: Int?
) {
    companion object {
        fun fromMap(data: Map<String, String>): PushPayload {
            return PushPayload(
                type = data["type"],
                rideId = data["ride_id"],
                expiresInS = data["expires_in_s"]?.toIntOrNull()
            )
        }
    }
}
