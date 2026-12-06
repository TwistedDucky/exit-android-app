package com.exitcreations.exit.core.model

import org.junit.Assert.assertEquals
import org.junit.Test
import java.math.BigDecimal

class FareFormatterTest {

    @Test
    fun formatString_stripsZeroDecimals() {
        assertEquals("₹85", FareFormatter.format("85.00"))
        assertEquals("₹85", FareFormatter.format("85"))
        assertEquals("₹85", FareFormatter.format("85.0"))
    }

    @Test
    fun formatString_keepsNonZeroDecimals() {
        assertEquals("₹50.06", FareFormatter.format("50.06"))
        assertEquals("₹50.60", FareFormatter.format("50.6"))
        assertEquals("₹123.45", FareFormatter.format("123.45"))
    }

    @Test
    fun formatBigDecimal_handlesExactValues() {
        assertEquals("₹85", FareFormatter.format(BigDecimal("85.00")))
        assertEquals("₹50.06", FareFormatter.format(BigDecimal("50.06")))
    }

    @Test
    fun formatNullOrBlank_returnsZero() {
        assertEquals("₹0", FareFormatter.format(null as String?))
        assertEquals("₹0", FareFormatter.format(""))
        assertEquals("₹0", FareFormatter.format(null as BigDecimal?))
    }
}
