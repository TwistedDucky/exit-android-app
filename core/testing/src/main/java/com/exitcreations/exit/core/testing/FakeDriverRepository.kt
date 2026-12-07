package com.exitcreations.exit.core.testing

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.DriverDetailsDto
import com.exitcreations.exit.core.ride.DriverRepository

class FakeDriverRepository : DriverRepository(forTesting = true) {
    var getDriverDetailsResult: Outcome<DriverDetailsDto> = Outcome.Success(
        DriverDetailsDto(
            home_stand = 1L,
            home_stand_name = "Kannur Stand",
            driver_name = "Rajesh",
            is_approved = true,
            vehicle_number = "KL 13 AB 1234",
            driver_photo = null,
            average_rating = 4.8,
            total_ratings = 25
        )
    )

    var getDriverDetailsCallCount: Int = 0

    var getRatingsResult: Outcome<com.exitcreations.exit.core.network.api.RatingsResponseDto>? = null
    var getRatingsHandler: ((page: Int) -> Outcome<com.exitcreations.exit.core.network.api.RatingsResponseDto>)? = null

    override suspend fun getRatings(page: Int): Outcome<com.exitcreations.exit.core.network.api.RatingsResponseDto> {
        return getRatingsHandler?.invoke(page) ?: getRatingsResult ?: Outcome.Success(com.exitcreations.exit.core.network.api.RatingsResponseDto(emptyList(), 0, 1, 0, 10))
    }

    override suspend fun getDriverDetails(): Outcome<DriverDetailsDto> {
        getDriverDetailsCallCount++
        return getDriverDetailsResult
    }
}
