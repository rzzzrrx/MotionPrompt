package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.model.ModelQuotaStoreState
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.TokenUsage
import com.motionprompt.byok.domain.model.UsageActionType
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsageLog
import kotlinx.coroutines.flow.Flow
import java.time.Instant

interface UsageRepository {
    fun observeAllUsageLogs(): Flow<List<UsageLog>>
    fun observeProjectUsageMap(): Flow<Map<String, ProjectUsageSummary>>
    fun observeProjectUsage(projectId: String): Flow<ProjectUsageSummary?>
    fun observeAlertConfig(): Flow<UsageAlertConfig>
    fun observeModelQuotaStore(): Flow<ModelQuotaStoreState>
    suspend fun recordUsage(
        projectId: String?,
        modelId: String,
        actionType: UsageActionType,
        usage: TokenUsage?,
        timestampMs: Long = System.currentTimeMillis(),
    )
    suspend fun saveAlertConfig(config: UsageAlertConfig)
    suspend fun saveManualQuotaSync(
        modelId: String,
        requestsUsedToday: Int,
        dailyRequestCap: Int,
        tokensUsedToday: Long?,
        dailyTokenCap: Long?,
        localRequestsToday: Int,
        localTokensToday: Long,
        nowInstant: Instant = Instant.now(),
    )
    suspend fun markModelExhaustedToday(
        modelId: String,
        nowInstant: Instant = Instant.now(),
    )
    suspend fun clearHistory()
}
