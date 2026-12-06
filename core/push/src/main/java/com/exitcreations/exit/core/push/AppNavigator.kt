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
}

sealed interface NavCommand {
    data class OpenOffer(val rideId: String) : NavCommand
}
