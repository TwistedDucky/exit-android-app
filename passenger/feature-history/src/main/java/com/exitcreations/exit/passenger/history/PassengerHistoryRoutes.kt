package com.exitcreations.exit.passenger.history

import kotlinx.serialization.Serializable

@Serializable
object RidesHistoryRoute

@Serializable
data class RideDetailRoute(
    val rideId: Long,
    val myRating: Int? = null,
    val canRate: Boolean = false
)
