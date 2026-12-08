package com.exitcreations.exit.driver.home

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import androidx.core.app.NotificationCompat
import com.exitcreations.exit.core.model.ApiErrorCode
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.model.Constants
import com.exitcreations.exit.core.model.Outcome
import com.exitcreations.exit.core.push.NotificationChannels
import com.exitcreations.exit.core.ride.StandsRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import javax.inject.Inject

enum class HeartbeatState {
    Active,
    Reconnecting,
    Offline
}

@AndroidEntryPoint
class DriverOnlineService : Service() {

    @Inject
    lateinit var standsRepository: StandsRepository

    private val serviceJob = SupervisorJob()
    private val serviceScope = CoroutineScope(Dispatchers.IO + serviceJob)

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            ACTION_STOP, ACTION_LEAVE -> {
                serviceScope.launch {
                    standsRepository.leaveStand()
                    stopForeground(STOP_FOREGROUND_REMOVE)
                    stopSelf()
                }
                return START_NOT_STICKY
            }
            ACTION_STOP_LOCALLY -> {
                stopForeground(STOP_FOREGROUND_REMOVE)
                stopSelf()
                return START_NOT_STICKY
            }
            ACTION_START, null -> {
                startForegroundNotification()
                startHeartbeatLoop()
            }
        }
        return START_STICKY
    }

    private fun startForegroundNotification() {
        val stopIntent = Intent(this, DriverOnlineService::class.java).apply {
            action = ACTION_STOP
        }
        val stopPendingIntent = PendingIntent.getService(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(this, NotificationChannels.DRIVER_ONLINE)
            .setContentTitle("You're online")
            .setContentText("Receiving ride requests")
            .setSmallIcon(android.R.drawable.ic_menu_compass)
            .setOngoing(true)
            .addAction(0, "Go offline", stopPendingIntent)
            .setPriority(NotificationCompat.PRIORITY_LOW)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            startForeground(NOTIFICATION_ID, notification, ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
        } else {
            startForeground(NOTIFICATION_ID, notification)
        }
    }

    private fun startHeartbeatLoop() {
        serviceScope.launch {
            while (isActive) {
                val outcome = standsRepository.heartbeat()
                when (outcome) {
                    is Outcome.Success -> {
                        _heartbeatState.value = HeartbeatState.Active
                    }
                    is Outcome.Error -> {
                        val err = outcome.error
                        if (err is AppError.Api && (err.httpCode == 401 || err.code == ApiErrorCode.TOKEN_INVALID)) {
                            _heartbeatState.value = HeartbeatState.Offline
                            stopForeground(STOP_FOREGROUND_REMOVE)
                            stopSelf()
                            break
                        }
                        _heartbeatState.value = HeartbeatState.Reconnecting
                    }
                }
                delay(Constants.HEARTBEAT_INTERVAL_S * 1000L)
            }
        }
    }

    override fun onDestroy() {
        serviceJob.cancel()
        _heartbeatState.value = HeartbeatState.Offline
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        const val ACTION_START = "com.exitcreations.exit.driver.START_ONLINE"
        const val ACTION_STOP = "com.exitcreations.exit.driver.STOP_ONLINE"
        const val ACTION_STOP_LOCALLY = "com.exitcreations.exit.driver.STOP_ONLINE_LOCALLY"
        const val ACTION_LEAVE = "com.exitcreations.exit.driver.LEAVE_STAND"
        const val NOTIFICATION_ID = 1001

        private val _heartbeatState = MutableStateFlow(HeartbeatState.Offline)
        val heartbeatState: StateFlow<HeartbeatState> = _heartbeatState.asStateFlow()

        fun start(context: Context) {
            val intent = Intent(context, DriverOnlineService::class.java).apply {
                action = ACTION_START
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            _heartbeatState.value = HeartbeatState.Active
        }

        fun stop(context: Context) {
            val intent = Intent(context, DriverOnlineService::class.java).apply {
                action = ACTION_STOP
            }
            context.startService(intent)
            _heartbeatState.value = HeartbeatState.Offline
        }

        fun stopLocally(context: Context) {
            val intent = Intent(context, DriverOnlineService::class.java).apply {
                action = ACTION_STOP_LOCALLY
            }
            context.startService(intent)
            _heartbeatState.value = HeartbeatState.Offline
        }
    }
}
