package com.soumit.lavishly.data.telegram

import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.ChatMessagesRepository
import com.soumit.lavishly.data.chat.ChatOutgoingAction
import com.soumit.lavishly.data.chat.GifItem
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.MessageReaction
import com.soumit.lavishly.data.chat.PollOption
import com.soumit.lavishly.data.chat.ReplyPreview
import com.soumit.lavishly.data.chat.StickerItem
import com.soumit.lavishly.data.chat.StickerPack
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.CallDiscardReasonDeclined
import dev.g000sha256.tdl.dto.CallDiscardReasonMissed
import dev.g000sha256.tdl.dto.ChatActionCancel
import dev.g000sha256.tdl.dto.ChatActionChoosingSticker
import dev.g000sha256.tdl.dto.ChatActionRecordingVideoNote
import dev.g000sha256.tdl.dto.ChatActionRecordingVoiceNote
import dev.g000sha256.tdl.dto.ChatActionTyping
import dev.g000sha256.tdl.dto.ChatActionUploadingPhoto
import dev.g000sha256.tdl.dto.Contact
import dev.g000sha256.tdl.dto.DraftMessage
import dev.g000sha256.tdl.dto.DraftMessageContentText
import dev.g000sha256.tdl.dto.FormattedText
import dev.g000sha256.tdl.dto.InputAnimation
import dev.g000sha256.tdl.dto.InputAudio
import dev.g000sha256.tdl.dto.InputDocument
import dev.g000sha256.tdl.dto.InputFileId
import dev.g000sha256.tdl.dto.InputFileLocal
import dev.g000sha256.tdl.dto.InputMessageAnimation
import dev.g000sha256.tdl.dto.InputMessageAudio
import dev.g000sha256.tdl.dto.InputMessageContact
import dev.g000sha256.tdl.dto.InputMessageContent
import dev.g000sha256.tdl.dto.InputMessageDocument
import dev.g000sha256.tdl.dto.InputMessageLocation
import dev.g000sha256.tdl.dto.InputMessagePhoto
import dev.g000sha256.tdl.dto.InputMessagePoll
import dev.g000sha256.tdl.dto.InputMessageReplyToMessage
import dev.g000sha256.tdl.dto.InputMessageSticker
import dev.g000sha256.tdl.dto.InputMessageText
import dev.g000sha256.tdl.dto.InputMessageVideo
import dev.g000sha256.tdl.dto.InputMessageVideoNote
import dev.g000sha256.tdl.dto.InputMessageVoiceNote
import dev.g000sha256.tdl.dto.InputPhoto
import dev.g000sha256.tdl.dto.InputPollOption
import dev.g000sha256.tdl.dto.InputPollTypeRegular
import dev.g000sha256.tdl.dto.InputSticker
import dev.g000sha256.tdl.dto.InputThumbnail
import dev.g000sha256.tdl.dto.InputVideo
import dev.g000sha256.tdl.dto.InputVideoNote
import dev.g000sha256.tdl.dto.InputVoiceNote
import dev.g000sha256.tdl.dto.Location
import dev.g000sha256.tdl.dto.Message
import dev.g000sha256.tdl.dto.MessageAnimation
import dev.g000sha256.tdl.dto.MessageAudio
import dev.g000sha256.tdl.dto.MessageCall
import dev.g000sha256.tdl.dto.MessageContact
import dev.g000sha256.tdl.dto.MessageDocument
import dev.g000sha256.tdl.dto.MessageLocation
import dev.g000sha256.tdl.dto.MessageOriginChat
import dev.g000sha256.tdl.dto.MessageOriginHiddenUser
import dev.g000sha256.tdl.dto.MessageOriginUser
import dev.g000sha256.tdl.dto.MessagePhoto
import dev.g000sha256.tdl.dto.MessagePoll
import dev.g000sha256.tdl.dto.MessageReplyToMessage
import dev.g000sha256.tdl.dto.MessageSchedulingState
import dev.g000sha256.tdl.dto.MessageSchedulingStateSendAtDate
import dev.g000sha256.tdl.dto.MessageSchedulingStateSendWhenOnline
import dev.g000sha256.tdl.dto.MessageSelfDestructTypeTimer
import dev.g000sha256.tdl.dto.MessageSendOptions
import dev.g000sha256.tdl.dto.MessageSenderChat
import dev.g000sha256.tdl.dto.MessageSenderUser
import dev.g000sha256.tdl.dto.MessageSticker
import dev.g000sha256.tdl.dto.MessageText
import dev.g000sha256.tdl.dto.MessageVenue
import dev.g000sha256.tdl.dto.MessageVideo
import dev.g000sha256.tdl.dto.MessageVideoNote
import dev.g000sha256.tdl.dto.MessageVoiceNote
import dev.g000sha256.tdl.dto.ReactionTypeEmoji
import dev.g000sha256.tdl.dto.StickerFormatWebp
import dev.g000sha256.tdl.dto.StickerSet
import dev.g000sha256.tdl.dto.StickerTypeRegular
import dev.g000sha256.tdl.dto.UpdateChatAction
import dev.g000sha256.tdl.dto.UpdateChatHasScheduledMessages
import dev.g000sha256.tdl.dto.UpdateChatReadOutbox
import dev.g000sha256.tdl.dto.UpdateDeleteMessages
import dev.g000sha256.tdl.dto.UpdateFile
import dev.g000sha256.tdl.dto.UpdateMessageContent
import dev.g000sha256.tdl.dto.UpdateMessageInteractionInfo
import dev.g000sha256.tdl.dto.UpdateMessageSendSucceeded
import dev.g000sha256.tdl.dto.UpdateNewMessage
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onCompletion
import kotlinx.coroutines.flow.onStart
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs

class TdlibChatMessagesRepository(
    private val tdlibManager: TdlibClientManager
) : ChatMessagesRepository {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
    )
    private val rawMessagesByChat = ConcurrentHashMap<Long, LinkedHashMap<Long, Message>>()
    private val rawScheduledByChat = ConcurrentHashMap<Long, LinkedHashMap<Long, Message>>()
    private val lastReadOutboxByChat = ConcurrentHashMap<Long, Long>()
    private val usersCache get() = tdlibManager.usersCache
    private val chatTitlesCache = ConcurrentHashMap<Long, String>()
    private val fileIdToChatIds = ConcurrentHashMap<Int, MutableSet<Long>>()
    private val stickerFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val gifFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val activeObservedChats = ConcurrentHashMap.newKeySet<Long>()
    private val rawStickerSets = mutableListOf<StickerSet>()
    private val rawSavedAnimations = mutableListOf<dev.g000sha256.tdl.dto.Animation>()
    @Volatile
    private var loadingStickersAndGifs = false
    private val loadingOlderChats = ConcurrentHashMap.newKeySet<Long>()
    private val exhaustedHistoryChats = ConcurrentHashMap.newKeySet<Long>()

    private val mappedMessagesByChat = MutableStateFlow<Map<Long, List<ChatMessage>>>(emptyMap())
    private val mappedScheduledByChat = MutableStateFlow<Map<Long, List<ChatMessage>>>(emptyMap())
    private val partnerActivityByChat = MutableStateFlow<Map<Long, String?>>(emptyMap())
    private val stickerPacksFlow = MutableStateFlow<List<StickerPack>>(emptyList())
    private val savedGifsFlow = MutableStateFlow<List<GifItem>>(emptyList())
    private val partnerActivityClearJobs = ConcurrentHashMap<Long, Job>()
    private val timeFormatter = SimpleDateFormat("HH:mm", Locale.getDefault())

    init {
        observeUpdates()
    }

    override fun observeMessages(chat: ChatItem): Flow<List<ChatMessage>> {
        val chatId = chat.id.toLongOrNull() ?: return mappedMessagesByChat.map { emptyList() }
        chatTitlesCache[chatId] = chat.title

        return mappedMessagesByChat
            .map { map -> map[chatId].orEmpty() }
            .onStart {
                activeObservedChats.add(chatId)
                scope.launch { openAndLoadHistory(chatId) }
            }
            .onCompletion {
                activeObservedChats.remove(chatId)
                scope.launch { tdlibManager.currentClientOrNull()?.closeChat(chatId) }
            }
    }

    override fun observeScheduledMessages(chat: ChatItem): Flow<List<ChatMessage>> {
        val chatId = chat.id.toLongOrNull() ?: return mappedScheduledByChat.map { emptyList() }
        return mappedScheduledByChat.map { map -> map[chatId].orEmpty() }
    }

    override fun observePartnerActivity(chatId: String): Flow<String?> {
        val cid = chatId.toLongOrNull() ?: return partnerActivityByChat.map { null }
        return partnerActivityByChat.map { map -> map[cid] }
    }

    override fun observeStickerPacks(): Flow<List<StickerPack>> = stickerPacksFlow

    override fun observeSavedGifs(): Flow<List<GifItem>> = savedGifsFlow

    override fun loadStickersAndGifs() {
        if (loadingStickersAndGifs) return
        loadingStickersAndGifs = true
        scope.launch {
            try {
                val client = tdlibManager.currentClientOrNull() ?: return@launch
                val setsRes = client.getInstalledStickerSets(StickerTypeRegular())
                if (setsRes is TdlResult.Success) {
                    val loadedSets = mutableListOf<StickerSet>()
                    setsRes.result.sets.take(8).forEach { info ->
                        val setRes = client.getStickerSet(info.id)
                        if (setRes is TdlResult.Success) {
                            loadedSets += setRes.result
                        }
                    }
                    synchronized(rawStickerSets) {
                        rawStickerSets.clear()
                        rawStickerSets.addAll(loadedSets)
                    }
                    publishStickerPacks()
                }

                val animRes = client.getSavedAnimations()
                if (animRes is TdlResult.Success) {
                    synchronized(rawSavedAnimations) {
                        rawSavedAnimations.clear()
                        rawSavedAnimations.addAll(animRes.result.animations.take(24))
                    }
                    publishSavedGifs()
                }
            } finally {
                loadingStickersAndGifs = false
            }
        }
    }

    private fun publishStickerPacks() {
        val sets = synchronized(rawStickerSets) { rawStickerSets.toList() }
        val packs = sets.map { set ->
            val packThumbPath = set.thumbnail?.file?.let { f ->
                stickerFileIds.add(f.id)
                tdlibManager.requestFileDownload(f, priority = 14)
            }
            val items = set.stickers.take(32).map { s ->
                val isWebp = s.format is StickerFormatWebp
                val thumbPath = s.thumbnail?.file?.let { f ->
                    stickerFileIds.add(f.id)
                    tdlibManager.requestFileDownload(f, priority = 14)
                }
                val filePath = if (isWebp) {
                    stickerFileIds.add(s.sticker.id)
                    tdlibManager.requestFileDownload(s.sticker, priority = 14)
                } else {
                    thumbPath
                }
                StickerItem(
                    id = s.id,
                    setId = s.setId,
                    emoji = s.emoji.ifBlank { "✨" },
                    width = s.width.takeIf { it > 0 } ?: 512,
                    height = s.height.takeIf { it > 0 } ?: 512,
                    fileId = s.sticker.id,
                    localPath = filePath,
                    thumbnailPath = thumbPath,
                    isAnimated = !isWebp
                )
            }
            StickerPack(
                id = set.id,
                title = set.title,
                thumbnailPath = packThumbPath ?: items.firstOrNull()?.thumbnailPath ?: items.firstOrNull()?.localPath,
                stickers = items
            )
        }.filter { it.stickers.isNotEmpty() }
        stickerPacksFlow.value = packs
    }

    private fun publishSavedGifs() {
        val anims = synchronized(rawSavedAnimations) { rawSavedAnimations.toList() }
        savedGifsFlow.value = anims.map { anim ->
            val thumbPath = anim.thumbnail?.file?.let { f ->
                gifFileIds.add(f.id)
                tdlibManager.requestFileDownload(f, priority = 14)
            }
            val mp4Path = if (anim.animation.expectedSize in 1L..8_000_000L) {
                gifFileIds.add(anim.animation.id)
                tdlibManager.requestFileDownload(anim.animation, priority = 12)
            } else {
                tdlibManager.getCachedLocalFilePath(anim.animation.id)
            }
            GifItem(
                fileId = anim.animation.id,
                width = anim.width.takeIf { it > 0 } ?: 240,
                height = anim.height.takeIf { it > 0 } ?: 240,
                durationSeconds = anim.duration,
                localPath = mp4Path,
                thumbnailPath = thumbPath
            )
        }
    }

    override fun loadOlderMessages(chatId: String) {
        val cid = chatId.toLongOrNull() ?: return
        if (exhaustedHistoryChats.contains(cid) || !loadingOlderChats.add(cid)) return
        scope.launch {
            try {
                val client = tdlibManager.currentClientOrNull() ?: return@launch
                val bucket = rawMessagesByChat[cid] ?: return@launch
                val oldestId = synchronized(bucket) { bucket.keys.minOrNull() } ?: return@launch
                val res = client.getChatHistory(
                    chatId = cid,
                    fromMessageId = oldestId,
                    offset = 0,
                    limit = 50,
                    onlyLocal = false
                )
                if (res is TdlResult.Success) {
                    var msgs = res.result.messages.filterNotNull()
                    if (msgs.isEmpty()) {
                        // Retry once briefly because TDLib may still be syncing remote history chunk
                        delay(250)
                        val retry = client.getChatHistory(
                            chatId = cid,
                            fromMessageId = oldestId,
                            offset = 0,
                            limit = 50,
                            onlyLocal = false
                        )
                        if (retry is TdlResult.Success) {
                            msgs = retry.result.messages.filterNotNull()
                        }
                    }
                    if (msgs.isEmpty()) {
                        exhaustedHistoryChats.add(cid)
                    } else {
                        storeRawMessages(cid, msgs)
                    }
                }
            } finally {
                loadingOlderChats.remove(cid)
            }
        }
    }

    private suspend fun openAndLoadHistory(chatId: Long) {
        val client = tdlibManager.currentClientOrNull() ?: return
        client.openChat(chatId)
        exhaustedHistoryChats.remove(chatId)

        val chatRes = client.getChat(chatId)
        if (chatRes is TdlResult.Success) {
            chatTitlesCache[chatId] = chatRes.result.title
            lastReadOutboxByChat[chatId] = chatRes.result.lastReadOutboxMessageId
        }

        // TDLib often returns only locally cached messages (e.g. 1..15) on the first call;
        // loop until we fill a healthy initial viewport (>= 40 messages) or reach true end.
        var fromMessageId = 0L
        var totalFetched = 0
        var consecutiveEmpty = 0
        repeat(5) {
            val res = client.getChatHistory(
                chatId = chatId,
                fromMessageId = fromMessageId,
                offset = 0,
                limit = 50,
                onlyLocal = false
            )
            if (res !is TdlResult.Success) return@repeat
            val msgs = res.result.messages.filterNotNull()
            if (msgs.isEmpty()) {
                consecutiveEmpty++
                if (consecutiveEmpty >= 2) {
                    exhaustedHistoryChats.add(chatId)
                    return@repeat
                }
                delay(180)
            } else {
                consecutiveEmpty = 0
                storeRawMessages(chatId, msgs)
                totalFetched += msgs.size
                val minId = msgs.minOf { it.id }
                if (minId == fromMessageId) return@repeat
                fromMessageId = minId
                if (totalFetched >= 40) return@repeat
            }
        }
        refreshScheduledMessages(chatId)
    }

    private suspend fun refreshScheduledMessages(chatId: Long) {
        val client = tdlibManager.currentClientOrNull() ?: return
        val scheduledRes = client.getChatScheduledMessages(chatId)
        if (scheduledRes is TdlResult.Success) {
            val bucket = rawScheduledByChat.getOrPut(chatId) { LinkedHashMap() }
            synchronized(bucket) {
                bucket.clear()
                scheduledRes.result.messages.filterNotNull().forEach { m ->
                    bucket[m.id] = m
                }
            }
            publishScheduledChat(chatId)
        }
    }

    private fun observeUpdates() {
        scope.launch {
            tdlibManager.allUpdates.collect { update ->
                when (update) {
                    is UpdateNewMessage -> {
                        val msg = update.message
                        if (msg.schedulingState != null) {
                            storeScheduledMessages(msg.chatId, listOf(msg))
                        } else {
                            storeRawMessages(msg.chatId, listOf(msg))
                            if (!msg.isOutgoing && activeObservedChats.contains(msg.chatId)) {
                                scope.launch {
                                    tdlibManager.currentClientOrNull()?.viewMessages(
                                        msg.chatId,
                                        longArrayOf(msg.id),
                                        null,
                                        true
                                    )
                                }
                            }
                        }
                    }

                    is UpdateMessageSendSucceeded -> {
                        val msg = update.message
                        if (msg.schedulingState != null) {
                            val bucket = rawScheduledByChat.getOrPut(msg.chatId) { LinkedHashMap() }
                            synchronized(bucket) {
                                bucket.remove(update.oldMessageId)
                                bucket[msg.id] = msg
                            }
                            publishScheduledChat(msg.chatId)
                        } else {
                            val schedBucket = rawScheduledByChat[msg.chatId]
                            if (schedBucket != null) {
                                val removed = synchronized(schedBucket) {
                                    schedBucket.remove(update.oldMessageId) != null ||
                                        schedBucket.remove(msg.id) != null
                                }
                                if (removed) publishScheduledChat(msg.chatId)
                            }
                            val bucket = rawMessagesByChat.getOrPut(msg.chatId) { LinkedHashMap() }
                            synchronized(bucket) {
                                bucket.remove(update.oldMessageId)
                                bucket[msg.id] = msg
                            }
                            publishChat(msg.chatId)
                        }
                    }

                    is UpdateMessageContent -> {
                        val bucket = rawMessagesByChat[update.chatId]
                        if (bucket != null) {
                            synchronized(bucket) {
                                bucket[update.messageId]?.let { existing ->
                                    bucket[update.messageId] = existing.copyWith(content = update.newContent)
                                }
                            }
                            publishChat(update.chatId)
                        }
                        val schedBucket = rawScheduledByChat[update.chatId]
                        if (schedBucket != null) {
                            synchronized(schedBucket) {
                                schedBucket[update.messageId]?.let { existing ->
                                    schedBucket[update.messageId] = existing.copyWith(content = update.newContent)
                                }
                            }
                            publishScheduledChat(update.chatId)
                        }
                    }

                    is UpdateMessageInteractionInfo -> {
                        val bucket = rawMessagesByChat[update.chatId] ?: return@collect
                        synchronized(bucket) {
                            val existing = bucket[update.messageId] ?: return@collect
                            bucket[update.messageId] = existing.copyWith(interactionInfo = update.interactionInfo)
                        }
                        publishChat(update.chatId)
                    }

                    is UpdateDeleteMessages -> {
                        if (update.fromCache) return@collect
                        rawMessagesByChat[update.chatId]?.let { bucket ->
                            synchronized(bucket) {
                                update.messageIds.forEach { bucket.remove(it) }
                            }
                            publishChat(update.chatId)
                        }
                        rawScheduledByChat[update.chatId]?.let { schedBucket ->
                            val changed = synchronized(schedBucket) {
                                var any = false
                                update.messageIds.forEach { if (schedBucket.remove(it) != null) any = true }
                                any
                            }
                            if (changed) publishScheduledChat(update.chatId)
                        }
                    }

                    is UpdateChatHasScheduledMessages -> {
                        refreshScheduledMessages(update.chatId)
                    }

                    is UpdateChatReadOutbox -> {
                        lastReadOutboxByChat[update.chatId] = update.lastReadOutboxMessageId
                        publishChat(update.chatId)
                    }

                    is UpdateFile -> {
                        val file = update.file
                        if (file.local.isDownloadingCompleted && file.local.path.isNotBlank()) {
                            val chatIds = fileIdToChatIds[file.id]?.toList().orEmpty()
                            chatIds.forEach { cid -> publishChat(cid) }
                            if (stickerFileIds.contains(file.id)) publishStickerPacks()
                            if (gifFileIds.contains(file.id)) publishSavedGifs()
                        }
                    }

                    is UpdateChatAction -> {
                        val label = TdlibMapperUtils.formatChatActionLabel(update.action)
                        partnerActivityClearJobs.remove(update.chatId)?.cancel()
                        partnerActivityByChat.update { it + (update.chatId to label) }
                        if (label != null) {
                            partnerActivityClearJobs[update.chatId] = scope.launch {
                                delay(5_000)
                                partnerActivityByChat.update { it - update.chatId }
                            }
                        }
                    }

                    else -> Unit
                }
            }
        }
    }

    private fun storeRawMessages(chatId: Long, messages: List<Message>) {
        if (messages.isEmpty()) {
            publishChat(chatId)
            return
        }
        val bucket = rawMessagesByChat.getOrPut(chatId) { LinkedHashMap() }
        val missingUserIds = mutableSetOf<Long>()
        synchronized(bucket) {
            messages.forEach { msg ->
                bucket[msg.id] = msg
                val sender = msg.senderId
                if (sender is MessageSenderUser && !usersCache.containsKey(sender.userId)) {
                    missingUserIds += sender.userId
                }
            }
        }
        publishChat(chatId)

        if (missingUserIds.isNotEmpty()) {
            scope.launch {
                var updated = false
                missingUserIds.forEach { uid ->
                    if (tdlibManager.getOrFetchUser(uid) != null) {
                        updated = true
                    }
                }
                if (updated) publishChat(chatId)
            }
        }
    }

    private fun storeScheduledMessages(chatId: Long, messages: List<Message>) {
        if (messages.isEmpty()) {
            publishScheduledChat(chatId)
            return
        }
        val bucket = rawScheduledByChat.getOrPut(chatId) { LinkedHashMap() }
        synchronized(bucket) {
            messages.forEach { msg -> bucket[msg.id] = msg }
        }
        publishScheduledChat(chatId)
    }

    private fun publishChat(chatId: Long) {
        val bucket = rawMessagesByChat[chatId] ?: return
        val ordered = synchronized(bucket) {
            bucket.values.sortedBy { it.id }
        }
        val mapped = ordered.map { msg -> toChatMessage(chatId, msg, bucket) }
        mappedMessagesByChat.update { current ->
            current + (chatId to mapped)
        }
    }

    private fun publishScheduledChat(chatId: Long) {
        val bucket = rawScheduledByChat[chatId] ?: return
        val ordered = synchronized(bucket) {
            bucket.values.sortedBy { msg ->
                (msg.schedulingState as? MessageSchedulingStateSendAtDate)?.sendDate ?: Int.MAX_VALUE
            }
        }
        val mapped = ordered.map { msg -> toChatMessage(chatId, msg, bucket) }
        mappedScheduledByChat.update { current ->
            current + (chatId to mapped)
        }
    }

    private fun toChatMessage(
        chatId: Long,
        msg: Message,
        bucket: LinkedHashMap<Long, Message>
    ): ChatMessage {
        val senderId = msg.senderId
        val senderName = when {
            msg.isOutgoing -> "You"
            senderId is MessageSenderUser -> {
                usersCache[senderId.userId]?.let { u ->
                    listOf(u.firstName, u.lastName).filter { it.isNotBlank() }.joinToString(" ")
                } ?: chatTitlesCache[chatId] ?: "User"
            }
            senderId is MessageSenderChat -> chatTitlesCache[senderId.chatId] ?: chatTitlesCache[chatId] ?: "Chat"
            else -> chatTitlesCache[chatId] ?: "Telegram"
        }

        val senderColor = when {
            msg.isOutgoing -> 0xFF006494L
            senderId is MessageSenderUser -> TdlibMapperUtils.avatarColorForId(senderId.userId)
            senderId is MessageSenderChat -> TdlibMapperUtils.avatarColorForId(senderId.chatId)
            else -> TdlibMapperUtils.avatarColorForId(chatId)
        }

        val lastReadOutbox = lastReadOutboxByChat[chatId] ?: 0L
        val deliveryStatus = when {
            !msg.isOutgoing -> MessageDeliveryStatus.NONE
            msg.sendingState != null -> MessageDeliveryStatus.NONE
            msg.id <= lastReadOutbox -> MessageDeliveryStatus.READ
            else -> MessageDeliveryStatus.SENT
        }

        val replyPreview = (msg.replyTo as? MessageReplyToMessage)?.let { reply ->
            val target = synchronized(bucket) { bucket[reply.messageId] }
            val replySender = when {
                target?.isOutgoing == true -> "You"
                target?.senderId is MessageSenderUser -> {
                    val uid = (target.senderId as MessageSenderUser).userId
                    usersCache[uid]?.firstName ?: "User"
                }
                else -> "Message"
            }
            val snippet = reply.quote?.text?.text?.takeIf { it.isNotBlank() }
                ?: TdlibMapperUtils.previewText(target?.content ?: reply.content)
                    .ifBlank { "Replied message" }
            ReplyPreview(
                messageId = reply.messageId.toString(),
                senderName = replySender,
                snippet = snippet
            )
        }

        val forwardedFrom = msg.forwardInfo?.let { info ->
            when (val origin = info.origin) {
                is MessageOriginUser -> usersCache[origin.senderUserId]?.firstName ?: "Forwarded user"
                is MessageOriginChat -> chatTitlesCache[origin.senderChatId] ?: "Channel"
                is MessageOriginHiddenUser -> origin.senderName
                else -> "Forwarded"
            }
        }

        val reactions = msg.interactionInfo?.reactions?.reactions
            ?.mapNotNull { reaction ->
                val emoji = (reaction.type as? ReactionTypeEmoji)?.emoji ?: return@mapNotNull null
                MessageReaction(
                    emoji = emoji,
                    count = reaction.totalCount,
                    isSelectedByMe = reaction.isChosen
                )
            }
            .orEmpty()

        val destructAtMillis = if (msg.selfDestructIn > 0.0) {
            System.currentTimeMillis() + (msg.selfDestructIn * 1000.0).toLong()
        } else {
            null
        }

        val senderAvatarPath = if (!msg.isOutgoing && senderId is MessageSenderUser) {
            usersCache[senderId.userId]?.profilePhoto?.small?.let { small ->
                resolveAndDownload(chatId, small, priority = 12)
            }
        } else {
            null
        }

        val scheduledAt = (msg.schedulingState as? MessageSchedulingStateSendAtDate)?.sendDate?.toLong()
        val sendWhenOnline = msg.schedulingState is MessageSchedulingStateSendWhenOnline

        return ChatMessage(
            id = msg.id.toString(),
            chatId = chatId.toString(),
            senderName = senderName,
            senderColorHex = senderColor,
            isFromMe = msg.isOutgoing,
            timestamp = if (scheduledAt != null) {
                TdlibMapperUtils.formatMessageTime(scheduledAt.toInt())
            } else {
                TdlibMapperUtils.formatMessageTime(msg.date)
            },
            dateGroup = TdlibMapperUtils.formatDateGroup(msg.date),
            content = mapContent(chatId, msg),
            deliveryStatus = deliveryStatus,
            isEdited = msg.editDate > 0,
            isPinned = msg.isPinned,
            forwardedFrom = forwardedFrom,
            replyTo = replyPreview,
            reactions = reactions,
            selfDestructDurationSeconds = msg.selfDestructIn.toInt().coerceAtLeast(0),
            destructAtEpochMillis = destructAtMillis,
            scheduledForEpochSeconds = scheduledAt,
            scheduleWhenOnline = sendWhenOnline,
            senderAvatarPath = senderAvatarPath,
            mediaAlbumId = msg.mediaAlbumId,
            isChannelPost = msg.isChannelPost,
            viewCount = msg.interactionInfo?.viewCount ?: 0
        )
    }

    private fun resolveAndDownload(chatId: Long, file: dev.g000sha256.tdl.dto.File, priority: Int): String? {
        fileIdToChatIds.getOrPut(file.id) { ConcurrentHashMap.newKeySet() }.add(chatId)
        return tdlibManager.requestFileDownload(file, priority)
    }

    private fun mapContent(chatId: Long, msg: Message): MessageContent {
        return when (val content = msg.content) {
            is MessageText -> MessageContent.Text(
                text = content.text.text,
                entities = TdlibMapperUtils.extractTextEntities(content.text)
            )

            is MessagePhoto -> {
                val bestSize = content.photo.sizes.lastOrNull()
                val localPath = bestSize?.photo?.let { resolveAndDownload(chatId, it, priority = 20) }
                MessageContent.Photo(
                    title = "Photo",
                    caption = content.caption.text,
                    gradientStartHex = 0xFF006494L,
                    gradientEndHex = 0xFF475D92L,
                    localPath = localPath,
                    minithumbnailBytes = content.photo.minithumbnail?.data
                )
            }

            is MessageVideo -> {
                val video = content.video
                val thumbPath = video.thumbnail?.file?.let { resolveAndDownload(chatId, it, priority = 20) }
                val videoPath = if (video.video.local.isDownloadingCompleted && video.video.videoSizeOk()) {
                    video.video.local.path
                } else if (video.video.expectedSize in 1L..25_000_000L) {
                    resolveAndDownload(chatId, video.video, priority = 14)
                } else {
                    tdlibManager.getCachedLocalFilePath(video.video.id)
                }
                MessageContent.Video(
                    title = video.fileName.ifBlank { "Video" },
                    caption = content.caption.text,
                    durationSeconds = video.duration.coerceAtLeast(0),
                    width = video.width,
                    height = video.height,
                    localPath = videoPath,
                    thumbnailPath = thumbPath,
                    minithumbnailBytes = video.minithumbnail?.data
                )
            }

            is MessageSticker -> {
                val sticker = content.sticker
                val isWebp = sticker.format is StickerFormatWebp
                val thumbPath = sticker.thumbnail?.file?.let { resolveAndDownload(chatId, it, priority = 22) }
                val stickerPath = if (isWebp) {
                    resolveAndDownload(chatId, sticker.sticker, priority = 22)
                } else {
                    thumbPath
                }
                MessageContent.Sticker(
                    emoji = sticker.emoji.ifBlank { "✨" },
                    width = sticker.width.takeIf { it > 0 } ?: 180,
                    height = sticker.height.takeIf { it > 0 } ?: 180,
                    localPath = stickerPath,
                    thumbnailPath = thumbPath,
                    isAnimated = !isWebp
                )
            }

            is MessageAnimation -> {
                val anim = content.animation
                val thumbPath = anim.thumbnail?.file?.let { resolveAndDownload(chatId, it, priority = 20) }
                val animPath = if (anim.animation.expectedSize in 1L..12_000_000L) {
                    resolveAndDownload(chatId, anim.animation, priority = 15)
                } else {
                    tdlibManager.getCachedLocalFilePath(anim.animation.id)
                }
                MessageContent.Animation(
                    caption = content.caption.text,
                    durationSeconds = anim.duration,
                    width = anim.width,
                    height = anim.height,
                    localPath = animPath,
                    thumbnailPath = thumbPath,
                    minithumbnailBytes = anim.minithumbnail?.data
                )
            }

            is MessageAudio -> {
                val audio = content.audio
                val audioPath = if (audio.audio.expectedSize in 1L..25_000_000L) {
                    resolveAndDownload(chatId, audio.audio, priority = 16)
                } else {
                    tdlibManager.getCachedLocalFilePath(audio.audio.id)
                }
                MessageContent.Audio(
                    title = audio.title.ifBlank { audio.fileName.ifBlank { "Audio" } },
                    performer = audio.performer,
                    durationSeconds = audio.duration,
                    fileSize = TdlibMapperUtils.formatFileSize(audio.audio.expectedSize),
                    localPath = audioPath
                )
            }

            is MessageContact -> MessageContent.Contact(
                name = listOf(content.contact.firstName, content.contact.lastName)
                    .filter { it.isNotBlank() }
                    .joinToString(" ")
                    .ifBlank { "Contact" },
                phoneNumber = content.contact.phoneNumber
            )

            is MessageCall -> MessageContent.Call(
                isVideo = content.isVideo,
                isMissed = content.discardReason is CallDiscardReasonMissed ||
                    content.discardReason is CallDiscardReasonDeclined,
                isOutgoing = msg.isOutgoing,
                durationSeconds = content.duration
            )

            is MessageDocument -> {
                val docFile = content.document.document
                val localPath = if (docFile.local.isDownloadingCompleted && docFile.local.path.isNotBlank()) {
                    docFile.local.path
                } else {
                    tdlibManager.getCachedLocalFilePath(docFile.id)
                }
                MessageContent.Document(
                    fileName = content.document.fileName.ifBlank { "Document" },
                    fileSize = TdlibMapperUtils.formatFileSize(docFile.expectedSize),
                    mimeLabel = content.document.mimeType.substringAfter("/", "FILE").uppercase().take(6),
                    localPath = localPath
                )
            }

            is MessageVoiceNote -> {
                val localPath = resolveAndDownload(chatId, content.voiceNote.voice, priority = 18)
                val rawWave = content.voiceNote.waveform
                val bars = if (rawWave.isNotEmpty()) {
                    List(24) { idx ->
                        val b = rawWave[(idx * rawWave.size) / 24].toInt() and 0xFF
                        ((b / 255f) * 0.8f + 0.15f).coerceIn(0.15f, 0.95f)
                    }
                } else {
                    List(24) { idx -> 0.25f + (abs(idx - 12) % 5) * 0.12f }
                }
                MessageContent.VoiceNote(
                    durationSeconds = content.voiceNote.duration.coerceAtLeast(1),
                    waveform = bars,
                    localPath = localPath
                )
            }

            is MessageVideoNote -> {
                val videoPath = resolveAndDownload(chatId, content.videoNote.video, priority = 18)
                val thumbPath = content.videoNote.thumbnail?.file?.let {
                    resolveAndDownload(chatId, it, priority = 22)
                }
                MessageContent.VideoNote(
                    durationSeconds = content.videoNote.duration.coerceAtLeast(1),
                    localPath = videoPath,
                    thumbnailPath = thumbPath
                )
            }

            is MessagePoll -> MessageContent.Poll(
                question = content.poll.question.text,
                options = content.poll.options.mapIndexed { idx, opt ->
                    PollOption(
                        id = idx.toString(),
                        text = opt.text.text,
                        votes = opt.voterCount
                    )
                },
                isAnonymous = content.poll.isAnonymous,
                selectedOptionId = content.poll.options.indexOfFirst { it.isChosen }
                    .takeIf { it >= 0 }
                    ?.toString()
            )

            is MessageLocation -> MessageContent.Location(
                placeName = "Shared Location",
                address = "${String.format(Locale.US, "%.4f", content.location.latitude)}, ${String.format(Locale.US, "%.4f", content.location.longitude)}",
                latitude = content.location.latitude,
                longitude = content.location.longitude
            )

            is MessageVenue -> MessageContent.Location(
                placeName = content.venue.title,
                address = content.venue.address,
                latitude = content.venue.location.latitude,
                longitude = content.venue.location.longitude
            )

            else -> MessageContent.Text(TdlibMapperUtils.previewText(content))
        }
    }

    private fun dev.g000sha256.tdl.dto.File.videoSizeOk(): Boolean =
        local.path.isNotBlank() && File(local.path).exists()

    override fun sendTextMessage(
        chatId: String,
        text: String,
        replyTo: ReplyPreview?,
        isSilent: Boolean,
        selfDestructSeconds: Int,
        scheduleAtEpochSeconds: Long?,
        sendWhenOnline: Boolean
    ): ChatMessage {
        val trimmed = text.trim()
        val optimistic = optimisticMessage(
            chatId = chatId,
            content = MessageContent.Text(trimmed),
            replyTo = replyTo,
            isSilent = isSilent,
            scheduledForEpochSeconds = scheduleAtEpochSeconds,
            scheduleWhenOnline = sendWhenOnline
        )
        if (trimmed.isNotEmpty()) {
            sendInputContent(
                chatId = chatId,
                inputContent = InputMessageText(
                    text = FormattedText(trimmed, emptyArray()),
                    linkPreviewOptions = null,
                    clearDraft = true
                ),
                replyTo = replyTo,
                isSilent = isSilent,
                scheduleAtEpochSeconds = scheduleAtEpochSeconds,
                sendWhenOnline = sendWhenOnline
            )
        }
        return optimistic
    }

    override fun sendContentMessage(
        chatId: String,
        content: MessageContent,
        replyTo: ReplyPreview?,
        forwardedFrom: String?,
        selfDestructSeconds: Int,
        isSilent: Boolean,
        scheduleAtEpochSeconds: Long?,
        sendWhenOnline: Boolean
    ): ChatMessage {
        val optimistic = optimisticMessage(
            chatId = chatId,
            content = content,
            replyTo = replyTo,
            isSilent = isSilent,
            forwardedFrom = forwardedFrom,
            scheduledForEpochSeconds = scheduleAtEpochSeconds,
            scheduleWhenOnline = sendWhenOnline
        )
        val selfDestructType = if (selfDestructSeconds > 0) {
            MessageSelfDestructTypeTimer(selfDestructSeconds.coerceIn(1, 60))
        } else null

        val inputContent: InputMessageContent? = when (content) {
            is MessageContent.Text -> InputMessageText(
                text = FormattedText(content.text, emptyArray()),
                linkPreviewOptions = null,
                clearDraft = true
            )

            is MessageContent.Photo -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    InputMessagePhoto(
                        photo = InputPhoto(
                            photo = InputFileLocal(path),
                            thumbnail = null,
                            video = null,
                            addedStickerFileIds = intArrayOf(),
                            width = 0,
                            height = 0
                        ),
                        caption = content.caption.takeIf { it.isNotBlank() }?.let {
                            FormattedText(it, emptyArray())
                        },
                        showCaptionAboveMedia = false,
                        selfDestructType = selfDestructType,
                        hasSpoiler = false
                    )
                } else null
            }

            is MessageContent.Document -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    InputMessageDocument(
                        document = InputDocument(
                            document = InputFileLocal(path),
                            thumbnail = null,
                            disableContentTypeDetection = false
                        ),
                        caption = null
                    )
                } else null
            }

            is MessageContent.VoiceNote -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    InputMessageVoiceNote(
                        voiceNote = InputVoiceNote(
                            voiceNote = InputFileLocal(path),
                            duration = content.durationSeconds.coerceAtLeast(1),
                            waveform = encodeWaveform5Bit(content.waveform)
                        ),
                        caption = null,
                        selfDestructType = selfDestructType
                    )
                } else null
            }

            is MessageContent.VideoNote -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    val thumb = content.thumbnailPath?.takeIf { File(it).exists() }?.let { thumbFile ->
                        InputThumbnail(
                            thumbnail = InputFileLocal(thumbFile),
                            width = 320,
                            height = 320
                        )
                    }
                    InputMessageVideoNote(
                        videoNote = InputVideoNote(
                            videoNote = InputFileLocal(path),
                            thumbnail = thumb,
                            duration = content.durationSeconds.coerceIn(1, 60),
                            length = 384
                        ),
                        selfDestructType = selfDestructType
                    )
                } else null
            }

            is MessageContent.Poll -> InputMessagePoll(
                question = FormattedText(content.question, emptyArray()),
                options = content.options.map { opt ->
                    InputPollOption(text = FormattedText(opt.text, emptyArray()), media = null)
                }.toTypedArray(),
                description = null,
                media = null,
                isAnonymous = content.isAnonymous,
                allowsMultipleAnswers = false,
                allowsRevoting = false,
                membersOnly = false,
                countryCodes = emptyArray(),
                shuffleOptions = false,
                hideResultsUntilCloses = false,
                type = InputPollTypeRegular(allowAddingOptions = false),
                openPeriod = 0,
                closeDate = 0,
                isClosed = false
            )

            is MessageContent.Video -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    InputMessageVideo(
                        video = InputVideo(
                            video = InputFileLocal(path),
                            thumbnail = null,
                            cover = null,
                            startTimestamp = 0,
                            addedStickerFileIds = intArrayOf(),
                            duration = content.durationSeconds.coerceAtLeast(0),
                            width = content.width.coerceAtLeast(0),
                            height = content.height.coerceAtLeast(0),
                            supportsStreaming = true
                        ),
                        caption = content.caption.takeIf { it.isNotBlank() }?.let {
                            FormattedText(it, emptyArray())
                        },
                        showCaptionAboveMedia = false,
                        selfDestructType = selfDestructType,
                        hasSpoiler = false
                    )
                } else null
            }

            is MessageContent.Audio -> {
                val path = content.localPath?.takeIf { File(it).exists() }
                if (path != null) {
                    InputMessageAudio(
                        audio = InputAudio(
                            audio = InputFileLocal(path),
                            albumCoverThumbnail = null,
                            duration = content.durationSeconds.coerceAtLeast(0),
                            title = content.title.take(64),
                            performer = content.performer.take(64)
                        ),
                        caption = null
                    )
                } else null
            }

            is MessageContent.Location -> {
                if (content.latitude != null && content.longitude != null) {
                    InputMessageLocation(
                        location = Location(
                            latitude = content.latitude,
                            longitude = content.longitude,
                            horizontalAccuracy = 15.0
                        )
                    )
                } else {
                    InputMessageText(
                        text = FormattedText("📍 ${content.placeName} (${content.address})", emptyArray()),
                        linkPreviewOptions = null,
                        clearDraft = true
                    )
                }
            }

            is MessageContent.Contact -> {
                val parts = content.name.trim().split(" ", limit = 2)
                val first = parts.firstOrNull().orEmpty().ifBlank { content.name }.take(64)
                val last = parts.getOrNull(1).orEmpty().take(64)
                InputMessageContact(
                    contact = Contact(
                        phoneNumber = content.phoneNumber,
                        firstName = first,
                        lastName = last,
                        vcard = "",
                        userId = 0L
                    )
                )
            }

            is MessageContent.Sticker,
            is MessageContent.Animation,
            is MessageContent.Call -> InputMessageText(
                text = FormattedText(optimistic.previewSnippet(), emptyArray()),
                linkPreviewOptions = null,
                clearDraft = true
            )
        }

        if (inputContent != null) {
            sendInputContent(
                chatId = chatId,
                inputContent = inputContent,
                replyTo = replyTo,
                isSilent = isSilent,
                scheduleAtEpochSeconds = scheduleAtEpochSeconds,
                sendWhenOnline = sendWhenOnline
            )
        }
        return optimistic
    }

    override fun sendStickerMessage(
        chatId: String,
        sticker: StickerItem,
        replyTo: ReplyPreview?,
        selfDestructSeconds: Int
    ): ChatMessage {
        val content = MessageContent.Sticker(
            emoji = sticker.emoji,
            width = sticker.width,
            height = sticker.height,
            localPath = sticker.localPath,
            thumbnailPath = sticker.thumbnailPath,
            isAnimated = sticker.isAnimated
        )
        val optimistic = optimisticMessage(
            chatId = chatId,
            content = content,
            replyTo = replyTo
        )
        val inputFile = when {
            sticker.fileId > 0 -> InputFileId(sticker.fileId)
            !sticker.localPath.isNullOrBlank() && File(sticker.localPath).exists() -> InputFileLocal(sticker.localPath)
            else -> null
        }
        if (inputFile != null) {
            sendInputContent(
                chatId = chatId,
                inputContent = InputMessageSticker(
                    sticker = InputSticker(
                        sticker = inputFile,
                        thumbnail = null,
                        width = sticker.width,
                        height = sticker.height
                    ),
                    emoji = sticker.emoji
                ),
                replyTo = replyTo,
                isSilent = false
            )
        }
        return optimistic
    }

    override fun sendGifMessage(
        chatId: String,
        gif: GifItem,
        replyTo: ReplyPreview?,
        selfDestructSeconds: Int
    ): ChatMessage {
        val content = MessageContent.Animation(
            durationSeconds = gif.durationSeconds,
            width = gif.width,
            height = gif.height,
            localPath = gif.localPath,
            thumbnailPath = gif.thumbnailPath
        )
        val optimistic = optimisticMessage(
            chatId = chatId,
            content = content,
            replyTo = replyTo
        )
        val inputFile = when {
            gif.fileId > 0 -> InputFileId(gif.fileId)
            !gif.localPath.isNullOrBlank() && File(gif.localPath).exists() -> InputFileLocal(gif.localPath)
            else -> null
        }
        if (inputFile != null) {
            sendInputContent(
                chatId = chatId,
                inputContent = InputMessageAnimation(
                    animation = InputAnimation(
                        animation = inputFile,
                        thumbnail = null,
                        addedStickerFileIds = intArrayOf(),
                        duration = gif.durationSeconds,
                        width = gif.width,
                        height = gif.height
                    ),
                    caption = null,
                    showCaptionAboveMedia = false,
                    hasSpoiler = false
                ),
                replyTo = replyTo,
                isSilent = false
            )
        }
        return optimistic
    }

    override fun sendChatAction(chatId: String, actionType: ChatOutgoingAction) {
        val cid = chatId.toLongOrNull() ?: return
        val action = when (actionType) {
            ChatOutgoingAction.TYPING -> ChatActionTyping()
            ChatOutgoingAction.RECORDING_VOICE -> ChatActionRecordingVoiceNote()
            ChatOutgoingAction.RECORDING_VIDEO -> ChatActionRecordingVideoNote()
            ChatOutgoingAction.UPLOADING_PHOTO -> ChatActionUploadingPhoto(0)
            ChatOutgoingAction.CHOOSING_STICKER -> ChatActionChoosingSticker()
            ChatOutgoingAction.CANCEL -> ChatActionCancel()
        }
        scope.launch {
            tdlibManager.currentClientOrNull()?.sendChatAction(
                chatId = cid,
                topicId = null,
                businessConnectionId = "",
                action = action
            )
        }
    }

    override fun saveDraft(chatId: String, draftText: String) {
        val cid = chatId.toLongOrNull() ?: return
        val trimmed = draftText.trim()
        scope.launch {
            val draft = if (trimmed.isEmpty()) {
                null
            } else {
                DraftMessage(
                    replyTo = null,
                    date = (System.currentTimeMillis() / 1000L).toInt(),
                    content = DraftMessageContentText(
                        text = FormattedText(draftText, emptyArray()),
                        linkPreviewOptions = null
                    ),
                    effectId = 0L,
                    suggestedPostInfo = null
                )
            }
            tdlibManager.currentClientOrNull()?.setChatDraftMessage(
                chatId = cid,
                topicId = null,
                draftMessage = draft
            )
        }
    }

    override fun downloadMessageMedia(chatId: String, messageId: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        val raw = rawMessagesByChat[cid]?.let { bucket -> synchronized(bucket) { bucket[mid] } } ?: return
        val file = when (val c = raw.content) {
            is MessageDocument -> c.document.document
            is MessageVideo -> c.video.video
            is MessageAudio -> c.audio.audio
            is MessageAnimation -> c.animation.animation
            is MessageVoiceNote -> c.voiceNote.voice
            is MessageVideoNote -> c.videoNote.video
            else -> null
        } ?: return
        val path = resolveAndDownload(cid, file, priority = 26)
        if (!path.isNullOrBlank()) {
            publishChat(cid)
        }
    }

    override fun forwardMessage(
        targetChatId: String,
        sourceChatId: String,
        sourceMessage: ChatMessage
    ): ChatMessage {
        val targetId = targetChatId.toLongOrNull()
        val fromId = sourceChatId.toLongOrNull()
        val msgId = sourceMessage.id.toLongOrNull()
        val fromName = if (sourceMessage.isFromMe) "You" else sourceMessage.senderName
        val optimistic = optimisticMessage(
            chatId = targetChatId,
            content = sourceMessage.content,
            forwardedFrom = fromName
        )

        if (targetId != null && fromId != null && msgId != null) {
            scope.launch {
                val res = tdlibManager.currentClientOrNull()?.forwardMessages(
                    chatId = targetId,
                    topicId = null,
                    fromChatId = fromId,
                    messageIds = longArrayOf(msgId),
                    options = null,
                    sendCopy = false,
                    removeCaption = false
                )
                if (res is TdlResult.Success) {
                    storeRawMessages(targetId, res.result.messages.filterNotNull())
                }
            }
        }
        return optimistic
    }

    private fun sendInputContent(
        chatId: String,
        inputContent: InputMessageContent,
        replyTo: ReplyPreview?,
        isSilent: Boolean,
        scheduleAtEpochSeconds: Long? = null,
        sendWhenOnline: Boolean = false
    ) {
        val numericChatId = chatId.toLongOrNull() ?: return
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            val replyId = replyTo?.messageId?.toLongOrNull()
            val replyObj = replyId?.let {
                InputMessageReplyToMessage(
                    messageId = it,
                    quote = null,
                    checklistTaskId = 0,
                    pollOptionId = ""
                )
            }
            val schedulingState: MessageSchedulingState? = when {
                sendWhenOnline -> MessageSchedulingStateSendWhenOnline()
                scheduleAtEpochSeconds != null -> MessageSchedulingStateSendAtDate(
                    sendDate = scheduleAtEpochSeconds.toInt(),
                    repeatPeriod = 0
                )
                else -> null
            }
            val options = if (isSilent || schedulingState != null) {
                MessageSendOptions(
                    suggestedPostInfo = null,
                    disableNotification = isSilent,
                    fromBackground = false,
                    protectContent = false,
                    allowPaidBroadcast = false,
                    paidMessageStarCount = 0L,
                    updateOrderOfInstalledStickerSets = false,
                    schedulingState = schedulingState,
                    effectId = 0L,
                    sendingId = 0,
                    onlyPreview = false
                )
            } else null

            val res = client.sendMessage(
                chatId = numericChatId,
                topicId = null,
                replyTo = replyObj,
                options = options,
                replyMarkup = null,
                inputMessageContent = inputContent
            )
            if (res is TdlResult.Success) {
                val sentMsg = res.result
                if (sentMsg.schedulingState != null || schedulingState != null) {
                    storeScheduledMessages(numericChatId, listOf(sentMsg))
                } else {
                    storeRawMessages(numericChatId, listOf(sentMsg))
                }
            }
        }
    }

    override fun sendScheduledMessageNow(chatId: String, messageId: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            val res = client.editMessageSchedulingState(cid, mid, null)
            if (res is TdlResult.Success) {
                rawScheduledByChat[cid]?.let { bucket ->
                    synchronized(bucket) { bucket.remove(mid) }
                    publishScheduledChat(cid)
                }
            }
        }
    }

    override fun deleteScheduledMessages(chatId: String, messageIds: Set<String>) {
        val cid = chatId.toLongOrNull() ?: return
        val ids = messageIds.mapNotNull { it.toLongOrNull() }.toLongArray()
        if (ids.isEmpty()) return
        scope.launch {
            val res = tdlibManager.currentClientOrNull()?.deleteMessages(
                chatId = cid,
                messageIds = ids,
                revoke = true
            )
            if (res is TdlResult.Success) {
                rawScheduledByChat[cid]?.let { bucket ->
                    synchronized(bucket) { ids.forEach { bucket.remove(it) } }
                    publishScheduledChat(cid)
                }
            }
        }
    }

    private fun optimisticMessage(
        chatId: String,
        content: MessageContent,
        replyTo: ReplyPreview? = null,
        isSilent: Boolean = false,
        forwardedFrom: String? = null,
        scheduledForEpochSeconds: Long? = null,
        scheduleWhenOnline: Boolean = false
    ): ChatMessage = ChatMessage(
        id = "pending_${System.nanoTime()}",
        chatId = chatId,
        senderName = "You",
        senderColorHex = 0xFF006494L,
        isFromMe = true,
        timestamp = if (scheduledForEpochSeconds != null) {
            TdlibMapperUtils.formatMessageTime(scheduledForEpochSeconds.toInt())
        } else {
            timeFormatter.format(Date())
        },
        dateGroup = "Today",
        content = content,
        deliveryStatus = MessageDeliveryStatus.SENT,
        isSilent = isSilent,
        forwardedFrom = forwardedFrom,
        replyTo = replyTo,
        scheduledForEpochSeconds = scheduledForEpochSeconds,
        scheduleWhenOnline = scheduleWhenOnline
    )

    private fun encodeWaveform5Bit(samples: List<Float>): ByteArray {
        if (samples.isEmpty()) return ByteArray(0)
        return ByteArray(samples.size) { idx ->
            (samples[idx].coerceIn(0f, 1f) * 31f).toInt().toByte()
        }
    }

    override fun editMessage(chatId: String, messageId: String, newText: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        scope.launch {
            val res = tdlibManager.currentClientOrNull()?.editMessageText(
                chatId = cid,
                messageId = mid,
                replyMarkup = null,
                inputMessageContent = InputMessageText(
                    text = FormattedText(newText.trim(), emptyArray()),
                    linkPreviewOptions = null,
                    clearDraft = false
                )
            )
            if (res is TdlResult.Success) {
                storeRawMessages(cid, listOf(res.result))
            }
        }
    }

    override fun deleteMessages(chatId: String, messageIds: Set<String>) {
        deleteMessages(chatId, messageIds, revokeForAll = true)
    }

    override fun deleteMessages(chatId: String, messageIds: Set<String>, revokeForAll: Boolean) {
        val cid = chatId.toLongOrNull() ?: return
        val ids = messageIds.mapNotNull { it.toLongOrNull() }.toLongArray()
        if (ids.isEmpty()) return
        scope.launch {
            tdlibManager.currentClientOrNull()?.deleteMessages(
                chatId = cid,
                messageIds = ids,
                revoke = revokeForAll
            )
        }
    }

    override fun toggleReaction(chatId: String, messageId: String, emoji: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        val currentlyChosen = mappedMessagesByChat.value[cid]
            ?.firstOrNull { it.id == messageId }
            ?.reactions
            ?.firstOrNull { it.emoji == emoji }
            ?.isSelectedByMe == true
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            val reaction = ReactionTypeEmoji(emoji)
            if (currentlyChosen) {
                client.removeMessageReaction(cid, mid, reaction)
            } else {
                client.addMessageReaction(
                    chatId = cid,
                    messageId = mid,
                    reactionType = reaction,
                    isBig = false,
                    updateRecentReactions = true
                )
            }
        }
    }

    override fun togglePinMessage(chatId: String, messageId: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        val currentlyPinned = mappedMessagesByChat.value[cid]
            ?.firstOrNull { it.id == messageId }
            ?.isPinned == true
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            if (currentlyPinned) {
                client.unpinChatMessage(cid, mid)
            } else {
                client.pinChatMessage(cid, mid, disableNotification = false, onlyForSelf = false)
            }
        }
    }

    override fun votePoll(chatId: String, messageId: String, optionId: String) {
        val cid = chatId.toLongOrNull() ?: return
        val mid = messageId.toLongOrNull() ?: return
        val optionIndex = optionId.toIntOrNull() ?: return
        scope.launch {
            tdlibManager.currentClientOrNull()?.setPollAnswer(cid, mid, intArrayOf(optionIndex))
        }
    }

    override fun markAllIncomingRead(chatId: String) {
        val cid = chatId.toLongOrNull() ?: return
        val incomingIds = mappedMessagesByChat.value[cid]
            ?.filter { !it.isFromMe }
            ?.mapNotNull { it.id.toLongOrNull() }
            ?.toLongArray()
            ?: return
        if (incomingIds.isEmpty()) return
        scope.launch {
            tdlibManager.currentClientOrNull()?.viewMessages(cid, incomingIds, null, true)
        }
    }

    override fun clearHistory(chatId: String) {
        val cid = chatId.toLongOrNull() ?: return
        scope.launch {
            tdlibManager.currentClientOrNull()?.deleteChatHistory(
                chatId = cid,
                removeFromChatList = false,
                revoke = false
            )
        }
    }

    private fun Message.copyWith(
        content: dev.g000sha256.tdl.dto.MessageContent = this.content,
        interactionInfo: dev.g000sha256.tdl.dto.MessageInteractionInfo? = this.interactionInfo
    ): Message = Message(
        id = id,
        senderId = senderId,
        receiverId = receiverId,
        chatId = chatId,
        sendingState = sendingState,
        schedulingState = schedulingState,
        isOutgoing = isOutgoing,
        isPinned = isPinned,
        isFromOffline = isFromOffline,
        canBeSaved = canBeSaved,
        hasTimestampedMedia = hasTimestampedMedia,
        isChannelPost = isChannelPost,
        isPaidStarSuggestedPost = isPaidStarSuggestedPost,
        isPaidGramSuggestedPost = isPaidGramSuggestedPost,
        containsUnreadMention = containsUnreadMention,
        containsUnreadPollVotes = containsUnreadPollVotes,
        date = date,
        editDate = editDate,
        forwardInfo = forwardInfo,
        importInfo = importInfo,
        interactionInfo = interactionInfo,
        unreadReactions = unreadReactions,
        factCheck = factCheck,
        suggestedPostInfo = suggestedPostInfo,
        replyTo = replyTo,
        topicId = topicId,
        selfDestructType = selfDestructType,
        selfDestructIn = selfDestructIn,
        autoDeleteIn = autoDeleteIn,
        viaBotUserId = viaBotUserId,
        guestBotCallerId = guestBotCallerId,
        senderBusinessBotUserId = senderBusinessBotUserId,
        senderBoostCount = senderBoostCount,
        senderTag = senderTag,
        paidMessageStarCount = paidMessageStarCount,
        authorSignature = authorSignature,
        mediaAlbumId = mediaAlbumId,
        effectId = effectId,
        restrictionInfo = restrictionInfo,
        summaryLanguageCode = summaryLanguageCode,
        content = content,
        ephemeralContent = ephemeralContent,
        replyMarkup = replyMarkup,
        ephemeralMessageId = ephemeralMessageId,
        chatInstance = chatInstance
    )
}
