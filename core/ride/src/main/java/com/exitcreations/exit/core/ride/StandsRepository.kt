package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.map
import com.exitcreations.exit.core.network.safeOutcomeCall
import com.exitcreations.exit.core.network.api.EnterStandRequestDto
import com.exitcreations.exit.core.network.api.StandsApi
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named

class StandsRepository @Inject constructor(
    @Named("api") private val standsApi: StandsApi,
    private val json: Json
) {
    suspend fun getNearbyStand(lat: Double, lng: Double): Outcome<NearbyStand> {
        return safeOutcomeCall(json) { standsApi.getNearbyStand(lat, lng) }.map { it.toDomain() }
    }

    suspend fun enterStand(lat: Double, lng: Double): Outcome<Unit> {
        return safeOutcomeCall(json) { standsApi.enterStand(EnterStandRequestDto(lat, lng)) }.map { }
    }

    suspend fun leaveStand(): Outcome<Unit> {
        return safeOutcomeCall(json) { standsApi.leaveStand() }.map { }
    }
}
