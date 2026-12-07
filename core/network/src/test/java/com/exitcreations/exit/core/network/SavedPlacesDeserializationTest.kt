package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.api.SavedPlacesResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SavedPlacesDeserializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun deserializeSavedPlacesPayloadWithoutDistanceFieldAndIntegerOrDecimalRatings() {
        val payload = """
            {
              "places": [
                {
                  "uuid": "d4b86dbf-9a38-408a-a804-6b1450a87b38",
                  "name": "CODE N CURRY",
                  "category": "RESTAURANT",
                  "thumbnail": "http://media.example.test:9000/public-media/tourism/thumbnails/img.png",
                  "average_rating": 0
                },
                {
                  "uuid": "e5c97ecf-8b49-519b-b905-7c2561b98c49",
                  "name": "PAITHALMALA",
                  "category": "TOURIST_SPOT",
                  "thumbnail": null,
                  "average_rating": 5
                },
                {
                  "uuid": "f6da8fdf-9c50-620c-ca16-8d3672ca9d50",
                  "name": "THE LOCAL TABLE",
                  "category": "RESTAURANT",
                  "thumbnail": "http://media.example.test:9000/public-media/tourism/thumbnails/img2.png",
                  "average_rating": 4.5
                }
              ]
            }
        """.trimIndent()

        val dto = json.decodeFromString<SavedPlacesResponseDto>(payload)

        assertEquals(3, dto.places.size)

        val item1 = dto.places[0]
        assertEquals("d4b86dbf-9a38-408a-a804-6b1450a87b38", item1.uuid)
        assertEquals("CODE N CURRY", item1.name)
        assertEquals(0.0, item1.average_rating, 0.001)
        assertNull(item1.distance)

        val item2 = dto.places[1]
        assertEquals("PAITHALMALA", item2.name)
        assertEquals(5.0, item2.average_rating, 0.001)
        assertNull(item2.distance)

        val item3 = dto.places[2]
        assertEquals("THE LOCAL TABLE", item3.name)
        assertEquals(4.5, item3.average_rating, 0.001)
        assertNull(item3.distance)
    }

    @Test
    fun deserializeEmptySavedPlacesPayload() {
        val payload = """{"places": []}"""
        val dto = json.decodeFromString<SavedPlacesResponseDto>(payload)
        assertEquals(0, dto.places.size)
    }
}
