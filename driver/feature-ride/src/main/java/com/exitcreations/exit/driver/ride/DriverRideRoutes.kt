package com.exitcreations.exit.driver.ride

import kotlinx.serialization.Serializable

@Serializable
data class DriverOfferRoute(
    val rideId: Long,
    val pickupDistanceKm: Double? = null,
    val totalDistanceKm: Double? = null,
    val expiresInS: Int? = null,
    val dropoffName: String? = null
)

@Serializable
data class DriverRideRoute(
    val rideId: Long
)
