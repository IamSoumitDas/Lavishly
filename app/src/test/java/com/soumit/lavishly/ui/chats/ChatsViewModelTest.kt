package com.soumit.lavishly.ui.chats

import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ChatsRepository
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.chats.TelegramChatFolder
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class ChatsViewModelTest {

    private val testDispatcher = UnconfinedTestDispatcher()

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    @Test
    fun folderAndSearchFiltering_worksAcrossChatsAndArchives() = runTest {
        val repo = FakeChatsRepository()
        val vm = ChatsViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        // ALL excludes archived chat ("4") and puts pinned ("2") first
        assertEquals(listOf("2", "1", "3"), vm.uiState.value.visibleChats.map { it.id })
        assertEquals(listOf("4"), vm.uiState.value.archivedChats.map { it.id })
        assertEquals(2, vm.uiState.value.totalUnreadCount)

        vm.onFolderSelected(ChatFolder.GROUPS)
        assertEquals(listOf("2"), vm.uiState.value.visibleChats.map { it.id })

        vm.onFolderSelected(ChatFolder.ALL)
        vm.onSearchQueryChanged("kotlin")
        assertEquals(listOf("2"), vm.uiState.value.visibleChats.map { it.id })
        assertEquals(emptyList<String>(), vm.uiState.value.archivedChats.map { it.id })

        collectJob.cancel()
    }

    @Test
    fun storyNavigation_advancesThroughStoriesAndClosesAtEnd() = runTest {
        val repo = FakeChatsRepository()
        val vm = ChatsViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        val first = vm.uiState.value.stories.first()
        vm.onStoryClick(first)
        assertEquals("s1", vm.uiState.value.activeStory?.id)

        vm.openNextStory()
        assertEquals("s2", vm.uiState.value.activeStory?.id)

        vm.openNextStory()
        assertNull(vm.uiState.value.activeStory)

        collectJob.cancel()
    }

    @Test
    fun telegramFoldersAndMyAvatar_filterVisibleChatsAndExposeAvatar() = runTest {
        val repo = FakeChatsRepository()
        val vm = ChatsViewModel(repo)
        val collectJob = launch(testDispatcher) { vm.uiState.collect {} }

        assertEquals("/tmp/me.jpg", vm.uiState.value.myAvatarPath)
        assertEquals(1, vm.uiState.value.telegramFolders.size)

        vm.onTelegramFolderSelected(10)
        assertEquals(listOf("1", "3"), vm.uiState.value.visibleChats.map { it.id })

        vm.onTelegramFolderSelected(null)
        assertEquals(listOf("2", "1", "3"), vm.uiState.value.visibleChats.map { it.id })

        collectJob.cancel()
    }

    private class FakeChatsRepository : ChatsRepository {
        override val chats: MutableStateFlow<List<ChatItem>> = MutableStateFlow(
            listOf(
                ChatItem(
                    id = "1",
                    title = "Alice",
                    lastMessage = "See you soon",
                    timestamp = "10:00",
                    unreadCount = 2,
                    chatType = ChatType.PRIVATE
                ),
                ChatItem(
                    id = "2",
                    title = "Kotlin Crew",
                    lastMessage = "Kotlin 2.2 released",
                    timestamp = "09:45",
                    isPinned = true,
                    unreadCount = 0,
                    chatType = ChatType.GROUP
                ),
                ChatItem(
                    id = "3",
                    title = "News Channel",
                    lastMessage = "Breaking update",
                    timestamp = "08:30",
                    unreadCount = 5,
                    chatType = ChatType.CHANNEL
                ),
                ChatItem(
                    id = "4",
                    title = "Old Archive",
                    lastMessage = "Muted thread",
                    timestamp = "Yesterday",
                    isArchived = true,
                    chatType = ChatType.PRIVATE
                )
            )
        )

        override val stories: MutableStateFlow<List<StoryItem>> = MutableStateFlow(
            listOf(
                StoryItem(
                    id = "s1",
                    authorName = "Alice",
                    initials = "A",
                    avatarColorHex = 0xFF006494L,
                    hasUnseen = true,
                    timestampLabel = "1h ago",
                    caption = "Morning!",
                    gradientStartHex = 0xFF006494L,
                    gradientEndHex = 0xFF004E75L
                ),
                StoryItem(
                    id = "s2",
                    authorName = "Bob",
                    initials = "B",
                    avatarColorHex = 0xFF006B5EL,
                    hasUnseen = true,
                    timestampLabel = "30m ago",
                    caption = "Coffee time",
                    gradientStartHex = 0xFF006B5EL,
                    gradientEndHex = 0xFF004D40L
                )
            )
        )

        override val contacts: StateFlow<List<ContactItem>> = MutableStateFlow(emptyList())

        override val chatFolders: StateFlow<List<TelegramChatFolder>> = MutableStateFlow(
            listOf(
                TelegramChatFolder(
                    id = 10,
                    title = "Work",
                    chatIds = setOf(1L, 3L),
                    unreadCount = 2
                )
            )
        )

        override val myProfileAvatarPath: StateFlow<String?> = MutableStateFlow("/tmp/me.jpg")

        override fun togglePin(chatId: String) {
            chats.update { list -> list.map { if (it.id == chatId) it.copy(isPinned = !it.isPinned) else it } }
        }

        override fun toggleMute(chatId: String) {
            chats.update { list -> list.map { if (it.id == chatId) it.copy(isMuted = !it.isMuted) else it } }
        }

        override fun toggleRead(chatId: String) {}
        override fun toggleArchive(chatId: String) {}
        override fun deleteChat(chatId: String) {}
        override fun markChatRead(chatId: String) {}
        override fun updateChatLastMessage(
            chatId: String,
            lastMessage: String,
            timestamp: String,
            lastMessageFromMe: Boolean,
            deliveryStatus: MessageDeliveryStatus
        ) {}

        override fun markStorySeen(storyId: String) {
            stories.update { list -> list.map { if (it.id == storyId) it.copy(hasUnseen = false) else it } }
        }

        override fun startChatWithContact(contact: ContactItem): ChatItem =
            ChatItem(id = contact.id, title = contact.name, lastMessage = "", timestamp = "Now")

        override fun startSecretChatWithContact(contact: ContactItem): ChatItem =
            ChatItem(id = "sec_${contact.id}", title = contact.name, lastMessage = "", timestamp = "Now", chatType = ChatType.SECRET)

        override fun updateSelfDestructTimer(chatId: String, seconds: Int) {}
    }
}
