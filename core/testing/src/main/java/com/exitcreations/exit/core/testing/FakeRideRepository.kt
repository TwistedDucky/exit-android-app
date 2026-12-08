package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DeclineResponseDto
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.network.api.GeometryResponseDto
import com.exitcreations.exit.core.network.api.RideApi
import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.network.api.VerifyOtpResponseDto
import com.exitcreations.exit.core.ride.CancelRideResult
import com.exitcreations.exit.core.ride.Estimate
import com.exitcreations.exit.core.ride.FareConfig
import com.exitcreations.exit.core.ride.RequestRideResult
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideView
import kotlinx.serialization.json.Json
import java.lang.reflect.Proxy

class FakeRideRepository : RideRepository(
    Proxy.newProxyInstance(
        RideApi::class.java.classLoader,
        arrayOf(RideApi::class.java)
    ) { _, _, _ -> throw NotImplementedError() } as RideApi,
    Json { ignoreUnknownKeys = true }
) {
    var getActiveRideResult: Outcome<RideView?> = Outcome.Success(null)
    var getRideResult: Outcome<RideView>? = null
    var getGeometryResult: Outcome<GeometryResponseDto>? = null
    var acceptRideResult: Outcome<RideView>? = null
    var declineRideResult: Outcome<DeclineResponseDto>? = null
    var verifyOtpResult: Outcome<VerifyOtpResponseDto>? = null
    var estimateResult: Outcome<Estimate>? = null
    var getFareConfigResult: Outcome<FareConfig>? = null
    var requestRideResult: Outcome<RequestRideResult>? = null
    var cancelRideResult: Outcome<CancelRideResult>? = null

    val requestedKeys = mutableListOf<String>()
    var getRideCount = 0

    override suspend fun getActiveRide(role: String): Outcome<RideView?> = getActiveRideResult

    override suspend fun getRide(id: Long): Outcome<RideView> {
        getRideCount++
        return getRideResult ?: throw NotImplementedError()
    }

    override suspend fun getGeometry(id: Long): Outcome<GeometryResponseDto> =
        getGeometryResult ?: Outcome.Success(GeometryResponseDto(com.exitcreations.exit.core.network.api.GeometryDto()))

    override suspend fun acceptRide(id: Long): Outcome<RideView> = acceptRideResult ?: throw NotImplementedError()

    override suspend fun declineRide(id: Long): Outcome<DeclineResponseDto> =
        declineRideResult ?: Outcome.Success(DeclineResponseDto(id, "OFFLINE"))

    override suspend fun verifyOtp(id: Long, otp: String): Outcome<VerifyOtpResponseDto> =
        verifyOtpResult ?: throw NotImplementedError()

    override suspend fun estimate(request: EstimateRequestDto): Outcome<Estimate> = estimateResult ?: throw NotImplementedError()

    override suspend fun getFareConfig(): Outcome<FareConfig> = getFareConfigResult ?: throw NotImplementedError()

    override suspend fun requestRide(idempotencyKey: String, request: RideRequestDto): Outcome<RequestRideResult> {
        requestedKeys.add(idempotencyKey)
        return requestRideResult ?: throw NotImplementedError()
    }

    var getHistoryResult: Outcome<com.exitcreations.exit.core.network.api.HistoryResponseDto>? = null
    var getHistoryHandler: ((role: String, page: Int) -> Outcome<com.exitcreations.exit.core.network.api.HistoryResponseDto>)? = null

    override suspend fun getHistory(role: String, page: Int): Outcome<com.exitcreations.exit.core.network.api.HistoryResponseDto> =
        getHistoryHandler?.invoke(role, page) ?: getHistoryResult ?: Outcome.Success(com.exitcreations.exit.core.network.api.HistoryResponseDto(emptyList(), 0, 1, 0, 10))

    override suspend fun cancelRide(id: Long): Outcome<CancelRideResult> {
        return cancelRideResult ?: throw NotImplementedError()
    }
}
