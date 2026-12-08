package com.motionprompt.byok.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.model.CreateProjectRequest
import com.motionprompt.byok.domain.model.DailyModelQuotaStatus
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ModelQuotaStoreState
import com.motionprompt.byok.domain.model.ProjectUsageSummary
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.model.UsageLog
import com.motionprompt.byok.domain.repository.ProjectRepository
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UsageRepository
import com.motionprompt.byok.domain.usage.DailyQuotaCalculator
import com.motionprompt.byok.domain.usage.UsageTimeUtils
import com.motionprompt.byok.presentation.common.toBannerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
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

private data class HomeUsageInputs(
    val projectUsageById: Map<String, ProjectUsageSummary>,
    val allLogs: List<UsageLog>,
    val alertConfig: UsageAlertConfig,
    val quotaStore: ModelQuotaStoreState,
)

private data class HomeUsageOverview(
    val projectUsageById: Map<String, ProjectUsageSummary> = emptyMap(),
    val dailyQuotaStatus: DailyModelQuotaStatus = DailyModelQuotaStatus(),
    val dailyAlertMessage: String? = null,
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val projectRepository: ProjectRepository,
    private val settingsRepository: SettingsRepository,
    usageRepository: UsageRepository,
) : ViewModel() {

    private val createFormState = MutableStateFlow(CreateProjectFormState())
    private val hasLoadedOnce = MutableStateFlow(false)
    private var topicDebounceJob: Job? = null

    private val _uiEvents = MutableSharedFlow<HomeUiEvent>()
    val uiEvents: SharedFlow<HomeUiEvent> = _uiEvents.asSharedFlow()

    private val clockTickerFlow = flow {
        while (true) {
            emit(Instant.now())
            delay(30_000L)
        }
    }

    private val usageInputsFlow = combine(
        usageRepository.observeProjectUsageMap(),
        usageRepository.observeAllUsageLogs(),
        usageRepository.observeAlertConfig(),
        usageRepository.observeModelQuotaStore(),
    ) { usageById, allLogs, alertConfig, quotaStore ->
        HomeUsageInputs(
            projectUsageById = usageById,
            allLogs = allLogs,
            alertConfig = alertConfig,
            quotaStore = quotaStore,
        )
    }

    private val usageOverviewFlow = combine(
        usageInputsFlow,
        settingsRepository.observeSettings(),
        clockTickerFlow,
    ) { inputs, settings, nowInstant ->
        val startOfDay = UsageTimeUtils.startOfPacificDayMillis(nowInstant)
        val todayLogs = inputs.allLogs.filter { it.timestampMs >= startOfDay }
        val todayRequests = todayLogs.size
        val todaySpend = todayLogs.sumOf { it.estimatedCostUsd }

        val dailyQuotaStatus = DailyQuotaCalculator.computeForModel(
            model = settings.selectedModel,
            allLogs = inputs.allLogs,
            storeState = inputs.quotaStore,
            nowInstant = nowInstant,
        )

        val alertParts = mutableListOf<String>()
        val maxReqs = inputs.alertConfig.maxDailyRequests
        if (maxReqs != null && todayRequests >= maxReqs) {
            alertParts += "$todayRequests/$maxReqs requests today"
        }
        if (!settings.freeTierOnly) {
            val maxSpend = inputs.alertConfig.maxDailySpendUsd
            if (maxSpend != null && todaySpend >= maxSpend) {
                alertParts += "${UsageTimeUtils.formatUsd(todaySpend)}/${UsageTimeUtils.formatUsd(maxSpend)} spend today"
            }
        }

        HomeUsageOverview(
            projectUsageById = inputs.projectUsageById,
            dailyQuotaStatus = dailyQuotaStatus,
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
            dailyQuotaStatus = usageOverview.dailyQuotaStatus,
            freeTierOnly = settings.freeTierOnly,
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
                if (!createFormState.value.isGenerating && !createFormState.value.isEnhancingIdea) {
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
                scheduleTopicRecommendation(action.value)
            }
            HomeUiAction.EnhanceIdea -> enhanceIdea()
            HomeUiAction.UndoEnhanceIdea -> {
                val previous = createFormState.value.previousTopicBeforeEnhance
                if (previous != null) {
                    createFormState.update {
                        it.copy(
                            topic = previous,
                            previousTopicBeforeEnhance = null,
                            errorMessage = null,
                        )
                    }
                    recomputeRecommendationsNow()
                }
            }
            is HomeUiAction.DurationSelected -> {
                createFormState.update { it.copy(duration = action.option) }
            }
            is HomeUiAction.AspectRatioSelected -> {
                createFormState.update { it.copy(aspectRatio = action.option) }
            }
            is HomeUiAction.ContentModeSelected -> {
                createFormState.update {
                    it.copy(
                        contentMode = action.mode,
                        hasUserSelectedContentMode = true,
                    )
                }
            }
            is HomeUiAction.VisualStyleSelected -> {
                createFormState.update { it.copy(visualStylePresetId = action.presetId) }
            }
            is HomeUiAction.CustomStyleChanged -> {
                createFormState.update { it.copy(customStyleDescription = action.value) }
            }
            is HomeUiAction.LanguageSelected -> {
                createFormState.update { it.copy(language = action.option) }
            }
            is HomeUiAction.KeepVisualPromptsEnglishChanged -> {
                createFormState.update { it.copy(keepVisualPromptsEnglish = action.enabled) }
            }
            is HomeUiAction.TargetAiSelected -> {
                createFormState.update { it.copy(targetAi = action.option) }
                recomputeRecommendationsNow()
            }
            HomeUiAction.GenerateProject -> generateProject()
            HomeUiAction.RetryWithFlashLite -> generateProject(modelOverride = GeminiModel.GEMINI_3_5_FLASH_LITE)
            HomeUiAction.SwitchToFlashLite -> switchToFlashLite()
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

    private fun scheduleTopicRecommendation(topic: String) {
        topicDebounceJob?.cancel()
        topicDebounceJob = viewModelScope.launch {
            delay(350L)
            applyRecommendations(topic = topic)
        }
    }

    private fun recomputeRecommendationsNow() {
        topicDebounceJob?.cancel()
        applyRecommendations(topic = createFormState.value.topic)
    }

    private fun applyRecommendations(topic: String) {
        createFormState.update { current ->
            val rec = PromptStyleRegistry.computeRecommendations(
                topic = topic,
                targetAi = current.targetAi,
            )
            val resolvedMode = if (!current.hasUserSelectedContentMode && rec.suggestedMode != null) {
                rec.suggestedMode
            } else {
                current.contentMode
            }
            current.copy(
                recommendation = rec,
                contentMode = resolvedMode,
            )
        }
    }

    private fun enhanceIdea() {
        val form = createFormState.value
        if (!form.canEnhanceIdea) return

        val originalTopic = form.topic
        viewModelScope.launch {
            createFormState.update {
                it.copy(
                    isEnhancingIdea = true,
                    errorMessage = null,
                    isTimeoutError = false,
                    rateLimitError = null,
                    serverBusyError = null,
                )
            }
            val result = projectRepository.enhanceTopicIdea(
                roughTopic = originalTopic,
                contentMode = form.contentMode,
                language = form.language,
            )
            result.fold(
                onSuccess = { enhanced ->
                    createFormState.update {
                        it.copy(
                            topic = enhanced,
                            previousTopicBeforeEnhance = originalTopic,
                            isEnhancingIdea = false,
                        )
                    }
                    recomputeRecommendationsNow()
                },
                onFailure = { error ->
                    createFormState.update {
                        when (error) {
                            is DomainError.RateLimited -> it.copy(
                                isEnhancingIdea = false,
                                rateLimitError = error.toBannerState(),
                            )
                            is DomainError.ServerBusy -> it.copy(
                                isEnhancingIdea = false,
                                serverBusyError = error.message,
                            )
                            is DomainError.TimeoutError -> it.copy(
                                isEnhancingIdea = false,
                                errorMessage = error.message,
                                isTimeoutError = true,
                            )
                            else -> it.copy(
                                isEnhancingIdea = false,
                                errorMessage = error.message ?: "Failed to enhance idea.",
                            )
                        }
                    }
                },
            )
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
                contentMode = form.contentMode,
                visualStylePresetId = form.visualStylePresetId,
                customStyleDescription = form.customStyleDescription.trim(),
                language = form.language,
                keepVisualPromptsEnglish = form.keepVisualPromptsEnglish,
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

    private fun switchToFlashLite() {
        viewModelScope.launch {
            settingsRepository.selectModel(GeminiModel.GEMINI_3_5_FLASH_LITE)
            createFormState.update {
                it.copy(
                    rateLimitError = null,
                    errorMessage = null,
                    serverBusyError = null,
                )
            }
            _uiEvents.emit(
                HomeUiEvent.ShowMessage("Switched to ${GeminiModel.GEMINI_3_5_FLASH_LITE.apiId} (Free)")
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
