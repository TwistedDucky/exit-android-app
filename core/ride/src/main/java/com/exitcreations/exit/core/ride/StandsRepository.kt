package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.map
import com.exitcreations.exit.core.network.api.EnterStandRequestDto
import com.exitcreations.exit.core.network.api.StandsApi
import com.exitcreations.exit.core.network.safeOutcomeCall
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
open class StandsRepository @Inject constructor(
    @Named("api") private val standsApi: StandsApi,
    private val json: Json
) {
    open suspend fun getNearbyStand(lat: Double, lng: Double): Outcome<NearbyStand> {
        return safeOutcomeCall(json) { standsApi.getNearbyStand(lat, lng) }.map { it.toDomain() }
    }

    open suspend fun getStates(): Outcome<List<com.exitcreations.exit.core.network.api.StateDto>> {
        return safeOutcomeCall(json) { standsApi.getStates() }.map { it.states }
    }

    open suspend fun getDistricts(stateId: Long): Outcome<List<com.exitcreations.exit.core.network.api.DistrictDto>> {
        return safeOutcomeCall(json) { standsApi.getDistricts(stateId) }.map { it.districts }
    }

    open suspend fun getStands(districtId: Long): Outcome<List<com.exitcreations.exit.core.network.api.StandDto>> {
        return safeOutcomeCall(json) { standsApi.getStands(districtId) }.map { it.stands }
    }

    open suspend fun enterStand(lat: Double, lng: Double): Outcome<Unit> {
        return safeOutcomeCall(json) { standsApi.enterStand(EnterStandRequestDto(lat, lng)) }.map { }
    }

    open suspend fun leaveStand(): Outcome<Unit> {
        val outcome = safeOutcomeCall(json) { standsApi.leaveStand() }
        return when (outcome) {
            is Outcome.Success -> Outcome.Success(Unit)
            is Outcome.Error -> {
                val err = outcome.error
                if (err is AppError.Api && err.httpCode == 409) {
                    Outcome.Success(Unit)
                } else {
                    Outcome.Error(err)
                }
            }
        }
    }

    open suspend fun heartbeat(): Outcome<Unit> {
        return safeOutcomeCall(json) { standsApi.heartbeat() }.map { }
    }

    open suspend fun getDriverStatus(): Outcome<Boolean> {
        return safeOutcomeCall(json) { standsApi.getDriverStatus() }.map { it.status }
    }
}
