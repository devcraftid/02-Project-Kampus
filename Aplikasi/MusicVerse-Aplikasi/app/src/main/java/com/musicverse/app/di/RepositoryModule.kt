package com.musicverse.app.di

import com.musicverse.app.data.repository.AuthRepositoryImpl
import com.musicverse.app.domain.repository.AuthRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindArtistRepository(
        artistRepositoryImpl: com.musicverse.app.data.repository.ArtistRepositoryImpl
    ): com.musicverse.app.domain.repository.ArtistRepository

    @Binds
    @Singleton
    abstract fun bindAdminRepository(
        adminRepositoryImpl: com.musicverse.app.data.repository.AdminRepositoryImpl
    ): com.musicverse.app.domain.repository.AdminRepository

    @Binds
    @Singleton
    abstract fun bindUserRepository(
        userRepositoryImpl: com.musicverse.app.data.repository.UserRepositoryImpl
    ): com.musicverse.app.domain.repository.UserRepository
}
