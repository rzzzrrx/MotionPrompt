package com.motionprompt.byok.presentation.workspace

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.EnhanceMode
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.Project
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.RefineTarget
import com.motionprompt.byok.presentation.common.RateLimitBannerState

enum class WorkspaceTab(val label: String) {
    PROMPTS("Prompts"),
    STORYBOARD_SCRIPT("Storyboard & Script"),
}

sealed interface PolishTarget {
    data class Scene(val sceneNumber: Int, val title: String) : PolishTarget
    data object FullChain : PolishTarget
}

@Immutable
data class PolishDialogState(
    val target: PolishTarget,
    val selectedMode: EnhanceMode = EnhanceMode.CINEMATIC,
    val tweak: String = "",
    val isPolishing: Boolean = false,
    val statusMessage: String? = null,
    val errorMessage: String? = null,
    val rateLimitError: RateLimitBannerState? = null,
)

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
    val polishDialog: PolishDialogState? = null,
    val revertableSceneNumbers: Set<Int> = emptySet(),
    val canRevertFullChain: Boolean = false,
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
    data class OpenPolishDialog(val target: PolishTarget) : WorkspaceUiAction
    data object DismissPolishDialog : WorkspaceUiAction
    data class PolishModeSelected(val mode: EnhanceMode) : WorkspaceUiAction
    data class PolishTweakChanged(val value: String) : WorkspaceUiAction
    data object SubmitPolish : WorkspaceUiAction
    data class RevertScenePolish(val sceneNumber: Int) : WorkspaceUiAction
    data object RevertFullChainPolish : WorkspaceUiAction
    data object ShareMarkdown : WorkspaceUiAction
}

sealed interface WorkspaceUiEvent {
    data class ShareMarkdownText(val subject: String, val markdown: String) : WorkspaceUiEvent
    data class ShowSnackbar(val message: String) : WorkspaceUiEvent
}
