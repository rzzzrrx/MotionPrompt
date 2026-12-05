package com.motionprompt.byok.data.local.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

data class ProjectUsageProjection(
    val projectId: String,
    val totalTokens: Long,
    val estimatedCostUsd: Double,
    val requestCount: Int,
)

@Dao
interface UsageLogDao {

    @Insert
    suspend fun insert(log: UsageLogEntity)

    @Query("SELECT * FROM usage_logs ORDER BY timestamp_ms DESC")
    fun observeAll(): Flow<List<UsageLogEntity>>

    @Query(
        """
        SELECT
            project_id AS projectId,
            COALESCE(SUM(total_tokens), 0) AS totalTokens,
            COALESCE(SUM(estimated_cost_usd), 0.0) AS estimatedCostUsd,
            COUNT(*) AS requestCount
        FROM usage_logs
        WHERE project_id IS NOT NULL
        GROUP BY project_id
        """
    )
    fun observeProjectUsageTotals(): Flow<List<ProjectUsageProjection>>

    @Query(
        """
        SELECT
            project_id AS projectId,
            COALESCE(SUM(total_tokens), 0) AS totalTokens,
            COALESCE(SUM(estimated_cost_usd), 0.0) AS estimatedCostUsd,
            COUNT(*) AS requestCount
        FROM usage_logs
        WHERE project_id = :projectId
        GROUP BY project_id
        """
    )
    fun observeProjectUsage(projectId: String): Flow<ProjectUsageProjection?>

    @Query("DELETE FROM usage_logs")
    suspend fun clearAll()
}
