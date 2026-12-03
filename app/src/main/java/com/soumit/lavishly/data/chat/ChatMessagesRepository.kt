package com.soumit.lavishly.data.chat

import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

interface ChatMessagesRepository {
    val supportsSimulatedReplies: Boolean
        get() = true

    fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>>
    fun sendTextMessage(
        chatId: String,
        text: String,
        replyTo: ReplyPreview? = null,
        isSilent: Boolean = false,
        selfDestructSeconds: Int = 0
    ): ChatMessage

    fun sendContentMessage(
        chatId: String,
        content: MessageContent,
        replyTo: ReplyPreview? = null,
        forwardedFrom: String? = null,
        selfDestructSeconds: Int = 0
    ): ChatMessage

    fun receiveSimulatedReply(
        chatId: String,
        senderName: String,
        senderColorHex: Long,
        text: String,
        selfDestructSeconds: Int = 0
    ): ChatMessage

    fun editMessage(chatId: String, messageId: String, newText: String)
    fun deleteMessages(chatId: String, messageIds: Set<String>)
    fun toggleReaction(chatId: String, messageId: String, emoji: String)
    fun togglePinMessage(chatId: String, messageId: String)
    fun votePoll(chatId: String, messageId: String, optionId: String)
    fun markAllIncomingRead(chatId: String)
    fun clearHistory(chatId: String)
}

class SimulatedChatMessagesRepository : ChatMessagesRepository {

    private val messagesByChat = MutableStateFlow(seedConversations())
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    override fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>> {
        ensureSeeded(chat)
        return messagesByChat.map { map -> map[chat.id].orEmpty() }
    }

    fun snapshotForPreview(chatId: String): List<ChatMessage> =
        messagesByChat.value[chatId].orEmpty()

    private fun ensureSeeded(chat: ChatItem) {
        if (messagesByChat.value.containsKey(chat.id)) return
        messagesByChat.update { current ->
            if (current.containsKey(chat.id)) current
            else if (chat.chatType == ChatType.SECRET) {
                current + (chat.id to listOf(
                    ChatMessage(
                        id = "${chat.id}_e2e_1",
                        chatId = chat.id,
                        senderName = chat.title,
                        senderColorHex = chat.avatarColorHex,
                        isFromMe = false,
                        timestamp = chat.timestamp,
                        dateGroup = "Today",
                        content = MessageContent.Text(
                            "Secret chat active with ${chat.title}. Messages stay on-device, cannot be forwarded, and obey your self-destruct timer."
                        )
                    )
                ))
            } else {
                current + (chat.id to listOf(
                    ChatMessage(
                        id = "${chat.id}_welcome",
                        chatId = chat.id,
                        senderName = chat.title,
                        senderColorHex = chat.avatarColorHex,
                        isFromMe = chat.lastMessageFromMe,
                        timestamp = chat.timestamp,
                        dateGroup = "Today",
                        content = MessageContent.Text(chat.lastMessage),
                        deliveryStatus = chat.deliveryStatus
                    )
                ))
            }
        }
    }

    override fun sendTextMessage(
        chatId: String,
        text: String,
        replyTo: ReplyPreview?,
        isSilent: Boolean,
        selfDestructSeconds: Int
    ): ChatMessage {
        val now = System.currentTimeMillis()
        val message = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            chatId = chatId,
            senderName = "You",
            senderColorHex = 0xFF006494L,
            isFromMe = true,
            timestamp = currentTimeLabel(),
            dateGroup = "Today",
            content = MessageContent.Text(text.trim()),
            deliveryStatus = MessageDeliveryStatus.SENT,
            isSilent = isSilent,
            replyTo = replyTo,
            selfDestructDurationSeconds = selfDestructSeconds,
            destructAtEpochMillis = if (selfDestructSeconds > 0) now + selfDestructSeconds * 1000L else null
        )
        appendMessage(chatId, message)
        return message
    }

    override fun sendContentMessage(
        chatId: String,
        content: MessageContent,
        replyTo: ReplyPreview?,
        forwardedFrom: String?,
        selfDestructSeconds: Int
    ): ChatMessage {
        val now = System.currentTimeMillis()
        val message = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            chatId = chatId,
            senderName = "You",
            senderColorHex = 0xFF006494L,
            isFromMe = true,
            timestamp = currentTimeLabel(),
            dateGroup = "Today",
            content = content,
            deliveryStatus = MessageDeliveryStatus.SENT,
            forwardedFrom = forwardedFrom,
            replyTo = replyTo,
            selfDestructDurationSeconds = selfDestructSeconds,
            destructAtEpochMillis = if (selfDestructSeconds > 0) now + selfDestructSeconds * 1000L else null
        )
        appendMessage(chatId, message)
        return message
    }

    override fun receiveSimulatedReply(
        chatId: String,
        senderName: String,
        senderColorHex: Long,
        text: String,
        selfDestructSeconds: Int
    ): ChatMessage {
        val now = System.currentTimeMillis()
        val reply = ChatMessage(
            id = "msg_${UUID.randomUUID().toString().take(8)}",
            chatId = chatId,
            senderName = senderName,
            senderColorHex = senderColorHex,
            isFromMe = false,
            timestamp = currentTimeLabel(),
            dateGroup = "Today",
            content = MessageContent.Text(text),
            selfDestructDurationSeconds = selfDestructSeconds,
            destructAtEpochMillis = if (selfDestructSeconds > 0) now + selfDestructSeconds * 1000L else null
        )
        messagesByChat.update { map ->
            val updated = map[chatId].orEmpty().map {
                if (it.isFromMe) it.copy(deliveryStatus = MessageDeliveryStatus.READ) else it
            } + reply
            map + (chatId to updated)
        }
        return reply
    }

    override fun editMessage(chatId: String, messageId: String, newText: String) {
        val trimmed = newText.trim()
        if (trimmed.isEmpty()) return
        messagesByChat.update { map ->
            val list = map[chatId].orEmpty().map { msg ->
                if (msg.id == messageId && msg.content is MessageContent.Text) {
                    msg.copy(
                        content = MessageContent.Text(trimmed),
                        isEdited = true
                    )
                } else {
                    msg
                }
            }
            map + (chatId to list)
        }
    }

    override fun deleteMessages(chatId: String, messageIds: Set<String>) {
        messagesByChat.update { map ->
            val list = map[chatId].orEmpty().filterNot { it.id in messageIds }
            map + (chatId to list)
        }
    }

    override fun toggleReaction(chatId: String, messageId: String, emoji: String) {
        messagesByChat.update { map ->
            val list = map[chatId].orEmpty().map { msg ->
                if (msg.id != messageId) return@map msg
                val existing = msg.reactions.firstOrNull { it.emoji == emoji }
                val updatedReactions = when {
                    existing == null -> msg.reactions + MessageReaction(emoji, 1, isSelectedByMe = true)
                    existing.isSelectedByMe && existing.count <= 1 -> msg.reactions.filterNot { it.emoji == emoji }
                    existing.isSelectedByMe -> msg.reactions.map {
                        if (it.emoji == emoji) it.copy(count = it.count - 1, isSelectedByMe = false) else it
                    }
                    else -> msg.reactions.map {
                        if (it.emoji == emoji) it.copy(count = it.count + 1, isSelectedByMe = true) else it
                    }
                }
                msg.copy(reactions = updatedReactions)
            }
            map + (chatId to list)
        }
    }

    override fun togglePinMessage(chatId: String, messageId: String) {
        messagesByChat.update { map ->
            val list = map[chatId].orEmpty().map { msg ->
                if (msg.id == messageId) {
                    msg.copy(isPinned = !msg.isPinned)
                } else {
                    msg.copy(isPinned = false)
                }
            }
            map + (chatId to list)
        }
    }

    override fun votePoll(chatId: String, messageId: String, optionId: String) {
        messagesByChat.update { map ->
            val list = map[chatId].orEmpty().map { msg ->
                if (msg.id != messageId || msg.content !is MessageContent.Poll) return@map msg
                val poll = msg.content
                val previous = poll.selectedOptionId
                val updatedOptions = poll.options.map { option ->
                    when {
                        option.id == previous && option.id == optionId -> option
                        option.id == previous -> option.copy(votes = (option.votes - 1).coerceAtLeast(0))
                        option.id == optionId -> option.copy(votes = option.votes + 1)
                        else -> option
                    }
                }
                msg.copy(
                    content = poll.copy(
                        options = updatedOptions,
                        selectedOptionId = if (previous == optionId) null else optionId
                    )
                )
            }
            map + (chatId to list)
        }
    }

    override fun markAllIncomingRead(chatId: String) {
        // Hook for TDLib viewMessages call
    }

    override fun clearHistory(chatId: String) {
        messagesByChat.update { map -> map + (chatId to emptyList()) }
    }

    private fun appendMessage(chatId: String, message: ChatMessage) {
        messagesByChat.update { map ->
            val updated = map[chatId].orEmpty() + message
            map + (chatId to updated)
        }
    }

    private fun currentTimeLabel(): String = timeFormatter.format(Date())

    private fun seedConversations(): Map<String, List<ChatMessage>> = mapOf(
        "maya" to listOf(
            ChatMessage(
                id = "maya_1",
                chatId = "maya",
                senderName = "Maya Lin",
                senderColorHex = 0xFF006B5EL,
                isFromMe = false,
                timestamp = "19:14",
                dateGroup = "Yesterday",
                content = MessageContent.Text("Hey! Did you get a chance to check the adaptive layout specs?"),
                reactions = listOf(MessageReaction("👍", 1, isSelectedByMe = true))
            ),
            ChatMessage(
                id = "maya_2",
                chatId = "maya",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "19:16",
                dateGroup = "Yesterday",
                content = MessageContent.Text("Yes! Applying Material You tonal surfaces across all chat cards."),
                deliveryStatus = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "maya_3",
                chatId = "maya",
                senderName = "Maya Lin",
                senderColorHex = 0xFF006B5EL,
                isFromMe = false,
                timestamp = "10:31",
                dateGroup = "Today",
                content = MessageContent.Photo(
                    title = "Material 3 Expressive Preview",
                    caption = "Look at those grouped bubble corners and soft primary containers!",
                    gradientStartHex = 0xFF006B5EL,
                    gradientEndHex = 0xFF004B70L
                ),
                isPinned = true,
                reactions = listOf(
                    MessageReaction("🔥", 2, isSelectedByMe = true),
                    MessageReaction("❤️", 1, isSelectedByMe = false)
                )
            ),
            ChatMessage(
                id = "maya_4",
                chatId = "maya",
                senderName = "Maya Lin",
                senderColorHex = 0xFF006B5EL,
                isFromMe = false,
                timestamp = "10:34",
                dateGroup = "Today",
                content = MessageContent.VoiceNote(
                    durationSeconds = 18,
                    waveform = listOf(0.25f, 0.55f, 0.85f, 0.45f, 0.9f, 0.7f, 0.35f, 0.8f, 0.6f, 0.4f, 0.75f, 0.5f, 0.3f, 0.65f)
                )
            ),
            ChatMessage(
                id = "maya_5",
                chatId = "maya",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "10:36",
                dateGroup = "Today",
                content = MessageContent.Text("Awesome, checking the PR right now!"),
                replyTo = ReplyPreview(
                    messageId = "maya_3",
                    senderName = "Maya Lin",
                    snippet = "Look at those grouped bubble corners..."
                ),
                deliveryStatus = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "maya_6",
                chatId = "maya",
                senderName = "Maya Lin",
                senderColorHex = 0xFF006B5EL,
                isFromMe = false,
                timestamp = "10:38",
                dateGroup = "Today",
                content = MessageContent.Text("Just pushed the adaptive Compose layout PR!")
            )
        ),
        "saved" to listOf(
            ChatMessage(
                id = "saved_1",
                chatId = "saved",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "09:15",
                dateGroup = "Today",
                content = MessageContent.Text("Design checklist: Expressive M3 cards, swipe-to-reply, reactions, voice notes, polls."),
                isPinned = true,
                deliveryStatus = MessageDeliveryStatus.READ
            ),
            ChatMessage(
                id = "saved_2",
                chatId = "saved",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "10:42",
                dateGroup = "Today",
                content = MessageContent.Document(
                    fileName = "Material 3 expressive tokens & color specs.pdf",
                    fileSize = "2.4 MB",
                    mimeLabel = "PDF"
                ),
                deliveryStatus = MessageDeliveryStatus.READ
            )
        ),
        "kotlin_devs" to listOf(
            ChatMessage(
                id = "kd_1",
                chatId = "kotlin_devs",
                senderName = "Elena Rostova",
                senderColorHex = 0xFFB3261EL,
                isFromMe = false,
                timestamp = "09:40",
                dateGroup = "Today",
                content = MessageContent.Poll(
                    question = "Favorite Compose navigation pattern for large apps?",
                    options = listOf(
                        PollOption("o1", "Jetpack Navigation 3", 18),
                        PollOption("o2", "Type-safe Navigation Compose", 14),
                        PollOption("o3", "Custom State Stack", 6)
                    ),
                    isAnonymous = true
                ),
                isPinned = true
            ),
            ChatMessage(
                id = "kd_2",
                chatId = "kotlin_devs",
                senderName = "Alex Kim",
                senderColorHex = 0xFF6750A4L,
                isFromMe = false,
                timestamp = "10:15",
                dateGroup = "Today",
                content = MessageContent.Text("Anyone tried the new Expressive M3 motion specs?"),
                reactions = listOf(
                    MessageReaction("👀", 4, isSelectedByMe = false),
                    MessageReaction("🚀", 3, isSelectedByMe = true)
                )
            )
        ),
        "tg_news" to listOf(
            ChatMessage(
                id = "tg_1",
                chatId = "tg_news",
                senderName = "Telegram Tips",
                senderColorHex = 0xFF0277BDL,
                isFromMe = false,
                timestamp = "09:50",
                dateGroup = "Today",
                content = MessageContent.Text("Custom cloud themes and instant voice transcripts are live. Tap and hold any message to react or reply!"),
                isPinned = true,
                reactions = listOf(
                    MessageReaction("🔥", 142, isSelectedByMe = true),
                    MessageReaction("❤️", 89, isSelectedByMe = false)
                )
            )
        ),
        "arjun" to listOf(
            ChatMessage(
                id = "arj_1",
                chatId = "arjun",
                senderName = "Arjun Mehta",
                senderColorHex = 0xFF984061L,
                isFromMe = false,
                timestamp = "09:05",
                dateGroup = "Today",
                content = MessageContent.Location(
                    placeName = "Blue Tokai Roasters",
                    address = "Indiranagar 100ft Rd, Bengaluru"
                )
            ),
            ChatMessage(
                id = "arj_2",
                chatId = "arjun",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "09:12",
                dateGroup = "Today",
                content = MessageContent.Text("Sounds good, let's sync at 5 PM."),
                deliveryStatus = MessageDeliveryStatus.READ
            )
        ),
        "secret_maya" to listOf(
            ChatMessage(
                id = "sec_maya_1",
                chatId = "secret_maya",
                senderName = "Maya Lin",
                senderColorHex = 0xFF006B5EL,
                isFromMe = false,
                timestamp = "10:39",
                dateGroup = "Today",
                content = MessageContent.Text("Keys verified! This secret chat never syncs to the cloud and blocks forwarding & screenshots.")
            ),
            ChatMessage(
                id = "sec_maya_2",
                chatId = "secret_maya",
                senderName = "You",
                senderColorHex = 0xFF006494L,
                isFromMe = true,
                timestamp = "10:40",
                dateGroup = "Today",
                content = MessageContent.Text("Awesome — self-destruct timer is set to 15s for any new messages we send."),
                deliveryStatus = MessageDeliveryStatus.READ
            )
        )
    )
}
