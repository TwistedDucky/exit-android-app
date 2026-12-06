package com.exitcreations.exit.core.network.api

import kotlinx.serialization.Serializable
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface StandsApi {
    @GET("stands/states/")
    suspend fun getStates(): StatesResponseDto

    @GET("stands/districts/")
    suspend fun getDistricts(@Query("state_id") stateId: Long): DistrictsResponseDto

    @GET("stands/stands/")
    suspend fun getStands(@Query("district_id") districtId: Long): StandsResponseDto

    @GET("stands/nearby/")
    suspend fun getNearbyStand(@Query("lat") lat: Double, @Query("lng") lng: Double): StandDto

    @POST("stands/enter/")
    suspend fun enterStand(@Body request: EnterStandRequestDto): MessageResponseDto

    @POST("stands/leave/")
    suspend fun leaveStand(): MessageResponseDto

    @POST("stands/heartbeat/")
    suspend fun heartbeat(): MessageResponseDto

    @GET("stands/driver-status/")
    suspend fun getDriverStatus(): DriverStatusResponseDto
}

@Serializable
data class StatesResponseDto(
    val states: List<StateDto>
)

@Serializable
data class StateDto(
    val id: Long,
    val name: String
)

@Serializable
data class DistrictsResponseDto(
    val districts: List<DistrictDto>
)

@Serializable
data class DistrictDto(
    val id: Long,
    val name: String
)

@Serializable
data class StandsResponseDto(
    val stands: List<StandDto>
)

@Serializable
data class EnterStandRequestDto(
    val lat: Double,
    val lng: Double
)

@Serializable
data class MessageResponseDto(
    val message: String
)

@Serializable
data class DriverStatusResponseDto(
    val status: Boolean
)
