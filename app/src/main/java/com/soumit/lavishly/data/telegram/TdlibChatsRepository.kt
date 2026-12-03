package com.soumit.lavishly.data.telegram

import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.chats.TelegramChatFolder
import dev.g000sha256.tdl.TdlClient
import dev.g000sha256.tdl.TdlResult
import dev.g000sha256.tdl.dto.AuthorizationStateClosed
import dev.g000sha256.tdl.dto.AuthorizationStateReady
import dev.g000sha256.tdl.dto.AuthorizationStateWaitPhoneNumber
import dev.g000sha256.tdl.dto.Chat
import dev.g000sha256.tdl.dto.ChatActiveStories
import dev.g000sha256.tdl.dto.ChatFolderInfo
import dev.g000sha256.tdl.dto.ChatListArchive
import dev.g000sha256.tdl.dto.ChatListFolder
import dev.g000sha256.tdl.dto.ChatListMain
import dev.g000sha256.tdl.dto.ChatMemberStatus
import dev.g000sha256.tdl.dto.ChatMemberStatusAdministrator
import dev.g000sha256.tdl.dto.ChatMemberStatusCreator
import dev.g000sha256.tdl.dto.ChatNotificationSettings
import dev.g000sha256.tdl.dto.ChatPosition
import dev.g000sha256.tdl.dto.ChatTypeBasicGroup
import dev.g000sha256.tdl.dto.ChatTypePrivate
import dev.g000sha256.tdl.dto.ChatTypeSecret
import dev.g000sha256.tdl.dto.ChatTypeSupergroup
import dev.g000sha256.tdl.dto.DraftMessage
import dev.g000sha256.tdl.dto.DraftMessageContentText
import dev.g000sha256.tdl.dto.MessageSenderChat
import dev.g000sha256.tdl.dto.MessageSenderUser
import dev.g000sha256.tdl.dto.Story
import dev.g000sha256.tdl.dto.StoryContentPhoto
import dev.g000sha256.tdl.dto.StoryContentVideo
import dev.g000sha256.tdl.dto.StoryListMain
import dev.g000sha256.tdl.dto.UpdateBasicGroupFullInfo
import dev.g000sha256.tdl.dto.UpdateChatAction
import dev.g000sha256.tdl.dto.UpdateChatActiveStories
import dev.g000sha256.tdl.dto.UpdateChatDraftMessage
import dev.g000sha256.tdl.dto.UpdateChatFolders
import dev.g000sha256.tdl.dto.UpdateChatIsMarkedAsUnread
import dev.g000sha256.tdl.dto.UpdateChatLastMessage
import dev.g000sha256.tdl.dto.UpdateChatMessageAutoDeleteTime
import dev.g000sha256.tdl.dto.UpdateChatNotificationSettings
import dev.g000sha256.tdl.dto.UpdateChatPosition
import dev.g000sha256.tdl.dto.UpdateChatReadInbox
import dev.g000sha256.tdl.dto.UpdateChatReadOutbox
import dev.g000sha256.tdl.dto.UpdateChatTitle
import dev.g000sha256.tdl.dto.UpdateChatUnreadMentionCount
import dev.g000sha256.tdl.dto.UpdateChatUnreadReactionCount
import dev.g000sha256.tdl.dto.UpdateFile
import dev.g000sha256.tdl.dto.UpdateNewChat
import dev.g000sha256.tdl.dto.UpdateSecretChat
import dev.g000sha256.tdl.dto.UpdateSupergroup
import dev.g000sha256.tdl.dto.UpdateSupergroupFullInfo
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

    private val _chatFolders = MutableStateFlow<List<TelegramChatFolder>>(emptyList())
    override val chatFolders: StateFlow<List<TelegramChatFolder>> = _chatFolders.asStateFlow()

    private val _myProfileAvatarPath = MutableStateFlow<String?>(null)
    override val myProfileAvatarPath: StateFlow<String?> = _myProfileAvatarPath.asStateFlow()

    private val rawChats = ConcurrentHashMap<Long, Chat>()
    private val usersCache get() = tdlibManager.usersCache
    private val secretKeyHexBySecretId = ConcurrentHashMap<Int, String>()
    private val avatarFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val storyFileIds = ConcurrentHashMap.newKeySet<Int>()
    private val typingChatIds = ConcurrentHashMap.newKeySet<Long>()
    private val basicGroupMemberCounts = ConcurrentHashMap<Long, Int>()
    private val supergroupMemberCounts = ConcurrentHashMap<Long, Int>()
    private val supergroupStatuses = ConcurrentHashMap<Long, ChatMemberStatus>()
    private val rawFolderInfos = ConcurrentHashMap<Int, Pair<Int, ChatFolderInfo>>()
    private val rawActiveStories = ConcurrentHashMap<Long, ChatActiveStories>()
    private val rawLatestStories = ConcurrentHashMap<Long, Story>()
    private val seenStoryIds = ConcurrentHashMap.newKeySet<String>()

    private val rebuildTrigger = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    private val storiesRebuildTrigger = MutableSharedFlow<Unit>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    @Volatile
    private var myUserId: Long = 0L

    @Volatile
    private var myAvatarFileId: Int? = null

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
        scope.launch {
            storiesRebuildTrigger
                .debounce(60)
                .collect {
                    rebuildStoriesNow()
                }
        }
    }

    private fun scheduleRebuildChatsList() {
        rebuildTrigger.tryEmit(Unit)
    }

    private fun scheduleRebuildStories() {
        storiesRebuildTrigger.tryEmit(Unit)
    }

    private fun observeAuthorization() {
        scope.launch {
            tdlibManager.authorizationState.collect { state ->
                when (state) {
                    is AuthorizationStateReady -> loadInitialData()
                    is AuthorizationStateClosed,
                    is AuthorizationStateWaitPhoneNumber -> {
                        myUserId = 0L
                        myAvatarFileId = null
                        _myProfileAvatarPath.value = null
                        rawChats.clear()
                        secretKeyHexBySecretId.clear()
                        avatarFileIds.clear()
                        storyFileIds.clear()
                        typingChatIds.clear()
                        basicGroupMemberCounts.clear()
                        supergroupMemberCounts.clear()
                        supergroupStatuses.clear()
                        rawFolderInfos.clear()
                        rawActiveStories.clear()
                        rawLatestStories.clear()
                        seenStoryIds.clear()
                        _chats.value = emptyList()
                        _stories.value = emptyList()
                        _contacts.value = emptyList()
                        _chatFolders.value = emptyList()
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
                    is UpdateUser -> {
                        if (myUserId != 0L && update.user.id == myUserId) {
                            update.user.profilePhoto?.small?.let { small ->
                                myAvatarFileId = small.id
                                avatarFileIds.add(small.id)
                                val path = tdlibManager.requestFileDownload(small, priority = 24)
                                if (!path.isNullOrBlank()) {
                                    _myProfileAvatarPath.value = path
                                }
                            }
                        }
                        scheduleRebuildChatsList()
                        scheduleRebuildStories()
                    }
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
                    is UpdateChatDraftMessage -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(
                                draftMessage = update.draftMessage,
                                positions = if (update.positions.isNotEmpty()) update.positions else chat.positions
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
                    is UpdateChatUnreadMentionCount -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(unreadMentionCount = update.unreadMentionCount)
                        }
                    }
                    is UpdateChatUnreadReactionCount -> {
                        mutateChat(update.chatId) { chat ->
                            chat.copyWith(unreadReactionCount = update.unreadReactionCount)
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
                    is UpdateBasicGroupFullInfo -> {
                        basicGroupMemberCounts[update.basicGroupId] = update.basicGroupFullInfo.members.size
                        scheduleRebuildChatsList()
                    }
                    is UpdateSupergroup -> {
                        supergroupStatuses[update.supergroup.id] = update.supergroup.status
                        if (update.supergroup.memberCount > 0) {
                            supergroupMemberCounts[update.supergroup.id] = update.supergroup.memberCount
                        }
                        scheduleRebuildChatsList()
                    }
                    is UpdateSupergroupFullInfo -> {
                        supergroupMemberCounts[update.supergroupId] = update.supergroupFullInfo.memberCount
                        scheduleRebuildChatsList()
                    }
                    is UpdateChatFolders -> {
                        rawFolderInfos.clear()
                        update.chatFolders.forEachIndexed { idx, info ->
                            rawFolderInfos[info.id] = idx to info
                            scope.launch {
                                tdlibManager.currentClientOrNull()?.let { client ->
                                    loadChatList(client, ChatListFolder(info.id))
                                }
                            }
                        }
                        scheduleRebuildChatsList()
                    }
                    is UpdateChatActiveStories -> {
                        val active = update.activeStories
                        if (active.stories.isEmpty() || active.order == 0L) {
                            rawActiveStories.remove(active.chatId)
                            rawLatestStories.remove(active.chatId)
                            scheduleRebuildStories()
                        } else {
                            rawActiveStories[active.chatId] = active
                            val latestInfo = active.stories.lastOrNull()
                            if (latestInfo != null) {
                                scope.launch {
                                    val client = tdlibManager.currentClientOrNull() ?: return@launch
                                    if (!rawChats.containsKey(active.chatId)) {
                                        (client.getChat(active.chatId) as? TdlResult.Success)?.result?.let { c ->
                                            rawChats[active.chatId] = c
                                            prefetchChatMetadata(c)
                                        }
                                    }
                                    val storyRes = client.getStory(active.chatId, latestInfo.storyId, false)
                                    if (storyRes is TdlResult.Success) {
                                        val story = storyRes.result
                                        rawLatestStories[active.chatId] = story
                                        prefetchStoryMedia(story)
                                        scheduleRebuildStories()
                                    } else {
                                        scheduleRebuildStories()
                                    }
                                }
                            } else {
                                scheduleRebuildStories()
                            }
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
                        val file = update.file
                        if (file.local.isDownloadingCompleted && file.local.path.isNotBlank()) {
                            if (myAvatarFileId == file.id) {
                                _myProfileAvatarPath.value = file.local.path
                            }
                            if (avatarFileIds.contains(file.id)) {
                                scheduleRebuildChatsList()
                                scheduleRebuildStories()
                            }
                            if (storyFileIds.contains(file.id)) {
                                scheduleRebuildStories()
                            }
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
            meRes.result.profilePhoto?.small?.let { small ->
                myAvatarFileId = small.id
                avatarFileIds.add(small.id)
                val path = tdlibManager.requestFileDownload(small, priority = 24)
                if (!path.isNullOrBlank()) {
                    _myProfileAvatarPath.value = path
                }
            }
        }

        // Load main chat list, archive chat list, and active stories
        loadChatList(client, ChatListMain())
        loadChatList(client, ChatListArchive())
        scope.launch {
            repeat(2) {
                when (client.loadActiveStories(StoryListMain())) {
                    is TdlResult.Success -> Unit
                    is TdlResult.Failure -> return@launch
                }
            }
        }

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
                        tdlibManager.requestFileDownload(small, priority = 10)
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

    private fun prefetchStoryMedia(story: Story) {
        when (val content = story.content) {
            is StoryContentPhoto -> {
                content.photo.sizes.lastOrNull()?.photo?.let { f ->
                    storyFileIds.add(f.id)
                    tdlibManager.requestFileDownload(f, priority = 14)
                }
            }
            is StoryContentVideo -> {
                content.video.thumbnail?.file?.let { f ->
                    storyFileIds.add(f.id)
                    tdlibManager.requestFileDownload(f, priority = 14)
                }
            }
            else -> Unit
        }
    }

    private fun prefetchChatMetadata(chat: Chat) {
        chat.photo?.small?.let { small ->
            avatarFileIds.add(small.id)
            tdlibManager.requestFileDownload(small, priority = 14)
        }
        when (val t = chat.type) {
            is ChatTypePrivate -> {
                scope.launch {
                    val user = tdlibManager.getOrFetchUser(t.userId)
                    user?.profilePhoto?.small?.let { small ->
                        avatarFileIds.add(small.id)
                        tdlibManager.requestFileDownload(small, priority = 12)
                    }
                    if (user != null) scheduleRebuildChatsList()
                }
            }
            is ChatTypeSecret -> {
                scope.launch {
                    val user = tdlibManager.getOrFetchUser(t.userId)
                    user?.profilePhoto?.small?.let { small ->
                        avatarFileIds.add(small.id)
                        tdlibManager.requestFileDownload(small, priority = 12)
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
            is ChatTypeBasicGroup -> {
                if (!basicGroupMemberCounts.containsKey(t.basicGroupId)) {
                    scope.launch {
                        val res = tdlibManager.currentClientOrNull()?.getBasicGroupFullInfo(t.basicGroupId)
                        if (res is TdlResult.Success) {
                            basicGroupMemberCounts[t.basicGroupId] = res.result.members.size
                            scheduleRebuildChatsList()
                        }
                    }
                }
            }
            is ChatTypeSupergroup -> {
                if (!supergroupMemberCounts.containsKey(t.supergroupId) || !supergroupStatuses.containsKey(t.supergroupId)) {
                    scope.launch {
                        val client = tdlibManager.currentClientOrNull() ?: return@launch
                        val sgRes = client.getSupergroup(t.supergroupId)
                        if (sgRes is TdlResult.Success) {
                            supergroupStatuses[t.supergroupId] = sgRes.result.status
                            if (sgRes.result.memberCount > 0) {
                                supergroupMemberCounts[t.supergroupId] = sgRes.result.memberCount
                            }
                        }
                        val fullRes = client.getSupergroupFullInfo(t.supergroupId)
                        if (fullRes is TdlResult.Success) {
                            supergroupMemberCounts[t.supergroupId] = fullRes.result.memberCount
                        }
                        scheduleRebuildChatsList()
                    }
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

        val folders = rawFolderInfos.values
            .sortedBy { it.first }
            .map { (_, info) ->
                val memberIds = rawChats.values
                    .filter { chat ->
                        chat.positions.any { pos ->
                            pos.list is ChatListFolder &&
                                (pos.list as ChatListFolder).chatFolderId == info.id &&
                                pos.order > 0L
                        }
                    }
                    .map { it.id }
                    .toSet()
                val unreadCount = memberIds.count { cid ->
                    val c = rawChats[cid]
                    c != null && (c.unreadCount > 0 || c.isMarkedAsUnread)
                }
                TelegramChatFolder(
                    id = info.id,
                    title = info.name.text.text.ifBlank { "Folder" },
                    chatIds = memberIds,
                    unreadCount = unreadCount
                )
            }
        _chatFolders.value = folders
    }

    private fun rebuildStoriesNow() {
        val list = rawActiveStories.values
            .filter { it.stories.isNotEmpty() && it.order != 0L }
            .sortedWith(
                compareByDescending<ChatActiveStories> { it.chatId == myUserId }
                    .thenByDescending { it.order }
                    .thenByDescending { it.chatId }
            )
            .mapNotNull { active ->
                val latestInfo = active.stories.lastOrNull() ?: return@mapNotNull null
                val story = rawLatestStories[active.chatId]
                val chat = rawChats[active.chatId]
                val user = usersCache[active.chatId]
                val authorName = when {
                    active.chatId == myUserId -> "My Story"
                    chat != null && chat.title.isNotBlank() -> chat.title
                    user != null -> listOf(user.firstName, user.lastName)
                        .filter { it.isNotBlank() }
                        .joinToString(" ")
                        .ifBlank { "Story" }
                    else -> "Story"
                }
                val initials = authorName
                    .split(" ")
                    .filter { it.isNotBlank() }
                    .take(2)
                    .joinToString("") { it.first().uppercaseChar().toString() }
                    .ifEmpty { "S" }
                val avatarPath = chat?.photo?.small?.let { resolveLocalPath(it) }
                    ?: user?.profilePhoto?.small?.let { resolveLocalPath(it) }
                val mediaPath = when (val c = story?.content) {
                    is StoryContentPhoto -> c.photo.sizes.lastOrNull()?.photo?.let { resolveLocalPath(it) }
                    is StoryContentVideo -> c.video.thumbnail?.file?.let { resolveLocalPath(it) }
                    else -> null
                }
                val color = TdlibMapperUtils.avatarColorForId(active.chatId)
                val storyKey = "${active.chatId}_${latestInfo.storyId}"
                val hasUnseen = active.chatId != myUserId &&
                    latestInfo.storyId > active.maxReadStoryId &&
                    !seenStoryIds.contains(storyKey)

                StoryItem(
                    id = storyKey,
                    authorName = authorName,
                    initials = initials,
                    avatarColorHex = color,
                    isOwnStory = active.chatId == myUserId,
                    hasUnseen = hasUnseen,
                    timestampLabel = TdlibMapperUtils.formatUnixTime(latestInfo.date).ifBlank { "Recently" },
                    caption = story?.caption?.text?.ifBlank { authorName } ?: authorName,
                    gradientStartHex = color,
                    gradientEndHex = 0xFF102030L,
                    chatId = active.chatId,
                    avatarPath = avatarPath,
                    mediaPath = mediaPath
                )
            }
        _stories.value = list
    }

    private fun resolveLocalPath(file: dev.g000sha256.tdl.dto.File): String? {
        return if (file.local.isDownloadingCompleted && file.local.path.isNotBlank()) {
            file.local.path
        } else {
            tdlibManager.getCachedLocalFilePath(file.id)
        }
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

        val (privateStatusText, isOnline) = userForPrivate?.let { TdlibMapperUtils.formatUserStatus(it) }
            ?: ("last seen recently" to false)
        val memberCount = when (val t = chat.type) {
            is ChatTypeBasicGroup -> basicGroupMemberCounts[t.basicGroupId] ?: 0
            is ChatTypeSupergroup -> supergroupMemberCounts[t.supergroupId] ?: 0
            else -> 0
        }
        val statusLabel = when (chatType) {
            ChatType.SECRET -> "secret chat • encrypted"
            ChatType.SAVED_MESSAGES -> "cloud storage"
            ChatType.BOT -> "bot"
            ChatType.GROUP -> TdlibMapperUtils.formatMemberCount(memberCount, isChannel = false)
            ChatType.CHANNEL -> TdlibMapperUtils.formatMemberCount(memberCount, isChannel = true)
            ChatType.PRIVATE -> privateStatusText
        }

        val isVerified = userForPrivate?.verificationStatus?.isVerified == true
        val isPremium = userForPrivate?.isPremium == true
        val displayTitle = if (chatType == ChatType.SAVED_MESSAGES) "Saved Messages" else chat.title
        val secretKeyHex = (chat.type as? ChatTypeSecret)?.let { secretKeyHexBySecretId[it.secretChatId] }
        val avatarPath = chat.photo?.small?.let { resolveLocalPath(it) }
            ?: userForPrivate?.profilePhoto?.small?.let { resolveLocalPath(it) }

        val draftText = (chat.draftMessage?.content as? DraftMessageContentText)
            ?.text?.text?.trim()?.takeIf { it.isNotEmpty() }

        val peerUserId = when (val t = chat.type) {
            is ChatTypePrivate -> t.userId
            is ChatTypeSecret -> t.userId
            else -> null
        }

        val canSendMessages = when (val t = chat.type) {
            is ChatTypeSupergroup -> {
                val status = supergroupStatuses[t.supergroupId]
                val isAdminOrCreator = when (status) {
                    is ChatMemberStatusCreator -> status.isMember
                    is ChatMemberStatusAdministrator -> !t.isChannel || status.rights.canPostMessages
                    else -> false
                }
                if (t.isChannel) isAdminOrCreator else (isAdminOrCreator || chat.permissions.canSendBasicMessages)
            }
            is ChatTypeBasicGroup -> chat.permissions.canSendBasicMessages
            else -> true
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
            isPremium = isPremium,
            deliveryStatus = delivery,
            chatType = chatType,
            avatarColorHex = TdlibMapperUtils.avatarColorForId(chat.id),
            lastMessageFromMe = isFromMe,
            selfDestructSeconds = chat.messageAutoDeleteTime,
            encryptionKeyHex = secretKeyHex,
            avatarPath = avatarPath,
            peerUserId = peerUserId,
            statusLabel = statusLabel,
            draftText = draftText,
            unreadMentionCount = chat.unreadMentionCount,
            unreadReactionCount = chat.unreadReactionCount,
            memberCount = memberCount,
            canSendMessages = canSendMessages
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
        seenStoryIds.add(storyId)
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
            peerUserId = uid,
            statusLabel = contact.statusText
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
            peerUserId = uid,
            statusLabel = "secret chat • encrypted"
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
        messageAutoDeleteTime: Int = this.messageAutoDeleteTime,
        draftMessage: DraftMessage? = this.draftMessage,
        unreadMentionCount: Int = this.unreadMentionCount,
        unreadReactionCount: Int = this.unreadReactionCount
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
