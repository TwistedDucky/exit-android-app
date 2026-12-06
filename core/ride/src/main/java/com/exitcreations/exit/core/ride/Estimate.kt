package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.network.api.EstimateResponseDto
import com.exitcreations.exit.core.model.LatLng

data class Estimate(
    val fare: String,
    val totalDistanceKm: Double,
    val pickupDistanceKm: Double,
    val stand: NearbyStand,
    val toPickupGeometry: List<LatLng>,
    val toDestinationGeometry: List<LatLng>
)

fun EstimateResponseDto.toDomain(): Estimate {
    val pickupGeom = geometry.to_pickup?.map { LatLng(lat = it[1], lng = it[0]) } ?: emptyList()
    val destGeom = geometry.to_destination?.map { LatLng(lat = it[1], lng = it[0]) } ?: emptyList()

    return Estimate(
        fare = fare,
        totalDistanceKm = total_distance_km,
        pickupDistanceKm = pickup_distance_km,
        stand = stand.toDomain(),
        toPickupGeometry = pickupGeom,
        toDestinationGeometry = destGeom
    )
}
