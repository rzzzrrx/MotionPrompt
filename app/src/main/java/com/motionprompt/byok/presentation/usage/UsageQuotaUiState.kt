package com.motionprompt.byok.presentation.usage

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.DailyModelQuotaStatus
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ModelUsageBreakdown
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsagePeriodSummary
import com.motionprompt.byok.domain.model.UsageSummaryWindow
import com.motionprompt.byok.domain.usage.QuotaResetInfo
import com.motionprompt.byok.domain.usage.UsageTimeUtils

@Immutable
data class SyncQuotaDialogState(
    val isOpen: Boolean = false,
    val model: GeminiModel = GeminiModel.DEFAULT,
    val requestsUsedInput: String = "",
    val dailyRequestCapInput: String = "",
    val tokensUsedInput: String = "",
    val dailyTokenCapInput: String = "",
    val errorMessage: String? = null,
)

@Immutable
data class UsageQuotaUiState(
    val freeTierOnly: Boolean = true,
    val selectedModel: GeminiModel = GeminiModel.DEFAULT,
    val dailyQuotaStatus: DailyModelQuotaStatus = DailyModelQuotaStatus(),
    val todaySummary: UsagePeriodSummary = UsagePeriodSummary(),
    val quotaResetInfo: QuotaResetInfo = UsageTimeUtils.computeQuotaResetInfo(),
    val selectedWindow: UsageSummaryWindow = UsageSummaryWindow.LAST_30_DAYS,
    val windowSummary: UsagePeriodSummary = UsagePeriodSummary(),
    val modelBreakdowns: List<ModelUsageBreakdown> = emptyList(),
    val alertConfig: UsageAlertConfig = UsageAlertConfig(),
    val requestAlertInput: String = "",
    val spendAlertInput: String = "",
    val alertTriggeredMessages: List<String> = emptyList(),
    val syncDialog: SyncQuotaDialogState = SyncQuotaDialogState(),
    val statusMessage: String? = null,
    val isStatusError: Boolean = false,
    val hasAnyLogs: Boolean = false,
)

@Immutable
sealed interface UsageQuotaUiAction {
    data class SelectWindow(val window: UsageSummaryWindow) : UsageQuotaUiAction
    data class RequestAlertInputChanged(val value: String) : UsageQuotaUiAction
    data class SpendAlertInputChanged(val value: String) : UsageQuotaUiAction
    data object SaveAlerts : UsageQuotaUiAction
    data object ClearAlerts : UsageQuotaUiAction
    data object OpenSyncDialog : UsageQuotaUiAction
    data object DismissSyncDialog : UsageQuotaUiAction
    data class SyncRequestsUsedChanged(val value: String) : UsageQuotaUiAction
    data class SyncDailyRequestCapChanged(val value: String) : UsageQuotaUiAction
    data class SyncTokensUsedChanged(val value: String) : UsageQuotaUiAction
    data class SyncDailyTokenCapChanged(val value: String) : UsageQuotaUiAction
    data object SaveSyncQuota : UsageQuotaUiAction
    data object SwitchToFlashLite : UsageQuotaUiAction
    data object ClearHistory : UsageQuotaUiAction
    data object ClearStatusMessage : UsageQuotaUiAction
}
