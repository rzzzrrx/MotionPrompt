package com.motionprompt.byok.di

import android.content.Context
import androidx.room.Room
import com.motionprompt.byok.data.local.db.MotionPromptDatabase
import com.motionprompt.byok.data.local.db.ProjectDao
import com.motionprompt.byok.data.local.db.UsageLogDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(
        @ApplicationContext context: Context,
    ): MotionPromptDatabase = Room.databaseBuilder(
        context,
        MotionPromptDatabase::class.java,
        "motionprompt_byok.db",
    )
        .addMigrations(MotionPromptDatabase.MIGRATION_1_2)
        .fallbackToDestructiveMigration()
        .build()

    @Provides
    fun provideProjectDao(database: MotionPromptDatabase): ProjectDao =
        database.projectDao()

    @Provides
    fun provideUsageLogDao(database: MotionPromptDatabase): UsageLogDao =
        database.usageLogDao()
}
