package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.api.HistoryResponseDto
import com.exitcreations.exit.core.network.api.PlacesResponseDto
import com.exitcreations.exit.core.network.api.RatingsResponseDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class PaginationDtoDeserializationTest {
    private val json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Test
    fun deserializePlacesPaginationPayload() {
        val payload = """
            {
              "places": [
                {
                  "uuid": "33c7bb4e-6294-49ed-ad60-aa64119c2675",
                  "name": "VIBE NEST",
                  "category": "RESTAURANT",
                  "thumbnail": "http://media.example.test:9000/public-media/tourism/thumbnails/1.png",
                  "average_rating": 0,
                  "distance": 986.3
                },
                {
                  "uuid": "d4b86dbf-9a38-408a-a804-6b1450a87b38",
                  "name": "CODE N CURRY",
                  "category": "RESTAURANT",
                  "thumbnail": "http://media.example.test:9000/public-media/tourism/thumbnails/2.png",
                  "average_rating": 0,
                  "distance": 993.4
                }
              ],
              "total": 27,
              "page": 1,
              "total_pages": 3,
              "page_size": 10
            }
        """.trimIndent()

        val dto = json.decodeFromString<PlacesResponseDto>(payload)

        assertEquals(2, dto.places.size)
        assertEquals(27, dto.total)
        assertEquals(1, dto.page)
        assertEquals(3, dto.totalPages)
        assertEquals(10, dto.pageSize)
    }

    @Test
    fun deserializeRidesHistoryPaginationPayload() {
        val payload = """
            {
              "rides": [
                {
                  "ride_id": 53,
                  "status": "COMPLETED",
                  "dropoff_name": "Fort Kochi",
                  "est_fare": "50.06",
                  "created_at": "2026-12-06T04:30:35.146777+00:00",
                  "counterpart_first_name": "Test Driver",
                  "my_rating": 5,
                  "can_rate": false
                }
              ],
              "total": 43,
              "page": 1,
              "total_pages": 5,
              "page_size": 10
            }
        """.trimIndent()

        val dto = json.decodeFromString<HistoryResponseDto>(payload)

        assertEquals(1, dto.rides.size)
        assertEquals(43, dto.total)
        assertEquals(1, dto.page)
        assertEquals(5, dto.totalPages)
        assertEquals(10, dto.pageSize)
    }

    @Test
    fun deserializeDriverRatingsPaginationPayload() {
        val payload = """
            {
              "ratings": [
                {
                  "id": 8,
                  "ride_id": 53,
                  "rating": 5,
                  "review": "Great ride!",
                  "reviewer": "Anjali",
                  "is_mine": false,
                  "created_at": "2026-12-06T04:30:26.356275Z",
                  "updated_at": "2026-12-06T04:30:26.603339Z"
                }
              ],
              "total": 8,
              "page": 1,
              "total_pages": 1,
              "page_size": 10
            }
        """.trimIndent()

        val dto = json.decodeFromString<RatingsResponseDto>(payload)

        assertEquals(1, dto.ratings.size)
        assertEquals(8, dto.total)
        assertEquals(1, dto.page)
        assertEquals(1, dto.totalPages)
        assertEquals(10, dto.pageSize)
    }
}
