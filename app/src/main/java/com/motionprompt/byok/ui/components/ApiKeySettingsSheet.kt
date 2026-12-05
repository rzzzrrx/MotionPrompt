package com.motionprompt.byok.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.presentation.settings.ApiKeySettingsUiAction
import com.motionprompt.byok.presentation.settings.ApiKeySettingsUiState
import com.motionprompt.byok.presentation.settings.ApiKeySettingsViewModel
import com.motionprompt.byok.presentation.settings.KeyTestStatus
import com.motionprompt.byok.ui.theme.AccentViolet
import com.motionprompt.byok.ui.theme.BorderSubtle
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SuccessEmerald
import com.motionprompt.byok.ui.theme.SuccessEmeraldContainer
import com.motionprompt.byok.ui.theme.SurfaceCard
import com.motionprompt.byok.ui.theme.SurfaceLow
import com.motionprompt.byok.ui.theme.TextSecondary
import com.motionprompt.byok.ui.theme.WarningAmber
import com.motionprompt.byok.ui.theme.WarningAmberContainer

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ApiKeySettingsSheet(
    onDismiss: () -> Unit,
    onOpenUsage: (() -> Unit)? = null,
    viewModel: ApiKeySettingsViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = {
            viewModel.onAction(ApiKeySettingsUiAction.ResetTransientStatus)
            onDismiss()
        },
        sheetState = sheetState,
        containerColor = SurfaceLow,
    ) {
        ApiKeySettingsSheetContent(
            uiState = uiState,
            onAction = viewModel::onAction,
            onOpenUsage = onOpenUsage,
        )
    }
}

@Composable
private fun ApiKeySettingsSheetContent(
    uiState: ApiKeySettingsUiState,
    onAction: (ApiKeySettingsUiAction) -> Unit,
    onOpenUsage: (() -> Unit)?,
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
                imageVector = Icons.Rounded.Key,
                contentDescription = null,
                tint = AccentViolet,
            )
            Column {
                Text(
                    text = "Gemini API Key (BYOK)",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Encrypted on-device with Tink + DataStore. Never leaves your phone except to call Gemini.",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }
        }

        if (uiState.hasApiKey) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = SuccessEmeraldContainer,
                border = BorderStroke(1.dp, SuccessEmerald.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Stored Key Active",
                            style = MaterialTheme.typography.labelLarge,
                            color = SuccessEmerald,
                        )
                        Text(
                            text = uiState.maskedKeyPreview,
                            style = MaterialTheme.typography.labelSmall,
                            color = SuccessEmerald.copy(alpha = 0.85f),
                        )
                    }
                    TextButton(
                        onClick = { onAction(ApiKeySettingsUiAction.ClearKey) },
                        colors = ButtonDefaults.textButtonColors(contentColor = ErrorRose),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Clear Key",
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.size(4.dp))
                        Text("Clear Key")
                    }
                }
            }
        }

        OutlinedTextField(
            value = uiState.keyInput,
            onValueChange = { onAction(ApiKeySettingsUiAction.KeyInputChanged(it)) },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true,
            label = {
                Text(
                    if (uiState.hasApiKey) "Replace Gemini API Key" else "Gemini API Key (Google AI Studio)"
                )
            },
            placeholder = { Text("AIza...") },
            visualTransformation = if (uiState.isKeyVisible) {
                VisualTransformation.None
            } else {
                PasswordVisualTransformation()
            },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            trailingIcon = {
                IconButton(onClick = { onAction(ApiKeySettingsUiAction.ToggleKeyVisibility) }) {
                    Icon(
                        imageVector = if (uiState.isKeyVisible) {
                            Icons.Rounded.VisibilityOff
                        } else {
                            Icons.Rounded.Visibility
                        },
                        contentDescription = if (uiState.isKeyVisible) "Hide key" else "Show key",
                    )
                }
            },
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            OutlinedButton(
                onClick = { onAction(ApiKeySettingsUiAction.TestKey) },
                enabled = uiState.testStatus !is KeyTestStatus.Testing &&
                    (uiState.keyInput.isNotBlank() || uiState.hasApiKey),
                modifier = Modifier.weight(1f),
            ) {
                if (uiState.testStatus is KeyTestStatus.Testing) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(16.dp),
                        strokeWidth = 2.dp,
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Testing...")
                } else {
                    Text("Test Key")
                }
            }

            Button(
                onClick = { onAction(ApiKeySettingsUiAction.SaveKey) },
                enabled = uiState.keyInput.isNotBlank() && uiState.testStatus !is KeyTestStatus.Testing,
                modifier = Modifier.weight(1f),
            ) {
                Text("Save Key")
            }
        }

        when (val status = uiState.testStatus) {
            is KeyTestStatus.Success -> {
                StatusBanner(
                    message = status.message,
                    isError = false,
                )
            }
            is KeyTestStatus.Error -> {
                StatusBanner(
                    message = status.message,
                    isError = true,
                )
            }
            is KeyTestStatus.RateLimited -> {
                RateLimitBanner(
                    state = status.banner,
                    onRetry = { onAction(ApiKeySettingsUiAction.TestKey) },
                    onOpenUsage = onOpenUsage,
                )
            }
            KeyTestStatus.Idle, KeyTestStatus.Testing -> Unit
        }

        HorizontalDivider(color = BorderSubtle)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Generation Model",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = "Quick Refine always uses gemini-3.5-flash-lite for fast, low-cost scene edits.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            GeminiModel.entries.forEach { model ->
                val isSelected = uiState.selectedModel == model
                Surface(
                    onClick = { onAction(ApiKeySettingsUiAction.SelectModel(model)) },
                    shape = RoundedCornerShape(14.dp),
                    color = SurfaceCard,
                    border = BorderStroke(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) AccentViolet else BorderSubtle,
                    ),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        RadioButton(
                            selected = isSelected,
                            onClick = { onAction(ApiKeySettingsUiAction.SelectModel(model)) },
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = model.displayName,
                                style = MaterialTheme.typography.titleSmall,
                            )
                            Text(
                                text = model.subtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                    }
                }
            }

            if (uiState.selectedModel.requiresPaidTier) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmberContainer,
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.WarningAmber,
                            contentDescription = null,
                            tint = WarningAmber,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = "Paid Tier Only: ${uiState.selectedModel.apiId} requires a billing-enabled Gemini API key. Free-tier keys will fail during generation — switch to ${GeminiModel.DEFAULT.apiId} (default) if you're on the free tier.",
                            style = MaterialTheme.typography.bodySmall,
                            color = WarningAmber,
                        )
                    }
                }
            }
        }

        HorizontalDivider(color = BorderSubtle)

        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(
                text = "Thinking Depth",
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                text = if (uiState.selectedModel.supportsThinkingLevel) {
                    "Controls reasoning depth for ${uiState.selectedModel.apiId}. Lower depth responds faster."
                } else {
                    "Applies to gemini-4-hydrogen and gemini-4-neon (not sent on ${uiState.selectedModel.apiId})."
                },
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                ThinkingDepth.entries.forEach { depth ->
                    val isSelected = uiState.thinkingDepth == depth
                    Surface(
                        onClick = { onAction(ApiKeySettingsUiAction.SelectThinkingDepth(depth)) },
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) AccentViolet.copy(alpha = 0.16f) else SurfaceCard,
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) AccentViolet else BorderSubtle,
                        ),
                        modifier = Modifier.weight(1f),
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = depth.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (isSelected) AccentViolet else MaterialTheme.colorScheme.onSurface,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
            }

            Text(
                text = "${uiState.thinkingDepth.apiValue}: ${uiState.thinkingDepth.description}",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary,
            )
        }

        if (onOpenUsage != null) {
            HorizontalDivider(color = BorderSubtle)
            OutlinedButton(
                onClick = onOpenUsage,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, BorderSubtle),
            ) {
                Icon(
                    imageVector = Icons.Rounded.BarChart,
                    contentDescription = null,
                    tint = AccentViolet,
                    modifier = Modifier.size(18.dp),
                )
                Spacer(modifier = Modifier.size(8.dp))
                Text("View Usage & Quota")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))
    }
}

@Composable
private fun StatusBanner(
    message: String,
    isError: Boolean,
) {
    val bg = if (isError) ErrorRoseContainer else SuccessEmeraldContainer
    val fg = if (isError) ErrorRose else SuccessEmerald
    val icon = if (isError) Icons.Rounded.ErrorOutline else Icons.Rounded.CheckCircle

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bg,
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = message,
                style = MaterialTheme.typography.bodySmall,
                color = fg,
            )
        }
    }
}
