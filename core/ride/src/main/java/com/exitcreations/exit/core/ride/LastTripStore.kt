package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.LatLng
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LastTripStore @Inject constructor() {
    var lastPickup: LatLng? = null
    var lastDestination: LatLng? = null
    var lastDestinationName: String? = null
}
