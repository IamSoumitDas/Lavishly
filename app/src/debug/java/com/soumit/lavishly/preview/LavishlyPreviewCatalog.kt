package com.soumit.lavishly.preview

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.dp
import com.soumit.lavishly.data.auth.CountryCodes
import com.soumit.lavishly.ui.chat.ChatDetailScreen
import com.soumit.lavishly.ui.chat.ChatDetailUiState
import com.soumit.lavishly.ui.chat.components.AttachmentPickerSheetContent
import com.soumit.lavishly.ui.chat.components.ChatProfileInfoSheetContent
import com.soumit.lavishly.ui.chat.components.CreatePollDialogContent
import com.soumit.lavishly.ui.chat.components.ForwardMessageSheetContent
import com.soumit.lavishly.ui.chat.components.MessageContextActionsSheetContent
import com.soumit.lavishly.ui.chats.ChatsUiState
import com.soumit.lavishly.ui.chats.DrawerDestination
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.ui.chats.components.ChatQuickActionsSheetContent
import com.soumit.lavishly.ui.chats.components.ComposeNewChatSheetContent
import com.soumit.lavishly.ui.chats.components.StoryViewerCardContent
import com.soumit.lavishly.ui.home.DrawerDestinationSheetContent
import com.soumit.lavishly.ui.home.HomeScreen
import com.soumit.lavishly.ui.home.LavishlyDrawerSheet
import com.soumit.lavishly.ui.lock.PasscodeLockScreen
import com.soumit.lavishly.ui.lock.PasscodeMode
import com.soumit.lavishly.ui.login.LoginScreen
import com.soumit.lavishly.ui.login.LoginUiState
import com.soumit.lavishly.ui.login.components.CountryPickerSheetContent
import com.soumit.lavishly.ui.media.MediaViewerScreen
import com.soumit.lavishly.ui.secret.EncryptionKeyIdenticonSheetContent
import com.soumit.lavishly.ui.secret.SecretChatContactPickerContent
import com.soumit.lavishly.ui.secret.SecretChatSecurityBanner
import com.soumit.lavishly.ui.secret.SelfDestructTimerSheetContent
import com.soumit.lavishly.ui.settings.SettingsScreen
import com.soumit.lavishly.ui.settings.components.AppearanceSettingsSheetContent
import com.soumit.lavishly.ui.settings.components.DataStorageSheetContent
import com.soumit.lavishly.ui.settings.components.EditProfileSheetContent
import com.soumit.lavishly.ui.settings.components.NotificationsSettingsSheetContent
import com.soumit.lavishly.ui.settings.components.PrivacySecuritySheetContent
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.AppUpdaterSheetBody
import com.soumit.lavishly.ui.updater.AppUpdaterUiState
import com.soumit.lavishly.ui.updater.UpdateAvailableHomeBanner

/**
 * Single Android Studio Preview catalog for every screen, sheet, dialog, and UI condition.
 * Every composable renders in both Light & Dark themes via [@PreviewLightDark].
 */

// =============================================================================
// 1. LOGIN & ONBOARDING
// =============================================================================

@PreviewLightDark
@Composable
fun LoginPhoneReadyPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginPhoneReady)
    }
}

@PreviewLightDark
@Composable
fun LoginPhoneMissingApiErrorPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginPhoneMissingApiWithError)
    }
}

@PreviewLightDark
@Composable
fun LoginQrCodePreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginQrWaiting)
    }
}

@PreviewLightDark
@Composable
fun LoginOtpTimerActivePreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginOtpActive)
    }
}

@PreviewLightDark
@Composable
fun LoginOtpErrorResendReadyPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginOtpErrorResendReady)
    }
}

@PreviewLightDark
@Composable
fun LoginTwoFactorPasswordPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginTwoFactorPassword)
    }
}

@PreviewLightDark
@Composable
fun LoginTwoFactorErrorPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginTwoFactorError)
    }
}

@PreviewLightDark
@Composable
fun LoginRegistrationPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginRegistration)
    }
}

@PreviewLightDark
@Composable
fun LoginAuthenticatedPreview() {
    PreviewSurface {
        LoginPreviewHost(PreviewDemoData.loginAuthenticated)
    }
}

@PreviewLightDark
@Composable
fun CountryPickerSheetPreview() {
    PreviewSurface {
        CountryPickerSheetContent(
            countries = CountryCodes.all.take(10),
            selectedCountry = CountryCodes.all[1],
            searchQuery = "",
            onSearchQueryChange = {},
            onCountrySelected = {}
        )
    }
}

// =============================================================================
// 2. HOME, STORIES, DRAWER & CHAT LIST CONDITIONS
// =============================================================================

@PreviewLightDark
@Composable
fun HomePopulatedWithUpdateBannerPreview() {
    PreviewSurface {
        HomePreviewHost(
            uiState = PreviewDemoData.homePopulated,
            showUpdateBanner = true
        )
    }
}

@PreviewLightDark
@Composable
fun HomeArchivedExpandedPreview() {
    PreviewSurface {
        HomePreviewHost(uiState = PreviewDemoData.homeArchivedExpanded)
    }
}

@PreviewLightDark
@Composable
fun HomeSearchFilteredPreview() {
    PreviewSurface {
        HomePreviewHost(uiState = PreviewDemoData.homeSearchFiltered)
    }
}

@PreviewLightDark
@Composable
fun HomeEmptyStatePreview() {
    PreviewSurface {
        HomePreviewHost(uiState = PreviewDemoData.homeEmpty)
    }
}

@PreviewLightDark
@Composable
fun HomeEmbeddedSettingsTabPreview() {
    PreviewSurface {
        HomePreviewHost(
            uiState = PreviewDemoData.homePopulated.copy(selectedTab = HomeTab.SETTINGS)
        )
    }
}

@PreviewLightDark
@Composable
fun HomeNavigationDrawerPreview() {
    PreviewSurface {
        LavishlyDrawerSheet(
            userDisplayName = PreviewDemoData.USER_NAME,
            userPhoneNumber = PreviewDemoData.USER_PHONE,
            userInitials = "SD",
            userAvatarColorHex = PreviewDemoData.USER_COLOR,
            isDarkTheme = isSystemInDarkTheme(),
            archivedCount = PreviewDemoData.archivedChats.size,
            onToggleDarkTheme = {},
            onNewSecretChat = {},
            onContacts = {},
            onSavedMessages = {},
            onArchivedChats = {},
            onSettings = {},
            onSignOut = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ContactsDrawerSheetPreview() {
    PreviewSurface {
        DrawerDestinationSheetContent(
            destination = DrawerDestination.CONTACTS,
            contacts = PreviewDemoData.contacts,
            onSelectContact = {},
            onSelectSecretContact = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ChatQuickActionsSheetPreview() {
    PreviewSurface {
        ChatQuickActionsSheetContent(
            chat = PreviewDemoData.mayaChat,
            onTogglePin = {},
            onToggleMute = {},
            onToggleRead = {},
            onToggleArchive = {},
            onDelete = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ComposeNewChatSheetPreview() {
    PreviewSurface {
        ComposeNewChatSheetContent(
            contacts = PreviewDemoData.contacts,
            onNewSecretChatClick = {},
            onContactSelected = {}
        )
    }
}

@PreviewLightDark
@Composable
fun StoryViewerCardPreview() {
    PreviewSurface {
        StoryViewerCardContent(
            story = PreviewDemoData.stories[1],
            progressValue = 0.62f,
            onDismiss = {},
            onNextStory = {},
            onReactionClick = {},
            modifier = Modifier.padding(vertical = 16.dp)
        )
    }
}

// =============================================================================
// 3. CHAT DETAIL, MESSAGE TYPES & SECRET CHATS
// =============================================================================

@PreviewLightDark
@Composable
fun ChatDetailRichMessagesPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailRich)
    }
}

@PreviewLightDark
@Composable
fun ChatDetailSearchAndTypingPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailTypingAndSearch)
    }
}

@PreviewLightDark
@Composable
fun ChatDetailMultiSelectPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailMultiSelect)
    }
}

@PreviewLightDark
@Composable
fun ChatDetailEmojiAndVoiceRecordingPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailEmojiAndRecording)
    }
}

@PreviewLightDark
@Composable
fun ChatDetailEmptyPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailEmpty)
    }
}

@PreviewLightDark
@Composable
fun SecretChatActiveTimerAndAlertPreview() {
    PreviewSurface {
        ChatDetailPreviewHost(PreviewDemoData.chatDetailSecret)
    }
}

@PreviewLightDark
@Composable
fun SecretSecurityBannerPreview() {
    PreviewSurface {
        SecretChatSecurityBanner(
            selfDestructSeconds = 15,
            screenshotAlert = "Screenshot attempt blocked by FLAG_SECURE",
            onOpenKeySheet = {},
            onOpenTimerSheet = {},
            onDismissAlert = {}
        )
    }
}

@PreviewLightDark
@Composable
fun MessageContextActionsSheetPreview() {
    PreviewSurface {
        MessageContextActionsSheetContent(
            message = PreviewDemoData.standardMessages[1],
            allowForward = true,
            onReact = {},
            onReply = {},
            onCopy = {},
            onEdit = {},
            onPinToggle = {},
            onForward = {},
            onSelect = {},
            onDelete = {}
        )
    }
}

@PreviewLightDark
@Composable
fun AttachmentPickerSheetPreview() {
    PreviewSurface {
        AttachmentPickerSheetContent(onOpenPollCreator = {})
    }
}

@PreviewLightDark
@Composable
fun CreatePollDialogPreview() {
    PreviewSurface {
        Column(modifier = Modifier.padding(16.dp)) {
            CreatePollDialogContent(
                onDismiss = {},
                onCreatePoll = { _, _, _ -> }
            )
        }
    }
}

@PreviewLightDark
@Composable
fun ForwardMessageSheetPreview() {
    PreviewSurface {
        ForwardMessageSheetContent(
            targets = PreviewDemoData.activeChats,
            onSelectTarget = {}
        )
    }
}

@PreviewLightDark
@Composable
fun ChatProfileInfoSheetPreview() {
    PreviewSurface {
        ChatProfileInfoSheetContent(
            chat = PreviewDemoData.mayaChat,
            messages = PreviewDemoData.standardMessages,
            onToggleMute = {},
            onOpenSearch = {},
            onOpenMediaGallery = {}
        )
    }
}

@PreviewLightDark
@Composable
fun EncryptionKeyIdenticonSheetPreview() {
    PreviewSurface {
        EncryptionKeyIdenticonSheetContent(
            peerName = PreviewDemoData.secretChat.title,
            keyHex = PreviewDemoData.SAMPLE_KEY_HEX,
            onDismiss = {}
        )
    }
}

@PreviewLightDark
@Composable
fun SelfDestructTimerSheetPreview() {
    PreviewSurface {
        SelfDestructTimerSheetContent(
            currentSeconds = 15,
            onSelectTimer = {}
        )
    }
}

@PreviewLightDark
@Composable
fun NewSecretChatPickerPreview() {
    PreviewSurface {
        SecretChatContactPickerContent(
            contacts = PreviewDemoData.contacts,
            onSelectContact = {}
        )
    }
}

// =============================================================================
// 4. MEDIA VIEWER & PASSCODE LOCK
// =============================================================================

@PreviewLightDark
@Composable
fun MediaViewerPreview() {
    PreviewSurface {
        MediaViewerScreen(
            items = PreviewDemoData.mediaGalleryItems,
            initialIndex = 0,
            onClose = {},
            onForwardMessage = {}
        )
    }
}

@PreviewLightDark
@Composable
fun PasscodeLockUnlockPreview() {
    PreviewSurface {
        PasscodeLockScreen(
            mode = PasscodeMode.UNLOCK,
            expectedPin = "1234",
            biometricEnabled = true
        )
    }
}

@PreviewLightDark
@Composable
fun PasscodeLockCreatePreview() {
    PreviewSurface {
        PasscodeLockScreen(
            mode = PasscodeMode.CREATE,
            expectedPin = "",
            biometricEnabled = false
        )
    }
}

// =============================================================================
// 5. SETTINGS & ALL SUB-SHEETS
// =============================================================================

@PreviewLightDark
@Composable
fun SettingsScreenPopulatedPreview() {
    PreviewSurface {
        SettingsScreen(
            uiState = PreviewDemoData.settingsStatePopulated,
            isDarkTheme = isSystemInDarkTheme(),
            updaterUiState = PreviewDemoData.updaterAvailable,
            onEditProfileClick = {},
            onAppearanceClick = {},
            onNotificationsClick = {},
            onPrivacyClick = {},
            onStorageClick = {},
            onToggleDarkThemeQuick = {},
            onToggleDynamicColorQuick = {},
            onSavedMessagesClick = {},
            onFoldersInfoClick = {},
            onAboutClick = {},
            onSignOut = {}
        )
    }
}

@PreviewLightDark
@Composable
fun EditProfileSheetPreview() {
    PreviewSurface {
        EditProfileSheetContent(
            profile = PreviewDemoData.settingsStatePopulated.settings.profile,
            onSave = { _, _, _, _ -> }
        )
    }
}

@PreviewLightDark
@Composable
fun AppearanceSettingsSheetPreview() {
    PreviewSurface {
        AppearanceSettingsSheetContent(
            appearance = PreviewDemoData.settingsStatePopulated.settings.appearance,
            onThemeModeChange = {},
            onDynamicColorChange = {},
            onFontSizeChange = {},
            onCornerRadiusChange = {}
        )
    }
}

@PreviewLightDark
@Composable
fun NotificationsSettingsSheetPreview() {
    PreviewSurface {
        NotificationsSettingsSheetContent(
            notifications = PreviewDemoData.settingsStatePopulated.settings.notifications,
            onPrivateChange = {},
            onGroupsChange = {},
            onChannelsChange = {},
            onInAppSoundsChange = {},
            onVibrateChange = {},
            onPreviewChange = {}
        )
    }
}

@PreviewLightDark
@Composable
fun PrivacySecuritySheetPreview() {
    PreviewSurface {
        PrivacySecuritySheetContent(
            privacy = PreviewDemoData.settingsStatePopulated.settings.privacy,
            onPasscodeChange = {},
            onChangePasscodeClick = {},
            onLockAppNowClick = {},
            onBiometricChange = {}
        )
    }
}

@PreviewLightDark
@Composable
fun DataStorageSheetPreview() {
    PreviewSurface {
        DataStorageSheetContent(
            storage = PreviewDemoData.settingsStatePopulated.settings.storage,
            onClearCache = {},
            onAutoMobileChange = {},
            onAutoWifiChange = {},
            onAutoRoamingChange = {}
        )
    }
}

// =============================================================================
// 6. IN-APP UPDATER STATES
// =============================================================================

@PreviewLightDark
@Composable
fun UpdaterHomeBannerPreview() {
    PreviewSurface {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            UpdateAvailableHomeBanner(
                release = PreviewDemoData.sampleRelease,
                onOpenUpdater = {},
                onDismiss = {}
            )
        }
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetCheckingPreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterChecking)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetAvailablePreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterAvailable)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetDownloadingPreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterDownloading)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetReadyToInstallPreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterReadyToInstall)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetNeedsPermissionPreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterNeedsPermission)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetUpToDatePreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterUpToDate)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetNoReleasePreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterNoRelease)
    }
}

@PreviewLightDark
@Composable
fun UpdaterSheetErrorPreview() {
    PreviewSurface {
        UpdaterPreviewHost(PreviewDemoData.updaterError)
    }
}

// =============================================================================
// Shared Preview Hosts
// =============================================================================

@Composable
private fun PreviewSurface(content: @Composable () -> Unit) {
    LavishlyTheme(dynamicColor = false) {
        Surface(color = MaterialTheme.colorScheme.background) {
            content()
        }
    }
}

@Composable
private fun LoginPreviewHost(state: LoginUiState) {
    LoginScreen(
        uiState = state,
        onPhoneNumberChange = {},
        onOpenCountryPicker = {},
        onDismissCountryPicker = {},
        onCountrySearchQueryChange = {},
        onCountrySelected = {},
        onSubmitPhone = {},
        onSwitchToQr = {},
        onRefreshQr = {},
        onSwitchToPhone = {},
        onOtpCodeChange = {},
        onSubmitOtp = {},
        onResendOtp = {},
        onPasswordChange = {},
        onTogglePasswordVisibility = {},
        onSubmitPassword = {},
        onFirstNameChange = {},
        onLastNameChange = {},
        onAvatarColorSelect = {},
        onCompleteRegistration = {},
        onSignOut = {},
        onProceedToChats = {}
    )
}

@Composable
private fun HomePreviewHost(
    uiState: ChatsUiState,
    showUpdateBanner: Boolean = false
) {
    HomeScreen(
        uiState = uiState,
        userDisplayName = PreviewDemoData.USER_NAME,
        userPhoneNumber = PreviewDemoData.USER_PHONE,
        userAvatarColorHex = PreviewDemoData.USER_COLOR,
        isDarkTheme = isSystemInDarkTheme(),
        onToggleDarkTheme = {},
        onTabSelected = {},
        onSearchQueryChange = {},
        onFolderSelected = {},
        onToggleArchived = {},
        onStoryClick = {},
        onDismissStory = {},
        onNextStory = {},
        onStoryReact = {},
        onChatClick = {},
        onChatLongPress = {},
        onDismissChatActions = {},
        onTogglePin = {},
        onToggleMute = {},
        onToggleRead = {},
        onToggleArchive = {},
        onDeleteChat = {},
        onOpenCompose = {},
        onDismissCompose = {},
        onSelectContact = {},
        onOpenSavedMessages = {},
        onOpenDrawerDestination = {},
        onDismissDrawerDestination = {},
        onStatusMessageShown = {},
        onSignOut = {},
        availableUpdate = if (showUpdateBanner) PreviewDemoData.sampleRelease else null,
        settingsContent = {
            SettingsScreen(
                uiState = PreviewDemoData.settingsStatePopulated,
                isDarkTheme = isSystemInDarkTheme(),
                updaterUiState = PreviewDemoData.updaterAvailable,
                onEditProfileClick = {},
                onAppearanceClick = {},
                onNotificationsClick = {},
                onPrivacyClick = {},
                onStorageClick = {},
                onToggleDarkThemeQuick = {},
                onToggleDynamicColorQuick = {},
                onSavedMessagesClick = {},
                onFoldersInfoClick = {},
                onAboutClick = {},
                onSignOut = {}
            )
        }
    )
}

@Composable
private fun ChatDetailPreviewHost(uiState: ChatDetailUiState) {
    val chat = uiState.chat ?: PreviewDemoData.mayaChat
    ChatDetailScreen(
        uiState = uiState,
        chat = chat,
        forwardTargets = PreviewDemoData.activeChats.filter { it.id != chat.id },
        onBack = {},
        onDraftChange = {},
        onToggleEmojiPanel = {},
        onOpenAttachments = {},
        onDismissAttachments = {},
        onSendText = {},
        onSendSilent = {},
        onStartRecording = {},
        onCancelRecording = {},
        onSendRecording = {},
        onClearReplyOrEdit = {},
        onAppendEmoji = {},
        onSendSticker = { _, _ -> },
        onOpenPollCreator = {},
        onDismissPollCreator = {},
        onCreatePoll = { _, _, _ -> },
        onMessageClick = {},
        onMessageLongPress = {},
        onDismissContextMenu = {},
        onSwipeToReply = {},
        onReplyToMessage = {},
        onEditMessage = {},
        onReact = { _, _ -> },
        onPinToggle = {},
        onVotePoll = { _, _ -> },
        onToggleVoicePlay = {},
        onDeleteSingle = {},
        onSelectMessage = {},
        onClearSelection = {},
        onDeleteSelected = {},
        onOpenForward = {},
        onDismissForward = {},
        onForwardToTarget = {},
        onOpenSearch = {},
        onCloseSearch = {},
        onSearchQueryChange = {},
        onPrevSearchMatch = {},
        onNextSearchMatch = {},
        onOpenChatInfo = {},
        onCloseChatInfo = {},
        onToggleMute = {},
        onClearHistory = {},
        onHighlightMessage = {},
        onShowSnackbar = {},
        onClearSnackbar = {}
    )
}

@Composable
private fun UpdaterPreviewHost(uiState: AppUpdaterUiState) {
    AppUpdaterSheetBody(
        uiState = uiState,
        onCheckNow = {},
        onStartDownload = {},
        onCancelDownload = {},
        onInstallApk = {},
        onOpenPermissionSettings = {},
        onSkipVersion = {},
        onClearSkipped = {},
        onToggleAutoCheck = {},
        onOpenGitHub = {}
    )
}
