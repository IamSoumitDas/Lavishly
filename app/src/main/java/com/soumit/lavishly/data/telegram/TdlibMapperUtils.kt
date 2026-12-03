package com.soumit.lavishly.data.telegram

import dev.g000sha256.tdl.dto.ChatActionCancel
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
        is MessageVideoNote -> "⚪ Video message"
        is MessageAudio -> "🎵 ${content.audio.title.ifBlank { content.audio.fileName }}"
        is MessageDocument -> "📄 ${content.document.fileName.ifBlank { "Document" }}"
        is MessageSticker -> "${content.sticker.emoji} Sticker"
        is MessageAnimation -> "🎞 GIF"
        is MessagePoll -> "📊 ${content.poll.question.text}"
        is MessageLocation -> "📍 Location"
        is MessageVenue -> "📍 ${content.venue.title}"
        is MessageContact -> "👤 ${content.contact.firstName}"
        is MessageCall -> "📞 Call"
        is MessagePinMessage -> "📌 Pinned a message"
        else -> "Message"
    }

    fun isTypingAction(action: dev.g000sha256.tdl.dto.ChatAction): Boolean =
        action !is ChatActionCancel
}
