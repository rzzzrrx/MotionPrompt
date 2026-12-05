package com.motionprompt.byok.presentation.usage

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ModelUsageBreakdown
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsageLog
import com.motionprompt.byok.domain.model.UsagePeriodSummary
import com.motionprompt.byok.domain.model.UsageSummaryWindow
import com.motionprompt.byok.domain.repository.UsageRepository
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import java.util.Locale
import javax.inject.Inject

private data class UsageDraftState(
    val selectedWindow: UsageSummaryWindow = UsageSummaryWindow.LAST_30_DAYS,
    val requestAlertInput: String = "",
    val spendAlertInput: String = "",
    val statusMessage: String? = null,
    val isStatusError: Boolean = false,
)

@HiltViewModel
class UsageQuotaViewModel @Inject constructor(
    private val usageRepository: UsageRepository,
) : ViewModel() {

    private val draftState = MutableStateFlow(UsageDraftState())

    private val clockTickerFlow = flow {
        while (true) {
            emit(System.currentTimeMillis())
            delay(30_000L)
        }
    }

    init {
        viewModelScope.launch {
            val savedConfig = usageRepository.observeAlertConfig().first()
            draftState.update { current ->
                current.copy(
                    requestAlertInput = savedConfig.maxDailyRequests?.toString().orEmpty(),
                    spendAlertInput = savedConfig.maxDailySpendUsd?.let(::formatEditableUsd).orEmpty(),
                )
            }
        }
    }

    val uiState: StateFlow<UsageQuotaUiState> = combine(
        usageRepository.observeAllUsageLogs(),
        usageRepository.observeAlertConfig(),
        draftState,
        clockTickerFlow,
    ) { allLogs, alertConfig, draft, nowMs ->
        val nowInstant = Instant.ofEpochMilli(nowMs)
        val startOfPacificDay = UsageTimeUtils.startOfPacificDayMillis(nowInstant)
        val todayLogs = allLogs.filter { it.timestampMs >= startOfPacificDay }
        val todaySummary = todayLogs.toPeriodSummary()

        val windowLogs = when (draft.selectedWindow) {
            UsageSummaryWindow.LAST_30_DAYS -> {
                val cutoff = UsageTimeUtils.thirtyDaysAgoMillis(nowMs)
                allLogs.filter { it.timestampMs >= cutoff }
            }
            UsageSummaryWindow.ALL_TIME -> allLogs
        }

        val triggeredAlerts = buildTriggeredAlerts(todaySummary, alertConfig)

        UsageQuotaUiState(
            todaySummary = todaySummary,
            quotaResetInfo = UsageTimeUtils.computeQuotaResetInfo(nowInstant),
            selectedWindow = draft.selectedWindow,
            windowSummary = windowLogs.toPeriodSummary(),
            modelBreakdowns = buildModelBreakdowns(windowLogs),
            alertConfig = alertConfig,
            requestAlertInput = draft.requestAlertInput,
            spendAlertInput = draft.spendAlertInput,
            alertTriggeredMessages = triggeredAlerts,
            statusMessage = draft.statusMessage,
            isStatusError = draft.isStatusError,
            hasAnyLogs = allLogs.isNotEmpty(),
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = UsageQuotaUiState(),
    )

    fun onAction(action: UsageQuotaUiAction) {
        when (action) {
            is UsageQuotaUiAction.SelectWindow -> {
                draftState.update { it.copy(selectedWindow = action.window) }
            }
            is UsageQuotaUiAction.RequestAlertInputChanged -> {
                val filtered = action.value.filter { it.isDigit() }.take(5)
                draftState.update {
                    it.copy(
                        requestAlertInput = filtered,
                        statusMessage = null,
                        isStatusError = false,
                    )
                }
            }
            is UsageQuotaUiAction.SpendAlertInputChanged -> {
                val filtered = sanitizeDecimalInput(action.value)
                draftState.update {
                    it.copy(
                        spendAlertInput = filtered,
                        statusMessage = null,
                        isStatusError = false,
                    )
                }
            }
            UsageQuotaUiAction.SaveAlerts -> saveAlerts()
            UsageQuotaUiAction.ClearAlerts -> clearAlerts()
            UsageQuotaUiAction.ClearHistory -> clearHistory()
            UsageQuotaUiAction.ClearStatusMessage -> {
                draftState.update { it.copy(statusMessage = null, isStatusError = false) }
            }
        }
    }

    private fun saveAlerts() {
        val current = draftState.value
        val reqText = current.requestAlertInput.trim()
        val spendText = current.spendAlertInput.trim()

        val parsedRequests = if (reqText.isEmpty()) {
            null
        } else {
            val value = reqText.toIntOrNull()
            if (value == null || value <= 0) {
                draftState.update {
                    it.copy(
                        statusMessage = "Enter a valid positive request count (e.g. 20).",
                        isStatusError = true,
                    )
                }
                return
            }
            value
        }

        val parsedSpend = if (spendText.isEmpty()) {
            null
        } else {
            val value = spendText.toDoubleOrNull()
            if (value == null || value <= 0.0) {
                draftState.update {
                    it.copy(
                        statusMessage = "Enter a valid positive USD spend limit (e.g. 1.00).",
                        isStatusError = true,
                    )
                }
                return
            }
            value
        }

        viewModelScope.launch {
            val config = UsageAlertConfig(
                maxDailyRequests = parsedRequests,
                maxDailySpendUsd = parsedSpend,
            )
            usageRepository.saveAlertConfig(config)
            draftState.update {
                it.copy(
                    requestAlertInput = parsedRequests?.toString().orEmpty(),
                    spendAlertInput = parsedSpend?.let(::formatEditableUsd).orEmpty(),
                    statusMessage = if (config.isEnabled) {
                        "Personal daily alerts saved."
                    } else {
                        "Personal daily alerts disabled."
                    },
                    isStatusError = false,
                )
            }
        }
    }

    private fun clearAlerts() {
        viewModelScope.launch {
            usageRepository.saveAlertConfig(UsageAlertConfig())
            draftState.update {
                it.copy(
                    requestAlertInput = "",
                    spendAlertInput = "",
                    statusMessage = "Personal daily alerts cleared.",
                    isStatusError = false,
                )
            }
        }
    }

    private fun clearHistory() {
        viewModelScope.launch {
            usageRepository.clearHistory()
            draftState.update {
                it.copy(
                    statusMessage = "Local usage history cleared.",
                    isStatusError = false,
                )
            }
        }
    }

    private fun List<UsageLog>.toPeriodSummary(): UsagePeriodSummary {
        var inputTotal = 0L
        var outputAndThinkingTotal = 0L
        var tokenTotal = 0L
        var costTotal = 0.0
        for (log in this) {
            inputTotal += log.inputTokens.toLong()
            outputAndThinkingTotal += (log.outputTokens + log.thinkingTokens).toLong()
            tokenTotal += log.totalTokens.toLong()
            costTotal += log.estimatedCostUsd
        }
        return UsagePeriodSummary(
            requestCount = size,
            totalTokens = tokenTotal,
            inputTokens = inputTotal,
            outputAndThinkingTokens = outputAndThinkingTotal,
            estimatedCostUsd = costTotal,
        )
    }

    private fun buildModelBreakdowns(logs: List<UsageLog>): List<ModelUsageBreakdown> {
        val grouped = logs.groupBy { it.modelId }
        val orderedModelIds = linkedSetOf(
            GeminiModel.GEMINI_4_HYDROGEN.apiId,
            GeminiModel.GEMINI_4_NEON.apiId,
            GeminiModel.GEMINI_3_5_FLASH_LITE.apiId,
        )
        orderedModelIds.addAll(grouped.keys)

        return orderedModelIds.map { modelId ->
            val modelLogs = grouped[modelId].orEmpty()
            ModelUsageBreakdown(
                modelId = modelId,
                requestCount = modelLogs.size,
                totalTokens = modelLogs.sumOf { it.totalTokens.toLong() },
                estimatedCostUsd = modelLogs.sumOf { it.estimatedCostUsd },
            )
        }
    }

    private fun buildTriggeredAlerts(
        today: UsagePeriodSummary,
        config: UsageAlertConfig,
    ): List<String> {
        val alerts = mutableListOf<String>()
        val maxReqs = config.maxDailyRequests
        if (maxReqs != null && today.requestCount >= maxReqs) {
            alerts += "Daily requests (${today.requestCount}) reached your $maxReqs/day alert."
        }
        val maxSpend = config.maxDailySpendUsd
        if (maxSpend != null && today.estimatedCostUsd >= maxSpend) {
            alerts += "Today's spend (${UsageTimeUtils.formatUsd(today.estimatedCostUsd)}) reached your ${UsageTimeUtils.formatUsd(maxSpend)}/day alert."
        }
        return alerts
    }

    private fun sanitizeDecimalInput(raw: String): String {
        val builder = StringBuilder()
        var hasDot = false
        for (ch in raw) {
            when {
                ch.isDigit() -> builder.append(ch)
                ch == '.' && !hasDot -> {
                    hasDot = true
                    builder.append(ch)
                }
            }
            if (builder.length >= 8) break
        }
        return builder.toString()
    }

    private fun formatEditableUsd(value: Double): String =
        String.format(Locale.US, "%.2f", value)
}
