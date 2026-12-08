package com.motionprompt.byok.presentation.bridge

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.director.ImportParseResult
import com.motionprompt.byok.domain.director.PromptDirectorEngine
import com.motionprompt.byok.domain.director.PromptStyleRegistry
import com.motionprompt.byok.domain.director.StoryboardJsonImporter
import com.motionprompt.byok.domain.model.AspectRatioOption
import com.motionprompt.byok.domain.model.DurationOption
import com.motionprompt.byok.domain.model.LanguageOption
import com.motionprompt.byok.domain.repository.ProjectRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import javax.inject.Inject

@HiltViewModel
class GeminiBridgeViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val projectRepository: ProjectRepository,
    private val json: Json,
) : ViewModel() {

    private val repolishProjectId: String? = savedStateHandle
        .get<String>("repolishProjectId")
        ?.takeIf { it.isNotBlank() }

    private val _uiState = MutableStateFlow(GeminiBridgeUiState())
    val uiState: StateFlow<GeminiBridgeUiState> = _uiState.asStateFlow()

    private val _uiEvents = MutableSharedFlow<GeminiBridgeUiEvent>()
    val uiEvents: SharedFlow<GeminiBridgeUiEvent> = _uiEvents.asSharedFlow()

    private var topicDebounceJob: Job? = null

    init {
        if (repolishProjectId != null) {
            loadRePolishProject(repolishProjectId)
        }
    }

    private fun loadRePolishProject(projectId: String) {
        viewModelScope.launch {
            val project = projectRepository.getProjectById(projectId) ?: return@launch
            val packJson = json.encodeToString(project.promptPack)
            val rePolishPrompt = PromptDirectorEngine.buildRePolishInGeminiAppPrompt(
                project = project,
                currentPackJson = packJson,
            )
            val matchedDuration = DurationOption.entries.firstOrNull {
                it.seconds == project.durationSeconds
            } ?: DurationOption.SEC_45
            val matchedAspect = AspectRatioOption.entries.firstOrNull {
                it.value == project.aspectRatio
            } ?: AspectRatioOption.PORTRAIT_9_16
            val matchedLanguage = LanguageOption.entries.firstOrNull {
                it.label.equals(project.language, ignoreCase = true)
            } ?: LanguageOption.ENGLISH

            _uiState.update {
                it.copy(
                    topic = project.topic,
                    duration = matchedDuration,
                    aspectRatio = matchedAspect,
                    language = matchedLanguage,
                    compiledPrompt = rePolishPrompt,
                    isRePolishMode = true,
                    rePolishProjectTitle = project.title,
                )
            }
        }
    }

    fun onAction(action: GeminiBridgeUiAction) {
        when (action) {
            is GeminiBridgeUiAction.SelectTab -> {
                _uiState.update { it.copy(selectedTab = action.tab) }
            }
            is GeminiBridgeUiAction.TopicChanged -> {
                updateAndRecompile { it.copy(topic = action.value, isRePolishMode = false) }
                scheduleTopicRecommendation(action.value)
            }
            is GeminiBridgeUiAction.DurationSelected -> {
                updateAndRecompile { it.copy(duration = action.option, isRePolishMode = false) }
            }
            is GeminiBridgeUiAction.AspectRatioSelected -> {
                updateAndRecompile { it.copy(aspectRatio = action.option, isRePolishMode = false) }
            }
            is GeminiBridgeUiAction.ContentModeSelected -> {
                updateAndRecompile {
                    it.copy(
                        contentMode = action.mode,
                        hasUserSelectedContentMode = true,
                        isRePolishMode = false,
                    )
                }
            }
            is GeminiBridgeUiAction.VisualStyleSelected -> {
                updateAndRecompile {
                    it.copy(visualStylePresetId = action.presetId, isRePolishMode = false)
                }
            }
            is GeminiBridgeUiAction.CustomStyleChanged -> {
                updateAndRecompile {
                    it.copy(customStyleText = action.value, isRePolishMode = false)
                }
            }
            is GeminiBridgeUiAction.LanguageSelected -> {
                updateAndRecompile { it.copy(language = action.option, isRePolishMode = false) }
            }
            is GeminiBridgeUiAction.KeepVisualPromptsEnglishChanged -> {
                updateAndRecompile {
                    it.copy(keepVisualPromptsEnglish = action.enabled, isRePolishMode = false)
                }
            }
            is GeminiBridgeUiAction.TargetAiSelected -> {
                updateAndRecompile { it.copy(targetAi = action.option, isRePolishMode = false) }
                recomputeRecommendationsNow()
            }
            is GeminiBridgeUiAction.OutputFormatSelected -> {
                updateAndRecompile { it.copy(outputFormat = action.format, isRePolishMode = false) }
            }
            is GeminiBridgeUiAction.CompiledPromptEdited -> {
                _uiState.update { it.copy(compiledPrompt = action.value) }
            }
            GeminiBridgeUiAction.ResetCompiledPrompt -> {
                updateAndRecompile { it.copy(isRePolishMode = false, rePolishProjectTitle = null) }
            }
            is GeminiBridgeUiAction.ImportJsonChanged -> {
                _uiState.update { it.copy(importJsonText = action.value, importError = null) }
            }
            is GeminiBridgeUiAction.ClipboardChecked -> {
                val detected = action.clipboardText?.takeIf {
                    StoryboardJsonImporter.looksLikeStoryboardJson(it)
                }
                _uiState.update { it.copy(detectedClipboardJson = detected) }
            }
            GeminiBridgeUiAction.PasteDetectedJson -> {
                val detected = _uiState.value.detectedClipboardJson ?: return
                _uiState.update {
                    it.copy(
                        importJsonText = detected,
                        importError = null,
                    )
                }
            }
            is GeminiBridgeUiAction.PasteManualClipboard -> {
                val clip = action.clipboardText.orEmpty()
                if (clip.isBlank()) {
                    viewModelScope.launch {
                        _uiEvents.emit(GeminiBridgeUiEvent.ShowMessage("Clipboard is empty"))
                    }
                } else {
                    _uiState.update {
                        it.copy(
                            importJsonText = clip,
                            importError = null,
                        )
                    }
                }
            }
            GeminiBridgeUiAction.ParseAndSaveJson -> parseAndSaveJson()
        }
    }

    private fun updateAndRecompile(transform: (GeminiBridgeUiState) -> GeminiBridgeUiState) {
        _uiState.update { current ->
            val next = transform(current)
            next.copy(
                compiledPrompt = PromptDirectorEngine.buildGeminiBridgePrompt(
                    params = next.toDirectorParams(),
                    format = next.outputFormat,
                ),
            )
        }
    }

    private fun scheduleTopicRecommendation(topic: String) {
        topicDebounceJob?.cancel()
        topicDebounceJob = viewModelScope.launch {
            delay(350L)
            applyRecommendations(topic)
        }
    }

    private fun recomputeRecommendationsNow() {
        topicDebounceJob?.cancel()
        applyRecommendations(_uiState.value.topic)
    }

    private fun applyRecommendations(topic: String) {
        _uiState.update { current ->
            val rec = PromptStyleRegistry.computeRecommendations(
                topic = topic,
                targetAi = current.targetAi,
            )
            val resolvedMode = if (!current.hasUserSelectedContentMode && rec.suggestedMode != null) {
                rec.suggestedMode
            } else {
                current.contentMode
            }
            val next = current.copy(
                recommendation = rec,
                contentMode = resolvedMode,
            )
            if (next.isRePolishMode) {
                next
            } else {
                next.copy(
                    compiledPrompt = PromptDirectorEngine.buildGeminiBridgePrompt(
                        params = next.toDirectorParams(),
                        format = next.outputFormat,
                    ),
                )
            }
        }
    }

    private fun parseAndSaveJson() {
        val state = _uiState.value
        if (state.isImporting) return

        val raw = state.importJsonText.trim()
        if (raw.isEmpty()) {
            _uiState.update { it.copy(importError = "Paste Gemini's JSON output first.") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isImporting = true, importError = null) }
            when (val result = StoryboardJsonImporter.parse(raw)) {
                is ImportParseResult.Success -> {
                    val savedProject = projectRepository.saveImportedProject(
                        promptPack = result.promptPack,
                        topic = state.topic.ifBlank { result.promptPack.projectTitle },
                        durationSeconds = state.duration.seconds,
                        aspectRatio = state.aspectRatio.value,
                        visualStyle = state.toDirectorParams().resolvedStyleLabel,
                        language = state.language.label,
                        modelUsed = "Gemini App",
                    )
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            importError = null,
                        )
                    }
                    _uiEvents.emit(GeminiBridgeUiEvent.NavigateToWorkspace(savedProject.id))
                }

                is ImportParseResult.Failure -> {
                    _uiState.update {
                        it.copy(
                            isImporting = false,
                            importError = result.errorMessage,
                        )
                    }
                }
            }
        }
    }
}
