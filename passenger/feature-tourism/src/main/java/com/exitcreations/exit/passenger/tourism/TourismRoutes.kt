package com.exitcreations.exit.passenger.tourism

import kotlinx.serialization.Serializable

@Serializable
object TourismGraph

@Serializable
object PassengerHomeRoute

@Serializable
object PlaceSearchRoute

@Serializable
data class ListingRoute(
    val filter: String = "ALL"
)

@Serializable
data class PlaceDetailRoute(
    val uuid: String
)

@Serializable
data class RatePlaceRoute(
    val uuid: String,
    val name: String
)

@Serializable
object SavedRoute
