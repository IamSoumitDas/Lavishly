package com.soumit.lavishly.ui.home

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.updater.AppReleaseInfo
import com.soumit.lavishly.ui.chats.ChatsUiState
import com.soumit.lavishly.ui.chats.ChatsViewModel
import com.soumit.lavishly.ui.chats.DrawerDestination
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.ui.chats.components.ArchivedChatsExpandableCard
import com.soumit.lavishly.ui.chats.components.ChatQuickActionsSheet
import com.soumit.lavishly.ui.chats.components.ComposeNewChatSheet
import com.soumit.lavishly.ui.chats.components.ExpressiveChatCard
import com.soumit.lavishly.ui.chats.components.ExpressiveDockedSearchBar
import com.soumit.lavishly.ui.chats.components.FolderFilterRow
import com.soumit.lavishly.ui.chats.components.StoriesStrip
import com.soumit.lavishly.ui.chats.components.StoryViewerDialog
import com.soumit.lavishly.ui.secret.SecretChatContactPickerContent
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.UpdateAvailableHomeBanner
import kotlinx.coroutines.launch

@Composable
fun HomeRoute(
    userDisplayName: String,
    userPhoneNumber: String,
    userAvatarColorHex: Long,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onOpenChat: (ChatItem) -> Unit,
    onSignOut: () -> Unit,
    availableUpdate: AppReleaseInfo? = null,
    onOpenUpdater: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    settingsContent: @Composable (onShowSnackbar: (String) -> Unit, onOpenSavedMessages: () -> Unit) -> Unit = { _, _ -> },
    viewModel: ChatsViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    HomeScreen(
        uiState = uiState,
        userDisplayName = userDisplayName,
        userPhoneNumber = userPhoneNumber,
        userAvatarColorHex = userAvatarColorHex,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        availableUpdate = availableUpdate,
        onOpenUpdater = onOpenUpdater,
        onDismissUpdateBanner = onDismissUpdateBanner,
        onTabSelected = viewModel::onTabSelected,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onFolderSelected = viewModel::onFolderSelected,
        onToggleArchived = viewModel::toggleArchivedExpanded,
        onStoryClick = viewModel::onStoryClick,
        onDismissStory = viewModel::dismissStory,
        onNextStory = viewModel::openNextStory,
        onStoryReact = {
            viewModel.dismissStory()
            viewModel.showStatusMessage("Sent heart reaction to story")
        },
        onChatClick = { chat ->
            viewModel.markChatRead(chat.id)
            onOpenChat(chat)
        },
        onChatLongPress = viewModel::onChatLongPress,
        onDismissChatActions = viewModel::dismissChatActions,
        onTogglePin = viewModel::togglePin,
        onToggleMute = viewModel::toggleMute,
        onToggleRead = viewModel::toggleRead,
        onToggleArchive = viewModel::toggleArchive,
        onDeleteChat = viewModel::deleteChat,
        onOpenCompose = viewModel::openComposeSheet,
        onDismissCompose = viewModel::dismissComposeSheet,
        onSelectContact = { contact ->
            val chat = viewModel.startChatWithContact(contact)
            onOpenChat(chat)
        },
        onSelectSecretContact = { contact ->
            val chat = viewModel.startSecretChatWithContact(contact)
            onOpenChat(chat)
        },
        onOpenSavedMessages = {
            viewModel.openSavedMessages()?.let(onOpenChat)
        },
        onOpenDrawerDestination = viewModel::openDrawerDestination,
        onDismissDrawerDestination = viewModel::dismissDrawerDestination,
        onStatusMessageShown = viewModel::clearStatusMessage,
        onSignOut = onSignOut,
        settingsContent = {
            settingsContent(
                viewModel::showStatusMessage,
                { viewModel.openSavedMessages()?.let(onOpenChat) }
            )
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: ChatsUiState,
    userDisplayName: String,
    userPhoneNumber: String,
    userAvatarColorHex: Long,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onTabSelected: (HomeTab) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onFolderSelected: (ChatFolder) -> Unit,
    onToggleArchived: () -> Unit,
    onStoryClick: (com.soumit.lavishly.data.chats.StoryItem) -> Unit,
    onDismissStory: () -> Unit,
    onNextStory: () -> Unit,
    onStoryReact: () -> Unit,
    onChatClick: (ChatItem) -> Unit,
    onChatLongPress: (ChatItem) -> Unit,
    onDismissChatActions: () -> Unit,
    onTogglePin: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    onToggleRead: (String) -> Unit,
    onToggleArchive: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onOpenCompose: () -> Unit,
    onDismissCompose: () -> Unit,
    onSelectContact: (com.soumit.lavishly.data.chats.ContactItem) -> Unit,
    onSelectSecretContact: (com.soumit.lavishly.data.chats.ContactItem) -> Unit = {},
    onOpenSavedMessages: () -> Unit,
    onOpenDrawerDestination: (DrawerDestination) -> Unit,
    onDismissDrawerDestination: () -> Unit,
    onStatusMessageShown: () -> Unit,
    onSignOut: () -> Unit,
    availableUpdate: AppReleaseInfo? = null,
    onOpenUpdater: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    settingsContent: @Composable () -> Unit = {}
) {
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    val userInitials = remember(userDisplayName) {
        userDisplayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onStatusMessageShown()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            LavishlyDrawerSheet(
                userDisplayName = userDisplayName,
                userPhoneNumber = userPhoneNumber,
                userInitials = userInitials,
                userAvatarColorHex = userAvatarColorHex,
                isDarkTheme = isDarkTheme,
                archivedCount = uiState.archivedChats.size,
                onToggleDarkTheme = onToggleDarkTheme,
                onNewSecretChat = {
                    scope.launch { drawerState.close() }
                    onOpenDrawerDestination(DrawerDestination.NEW_SECRET_CHAT)
                },
                onContacts = {
                    scope.launch { drawerState.close() }
                    onOpenDrawerDestination(DrawerDestination.CONTACTS)
                },
                onSavedMessages = {
                    scope.launch { drawerState.close() }
                    onOpenSavedMessages()
                },
                onArchivedChats = {
                    scope.launch { drawerState.close() }
                    onTabSelected(HomeTab.CHATS)
                    if (!uiState.isArchivedExpanded) onToggleArchived()
                },
                onSettings = {
                    scope.launch { drawerState.close() }
                    onTabSelected(HomeTab.SETTINGS)
                },
                onSignOut = {
                    scope.launch { drawerState.close() }
                    onSignOut()
                }
            )
        }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            floatingActionButton = {
                if (uiState.selectedTab == HomeTab.CHATS) {
                    ExtendedFloatingActionButton(
                        onClick = onOpenCompose,
                        shape = RoundedCornerShape(20.dp),
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null
                            )
                        },
                        text = { Text("New Chat") }
                    )
                }
            },
            bottomBar = {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    NavigationBarItem(
                        selected = uiState.selectedTab == HomeTab.CHATS,
                        onClick = { onTabSelected(HomeTab.CHATS) },
                        icon = {
                            BadgedBox(
                                badge = {
                                    if (uiState.totalUnreadCount > 0) {
                                        Badge {
                                            Text(uiState.totalUnreadCount.toString())
                                        }
                                    }
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Chat,
                                    contentDescription = "Chats"
                                )
                            }
                        },
                        label = { Text("Chats") }
                    )

                    NavigationBarItem(
                        selected = uiState.selectedTab == HomeTab.SETTINGS,
                        onClick = { onTabSelected(HomeTab.SETTINGS) },
                        icon = {
                            Icon(
                                imageVector = Icons.Rounded.Settings,
                                contentDescription = "Settings"
                            )
                        },
                        label = { Text("Settings") }
                    )
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = uiState.selectedTab,
                transitionSpec = { fadeIn() togetherWith fadeOut() },
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                label = "homeTabTransition"
            ) { tab ->
                when (tab) {
                    HomeTab.CHATS -> {
                        ChatsHomeContent(
                            uiState = uiState,
                            userInitials = userInitials,
                            userAvatarColorHex = userAvatarColorHex,
                            availableUpdate = availableUpdate,
                            onOpenUpdater = onOpenUpdater,
                            onDismissUpdateBanner = onDismissUpdateBanner,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onAvatarClick = { onTabSelected(HomeTab.SETTINGS) },
                            onSearchQueryChange = onSearchQueryChange,
                            onStoryClick = onStoryClick,
                            onFolderSelected = onFolderSelected,
                            onToggleArchived = onToggleArchived,
                            onChatClick = onChatClick,
                            onChatLongPress = onChatLongPress
                        )
                    }

                    HomeTab.SETTINGS -> {
                        settingsContent()
                    }
                }
            }
        }
    }

    uiState.activeStory?.let { story ->
        StoryViewerDialog(
            story = story,
            onDismiss = onDismissStory,
            onNextStory = onNextStory,
            onReactionClick = onStoryReact
        )
    }

    uiState.longPressedChat?.let { chat ->
        ChatQuickActionsSheet(
            chat = chat,
            onDismiss = onDismissChatActions,
            onTogglePin = { onTogglePin(chat.id) },
            onToggleMute = { onToggleMute(chat.id) },
            onToggleRead = { onToggleRead(chat.id) },
            onToggleArchive = { onToggleArchive(chat.id) },
            onDelete = { onDeleteChat(chat.id) }
        )
    }

    if (uiState.isComposeSheetOpen) {
        ComposeNewChatSheet(
            contacts = uiState.contacts,
            onDismiss = onDismissCompose,
            onNewSecretChatClick = {
                onDismissCompose()
                onOpenDrawerDestination(DrawerDestination.NEW_SECRET_CHAT)
            },
            onContactSelected = onSelectContact
        )
    }

    uiState.activeDrawerDestination?.let { destination ->
        ModalBottomSheet(
            onDismissRequest = onDismissDrawerDestination,
            shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
        ) {
            DrawerDestinationSheetContent(
                destination = destination,
                contacts = uiState.contacts,
                onSelectContact = onSelectContact,
                onSelectSecretContact = onSelectSecretContact
            )
        }
    }
}

@Composable
private fun ChatsHomeContent(
    uiState: ChatsUiState,
    userInitials: String,
    userAvatarColorHex: Long,
    availableUpdate: AppReleaseInfo?,
    onOpenUpdater: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    onMenuClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onStoryClick: (com.soumit.lavishly.data.chats.StoryItem) -> Unit,
    onFolderSelected: (ChatFolder) -> Unit,
    onToggleArchived: () -> Unit,
    onChatClick: (ChatItem) -> Unit,
    onChatLongPress: (ChatItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "search_bar") {
            ExpressiveDockedSearchBar(
                query = uiState.searchQuery,
                userInitials = userInitials,
                userAvatarColorHex = userAvatarColorHex,
                onQueryChange = onSearchQueryChange,
                onMenuClick = onMenuClick,
                onAvatarClick = onAvatarClick
            )
        }

        if (availableUpdate != null) {
            item(key = "update_banner") {
                UpdateAvailableHomeBanner(
                    release = availableUpdate,
                    onOpenUpdater = onOpenUpdater,
                    onDismiss = onDismissUpdateBanner
                )
            }
        }

        if (uiState.searchQuery.isBlank() && uiState.stories.isNotEmpty()) {
            item(key = "stories_strip") {
                StoriesStrip(
                    stories = uiState.stories,
                    onStoryClick = onStoryClick
                )
            }
        }

        item(key = "folder_pills") {
            FolderFilterRow(
                selectedFolder = uiState.selectedFolder,
                folderCounts = uiState.folderCounts,
                onFolderSelected = onFolderSelected
            )
        }

        if (uiState.selectedFolder == ChatFolder.ALL && uiState.archivedChats.isNotEmpty()) {
            item(key = "archived_chats") {
                ArchivedChatsExpandableCard(
                    archivedChats = uiState.archivedChats,
                    isExpanded = uiState.isArchivedExpanded,
                    onToggleExpand = onToggleArchived,
                    onChatClick = onChatClick,
                    onChatLongPress = onChatLongPress
                )
            }
        }

        if (uiState.visibleChats.isEmpty()) {
            item(key = "empty_state") {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(28.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "No chats here yet",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "Try clearing your search or switching folder pills.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.visibleChats, key = { it.id }) { chat ->
                ExpressiveChatCard(
                    chat = chat,
                    onClick = { onChatClick(chat) },
                    onLongClick = { onChatLongPress(chat) },
                    modifier = Modifier.padding(horizontal = 16.dp)
                )
            }
        }
    }
}

@Composable
private fun LavishlyDrawerSheet(
    userDisplayName: String,
    userPhoneNumber: String,
    userInitials: String,
    userAvatarColorHex: Long,
    isDarkTheme: Boolean,
    archivedCount: Int,
    onToggleDarkTheme: () -> Unit,
    onNewSecretChat: () -> Unit,
    onContacts: () -> Unit,
    onSavedMessages: () -> Unit,
    onArchivedChats: () -> Unit,
    onSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Surface(
                        modifier = Modifier.size(56.dp),
                        shape = CircleShape,
                        color = Color(userAvatarColorHex)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = userInitials,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                        }
                    }

                    IconButton(onClick = onToggleDarkTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }

                Column {
                    Text(
                        text = userDisplayName.ifBlank { "Telegram Account" },
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (userPhoneNumber.isNotBlank()) {
                        Text(
                            text = userPhoneNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
                        )
                    }
                }
            }
        }

        Column(
            modifier = Modifier.padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            NavigationDrawerItem(
                label = { Text("New Secret Chat") },
                icon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                selected = false,
                onClick = onNewSecretChat,
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Contacts") },
                icon = { Icon(Icons.Rounded.Contacts, contentDescription = null) },
                selected = false,
                onClick = onContacts,
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Saved Messages") },
                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                selected = false,
                onClick = onSavedMessages,
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Archived Chats") },
                icon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                badge = {
                    if (archivedCount > 0) Text(archivedCount.toString())
                },
                selected = false,
                onClick = onArchivedChats,
                shape = RoundedCornerShape(16.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp))

            NavigationDrawerItem(
                label = { Text("Settings") },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                selected = false,
                onClick = onSettings,
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Sign Out") },
                icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                selected = false,
                onClick = onSignOut,
                colors = NavigationDrawerItemDefaults.colors(
                    unselectedIconColor = MaterialTheme.colorScheme.error,
                    unselectedTextColor = MaterialTheme.colorScheme.error
                ),
                shape = RoundedCornerShape(16.dp)
            )
        }
    }
}

@Composable
private fun DrawerDestinationSheetContent(
    destination: DrawerDestination,
    contacts: List<com.soumit.lavishly.data.chats.ContactItem>,
    onSelectContact: (com.soumit.lavishly.data.chats.ContactItem) -> Unit,
    onSelectSecretContact: (com.soumit.lavishly.data.chats.ContactItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        when (destination) {
            DrawerDestination.CONTACTS -> {
                Text(
                    text = "Contacts",
                    style = MaterialTheme.typography.titleLarge
                )
                if (contacts.isEmpty()) {
                    Text(
                        text = "No contacts loaded yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    contacts.forEach { contact ->
                        Surface(
                            onClick = { onSelectContact(contact) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(
                                    modifier = Modifier.size(42.dp),
                                    shape = CircleShape,
                                    color = Color(contact.avatarColorHex)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(contact.initials, color = Color.White, fontWeight = FontWeight.Bold)
                                    }
                                }
                                Column {
                                    Text(contact.name, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                    Text(contact.statusText, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }
                }
            }

            DrawerDestination.NEW_SECRET_CHAT -> {
                SecretChatContactPickerContent(
                    contacts = contacts,
                    onSelectContact = onSelectSecretContact
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    val previewChats = listOf(
        ChatItem(
            id = "1",
            title = "Alex Morgan",
            lastMessage = "See you at 5!",
            timestamp = "10:30",
            unreadCount = 2,
            isOnline = true
        )
    )
    LavishlyTheme(dynamicColor = false) {
        HomeScreen(
            uiState = ChatsUiState(
                visibleChats = previewChats,
                folderCounts = mapOf(ChatFolder.UNREAD to 1),
                totalUnreadCount = 2
            ),
            userDisplayName = "Alex Morgan",
            userPhoneNumber = "+1 202 555 0143",
            userAvatarColorHex = 0xFF006494L,
            isDarkTheme = false,
            onToggleDarkTheme = {},
            onTabSelected = {},
            onSearchQueryChange = {},
            onFolderSelected = {},
            onToggleArchived = {},
            onStoryClick = {},
            onDismissStory = {},
            onNextStory = {},
            onStoryReact = {},
            onChatClick = {},
            onChatLongPress = {},
            onDismissChatActions = {},
            onTogglePin = {},
            onToggleMute = {},
            onToggleRead = {},
            onToggleArchive = {},
            onDeleteChat = {},
            onOpenCompose = {},
            onDismissCompose = {},
            onSelectContact = {},
            onOpenSavedMessages = {},
            onOpenDrawerDestination = {},
            onDismissDrawerDestination = {},
            onStatusMessageShown = {},
            onSignOut = {}
        )
    }
}
