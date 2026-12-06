package com.exitcreations.exit.core.model

import org.junit.Assert.assertEquals
import org.junit.Test

class DistanceFormatterTest {

    @Test
    fun formatKm_formatsWithOneDecimal() {
        assertEquals("6.4 km", DistanceFormatter.formatKm(6.421))
        assertEquals("12.0 km", DistanceFormatter.formatKm(12.0))
    }

    @Test
    fun formatPlaceDistance_under1000m_showsMeters() {
        assertEquals("980 m", DistanceFormatter.formatPlaceDistance(980))
        assertEquals("50 m", DistanceFormatter.formatPlaceDistance(50))
    }

    @Test
    fun formatPlaceDistance_over1000m_showsKm() {
        assertEquals("1.2 km", DistanceFormatter.formatPlaceDistance(1200))
        assertEquals("5.0 km", DistanceFormatter.formatPlaceDistance(5000))
    }

    @Test
    fun formatStandDistance_under1000m_showsMetersAway() {
        assertEquals("944 m away", DistanceFormatter.formatStandDistance(944))
    }

    @Test
    fun formatStandDistance_over1000m_showsKmAway() {
        assertEquals("2.5 km away", DistanceFormatter.formatStandDistance(2500))
    }
}
