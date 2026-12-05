package com.motionprompt.byok.data.repository

import com.motionprompt.byok.data.local.settings.SecureSettingsDataStore
import com.motionprompt.byok.data.remote.GeminiApiClient
import com.motionprompt.byok.domain.model.DomainError
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.domain.repository.SettingsRepository
import com.motionprompt.byok.domain.repository.UserApiSettings
import kotlinx.coroutines.CancellationException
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

    override suspend fun getThinkingDepth(): ThinkingDepth =
        secureSettingsDataStore.getThinkingDepth()

    override suspend fun saveApiKey(rawKey: String) {
        secureSettingsDataStore.saveApiKey(rawKey.filterNot { it.isWhitespace() })
    }

    override suspend fun clearApiKey() {
        secureSettingsDataStore.clearApiKey()
    }

    override suspend fun selectModel(model: GeminiModel) {
        secureSettingsDataStore.selectModel(model)
    }

    override suspend fun selectThinkingDepth(depth: ThinkingDepth) {
        secureSettingsDataStore.selectThinkingDepth(depth)
    }

    override suspend fun setFreeTierOnly(enabled: Boolean) {
        secureSettingsDataStore.setFreeTierOnly(enabled)
    }

    override suspend fun testApiKey(candidateKey: String): Result<String> {
        val cleanKey = candidateKey.filterNot { it.isWhitespace() }
        if (cleanKey.isEmpty()) {
            return Result.failure(DomainError.MissingApiKey)
        }
        return runCatching {
            geminiApiClient.testApiKey(cleanKey)
        }.onFailure { error ->
            if (error is CancellationException) throw error
        }
    }
}
