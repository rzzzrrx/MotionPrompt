package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.TokenUsage
import com.motionprompt.byok.domain.model.UsageActionType
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsageLog
import kotlinx.coroutines.flow.Flow

interface UsageRepository {
    fun observeAllUsageLogs(): Flow<List<UsageLog>>
    fun observeProjectUsageMap(): Flow<Map<String, ProjectUsageSummary>>
    fun observeProjectUsage(projectId: String): Flow<ProjectUsageSummary?>
    fun observeAlertConfig(): Flow<UsageAlertConfig>
    suspend fun recordUsage(
        projectId: String?,
        modelId: String,
        actionType: UsageActionType,
        usage: TokenUsage?,
        timestampMs: Long = System.currentTimeMillis(),
    )
    suspend fun saveAlertConfig(config: UsageAlertConfig)
    suspend fun clearHistory()
}
