package com.soumit.lavishly.data.chats

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

interface ChatsRepository {
    val chats: StateFlow<List<ChatItem>>
    val stories: StateFlow<List<StoryItem>>
    val contacts: StateFlow<List<ContactItem>>
    val chatFolders: StateFlow<List<TelegramChatFolder>>
        get() = MutableStateFlow(emptyList())
    val myProfileAvatarPath: StateFlow<String?>
        get() = MutableStateFlow(null)

    fun togglePin(chatId: String)
    fun toggleMute(chatId: String)
    fun toggleRead(chatId: String)
    fun toggleArchive(chatId: String)
    fun deleteChat(chatId: String)
    fun markChatRead(chatId: String)
    fun updateChatLastMessage(
        chatId: String,
        lastMessage: String,
        timestamp: String,
        lastMessageFromMe: Boolean,
        deliveryStatus: MessageDeliveryStatus
    )
    fun markStorySeen(storyId: String)
    fun startChatWithContact(contact: ContactItem): ChatItem
    fun startSecretChatWithContact(contact: ContactItem): ChatItem
    fun updateSelfDestructTimer(chatId: String, seconds: Int)
}
