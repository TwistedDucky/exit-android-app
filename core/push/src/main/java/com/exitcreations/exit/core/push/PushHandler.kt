package com.exitcreations.exit.core.push

import android.app.NotificationManager
import android.content.Context
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.Lifecycle
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.model.Role
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PushHandler @Inject constructor(
    @ApplicationContext private val context: Context,
    private val appRole: Role,
    private val sessionManager: SessionManager,
    private val rideEventBus: RideEventBus,
    private val appNavigator: AppNavigator
) {
    private val scope = CoroutineScope(Dispatchers.Main)

    fun handle(data: Map<String, String>) {
        scope.launch {
            if (sessionManager.getAccessToken() == null) {
                return@launch
            }

            val payload = PushPayload.fromMap(data)
            val rideId = payload.rideId ?: return@launch
            val type = payload.type ?: return@launch

            val isForeground = ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)

            when (type) {
                "RIDE_REQUEST" -> {
                    if (appRole == Role.DRIVER) {
                        if (isForeground) {
                            appNavigator.openOffer(rideId)
                            // Note: vibration could be added here
                        } else {
                            val expiresInS = payload.expiresInS ?: 30
                            val notification = NotificationFactory.buildRideRequestNotification(context, rideId, expiresInS)
                            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                            manager.notify(rideId.hashCode(), notification)
                        }
                    }
                }
                "RIDE_UPDATE" -> {
                    rideEventBus.emitEvent(rideId)
                    if (!isForeground) {
                        val notification = NotificationFactory.buildRideUpdateNotification(context, rideId, "Your ride has been updated.")
                        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
                        manager.notify(rideId.hashCode(), notification)
                    }
                }
            }
        }
    }
}
