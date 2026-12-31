package com.exitcreations.exit.core.maps

import android.content.Context
import okhttp3.Cache
import okhttp3.OkHttpClient
import okhttp3.ResponseBody.Companion.toResponseBody
import org.maplibre.android.MapLibre
import org.maplibre.android.module.http.HttpRequestUtil
import org.json.JSONObject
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
                .addInterceptor { chain ->
                    val request = chain.request()
                    val response = chain.proceed(request)
                    if (request.url.encodedPath.endsWith("/style/style")) {
                        val bodyString = response.body?.string()
                        if (bodyString != null) {
                            try {
                                val json = JSONObject(bodyString)
                                val sources = json.optJSONObject("sources")
                                if (sources != null) {
                                    val keys = sources.keys()
                                    while (keys.hasNext()) {
                                        val key = keys.next()
                                        val source = sources.optJSONObject(key)
                                        if (source != null && source.optString("type") == "vector") {
                                            source.put("maxzoom", 14)
                                        }
                                    }
                                }
                                val newBody = json.toString().toResponseBody(response.body?.contentType())
                                return@addInterceptor response.newBuilder().body(newBody).build()
                            } catch (e: Exception) {
                                // Fallback to original
                            }
                        }
                    }
                    response
                }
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
