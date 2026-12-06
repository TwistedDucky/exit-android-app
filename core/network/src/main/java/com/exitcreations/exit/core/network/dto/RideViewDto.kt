package com.exitcreations.exit.core.network.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

@Serializable(with = RideViewSerializer::class)
sealed class RideViewDto

@Serializable
data class PassengerRideDto(
    val ride_id: Long,
    val status: String,
    val cancelled_by: String? = null,
    val dropoff_name: String,
    val est_fare: String,
    val total_distance_km: Double,
    val pickup_distance_km: Double,
    val pickup: LatLngDto,
    val dropoff: LatLngDto,
    val driver: DriverDto? = null,
    val created_at: String,
    val otp: String? = null
) : RideViewDto()

@Serializable
data class DriverAssignedDto(
    val ride_id: Long,
    val status: String,
    val cancelled_by: String? = null,
    val passenger_first_name: String,
    val passenger_phone: String,
    val pickup: LatLngDto,
    val dropoff: LatLngDto,
    val pickup_distance_km: Double,
    val dropoff_name: String,
    val total_distance_km: Double,
    val est_fare: String
) : RideViewDto()

@Serializable
data class DriverOfferDto(
    val ride_id: Long,
    val status: String,
    val cancelled_by: String? = null,
    val my_request: MyRequestDto,
    val pickup_distance_km: Double,
    val dropoff_name: String,
    val total_distance_km: Double
) : RideViewDto()

@Serializable
data class MyRequestDto(
    val state: String,
    val expires_in_s: Int
)

@Serializable
data class LatLngDto(
    val lat: Double,
    val lng: Double
)

@Serializable
data class DriverDto(
    val first_name: String,
    val phone: String,
    val photo_url: String? = null,
    val vehicle_number: String,
    val capacity: Int,
    val average_rating: Double,
    val total_ratings: Int
)

object RideViewSerializer : JsonContentPolymorphicSerializer<RideViewDto>(RideViewDto::class) {
    @OptIn(kotlinx.serialization.InternalSerializationApi::class)
    override fun selectDeserializer(element: JsonElement): KSerializer<out RideViewDto> {
        val jsonObject = element.jsonObject
        return when {
            "my_request" in jsonObject -> DriverOfferDto.serializer()
            "passenger_first_name" in jsonObject -> DriverAssignedDto.serializer()
            else -> PassengerRideDto.serializer()
        }
    }
}
