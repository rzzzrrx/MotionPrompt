package com.motionprompt.byok.di

import android.content.Context
import com.motionprompt.byok.data.local.settings.SecureSettingsDataStore
import com.motionprompt.byok.data.local.settings.TinkAeadCipher
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object SecurityModule {

    @Provides
    @Singleton
    fun provideTinkAeadCipher(
        @ApplicationContext context: Context,
    ): TinkAeadCipher = TinkAeadCipher(context)

    @Provides
    @Singleton
    fun provideSecureSettingsDataStore(
        @ApplicationContext context: Context,
        cipher: TinkAeadCipher,
    ): SecureSettingsDataStore = SecureSettingsDataStore(context, cipher)
}
