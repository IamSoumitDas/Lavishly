package com.soumit.lavishly

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ProcessLifecycleOwner
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.ui.calls.CallOverlayScreen
import com.soumit.lavishly.ui.chat.ChatDetailRoute
import com.soumit.lavishly.ui.chat.ChatDetailViewModel
import com.soumit.lavishly.ui.chats.ChatsViewModel
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.ui.home.HomeRoute
import com.soumit.lavishly.ui.lock.PasscodeLockScreen
import com.soumit.lavishly.ui.lock.PasscodeMode
import com.soumit.lavishly.ui.login.LoginRoute
import com.soumit.lavishly.ui.login.LoginViewModel
import com.soumit.lavishly.ui.settings.SettingsRoute
import com.soumit.lavishly.ui.settings.SettingsSheetType
import com.soumit.lavishly.ui.settings.SettingsViewModel
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.AppUpdaterModalSheet
import com.soumit.lavishly.ui.updater.AppUpdaterViewModel

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val appContainer = (application as LavishlyApplication).appContainer
        val viewModelFactory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return when (modelClass) {
                    LoginViewModel::class.java -> LoginViewModel(
                        authRepository = appContainer.authRepository,
                        hasCredentialsFlow = appContainer.hasTelegramCredentials,
                        onSaveTelegramCredentials = appContainer::saveRuntimeTelegramCredentials
                    ) as T
                    ChatsViewModel::class.java -> ChatsViewModel(
                        repository = appContainer.chatsRepository
                    ) as T
                    ChatDetailViewModel::class.java -> ChatDetailViewModel(
                        messagesRepository = appContainer.chatMessagesRepository,
                        voiceAudioManager = appContainer.voiceAudioManager
                    ) as T
                    SettingsViewModel::class.java -> SettingsViewModel(
                        repository = appContainer.settingsRepository,
                        syncProfile = appContainer::syncProfileToServer
                    ) as T
                    AppUpdaterViewModel::class.java -> AppUpdaterViewModel(
                        application = application,
                        repository = appContainer.appUpdateRepository
                    ) as T
                    else -> super.create(modelClass)
                }
            }
        }

        setContent {
            val systemDark = isSystemInDarkTheme()

            var hasEnteredHome by rememberSaveable { mutableStateOf(false) }
            var activeChatId by rememberSaveable { mutableStateOf<String?>(null) }

            val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)
            val chatsViewModel: ChatsViewModel = viewModel(factory = viewModelFactory)
            val chatDetailViewModel: ChatDetailViewModel = viewModel(factory = viewModelFactory)
            val settingsViewModel: SettingsViewModel = viewModel(factory = viewModelFactory)
            val updaterViewModel: AppUpdaterViewModel = viewModel(factory = viewModelFactory)

            val loginUiState by loginViewModel.uiState.collectAsStateWithLifecycle()
            val chatsUiState by chatsViewModel.uiState.collectAsStateWithLifecycle()
            val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val updaterUiState by updaterViewModel.uiState.collectAsStateWithLifecycle()
            val activeCallState by appContainer.callController.activeCall.collectAsStateWithLifecycle()
            val lightBackgrounds by appContainer.backgroundsRepository.lightBackgrounds.collectAsStateWithLifecycle()
            val darkBackgrounds by appContainer.backgroundsRepository.darkBackgrounds.collectAsStateWithLifecycle()
            val chatBackgrounds by appContainer.backgroundsRepository.chatBackgrounds.collectAsStateWithLifecycle()

            LaunchedEffect(chatsUiState.myAvatarPath) {
                settingsViewModel.syncAvatarPath(chatsUiState.myAvatarPath)
            }

            LaunchedEffect(activeChatId) {
                activeChatId?.toLongOrNull()?.let { chatNumId ->
                    appContainer.backgroundsRepository.refreshChatBackground(chatNumId)
                }
            }

            val enteredHomeSession = (loginUiState.authStep as? AuthStep.Authenticated)
                ?.takeIf { hasEnteredHome }

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        settingsViewModel.clearBackgroundLockSuppression()
                        updaterViewModel.recheckInstallPermission()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }

            DisposableEffect(Unit) {
                val processLifecycle = ProcessLifecycleOwner.get().lifecycle
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_STOP) {
                        settingsViewModel.lockOnBackground()
                    }
                }
                processLifecycle.addObserver(observer)
                onDispose {
                    processLifecycle.removeObserver(observer)
                }
            }

            LaunchedEffect(enteredHomeSession) {
                if (enteredHomeSession != null) {
                    updaterViewModel.checkOnLaunchIfEnabled()
                }
            }

            LaunchedEffect(updaterUiState.snackbarMessage) {
                val msg = updaterUiState.snackbarMessage ?: return@LaunchedEffect
                chatsViewModel.showStatusMessage(msg)
                updaterViewModel.clearSnackbar()
            }

            val appearance = settingsUiState.settings.appearance
            val profile = settingsUiState.settings.profile
            val privacy = settingsUiState.settings.privacy
            val isDarkTheme = when (appearance.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            val allKnownChats = chatsUiState.allChats
            val activeChat = remember(allKnownChats, activeChatId) {
                allKnownChats.firstOrNull { it.id == activeChatId }
            }
            val availableTelegramBackgrounds = if (isDarkTheme) darkBackgrounds else lightBackgrounds
            val activeTelegramBackground = remember(
                appearance.useTelegramWallpaper,
                appearance.selectedTelegramBackgroundId,
                activeChat,
                chatBackgrounds,
                availableTelegramBackgrounds,
                lightBackgrounds,
                darkBackgrounds
            ) {
                if (!appearance.useTelegramWallpaper || activeChat == null) {
                    null
                } else {
                    val chosenId = appearance.selectedTelegramBackgroundId
                    if (chosenId != null) {
                        availableTelegramBackgrounds.firstOrNull { it.id == chosenId }
                            ?: (lightBackgrounds + darkBackgrounds).firstOrNull { it.id == chosenId }
                    } else {
                        chatBackgrounds[activeChat.id.toLongOrNull()]
                            ?: availableTelegramBackgrounds.firstOrNull { it.isDefault }
                            ?: availableTelegramBackgrounds.firstOrNull()
                    }
                }
            }

            val view = LocalView.current
            if (!view.isInEditMode) {
                SideEffect {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDarkTheme
                    controller.isAppearanceLightNavigationBars = !isDarkTheme
                }
            }

            LavishlyTheme(
                darkTheme = isDarkTheme,
                dynamicColor = appearance.dynamicColor,
                chatColorConcept = appearance.chatColorConcept,
                applyThemeAppWide = appearance.applyThemeAppWide,
                appearance = appearance
            ) {
                val navKey = when {
                    enteredHomeSession == null -> "login"
                    settingsUiState.isSettingUpPasscode -> "passcode_setup"
                    settingsUiState.isAppLocked -> "passcode_unlock"
                    activeChat != null -> "chat:${activeChat.id}"
                    else -> "home"
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                ) {
                    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                    val spatialSpec = MaterialTheme.motionScheme.slowSpatialSpec<androidx.compose.ui.unit.IntOffset>()
                    @OptIn(ExperimentalMaterial3ExpressiveApi::class)
                    val effectsSpec = MaterialTheme.motionScheme.defaultEffectsSpec<Float>()

                    AnimatedContent(
                        targetState = navKey,
                        modifier = Modifier.fillMaxSize(),
                        transitionSpec = {
                            if (targetState.startsWith("chat:") && initialState == "home") {
                                (slideInHorizontally(animationSpec = spatialSpec) { it / 4 } + fadeIn(animationSpec = effectsSpec))
                                    .togetherWith(slideOutHorizontally(animationSpec = spatialSpec) { -it / 6 } + fadeOut(animationSpec = effectsSpec))
                            } else if (targetState == "home" && initialState.startsWith("chat:")) {
                                (slideInHorizontally(animationSpec = spatialSpec) { -it / 6 } + fadeIn(animationSpec = effectsSpec))
                                    .togetherWith(slideOutHorizontally(animationSpec = spatialSpec) { it / 4 } + fadeOut(animationSpec = effectsSpec))
                            } else {
                                fadeIn(animationSpec = effectsSpec) togetherWith fadeOut(animationSpec = effectsSpec)
                            }
                        },
                        label = "appNavigation"
                    ) { stateKey ->
                        val session = enteredHomeSession
                        val currentChat = activeChat
                        when {
                            session == null || stateKey == "login" -> {
                                LoginRoute(
                                    viewModel = loginViewModel,
                                    onAuthenticated = { authenticated ->
                                        settingsViewModel.syncFromAuth(
                                            displayName = authenticated.userDisplayName,
                                            phoneNumber = authenticated.phoneNumber,
                                            avatarColorHex = authenticated.avatarColorHex,
                                            username = authenticated.username,
                                            bio = authenticated.bio,
                                            avatarPath = authenticated.avatarPath
                                        )
                                        hasEnteredHome = true
                                    }
                                )
                            }

                            stateKey == "passcode_setup" -> {
                                PasscodeLockScreen(
                                    mode = PasscodeMode.CREATE,
                                    onPinCreated = { newPin ->
                                        settingsViewModel.completePasscodeSetup(newPin)
                                    },
                                    onCancelSetup = {
                                        settingsViewModel.cancelPasscodeSetup()
                                    }
                                )
                            }

                            stateKey == "passcode_unlock" -> {
                                PasscodeLockScreen(
                                    mode = PasscodeMode.UNLOCK,
                                    biometricEnabled = privacy.biometricUnlockEnabled,
                                    onUnlocked = {
                                        settingsViewModel.unlockApp()
                                    },
                                    onSignOut = {
                                        settingsViewModel.unlockApp()
                                        activeChatId = null
                                        hasEnteredHome = false
                                        loginViewModel.signOut()
                                    },
                                    onVerifyPin = settingsViewModel::verifyPasscode
                                )
                            }

                            currentChat != null && stateKey.startsWith("chat:") -> {
                                ChatDetailRoute(
                                    chat = currentChat,
                                    allChats = allKnownChats,
                                    contacts = chatsUiState.contacts,
                                    viewModel = chatDetailViewModel,
                                    messageFontSizeSp = appearance.messageFontSizeSp,
                                    bubbleCornerRadiusDp = appearance.bubbleCornerRadiusDp,
                                    appearance = appearance,
                                    isDarkTheme = isDarkTheme,
                                    telegramBackground = activeTelegramBackground,
                                    onBack = { activeChatId = null },
                                    onToggleMuteChat = { chatId ->
                                        chatsViewModel.toggleMute(chatId)
                                    },
                                    onSelfDestructTimerChanged = { chatId, seconds ->
                                        chatsViewModel.updateSelfDestructTimer(chatId, seconds)
                                    },
                                    onChatSummaryUpdated = { chatId, lastMsg, time, fromMe, status ->
                                        chatsViewModel.updateChatLastMessage(
                                            chatId = chatId,
                                            lastMessage = lastMsg,
                                            timestamp = time,
                                            lastMessageFromMe = fromMe,
                                            deliveryStatus = status
                                        )
                                    },
                                    onSuppressNextBackgroundLock = settingsViewModel::suppressNextBackgroundLock,
                                    onStartCall = { targetChat, isVideo ->
                                        appContainer.callController.startCall(targetChat, isVideo)
                                            .onFailure { err ->
                                                chatDetailViewModel.showSnackbar(
                                                    err.message ?: "Unable to start call"
                                                )
                                            }
                                    }
                                )
                            }

                            else -> {
                                HomeRoute(
                                    viewModel = chatsViewModel,
                                    userDisplayName = profile.displayName,
                                    userPhoneNumber = profile.phoneNumber,
                                    userAvatarColorHex = profile.avatarColorHex,
                                    userAvatarPath = profile.avatarPath,
                                    isDarkTheme = isDarkTheme,
                                    onToggleDarkTheme = {
                                        settingsViewModel.toggleDarkThemeQuick(isDarkTheme)
                                    },
                                    onOpenAppearanceSettings = {
                                        chatsViewModel.onTabSelected(HomeTab.SETTINGS)
                                        settingsViewModel.openSheet(SettingsSheetType.APPEARANCE)
                                    },
                                    onOpenChat = { chat ->
                                        chatsViewModel.markChatRead(chat.id)
                                        activeChatId = chat.id
                                    },
                                    availableUpdate = updaterUiState.activeBannerRelease,
                                    onOpenUpdater = updaterViewModel::openUpdateSheet,
                                    onDismissUpdateBanner = updaterViewModel::dismissBanner,
                                    onSignOut = {
                                        activeChatId = null
                                        hasEnteredHome = false
                                        loginViewModel.signOut()
                                    },
                                    settingsContent = { onShowSnackbar, onOpenSavedMessages ->
                                        SettingsRoute(
                                            viewModel = settingsViewModel,
                                            isDarkTheme = isDarkTheme,
                                            onOpenSavedMessages = onOpenSavedMessages,
                                            onShowMessage = onShowSnackbar,
                                            updaterUiState = updaterUiState,
                                            telegramBackgrounds = availableTelegramBackgrounds,
                                            onCheckUpdatesClick = updaterViewModel::openUpdateSheet,
                                            onToggleAutoCheckUpdates = updaterViewModel::setAutoCheckOnLaunch,
                                            onSignOut = {
                                                activeChatId = null
                                                hasEnteredHome = false
                                                loginViewModel.signOut()
                                            }
                                        )
                                    }
                                )
                            }
                        }
                    }

                    if (updaterUiState.isSheetOpen) {
                        AppUpdaterModalSheet(
                            uiState = updaterUiState,
                            onDismiss = updaterViewModel::dismissUpdateSheet,
                            onCheckNow = { updaterViewModel.checkForUpdates(fromUser = true) },
                            onStartDownload = updaterViewModel::startDownload,
                            onCancelDownload = updaterViewModel::cancelDownload,
                            onInstallApk = updaterViewModel::installDownloadedApk,
                            onOpenPermissionSettings = {
                                settingsViewModel.suppressNextBackgroundLock()
                                updaterViewModel.openInstallPermissionSettings()
                            },
                            onSkipVersion = updaterViewModel::skipVersion,
                            onClearSkipped = updaterViewModel::clearSkippedVersion,
                            onToggleAutoCheck = updaterViewModel::setAutoCheckOnLaunch,
                            onOpenGitHub = updaterViewModel::openReleasesInBrowser
                        )
                    }

                    activeCallState?.let { call ->
                        CallOverlayScreen(
                            callState = call,
                            onAccept = appContainer.callController::acceptIncomingCall,
                            onEndOrDecline = appContainer.callController::endOrDeclineCall,
                            onToggleMute = appContainer.callController::toggleMute,
                            onToggleSpeaker = appContainer.callController::toggleSpeaker,
                            onToggleVideo = appContainer.callController::toggleVideo
                        )
                    }
                }
            }
        }
    }
}
