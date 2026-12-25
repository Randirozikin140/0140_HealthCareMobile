package com.example.healthcaremobile.data

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

@Serializable
data class Session(val accessToken: String, val refreshToken: String, val user: UserDto)

// Sesi disimpan terenkripsi (AES-GCM). Kunci berada di Android Keystore dan tidak dapat diekspor.
// Token tidak pernah ditulis dalam bentuk teks biasa ke SharedPreferences.
class SessionStore(context: Context) {
    private val prefs = context.getSharedPreferences("hcm_session", Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }
    private val _session = MutableStateFlow(load())

    val session: StateFlow<Session?> = _session.asStateFlow()
    val accessToken: String? get() = _session.value?.accessToken
    val refreshToken: String? get() = _session.value?.refreshToken

    @Synchronized
    fun save(session: Session) {
        prefs.edit().putString(KEY_SESSION, encrypt(json.encodeToString(Session.serializer(), session))).apply()
        _session.value = session
    }

    @Synchronized
    fun updateTokens(accessToken: String, refreshToken: String) {
        val current = _session.value ?: return
        save(current.copy(accessToken = accessToken, refreshToken = refreshToken))
    }

    @Synchronized
    fun clear() {
        prefs.edit().remove(KEY_SESSION).apply()
        _session.value = null
    }

    private fun load(): Session? {
        val encoded = prefs.getString(KEY_SESSION, null) ?: return null
        return try {
            json.decodeFromString(Session.serializer(), decrypt(encoded))
        } catch (e: Exception) {
            // Data rusak atau kunci hilang: hapus dan minta login ulang.
            prefs.edit().remove(KEY_SESSION).apply()
            null
        }
    }

    private fun secretKey(): SecretKey {
        val keyStore = KeyStore.getInstance("AndroidKeyStore").apply { load(null) }
        (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)?.let { return it }
        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(
            KeyGenParameterSpec.Builder(KEY_ALIAS, KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build(),
        )
        return generator.generateKey()
    }

    private fun encrypt(plain: String): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, secretKey())
        val bytes = cipher.iv + cipher.doFinal(plain.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    private fun decrypt(encoded: String): String {
        val raw = Base64.decode(encoded, Base64.NO_WRAP)
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, secretKey(), GCMParameterSpec(128, raw.copyOfRange(0, 12)))
        return String(cipher.doFinal(raw, 12, raw.size - 12), Charsets.UTF_8)
    }

    private companion object {
        const val KEY_SESSION = "session_enc"
        const val KEY_ALIAS = "hcm_session_key"
    }
}
