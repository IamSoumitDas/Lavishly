package com.soumit.lavishly.ui.chat

import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.RecordedVoiceNote
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chat.VoiceAudioManager
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatDetailViewModelTest {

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
    fun sendEditAndPagination_updateStateAndInvokeRepository() = runTest {
        val repo = FakeMessagesRepository()
        val voice = FakeVoiceAudioManager()
        val vm = ChatDetailViewModel(repo, voice)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        var lastSummaryText = ""
        val chat = ChatItem(id = "c1", title = "Alice", lastMessage = "", timestamp = "Now")
        vm.bindChat(chat, { _, msg, _, _, _ -> lastSummaryText = msg })

        vm.onDraftChanged("Hello Lavishly")
        vm.sendCurrentDraft()
        assertEquals("", vm.uiState.value.draftText)
        assertEquals("Hello Lavishly", lastSummaryText)
        assertEquals(1, vm.uiState.value.messages.size)

        val msg = vm.uiState.value.messages.first()
        vm.startEditing(msg)
        vm.onDraftChanged("Hello Edited")
        vm.sendCurrentDraft()
        assertEquals("Hello Edited", (vm.uiState.value.messages.first().content as MessageContent.Text).text)

        vm.loadOlderMessages()
        assertEquals(listOf("c1"), repo.loadedOlderChatIds)
        collectJob.cancel()
    }

    @Test
    fun voiceRecordingAndMediaSend_attachLocalPaths() = runTest {
        val repo = FakeMessagesRepository()
        val voice = FakeVoiceAudioManager()
        val vm = ChatDetailViewModel(repo, voice)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        val chat = ChatItem(id = "c1", title = "Alice", lastMessage = "", timestamp = "Now")
        vm.bindChat(chat, { _, _, _, _, _ -> })

        vm.startVoiceRecording()
        assertTrue(vm.uiState.value.isRecordingVoice)
        vm.sendVoiceRecording()
        assertTrue(vm.uiState.value.messages.last().content is MessageContent.VoiceNote)
        assertEquals(
            "/tmp/voice.ogg",
            (vm.uiState.value.messages.last().content as MessageContent.VoiceNote).localPath
        )

        vm.sendPickedPhoto("/tmp/pic.jpg", "pic")
        assertEquals(
            "/tmp/pic.jpg",
            (vm.uiState.value.messages.last().content as MessageContent.Photo).localPath
        )

        vm.sendPickedDocument("/tmp/spec.pdf", "spec.pdf", "1.2 MB", "PDF")
        assertEquals(
            "/tmp/spec.pdf",
            (vm.uiState.value.messages.last().content as MessageContent.Document).localPath
        )

        collectJob.cancel()
    }

    @Test
    fun forwardMessage_blockedInSecretChatAndForwardedInNormalChat() = runTest {
        val repo = FakeMessagesRepository()
        val vm = ChatDetailViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        val secretChat = ChatItem(
            id = "sec1",
            title = "Secret",
            lastMessage = "",
            timestamp = "Now",
            chatType = ChatType.SECRET
        )
        vm.bindChat(secretChat, { _, _, _, _, _ -> })
        vm.onDraftChanged("Confidential")
        vm.sendCurrentDraft()
        val secretMsg = vm.uiState.value.messages.first()
        vm.openForwardPicker(secretMsg)
        assertEquals("Forwarding is disabled in Secret Chats", vm.uiState.value.snackbarMessage)

        val normalChat = ChatItem(id = "c1", title = "Alice", lastMessage = "", timestamp = "Now")
        val targetChat = ChatItem(id = "c2", title = "Bob", lastMessage = "", timestamp = "Now")
        vm.bindChat(normalChat, { _, _, _, _, _ -> })
        vm.onDraftChanged("Shareable")
        vm.sendCurrentDraft()
        val normalMsg = vm.uiState.value.messages.first()
        vm.openForwardPicker(normalMsg)
        vm.forwardMessageTo(targetChat)
        assertEquals(1, repo.forwardedCalls.size)
        assertEquals("c2", repo.forwardedCalls.first().first)

        collectJob.cancel()
    }

    private class FakeVoiceAudioManager : VoiceAudioManager {
        override fun startRecording(): Boolean = true
        override fun currentNormalizedAmplitude(): Float = 0.6f
        override fun stopRecording(): RecordedVoiceNote = RecordedVoiceNote("/tmp/voice.ogg", 4)
        override fun cancelRecording() {}
        override fun startPlayback(filePath: String, onCompletion: () -> Unit): Boolean = true
        override fun playbackProgress(): Float = 0.5f
        override fun stopPlayback() {}
    }

    private class FakeMessagesRepository : ChatMessagesRepository {
        private val store = MutableStateFlow<Map<String, List<ChatMessage>>>(emptyMap())
        private var nextId = 1
        val loadedOlderChatIds = mutableListOf<String>()
        val forwardedCalls = mutableListOf<Pair<String, String>>()

        override fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>> =
            store.map { it[chat.id].orEmpty() }

        override fun loadOlderMessages(chatId: String) {
            loadedOlderChatIds.add(chatId)
        }

        override fun sendTextMessage(
            chatId: String,
            text: String,
            replyTo: ReplyPreview?,
            isSilent: Boolean,
            selfDestructSeconds: Int
        ): ChatMessage = sendContentMessage(chatId, MessageContent.Text(text), replyTo, null, selfDestructSeconds)

        override fun sendContentMessage(
            chatId: String,
            content: MessageContent,
            replyTo: ReplyPreview?,
            forwardedFrom: String?,
            selfDestructSeconds: Int
        ): ChatMessage {
            val msg = ChatMessage(
                id = "m_${nextId++}",
                chatId = chatId,
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "Now",
                content = content,
                deliveryStatus = MessageDeliveryStatus.SENT,
                forwardedFrom = forwardedFrom,
                replyTo = replyTo
            )
            store.update { map ->
                val list = map[chatId].orEmpty() + msg
                map + (chatId to list)
            }
            return msg
        }

        override fun forwardMessage(
            targetChatId: String,
            sourceChatId: String,
            sourceMessage: ChatMessage
        ): ChatMessage {
            forwardedCalls.add(targetChatId to sourceChatId)
            return super.forwardMessage(targetChatId, sourceChatId, sourceMessage)
        }

        override fun editMessage(chatId: String, messageId: String, newText: String) {
            store.update { map ->
                val updated = map[chatId].orEmpty().map {
                    if (it.id == messageId) it.copy(content = MessageContent.Text(newText), isEdited = true) else it
                }
                map + (chatId to updated)
            }
        }

        override fun deleteMessages(chatId: String, messageIds: Set<String>) {
            store.update { map ->
                val filtered = map[chatId].orEmpty().filterNot { it.id in messageIds }
                map + (chatId to filtered)
            }
        }

        override fun toggleReaction(chatId: String, messageId: String, emoji: String) {}
        override fun togglePinMessage(chatId: String, messageId: String) {}
        override fun votePoll(chatId: String, messageId: String, optionId: String) {}
        override fun markAllIncomingRead(chatId: String) {}
        override fun clearHistory(chatId: String) {
            store.update { it + (chatId to emptyList()) }
        }
    }
}
