package com.exitcreations.exit.core.push

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class AppNavigator @Inject constructor() {
    private val _commands = MutableSharedFlow<NavCommand>(extraBufferCapacity = 1)
    val commands = _commands.asSharedFlow()

    fun openOffer(rideId: String) {
        _commands.tryEmit(NavCommand.OpenOffer(rideId))
    }

    fun openRide(rideId: String) {
        _commands.tryEmit(NavCommand.OpenRide(rideId))
    }

    fun handleIntent(intent: android.content.Intent) {
        val rideId = intent.getStringExtra("ride_id")
        val type = intent.getStringExtra("type")
        if (!rideId.isNullOrEmpty()) {
            if (type == "RIDE_OFFER" || type == "RIDE_REQUEST") {
                openOffer(rideId)
            } else {
                openRide(rideId)
            }
        }
    }
}

sealed interface NavCommand {
    data class OpenOffer(val rideId: String) : NavCommand
    data class OpenRide(val rideId: String) : NavCommand
}
