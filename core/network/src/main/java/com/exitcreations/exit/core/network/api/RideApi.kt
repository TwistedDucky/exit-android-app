package com.exitcreations.exit.core.network.api

import com.exitcreations.exit.core.network.dto.RideViewDto
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface RideApi {
    @GET("rides/fare-config/")
    suspend fun getFareConfig(): FareConfigDto

    @POST("rides/estimate/")
    suspend fun estimate(@Body request: EstimateRequestDto): EstimateResponseDto

    @POST("rides/request/")
    suspend fun requestRide(
        @Header("Idempotency-Key") idempotencyKey: String,
        @Body request: RideRequestDto
    ): RideRequestResponseDto

    @GET("rides/active/")
    suspend fun getActiveRide(@Query("role") role: String): ActiveRideResponseDto

    @GET("rides/history/")
    suspend fun getHistory(
        @Query("role") role: String,
        @Query("page") page: Int
    ): HistoryResponseDto

    @GET("rides/{id}/")
    suspend fun getRide(@Path("id") id: Long): RideViewDto

    @GET("rides/{id}/geometry/")
    suspend fun getGeometry(@Path("id") id: Long): GeometryResponseDto

    @POST("rides/{id}/accept/")
    suspend fun acceptRide(@Path("id") id: Long): RideViewDto

    @POST("rides/{id}/decline/")
    suspend fun declineRide(@Path("id") id: Long): DeclineResponseDto

    @POST("rides/{id}/cancel/")
    suspend fun cancelRide(@Path("id") id: Long): CancelResponseDto

    @POST("rides/{id}/verify-otp/")
    suspend fun verifyOtp(
        @Path("id") id: Long,
        @Body request: VerifyOtpRequestDto
    ): VerifyOtpResponseDto
}

@Serializable
data class FareConfigDto(
    val base_fare: String,
    val price_per_km: String
)

@Serializable
data class EstimateRequestDto(
    val pickup_lat: Double,
    val pickup_lng: Double,
    val destination_lat: Double,
    val destination_lng: Double
)

@Serializable
data class EstimateResponseDto(
    val fare: String,
    val total_distance_km: Double,
    val pickup_distance_km: Double,
    val stand: StandDto,
    val geometry: GeometryDto
)

@Serializable
data class StandDto(
    val id: Long,
    val name: String,
    val lat: Double,
    val lng: Double,
    val stand_code: String? = null,
    val place: String? = null,
    val district: String? = null,
    val distance_meters: Int? = null,
    val available_drivers: Int? = null
)

@Serializable
data class GeometryDto(
    val to_pickup: List<List<Double>>? = null,
    val to_destination: List<List<Double>>? = null
)

@Serializable
data class RideRequestDto(
    val pickup_lat: Double,
    val pickup_lng: Double,
    val destination_lat: Double,
    val destination_lng: Double,
    val dropoff_address: String
)

@Serializable
data class RideRequestResponseDto(
    val ride_id: Long,
    val status: String
)

@Serializable
data class ActiveRideResponseDto(
    val ride: RideViewDto? = null
)

@Serializable
data class HistoryResponseDto(
    @SerialName("rides") val rides: List<HistoryRideDto> = emptyList(),
    @SerialName("total") val total: Int = 0,
    @SerialName("page") val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("page_size") val pageSize: Int = 10
)

@Serializable
data class HistoryRideDto(
    @SerialName("ride_id") val ride_id: Long = 0L,
    @SerialName("status") val status: String = "",
    @SerialName("dropoff_name") val dropoff_name: String = "",
    @SerialName("est_fare") val est_fare: String = "0.00",
    @SerialName("created_at") val created_at: String = "",
    @SerialName("counterpart_first_name") val counterpart_first_name: String? = null,
    @SerialName("my_rating") val my_rating: Int? = null,
    @SerialName("can_rate") val can_rate: Boolean = false
)

@Serializable
data class GeometryResponseDto(
    val geometry: GeometryDto
)

@Serializable
data class DeclineResponseDto(
    val ride_id: Long,
    val queue: String
)

@Serializable
data class CancelResponseDto(
    val ride_id: Long,
    val status: String,
    val cancelled_by: String
)

@Serializable
data class VerifyOtpRequestDto(
    val otp: String
)

@Serializable
data class VerifyOtpResponseDto(
    val ride_id: Long,
    val status: String
)
