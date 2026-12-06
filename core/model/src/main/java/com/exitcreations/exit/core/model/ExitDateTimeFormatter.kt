package com.exitcreations.exit.core.model

import java.time.Instant
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

object ExitDateTimeFormatter {
    private val outputFormatter = DateTimeFormatter.ofPattern("dd/MM/yyyy · HH:mm", Locale.US)

    fun formatIso(
        isoString: String?,
        zoneId: ZoneId = ZoneId.of("Asia/Kolkata")
    ): String {
        if (isoString.isNullOrBlank()) return ""
        return try {
            val instant = try {
                OffsetDateTime.parse(isoString).toInstant()
            } catch (_: Exception) {
                Instant.parse(isoString)
            }
            instant.atZone(zoneId).format(outputFormatter)
        } catch (_: Exception) {
            isoString
        }
    }
}
