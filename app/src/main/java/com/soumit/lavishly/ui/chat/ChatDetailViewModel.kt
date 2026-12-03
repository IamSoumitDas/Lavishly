package com.soumit.lavishly.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chat.ChatOutgoingAction
import com.soumit.lavishly.data.chat.GifItem
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.PollOption
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chat.StickerItem
import com.soumit.lavishly.data.chat.StickerPack
import com.soumit.lavishly.data.chat.VoiceAudioManager
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds

data class PendingMediaDraft(
    val localPath: String,
    val title: String,
    val isVideo: Boolean,
    val durationSeconds: Int = 0
)

data class ChatDetailUiState(
    val chat: ChatItem? = null,
    val messages: List<ChatMessage> = emptyList(),
    val scheduledMessages: List<ChatMessage> = emptyList(),
    val pinnedMessage: ChatMessage? = null,
    val stickerPacks: List<StickerPack> = emptyList(),
    val savedGifs: List<GifItem> = emptyList(),
    val pendingMediaDraft: PendingMediaDraft? = null,
    val pendingDeleteMessageIds: Set<String>? = null,
    val draftText: String = "",
    val replyingTo: ChatMessage? = null,
    val editingMessage: ChatMessage? = null,
    val selectedMessageIds: Set<String> = emptySet(),
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val searchMatchIds: List<String> = emptyList(),
    val currentSearchMatchIndex: Int = 0,
    val isEmojiPanelOpen: Boolean = false,
    val isAttachmentSheetOpen: Boolean = false,
    val isPollCreatorOpen: Boolean = false,
    val isSchedulePickerOpen: Boolean = false,
    val isScheduledQueueSheetOpen: Boolean = false,
    val isChatInfoOpen: Boolean = false,
    val isVideoNoteMode: Boolean = false,
    val isRecordingVideoNote: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val recordingSeconds: Int = 0,
    val playingVoiceMessageId: String? = null,
    val playingVoiceProgress: Float = 0f,
    val playingVideoNoteMessageId: String? = null,
    val contextMenuMessage: ChatMessage? = null,
    val forwardingMessage: ChatMessage? = null,
    val partnerActivityLabel: String? = null,
    val isPartnerTyping: Boolean = false,
    val highlightedMessageId: String? = null,
    val viewingMediaMessageId: String? = null,
    val nowEpochMillis: Long = System.currentTimeMillis(),
    val burningMessageIds: Set<String> = emptySet(),
    val isSelfDestructPickerOpen: Boolean = false,
    val isEncryptionKeySheetOpen: Boolean = false,
    val screenshotAlertBanner: String? = null,
    val snackbarMessage: String? = null,
    val unreadCount: Int = 0,
    val unreadDividerBeforeMessageId: String? = null
) {
    val isMultiSelectMode: Boolean get() = selectedMessageIds.isNotEmpty()
    val focusedSearchMessageId: String?
        get() = searchMatchIds.getOrNull(currentSearchMatchIndex)
}

private data class ChatDetailInteraction(
    val draftText: String = "",
    val pendingMediaDraft: PendingMediaDraft? = null,
    val pendingDeleteMessageIds: Set<String>? = null,
    val replyingToId: String? = null,
    val editingMessageId: String? = null,
    val selectedMessageIds: Set<String> = emptySet(),
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val currentSearchMatchIndex: Int = 0,
    val isEmojiPanelOpen: Boolean = false,
    val isAttachmentSheetOpen: Boolean = false,
    val isPollCreatorOpen: Boolean = false,
    val isSchedulePickerOpen: Boolean = false,
    val isScheduledQueueSheetOpen: Boolean = false,
    val isChatInfoOpen: Boolean = false,
    val isVideoNoteMode: Boolean = false,
    val isRecordingVideoNote: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val recordingSeconds: Int = 0,
    val playingVoiceMessageId: String? = null,
    val playingVoiceProgress: Float = 0f,
    val playingVideoNoteMessageId: String? = null,
    val contextMenuMessageId: String? = null,
    val forwardingMessageId: String? = null,
    val isPartnerTyping: Boolean = false,
    val highlightedMessageId: String? = null,
    val viewingMediaMessageId: String? = null,
    val burningMessageIds: Set<String> = emptySet(),
    val isSelfDestructPickerOpen: Boolean = false,
    val isEncryptionKeySheetOpen: Boolean = false,
    val screenshotAlertBanner: String? = null,
    val snackbarMessage: String? = null,
    val unreadCount: Int = 0,
    val unreadDividerBeforeMessageId: String? = null
)

private data class ChatFeedSnapshot(
    val chat: ChatItem?,
    val messages: List<ChatMessage>,
    val scheduledMessages: List<ChatMessage>,
    val partnerActivity: String?,
    val now: Long
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatDetailViewModel(
    private val messagesRepository: ChatMessagesRepository,
    private val voiceAudioManager: VoiceAudioManager? = null
) : ViewModel() {

    private val activeChatFlow = MutableStateFlow<ChatItem?>(null)
    private val interaction = MutableStateFlow(ChatDetailInteraction())
    private val clockMillisFlow = MutableStateFlow(System.currentTimeMillis())

    private val recordedAmplitudes = mutableListOf<Float>()
    private var recordingJob: Job? = null
    private var voicePlaybackJob: Job? = null
    private var highlightJob: Job? = null
    private var selfDestructMonitorJob: Job? = null
    private var draftSaveJob: Job? = null
    private var incomingReadJob: Job? = null
    private var lastTypingActionSentMs: Long = 0L
    private var lastObservedIncomingId: String? = null

    private var onChatSummaryChanged: ((String, String, String, Boolean, MessageDeliveryStatus) -> Unit)? = null
    private var onTimerChanged: ((String, Int) -> Unit)? = null

    private val activeMessagesFlow = activeChatFlow
        .filterNotNull()
        .flatMapLatest { chat -> messagesRepository.observeMessages(chat) }

    private val activeScheduledFlow = activeChatFlow
        .filterNotNull()
        .flatMapLatest { chat -> messagesRepository.observeScheduledMessages(chat) }

    private val activePartnerActivityFlow = activeChatFlow
        .filterNotNull()
        .flatMapLatest { chat -> messagesRepository.observePartnerActivity(chat.id) }

    private val messagesAndTimeFlow = combine(
        activeChatFlow,
        activeMessagesFlow,
        activeScheduledFlow,
        activePartnerActivityFlow,
        clockMillisFlow
    ) { chat, messages, scheduledMessages, partnerActivity, now ->
        ChatFeedSnapshot(chat, messages, scheduledMessages, partnerActivity, now)
    }

    val uiState: StateFlow<ChatDetailUiState> = combine(
        messagesAndTimeFlow,
        interaction,
        messagesRepository.observeStickerPacks(),
        messagesRepository.observeSavedGifs()
    ) { feed, ui, stickerPacks, savedGifs ->
        val chat = feed.chat
        val messages = feed.messages
        val scheduledMessages = feed.scheduledMessages
        val partnerActivity = feed.partnerActivity
        val now = feed.now
        val query = ui.searchQuery.trim().lowercase()
        val matches = if (ui.isSearchOpen && query.isNotEmpty()) {
            messages.filter { it.previewSnippet().lowercase().contains(query) }.map { it.id }
        } else {
            emptyList()
        }
        val clampedMatchIndex = if (matches.isEmpty()) 0 else ui.currentSearchMatchIndex.coerceIn(0, matches.lastIndex)

        ChatDetailUiState(
            chat = chat,
            messages = messages,
            scheduledMessages = scheduledMessages,
            pinnedMessage = messages.lastOrNull { it.isPinned },
            stickerPacks = stickerPacks,
            savedGifs = savedGifs,
            pendingMediaDraft = ui.pendingMediaDraft,
            pendingDeleteMessageIds = ui.pendingDeleteMessageIds,
            draftText = ui.draftText,
            replyingTo = messages.firstOrNull { it.id == ui.replyingToId },
            editingMessage = messages.firstOrNull { it.id == ui.editingMessageId },
            selectedMessageIds = ui.selectedMessageIds.intersect(messages.map { it.id }.toSet()),
            isSearchOpen = ui.isSearchOpen,
            searchQuery = ui.searchQuery,
            searchMatchIds = matches,
            currentSearchMatchIndex = clampedMatchIndex,
            isEmojiPanelOpen = ui.isEmojiPanelOpen,
            isAttachmentSheetOpen = ui.isAttachmentSheetOpen,
            isPollCreatorOpen = ui.isPollCreatorOpen,
            isSchedulePickerOpen = ui.isSchedulePickerOpen,
            isScheduledQueueSheetOpen = ui.isScheduledQueueSheetOpen,
            isChatInfoOpen = ui.isChatInfoOpen,
            isVideoNoteMode = ui.isVideoNoteMode,
            isRecordingVideoNote = ui.isRecordingVideoNote,
            isRecordingVoice = ui.isRecordingVoice,
            recordingSeconds = ui.recordingSeconds,
            playingVoiceMessageId = ui.playingVoiceMessageId,
            playingVoiceProgress = ui.playingVoiceProgress,
            playingVideoNoteMessageId = ui.playingVideoNoteMessageId,
            contextMenuMessage = messages.firstOrNull { it.id == ui.contextMenuMessageId },
            forwardingMessage = messages.firstOrNull { it.id == ui.forwardingMessageId },
            partnerActivityLabel = partnerActivity,
            isPartnerTyping = ui.isPartnerTyping || partnerActivity != null,
            highlightedMessageId = ui.highlightedMessageId,
            viewingMediaMessageId = ui.viewingMediaMessageId,
            nowEpochMillis = now,
            burningMessageIds = ui.burningMessageIds,
            isSelfDestructPickerOpen = ui.isSelfDestructPickerOpen,
            isEncryptionKeySheetOpen = ui.isEncryptionKeySheetOpen,
            screenshotAlertBanner = ui.screenshotAlertBanner,
            snackbarMessage = ui.snackbarMessage,
            unreadCount = ui.unreadCount,
            unreadDividerBeforeMessageId = ui.unreadDividerBeforeMessageId ?: if (ui.unreadCount > 0 && messages.isNotEmpty()) {
                val incoming = messages.filter { !it.isFromMe }
                (incoming.takeLast(ui.unreadCount).firstOrNull()
                    ?: messages.takeLast(ui.unreadCount.coerceAtMost(messages.size)).firstOrNull())?.id
            } else {
                null
            }
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatDetailUiState()
    )

    fun bindChat(
        chat: ChatItem,
        onSummaryUpdate: (String, String, String, Boolean, MessageDeliveryStatus) -> Unit,
        onSelfDestructTimerUpdate: (String, Int) -> Unit = { _, _ -> }
    ) {
        onChatSummaryChanged = onSummaryUpdate
        onTimerChanged = onSelfDestructTimerUpdate
        val isNewChat = activeChatFlow.value?.id != chat.id
        activeChatFlow.value = chat
        messagesRepository.markAllIncomingRead(chat.id)
        if (isNewChat) {
            draftSaveJob?.cancel()
            lastTypingActionSentMs = 0L
            lastObservedIncomingId = null
            stopVoicePlayback()
            cancelVoiceRecording()
            interaction.value = ChatDetailInteraction(
                draftText = chat.draftText.orEmpty(),
                unreadCount = chat.unreadCount.coerceAtLeast(0)
            )
        }
        startSelfDestructMonitor()
        startIncomingReadObserver()
    }

    private fun startIncomingReadObserver() {
        if (incomingReadJob?.isActive == true) return
        incomingReadJob = viewModelScope.launch {
            activeMessagesFlow.collect { messages ->
                val currentChat = activeChatFlow.value ?: return@collect
                val latestIncomingId = messages.lastOrNull { !it.isFromMe }?.id ?: return@collect
                if (lastObservedIncomingId == null) {
                    lastObservedIncomingId = latestIncomingId
                } else if (latestIncomingId != lastObservedIncomingId) {
                    lastObservedIncomingId = latestIncomingId
                    messagesRepository.markAllIncomingRead(currentChat.id)
                }
            }
        }
    }

    fun clearUnreadBadge() {
        if (interaction.value.unreadCount > 0) {
            interaction.update { it.copy(unreadCount = 0) }
        }
    }

    fun loadOlderMessages() {
        val chat = activeChatFlow.value ?: return
        messagesRepository.loadOlderMessages(chat.id)
    }

    private fun startSelfDestructMonitor() {
        if (selfDestructMonitorJob?.isActive == true) return
        selfDestructMonitorJob = viewModelScope.launch {
            activeMessagesFlow
                .map { messages -> messages.any { it.destructAtEpochMillis != null } }
                .distinctUntilChanged()
                .collectLatest { hasExpiringMessages ->
                    if (!hasExpiringMessages) return@collectLatest
                    while (true) {
                        delay(250.milliseconds)
                        val now = System.currentTimeMillis()
                        clockMillisFlow.value = now
                        val currentChat = activeChatFlow.value ?: continue
                        val currentMessages = uiState.value.messages
                        val alreadyBurning = interaction.value.burningMessageIds
                        val newlyExpired = currentMessages.filter { msg ->
                            val destructAt = msg.destructAtEpochMillis
                            destructAt != null && destructAt <= now && msg.id !in alreadyBurning
                        }
                        if (newlyExpired.isNotEmpty()) {
                            val expiredIds = newlyExpired.map { it.id }.toSet()
                            interaction.update { it.copy(burningMessageIds = it.burningMessageIds + expiredIds) }
                            viewModelScope.launch {
                                delay(420.milliseconds)
                                messagesRepository.deleteMessages(currentChat.id, expiredIds)
                                interaction.update { it.copy(burningMessageIds = it.burningMessageIds - expiredIds) }
                                syncLatestMessageSummary(currentChat.id)
                            }
                        }
                    }
                }
        }
    }

    fun updateActiveChatMeta(chat: ChatItem) {
        if (activeChatFlow.value?.id == chat.id) {
            activeChatFlow.value = chat
        }
    }

    fun onDraftChanged(text: String) {
        interaction.update { it.copy(draftText = text) }
        val chat = activeChatFlow.value ?: return
        val now = System.currentTimeMillis()
        if (text.isNotBlank() && interaction.value.editingMessageId == null) {
            if (now - lastTypingActionSentMs >= 4_000L) {
                lastTypingActionSentMs = now
                messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.TYPING)
            }
        } else if (text.isEmpty() && lastTypingActionSentMs != 0L) {
            lastTypingActionSentMs = 0L
            messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        }
        draftSaveJob?.cancel()
        draftSaveJob = viewModelScope.launch {
            delay(700.milliseconds)
            messagesRepository.saveDraft(chat.id, text)
        }
    }

    fun appendEmojiToDraft(emoji: String) {
        onDraftChanged(interaction.value.draftText + emoji)
    }

    fun toggleEmojiPanel() {
        val willOpen = !interaction.value.isEmojiPanelOpen
        if (willOpen) {
            messagesRepository.loadStickersAndGifs()
        } else {
            activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.CANCEL) }
        }
        interaction.update {
            it.copy(
                isEmojiPanelOpen = willOpen,
                isAttachmentSheetOpen = false
            )
        }
    }

    fun closeEmojiPanel() {
        if (interaction.value.isEmojiPanelOpen) {
            activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.CANCEL) }
        }
        interaction.update { it.copy(isEmojiPanelOpen = false) }
    }

    fun onChoosingStickerTab(choosing: Boolean) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.sendChatAction(
            chat.id,
            if (choosing) ChatOutgoingAction.CHOOSING_STICKER else ChatOutgoingAction.CANCEL
        )
    }

    fun sendCurrentDraft(isSilent: Boolean = false) {
        val chat = activeChatFlow.value ?: return
        val ui = interaction.value
        val text = ui.draftText.trim()
        if (text.isEmpty()) return

        draftSaveJob?.cancel()
        if (lastTypingActionSentMs != 0L) {
            lastTypingActionSentMs = 0L
            messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        }

        val editingId = ui.editingMessageId
        if (editingId != null) {
            messagesRepository.editMessage(chat.id, editingId, text)
            interaction.update {
                it.copy(
                    draftText = "",
                    editingMessageId = null,
                    snackbarMessage = "Message updated"
                )
            }
            syncLatestMessageSummary(chat.id)
            return
        }

        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(
                messageId = target.id,
                senderName = target.senderName,
                snippet = target.previewSnippet()
            )
        }

        val sent = messagesRepository.sendTextMessage(
            chatId = chat.id,
            text = text,
            replyTo = replyTarget,
            isSilent = isSilent,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        messagesRepository.saveDraft(chat.id, "")
        interaction.update {
            it.copy(
                draftText = "",
                replyingToId = null,
                unreadCount = 0,
                unreadDividerBeforeMessageId = null,
                snackbarMessage = if (isSilent) "Sent silently without sound" else null
            )
        }
        onChatSummaryChanged?.invoke(
            chat.id,
            sent.previewSnippet(),
            sent.timestamp,
            true,
            sent.deliveryStatus
        )
    }

    fun openSchedulePicker() {
        if (interaction.value.draftText.isBlank()) return
        interaction.update { it.copy(isSchedulePickerOpen = true) }
    }

    fun dismissSchedulePicker() {
        interaction.update { it.copy(isSchedulePickerOpen = false) }
    }

    fun scheduleCurrentDraft(scheduleAtEpochSeconds: Long?, sendWhenOnline: Boolean = false) {
        val chat = activeChatFlow.value ?: return
        val text = interaction.value.draftText.trim()
        if (text.isEmpty()) {
            interaction.update { it.copy(isSchedulePickerOpen = false) }
            return
        }
        draftSaveJob?.cancel()
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        messagesRepository.sendTextMessage(
            chatId = chat.id,
            text = text,
            replyTo = replyTarget,
            isSilent = false,
            selfDestructSeconds = activeTimerSeconds(chat),
            scheduleAtEpochSeconds = scheduleAtEpochSeconds,
            sendWhenOnline = sendWhenOnline
        )
        messagesRepository.saveDraft(chat.id, "")
        val statusMsg = if (sendWhenOnline) {
            "Scheduled to send when online"
        } else {
            "Message scheduled"
        }
        interaction.update {
            it.copy(
                draftText = "",
                replyingToId = null,
                isSchedulePickerOpen = false,
                snackbarMessage = statusMsg
            )
        }
    }

    fun openScheduledQueueSheet() {
        interaction.update { it.copy(isScheduledQueueSheetOpen = true) }
    }

    fun dismissScheduledQueueSheet() {
        interaction.update { it.copy(isScheduledQueueSheetOpen = false) }
    }

    fun sendScheduledNow(messageId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.sendScheduledMessageNow(chat.id, messageId)
        interaction.update { it.copy(snackbarMessage = "Scheduled message sent now") }
    }

    fun deleteScheduledMessage(messageId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.deleteScheduledMessages(chat.id, setOf(messageId))
        interaction.update { it.copy(snackbarMessage = "Scheduled message deleted") }
    }

    fun toggleComposerRecordMode() {
        interaction.update { it.copy(isVideoNoteMode = !it.isVideoNoteMode) }
    }

    fun openVideoNoteRecorder() {
        if (interaction.value.isRecordingVideoNote || interaction.value.isRecordingVoice) return
        activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.RECORDING_VIDEO) }
        interaction.update {
            it.copy(
                isRecordingVideoNote = true,
                isEmojiPanelOpen = false,
                isAttachmentSheetOpen = false
            )
        }
    }

    fun cancelVideoNoteRecorder() {
        activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.CANCEL) }
        interaction.update { it.copy(isRecordingVideoNote = false) }
    }

    fun sendRecordedVideoNote(
        videoPath: String,
        thumbnailPath: String?,
        durationSeconds: Int
    ) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        interaction.update { it.copy(isRecordingVideoNote = false) }
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.VideoNote(
                durationSeconds = durationSeconds.coerceIn(1, 60),
                localPath = videoPath,
                thumbnailPath = thumbnailPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun toggleVideoNotePlayback(messageId: String) {
        interaction.update {
            val next = if (it.playingVideoNoteMessageId == messageId) null else messageId
            it.copy(playingVideoNoteMessageId = next, playingVoiceMessageId = null)
        }
    }

    fun sendSticker(stickerEmoji: String, label: String) {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendTextMessage(
            chatId = chat.id,
            text = "$stickerEmoji  $label",
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendStickerItem(sticker: StickerItem) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendStickerMessage(
            chatId = chat.id,
            sticker = sticker,
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        ) ?: messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Sticker(
                emoji = sticker.emoji,
                width = sticker.width,
                height = sticker.height,
                localPath = sticker.localPath,
                thumbnailPath = sticker.thumbnailPath,
                isAnimated = sticker.isAnimated
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(replyingToId = null, isEmojiPanelOpen = false) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendGifItem(gif: GifItem) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendGifMessage(
            chatId = chat.id,
            gif = gif,
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        ) ?: messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Animation(
                durationSeconds = gif.durationSeconds,
                width = gif.width,
                height = gif.height,
                localPath = gif.localPath,
                thumbnailPath = gif.thumbnailPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(replyingToId = null, isEmojiPanelOpen = false) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun stagePickedMedia(
        localPath: String,
        title: String,
        isVideo: Boolean,
        durationSeconds: Int = 0
    ) {
        interaction.update {
            it.copy(
                isAttachmentSheetOpen = false,
                pendingMediaDraft = PendingMediaDraft(
                    localPath = localPath,
                    title = title,
                    isVideo = isVideo,
                    durationSeconds = durationSeconds
                )
            )
        }
    }

    fun dismissPendingMedia() {
        interaction.update { it.copy(pendingMediaDraft = null) }
    }

    fun confirmSendPendingMedia(caption: String) {
        val draft = interaction.value.pendingMediaDraft ?: return
        interaction.update { it.copy(pendingMediaDraft = null) }
        if (draft.isVideo) {
            sendPickedVideo(
                localPath = draft.localPath,
                title = draft.title,
                caption = caption.trim(),
                durationSeconds = draft.durationSeconds
            )
        } else {
            sendPickedPhoto(
                localPath = draft.localPath,
                title = draft.title,
                caption = caption.trim()
            )
        }
    }

    fun sendPickedPhoto(localPath: String, title: String = "Photo", caption: String = "") {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Photo(
                title = title,
                caption = caption,
                gradientStartHex = 0xFF006494L,
                gradientEndHex = 0xFF004E75L,
                localPath = localPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendPickedVideo(
        localPath: String,
        title: String = "Video",
        caption: String = "",
        durationSeconds: Int = 0
    ) {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Video(
                title = title,
                caption = caption,
                durationSeconds = durationSeconds.coerceAtLeast(0),
                localPath = localPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendPickedAudio(
        localPath: String,
        title: String,
        performer: String = "",
        durationSeconds: Int = 0,
        fileSize: String = ""
    ) {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Audio(
                title = title,
                performer = performer,
                durationSeconds = durationSeconds,
                fileSize = fileSize,
                localPath = localPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendSharedLocation(
        placeName: String,
        address: String,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        val chat = activeChatFlow.value ?: return
        val cleanedPlace = placeName.trim().ifBlank { "Shared Location" }
        val cleanedAddress = address.trim().ifBlank { "Location pin" }
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Location(
                placeName = cleanedPlace,
                address = cleanedAddress,
                latitude = latitude,
                longitude = longitude
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendSharedContact(name: String, phoneNumber: String) {
        val chat = activeChatFlow.value ?: return
        val cleanedName = name.trim()
        if (cleanedName.isEmpty()) return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Contact(
                name = cleanedName,
                phoneNumber = phoneNumber.trim()
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun downloadMedia(messageId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.downloadMessageMedia(chat.id, messageId)
        interaction.update { it.copy(snackbarMessage = "Downloading file...") }
    }

    fun sendPickedDocument(
        localPath: String,
        fileName: String,
        fileSize: String,
        mimeLabel: String
    ) {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Document(
                fileName = fileName,
                fileSize = fileSize,
                mimeLabel = mimeLabel,
                localPath = localPath
            ),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun createAndSendPoll(question: String, options: List<String>, isAnonymous: Boolean) {
        val chat = activeChatFlow.value ?: return
        val cleanedQuestion = question.trim()
        val cleanedOptions = options.map { it.trim() }.filter { it.isNotEmpty() }
        if (cleanedQuestion.isEmpty() || cleanedOptions.size < 2) return

        val poll = MessageContent.Poll(
            question = cleanedQuestion,
            options = cleanedOptions.mapIndexed { idx, label ->
                PollOption(id = "opt_$idx", text = label, votes = 0)
            },
            isAnonymous = isAnonymous
        )
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = poll,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isPollCreatorOpen = false, isAttachmentSheetOpen = false) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun startVoiceRecording() {
        if (interaction.value.isRecordingVoice) return
        recordingJob?.cancel()
        recordedAmplitudes.clear()
        if (voiceAudioManager != null && !voiceAudioManager.startRecording()) {
            interaction.update { it.copy(snackbarMessage = "Unable to access microphone for voice recording") }
            return
        }
        activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.RECORDING_VOICE) }
        interaction.update {
            it.copy(
                isRecordingVoice = true,
                recordingSeconds = 0,
                isEmojiPanelOpen = false
            )
        }
        recordingJob = viewModelScope.launch {
            var ticks = 0
            while (true) {
                delay(200.milliseconds)
                ticks++
                voiceAudioManager?.let {
                    recordedAmplitudes.add(it.currentNormalizedAmplitude())
                }
                if (ticks % 5 == 0) {
                    interaction.update { it.copy(recordingSeconds = it.recordingSeconds + 1) }
                }
            }
        }
    }

    fun cancelVoiceRecording() {
        recordingJob?.cancel()
        recordingJob = null
        recordedAmplitudes.clear()
        voiceAudioManager?.cancelRecording()
        if (interaction.value.isRecordingVoice) {
            activeChatFlow.value?.let { messagesRepository.sendChatAction(it.id, ChatOutgoingAction.CANCEL) }
        }
        interaction.update { it.copy(isRecordingVoice = false, recordingSeconds = 0) }
    }

    fun sendVoiceRecording() {
        val chat = activeChatFlow.value ?: return
        recordingJob?.cancel()
        recordingJob = null
        messagesRepository.sendChatAction(chat.id, ChatOutgoingAction.CANCEL)
        val recorded = voiceAudioManager?.stopRecording()
        val fallbackSeconds = interaction.value.recordingSeconds
        val sampledWaveform = normalizeWaveform(recordedAmplitudes.toList())
        recordedAmplitudes.clear()
        interaction.update { it.copy(isRecordingVoice = false, recordingSeconds = 0) }

        if (voiceAudioManager != null && recorded == null) {
            interaction.update { it.copy(snackbarMessage = "Voice recording was too short") }
            return
        }

        val seconds = (recorded?.durationSeconds ?: fallbackSeconds).coerceAtLeast(1)
        val waveform = sampledWaveform ?: List(14) { Random.nextFloat() * 0.7f + 0.25f }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.VoiceNote(
                durationSeconds = seconds,
                waveform = waveform,
                localPath = recorded?.filePath
            ),
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun toggleVoicePlayback(message: ChatMessage) {
        val localPath: String?
        val durationSeconds: Int
        val downloadingMsg: String
        when (val content = message.content) {
            is MessageContent.VoiceNote -> {
                localPath = content.localPath
                durationSeconds = content.durationSeconds
                downloadingMsg = "Voice note audio is still downloading"
            }
            is MessageContent.Audio -> {
                localPath = content.localPath
                durationSeconds = content.durationSeconds
                downloadingMsg = "Audio track is still downloading"
            }
            else -> return
        }
        val currentId = interaction.value.playingVoiceMessageId
        if (currentId == message.id) {
            stopVoicePlayback()
            return
        }
        stopVoicePlayback()

        if (voiceAudioManager != null && localPath != null) {
            val started = voiceAudioManager.startPlayback(localPath) {
                voicePlaybackJob?.cancel()
                voicePlaybackJob = null
                interaction.update { it.copy(playingVoiceMessageId = null, playingVoiceProgress = 0f) }
            }
            if (!started) {
                interaction.update { it.copy(snackbarMessage = downloadingMsg) }
                return
            }
            interaction.update {
                it.copy(playingVoiceMessageId = message.id, playingVoiceProgress = 0f)
            }
            voicePlaybackJob = viewModelScope.launch {
                while (interaction.value.playingVoiceMessageId == message.id) {
                    delay(80.milliseconds)
                    val progress = voiceAudioManager.playbackProgress()
                    interaction.update { it.copy(playingVoiceProgress = progress) }
                }
            }
            return
        }

        interaction.update {
            it.copy(playingVoiceMessageId = message.id, playingVoiceProgress = 0f)
        }
        voicePlaybackJob = viewModelScope.launch {
            val steps = (durationSeconds.coerceAtLeast(2) * 10)
            for (i in 1..steps) {
                delay(100.milliseconds)
                interaction.update { it.copy(playingVoiceProgress = i.toFloat() / steps) }
            }
            stopVoicePlayback()
        }
    }

    private fun stopVoicePlayback() {
        voicePlaybackJob?.cancel()
        voicePlaybackJob = null
        voiceAudioManager?.stopPlayback()
        interaction.update { it.copy(playingVoiceMessageId = null, playingVoiceProgress = 0f) }
    }

    private fun normalizeWaveform(samples: List<Float>): List<Float>? {
        if (samples.isEmpty()) return null
        val targetCount = 14
        return List(targetCount) { idx ->
            val start = (idx * samples.size) / targetCount
            val end = (((idx + 1) * samples.size) / targetCount).coerceAtLeast(start + 1).coerceAtMost(samples.size)
            val slice = samples.subList(start, end)
            (slice.average().toFloat()).coerceIn(0.2f, 1.0f)
        }
    }

    override fun onCleared() {
        voiceAudioManager?.cancelRecording()
        voiceAudioManager?.stopPlayback()
    }

    fun openAttachmentSheet() {
        interaction.update { it.copy(isAttachmentSheetOpen = true, isEmojiPanelOpen = false) }
    }

    fun dismissAttachmentSheet() {
        interaction.update { it.copy(isAttachmentSheetOpen = false) }
    }

    fun openPollCreator() {
        interaction.update { it.copy(isAttachmentSheetOpen = false, isPollCreatorOpen = true) }
    }

    fun dismissPollCreator() {
        interaction.update { it.copy(isPollCreatorOpen = false) }
    }

    fun startReplyingTo(message: ChatMessage) {
        interaction.update {
            it.copy(
                replyingToId = message.id,
                editingMessageId = null,
                contextMenuMessageId = null
            )
        }
    }

    fun startEditing(message: ChatMessage) {
        val text = (message.content as? MessageContent.Text)?.text ?: return
        interaction.update {
            it.copy(
                editingMessageId = message.id,
                replyingToId = null,
                draftText = text,
                contextMenuMessageId = null
            )
        }
    }

    fun clearReplyOrEdit() {
        val wasEditing = interaction.value.editingMessageId != null
        interaction.update {
            it.copy(
                replyingToId = null,
                editingMessageId = null,
                draftText = if (wasEditing) "" else it.draftText
            )
        }
    }

    fun openContextMenu(message: ChatMessage) {
        if (interaction.value.selectedMessageIds.isNotEmpty()) {
            toggleMessageSelection(message.id)
        } else {
            interaction.update { it.copy(contextMenuMessageId = message.id) }
        }
    }

    fun dismissContextMenu() {
        interaction.update { it.copy(contextMenuMessageId = null) }
    }

    fun toggleReaction(messageId: String, emoji: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.toggleReaction(chat.id, messageId, emoji)
        interaction.update { it.copy(contextMenuMessageId = null) }
    }

    fun togglePinMessage(messageId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.togglePinMessage(chat.id, messageId)
        interaction.update { it.copy(contextMenuMessageId = null) }
    }

    fun votePoll(messageId: String, optionId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.votePoll(chat.id, messageId, optionId)
    }

    fun toggleMessageSelection(messageId: String) {
        interaction.update { ui ->
            val next = if (messageId in ui.selectedMessageIds) {
                ui.selectedMessageIds - messageId
            } else {
                ui.selectedMessageIds + messageId
            }
            ui.copy(selectedMessageIds = next, contextMenuMessageId = null)
        }
    }

    fun clearSelection() {
        interaction.update { it.copy(selectedMessageIds = emptySet()) }
    }

    fun deleteSelectedMessages() {
        val chat = activeChatFlow.value ?: return
        val ids = interaction.value.selectedMessageIds
        if (ids.isEmpty()) return
        messagesRepository.deleteMessages(chat.id, ids)
        interaction.update {
            it.copy(
                selectedMessageIds = emptySet(),
                snackbarMessage = "Deleted ${ids.size} message(s)"
            )
        }
        syncLatestMessageSummary(chat.id)
    }

    fun deleteSingleMessage(messageId: String) {
        val chat = activeChatFlow.value ?: return
        messagesRepository.deleteMessages(chat.id, setOf(messageId))
        interaction.update {
            it.copy(contextMenuMessageId = null, snackbarMessage = "Message deleted")
        }
        syncLatestMessageSummary(chat.id)
    }

    fun requestDeleteSingle(messageId: String) {
        interaction.update {
            it.copy(contextMenuMessageId = null, pendingDeleteMessageIds = setOf(messageId))
        }
    }

    fun requestDeleteSelected() {
        val ids = interaction.value.selectedMessageIds
        if (ids.isEmpty()) return
        interaction.update { it.copy(pendingDeleteMessageIds = ids) }
    }

    fun dismissDeleteConfirmation() {
        interaction.update { it.copy(pendingDeleteMessageIds = null) }
    }

    fun confirmDeleteMessages(revokeForAll: Boolean) {
        val chat = activeChatFlow.value ?: return
        val ids = interaction.value.pendingDeleteMessageIds ?: return
        if (ids.isEmpty()) {
            interaction.update { it.copy(pendingDeleteMessageIds = null) }
            return
        }
        messagesRepository.deleteMessages(chat.id, ids, revokeForAll)
        interaction.update {
            it.copy(
                pendingDeleteMessageIds = null,
                selectedMessageIds = it.selectedMessageIds - ids,
                snackbarMessage = if (ids.size == 1) "Message deleted" else "Deleted ${ids.size} message(s)"
            )
        }
        syncLatestMessageSummary(chat.id)
    }

    fun openForwardPicker(message: ChatMessage) {
        if (activeChatFlow.value?.chatType == ChatType.SECRET) {
            interaction.update {
                it.copy(
                    contextMenuMessageId = null,
                    snackbarMessage = "Forwarding is disabled in Secret Chats"
                )
            }
            return
        }
        interaction.update {
            it.copy(forwardingMessageId = message.id, contextMenuMessageId = null)
        }
    }

    fun dismissForwardPicker() {
        interaction.update { it.copy(forwardingMessageId = null) }
    }

    fun forwardMessageTo(targetChat: ChatItem) {
        val sourceMessage = uiState.value.forwardingMessage ?: return
        val forwarded = messagesRepository.forwardMessage(
            targetChatId = targetChat.id,
            sourceChatId = sourceMessage.chatId,
            sourceMessage = sourceMessage
        )
        onChatSummaryChanged?.invoke(
            targetChat.id,
            forwarded.previewSnippet(),
            forwarded.timestamp,
            true,
            forwarded.deliveryStatus
        )
        interaction.update {
            it.copy(
                forwardingMessageId = null,
                snackbarMessage = "Forwarded to ${targetChat.title}"
            )
        }
    }

    fun openSearch() {
        interaction.update { it.copy(isSearchOpen = true, searchQuery = "", currentSearchMatchIndex = 0) }
    }

    fun searchMentionOrHashtag(token: String) {
        val cleaned = token.trim()
        if (cleaned.isEmpty()) return
        interaction.update {
            it.copy(
                isSearchOpen = true,
                searchQuery = cleaned,
                currentSearchMatchIndex = 0,
                isChatInfoOpen = false
            )
        }
    }

    fun closeSearch() {
        interaction.update { it.copy(isSearchOpen = false, searchQuery = "", currentSearchMatchIndex = 0) }
    }

    fun onSearchQueryChanged(query: String) {
        interaction.update { it.copy(searchQuery = query, currentSearchMatchIndex = 0) }
    }

    fun nextSearchMatch() {
        val count = uiState.value.searchMatchIds.size
        if (count == 0) return
        interaction.update {
            it.copy(currentSearchMatchIndex = (it.currentSearchMatchIndex + 1) % count)
        }
    }

    fun previousSearchMatch() {
        val count = uiState.value.searchMatchIds.size
        if (count == 0) return
        interaction.update {
            val prev = if (it.currentSearchMatchIndex - 1 < 0) count - 1 else it.currentSearchMatchIndex - 1
            it.copy(currentSearchMatchIndex = prev)
        }
    }

    fun openChatInfo() {
        interaction.update { it.copy(isChatInfoOpen = true) }
    }

    fun closeChatInfo() {
        interaction.update { it.copy(isChatInfoOpen = false) }
    }

    fun openMediaViewer(messageId: String) {
        interaction.update { it.copy(viewingMediaMessageId = messageId, isChatInfoOpen = false) }
    }

    fun closeMediaViewer() {
        interaction.update { it.copy(viewingMediaMessageId = null) }
    }

    fun clearHistory() {
        val chat = activeChatFlow.value ?: return
        messagesRepository.clearHistory(chat.id)
        interaction.update { it.copy(snackbarMessage = "Chat history cleared") }
        onChatSummaryChanged?.invoke(chat.id, "No messages", "Now", false, MessageDeliveryStatus.NONE)
    }

    fun highlightMessage(messageId: String) {
        highlightJob?.cancel()
        interaction.update { it.copy(highlightedMessageId = messageId) }
        highlightJob = viewModelScope.launch {
            delay(1600.milliseconds)
            interaction.update { it.copy(highlightedMessageId = null) }
        }
    }

    fun showSnackbar(message: String) {
        interaction.update { it.copy(snackbarMessage = message) }
    }

    fun clearSnackbar() {
        interaction.update { it.copy(snackbarMessage = null) }
    }

    fun openSelfDestructPicker() {
        interaction.update { it.copy(isSelfDestructPickerOpen = true) }
    }

    fun dismissSelfDestructPicker() {
        interaction.update { it.copy(isSelfDestructPickerOpen = false) }
    }

    fun setSelfDestructTimer(seconds: Int) {
        val chat = activeChatFlow.value ?: return
        activeChatFlow.update { it?.copy(selfDestructSeconds = seconds) }
        onTimerChanged?.invoke(chat.id, seconds)
        val label = if (seconds == 0) "Off" else "${seconds}s"
        interaction.update {
            it.copy(
                isSelfDestructPickerOpen = false,
                snackbarMessage = "Self-destruct timer set to $label"
            )
        }
    }

    fun openEncryptionKeySheet() {
        interaction.update { it.copy(isEncryptionKeySheetOpen = true) }
    }

    fun dismissEncryptionKeySheet() {
        interaction.update { it.copy(isEncryptionKeySheetOpen = false) }
    }

    fun dismissScreenshotAlert() {
        interaction.update { it.copy(screenshotAlertBanner = null) }
    }

    private fun activeTimerSeconds(chat: ChatItem): Int =
        if (chat.chatType == ChatType.SECRET) chat.selfDestructSeconds else 0

    private fun syncLatestMessageSummary(chatId: String) {
        val last = uiState.value.messages.lastOrNull()
        if (last != null) {
            onChatSummaryChanged?.invoke(
                chatId,
                last.previewSnippet(),
                last.timestamp,
                last.isFromMe,
                last.deliveryStatus
            )
        }
    }
}
