package com.exitcreations.exit.core.auth

import com.exitcreations.exit.core.network.TokenProvider
import com.exitcreations.exit.core.network.api.UserDto
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import javax.inject.Inject
import javax.inject.Singleton

private class DummySecureTokenStore : SecureTokenStore(forTesting = true)

@Singleton
open class SessionManager private constructor(
    private val secureTokenStore: SecureTokenStore?,
    dummy: Int
) : TokenProvider {
    @Inject
    constructor(secureTokenStore: SecureTokenStore) : this(secureTokenStore as SecureTokenStore?, 0)

    protected constructor(forTesting: Boolean) : this(DummySecureTokenStore(), 1)

    private val _sessionEvents = MutableSharedFlow<SessionEvent>(extraBufferCapacity = 1)
    val sessionEvents: SharedFlow<SessionEvent> = _sessionEvents.asSharedFlow()

    override suspend fun getAccessToken(): String? = secureTokenStore?.getAccessToken()

    override suspend fun getRefreshToken(): String? = secureTokenStore?.getRefreshToken()

    suspend fun isLoggedIn(): Boolean = getAccessToken() != null

    override suspend fun saveTokens(access: String, refresh: String) {
        secureTokenStore?.saveTokens(access, refresh)
    }

    override suspend fun clearTokens() {
        secureTokenStore?.clear()
        _sessionEvents.tryEmit(SessionEvent.LOGGED_OUT)
    }
    
    suspend fun expireSession() {
        secureTokenStore?.clear()
        _sessionEvents.tryEmit(SessionEvent.EXPIRED)
    }

    suspend fun createSession(access: String, refresh: String, user: UserDto) {
        secureTokenStore?.saveTokens(access, refresh)
        secureTokenStore?.saveUser(user.id, user.phone_number, user.first_name, user.last_name.orEmpty())
        _sessionEvents.tryEmit(SessionEvent.LOGGED_IN)
    }
}
