package com.exitcreations.exit.core.network.api

import kotlinx.serialization.SerialName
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
    @SerialName("phone_number") val phone_number: String = "",
    @SerialName("password") val password: String = ""
)

@Serializable
data class LoginResponseDto(
    @SerialName("refresh") val refresh: String = "",
    @SerialName("access") val access: String = "",
    @SerialName("user") val user: UserDto = UserDto()
)

@Serializable
data class UserDto(
    @SerialName("id") val id: Long = 0L,
    @SerialName("phone_number") val phone_number: String = "",
    @SerialName("first_name") val first_name: String = "",
    @SerialName("last_name") val last_name: String? = null
)

@Serializable
data class RegisterPassengerRequestDto(
    @SerialName("first_name") val first_name: String = "",
    @SerialName("last_name") val last_name: String? = null,
    @SerialName("phone_number") val phone_number: String = "",
    @SerialName("password") val password: String = "",
    @SerialName("age") val age: Int? = null,
    @SerialName("sex") val sex: String? = null
)

@Serializable
data class RegisterPassengerResponseDto(
    @SerialName("message") val message: String = "",
    @SerialName("phone_number") val phone_number: String = ""
)

@Serializable
data class LogoutRequestDto(
    @SerialName("refresh") val refresh: String = ""
)

@Serializable
data class UpdateFcmRequestDto(
    @SerialName("fcm_token") val fcm_token: String = ""
)

@Serializable
data class ProfileDto(
    @SerialName("first_name") val first_name: String = "",
    @SerialName("last_name") val last_name: String? = null,
    @SerialName("phone_number") val phone_number: String = "",
    @SerialName("age") val age: Int? = null,
    @SerialName("sex") val sex: String? = null,
    @SerialName("profile_photo") val profile_photo: String? = null
)
