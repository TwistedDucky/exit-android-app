package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.StandsApi
import com.exitcreations.exit.core.ride.NearbyStand
import com.exitcreations.exit.core.ride.StandsRepository
import kotlinx.serialization.json.Json
import java.lang.reflect.Proxy

class FakeStandsRepository : StandsRepository(
    Proxy.newProxyInstance(
        StandsApi::class.java.classLoader,
        arrayOf(StandsApi::class.java)
    ) { _, _, _ -> throw NotImplementedError() } as StandsApi,
    Json { ignoreUnknownKeys = true }
) {
    var enterStandResult: Outcome<Unit> = Outcome.Success(Unit)
    var leaveStandResult: Outcome<Unit> = Outcome.Success(Unit)
    var heartbeatResult: Outcome<Unit> = Outcome.Success(Unit)
    var getDriverStatusResult: Outcome<Boolean> = Outcome.Success(false)
    var getNearbyStandResult: Outcome<NearbyStand>? = null

    var enterStandCallCount = 0
    var leaveStandCallCount = 0
    var heartbeatCallCount = 0
    var getDriverStatusCallCount = 0

    override suspend fun enterStand(lat: Double, lng: Double): Outcome<Unit> {
        enterStandCallCount++
        return enterStandResult
    }

    override suspend fun leaveStand(): Outcome<Unit> {
        leaveStandCallCount++
        return leaveStandResult
    }

    override suspend fun heartbeat(): Outcome<Unit> {
        heartbeatCallCount++
        return heartbeatResult
    }

    override suspend fun getDriverStatus(): Outcome<Boolean> {
        getDriverStatusCallCount++
        return getDriverStatusResult
    }

    var getStatesResult: Outcome<List<com.exitcreations.exit.core.network.api.StateDto>> = Outcome.Success(emptyList())
    var getDistrictsResult: Outcome<List<com.exitcreations.exit.core.network.api.DistrictDto>> = Outcome.Success(emptyList())
    var getStandsResult: Outcome<List<com.exitcreations.exit.core.network.api.StandDto>> = Outcome.Success(emptyList())

    override suspend fun getStates(): Outcome<List<com.exitcreations.exit.core.network.api.StateDto>> = getStatesResult
    override suspend fun getDistricts(stateId: Long): Outcome<List<com.exitcreations.exit.core.network.api.DistrictDto>> = getDistrictsResult
    override suspend fun getStands(districtId: Long): Outcome<List<com.exitcreations.exit.core.network.api.StandDto>> = getStandsResult

    override suspend fun getNearbyStand(lat: Double, lng: Double): Outcome<NearbyStand> {
        return getNearbyStandResult ?: throw NotImplementedError()
    }
}
