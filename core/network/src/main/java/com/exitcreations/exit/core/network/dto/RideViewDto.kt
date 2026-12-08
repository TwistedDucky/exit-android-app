package com.exitcreations.exit.core.network.dto

import kotlinx.serialization.KSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonContentPolymorphicSerializer
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.jsonObject

@Serializable(with = RideViewSerializer::class)
sealed class RideViewDto

@Serializable
data class PassengerRideDto(
    @SerialName("ride_id") val ride_id: Long,
    @SerialName("status") val status: String,
    @SerialName("cancelled_by") val cancelled_by: String? = null,
    @SerialName("dropoff_name") val dropoff_name: String = "",
    @SerialName("est_fare") val est_fare: String = "0.00",
    @SerialName("total_distance_km") val total_distance_km: Double = 0.0,
    @SerialName("pickup_distance_km") val pickup_distance_km: Double = 0.0,
    @SerialName("pickup") val pickup: LatLngDto? = null,
    @SerialName("dropoff") val dropoff: LatLngDto? = null,
    @SerialName("driver") val driver: DriverDto? = null,
    @SerialName("created_at") val created_at: String? = null,
    @SerialName("otp") val otp: String? = null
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
    @SerialName("first_name") val first_name: String = "",
    @SerialName("phone") val phone: String = "",
    @SerialName("photo_url") val photo_url: String? = null,
    @SerialName("vehicle_number") val vehicle_number: String = "",
    @SerialName("capacity") val capacity: Int = 0,
    @SerialName("average_rating") val average_rating: Double = 0.0,
    @SerialName("total_ratings") val total_ratings: Int = 0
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
