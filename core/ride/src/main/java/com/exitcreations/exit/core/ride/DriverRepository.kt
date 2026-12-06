package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DriverApi
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.network.safeOutcomeCall
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
open class DriverRepository private constructor(
    private val driverApi: DriverApi?,
    private val json: Json,
    dummy: Int
) {
    @Inject
    constructor(
        @Named("api") driverApi: DriverApi,
        json: Json
    ) : this(driverApi as DriverApi?, json, 0)

    protected constructor(forTesting: Boolean) : this(
        java.lang.reflect.Proxy.newProxyInstance(
            DriverApi::class.java.classLoader,
            arrayOf(DriverApi::class.java)
        ) { _, _, _ -> null } as DriverApi,
        Json { ignoreUnknownKeys = true },
        1
    )

    open suspend fun getDriverDetails(): Outcome<DriverDetailsDto> {
        val api = driverApi ?: throw IllegalStateException("DriverApi not provided")
        return safeOutcomeCall(json) { api.getDetails() }
    }

    open suspend fun getRatings(page: Int): Outcome<com.exitcreations.exit.core.network.api.RatingsResponseDto> {
        val api = driverApi ?: throw IllegalStateException("DriverApi not provided")
        return safeOutcomeCall(json) { api.getRatings(page) }
    }
}
