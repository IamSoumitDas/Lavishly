package com.soumit.lavishly.data.chat

import com.soumit.lavishly.data.chats.MessageDeliveryStatus

sealed interface MessageContent {
    data class Text(val text: String) : MessageContent

    data class Photo(
        val title: String,
        val caption: String = "",
        val gradientStartHex: Long,
        val gradientEndHex: Long,
        val localPath: String? = null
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
        val address: String
    ) : MessageContent
}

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
    val scheduleWhenOnline: Boolean = false
) {
    fun previewSnippet(): String = when (content) {
        is MessageContent.Text -> content.text
        is MessageContent.Photo -> if (content.caption.isNotBlank()) "📷 ${content.caption}" else "📷 ${content.title}"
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
