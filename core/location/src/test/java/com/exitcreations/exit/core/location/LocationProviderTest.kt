package com.exitcreations.exit.core.location

import android.content.Context
import android.location.Location
import android.location.LocationManager
import com.exitcreations.exit.core.model.LatLng
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.tasks.Tasks
import io.mockk.every
import io.mockk.mockk
import io.mockk.mockkStatic
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

class LocationProviderTest {

    private lateinit var context: Context
    private lateinit var locationManager: LocationManager
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private lateinit var provider: LocationProvider

    @Before
    fun setup() {
        context = mockk(relaxed = true)
        locationManager = mockk(relaxed = true)
        fusedLocationClient = mockk(relaxed = true)

        every { context.getSystemService(Context.LOCATION_SERVICE) } returns locationManager
        every { locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER) } returns true

        mockkStatic(LocationServices::class)
        every { LocationServices.getFusedLocationProviderClient(any<Context>()) } returns fusedLocationClient

        provider = LocationProvider(context)
    }

    @Test
    fun testIsGpsEnabled() {
        assertEquals(true, provider.isGpsEnabled())
    }

    @Test
    fun testGetCurrentLocation_fallbackToFreshLocation() = runTest {
        // Return null for last location to force a fresh location request
        every { fusedLocationClient.lastLocation } returns Tasks.forResult(null)

        val freshLocation = mockk<Location>(relaxed = true) {
            every { latitude } returns 3.0
            every { longitude } returns 4.0
        }
        
        every { 
            fusedLocationClient.getCurrentLocation(any<com.google.android.gms.location.CurrentLocationRequest>(), any<com.google.android.gms.tasks.CancellationToken>()) 
        } returns Tasks.forResult(freshLocation)

        val result = provider.getCurrentLocation()
        assertEquals(LatLng(3.0, 4.0), result)
    }
}
