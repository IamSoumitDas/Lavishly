package com.soumit.lavishly.ui.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.LocalSettingsRepository
import com.soumit.lavishly.data.settings.SettingsRepository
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
    application: Application
) : AndroidViewModel(application) {

    private val repository: SettingsRepository = LocalSettingsRepository(application)

    private val activeSheetFlow = MutableStateFlow<SettingsSheetType?>(null)
    private val isAppLockedFlow = MutableStateFlow(
        repository.settings.value.privacy.let {
            it.passcodeLockEnabled && it.passcodePin.length == 4
        }
    )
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
        initialValue = SettingsUiState(
            settings = repository.settings.value,
            isAppLocked = isAppLockedFlow.value
        )
    )

    fun syncFromAuth(displayName: String, phoneNumber: String, avatarColorHex: Long) {
        repository.syncFromAuth(displayName, phoneNumber, avatarColorHex)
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

    fun setPasscodeLockEnabled(enabled: Boolean) {
        if (enabled) {
            activeSheetFlow.value = null
            isSettingUpPasscodeFlow.value = true
        } else {
            repository.updatePrivacy { it.copy(passcodeLockEnabled = false, passcodePin = "") }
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
