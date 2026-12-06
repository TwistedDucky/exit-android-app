package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.map
import com.exitcreations.exit.core.network.api.DeclineResponseDto
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.network.api.GeometryResponseDto
import com.exitcreations.exit.core.network.api.RideApi
import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.network.api.VerifyOtpRequestDto
import com.exitcreations.exit.core.network.api.VerifyOtpResponseDto
import com.exitcreations.exit.core.network.safeOutcomeCall
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

data class RequestRideResult(
    val rideId: Long,
    val status: String
)

data class CancelRideResult(
    val rideId: Long,
    val status: String,
    val cancelledBy: String
)

@Singleton
open class RideRepository @Inject constructor(
    @Named("api") private val rideApi: RideApi,
    private val json: Json
) {
    open suspend fun getFareConfig(): Outcome<FareConfig> {
        return safeOutcomeCall(json) { rideApi.getFareConfig() }.map { it.toDomain() }
    }

    open suspend fun estimate(request: EstimateRequestDto): Outcome<Estimate> {
        return safeOutcomeCall(json) { rideApi.estimate(request) }.map { it.toDomain() }
    }

    open suspend fun requestRide(idempotencyKey: String, request: RideRequestDto): Outcome<RequestRideResult> {
        return safeOutcomeCall(json) { rideApi.requestRide(idempotencyKey, request) }
            .map { RequestRideResult(it.ride_id, it.status) }
    }

    open suspend fun getActiveRide(role: String): Outcome<RideView?> {
        return safeOutcomeCall(json) { rideApi.getActiveRide(role) }.map { it.ride?.toDomain() }
    }

    open suspend fun getRide(id: Long): Outcome<RideView> {
        return safeOutcomeCall(json) { rideApi.getRide(id) }.map { it.toDomain() }
    }

    open suspend fun getGeometry(id: Long): Outcome<GeometryResponseDto> {
        return safeOutcomeCall(json) { rideApi.getGeometry(id) }
    }

    open suspend fun acceptRide(id: Long): Outcome<RideView> {
        return safeOutcomeCall(json) { rideApi.acceptRide(id) }.map { it.toDomain() }
    }

    open suspend fun declineRide(id: Long): Outcome<DeclineResponseDto> {
        return safeOutcomeCall(json) { rideApi.declineRide(id) }
    }

    open suspend fun cancelRide(id: Long): Outcome<CancelRideResult> {
        return safeOutcomeCall(json) { rideApi.cancelRide(id) }
            .map { CancelRideResult(it.ride_id, it.status, it.cancelled_by) }
    }

    open suspend fun getHistory(role: String, page: Int): Outcome<com.exitcreations.exit.core.network.api.HistoryResponseDto> {
        return safeOutcomeCall(json) { rideApi.getHistory(role, page) }
    }

    open suspend fun verifyOtp(id: Long, otp: String): Outcome<VerifyOtpResponseDto> {
        return safeOutcomeCall(json) { rideApi.verifyOtp(id, VerifyOtpRequestDto(otp)) }
    }
}
