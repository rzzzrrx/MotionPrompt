package com.motionprompt.byok.presentation.settings

import androidx.compose.runtime.Immutable
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.presentation.common.RateLimitBannerState

@Immutable
sealed interface KeyTestStatus {
    data object Idle : KeyTestStatus
    data object Testing : KeyTestStatus
    data class Success(val message: String) : KeyTestStatus
    data class Error(val message: String) : KeyTestStatus
    data class RateLimited(val banner: RateLimitBannerState) : KeyTestStatus
}

@Immutable
data class ApiKeySettingsUiState(
    val hasApiKey: Boolean = false,
    val maskedKeyPreview: String = "",
    val selectedModel: GeminiModel = GeminiModel.DEFAULT,
    val thinkingDepth: ThinkingDepth = ThinkingDepth.DEFAULT,
    val freeTierOnly: Boolean = true,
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
    data class SelectThinkingDepth(val depth: ThinkingDepth) : ApiKeySettingsUiAction
    data class SetFreeTierOnly(val enabled: Boolean) : ApiKeySettingsUiAction
    data object ResetTransientStatus : ApiKeySettingsUiAction
}
