package com.exitcreations.exit.core.maps

import android.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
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
import androidx.lifecycle.compose.LocalLifecycleOwner
import org.maplibre.geojson.Point

private const val USER_LOCATION_SOURCE_ID = "user-location-source"
private const val USER_LOCATION_HALO_LAYER_ID = "user-location-halo-layer"
private const val USER_LOCATION_DOT_LAYER_ID = "user-location-dot-layer"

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

    remember {
        MapTileCacheInitializer.init(context)
        true
    }

    var maplibreMap by remember { mutableStateOf<MapLibreMap?>(null) }
    var loadedStyle by remember { mutableStateOf<Style?>(null) }
    var isStyleLoaded by remember { mutableStateOf(false) }

    val mapView = remember {
        MapView(context).apply {
            addOnDidFailLoadingMapListener {
                onStyleFailed?.invoke()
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

                map.addOnCameraIdleListener {
                    val target = map.cameraPosition.target
                    if (target != null) {
                        onCameraIdle?.invoke(LatLng(target.latitude, target.longitude))
                    }
                }

                map.addOnCameraMoveStartedListener { reason ->
                    onCameraMoveStarted?.invoke(reason)
                }

                if (!isStyleLoaded) {
                    val styleUri = "${AppConfig.mapTileBaseUrl.trimEnd('/')}/style/style"
                    map.setStyle(Style.Builder().fromUri(styleUri)) { style ->
                        loadedStyle = style
                        isStyleLoaded = true
                        setupUserLocationLayers(style, userLocation)
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_CREATE -> mapView.onCreate(null)
                Lifecycle.Event.ON_START -> mapView.onStart()
                Lifecycle.Event.ON_RESUME -> mapView.onResume()
                Lifecycle.Event.ON_PAUSE -> mapView.onPause()
                Lifecycle.Event.ON_STOP -> mapView.onStop()
                Lifecycle.Event.ON_DESTROY -> mapView.onDestroy()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }

    var hasCenteredOnUser by remember { mutableStateOf(false) }

    LaunchedEffect(userLocation, isStyleLoaded) {
        val style = loadedStyle
        if (style != null && userLocation != null) {
            updateUserLocationSource(style, userLocation)
            if (!hasCenteredOnUser && centerLocation == null) {
                maplibreMap?.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        MapLibreLatLng(userLocation.lat, userLocation.lng),
                        15.5
                    )
                )
                hasCenteredOnUser = true
            }
        }
    }

    LaunchedEffect(centerLocation) {
        val map = maplibreMap
        val target = centerLocation ?: userLocation
        if (map != null && target != null) {
            map.animateCamera(
                CameraUpdateFactory.newLatLngZoom(
                    MapLibreLatLng(target.lat, target.lng),
                    15.0
                )
            )
        }
    }

    LaunchedEffect(recenterTrigger) {
        if (recenterTrigger > 0) {
            val map = maplibreMap
            val target = userLocation
            if (map != null && target != null) {
                map.animateCamera(
                    CameraUpdateFactory.newLatLngZoom(
                        MapLibreLatLng(target.lat, target.lng),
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
    val initialFeature = userLocation?.let {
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
