package com.soumit.lavishly.data.telegram

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioDeviceInfo
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import com.soumit.lavishly.data.calls.ActiveCallState
import com.soumit.lavishly.data.calls.CallController
import com.soumit.lavishly.data.calls.CallStatus
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.Call
import dev.g000sha256.tdl.dto.CallDiscardReasonDeclined
import dev.g000sha256.tdl.dto.CallDiscardReasonDisconnected
import dev.g000sha256.tdl.dto.CallDiscardReasonEmpty
import dev.g000sha256.tdl.dto.CallDiscardReasonHungUp
import dev.g000sha256.tdl.dto.CallDiscardReasonMissed
import dev.g000sha256.tdl.dto.CallProtocol
import dev.g000sha256.tdl.dto.CallStateDiscarded
import dev.g000sha256.tdl.dto.CallStateError
import dev.g000sha256.tdl.dto.CallStateExchangingKeys
import dev.g000sha256.tdl.dto.CallStateHangingUp
import dev.g000sha256.tdl.dto.CallStatePending
import dev.g000sha256.tdl.dto.CallStateReady
import dev.g000sha256.tdl.dto.UpdateCall
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

class TdlibCallController(
    context: Context,
    private val tdlibManager: TdlibClientManager
) : CallController {

    private val appContext = context.applicationContext
    private val audioManager = appContext.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
    )

    private val _activeCall = MutableStateFlow<ActiveCallState?>(null)
    override val activeCall: StateFlow<ActiveCallState?> = _activeCall.asStateFlow()

    private var durationJob: Job? = null
    private var dismissJob: Job? = null
    private var activeRingtone: Ringtone? = null

    init {
        observeCallUpdates()
    }

    override fun startCall(chat: ChatItem, isVideo: Boolean): Result<Unit> {
        if (chat.chatType != ChatType.PRIVATE && chat.chatType != ChatType.SECRET) {
            return Result.failure(
                IllegalStateException(
                    when (chat.chatType) {
                        ChatType.SAVED_MESSAGES -> "Calls are not available in Saved Messages"
                        ChatType.BOT -> "Bots cannot be called directly"
                        else -> "Direct calls are only available in 1-on-1 chats"
                    }
                )
            )
        }
        val userId = chat.peerUserId ?: chat.id.toLongOrNull()
        if (userId == null || userId <= 0L) {
            return Result.failure(IllegalStateException("Could not resolve recipient user ID"))
        }
        val client = tdlibManager.currentClientOrNull()
            ?: return Result.failure(IllegalStateException("Connect to Telegram to place calls"))

        if (_activeCall.value != null) {
            return Result.failure(IllegalStateException("Another call is already active"))
        }

        dismissJob?.cancel()
        durationJob?.cancel()

        _activeCall.value = ActiveCallState(
            callId = 0,
            peerUserId = userId,
            peerName = chat.title,
            peerInitials = chat.initials,
            peerAvatarColorHex = chat.avatarColorHex,
            peerAvatarPath = chat.avatarPath,
            isOutgoing = true,
            isVideo = isVideo,
            status = CallStatus.DIALING,
            statusDetail = "Calling...",
            isSpeakerOn = isVideo,
            isLocalVideoEnabled = isVideo
        )
        applyAudioRouting(isMuted = false, isSpeakerOn = isVideo)

        scope.launch {
            val res = client.createCall(
                userId = userId,
                protocol = defaultCallProtocol(),
                isVideo = isVideo
            )
            when (res) {
                is TdlResult.Success -> {
                    _activeCall.update { current ->
                        if (current != null && current.callId == 0) {
                            current.copy(callId = res.result.id)
                        } else {
                            current
                        }
                    }
                }
                is TdlResult.Failure -> {
                    stopRingtone()
                    _activeCall.update { current ->
                        current?.copy(
                            status = CallStatus.ENDED,
                            statusDetail = res.message.ifBlank { "Unable to start call" }
                        )
                    }
                    scheduleAutoDismiss()
                }
            }
        }
        return Result.success(Unit)
    }

    override fun acceptIncomingCall() {
        val current = _activeCall.value ?: return
        if (current.isOutgoing || current.callId <= 0) return
        stopRingtone()
        _activeCall.update {
            it?.copy(
                status = CallStatus.EXCHANGING_KEYS,
                statusDetail = "Connecting..."
            )
        }
        scope.launch {
            val res = tdlibManager.currentClientOrNull()?.acceptCall(
                callId = current.callId,
                protocol = defaultCallProtocol()
            )
            if (res is TdlResult.Failure) {
                _activeCall.update {
                    it?.copy(
                        status = CallStatus.ENDED,
                        statusDetail = res.message.ifBlank { "Failed to accept call" }
                    )
                }
                scheduleAutoDismiss()
            }
        }
    }

    override fun endOrDeclineCall() {
        val current = _activeCall.value ?: return
        stopRingtone()
        durationJob?.cancel()
        resetAudioRouting()

        val callId = current.callId
        val duration = current.durationSeconds
        val isVideo = current.isVideo

        _activeCall.update {
            it?.copy(
                status = CallStatus.ENDED,
                statusDetail = if (!current.isOutgoing && current.status == CallStatus.RINGING) {
                    "Declined"
                } else {
                    "Call ended"
                }
            )
        }
        scheduleAutoDismiss(delayMs = 900L)

        if (callId > 0) {
            scope.launch {
                tdlibManager.currentClientOrNull()?.discardCall(
                    callId = callId,
                    isDisconnected = false,
                    inviteLink = "",
                    duration = duration,
                    isVideo = isVideo,
                    connectionId = 0L
                )
            }
        }
    }

    override fun toggleMute() {
        val nextMuted = !(_activeCall.value?.isMuted ?: false)
        _activeCall.update { it?.copy(isMuted = nextMuted) }
        val speaker = _activeCall.value?.isSpeakerOn ?: false
        applyAudioRouting(isMuted = nextMuted, isSpeakerOn = speaker)
    }

    override fun toggleSpeaker() {
        val nextSpeaker = !(_activeCall.value?.isSpeakerOn ?: false)
        _activeCall.update { it?.copy(isSpeakerOn = nextSpeaker) }
        val muted = _activeCall.value?.isMuted ?: false
        applyAudioRouting(isMuted = muted, isSpeakerOn = nextSpeaker)
    }

    override fun toggleVideo() {
        _activeCall.update { current ->
            current?.copy(isLocalVideoEnabled = !current.isLocalVideoEnabled)
        }
    }

    private fun observeCallUpdates() {
        scope.launch {
            tdlibManager.allUpdates.collect { update ->
                if (update is UpdateCall) {
                    handleCallUpdate(update.call)
                }
            }
        }
    }

    private suspend fun handleCallUpdate(call: Call) {
        val existing = _activeCall.value
        if (existing != null && existing.callId != 0 && existing.callId != call.id &&
            existing.status != CallStatus.ENDED
        ) {
            // Busy: ignore unrelated call updates while another call is active
            return
        }

        val cachedUser = tdlibManager.getOrFetchUser(call.userId)
        val resolvedName = existing?.peerName?.takeIf { it.isNotBlank() } ?: cachedUser?.let { u ->
            listOf(u.firstName, u.lastName).filter { it.isNotBlank() }.joinToString(" ")
                .ifBlank { u.usernames?.editableUsername ?: "Telegram User" }
        } ?: "Telegram User"

        val resolvedAvatar = existing?.peerAvatarPath ?: cachedUser?.profilePhoto?.small?.let { small ->
            tdlibManager.requestFileDownload(small, priority = 16)
        }

        val initials = resolvedName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }

        when (val state = call.state) {
            is CallStatePending -> {
                dismissJob?.cancel()
                val nextStatus = if (call.isOutgoing) {
                    if (state.isReceived) CallStatus.RINGING else CallStatus.DIALING
                } else {
                    CallStatus.RINGING
                }
                val detail = when {
                    !call.isOutgoing -> if (call.isVideo) "Incoming video call" else "Incoming voice call"
                    state.isReceived -> "Ringing..."
                    state.isCreated -> "Waiting for user..."
                    else -> "Calling..."
                }
                if (!call.isOutgoing) {
                    startIncomingRingtone()
                }
                _activeCall.value = (existing ?: ActiveCallState(
                    callId = call.id,
                    peerUserId = call.userId,
                    peerName = resolvedName,
                    peerInitials = initials,
                    peerAvatarColorHex = TdlibMapperUtils.avatarColorForId(call.userId),
                    peerAvatarPath = resolvedAvatar,
                    isOutgoing = call.isOutgoing,
                    isVideo = call.isVideo,
                    status = nextStatus,
                    statusDetail = detail,
                    isSpeakerOn = call.isVideo,
                    isLocalVideoEnabled = call.isVideo
                )).copy(
                    callId = call.id,
                    peerName = resolvedName,
                    peerAvatarPath = resolvedAvatar,
                    status = nextStatus,
                    statusDetail = detail
                )
            }

            is CallStateExchangingKeys -> {
                stopRingtone()
                _activeCall.update { current ->
                    (current ?: ActiveCallState(
                        callId = call.id,
                        peerUserId = call.userId,
                        peerName = resolvedName,
                        peerInitials = initials,
                        peerAvatarColorHex = TdlibMapperUtils.avatarColorForId(call.userId),
                        peerAvatarPath = resolvedAvatar,
                        isOutgoing = call.isOutgoing,
                        isVideo = call.isVideo,
                        status = CallStatus.EXCHANGING_KEYS,
                        statusDetail = "Exchanging encryption keys..."
                    )).copy(
                        callId = call.id,
                        status = CallStatus.EXCHANGING_KEYS,
                        statusDetail = "Exchanging encryption keys..."
                    )
                }
            }

            is CallStateReady -> {
                stopRingtone()
                _activeCall.update { current ->
                    (current ?: ActiveCallState(
                        callId = call.id,
                        peerUserId = call.userId,
                        peerName = resolvedName,
                        peerInitials = initials,
                        peerAvatarColorHex = TdlibMapperUtils.avatarColorForId(call.userId),
                        peerAvatarPath = resolvedAvatar,
                        isOutgoing = call.isOutgoing,
                        isVideo = call.isVideo,
                        status = CallStatus.CONNECTED,
                        statusDetail = "Connected"
                    )).copy(
                        callId = call.id,
                        status = CallStatus.CONNECTED,
                        statusDetail = "Connected • E2E verified",
                        verificationEmojis = state.emojis.toList()
                    )
                }
                startDurationTicker(call.id)
            }

            is CallStateHangingUp -> {
                stopRingtone()
                durationJob?.cancel()
                _activeCall.update {
                    it?.copy(status = CallStatus.HANGING_UP, statusDetail = "Hanging up...")
                }
            }

            is CallStateDiscarded -> {
                stopRingtone()
                durationJob?.cancel()
                resetAudioRouting()
                val detail = when (state.reason) {
                    is CallDiscardReasonDeclined -> "Declined"
                    is CallDiscardReasonMissed -> "Missed call"
                    is CallDiscardReasonDisconnected -> "Disconnected"
                    is CallDiscardReasonHungUp,
                    is CallDiscardReasonEmpty -> "Call ended"
                    else -> "Call ended"
                }
                _activeCall.update {
                    it?.copy(status = CallStatus.ENDED, statusDetail = detail)
                }
                scheduleAutoDismiss()
            }

            is CallStateError -> {
                stopRingtone()
                durationJob?.cancel()
                resetAudioRouting()
                val detail = state.error.message.ifBlank { "Call failed (${state.error.code})" }
                _activeCall.update {
                    it?.copy(status = CallStatus.ENDED, statusDetail = detail)
                }
                scheduleAutoDismiss(delayMs = 2000L)
            }

            else -> Unit
        }
    }

    private fun startDurationTicker(callId: Int) {
        if (durationJob?.isActive == true) return
        durationJob = scope.launch {
            while (true) {
                delay(1.seconds)
                val current = _activeCall.value ?: break
                if (current.callId != callId || current.status != CallStatus.CONNECTED) break
                _activeCall.update { state ->
                    state?.copy(durationSeconds = state.durationSeconds + 1)
                }
            }
        }
    }

    private fun scheduleAutoDismiss(delayMs: Long = 1400L) {
        dismissJob?.cancel()
        dismissJob = scope.launch {
            delay(delayMs.milliseconds)
            _activeCall.value = null
        }
    }

    private fun startIncomingRingtone() {
        runCatching {
            if (activeRingtone?.isPlaying == true) return
            val uri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE) ?: return
            val ringtone = RingtoneManager.getRingtone(appContext, uri) ?: return
            ringtone.audioAttributes = AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_NOTIFICATION_RINGTONE)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            ringtone.play()
            activeRingtone = ringtone
        }
    }

    private fun stopRingtone() {
        runCatching {
            activeRingtone?.stop()
        }
        activeRingtone = null
    }

    private fun applyAudioRouting(isMuted: Boolean, isSpeakerOn: Boolean) {
        runCatching {
            val am = audioManager ?: return
            am.mode = AudioManager.MODE_IN_COMMUNICATION
            am.isMicrophoneMute = isMuted
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (isSpeakerOn) {
                    val speaker = am.availableCommunicationDevices
                        .firstOrNull { it.type == AudioDeviceInfo.TYPE_BUILTIN_SPEAKER }
                    if (speaker != null) {
                        am.setCommunicationDevice(speaker)
                    }
                } else {
                    am.clearCommunicationDevice()
                }
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = isSpeakerOn
            }
        }
    }

    private fun resetAudioRouting() {
        runCatching {
            val am = audioManager ?: return
            am.isMicrophoneMute = false
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                am.clearCommunicationDevice()
            } else {
                @Suppress("DEPRECATION")
                am.isSpeakerphoneOn = false
            }
            am.mode = AudioManager.MODE_NORMAL
        }
    }

    private fun defaultCallProtocol(): CallProtocol = CallProtocol(
        udpP2p = true,
        udpReflector = true,
        minLayer = 65,
        maxLayer = 92,
        libraryVersions = arrayOf("2.4.4", "2.7.7", "4.0.0")
    )
}
