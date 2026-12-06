package com.exitcreations.exit.core.maps

import android.content.Context
import okhttp3.Cache
import okhttp3.OkHttpClient
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil
import java.io.File

object MapTileCacheInitializer {
    private var isInitialized = false

    fun init(context: Context) {
        if (isInitialized) return
        synchronized(this) {
            if (isInitialized) return
            MapLibre.getInstance(context.applicationContext)

            val cacheDir = File(context.applicationContext.cacheDir, "maplibre_tile_cache")
            val cache = Cache(cacheDir, 100L * 1024 * 1024) // 100 MB disk cache

            val okHttpClient = OkHttpClient.Builder()
                .cache(cache)
                .addNetworkInterceptor { chain ->
                    val originalResponse = chain.proceed(chain.request())
                    originalResponse.newBuilder()
                        .header("Cache-Control", "public, max-age=604800")
                        .build()
                }
                .build()

            HttpRequestUtil.setOkHttpClient(okHttpClient)
            isInitialized = true
        }
    }
}
