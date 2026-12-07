package com.exitcreations.exit.core.network.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TourismApi {
    @GET("places/")
    suspend fun getPlaces(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double,
        @Query("filter") filter: String,
        @Query("page") page: Int
    ): PlacesResponseDto

    @GET("categories/counts")
    suspend fun getCategoryCounts(
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): CategoryCountsResponseDto

    @GET("places/search")
    suspend fun searchPlaces(
        @Query("q") query: String,
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): PlacesSearchResponseDto

    @GET("geo/suggest")
    suspend fun suggestGeo(
        @Query("q") query: String,
        @Query("lat") lat: Double,
        @Query("lng") lng: Double
    ): GeoSuggestResponseDto

    @GET("place/{uuid}")
    suspend fun getPlaceDetail(@Path("uuid") uuid: String): PlaceDetailDto

    @GET("saved")
    suspend fun getSavedPlaces(): SavedPlacesResponseDto
}

@Serializable
data class PlacesResponseDto(
    @SerialName("places") val places: List<PlaceCardDto> = emptyList(),
    @SerialName("total") val total: Int = 0,
    @SerialName("page") val page: Int = 1,
    @SerialName("total_pages") val totalPages: Int = 1,
    @SerialName("page_size") val pageSize: Int = 10
)

@Serializable
data class PlacesSearchResponseDto(
    val places: List<PlaceCardDto> = emptyList()
)

typealias PlacesListResponseDto = PlacesSearchResponseDto

@Serializable
data class PlaceCardDto(
    val uuid: String,
    val name: String,
    val category: String,
    val thumbnail: String? = null,
    val average_rating: Double = 0.0,
    val distance: Double? = null
)

typealias PlaceDto = PlaceCardDto

@Serializable
data class CategoryCountsResponseDto(
    val categories: List<CategoryCountDto>
)

@Serializable
data class CategoryCountDto(
    val category: String,
    val total: Int
)

@Serializable
data class GeoSuggestResponseDto(
    val results: List<GeoItemDto> = emptyList(),
    val items: List<GeoItemDto> = emptyList()
) {
    val allItems: List<GeoItemDto> get() = results.ifEmpty { items }
}

@Serializable
data class GeoItemDto(
    val id: String? = null,
    val name: String,
    val label: String? = null,
    val address: String? = null,
    val lat: Double,
    val lng: Double,
    val distance_meters: Double? = null
) {
    val displayAddress: String get() = label ?: address ?: ""
}

@Serializable
data class PlaceDetailDto(
    val uuid: String,
    val name: String,
    val category: String,
    val description: String? = null,
    val address: String? = null,
    val phone: String? = null,
    val contact_number: String? = null,
    val lat: Double,
    val lng: Double,
    val thumbnail: String? = null,
    val images: List<String> = emptyList(),
    val average_rating: Double = 0.0,
    val total_ratings: Int = 0,
    val is_saved: Boolean = false,
    val metadata: PlaceMetadataDto? = null
)

@Serializable
data class PlaceMetadataDto(
    val price: Double? = 0.0
)

@Serializable
data class SavedPlacesResponseDto(
    val places: List<PlaceCardDto> = emptyList()
)
