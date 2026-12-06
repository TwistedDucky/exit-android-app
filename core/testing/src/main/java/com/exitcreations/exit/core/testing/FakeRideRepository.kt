package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.EstimateRequestDto
import com.exitcreations.exit.core.ride.Estimate
import com.exitcreations.exit.core.ride.FareConfig
import com.exitcreations.exit.core.ride.RideRepository
import com.exitcreations.exit.core.ride.RideView
import com.exitcreations.exit.core.network.api.RideApi
import kotlinx.serialization.json.Json
import java.lang.reflect.Proxy

import com.exitcreations.exit.core.network.api.RideRequestDto
import com.exitcreations.exit.core.ride.CancelRideResult
import com.exitcreations.exit.core.ride.RequestRideResult

class FakeRideRepository : RideRepository(
    Proxy.newProxyInstance(
        RideApi::class.java.classLoader,
        arrayOf(RideApi::class.java)
    ) { _, _, _ -> throw NotImplementedError() } as RideApi,
    Json { ignoreUnknownKeys = true }
) {
    var getActiveRideResult: Outcome<RideView?> = Outcome.Success(null)
    var getRideResult: Outcome<RideView>? = null
    var acceptRideResult: Outcome<RideView>? = null
    var estimateResult: Outcome<Estimate>? = null
    var getFareConfigResult: Outcome<FareConfig>? = null
    var requestRideResult: Outcome<RequestRideResult>? = null
    var cancelRideResult: Outcome<CancelRideResult>? = null

    val requestedKeys = mutableListOf<String>()

    override suspend fun getActiveRide(role: String): Outcome<RideView?> = getActiveRideResult
    
    override suspend fun getRide(id: Long): Outcome<RideView> = getRideResult ?: throw NotImplementedError()
    
    override suspend fun acceptRide(id: Long): Outcome<RideView> = acceptRideResult ?: throw NotImplementedError()
    
    override suspend fun estimate(request: EstimateRequestDto): Outcome<Estimate> = estimateResult ?: throw NotImplementedError()
    
    override suspend fun getFareConfig(): Outcome<FareConfig> = getFareConfigResult ?: throw NotImplementedError()

    override suspend fun requestRide(idempotencyKey: String, request: RideRequestDto): Outcome<RequestRideResult> {
        requestedKeys.add(idempotencyKey)
        return requestRideResult ?: throw NotImplementedError()
    }

    override suspend fun cancelRide(id: Long): Outcome<CancelRideResult> {
        return cancelRideResult ?: throw NotImplementedError()
    }
}
