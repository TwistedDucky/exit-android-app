package com.exitcreations.exit.core.network.api

import kotlinx.serialization.Serializable
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.PartMap

interface AuthApi {
    @POST("users/login/")
    suspend fun loginPassenger(@Body request: LoginRequestDto): LoginResponseDto

    @POST("drivers/login/")
    suspend fun loginDriver(@Body request: LoginRequestDto): LoginResponseDto

    @POST("users/register/passenger/")
    suspend fun registerPassenger(@Body request: RegisterPassengerRequestDto): RegisterPassengerResponseDto

    @Multipart
    @POST("drivers/register/")
    suspend fun registerDriver(
        @PartMap parts: Map<String, @JvmSuppressWildcards RequestBody>,
        @Part driverPhoto: MultipartBody.Part,
        @Part licensePhoto: MultipartBody.Part,
        @Part vehiclePhoto: MultipartBody.Part
    )

    @POST("auth/logout/")
    suspend fun logout(@Body request: LogoutRequestDto): Response<Unit>

    @POST("users/update-fcm/")
    suspend fun updateFcm(@Body request: UpdateFcmRequestDto)

    @GET("users/profile/")
    suspend fun getProfile(): ProfileDto
}

@Serializable
data class LoginRequestDto(
    val phone_number: String,
    val password: String
)

@Serializable
data class LoginResponseDto(
    val refresh: String,
    val access: String,
    val user: UserDto
)

@Serializable
data class UserDto(
    val id: Long,
    val phone_number: String,
    val first_name: String,
    val last_name: String
)

@Serializable
data class RegisterPassengerRequestDto(
    val first_name: String,
    val last_name: String? = null,
    val phone_number: String,
    val password: String,
    val age: Int? = null,
    val sex: String? = null
)

@Serializable
data class RegisterPassengerResponseDto(
    val message: String,
    val phone_number: String
)

@Serializable
data class LogoutRequestDto(
    val refresh: String
)

@Serializable
data class UpdateFcmRequestDto(
    val fcm_token: String
)

@Serializable
data class ProfileDto(
    val first_name: String,
    val last_name: String,
    val phone_number: String,
    val age: Int,
    val sex: String,
    val profile_photo: String? = null
)
