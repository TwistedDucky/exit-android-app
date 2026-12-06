package com.exitcreations.exit.core.ride

enum class RideStatus(val rawValue: String) {
    PENDING("PENDING"),
    ACCEPTED("ACCEPTED"),
    COMPLETED("COMPLETED"),
    CANCELLED("CANCELLED"),
    TIMED_OUT("TIMED_OUT");

    companion object {
        fun fromString(value: String): RideStatus {
            return entries.find { it.rawValue == value } ?: PENDING
        }
    }
}
