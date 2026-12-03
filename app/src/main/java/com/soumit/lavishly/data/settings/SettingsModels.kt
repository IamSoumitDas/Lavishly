package com.soumit.lavishly.data.settings

import android.content.Context
import androidx.core.content.edit
import com.soumit.lavishly.data.security.DeviceCrypto
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ChatLayoutMode
import com.soumit.lavishly.ui.theme.WallpaperPattern
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.util.Locale

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

data class UserProfile(
    val displayName: String = "",
    val username: String = "",
    val phoneNumber: String = "",
    val bio: String = "",
    val avatarColorHex: Long = 0xFF006494L,
    val avatarPath: String? = null
) {
    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
}

data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val messageFontSizeSp: Int = 16,
    val bubbleCornerRadiusDp: Int = 22,
    val chatLayoutMode: ChatLayoutMode = ChatLayoutMode.TELEGRAM,
    val applyThemeAppWide: Boolean = true,
    val chatColorConcept: ChatColorConcept = ChatColorConcept.WHATSAPP_EMERALD,
    val bubbleStyle: BubbleStyle = chatColorConcept.defaultConfig.bubbleStyle,
    val bubbleFillMode: BubbleFillMode = chatColorConcept.defaultConfig.bubbleFill,
    val wallpaperPattern: WallpaperPattern = chatColorConcept.defaultConfig.wallpaper,
    val chatDensity: ChatDensity = chatColorConcept.defaultConfig.density,
    val hairlineBorders: Boolean = chatColorConcept.defaultConfig.hairlineBorders,
    val useTelegramWallpaper: Boolean = true,
    val selectedTelegramBackgroundId: Long? = null
)

data class NotificationPreferences(
    val privateChats: Boolean = true,
    val groupChats: Boolean = true,
    val channels: Boolean = false,
    val inAppSounds: Boolean = true,
    val vibrate: Boolean = true,
    val messagePreview: Boolean = true
)

data class PrivacyPreferences(
    val passcodeLockEnabled: Boolean = false,
    val passcodePin: String = "",
    val biometricUnlockEnabled: Boolean = true,
    val hasPasscodeSet: Boolean = passcodePin.length == 4
)

data class StoragePreferences(
    val appCacheBytes: Long = 0L,
    val tdlibMediaBytes: Long = 0L,
    val autoDownloadMobile: Boolean = false,
    val autoDownloadWifi: Boolean = true,
    val autoDownloadRoaming: Boolean = false
) {
    val totalCacheBytes: Long
        get() = appCacheBytes + tdlibMediaBytes

    fun formattedTotalSize(): String = formatBytes(totalCacheBytes)
    fun formattedAppCacheSize(): String = formatBytes(appCacheBytes)
    fun formattedTdlibMediaSize(): String = formatBytes(tdlibMediaBytes)

    companion object {
        fun formatBytes(bytes: Long): String {
            if (bytes <= 0L) return "0 MB"
            val kb = bytes / 1024.0
            val mb = kb / 1024.0
            return when {
                mb >= 1.0 -> String.format(Locale.US, "%.1f MB", mb)
                kb >= 1.0 -> String.format(Locale.US, "%.0f KB", kb)
                else -> "$bytes B"
            }
        }
    }
}

data class AppSettingsState(
    val profile: UserProfile = UserProfile(),
    val appearance: AppearancePreferences = AppearancePreferences(),
    val notifications: NotificationPreferences = NotificationPreferences(),
    val privacy: PrivacyPreferences = PrivacyPreferences(),
    val storage: StoragePreferences = StoragePreferences()
)

interface SettingsRepository {
    val settings: StateFlow<AppSettingsState>

    fun syncFromAuth(
        displayName: String,
        phoneNumber: String,
        avatarColorHex: Long,
        username: String = "",
        bio: String = "",
        avatarPath: String? = null
    )
    fun updateProfileAvatarPath(avatarPath: String?) {}
    fun updateProfile(displayName: String, username: String, bio: String, avatarColorHex: Long)
    fun updateThemeMode(mode: ThemeMode)
    fun updateDynamicColor(enabled: Boolean)
    fun updateMessageFontSize(sizeSp: Int)
    fun updateBubbleCornerRadius(radiusDp: Int)
    fun selectChatColorConcept(concept: ChatColorConcept, applyDefaultStyle: Boolean = true)
    fun updateChatLayoutMode(mode: ChatLayoutMode)
    fun updateApplyThemeAppWide(enabled: Boolean)
    fun updateBubbleStyle(style: BubbleStyle)
    fun updateBubbleFillMode(mode: BubbleFillMode)
    fun updateWallpaperPattern(pattern: WallpaperPattern)
    fun updateChatDensity(density: ChatDensity)
    fun updateHairlineBorders(enabled: Boolean)
    fun updateUseTelegramWallpaper(enabled: Boolean) {}
    fun selectTelegramBackground(backgroundId: Long?) {}
    fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences)
    fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences)
    fun setPasscodePin(pin: String)
    fun clearPasscodePin()
    fun verifyPasscode(pin: String): Boolean
    fun updateStorage(transform: (StoragePreferences) -> StoragePreferences)
    fun refreshStorageUsage()
    fun clearCache()
}

class LocalSettingsRepository(context: Context) : SettingsRepository {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val ioScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    private val _settings = MutableStateFlow(loadInitialState())
    override val settings: StateFlow<AppSettingsState> = _settings.asStateFlow()

    init {
        refreshStorageUsage()
    }

    override fun syncFromAuth(
        displayName: String,
        phoneNumber: String,
        avatarColorHex: Long,
        username: String,
        bio: String,
        avatarPath: String?
    ) {
        _settings.update { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = displayName,
                    phoneNumber = phoneNumber,
                    avatarColorHex = avatarColorHex,
                    username = username.ifBlank { state.profile.username },
                    bio = bio.ifBlank { state.profile.bio },
                    avatarPath = avatarPath ?: state.profile.avatarPath
                )
            )
        }
    }

    override fun updateProfileAvatarPath(avatarPath: String?) {
        if (avatarPath == _settings.value.profile.avatarPath) return
        _settings.update { state ->
            state.copy(profile = state.profile.copy(avatarPath = avatarPath))
        }
    }

    override fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarColorHex: Long
    ) {
        val nextName = displayName.trim().ifEmpty { _settings.value.profile.displayName }
        val nextUsername = username.trim().removePrefix("@")
        val nextBio = bio.trim()
        prefs.edit {
            putString(KEY_USERNAME, nextUsername)
            putString(KEY_BIO, nextBio)
            putLong(KEY_AVATAR_COLOR, avatarColorHex)
        }
        _settings.update { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = nextName,
                    username = nextUsername,
                    bio = nextBio,
                    avatarColorHex = avatarColorHex
                )
            )
        }
    }

    override fun updateThemeMode(mode: ThemeMode) {
        prefs.edit { putString(KEY_THEME_MODE, mode.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(themeMode = mode)) }
    }

    override fun updateDynamicColor(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_DYNAMIC_COLOR, enabled) }
        _settings.update { it.copy(appearance = it.appearance.copy(dynamicColor = enabled)) }
    }

    override fun updateMessageFontSize(sizeSp: Int) {
        val clamped = sizeSp.coerceIn(13, 22)
        prefs.edit { putInt(KEY_FONT_SIZE, clamped) }
        _settings.update { it.copy(appearance = it.appearance.copy(messageFontSizeSp = clamped)) }
    }

    override fun updateBubbleCornerRadius(radiusDp: Int) {
        val clamped = radiusDp.coerceIn(10, 26)
        prefs.edit { putInt(KEY_CORNER_RADIUS, clamped) }
        _settings.update { it.copy(appearance = it.appearance.copy(bubbleCornerRadiusDp = clamped)) }
    }

    override fun selectChatColorConcept(concept: ChatColorConcept, applyDefaultStyle: Boolean) {
        val defaults = concept.defaultConfig
        prefs.edit {
            putString(KEY_CHAT_COLOR_CONCEPT, concept.name)
            if (applyDefaultStyle) {
                putString(KEY_BUBBLE_STYLE, defaults.bubbleStyle.name)
                putString(KEY_BUBBLE_FILL_MODE, defaults.bubbleFill.name)
                putString(KEY_WALLPAPER_PATTERN, defaults.wallpaper.name)
                putString(KEY_CHAT_DENSITY, defaults.density.name)
                putBoolean(KEY_HAIRLINE_BORDERS, defaults.hairlineBorders)
            }
        }
        _settings.update { state ->
            val current = state.appearance
            val next = if (applyDefaultStyle) {
                current.copy(
                    chatColorConcept = concept,
                    bubbleStyle = defaults.bubbleStyle,
                    bubbleFillMode = defaults.bubbleFill,
                    wallpaperPattern = defaults.wallpaper,
                    chatDensity = defaults.density,
                    hairlineBorders = defaults.hairlineBorders
                )
            } else {
                current.copy(chatColorConcept = concept)
            }
            state.copy(appearance = next)
        }
    }

    override fun updateChatLayoutMode(mode: ChatLayoutMode) {
        prefs.edit { putString(KEY_CHAT_LAYOUT_MODE, mode.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(chatLayoutMode = mode)) }
    }

    override fun updateApplyThemeAppWide(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_APPLY_THEME_APP_WIDE, enabled) }
        _settings.update { it.copy(appearance = it.appearance.copy(applyThemeAppWide = enabled)) }
    }

    override fun updateBubbleStyle(style: BubbleStyle) {
        prefs.edit { putString(KEY_BUBBLE_STYLE, style.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(bubbleStyle = style)) }
    }

    override fun updateBubbleFillMode(mode: BubbleFillMode) {
        prefs.edit { putString(KEY_BUBBLE_FILL_MODE, mode.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(bubbleFillMode = mode)) }
    }

    override fun updateWallpaperPattern(pattern: WallpaperPattern) {
        prefs.edit { putString(KEY_WALLPAPER_PATTERN, pattern.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(wallpaperPattern = pattern)) }
    }

    override fun updateChatDensity(density: ChatDensity) {
        prefs.edit { putString(KEY_CHAT_DENSITY, density.name) }
        _settings.update { it.copy(appearance = it.appearance.copy(chatDensity = density)) }
    }

    override fun updateHairlineBorders(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_HAIRLINE_BORDERS, enabled) }
        _settings.update { it.copy(appearance = it.appearance.copy(hairlineBorders = enabled)) }
    }

    override fun updateUseTelegramWallpaper(enabled: Boolean) {
        prefs.edit { putBoolean(KEY_USE_TELEGRAM_WALLPAPER, enabled) }
        _settings.update { it.copy(appearance = it.appearance.copy(useTelegramWallpaper = enabled)) }
    }

    override fun selectTelegramBackground(backgroundId: Long?) {
        prefs.edit {
            if (backgroundId == null) remove(KEY_SELECTED_TELEGRAM_BG_ID)
            else putLong(KEY_SELECTED_TELEGRAM_BG_ID, backgroundId)
        }
        _settings.update {
            it.copy(
                appearance = it.appearance.copy(
                    selectedTelegramBackgroundId = backgroundId,
                    useTelegramWallpaper = true
                )
            )
        }
    }

    override fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences) {
        _settings.update { state ->
            val next = transform(state.notifications)
            prefs.edit {
                putBoolean(KEY_NOTIF_PRIVATE, next.privateChats)
                putBoolean(KEY_NOTIF_GROUPS, next.groupChats)
                putBoolean(KEY_NOTIF_CHANNELS, next.channels)
                putBoolean(KEY_NOTIF_SOUNDS, next.inAppSounds)
                putBoolean(KEY_NOTIF_VIBRATE, next.vibrate)
                putBoolean(KEY_NOTIF_PREVIEW, next.messagePreview)
            }
            state.copy(notifications = next)
        }
    }

    override fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences) {
        _settings.update { state ->
            val next = transform(state.privacy)
            prefs.edit {
                putBoolean(KEY_PASSCODE_ENABLED, next.passcodeLockEnabled)
                putBoolean(KEY_BIOMETRIC_ENABLED, next.biometricUnlockEnabled)
            }
            state.copy(privacy = next)
        }
    }

    override fun setPasscodePin(pin: String) {
        val hashed = DeviceCrypto.hashPin(pin)
        prefs.edit {
            putBoolean(KEY_PASSCODE_ENABLED, true)
            putString(KEY_PASSCODE_HASH, hashed.hashBase64)
            putString(KEY_PASSCODE_SALT, hashed.saltBase64)
            remove(KEY_PASSCODE_PIN_LEGACY)
        }
        _settings.update { state ->
            state.copy(
                privacy = state.privacy.copy(
                    passcodeLockEnabled = true,
                    passcodePin = "",
                    hasPasscodeSet = true
                )
            )
        }
    }

    override fun clearPasscodePin() {
        prefs.edit {
            putBoolean(KEY_PASSCODE_ENABLED, false)
            remove(KEY_PASSCODE_HASH)
            remove(KEY_PASSCODE_SALT)
            remove(KEY_PASSCODE_PIN_LEGACY)
        }
        _settings.update { state ->
            state.copy(
                privacy = state.privacy.copy(
                    passcodeLockEnabled = false,
                    passcodePin = "",
                    hasPasscodeSet = false
                )
            )
        }
    }

    override fun verifyPasscode(pin: String): Boolean {
        val hash = prefs.getString(KEY_PASSCODE_HASH, null).orEmpty()
        val salt = prefs.getString(KEY_PASSCODE_SALT, null).orEmpty()
        return DeviceCrypto.verifyPin(pin, hash, salt)
    }

    override fun updateStorage(transform: (StoragePreferences) -> StoragePreferences) {
        _settings.update { state ->
            val next = transform(state.storage)
            prefs.edit {
                putBoolean(KEY_AUTO_MOBILE, next.autoDownloadMobile)
                putBoolean(KEY_AUTO_WIFI, next.autoDownloadWifi)
                putBoolean(KEY_AUTO_ROAMING, next.autoDownloadRoaming)
            }
            state.copy(storage = next)
        }
    }

    override fun refreshStorageUsage() {
        ioScope.launch {
            val cacheBytes = directorySize(appContext.cacheDir)
            val tdlibBytes = directorySize(File(appContext.filesDir, "tdlib_files"))
            _settings.update { state ->
                state.copy(
                    storage = state.storage.copy(
                        appCacheBytes = cacheBytes,
                        tdlibMediaBytes = tdlibBytes
                    )
                )
            }
        }
    }

    override fun clearCache() {
        ioScope.launch {
            deleteChildren(appContext.cacheDir)
            deleteChildren(File(appContext.filesDir, "tdlib_files"))
            val cacheBytes = directorySize(appContext.cacheDir)
            val tdlibBytes = directorySize(File(appContext.filesDir, "tdlib_files"))
            _settings.update { state ->
                state.copy(
                    storage = state.storage.copy(
                        appCacheBytes = cacheBytes,
                        tdlibMediaBytes = tdlibBytes
                    )
                )
            }
        }
    }

    private fun loadInitialState(): AppSettingsState {
        val themeName = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.name)
        val themeMode = ThemeMode.entries.firstOrNull { it.name == themeName } ?: ThemeMode.SYSTEM

        // Migrate any legacy plaintext PIN into salted PBKDF2 hash
        val legacyPin = prefs.getString(KEY_PASSCODE_PIN_LEGACY, null).orEmpty()
        if (legacyPin.length == 4) {
            val hashed = DeviceCrypto.hashPin(legacyPin)
            prefs.edit {
                putString(KEY_PASSCODE_HASH, hashed.hashBase64)
                putString(KEY_PASSCODE_SALT, hashed.saltBase64)
                remove(KEY_PASSCODE_PIN_LEGACY)
            }
        }

        val hasPasscodeHash = !prefs.getString(KEY_PASSCODE_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PASSCODE_SALT, null).isNullOrBlank()
        val passcodeEnabled = prefs.getBoolean(KEY_PASSCODE_ENABLED, false) && hasPasscodeHash

        val chatColorConceptName = prefs.getString(KEY_CHAT_COLOR_CONCEPT, ChatColorConcept.WHATSAPP_EMERALD.name)
        val chatColorConcept = ChatColorConcept.entries.firstOrNull { it.name == chatColorConceptName }
            ?: ChatColorConcept.WHATSAPP_EMERALD
        val themeDefaults = chatColorConcept.defaultConfig

        val chatLayoutMode = prefs.getString(KEY_CHAT_LAYOUT_MODE, null)
            ?.let { name -> ChatLayoutMode.entries.firstOrNull { it.name == name } }
            ?: ChatLayoutMode.TELEGRAM
        val applyThemeAppWide = prefs.getBoolean(KEY_APPLY_THEME_APP_WIDE, true)

        val bubbleStyle = prefs.getString(KEY_BUBBLE_STYLE, null)
            ?.let { name -> BubbleStyle.entries.firstOrNull { it.name == name } }
            ?: themeDefaults.bubbleStyle
        val bubbleFillMode = prefs.getString(KEY_BUBBLE_FILL_MODE, null)
            ?.let { name -> BubbleFillMode.entries.firstOrNull { it.name == name } }
            ?: themeDefaults.bubbleFill
        val wallpaperPattern = prefs.getString(KEY_WALLPAPER_PATTERN, null)
            ?.let { name -> WallpaperPattern.entries.firstOrNull { it.name == name } }
            ?: themeDefaults.wallpaper
        val chatDensity = prefs.getString(KEY_CHAT_DENSITY, null)
            ?.let { name -> ChatDensity.entries.firstOrNull { it.name == name } }
            ?: themeDefaults.density
        val hairlineBorders = if (prefs.contains(KEY_HAIRLINE_BORDERS)) {
            prefs.getBoolean(KEY_HAIRLINE_BORDERS, themeDefaults.hairlineBorders)
        } else {
            themeDefaults.hairlineBorders
        }
        val useTelegramWallpaper = prefs.getBoolean(KEY_USE_TELEGRAM_WALLPAPER, true)
        val selectedTelegramBackgroundId = if (prefs.contains(KEY_SELECTED_TELEGRAM_BG_ID)) {
            prefs.getLong(KEY_SELECTED_TELEGRAM_BG_ID, 0L).takeIf { it != 0L }
        } else {
            null
        }

        return AppSettingsState(
            profile = UserProfile(
                username = prefs.getString(KEY_USERNAME, "").orEmpty(),
                bio = prefs.getString(KEY_BIO, "").orEmpty(),
                avatarColorHex = prefs.getLong(KEY_AVATAR_COLOR, 0xFF006494L)
            ),
            appearance = AppearancePreferences(
                themeMode = themeMode,
                dynamicColor = prefs.getBoolean(KEY_DYNAMIC_COLOR, true),
                messageFontSizeSp = prefs.getInt(KEY_FONT_SIZE, 16).coerceIn(13, 22),
                bubbleCornerRadiusDp = prefs.getInt(KEY_CORNER_RADIUS, 22).coerceIn(10, 26),
                chatLayoutMode = chatLayoutMode,
                applyThemeAppWide = applyThemeAppWide,
                chatColorConcept = chatColorConcept,
                bubbleStyle = bubbleStyle,
                bubbleFillMode = bubbleFillMode,
                wallpaperPattern = wallpaperPattern,
                chatDensity = chatDensity,
                hairlineBorders = hairlineBorders,
                useTelegramWallpaper = useTelegramWallpaper,
                selectedTelegramBackgroundId = selectedTelegramBackgroundId
            ),
            notifications = NotificationPreferences(
                privateChats = prefs.getBoolean(KEY_NOTIF_PRIVATE, true),
                groupChats = prefs.getBoolean(KEY_NOTIF_GROUPS, true),
                channels = prefs.getBoolean(KEY_NOTIF_CHANNELS, false),
                inAppSounds = prefs.getBoolean(KEY_NOTIF_SOUNDS, true),
                vibrate = prefs.getBoolean(KEY_NOTIF_VIBRATE, true),
                messagePreview = prefs.getBoolean(KEY_NOTIF_PREVIEW, true)
            ),
            privacy = PrivacyPreferences(
                passcodeLockEnabled = passcodeEnabled,
                passcodePin = "",
                biometricUnlockEnabled = prefs.getBoolean(KEY_BIOMETRIC_ENABLED, true),
                hasPasscodeSet = hasPasscodeHash
            ),
            storage = StoragePreferences(
                autoDownloadMobile = prefs.getBoolean(KEY_AUTO_MOBILE, false),
                autoDownloadWifi = prefs.getBoolean(KEY_AUTO_WIFI, true),
                autoDownloadRoaming = prefs.getBoolean(KEY_AUTO_ROAMING, false)
            )
        )
    }

    private fun directorySize(dir: File): Long {
        if (!dir.exists()) return 0L
        if (dir.isFile) return dir.length()
        val children = dir.listFiles() ?: return 0L
        var total = 0L
        for (child in children) {
            total += directorySize(child)
        }
        return total
    }

    private fun deleteChildren(dir: File) {
        if (!dir.exists() || !dir.isDirectory) return
        val children = dir.listFiles() ?: return
        for (child in children) {
            child.deleteRecursively()
        }
    }

    private companion object {
        const val PREFS_NAME = "lavishly_settings"
        const val KEY_USERNAME = "profile_username"
        const val KEY_BIO = "profile_bio"
        const val KEY_AVATAR_COLOR = "profile_avatar_color"
        const val KEY_THEME_MODE = "appearance_theme_mode"
        const val KEY_DYNAMIC_COLOR = "appearance_dynamic_color"
        const val KEY_FONT_SIZE = "appearance_font_size"
        const val KEY_CORNER_RADIUS = "appearance_corner_radius"
        const val KEY_CHAT_COLOR_CONCEPT = "appearance_chat_color_concept"
        const val KEY_CHAT_LAYOUT_MODE = "appearance_chat_layout_mode"
        const val KEY_APPLY_THEME_APP_WIDE = "appearance_apply_theme_app_wide"
        const val KEY_BUBBLE_STYLE = "appearance_bubble_style"
        const val KEY_BUBBLE_FILL_MODE = "appearance_bubble_fill_mode"
        const val KEY_WALLPAPER_PATTERN = "appearance_wallpaper_pattern"
        const val KEY_CHAT_DENSITY = "appearance_chat_density"
        const val KEY_HAIRLINE_BORDERS = "appearance_hairline_borders"
        const val KEY_USE_TELEGRAM_WALLPAPER = "appearance_use_telegram_wallpaper"
        const val KEY_SELECTED_TELEGRAM_BG_ID = "appearance_selected_telegram_bg_id"
        const val KEY_NOTIF_PRIVATE = "notif_private"
        const val KEY_NOTIF_GROUPS = "notif_groups"
        const val KEY_NOTIF_CHANNELS = "notif_channels"
        const val KEY_NOTIF_SOUNDS = "notif_sounds"
        const val KEY_NOTIF_VIBRATE = "notif_vibrate"
        const val KEY_NOTIF_PREVIEW = "notif_preview"
        const val KEY_PASSCODE_ENABLED = "privacy_passcode_enabled"
        const val KEY_PASSCODE_PIN_LEGACY = "privacy_passcode_pin"
        const val KEY_PASSCODE_HASH = "privacy_passcode_hash"
        const val KEY_PASSCODE_SALT = "privacy_passcode_salt"
        const val KEY_BIOMETRIC_ENABLED = "privacy_biometric_enabled"
        const val KEY_AUTO_MOBILE = "storage_auto_mobile"
        const val KEY_AUTO_WIFI = "storage_auto_wifi"
        const val KEY_AUTO_ROAMING = "storage_auto_roaming"
    }
}
