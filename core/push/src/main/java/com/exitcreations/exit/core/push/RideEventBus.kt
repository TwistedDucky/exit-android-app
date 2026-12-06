package com.exitcreations.exit.core.push

import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RideEventBus @Inject constructor() {
    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 10)
    val events = _events.asSharedFlow()

    fun emitEvent(rideId: String) {
        _events.tryEmit(rideId)
    }
}
