package com.exitcreations.exit.core.push

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.model.AppError
import com.exitcreations.exit.core.network.api.AuthApi
import com.exitcreations.exit.core.network.api.UpdateFcmRequestDto
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

private val Context.fcmDataStore by preferencesDataStore(name = "fcm_prefs")

@Singleton
class FcmTokenManager @Inject constructor(
    @ApplicationContext private val context: Context,
    @Named("api") private val authApi: AuthApi,
    private val sessionManager: SessionManager
) {
    private val PENDING_TOKEN_KEY = stringPreferencesKey("pending_token")
    private val scope = CoroutineScope(Dispatchers.IO)

    fun onNewToken(token: String) {
        scope.launch {
            if (sessionManager.getAccessToken() != null) {
                try {
                    authApi.updateFcm(UpdateFcmRequestDto(fcm_token = token))
                    clearPendingToken()
                } catch (e: Exception) {
                    savePendingToken(token)
                }
            } else {
                savePendingToken(token)
            }
        }
    }

    suspend fun retryPendingToken() {
        val pendingToken = context.fcmDataStore.data.map { it[PENDING_TOKEN_KEY] }.first()
        if (pendingToken != null && sessionManager.getAccessToken() != null) {
            try {
                authApi.updateFcm(UpdateFcmRequestDto(fcm_token = pendingToken))
                clearPendingToken()
            } catch (e: Exception) {
                // Keep pending token
            }
        }
    }

    private suspend fun savePendingToken(token: String) {
        context.fcmDataStore.edit { prefs ->
            prefs[PENDING_TOKEN_KEY] = token
        }
    }

    private suspend fun clearPendingToken() {
        context.fcmDataStore.edit { prefs ->
            prefs.remove(PENDING_TOKEN_KEY)
        }
    }
}
