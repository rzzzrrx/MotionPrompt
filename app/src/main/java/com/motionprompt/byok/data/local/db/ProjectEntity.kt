package com.motionprompt.byok.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "projects")
data class ProjectEntity(
    @PrimaryKey
    @ColumnInfo(name = "id")
    val id: String,
    @ColumnInfo(name = "title")
    val title: String,
    @ColumnInfo(name = "topic")
    val topic: String,
    @ColumnInfo(name = "duration_seconds")
    val durationSeconds: Int,
    @ColumnInfo(name = "aspect_ratio")
    val aspectRatio: String,
    @ColumnInfo(name = "visual_style")
    val visualStyle: String,
    @ColumnInfo(name = "language")
    val language: String,
    @ColumnInfo(name = "model_used")
    val modelUsed: String,
    @ColumnInfo(name = "created_at_millis")
    val createdAtMillis: Long,
    @ColumnInfo(name = "is_sample")
    val isSample: Boolean,
    @ColumnInfo(name = "prompt_pack_json")
    val promptPackJson: String,
    @ColumnInfo(name = "completed_step_ids_json")
    val completedStepIdsJson: String,
)
