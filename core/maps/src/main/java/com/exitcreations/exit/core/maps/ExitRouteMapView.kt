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
import androidx.core.view.doOnLayout
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.exitcreations.exit.core.model.LatLng
import com.exitcreations.exit.core.network.AppConfig
import org.maplibre.android.camera.CameraUpdateFactory
import org.maplibre.android.geometry.LatLng as MapLibreLatLng
import org.maplibre.android.geometry.LatLngBounds
import org.maplibre.android.maps.MapLibreMap
import org.maplibre.android.maps.MapView
import org.maplibre.android.maps.Style
import org.maplibre.android.style.layers.CircleLayer
import org.maplibre.android.style.layers.LineLayer
import org.maplibre.android.style.layers.Property
import org.maplibre.android.style.layers.PropertyFactory
import org.maplibre.android.style.sources.GeoJsonSource
import org.maplibre.geojson.Feature
import org.maplibre.geojson.FeatureCollection
import org.maplibre.geojson.LineString
import org.maplibre.geojson.Point
import timber.log.Timber

private const val ROUTE_PICKUP_SOURCE_ID = "route-pickup-source"
private const val ROUTE_DESTINATION_SOURCE_ID = "route-destination-source"
private const val ROUTE_MARKERS_SOURCE_ID = "route-markers-source"

private const val LINE_PICKUP_LAYER_ID = "line-pickup-layer"
private const val LINE_DESTINATION_LAYER_ID = "line-destination-layer"

private const val DRIVER_DOT_LAYER_ID = "driver-dot-layer"
private const val PICKUP_DOT_LAYER_ID = "pickup-dot-layer"
private const val DESTINATION_DOT_LAYER_ID = "destination-dot-layer"

fun LatLng.isValidCoordinate(): Boolean {
    return !(lat == 0.0 && lng == 0.0) && !lat.isNaN() && !lng.isNaN() && !lat.isInfinite() && !lng.isInfinite()
}

@Composable
fun ExitRouteMapView(
    driverLocation: LatLng?,
    pickupLocation: LatLng?,
    destinationLocation: LatLng?,
    toPickupPolyline: List<LatLng>?,
    toDestinationPolyline: List<LatLng>?,
    modifier: Modifier = Modifier,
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
            onCreate(null)
            addOnDidFailLoadingMapListener { err ->
                Timber.e("ExitRouteMapView failed to load map: $err")
            }
            getMapAsync { map ->
                maplibreMap = map
                map.uiSettings.isRotateGesturesEnabled = false
                map.uiSettings.isTiltGesturesEnabled = false
                map.uiSettings.isCompassEnabled = false
                map.uiSettings.isAttributionEnabled = true
                map.setMaxZoomPreference(16.5)
                if (bottomMarginPx > 0) {
                    map.uiSettings.setAttributionMargins(16, 0, 0, bottomMarginPx + 16)
                }

                if (!isStyleLoaded) {
                    val styleUri = "${AppConfig.mapTileBaseUrl.trimEnd('/')}/style/style"
                    Timber.d("ExitRouteMapView loading styleUri: $styleUri")
                    map.setStyle(Style.Builder().fromUri(styleUri)) { style ->
                        loadedStyle = style
                        isStyleLoaded = true
                    }
                }
            }
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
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
            mapView.onPause()
            mapView.onStop()
            mapView.onDestroy()
        }
    }

    var hasFramedInitially by remember { mutableStateOf(false) }

    LaunchedEffect(isStyleLoaded, driverLocation, pickupLocation, destinationLocation, toPickupPolyline, toDestinationPolyline) {
        val style = loadedStyle
        val map = maplibreMap
        if (style != null && map != null) {
            updateRoute(
                style = style,
                driverLocation = driverLocation,
                pickupLocation = pickupLocation,
                destinationLocation = destinationLocation,
                toPickupPolyline = toPickupPolyline,
                toDestinationPolyline = toDestinationPolyline
            )

            val validDriver = driverLocation?.takeIf { it.isValidCoordinate() }
            val validPickup = pickupLocation?.takeIf { it.isValidCoordinate() }
            val validDestination = destinationLocation?.takeIf { it.isValidCoordinate() }

            val validToPickupPolyline = toPickupPolyline?.filter { it.isValidCoordinate() }
            val validToDestinationPolyline = toDestinationPolyline?.filter { it.isValidCoordinate() }

            val allPoints = mutableListOf<MapLibreLatLng>()
            validDriver?.let { allPoints.add(MapLibreLatLng(it.lat, it.lng)) }
            validPickup?.let { allPoints.add(MapLibreLatLng(it.lat, it.lng)) }
            validDestination?.let { allPoints.add(MapLibreLatLng(it.lat, it.lng)) }
            validToPickupPolyline?.forEach { allPoints.add(MapLibreLatLng(it.lat, it.lng)) }
            validToDestinationPolyline?.forEach { allPoints.add(MapLibreLatLng(it.lat, it.lng)) }

            val distinctPoints = allPoints.distinctBy { Pair(it.latitude, it.longitude) }

            if (distinctPoints.isEmpty()) return@LaunchedEffect

            val fitCamera = {
                val cameraUpdate = if (distinctPoints.size == 1) {
                    CameraUpdateFactory.newLatLngZoom(distinctPoints.first(), 15.0)
                } else {
                    val bounds = LatLngBounds.Builder().includes(distinctPoints).build()

                    val density = context.resources.displayMetrics.density
                    val basePadPx = (32 * density).toInt()
                    var leftPad = basePadPx
                    var topPad = basePadPx
                    var rightPad = basePadPx
                    var bottomPad = basePadPx + bottomMarginPx

                    if (mapView.width > 0 && mapView.height > 0) {
                        val maxHPadTotal = mapView.width * 0.45f
                        if ((leftPad + rightPad) >= maxHPadTotal) {
                            val maxPadEach = (maxHPadTotal / 2f).toInt()
                            leftPad = leftPad.coerceAtMost(maxPadEach)
                            rightPad = rightPad.coerceAtMost(maxPadEach)
                        }

                        val maxVPadTotal = mapView.height * 0.55f
                        if ((topPad + bottomPad) >= maxVPadTotal) {
                            val scale = maxVPadTotal / (topPad + bottomPad).toFloat()
                            topPad = (topPad * scale).toInt()
                            bottomPad = (bottomPad * scale).toInt()
                        }
                    }

                    CameraUpdateFactory.newLatLngBounds(bounds, leftPad, topPad, rightPad, bottomPad)
                }

                if (!hasFramedInitially) {
                    map.moveCamera(cameraUpdate)
                    hasFramedInitially = true
                } else {
                    map.animateCamera(cameraUpdate, 500)
                }
            }

            if (mapView.width > 0 && mapView.height > 0) {
                fitCamera()
            } else {
                mapView.doOnLayout {
                    fitCamera()
                }
            }
        }
    }

    AndroidView(
        factory = { mapView },
        modifier = modifier
    )
}

private fun updateRoute(
    style: Style,
    driverLocation: LatLng?,
    pickupLocation: LatLng?,
    destinationLocation: LatLng?,
    toPickupPolyline: List<LatLng>?,
    toDestinationPolyline: List<LatLng>?
) {
    val validDriver = driverLocation?.takeIf { it.isValidCoordinate() }
    val validPickup = pickupLocation?.takeIf { it.isValidCoordinate() }
    val validDestination = destinationLocation?.takeIf { it.isValidCoordinate() }

    val validToPickupPolyline = toPickupPolyline?.filter { it.isValidCoordinate() }
    val validToDestinationPolyline = toDestinationPolyline?.filter { it.isValidCoordinate() }

    // 1. To Pickup Line
    val pickupLinePts = mutableListOf<Point>()
    if (!validToPickupPolyline.isNullOrEmpty()) {
        pickupLinePts.addAll(validToPickupPolyline.map { Point.fromLngLat(it.lng, it.lat) })
    } else if (validDriver != null && validPickup != null) {
        pickupLinePts.add(Point.fromLngLat(validDriver.lng, validDriver.lat))
        pickupLinePts.add(Point.fromLngLat(validPickup.lng, validPickup.lat))
    }

    val pickupSource = style.getSourceAs<GeoJsonSource>(ROUTE_PICKUP_SOURCE_ID)
        ?: GeoJsonSource(ROUTE_PICKUP_SOURCE_ID).also { style.addSource(it) }

    if (pickupLinePts.size >= 2) {
        pickupSource.setGeoJson(FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(pickupLinePts))))
    } else {
        pickupSource.setGeoJson(FeatureCollection.fromFeatures(emptyArray()))
    }

    if (style.getLayer(LINE_PICKUP_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(LINE_PICKUP_LAYER_ID, ROUTE_PICKUP_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(Color.parseColor("#C6FF00")), // Acid
                PropertyFactory.lineWidth(4f),
                PropertyFactory.lineDasharray(arrayOf(2f, 2f)) // Dashed
            )
        )
    }

    // 2. To Destination Line
    val destLinePts = mutableListOf<Point>()
    if (!validToDestinationPolyline.isNullOrEmpty()) {
        destLinePts.addAll(validToDestinationPolyline.map { Point.fromLngLat(it.lng, it.lat) })
    } else if (validPickup != null && validDestination != null) {
        destLinePts.add(Point.fromLngLat(validPickup.lng, validPickup.lat))
        destLinePts.add(Point.fromLngLat(validDestination.lng, validDestination.lat))
    }

    val destSource = style.getSourceAs<GeoJsonSource>(ROUTE_DESTINATION_SOURCE_ID)
        ?: GeoJsonSource(ROUTE_DESTINATION_SOURCE_ID).also { style.addSource(it) }

    if (destLinePts.size >= 2) {
        destSource.setGeoJson(FeatureCollection.fromFeature(Feature.fromGeometry(LineString.fromLngLats(destLinePts))))
    } else {
        destSource.setGeoJson(FeatureCollection.fromFeatures(emptyArray()))
    }

    if (style.getLayer(LINE_DESTINATION_LAYER_ID) == null) {
        style.addLayer(
            LineLayer(LINE_DESTINATION_LAYER_ID, ROUTE_DESTINATION_SOURCE_ID).withProperties(
                PropertyFactory.lineColor(Color.parseColor("#FF5C00")), // Orange
                PropertyFactory.lineWidth(4f),
                PropertyFactory.lineCap(Property.LINE_CAP_ROUND),
                PropertyFactory.lineJoin(Property.LINE_JOIN_ROUND)
            )
        )
    }

    // 3. Markers
    val features = mutableListOf<Feature>()

    validDriver?.let {
        val f = Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat))
        f.addStringProperty("type", "driver")
        features.add(f)
    }

    validPickup?.let {
        val pickupF = Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat))
        pickupF.addStringProperty("type", "pickup")
        features.add(pickupF)
    }

    validDestination?.let {
        val destF = Feature.fromGeometry(Point.fromLngLat(it.lng, it.lat))
        destF.addStringProperty("type", "destination")
        features.add(destF)
    }

    val markerSource = style.getSourceAs<GeoJsonSource>(ROUTE_MARKERS_SOURCE_ID)
        ?: GeoJsonSource(ROUTE_MARKERS_SOURCE_ID).also { style.addSource(it) }
    markerSource.setGeoJson(FeatureCollection.fromFeatures(features))

    if (style.getLayer(DRIVER_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(DRIVER_DOT_LAYER_ID, ROUTE_MARKERS_SOURCE_ID).withProperties(
                PropertyFactory.circleColor(Color.parseColor("#C6FF00")), // Acid
                PropertyFactory.circleRadius(6f)
            ).withFilter(org.maplibre.android.style.expressions.Expression.eq(org.maplibre.android.style.expressions.Expression.get("type"), "driver"))
        )
    }

    if (style.getLayer(PICKUP_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(PICKUP_DOT_LAYER_ID, ROUTE_MARKERS_SOURCE_ID).withProperties(
                PropertyFactory.circleColor(Color.parseColor("#FFFFFF")), // White
                PropertyFactory.circleRadius(6f),
                PropertyFactory.circleStrokeColor(Color.parseColor("#070B0B")), // Night
                PropertyFactory.circleStrokeWidth(2f)
            ).withFilter(org.maplibre.android.style.expressions.Expression.eq(org.maplibre.android.style.expressions.Expression.get("type"), "pickup"))
        )
    }

    if (style.getLayer(DESTINATION_DOT_LAYER_ID) == null) {
        style.addLayer(
            CircleLayer(DESTINATION_DOT_LAYER_ID, ROUTE_MARKERS_SOURCE_ID).withProperties(
                PropertyFactory.circleColor(Color.parseColor("#FF5C00")), // Orange
                PropertyFactory.circleRadius(6f)
            ).withFilter(org.maplibre.android.style.expressions.Expression.eq(org.maplibre.android.style.expressions.Expression.get("type"), "destination"))
        )
    }
}
