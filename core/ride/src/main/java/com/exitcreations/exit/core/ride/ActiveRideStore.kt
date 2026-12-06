package com.exitcreations.exit.core.ride

import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.push.RideEventBus
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import javax.inject.Inject
import javax.inject.Singleton

enum class RideNotice {
    STATUS_CHANGED,
    CANCELLED
}

@Singleton
class ActiveRideStore @Inject constructor(
    private val rideRepository: RideRepository,
    private val appRole: Role,
    private val rideEventBus: RideEventBus
) {
    private val _ride = MutableStateFlow<RideView?>(null)
    val ride: StateFlow<RideView?> = _ride.asStateFlow()

    private val _notices = MutableSharedFlow<RideNotice>(extraBufferCapacity = 5)
    val notices: SharedFlow<RideNotice> = _notices.asSharedFlow()

    private val scope = CoroutineScope(Dispatchers.IO)
    private val mutex = Mutex()

    init {
        scope.launch {
            rideEventBus.events.collect { eventRideId ->
                if (ride.value?.id == eventRideId || ride.value == null) {
                    refresh(eventRideId)
                }
            }
        }
    }

    suspend fun restore() {
        mutex.withLock {
            val roleStr = if (appRole == Role.DRIVER) "driver" else "passenger"
            val outcome = rideRepository.getActiveRide(roleStr)
            if (outcome is Outcome.Success) {
                val newRide = outcome.data
                val oldStatus = _ride.value?.status
                _ride.value = newRide

                if (newRide?.status != oldStatus) {
                    _notices.tryEmit(RideNotice.STATUS_CHANGED)
                }
            }
        }
    }

    suspend fun refresh(rideId: String) {
        mutex.withLock {
            val outcome = rideRepository.getRide(rideId.toLong())
            if (outcome is Outcome.Success) {
                val newRide = outcome.data
                val oldStatus = _ride.value?.status
                _ride.value = newRide

                if (newRide.status != oldStatus) {
                    _notices.tryEmit(RideNotice.STATUS_CHANGED)
                }
            } else if (outcome is Outcome.Error) {
                val error = outcome.error
                if (error is com.exitcreations.exit.core.model.AppError.Api && error.httpCode == 404) {
                    _ride.value = null
                    _notices.tryEmit(RideNotice.CANCELLED)
                }
            }
        }
    }

    fun clear() {
        _ride.value = null
    }
}
