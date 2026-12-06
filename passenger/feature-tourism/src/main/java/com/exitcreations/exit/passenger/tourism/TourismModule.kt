package com.exitcreations.exit.passenger.tourism

import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.network.api.TourismDjangoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object TourismModule {

    @Provides
    @Singleton
    fun provideTourismRepository(
        @Named("tourism") tourismApi: TourismApi,
        @Named("api") tourismDjangoApi: TourismDjangoApi,
        json: Json
    ): TourismRepository {
        return TourismRepository(tourismApi, tourismDjangoApi, json)
    }
}
