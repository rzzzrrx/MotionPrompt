package com.motionprompt.byok.domain.repository

import com.motionprompt.byok.domain.model.GeminiModel
import kotlinx.coroutines.flow.Flow

data class UserApiSettings(
    val hasApiKey: Boolean,
    val maskedKeyPreview: String,
    val selectedModel: GeminiModel,
)

interface SettingsRepository {
    fun observeSettings(): Flow<UserApiSettings>
    suspend fun getApiKey(): String?
    suspend fun getSelectedModel(): GeminiModel
    suspend fun saveApiKey(rawKey: String)
    suspend fun clearApiKey()
    suspend fun selectModel(model: GeminiModel)
    suspend fun testApiKey(
        candidateKey: String,
        model: GeminiModel = GeminiModel.REFINEMENT,
    ): Result<String>
}
