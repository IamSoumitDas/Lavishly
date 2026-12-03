package com.soumit.lavishly.ui.settings

import com.soumit.lavishly.data.security.DeviceCrypto
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.NotificationPreferences
import com.soumit.lavishly.data.settings.PrivacyPreferences
import com.soumit.lavishly.data.settings.SettingsRepository
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.settings.ThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class SettingsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun passcodeSetupVerifyAndBackgroundLock_workAsExpected() = runTest {
        val repo = FakeSettingsRepository()
        val vm = SettingsViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        vm.setPasscodeLockEnabled(true)
        assertTrue(vm.uiState.value.isSettingUpPasscode)

        vm.completePasscodeSetup("2580")
        assertFalse(vm.uiState.value.isSettingUpPasscode)
        assertTrue(vm.uiState.value.settings.privacy.passcodeLockEnabled)
        assertTrue(vm.verifyPasscode("2580"))
        assertFalse(vm.verifyPasscode("0000"))

        vm.suppressNextBackgroundLock()
        vm.lockOnBackground()
        assertFalse(vm.uiState.value.isAppLocked)

        vm.lockOnBackground()
        assertTrue(vm.uiState.value.isAppLocked)

        vm.unlockApp()
        assertFalse(vm.uiState.value.isAppLocked)

        vm.setPasscodeLockEnabled(false)
        assertFalse(vm.uiState.value.settings.privacy.passcodeLockEnabled)
        assertFalse(vm.verifyPasscode("2580"))

        collectJob.cancel()
    }

    @Test
    fun saveProfile_updatesLocalAndSyncsToServer() = runTest {
        val repo = FakeSettingsRepository()
        var syncedTriple: Triple<String, String, String>? = null
        val vm = SettingsViewModel(repo) { name, user, bio ->
            syncedTriple = Triple(name, user, bio)
            Result.success(Unit)
        }
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        vm.saveProfile("Soumit Das", "soumit", "Building Lavishly", 0xFF006494L)
        assertEquals("Soumit Das", vm.uiState.value.settings.profile.displayName)
        assertEquals("soumit", vm.uiState.value.settings.profile.username)
        assertEquals(Triple("Soumit Das", "soumit", "Building Lavishly"), syncedTriple)
        assertEquals("Profile updated", vm.uiState.value.snackbarMessage)

        collectJob.cancel()
    }

    private class FakeSettingsRepository : SettingsRepository {
        private val _settings = MutableStateFlow(AppSettingsState())
        override val settings: StateFlow<AppSettingsState> = _settings

        private var hash = ""
        private var salt = ""

        override fun syncFromAuth(
            displayName: String,
            phoneNumber: String,
            avatarColorHex: Long,
            username: String,
            bio: String
        ) {
            _settings.update {
                it.copy(
                    profile = it.profile.copy(
                        displayName = displayName,
                        phoneNumber = phoneNumber,
                        avatarColorHex = avatarColorHex,
                        username = username,
                        bio = bio
                    )
                )
            }
        }

        override fun updateProfile(displayName: String, username: String, bio: String, avatarColorHex: Long) {
            _settings.update {
                it.copy(
                    profile = it.profile.copy(
                        displayName = displayName,
                        username = username,
                        bio = bio,
                        avatarColorHex = avatarColorHex
                    )
                )
            }
        }

        override fun updateThemeMode(mode: ThemeMode) {}
        override fun updateDynamicColor(enabled: Boolean) {}
        override fun updateMessageFontSize(sizeSp: Int) {}
        override fun updateBubbleCornerRadius(radiusDp: Int) {}
        override fun updateNotifications(transform: (NotificationPreferences) -> NotificationPreferences) {}
        override fun updatePrivacy(transform: (PrivacyPreferences) -> PrivacyPreferences) {
            _settings.update { it.copy(privacy = transform(it.privacy)) }
        }

        override fun setPasscodePin(pin: String) {
            val hashed = DeviceCrypto.hashPin(pin)
            hash = hashed.hashBase64
            salt = hashed.saltBase64
            _settings.update {
                it.copy(privacy = it.privacy.copy(passcodeLockEnabled = true, hasPasscodeSet = true))
            }
        }

        override fun clearPasscodePin() {
            hash = ""
            salt = ""
            _settings.update {
                it.copy(privacy = it.privacy.copy(passcodeLockEnabled = false, hasPasscodeSet = false))
            }
        }

        override fun verifyPasscode(pin: String): Boolean = DeviceCrypto.verifyPin(pin, hash, salt)
        override fun updateStorage(transform: (StoragePreferences) -> StoragePreferences) {}
        override fun refreshStorageUsage() {}
        override fun clearCache() {}
    }
}
