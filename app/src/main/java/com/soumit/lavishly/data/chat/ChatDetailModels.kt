package com.soumit.lavishly.data.chat

import com.soumit.lavishly.data.chats.MessageDeliveryStatus

enum class MessageTextEntityType {
    BOLD,
    ITALIC,
    UNDERLINE,
    STRIKETHROUGH,
    CODE,
    PRE,
    URL,
    TEXT_URL,
    MENTION,
    HASHTAG,
    SPOILER
}

data class MessageTextEntity(
    val offset: Int,
    val length: Int,
    val type: MessageTextEntityType,
    val url: String? = null
)

sealed interface MessageContent {
    data class Text(
        val text: String,
        val entities: List<MessageTextEntity> = emptyList()
    ) : MessageContent

    data class Photo(
        val title: String,
        val caption: String = "",
        val gradientStartHex: Long,
        val gradientEndHex: Long,
        val localPath: String? = null,
        val minithumbnailBytes: ByteArray? = null
    ) : MessageContent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Photo) return false
            return title == other.title &&
                caption == other.caption &&
                gradientStartHex == other.gradientStartHex &&
                gradientEndHex == other.gradientEndHex &&
                localPath == other.localPath &&
                minithumbnailBytes.contentEquals(other.minithumbnailBytes)
        }

        override fun hashCode(): Int {
            var result = title.hashCode()
            result = 31 * result + caption.hashCode()
            result = 31 * result + gradientStartHex.hashCode()
            result = 31 * result + gradientEndHex.hashCode()
            result = 31 * result + (localPath?.hashCode() ?: 0)
            result = 31 * result + (minithumbnailBytes?.contentHashCode() ?: 0)
            return result
        }
    }

    data class Video(
        val title: String = "Video",
        val caption: String = "",
        val durationSeconds: Int = 0,
        val width: Int = 0,
        val height: Int = 0,
        val localPath: String? = null,
        val thumbnailPath: String? = null,
        val minithumbnailBytes: ByteArray? = null
    ) : MessageContent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Video) return false
            return title == other.title &&
                caption == other.caption &&
                durationSeconds == other.durationSeconds &&
                width == other.width &&
                height == other.height &&
                localPath == other.localPath &&
                thumbnailPath == other.thumbnailPath &&
                minithumbnailBytes.contentEquals(other.minithumbnailBytes)
        }

        override fun hashCode(): Int {
            var result = title.hashCode()
            result = 31 * result + caption.hashCode()
            result = 31 * result + durationSeconds
            result = 31 * result + width
            result = 31 * result + height
            result = 31 * result + (localPath?.hashCode() ?: 0)
            result = 31 * result + (thumbnailPath?.hashCode() ?: 0)
            result = 31 * result + (minithumbnailBytes?.contentHashCode() ?: 0)
            return result
        }
    }

    data class Sticker(
        val emoji: String,
        val width: Int = 200,
        val height: Int = 200,
        val localPath: String? = null,
        val thumbnailPath: String? = null,
        val isAnimated: Boolean = false
    ) : MessageContent

    data class Animation(
        val caption: String = "",
        val durationSeconds: Int = 0,
        val width: Int = 0,
        val height: Int = 0,
        val localPath: String? = null,
        val thumbnailPath: String? = null,
        val minithumbnailBytes: ByteArray? = null
    ) : MessageContent {
        override fun equals(other: Any?): Boolean {
            if (this === other) return true
            if (other !is Animation) return false
            return caption == other.caption &&
                durationSeconds == other.durationSeconds &&
                width == other.width &&
                height == other.height &&
                localPath == other.localPath &&
                thumbnailPath == other.thumbnailPath &&
                minithumbnailBytes.contentEquals(other.minithumbnailBytes)
        }

        override fun hashCode(): Int {
            var result = caption.hashCode()
            result = 31 * result + durationSeconds
            result = 31 * result + width
            result = 31 * result + height
            result = 31 * result + (localPath?.hashCode() ?: 0)
            result = 31 * result + (thumbnailPath?.hashCode() ?: 0)
            result = 31 * result + (minithumbnailBytes?.contentHashCode() ?: 0)
            return result
        }
    }

    data class Audio(
        val title: String,
        val performer: String = "",
        val durationSeconds: Int = 0,
        val fileSize: String = "",
        val localPath: String? = null
    ) : MessageContent

    data class Contact(
        val name: String,
        val phoneNumber: String
    ) : MessageContent

    data class Call(
        val isVideo: Boolean,
        val isMissed: Boolean,
        val isOutgoing: Boolean,
        val durationSeconds: Int = 0
    ) : MessageContent

    data class Document(
        val fileName: String,
        val fileSize: String,
        val mimeLabel: String = "PDF",
        val localPath: String? = null
    ) : MessageContent

    data class VoiceNote(
        val durationSeconds: Int,
        val waveform: List<Float>,
        val localPath: String? = null
    ) : MessageContent

    data class VideoNote(
        val durationSeconds: Int,
        val localPath: String? = null,
        val thumbnailPath: String? = null
    ) : MessageContent

    data class Poll(
        val question: String,
        val options: List<PollOption>,
        val isAnonymous: Boolean = true,
        val selectedOptionId: String? = null
    ) : MessageContent

    data class Location(
        val placeName: String,
        val address: String,
        val latitude: Double? = null,
        val longitude: Double? = null
    ) : MessageContent
}

enum class ChatOutgoingAction {
    TYPING,
    RECORDING_VOICE,
    RECORDING_VIDEO,
    UPLOADING_PHOTO,
    CHOOSING_STICKER,
    CANCEL
}

data class StickerItem(
    val id: Long,
    val setId: Long,
    val emoji: String,
    val width: Int = 512,
    val height: Int = 512,
    val fileId: Int = 0,
    val localPath: String? = null,
    val thumbnailPath: String? = null,
    val isAnimated: Boolean = false
)

data class StickerPack(
    val id: Long,
    val title: String,
    val thumbnailPath: String? = null,
    val stickers: List<StickerItem> = emptyList()
)

data class GifItem(
    val fileId: Int = 0,
    val width: Int = 200,
    val height: Int = 200,
    val durationSeconds: Int = 0,
    val localPath: String? = null,
    val thumbnailPath: String? = null
)

data class PollOption(
    val id: String,
    val text: String,
    val votes: Int
)

data class MessageReaction(
    val emoji: String,
    val count: Int,
    val isSelectedByMe: Boolean
)

data class ReplyPreview(
    val messageId: String,
    val senderName: String,
    val snippet: String
)

data class ChatMessage(
    val id: String,
    val chatId: String,
    val senderName: String,
    val senderColorHex: Long,
    val isFromMe: Boolean,
    val timestamp: String,
    val dateGroup: String = "Today",
    val content: MessageContent,
    val deliveryStatus: MessageDeliveryStatus = MessageDeliveryStatus.READ,
    val isEdited: Boolean = false,
    val isPinned: Boolean = false,
    val isSilent: Boolean = false,
    val forwardedFrom: String? = null,
    val replyTo: ReplyPreview? = null,
    val reactions: List<MessageReaction> = emptyList(),
    val selfDestructDurationSeconds: Int = 0,
    val destructAtEpochMillis: Long? = null,
    val scheduledForEpochSeconds: Long? = null,
    val scheduleWhenOnline: Boolean = false,
    val senderAvatarPath: String? = null,
    val mediaAlbumId: Long = 0L,
    val isChannelPost: Boolean = false,
    val viewCount: Int = 0
) {
    fun previewSnippet(): String = when (content) {
        is MessageContent.Text -> content.text
        is MessageContent.Photo -> if (content.caption.isNotBlank()) "📷 ${content.caption}" else "📷 ${content.title}"
        is MessageContent.Video -> if (content.caption.isNotBlank()) "🎥 ${content.caption}" else "🎥 Video (${formatDuration(content.durationSeconds)})"
        is MessageContent.Sticker -> "${content.emoji} Sticker"
        is MessageContent.Animation -> if (content.caption.isNotBlank()) "🎞 ${content.caption}" else "🎞 GIF"
        is MessageContent.Audio -> "🎵 ${content.title}"
        is MessageContent.Contact -> "👤 ${content.name}"
        is MessageContent.Call -> if (content.isMissed) "📞 Missed call" else "📞 Call (${formatDuration(content.durationSeconds)})"
        is MessageContent.Document -> "📄 ${content.fileName}"
        is MessageContent.VoiceNote -> "🎤 Voice message (${formatDuration(content.durationSeconds)})"
        is MessageContent.VideoNote -> "⚪ Video message (${formatDuration(content.durationSeconds)})"
        is MessageContent.Poll -> "📊 Poll: ${content.question}"
        is MessageContent.Location -> "📍 ${content.placeName}"
    }

    companion object {
        fun formatDuration(seconds: Int): String {
            val mins = seconds / 60
            val secs = seconds % 60
            return "$mins:${secs.toString().padStart(2, '0')}"
        }
    }
}
