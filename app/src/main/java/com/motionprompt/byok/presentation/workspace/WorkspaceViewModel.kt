package com.motionprompt.byok.presentation.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.formatter.MarkdownExporter
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.PromptPack
import com.motionprompt.byok.domain.model.ScenePrompt
import com.motionprompt.byok.domain.model.StoryboardScene
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UsageRepository
import com.motionprompt.byok.presentation.common.toBannerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class WorkspaceControlsState(
    val tab: WorkspaceTab,
    val assemblyMode: FinalAssemblyMode,
    val refine: RefineDialogState?,
    val polish: PolishDialogState?,
    val revertableSceneNumbers: Set<Int>,
    val canRevertFullChain: Boolean,
)

private data class SceneSnapshot(
    val scenePrompt: ScenePrompt,
    val storyboardScene: StoryboardScene?,
)

@HiltViewModel
class WorkspaceViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val projectRepository: ProjectRepository,
    settingsRepository: SettingsRepository,
    usageRepository: UsageRepository,
    private val markdownExporter: MarkdownExporter,
) : ViewModel() {

    private val projectId: String = checkNotNull(savedStateHandle.get<String>("projectId"))

    private val selectedTab = MutableStateFlow(WorkspaceTab.PROMPTS)
    private val selectedAssemblyMode = MutableStateFlow(FinalAssemblyMode.NO_AUDIO_MIX)
    private val refineDialogState = MutableStateFlow<RefineDialogState?>(null)
    private val polishDialogState = MutableStateFlow<PolishDialogState?>(null)
    private val sceneSnapshotsByNumber = MutableStateFlow<Map<Int, SceneSnapshot>>(emptyMap())
    private val preFullPolishPack = MutableStateFlow<PromptPack?>(null)

    private val _uiEvents = MutableSharedFlow<WorkspaceUiEvent>()
    val uiEvents: SharedFlow<WorkspaceUiEvent> = _uiEvents.asSharedFlow()

    private val primaryControlsFlow = combine(
        selectedTab,
        selectedAssemblyMode,
        refineDialogState,
        polishDialogState,
    ) { tab, assemblyMode, refine, polish ->
        WorkspaceControlsState(
            tab = tab,
            assemblyMode = assemblyMode,
            refine = refine,
            polish = polish,
            revertableSceneNumbers = emptySet(),
            canRevertFullChain = false,
        )
    }

    private val workspaceControlsFlow = combine(
        primaryControlsFlow,
        sceneSnapshotsByNumber,
        preFullPolishPack,
    ) { base, snapshots, fullSnapshot ->
        base.copy(
            revertableSceneNumbers = snapshots.keys,
            canRevertFullChain = fullSnapshot != null,
        )
    }

    val uiState: StateFlow<WorkspaceUiState> = combine(
        projectRepository.observeProject(projectId),
        settingsRepository.observeSettings(),
        usageRepository.observeProjectUsage(projectId),
        workspaceControlsFlow,
    ) { project, settings, projectUsage, controls ->
        WorkspaceUiState(
            project = project,
            projectUsage = projectUsage,
            freeTierOnly = settings.freeTierOnly,
            isLoading = project == null,
            hasApiKey = settings.hasApiKey,
            selectedTab = controls.tab,
            selectedAssemblyMode = controls.assemblyMode,
            refineDialog = controls.refine,
            polishDialog = controls.polish,
            revertableSceneNumbers = controls.revertableSceneNumbers,
            canRevertFullChain = controls.canRevertFullChain,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = WorkspaceUiState(),
    )

    fun onAction(action: WorkspaceUiAction) {
        when (action) {
            is WorkspaceUiAction.SelectTab -> {
                selectedTab.value = action.tab
            }
            is WorkspaceUiAction.SelectFinalAssemblyMode -> {
                selectedAssemblyMode.value = action.mode
            }
            is WorkspaceUiAction.ToggleStepDone -> {
                viewModelScope.launch {
                    projectRepository.toggleStepCompleted(projectId, action.stepId)
                }
            }
            is WorkspaceUiAction.OpenRefineDialog -> {
                refineDialogState.value = RefineDialogState(
                    target = action.target,
                    cardTitle = action.cardTitle,
                )
            }
            WorkspaceUiAction.DismissRefineDialog -> {
                if (refineDialogState.value?.isRefining != true) {
                    refineDialogState.value = null
                }
            }
            is WorkspaceUiAction.RefineInstructionChanged -> {
                refineDialogState.update { current ->
                    current?.copy(
                        instruction = action.value,
                        errorMessage = null,
                        rateLimitError = null,
                    )
                }
            }
            WorkspaceUiAction.SubmitRefine -> submitRefine()
            is WorkspaceUiAction.OpenPolishDialog -> {
                polishDialogState.value = PolishDialogState(target = action.target)
            }
            WorkspaceUiAction.DismissPolishDialog -> {
                if (polishDialogState.value?.isPolishing != true) {
                    polishDialogState.value = null
                }
            }
            is WorkspaceUiAction.PolishModeSelected -> {
                polishDialogState.update { current ->
                    current?.copy(
                        selectedMode = action.mode,
                        errorMessage = null,
                        rateLimitError = null,
                    )
                }
            }
            is WorkspaceUiAction.PolishTweakChanged -> {
                polishDialogState.update { current ->
                    current?.copy(
                        tweak = action.value,
                        errorMessage = null,
                        rateLimitError = null,
                    )
                }
            }
            WorkspaceUiAction.SubmitPolish -> submitPolish()
            is WorkspaceUiAction.RevertScenePolish -> revertScenePolish(action.sceneNumber)
            WorkspaceUiAction.RevertFullChainPolish -> revertFullChainPolish()
            WorkspaceUiAction.ShareMarkdown -> shareMarkdown()
        }
    }

    private fun submitPolish() {
        val dialog = polishDialogState.value ?: return
        if (dialog.isPolishing) return
        val currentProject = uiState.value.project ?: return

        viewModelScope.launch {
            polishDialogState.update {
                it?.copy(
                    isPolishing = true,
                    statusMessage = when (dialog.target) {
                        is PolishTarget.Scene -> "Polishing Scene ${dialog.target.sceneNumber}..."
                        PolishTarget.FullChain -> "Polishing full chain..."
                    },
                    errorMessage = null,
                    rateLimitError = null,
                )
            }

            when (val target = dialog.target) {
                is PolishTarget.Scene -> {
                    val prevScene = currentProject.promptPack.scenePrompts
                        .firstOrNull { it.sceneNumber == target.sceneNumber }
                    val prevStoryboard = currentProject.promptPack.storyboard
                        .firstOrNull { it.sceneNumber == target.sceneNumber }

                    val result = projectRepository.polishScene(
                        projectId = projectId,
                        sceneNumber = target.sceneNumber,
                        mode = dialog.selectedMode,
                        tweak = dialog.tweak.trim(),
                        onStatusUpdate = { status ->
                            polishDialogState.update { current ->
                                if (current?.isPolishing == true) current.copy(statusMessage = status) else current
                            }
                        },
                    )
                    result.fold(
                        onSuccess = {
                            if (prevScene != null) {
                                sceneSnapshotsByNumber.update { map ->
                                    map + (target.sceneNumber to SceneSnapshot(prevScene, prevStoryboard))
                                }
                            }
                            polishDialogState.value = null
                            _uiEvents.emit(
                                WorkspaceUiEvent.ShowSnackbar(
                                    "Polished Scene ${target.sceneNumber} (${dialog.selectedMode.label})"
                                )
                            )
                        },
                        onFailure = { error -> handlePolishError(error) },
                    )
                }

                PolishTarget.FullChain -> {
                    val preSnapshot = currentProject.promptPack
                    val result = projectRepository.polishFullChain(
                        projectId = projectId,
                        mode = dialog.selectedMode,
                        tweak = dialog.tweak.trim(),
                        onStatusUpdate = { status ->
                            polishDialogState.update { current ->
                                if (current?.isPolishing == true) current.copy(statusMessage = status) else current
                            }
                        },
                    )
                    result.fold(
                        onSuccess = {
                            preFullPolishPack.value = preSnapshot
                            sceneSnapshotsByNumber.value = emptyMap()
                            polishDialogState.value = null
                            _uiEvents.emit(
                                WorkspaceUiEvent.ShowSnackbar(
                                    "Full chain polished (${dialog.selectedMode.label}) · Tap Revert to undo"
                                )
                            )
                        },
                        onFailure = { error -> handlePolishError(error) },
                    )
                }
            }
        }
    }

    private fun handlePolishError(error: Throwable) {
        polishDialogState.update {
            if (error is DomainError.RateLimited) {
                it?.copy(
                    isPolishing = false,
                    statusMessage = null,
                    errorMessage = null,
                    rateLimitError = error.toBannerState(),
                )
            } else {
                it?.copy(
                    isPolishing = false,
                    statusMessage = null,
                    errorMessage = error.message ?: "Failed to polish storyboard.",
                    rateLimitError = null,
                )
            }
        }
    }

    private fun revertScenePolish(sceneNumber: Int) {
        val snapshot = sceneSnapshotsByNumber.value[sceneNumber] ?: return
        val currentProject = uiState.value.project ?: return

        viewModelScope.launch {
            val restoredScenes = currentProject.promptPack.scenePrompts.map { scene ->
                if (scene.sceneNumber == sceneNumber) snapshot.scenePrompt else scene
            }
            val restoredStoryboard = if (snapshot.storyboardScene != null) {
                currentProject.promptPack.storyboard.map { sb ->
                    if (sb.sceneNumber == sceneNumber) snapshot.storyboardScene else sb
                }
            } else {
                currentProject.promptPack.storyboard
            }
            val restoredPack = currentProject.promptPack.copy(
                scenePrompts = restoredScenes,
                storyboard = restoredStoryboard,
            )
            projectRepository.updatePromptPack(projectId, restoredPack).onSuccess {
                sceneSnapshotsByNumber.update { it - sceneNumber }
                _uiEvents.emit(WorkspaceUiEvent.ShowSnackbar("Reverted Scene $sceneNumber"))
            }
        }
    }

    private fun revertFullChainPolish() {
        val snapshot = preFullPolishPack.value ?: return
        viewModelScope.launch {
            projectRepository.updatePromptPack(projectId, snapshot).onSuccess {
                preFullPolishPack.value = null
                _uiEvents.emit(WorkspaceUiEvent.ShowSnackbar("Restored pre-polish storyboard"))
            }
        }
    }

    private fun submitRefine() {
        val dialog = refineDialogState.value ?: return
        val instruction = dialog.instruction.trim()
        if (instruction.isEmpty() || dialog.isRefining) return

        viewModelScope.launch {
            refineDialogState.update {
                it?.copy(
                    isRefining = true,
                    statusMessage = "Refining...",
                    errorMessage = null,
                    rateLimitError = null,
                )
            }
            val result = projectRepository.refinePromptStep(
                projectId = projectId,
                target = dialog.target,
                instruction = instruction,
                onStatusUpdate = { status ->
                    refineDialogState.update { current ->
                        if (current?.isRefining == true) {
                            current.copy(statusMessage = status)
                        } else {
                            current
                        }
                    }
                },
            )
            result.fold(
                onSuccess = {
                    refineDialogState.value = null
                    _uiEvents.emit(
                        WorkspaceUiEvent.ShowSnackbar(
                            "Updated ${dialog.cardTitle} via ${GeminiModel.REFINEMENT.apiId}"
                        )
                    )
                },
                onFailure = { error ->
                    refineDialogState.update {
                        if (error is DomainError.RateLimited) {
                            it?.copy(
                                isRefining = false,
                                statusMessage = null,
                                errorMessage = null,
                                rateLimitError = error.toBannerState(),
                            )
                        } else {
                            it?.copy(
                                isRefining = false,
                                statusMessage = null,
                                errorMessage = error.message ?: "Failed to refine prompt.",
                                rateLimitError = null,
                            )
                        }
                    }
                },
            )
        }
    }

    private fun shareMarkdown() {
        val currentProject = uiState.value.project ?: return
        viewModelScope.launch {
            val markdown = markdownExporter.export(currentProject)
            _uiEvents.emit(
                WorkspaceUiEvent.ShareMarkdownText(
                    subject = "${currentProject.title} · MotionPrompt Pack",
                    markdown = markdown,
                )
            )
        }
    }
}
