package com.motionprompt.byok.data.repository

import com.motionprompt.byok.data.local.db.UsageLogDao
import com.motionprompt.byok.data.local.db.UsageLogEntity
import com.motionprompt.byok.data.local.settings.SecureSettingsDataStore
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.TokenUsage
import com.motionprompt.byok.domain.model.UsageActionType
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsageLog
import com.motionprompt.byok.domain.repository.UsageRepository
import com.motionprompt.byok.domain.usage.UsageCostCalculator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject

class UsageRepositoryImpl @Inject constructor(
    private val usageLogDao: UsageLogDao,
    private val secureSettingsDataStore: SecureSettingsDataStore,
) : UsageRepository {

    override fun observeAllUsageLogs(): Flow<List<UsageLog>> =
        usageLogDao.observeAll().map { entities ->
            entities.map { entity ->
                UsageLog(
                    id = entity.id,
                    timestampMs = entity.timestampMs,
                    projectId = entity.projectId,
                    modelId = entity.modelId,
                    actionType = entity.actionType,
                    inputTokens = entity.inputTokens,
                    outputTokens = entity.outputTokens,
                    thinkingTokens = entity.thinkingTokens,
                    totalTokens = entity.totalTokens,
                    estimatedCostUsd = entity.estimatedCostUsd,
                )
            }
        }

    override fun observeProjectUsageMap(): Flow<Map<String, ProjectUsageSummary>> =
        usageLogDao.observeProjectUsageTotals().map { rows ->
            rows.associate { row ->
                row.projectId to ProjectUsageSummary(
                    projectId = row.projectId,
                    totalTokens = row.totalTokens,
                    estimatedCostUsd = row.estimatedCostUsd,
                    requestCount = row.requestCount,
                )
            }
        }

    override fun observeProjectUsage(projectId: String): Flow<ProjectUsageSummary?> =
        usageLogDao.observeProjectUsage(projectId).map { row ->
            row?.let {
                ProjectUsageSummary(
                    projectId = it.projectId,
                    totalTokens = it.totalTokens,
                    estimatedCostUsd = it.estimatedCostUsd,
                    requestCount = it.requestCount,
                )
            }
        }

    override fun observeAlertConfig(): Flow<UsageAlertConfig> =
        secureSettingsDataStore.observeUsageAlertConfig()

    override suspend fun recordUsage(
        projectId: String?,
        modelId: String,
        actionType: UsageActionType,
        usage: TokenUsage?,
        timestampMs: Long,
    ) {
        val inputTokens = (usage?.inputTokens ?: 0).coerceAtLeast(0)
        val outputTokens = (usage?.outputTokens ?: 0).coerceAtLeast(0)
        val thinkingTokens = (usage?.thinkingTokens ?: 0).coerceAtLeast(0)
        val reportedTotal = (usage?.totalTokens ?: 0).coerceAtLeast(0)
        val totalTokens = if (reportedTotal > 0) reportedTotal else (inputTokens + outputTokens + thinkingTokens)
        val estimatedCostUsd = UsageCostCalculator.estimateCostUsd(
            modelId = modelId,
            inputTokens = inputTokens,
            outputTokens = outputTokens,
            thinkingTokens = thinkingTokens,
        )

        usageLogDao.insert(
            UsageLogEntity(
                timestampMs = timestampMs,
                projectId = projectId,
                modelId = modelId,
                actionType = actionType.value,
                inputTokens = inputTokens,
                outputTokens = outputTokens,
                thinkingTokens = thinkingTokens,
                totalTokens = totalTokens,
                estimatedCostUsd = estimatedCostUsd,
            )
        )
    }

    override suspend fun saveAlertConfig(config: UsageAlertConfig) {
        secureSettingsDataStore.saveUsageAlertConfig(config)
    }

    override suspend fun clearHistory() {
        usageLogDao.clearAll()
    }
}
