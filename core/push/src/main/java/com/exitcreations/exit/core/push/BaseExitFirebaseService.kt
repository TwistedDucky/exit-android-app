package com.exitcreations.exit.core.push

import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage
import javax.inject.Inject

abstract class BaseExitFirebaseService : FirebaseMessagingService() {

    @Inject
    lateinit var pushHandler: PushHandler
    
    @Inject
    lateinit var fcmTokenManager: FcmTokenManager

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        pushHandler.handle(message.data)
    }

    override fun onNewToken(token: String) {
        super.onNewToken(token)
        fcmTokenManager.onNewToken(token)
    }
}
