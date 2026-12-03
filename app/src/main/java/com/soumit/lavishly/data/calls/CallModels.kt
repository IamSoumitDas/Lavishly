package com.soumit.lavishly.data.calls

import com.soumit.lavishly.data.chats.ChatItem
import kotlinx.coroutines.flow.StateFlow

enum class CallStatus {
    DIALING,
    RINGING,
    EXCHANGING_KEYS,
    CONNECTED,
    HANGING_UP,
    ENDED
}

data class ActiveCallState(
    val callId: Int,
    val peerUserId: Long,
    val peerName: String,
    val peerInitials: String,
    val peerAvatarColorHex: Long,
    val peerAvatarPath: String? = null,
    val isOutgoing: Boolean,
    val isVideo: Boolean,
    val status: CallStatus,
    val statusDetail: String,
    val verificationEmojis: List<String> = emptyList(),
    val durationSeconds: Int = 0,
    val isMuted: Boolean = false,
    val isSpeakerOn: Boolean = false,
    val isLocalVideoEnabled: Boolean = isVideo
)

interface CallController {
    val activeCall: StateFlow<ActiveCallState?>
    fun startCall(chat: ChatItem, isVideo: Boolean): Result<Unit>
    fun acceptIncomingCall()
    fun endOrDeclineCall()
    fun toggleMute()
    fun toggleSpeaker()
    fun toggleVideo()
}
