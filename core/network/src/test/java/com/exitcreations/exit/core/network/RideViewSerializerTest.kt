package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.dto.DriverAssignedDto
import com.exitcreations.exit.core.network.dto.DriverOfferDto
import com.exitcreations.exit.core.network.dto.PassengerRideDto
import com.exitcreations.exit.core.network.dto.RideViewDto
import kotlinx.serialization.json.Json
import kotlinx.serialization.decodeFromString
import org.junit.Assert.assertTrue
import org.junit.Test

class RideViewSerializerTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `deserialize driver offer`() {
        val payload = """
            {
              "ride_id": 57,
              "status": "REQUESTED",
              "cancelled_by": null,
              "my_request": {
                "state": "EXPIRED",
                "expires_in_s": 0
              },
              "pickup_distance_km": 1.0,
              "dropoff_name": "Test Destination",
              "total_distance_km": 2.01
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is DriverOfferDto)
    }

    @Test
    fun `deserialize driver assigned`() {
        val payload = """
            {
              "ride_id": 53,
              "status": "ACCEPTED",
              "cancelled_by": null,
              "passenger_first_name": "Test",
              "passenger_phone": "9400223456",
              "pickup": {
                "lat": 12.10452736204723,
                "lng": 75.56475326713453
              },
              "dropoff": {
                "lat": 12.112437867772924,
                "lng": 75.56625997698305
              },
              "pickup_distance_km": 1.0,
              "dropoff_name": "Test Destination",
              "total_distance_km": 2.01,
              "est_fare": "50.06"
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is DriverAssignedDto)
    }

    @Test
    fun `deserialize passenger ride`() {
        val payload = """
            {
              "ride_id": 53,
              "status": "ACCEPTED",
              "cancelled_by": null,
              "dropoff_name": "Test Destination",
              "est_fare": "50.06",
              "total_distance_km": 2.01,
              "pickup_distance_km": 1.0,
              "pickup": {
                "lat": 12.10452736204723,
                "lng": 75.56475326713453
              },
              "dropoff": {
                "lat": 12.112437867772924,
                "lng": 75.56625997698305
              },
              "driver": null,
              "created_at": "2026-12-06T04:53:19.130069+00:00",
              "otp": "2875"
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is PassengerRideDto)
    }
}
