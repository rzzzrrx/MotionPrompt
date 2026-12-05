package com.motionprompt.byok.data.local.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ProjectEntity::class, UsageLogEntity::class],
    version = 2,
    exportSchema = false,
)
abstract class MotionPromptDatabase : RoomDatabase() {
    abstract fun projectDao(): ProjectDao
    abstract fun usageLogDao(): UsageLogDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `usage_logs` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `timestamp_ms` INTEGER NOT NULL,
                        `project_id` TEXT,
                        `model_id` TEXT NOT NULL,
                        `action_type` TEXT NOT NULL,
                        `input_tokens` INTEGER NOT NULL,
                        `output_tokens` INTEGER NOT NULL,
                        `thinking_tokens` INTEGER NOT NULL,
                        `total_tokens` INTEGER NOT NULL,
                        `estimated_cost_usd` REAL NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_usage_logs_timestamp_ms` ON `usage_logs` (`timestamp_ms`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_usage_logs_project_id` ON `usage_logs` (`project_id`)"
                )
            }
        }
    }
}
