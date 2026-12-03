package com.soumit.lavishly.preview

import com.soumit.lavishly.data.auth.AuthStep
import com.soumit.lavishly.data.auth.CodeDeliveryType
import com.soumit.lavishly.data.auth.CountryCodes
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.MessageReaction
import com.soumit.lavishly.data.chat.PollOption
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.settings.AppSettingsState
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.data.settings.NotificationPreferences
import com.soumit.lavishly.data.settings.PrivacyPreferences
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.data.settings.UserProfile
import com.soumit.lavishly.data.updater.AppReleaseInfo
import com.soumit.lavishly.data.updater.UpdaterStatus
import com.soumit.lavishly.ui.chat.ChatDetailUiState
import com.soumit.lavishly.ui.chats.ChatsUiState
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.ui.login.LoginUiState
import com.soumit.lavishly.ui.media.MediaGalleryItem
import com.soumit.lavishly.ui.settings.SettingsUiState
import com.soumit.lavishly.ui.updater.AppUpdaterUiState

/**
 * Centralized debug-only demo fixtures used by [LavishlyPreviewCatalog] and
 * [PreviewGalleryActivity]. Never compiled into release builds.
 */
object PreviewDemoData {

    const val USER_NAME = "Soumit Das"
    const val USER_PHONE = "+91 98765 43210"
    const val USER_COLOR = 0xFF006494L
    const val SAMPLE_KEY_HEX =
        "9A4F12C8E03B7D55118A44F90E2B6C7D3A1F8E40B29C6D117E5A3F084C2D9B1E"

    // -------------------------------------------------------------------------
    // Login Fixtures
    // -------------------------------------------------------------------------

    val loginPhoneReady = LoginUiState(
        authStep = AuthStep.PhoneInput,
        selectedCountry = CountryCodes.all[1], // India
        phoneNumber = "98765 43210",
        hasTelegramCredentials = true
    )

    val loginPhoneMissingApiWithError = LoginUiState(
        authStep = AuthStep.PhoneInput,
        selectedCountry = CountryCodes.defaultCountry,
        phoneNumber = "202 555 0143",
        hasTelegramCredentials = false,
        errorMessage = "Telegram API credentials are not configured yet. Tap Connect Telegram API above."
    )

    val loginQrWaiting = LoginUiState(
        authStep = AuthStep.QrCodeWaiting(
            qrTokenUrl = "tg://login?token=lavishly_demo_qr_token_88421a",
            expiresInSeconds = 24
        ),
        qrSecondsRemaining = 24,
        hasTelegramCredentials = true
    )

    val loginOtpActive = LoginUiState(
        authStep = AuthStep.WaitCode(
            phoneNumber = "+91 98765 43210",
            codeLength = 5,
            deliveryType = CodeDeliveryType.TELEGRAM_APP,
            resendTimeoutSeconds = 42
        ),
        otpCode = "482",
        resendSecondsRemaining = 42,
        hasTelegramCredentials = true
    )

    val loginOtpErrorResendReady = LoginUiState(
        authStep = AuthStep.WaitCode(
            phoneNumber = "+1 202 555 0143",
            codeLength = 5,
            deliveryType = CodeDeliveryType.SMS,
            resendTimeoutSeconds = 0
        ),
        otpCode = "12345",
        resendSecondsRemaining = 0,
        errorMessage = "Invalid verification code. Please check your SMS and try again.",
        hasTelegramCredentials = true
    )

    val loginTwoFactorPassword = LoginUiState(
        authStep = AuthStep.WaitPassword(
            phoneNumber = "+91 98765 43210",
            passwordHint = "Favorite studio monitor + year",
            hasRecoveryEmail = true,
            recoveryEmailPattern = "s***t@gmail.com"
        ),
        password = "••••••••",
        hasTelegramCredentials = true
    )

    val loginTwoFactorError = loginTwoFactorPassword.copy(
        errorMessage = "Incorrect 2FA password. Check your hint and retry."
    )

    val loginRegistration = LoginUiState(
        authStep = AuthStep.WaitRegistration(
            phoneNumber = "+91 98765 43210"
        ),
        firstName = "Soumit",
        lastName = "Das",
        selectedAvatarColorHex = 0xFF006B5EL,
        hasTelegramCredentials = true
    )

    val loginAuthenticated = LoginUiState(
        authStep = AuthStep.Authenticated(
            userDisplayName = USER_NAME,
            phoneNumber = USER_PHONE,
            avatarColorHex = USER_COLOR
        ),
        hasTelegramCredentials = true
    )

    // -------------------------------------------------------------------------
    // Contacts, Stories, Chats & Home Fixtures
    // -------------------------------------------------------------------------

    val contacts: List<ContactItem> = listOf(
        ContactItem(
            id = "c_maya",
            name = "Maya Lin",
            statusText = "online",
            phoneNumber = "+1 415 555 0134",
            avatarColorHex = 0xFF006B5EL,
            isOnline = true
        ),
        ContactItem(
            id = "c_elena",
            name = "Elena Vance",
            statusText = "last seen 4m ago",
            phoneNumber = "+44 7911 123456",
            avatarColorHex = 0xFF059669L,
            isOnline = false
        ),
        ContactItem(
            id = "c_rohan",
            name = "Rohan Kapoor",
            statusText = "online",
            phoneNumber = "+91 98111 22334",
            avatarColorHex = 0xFF6750A4L,
            isOnline = true
        ),
        ContactItem(
            id = "c_liam",
            name = "Liam O'Connor",
            statusText = "last seen yesterday",
            phoneNumber = "+1 202 555 0199",
            avatarColorHex = 0xFF984061L,
            isOnline = false
        ),
        ContactItem(
            id = "c_aisha",
            name = "Aisha Rahman",
            statusText = "last seen recently",
            phoneNumber = "+971 50 123 4567",
            avatarColorHex = 0xFF475D92L,
            isOnline = false
        )
    )

    val stories: List<StoryItem> = listOf(
        StoryItem(
            id = "story_own",
            authorName = "Your Story",
            initials = "SD",
            avatarColorHex = USER_COLOR,
            isOwnStory = true,
            hasUnseen = false,
            timestampLabel = "Just now",
            caption = "Shipping Lavishly 1.0.4 with Material 3 Expressive!",
            gradientStartHex = 0xFF006494L,
            gradientEndHex = 0xFF003B5CL
        ),
        StoryItem(
            id = "story_maya",
            authorName = "Maya Lin",
            initials = "ML",
            avatarColorHex = 0xFF006B5EL,
            hasUnseen = true,
            timestampLabel = "18m ago",
            caption = "Morning espresso before polishing the chat bubble springs ☕✨",
            gradientStartHex = 0xFF006B5EL,
            gradientEndHex = 0xFF004B70L
        ),
        StoryItem(
            id = "story_rohan",
            authorName = "Rohan",
            initials = "RK",
            avatarColorHex = 0xFF6750A4L,
            hasUnseen = true,
            timestampLabel = "1h ago",
            caption = "Testing TDLib sync across Wi-Fi & 5G in Bangalore.",
            gradientStartHex = 0xFF6750A4L,
            gradientEndHex = 0xFF381E72L
        ),
        StoryItem(
            id = "story_aisha",
            authorName = "Aisha",
            initials = "AR",
            avatarColorHex = 0xFF984061L,
            hasUnseen = false,
            timestampLabel = "4h ago",
            caption = "Sunset skyline after design review 🌆",
            gradientStartHex = 0xFF984061L,
            gradientEndHex = 0xFF5B1B35L
        )
    )

    val savedMessagesChat = ChatItem(
        id = "chat_saved",
        title = "Saved Messages",
        lastMessage = "Release checklist: verify R8 proguard & APK size",
        timestamp = "11:42",
        isPinned = true,
        chatType = ChatType.SAVED_MESSAGES,
        avatarColorHex = 0xFF006494L,
        lastMessageFromMe = true,
        deliveryStatus = MessageDeliveryStatus.READ
    )

    val secretChat = ChatItem(
        id = "chat_secret_elena",
        title = "Elena Vance",
        lastMessage = "Keys rotated — 15s auto-burn enabled",
        timestamp = "11:30",
        unreadCount = 1,
        isPinned = true,
        chatType = ChatType.SECRET,
        avatarColorHex = 0xFF059669L,
        selfDestructSeconds = 15,
        encryptionKeyHex = SAMPLE_KEY_HEX
    )

    val mayaChat = ChatItem(
        id = "chat_maya",
        title = "Maya Lin",
        lastMessage = "Awesome, let's check the new voice waveform!",
        timestamp = "11:24",
        unreadCount = 3,
        isOnline = true,
        isTyping = true,
        chatType = ChatType.PRIVATE,
        avatarColorHex = 0xFF006B5EL
    )

    val designGroupChat = ChatItem(
        id = "chat_group_design",
        title = "Lavishly Design Lab",
        senderPrefix = "Rohan",
        lastMessage = "Voted for 22dp grouped message corners 🎨",
        timestamp = "10:15",
        unreadCount = 14,
        isMuted = true,
        isVerified = true,
        chatType = ChatType.GROUP,
        avatarColorHex = 0xFF6750A4L
    )

    val androidChannelChat = ChatItem(
        id = "chat_channel_releases",
        title = "Lavishly Releases",
        lastMessage = "Lavishly 1.0.4 is now live on GitHub Releases 🚀",
        timestamp = "Yesterday",
        isVerified = true,
        chatType = ChatType.CHANNEL,
        avatarColorHex = 0xFF475D92L,
        lastMessageFromMe = true,
        deliveryStatus = MessageDeliveryStatus.READ
    )

    val releaseBotChat = ChatItem(
        id = "chat_bot_ci",
        title = "Release CI Bot",
        lastMessage = "/status — assembleRelease passed (0 errors)",
        timestamp = "Tue",
        chatType = ChatType.BOT,
        avatarColorHex = 0xFF984061L,
        lastMessageFromMe = true,
        deliveryStatus = MessageDeliveryStatus.SENT
    )

    val archivedGroupChat = ChatItem(
        id = "chat_archived_1",
        title = "Hackathon 2025 Alumni",
        senderPrefix = "Liam",
        lastMessage = "Photos uploaded to the shared folder!",
        timestamp = "Nov 18",
        isMuted = true,
        isArchived = true,
        chatType = ChatType.GROUP,
        avatarColorHex = 0xFF5D5F5FL
    )

    val archivedPrivateChat = ChatItem(
        id = "chat_archived_2",
        title = "Courier Updates",
        lastMessage = "Package delivered at reception.",
        timestamp = "Nov 10",
        isArchived = true,
        chatType = ChatType.BOT,
        avatarColorHex = 0xFF3F6374L
    )

    val allChats: List<ChatItem> = listOf(
        savedMessagesChat,
        secretChat,
        mayaChat,
        designGroupChat,
        androidChannelChat,
        releaseBotChat,
        archivedGroupChat,
        archivedPrivateChat
    )

    val activeChats: List<ChatItem> = allChats.filter { !it.isArchived }
    val archivedChats: List<ChatItem> = allChats.filter { it.isArchived }

    val homePopulated = ChatsUiState(
        selectedTab = HomeTab.CHATS,
        selectedFolder = ChatFolder.ALL,
        allChats = allChats,
        visibleChats = activeChats,
        archivedChats = archivedChats,
        stories = stories,
        contacts = contacts,
        folderCounts = mapOf(
            ChatFolder.ALL to 3,
            ChatFolder.UNREAD to 3,
            ChatFolder.PERSONAL to 2,
            ChatFolder.GROUPS to 1,
            ChatFolder.CHANNELS to 0,
            ChatFolder.BOTS to 0
        ),
        totalUnreadCount = 18
    )

    val homeArchivedExpanded = homePopulated.copy(
        isArchivedExpanded = true
    )

    val homeSearchFiltered = homePopulated.copy(
        searchQuery = "Maya",
        visibleChats = activeChats.filter { it.id == mayaChat.id }
    )

    val homeEmpty = homePopulated.copy(
        searchQuery = "nonexistent query",
        visibleChats = emptyList(),
        archivedChats = emptyList()
    )

    // -------------------------------------------------------------------------
    // Chat Detail & Secret Chat Fixtures
    // -------------------------------------------------------------------------

    private val waveformSample = listOf(
        0.22f, 0.45f, 0.78f, 0.62f, 0.90f, 0.55f, 0.34f, 0.68f, 0.84f, 0.42f,
        0.30f, 0.72f, 0.95f, 0.60f, 0.48f, 0.80f, 0.52f, 0.36f, 0.65f, 0.28f
    )

    val standardMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "m1",
            chatId = mayaChat.id,
            senderName = "Maya Lin",
            senderColorHex = mayaChat.avatarColorHex,
            isFromMe = false,
            timestamp = "18:10",
            dateGroup = "Yesterday",
            content = MessageContent.Text("Hey Soumit! Did you get a chance to test the Material 3 theme tokens?"),
            reactions = listOf(MessageReaction("❤️", 1, true))
        ),
        ChatMessage(
            id = "m2",
            chatId = mayaChat.id,
            senderName = "You",
            senderColorHex = USER_COLOR,
            isFromMe = true,
            timestamp = "18:14",
            dateGroup = "Yesterday",
            content = MessageContent.Text("Yes! Dynamic colors adapt smoothly on Android 12+ and dark surfaces look crisp."),
            deliveryStatus = MessageDeliveryStatus.READ,
            isEdited = true,
            isPinned = true,
            replyTo = ReplyPreview(
                messageId = "m1",
                senderName = "Maya Lin",
                snippet = "Hey Soumit! Did you get a chance to test the Material 3 theme tokens?"
            )
        ),
        ChatMessage(
            id = "m3",
            chatId = mayaChat.id,
            senderName = "Maya Lin",
            senderColorHex = mayaChat.avatarColorHex,
            isFromMe = false,
            timestamp = "10:48",
            dateGroup = "Today",
            content = MessageContent.Photo(
                title = "Compose Preview Gallery",
                caption = "All screens side-by-side with Light & Dark tokens!",
                gradientStartHex = 0xFF006B5EL,
                gradientEndHex = 0xFF004B70L
            ),
            reactions = listOf(
                MessageReaction("🔥", 2, true),
                MessageReaction("👍", 1, false)
            )
        ),
        ChatMessage(
            id = "m4",
            chatId = mayaChat.id,
            senderName = "Maya Lin",
            senderColorHex = mayaChat.avatarColorHex,
            isFromMe = false,
            timestamp = "10:52",
            dateGroup = "Today",
            content = MessageContent.VoiceNote(
                durationSeconds = 18,
                waveform = waveformSample
            )
        ),
        ChatMessage(
            id = "m5",
            chatId = mayaChat.id,
            senderName = "You",
            senderColorHex = USER_COLOR,
            isFromMe = true,
            timestamp = "11:02",
            dateGroup = "Today",
            content = MessageContent.Document(
                fileName = "Lavishly_Design_Spec_v2.pdf",
                fileSize = "2.4 MB",
                mimeLabel = "PDF"
            ),
            deliveryStatus = MessageDeliveryStatus.READ
        ),
        ChatMessage(
            id = "m6",
            chatId = mayaChat.id,
            senderName = "Maya Lin",
            senderColorHex = mayaChat.avatarColorHex,
            isFromMe = false,
            timestamp = "11:10",
            dateGroup = "Today",
            content = MessageContent.Poll(
                question = "Which bubble corner radius feels best?",
                options = listOf(
                    PollOption("opt1", "18 dp (Balanced)", 4),
                    PollOption("opt2", "22 dp (Expressive)", 11),
                    PollOption("opt3", "26 dp (Extra Pill)", 3)
                ),
                isAnonymous = true,
                selectedOptionId = "opt2"
            )
        ),
        ChatMessage(
            id = "m7",
            chatId = mayaChat.id,
            senderName = "You",
            senderColorHex = USER_COLOR,
            isFromMe = true,
            timestamp = "11:18",
            dateGroup = "Today",
            forwardedFrom = "Lavishly Design Lab",
            content = MessageContent.Location(
                placeName = "Indiranagar Coffee Collective",
                address = "100 Feet Rd, Bengaluru"
            ),
            deliveryStatus = MessageDeliveryStatus.SENT
        )
    )

    val chatDetailRich = ChatDetailUiState(
        chat = mayaChat,
        messages = standardMessages,
        pinnedMessage = standardMessages[1],
        draftText = "Shipping the build right now!",
        playingVoiceMessageId = "m4",
        playingVoiceProgress = 0.42f
    )

    val chatDetailTypingAndSearch = ChatDetailUiState(
        chat = mayaChat,
        messages = standardMessages,
        pinnedMessage = standardMessages[1],
        isPartnerTyping = true,
        isSearchOpen = true,
        searchQuery = "Material",
        searchMatchIds = listOf("m1", "m2"),
        currentSearchMatchIndex = 0,
        highlightedMessageId = "m1"
    )

    val chatDetailMultiSelect = ChatDetailUiState(
        chat = mayaChat,
        messages = standardMessages,
        selectedMessageIds = setOf("m2", "m4")
    )

    val chatDetailEmojiAndRecording = ChatDetailUiState(
        chat = mayaChat,
        messages = standardMessages.takeLast(3),
        isEmojiPanelOpen = true,
        isRecordingVoice = true,
        recordingSeconds = 12
    )

    val chatDetailEmpty = ChatDetailUiState(
        chat = mayaChat.copy(isTyping = false),
        messages = emptyList()
    )

    private const val FIXED_PREVIEW_NOW_MS = 1_760_000_000_000L

    val secretMessages: List<ChatMessage> = listOf(
        ChatMessage(
            id = "sm1",
            chatId = secretChat.id,
            senderName = "Elena Vance",
            senderColorHex = secretChat.avatarColorHex,
            isFromMe = false,
            timestamp = "11:28",
            dateGroup = "Today",
            content = MessageContent.Text("Device-only key fingerprint verified. Ready for the rollout notes."),
            selfDestructDurationSeconds = 15,
            destructAtEpochMillis = FIXED_PREVIEW_NOW_MS + 14_000L
        ),
        ChatMessage(
            id = "sm2",
            chatId = secretChat.id,
            senderName = "You",
            senderColorHex = USER_COLOR,
            isFromMe = true,
            timestamp = "11:29",
            dateGroup = "Today",
            content = MessageContent.Text("Confirmed — FLAG_SECURE is active so screenshots and forwarding are blocked."),
            deliveryStatus = MessageDeliveryStatus.READ,
            selfDestructDurationSeconds = 15,
            destructAtEpochMillis = FIXED_PREVIEW_NOW_MS + 9_000L
        ),
        ChatMessage(
            id = "sm3",
            chatId = secretChat.id,
            senderName = "Elena Vance",
            senderColorHex = secretChat.avatarColorHex,
            isFromMe = false,
            timestamp = "11:30",
            dateGroup = "Today",
            content = MessageContent.Photo(
                title = "Hardware Key QR",
                caption = "Auto-destructs in 5s",
                gradientStartHex = 0xFF059669L,
                gradientEndHex = 0xFF064E3BL
            ),
            selfDestructDurationSeconds = 5,
            destructAtEpochMillis = FIXED_PREVIEW_NOW_MS + 4_000L
        )
    )

    val chatDetailSecret = ChatDetailUiState(
        chat = secretChat,
        messages = secretMessages,
        nowEpochMillis = FIXED_PREVIEW_NOW_MS,
        screenshotAlertBanner = "Screenshot attempt blocked by FLAG_SECURE"
    )

    // -------------------------------------------------------------------------
    // Media Viewer Fixtures
    // -------------------------------------------------------------------------

    val mediaGalleryItems: List<MediaGalleryItem> = listOf(
        MediaGalleryItem(
            message = standardMessages[2],
            photo = standardMessages[2].content as MessageContent.Photo
        ),
        MediaGalleryItem(
            message = standardMessages[2].copy(
                id = "media_2",
                senderName = "Rohan Kapoor",
                timestamp = "11:15"
            ),
            photo = MessageContent.Photo(
                title = "Dynamic Color Tokens",
                caption = "Tonal surface elevation palette across dark & light modes",
                gradientStartHex = 0xFF6750A4L,
                gradientEndHex = 0xFF381E72L
            )
        ),
        MediaGalleryItem(
            message = standardMessages[2].copy(
                id = "media_3",
                senderName = "You",
                isFromMe = true,
                timestamp = "11:22"
            ),
            photo = MessageContent.Photo(
                title = "Secret Chat Emerald Guard",
                caption = "Identicon 16x16 key verification sheet",
                gradientStartHex = 0xFF059669L,
                gradientEndHex = 0xFF0F172AL
            )
        )
    )

    // -------------------------------------------------------------------------
    // Settings Fixtures
    // -------------------------------------------------------------------------

    val settingsStatePopulated = SettingsUiState(
        settings = AppSettingsState(
            profile = UserProfile(
                displayName = USER_NAME,
                username = "soumit_dev",
                phoneNumber = USER_PHONE,
                bio = "Building Lavishly — Material You Telegram client on Android.",
                avatarColorHex = USER_COLOR
            ),
            appearance = AppearancePreferences(
                themeMode = ThemeMode.SYSTEM,
                dynamicColor = true,
                messageFontSizeSp = 16,
                bubbleCornerRadiusDp = 22
            ),
            notifications = NotificationPreferences(
                privateChats = true,
                groupChats = true,
                channels = false,
                inAppSounds = true,
                vibrate = true,
                messagePreview = true
            ),
            privacy = PrivacyPreferences(
                passcodeLockEnabled = true,
                passcodePin = "1234",
                biometricUnlockEnabled = true
            ),
            storage = StoragePreferences(
                appCacheBytes = 18_400_000L,
                tdlibMediaBytes = 64_200_000L,
                autoDownloadMobile = false,
                autoDownloadWifi = true,
                autoDownloadRoaming = false
            )
        )
    )

    // -------------------------------------------------------------------------
    // App Updater Fixtures
    // -------------------------------------------------------------------------

    val sampleRelease = AppReleaseInfo(
        tagName = "1.0.4",
        versionName = "1.0.4",
        releaseTitle = "Lavishly 1.0.4",
        changelog = """
            ## What's Fixed & Improved
            - Added single-page Preview Catalog & Lavishly Previews debug launcher
            - Refined GitHub Release body notes so tags display clean changelogs
            - Hardened TDLib startup and removed demo placeholders from release builds
        """.trimIndent(),
        publishedAt = "2026-12-03",
        apkDownloadUrl = "https://github.com/IamSoumitDas/Lavishly/releases/download/1.0.4/Lavishly-1.0.4.apk",
        apkFileName = "Lavishly-1.0.4.apk",
        apkSizeBytes = 78_800_000L
    )

    val updaterChecking = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.Checking,
        lastCheckedLabel = "Today, 11:40"
    )

    val updaterAvailable = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.UpdateAvailable(sampleRelease),
        lastCheckedLabel = "Today, 11:42"
    )

    val updaterDownloading = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.Downloading(
            release = sampleRelease,
            progress = 0.64f,
            downloadedBytes = 50_432_000L,
            totalBytes = 78_800_000L
        ),
        lastCheckedLabel = "Today, 11:43"
    )

    val updaterReadyToInstall = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.ReadyToInstall(
            release = sampleRelease,
            apkFile = null,
            needsInstallPermission = false
        ),
        lastCheckedLabel = "Today, 11:44"
    )

    val updaterNeedsPermission = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.ReadyToInstall(
            release = sampleRelease,
            apkFile = null,
            needsInstallPermission = true
        ),
        lastCheckedLabel = "Today, 11:44"
    )

    val updaterUpToDate = AppUpdaterUiState(
        currentVersion = "1.0.4",
        status = UpdaterStatus.UpToDate(
            currentVersion = "1.0.4",
            checkedAtLabel = "Just now"
        ),
        lastCheckedLabel = "Just now"
    )

    val updaterNoRelease = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.NoReleasePublished(
            message = "No GitHub releases have been published yet for IamSoumitDas/Lavishly."
        ),
        lastCheckedLabel = "Today, 11:38"
    )

    val updaterError = AppUpdaterUiState(
        currentVersion = "1.0.3",
        status = UpdaterStatus.Error(
            message = "Network timeout while contacting api.github.com. Please check your connection."
        ),
        lastCheckedLabel = "Today, 11:39"
    )
}
