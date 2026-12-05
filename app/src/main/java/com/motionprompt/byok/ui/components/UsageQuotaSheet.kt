package com.motionprompt.byok.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motionprompt.byok.domain.model.ModelUsageBreakdown
import com.motionprompt.byok.domain.model.UsageSummaryWindow
import com.motionprompt.byok.domain.usage.QuotaResetInfo
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import kotlinx.coroutines.delay
import com.motionprompt.byok.presentation.usage.UsageQuotaUiAction
import com.motionprompt.byok.presentation.usage.UsageQuotaUiState
import com.motionprompt.byok.presentation.usage.UsageQuotaViewModel
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.AccentCyanContainer
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SuccessEmeraldContainer
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.SurfaceElevated
import com.motionprompt.byok.ui.theme.SurfaceLow
import com.motionprompt.byok.ui.theme.TextMuted
import com.motionprompt.byok.ui.theme.TextSecondary
import com.motionprompt.byok.ui.theme.WarningAmber
import com.motionprompt.byok.ui.theme.WarningAmberContainer

private const val AI_STUDIO_USAGE_URL = "https://aistudio.google.com/usage"

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UsageQuotaSheet(
    onDismiss: () -> Unit,
    viewModel: UsageQuotaViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val context = LocalContext.current
    var showClearConfirm by remember { mutableStateOf(false) }
    var liveResetInfo by remember { mutableStateOf(UsageTimeUtils.computeQuotaResetInfo()) }

    LaunchedEffect(Unit) {
        while (true) {
            liveResetInfo = UsageTimeUtils.computeQuotaResetInfo()
            delay(30_000L)
        }
    }

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.onAction(UsageQuotaUiAction.ClearStatusMessage)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = SurfaceLow,
    ) {
        UsageQuotaSheetContent(
            uiState = uiState,
            liveResetInfo = liveResetInfo,
            onAction = viewModel::onAction,
            onRequestClearHistory = { showClearConfirm = true },
            onOpenAiStudioUsage = {
                runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(AI_STUDIO_USAGE_URL))
                    context.startActivity(intent)
                }
            },
        )
    }

    if (showClearConfirm) {
        AlertDialog(
            onDismissRequest = { showClearConfirm = false },
            containerColor = SurfaceCard,
            title = { Text("Clear Usage History?") },
            text = {
                Text(
                    text = "Remove all locally logged token counts and estimated spend from this device? Your saved projects will not be affected.",
                    color = TextSecondary,
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.onAction(UsageQuotaUiAction.ClearHistory)
                        showClearConfirm = false
                    },
                    colors = ButtonDefaults.textButtonColors(contentColor = ErrorRose),
                ) {
                    Text("Clear History")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearConfirm = false }) {
                    Text("Cancel")
                }
            },
        )
    }
}

@Composable
private fun UsageQuotaSheetContent(
    uiState: UsageQuotaUiState,
    liveResetInfo: QuotaResetInfo,
    onAction: (UsageQuotaUiAction) -> Unit,
    onRequestClearHistory: () -> Unit,
    onOpenAiStudioUsage: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp)
            .navigationBarsPadding()
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.BarChart,
                contentDescription = null,
                tint = AccentViolet,
            )
            Column {
                Text(
                    text = "Usage & Quota",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "On-device token counts & estimated Gemini API spend",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        // Prominent Live Reset Countdown Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = AccentCyanContainer,
            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Schedule,
                            contentDescription = null,
                            tint = AccentCyan,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = liveResetInfo.countdownLabel,
                            style = MaterialTheme.typography.titleMedium,
                            color = AccentCyan,
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = SurfaceCard.copy(alpha = 0.75f),
                    ) {
                        Text(
                            text = "00:00 PT",
                            style = MaterialTheme.typography.labelSmall,
                            color = AccentCyan,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                        )
                    }
                }
                Text(
                    text = liveResetInfo.localResetClause,
                    style = MaterialTheme.typography.bodySmall,
                    color = AccentCyan.copy(alpha = 0.88f),
                )
            }
        }

        // Today's Usage Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(
                width = 1.dp,
                color = if (uiState.alertTriggeredMessages.isNotEmpty()) {
                    WarningAmber.copy(alpha = 0.55f)
                } else {
                    BorderSubtle
                },
            ),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = "Today's Usage",
                    style = MaterialTheme.typography.titleMedium,
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    MetricTile(
                        label = "Requests",
                        value = uiState.todaySummary.requestCount.toString(),
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Tokens",
                        value = UsageTimeUtils.formatTokens(uiState.todaySummary.totalTokens),
                        modifier = Modifier.weight(1f),
                    )
                    MetricTile(
                        label = "Est. Spend",
                        value = UsageTimeUtils.formatUsd(uiState.todaySummary.estimatedCostUsd),
                        modifier = Modifier.weight(1f),
                    )
                }

                if (uiState.alertTriggeredMessages.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = WarningAmberContainer,
                        border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            uiState.alertTriggeredMessages.forEach { alertText ->
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.WarningAmber,
                                        contentDescription = null,
                                        tint = WarningAmber,
                                        modifier = Modifier.size(15.dp),
                                    )
                                    Text(
                                        text = alertText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = WarningAmber,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 30-Day / All-Time Summary Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Summary & Model Breakdown",
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        UsageSummaryWindow.entries.forEach { window ->
                            FilterChip(
                                selected = uiState.selectedWindow == window,
                                onClick = { onAction(UsageQuotaUiAction.SelectWindow(window)) },
                                label = {
                                    Text(
                                        text = window.label,
                                        style = MaterialTheme.typography.labelSmall,
                                    )
                                },
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "${uiState.windowSummary.requestCount} requests · ${UsageTimeUtils.formatTokens(uiState.windowSummary.totalTokens)} tokens",
                        style = MaterialTheme.typography.bodySmall,
                        color = TextSecondary,
                    )
                    Text(
                        text = UsageTimeUtils.formatUsd(uiState.windowSummary.estimatedCostUsd),
                        style = MaterialTheme.typography.titleSmall,
                        color = AccentViolet,
                    )
                }

                HorizontalDivider(color = BorderSubtle.copy(alpha = 0.7f))

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    uiState.modelBreakdowns.forEach { item ->
                        ModelBreakdownRow(item = item)
                    }
                }
            }
        }

        // Personal Daily Alerts Card
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = SurfaceCard,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = AccentViolet,
                        modifier = Modifier.size(18.dp),
                    )
                    Column {
                        Text(
                            text = "Personal Daily Alerts (Optional)",
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = "Get an in-app warning after your daily request or USD cap.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedTextField(
                        value = uiState.requestAlertInput,
                        onValueChange = { onAction(UsageQuotaUiAction.RequestAlertInputChanged(it)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Requests / day") },
                        placeholder = { Text("20") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    )
                    OutlinedTextField(
                        value = uiState.spendAlertInput,
                        onValueChange = { onAction(UsageQuotaUiAction.SpendAlertInputChanged(it)) },
                        modifier = Modifier.weight(1f),
                        singleLine = true,
                        label = { Text("Spend / day ($)") },
                        placeholder = { Text("1.00") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    OutlinedButton(
                        onClick = { onAction(UsageQuotaUiAction.ClearAlerts) },
                        enabled = uiState.alertConfig.isEnabled ||
                            uiState.requestAlertInput.isNotBlank() ||
                            uiState.spendAlertInput.isNotBlank(),
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Clear Alerts")
                    }
                    Button(
                        onClick = { onAction(UsageQuotaUiAction.SaveAlerts) },
                        modifier = Modifier.weight(1f),
                    ) {
                        Text("Save Alerts")
                    }
                }

                if (uiState.statusMessage != null) {
                    val fg = if (uiState.isStatusError) ErrorRose else SuccessEmerald
                    val bg = if (uiState.isStatusError) ErrorRoseContainer else SuccessEmeraldContainer
                    val icon = if (uiState.isStatusError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = bg,
                        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = null,
                                tint = fg,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = uiState.statusMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = fg,
                            )
                        }
                    }
                }
            }
        }

        // One-Tap External Link to Official AI Studio Usage
        OutlinedButton(
            onClick = onOpenAiStudioUsage,
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp),
            shape = RoundedCornerShape(12.dp),
            border = BorderStroke(1.dp, AccentCyan.copy(alpha = 0.55f)),
        ) {
            Icon(
                imageVector = Icons.Rounded.OpenInNew,
                contentDescription = null,
                tint = AccentCyan,
                modifier = Modifier.size(18.dp),
            )
            Spacer(modifier = Modifier.size(8.dp))
            Text(
                text = "Check Live Quota in AI Studio",
                color = AccentCyan,
            )
        }

        // Transparent note + Clear History
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = SurfaceElevated,
            border = BorderStroke(1.dp, BorderSubtle),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Info,
                    contentDescription = null,
                    tint = TextMuted,
                    modifier = Modifier.size(16.dp),
                )
                Text(
                    text = "Tracks usage from this app only. Gemini API does not expose account-wide remaining quota via API key.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(
                onClick = onRequestClearHistory,
                enabled = uiState.hasAnyLogs,
                colors = ButtonDefaults.textButtonColors(contentColor = ErrorRose),
            ) {
                Icon(
                    imageVector = Icons.Rounded.DeleteOutline,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(6.dp))
                Text("Clear History")
            }
        }
    }
}

@Composable
private fun MetricTile(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = SurfaceElevated,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = TextMuted,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ModelBreakdownRow(
    item: ModelUsageBreakdown,
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = SurfaceElevated,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = item.modelId,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = "${item.requestCount} req · ${UsageTimeUtils.formatTokens(item.totalTokens)} tokens",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
            Text(
                text = UsageTimeUtils.formatUsd(item.estimatedCostUsd),
                style = MaterialTheme.typography.titleSmall,
                color = if (item.estimatedCostUsd > 0.0) AccentCyan else TextMuted,
            )
        }
    }
}
