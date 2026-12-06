package com.exitcreations.exit.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.time.ZoneId

class ExitDateTimeFormatterTest {

    @Test
    fun formatIso_formatsIsoDateToCustomPattern() {
        val iso = "2026-06-12T10:30:00Z"
        val formatted = ExitDateTimeFormatter.formatIso(iso, ZoneId.of("UTC"))
        assertEquals("12/06/2026 · 10:30", formatted)
    }

    @Test
    fun formatIso_handlesOffsetDateTime() {
        val iso = "2026-06-12T16:00:00+05:30"
        val formatted = ExitDateTimeFormatter.formatIso(iso, ZoneId.of("Asia/Kolkata"))
        assertEquals("12/06/2026 · 16:00", formatted)
    }

    @Test
    fun formatIso_blankOrInvalid_returnsFallback() {
        assertEquals("", ExitDateTimeFormatter.formatIso(""))
        assertEquals("invalid-date", ExitDateTimeFormatter.formatIso("invalid-date"))
    }
}
