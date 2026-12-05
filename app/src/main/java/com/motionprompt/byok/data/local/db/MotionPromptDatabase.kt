package com.motionprompt.byok.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ProjectEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class MotionPromptDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
}
