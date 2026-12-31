package com.exitcreations.exit.core.maps

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.doOnLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.AppConfig
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLibreLatLng
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.Point
import timber.log.Timber

private const val USER_LOCATION_SOURCE_ID = "user-location-source"
private const val USER_LOCATION_HALO_LAYER_ID = "user-location-halo-layer"
private const val USER_LOCATION_DOT_LAYER_ID = "user-location-dot-layer"

fun LatLng?.isValidCoord(): Boolean =
    this != null && lat.isFinite() && lng.isFinite() && (lat != 0.0 || lng != 0.0)

@Composable
fun ExitMapView(
    modifier: Modifier = Modifier,
    userLocation: LatLng? = null,
    centerLocation: LatLng? = null,
    recenterTrigger: Int = 0,
    onCameraIdle: ((LatLng) -> Unit)? = null,
    onCameraMoveStarted: ((Int) -> Unit)? = null,
    onStyleFailed: (() -> Unit)? = null,
    bottomMarginPx: Int = 0
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    val currentOnCameraIdle by rememberUpdatedState(onCameraIdle)
    val currentOnCameraMoveStarted by rememberUpdatedState(onCameraMoveStarted)
    val currentOnStyleFailed by rememberUpdatedState(onStyleFailed)
    val currentUserLocation by rememberUpdatedState(userLocation)

    remember {
        MapTileCacheInitializer.init(context)
        true
    }

    var maplibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyle by remember { mutableStateOf<Style?>(null) }
    var isStyleLoaded by remember { mutableStateOf(false) }

    var hasCenteredOnInitialTarget by remember { mutableStateOf(false) }
    var isInitialCameraApplied by remember { mutableStateOf(false) }

    val mapView = remember {
        MapView(context).apply {
            onCreate(null)
            addOnDidFailLoadingMapListener {
                currentOnStyleFailed?.invoke()
            }

            getMapAsync { map ->
                maplibreMap = map
                map.uiSettings.isRotateGesturesEnabled = false
                map.uiSettings.isTiltGesturesEnabled = false
                map.uiSettings.isCompassEnabled = false
                map.uiSettings.isAttributionEnabled = true
                if (bottomMarginPx > 0) {
                    map.uiSettings.setAttributionMargins(16, 0, 0, bottomMarginPx + 16)
                }

                map.setLatLngBoundsForCameraTarget(
                    org.maplibre.android.geometry.LatLngBounds.from(12.90, 77.60, 8.10, 74.75)
                )
                map.setMinZoomPreference(6.0)

                val userLoc = currentUserLocation
                val initialPos = when {
                    centerLocation.isValidCoord() -> MapLibreLatLng(centerLocation!!.lat, centerLocation.lng)
                    userLoc.isValidCoord() -> MapLibreLatLng(userLoc!!.lat, userLoc.lng)
                    else -> MapLibreLatLng(11.8745, 75.3704)
                }
                val initialZoom = if (centerLocation.isValidCoord() || userLoc.isValidCoord()) 15.0 else 11.5
                map.moveCamera(CameraUpdateFactory.newLatLngZoom(initialPos, initialZoom))

                map.addOnCameraIdleListener {
                    val target = map.cameraPosition.target
                    if (isInitialCameraApplied && isStyleLoaded && target != null) {
                        currentOnCameraIdle?.invoke(LatLng(target.latitude, target.longitude))
                    }
                }

                map.addOnCameraMoveStartedListener { reason ->
                    Timber.d("ExitMap: Camera move started. Reason: $reason, target: ${map.cameraPosition.target?.latitude}, ${map.cameraPosition.target?.longitude}")
                    currentOnCameraMoveStarted?.invoke(reason)
                }

                if (!isStyleLoaded) {
                    val styleUri = "${AppConfig.mapTileBaseUrl.trimEnd('/')}/style/style"
                    map.setStyle(Style.Builder().fromUri(styleUri)) { style ->
                        loadedStyle = style
                        isStyleLoaded = true
                        setupUserLocationLayers(style, currentUserLocation)
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        var isDestroyed = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> {
                    if (!isDestroyed) {
                        isDestroyed = true
                        mapView.onDestroy()
                    }
                }
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapView.onPause()
            mapView.onStop()
            if (!isDestroyed) {
                isDestroyed = true
                mapView.onDestroy()
            }
        }
    }

    LaunchedEffect(userLocation, loadedStyle) {
        val style = loadedStyle
        if (style != null && userLocation.isValidCoord()) {
            updateUserLocationSource(style, userLocation!!)
        }
    }

    LaunchedEffect(centerLocation, userLocation, isStyleLoaded, maplibreMap) {
        val map = maplibreMap
        Timber.d("ExitMap: raw centerLocation=$centerLocation, userLocation=$userLocation, styleLoaded=$isStyleLoaded")
        if (map != null && isStyleLoaded) {
            if (centerLocation.isValidCoord()) {
                mapView.doOnLayout {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(MapLibreLatLng(centerLocation!!.lat, centerLocation.lng), 15.0))
                    hasCenteredOnInitialTarget = true
                    isInitialCameraApplied = true
                }
            } else if (!hasCenteredOnInitialTarget && userLocation.isValidCoord()) {
                mapView.doOnLayout {
                    map.moveCamera(CameraUpdateFactory.newLatLngZoom(MapLibreLatLng(userLocation!!.lat, userLocation.lng), 15.5))
                    hasCenteredOnInitialTarget = true
                    isInitialCameraApplied = true
                }
            } else if (!isInitialCameraApplied) {
                isInitialCameraApplied = true
            }
        }
    }

    LaunchedEffect(recenterTrigger) {
        if (recenterTrigger > 0) {
            val map = maplibreMap
            if (map != null && userLocation.isValidCoord()) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        MapLibreLatLng(userLocation!!.lat, userLocation.lng),
                        15.5
                    )
                )
            }
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}

private fun setupUserLocationLayers(style: Style, userLocation: LatLng?) {
    val initialFeature = userLocation?.takeIf { it.isValidCoord() }?.let {
        Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat))
    }
    val featureCollection = if (initialFeature != null) {
        FeatureCollection.fromFeature(initialFeature)
    } else {
        FeatureCollection.fromFeatures(emptyArray<Feature>())
    }

    if (style.getSource(USER_LOCATION_SOURCE_ID) == null) {
        style.addSource(GeoJsonSource(USER_LOCATION_SOURCE_ID, featureCollection))
    }

    if (style.getLayer(USER_LOCATION_HALO_LAYER_ID) == null) {
        val haloLayer = CircleLayer(USER_LOCATION_HALO_LAYER_ID, USER_LOCATION_SOURCE_ID).apply {
            setProperties(
                PropertyFactory.circleColor(Color.parseColor("#40A8D8E8")),
                PropertyFactory.circleRadius(14f),
                PropertyFactory.circleStrokeColor(Color.parseColor("#80A8D8E8")),
                PropertyFactory.circleStrokeWidth(2f)
            )
        }
        style.addLayer(haloLayer)
    }

    if (style.getLayer(USER_LOCATION_DOT_LAYER_ID) == null) {
        val dotLayer = CircleLayer(USER_LOCATION_DOT_LAYER_ID, USER_LOCATION_SOURCE_ID).apply {
            setProperties(
                PropertyFactory.circleColor(Color.parseColor("#A8D8E8")),
                PropertyFactory.circleRadius(6f),
                PropertyFactory.circleStrokeColor(Color.parseColor("#FFFFFF")),
                PropertyFactory.circleStrokeWidth(2f)
            )
        }
        style.addLayer(dotLayer)
    }
}

private fun updateUserLocationSource(style: Style, userLocation: LatLng) {
    val source = style.getSourceAs<GeoJsonSource>(USER_LOCATION_SOURCE_ID)
    val feature = Feature.fromGeometry(Point.fromLngLat(userLocation.lng, userLocation.lat))
    source?.setGeoJson(FeatureCollection.fromFeature(feature))
}
