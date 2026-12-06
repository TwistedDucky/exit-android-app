package com.exitcreations.exit.core.model

import kotlinx.serialization.Serializable

@Serializable
data class LatLng(
    val lat: Double,
    val lng: Double
)

@Serializable
data class LngLat(
    val lng: Double,
    val lat: Double
) {
    fun toLatLng() = LatLng(lat = lat, lng = lng)
}

fun LatLng.toLngLat() = LngLat(lng = lng, lat = lat)
