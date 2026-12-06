package com.exitcreations.exit.core.model

import java.util.Locale

object DistanceFormatter {
    fun formatKm(distanceKm: Double): String {
        return "%.1f km".format(Locale.US, distanceKm)
    }

    fun formatPlaceDistance(meters: Int): String {
        return if (meters < 1000) {
            "$meters m"
        } else {
            "%.1f km".format(Locale.US, meters / 1000.0)
        }
    }

    fun formatStandDistance(meters: Int): String {
        return if (meters < 1000) {
            "$meters m away"
        } else {
            "%.1f km away".format(Locale.US, meters / 1000.0)
        }
    }
}
