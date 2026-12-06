package com.exitcreations.exit.core.network.dto

import kotlinx.serialization.Serializable

@Serializable
data class TokenRefreshRequestDto(
    val refresh: String
)

@Serializable
data class TokenRefreshResponseDto(
    val access: String
)
