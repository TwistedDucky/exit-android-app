package com.exitcreations.exit.core.network.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path
import retrofit2.http.Query

interface DriverApi {
    @GET("drivers/details/")
    suspend fun getDetails(): DriverDetailsDto

    @POST("drivers/ratings/")
    suspend fun submitRating(@Body request: SubmitRatingRequestDto): RatingDto

    @PUT("drivers/ratings/{id}/")
    suspend fun updateRating(@Path("id") id: Long, @Body request: UpdateRatingRequestDto): RatingDto

    @GET("drivers/ratings/")
    suspend fun getRatings(@Query("page") page: Int): RatingsResponseDto
}

@Serializable
data class DriverDetailsDto(
    @SerialName("home_stand") val home_stand: Long = 0L,
    @SerialName("home_stand_name") val home_stand_name: String = "",
    @SerialName("driver_name") val driver_name: String = "",
    @SerialName("is_approved") val is_approved: Boolean = false,
    @SerialName("vehicle_number") val vehicle_number: String = "",
    @SerialName("driver_photo") val driver_photo: String? = null,
    @SerialName("average_rating") val average_rating: Double = 0.0,
    @SerialName("total_ratings") val total_ratings: Int = 0
)

@Serializable
data class SubmitRatingRequestDto(
    val ride_id: Long,
    val rating: Int,
    val review: String? = null
)

@Serializable
data class UpdateRatingRequestDto(
    val rating: Int,
    val review: String? = null
)

@Serializable
data class RatingDto(
    val id: Long,
    val ride_id: Long? = null,
    val rating: Int,
    val review: String? = null,
    val reviewer: String? = null,
    val is_mine: Boolean = false,
    val created_at: String,
    val updated_at: String
)

@Serializable
data class RatingsResponseDto(
    @SerialName("ratings") val ratings: List<RatingDto> = emptyList(),
    @SerialName("total") val total: Int = 0,
    @SerialName("page") val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("page_size") val pageSize: Int = 10
)
