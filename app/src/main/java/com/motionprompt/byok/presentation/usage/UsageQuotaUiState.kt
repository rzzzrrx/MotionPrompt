package com.motionprompt.byok.presentation.usage

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.ModelUsageBreakdown
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsagePeriodSummary
import com.motionprompt.byok.domain.model.UsageSummaryWindow
import com.motionprompt.byok.domain.usage.QuotaResetInfo
import com.motionprompt.byok.domain.usage.UsageTimeUtils

@Immutable
data class UsageQuotaUiState(
    val todaySummary: UsagePeriodSummary = UsagePeriodSummary(),
    val quotaResetInfo: QuotaResetInfo = UsageTimeUtils.computeQuotaResetInfo(),
    val selectedWindow: UsageSummaryWindow = UsageSummaryWindow.LAST_30_DAYS,
    val windowSummary: UsagePeriodSummary = UsagePeriodSummary(),
    val modelBreakdowns: List<ModelUsageBreakdown> = emptyList(),
    val alertConfig: UsageAlertConfig = UsageAlertConfig(),
    val requestAlertInput: String = "",
    val spendAlertInput: String = "",
    val alertTriggeredMessages: List<String> = emptyList(),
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
    data object ClearHistory : UsageQuotaUiAction
    data object ClearStatusMessage : UsageQuotaUiAction
}
