package com.soumit.lavishly.ui.settings

import com.soumit.lavishly.data.security.DeviceCrypto
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.HapticIntensity
import com.soumit.lavishly.data.settings.NotificationPreferences
import com.soumit.lavishly.data.settings.PrivacyPreferences
import com.soumit.lavishly.data.settings.SettingsRepository
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.WallpaperPattern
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

    @Test
    fun chatThemeSelection_andCustomizations_updateAppearanceState() = runTest {
        val repo = FakeSettingsRepository()
        val vm = SettingsViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        vm.selectChatColorConcept(ChatColorConcept.BABY_SKY, applyDefaultStyle = true)
        var appearance = vm.uiState.value.settings.appearance
        assertEquals(ChatColorConcept.BABY_SKY, appearance.chatColorConcept)
        assertEquals(BubbleStyle.FLUFFY_CLOUD, appearance.bubbleStyle)
        assertEquals(WallpaperPattern.CLOUDS, appearance.wallpaperPattern)

        // Switching color while keeping current style preserves custom bubble/wallpaper
        vm.setBubbleStyle(BubbleStyle.THOUGHT_CLOUD)
        vm.setWallpaperPattern(WallpaperPattern.HEARTS)
        vm.selectChatColorConcept(ChatColorConcept.BABY_BLUSH, applyDefaultStyle = false)
        appearance = vm.uiState.value.settings.appearance
        assertEquals(ChatColorConcept.BABY_BLUSH, appearance.chatColorConcept)
        assertEquals(BubbleStyle.THOUGHT_CLOUD, appearance.bubbleStyle)
        assertEquals(WallpaperPattern.HEARTS, appearance.wallpaperPattern)

        // Changing color concept never changes app-wide flag
        vm.setApplyThemeAppWide(false)
        vm.selectChatColorConcept(ChatColorConcept.LULLABY_NIGHTLIGHT, applyDefaultStyle = true)
        appearance = vm.uiState.value.settings.appearance
        assertFalse(appearance.applyThemeAppWide)

        // Individual customization setters
        vm.setBubbleFillMode(BubbleFillMode.BOLD_ACCENT)
        vm.setChatDensity(ChatDensity.COMPACT)
        vm.setHairlineBorders(false)
        appearance = vm.uiState.value.settings.appearance
        assertEquals(BubbleFillMode.BOLD_ACCENT, appearance.bubbleFillMode)
        assertEquals(ChatDensity.COMPACT, appearance.chatDensity)
        assertFalse(appearance.hairlineBorders)

        // Telegram wallpaper selection & avatar path sync
        vm.syncAvatarPath("/tmp/my_avatar.jpg")
        assertEquals("/tmp/my_avatar.jpg", vm.uiState.value.settings.profile.avatarPath)

        vm.selectTelegramBackground(42L)
        assertTrue(vm.uiState.value.settings.appearance.useTelegramWallpaper)
        assertEquals(42L, vm.uiState.value.settings.appearance.selectedTelegramBackgroundId)

        vm.setUseTelegramWallpaper(false)
        assertFalse(vm.uiState.value.settings.appearance.useTelegramWallpaper)

        // RvSystem-Monitor Expressive UI, Glass & Haptics preferences
        vm.setAmoledBlackMode(true)
        vm.setBlurEffectsEnabled(false)
        vm.setNavBarBlurEnabled(false)
        vm.setFloatingNavBarEnabled(false)
        vm.setHapticFeedbackEnabled(false)
        vm.setHapticIntensity(HapticIntensity.STRONG)
        appearance = vm.uiState.value.settings.appearance
        assertTrue(appearance.amoledBlackMode)
        assertFalse(appearance.blurEffectsEnabled)
        assertFalse(appearance.navBarBlurEnabled)
        assertFalse(appearance.floatingNavBarEnabled)
        assertFalse(appearance.hapticFeedbackEnabled)
        assertEquals(HapticIntensity.STRONG, appearance.hapticIntensity)

        // Reset restores all appearance settings to defaults and emits confirmation snackbar
        vm.setMessageFontSize(20)
        vm.setBubbleCornerRadius(14)
        vm.setThemeMode(ThemeMode.DARK)
        vm.resetAppearance()
        assertEquals(AppearancePreferences(), vm.uiState.value.settings.appearance)
        assertEquals("Appearance reset to defaults", vm.uiState.value.snackbarMessage)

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
            bio: String,
            avatarPath: String?
        ) {
            _settings.update {
                it.copy(
                    profile = it.profile.copy(
                        displayName = displayName,
                        phoneNumber = phoneNumber,
                        avatarColorHex = avatarColorHex,
                        username = username,
                        bio = bio,
                        avatarPath = avatarPath ?: it.profile.avatarPath
                    )
                )
            }
        }

        override fun updateProfileAvatarPath(avatarPath: String?) {
            _settings.update {
                it.copy(profile = it.profile.copy(avatarPath = avatarPath))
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

        override fun updateThemeMode(mode: ThemeMode) {
            _settings.update { it.copy(appearance = it.appearance.copy(themeMode = mode)) }
        }
        override fun updateDynamicColor(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(dynamicColor = enabled)) }
        }
        override fun updateMessageFontSize(sizeSp: Int) {
            _settings.update { it.copy(appearance = it.appearance.copy(messageFontSizeSp = sizeSp)) }
        }
        override fun updateBubbleCornerRadius(radiusDp: Int) {
            _settings.update { it.copy(appearance = it.appearance.copy(bubbleCornerRadiusDp = radiusDp)) }
        }
        override fun selectChatColorConcept(concept: ChatColorConcept, applyDefaultStyle: Boolean) {
            _settings.update { state ->
                val updated = if (applyDefaultStyle) {
                    val cfg = concept.defaultConfig
                    state.appearance.copy(
                        chatColorConcept = concept,
                        bubbleStyle = cfg.bubbleStyle,
                        bubbleFillMode = cfg.bubbleFill,
                        wallpaperPattern = cfg.wallpaper,
                        chatDensity = cfg.density,
                        hairlineBorders = cfg.hairlineBorders
                    )
                } else {
                    state.appearance.copy(chatColorConcept = concept)
                }
                state.copy(appearance = updated)
            }
        }
        override fun updateApplyThemeAppWide(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(applyThemeAppWide = enabled)) }
        }
        override fun updateBubbleStyle(style: BubbleStyle) {
            _settings.update { it.copy(appearance = it.appearance.copy(bubbleStyle = style)) }
        }
        override fun updateBubbleFillMode(mode: BubbleFillMode) {
            _settings.update { it.copy(appearance = it.appearance.copy(bubbleFillMode = mode)) }
        }
        override fun updateWallpaperPattern(pattern: WallpaperPattern) {
            _settings.update { it.copy(appearance = it.appearance.copy(wallpaperPattern = pattern)) }
        }
        override fun updateChatDensity(density: ChatDensity) {
            _settings.update { it.copy(appearance = it.appearance.copy(chatDensity = density)) }
        }
        override fun updateHairlineBorders(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(hairlineBorders = enabled)) }
        }
        override fun updateUseTelegramWallpaper(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(useTelegramWallpaper = enabled)) }
        }
        override fun selectTelegramBackground(backgroundId: Long?) {
            _settings.update {
                it.copy(
                    appearance = it.appearance.copy(
                        selectedTelegramBackgroundId = backgroundId,
                        useTelegramWallpaper = true
                    )
                )
            }
        }
        override fun updateAmoledBlackMode(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(amoledBlackMode = enabled)) }
        }
        override fun updateBlurEffectsEnabled(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(blurEffectsEnabled = enabled)) }
        }
        override fun updateNavBarBlurEnabled(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(navBarBlurEnabled = enabled)) }
        }
        override fun updateFloatingNavBarEnabled(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(floatingNavBarEnabled = enabled)) }
        }
        override fun updateHapticFeedbackEnabled(enabled: Boolean) {
            _settings.update { it.copy(appearance = it.appearance.copy(hapticFeedbackEnabled = enabled)) }
        }
        override fun updateHapticIntensity(intensity: HapticIntensity) {
            _settings.update { it.copy(appearance = it.appearance.copy(hapticIntensity = intensity)) }
        }
        override fun resetAppearanceToDefaults() {
            _settings.update { it.copy(appearance = AppearancePreferences()) }
        }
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
