package com.xdevelopment.albumsrating.data.remote.module

import com.xdevelopment.albumsrating.data.repository.AuthRepositoryImpl
import com.xdevelopment.albumsrating.data.repository.AlbumRepositoryImpl
import com.xdevelopment.albumsrating.domain.repository.AlbumRepository
import com.xdevelopment.albumsrating.domain.repository.AuthRepository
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
        impl: AuthRepositoryImpl,
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindAlbumRepository(
        impl: AlbumRepositoryImpl,
    ): AlbumRepository

}