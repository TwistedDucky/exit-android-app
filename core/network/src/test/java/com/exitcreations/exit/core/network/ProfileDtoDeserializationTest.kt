package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.api.ProfileDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class ProfileDtoDeserializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun `deserialize full profile payload`() {
        val payload = """
            {
              "first_name": "Test",
              "last_name": "User",
              "phone_number": "9796532850",
              "age": 25,
              "sex": "M",
              "profile_photo": "https://example.com/photo.jpg"
            }
        """.trimIndent()

        val dto = json.decodeFromString<ProfileDto>(payload)

        assertEquals("Test", dto.first_name)
        assertEquals("User", dto.last_name)
        assertEquals("9796532850", dto.phone_number)
        assertEquals(25, dto.age)
        assertEquals("M", dto.sex)
        assertEquals("https://example.com/photo.jpg", dto.profile_photo)
    }

    @Test
    fun `deserialize profile payload with null optional fields`() {
        val payload = """
            {
              "first_name": "Test",
              "last_name": null,
              "phone_number": "9796532850",
              "age": null,
              "sex": null,
              "profile_photo": null
            }
        """.trimIndent()

        val dto = json.decodeFromString<ProfileDto>(payload)

        assertEquals("Test", dto.first_name)
        assertNull(dto.last_name)
        assertEquals("9796532850", dto.phone_number)
        assertNull(dto.age)
        assertNull(dto.sex)
        assertNull(dto.profile_photo)
    }

    @Test
    fun `deserialize profile payload with missing optional keys`() {
        val payload = """
            {
              "first_name": "Test",
              "phone_number": "9796532850"
            }
        """.trimIndent()

        val dto = json.decodeFromString<ProfileDto>(payload)

        assertEquals("Test", dto.first_name)
        assertNull(dto.last_name)
        assertEquals("9796532850", dto.phone_number)
        assertNull(dto.age)
        assertNull(dto.sex)
        assertNull(dto.profile_photo)
    }
}
