package com.soumit.lavishly.data.telegram

import android.content.Context
import androidx.core.content.edit
import com.soumit.lavishly.BuildConfig
import com.soumit.lavishly.data.security.DeviceCrypto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

data class TelegramCredentials(
    val apiId: Int,
    val apiHash: String,
    val isBakedIn: Boolean
)

class TelegramConfig(context: Context) {
    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _credentials = MutableStateFlow(loadCredentials())
    val credentials: StateFlow<TelegramCredentials?> = _credentials.asStateFlow()

    val hasCredentials: Boolean
        get() = _credentials.value != null

    fun currentCredentials(): TelegramCredentials? = _credentials.value

    fun saveRuntimeCredentials(apiId: Int, apiHash: String) {
        val cleanHash = apiHash.trim()
        require(apiId > 0) { "API ID must be a positive number." }
        require(cleanHash.length >= 16) { "API Hash looks too short." }
        val encryptedHash = DeviceCrypto.encrypt(cleanHash)
        prefs.edit {
            putInt(KEY_API_ID, apiId)
            putString(KEY_API_HASH_ENC, encryptedHash)
            remove(KEY_API_HASH_LEGACY)
        }
        _credentials.value = loadCredentials()
    }

    fun clearRuntimeCredentials() {
        prefs.edit {
            remove(KEY_API_ID)
            remove(KEY_API_HASH_ENC)
            remove(KEY_API_HASH_LEGACY)
        }
        _credentials.value = loadCredentials()
    }

    /**
     * Generates and persists a Keystore-encrypted 32-byte key for new TDLib databases.
     * If an existing unencrypted tdlib_db already exists without a stored key, keeps
     * ByteArray(0) to preserve existing logged-in sessions without DB corruption.
     */
    fun getOrCreateTdlibDatabaseKey(): ByteArray {
        val storedEncrypted = prefs.getString(KEY_TDLIB_DB_KEY_ENC, null)
        if (!storedEncrypted.isNullOrBlank()) {
            val decoded = DeviceCrypto.decrypt(storedEncrypted)?.let(DeviceCrypto::decodeBase64)
            if (decoded != null && decoded.isNotEmpty()) {
                return decoded
            }
        }

        val dbDir = File(appContext.filesDir, "tdlib_db")
        val hasExistingUnencryptedDb = dbDir.exists() && (dbDir.listFiles()?.isNotEmpty() == true)
        if (hasExistingUnencryptedDb && !prefs.getBoolean(KEY_TDLIB_DB_KEY_INITIALIZED, false)) {
            return ByteArray(0)
        }

        val rawKeyBase64 = DeviceCrypto.generateRandomBytesBase64(32)
        val encryptedKey = DeviceCrypto.encrypt(rawKeyBase64)
        prefs.edit {
            putString(KEY_TDLIB_DB_KEY_ENC, encryptedKey)
            putBoolean(KEY_TDLIB_DB_KEY_INITIALIZED, true)
        }
        return DeviceCrypto.decodeBase64(rawKeyBase64) ?: ByteArray(0)
    }

    private fun loadCredentials(): TelegramCredentials? {
        val buildApiId = BuildConfig.TELEGRAM_API_ID
        val buildApiHash = BuildConfig.TELEGRAM_API_HASH.trim()
        if (buildApiId > 0 && buildApiHash.isNotEmpty()) {
            return TelegramCredentials(
                apiId = buildApiId,
                apiHash = buildApiHash,
                isBakedIn = true
            )
        }

        val savedId = prefs.getInt(KEY_API_ID, 0)
        val encryptedHash = prefs.getString(KEY_API_HASH_ENC, null)
        if (savedId > 0 && !encryptedHash.isNullOrBlank()) {
            val decrypted = DeviceCrypto.decrypt(encryptedHash)?.trim().orEmpty()
            if (decrypted.isNotEmpty()) {
                return TelegramCredentials(
                    apiId = savedId,
                    apiHash = decrypted,
                    isBakedIn = false
                )
            }
        }

        // Migrate any legacy plaintext api_hash into encrypted storage
        val legacyHash = prefs.getString(KEY_API_HASH_LEGACY, "")?.trim().orEmpty()
        if (savedId > 0 && legacyHash.isNotEmpty()) {
            prefs.edit {
                putString(KEY_API_HASH_ENC, DeviceCrypto.encrypt(legacyHash))
                remove(KEY_API_HASH_LEGACY)
            }
            return TelegramCredentials(
                apiId = savedId,
                apiHash = legacyHash,
                isBakedIn = false
            )
        }

        return null
    }

    private companion object {
        const val PREFS_NAME = "lavishly_tg_config"
        const val KEY_API_ID = "telegram_api_id"
        const val KEY_API_HASH_LEGACY = "telegram_api_hash"
        const val KEY_API_HASH_ENC = "telegram_api_hash_enc"
        const val KEY_TDLIB_DB_KEY_ENC = "tdlib_db_key_enc"
        const val KEY_TDLIB_DB_KEY_INITIALIZED = "tdlib_db_key_initialized"
    }
}
