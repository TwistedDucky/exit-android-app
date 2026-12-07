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
        val driverName: String? = null,
        val vehicleNumber: String? = null,
        val capacity: Int? = null,
        val driverRating: Double? = null,
        val totalDistanceKm: Double = 0.0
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
            createdAt = OffsetDateTime.parse(created_at).toInstant(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            pickupLatLng = LatLng(lat = pickup.lat, lng = pickup.lng),
            dropoffLatLng = LatLng(lat = dropoff.lat, lng = dropoff.lng),
            fare = est_fare,
            otp = otp,
            cancelledBy = cancelled_by,
            driverName = driver?.first_name,
            vehicleNumber = driver?.vehicle_number,
            capacity = driver?.capacity,
            driverRating = driver?.average_rating,
            totalDistanceKm = total_distance_km
        )
        is DriverAssignedDto -> RideView.DriverAssignedRide(
            id = ride_id.toString(),
            status = RideStatus.fromString(status),
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            passengerFirstName = passenger_first_name,
            passengerPhone = passenger_phone,
            pickupLatLng = LatLng(lat = pickup.lat, lng = pickup.lng),
            dropoffLatLng = LatLng(lat = dropoff.lat, lng = dropoff.lng),
            pickupDistanceKm = pickup_distance_km,
            totalDistanceKm = total_distance_km,
            fare = est_fare,
            cancelledBy = cancelled_by
        )
        is DriverOfferDto -> RideView.DriverOffer(
            id = ride_id.toString(),
            status = RideStatus.fromString(my_request.state),
            createdAt = Instant.now(),
            pickupName = "Pickup",
            dropoffName = dropoff_name,
            pickupDistanceMeters = (pickup_distance_km * 1000).toInt(),
            totalDistanceMeters = (total_distance_km * 1000).toInt(),
            pickupDistanceKm = pickup_distance_km,
            totalDistanceKm = total_distance_km,
            expiresInS = my_request.expires_in_s,
            myRequestState = my_request.state,
            rawStatus = status
        )
    }
}
