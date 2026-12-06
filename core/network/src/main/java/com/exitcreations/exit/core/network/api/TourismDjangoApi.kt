package com.exitcreations.exit.core.network.api

import kotlinx.serialization.Serializable
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path
import retrofit2.http.Query

interface TourismDjangoApi {
    @GET("tourism/ratings/")
    suspend fun getRatings(@Query("place") place: String, @Query("page") page: Int): RatingsResponseDto

    @POST("tourism/ratings/")
    suspend fun submitRating(@Body request: SubmitTourismRatingRequestDto)

    @POST("tourism/places/{uuid}/save/")
    suspend fun savePlace(@Path("uuid") uuid: String): MessageResponseDto

    @DELETE("tourism/places/{uuid}/save/")
    suspend fun deleteSavedPlace(@Path("uuid") uuid: String): Response<Unit>
}

@Serializable
data class SubmitTourismRatingRequestDto(
    val place: String,
    val rating: Int,
    val review: String? = null
)
