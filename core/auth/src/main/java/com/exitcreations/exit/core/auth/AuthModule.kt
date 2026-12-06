package com.exitcreations.exit.core.auth

import com.exitcreations.exit.core.network.TokenProvider
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
abstract class AuthModule {

    @Binds
    abstract fun bindTokenProvider(
        sessionManager: SessionManager
    ): TokenProvider
}
