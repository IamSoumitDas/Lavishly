package com.soumit.lavishly.data.settings

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

enum class ThemeMode(val label: String) {
    SYSTEM("System"),
    LIGHT("Light"),
    DARK("Dark")
}

enum class LastSeenVisibility(val label: String) {
    EVERYBODY("Everybody"),
    MY_CONTACTS("My Contacts"),
    NOBODY("Nobody")
}

data class UserProfile(
    val displayName: String = "Soumit",
    val username: String = "soumit_dev",
    val phoneNumber: String = "+1 202 555 0143",
    val bio: String = "Building Lavishly with Jetpack Compose & Material You.",
    val avatarColorHex: Long = 0xFF006494L
) {
    val initials: String
        get() = displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "S" }
}

data class AppearancePreferences(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = true,
    val messageFontSizeSp: Int = 16,
    val bubbleCornerRadiusDp: Int = 22
)

data class NotificationPreferences(
    val privateChats: Boolean = true,
    val groupChats: Boolean = true,
    val channels: Boolean = false,
    val inAppSounds: Boolean = true,
    val vibrate: Boolean = true,
    val messagePreview: Boolean = true
)

data class ActiveSession(
    val id: String,
    val deviceName: String,
    val platform: String,
    val location: String,
    val lastActive: String,
    val isCurrent: Boolean = false
)

data class PrivacyPreferences(
    val twoFactorEnabled: Boolean = true,
    val passcodeLockEnabled: Boolean = false,
    val passcodePin: String = "1234",
    val biometricUnlockEnabled: Boolean = true,
    val lastSeenVisibility: LastSeenVisibility = LastSeenVisibility.MY_CONTACTS,
    val activeSessions: List<ActiveSession> = listOf(
        ActiveSession(
            id = "sess_android",
            deviceName = "Pixel 9 Pro (Lavishly)",
            platform = "Android 16 • Lavishly 1.0",
            location = "Bengaluru, India",
            lastActive = "online",
            isCurrent = true
        ),
        ActiveSession(
            id = "sess_mac",
            deviceName = "MacBook Pro 16",
            platform = "Telegram macOS 11.2",
            location = "Bengaluru, India",
            lastActive = "2 hours ago"
        ),
        ActiveSession(
            id = "sess_web",
            deviceName = "Chrome Linux",
            platform = "Telegram WebK",
            location = "Mumbai, India",
            lastActive = "Yesterday"
        )
    )
)

data class StoragePreferences(
    val photosCacheMb: Int = 148,
    val videosCacheMb: Int = 312,
    val voiceCacheMb: Int = 46,
    val documentsCacheMb: Int = 84,
    val autoDownloadMobile: Boolean = false,
    val autoDownloadWifi: Boolean = true,
    val autoDownloadRoaming: Boolean = false
) {
    val totalCacheMb: Int
        get() = photosCacheMb + videosCacheMb + voiceCacheMb + documentsCacheMb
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

    fun syncFromAuth(displayName: String, phoneNumber: String, avatarColorHex: Long)
    fun updateProfile(displayName: String, username: String, bio: String, avatarColorHex: Long)
    fun updateThemeMode(mode: ThemeMode)
    fun updateDynamicColor(enabled: Boolean)
    fun updateMessageFontSize(sizeSp: Int)
    fun updateBubbleCornerRadius(radiusDp: Int)
    fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences)
    fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences)
    fun terminateSession(sessionId: String)
    fun terminateAllOtherSessions()
    fun updateStorage(transform: (StoragePreferences) -> StoragePreferences)
    fun clearCache()
}

class SimulatedSettingsRepository : SettingsRepository {
    private val _settings = MutableStateFlow(AppSettingsState())
    override val settings: StateFlow<AppSettingsState> = _settings.asStateFlow()

    override fun syncFromAuth(displayName: String, phoneNumber: String, avatarColorHex: Long) {
        _settings.update { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = displayName,
                    phoneNumber = phoneNumber,
                    avatarColorHex = avatarColorHex
                )
            )
        }
    }

    override fun updateProfile(
        displayName: String,
        username: String,
        bio: String,
        avatarColorHex: Long
    ) {
        _settings.update { state ->
            state.copy(
                profile = state.profile.copy(
                    displayName = displayName.trim().ifEmpty { state.profile.displayName },
                    username = username.trim().removePrefix("@").ifEmpty { state.profile.username },
                    bio = bio.trim(),
                    avatarColorHex = avatarColorHex
                )
            )
        }
    }

    override fun updateThemeMode(mode: ThemeMode) {
        _settings.update { it.copy(appearance = it.appearance.copy(themeMode = mode)) }
    }

    override fun updateDynamicColor(enabled: Boolean) {
        _settings.update { it.copy(appearance = it.appearance.copy(dynamicColor = enabled)) }
    }

    override fun updateMessageFontSize(sizeSp: Int) {
        _settings.update {
            it.copy(appearance = it.appearance.copy(messageFontSizeSp = sizeSp.coerceIn(13, 22)))
        }
    }

    override fun updateBubbleCornerRadius(radiusDp: Int) {
        _settings.update {
            it.copy(appearance = it.appearance.copy(bubbleCornerRadiusDp = radiusDp.coerceIn(10, 26)))
        }
    }

    override fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences) {
        _settings.update { it.copy(notifications = transform(it.notifications)) }
    }

    override fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences) {
        _settings.update { it.copy(privacy = transform(it.privacy)) }
    }

    override fun terminateSession(sessionId: String) {
        _settings.update { state ->
            state.copy(
                privacy = state.privacy.copy(
                    activeSessions = state.privacy.activeSessions.filterNot {
                        it.id == sessionId && !it.isCurrent
                    }
                )
            )
        }
    }

    override fun terminateAllOtherSessions() {
        _settings.update { state ->
            state.copy(
                privacy = state.privacy.copy(
                    activeSessions = state.privacy.activeSessions.filter { it.isCurrent }
                )
            )
        }
    }

    override fun updateStorage(transform: (StoragePreferences) -> StoragePreferences) {
        _settings.update { it.copy(storage = transform(it.storage)) }
    }

    override fun clearCache() {
        _settings.update { state ->
            state.copy(
                storage = state.storage.copy(
                    photosCacheMb = 0,
                    videosCacheMb = 0,
                    voiceCacheMb = 0,
                    documentsCacheMb = 0
                )
            )
        }
    }
}
