package com.soumit.lavishly.ui.calls

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.calls.ActiveCallSession
import com.soumit.lavishly.data.calls.AudioRoute
import com.soumit.lavishly.data.calls.CallLogEntry
import com.soumit.lavishly.data.calls.CallRepository
import com.soumit.lavishly.data.calls.CallStatus
import com.soumit.lavishly.data.calls.SimulatedCallRepository
import com.soumit.lavishly.data.chats.ChatItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

data class CallUiState(
    val activeCall: ActiveCallSession? = null,
    val callLogs: List<CallLogEntry> = emptyList(),
    val isAudioRouteSheetOpen: Boolean = false,
    val isEncryptionDialogOpen: Boolean = false
)

class CallViewModel(
    private val repository: CallRepository = SimulatedCallRepository()
) : ViewModel() {

    private val activeCallFlow = MutableStateFlow<ActiveCallSession?>(null)
    private val audioSheetFlow = MutableStateFlow(false)
    private val encryptionDialogFlow = MutableStateFlow(false)

    private var callLifecycleJob: Job? = null

    val uiState: StateFlow<CallUiState> = combine(
        activeCallFlow,
        repository.callLogs,
        audioSheetFlow,
        encryptionDialogFlow
    ) { active, logs, audioSheet, encDialog ->
        CallUiState(
            activeCall = active,
            callLogs = logs,
            isAudioRouteSheetOpen = audioSheet,
            isEncryptionDialogOpen = encDialog
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = CallUiState()
    )

    fun startCall(chat: ChatItem, isVideo: Boolean) {
        startCallInternal(
            chatId = chat.id,
            peerName = chat.title,
            peerInitials = chat.initials,
            peerAvatarColorHex = chat.avatarColorHex,
            isVideo = isVideo
        )
    }

    fun redialFromLog(entry: CallLogEntry, isVideo: Boolean) {
        startCallInternal(
            chatId = entry.chatId,
            peerName = entry.peerName,
            peerInitials = entry.peerInitials,
            peerAvatarColorHex = entry.peerAvatarColorHex,
            isVideo = isVideo
        )
    }

    private fun startCallInternal(
        chatId: String,
        peerName: String,
        peerInitials: String,
        peerAvatarColorHex: Long,
        isVideo: Boolean
    ) {
        callLifecycleJob?.cancel()
        val emojiPool = listOf("🦊", "🔑", "⚡", "💎", "🚀", "🎧", "🛡️", "🌊", "🔥", "✨")
        val sessionEmojis = emojiPool.shuffled().take(4)

        activeCallFlow.value = ActiveCallSession(
            id = "call_${UUID.randomUUID().toString().take(8)}",
            chatId = chatId,
            peerName = peerName,
            peerInitials = peerInitials,
            peerAvatarColorHex = peerAvatarColorHex,
            isVideoCall = isVideo,
            status = CallStatus.RINGING,
            encryptionEmojis = sessionEmojis,
            signalQualityBars = 4
        )
        audioSheetFlow.value = false
        encryptionDialogFlow.value = false

        callLifecycleJob = viewModelScope.launch {
            delay(1600.milliseconds)
            activeCallFlow.update { it?.copy(status = CallStatus.CONNECTING) }
            delay(1100.milliseconds)
            activeCallFlow.update { it?.copy(status = CallStatus.CONNECTED) }

            while (true) {
                delay(1.seconds)
                activeCallFlow.update { current ->
                    current?.let {
                        val nextSignal = if (it.durationSeconds % 7 == 0) 3 else 4
                        it.copy(
                            durationSeconds = it.durationSeconds + 1,
                            signalQualityBars = nextSignal
                        )
                    }
                }
            }
        }
    }

    fun toggleMute() {
        activeCallFlow.update { it?.copy(isMuted = !it.isMuted) }
    }

    fun toggleVideo() {
        activeCallFlow.update { current ->
            current?.let {
                val nextCam = !it.isCameraOn
                it.copy(
                    isCameraOn = nextCam,
                    isVideoCall = it.isVideoCall || nextCam,
                    audioRoute = if (nextCam && it.audioRoute == AudioRoute.EARPIECE) {
                        AudioRoute.SPEAKER
                    } else {
                        it.audioRoute
                    }
                )
            }
        }
    }

    fun flipCamera() {
        activeCallFlow.update { it?.copy(isFrontCamera = !it.isFrontCamera) }
    }

    fun toggleScreenShare() {
        activeCallFlow.update { current ->
            current?.let { it.copy(isScreenSharing = !it.isScreenSharing) }
        }
    }

    fun setAudioRoute(route: AudioRoute) {
        activeCallFlow.update { it?.copy(audioRoute = route) }
        audioSheetFlow.value = false
    }

    fun openAudioRouteSheet() {
        audioSheetFlow.value = true
    }

    fun dismissAudioRouteSheet() {
        audioSheetFlow.value = false
    }

    fun openEncryptionDialog() {
        encryptionDialogFlow.value = true
    }

    fun dismissEncryptionDialog() {
        encryptionDialogFlow.value = false
    }

    fun minimizeCall() {
        activeCallFlow.update { it?.copy(isMinimized = true) }
    }

    fun expandCall() {
        activeCallFlow.update { it?.copy(isMinimized = false) }
    }

    fun endCall() {
        val current = activeCallFlow.value ?: return
        callLifecycleJob?.cancel()
        audioSheetFlow.value = false
        encryptionDialogFlow.value = false

        repository.recordCall(current)
        activeCallFlow.value = current.copy(status = CallStatus.ENDED, isMinimized = false)

        viewModelScope.launch {
            delay(850.milliseconds)
            if (activeCallFlow.value?.id == current.id) {
                activeCallFlow.value = null
            }
        }
    }
}
