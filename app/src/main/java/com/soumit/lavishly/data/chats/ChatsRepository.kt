package com.soumit.lavishly.data.chats

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

interface ChatsRepository {
    val chats: StateFlow<List<ChatItem>>
    val stories: StateFlow<List<StoryItem>>
    val contacts: StateFlow<List<ContactItem>>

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

class SimulatedChatsRepository : ChatsRepository {

    private val _chats = MutableStateFlow(sampleChats())
    override val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _stories = MutableStateFlow(sampleStories())
    override val stories: StateFlow<List<StoryItem>> = _stories.asStateFlow()

    private val _contacts = MutableStateFlow(sampleContacts())
    override val contacts: StateFlow<List<ContactItem>> = _contacts.asStateFlow()

    override fun togglePin(chatId: String) {
        _chats.update { list ->
            list.map { if (it.id == chatId) it.copy(isPinned = !it.isPinned) else it }
        }
    }

    override fun toggleMute(chatId: String) {
        _chats.update { list ->
            list.map { if (it.id == chatId) it.copy(isMuted = !it.isMuted) else it }
        }
    }

    override fun toggleRead(chatId: String) {
        _chats.update { list ->
            list.map {
                if (it.id == chatId) {
                    val nextUnread = if (it.unreadCount > 0) 0 else 1
                    it.copy(unreadCount = nextUnread)
                } else {
                    it
                }
            }
        }
    }

    override fun toggleArchive(chatId: String) {
        _chats.update { list ->
            list.map {
                if (it.id == chatId) {
                    it.copy(isArchived = !it.isArchived, isPinned = false)
                } else {
                    it
                }
            }
        }
    }

    override fun deleteChat(chatId: String) {
        _chats.update { list -> list.filterNot { it.id == chatId } }
    }

    override fun markChatRead(chatId: String) {
        _chats.update { list ->
            list.map { if (it.id == chatId) it.copy(unreadCount = 0) else it }
        }
    }

    override fun updateChatLastMessage(
        chatId: String,
        lastMessage: String,
        timestamp: String,
        lastMessageFromMe: Boolean,
        deliveryStatus: MessageDeliveryStatus
    ) {
        _chats.update { list ->
            list.map {
                if (it.id == chatId) {
                    it.copy(
                        lastMessage = lastMessage,
                        timestamp = timestamp,
                        lastMessageFromMe = lastMessageFromMe,
                        deliveryStatus = deliveryStatus,
                        senderPrefix = null,
                        unreadCount = 0
                    )
                } else {
                    it
                }
            }
        }
    }

    override fun markStorySeen(storyId: String) {
        _stories.update { list ->
            list.map { if (it.id == storyId) it.copy(hasUnseen = false) else it }
        }
    }

    override fun startChatWithContact(contact: ContactItem): ChatItem {
        val existing = _chats.value.firstOrNull {
            it.title == contact.name && it.chatType == ChatType.PRIVATE
        }
        if (existing != null) {
            if (existing.isArchived) {
                toggleArchive(existing.id)
            }
            return existing
        }
        val created = ChatItem(
            id = "chat_${UUID.randomUUID().toString().take(8)}",
            title = contact.name,
            lastMessage = "Say hello to ${contact.name}!",
            timestamp = "Now",
            isOnline = contact.isOnline,
            chatType = ChatType.PRIVATE,
            avatarColorHex = contact.avatarColorHex
        )
        _chats.update { listOf(created) + it }
        return created
    }

    override fun startSecretChatWithContact(contact: ContactItem): ChatItem {
        val existing = _chats.value.firstOrNull {
            it.title == contact.name && it.chatType == ChatType.SECRET
        }
        if (existing != null) {
            if (existing.isArchived) {
                toggleArchive(existing.id)
            }
            return existing
        }
        val keySeed = UUID.randomUUID().toString().replace("-", "") +
            UUID.randomUUID().toString().replace("-", "")
        val created = ChatItem(
            id = "secret_${UUID.randomUUID().toString().take(8)}",
            title = contact.name,
            lastMessage = "End-to-end encrypted secret chat started",
            timestamp = "Now",
            isOnline = contact.isOnline,
            chatType = ChatType.SECRET,
            avatarColorHex = contact.avatarColorHex,
            selfDestructSeconds = 15,
            encryptionKeyHex = keySeed.take(64).uppercase()
        )
        _chats.update { listOf(created) + it }
        return created
    }

    override fun updateSelfDestructTimer(chatId: String, seconds: Int) {
        _chats.update { list ->
            list.map {
                if (it.id == chatId) it.copy(selfDestructSeconds = seconds) else it
            }
        }
    }

    private fun sampleChats(): List<ChatItem> = listOf(
        ChatItem(
            id = "saved",
            title = "Saved Messages",
            lastMessage = "Material 3 expressive tokens & color specs.pdf",
            timestamp = "10:42",
            isPinned = true,
            deliveryStatus = MessageDeliveryStatus.READ,
            chatType = ChatType.SAVED_MESSAGES,
            avatarColorHex = 0xFF006494L,
            lastMessageFromMe = true
        ),
        ChatItem(
            id = "maya",
            title = "Maya Lin",
            lastMessage = "Just pushed the adaptive Compose layout PR!",
            timestamp = "10:38",
            unreadCount = 2,
            isPinned = true,
            isOnline = true,
            isTyping = true,
            chatType = ChatType.PRIVATE,
            avatarColorHex = 0xFF006B5EL
        ),
        ChatItem(
            id = "kotlin_devs",
            title = "Android & Jetpack Compose",
            lastMessage = "Anyone tried the new Expressive M3 motion specs?",
            senderPrefix = "Alex",
            timestamp = "10:15",
            unreadCount = 14,
            isMuted = false,
            chatType = ChatType.GROUP,
            avatarColorHex = 0xFF6750A4L
        ),
        ChatItem(
            id = "tg_news",
            title = "Telegram Tips",
            lastMessage = "Custom cloud themes and instant voice transcripts are live.",
            timestamp = "09:50",
            unreadCount = 3,
            isVerified = true,
            isMuted = true,
            chatType = ChatType.CHANNEL,
            avatarColorHex = 0xFF0277BDL
        ),
        ChatItem(
            id = "arjun",
            title = "Arjun Mehta",
            lastMessage = "Sounds good, let's sync at 5 PM.",
            timestamp = "09:12",
            isOnline = true,
            deliveryStatus = MessageDeliveryStatus.READ,
            chatType = ChatType.PRIVATE,
            avatarColorHex = 0xFF984061L,
            lastMessageFromMe = true
        ),
        ChatItem(
            id = "botfather",
            title = "BotFather",
            lastMessage = "Done! Congratulations on your new bot token.",
            timestamp = "Yesterday",
            isVerified = true,
            deliveryStatus = MessageDeliveryStatus.SENT,
            chatType = ChatType.BOT,
            avatarColorHex = 0xFF475D92L
        ),
        ChatItem(
            id = "design_guild",
            title = "Material You Guild",
            lastMessage = "Shared 4 color palettes for dark AMOLED surfaces",
            senderPrefix = "Elena",
            timestamp = "Yesterday",
            unreadCount = 0,
            isMuted = true,
            chatType = ChatType.GROUP,
            avatarColorHex = 0xFF2E7D32L
        ),
        ChatItem(
            id = "elena",
            title = "Elena Rostova",
            lastMessage = "Check out those rounded chat bubble corners!",
            timestamp = "Tue",
            deliveryStatus = MessageDeliveryStatus.SENT,
            chatType = ChatType.PRIVATE,
            avatarColorHex = 0xFFB3261EL,
            lastMessageFromMe = true
        ),
        ChatItem(
            id = "secret_maya",
            title = "Maya Lin",
            lastMessage = "Device-only keys verified • 15s self-destruct",
            timestamp = "10:40",
            isOnline = true,
            chatType = ChatType.SECRET,
            avatarColorHex = 0xFF006B5EL,
            selfDestructSeconds = 15,
            encryptionKeyHex = "9A4F12C8E03B7D55118A44F90E2B6C7D3A1F8E40B29C6D117E5A3F084C2D9B1E"
        ),
        ChatItem(
            id = "archive_deals",
            title = "Tech Deals Channel",
            lastMessage = "Weekly hardware roundup is out now",
            timestamp = "Mon",
            unreadCount = 5,
            isMuted = true,
            isArchived = true,
            chatType = ChatType.CHANNEL,
            avatarColorHex = 0xFF5D4037L
        ),
        ChatItem(
            id = "archive_old_trip",
            title = "Kyoto Trip 2026",
            lastMessage = "Uploaded all train passes to the pinned folder",
            senderPrefix = "Kenji",
            timestamp = "Nov 28",
            isMuted = true,
            isArchived = true,
            chatType = ChatType.GROUP,
            avatarColorHex = 0xFF00838FL
        )
    )

    private fun sampleStories(): List<StoryItem> = listOf(
        StoryItem(
            id = "my_story",
            authorName = "My Story",
            initials = "+",
            avatarColorHex = 0xFF006494L,
            isOwnStory = true,
            hasUnseen = false,
            timestampLabel = "Tap to add",
            caption = "Share a moment with your Lavishly contacts.",
            gradientStartHex = 0xFF006494L,
            gradientEndHex = 0xFF006B5EL
        ),
        StoryItem(
            id = "story_maya",
            authorName = "Maya",
            initials = "ML",
            avatarColorHex = 0xFF006B5EL,
            hasUnseen = true,
            timestampLabel = "12m ago",
            caption = "Testing the new Material You dynamic palette on Pixel!",
            gradientStartHex = 0xFF006B5EL,
            gradientEndHex = 0xFF004B70L
        ),
        StoryItem(
            id = "story_arjun",
            authorName = "Arjun",
            initials = "AM",
            avatarColorHex = 0xFF984061L,
            hasUnseen = true,
            timestampLabel = "45m ago",
            caption = "Morning espresso before Compose code reviews.",
            gradientStartHex = 0xFF984061L,
            gradientEndHex = 0xFF6750A4L
        ),
        StoryItem(
            id = "story_elena",
            authorName = "Elena",
            initials = "ER",
            avatarColorHex = 0xFFB3261EL,
            hasUnseen = true,
            timestampLabel = "2h ago",
            caption = "Drafting expressive corner radii for Lavishly chat cards.",
            gradientStartHex = 0xFFB3261EL,
            gradientEndHex = 0xFF984061L
        ),
        StoryItem(
            id = "story_alex",
            authorName = "Alex",
            initials = "AK",
            avatarColorHex = 0xFF6750A4L,
            hasUnseen = false,
            timestampLabel = "5h ago",
            caption = "Late night Kotlin coroutines refactor complete.",
            gradientStartHex = 0xFF475D92L,
            gradientEndHex = 0xFF1D2736L
        )
    )

    private fun sampleContacts(): List<ContactItem> = listOf(
        ContactItem("c1", "Maya Lin", "online", "+1 415 555 0101", 0xFF006B5EL, isOnline = true),
        ContactItem("c2", "Arjun Mehta", "online", "+91 98765 43210", 0xFF984061L, isOnline = true),
        ContactItem("c3", "Elena Rostova", "last seen 15m ago", "+49 1512 345678", 0xFFB3261EL),
        ContactItem("c4", "Alex Kim", "last seen 2h ago", "+82 10 1234 5678", 0xFF6750A4L),
        ContactItem("c5", "Kenji Sato", "last seen yesterday", "+81 90 1234 5678", 0xFF00838FL)
    )
}
