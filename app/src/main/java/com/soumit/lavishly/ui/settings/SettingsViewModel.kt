package com.soumit.lavishly.ui.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.LastSeenVisibility
import com.soumit.lavishly.data.settings.SettingsRepository
import com.soumit.lavishly.data.settings.SimulatedSettingsRepository
import com.soumit.lavishly.data.settings.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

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
    private val repository: SettingsRepository = SimulatedSettingsRepository()
) : ViewModel() {

    private val activeSheetFlow = MutableStateFlow<SettingsSheetType?>(null)
    private val isAppLockedFlow = MutableStateFlow(false)
    private val isSettingUpPasscodeFlow = MutableStateFlow(false)
    private val snackbarFlow = MutableStateFlow<String?>(null)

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
        initialValue = SettingsUiState()
    )

    fun syncFromAuth(displayName: String, phoneNumber: String, avatarColorHex: Long) {
        repository.syncFromAuth(displayName, phoneNumber, avatarColorHex)
    }

    fun openSheet(sheet: SettingsSheetType) {
        activeSheetFlow.value = sheet
    }

    fun dismissSheet() {
        activeSheetFlow.value = null
    }

    fun saveProfile(displayName: String, username: String, bio: String, avatarColorHex: Long) {
        repository.updateProfile(displayName, username, bio, avatarColorHex)
        activeSheetFlow.value = null
        snackbarFlow.value = "Profile updated"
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

    fun setTwoFactorEnabled(enabled: Boolean) {
        repository.updatePrivacy { it.copy(twoFactorEnabled = enabled) }
    }

    fun setPasscodeLockEnabled(enabled: Boolean) {
        if (enabled) {
            activeSheetFlow.value = null
            isSettingUpPasscodeFlow.value = true
        } else {
            repository.updatePrivacy { it.copy(passcodeLockEnabled = false) }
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
        repository.updatePrivacy {
            it.copy(
                passcodeLockEnabled = true,
                passcodePin = pin
            )
        }
        isSettingUpPasscodeFlow.value = false
        snackbarFlow.value = "Passcode Lock enabled"
    }

    fun lockAppNow() {
        activeSheetFlow.value = null
        if (uiState.value.settings.privacy.passcodeLockEnabled) {
            isAppLockedFlow.value = true
        }
    }

    fun unlockApp() {
        isAppLockedFlow.value = false
    }

    fun setBiometricUnlockEnabled(enabled: Boolean) {
        repository.updatePrivacy { it.copy(biometricUnlockEnabled = enabled) }
    }

    fun setLastSeenVisibility(visibility: LastSeenVisibility) {
        repository.updatePrivacy { it.copy(lastSeenVisibility = visibility) }
    }

    fun terminateSession(sessionId: String) {
        repository.terminateSession(sessionId)
        snackbarFlow.value = "Session terminated"
    }

    fun terminateAllOtherSessions() {
        repository.terminateAllOtherSessions()
        snackbarFlow.value = "All other sessions signed out"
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
        snackbarFlow.value = "Cache cleared (0 MB used)"
    }

    fun clearSnackbar() {
        snackbarFlow.value = null
    }
}
