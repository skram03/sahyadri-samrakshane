package com.sahyadri.samrakshane.di

import com.sahyadri.samrakshane.data.repository.UserRepositoryImpl
import com.sahyadri.samrakshane.domain.repository.UserRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

/**
 * Binds UserRepository interface to its implementation.
 * Kept in a separate module to avoid conflicts with AppModules abstract class.
 */
@Module
@InstallIn(SingletonComponent::class)
abstract class UserRepositoryModule {

    @Binds
    @Singleton
    abstract fun bindUserRepository(impl: UserRepositoryImpl): UserRepository
}
