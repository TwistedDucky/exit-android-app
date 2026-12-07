package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.model.PageEnvelope
import com.exitcreations.exit.core.model.Paginator
import com.exitcreations.exit.core.network.MediaUrl
import com.exitcreations.exit.core.network.api.SubmitTourismRatingRequestDto
import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.network.api.TourismDjangoApi
import com.exitcreations.exit.core.network.safeOutcomeCall
import kotlinx.serialization.json.Json
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

@Singleton
open class TourismRepository @Inject constructor(
    @Named("tourism") private val tourismApi: TourismApi,
    @Named("api") private val tourismDjangoApi: TourismDjangoApi,
    private val json: Json
) {
    open suspend fun getCategoryCounts(lat: Double, lng: Double): Outcome<Map<String, Int>> {
        return safeOutcomeCall(json) {
            val response = tourismApi.getCategoryCounts(lat, lng)
            response.categories.associate { it.category to it.total }
        }
    }

    open suspend fun searchPlaces(query: String, lat: Double, lng: Double): Outcome<List<PlaceCard>> {
        return safeOutcomeCall(json) {
            val dto = tourismApi.searchPlaces(query = query, lat = lat, lng = lng)
            dto.places.map { placeDto ->
                PlaceCard(
                    uuid = placeDto.uuid,
                    name = placeDto.name,
                    category = placeDto.category,
                    categoryDisplay = CategoryMapping.mapCategoryDisplay(placeDto.category),
                    thumbnail = MediaUrl.normalize(placeDto.thumbnail),
                    averageRating = placeDto.average_rating,
                    distanceMeters = placeDto.distance
                )
            }
        }
    }

    open fun getPlacesPaginator(lat: Double, lng: Double, filter: String): Paginator<PlaceCard> {
        return Paginator(
            initialPage = 1,
            keySelector = { it.uuid },
            onRequest = { page ->
                safeOutcomeCall(json) {
                    val dto = tourismApi.getPlaces(lat = lat, lng = lng, filter = filter, page = page)
                    val domainItems = dto.places.map { placeDto ->
                        PlaceCard(
                            uuid = placeDto.uuid,
                            name = placeDto.name,
                            category = placeDto.category,
                            categoryDisplay = CategoryMapping.mapCategoryDisplay(placeDto.category),
                            thumbnail = MediaUrl.normalize(placeDto.thumbnail),
                            averageRating = placeDto.average_rating,
                            distanceMeters = placeDto.distance
                        )
                    }
                    PageEnvelope(
                        items = domainItems,
                        total = dto.total,
                        page = dto.page,
                        totalPages = dto.totalPages,
                        pageSize = dto.pageSize
                    )
                }
            }
        )
    }

    open suspend fun getPlaceDetail(uuid: String): Outcome<PlaceDetail> {
        return safeOutcomeCall(json) {
            val dto = tourismApi.getPlaceDetail(uuid)
            PlaceDetail(
                uuid = dto.uuid,
                name = dto.name,
                category = dto.category,
                categoryDisplay = CategoryMapping.mapCategoryDisplay(dto.category),
                description = dto.description,
                address = dto.address,
                phone = dto.phone ?: dto.contact_number,
                lat = dto.lat,
                lng = dto.lng,
                thumbnail = MediaUrl.normalize(dto.thumbnail),
                images = dto.images.mapNotNull { MediaUrl.normalize(it) },
                averageRating = dto.average_rating,
                totalRatings = dto.total_ratings,
                isSaved = dto.is_saved,
                price = dto.metadata?.price
            )
        }
    }

    open suspend fun getPlaceRatings(uuid: String, page: Int = 1): Outcome<RatingsPage> {
        return safeOutcomeCall(json) {
            val dto = tourismDjangoApi.getRatings(place = uuid, page = page)
            RatingsPage(
                ratings = dto.ratings.map { ratingDto ->
                    TourismRatingItem(
                        id = ratingDto.id,
                        rating = ratingDto.rating,
                        review = ratingDto.review,
                        reviewer = ratingDto.reviewer ?: "Anonymous",
                        isMine = ratingDto.is_mine,
                        createdAt = ratingDto.created_at,
                        updatedAt = ratingDto.updated_at
                    )
                },
                total = dto.total,
                page = dto.page,
                totalPages = dto.totalPages
            )
        }
    }

    open suspend fun savePlace(uuid: String): Outcome<Unit> {
        return safeOutcomeCall(json) {
            tourismDjangoApi.savePlace(uuid)
            Unit
        }
    }

    open suspend fun deleteSavedPlace(uuid: String): Outcome<Unit> {
        return safeOutcomeCall(json) {
            tourismDjangoApi.deleteSavedPlace(uuid)
            Unit
        }
    }

    open suspend fun getSavedPlaces(): Outcome<List<PlaceCard>> {
        return safeOutcomeCall(json) {
            val dto = tourismApi.getSavedPlaces()
            dto.places.map { placeDto ->
                PlaceCard(
                    uuid = placeDto.uuid,
                    name = placeDto.name,
                    category = placeDto.category,
                    categoryDisplay = CategoryMapping.mapCategoryDisplay(placeDto.category),
                    thumbnail = MediaUrl.normalize(placeDto.thumbnail),
                    averageRating = placeDto.average_rating,
                    distanceMeters = placeDto.distance
                )
            }
        }
    }

    open suspend fun submitRating(placeUuid: String, rating: Int, review: String?): Outcome<Unit> {
        return safeOutcomeCall(json) {
            tourismDjangoApi.submitRating(
                SubmitTourismRatingRequestDto(
                    place = placeUuid,
                    rating = rating,
                    review = review?.trim()?.ifEmpty { null }
                )
            )
            Unit
        }
    }
}
