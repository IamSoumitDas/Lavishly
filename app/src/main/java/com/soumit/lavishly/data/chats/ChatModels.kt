package com.soumit.lavishly.data.chats

enum class ChatType {
    PRIVATE,
    SECRET,
    GROUP,
    CHANNEL,
    BOT,
    SAVED_MESSAGES
}

enum class MessageDeliveryStatus {
    NONE,
    SENT,
    READ
}

enum class ChatFolder(val label: String) {
    ALL("All"),
    UNREAD("Unread"),
    PERSONAL("Personal"),
    GROUPS("Groups"),
    CHANNELS("Channels"),
    BOTS("Bots")
}

data class TelegramChatFolder(
    val id: Int,
    val title: String,
    val chatIds: Set<Long> = emptySet(),
    val unreadCount: Int = 0
)

data class ChatItem(
    val id: String,
    val title: String,
    val lastMessage: String,
    val senderPrefix: String? = null,
    val timestamp: String,
    val unreadCount: Int = 0,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val isOnline: Boolean = false,
    val isTyping: Boolean = false,
    val isVerified: Boolean = false,
    val isPremium: Boolean = false,
    val deliveryStatus: MessageDeliveryStatus = MessageDeliveryStatus.NONE,
    val chatType: ChatType = ChatType.PRIVATE,
    val avatarColorHex: Long = 0xFF006494L,
    val lastMessageFromMe: Boolean = false,
    val selfDestructSeconds: Int = 0,
    val encryptionKeyHex: String? = null,
    val avatarPath: String? = null,
    val peerUserId: Long? = null,
    val statusLabel: String = "",
    val draftText: String? = null,
    val unreadMentionCount: Int = 0,
    val unreadReactionCount: Int = 0,
    val memberCount: Int = 0,
    val canSendMessages: Boolean = true
) {
    val initials: String
        get() = title
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "L" }
}

data class StoryItem(
    val id: String,
    val authorName: String,
    val initials: String,
    val avatarColorHex: Long,
    val isOwnStory: Boolean = false,
    val hasUnseen: Boolean = true,
    val timestampLabel: String,
    val caption: String,
    val gradientStartHex: Long,
    val gradientEndHex: Long,
    val chatId: Long? = null,
    val avatarPath: String? = null,
    val mediaPath: String? = null
)

data class ContactItem(
    val id: String,
    val name: String,
    val statusText: String,
    val phoneNumber: String,
    val avatarColorHex: Long,
    val isOnline: Boolean = false,
    val avatarPath: String? = null
) {
    val initials: String
        get() = name
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
}
