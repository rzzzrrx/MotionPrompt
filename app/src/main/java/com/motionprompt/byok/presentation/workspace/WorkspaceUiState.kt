package com.motionprompt.byok.presentation.workspace

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.RefineTarget
import com.motionprompt.byok.presentation.common.RateLimitBannerState

enum class WorkspaceTab(val label: String) {
    PROMPTS("Prompts"),
    STORYBOARD_SCRIPT("Storyboard & Script"),
}

@Immutable
data class RefineDialogState(
    val target: RefineTarget,
    val cardTitle: String,
    val instruction: String = "",
    val isRefining: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val rateLimitError: RateLimitBannerState? = null,
)

@Immutable
data class WorkspaceUiState(
    val project: Project? = null,
    val projectUsage: ProjectUsageSummary? = null,
    val freeTierOnly: Boolean = true,
    val isLoading: Boolean = true,
    val hasApiKey: Boolean = false,
    val selectedTab: WorkspaceTab = WorkspaceTab.PROMPTS,
    val selectedAssemblyMode: FinalAssemblyMode = FinalAssemblyMode.NO_AUDIO_MIX,
    val refineDialog: RefineDialogState? = null,
)

@Immutable
sealed interface WorkspaceUiAction {
    data class SelectTab(val tab: WorkspaceTab) : WorkspaceUiAction
    data class SelectFinalAssemblyMode(val mode: FinalAssemblyMode) : WorkspaceUiAction
    data class ToggleStepDone(val stepId: String) : WorkspaceUiAction
    data class OpenRefineDialog(val target: RefineTarget, val cardTitle: String) : WorkspaceUiAction
    data object DismissRefineDialog : WorkspaceUiAction
    data class RefineInstructionChanged(val value: String) : WorkspaceUiAction
    data object SubmitRefine : WorkspaceUiAction
    data object ShareMarkdown : WorkspaceUiAction
}

sealed interface WorkspaceUiEvent {
    data class ShareMarkdownText(val subject: String, val markdown: String) : WorkspaceUiEvent
    data class ShowSnackbar(val message: String) : WorkspaceUiEvent
}
