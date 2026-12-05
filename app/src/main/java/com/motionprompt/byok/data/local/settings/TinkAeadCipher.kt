package com.motionprompt.byok.data.local.settings

import android.content.Context
import android.util.Base64
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.security.GeneralSecurityException

class TinkAeadCipher(context: Context) {

    private val aead: Aead

    init {
        AeadConfig.register()
        val keysetHandle = AndroidKeysetManager.Builder()
            .withSharedPref(
                context.applicationContext,
                KEYSET_NAME,
                KEYSET_PREF_FILE,
            )
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
        aead = keysetHandle.getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    fun encrypt(plaintext: String): String {
        val ciphertext = aead.encrypt(
            plaintext.toByteArray(Charsets.UTF_8),
            ASSOCIATED_DATA,
        )
        return Base64.encodeToString(ciphertext, Base64.NO_WRAP)
    }

    fun decrypt(encodedCiphertext: String): String? {
        return try {
            val bytes = Base64.decode(encodedCiphertext, Base64.NO_WRAP)
            val plaintext = aead.decrypt(bytes, ASSOCIATED_DATA)
            String(plaintext, Charsets.UTF_8)
        } catch (_: GeneralSecurityException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    private companion object {
        const val KEYSET_NAME = "motionprompt_api_keyset"
        const val KEYSET_PREF_FILE = "motionprompt_tink_keyset_prefs"
        const val MASTER_KEY_URI = "android-keystore://motionprompt_byok_master_key"
        val ASSOCIATED_DATA = "motionprompt_byok_gemini_key_v1".toByteArray(Charsets.UTF_8)
    }
}
