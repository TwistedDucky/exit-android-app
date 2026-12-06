package com.exitcreations.exit.core.model

import java.math.BigDecimal
import java.math.RoundingMode

object FareFormatter {
    fun format(fare: String?): String {
        if (fare.isNullOrBlank()) return "₹0"
        val trimmed = fare.trim()
        return try {
            format(BigDecimal(trimmed))
        } catch (_: Exception) {
            "₹$trimmed"
        }
    }

    fun format(fare: BigDecimal?): String {
        if (fare == null) return "₹0"
        val scaled = fare.stripTrailingZeros()
        return if (scaled.scale() <= 0) {
            "₹${scaled.toPlainString()}"
        } else {
            val rounded = fare.setScale(2, RoundingMode.HALF_UP)
            val plain = rounded.toPlainString()
            if (plain.endsWith(".00")) {
                "₹${plain.substringBefore(".00")}"
            } else {
                "₹$plain"
            }
        }
    }
}
