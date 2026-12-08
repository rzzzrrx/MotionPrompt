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
    ENHANCE_IDEA("enhance_idea"),
    POLISH("polish"),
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

@Immutable
data class ModelDailyQuotaCap(
    val modelId: String,
    val dailyRequestCap: Int,
    val dailyTokenCap: Long,
)

@Immutable
data class ModelDailyQuotaSync(
    val modelId: String,
    val pacificDate: String,
    val requestOffset: Int = 0,
    val tokenOffset: Long = 0L,
    val isManuallySynced: Boolean = false,
    val isExhaustedBy429: Boolean = false,
)

@Immutable
data class ModelQuotaStoreState(
    val capsByModelId: Map<String, ModelDailyQuotaCap> = emptyMap(),
    val syncByModelId: Map<String, ModelDailyQuotaSync> = emptyMap(),
)

enum class QuotaHealthLevel(val statusLabel: String) {
    SAFE("Safe"),
    WARNING("Getting close"),
    CRITICAL("Daily limit reached — wait for reset or switch to Flash-Lite"),
}

@Immutable
data class DailyModelQuotaStatus(
    val model: GeminiModel = GeminiModel.DEFAULT,
    val localRequestsToday: Int = 0,
    val localTokensToday: Long = 0L,
    val effectiveRequestsToday: Int = 0,
    val effectiveTokensToday: Long = 0L,
    val dailyRequestCap: Int = model.defaultDailyRequestCap,
    val dailyTokenCap: Long = model.defaultDailyTokenCap,
    val todayEstimatedCostUsd: Double = 0.0,
    val percentUsed: Int = 0,
    val progressFraction: Float = 0f,
    val healthLevel: QuotaHealthLevel = QuotaHealthLevel.SAFE,
    val isManuallySyncedToday: Boolean = false,
    val isExhaustedBy429Today: Boolean = false,
) {
    val isAtOrNearLimit: Boolean
        get() = healthLevel == QuotaHealthLevel.CRITICAL || isExhaustedBy429Today

    val canSwitchToFlashLite: Boolean
        get() = model != GeminiModel.GEMINI_3_5_FLASH_LITE
}
