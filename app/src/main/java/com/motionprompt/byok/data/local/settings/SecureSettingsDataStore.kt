package com.motionprompt.byok.data.local.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.motionprompt.byok.domain.model.GeminiModel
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
        UserApiSettings(
            hasApiKey = decryptedKey != null,
            maskedKeyPreview = decryptedKey?.let(::maskKey).orEmpty(),
            selectedModel = model,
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

    private fun maskKey(key: String): String {
        if (key.length <= 8) return "••••••••"
        return "${key.take(4)}••••••${key.takeLast(4)}"
    }

    private companion object {
        val KEY_ENCRYPTED_API_KEY = stringPreferencesKey("encrypted_gemini_api_key")
        val KEY_SELECTED_MODEL = stringPreferencesKey("selected_gemini_model")
    }
}
