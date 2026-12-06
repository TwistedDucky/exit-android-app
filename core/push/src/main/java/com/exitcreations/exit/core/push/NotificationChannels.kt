package com.exitcreations.exit.core.push

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.exitcreations.exit.core.model.Role

object NotificationChannels {
    const val RIDE_REQUESTS = "ride_requests"
    const val RIDE_UPDATES = "ride_updates"
    const val DRIVER_ONLINE = "driver_online"

    fun createAll(context: Context, role: Role) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            
            if (role == Role.DRIVER) {
                val requestsChannel = NotificationChannel(
                    RIDE_REQUESTS,
                    "Ride Requests",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Incoming ride offers"
                }
                
                val onlineChannel = NotificationChannel(
                    DRIVER_ONLINE,
                    "Driver Status",
                    NotificationManager.IMPORTANCE_LOW
                ).apply {
                    description = "Foreground service notification"
                }
                manager.createNotificationChannel(requestsChannel)
                manager.createNotificationChannel(onlineChannel)
            }
            
            val updatesChannel = NotificationChannel(
                RIDE_UPDATES,
                "Ride Updates",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Updates to your active ride"
            }
            
            manager.createNotificationChannel(updatesChannel)
        }
    }
}
