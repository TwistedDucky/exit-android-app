package com.exitcreations.exit.core.auth

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.first
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec
import javax.inject.Inject
import javax.inject.Singleton

val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "exit_tokens")

@Singleton
open class SecureTokenStore private constructor(
    private val context: Context?,
    dummy: Int
) {
    @Inject
    constructor(@ApplicationContext context: Context) : this(context as Context?, 0)

    protected constructor(forTesting: Boolean) : this(null, 1)

    companion object {
        private const val ALIAS = "exit_tokens_alias"
        private const val ANDROID_KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SEPARATOR = "]"

        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val USER_ID = stringPreferencesKey("user_id")
        private val PHONE_NUMBER = stringPreferencesKey("phone_number")
        private val FIRST_NAME = stringPreferencesKey("first_name")
        private val LAST_NAME = stringPreferencesKey("last_name")
    }

    private val keyStore by lazy {
        KeyStore.getInstance(ANDROID_KEYSTORE).apply {
            load(null)
        }
    }

    private fun getSecretKey(): SecretKey {
        return if (keyStore.containsAlias(ALIAS)) {
            keyStore.getKey(ALIAS, null) as SecretKey
        } else {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, ANDROID_KEYSTORE)
            val keyGenParameterSpec = KeyGenParameterSpec.Builder(
                ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .build()
            keyGenerator.init(keyGenParameterSpec)
            keyGenerator.generateKey()
        }
    }

    private fun encrypt(data: String): String {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())
        val iv = cipher.iv
        val encryptedData = cipher.doFinal(data.toByteArray(Charsets.UTF_8))
        
        val ivString = Base64.encodeToString(iv, Base64.NO_WRAP)
        val dataString = Base64.encodeToString(encryptedData, Base64.NO_WRAP)
        
        return "$ivString$IV_SEPARATOR$dataString"
    }

    private fun decrypt(data: String): String? {
        return try {
            val parts = data.split(IV_SEPARATOR)
            if (parts.size != 2) return null
            
            val iv = Base64.decode(parts[0], Base64.NO_WRAP)
            val encryptedData = Base64.decode(parts[1], Base64.NO_WRAP)
            
            val cipher = Cipher.getInstance(TRANSFORMATION)
            val spec = GCMParameterSpec(128, iv)
            cipher.init(Cipher.DECRYPT_MODE, getSecretKey(), spec)
            
            String(cipher.doFinal(encryptedData), Charsets.UTF_8)
        } catch (e: Exception) {
            null
        }
    }

    open suspend fun saveTokens(access: String, refresh: String) {
        val encAccess = encrypt(access)
        val encRefresh = encrypt(refresh)
        
        context?.dataStore?.edit { prefs ->
            prefs[ACCESS_TOKEN] = encAccess
            prefs[REFRESH_TOKEN] = encRefresh
        }
    }

    open suspend fun getAccessToken(): String? {
        val encAccess = context?.dataStore?.data?.first()?.get(ACCESS_TOKEN) ?: return null
        return decrypt(encAccess)
    }

    open suspend fun getRefreshToken(): String? {
        val encRefresh = context?.dataStore?.data?.first()?.get(REFRESH_TOKEN) ?: return null
        return decrypt(encRefresh)
    }
    
    open suspend fun saveUser(id: Long, phone: String, firstName: String, lastName: String) {
        context?.dataStore?.edit { prefs ->
            prefs[USER_ID] = id.toString()
            prefs[PHONE_NUMBER] = encrypt(phone)
            prefs[FIRST_NAME] = encrypt(firstName)
            prefs[LAST_NAME] = encrypt(lastName)
        }
    }
    
    open suspend fun clear() {
        context?.dataStore?.edit { it.clear() }
    }
}
