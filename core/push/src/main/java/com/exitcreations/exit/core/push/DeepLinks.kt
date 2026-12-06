package com.exitcreations.exit.core.push

object DeepLinks {
    const val SCHEME = "exit"
    
    fun offer(rideId: String): String = "$SCHEME://offer/$rideId"
    fun ride(rideId: String): String = "$SCHEME://ride/$rideId"
}
