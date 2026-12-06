package com.exitcreations.exit.core.push

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.network.api.AuthApi
import com.exitcreations.exit.core.network.api.UpdateFcmRequestDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

private val Context.fcmDataStore by preferencesDataStore(name = "fcm_prefs")

private class DummySessionManagerForPush : SessionManager(forTesting = true)

@Singleton
open class FcmTokenManager private constructor(
    private val context: Context?,
    private val authApi: AuthApi?,
    private val sessionManager: SessionManager?,
    dummy: Int
) {
    @Inject
    constructor(
        @ApplicationContext context: Context,
        @Named("api") authApi: AuthApi,
        sessionManager: SessionManager
    ) : this(context as Context?, authApi as AuthApi?, sessionManager as SessionManager?, 0)

    protected constructor(forTesting: Boolean) : this(null, null, null, 1)

    private val PENDING_TOKEN_KEY = stringPreferencesKey("pending_token")
    private val scope = CoroutineScope(Dispatchers.IO)

    open fun onNewToken(token: String) {
        val ctx = context ?: return
        val api = authApi ?: return
        val sess = sessionManager ?: return
        scope.launch {
            if (sess.getAccessToken() != null) {
                try {
                    api.updateFcm(UpdateFcmRequestDto(fcm_token = token))
                    clearPendingToken(ctx)
                } catch (e: Exception) {
                    savePendingToken(ctx, token)
                }
            } else {
                savePendingToken(ctx, token)
            }
        }
    }

    open suspend fun retryPendingToken() {
        val ctx = context ?: return
        val api = authApi ?: return
        val sess = sessionManager ?: return
        val pendingToken = ctx.fcmDataStore.data.map { it[PENDING_TOKEN_KEY] }.first()
        if (pendingToken != null && sess.getAccessToken() != null) {
            try {
                api.updateFcm(UpdateFcmRequestDto(fcm_token = pendingToken))
                clearPendingToken(ctx)
            } catch (e: Exception) {
                // Keep pending token
            }
        }
    }

    open fun uploadToken() {
        val ctx = context ?: return
        val api = authApi ?: return
        val sess = sessionManager ?: return
        scope.launch {
            try {
                val token = com.google.firebase.messaging.FirebaseMessaging.getInstance().token.await()
                if (!token.isNullOrEmpty() && sess.getAccessToken() != null) {
                    api.updateFcm(UpdateFcmRequestDto(fcm_token = token))
                    clearPendingToken(ctx)
                }
            } catch (e: Exception) {
                retryPendingToken()
            }
        }
    }

    private suspend fun savePendingToken(ctx: Context, token: String) {
        ctx.fcmDataStore.edit { prefs ->
            prefs[PENDING_TOKEN_KEY] = token
        }
    }

    private suspend fun clearPendingToken(ctx: Context) {
        ctx.fcmDataStore.edit { prefs ->
            prefs.remove(PENDING_TOKEN_KEY)
        }
    }
}
