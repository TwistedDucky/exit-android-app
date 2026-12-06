package com.exitcreations.exit.core.network

import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertEquals
import org.junit.Test

class ErrorEnvelopeParserTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `parse ACTIVE_RIDE_EXISTS`() {
        val payload = """
            { "error": { "code": "ACTIVE_RIDE_EXISTS", "message": "You already have an active ride.", "details": { "ride_id": 42 } } }
        """.trimIndent()
        
        val parsed = json.decodeFromString<ErrorEnvelope>(payload)
        assertEquals("ACTIVE_RIDE_EXISTS", parsed.error.code)
        assertEquals("You already have an active ride.", parsed.error.message)
    }

    @Test
    fun `parse VALIDATION_ERROR with fields`() {
        val payload = """
            {
              "error": {
                "code": "VALIDATION_ERROR",
                "message": "Please check the highlighted fields.",
                "details": {
                  "fields": {
                    "password": [
                      "This field is required."
                    ]
                  }
                }
              }
            }
        """.trimIndent()
        
        val parsed = json.decodeFromString<ErrorEnvelope>(payload)
        assertEquals("VALIDATION_ERROR", parsed.error.code)
    }
}
