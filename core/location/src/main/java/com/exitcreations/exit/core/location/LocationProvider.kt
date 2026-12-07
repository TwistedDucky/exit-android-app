package com.exitcreations.exit.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.Location
import android.location.LocationManager
import android.os.SystemClock
import com.exitcreations.exit.core.model.LatLng
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.Granularity
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
open class LocationProvider @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val fusedLocationClient: FusedLocationProviderClient by lazy {
        LocationServices.getFusedLocationProviderClient(context)
    }

    private val locationManager: LocationManager by lazy {
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    }

    open fun isGpsEnabled(): Boolean {
        return try {
            locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)
        } catch (e: Exception) {
            false
        }
    }

    private val latestLocation = MutableStateFlow<Location?>(null)

    @SuppressLint("MissingPermission")
    open val locationFlow: Flow<Location> = callbackFlow {
        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                result.lastLocation?.let {
                    latestLocation.value = it
                    trySend(it)
                }
            }
        }

        if (isGpsEnabled()) {
            try {
                val request = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 3_000L)
                    .setMinUpdateIntervalMillis(1_500L)
                    .setMinUpdateDistanceMeters(3f)
                    .setWaitForAccurateLocation(false)
                    .build()
                fusedLocationClient.requestLocationUpdates(request, callback, context.mainLooper)
            } catch (e: Exception) {
                // Ignore
            }
        }

        awaitClose {
            fusedLocationClient.removeLocationUpdates(callback)
        }
    }

    @SuppressLint("MissingPermission")
    open suspend fun getCurrentLocation(): LatLng? {
        if (!isGpsEnabled()) return null

        try {
            val lastLoc = fusedLocationClient.lastLocation.await()
            if (lastLoc != null) {
                val ageNanos = SystemClock.elapsedRealtimeNanos() - lastLoc.elapsedRealtimeNanos
                val ageSeconds = ageNanos / 1_000_000_000L
                if (ageSeconds < 30 && lastLoc.accuracy <= 100f) {
                    return LatLng(lastLoc.latitude, lastLoc.longitude)
                }
            }
        } catch (e: Exception) {}

        val freshLoc = withTimeoutOrNull(8_000L) {
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .setGranularity(Granularity.GRANULARITY_FINE)
                .setMaxUpdateAgeMillis(0L)
                .build()

            try {
                fusedLocationClient.getCurrentLocation(request, null).await()
            } catch (e: Exception) {
                null
            }
        }

        if (freshLoc != null) {
            return LatLng(freshLoc.latitude, freshLoc.longitude)
        }

        return latestLocation.value?.let { LatLng(it.latitude, it.longitude) }
    }
}
