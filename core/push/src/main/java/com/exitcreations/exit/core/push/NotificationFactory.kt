package com.exitcreations.exit.core.push

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.app.NotificationCompat

object NotificationFactory {
    fun buildRideRequestNotification(
        context: Context,
        rideId: String,
        expiresInS: Int
    ): Notification {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DeepLinks.offer(rideId)))
        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(context, NotificationChannels.RIDE_REQUESTS)
            .setSmallIcon(android.R.drawable.ic_dialog_map)
            .setContentTitle("New Ride Request")
            .setContentText("Tap to view request")
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setTimeoutAfter(expiresInS * 1000L)
            .build()
    }
    
    fun buildRideUpdateNotification(
        context: Context,
        rideId: String,
        message: String
    ): Notification {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(DeepLinks.ride(rideId)))
        val pendingIntent = PendingIntent.getActivity(
            context,
            1,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        
        return NotificationCompat.Builder(context, NotificationChannels.RIDE_UPDATES)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Ride Update")
            .setContentText(message)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .build()
    }
}
