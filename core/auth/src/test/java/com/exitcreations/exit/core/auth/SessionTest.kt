package com.exitcreations.exit.core.auth

import com.exitcreations.exit.core.network.api.UserDto
import org.junit.Assert.assertEquals
import org.junit.Test

class SessionTest {

    @Test
    fun testSessionProperties() {
        val user = UserDto(
            id = 1L,
            phone_number = "1234567890",
            first_name = "Test",
            last_name = "User"
        )
        val session = Session(
            user = user,
            accessToken = "access",
            refreshToken = "refresh"
        )

        assertEquals("access", session.accessToken)
        assertEquals("refresh", session.refreshToken)
        assertEquals(1L, session.user.id)
    }
}
