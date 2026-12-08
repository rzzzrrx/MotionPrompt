package com.motionprompt.byok.presentation.bridge

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.director.BridgeOutputFormat
import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.DirectorParams
import com.motionprompt.byok.domain.director.PromptDirectorEngine
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.director.StyleRecommendation
import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.TargetAiOption

enum class GeminiBridgeTab(val label: String) {
    ENCHANT("Enchant"),
    IMPORT_JSON("Import JSON"),
}

@Immutable
data class GeminiBridgeUiState(
    val selectedTab: GeminiBridgeTab = GeminiBridgeTab.ENCHANT,
    val topic: String = "",
    val duration: DurationOption = DurationOption.SEC_45,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val contentMode: ContentMode = ContentMode.INFORMATIONAL,
    val hasUserSelectedContentMode: Boolean = false,
    val visualStylePresetId: String = PromptStyleRegistry.AUTO_MATCH_ID,
    val customStyleText: String = "",
    val recommendation: StyleRecommendation = StyleRecommendation(),
    val language: LanguageOption = LanguageOption.ENGLISH,
    val keepVisualPromptsEnglish: Boolean = true,
    val targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
    val outputFormat: BridgeOutputFormat = BridgeOutputFormat.IMPORTABLE_JSON,
    val compiledPrompt: String = PromptDirectorEngine.buildGeminiBridgePrompt(
        params = DirectorParams(topic = ""),
        format = BridgeOutputFormat.IMPORTABLE_JSON,
    ),
    val isRePolishMode: Boolean = false,
    val rePolishProjectTitle: String? = null,
    val importJsonText: String = "",
    val detectedClipboardJson: String? = null,
    val importError: String? = null,
    val isImporting: Boolean = false,
) {
    fun toDirectorParams(): DirectorParams = DirectorParams(
        topic = topic,
        duration = duration,
        aspectRatio = aspectRatio,
        contentMode = contentMode,
        stylePresetId = visualStylePresetId,
        customStyleText = customStyleText,
        language = language,
        keepVisualPromptsEnglish = keepVisualPromptsEnglish,
        targetAi = targetAi,
    )
}

@Immutable
sealed interface GeminiBridgeUiAction {
    data class SelectTab(val tab: GeminiBridgeTab) : GeminiBridgeUiAction
    data class TopicChanged(val value: String) : GeminiBridgeUiAction
    data class DurationSelected(val option: DurationOption) : GeminiBridgeUiAction
    data class AspectRatioSelected(val option: AspectRatioOption) : GeminiBridgeUiAction
    data class ContentModeSelected(val mode: ContentMode) : GeminiBridgeUiAction
    data class VisualStyleSelected(val presetId: String) : GeminiBridgeUiAction
    data class CustomStyleChanged(val value: String) : GeminiBridgeUiAction
    data class LanguageSelected(val option: LanguageOption) : GeminiBridgeUiAction
    data class KeepVisualPromptsEnglishChanged(val enabled: Boolean) : GeminiBridgeUiAction
    data class TargetAiSelected(val option: TargetAiOption) : GeminiBridgeUiAction
    data class OutputFormatSelected(val format: BridgeOutputFormat) : GeminiBridgeUiAction
    data class CompiledPromptEdited(val value: String) : GeminiBridgeUiAction
    data object ResetCompiledPrompt : GeminiBridgeUiAction
    data class ImportJsonChanged(val value: String) : GeminiBridgeUiAction
    data class ClipboardChecked(val clipboardText: String?) : GeminiBridgeUiAction
    data object PasteDetectedJson : GeminiBridgeUiAction
    data class PasteManualClipboard(val clipboardText: String?) : GeminiBridgeUiAction
    data object ParseAndSaveJson : GeminiBridgeUiAction
}

sealed interface GeminiBridgeUiEvent {
    data class NavigateToWorkspace(val projectId: String) : GeminiBridgeUiEvent
    data class ShowMessage(val message: String) : GeminiBridgeUiEvent
}
