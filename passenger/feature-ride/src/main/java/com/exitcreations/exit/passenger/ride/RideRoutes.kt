package com.exitcreations.exit.passenger.ride

import kotlinx.serialization.Serializable

@Serializable
object RideRequestGraph

@Serializable
object RideHomeRoute

@Serializable
data class ChooseDestinationRoute(
    val presetLat: Double? = null,
    val presetLng: Double? = null,
    val presetName: String? = null
)

@Serializable
object EstimateRoute

@Serializable
data class RideTrackingRoute(val rideId: Long)
