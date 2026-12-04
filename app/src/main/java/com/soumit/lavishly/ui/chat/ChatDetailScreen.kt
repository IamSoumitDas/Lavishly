package com.soumit.lavishly.ui.chat

import android.Manifest
import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.content.pm.PackageManager
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import android.view.WindowManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EnhancedEncryption
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.GifItem
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.StickerItem
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.telegram.TelegramBackgroundItem
import com.soumit.lavishly.data.telegram.TelegramBackgroundKind
import com.soumit.lavishly.ui.chat.components.AttachmentPickerSheet
import com.soumit.lavishly.ui.chat.components.ChannelReadOnlyBar
import com.soumit.lavishly.ui.chat.components.ChatProfileInfoSheet
import com.soumit.lavishly.ui.chat.components.CreatePollDialog
import com.soumit.lavishly.ui.chat.components.DateGroupHeader
import com.soumit.lavishly.ui.chat.components.DeleteMessageConfirmDialog
import com.soumit.lavishly.ui.chat.components.ExpressiveFloatingComposer
import com.soumit.lavishly.ui.chat.components.ExpressiveMessageRow
import com.soumit.lavishly.ui.chat.components.ForwardMessageSheet
import com.soumit.lavishly.ui.chat.components.MediaAlbumBubbleRow
import com.soumit.lavishly.ui.chat.components.MediaCaptionPreviewDialog
import com.soumit.lavishly.ui.chat.components.MessageContextActionsSheet
import com.soumit.lavishly.ui.chat.components.ScheduleMessageSheet
import com.soumit.lavishly.ui.chat.components.ScheduledMessagesQueueSheet
import com.soumit.lavishly.ui.chat.components.ShareContactSheet
import com.soumit.lavishly.ui.chat.components.ShareLocationDialog
import com.soumit.lavishly.ui.chat.components.UnreadMessagesDivider
import com.soumit.lavishly.ui.chat.components.VideoNoteRecorderOverlay
import com.soumit.lavishly.ui.components.AnimatedMotionBlurSubtitle
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.TelegramBackgroundLayer
import com.soumit.lavishly.ui.components.expressiveLiquidGlass
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.rememberHapticOnClick
import com.soumit.lavishly.ui.media.MediaGalleryItem
import com.soumit.lavishly.ui.media.MediaViewerScreen
import com.soumit.lavishly.ui.secret.EncryptionKeyIdenticonSheet
import com.soumit.lavishly.ui.secret.SecretChatSecurityBanner
import com.soumit.lavishly.ui.secret.SecretEmerald
import com.soumit.lavishly.ui.secret.SelfDestructTimerSheet
import com.soumit.lavishly.ui.secret.defaultKeyHexForChat
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ChatWallpaperCanvas
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import top.ltfan.m3x.backdrop.BackdropHost
import top.ltfan.m3x.backdrop.captureBackdrop
import top.ltfan.m3x.backdrop.rememberBackdropLayer
import java.io.File
import java.io.FileOutputStream

@Composable
fun ChatDetailRoute(
    chat: ChatItem,
    allChats: List<ChatItem>,
    onBack: () -> Unit,
    onToggleMuteChat: (String) -> Unit,
    onChatSummaryUpdated: (String, String, String, Boolean, MessageDeliveryStatus) -> Unit,
    onSelfDestructTimerChanged: (String, Int) -> Unit = { _, _ -> },
    messageFontSizeSp: Int = 16,
    bubbleCornerRadiusDp: Int = 22,
    appearance: AppearancePreferences = AppearancePreferences(
        messageFontSizeSp = messageFontSizeSp,
        bubbleCornerRadiusDp = bubbleCornerRadiusDp
    ),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    telegramBackground: TelegramBackgroundItem? = null,
    viewModel: ChatDetailViewModel = viewModel(),
    onSuppressNextBackgroundLock: () -> Unit = {},
    onStartCall: (ChatItem, Boolean) -> Unit = { _, _ -> },
    contacts: List<ContactItem> = emptyList()
) {
    LaunchedEffect(chat.id) {
        viewModel.bindChat(chat, onChatSummaryUpdated, onSelfDestructTimerChanged)
    }
    LaunchedEffect(chat) {
        viewModel.updateActiveChatMeta(chat)
    }

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    ChatDetailScreen(
        uiState = uiState,
        chat = uiState.chat ?: chat,
        forwardTargets = allChats.filter { it.id != chat.id },
        contacts = contacts,
        messageFontSizeSp = messageFontSizeSp,
        bubbleCornerRadiusDp = bubbleCornerRadiusDp,
        appearance = appearance,
        isDarkTheme = isDarkTheme,
        telegramBackground = telegramBackground,
        onBack = {
            when {
                uiState.isRecordingVideoNote -> viewModel.cancelVideoNoteRecorder()
                uiState.viewingMediaMessageId != null -> viewModel.closeMediaViewer()
                uiState.isMultiSelectMode -> viewModel.clearSelection()
                uiState.isSearchOpen -> viewModel.closeSearch()
                uiState.isEmojiPanelOpen -> viewModel.closeEmojiPanel()
                else -> onBack()
            }
        },
        onDraftChange = viewModel::onDraftChanged,
        onToggleEmojiPanel = viewModel::toggleEmojiPanel,
        onOpenAttachments = viewModel::openAttachmentSheet,
        onDismissAttachments = viewModel::dismissAttachmentSheet,
        onSendText = { viewModel.sendCurrentDraft(isSilent = false) },
        onSendSilent = { viewModel.sendCurrentDraft(isSilent = true) },
        onStartRecording = viewModel::startVoiceRecording,
        onCancelRecording = viewModel::cancelVoiceRecording,
        onSendRecording = viewModel::sendVoiceRecording,
        onClearReplyOrEdit = viewModel::clearReplyOrEdit,
        onAppendEmoji = viewModel::appendEmojiToDraft,
        onSendSticker = viewModel::sendSticker,
        onOpenPollCreator = viewModel::openPollCreator,
        onDismissPollCreator = viewModel::dismissPollCreator,
        onCreatePoll = viewModel::createAndSendPoll,
        onMessageClick = { msg ->
            if (uiState.isMultiSelectMode) {
                viewModel.toggleMessageSelection(msg.id)
            } else {
                viewModel.openContextMenu(msg)
            }
        },
        onMessageLongPress = viewModel::openContextMenu,
        onDismissContextMenu = viewModel::dismissContextMenu,
        onSwipeToReply = viewModel::startReplyingTo,
        onReplyToMessage = viewModel::startReplyingTo,
        onEditMessage = viewModel::startEditing,
        onReact = viewModel::toggleReaction,
        onPinToggle = viewModel::togglePinMessage,
        onVotePoll = viewModel::votePoll,
        onToggleVoicePlay = viewModel::toggleVoicePlayback,
        onDeleteSingle = viewModel::requestDeleteSingle,
        onSelectMessage = { viewModel.toggleMessageSelection(it.id) },
        onClearSelection = viewModel::clearSelection,
        onDeleteSelected = viewModel::requestDeleteSelected,
        onOpenForward = viewModel::openForwardPicker,
        onDismissForward = viewModel::dismissForwardPicker,
        onForwardToTarget = viewModel::forwardMessageTo,
        onOpenSearch = viewModel::openSearch,
        onCloseSearch = viewModel::closeSearch,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onPrevSearchMatch = viewModel::previousSearchMatch,
        onNextSearchMatch = viewModel::nextSearchMatch,
        onOpenChatInfo = viewModel::openChatInfo,
        onCloseChatInfo = viewModel::closeChatInfo,
        onToggleMute = { onToggleMuteChat(chat.id) },
        onClearHistory = viewModel::clearHistory,
        onHighlightMessage = viewModel::highlightMessage,
        onOpenMediaViewer = viewModel::openMediaViewer,
        onCloseMediaViewer = viewModel::closeMediaViewer,
        onOpenSelfDestructPicker = viewModel::openSelfDestructPicker,
        onDismissSelfDestructPicker = viewModel::dismissSelfDestructPicker,
        onSelectSelfDestructTimer = viewModel::setSelfDestructTimer,
        onOpenEncryptionKeySheet = viewModel::openEncryptionKeySheet,
        onDismissEncryptionKeySheet = viewModel::dismissEncryptionKeySheet,
        onDismissScreenshotAlert = viewModel::dismissScreenshotAlert,
        onShowSnackbar = viewModel::showSnackbar,
        onClearSnackbar = viewModel::clearSnackbar,
        onLoadOlderMessages = viewModel::loadOlderMessages,
        onSendPhoto = { path, title -> viewModel.stagePickedMedia(path, title, isVideo = false) },
        onSendDocument = viewModel::sendPickedDocument,
        onSuppressNextBackgroundLock = onSuppressNextBackgroundLock,
        onStartVoiceCall = { onStartCall(uiState.chat ?: chat, false) },
        onStartVideoCall = { onStartCall(uiState.chat ?: chat, true) },
        onToggleRecordMode = viewModel::toggleComposerRecordMode,
        onStartVideoNoteRecording = viewModel::openVideoNoteRecorder,
        onCancelVideoNoteRecording = viewModel::cancelVideoNoteRecorder,
        onSendVideoNote = viewModel::sendRecordedVideoNote,
        onToggleVideoNotePlay = viewModel::toggleVideoNotePlayback,
        onOpenSchedulePicker = viewModel::openSchedulePicker,
        onDismissSchedulePicker = viewModel::dismissSchedulePicker,
        onConfirmSchedule = viewModel::scheduleCurrentDraft,
        onOpenScheduledQueue = viewModel::openScheduledQueueSheet,
        onDismissScheduledQueue = viewModel::dismissScheduledQueueSheet,
        onSendScheduledNow = viewModel::sendScheduledNow,
        onDeleteScheduled = viewModel::deleteScheduledMessage,
        onClearUnreadBadge = viewModel::clearUnreadBadge,
        onStagePickedMedia = viewModel::stagePickedMedia,
        onDismissPendingMedia = viewModel::dismissPendingMedia,
        onConfirmSendPendingMedia = viewModel::confirmSendPendingMedia,
        onChoosingStickerTab = viewModel::onChoosingStickerTab,
        onSendStickerItem = viewModel::sendStickerItem,
        onSendGifItem = viewModel::sendGifItem,
        onSendAudio = viewModel::sendPickedAudio,
        onSendLocation = viewModel::sendSharedLocation,
        onSendContact = viewModel::sendSharedContact,
        onDownloadMedia = viewModel::downloadMedia,
        onMentionOrHashtagClick = viewModel::searchMentionOrHashtag,
        onDismissDeleteConfirmation = viewModel::dismissDeleteConfirmation,
        onConfirmDeleteMessages = viewModel::confirmDeleteMessages
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatDetailScreen(
    uiState: ChatDetailUiState,
    chat: ChatItem,
    forwardTargets: List<ChatItem>,
    onBack: () -> Unit,
    onDraftChange: (String) -> Unit,
    onToggleEmojiPanel: () -> Unit,
    onOpenAttachments: () -> Unit,
    onDismissAttachments: () -> Unit,
    onSendText: () -> Unit,
    onSendSilent: () -> Unit,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit,
    onClearReplyOrEdit: () -> Unit,
    onAppendEmoji: (String) -> Unit,
    onSendSticker: (String, String) -> Unit,
    onOpenPollCreator: () -> Unit,
    onDismissPollCreator: () -> Unit,
    onCreatePoll: (String, List<String>, Boolean) -> Unit,
    onMessageClick: (ChatMessage) -> Unit,
    onMessageLongPress: (ChatMessage) -> Unit,
    onDismissContextMenu: () -> Unit,
    onSwipeToReply: (ChatMessage) -> Unit,
    onReplyToMessage: (ChatMessage) -> Unit,
    onEditMessage: (ChatMessage) -> Unit,
    onReact: (String, String) -> Unit,
    onPinToggle: (String) -> Unit,
    onVotePoll: (String, String) -> Unit,
    onToggleVoicePlay: (ChatMessage) -> Unit,
    onDeleteSingle: (String) -> Unit,
    onSelectMessage: (ChatMessage) -> Unit,
    onClearSelection: () -> Unit,
    onDeleteSelected: () -> Unit,
    onOpenForward: (ChatMessage) -> Unit,
    onDismissForward: () -> Unit,
    onForwardToTarget: (ChatItem) -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onPrevSearchMatch: () -> Unit,
    onNextSearchMatch: () -> Unit,
    onOpenChatInfo: () -> Unit,
    onCloseChatInfo: () -> Unit,
    onToggleMute: () -> Unit,
    onClearHistory: () -> Unit,
    onHighlightMessage: (String) -> Unit,
    onOpenMediaViewer: (String) -> Unit = {},
    onCloseMediaViewer: () -> Unit = {},
    onOpenSelfDestructPicker: () -> Unit = {},
    onDismissSelfDestructPicker: () -> Unit = {},
    onSelectSelfDestructTimer: (Int) -> Unit = {},
    onOpenEncryptionKeySheet: () -> Unit = {},
    onDismissEncryptionKeySheet: () -> Unit = {},
    onDismissScreenshotAlert: () -> Unit = {},
    onShowSnackbar: (String) -> Unit,
    onClearSnackbar: () -> Unit,
    messageFontSizeSp: Int = 16,
    bubbleCornerRadiusDp: Int = 22,
    appearance: AppearancePreferences = AppearancePreferences(
        messageFontSizeSp = messageFontSizeSp,
        bubbleCornerRadiusDp = bubbleCornerRadiusDp
    ),
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    telegramBackground: TelegramBackgroundItem? = null,
    onLoadOlderMessages: () -> Unit = {},
    onSendPhoto: (localPath: String, title: String) -> Unit = { _, _ -> },
    onSendDocument: (localPath: String, fileName: String, fileSize: String, mimeLabel: String) -> Unit = { _, _, _, _ -> },
    onSuppressNextBackgroundLock: () -> Unit = {},
    onStartVoiceCall: () -> Unit = {},
    onStartVideoCall: () -> Unit = {},
    onToggleRecordMode: () -> Unit = {},
    onStartVideoNoteRecording: () -> Unit = {},
    onCancelVideoNoteRecording: () -> Unit = {},
    onSendVideoNote: (videoPath: String, thumbnailPath: String?, durationSeconds: Int) -> Unit = { _, _, _ -> },
    onToggleVideoNotePlay: (String) -> Unit = {},
    onOpenSchedulePicker: () -> Unit = {},
    onDismissSchedulePicker: () -> Unit = {},
    onConfirmSchedule: (Long?, Boolean) -> Unit = { _, _ -> },
    onOpenScheduledQueue: () -> Unit = {},
    onDismissScheduledQueue: () -> Unit = {},
    onSendScheduledNow: (String) -> Unit = {},
    onDeleteScheduled: (String) -> Unit = {},
    onClearUnreadBadge: () -> Unit = {},
    contacts: List<ContactItem> = emptyList(),
    onStagePickedMedia: (localPath: String, title: String, isVideo: Boolean, durationSeconds: Int) -> Unit = { path, title, isVideo, _ ->
        if (!isVideo) onSendPhoto(path, title)
    },
    onDismissPendingMedia: () -> Unit = {},
    onConfirmSendPendingMedia: (String) -> Unit = {},
    onChoosingStickerTab: (Boolean) -> Unit = {},
    onSendStickerItem: (StickerItem) -> Unit = {},
    onSendGifItem: (GifItem) -> Unit = {},
    onSendAudio: (localPath: String, title: String, performer: String, durationSeconds: Int, fileSize: String) -> Unit = { _, _, _, _, _ -> },
    onSendLocation: (placeName: String, address: String, latitude: Double?, longitude: Double?) -> Unit = { _, _, _, _ -> },
    onSendContact: (name: String, phoneNumber: String) -> Unit = { _, _ -> },
    onDownloadMedia: (String) -> Unit = {},
    onMentionOrHashtagClick: (String) -> Unit = {},
    onDismissDeleteConfirmation: () -> Unit = {},
    onConfirmDeleteMessages: (Boolean) -> Unit = {}
) {
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    @Suppress("DEPRECATION")
    val clipboardManager = LocalClipboardManager.current
    val context = LocalContext.current
    var pendingCameraPhotoFile by remember { mutableStateOf<File?>(null) }
    var pendingCallIsVideo by remember { mutableStateOf<Boolean?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showContactSheet by remember { mutableStateOf(false) }

    val takePictureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val file = pendingCameraPhotoFile
        pendingCameraPhotoFile = null
        if (success && file != null && file.exists() && file.length() > 0L) {
            onSendPhoto(file.absolutePath, "Camera Photo")
        } else {
            file?.delete()
        }
    }

    fun launchSystemCameraCapture() {
        runCatching {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val photoFile = File(dir, "cam_${System.currentTimeMillis()}.jpg")
            pendingCameraPhotoFile = photoFile
            val uri = FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
            onSuppressNextBackgroundLock()
            takePictureLauncher.launch(uri)
        }.onFailure {
            pendingCameraPhotoFile?.delete()
            pendingCameraPhotoFile = null
            onShowSnackbar("Unable to launch camera")
        }
    }

    val cameraPermissionForPhotoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            launchSystemCameraCapture()
        } else {
            onShowSnackbar("Camera permission is needed to take photos")
        }
    }

    val handleCameraPhotoClick = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.CAMERA
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            launchSystemCameraCapture()
        } else {
            onSuppressNextBackgroundLock()
            cameraPermissionForPhotoLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    val videoNotePermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val camOk = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (camOk && micOk) {
            onStartVideoNoteRecording()
        } else {
            onShowSnackbar("Camera and Microphone permissions are needed for video messages")
        }
    }

    val handleStartVideoNoteRecording = {
        val camOk = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (camOk && micOk) {
            onStartVideoNoteRecording()
        } else {
            onSuppressNextBackgroundLock()
            videoNotePermissionsLauncher.launch(
                arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
            )
        }
    }

    val callPermissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        val isVideo = pendingCallIsVideo ?: false
        pendingCallIsVideo = null
        val micOk = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camOk = !isVideo || results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (micOk && camOk) {
            if (isVideo) onStartVideoCall() else onStartVoiceCall()
        } else {
            onShowSnackbar("Microphone${if (isVideo) " & Camera" else ""} permission required for calls")
        }
    }

    fun handleStartCall(isVideo: Boolean) {
        val micOk = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        val camOk = !isVideo || ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (micOk && camOk) {
            if (isVideo) onStartVideoCall() else onStartVoiceCall()
        } else {
            pendingCallIsVideo = isVideo
            onSuppressNextBackgroundLock()
            val needed = if (isVideo) {
                arrayOf(Manifest.permission.RECORD_AUDIO, Manifest.permission.CAMERA)
            } else {
                arrayOf(Manifest.permission.RECORD_AUDIO)
            }
            callPermissionsLauncher.launch(needed)
        }
    }

    val displayEntries = remember(uiState.messages) {
        groupMessagesForDisplay(uiState.messages)
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val copied = copyUriToCache(context, uri, "picked_media", "photo_${System.currentTimeMillis()}.jpg")
            if (copied != null) {
                onSendPhoto(copied.file.absolutePath, copied.displayName.substringBeforeLast("."))
            } else {
                onShowSnackbar("Could not read selected photo")
            }
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val copied = copyUriToCache(context, uri, "picked_media", "video_${System.currentTimeMillis()}.mp4")
            if (copied != null) {
                val durationSec = extractMediaDurationSeconds(copied.file.absolutePath)
                onStagePickedMedia(
                    copied.file.absolutePath,
                    copied.displayName.substringBeforeLast("."),
                    true,
                    durationSec
                )
            } else {
                onShowSnackbar("Could not read selected video")
            }
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val copied = copyUriToCache(context, uri, "picked_media", "audio_${System.currentTimeMillis()}.mp3")
            if (copied != null) {
                val meta = extractAudioMetadata(
                    filePath = copied.file.absolutePath,
                    fallbackTitle = copied.displayName.substringBeforeLast(".")
                )
                onSendAudio(
                    copied.file.absolutePath,
                    meta.title,
                    meta.artist,
                    meta.durationSeconds,
                    StoragePreferences.formatBytes(copied.sizeBytes)
                )
            } else {
                onShowSnackbar("Could not read selected audio file")
            }
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            val copied = copyUriToCache(context, uri, "picked_docs", "document_${System.currentTimeMillis()}")
            if (copied != null) {
                val ext = copied.displayName.substringAfterLast(".", "").uppercase()
                val mimeLabel = ext.ifBlank {
                    context.contentResolver.getType(uri)?.substringAfterLast("/")?.uppercase() ?: "FILE"
                }
                onSendDocument(
                    copied.file.absolutePath,
                    copied.displayName,
                    StoragePreferences.formatBytes(copied.sizeBytes),
                    mimeLabel
                )
            } else {
                onShowSnackbar("Could not read selected document")
            }
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            onStartRecording()
        } else {
            onShowSnackbar("Microphone permission is needed to record voice notes")
        }
    }

    val handleStartRecording = {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (granted) {
            onStartRecording()
        } else {
            onSuppressNextBackgroundLock()
            recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
        }
    }

    fun openDocumentFile(msg: ChatMessage) {
        val doc = msg.content as? MessageContent.Document ?: return
        val file = doc.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
        if (file == null) {
            onDownloadMedia(msg.id)
            return
        }
        runCatching {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            val mime = context.contentResolver.getType(uri) ?: "*/*"
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mime)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            onSuppressNextBackgroundLock()
            context.startActivity(Intent.createChooser(intent, doc.fileName))
        }.onFailure {
            onShowSnackbar("No app found to open ${doc.fileName}")
        }
    }

    fun openLocationInMaps(location: MessageContent.Location) {
        val geoUri = if (location.latitude != null && location.longitude != null) {
            val label = Uri.encode(location.placeName)
            Uri.parse("geo:${location.latitude},${location.longitude}?q=${location.latitude},${location.longitude}($label)")
        } else {
            val query = Uri.encode("${location.placeName} ${location.address}".trim())
            Uri.parse("geo:0,0?q=$query")
        }
        runCatching {
            onSuppressNextBackgroundLock()
            context.startActivity(Intent(Intent.ACTION_VIEW, geoUri))
        }.onFailure {
            onShowSnackbar("No maps app installed")
        }
    }

    fun dialContactPhone(contact: MessageContent.Contact) {
        if (contact.phoneNumber.isBlank()) {
            onShowSnackbar("${contact.name} has no phone number")
            return
        }
        runCatching {
            onSuppressNextBackgroundLock()
            context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(contact.phoneNumber)}")))
        }.onFailure {
            onShowSnackbar("Unable to open phone dialer")
        }
    }

    DisposableEffect(chat.chatType) {
        val window = context.findActivity()?.window
        if (chat.chatType == ChatType.SECRET) {
            window?.addFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
        onDispose {
            if (chat.chatType == ChatType.SECRET) {
                window?.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
            }
        }
    }

    BackHandler(onBack = onBack)

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onClearSnackbar()
    }

    var didInitialScroll by remember(chat.id) { mutableStateOf(false) }
    val latestMessageId = uiState.messages.lastOrNull()?.id
    LaunchedEffect(chat.id, latestMessageId, uiState.unreadDividerBeforeMessageId, displayEntries.size) {
        if (displayEntries.isEmpty() || uiState.isSearchOpen) return@LaunchedEffect
        if (!didInitialScroll) {
            val unreadTargetId = uiState.unreadDividerBeforeMessageId
            val unreadIndex = if (unreadTargetId != null) {
                entryIndexForMessage(displayEntries, unreadTargetId)
            } else {
                -1
            }
            if (unreadIndex >= 0) {
                listState.scrollToItem(unreadIndex)
            } else {
                listState.scrollToItem(displayEntries.lastIndex)
            }
            didInitialScroll = true
        } else {
            listState.animateScrollToItem(displayEntries.lastIndex)
        }
    }

    val isNearTop by remember(displayEntries) {
        derivedStateOf {
            displayEntries.isNotEmpty() && listState.firstVisibleItemIndex <= 2
        }
    }
    LaunchedEffect(isNearTop, uiState.messages.firstOrNull()?.id) {
        if (isNearTop) {
            onLoadOlderMessages()
        }
    }

    LaunchedEffect(uiState.focusedSearchMessageId, displayEntries) {
        val targetId = uiState.focusedSearchMessageId ?: return@LaunchedEffect
        val index = entryIndexForMessage(displayEntries, targetId)
        if (index >= 0) {
            listState.animateScrollToItem(index)
            onHighlightMessage(targetId)
        }
    }

    val isScrolledUp by remember(displayEntries) {
        derivedStateOf {
            val lastVisible = listState.layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: 0
            displayEntries.isNotEmpty() && lastVisible < displayEntries.lastIndex - 1
        }
    }

    LaunchedEffect(isScrolledUp, didInitialScroll, displayEntries.size) {
        if (didInitialScroll && displayEntries.isNotEmpty() && !isScrolledUp) {
            onClearUnreadBadge()
        }
    }

    val topVisibleDateLabel by remember(displayEntries) {
        derivedStateOf {
            displayEntries.getOrNull(listState.firstVisibleItemIndex)?.dateGroup
        }
    }
    val isAtTopOfList by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset == 0
        }
    }
    var showFloatingDatePill by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress, topVisibleDateLabel, isAtTopOfList) {
        if (isAtTopOfList || topVisibleDateLabel.isNullOrBlank()) {
            showFloatingDatePill = false
        } else if (listState.isScrollInProgress) {
            showFloatingDatePill = true
        } else if (showFloatingDatePill) {
            delay(900L)
            showFloatingDatePill = false
        }
    }

    fun jumpToMessage(messageId: String) {
        val index = entryIndexForMessage(displayEntries, messageId)
        if (index >= 0) {
            scope.launch {
                listState.animateScrollToItem(index)
                onHighlightMessage(messageId)
            }
        }
    }

    val effectiveAppearance = remember(appearance, messageFontSizeSp, bubbleCornerRadiusDp) {
        appearance.copy(
            messageFontSizeSp = messageFontSizeSp,
            bubbleCornerRadiusDp = bubbleCornerRadiusDp
        )
    }
    val themePalette = effectiveAppearance.chatColorConcept.palette(
        dark = isDarkTheme,
        materialColorScheme = MaterialTheme.colorScheme
    )
    val isCompactDensity = effectiveAppearance.chatDensity == ChatDensity.COMPACT
    val backdrop = rememberBackdropLayer()
    val density = LocalDensity.current
    var composerHeightPx by remember { mutableIntStateOf(0) }
    val composerHeightDp = with(density) { composerHeightPx.toDp() }

    Scaffold(
        modifier = Modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = themePalette.topBarBg,
        contentWindowInsets = WindowInsets.safeDrawing,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = composerHeightDp)
            )
        },
        topBar = {
            Column {
                when {
                    uiState.isMultiSelectMode -> {
                        MultiSelectTopBar(
                            selectedCount = uiState.selectedMessageIds.size,
                            allowForward = chat.chatType != ChatType.SECRET,
                            palette = themePalette,
                            onClear = onClearSelection,
                            onCopy = {
                                val copied = uiState.messages
                                    .filter { it.id in uiState.selectedMessageIds }
                                    .joinToString("\n") { it.previewSnippet() }
                                clipboardManager.setText(AnnotatedString(copied))
                                onClearSelection()
                                onShowSnackbar("Copied to clipboard")
                            },
                            onForward = {
                                val first = uiState.messages.firstOrNull { it.id in uiState.selectedMessageIds }
                                if (first != null) {
                                    onClearSelection()
                                    onOpenForward(first)
                                }
                            },
                            onDelete = onDeleteSelected
                        )
                    }

                    uiState.isSearchOpen -> {
                        InChatSearchTopBar(
                            query = uiState.searchQuery,
                            matchCount = uiState.searchMatchIds.size,
                            currentIndex = uiState.currentSearchMatchIndex,
                            palette = themePalette,
                            onQueryChange = onSearchQueryChange,
                            onPrev = onPrevSearchMatch,
                            onNext = onNextSearchMatch,
                            onClose = onCloseSearch
                        )
                    }

                    else -> {
                        ChatDetailTopBar(
                            chat = chat,
                            isPartnerTyping = uiState.isPartnerTyping,
                            partnerActivityLabel = uiState.partnerActivityLabel,
                            palette = themePalette,
                            hairlineBorders = effectiveAppearance.hairlineBorders,
                            onBack = onBack,
                            onTitleClick = onOpenChatInfo,
                            onSearchClick = onOpenSearch,
                            onVoiceCallClick = { handleStartCall(isVideo = false) },
                            onVideoCallClick = { handleStartCall(isVideo = true) },
                            onToggleMute = onToggleMute,
                            onOpenSelfDestruct = onOpenSelfDestructPicker,
                            onOpenEncryptionKey = onOpenEncryptionKeySheet,
                            onClearHistory = onClearHistory
                        )
                    }
                }

                if (chat.chatType == ChatType.SECRET) {
                    SecretChatSecurityBanner(
                        selfDestructSeconds = chat.selfDestructSeconds,
                        screenshotAlert = uiState.screenshotAlertBanner,
                        onOpenKeySheet = onOpenEncryptionKeySheet,
                        onOpenTimerSheet = onOpenSelfDestructPicker,
                        onDismissAlert = onDismissScreenshotAlert
                    )
                }

                uiState.pinnedMessage?.let { pinned ->
                    PinnedMessageBanner(
                        pinnedMessage = pinned,
                        palette = themePalette,
                        onClick = { jumpToMessage(pinned.id) },
                        onUnpin = { onPinToggle(pinned.id) }
                    )
                }

                if (uiState.scheduledMessages.isNotEmpty()) {
                    ScheduledMessagesBanner(
                        count = uiState.scheduledMessages.size,
                        palette = themePalette,
                        onClick = onOpenScheduledQueue
                    )
                }

                val playingAudioMsg = remember(uiState.playingVoiceMessageId, uiState.messages) {
                    uiState.playingVoiceMessageId?.let { playingId ->
                        uiState.messages.firstOrNull { it.id == playingId }
                    }
                }
                if (playingAudioMsg != null) {
                    MiniAudioPlayerBar(
                        message = playingAudioMsg,
                        progress = uiState.playingVoiceProgress,
                        palette = themePalette,
                        onTogglePlayPause = { onToggleVoicePlay(playingAudioMsg) },
                        onJumpToMessage = { jumpToMessage(playingAudioMsg.id) },
                        onClose = { onToggleVoicePlay(playingAudioMsg) }
                    )
                }
            }
        }
    ) { innerPadding ->
        BackdropHost(backdrop) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(top = innerPadding.calculateTopPadding())
                    .background(themePalette.topBarBg)
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxSize()
                        .captureBackdrop(backdrop),
                    shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp),
                    color = themePalette.canvasBg
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        if (effectiveAppearance.useTelegramWallpaper && telegramBackground != null) {
                            TelegramBackgroundLayer(
                                background = telegramBackground,
                                isDarkTheme = isDarkTheme,
                                fallbackColor = themePalette.canvasBg
                            )
                            if (telegramBackground.kind is TelegramBackgroundKind.Fill) {
                                ChatWallpaperCanvas(
                                    pattern = effectiveAppearance.wallpaperPattern,
                                    tint = themePalette.patternTint
                                )
                            }
                        } else {
                            ChatWallpaperCanvas(
                                pattern = effectiveAppearance.wallpaperPattern,
                                tint = themePalette.patternTint
                            )
                        }

                        if (displayEntries.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(
                                        bottom = innerPadding.calculateBottomPadding() + composerHeightDp
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(24.dp),
                                    color = themePalette.incomingBubble,
                                    border = if (effectiveAppearance.hairlineBorders) {
                                        BorderStroke(0.5.dp, themePalette.divider)
                                    } else {
                                        null
                                    },
                                    modifier = Modifier.padding(24.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(24.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            "No messages yet",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = themePalette.incomingText
                                        )
                                        Text(
                                            text = "Send a message, voice note, photo, or poll to start the conversation.",
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = themePalette.mutedMeta
                                        )
                                    }
                                }
                            }
                        } else {
                            LazyColumn(
                                state = listState,
                                modifier = Modifier.fillMaxSize(),
                                contentPadding = PaddingValues(
                                    top = if (isCompactDensity) 6.dp else 8.dp,
                                    bottom = innerPadding.calculateBottomPadding() + composerHeightDp + 10.dp
                                )
                            ) {
                                itemsIndexed(
                                    items = displayEntries,
                                    key = { _, entry -> entry.key }
                                ) { index, entry ->
                                    val prev = displayEntries.getOrNull(index - 1)
                                    val next = displayEntries.getOrNull(index + 1)

                                    val showDateHeader = prev == null || prev.dateGroup != entry.dateGroup
                                    val isFirstInGroup = showDateHeader ||
                                        prev.isFromMe != entry.isFromMe ||
                                        prev.senderName != entry.senderName
                                    val isLastInGroup = next == null ||
                                        next.dateGroup != entry.dateGroup ||
                                        next.isFromMe != entry.isFromMe ||
                                        next.senderName != entry.senderName

                                    if (showDateHeader) {
                                        DateGroupHeader(
                                            dateLabel = entry.dateGroup,
                                            palette = themePalette,
                                            bubbleStyle = effectiveAppearance.bubbleStyle,
                                            hairlineBorders = effectiveAppearance.hairlineBorders,
                                            isCompact = isCompactDensity
                                        )
                                    }

                                    val unreadTargetId = uiState.unreadDividerBeforeMessageId
                                    val showUnreadDivider = unreadTargetId != null && uiState.unreadCount > 0 && when (entry) {
                                        is ChatDetailDisplayEntry.Single -> entry.message.id == unreadTargetId
                                        is ChatDetailDisplayEntry.Album -> entry.messages.any { it.id == unreadTargetId }
                                    }
                                    if (showUnreadDivider) {
                                        UnreadMessagesDivider(
                                            unreadCount = uiState.unreadCount,
                                            palette = themePalette,
                                            isCompact = isCompactDensity
                                        )
                                    }

                                    when (entry) {
                                        is ChatDetailDisplayEntry.Single -> {
                                            val message = entry.message
                                            ExpressiveMessageRow(
                                                message = message,
                                                showSenderName = chat.chatType == ChatType.GROUP,
                                                isFirstInGroup = isFirstInGroup,
                                                isLastInGroup = isLastInGroup,
                                                isSelected = message.id in uiState.selectedMessageIds,
                                                isMultiSelectMode = uiState.isMultiSelectMode,
                                                isHighlighted = uiState.highlightedMessageId == message.id,
                                                searchQuery = if (uiState.isSearchOpen) uiState.searchQuery else "",
                                                isPlayingVoice = uiState.playingVoiceMessageId == message.id,
                                                voicePlaybackProgress = uiState.playingVoiceProgress,
                                                onMessageClick = { onMessageClick(message) },
                                                onMessageLongPress = { onMessageLongPress(message) },
                                                onSwipeToReply = { onSwipeToReply(message) },
                                                onReplyQuoteClick = ::jumpToMessage,
                                                onReactionClick = { emoji -> onReact(message.id, emoji) },
                                                onToggleVoicePlay = { onToggleVoicePlay(message) },
                                                onVotePoll = { optionId -> onVotePoll(message.id, optionId) },
                                                onPhotoClick = { onOpenMediaViewer(message.id) },
                                                isPlayingVideoNote = uiState.playingVideoNoteMessageId == message.id,
                                                onToggleVideoNotePlay = { onToggleVideoNotePlay(message.id) },
                                                messageFontSizeSp = effectiveAppearance.messageFontSizeSp,
                                                bubbleCornerRadiusDp = effectiveAppearance.bubbleCornerRadiusDp,
                                                nowEpochMillis = uiState.nowEpochMillis,
                                                isBurning = message.id in uiState.burningMessageIds,
                                                appearance = effectiveAppearance,
                                                palette = themePalette,
                                                onMentionOrHashtagClick = onMentionOrHashtagClick,
                                                onDocumentClick = ::openDocumentFile,
                                                onLocationClick = ::openLocationInMaps,
                                                onContactClick = ::dialContactPhone
                                            )
                                        }

                                        is ChatDetailDisplayEntry.Album -> {
                                            MediaAlbumBubbleRow(
                                                messages = entry.messages,
                                                showSenderName = chat.chatType == ChatType.GROUP,
                                                isFirstInGroup = isFirstInGroup,
                                                isLastInGroup = isLastInGroup,
                                                selectedMessageIds = uiState.selectedMessageIds,
                                                isMultiSelectMode = uiState.isMultiSelectMode,
                                                highlightedMessageId = uiState.highlightedMessageId,
                                                onTileClick = { msg ->
                                                    if (uiState.isMultiSelectMode) {
                                                        onMessageClick(msg)
                                                    } else {
                                                        onOpenMediaViewer(msg.id)
                                                    }
                                                },
                                                onTileLongPress = onMessageLongPress,
                                                onSwipeToReply = onSwipeToReply,
                                                onReplyQuoteClick = ::jumpToMessage,
                                                onReactionClick = onReact,
                                                bubbleCornerRadiusDp = effectiveAppearance.bubbleCornerRadiusDp,
                                                nowEpochMillis = uiState.nowEpochMillis,
                                                appearance = effectiveAppearance,
                                                palette = themePalette
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                AnimatedVisibility(
                    visible = showFloatingDatePill && !topVisibleDateLabel.isNullOrBlank(),
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = 10.dp)
                ) {
                    topVisibleDateLabel?.let { dateLabel ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Transparent,
                            border = if (effectiveAppearance.hairlineBorders) {
                                BorderStroke(0.5.dp, themePalette.divider)
                            } else {
                                null
                            },
                            shadowElevation = 0.dp,
                            modifier = Modifier.expressiveLiquidGlass(
                                backdrop = backdrop,
                                shape = RoundedCornerShape(50),
                                fallbackColor = themePalette.datePillBg.copy(alpha = 0.96f),
                                tintAlpha = 0.56f,
                                tintColor = themePalette.datePillBg
                            )
                        ) {
                            Text(
                                text = dateLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = themePalette.mutedMeta,
                                fontWeight = FontWeight.Medium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                AnimatedVisibility(
                    visible = isScrolledUp,
                    enter = fadeIn(),
                    exit = fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(
                            end = 14.dp,
                            bottom = innerPadding.calculateBottomPadding() + composerHeightDp + 10.dp
                        )
                ) {
                    Box(contentAlignment = Alignment.TopCenter) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Transparent,
                            border = BorderStroke(0.5.dp, themePalette.divider.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .padding(top = if (uiState.unreadCount > 0) 10.dp else 0.dp)
                                .size(42.dp)
                                .expressiveLiquidGlass(
                                    backdrop = backdrop,
                                    shape = CircleShape,
                                    fallbackColor = themePalette.topBarBg.copy(alpha = 0.94f),
                                    tintAlpha = 0.58f,
                                    tintColor = themePalette.topBarBg
                                )
                                .hapticClickable {
                                    onClearUnreadBadge()
                                    scope.launch {
                                        if (displayEntries.isNotEmpty()) {
                                            listState.animateScrollToItem(displayEntries.lastIndex)
                                        }
                                    }
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.KeyboardArrowDown,
                                    contentDescription = "Scroll to bottom",
                                    tint = themePalette.accent
                                )
                            }
                        }
                        if (uiState.unreadCount > 0) {
                            Surface(
                                shape = CircleShape,
                                color = themePalette.accent,
                                contentColor = themePalette.onAccent
                            ) {
                                Text(
                                    text = if (uiState.unreadCount > 99) "99+" else uiState.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                                )
                            }
                        }
                    }
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .padding(bottom = innerPadding.calculateBottomPadding())
                        .onSizeChanged { composerHeightPx = it.height }
                ) {
                    if (chat.chatType == ChatType.CHANNEL && !chat.canSendMessages) {
                        ChannelReadOnlyBar(
                            isMuted = chat.isMuted,
                            onToggleMute = onToggleMute,
                            palette = themePalette,
                            hairlineBorders = effectiveAppearance.hairlineBorders,
                            backdrop = backdrop
                        )
                    } else {
                        ExpressiveFloatingComposer(
                            draftText = uiState.draftText,
                            replyingTo = uiState.replyingTo,
                            editingMessage = uiState.editingMessage,
                            isRecordingVoice = uiState.isRecordingVoice,
                            recordingSeconds = uiState.recordingSeconds,
                            isEmojiPanelOpen = uiState.isEmojiPanelOpen,
                            appearance = effectiveAppearance,
                            palette = themePalette,
                            onDraftChange = onDraftChange,
                            onToggleEmojiPanel = onToggleEmojiPanel,
                            onOpenAttachments = onOpenAttachments,
                            onSendClick = onSendText,
                            onSendSilentClick = onSendSilent,
                            onStartRecording = handleStartRecording,
                            onCancelRecording = onCancelRecording,
                            onSendRecording = onSendRecording,
                            onClearReplyOrEdit = onClearReplyOrEdit,
                            onAppendEmoji = onAppendEmoji,
                            onSendSticker = onSendSticker,
                            isVideoNoteMode = uiState.isVideoNoteMode,
                            onToggleRecordMode = onToggleRecordMode,
                            onStartVideoNoteRecording = handleStartVideoNoteRecording,
                            onOpenSchedulePicker = onOpenSchedulePicker,
                            stickerPacks = uiState.stickerPacks,
                            savedGifs = uiState.savedGifs,
                            onSendStickerItem = onSendStickerItem,
                            onSendGifItem = onSendGifItem,
                            onChoosingStickerTab = onChoosingStickerTab,
                            backdrop = backdrop
                        )
                    }
                }
            }
        }
    }

    uiState.contextMenuMessage?.let { msg ->
        MessageContextActionsSheet(
            message = msg,
            allowForward = chat.chatType != ChatType.SECRET,
            onDismiss = onDismissContextMenu,
            onReact = { emoji -> onReact(msg.id, emoji) },
            onReply = { onReplyToMessage(msg) },
            onCopy = {
                val text = (msg.content as? MessageContent.Text)?.text ?: msg.previewSnippet()
                clipboardManager.setText(AnnotatedString(text))
                onDismissContextMenu()
                onShowSnackbar("Copied to clipboard")
            },
            onEdit = { onEditMessage(msg) },
            onPinToggle = { onPinToggle(msg.id) },
            onForward = { onOpenForward(msg) },
            onSelect = { onSelectMessage(msg) },
            onDelete = { onDeleteSingle(msg.id) }
        )
    }

    if (uiState.isAttachmentSheetOpen) {
        AttachmentPickerSheet(
            onDismiss = onDismissAttachments,
            onOpenPollCreator = onOpenPollCreator,
            onPickPhoto = {
                onDismissAttachments()
                onSuppressNextBackgroundLock()
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                )
            },
            onPickVideo = {
                onDismissAttachments()
                onSuppressNextBackgroundLock()
                videoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            },
            onTakeCameraPhoto = {
                onDismissAttachments()
                handleCameraPhotoClick()
            },
            onPickDocument = {
                onDismissAttachments()
                onSuppressNextBackgroundLock()
                documentPickerLauncher.launch(arrayOf("*/*"))
            },
            onPickAudio = {
                onDismissAttachments()
                onSuppressNextBackgroundLock()
                audioPickerLauncher.launch(arrayOf("audio/*"))
            },
            onOpenLocationPicker = {
                onDismissAttachments()
                showLocationDialog = true
            },
            onOpenContactPicker = {
                onDismissAttachments()
                showContactSheet = true
            }
        )
    }

    uiState.pendingMediaDraft?.let { pending ->
        MediaCaptionPreviewDialog(
            localPath = pending.localPath,
            title = pending.title,
            isVideo = pending.isVideo,
            durationSeconds = pending.durationSeconds,
            onDismiss = onDismissPendingMedia,
            onSend = onConfirmSendPendingMedia
        )
    }

    if (showLocationDialog) {
        ShareLocationDialog(
            onDismiss = { showLocationDialog = false },
            onShare = { placeName, address, lat, lng ->
                showLocationDialog = false
                onSendLocation(placeName, address, lat, lng)
            }
        )
    }

    if (showContactSheet) {
        ShareContactSheet(
            contacts = contacts,
            onDismiss = { showContactSheet = false },
            onSelectContact = { name, phone ->
                showContactSheet = false
                onSendContact(name, phone)
            }
        )
    }

    uiState.pendingDeleteMessageIds?.let { pendingIds ->
        val canRevoke = chat.chatType != ChatType.SAVED_MESSAGES &&
            (chat.chatType != ChatType.CHANNEL || chat.canSendMessages)
        DeleteMessageConfirmDialog(
            messageCount = pendingIds.size,
            canRevokeForAll = canRevoke,
            onDismiss = onDismissDeleteConfirmation,
            onConfirm = onConfirmDeleteMessages
        )
    }

    if (uiState.isPollCreatorOpen) {
        CreatePollDialog(
            onDismiss = onDismissPollCreator,
            onCreatePoll = onCreatePoll
        )
    }

    uiState.forwardingMessage?.let {
        ForwardMessageSheet(
            targets = forwardTargets,
            onDismiss = onDismissForward,
            onSelectTarget = onForwardToTarget
        )
    }

    if (uiState.isChatInfoOpen) {
        ChatProfileInfoSheet(
            chat = chat,
            messages = uiState.messages,
            onDismiss = onCloseChatInfo,
            onToggleMute = onToggleMute,
            onOpenSearch = {
                onCloseChatInfo()
                onOpenSearch()
            },
            onOpenMediaGallery = {
                val firstMediaId = uiState.messages.firstOrNull {
                    it.content is MessageContent.Photo || it.content is MessageContent.Video
                }?.id
                if (firstMediaId != null) {
                    onOpenMediaViewer(firstMediaId)
                }
            }
        )
    }

    uiState.viewingMediaMessageId?.let { activeMediaId ->
        val galleryItems = remember(uiState.messages) {
            uiState.messages.mapNotNull { msg ->
                when (val content = msg.content) {
                    is MessageContent.Photo -> MediaGalleryItem(message = msg, photo = content)
                    is MessageContent.Video -> MediaGalleryItem(message = msg, video = content)
                    else -> null
                }
            }
        }
        val initialIdx = galleryItems.indexOfFirst { it.message.id == activeMediaId }.coerceAtLeast(0)
        if (galleryItems.isNotEmpty()) {
            MediaViewerScreen(
                items = galleryItems,
                initialIndex = initialIdx,
                onClose = onCloseMediaViewer,
                onForwardMessage = { msg ->
                    onCloseMediaViewer()
                    onOpenForward(msg)
                }
            )
        }
    }

    if (uiState.isSelfDestructPickerOpen) {
        SelfDestructTimerSheet(
            currentSeconds = chat.selfDestructSeconds,
            onSelectTimer = onSelectSelfDestructTimer,
            onDismiss = onDismissSelfDestructPicker
        )
    }

    if (uiState.isEncryptionKeySheetOpen) {
        EncryptionKeyIdenticonSheet(
            peerName = chat.title,
            keyHex = chat.encryptionKeyHex ?: defaultKeyHexForChat(chat.id),
            onDismiss = onDismissEncryptionKeySheet
        )
    }

    if (uiState.isSchedulePickerOpen && uiState.draftText.isNotBlank()) {
        ScheduleMessageSheet(
            messagePreview = uiState.draftText.trim(),
            allowSendWhenOnline = chat.chatType == ChatType.PRIVATE,
            onDismiss = onDismissSchedulePicker,
            onConfirmSchedule = onConfirmSchedule
        )
    }

    if (uiState.isScheduledQueueSheetOpen && uiState.scheduledMessages.isNotEmpty()) {
        ScheduledMessagesQueueSheet(
            scheduledMessages = uiState.scheduledMessages,
            onDismiss = onDismissScheduledQueue,
            onSendNow = onSendScheduledNow,
            onDelete = onDeleteScheduled
        )
    }

    if (uiState.isRecordingVideoNote) {
        VideoNoteRecorderOverlay(
            accentColor = themePalette.accent,
            onCancel = onCancelVideoNoteRecording,
            onVideoRecorded = onSendVideoNote,
            onError = onShowSnackbar
        )
    }
}

private data class CopiedPickerFile(
    val file: File,
    val displayName: String,
    val sizeBytes: Long
)

private suspend fun copyUriToCache(
    context: Context,
    uri: Uri,
    subDir: String,
    fallbackName: String
): CopiedPickerFile? = withContext(Dispatchers.IO) {
    runCatching {
        val resolver = context.contentResolver
        var displayName = fallbackName
        var reportedSize = -1L

        resolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE), null, null, null)?.use { cursor ->
            if (cursor.moveToFirst()) {
                val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                if (nameIdx >= 0) {
                    cursor.getString(nameIdx)?.takeIf { it.isNotBlank() }?.let { displayName = it }
                }
                if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) {
                    reportedSize = cursor.getLong(sizeIdx)
                }
            }
        }

        val safeName = displayName.replace(Regex("[^A-Za-z0-9._-]"), "_")
        val dir = File(context.cacheDir, subDir).apply { mkdirs() }
        val target = File(dir, "${System.currentTimeMillis()}_$safeName")

        resolver.openInputStream(uri)?.use { input ->
            FileOutputStream(target).use { output ->
                input.copyTo(output)
            }
        } ?: return@withContext null

        val finalSize = if (reportedSize > 0L) reportedSize else target.length()
        CopiedPickerFile(
            file = target,
            displayName = displayName,
            sizeBytes = finalSize
        )
    }.getOrNull()
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatDetailTopBar(
    chat: ChatItem,
    isPartnerTyping: Boolean,
    partnerActivityLabel: String?,
    palette: ChatColorPalette,
    hairlineBorders: Boolean,
    onBack: () -> Unit,
    onTitleClick: () -> Unit,
    onSearchClick: () -> Unit,
    onVoiceCallClick: () -> Unit,
    onVideoCallClick: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSelfDestruct: () -> Unit,
    onOpenEncryptionKey: () -> Unit,
    onClearHistory: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val statusText = when {
        !partnerActivityLabel.isNullOrBlank() -> partnerActivityLabel
        isPartnerTyping || chat.isTyping -> "typing..."
        chat.chatType == ChatType.SECRET -> "secret chat • encrypted"
        chat.chatType == ChatType.SAVED_MESSAGES -> "cloud storage"
        chat.statusLabel.isNotBlank() -> chat.statusLabel
        chat.chatType == ChatType.CHANNEL -> "channel"
        chat.chatType == ChatType.GROUP -> if (chat.memberCount > 0) "${chat.memberCount} members" else "group"
        chat.chatType == ChatType.BOT -> "bot"
        chat.isOnline -> "online"
        else -> "last seen recently"
    }

    val titleColor = if (chat.chatType == ChatType.SECRET) SecretEmerald else palette.topBarContent
    val subtitleColor = when {
        chat.chatType == ChatType.SECRET -> SecretEmerald
        !partnerActivityLabel.isNullOrBlank() || isPartnerTyping || chat.isTyping || chat.isOnline -> palette.topBarSubtitle
        else -> palette.mutedMeta
    }

    Surface(
        color = palette.topBarBg,
        shadowElevation = 0.dp
    ) {
        Column {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    navigationIconContentColor = palette.topBarContent,
                    actionIconContentColor = palette.topBarContent,
                    titleContentColor = palette.topBarContent
                ),
                navigationIcon = {
                    IconButton(onClick = rememberHapticOnClick(onBack)) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back"
                        )
                    }
                },
                title = {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .hapticClickable(onClick = onTitleClick)
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        TelegramAvatar(
                            title = chat.title,
                            initials = chat.initials,
                            avatarColorHex = chat.avatarColorHex,
                            avatarPath = chat.avatarPath,
                            size = 40.dp,
                            isSavedMessages = chat.chatType == ChatType.SAVED_MESSAGES,
                            isOnline = chat.isOnline,
                            isSecret = chat.chatType == ChatType.SECRET,
                            badgeBorderColor = palette.topBarBg
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                if (chat.chatType == ChatType.SECRET) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = "Secret chat",
                                        tint = SecretEmerald,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                                Text(
                                    text = chat.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    color = titleColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            ProvideTextStyle(MaterialTheme.typography.labelMedium) {
                                AnimatedMotionBlurSubtitle(
                                    subtitle = statusText,
                                    color = subtitleColor
                                )
                            }
                        }
                    }
                },
                actions = {
                    if (chat.chatType == ChatType.SAVED_MESSAGES) {
                        IconButton(onClick = rememberHapticOnClick(onSearchClick)) {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = "Search in chat"
                            )
                        }
                    } else {
                        IconButton(onClick = rememberHapticOnClick(onVoiceCallClick)) {
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = "Voice call"
                            )
                        }
                    }

                    Box {
                        IconButton(onClick = rememberHapticOnClick { menuExpanded = true }) {
                            Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                        }
                        DropdownMenu(
                            expanded = menuExpanded,
                            onDismissRequest = { menuExpanded = false }
                        ) {
                            if (chat.chatType == ChatType.SECRET) {
                                DropdownMenuItem(
                                    text = { Text("Self-destruct timer") },
                                    leadingIcon = { Icon(Icons.Rounded.Timer, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenSelfDestruct()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Encryption key") },
                                    leadingIcon = { Icon(Icons.Rounded.EnhancedEncryption, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenEncryptionKey()
                                    }
                                )
                            }
                            if (chat.chatType != ChatType.SAVED_MESSAGES) {
                                DropdownMenuItem(
                                    text = { Text("Video call") },
                                    leadingIcon = { Icon(Icons.Rounded.Videocam, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onVideoCallClick()
                                    }
                                )
                            }
                            DropdownMenuItem(
                                text = { Text("Search in chat") },
                                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onSearchClick()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text(if (chat.isMuted) "Unmute notifications" else "Mute notifications") },
                                leadingIcon = {
                                    Icon(
                                        if (chat.isMuted) Icons.Rounded.NotificationsActive else Icons.AutoMirrored.Rounded.VolumeOff,
                                        contentDescription = null
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleMute()
                                }
                            )
                            DropdownMenuItem(
                                text = { Text("Clear history") },
                                leadingIcon = { Icon(Icons.Rounded.DeleteOutline, contentDescription = null) },
                                onClick = {
                                    menuExpanded = false
                                    onClearHistory()
                                }
                            )
                        }
                    }
                }
            )
            if (hairlineBorders) {
                HorizontalDivider(
                    color = palette.divider.copy(alpha = 0.65f),
                    thickness = 0.5.dp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InChatSearchTopBar(
    query: String,
    matchCount: Int,
    currentIndex: Int,
    palette: ChatColorPalette,
    onQueryChange: (String) -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onClose: () -> Unit
) {
    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = palette.topBarBg.copy(alpha = 0.92f),
                navigationIconContentColor = palette.topBarContent,
                actionIconContentColor = palette.topBarContent,
                titleContentColor = palette.topBarContent
            ),
            navigationIcon = {
                IconButton(onClick = onClose) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close search")
                }
            },
            title = {
                Box(modifier = Modifier.fillMaxWidth()) {
                    if (query.isEmpty()) {
                        Text(
                            text = "Search messages...",
                            style = MaterialTheme.typography.bodyLarge,
                            color = palette.mutedMeta
                        )
                    }
                    BasicTextField(
                        value = query,
                        onValueChange = onQueryChange,
                        singleLine = true,
                        textStyle = MaterialTheme.typography.bodyLarge.copy(
                            color = palette.topBarContent
                        ),
                        cursorBrush = SolidColor(palette.accent),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            actions = {
                if (query.isNotBlank()) {
                    Text(
                        text = if (matchCount == 0) "0/0" else "${currentIndex + 1}/$matchCount",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.mutedMeta
                    )
                    IconButton(onClick = onPrev, enabled = matchCount > 0) {
                        Icon(Icons.Rounded.KeyboardArrowUp, contentDescription = "Previous match")
                    }
                    IconButton(onClick = onNext, enabled = matchCount > 0) {
                        Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = "Next match")
                    }
                }
            }
        )
        HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MultiSelectTopBar(
    selectedCount: Int,
    allowForward: Boolean,
    palette: ChatColorPalette,
    onClear: () -> Unit,
    onCopy: () -> Unit,
    onForward: () -> Unit,
    onDelete: () -> Unit
) {
    Column {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = palette.topBarBg.copy(alpha = 0.92f),
                navigationIconContentColor = palette.accent,
                actionIconContentColor = palette.accent,
                titleContentColor = palette.topBarContent
            ),
            navigationIcon = {
                IconButton(onClick = onClear) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear selection")
                }
            },
            title = {
                Text(
                    text = "$selectedCount selected",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            },
            actions = {
                IconButton(onClick = onCopy) {
                    Icon(Icons.Rounded.ContentCopy, contentDescription = "Copy selected")
                }
                if (allowForward) {
                    IconButton(onClick = onForward) {
                        Icon(Icons.AutoMirrored.Rounded.Forward, contentDescription = "Forward selected")
                    }
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete selected")
                }
            }
        )
        HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
    }
}

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

@Composable
private fun PinnedMessageBanner(
    pinnedMessage: ChatMessage,
    palette: ChatColorPalette,
    onClick: () -> Unit,
    onUnpin: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = palette.topBarBg.copy(alpha = 0.90f)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.PushPin,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Pinned Message",
                        style = MaterialTheme.typography.labelMedium,
                        color = palette.accent,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = pinnedMessage.previewSnippet(),
                        style = MaterialTheme.typography.bodySmall,
                        color = palette.mutedMeta,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onUnpin,
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Unpin",
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
        }
    }
}

@Composable
private fun ScheduledMessagesBanner(
    count: Int,
    palette: ChatColorPalette,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        color = palette.topBarBg.copy(alpha = 0.90f)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Schedule,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (count == 1) "1 scheduled message" else "$count scheduled messages",
                    style = MaterialTheme.typography.labelLarge,
                    color = palette.accent,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.weight(1f)
                )
                Text(
                    text = "Manage",
                    style = MaterialTheme.typography.labelMedium,
                    color = palette.mutedMeta
                )
            }
            HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
        }
    }
}

private sealed interface ChatDetailDisplayEntry {
    val key: String
    val dateGroup: String
    val isFromMe: Boolean
    val senderName: String

    data class Single(val message: ChatMessage) : ChatDetailDisplayEntry {
        override val key: String get() = "msg_${message.id}"
        override val dateGroup: String get() = message.dateGroup
        override val isFromMe: Boolean get() = message.isFromMe
        override val senderName: String get() = message.senderName
    }

    data class Album(
        val albumId: Long,
        val messages: List<ChatMessage>
    ) : ChatDetailDisplayEntry {
        private val lead = messages.first()
        override val key: String get() = "album_${albumId}_${lead.id}"
        override val dateGroup: String get() = lead.dateGroup
        override val isFromMe: Boolean get() = lead.isFromMe
        override val senderName: String get() = lead.senderName
    }
}

private fun ChatMessage.isAlbumEligible(): Boolean =
    mediaAlbumId != 0L && (content is MessageContent.Photo || content is MessageContent.Video)

private fun groupMessagesForDisplay(messages: List<ChatMessage>): List<ChatDetailDisplayEntry> {
    if (messages.isEmpty()) return emptyList()
    val entries = mutableListOf<ChatDetailDisplayEntry>()
    var i = 0
    while (i < messages.size) {
        val current = messages[i]
        if (current.isAlbumEligible()) {
            val chunk = mutableListOf(current)
            var j = i + 1
            while (j < messages.size && chunk.size < 10) {
                val candidate = messages[j]
                if (candidate.isAlbumEligible() &&
                    candidate.mediaAlbumId == current.mediaAlbumId &&
                    candidate.dateGroup == current.dateGroup &&
                    candidate.isFromMe == current.isFromMe &&
                    candidate.senderName == current.senderName
                ) {
                    chunk.add(candidate)
                    j++
                } else {
                    break
                }
            }
            if (chunk.size >= 2) {
                entries.add(ChatDetailDisplayEntry.Album(current.mediaAlbumId, chunk))
            } else {
                entries.add(ChatDetailDisplayEntry.Single(current))
            }
            i = j
        } else {
            entries.add(ChatDetailDisplayEntry.Single(current))
            i++
        }
    }
    return entries
}

private fun entryIndexForMessage(entries: List<ChatDetailDisplayEntry>, messageId: String): Int =
    entries.indexOfFirst { entry ->
        when (entry) {
            is ChatDetailDisplayEntry.Single -> entry.message.id == messageId
            is ChatDetailDisplayEntry.Album -> entry.messages.any { it.id == messageId }
        }
    }

private data class ExtractedAudioMeta(
    val title: String,
    val artist: String,
    val durationSeconds: Int
)

private suspend fun extractMediaDurationSeconds(filePath: String): Int = withContext(Dispatchers.IO) {
    val retriever = MediaMetadataRetriever()
    try {
        retriever.setDataSource(filePath)
        val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        (durationMs / 1000L).toInt().coerceAtLeast(1)
    } catch (_: Throwable) {
        0
    } finally {
        runCatching { retriever.release() }
    }
}

private suspend fun extractAudioMetadata(filePath: String, fallbackTitle: String): ExtractedAudioMeta =
    withContext(Dispatchers.IO) {
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(filePath)
            val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.takeIf { it.isNotBlank() } ?: fallbackTitle.ifBlank { "Audio" }
            val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.takeIf { it.isNotBlank() } ?: ""
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            ExtractedAudioMeta(
                title = title,
                artist = artist,
                durationSeconds = (durationMs / 1000L).toInt().coerceAtLeast(1)
            )
        } catch (_: Throwable) {
            ExtractedAudioMeta(
                title = fallbackTitle.ifBlank { "Audio" },
                artist = "",
                durationSeconds = 0
            )
        } finally {
            runCatching { retriever.release() }
        }
    }

@Composable
private fun MiniAudioPlayerBar(
    message: ChatMessage,
    progress: Float,
    palette: ChatColorPalette,
    onTogglePlayPause: () -> Unit,
    onJumpToMessage: () -> Unit,
    onClose: () -> Unit
) {
    val (title, subtitle) = when (val content = message.content) {
        is MessageContent.Audio -> {
            content.title to listOfNotNull(
                content.performer.takeIf { it.isNotBlank() },
                ChatMessage.formatDuration(content.durationSeconds)
            ).joinToString(" • ")
        }
        is MessageContent.VoiceNote -> {
            "Voice message" to "${message.senderName} • ${ChatMessage.formatDuration(content.durationSeconds)}"
        }
        else -> return
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onJumpToMessage),
        color = palette.topBarBg.copy(alpha = 0.94f)
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                IconButton(
                    onClick = onTogglePlayPause,
                    modifier = Modifier.size(34.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Pause,
                        contentDescription = "Pause playback",
                        tint = palette.accent,
                        modifier = Modifier.size(20.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Rounded.MusicNote,
                    contentDescription = null,
                    tint = palette.accent,
                    modifier = Modifier.size(16.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = palette.topBarContent,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (subtitle.isNotBlank()) {
                        Text(
                            text = subtitle,
                            style = MaterialTheme.typography.labelSmall,
                            color = palette.mutedMeta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                IconButton(
                    onClick = onClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Stop playback",
                        tint = palette.mutedMeta,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(2.dp),
                color = palette.accent,
                trackColor = palette.divider
            )
        }
    }
}
