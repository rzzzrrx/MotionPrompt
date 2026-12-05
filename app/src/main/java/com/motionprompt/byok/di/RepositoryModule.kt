package com.motionprompt.byok.di

import com.motionprompt.byok.data.repository.ProjectRepositoryImpl
import com.motionprompt.byok.data.repository.SettingsRepositoryImpl
import com.motionprompt.byok.data.repository.UsageRepositoryImpl
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UsageRepository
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
    abstract fun bindProjectRepository(
        impl: ProjectRepositoryImpl,
    ): ProjectRepository

    @Binds
    @Singleton
    abstract fun bindSettingsRepository(
        impl: SettingsRepositoryImpl,
    ): SettingsRepository

    @Binds
    @Singleton
    abstract fun bindUsageRepository(
        impl: UsageRepositoryImpl,
    ): UsageRepository
}
