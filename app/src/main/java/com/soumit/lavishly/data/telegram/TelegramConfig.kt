package com.soumit.lavishly.data.telegram

import android.content.Context
import com.soumit.lavishly.BuildConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class TelegramCredentials(
    val apiId: Int,
    val apiHash: String,
    val isBakedIn: Boolean
)

class TelegramConfig(context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _credentials = MutableStateFlow(loadCredentials())
    val credentials: StateFlow<TelegramCredentials?> = _credentials.asStateFlow()

    val hasCredentials: Boolean
        get() = _credentials.value != null

    fun currentCredentials(): TelegramCredentials? = _credentials.value

    fun saveRuntimeCredentials(apiId: Int, apiHash: String) {
        val cleanHash = apiHash.trim()
        require(apiId > 0) { "API ID must be a positive number." }
        require(cleanHash.length >= 16) { "API Hash looks too short." }
        prefs.edit()
            .putInt(KEY_API_ID, apiId)
            .putString(KEY_API_HASH, cleanHash)
            .apply()
        _credentials.value = loadCredentials()
    }

    fun clearRuntimeCredentials() {
        prefs.edit()
            .remove(KEY_API_ID)
            .remove(KEY_API_HASH)
            .apply()
        _credentials.value = loadCredentials()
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
        val savedHash = prefs.getString(KEY_API_HASH, "")?.trim().orEmpty()
        if (savedId > 0 && savedHash.isNotEmpty()) {
            return TelegramCredentials(
                apiId = savedId,
                apiHash = savedHash,
                isBakedIn = false
            )
        }

        return null
    }

    private companion object {
        const val PREFS_NAME = "lavishly_tg_config"
        const val KEY_API_ID = "telegram_api_id"
        const val KEY_API_HASH = "telegram_api_hash"
    }
}
