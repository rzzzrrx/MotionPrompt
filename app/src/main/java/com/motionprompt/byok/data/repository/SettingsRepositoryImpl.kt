package com.motionprompt.byok.data.repository

import com.motionprompt.byok.data.local.settings.SecureSettingsDataStore
import com.motionprompt.byok.data.remote.GeminiApiClient
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UserApiSettings
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class SettingsRepositoryImpl @Inject constructor(
    private val secureSettingsDataStore: SecureSettingsDataStore,
    private val geminiApiClient: GeminiApiClient,
) : SettingsRepository {

    override fun observeSettings(): Flow<UserApiSettings> =
        secureSettingsDataStore.observeSettings()

    override suspend fun getApiKey(): String? =
        secureSettingsDataStore.getApiKey()

    override suspend fun getSelectedModel(): GeminiModel =
        secureSettingsDataStore.getSelectedModel()

    override suspend fun saveApiKey(rawKey: String) {
        secureSettingsDataStore.saveApiKey(rawKey)
    }

    override suspend fun clearApiKey() {
        secureSettingsDataStore.clearApiKey()
    }

    override suspend fun selectModel(model: GeminiModel) {
        secureSettingsDataStore.selectModel(model)
    }

    override suspend fun testApiKey(
        candidateKey: String,
        model: GeminiModel,
    ): Result<String> {
        val trimmed = candidateKey.trim()
        if (trimmed.isEmpty()) {
            return Result.failure(DomainError.MissingApiKey)
        }
        return runCatching {
            geminiApiClient.testApiKey(trimmed, model)
        }
    }
}
