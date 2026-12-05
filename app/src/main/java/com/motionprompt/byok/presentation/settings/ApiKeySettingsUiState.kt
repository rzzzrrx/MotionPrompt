package com.motionprompt.byok.presentation.settings

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.GeminiModel

@Immutable
sealed interface KeyTestStatus {
    data object Idle : KeyTestStatus
    data object Testing : KeyTestStatus
    data class Success(val message: String) : KeyTestStatus
    data class Error(val message: String) : KeyTestStatus
}

@Immutable
data class ApiKeySettingsUiState(
    val hasApiKey: Boolean = false,
    val maskedKeyPreview: String = "",
    val selectedModel: GeminiModel = GeminiModel.DEFAULT,
    val keyInput: String = "",
    val isKeyVisible: Boolean = false,
    val testStatus: KeyTestStatus = KeyTestStatus.Idle,
)

@Immutable
sealed interface ApiKeySettingsUiAction {
    data class KeyInputChanged(val value: String) : ApiKeySettingsUiAction
    data object ToggleKeyVisibility : ApiKeySettingsUiAction
    data object SaveKey : ApiKeySettingsUiAction
    data object TestKey : ApiKeySettingsUiAction
    data object ClearKey : ApiKeySettingsUiAction
    data class SelectModel(val model: GeminiModel) : ApiKeySettingsUiAction
    data object ResetTransientStatus : ApiKeySettingsUiAction
}
