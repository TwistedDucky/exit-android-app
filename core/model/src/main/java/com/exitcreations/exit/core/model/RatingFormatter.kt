package com.exitcreations.exit.core.model

import java.util.Locale

object RatingFormatter {
    fun format(averageRating: Double): String {
        return if (averageRating == 0.0) {
            "NEW"
        } else {
            "★ %.1f".format(Locale.US, averageRating)
        }
    }
}
