package com.motionprompt.byok.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.model.DailyModelQuotaStatus
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.QuotaHealthLevel
import com.motionprompt.byok.domain.usage.QuotaResetInfo
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SuccessEmeraldContainer
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.SurfaceElevated
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextSecondary
import com.motionprompt.byok.ui.theme.WarningAmber
import com.motionprompt.byok.ui.theme.WarningAmberContainer

const val FREE_TIER_GUARANTEE_NOTE =
    "Using an unpaid Google AI Studio API key has zero charges—Google simply pauses requests until the daily reset."

data class QuotaHealthColors(
    val accent: Color,
    val container: Color,
    val badgeLabel: String,
)

fun quotaHealthColors(level: QuotaHealthLevel): QuotaHealthColors = when (level) {
    QuotaHealthLevel.SAFE -> QuotaHealthColors(
        accent = SuccessEmerald,
        container = SuccessEmeraldContainer,
        badgeLabel = "Safe",
    )
    QuotaHealthLevel.WARNING -> QuotaHealthColors(
        accent = WarningAmber,
        container = WarningAmberContainer,
        badgeLabel = "Getting close",
    )
    QuotaHealthLevel.CRITICAL -> QuotaHealthColors(
        accent = ErrorRose,
        container = ErrorRoseContainer,
        badgeLabel = "Limit reached",
    )
}

@Composable
fun FreeTierBadge(
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = SuccessEmeraldContainer,
        border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.45f)),
        modifier = modifier,
    ) {
        Text(
            text = "Free Tier • $0",
            style = MaterialTheme.typography.labelSmall,
            color = SuccessEmerald,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
fun FreeTierGuaranteeNote(
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SuccessEmeraldContainer.copy(alpha = 0.7f),
        border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.35f)),
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = SuccessEmerald,
                modifier = Modifier.size(16.dp),
            )
            Text(
                text = FREE_TIER_GUARANTEE_NOTE,
                style = MaterialTheme.typography.bodySmall,
                color = SuccessEmerald.copy(alpha = 0.92f),
            )
        }
    }
}

@Composable
fun CompactDailyQuotaHeaderCard(
    quotaStatus: DailyModelQuotaStatus,
    resetInfo: QuotaResetInfo,
    freeTierOnly: Boolean,
    hasAlert: Boolean,
    onClick: () -> Unit,
    onSwitchToFlashLite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = quotaHealthColors(quotaStatus.healthLevel)
    val borderColor = when {
        quotaStatus.isAtOrNearLimit -> ErrorRose.copy(alpha = 0.55f)
        quotaStatus.healthLevel == QuotaHealthLevel.WARNING || hasAlert -> WarningAmber.copy(alpha = 0.5f)
        else -> BorderSubtle
    }
    val usageSummaryText =
        "${quotaStatus.effectiveRequestsToday} / ${quotaStatus.dailyRequestCap} requests • " +
            "${UsageTimeUtils.formatCompactTokens(quotaStatus.effectiveTokensToday)} / " +
            "${UsageTimeUtils.formatCompactTokens(quotaStatus.dailyTokenCap)} tokens"

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = SurfaceCard,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f),
                ) {
                    Text(
                        text = "Daily Quota: ${quotaStatus.percentUsed}% used",
                        style = MaterialTheme.typography.titleSmall,
                        color = if (quotaStatus.healthLevel == QuotaHealthLevel.SAFE) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            colors.accent
                        },
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = colors.container,
                    ) {
                        Text(
                            text = colors.badgeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp),
                        )
                    }
                }
                if (freeTierOnly) {
                    FreeTierBadge()
                } else {
                    Text(
                        text = UsageTimeUtils.formatUsd(quotaStatus.todayEstimatedCostUsd),
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentCyan,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { quotaStatus.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = colors.accent,
                trackColor = SurfaceElevated,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = usageSummaryText,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = quotaStatus.model.apiId,
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = if (quotaStatus.isAtOrNearLimit) ErrorRose else AccentCyan,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = resetInfo.fullCountdownWithLocalTime,
                    style = MaterialTheme.typography.labelSmall,
                    color = if (quotaStatus.isAtOrNearLimit) ErrorRose else TextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }

            if (quotaStatus.isAtOrNearLimit) {
                Text(
                    text = QuotaHealthLevel.CRITICAL.statusLabel,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorRose,
                )
                if (quotaStatus.canSwitchToFlashLite) {
                    OutlinedButton(
                        onClick = onSwitchToFlashLite,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Bolt,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp),
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Switch to ${GeminiModel.GEMINI_3_5_FLASH_LITE.apiId} (Free)",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ExpandedDailyQuotaCard(
    quotaStatus: DailyModelQuotaStatus,
    resetInfo: QuotaResetInfo,
    freeTierOnly: Boolean,
    onOpenSyncDialog: () -> Unit,
    onSwitchToFlashLite: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = quotaHealthColors(quotaStatus.healthLevel)
    val usageSummaryText =
        "${quotaStatus.effectiveRequestsToday} / ${quotaStatus.dailyRequestCap} requests • " +
            "${UsageTimeUtils.formatCompactTokens(quotaStatus.effectiveTokensToday)} / " +
            "${UsageTimeUtils.formatCompactTokens(quotaStatus.dailyTokenCap)} tokens"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = SurfaceCard,
        border = BorderStroke(
            width = 1.dp,
            color = when (quotaStatus.healthLevel) {
                QuotaHealthLevel.CRITICAL -> ErrorRose.copy(alpha = 0.55f)
                QuotaHealthLevel.WARNING -> WarningAmber.copy(alpha = 0.5f)
                QuotaHealthLevel.SAFE -> BorderSubtle
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp),
                ) {
                    Text(
                        text = "Daily Quota: ${quotaStatus.percentUsed}% used",
                        style = MaterialTheme.typography.titleMedium,
                        color = if (quotaStatus.healthLevel == QuotaHealthLevel.SAFE) {
                            MaterialTheme.colorScheme.onSurface
                        } else {
                            colors.accent
                        },
                    )
                    Text(
                        text = buildString {
                            append(quotaStatus.model.apiId)
                            when {
                                quotaStatus.isExhaustedBy429Today -> append(" · Auto-calibrated from 429")
                                quotaStatus.isManuallySyncedToday -> append(" · Synced with AI Studio")
                            }
                        },
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }

                OutlinedButton(
                    onClick = onOpenSyncDialog,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f)),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = AccentCyan),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = null,
                        modifier = Modifier.size(15.dp),
                    )
                    Spacer(modifier = Modifier.size(5.dp))
                    Text(
                        text = "Sync Quota",
                        style = MaterialTheme.typography.labelMedium,
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = colors.container,
                ) {
                    Text(
                        text = colors.badgeLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.accent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                    )
                }

                if (freeTierOnly) {
                    FreeTierBadge()
                } else {
                    Text(
                        text = "Est. spend today: ${UsageTimeUtils.formatUsd(quotaStatus.todayEstimatedCostUsd)}",
                        style = MaterialTheme.typography.labelMedium,
                        color = AccentViolet,
                    )
                }
            }

            LinearProgressIndicator(
                progress = { quotaStatus.progressFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(999.dp)),
                color = colors.accent,
                trackColor = SurfaceElevated,
            )

            Text(
                text = usageSummaryText,
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = SurfaceElevated,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(16.dp),
                        )
                        Text(
                            text = resetInfo.fullCountdownWithLocalTime,
                            style = MaterialTheme.typography.labelMedium,
                            color = AccentCyan,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceCard,
                    ) {
                        Text(
                            text = "00:00 PT",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        )
                    }
                }
            }

            if (quotaStatus.isAtOrNearLimit) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = ErrorRoseContainer,
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ErrorRose,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = QuotaHealthLevel.CRITICAL.statusLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = ErrorRose,
                            )
                        }
                        if (quotaStatus.canSwitchToFlashLite) {
                            OutlinedButton(
                                onClick = onSwitchToFlashLite,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.65f)),
                                colors = ButtonDefaults.outlinedButtonColors(contentColor = ErrorRose),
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
        }
    }
}
