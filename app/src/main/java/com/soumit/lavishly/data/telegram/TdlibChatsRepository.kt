package com.soumit.lavishly.data.telegram

import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.StoryItem
import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthorizationStateClosed
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import dev.g000sha256.tdl.dto.Chat
import dev.g000sha256.tdl.dto.ChatListArchive
import dev.g000sha256.tdl.dto.ChatListMain
import dev.g000sha256.tdl.dto.ChatNotificationSettings
import dev.g000sha256.tdl.dto.ChatPosition
import dev.g000sha256.tdl.dto.ChatTypeBasicGroup
import dev.g000sha256.tdl.dto.ChatTypePrivate
import dev.g000sha256.tdl.dto.ChatTypeSecret
import dev.g000sha256.tdl.dto.ChatTypeSupergroup
import dev.g000sha256.tdl.dto.MessageSenderChat
import dev.g000sha256.tdl.dto.MessageSenderUser
import dev.g000sha256.tdl.dto.UpdateChatAction
import dev.g000sha256.tdl.dto.UpdateChatIsMarkedAsUnread
import dev.g000sha256.tdl.dto.UpdateChatLastMessage
import dev.g000sha256.tdl.dto.UpdateChatMessageAutoDeleteTime
import dev.g000sha256.tdl.dto.UpdateChatNotificationSettings
import dev.g000sha256.tdl.dto.UpdateChatPosition
import dev.g000sha256.tdl.dto.UpdateChatReadInbox
import dev.g000sha256.tdl.dto.UpdateChatReadOutbox
import dev.g000sha256.tdl.dto.UpdateChatTitle
import dev.g000sha256.tdl.dto.UpdateFile
import dev.g000sha256.tdl.dto.UpdateNewChat
import dev.g000sha256.tdl.dto.UpdateSecretChat
import dev.g000sha256.tdl.dto.UpdateUser
import dev.g000sha256.tdl.dto.UpdateUserStatus
import dev.g000sha256.tdl.dto.UserTypeBot
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.FlowPreview
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.debounce
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.concurrent.ConcurrentHashMap

@OptIn(FlowPreview::class)
class TdlibChatsRepository(
    private val tdlibManager: TdlibClientManager
) : ChatsRepository {

    private val scope = CoroutineScope(
        SupervisorJob() + Dispatchers.IO + CoroutineExceptionHandler { _, _ -> }
    )

    private val _chats = MutableStateFlow<List<ChatItem>>(emptyList())
    override val chats: StateFlow<List<ChatItem>> = _chats.asStateFlow()

    private val _stories = MutableStateFlow<List<StoryItem>>(emptyList())
    override val stories: StateFlow<List<StoryItem>> = _stories.asStateFlow()

    private val _contacts = MutableStateFlow<List<ContactItem>>(emptyList())
    override val contacts: StateFlow<List<ContactItem>> = _contacts.asStateFlow()

    private val rawChats = ConcurrentHashMap<Long, Chat>()
    private val usersCache get() = tdlibManager.usersCache
    private val secretKeyHexBySecretId = ConcurrentHashMap<Int, String>()
    private val avatarFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val typingChatIds = ConcurrentHashMap.newKeySet<Long>()

    private val rebuildTrigger = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    @Volatile
    private var myUserId: Long = 0L

    init {
        observeUpdates()
        observeAuthorization()
        observeRebuildRequests()
    }

    private fun observeRebuildRequests() {
        scope.launch {
            rebuildTrigger
                .debounce(40)
                .collect {
                    rebuildChatsListNow()
                }
        }
    }

    private fun scheduleRebuildChatsList() {
        rebuildTrigger.tryEmit(Unit)
    }

    private fun observeAuthorization() {
        scope.launch {
            tdlibManager.authorizationState.collect { state ->
                when (state) {
                    is AuthorizationStateReady -> loadInitialData()
                    is AuthorizationStateClosed,
                    is AuthorizationStateWaitPhoneNumber -> {
                        myUserId = 0L
                        rawChats.clear()
                        secretKeyHexBySecretId.clear()
                        avatarFileIds.clear()
                        typingChatIds.clear()
                        _chats.value = emptyList()
                        _contacts.value = emptyList()
                    }
                    else -> Unit
                }
            }
        }
    }

    private fun observeUpdates() {
        scope.launch {
            tdlibManager.allUpdates.collect { update ->
                when (update) {
                    is UpdateUser,
                    is UpdateUserStatus -> {
                        scheduleRebuildChatsList()
                    }
                    is UpdateNewChat -> {
                        rawChats[update.chat.id] = update.chat
                        prefetchChatMetadata(update.chat)
                        scheduleRebuildChatsList()
                    }
                    is UpdateChatTitle -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(title = update.title)
                        }
                    }
                    is UpdateChatLastMessage -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(
                                lastMessage = update.lastMessage,
                                positions = update.positions
                            )
                        }
                    }
                    is UpdateChatPosition -> {
                        mutateChat(update.chatId) { chat ->
                            val updatedPositions = chat.positions
                                .filterNot { it.list == update.position.list }
                                .let { list ->
                                    if (update.position.order == 0L) list else list + update.position
                                }
                                .toTypedArray()
                            chat.copyWith(positions = updatedPositions)
                        }
                    }
                    is UpdateChatReadInbox -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(
                                unreadCount = update.unreadCount,
                                lastReadInboxMessageId = update.lastReadInboxMessageId
                            )
                        }
                    }
                    is UpdateChatReadOutbox -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(lastReadOutboxMessageId = update.lastReadOutboxMessageId)
                        }
                    }
                    is UpdateChatNotificationSettings -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(notificationSettings = update.notificationSettings)
                        }
                    }
                    is UpdateChatIsMarkedAsUnread -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(isMarkedAsUnread = update.isMarkedAsUnread)
                        }
                    }
                    is UpdateChatMessageAutoDeleteTime -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(messageAutoDeleteTime = update.messageAutoDeleteTime)
                        }
                    }
                    is UpdateSecretChat -> {
                        val hex = update.secretChat.keyHash.toHexString()
                        if (hex.isNotEmpty()) {
                            secretKeyHexBySecretId[update.secretChat.id] = hex
                            scheduleRebuildChatsList()
                        }
                    }
                    is UpdateFile -> {
                        if (update.file.local.isDownloadingCompleted &&
                            avatarFileIds.contains(update.file.id)
                        ) {
                            scheduleRebuildChatsList()
                        }
                    }
                    is UpdateChatAction -> {
                        val isTyping = TdlibMapperUtils.isTypingAction(update.action)
                        if (isTyping) {
                            typingChatIds.add(update.chatId)
                            scheduleRebuildChatsList()
                            scope.launch {
                                delay(5_000)
                                typingChatIds.remove(update.chatId)
                                scheduleRebuildChatsList()
                            }
                        } else {
                            typingChatIds.remove(update.chatId)
                            scheduleRebuildChatsList()
                        }
                    }
                    else -> Unit
                }
            }
        }
    }

    private suspend fun loadInitialData() {
        val client = tdlibManager.currentClientOrNull() ?: return
        val meRes = client.getMe()
        if (meRes is TdlResult.Success) {
            myUserId = meRes.result.id
            usersCache[meRes.result.id] = meRes.result
        }

        // Load main chat list & archive chat list
        loadChatList(client, ChatListMain())
        loadChatList(client, ChatListArchive())

        // Fallback getChats for immediate snapshot
        val mainChats = client.getChats(ChatListMain(), 50)
        if (mainChats is TdlResult.Success) {
            mainChats.result.chatIds.forEach { chatId ->
                if (!rawChats.containsKey(chatId)) {
                    val chatRes = client.getChat(chatId)
                    if (chatRes is TdlResult.Success) {
                        rawChats[chatId] = chatRes.result
                        prefetchChatMetadata(chatRes.result)
                    }
                }
            }
        }

        // Load contacts
        val contactsRes = client.getContacts()
        if (contactsRes is TdlResult.Success) {
            val contactItems = mutableListOf<ContactItem>()
            contactsRes.result.userIds.forEach { uid ->
                val user = tdlibManager.getOrFetchUser(uid)
                if (user != null) {
                    val fullName = listOf(user.firstName, user.lastName)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { user.usernames?.editableUsername ?: "User" }
                    val (statusText, isOnline) = TdlibMapperUtils.formatUserStatus(user)
                    val avatarPath = user.profilePhoto?.small?.let { small ->
                        avatarFileIds.add(small.id)
                        tdlibManager.requestFileDownload(small, priority = 8)
                    }
                    contactItems += ContactItem(
                        id = uid.toString(),
                        name = fullName,
                        statusText = statusText,
                        phoneNumber = user.phoneNumber.let { if (it.isNotBlank() && !it.startsWith("+")) "+$it" else it },
                        avatarColorHex = TdlibMapperUtils.avatarColorForId(uid),
                        isOnline = isOnline,
                        avatarPath = avatarPath
                    )
                }
            }
            _contacts.value = contactItems.sortedBy { it.name.lowercase() }
        }

        rebuildChatsListNow()
    }

    private suspend fun loadChatList(client: TdlClient, list: dev.g000sha256.tdl.dto.ChatList) {
        repeat(3) {
            when (client.loadChats(chatList = list, limit = 50)) {
                is TdlResult.Success -> Unit
                is TdlResult.Failure -> return
            }
        }
    }

    private fun prefetchChatMetadata(chat: Chat) {
        chat.photo?.small?.let { small ->
            avatarFileIds.add(small.id)
            tdlibManager.requestFileDownload(small, priority = 10)
        }
        when (val t = chat.type) {
            is ChatTypePrivate -> {
                if (!usersCache.containsKey(t.userId)) {
                    scope.launch {
                        if (tdlibManager.getOrFetchUser(t.userId) != null) {
                            scheduleRebuildChatsList()
                        }
                    }
                }
            }
            is ChatTypeSecret -> {
                scope.launch {
                    if (!usersCache.containsKey(t.userId)) {
                        tdlibManager.getOrFetchUser(t.userId)
                    }
                    if (!secretKeyHexBySecretId.containsKey(t.secretChatId)) {
                        val res = tdlibManager.currentClientOrNull()?.getSecretChat(t.secretChatId)
                        if (res is TdlResult.Success) {
                            val hex = res.result.keyHash.toHexString()
                            if (hex.isNotEmpty()) {
                                secretKeyHexBySecretId[t.secretChatId] = hex
                            }
                        }
                    }
                    scheduleRebuildChatsList()
                }
            }
            else -> Unit
        }
    }

    private fun mutateChat(chatId: Long, transform: (Chat) -> Chat) {
        val existing = rawChats[chatId] ?: return
        rawChats[chatId] = transform(existing)
        scheduleRebuildChatsList()
    }

    private fun rebuildChatsListNow() {
        val mapped = rawChats.values
            .mapNotNull { chat -> toChatItemPair(chat) }
            .sortedWith(
                compareByDescending<Pair<Long, ChatItem>> { it.second.isPinned }
                    .thenByDescending { it.first }
            )
            .map { it.second }
        _chats.value = mapped
    }

    private fun toChatItemPair(chat: Chat): Pair<Long, ChatItem>? {
        val mainPos = chat.positions.firstOrNull { it.list is ChatListMain && it.order > 0L }
        val archivePos = chat.positions.firstOrNull { it.list is ChatListArchive && it.order > 0L }
        val activePos = mainPos ?: archivePos ?: return null
        val isArchived = mainPos == null && archivePos != null

        val userForPrivate = when (val t = chat.type) {
            is ChatTypePrivate -> usersCache[t.userId]
            is ChatTypeSecret -> usersCache[t.userId]
            else -> null
        }

        val chatType = when (val t = chat.type) {
            is ChatTypeSecret -> ChatType.SECRET
            is ChatTypePrivate -> {
                when {
                    myUserId != 0L && t.userId == myUserId -> ChatType.SAVED_MESSAGES
                    userForPrivate?.type is UserTypeBot -> ChatType.BOT
                    else -> ChatType.PRIVATE
                }
            }
            is ChatTypeBasicGroup -> ChatType.GROUP
            is ChatTypeSupergroup -> if (t.isChannel) ChatType.CHANNEL else ChatType.GROUP
            else -> ChatType.PRIVATE
        }

        val lastMsg = chat.lastMessage
        val isFromMe = lastMsg?.isOutgoing == true
        val delivery = when {
            !isFromMe -> MessageDeliveryStatus.NONE
            lastMsg == null -> MessageDeliveryStatus.NONE
            lastMsg.id <= chat.lastReadOutboxMessageId -> MessageDeliveryStatus.READ
            else -> MessageDeliveryStatus.SENT
        }

        val senderPrefix = if (
            (chatType == ChatType.GROUP) &&
            lastMsg != null &&
            !isFromMe
        ) {
            when (val sender = lastMsg.senderId) {
                is MessageSenderUser -> usersCache[sender.userId]?.firstName
                is MessageSenderChat -> rawChats[sender.chatId]?.title
                else -> null
            }
        } else {
            null
        }

        val isOnline = userForPrivate?.let { TdlibMapperUtils.formatUserStatus(it).second } ?: false
        val isVerified = userForPrivate?.verificationStatus?.isVerified == true
        val displayTitle = if (chatType == ChatType.SAVED_MESSAGES) "Saved Messages" else chat.title
        val secretKeyHex = (chat.type as? ChatTypeSecret)?.let { secretKeyHexBySecretId[it.secretChatId] }
        val avatarPath = chat.photo?.small?.let { small ->
            if (small.local.isDownloadingCompleted && small.local.path.isNotBlank()) {
                small.local.path
            } else {
                tdlibManager.getCachedLocalFilePath(small.id)
            }
        }

        val peerUserId = when (val t = chat.type) {
            is ChatTypePrivate -> t.userId
            is ChatTypeSecret -> t.userId
            else -> null
        }

        val item = ChatItem(
            id = chat.id.toString(),
            title = displayTitle.ifBlank { "Chat" },
            lastMessage = TdlibMapperUtils.previewText(lastMsg?.content).ifBlank { "No messages yet" },
            senderPrefix = senderPrefix,
            timestamp = TdlibMapperUtils.formatUnixTime(lastMsg?.date ?: 0),
            unreadCount = if (chat.unreadCount > 0) chat.unreadCount else if (chat.isMarkedAsUnread) 1 else 0,
            isPinned = activePos.isPinned,
            isMuted = chat.notificationSettings.muteFor > 0,
            isArchived = isArchived,
            isOnline = isOnline,
            isTyping = typingChatIds.contains(chat.id),
            isVerified = isVerified,
            deliveryStatus = delivery,
            chatType = chatType,
            avatarColorHex = TdlibMapperUtils.avatarColorForId(chat.id),
            lastMessageFromMe = isFromMe,
            selfDestructSeconds = chat.messageAutoDeleteTime,
            encryptionKeyHex = secretKeyHex,
            avatarPath = avatarPath,
            peerUserId = peerUserId
        )
        return activePos.order to item
    }

    override fun togglePin(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        val current = _chats.value.firstOrNull { it.id == chatId } ?: return
        val targetList = if (current.isArchived) ChatListArchive() else ChatListMain()
        scope.launch {
            tdlibManager.currentClientOrNull()?.toggleChatIsPinned(
                chatList = targetList,
                chatId = id,
                isPinned = !current.isPinned
            )
        }
    }

    override fun toggleMute(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        val raw = rawChats[id] ?: return
        val currentlyMuted = raw.notificationSettings.muteFor > 0
        val newSettings = ChatNotificationSettings(
            useDefaultMuteFor = false,
            muteFor = if (currentlyMuted) 0 else Int.MAX_VALUE,
            useDefaultSound = raw.notificationSettings.useDefaultSound,
            soundId = raw.notificationSettings.soundId,
            useDefaultShowPreview = raw.notificationSettings.useDefaultShowPreview,
            showPreview = raw.notificationSettings.showPreview,
            useDefaultMuteStories = raw.notificationSettings.useDefaultMuteStories,
            muteStories = raw.notificationSettings.muteStories,
            useDefaultStorySound = raw.notificationSettings.useDefaultStorySound,
            storySoundId = raw.notificationSettings.storySoundId,
            useDefaultShowStoryPoster = raw.notificationSettings.useDefaultShowStoryPoster,
            showStoryPoster = raw.notificationSettings.showStoryPoster,
            useDefaultDisablePinnedMessageNotifications = raw.notificationSettings.useDefaultDisablePinnedMessageNotifications,
            disablePinnedMessageNotifications = raw.notificationSettings.disablePinnedMessageNotifications,
            useDefaultDisableMentionNotifications = raw.notificationSettings.useDefaultDisableMentionNotifications,
            disableMentionNotifications = raw.notificationSettings.disableMentionNotifications
        )
        scope.launch {
            tdlibManager.currentClientOrNull()?.setChatNotificationSettings(id, newSettings)
        }
    }

    override fun toggleRead(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        val current = _chats.value.firstOrNull { it.id == chatId } ?: return
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            if (current.unreadCount > 0) {
                val lastId = rawChats[id]?.lastMessage?.id
                if (lastId != null) {
                    client.viewMessages(id, longArrayOf(lastId), null, true)
                }
                client.toggleChatIsMarkedAsUnread(id, false)
            } else {
                client.toggleChatIsMarkedAsUnread(id, true)
            }
        }
    }

    override fun toggleArchive(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        val current = _chats.value.firstOrNull { it.id == chatId } ?: return
        val targetList = if (current.isArchived) ChatListMain() else ChatListArchive()
        scope.launch {
            tdlibManager.currentClientOrNull()?.addChatToList(id, targetList)
        }
    }

    override fun deleteChat(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        rawChats.remove(id)
        rebuildChatsListNow()
        scope.launch {
            tdlibManager.currentClientOrNull()?.deleteChatHistory(
                chatId = id,
                removeFromChatList = true,
                revoke = false
            )
        }
    }

    override fun markChatRead(chatId: String) {
        val id = chatId.toLongOrNull() ?: return
        scope.launch {
            val client = tdlibManager.currentClientOrNull() ?: return@launch
            val lastId = rawChats[id]?.lastMessage?.id
            if (lastId != null) {
                client.viewMessages(id, longArrayOf(lastId), null, true)
            }
            client.toggleChatIsMarkedAsUnread(id, false)
        }
    }

    override fun updateChatLastMessage(
        chatId: String,
        lastMessage: String,
        timestamp: String,
        lastMessageFromMe: Boolean,
        deliveryStatus: MessageDeliveryStatus
    ) {
        _chats.update { list ->
            list.map {
                if (it.id == chatId) {
                    it.copy(
                        lastMessage = lastMessage,
                        timestamp = timestamp,
                        lastMessageFromMe = lastMessageFromMe,
                        deliveryStatus = deliveryStatus,
                        unreadCount = 0
                    )
                } else it
            }
        }
    }

    override fun markStorySeen(storyId: String) {
        _stories.update { list -> list.map { if (it.id == storyId) it.copy(hasUnseen = false) else it } }
    }

    override fun startChatWithContact(contact: ContactItem): ChatItem {
        val uid = contact.id.toLongOrNull()
        val existing = _chats.value.firstOrNull {
            val raw = rawChats[it.id.toLongOrNull()]
            (raw?.type as? ChatTypePrivate)?.userId == uid
        }
        if (existing != null) return existing

        val placeholder = ChatItem(
            id = uid?.toString() ?: contact.id,
            title = contact.name,
            lastMessage = "",
            timestamp = "Now",
            isOnline = contact.isOnline,
            chatType = ChatType.PRIVATE,
            avatarColorHex = contact.avatarColorHex,
            avatarPath = contact.avatarPath,
            peerUserId = uid
        )
        if (uid != null) {
            scope.launch {
                val res = tdlibManager.currentClientOrNull()?.createPrivateChat(uid, false)
                if (res is TdlResult.Success) {
                    rawChats[res.result.id] = res.result
                    prefetchChatMetadata(res.result)
                    rebuildChatsListNow()
                }
            }
        }
        return placeholder
    }

    override fun startSecretChatWithContact(contact: ContactItem): ChatItem {
        val uid = contact.id.toLongOrNull()
        val existing = _chats.value.firstOrNull {
            val raw = rawChats[it.id.toLongOrNull()]
            (raw?.type as? ChatTypeSecret)?.userId == uid
        }
        if (existing != null) return existing

        val placeholder = ChatItem(
            id = "secret_${contact.id}",
            title = contact.name,
            lastMessage = "Starting secret chat...",
            timestamp = "Now",
            isOnline = contact.isOnline,
            chatType = ChatType.SECRET,
            avatarColorHex = contact.avatarColorHex,
            selfDestructSeconds = 15,
            avatarPath = contact.avatarPath,
            peerUserId = uid
        )
        if (uid != null) {
            scope.launch {
                val res = tdlibManager.currentClientOrNull()?.createNewSecretChat(uid)
                if (res is TdlResult.Success) {
                    rawChats[res.result.id] = res.result
                    prefetchChatMetadata(res.result)
                    rebuildChatsListNow()
                }
            }
        }
        return placeholder
    }

    override fun updateSelfDestructTimer(chatId: String, seconds: Int) {
        val id = chatId.toLongOrNull() ?: return
        scope.launch {
            tdlibManager.currentClientOrNull()?.setChatMessageAutoDeleteTime(id, seconds)
        }
    }

    private fun ByteArray.toHexString(): String =
        joinToString("") { "%02X".format(it) }

    private fun Chat.copyWith(
        title: String = this.title,
        lastMessage: dev.g000sha256.tdl.dto.Message? = this.lastMessage,
        positions: Array<ChatPosition> = this.positions,
        unreadCount: Int = this.unreadCount,
        lastReadInboxMessageId: Long = this.lastReadInboxMessageId,
        lastReadOutboxMessageId: Long = this.lastReadOutboxMessageId,
        notificationSettings: ChatNotificationSettings = this.notificationSettings,
        isMarkedAsUnread: Boolean = this.isMarkedAsUnread,
        messageAutoDeleteTime: Int = this.messageAutoDeleteTime
    ): Chat = Chat(
        id = id,
        type = type,
        title = title,
        photo = photo,
        accentColorId = accentColorId,
        backgroundCustomEmojiId = backgroundCustomEmojiId,
        upgradedGiftColors = upgradedGiftColors,
        profileAccentColorId = profileAccentColorId,
        profileBackgroundCustomEmojiId = profileBackgroundCustomEmojiId,
        permissions = permissions,
        lastMessage = lastMessage,
        positions = positions,
        chatLists = chatLists,
        messageSenderId = messageSenderId,
        blockList = blockList,
        hasProtectedContent = hasProtectedContent,
        isTranslatable = isTranslatable,
        isMarkedAsUnread = isMarkedAsUnread,
        viewAsTopics = viewAsTopics,
        hasScheduledMessages = hasScheduledMessages,
        hasWelcomeMessages = hasWelcomeMessages,
        canBeDeletedOnlyForSelf = canBeDeletedOnlyForSelf,
        canBeDeletedForAllUsers = canBeDeletedForAllUsers,
        canBeReported = canBeReported,
        defaultDisableNotification = defaultDisableNotification,
        unreadCount = unreadCount,
        lastReadInboxMessageId = lastReadInboxMessageId,
        lastReadOutboxMessageId = lastReadOutboxMessageId,
        unreadMentionCount = unreadMentionCount,
        unreadReactionCount = unreadReactionCount,
        unreadPollVoteCount = unreadPollVoteCount,
        notificationSettings = notificationSettings,
        availableReactions = availableReactions,
        messageAutoDeleteTime = messageAutoDeleteTime,
        emojiStatus = emojiStatus,
        background = background,
        theme = theme,
        actionBar = actionBar,
        businessBotManageBar = businessBotManageBar,
        videoChat = videoChat,
        pendingJoinRequests = pendingJoinRequests,
        replyMarkupMessageId = replyMarkupMessageId,
        draftMessage = draftMessage,
        clientData = clientData
    )
}
