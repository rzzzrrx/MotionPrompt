package com.motionprompt.byok.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Undo
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.TargetAiOption
import com.motionprompt.byok.presentation.home.CreateProjectFormState
import com.motionprompt.byok.presentation.home.HomeUiAction
import com.motionprompt.byok.ui.theme.AccentCyan
import com.motionprompt.byok.ui.theme.ErrorRose
import com.motionprompt.byok.ui.theme.ErrorRoseContainer
import com.motionprompt.byok.ui.theme.SurfaceLow
import com.motionprompt.byok.ui.theme.TextSecondary
import com.motionprompt.byok.ui.theme.WarningAmber
import com.motionprompt.byok.ui.theme.WarningAmberContainer

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CreateProjectSheet(
    form: CreateProjectFormState,
    hasApiKey: Boolean,
    selectedModel: GeminiModel,
    dailyAlertMessage: String? = null,
    onAction: (HomeUiAction) -> Unit,
    onOpenKeySettings: () -> Unit,
    onOpenUsage: () -> Unit = {},
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = { onAction(HomeUiAction.DismissCreateSheet) },
        sheetState = sheetState,
        containerColor = SurfaceLow,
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
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "New Prompt Chain",
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = "Strict JSON storyboard + universal animation prompts via ${selectedModel.apiId}",
                    style = MaterialTheme.typography.bodySmall,
                    color = TextSecondary,
                )
            }

            if (dailyAlertMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmberContainer,
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = dailyAlertMessage,
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber,
                            )
                        }
                        TextButton(onClick = onOpenUsage) {
                            Text("Usage", color = WarningAmber)
                        }
                    }
                }
            }

            if (!hasApiKey) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = WarningAmberContainer,
                    border = BorderStroke(1.dp, WarningAmber.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Key,
                                contentDescription = null,
                                tint = WarningAmber,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Add your Gemini API key to generate new chains.",
                                style = MaterialTheme.typography.bodySmall,
                                color = WarningAmber,
                            )
                        }
                        TextButton(onClick = onOpenKeySettings) {
                            Text("Add Key", color = WarningAmber)
                        }
                    }
                }
            }

            val controlsEnabled = !form.isGenerating && !form.isEnhancingIdea
            val orderedStyles = remember(form.recommendation.recommendedStyleIds) {
                PromptStyleRegistry.orderedForUi(form.recommendation.recommendedStyleIds)
            }
            val recommendedSet = remember(form.recommendation.recommendedStyleIds) {
                form.recommendation.recommendedStyleIds.toSet()
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = "Video Topic or Idea",
                        style = MaterialTheme.typography.labelLarge,
                        color = TextSecondary,
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (form.previousTopicBeforeEnhance != null && !form.isEnhancingIdea) {
                            TextButton(
                                onClick = { onAction(HomeUiAction.UndoEnhanceIdea) },
                                enabled = !form.isGenerating,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Undo,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Undo")
                            }
                        }
                        TextButton(
                            onClick = { onAction(HomeUiAction.EnhanceIdea) },
                            enabled = form.canEnhanceIdea && hasApiKey,
                        ) {
                            if (form.isEnhancingIdea) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    strokeWidth = 2.dp,
                                )
                                Spacer(modifier = Modifier.size(6.dp))
                                Text("Enhancing...")
                            } else {
                                Icon(
                                    imageVector = Icons.Rounded.AutoAwesome,
                                    contentDescription = null,
                                    tint = AccentCyan,
                                    modifier = Modifier.size(16.dp),
                                )
                                Spacer(modifier = Modifier.size(4.dp))
                                Text("Enhance Idea", color = AccentCyan)
                            }
                        }
                    }
                }
                OutlinedTextField(
                    value = form.topic,
                    onValueChange = { onAction(HomeUiAction.TopicChanged(it)) },
                    enabled = controlsEnabled,
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2,
                    maxLines = 4,
                    placeholder = { Text("e.g. How VPN encryption protects your data on public Wi-Fi") },
                )
            }

            OptionSection(title = "Duration") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    DurationOption.entries.forEach { option ->
                        FilterChip(
                            selected = form.duration == option,
                            onClick = { onAction(HomeUiAction.DurationSelected(option)) },
                            enabled = controlsEnabled,
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            OptionSection(title = "Aspect Ratio") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AspectRatioOption.entries.forEach { option ->
                        FilterChip(
                            selected = form.aspectRatio == option,
                            onClick = { onAction(HomeUiAction.AspectRatioSelected(option)) },
                            enabled = controlsEnabled,
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            OptionSection(title = "Content Mode") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    ContentMode.entries.forEach { mode ->
                        FilterChip(
                            selected = form.contentMode == mode,
                            onClick = { onAction(HomeUiAction.ContentModeSelected(mode)) },
                            enabled = controlsEnabled,
                            label = { Text(mode.label) },
                        )
                    }
                }
            }

            OptionSection(title = "Visual Style") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    orderedStyles.forEach { preset ->
                        val isMatch = preset.id in recommendedSet
                        val chipLabel = if (isMatch) "* ${preset.label} · Match" else preset.label
                        FilterChip(
                            selected = form.visualStylePresetId == preset.id,
                            onClick = { onAction(HomeUiAction.VisualStyleSelected(preset.id)) },
                            enabled = controlsEnabled,
                            label = { Text(chipLabel) },
                        )
                    }
                }
                if (form.visualStylePresetId == PromptStyleRegistry.CUSTOM_ID) {
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = form.customStyleDescription,
                        onValueChange = { onAction(HomeUiAction.CustomStyleChanged(it)) },
                        enabled = controlsEnabled,
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true,
                        label = { Text("Custom Visual Style") },
                        placeholder = { Text("e.g. Neo-brutalist cyber synthwave with neon lime") },
                    )
                }
            }

            OptionSection(title = "Language") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LanguageOption.entries.forEach { option ->
                        FilterChip(
                            selected = form.language == option,
                            onClick = { onAction(HomeUiAction.LanguageSelected(option)) },
                            enabled = controlsEnabled,
                            label = { Text(option.label) },
                        )
                    }
                }
                if (form.language == LanguageOption.INDONESIAN) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "English Visual Prompts",
                                style = MaterialTheme.typography.bodyMedium,
                            )
                            Text(
                                text = "Narration in Indonesian, visual/camera prompts in English",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                            )
                        }
                        Switch(
                            checked = form.keepVisualPromptsEnglish,
                            onCheckedChange = {
                                onAction(HomeUiAction.KeepVisualPromptsEnglishChanged(it))
                            },
                            enabled = controlsEnabled,
                        )
                    }
                }
            }

            OptionSection(title = "Target AI (Optional)") {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    TargetAiOption.entries.forEach { option ->
                        FilterChip(
                            selected = form.targetAi == option,
                            onClick = { onAction(HomeUiAction.TargetAiSelected(option)) },
                            enabled = controlsEnabled,
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            if (form.rateLimitError != null) {
                RateLimitBanner(
                    state = form.rateLimitError,
                    onRetry = {
                        if (form.canSubmit) {
                            onAction(HomeUiAction.GenerateProject)
                        }
                    },
                    onOpenUsage = onOpenUsage,
                    onSwitchToFlashLite = { onAction(HomeUiAction.SwitchToFlashLite) },
                )
            } else if (form.serverBusyError != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorRoseContainer,
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.WarningAmber,
                                contentDescription = null,
                                tint = ErrorRose,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = "Gemini Servers Busy (HTTP 503)",
                                style = MaterialTheme.typography.labelLarge,
                                color = ErrorRose,
                            )
                        }
                        Text(
                            text = form.serverBusyError,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRose.copy(alpha = 0.92f),
                        )
                        OutlinedButton(
                            onClick = { onAction(HomeUiAction.RetryWithFlashLite) },
                            enabled = form.canSubmit,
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
                                text = "Retry with ${GeminiModel.GEMINI_3_5_FLASH_LITE.apiId}",
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }
                }
            } else if (form.errorMessage != null) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = ErrorRoseContainer,
                    border = BorderStroke(1.dp, ErrorRose.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ErrorOutline,
                            contentDescription = null,
                            tint = ErrorRose,
                            modifier = Modifier.size(18.dp),
                        )
                        Text(
                            text = form.errorMessage,
                            style = MaterialTheme.typography.bodySmall,
                            color = ErrorRose,
                            modifier = Modifier.weight(1f),
                        )
                        if (selectedModel.requiresPaidTier || form.isTimeoutError) {
                            TextButton(onClick = onOpenKeySettings) {
                                Text("Settings", color = ErrorRose)
                            }
                        }
                    }
                }
            }

            Button(
                onClick = { onAction(HomeUiAction.GenerateProject) },
                enabled = form.canSubmit,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                shape = RoundedCornerShape(14.dp),
            ) {
                if (form.isGenerating) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary,
                    )
                    Spacer(modifier = Modifier.size(10.dp))
                    Text(
                        text = form.generatingStatusText ?: "Generating Prompt Chain...",
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                } else {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp),
                    )
                    Spacer(modifier = Modifier.size(8.dp))
                    Text("Generate Prompt Chain")
                }
            }
        }
    }
}

@Composable
private fun OptionSection(
    title: String,
    content: @Composable () -> Unit,
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelLarge,
            color = TextSecondary,
        )
        content()
    }
}
