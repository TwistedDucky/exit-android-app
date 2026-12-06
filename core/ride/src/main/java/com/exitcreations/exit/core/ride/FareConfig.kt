package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.network.api.FareConfigDto

data class FareConfig(
    val baseFare: String,
    val pricePerKm: String
)

fun FareConfigDto.toDomain(): FareConfig {
    return FareConfig(
        baseFare = base_fare,
        pricePerKm = price_per_km
    )
}
