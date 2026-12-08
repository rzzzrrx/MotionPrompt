package com.motionprompt.byok.presentation.home

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.director.ContentMode
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.director.StyleRecommendation
import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.DailyModelQuotaStatus
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.TargetAiOption
import com.motionprompt.byok.presentation.common.RateLimitBannerState

@Immutable
data class CreateProjectFormState(
    val isSheetOpen: Boolean = false,
    val topic: String = "",
    val previousTopicBeforeEnhance: String? = null,
    val isEnhancingIdea: Boolean = false,
    val duration: DurationOption = DurationOption.SEC_45,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val contentMode: ContentMode = ContentMode.INFORMATIONAL,
    val hasUserSelectedContentMode: Boolean = false,
    val visualStylePresetId: String = PromptStyleRegistry.AUTO_MATCH_ID,
    val customStyleDescription: String = "",
    val recommendation: StyleRecommendation = StyleRecommendation(),
    val language: LanguageOption = LanguageOption.ENGLISH,
    val keepVisualPromptsEnglish: Boolean = true,
    val targetAi: TargetAiOption = TargetAiOption.UNIVERSAL,
    val isGenerating: Boolean = false,
    val generatingStatusText: String? = null,
    val errorMessage: String? = null,
    val isTimeoutError: Boolean = false,
    val rateLimitError: RateLimitBannerState? = null,
    val serverBusyError: String? = null,
) {
    val canSubmit: Boolean
        get() = topic.isNotBlank() &&
            !isGenerating &&
            !isEnhancingIdea &&
            (visualStylePresetId != PromptStyleRegistry.CUSTOM_ID || customStyleDescription.isNotBlank())

    val canEnhanceIdea: Boolean
        get() = topic.isNotBlank() && !isGenerating && !isEnhancingIdea
}

@Immutable
data class HomeUiState(
    val projects: List<Project> = emptyList(),
    val projectUsageById: Map<String, ProjectUsageSummary> = emptyMap(),
    val dailyQuotaStatus: DailyModelQuotaStatus = DailyModelQuotaStatus(),
    val freeTierOnly: Boolean = true,
    val dailyAlertMessage: String? = null,
    val isLoading: Boolean = true,
    val hasApiKey: Boolean = false,
    val selectedModel: GeminiModel = GeminiModel.DEFAULT,
    val createForm: CreateProjectFormState = CreateProjectFormState(),
)

@Immutable
sealed interface HomeUiAction {
    data object OpenCreateSheet : HomeUiAction
    data object DismissCreateSheet : HomeUiAction
    data class TopicChanged(val value: String) : HomeUiAction
    data object EnhanceIdea : HomeUiAction
    data object UndoEnhanceIdea : HomeUiAction
    data class DurationSelected(val option: DurationOption) : HomeUiAction
    data class AspectRatioSelected(val option: AspectRatioOption) : HomeUiAction
    data class ContentModeSelected(val mode: ContentMode) : HomeUiAction
    data class VisualStyleSelected(val presetId: String) : HomeUiAction
    data class CustomStyleChanged(val value: String) : HomeUiAction
    data class LanguageSelected(val option: LanguageOption) : HomeUiAction
    data class KeepVisualPromptsEnglishChanged(val enabled: Boolean) : HomeUiAction
    data class TargetAiSelected(val option: TargetAiOption) : HomeUiAction
    data object GenerateProject : HomeUiAction
    data object RetryWithFlashLite : HomeUiAction
    data object SwitchToFlashLite : HomeUiAction
    data class DeleteProject(val projectId: String) : HomeUiAction
    data object ClearError : HomeUiAction
}

sealed interface HomeUiEvent {
    data class NavigateToWorkspace(val projectId: String) : HomeUiEvent
    data class ShowMessage(val message: String) : HomeUiEvent
}
