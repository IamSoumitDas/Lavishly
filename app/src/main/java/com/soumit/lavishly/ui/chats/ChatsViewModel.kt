package com.soumit.lavishly.ui.chats

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.chats.TelegramChatFolder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

enum class HomeTab {
    CHATS,
    UPDATES,
    CONTACTS,
    SETTINGS
}

enum class DrawerDestination {
    CONTACTS,
    NEW_SECRET_CHAT
}

data class ChatsUiState(
    val selectedTab: HomeTab = HomeTab.CHATS,
    val searchQuery: String = "",
    val selectedFolder: ChatFolder = ChatFolder.ALL,
    val telegramFolders: List<TelegramChatFolder> = emptyList(),
    val selectedTelegramFolderId: Int? = null,
    val myAvatarPath: String? = null,
    val isArchivedExpanded: Boolean = false,
    val allChats: List<ChatItem> = emptyList(),
    val visibleChats: List<ChatItem> = emptyList(),
    val archivedChats: List<ChatItem> = emptyList(),
    val stories: List<StoryItem> = emptyList(),
    val contacts: List<ContactItem> = emptyList(),
    val folderCounts: Map<ChatFolder, Int> = emptyMap(),
    val totalUnreadCount: Int = 0,
    val activeStory: StoryItem? = null,
    val longPressedChat: ChatItem? = null,
    val isComposeSheetOpen: Boolean = false,
    val activeDrawerDestination: DrawerDestination? = null,
    val statusBannerMessage: String? = null
)

private data class ChatsInteractionState(
    val selectedTab: HomeTab = HomeTab.CHATS,
    val searchQuery: String = "",
    val selectedFolder: ChatFolder = ChatFolder.ALL,
    val selectedTelegramFolderId: Int? = null,
    val isArchivedExpanded: Boolean = false,
    val activeStoryId: String? = null,
    val longPressedChatId: String? = null,
    val isComposeSheetOpen: Boolean = false,
    val activeDrawerDestination: DrawerDestination? = null,
    val statusBannerMessage: String? = null
)

private data class RepoSnapshot(
    val chats: List<ChatItem>,
    val stories: List<StoryItem>,
    val contacts: List<ContactItem>,
    val folders: List<TelegramChatFolder>,
    val myAvatarPath: String?
)

class ChatsViewModel(
    private val repository: ChatsRepository
) : ViewModel() {

    private val interaction = MutableStateFlow(ChatsInteractionState())

    private val repoDataFlow = combine(
        repository.chats,
        repository.stories,
        repository.contacts,
        repository.chatFolders,
        repository.myProfileAvatarPath
    ) { chats, stories, contacts, folders, myAvatarPath ->
        RepoSnapshot(
            chats = chats,
            stories = stories,
            contacts = contacts,
            folders = folders,
            myAvatarPath = myAvatarPath
        )
    }

    val uiState: StateFlow<ChatsUiState> = combine(
        repoDataFlow,
        interaction
    ) { repo, ui ->
        val chats = repo.chats
        val stories = repo.stories
        val contacts = repo.contacts
        val telegramFolders = repo.folders
        val query = ui.searchQuery.trim().lowercase()

        val activeChats = chats.filter { !it.isArchived }
        val archived = chats.filter { it.isArchived }

        val folderCounts = ChatFolder.entries.associateWith { folder ->
            activeChats.count { chat ->
                chat.unreadCount > 0 && matchesFolder(chat, folder)
            }
        }

        val activeTelegramFolder = ui.selectedTelegramFolderId?.let { id ->
            telegramFolders.firstOrNull { it.id == id }
        }

        val filtered = activeChats
            .filter { chat ->
                if (activeTelegramFolder != null) {
                    val numericId = chat.id.toLongOrNull()
                    numericId != null && numericId in activeTelegramFolder.chatIds
                } else {
                    matchesFolder(chat, ui.selectedFolder)
                }
            }
            .filter { chat ->
                if (query.isEmpty()) true
                else chat.title.lowercase().contains(query) ||
                    chat.lastMessage.lowercase().contains(query) ||
                    (chat.senderPrefix?.lowercase()?.contains(query) == true)
            }
            .sortedWith(
                compareByDescending<ChatItem> { it.isPinned }
            )

        val totalUnread = activeChats.count { it.unreadCount > 0 }

        ChatsUiState(
            selectedTab = ui.selectedTab,
            searchQuery = ui.searchQuery,
            selectedFolder = ui.selectedFolder,
            telegramFolders = telegramFolders,
            selectedTelegramFolderId = activeTelegramFolder?.id,
            myAvatarPath = repo.myAvatarPath,
            isArchivedExpanded = ui.isArchivedExpanded,
            allChats = chats,
            visibleChats = filtered,
            archivedChats = if (query.isEmpty()) {
                archived
            } else {
                archived.filter {
                    it.title.lowercase().contains(query) ||
                        it.lastMessage.lowercase().contains(query)
                }
            },
            stories = stories,
            contacts = contacts,
            folderCounts = folderCounts,
            totalUnreadCount = totalUnread,
            activeStory = stories.firstOrNull { it.id == ui.activeStoryId },
            longPressedChat = chats.firstOrNull { it.id == ui.longPressedChatId },
            isComposeSheetOpen = ui.isComposeSheetOpen,
            activeDrawerDestination = ui.activeDrawerDestination,
            statusBannerMessage = ui.statusBannerMessage
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ChatsUiState()
    )

    fun onTabSelected(tab: HomeTab) {
        interaction.update { it.copy(selectedTab = tab) }
    }

    fun onSearchQueryChanged(query: String) {
        interaction.update { it.copy(searchQuery = query) }
    }

    fun onFolderSelected(folder: ChatFolder) {
        interaction.update {
            it.copy(
                selectedFolder = folder,
                selectedTelegramFolderId = null
            )
        }
    }

    fun onTelegramFolderSelected(folderId: Int?) {
        interaction.update {
            it.copy(
                selectedTelegramFolderId = folderId,
                selectedFolder = if (folderId == null) ChatFolder.ALL else it.selectedFolder
            )
        }
    }

    fun toggleArchivedExpanded() {
        interaction.update { it.copy(isArchivedExpanded = !it.isArchivedExpanded) }
    }

    fun onStoryClick(story: StoryItem) {
        repository.markStorySeen(story.id)
        interaction.update { it.copy(activeStoryId = story.id) }
    }

    fun dismissStory() {
        interaction.update { it.copy(activeStoryId = null) }
    }

    fun openNextStory() {
        val stories = uiState.value.stories
        val currentId = interaction.value.activeStoryId ?: return
        val currentIndex = stories.indexOfFirst { it.id == currentId }
        if (currentIndex >= 0 && currentIndex + 1 < stories.size) {
            val next = stories[currentIndex + 1]
            repository.markStorySeen(next.id)
            interaction.update { it.copy(activeStoryId = next.id) }
        } else {
            dismissStory()
        }
    }

    fun onChatLongPress(chat: ChatItem) {
        interaction.update { it.copy(longPressedChatId = chat.id) }
    }

    fun dismissChatActions() {
        interaction.update { it.copy(longPressedChatId = null) }
    }

    fun togglePin(chatId: String) {
        repository.togglePin(chatId)
        dismissChatActions()
    }

    fun toggleMute(chatId: String) {
        repository.toggleMute(chatId)
        dismissChatActions()
    }

    fun toggleRead(chatId: String) {
        repository.toggleRead(chatId)
        dismissChatActions()
    }

    fun toggleArchive(chatId: String) {
        repository.toggleArchive(chatId)
        dismissChatActions()
    }

    fun deleteChat(chatId: String) {
        repository.deleteChat(chatId)
        dismissChatActions()
    }

    fun openComposeSheet() {
        interaction.update { it.copy(isComposeSheetOpen = true) }
    }

    fun dismissComposeSheet() {
        interaction.update { it.copy(isComposeSheetOpen = false) }
    }

    fun startChatWithContact(contact: ContactItem): ChatItem {
        val chat = repository.startChatWithContact(contact)
        interaction.update {
            it.copy(
                isComposeSheetOpen = false,
                activeDrawerDestination = null,
                selectedTab = HomeTab.CHATS,
                selectedFolder = ChatFolder.ALL,
                selectedTelegramFolderId = null
            )
        }
        return chat
    }

    fun startSecretChatWithContact(contact: ContactItem): ChatItem {
        val chat = repository.startSecretChatWithContact(contact)
        interaction.update {
            it.copy(
                isComposeSheetOpen = false,
                activeDrawerDestination = null,
                selectedTab = HomeTab.CHATS,
                selectedFolder = ChatFolder.ALL,
                selectedTelegramFolderId = null
            )
        }
        return chat
    }

    fun updateSelfDestructTimer(chatId: String, seconds: Int) {
        repository.updateSelfDestructTimer(chatId, seconds)
    }

    fun openSavedMessages(): ChatItem? {
        interaction.update {
            it.copy(
                selectedTab = HomeTab.CHATS,
                selectedFolder = ChatFolder.ALL,
                selectedTelegramFolderId = null
            )
        }
        return uiState.value.allChats.firstOrNull { it.chatType == ChatType.SAVED_MESSAGES }
    }

    fun openDrawerDestination(destination: DrawerDestination) {
        interaction.update { it.copy(activeDrawerDestination = destination) }
    }

    fun dismissDrawerDestination() {
        interaction.update { it.copy(activeDrawerDestination = null) }
    }

    fun showStatusMessage(message: String) {
        interaction.update { it.copy(statusBannerMessage = message) }
    }

    fun clearStatusMessage() {
        interaction.update { it.copy(statusBannerMessage = null) }
    }

    fun markChatRead(chatId: String) {
        repository.markChatRead(chatId)
    }

    fun updateChatLastMessage(
        chatId: String,
        lastMessage: String,
        timestamp: String,
        lastMessageFromMe: Boolean,
        deliveryStatus: MessageDeliveryStatus
    ) {
        repository.updateChatLastMessage(
            chatId = chatId,
            lastMessage = lastMessage,
            timestamp = timestamp,
            lastMessageFromMe = lastMessageFromMe,
            deliveryStatus = deliveryStatus
        )
    }

    private fun matchesFolder(chat: ChatItem, folder: ChatFolder): Boolean = when (folder) {
        ChatFolder.ALL -> true
        ChatFolder.UNREAD -> chat.unreadCount > 0
        ChatFolder.PERSONAL -> chat.chatType == ChatType.PRIVATE ||
            chat.chatType == ChatType.SECRET ||
            chat.chatType == ChatType.SAVED_MESSAGES
        ChatFolder.GROUPS -> chat.chatType == ChatType.GROUP
        ChatFolder.CHANNELS -> chat.chatType == ChatType.CHANNEL
        ChatFolder.BOTS -> chat.chatType == ChatType.BOT
    }
}
