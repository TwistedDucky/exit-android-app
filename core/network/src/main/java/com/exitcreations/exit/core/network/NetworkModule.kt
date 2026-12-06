package com.exitcreations.exit.core.network

import com.exitcreations.exit.core.network.api.AuthApi
import com.exitcreations.exit.core.network.api.DriverApi
import com.exitcreations.exit.core.network.api.RideApi
import com.exitcreations.exit.core.network.api.StandsApi
import com.exitcreations.exit.core.network.api.TourismApi
import com.exitcreations.exit.core.network.api.TourismDjangoApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Invocation
import java.util.concurrent.TimeUnit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {

    @Provides
    @Singleton
    fun provideJson(): Json = Json {
        ignoreUnknownKeys = true
        coerceInputValues = true
        explicitNulls = false
    }

    @Provides
    @Singleton
    @Named("bare")
    fun provideBareOkHttpClient(): OkHttpClient {
        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()
    }

    @Provides
    @Singleton
    fun provideOkHttpClient(
        tokenProvider: TokenProvider,
        @Named("bare") bareOkHttpClient: dagger.Lazy<OkHttpClient>,
        json: Json
    ): OkHttpClient {
        val loggingInterceptor = HttpLoggingInterceptor().apply {
            level = if (BuildConfig.DEBUG) HttpLoggingInterceptor.Level.BODY else HttpLoggingInterceptor.Level.NONE
            redactHeader("Authorization")
        }

        return OkHttpClient.Builder()
            .connectTimeout(10, TimeUnit.SECONDS)
            .readTimeout(20, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .addInterceptor(AuthInterceptor(tokenProvider))
            .authenticator(TokenAuthenticator(tokenProvider, bareOkHttpClient, json))
            .addInterceptor(loggingInterceptor)
            .addInterceptor { chain ->
                val request = chain.request()
                val timeoutTag = request.tag(Invocation::class.java)?.method()?.getAnnotation(WriteTimeout::class.java)
                if (timeoutTag != null) {
                    val newChain = chain.withWriteTimeout(timeoutTag.seconds, TimeUnit.SECONDS)
                    newChain.proceed(request)
                } else {
                    chain.proceed(request)
                }
            }
            .build()
    }

    @Provides
    @Singleton
    @Named("api")
    fun provideApiRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AppConfig.apiBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    @Named("tourism")
    fun provideTourismRetrofit(
        okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit {
        return Retrofit.Builder()
            .baseUrl(AppConfig.tourismBaseUrl)
            .client(okHttpClient)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
    }

    @Provides
    @Singleton
    @Named("api")
    fun provideAuthApi(@Named("api") retrofit: Retrofit): AuthApi =
        retrofit.create(AuthApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideStandsApi(@Named("api") retrofit: Retrofit): StandsApi =
        retrofit.create(StandsApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideRideApi(@Named("api") retrofit: Retrofit): RideApi =
        retrofit.create(RideApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideDriverApi(@Named("api") retrofit: Retrofit): DriverApi =
        retrofit.create(DriverApi::class.java)

    @Provides
    @Singleton
    @Named("api")
    fun provideTourismDjangoApi(@Named("api") retrofit: Retrofit): TourismDjangoApi =
        retrofit.create(TourismDjangoApi::class.java)

    @Provides
    @Singleton
    @Named("tourism")
    fun provideTourismApi(@Named("tourism") retrofit: Retrofit): TourismApi =
        retrofit.create(TourismApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class ConnectivityModule {
    @dagger.Binds
    @Singleton
    abstract fun bindConnectivityObserver(impl: NetworkConnectivityObserver): ConnectivityObserver
}
