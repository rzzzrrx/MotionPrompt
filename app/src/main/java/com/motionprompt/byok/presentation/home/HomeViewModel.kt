package com.motionprompt.byok.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.model.CreateProjectRequest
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
class HomeViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val createFormState = MutableStateFlow(CreateProjectFormState())
    private val hasLoadedOnce = MutableStateFlow(false)

    private val _uiEvents = MutableSharedFlow<HomeUiEvent>()
    val uiEvents: SharedFlow<HomeUiEvent> = _uiEvents.asSharedFlow()

    val uiState: StateFlow<HomeUiState> = combine(
        projectRepository.observeProjects(),
        settingsRepository.observeSettings(),
        createFormState,
        hasLoadedOnce,
    ) { projects, settings, form, loaded ->
        HomeUiState(
            projects = projects,
            isLoading = !loaded && projects.isEmpty(),
            hasApiKey = settings.hasApiKey,
            selectedModel = settings.selectedModel,
            createForm = form,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomeUiState(),
    )

    init {
        viewModelScope.launch {
            projectRepository.ensureSampleProjectSeeded()
            hasLoadedOnce.value = true
        }
    }

    fun onAction(action: HomeUiAction) {
        when (action) {
            HomeUiAction.OpenCreateSheet -> {
                createFormState.update { it.copy(isSheetOpen = true, errorMessage = null) }
            }
            HomeUiAction.DismissCreateSheet -> {
                if (!createFormState.value.isGenerating) {
                    createFormState.update { it.copy(isSheetOpen = false, errorMessage = null) }
                }
            }
            is HomeUiAction.TopicChanged -> {
                createFormState.update { it.copy(topic = action.value, errorMessage = null) }
            }
            is HomeUiAction.DurationSelected -> {
                createFormState.update { it.copy(duration = action.option) }
            }
            is HomeUiAction.AspectRatioSelected -> {
                createFormState.update { it.copy(aspectRatio = action.option) }
            }
            is HomeUiAction.VisualStyleSelected -> {
                createFormState.update { it.copy(visualStyle = action.option) }
            }
            is HomeUiAction.CustomStyleChanged -> {
                createFormState.update { it.copy(customStyleDescription = action.value) }
            }
            is HomeUiAction.LanguageSelected -> {
                createFormState.update { it.copy(language = action.option) }
            }
            is HomeUiAction.TargetAiSelected -> {
                createFormState.update { it.copy(targetAi = action.option) }
            }
            HomeUiAction.GenerateProject -> generateProject()
            is HomeUiAction.DeleteProject -> deleteProject(action.projectId)
            HomeUiAction.ClearError -> {
                createFormState.update { it.copy(errorMessage = null) }
            }
        }
    }

    private fun generateProject() {
        val form = createFormState.value
        if (!form.canSubmit) return

        viewModelScope.launch {
            createFormState.update { it.copy(isGenerating = true, errorMessage = null) }
            val request = CreateProjectRequest(
                topic = form.topic.trim(),
                duration = form.duration,
                aspectRatio = form.aspectRatio,
                visualStyle = form.visualStyle,
                customStyleDescription = form.customStyleDescription.trim(),
                language = form.language,
                targetAi = form.targetAi,
            )
            val result = projectRepository.createAndGenerateProject(request)
            result.fold(
                onSuccess = { project ->
                    createFormState.value = CreateProjectFormState(isSheetOpen = false)
                    _uiEvents.emit(HomeUiEvent.NavigateToWorkspace(project.id))
                },
                onFailure = { error ->
                    createFormState.update {
                        it.copy(
                            isGenerating = false,
                            errorMessage = error.message ?: "Failed to generate prompt chain.",
                        )
                    }
                },
            )
        }
    }

    private fun deleteProject(projectId: String) {
        viewModelScope.launch {
            projectRepository.deleteProject(projectId)
            _uiEvents.emit(HomeUiEvent.ShowMessage("Project deleted"))
        }
    }
}
