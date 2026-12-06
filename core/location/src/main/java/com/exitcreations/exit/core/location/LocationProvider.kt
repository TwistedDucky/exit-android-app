package com.exitcreations.exit.core.location

import android.annotation.SuppressLint
import android.content.Context
import android.location.LocationManager
import com.exitcreations.exit.core.model.LatLng
import com.google.android.gms.location.CurrentLocationRequest
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import dagger.hilt.android.qualifiers.ApplicationContext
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

    @SuppressLint("MissingPermission")
    open suspend fun getCurrentLocation(): LatLng? {
        if (!isGpsEnabled()) return null

        val currentLocation = withTimeoutOrNull(10_000L) {
            val request = CurrentLocationRequest.Builder()
                .setPriority(Priority.PRIORITY_HIGH_ACCURACY)
                .build()

            try {
                fusedLocationClient.getCurrentLocation(request, null).await()
            } catch (e: Exception) {
                null
            }
        }

        if (currentLocation != null) {
            return LatLng(currentLocation.latitude, currentLocation.longitude)
        }

        // Fallback to last location
        val lastLocation = try {
            fusedLocationClient.lastLocation.await()
        } catch (e: Exception) {
            null
        }

        return lastLocation?.let { LatLng(it.latitude, it.longitude) }
    }
}
