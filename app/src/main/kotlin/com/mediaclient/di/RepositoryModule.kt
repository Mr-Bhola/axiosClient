package com.mediaclient.di

import com.mediaclient.data.repository.ImageRepositoryImpl
import com.mediaclient.data.repository.SceneRepositoryImpl
import com.mediaclient.domain.repository.ImageRepository
import com.mediaclient.domain.repository.SceneRepository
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
    abstract fun bindSceneRepository(
        sceneRepositoryImpl: SceneRepositoryImpl
    ): SceneRepository

    @Binds
    @Singleton
    abstract fun bindImageRepository(
        imageRepositoryImpl: ImageRepositoryImpl
    ): ImageRepository
}
