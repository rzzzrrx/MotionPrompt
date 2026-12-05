package com.motionprompt.byok.domain.usage

import com.motionprompt.byok.domain.model.DailyModelQuotaStatus
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ModelDailyQuotaCap
import com.motionprompt.byok.domain.model.ModelQuotaStoreState
import com.motionprompt.byok.domain.model.QuotaHealthLevel
import com.motionprompt.byok.domain.model.UsageLog
import java.time.Instant
import kotlin.math.roundToInt

object DailyQuotaCalculator {

    fun computeForModel(
        model: GeminiModel,
        allLogs: List<UsageLog>,
        storeState: ModelQuotaStoreState,
        nowInstant: Instant = Instant.now(),
    ): DailyModelQuotaStatus {
        val startOfPacificDay = UsageTimeUtils.startOfPacificDayMillis(nowInstant)
        val todayPacificDate = UsageTimeUtils.pacificDateKey(nowInstant)

        val todayModelLogs = allLogs.filter { log ->
            log.timestampMs >= startOfPacificDay && log.modelId == model.apiId
        }
        val localRequestsToday = todayModelLogs.size
        val localTokensToday = todayModelLogs.sumOf { it.totalTokens.toLong() }
        val todayEstimatedCostUsd = todayModelLogs.sumOf { it.estimatedCostUsd }

        val cap = storeState.capsByModelId[model.apiId] ?: ModelDailyQuotaCap(
            modelId = model.apiId,
            dailyRequestCap = model.defaultDailyRequestCap,
            dailyTokenCap = model.defaultDailyTokenCap,
        )
        val safeRequestCap = cap.dailyRequestCap.coerceAtLeast(1)
        val safeTokenCap = cap.dailyTokenCap.coerceAtLeast(1L)

        val activeSync = storeState.syncByModelId[model.apiId]
            ?.takeIf { it.pacificDate == todayPacificDate }

        val effectiveRequestsToday = (localRequestsToday + (activeSync?.requestOffset ?: 0))
            .coerceAtLeast(0)
        val effectiveTokensToday = (localTokensToday + (activeSync?.tokenOffset ?: 0L))
            .coerceAtLeast(0L)
        val isExhaustedBy429Today = activeSync?.isExhaustedBy429 == true
        val isManuallySyncedToday = activeSync?.isManuallySynced == true

        val requestRatio = effectiveRequestsToday.toDouble() / safeRequestCap.toDouble()
        val tokenRatio = effectiveTokensToday.toDouble() / safeTokenCap.toDouble()
        val rawFraction = if (isExhaustedBy429Today) {
            1.0
        } else {
            maxOf(requestRatio, tokenRatio).coerceIn(0.0, 1.0)
        }
        val percentUsed = if (isExhaustedBy429Today) {
            100
        } else {
            (rawFraction * 100.0).roundToInt().coerceIn(0, 100)
        }

        val healthLevel = when {
            percentUsed >= 90 -> QuotaHealthLevel.CRITICAL
            percentUsed >= 70 -> QuotaHealthLevel.WARNING
            else -> QuotaHealthLevel.SAFE
        }

        return DailyModelQuotaStatus(
            model = model,
            localRequestsToday = localRequestsToday,
            localTokensToday = localTokensToday,
            effectiveRequestsToday = effectiveRequestsToday,
            effectiveTokensToday = effectiveTokensToday,
            dailyRequestCap = safeRequestCap,
            dailyTokenCap = safeTokenCap,
            todayEstimatedCostUsd = todayEstimatedCostUsd,
            percentUsed = percentUsed,
            progressFraction = rawFraction.toFloat(),
            healthLevel = healthLevel,
            isManuallySyncedToday = isManuallySyncedToday,
            isExhaustedBy429Today = isExhaustedBy429Today,
        )
    }
}
