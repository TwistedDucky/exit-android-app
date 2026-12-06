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

    fun handleIntent(intent: android.content.Intent) {
        val rideId = intent.getStringExtra("ride_id")
        if (!rideId.isNullOrEmpty()) {
            openOffer(rideId)
        }
    }
}

sealed interface NavCommand {
    data class OpenOffer(val rideId: String) : NavCommand
}
