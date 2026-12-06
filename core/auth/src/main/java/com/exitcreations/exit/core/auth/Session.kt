package com.exitcreations.exit.core.auth

import com.exitcreations.exit.core.network.api.UserDto

data class Session(
    val user: UserDto,
    val accessToken: String,
    val refreshToken: String
)

enum class SessionEvent {
    LOGGED_IN,
    LOGGED_OUT,
    EXPIRED
}
