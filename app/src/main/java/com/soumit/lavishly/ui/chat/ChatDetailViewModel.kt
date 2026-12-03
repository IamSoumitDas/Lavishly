package com.soumit.lavishly.ui.chat

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.PollOption
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chat.SimulatedChatMessagesRepository
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.random.Random
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

data class ChatDetailUiState(
    val chat: ChatItem? = null,
    val messages: List<ChatMessage> = emptyList(),
    val pinnedMessage: ChatMessage? = null,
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
    val isChatInfoOpen: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val recordingSeconds: Int = 0,
    val playingVoiceMessageId: String? = null,
    val playingVoiceProgress: Float = 0f,
    val contextMenuMessage: ChatMessage? = null,
    val forwardingMessage: ChatMessage? = null,
    val isPartnerTyping: Boolean = false,
    val highlightedMessageId: String? = null,
    val viewingMediaMessageId: String? = null,
    val nowEpochMillis: Long = System.currentTimeMillis(),
    val burningMessageIds: Set<String> = emptySet(),
    val isSelfDestructPickerOpen: Boolean = false,
    val isEncryptionKeySheetOpen: Boolean = false,
    val screenshotAlertBanner: String? = null,
    val snackbarMessage: String? = null
) {
    val isMultiSelectMode: Boolean get() = selectedMessageIds.isNotEmpty()
    val focusedSearchMessageId: String?
        get() = searchMatchIds.getOrNull(currentSearchMatchIndex)
}

private data class ChatDetailInteraction(
    val draftText: String = "",
    val replyingToId: String? = null,
    val editingMessageId: String? = null,
    val selectedMessageIds: Set<String> = emptySet(),
    val isSearchOpen: Boolean = false,
    val searchQuery: String = "",
    val currentSearchMatchIndex: Int = 0,
    val isEmojiPanelOpen: Boolean = false,
    val isAttachmentSheetOpen: Boolean = false,
    val isPollCreatorOpen: Boolean = false,
    val isChatInfoOpen: Boolean = false,
    val isRecordingVoice: Boolean = false,
    val recordingSeconds: Int = 0,
    val playingVoiceMessageId: String? = null,
    val playingVoiceProgress: Float = 0f,
    val contextMenuMessageId: String? = null,
    val forwardingMessageId: String? = null,
    val isPartnerTyping: Boolean = false,
    val highlightedMessageId: String? = null,
    val viewingMediaMessageId: String? = null,
    val burningMessageIds: Set<String> = emptySet(),
    val isSelfDestructPickerOpen: Boolean = false,
    val isEncryptionKeySheetOpen: Boolean = false,
    val screenshotAlertBanner: String? = null,
    val snackbarMessage: String? = null
)

@OptIn(ExperimentalCoroutinesApi::class)
class ChatDetailViewModel(
    private val messagesRepository: ChatMessagesRepository = SimulatedChatMessagesRepository()
) : ViewModel() {

    private val activeChatFlow = MutableStateFlow<ChatItem?>(null)
    private val interaction = MutableStateFlow(ChatDetailInteraction())
    private val clockMillisFlow = MutableStateFlow(System.currentTimeMillis())

    private var recordingJob: Job? = null
    private var voicePlaybackJob: Job? = null
    private var replySimulationJob: Job? = null
    private var highlightJob: Job? = null
    private var selfDestructMonitorJob: Job? = null

    private var onChatSummaryChanged: ((String, String, String, Boolean, MessageDeliveryStatus) -> Unit)? = null
    private var onTimerChanged: ((String, Int) -> Unit)? = null

    private val activeMessagesFlow = activeChatFlow
        .filterNotNull()
        .flatMapLatest { chat -> messagesRepository.observeMessages(chat) }

    val uiState: StateFlow<ChatDetailUiState> = combine(
        activeChatFlow,
        activeMessagesFlow,
        interaction,
        clockMillisFlow
    ) { chat, messages, ui, now ->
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
            pinnedMessage = messages.lastOrNull { it.isPinned },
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
            isChatInfoOpen = ui.isChatInfoOpen,
            isRecordingVoice = ui.isRecordingVoice,
            recordingSeconds = ui.recordingSeconds,
            playingVoiceMessageId = ui.playingVoiceMessageId,
            playingVoiceProgress = ui.playingVoiceProgress,
            contextMenuMessage = messages.firstOrNull { it.id == ui.contextMenuMessageId },
            forwardingMessage = messages.firstOrNull { it.id == ui.forwardingMessageId },
            isPartnerTyping = ui.isPartnerTyping,
            highlightedMessageId = ui.highlightedMessageId,
            viewingMediaMessageId = ui.viewingMediaMessageId,
            nowEpochMillis = now,
            burningMessageIds = ui.burningMessageIds,
            isSelfDestructPickerOpen = ui.isSelfDestructPickerOpen,
            isEncryptionKeySheetOpen = ui.isEncryptionKeySheetOpen,
            screenshotAlertBanner = ui.screenshotAlertBanner,
            snackbarMessage = ui.snackbarMessage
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
            stopVoicePlayback()
            cancelVoiceRecording()
            replySimulationJob?.cancel()
            interaction.value = ChatDetailInteraction()
        }
        startSelfDestructMonitor()
    }

    private fun startSelfDestructMonitor() {
        if (selfDestructMonitorJob?.isActive == true) return
        selfDestructMonitorJob = viewModelScope.launch {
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
                    launch {
                        delay(420.milliseconds)
                        messagesRepository.deleteMessages(currentChat.id, expiredIds)
                        interaction.update { it.copy(burningMessageIds = it.burningMessageIds - expiredIds) }
                        syncLatestMessageSummary(currentChat.id)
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
    }

    fun appendEmojiToDraft(emoji: String) {
        interaction.update { it.copy(draftText = it.draftText + emoji) }
    }

    fun toggleEmojiPanel() {
        interaction.update {
            it.copy(
                isEmojiPanelOpen = !it.isEmojiPanelOpen,
                isAttachmentSheetOpen = false
            )
        }
    }

    fun closeEmojiPanel() {
        interaction.update { it.copy(isEmojiPanelOpen = false) }
    }

    fun sendCurrentDraft(isSilent: Boolean = false) {
        val chat = activeChatFlow.value ?: return
        val ui = interaction.value
        val text = ui.draftText.trim()
        if (text.isEmpty()) return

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
        interaction.update {
            it.copy(
                draftText = "",
                replyingToId = null,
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
        maybeSimulatePartnerReply(chat, text)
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

    fun sendPhotoAttachment(title: String, caption: String, startHex: Long, endHex: Long) {
        val chat = activeChatFlow.value ?: return
        val replyTarget = uiState.value.replyingTo?.let { target ->
            ReplyPreview(target.id, target.senderName, target.previewSnippet())
        }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Photo(title, caption, startHex, endHex),
            replyTo = replyTarget,
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
        maybeSimulatePartnerReply(chat, "photo")
    }

    fun sendDocumentAttachment(fileName: String, fileSize: String, mimeLabel: String) {
        val chat = activeChatFlow.value ?: return
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Document(fileName, fileSize, mimeLabel),
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        interaction.update { it.copy(isAttachmentSheetOpen = false, replyingToId = null) }
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
    }

    fun sendLocationAttachment(placeName: String, address: String) {
        val chat = activeChatFlow.value ?: return
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.Location(placeName, address),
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
        interaction.update {
            it.copy(
                isRecordingVoice = true,
                recordingSeconds = 0,
                isEmojiPanelOpen = false
            )
        }
        recordingJob = viewModelScope.launch {
            while (true) {
                delay(1.seconds)
                interaction.update { it.copy(recordingSeconds = it.recordingSeconds + 1) }
            }
        }
    }

    fun cancelVoiceRecording() {
        recordingJob?.cancel()
        recordingJob = null
        interaction.update { it.copy(isRecordingVoice = false, recordingSeconds = 0) }
    }

    fun sendVoiceRecording() {
        val chat = activeChatFlow.value ?: return
        val seconds = interaction.value.recordingSeconds.coerceAtLeast(1)
        cancelVoiceRecording()

        val waveform = List(14) { Random.nextFloat() * 0.7f + 0.25f }
        val sent = messagesRepository.sendContentMessage(
            chatId = chat.id,
            content = MessageContent.VoiceNote(durationSeconds = seconds, waveform = waveform),
            selfDestructSeconds = activeTimerSeconds(chat)
        )
        onChatSummaryChanged?.invoke(chat.id, sent.previewSnippet(), sent.timestamp, true, sent.deliveryStatus)
        maybeSimulatePartnerReply(chat, "voice note")
    }

    fun toggleVoicePlayback(message: ChatMessage) {
        val content = message.content as? MessageContent.VoiceNote ?: return
        val currentId = interaction.value.playingVoiceMessageId
        if (currentId == message.id) {
            stopVoicePlayback()
            return
        }
        stopVoicePlayback()
        interaction.update {
            it.copy(playingVoiceMessageId = message.id, playingVoiceProgress = 0f)
        }
        voicePlaybackJob = viewModelScope.launch {
            val steps = (content.durationSeconds.coerceAtLeast(2) * 10)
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
        interaction.update { it.copy(playingVoiceMessageId = null, playingVoiceProgress = 0f) }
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
        val fromName = if (sourceMessage.isFromMe) "You" else sourceMessage.senderName
        val forwarded = messagesRepository.sendContentMessage(
            chatId = targetChat.id,
            content = sourceMessage.content,
            forwardedFrom = fromName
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

    fun triggerScreenshotAlertPreview() {
        interaction.update {
            it.copy(
                screenshotAlertBanner = "Screenshot attempt blocked by FLAG_SECURE & logged"
            )
        }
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

    private fun maybeSimulatePartnerReply(chat: ChatItem, userPrompt: String) {
        if (!messagesRepository.supportsSimulatedReplies) return
        if (chat.chatType == ChatType.SAVED_MESSAGES || chat.chatType == ChatType.CHANNEL) return
        replySimulationJob?.cancel()
        replySimulationJob = viewModelScope.launch {
            delay(650.milliseconds)
            interaction.update { it.copy(isPartnerTyping = true) }
            delay(1300.milliseconds)
            val replyText = when {
                chat.chatType == ChatType.SECRET -> "E2E reply received! Burn timer: ${if (chat.selfDestructSeconds > 0) "${chat.selfDestructSeconds}s" else "Off"}."
                chat.chatType == ChatType.BOT -> "Bot command received: \"$userPrompt\" ✅"
                userPrompt.equals("photo", ignoreCase = true) -> "Love how crisp that looks in Material You!"
                userPrompt.equals("voice note", ignoreCase = true) -> "Got your voice note — listening right now!"
                userPrompt.contains("?") -> "Good question! Everything in Lavishly is feeling super smooth."
                else -> "Got it! Loving these Expressive M3 bubbles."
            }
            val senderName = if (chat.chatType == ChatType.GROUP) "Maya Lin" else chat.title
            val reply = messagesRepository.receiveSimulatedReply(
                chatId = chat.id,
                senderName = senderName,
                senderColorHex = chat.avatarColorHex,
                text = replyText,
                selfDestructSeconds = activeTimerSeconds(chat)
            )
            interaction.update { it.copy(isPartnerTyping = false) }
            onChatSummaryChanged?.invoke(
                chat.id,
                reply.previewSnippet(),
                reply.timestamp,
                false,
                MessageDeliveryStatus.NONE
            )
        }
    }
}
