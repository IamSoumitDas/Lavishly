package com.soumit.lavishly.data.chat

import com.soumit.lavishly.data.chats.ChatItem
import kotlinx.coroutines.flow.Flow

interface ChatMessagesRepository {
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

    fun editMessage(chatId: String, messageId: String, newText: String)
    fun deleteMessages(chatId: String, messageIds: Set<String>)
    fun toggleReaction(chatId: String, messageId: String, emoji: String)
    fun togglePinMessage(chatId: String, messageId: String)
    fun votePoll(chatId: String, messageId: String, optionId: String)
    fun markAllIncomingRead(chatId: String)
    fun clearHistory(chatId: String)
}
