package com.motionprompt.byok.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UsageRepository
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import com.motionprompt.byok.presentation.common.toBannerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.Instant
import javax.inject.Inject

private data class HomeUsageOverview(
    val projectUsageById: Map<String, ProjectUsageSummary> = emptyMap(),
    val dailyAlertMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    settingsRepository: SettingsRepository,
    usageRepository: UsageRepository,
) : ViewModel() {

    private val createFormState = MutableStateFlow(CreateProjectFormState())
    private val hasLoadedOnce = MutableStateFlow(false)

    private val _uiEvents = MutableSharedFlow<HomeUiEvent>()
    val uiEvents: SharedFlow<HomeUiEvent> = _uiEvents.asSharedFlow()

    private val clockTickerFlow = flow {
        while (true) {
            emit(Instant.now())
            delay(30_000L)
        }
    }

    private val usageOverviewFlow = combine(
        usageRepository.observeProjectUsageMap(),
        usageRepository.observeAllUsageLogs(),
        usageRepository.observeAlertConfig(),
        clockTickerFlow,
    ) { usageById, allLogs, alertConfig, nowInstant ->
        val startOfDay = UsageTimeUtils.startOfPacificDayMillis(nowInstant)
        val todayLogs = allLogs.filter { it.timestampMs >= startOfDay }
        val todayRequests = todayLogs.size
        val todaySpend = todayLogs.sumOf { it.estimatedCostUsd }

        val alertParts = mutableListOf<String>()
        val maxReqs = alertConfig.maxDailyRequests
        if (maxReqs != null && todayRequests >= maxReqs) {
            alertParts += "$todayRequests/$maxReqs requests today"
        }
        val maxSpend = alertConfig.maxDailySpendUsd
        if (maxSpend != null && todaySpend >= maxSpend) {
            alertParts += "${UsageTimeUtils.formatUsd(todaySpend)}/${UsageTimeUtils.formatUsd(maxSpend)} spend today"
        }

        HomeUsageOverview(
            projectUsageById = usageById,
            dailyAlertMessage = alertParts.takeIf { it.isNotEmpty() }
                ?.joinToString(separator = " · ", prefix = "Daily alert reached: "),
        )
    }

    val uiState: StateFlow<HomeUiState> = combine(
        projectRepository.observeProjects(),
        settingsRepository.observeSettings(),
        createFormState,
        hasLoadedOnce,
        usageOverviewFlow,
    ) { projects, settings, form, loaded, usageOverview ->
        HomeUiState(
            projects = projects,
            projectUsageById = usageOverview.projectUsageById,
            dailyAlertMessage = usageOverview.dailyAlertMessage,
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
                createFormState.update {
                    it.copy(
                        isSheetOpen = true,
                        generatingStatusText = null,
                        errorMessage = null,
                        isTimeoutError = false,
                        rateLimitError = null,
                        serverBusyError = null,
                    )
                }
            }
            HomeUiAction.DismissCreateSheet -> {
                if (!createFormState.value.isGenerating) {
                    createFormState.update {
                        it.copy(
                            isSheetOpen = false,
                            generatingStatusText = null,
                            errorMessage = null,
                            isTimeoutError = false,
                            rateLimitError = null,
                            serverBusyError = null,
                        )
                    }
                }
            }
            is HomeUiAction.TopicChanged -> {
                createFormState.update {
                    it.copy(
                        topic = action.value,
                        errorMessage = null,
                        isTimeoutError = false,
                        rateLimitError = null,
                        serverBusyError = null,
                    )
                }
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
            HomeUiAction.RetryWithFlashLite -> generateProject(modelOverride = GeminiModel.GEMINI_3_5_FLASH_LITE)
            is HomeUiAction.DeleteProject -> deleteProject(action.projectId)
            HomeUiAction.ClearError -> {
                createFormState.update {
                    it.copy(
                        errorMessage = null,
                        isTimeoutError = false,
                        rateLimitError = null,
                        serverBusyError = null,
                    )
                }
            }
        }
    }

    private fun generateProject(modelOverride: GeminiModel? = null) {
        val form = createFormState.value
        if (!form.canSubmit) return

        viewModelScope.launch {
            val initialStatus = if (modelOverride != null) {
                "Generating with ${modelOverride.apiId}..."
            } else {
                "Generating Prompt Chain..."
            }
            createFormState.update {
                it.copy(
                    isGenerating = true,
                    generatingStatusText = initialStatus,
                    errorMessage = null,
                    isTimeoutError = false,
                    rateLimitError = null,
                    serverBusyError = null,
                )
            }
            val request = CreateProjectRequest(
                topic = form.topic.trim(),
                duration = form.duration,
                aspectRatio = form.aspectRatio,
                visualStyle = form.visualStyle,
                customStyleDescription = form.customStyleDescription.trim(),
                language = form.language,
                targetAi = form.targetAi,
            )
            val result = projectRepository.createAndGenerateProject(
                request = request,
                modelOverride = modelOverride,
                onStatusUpdate = { statusText ->
                    createFormState.update { current ->
                        if (current.isGenerating) {
                            current.copy(generatingStatusText = statusText)
                        } else {
                            current
                        }
                    }
                },
            )
            result.fold(
                onSuccess = { project ->
                    createFormState.value = CreateProjectFormState(isSheetOpen = false)
                    _uiEvents.emit(HomeUiEvent.NavigateToWorkspace(project.id))
                },
                onFailure = { error ->
                    createFormState.update {
                        when (error) {
                            is DomainError.RateLimited -> it.copy(
                                isGenerating = false,
                                generatingStatusText = null,
                                errorMessage = null,
                                isTimeoutError = false,
                                rateLimitError = error.toBannerState(),
                                serverBusyError = null,
                            )
                            is DomainError.ServerBusy -> it.copy(
                                isGenerating = false,
                                generatingStatusText = null,
                                errorMessage = null,
                                isTimeoutError = false,
                                rateLimitError = null,
                                serverBusyError = error.message,
                            )
                            is DomainError.TimeoutError -> it.copy(
                                isGenerating = false,
                                generatingStatusText = null,
                                errorMessage = error.message,
                                isTimeoutError = true,
                                rateLimitError = null,
                                serverBusyError = null,
                            )
                            else -> it.copy(
                                isGenerating = false,
                                generatingStatusText = null,
                                errorMessage = error.message ?: "Failed to generate prompt chain.",
                                isTimeoutError = false,
                                rateLimitError = null,
                                serverBusyError = null,
                            )
                        }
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
