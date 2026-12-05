package com.motionprompt.byok.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.presentation.common.toBannerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private data class SettingsDraftState(
    val keyInput: String = "",
    val isKeyVisible: Boolean = false,
    val testStatus: KeyTestStatus = KeyTestStatus.Idle,
)

@HiltViewModel
class ApiKeySettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
) : ViewModel() {

    private val draftState = MutableStateFlow(SettingsDraftState())

    val uiState: StateFlow<ApiKeySettingsUiState> = combine(
        settingsRepository.observeSettings(),
        draftState,
    ) { saved, draft ->
        ApiKeySettingsUiState(
            hasApiKey = saved.hasApiKey,
            maskedKeyPreview = saved.maskedKeyPreview,
            selectedModel = saved.selectedModel,
            thinkingDepth = saved.thinkingDepth,
            freeTierOnly = saved.freeTierOnly,
            keyInput = draft.keyInput,
            isKeyVisible = draft.isKeyVisible,
            testStatus = draft.testStatus,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ApiKeySettingsUiState(),
    )

    fun onAction(action: ApiKeySettingsUiAction) {
        when (action) {
            is ApiKeySettingsUiAction.KeyInputChanged -> {
                draftState.update {
                    it.copy(
                        keyInput = sanitizeApiKey(action.value),
                        testStatus = KeyTestStatus.Idle,
                    )
                }
            }
            ApiKeySettingsUiAction.ToggleKeyVisibility -> {
                draftState.update { it.copy(isKeyVisible = !it.isKeyVisible) }
            }
            ApiKeySettingsUiAction.SaveKey -> saveKey()
            ApiKeySettingsUiAction.TestKey -> testKey()
            ApiKeySettingsUiAction.ClearKey -> clearKey()
            is ApiKeySettingsUiAction.SelectModel -> selectModel(action.model)
            is ApiKeySettingsUiAction.SelectThinkingDepth -> selectThinkingDepth(action.depth)
            is ApiKeySettingsUiAction.SetFreeTierOnly -> setFreeTierOnly(action.enabled)
            ApiKeySettingsUiAction.ResetTransientStatus -> {
                draftState.update { it.copy(testStatus = KeyTestStatus.Idle, isKeyVisible = false) }
            }
        }
    }

    private fun saveKey() {
        val cleanKey = sanitizeApiKey(draftState.value.keyInput)
        if (cleanKey.isEmpty()) {
            draftState.update {
                it.copy(testStatus = KeyTestStatus.Error("Paste your Gemini API key before saving."))
            }
            return
        }
        viewModelScope.launch {
            settingsRepository.saveApiKey(cleanKey)
            draftState.update {
                it.copy(
                    keyInput = "",
                    isKeyVisible = false,
                    testStatus = KeyTestStatus.Success("API key encrypted and saved on-device."),
                )
            }
        }
    }

    private fun testKey() {
        viewModelScope.launch {
            val typedKey = sanitizeApiKey(draftState.value.keyInput)
            val candidateKey = typedKey.ifEmpty {
                sanitizeApiKey(settingsRepository.getApiKey().orEmpty())
            }
            if (candidateKey.isEmpty()) {
                draftState.update {
                    it.copy(testStatus = KeyTestStatus.Error(DomainError.MissingApiKey.message))
                }
                return@launch
            }

            draftState.update { it.copy(testStatus = KeyTestStatus.Testing) }
            val result = settingsRepository.testApiKey(candidateKey)
            result.fold(
                onSuccess = { message ->
                    if (typedKey.isNotEmpty()) {
                        settingsRepository.saveApiKey(typedKey)
                    }
                    val statusPrefix = if (typedKey.isNotEmpty()) {
                        "Key verified & saved"
                    } else {
                        "Key verified"
                    }
                    draftState.update {
                        it.copy(
                            keyInput = "",
                            isKeyVisible = false,
                            testStatus = KeyTestStatus.Success("$statusPrefix · $message"),
                        )
                    }
                },
                onFailure = { error ->
                    draftState.update {
                        val nextStatus = if (error is DomainError.RateLimited) {
                            KeyTestStatus.RateLimited(error.toBannerState())
                        } else {
                            KeyTestStatus.Error(
                                error.message ?: "Unable to verify this API key."
                            )
                        }
                        it.copy(testStatus = nextStatus)
                    }
                },
            )
        }
    }

    private fun sanitizeApiKey(raw: String): String =
        raw.filterNot { it.isWhitespace() }

    private fun clearKey() {
        viewModelScope.launch {
            settingsRepository.clearApiKey()
            draftState.update {
                SettingsDraftState(
                    testStatus = KeyTestStatus.Success("Stored API key cleared from device."),
                )
            }
        }
    }

    private fun selectModel(model: GeminiModel) {
        if (uiState.value.freeTierOnly && model.requiresPaidTier) {
            return
        }
        viewModelScope.launch {
            settingsRepository.selectModel(model)
            draftState.update { it.copy(testStatus = KeyTestStatus.Idle) }
        }
    }

    private fun selectThinkingDepth(depth: ThinkingDepth) {
        viewModelScope.launch {
            settingsRepository.selectThinkingDepth(depth)
        }
    }

    private fun setFreeTierOnly(enabled: Boolean) {
        viewModelScope.launch {
            settingsRepository.setFreeTierOnly(enabled)
        }
    }
}
