package com.motionprompt.byok.data.local.db

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "usage_logs",
    indices = [
        Index(value = ["timestamp_ms"], name = "index_usage_logs_timestamp_ms"),
        Index(value = ["project_id"], name = "index_usage_logs_project_id"),
    ],
)
data class UsageLogEntity(
    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    val id: Long = 0L,
    @ColumnInfo(name = "timestamp_ms")
    val timestampMs: Long,
    @ColumnInfo(name = "project_id")
    val projectId: String?,
    @ColumnInfo(name = "model_id")
    val modelId: String,
    @ColumnInfo(name = "action_type")
    val actionType: String,
    @ColumnInfo(name = "input_tokens")
    val inputTokens: Int,
    @ColumnInfo(name = "output_tokens")
    val outputTokens: Int,
    @ColumnInfo(name = "thinking_tokens")
    val thinkingTokens: Int,
    @ColumnInfo(name = "total_tokens")
    val totalTokens: Int,
    @ColumnInfo(name = "estimated_cost_usd")
    val estimatedCostUsd: Double,
)
