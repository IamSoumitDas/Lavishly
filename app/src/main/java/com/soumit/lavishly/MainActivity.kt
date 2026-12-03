package com.soumit.lavishly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.ui.calls.ActiveCallMiniBanner
import com.soumit.lavishly.ui.calls.CallRoute
import com.soumit.lavishly.ui.calls.CallViewModel
import com.soumit.lavishly.ui.chat.ChatDetailRoute
import com.soumit.lavishly.ui.chat.ChatDetailViewModel
import com.soumit.lavishly.ui.chats.ChatsViewModel
import com.soumit.lavishly.ui.home.HomeRoute
import com.soumit.lavishly.ui.lock.PasscodeLockScreen
import com.soumit.lavishly.ui.lock.PasscodeMode
import com.soumit.lavishly.ui.login.LoginRoute
import com.soumit.lavishly.ui.login.LoginViewModel
import com.soumit.lavishly.ui.settings.SettingsRoute
import com.soumit.lavishly.ui.settings.SettingsViewModel
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.AppUpdaterModalSheet
import com.soumit.lavishly.ui.updater.AppUpdaterViewModel

class MainActivity : ComponentActivity() {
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
                        messagesRepository = appContainer.chatMessagesRepository
                    ) as T
                    else -> super.create(modelClass)
                }
            }
        }

        setContent {
            val systemDark = isSystemInDarkTheme()

            var enteredHomeSession by remember { mutableStateOf<AuthStep.Authenticated?>(null) }
            var activeChatId by remember { mutableStateOf<String?>(null) }

            val loginViewModel: LoginViewModel = viewModel(factory = viewModelFactory)
            val chatsViewModel: ChatsViewModel = viewModel(factory = viewModelFactory)
            val chatDetailViewModel: ChatDetailViewModel = viewModel(factory = viewModelFactory)
            val settingsViewModel: SettingsViewModel = viewModel()
            val callViewModel: CallViewModel = viewModel()
            val updaterViewModel: AppUpdaterViewModel = viewModel()

            val chatsUiState by chatsViewModel.uiState.collectAsStateWithLifecycle()
            val settingsUiState by settingsViewModel.uiState.collectAsStateWithLifecycle()
            val callUiState by callViewModel.uiState.collectAsStateWithLifecycle()
            val updaterUiState by updaterViewModel.uiState.collectAsStateWithLifecycle()

            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        updaterViewModel.recheckInstallPermission()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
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

            LavishlyTheme(
                darkTheme = isDarkTheme,
                dynamicColor = appearance.dynamicColor
            ) {
                val navKey = when {
                    enteredHomeSession == null -> "login"
                    settingsUiState.isSettingUpPasscode -> "passcode_setup"
                    settingsUiState.isAppLocked -> "passcode_unlock"
                    activeChat != null -> "chat:${activeChat.id}"
                    else -> "home"
                }

                val isPasscodeActive = settingsUiState.isSettingUpPasscode || settingsUiState.isAppLocked
                val activeCall = callUiState.activeCall
                val showMiniBanner = enteredHomeSession != null &&
                    !isPasscodeActive &&
                    activeCall != null &&
                    activeCall.isMinimized
                val showFullCallStage = enteredHomeSession != null &&
                    !isPasscodeActive &&
                    activeCall != null &&
                    !activeCall.isMinimized

                Box(modifier = Modifier.fillMaxSize()) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        AnimatedVisibility(visible = showMiniBanner) {
                            activeCall?.let { callSession ->
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .consumeWindowInsets(
                                            WindowInsets.safeDrawing.only(WindowInsetsSides.Top)
                                        )
                                ) {
                                    ActiveCallMiniBanner(
                                        session = callSession,
                                        onExpand = callViewModel::expandCall,
                                        onToggleMute = callViewModel::toggleMute,
                                        onEndCall = callViewModel::endCall
                                    )
                                }
                            }
                        }

                        AnimatedContent(
                            targetState = navKey,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            transitionSpec = {
                                if (targetState.startsWith("chat:") && initialState == "home") {
                                    (slideInHorizontally { it / 4 } + fadeIn())
                                        .togetherWith(slideOutHorizontally { -it / 6 } + fadeOut())
                                } else if (targetState == "home" && initialState.startsWith("chat:")) {
                                    (slideInHorizontally { -it / 6 } + fadeIn())
                                        .togetherWith(slideOutHorizontally { it / 4 } + fadeOut())
                                } else {
                                    fadeIn() togetherWith fadeOut()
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
                                            appContainer.setDemoMode(false)
                                            settingsViewModel.syncFromAuth(
                                                displayName = authenticated.userDisplayName,
                                                phoneNumber = authenticated.phoneNumber,
                                                avatarColorHex = authenticated.avatarColorHex
                                            )
                                            enteredHomeSession = authenticated
                                        },
                                        onSkipToHomePreview = {
                                            appContainer.setDemoMode(true)
                                            val demo = AuthStep.Authenticated(
                                                userDisplayName = "Soumit",
                                                phoneNumber = "+1 202 555 0143"
                                            )
                                            settingsViewModel.syncFromAuth(
                                                displayName = demo.userDisplayName,
                                                phoneNumber = demo.phoneNumber,
                                                avatarColorHex = demo.avatarColorHex
                                            )
                                            enteredHomeSession = demo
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
                                        expectedPin = privacy.passcodePin,
                                        biometricEnabled = privacy.biometricUnlockEnabled,
                                        onUnlocked = {
                                            settingsViewModel.unlockApp()
                                        },
                                        onSignOut = {
                                            callViewModel.endCall()
                                            settingsViewModel.unlockApp()
                                            activeChatId = null
                                            enteredHomeSession = null
                                            loginViewModel.signOut()
                                        }
                                    )
                                }

                                currentChat != null && stateKey.startsWith("chat:") -> {
                                    ChatDetailRoute(
                                        chat = currentChat,
                                        allChats = allKnownChats,
                                        viewModel = chatDetailViewModel,
                                        messageFontSizeSp = appearance.messageFontSizeSp,
                                        bubbleCornerRadiusDp = appearance.bubbleCornerRadiusDp,
                                        onBack = { activeChatId = null },
                                        onToggleMuteChat = { chatId ->
                                            chatsViewModel.toggleMute(chatId)
                                        },
                                        onSelfDestructTimerChanged = { chatId, seconds ->
                                            chatsViewModel.updateSelfDestructTimer(chatId, seconds)
                                        },
                                        onStartVoiceCall = {
                                            callViewModel.startCall(currentChat, isVideo = false)
                                        },
                                        onStartVideoCall = {
                                            callViewModel.startCall(currentChat, isVideo = true)
                                        },
                                        onChatSummaryUpdated = { chatId, lastMsg, time, fromMe, status ->
                                            chatsViewModel.updateChatLastMessage(
                                                chatId = chatId,
                                                lastMessage = lastMsg,
                                                timestamp = time,
                                                lastMessageFromMe = fromMe,
                                                deliveryStatus = status
                                            )
                                        }
                                    )
                                }

                                else -> {
                                    HomeRoute(
                                        viewModel = chatsViewModel,
                                        userDisplayName = profile.displayName,
                                        userPhoneNumber = profile.phoneNumber,
                                        userAvatarColorHex = profile.avatarColorHex,
                                        isDarkTheme = isDarkTheme,
                                        onToggleDarkTheme = {
                                            settingsViewModel.toggleDarkThemeQuick(isDarkTheme)
                                        },
                                        onOpenChat = { chat ->
                                            chatsViewModel.markChatRead(chat.id)
                                            activeChatId = chat.id
                                        },
                                        callLogs = callUiState.callLogs,
                                        onRedialCall = { entry, isVideo ->
                                            callViewModel.redialFromLog(entry, isVideo)
                                        },
                                        availableUpdate = updaterUiState.activeBannerRelease,
                                        onOpenUpdater = updaterViewModel::openUpdateSheet,
                                        onDismissUpdateBanner = updaterViewModel::dismissBanner,
                                        onSignOut = {
                                            callViewModel.endCall()
                                            activeChatId = null
                                            enteredHomeSession = null
                                            loginViewModel.signOut()
                                        },
                                        settingsContent = { onShowSnackbar, onOpenSavedMessages ->
                                            SettingsRoute(
                                                viewModel = settingsViewModel,
                                                isDarkTheme = isDarkTheme,
                                                onOpenSavedMessages = onOpenSavedMessages,
                                                onShowMessage = onShowSnackbar,
                                                updaterUiState = updaterUiState,
                                                onCheckUpdatesClick = updaterViewModel::openUpdateSheet,
                                                onToggleAutoCheckUpdates = updaterViewModel::setAutoCheckOnLaunch,
                                                onSignOut = {
                                                    callViewModel.endCall()
                                                    activeChatId = null
                                                    enteredHomeSession = null
                                                    loginViewModel.signOut()
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = showFullCallStage,
                        enter = fadeIn() + slideInVertically { it / 8 },
                        exit = fadeOut() + slideOutVertically { it / 8 }
                    ) {
                        CallRoute(
                            uiState = callUiState,
                            viewModel = callViewModel
                        )
                    }

                    if (updaterUiState.isSheetOpen) {
                        AppUpdaterModalSheet(
                            uiState = updaterUiState,
                            onDismiss = updaterViewModel::dismissUpdateSheet,
                            onCheckNow = { updaterViewModel.checkForUpdates(fromUser = true) },
                            onSimulateDemo = updaterViewModel::simulateDemoUpdate,
                            onStartDownload = updaterViewModel::startDownload,
                            onCancelDownload = updaterViewModel::cancelDownload,
                            onInstallApk = updaterViewModel::installDownloadedApk,
                            onOpenPermissionSettings = updaterViewModel::openInstallPermissionSettings,
                            onSkipVersion = updaterViewModel::skipVersion,
                            onClearSkipped = updaterViewModel::clearSkippedVersion,
                            onToggleAutoCheck = updaterViewModel::setAutoCheckOnLaunch,
                            onOpenGitHub = updaterViewModel::openReleasesInBrowser
                        )
                    }
                }
            }
        }
    }
}
