package com.motionprompt.byok.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.RateLimitReason
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import com.motionprompt.byok.presentation.common.RateLimitBannerState
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.WarningAmber
import com.motionprompt.byok.ui.theme.WarningAmberContainer
import kotlinx.coroutines.delay

@Composable
fun RateLimitBanner(
    state: RateLimitBannerState,
    onRetry: (() -> Unit)? = null,
    onOpenUsage: (() -> Unit)? = null,
    onSwitchToFlashLite: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    var remainingSeconds by remember(state.retryAtEpochMs) {
        mutableIntStateOf(computeRemainingSeconds(state.retryAtEpochMs))
    }
    var resetInfo by remember(state.reason) {
        mutableStateOf(UsageTimeUtils.computeQuotaResetInfo())
    }

    LaunchedEffect(state.retryAtEpochMs) {
        val target = state.retryAtEpochMs ?: return@LaunchedEffect
        while (true) {
            val remaining = computeRemainingSeconds(target)
            remainingSeconds = remaining
            if (remaining <= 0) break
            delay(1_000L)
        }
    }

    LaunchedEffect(state.reason) {
        if (state.reason == RateLimitReason.PER_DAY) {
            while (true) {
                resetInfo = UsageTimeUtils.computeQuotaResetInfo()
                delay(30_000L)
            }
        }
    }

    val isDailyLimit = state.reason == RateLimitReason.PER_DAY
    val isSpendLimit = state.reason == RateLimitReason.SPEND_LIMIT
    val accent = if (isSpendLimit || isDailyLimit) ErrorRose else WarningAmber
    val container = if (isSpendLimit || isDailyLimit) ErrorRoseContainer else WarningAmberContainer
    val title = when (state.reason) {
        RateLimitReason.PER_MINUTE -> "Per-Minute Rate Limit (429)"
        RateLimitReason.PER_DAY -> "Daily Quota Reached (429)"
        RateLimitReason.SPEND_LIMIT -> "Spend Limit Reached (429)"
        RateLimitReason.UNKNOWN -> "Rate Limit / Quota Reached (429)"
    }
    val icon = when (state.reason) {
        RateLimitReason.PER_MINUTE -> Icons.Rounded.Timer
        RateLimitReason.PER_DAY -> Icons.Rounded.Schedule
        RateLimitReason.SPEND_LIMIT, RateLimitReason.UNKNOWN -> Icons.Rounded.WarningAmber
    }

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = container,
        border = BorderStroke(1.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(18.dp),
                )
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = accent,
                )
            }

            Text(
                text = state.message,
                style = MaterialTheme.typography.bodySmall,
                color = accent.copy(alpha = 0.92f),
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                val countdownLabel = when {
                    remainingSeconds > 0 -> {
                        "Retry in ${UsageTimeUtils.formatCountdownSeconds(remainingSeconds)}"
                    }
                    state.retryAtEpochMs != null -> "Ready to retry now"
                    state.reason == RateLimitReason.PER_DAY -> {
                        resetInfo.fullCountdownWithLocalTime
                    }
                    else -> null
                }

                if (countdownLabel != null) {
                    val labelColor = if (state.retryAtEpochMs != null && remainingSeconds == 0) {
                        SuccessEmerald
                    } else {
                        accent
                    }
                    Text(
                        text = countdownLabel,
                        style = MaterialTheme.typography.labelMedium,
                        color = labelColor,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    if (onOpenUsage != null) {
                        TextButton(
                            onClick = onOpenUsage,
                            colors = ButtonDefaults.textButtonColors(contentColor = accent),
                        ) {
                            Text("Usage")
                        }
                    }
                    if (onRetry != null && remainingSeconds <= 0) {
                        TextButton(
                            onClick = onRetry,
                            colors = ButtonDefaults.textButtonColors(contentColor = accent),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = null,
                                modifier = Modifier.size(15.dp),
                            )
                            Spacer(modifier = Modifier.size(4.dp))
                            Text("Retry")
                        }
                    }
                }
            }

            if (isDailyLimit &&
                onSwitchToFlashLite != null &&
                state.modelId != GeminiModel.GEMINI_3_5_FLASH_LITE.apiId
            ) {
                OutlinedButton(
                    onClick = onSwitchToFlashLite,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.65f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = accent),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Bolt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(modifier = Modifier.size(6.dp))
                    Text(
                        text = "Switch to ${GeminiModel.GEMINI_3_5_FLASH_LITE.apiId} (Free)",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}

private fun computeRemainingSeconds(retryAtEpochMs: Long?): Int {
    if (retryAtEpochMs == null) return 0
    val diffMs = retryAtEpochMs - System.currentTimeMillis()
    if (diffMs <= 0L) return 0
    return ((diffMs + 999L) / 1_000L).toInt()
}
