package com.motionprompt.byok.domain.usage

import androidx.compose.runtime.Immutable
import java.text.NumberFormat
import java.time.Duration
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

@Immutable
data class QuotaResetInfo(
    val remainingHours: Long,
    val remainingMinutes: Long,
    val localResetTimeText: String,
    val localClockText: String,
    val resetInstantEpochMs: Long,
) {
    val countdownLabel: String
        get() = "Limit resets in ${remainingHours}h ${remainingMinutes}m"

    val fullCountdownWithLocalTime: String
        get() = "Limit resets in ${remainingHours}h ${remainingMinutes}m ($localClockText Local Time)"

    val localResetClause: String
        get() = "Resets $localResetTimeText (Local Time)"

    val compactHeaderLabel: String
        get() = "$countdownLabel • $localResetTimeText"
}

object UsageTimeUtils {

    val PACIFIC_ZONE: ZoneId = ZoneId.of("America/Los_Angeles")
    private const val THIRTY_DAYS_MS: Long = 30L * 24L * 60L * 60L * 1_000L
    private val LOCAL_TIME_FORMATTER: DateTimeFormatter =
        DateTimeFormatter.ofPattern("HH:mm", Locale.getDefault())

    fun startOfPacificDayMillis(now: Instant = Instant.now()): Long {
        val pacificNow = now.atZone(PACIFIC_ZONE)
        return pacificNow.toLocalDate()
            .atStartOfDay(PACIFIC_ZONE)
            .toInstant()
            .toEpochMilli()
    }

    fun startOfPacificDayMillis(nowMillis: Long): Long =
        startOfPacificDayMillis(Instant.ofEpochMilli(nowMillis))

    fun pacificDateKey(now: Instant = Instant.now()): String =
        now.atZone(PACIFIC_ZONE).toLocalDate().toString()

    fun nextPacificMidnightInstant(now: Instant = Instant.now()): Instant {
        val pacificNow = now.atZone(PACIFIC_ZONE)
        return pacificNow.toLocalDate()
            .plusDays(1)
            .atStartOfDay(PACIFIC_ZONE)
            .toInstant()
    }

    fun computeQuotaResetInfo(
        now: Instant = Instant.now(),
        deviceZone: ZoneId = ZoneId.systemDefault(),
    ): QuotaResetInfo {
        val targetReset = nextPacificMidnightInstant(now)
        val remaining = Duration.between(now, targetReset).let {
            if (it.isNegative) Duration.ZERO else it
        }
        val hours = remaining.toHours()
        val minutes = remaining.toMinutes() % 60L

        val localNowDate = now.atZone(deviceZone).toLocalDate()
        val localResetDateTime = targetReset.atZone(deviceZone)
        val localResetDate = localResetDateTime.toLocalDate()
        val formattedClock = localResetDateTime.format(LOCAL_TIME_FORMATTER)

        val dayLabel = when (localResetDate) {
            localNowDate -> "Today at $formattedClock"
            localNowDate.plusDays(1) -> "Tomorrow at $formattedClock"
            else -> "${localResetDate} at $formattedClock"
        }

        return QuotaResetInfo(
            remainingHours = hours,
            remainingMinutes = minutes,
            localResetTimeText = dayLabel,
            localClockText = formattedClock,
            resetInstantEpochMs = targetReset.toEpochMilli(),
        )
    }

    fun thirtyDaysAgoMillis(nowMillis: Long = System.currentTimeMillis()): Long =
        nowMillis - THIRTY_DAYS_MS

    fun formatTokens(tokens: Long): String =
        NumberFormat.getIntegerInstance(Locale.US).format(tokens.coerceAtLeast(0L))

    fun formatTokens(tokens: Int): String = formatTokens(tokens.toLong())

    fun formatCompactTokens(tokens: Long): String {
        val safe = tokens.coerceAtLeast(0L)
        return when {
            safe >= 1_000_000L -> {
                if (safe % 1_000_000L == 0L) {
                    "${safe / 1_000_000L}M"
                } else {
                    String.format(Locale.US, "%.1fM", safe / 1_000_000.0)
                }
            }
            safe >= 10_000L -> "${safe / 1_000L}k"
            safe >= 1_000L -> {
                if (safe % 1_000L == 0L) {
                    "${safe / 1_000L}k"
                } else {
                    String.format(Locale.US, "%.1fk", safe / 1_000.0)
                }
            }
            else -> safe.toString()
        }
    }

    fun formatUsd(costUsd: Double, approximate: Boolean = false): String {
        val safeCost = costUsd.coerceAtLeast(0.0)
        val prefix = if (approximate) "~$" else "$"
        return when {
            safeCost == 0.0 -> "${prefix}0.00"
            safeCost < 0.01 -> String.format(Locale.US, "%s%.4f", prefix, safeCost)
            else -> String.format(Locale.US, "%s%.2f", prefix, safeCost)
        }
    }

    fun formatProjectUsagePill(
        totalTokens: Long,
        estimatedCostUsd: Double,
        showUsdCost: Boolean = true,
    ): String {
        val tokensLabel = formatTokens(totalTokens)
        return if (showUsdCost) {
            val costLabel = formatUsd(estimatedCostUsd, approximate = true)
            "$tokensLabel tokens • $costLabel"
        } else {
            "$tokensLabel tokens • Free ($0)"
        }
    }

    fun formatCountdownSeconds(remainingSeconds: Int): String {
        val clamped = remainingSeconds.coerceAtLeast(0)
        val minutes = clamped / 60
        val seconds = clamped % 60
        return if (minutes > 0) {
            "${minutes}m ${seconds}s"
        } else {
            "${seconds}s"
        }
    }
}
