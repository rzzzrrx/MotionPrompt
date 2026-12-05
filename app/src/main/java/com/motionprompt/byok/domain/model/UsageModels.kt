package com.motionprompt.byok.domain.model

import androidx.compose.runtime.Immutable

@Immutable
data class TokenUsage(
    val inputTokens: Int,
    val outputTokens: Int,
    val thinkingTokens: Int,
    val totalTokens: Int,
)

enum class UsageActionType(val value: String) {
    GENERATE("generate"),
    REFINE("refine"),
}

@Immutable
data class UsageLog(
    val id: Long = 0L,
    val timestampMs: Long,
    val projectId: String?,
    val modelId: String,
    val actionType: String,
    val inputTokens: Int,
    val outputTokens: Int,
    val thinkingTokens: Int,
    val totalTokens: Int,
    val estimatedCostUsd: Double,
)

@Immutable
data class ModelUsageBreakdown(
    val modelId: String,
    val requestCount: Int,
    val totalTokens: Long,
    val estimatedCostUsd: Double,
)

@Immutable
data class UsagePeriodSummary(
    val requestCount: Int = 0,
    val totalTokens: Long = 0L,
    val inputTokens: Long = 0L,
    val outputAndThinkingTokens: Long = 0L,
    val estimatedCostUsd: Double = 0.0,
)

@Immutable
data class ProjectUsageSummary(
    val projectId: String,
    val totalTokens: Long,
    val estimatedCostUsd: Double,
    val requestCount: Int,
)

@Immutable
data class UsageAlertConfig(
    val maxDailyRequests: Int? = null,
    val maxDailySpendUsd: Double? = null,
) {
    val isEnabled: Boolean
        get() = maxDailyRequests != null || maxDailySpendUsd != null
}

enum class UsageSummaryWindow(val label: String) {
    LAST_30_DAYS("Last 30 Days"),
    ALL_TIME("All-Time"),
}
