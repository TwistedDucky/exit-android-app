package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.dto.DriverAssignedDto
import com.exitcreations.exit.core.network.dto.DriverOfferDto
import com.exitcreations.exit.core.network.dto.PassengerRideDto
import com.exitcreations.exit.core.network.dto.RideViewDto
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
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

    @Test
    fun `deserialize passenger ride with backend driver and distance fields`() {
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
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is PassengerRideDto)
        val rideDto = dto as PassengerRideDto
        assertEquals(83L, rideDto.ride_id)
        assertEquals("ACCEPTED", rideDto.status)
        assertEquals("Selected location", rideDto.dropoff_name)
        assertEquals("48.52", rideDto.est_fare)
        assertEquals(1.85, rideDto.total_distance_km, 0.001)
        assertEquals(0.02, rideDto.pickup_distance_km, 0.001)
        assertEquals("3771", rideDto.otp)

        val driver = rideDto.driver
        assertNotNull(driver)
        assertEquals("John", driver?.first_name)
        assertEquals("9400123456", driver?.phone)
        assertEquals("...", driver?.photo_url)
        assertEquals("VL02", driver?.vehicle_number)
        assertEquals(3, driver?.capacity)
        assertEquals(4.1, driver?.average_rating ?: 0.0, 0.001)
        assertEquals(9, driver?.total_ratings)
    }

    @Test
    fun `deserialize passenger ride with null driver and omitted otp`() {
        val payload = """
            {
              "ride_id": 99,
              "status": "SEARCHING",
              "dropoff_name": "Kochi Airport",
              "est_fare": "120.00",
              "total_distance_km": 15.5,
              "driver": null
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is PassengerRideDto)
        val rideDto = dto as PassengerRideDto
        assertEquals(99L, rideDto.ride_id)
        assertEquals("SEARCHING", rideDto.status)
        assertEquals(null, rideDto.driver)
        assertEquals(null, rideDto.otp)
    }

    @Test
    fun `deserialize passenger ride with driver having null photo and missing rating fields`() {
        val payload = """
            {
              "ride_id": 100,
              "status": "ACCEPTED",
              "driver": {
                "first_name": "Ramesh",
                "phone": "9876543210",
                "photo_url": null,
                "vehicle_number": "KL-01-AB-1234"
              }
            }
        """.trimIndent()
        val dto = json.decodeFromString<RideViewDto>(payload)
        assertTrue(dto is PassengerRideDto)
        val rideDto = dto as PassengerRideDto
        val driver = rideDto.driver
        assertNotNull(driver)
        assertEquals("Ramesh", driver?.first_name)
        assertEquals("9876543210", driver?.phone)
        assertEquals(null, driver?.photo_url)
        assertEquals("KL-01-AB-1234", driver?.vehicle_number)
        assertEquals(0.0, driver?.average_rating ?: 0.0, 0.001)
        assertEquals(0, driver?.total_ratings)
    }
}
