package com.aiphoneassistant.di

import com.aiphoneassistant.data.repository.AssistantRepositoryImpl
import com.aiphoneassistant.domain.repository.AssistantRepository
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
    abstract fun bindAssistantRepository(
        assistantRepositoryImpl: AssistantRepositoryImpl
    ): AssistantRepository
}