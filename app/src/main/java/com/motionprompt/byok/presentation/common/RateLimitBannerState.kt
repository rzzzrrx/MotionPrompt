package com.motionprompt.byok.presentation.common

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.RateLimitReason

@Immutable
data class RateLimitBannerState(
    val reason: RateLimitReason,
    val message: String,
    val retryAtEpochMs: Long?,
    val modelId: String?,
)

fun DomainError.RateLimited.toBannerState(
    nowEpochMs: Long = System.currentTimeMillis(),
): RateLimitBannerState {
    val retryAt = retryAfterSeconds?.takeIf { it > 0 }?.let { seconds ->
        nowEpochMs + seconds * 1_000L
    }
    return RateLimitBannerState(
        reason = reason,
        message = message,
        retryAtEpochMs = retryAt,
        modelId = modelId,
    )
}
