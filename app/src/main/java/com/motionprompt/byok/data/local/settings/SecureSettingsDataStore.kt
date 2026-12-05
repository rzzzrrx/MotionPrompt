package com.motionprompt.byok.data.local.settings

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.doublePreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.motionprompt.byok.domain.model.GeminiModel
import com.motionprompt.byok.domain.model.ModelDailyQuotaCap
import com.motionprompt.byok.domain.model.ModelDailyQuotaSync
import com.motionprompt.byok.domain.model.ModelQuotaStoreState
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
        val freeTierOnly = prefs[KEY_FREE_TIER_ONLY] ?: true
        val storedModel = GeminiModel.fromApiId(prefs[KEY_SELECTED_MODEL])
        val effectiveModel = if (freeTierOnly && storedModel.requiresPaidTier) {
            GeminiModel.DEFAULT
        } else {
            storedModel
        }
        val thinkingDepth = ThinkingDepth.fromApiValue(prefs[KEY_THINKING_DEPTH])
        UserApiSettings(
            hasApiKey = decryptedKey != null,
            maskedKeyPreview = decryptedKey?.let(::maskKey).orEmpty(),
            selectedModel = effectiveModel,
            thinkingDepth = thinkingDepth,
            freeTierOnly = freeTierOnly,
        )
    }

    suspend fun getApiKey(): String? {
        val encrypted = dataStore.data.first()[KEY_ENCRYPTED_API_KEY] ?: return null
        return cipher.decrypt(encrypted)
            ?.filterNot { it.isWhitespace() }
            ?.takeIf { it.isNotEmpty() }
    }

    suspend fun getSelectedModel(): GeminiModel {
        val prefs = dataStore.data.first()
        val freeTierOnly = prefs[KEY_FREE_TIER_ONLY] ?: true
        val storedModel = GeminiModel.fromApiId(prefs[KEY_SELECTED_MODEL])
        return if (freeTierOnly && storedModel.requiresPaidTier) {
            GeminiModel.DEFAULT
        } else {
            storedModel
        }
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
            val freeTierOnly = prefs[KEY_FREE_TIER_ONLY] ?: true
            if (freeTierOnly && model.requiresPaidTier) {
                return@edit
            }
            prefs[KEY_SELECTED_MODEL] = model.apiId
        }
    }

    suspend fun selectThinkingDepth(depth: ThinkingDepth) {
        dataStore.edit { prefs ->
            prefs[KEY_THINKING_DEPTH] = depth.apiValue
        }
    }

    suspend fun setFreeTierOnly(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[KEY_FREE_TIER_ONLY] = enabled
            if (enabled) {
                val currentModel = GeminiModel.fromApiId(prefs[KEY_SELECTED_MODEL])
                if (currentModel.requiresPaidTier) {
                    prefs[KEY_SELECTED_MODEL] = GeminiModel.DEFAULT.apiId
                }
            }
        }
    }

    fun observeModelQuotaStore(): Flow<ModelQuotaStoreState> = dataStore.data.map { prefs ->
        val caps = buildMap {
            GeminiModel.entries.forEach { model ->
                val reqCap = prefs[quotaRequestCapKey(model.apiId)]
                    ?.takeIf { it > 0 }
                    ?: model.defaultDailyRequestCap
                val tokCap = prefs[quotaTokenCapKey(model.apiId)]
                    ?.takeIf { it > 0L }
                    ?: model.defaultDailyTokenCap
                put(
                    model.apiId,
                    ModelDailyQuotaCap(
                        modelId = model.apiId,
                        dailyRequestCap = reqCap,
                        dailyTokenCap = tokCap,
                    ),
                )
            }
        }
        val syncs = buildMap {
            GeminiModel.entries.forEach { model ->
                val syncDate = prefs[quotaSyncDateKey(model.apiId)]
                if (!syncDate.isNullOrBlank()) {
                    put(
                        model.apiId,
                        ModelDailyQuotaSync(
                            modelId = model.apiId,
                            pacificDate = syncDate,
                            requestOffset = prefs[quotaRequestOffsetKey(model.apiId)] ?: 0,
                            tokenOffset = prefs[quotaTokenOffsetKey(model.apiId)] ?: 0L,
                            isManuallySynced = prefs[quotaManualSyncedKey(model.apiId)] ?: false,
                            isExhaustedBy429 = prefs[quotaExhausted429Key(model.apiId)] ?: false,
                        ),
                    )
                }
            }
        }
        ModelQuotaStoreState(
            capsByModelId = caps,
            syncByModelId = syncs,
        )
    }

    suspend fun saveManualQuotaSync(
        modelId: String,
        pacificDate: String,
        requestsUsedToday: Int,
        dailyRequestCap: Int,
        tokensUsedToday: Long?,
        dailyTokenCap: Long?,
        localRequestsToday: Int,
        localTokensToday: Long,
    ) {
        dataStore.edit { prefs ->
            prefs[quotaRequestCapKey(modelId)] = dailyRequestCap.coerceAtLeast(1)
            if (dailyTokenCap != null && dailyTokenCap > 0L) {
                prefs[quotaTokenCapKey(modelId)] = dailyTokenCap
            }

            val isSamePacificDay = prefs[quotaSyncDateKey(modelId)] == pacificDate
            val requestOffset = requestsUsedToday.coerceAtLeast(0) - localRequestsToday.coerceAtLeast(0)
            val tokenOffset = when {
                tokensUsedToday != null -> tokensUsedToday.coerceAtLeast(0L) - localTokensToday.coerceAtLeast(0L)
                isSamePacificDay -> prefs[quotaTokenOffsetKey(modelId)] ?: 0L
                else -> 0L
            }

            prefs[quotaSyncDateKey(modelId)] = pacificDate
            prefs[quotaRequestOffsetKey(modelId)] = requestOffset
            prefs[quotaTokenOffsetKey(modelId)] = tokenOffset
            prefs[quotaManualSyncedKey(modelId)] = true
            prefs[quotaExhausted429Key(modelId)] = false
        }
    }

    suspend fun markModelExhaustedToday(
        modelId: String,
        pacificDate: String,
    ) {
        dataStore.edit { prefs ->
            if (prefs[quotaSyncDateKey(modelId)] != pacificDate) {
                prefs[quotaSyncDateKey(modelId)] = pacificDate
                prefs[quotaRequestOffsetKey(modelId)] = 0
                prefs[quotaTokenOffsetKey(modelId)] = 0L
                prefs[quotaManualSyncedKey(modelId)] = false
            }
            prefs[quotaExhausted429Key(modelId)] = true
        }
    }

    suspend fun clearDailyQuotaSyncStates() {
        dataStore.edit { prefs ->
            GeminiModel.entries.forEach { model ->
                prefs.remove(quotaSyncDateKey(model.apiId))
                prefs.remove(quotaRequestOffsetKey(model.apiId))
                prefs.remove(quotaTokenOffsetKey(model.apiId))
                prefs.remove(quotaManualSyncedKey(model.apiId))
                prefs.remove(quotaExhausted429Key(model.apiId))
            }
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
        val KEY_FREE_TIER_ONLY = booleanPreferencesKey("free_tier_only_mode")
        val KEY_DAILY_REQUEST_ALERT = intPreferencesKey("daily_request_alert_limit")
        val KEY_DAILY_SPEND_ALERT_USD = doublePreferencesKey("daily_spend_alert_usd")

        private val NON_ALNUM_REGEX = Regex("[^a-z0-9]+")

        private fun keyToken(modelId: String): String =
            modelId.lowercase().replace(NON_ALNUM_REGEX, "_").trim('_')

        fun quotaRequestCapKey(modelId: String): Preferences.Key<Int> =
            intPreferencesKey("quota_cap_req_${keyToken(modelId)}")

        fun quotaTokenCapKey(modelId: String): Preferences.Key<Long> =
            longPreferencesKey("quota_cap_tok_${keyToken(modelId)}")

        fun quotaSyncDateKey(modelId: String): Preferences.Key<String> =
            stringPreferencesKey("quota_sync_date_${keyToken(modelId)}")

        fun quotaRequestOffsetKey(modelId: String): Preferences.Key<Int> =
            intPreferencesKey("quota_sync_req_offset_${keyToken(modelId)}")

        fun quotaTokenOffsetKey(modelId: String): Preferences.Key<Long> =
            longPreferencesKey("quota_sync_tok_offset_${keyToken(modelId)}")

        fun quotaManualSyncedKey(modelId: String): Preferences.Key<Boolean> =
            booleanPreferencesKey("quota_sync_manual_${keyToken(modelId)}")

        fun quotaExhausted429Key(modelId: String): Preferences.Key<Boolean> =
            booleanPreferencesKey("quota_sync_429_${keyToken(modelId)}")
    }
}
