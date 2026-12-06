package com.exitcreations.exit.core.network

object AppConfig {
    var apiBaseUrl: String = BuildConfig.API_BASE_URL
    var tourismBaseUrl: String = BuildConfig.TOURISM_BASE_URL
    var mapTileBaseUrl: String = BuildConfig.MAP_TILE_BASE_URL
    val mapBaseUrl: String get() = mapTileBaseUrl
}
