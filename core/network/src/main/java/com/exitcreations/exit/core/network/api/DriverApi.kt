package com.exitcreations.exit.core.network.api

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
    val home_stand: Long,
    val home_stand_name: String,
    val driver_name: String,
    val is_approved: Boolean,
    val vehicle_number: String,
    val driver_photo: String? = null,
    val average_rating: Double,
    val total_ratings: Int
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
    val ratings: List<RatingDto>,
    val total: Int,
    val page: Int,
    val total_pages: Int,
    val page_size: Int
)
