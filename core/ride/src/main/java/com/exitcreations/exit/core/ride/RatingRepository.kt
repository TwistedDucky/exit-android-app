package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.map
import com.exitcreations.exit.core.network.safeOutcomeCall
import com.exitcreations.exit.core.network.api.DriverApi
import com.exitcreations.exit.core.network.api.SubmitRatingRequestDto
import com.exitcreations.exit.core.network.api.RatingDto
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named

class RatingRepository @Inject constructor(
    @Named("api") private val driverApi: DriverApi,
    private val json: Json
) {
    suspend fun submitRating(rideId: Long, rating: Int, review: String?): Outcome<RatingDto> {
        return safeOutcomeCall(json) {
            driverApi.submitRating(SubmitRatingRequestDto(rideId, rating, review))
        }
    }
}
