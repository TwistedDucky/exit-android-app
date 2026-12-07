package com.exitcreations.exit.passenger.tourism

data class PlaceCard(
    val uuid: String,
    val name: String,
    val category: String,
    val categoryDisplay: String,
    val thumbnail: String?,
    val averageRating: Double,
    val distanceMeters: Double? = null
)

data class CategoryCount(
    val categoryKey: String,
    val count: Int
)

data class PlaceDetail(
    val uuid: String,
    val name: String,
    val category: String,
    val categoryDisplay: String,
    val description: String?,
    val address: String?,
    val phone: String?,
    val lat: Double,
    val lng: Double,
    val thumbnail: String?,
    val images: List<String>,
    val averageRating: Double,
    val totalRatings: Int,
    val isSaved: Boolean,
    val price: Double? = null
)

data class TourismRatingItem(
    val id: Long,
    val rating: Int,
    val review: String?,
    val reviewer: String,
    val isMine: Boolean,
    val createdAt: String,
    val updatedAt: String
)

data class RatingsPage(
    val ratings: List<TourismRatingItem>,
    val total: Int,
    val page: Int,
    val totalPages: Int
)
