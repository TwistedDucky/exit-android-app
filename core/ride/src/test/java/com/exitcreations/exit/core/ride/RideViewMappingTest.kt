package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.network.dto.PassengerRideDto
import com.exitcreations.exit.core.network.dto.RideViewDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class RideViewMappingTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `maps PassengerRideDto with driver payload to domain PassengerRide`() {
        val payload = """
            {
              "ride_id": 83,
              "status": "ACCEPTED",
              "dropoff_name": "Selected location",
              "est_fare": "48.52",
              "total_distance_km": 1.85,
              "pickup_distance_km": 0.02,
              "driver": {
                "first_name": "John",
                "phone": "9400123456",
                "photo_url": "...",
                "vehicle_number": "VL02",
                "capacity": 3,
                "average_rating": 4.1,
                "total_ratings": 9
              },
              "otp": "3771"
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload) as PassengerRideDto
        val domain = dto.toDomain() as RideView.PassengerRide

        assertEquals("83", domain.id)
        assertEquals(RideStatus.ACCEPTED, domain.status)
        assertEquals("Selected location", domain.dropoffName)
        assertEquals("48.52", domain.fare)
        assertEquals(1.85, domain.totalDistanceKm, 0.001)
        assertEquals(0.02, domain.pickupDistanceKm, 0.001)
        assertEquals("3771", domain.otp)
        assertEquals("John", domain.driverName)
        assertEquals("9400123456", domain.driverPhone)
        assertEquals("...", domain.driverPhotoUrl)
        assertEquals("VL02", domain.vehicleNumber)
        assertEquals(3, domain.seatCapacity)
        assertEquals(4.1, domain.driverRating, 0.001)
        assertEquals(9, domain.totalRatings)
    }
}
