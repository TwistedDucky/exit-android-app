package com.exitcreations.exit.core.push

import android.app.NotificationManager
import android.content.Context
import com.exitcreations.exit.core.auth.SessionManager
import com.exitcreations.exit.core.model.Role
import com.exitcreations.exit.core.testing.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

class PushHandlerTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val rideEventBus = mockk<RideEventBus>(relaxed = true)
    private val appNavigator = mockk<AppNavigator>(relaxed = true)
    private val sessionManager = mockk<SessionManager>(relaxed = true)
    private val context = mockk<Context>(relaxed = true)
    private val notificationManager = mockk<NotificationManager>(relaxed = true)

    init {
        every { context.getSystemService(Context.NOTIFICATION_SERVICE) } returns notificationManager
    }

    private fun createHandler(role: Role): PushHandler {
        return PushHandler(
            context = context,
            appRole = role,
            sessionManager = sessionManager,
            rideEventBus = rideEventBus,
            appNavigator = appNavigator
        )
    }

    @Test
    fun `logged-out user ignores push`() = runTest {
        coEvery { sessionManager.getAccessToken() } returns null
        val handler = createHandler(Role.PASSENGER)
        
        handler.handle(mapOf("type" to "RIDE_UPDATE", "ride_id" to "123"))
        
        verify(exactly = 0) { rideEventBus.emitEvent(any()) }
    }

    @Test
    fun `driver ignores request in passenger mode`() = runTest {
        coEvery { sessionManager.getAccessToken() } returns "token"
        val handler = createHandler(Role.PASSENGER)
        
        handler.handle(mapOf("type" to "RIDE_REQUEST", "ride_id" to "123"))
        
        verify(exactly = 0) { appNavigator.openOffer(any()) }
    }
}
