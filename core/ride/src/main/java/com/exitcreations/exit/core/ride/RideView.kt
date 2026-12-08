package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.dto.DriverAssignedDto
import com.exitcreations.exit.core.network.dto.DriverOfferDto
import com.exitcreations.exit.core.network.dto.PassengerRideDto
import com.exitcreations.exit.core.network.dto.RideViewDto
import java.time.Instant
import java.time.OffsetDateTime

sealed interface RideView {
    val id: String
    val status: RideStatus
    val createdAt: Instant
    val pickupName: String
    val dropoffName: String

    data class PassengerRide(
        override val id: String,
        override val status: RideStatus,
        override val createdAt: Instant,
        override val pickupName: String,
        override val dropoffName: String,
        val pickupLatLng: LatLng,
        val dropoffLatLng: LatLng,
        val fare: String,
        val otp: String?,
        val cancelledBy: String?,
        val pickupDistanceKm: Double = 0.0,
        val totalDistanceKm: Double = 0.0,
        val driverName: String = "",
        val driverPhone: String = "",
        val driverPhotoUrl: String? = null,
        val vehicleNumber: String = "",
        val seatCapacity: Int = 0,
        val driverRating: Double = 0.0,
        val totalRatings: Int = 0
    ) : RideView

    data class DriverAssignedRide(
        override val id: String,
        override val status: RideStatus,
        override val createdAt: Instant,
        override val pickupName: String,
        override val dropoffName: String,
        val passengerFirstName: String,
        val passengerPhone: String = "",
        val pickupLatLng: LatLng,
        val dropoffLatLng: LatLng,
        val pickupDistanceKm: Double = 0.0,
        val totalDistanceKm: Double = 0.0,
        val fare: String,
        val cancelledBy: String?
    ) : RideView

    data class DriverOffer(
        override val id: String,
        override val status: RideStatus,
        override val createdAt: Instant,
        override val pickupName: String,
        override val dropoffName: String,
        val pickupDistanceMeters: Int,
        val totalDistanceMeters: Int,
        val pickupDistanceKm: Double,
        val totalDistanceKm: Double,
        val expiresInS: Int,
        val myRequestState: String,
        val rawStatus: String
    ) : RideView
}

fun RideViewDto.toDomain(): RideView {
    return when (this) {
        is PassengerRideDto -> RideView.PassengerRide(
            id = ride_id.toString(),
            status = RideStatus.fromString(status),
            createdAt = created_at?.let { runCatching { OffsetDateTime.parse(it).toInstant() }.getOrNull() } ?: Instant.now(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            pickupLatLng = LatLng(lat = pickup?.lat ?: 0.0, lng = pickup?.lng ?: 0.0),
            dropoffLatLng = LatLng(lat = dropoff?.lat ?: 0.0, lng = dropoff?.lng ?: 0.0),
            fare = est_fare,
            otp = otp,
            cancelledBy = cancelled_by,
            pickupDistanceKm = pickup_distance_km,
            totalDistanceKm = total_distance_km,
            driverName = driver?.first_name.orEmpty(),
            driverPhone = driver?.phone.orEmpty(),
            driverPhotoUrl = driver?.photo_url,
            vehicleNumber = driver?.vehicle_number.orEmpty(),
            seatCapacity = driver?.capacity ?: 0,
            driverRating = driver?.average_rating ?: 0.0,
            totalRatings = driver?.total_ratings ?: 0
        )
        is DriverAssignedDto -> RideView.DriverAssignedRide(
            id = ride_id.toString(),
            status = RideStatus.fromString(status),
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            passengerFirstName = passenger_first_name,
            passengerPhone = passenger_phone,
            pickupLatLng = LatLng(lat = pickup?.lat ?: 0.0, lng = pickup?.lng ?: 0.0),
            dropoffLatLng = LatLng(lat = dropoff?.lat ?: 0.0, lng = dropoff?.lng ?: 0.0),
            pickupDistanceKm = pickup_distance_km,
            totalDistanceKm = total_distance_km,
            fare = est_fare,
            cancelledBy = cancelled_by
        )
        is DriverOfferDto -> RideView.DriverOffer(
            id = ride_id.toString(),
            status = RideStatus.fromString(my_request?.state.orEmpty()),
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            pickupDistanceMeters = (pickup_distance_km * 1000).toInt(),
            totalDistanceMeters = (total_distance_km * 1000).toInt(),
            pickupDistanceKm = pickup_distance_km,
            totalDistanceKm = total_distance_km,
            expiresInS = my_request?.expires_in_s ?: 0,
            myRequestState = my_request?.state.orEmpty(),
            rawStatus = status
        )
    }
}
