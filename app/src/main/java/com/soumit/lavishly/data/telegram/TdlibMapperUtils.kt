package com.soumit.lavishly.data.telegram

import com.soumit.lavishly.data.chat.MessageTextEntity
import com.soumit.lavishly.data.chat.MessageTextEntityType
import dev.g000sha256.tdl.dto.ChatAction
import dev.g000sha256.tdl.dto.ChatActionCancel
import dev.g000sha256.tdl.dto.ChatActionChoosingSticker
import dev.g000sha256.tdl.dto.ChatActionRecordingVideoNote
import dev.g000sha256.tdl.dto.ChatActionRecordingVoiceNote
import dev.g000sha256.tdl.dto.ChatActionTyping
import dev.g000sha256.tdl.dto.ChatActionUploadingDocument
import dev.g000sha256.tdl.dto.ChatActionUploadingPhoto
import dev.g000sha256.tdl.dto.ChatActionUploadingVideo
import dev.g000sha256.tdl.dto.FormattedText
import dev.g000sha256.tdl.dto.MessageAnimation
import dev.g000sha256.tdl.dto.MessageAudio
import dev.g000sha256.tdl.dto.MessageCall
import dev.g000sha256.tdl.dto.MessageContact
import dev.g000sha256.tdl.dto.MessageContent
import dev.g000sha256.tdl.dto.MessageDocument
import dev.g000sha256.tdl.dto.MessageLocation
import dev.g000sha256.tdl.dto.MessagePhoto
import dev.g000sha256.tdl.dto.MessagePinMessage
import dev.g000sha256.tdl.dto.MessagePoll
import dev.g000sha256.tdl.dto.MessageSticker
import dev.g000sha256.tdl.dto.MessageText
import dev.g000sha256.tdl.dto.MessageVenue
import dev.g000sha256.tdl.dto.MessageVideo
import dev.g000sha256.tdl.dto.MessageVideoNote
import dev.g000sha256.tdl.dto.MessageVoiceNote
import dev.g000sha256.tdl.dto.TextEntityTypeBold
import dev.g000sha256.tdl.dto.TextEntityTypeCode
import dev.g000sha256.tdl.dto.TextEntityTypeHashtag
import dev.g000sha256.tdl.dto.TextEntityTypeItalic
import dev.g000sha256.tdl.dto.TextEntityTypeMention
import dev.g000sha256.tdl.dto.TextEntityTypePre
import dev.g000sha256.tdl.dto.TextEntityTypePreCode
import dev.g000sha256.tdl.dto.TextEntityTypeSpoiler
import dev.g000sha256.tdl.dto.TextEntityTypeStrikethrough
import dev.g000sha256.tdl.dto.TextEntityTypeTextUrl
import dev.g000sha256.tdl.dto.TextEntityTypeUnderline
import dev.g000sha256.tdl.dto.TextEntityTypeUrl
import dev.g000sha256.tdl.dto.User
import dev.g000sha256.tdl.dto.UserStatusEmpty
import dev.g000sha256.tdl.dto.UserStatusLastMonth
import dev.g000sha256.tdl.dto.UserStatusLastWeek
import dev.g000sha256.tdl.dto.UserStatusOffline
import dev.g000sha256.tdl.dto.UserStatusOnline
import dev.g000sha256.tdl.dto.UserStatusRecently
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlin.math.abs

internal object TdlibMapperUtils {
    private val AVATAR_PALETTE = listOf(
        0xFF006494L,
        0xFF006B5EL,
        0xFF6750A4L,
        0xFF984061L,
        0xFF475D92L,
        0xFF825500L,
        0xFF3E6837L
    )

    fun avatarColorForId(id: Long): Long {
        val idx = (abs(id) % AVATAR_PALETTE.size).toInt()
        return AVATAR_PALETTE[idx]
    }

    fun formatUnixTime(epochSeconds: Int): String {
        if (epochSeconds <= 0) return ""
        val msgDate = Date(epochSeconds * 1000L)
        val nowCal = Calendar.getInstance()
        val msgCal = Calendar.getInstance().apply { time = msgDate }

        return if (
            nowCal.get(Calendar.YEAR) == msgCal.get(Calendar.YEAR) &&
            nowCal.get(Calendar.DAY_OF_YEAR) == msgCal.get(Calendar.DAY_OF_YEAR)
        ) {
            SimpleDateFormat("HH:mm", Locale.getDefault()).format(msgDate)
        } else {
            SimpleDateFormat("MMM d", Locale.getDefault()).format(msgDate)
        }
    }

    fun formatMessageTime(epochSeconds: Int): String {
        if (epochSeconds <= 0) return ""
        return SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(epochSeconds * 1000L))
    }

    fun formatDateGroup(epochSeconds: Int): String {
        if (epochSeconds <= 0) return "Today"
        val msgCal = Calendar.getInstance().apply { timeInMillis = epochSeconds * 1000L }
        val today = Calendar.getInstance()
        val yesterday = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
        return when {
            msgCal.get(Calendar.YEAR) == today.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == today.get(Calendar.DAY_OF_YEAR) -> "Today"
            msgCal.get(Calendar.YEAR) == yesterday.get(Calendar.YEAR) &&
                msgCal.get(Calendar.DAY_OF_YEAR) == yesterday.get(Calendar.DAY_OF_YEAR) -> "Yesterday"
            else -> SimpleDateFormat("MMM d, yyyy", Locale.getDefault()).format(msgCal.time)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "File"
        val kb = bytes / 1024.0
        val mb = kb / 1024.0
        return when {
            mb >= 1.0 -> String.format(Locale.getDefault(), "%.1f MB", mb)
            kb >= 1.0 -> String.format(Locale.getDefault(), "%.0f KB", kb)
            else -> "$bytes B"
        }
    }

    fun formatMemberCount(count: Int, isChannel: Boolean): String {
        if (count <= 0) return if (isChannel) "channel" else "group"
        val formatted = when {
            count >= 1_000_000 -> String.format(Locale.US, "%.1fM", count / 1_000_000.0)
            count >= 10_000 -> String.format(Locale.US, "%.1fK", count / 1_000.0)
            else -> count.toString()
        }
        return if (isChannel) {
            if (count == 1) "1 subscriber" else "$formatted subscribers"
        } else {
            if (count == 1) "1 member" else "$formatted members"
        }
    }

    fun formatUserStatus(user: User): Pair<String, Boolean> {
        return when (val st = user.status) {
            is UserStatusOnline -> "online" to true
            is UserStatusRecently -> "last seen recently" to false
            is UserStatusLastWeek -> "last seen within a week" to false
            is UserStatusLastMonth -> "last seen within a month" to false
            is UserStatusOffline -> "last seen at ${formatUnixTime(st.wasOnline)}" to false
            is UserStatusEmpty -> "offline" to false
            else -> "offline" to false
        }
    }

    fun extractTextEntities(formattedText: FormattedText): List<MessageTextEntity> {
        if (formattedText.entities.isEmpty()) return emptyList()
        return formattedText.entities.mapNotNull { entity ->
            val mappedType = when (val t = entity.type) {
                is TextEntityTypeBold -> MessageTextEntityType.BOLD to null
                is TextEntityTypeItalic -> MessageTextEntityType.ITALIC to null
                is TextEntityTypeUnderline -> MessageTextEntityType.UNDERLINE to null
                is TextEntityTypeStrikethrough -> MessageTextEntityType.STRIKETHROUGH to null
                is TextEntityTypeCode -> MessageTextEntityType.CODE to null
                is TextEntityTypePre, is TextEntityTypePreCode -> MessageTextEntityType.PRE to null
                is TextEntityTypeUrl -> MessageTextEntityType.URL to null
                is TextEntityTypeTextUrl -> MessageTextEntityType.TEXT_URL to t.url
                is TextEntityTypeMention -> MessageTextEntityType.MENTION to null
                is TextEntityTypeHashtag -> MessageTextEntityType.HASHTAG to null
                is TextEntityTypeSpoiler -> MessageTextEntityType.SPOILER to null
                else -> null
            } ?: return@mapNotNull null

            MessageTextEntity(
                offset = entity.offset,
                length = entity.length,
                type = mappedType.first,
                url = mappedType.second
            )
        }
    }

    fun previewText(content: MessageContent?): String = when (content) {
        null -> ""
        is MessageText -> content.text.text
        is MessagePhoto -> {
            val cap = content.caption.text.trim()
            if (cap.isNotEmpty()) "📷 $cap" else "📷 Photo"
        }
        is MessageVideo -> {
            val cap = content.caption.text.trim()
            if (cap.isNotEmpty()) "🎥 $cap" else "🎥 Video"
        }
        is MessageVoiceNote -> "🎤 Voice message (${content.voiceNote.duration}s)"
        is MessageVideoNote -> "⚪ Video message (${content.videoNote.duration}s)"
        is MessageAudio -> "🎵 ${content.audio.title.ifBlank { content.audio.fileName }}"
        is MessageDocument -> "📄 ${content.document.fileName.ifBlank { "Document" }}"
        is MessageSticker -> "${content.sticker.emoji} Sticker"
        is MessageAnimation -> "🎞 GIF"
        is MessagePoll -> "📊 ${content.poll.question.text}"
        is MessageLocation -> "📍 Location"
        is MessageVenue -> "📍 ${content.venue.title}"
        is MessageContact -> "👤 ${content.contact.firstName}"
        is MessageCall -> if (content.isVideo) "📹 Video call" else "📞 Call"
        is MessagePinMessage -> "📌 Pinned a message"
        else -> "Message"
    }

    fun isTypingAction(action: ChatAction): Boolean = action !is ChatActionCancel

    fun formatChatActionLabel(action: ChatAction): String? = when (action) {
        is ChatActionCancel -> null
        is ChatActionTyping -> "typing..."
        is ChatActionRecordingVoiceNote -> "recording voice message..."
        is ChatActionRecordingVideoNote -> "recording video message..."
        is ChatActionUploadingPhoto -> "sending photo..."
        is ChatActionUploadingVideo -> "sending video..."
        is ChatActionUploadingDocument -> "sending file..."
        is ChatActionChoosingSticker -> "choosing sticker..."
        else -> "typing..."
    }
}
