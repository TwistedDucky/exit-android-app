package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.api.StandDto

data class NearbyStand(
    val id: String,
    val name: String,
    val latLng: LatLng,
    val distanceMeters: Int?,
    val availableDrivers: Int?
)

fun StandDto.toDomain(): NearbyStand {
    return NearbyStand(
        id = id.toString(),
        name = name,
        latLng = LatLng(lat, lng),
        distanceMeters = distance_meters,
        availableDrivers = available_drivers
    )
}
