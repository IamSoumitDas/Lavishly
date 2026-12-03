package com.soumit.lavishly.data.calls

import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

enum class CallStatus {
    RINGING,
    CONNECTING,
    CONNECTED,
    ENDED
}

enum class AudioRoute(val label: String) {
    EARPIECE("Phone Earpiece"),
    SPEAKER("Speakerphone"),
    BLUETOOTH("Bluetooth Headset")
}

enum class CallDirection {
    OUTGOING,
    INCOMING,
    MISSED
}

data class ActiveCallSession(
    val id: String,
    val chatId: String,
    val peerName: String,
    val peerInitials: String,
    val peerAvatarColorHex: Long,
    val isVideoCall: Boolean,
    val status: CallStatus = CallStatus.RINGING,
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isCameraOn: Boolean = isVideoCall,
    val isFrontCamera: Boolean = true,
    val isScreenSharing: Boolean = false,
    val audioRoute: AudioRoute = if (isVideoCall) AudioRoute.SPEAKER else AudioRoute.EARPIECE,
    val encryptionEmojis: List<String> = listOf("🦊", "🔑", "⚡", "💎"),
    val signalQualityBars: Int = 4,
    val isMinimized: Boolean = false
) {
    fun formattedDuration(): String {
        val mins = durationSeconds / 60
        val secs = durationSeconds % 60
        return "${mins.toString().padStart(2, '0')}:${secs.toString().padStart(2, '0')}"
    }
}

data class CallLogEntry(
    val id: String,
    val chatId: String,
    val peerName: String,
    val peerInitials: String,
    val peerAvatarColorHex: Long,
    val isVideo: Boolean,
    val direction: CallDirection,
    val timestampLabel: String,
    val durationLabel: String
)

interface CallRepository {
    val callLogs: StateFlow<List<CallLogEntry>>
    fun recordCall(session: ActiveCallSession)
}

class SimulatedCallRepository : CallRepository {
    private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

    private val _callLogs = MutableStateFlow(
        listOf(
            CallLogEntry(
                id = "log_1",
                chatId = "maya",
                peerName = "Maya Lin",
                peerInitials = "ML",
                peerAvatarColorHex = 0xFF006B5EL,
                isVideo = true,
                direction = CallDirection.OUTGOING,
                timestampLabel = "Yesterday, 19:20",
                durationLabel = "14m 18s"
            ),
            CallLogEntry(
                id = "log_2",
                chatId = "arjun",
                peerName = "Arjun Mehta",
                peerInitials = "AM",
                peerAvatarColorHex = 0xFF984061L,
                isVideo = false,
                direction = CallDirection.INCOMING,
                timestampLabel = "Yesterday, 11:04",
                durationLabel = "6m 42s"
            ),
            CallLogEntry(
                id = "log_3",
                chatId = "elena",
                peerName = "Elena Rostova",
                peerInitials = "ER",
                peerAvatarColorHex = 0xFFB3261EL,
                isVideo = false,
                direction = CallDirection.MISSED,
                timestampLabel = "Mon, 21:45",
                durationLabel = "Missed"
            )
        )
    )
    override val callLogs: StateFlow<List<CallLogEntry>> = _callLogs.asStateFlow()

    override fun recordCall(session: ActiveCallSession) {
        val durationText = if (session.durationSeconds > 0) {
            val m = session.durationSeconds / 60
            val s = session.durationSeconds % 60
            if (m > 0) "${m}m ${s}s" else "${s}s"
        } else {
            "Cancelled"
        }
        val entry = CallLogEntry(
            id = "log_${UUID.randomUUID().toString().take(8)}",
            chatId = session.chatId,
            peerName = session.peerName,
            peerInitials = session.peerInitials,
            peerAvatarColorHex = session.peerAvatarColorHex,
            isVideo = session.isVideoCall || session.isCameraOn,
            direction = CallDirection.OUTGOING,
            timestampLabel = "Today, ${timeFormat.format(Date())}",
            durationLabel = durationText
        )
        _callLogs.update { listOf(entry) + it }
    }
}
