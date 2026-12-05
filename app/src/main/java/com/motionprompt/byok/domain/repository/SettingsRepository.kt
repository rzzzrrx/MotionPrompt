package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import kotlinx.coroutines.flow.Flow

data class UserApiSettings(
    val hasApiKey: Boolean,
    val maskedKeyPreview: String,
    val selectedModel: GeminiModel,
    val thinkingDepth: ThinkingDepth = ThinkingDepth.DEFAULT,
    val freeTierOnly: Boolean = true,
)

interface SettingsRepository {
    fun observeSettings(): Flow<UserApiSettings>
    suspend fun getApiKey(): String?
    suspend fun getSelectedModel(): GeminiModel
    suspend fun getThinkingDepth(): ThinkingDepth
    suspend fun saveApiKey(rawKey: String)
    suspend fun clearApiKey()
    suspend fun selectModel(model: GeminiModel)
    suspend fun selectThinkingDepth(depth: ThinkingDepth)
    suspend fun setFreeTierOnly(enabled: Boolean)
    suspend fun testApiKey(candidateKey: String): Result<String>
}
