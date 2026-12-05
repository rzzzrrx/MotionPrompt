package com.motionprompt.byok.presentation.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.formatter.MarkdownExporter
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.FinalAssemblyMode
import com.motionprompt.byok.domain.model.GeminiModel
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

    private val _uiEvents = MutableSharedFlow<WorkspaceUiEvent>()
    val uiEvents: SharedFlow<WorkspaceUiEvent> = _uiEvents.asSharedFlow()

    private val workspaceControlsFlow = combine(
        selectedTab,
        selectedAssemblyMode,
        refineDialogState,
    ) { tab, assemblyMode, refine ->
        Triple(tab, assemblyMode, refine)
    }

    val uiState: StateFlow<WorkspaceUiState> = combine(
        projectRepository.observeProject(projectId),
        settingsRepository.observeSettings(),
        usageRepository.observeProjectUsage(projectId),
        workspaceControlsFlow,
    ) { project, settings, projectUsage, (tab, assemblyMode, refine) ->
        WorkspaceUiState(
            project = project,
            projectUsage = projectUsage,
            freeTierOnly = settings.freeTierOnly,
            isLoading = project == null,
            hasApiKey = settings.hasApiKey,
            selectedTab = tab,
            selectedAssemblyMode = assemblyMode,
            refineDialog = refine,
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
            WorkspaceUiAction.ShareMarkdown -> shareMarkdown()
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
