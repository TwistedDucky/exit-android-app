package com.exitcreations.exit

import com.exitcreations.exit.core.model.Role
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object PassengerRoleModule {
    @Provides
    @Singleton
    fun provideRole(): Role = Role.PASSENGER
}
