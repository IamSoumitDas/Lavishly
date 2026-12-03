package com.soumit.lavishly.data.chat

import com.soumit.lavishly.data.chats.ChatItem
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOf

interface ChatMessagesRepository {
    fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>>

    fun observeScheduledMessages(chat: ChatItem): Flow<List<ChatMessage>> = flowOf(emptyList())

    fun observePartnerActivity(chatId: String): Flow<String?> = flowOf(null)

    fun observeStickerPacks(): Flow<List<StickerPack>> = flowOf(emptyList())

    fun observeSavedGifs(): Flow<List<GifItem>> = flowOf(emptyList())

    fun loadStickersAndGifs() {}

    fun loadOlderMessages(chatId: String) {}

    fun sendTextMessage(
        chatId: String,
        text: String,
        replyTo: ReplyPreview? = null,
        isSilent: Boolean = false,
        selfDestructSeconds: Int = 0,
        scheduleAtEpochSeconds: Long? = null,
        sendWhenOnline: Boolean = false
    ): ChatMessage

    fun sendContentMessage(
        chatId: String,
        content: MessageContent,
        replyTo: ReplyPreview? = null,
        forwardedFrom: String? = null,
        selfDestructSeconds: Int = 0,
        isSilent: Boolean = false,
        scheduleAtEpochSeconds: Long? = null,
        sendWhenOnline: Boolean = false
    ): ChatMessage

    fun sendStickerMessage(
        chatId: String,
        sticker: StickerItem,
        replyTo: ReplyPreview? = null,
        selfDestructSeconds: Int = 0
    ): ChatMessage? = null

    fun sendGifMessage(
        chatId: String,
        gif: GifItem,
        replyTo: ReplyPreview? = null,
        selfDestructSeconds: Int = 0
    ): ChatMessage? = null

    fun sendChatAction(chatId: String, actionType: ChatOutgoingAction) {}

    fun saveDraft(chatId: String, draftText: String) {}

    fun downloadMessageMedia(chatId: String, messageId: String) {}

    fun forwardMessage(
        targetChatId: String,
        sourceChatId: String,
        sourceMessage: ChatMessage
    ): ChatMessage {
        val fromName = if (sourceMessage.isFromMe) "You" else sourceMessage.senderName
        return sendContentMessage(
            chatId = targetChatId,
            content = sourceMessage.content,
            forwardedFrom = fromName
        )
    }

    fun editMessage(chatId: String, messageId: String, newText: String)
    fun deleteMessages(chatId: String, messageIds: Set<String>)
    fun deleteMessages(chatId: String, messageIds: Set<String>, revokeForAll: Boolean) {
        deleteMessages(chatId, messageIds)
    }
    fun sendScheduledMessageNow(chatId: String, messageId: String) {}
    fun deleteScheduledMessages(chatId: String, messageIds: Set<String>) {}
    fun toggleReaction(chatId: String, messageId: String, emoji: String)
    fun togglePinMessage(chatId: String, messageId: String)
    fun votePoll(chatId: String, messageId: String, optionId: String)
    fun markAllIncomingRead(chatId: String)
    fun clearHistory(chatId: String)
}
