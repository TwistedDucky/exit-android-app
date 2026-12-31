package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.network.api.PlaceDetailDto
import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.network.api.TourismDjangoApi
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.Json
import org.junit.Assert.assertEquals
import org.junit.Test

class TourismRepositoryTest {

    private val tourismApi = mockk<TourismApi>()
    private val tourismDjangoApi = mockk<TourismDjangoApi>()
    private val json = Json { ignoreUnknownKeys = true }
    private val repository = TourismRepository(tourismApi, tourismDjangoApi, json)

    @Test
    fun getPlaceDetail_preservesCoordinatesDirectlyFromDto() = runTest {
        val dto = PlaceDetailDto(
            uuid = "123",
            name = "Test Place",
            category = "BEACH",
            lat = 11.8745,
            lng = 75.3704
        )
        coEvery { tourismApi.getPlaceDetail("123") } returns dto

        val outcome = repository.getPlaceDetail("123")
        require(outcome is Outcome.Success)

        val detail = outcome.data
        assertEquals(11.8745, detail.lat, 0.0001)
        assertEquals(75.3704, detail.lng, 0.0001)
    }
}
