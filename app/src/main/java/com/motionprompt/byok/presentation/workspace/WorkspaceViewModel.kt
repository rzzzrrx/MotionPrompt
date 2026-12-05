package com.motionprompt.byok.presentation.workspace

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.formatter.MarkdownExporter
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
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
    private val markdownExporter: MarkdownExporter,
) : ViewModel() {

    private val projectId: String = checkNotNull(savedStateHandle.get<String>("projectId"))

    private val selectedTab = MutableStateFlow(WorkspaceTab.PROMPTS)
    private val refineDialogState = MutableStateFlow<RefineDialogState?>(null)

    private val _uiEvents = MutableSharedFlow<WorkspaceUiEvent>()
    val uiEvents: SharedFlow<WorkspaceUiEvent> = _uiEvents.asSharedFlow()

    val uiState: StateFlow<WorkspaceUiState> = combine(
        projectRepository.observeProject(projectId),
        settingsRepository.observeSettings(),
        selectedTab,
        refineDialogState,
    ) { project, settings, tab, refine ->
        WorkspaceUiState(
            project = project,
            isLoading = project == null,
            hasApiKey = settings.hasApiKey,
            selectedTab = tab,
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
                    current?.copy(instruction = action.value, errorMessage = null)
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
            refineDialogState.update { it?.copy(isRefining = true, errorMessage = null) }
            val result = projectRepository.refinePromptStep(
                projectId = projectId,
                target = dialog.target,
                instruction = instruction,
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
                        it?.copy(
                            isRefining = false,
                            errorMessage = error.message ?: "Failed to refine prompt.",
                        )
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
