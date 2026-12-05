package com.motionprompt.byok.data.local.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ThinkingDepth
import com.motionprompt.byok.domain.model.UsageAlertConfig
import com.motionprompt.byok.domain.repository.UserApiSettings
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.secureSettingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "motionprompt_secure_settings",
)

class SecureSettingsDataStore(
    context: Context,
    private val cipher: TinkAeadCipher,
) {
    private val dataStore: DataStore<Preferences> = context.applicationContext.secureSettingsDataStore

    fun observeSettings(): Flow<UserApiSettings> = dataStore.data.map { prefs ->
        val encryptedKey = prefs[KEY_ENCRYPTED_API_KEY]
        val decryptedKey = encryptedKey
            ?.let { cipher.decrypt(it) }
            ?.filterNot { it.isWhitespace() }
            ?.takeIf { it.isNotEmpty() }
        val model = GeminiModel.fromApiId(prefs[KEY_SELECTED_MODEL])
        val thinkingDepth = ThinkingDepth.fromApiValue(prefs[KEY_THINKING_DEPTH])
        UserApiSettings(
            hasApiKey = decryptedKey != null,
            maskedKeyPreview = decryptedKey?.let(::maskKey).orEmpty(),
            selectedModel = model,
            thinkingDepth = thinkingDepth,
        )
    }

    suspend fun getApiKey(): String? {
        val encrypted = dataStore.data.first()[KEY_ENCRYPTED_API_KEY] ?: return null
        return cipher.decrypt(encrypted)
            ?.filterNot { it.isWhitespace() }
            ?.takeIf { it.isNotEmpty() }
    }

    suspend fun getSelectedModel(): GeminiModel {
        val modelId = dataStore.data.first()[KEY_SELECTED_MODEL]
        return GeminiModel.fromApiId(modelId)
    }

    suspend fun getThinkingDepth(): ThinkingDepth {
        val depthValue = dataStore.data.first()[KEY_THINKING_DEPTH]
        return ThinkingDepth.fromApiValue(depthValue)
    }

    suspend fun saveApiKey(rawKey: String) {
        val cleanKey = rawKey.filterNot { it.isWhitespace() }
        if (cleanKey.isEmpty()) {
            clearApiKey()
            return
        }
        val encrypted = cipher.encrypt(cleanKey)
        dataStore.edit { prefs ->
            prefs[KEY_ENCRYPTED_API_KEY] = encrypted
        }
    }

    suspend fun clearApiKey() {
        dataStore.edit { prefs ->
            prefs.remove(KEY_ENCRYPTED_API_KEY)
        }
    }

    suspend fun selectModel(model: GeminiModel) {
        dataStore.edit { prefs ->
            prefs[KEY_SELECTED_MODEL] = model.apiId
        }
    }

    suspend fun selectThinkingDepth(depth: ThinkingDepth) {
        dataStore.edit { prefs ->
            prefs[KEY_THINKING_DEPTH] = depth.apiValue
        }
    }

    fun observeUsageAlertConfig(): Flow<UsageAlertConfig> = dataStore.data.map { prefs ->
        UsageAlertConfig(
            maxDailyRequests = prefs[KEY_DAILY_REQUEST_ALERT]?.takeIf { it > 0 },
            maxDailySpendUsd = prefs[KEY_DAILY_SPEND_ALERT_USD]?.takeIf { it > 0.0 },
        )
    }

    suspend fun saveUsageAlertConfig(config: UsageAlertConfig) {
        dataStore.edit { prefs ->
            val maxRequests = config.maxDailyRequests?.takeIf { it > 0 }
            if (maxRequests != null) {
                prefs[KEY_DAILY_REQUEST_ALERT] = maxRequests
            } else {
                prefs.remove(KEY_DAILY_REQUEST_ALERT)
            }

            val maxSpend = config.maxDailySpendUsd?.takeIf { it > 0.0 }
            if (maxSpend != null) {
                prefs[KEY_DAILY_SPEND_ALERT_USD] = maxSpend
            } else {
                prefs.remove(KEY_DAILY_SPEND_ALERT_USD)
            }
        }
    }

    private fun maskKey(key: String): String {
        if (key.length <= 8) return "••••••••"
        return "${key.take(4)}••••••${key.takeLast(4)}"
    }

    private companion object {
        val KEY_ENCRYPTED_API_KEY = stringPreferencesKey("encrypted_gemini_api_key")
        val KEY_SELECTED_MODEL = stringPreferencesKey("selected_gemini_model")
        val KEY_THINKING_DEPTH = stringPreferencesKey("selected_thinking_depth")
        val KEY_DAILY_REQUEST_ALERT = intPreferencesKey("daily_request_alert_limit")
        val KEY_DAILY_SPEND_ALERT_USD = doublePreferencesKey("daily_spend_alert_usd")
    }
}
