package com.soumit.lavishly.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.HapticIntensity
import com.soumit.lavishly.data.settings.SettingsRepository
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.WallpaperPattern
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class SettingsSheetType {
    EDIT_PROFILE,
    APPEARANCE,
    NOTIFICATIONS,
    PRIVACY,
    STORAGE
}

data class SettingsUiState(
    val settings: AppSettingsState = AppSettingsState(),
    val activeSheet: SettingsSheetType? = null,
    val isAppLocked: Boolean = false,
    val isSettingUpPasscode: Boolean = false,
    val snackbarMessage: String? = null
)

class SettingsViewModel(
    private val repository: SettingsRepository,
    private val syncProfile: suspend (String, String, String) -> Result<Unit> = { _, _, _ ->
        Result.success(Unit)
    }
) : ViewModel() {

    private val activeSheetFlow = MutableStateFlow<SettingsSheetType?>(null)
    private val isAppLockedFlow = MutableStateFlow(
        repository.settings.value.privacy.let {
            it.passcodeLockEnabled && it.hasPasscodeSet
        }
    )
    private val isSettingUpPasscodeFlow = MutableStateFlow(false)
    private val snackbarFlow = MutableStateFlow<String?>(null)

    @Volatile
    private var suppressNextBackgroundLock = false

    val uiState: StateFlow<SettingsUiState> = combine(
        repository.settings,
        activeSheetFlow,
        isAppLockedFlow,
        isSettingUpPasscodeFlow,
        snackbarFlow
    ) { settings, sheet, locked, settingUpPasscode, snackbar ->
        SettingsUiState(
            settings = settings,
            activeSheet = sheet,
            isAppLocked = locked,
            isSettingUpPasscode = settingUpPasscode,
            snackbarMessage = snackbar
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = SettingsUiState(
            settings = repository.settings.value,
            isAppLocked = isAppLockedFlow.value
        )
    )

    fun syncFromAuth(
        displayName: String,
        phoneNumber: String,
        avatarColorHex: Long,
        username: String = "",
        bio: String = "",
        avatarPath: String? = null
    ) {
        repository.syncFromAuth(displayName, phoneNumber, avatarColorHex, username, bio, avatarPath)
    }

    fun syncAvatarPath(avatarPath: String?) {
        repository.updateProfileAvatarPath(avatarPath)
    }

    fun openSheet(sheet: SettingsSheetType) {
        if (sheet == SettingsSheetType.STORAGE) {
            repository.refreshStorageUsage()
        }
        activeSheetFlow.value = sheet
    }

    fun dismissSheet() {
        activeSheetFlow.value = null
    }

    fun saveProfile(displayName: String, username: String, bio: String, avatarColorHex: Long) {
        repository.updateProfile(displayName, username, bio, avatarColorHex)
        activeSheetFlow.value = null
        viewModelScope.launch {
            val result = syncProfile(displayName, username, bio)
            snackbarFlow.value = result.fold(
                onSuccess = { "Profile updated" },
                onFailure = { err -> err.message ?: "Saved locally; server sync failed" }
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        repository.updateThemeMode(mode)
    }

    fun toggleDarkThemeQuick(isCurrentlyDark: Boolean) {
        val next = if (isCurrentlyDark) ThemeMode.LIGHT else ThemeMode.DARK
        repository.updateThemeMode(next)
    }

    fun setDynamicColor(enabled: Boolean) {
        repository.updateDynamicColor(enabled)
    }

    fun setMessageFontSize(sizeSp: Int) {
        repository.updateMessageFontSize(sizeSp)
    }

    fun setBubbleCornerRadius(radiusDp: Int) {
        repository.updateBubbleCornerRadius(radiusDp)
    }

    fun selectChatColorConcept(concept: ChatColorConcept, applyDefaultStyle: Boolean = true) {
        repository.selectChatColorConcept(concept, applyDefaultStyle)
    }

    fun setApplyThemeAppWide(enabled: Boolean) {
        repository.updateApplyThemeAppWide(enabled)
    }

    fun setBubbleStyle(style: BubbleStyle) {
        repository.updateBubbleStyle(style)
    }

    fun setBubbleFillMode(mode: BubbleFillMode) {
        repository.updateBubbleFillMode(mode)
    }

    fun setWallpaperPattern(pattern: WallpaperPattern) {
        repository.updateWallpaperPattern(pattern)
    }

    fun setChatDensity(density: ChatDensity) {
        repository.updateChatDensity(density)
    }

    fun setHairlineBorders(enabled: Boolean) {
        repository.updateHairlineBorders(enabled)
    }

    fun setUseTelegramWallpaper(enabled: Boolean) {
        repository.updateUseTelegramWallpaper(enabled)
    }

    fun selectTelegramBackground(backgroundId: Long?) {
        repository.selectTelegramBackground(backgroundId)
    }

    fun setAmoledBlackMode(enabled: Boolean) {
        repository.updateAmoledBlackMode(enabled)
    }

    fun setBlurEffectsEnabled(enabled: Boolean) {
        repository.updateBlurEffectsEnabled(enabled)
    }

    fun setNavBarBlurEnabled(enabled: Boolean) {
        repository.updateNavBarBlurEnabled(enabled)
    }

    fun setFloatingNavBarEnabled(enabled: Boolean) {
        repository.updateFloatingNavBarEnabled(enabled)
    }

    fun setHapticFeedbackEnabled(enabled: Boolean) {
        repository.updateHapticFeedbackEnabled(enabled)
    }

    fun setHapticIntensity(intensity: HapticIntensity) {
        repository.updateHapticIntensity(intensity)
    }

    fun resetAppearance() {
        repository.resetAppearanceToDefaults()
        snackbarFlow.value = "Appearance reset to defaults"
    }

    fun setPrivateNotifications(enabled: Boolean) {
        repository.updateNotifications { it.copy(privateChats = enabled) }
    }

    fun setGroupNotifications(enabled: Boolean) {
        repository.updateNotifications { it.copy(groupChats = enabled) }
    }

    fun setChannelNotifications(enabled: Boolean) {
        repository.updateNotifications { it.copy(channels = enabled) }
    }

    fun setInAppSounds(enabled: Boolean) {
        repository.updateNotifications { it.copy(inAppSounds = enabled) }
    }

    fun setVibrate(enabled: Boolean) {
        repository.updateNotifications { it.copy(vibrate = enabled) }
    }

    fun setMessagePreview(enabled: Boolean) {
        repository.updateNotifications { it.copy(messagePreview = enabled) }
    }

    fun setPasscodeLockEnabled(enabled: Boolean) {
        if (enabled) {
            activeSheetFlow.value = null
            isSettingUpPasscodeFlow.value = true
        } else {
            repository.clearPasscodePin()
            isAppLockedFlow.value = false
            snackbarFlow.value = "Passcode Lock disabled"
        }
    }

    fun startPasscodeSetup() {
        activeSheetFlow.value = null
        isSettingUpPasscodeFlow.value = true
    }

    fun cancelPasscodeSetup() {
        isSettingUpPasscodeFlow.value = false
    }

    fun completePasscodeSetup(pin: String) {
        repository.setPasscodePin(pin)
        isSettingUpPasscodeFlow.value = false
        snackbarFlow.value = "Passcode Lock enabled"
    }

    fun verifyPasscode(pin: String): Boolean = repository.verifyPasscode(pin)

    fun lockAppNow() {
        activeSheetFlow.value = null
        val privacy = repository.settings.value.privacy
        if (privacy.passcodeLockEnabled && privacy.hasPasscodeSet) {
            isAppLockedFlow.value = true
        }
    }

    fun suppressNextBackgroundLock() {
        suppressNextBackgroundLock = true
    }

    fun clearBackgroundLockSuppression() {
        suppressNextBackgroundLock = false
    }

    fun lockOnBackground() {
        if (suppressNextBackgroundLock) {
            suppressNextBackgroundLock = false
            return
        }
        val privacy = repository.settings.value.privacy
        if (privacy.passcodeLockEnabled && privacy.hasPasscodeSet && !isSettingUpPasscodeFlow.value) {
            activeSheetFlow.value = null
            isAppLockedFlow.value = true
        }
    }

    fun unlockApp() {
        isAppLockedFlow.value = false
    }

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        repository.updatePrivacy { it.copy(biometricUnlockEnabled = enabled) }
    }

    fun setAutoDownloadMobile(enabled: Boolean) {
        repository.updateStorage { it.copy(autoDownloadMobile = enabled) }
    }

    fun setAutoDownloadWifi(enabled: Boolean) {
        repository.updateStorage { it.copy(autoDownloadWifi = enabled) }
    }

    fun setAutoDownloadRoaming(enabled: Boolean) {
        repository.updateStorage { it.copy(autoDownloadRoaming = enabled) }
    }

    fun clearCache() {
        repository.clearCache()
        snackbarFlow.value = "Cache cleared"
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }
}
