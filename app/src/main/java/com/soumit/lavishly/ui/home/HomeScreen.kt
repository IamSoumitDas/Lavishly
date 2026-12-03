package com.soumit.lavishly.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.updater.AppReleaseInfo
import com.soumit.lavishly.ui.chats.ChatsUiState
import com.soumit.lavishly.ui.chats.ChatsViewModel
import com.soumit.lavishly.ui.chats.DrawerDestination
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.ui.chats.components.ArchivedChatsExpandableCard
import com.soumit.lavishly.ui.chats.components.ChatQuickActionsSheet
import com.soumit.lavishly.ui.chats.components.ComposeNewChatSheet
import com.soumit.lavishly.ui.chats.components.ExpressiveChatCard
import com.soumit.lavishly.ui.chats.components.FolderFilterRow
import com.soumit.lavishly.ui.chats.components.StoriesStrip
import com.soumit.lavishly.ui.chats.components.StoryViewerDialog
import com.soumit.lavishly.ui.chats.components.TelegramFolderTabRow
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.secret.SecretChatContactPickerContent
import com.soumit.lavishly.ui.secret.SecretEmerald
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ChatLayoutMode
import com.soumit.lavishly.ui.theme.LocalLavishlyAppearance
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
    userAvatarPath: String? = null,
    onOpenAppearanceSettings: () -> Unit = {},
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
        userAvatarPath = userAvatarPath ?: uiState.myAvatarPath,
        isDarkTheme = isDarkTheme,
        onToggleDarkTheme = onToggleDarkTheme,
        onOpenAppearanceSettings = onOpenAppearanceSettings,
        availableUpdate = availableUpdate,
        onOpenUpdater = onOpenUpdater,
        onDismissUpdateBanner = onDismissUpdateBanner,
        onTabSelected = viewModel::onTabSelected,
        onSearchQueryChange = viewModel::onSearchQueryChanged,
        onFolderSelected = viewModel::onFolderSelected,
        onTelegramFolderSelected = viewModel::onTelegramFolderSelected,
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
    onStoryClick: (StoryItem) -> Unit,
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
    onSelectContact: (ContactItem) -> Unit,
    onSelectSecretContact: (ContactItem) -> Unit = {},
    onOpenSavedMessages: () -> Unit,
    onOpenDrawerDestination: (DrawerDestination) -> Unit,
    onDismissDrawerDestination: () -> Unit,
    onStatusMessageShown: () -> Unit,
    onSignOut: () -> Unit,
    userAvatarPath: String? = null,
    onTelegramFolderSelected: (Int?) -> Unit = {},
    onOpenAppearanceSettings: () -> Unit = {},
    availableUpdate: AppReleaseInfo? = null,
    onOpenUpdater: () -> Unit = {},
    onDismissUpdateBanner: () -> Unit = {},
    settingsContent: @Composable () -> Unit = {}
) {
    val appearance = LocalLavishlyAppearance.current
    val layoutMode = appearance.chatLayoutMode
    val materialScheme = MaterialTheme.colorScheme
    val palette = remember(appearance, isDarkTheme, materialScheme) {
        if (appearance.applyThemeAppWide) {
            appearance.chatColorConcept.palette(
                dark = isDarkTheme,
                materialColorScheme = materialScheme
            )
        } else {
            ChatColorConcept.MATERIAL_YOU.palette(
                dark = isDarkTheme,
                materialColorScheme = materialScheme
            )
        }
    }

    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }

    val userInitials = remember(userDisplayName) {
        userDisplayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
    }

    BackHandler(enabled = isSearchActive || (layoutMode == ChatLayoutMode.TELEGRAM && uiState.selectedTab == HomeTab.SETTINGS)) {
        when {
            isSearchActive -> {
                isSearchActive = false
                onSearchQueryChange("")
            }
            layoutMode == ChatLayoutMode.TELEGRAM && uiState.selectedTab == HomeTab.SETTINGS -> {
                onTabSelected(HomeTab.CHATS)
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onStatusMessageShown()
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = layoutMode == ChatLayoutMode.TELEGRAM,
        drawerContent = {
            LavishlyDrawerSheet(
                userDisplayName = userDisplayName,
                userPhoneNumber = userPhoneNumber,
                userInitials = userInitials,
                userAvatarColorHex = userAvatarColorHex,
                userAvatarPath = userAvatarPath,
                isDarkTheme = isDarkTheme,
                archivedCount = uiState.archivedChats.size,
                palette = palette,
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
                    onTelegramFolderSelected(null)
                    onFolderSelected(ChatFolder.ALL)
                    if (!uiState.isArchivedExpanded) onToggleArchived()
                },
                onThemesAndAppearance = {
                    scope.launch { drawerState.close() }
                    onTabSelected(HomeTab.SETTINGS)
                    onOpenAppearanceSettings()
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
        val effectiveTab = if (layoutMode == ChatLayoutMode.TELEGRAM &&
            (uiState.selectedTab == HomeTab.UPDATES || uiState.selectedTab == HomeTab.CONTACTS)
        ) {
            HomeTab.CHATS
        } else {
            uiState.selectedTab
        }

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            topBar = {
                when {
                    layoutMode == ChatLayoutMode.TELEGRAM && effectiveTab == HomeTab.SETTINGS -> {
                        Surface(color = palette.topBarBg) {
                            Column {
                                TopAppBar(
                                    colors = TopAppBarDefaults.topAppBarColors(
                                        containerColor = palette.topBarBg,
                                        titleContentColor = palette.topBarContent,
                                        navigationIconContentColor = palette.topBarContent
                                    ),
                                    navigationIcon = {
                                        IconButton(onClick = { onTabSelected(HomeTab.CHATS) }) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                                contentDescription = "Back to chats"
                                            )
                                        }
                                    },
                                    title = { Text("Settings", fontWeight = FontWeight.SemiBold) }
                                )
                                if (appearance.hairlineBorders) {
                                    HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
                                }
                            }
                        }
                    }

                    effectiveTab == HomeTab.SETTINGS -> Unit

                    layoutMode == ChatLayoutMode.TELEGRAM -> {
                        TelegramHomeTopBar(
                            isSearchActive = isSearchActive,
                            searchQuery = uiState.searchQuery,
                            palette = palette,
                            hairlineBorders = appearance.hairlineBorders,
                            onMenuClick = { scope.launch { drawerState.open() } },
                            onOpenSearch = { isSearchActive = true },
                            onCloseSearch = {
                                isSearchActive = false
                                onSearchQueryChange("")
                            },
                            onSearchQueryChange = onSearchQueryChange,
                            onOpenThemes = {
                                onTabSelected(HomeTab.SETTINGS)
                                onOpenAppearanceSettings()
                            }
                        )
                    }

                    else -> {
                        WhatsAppHomeTopBar(
                            selectedTab = effectiveTab,
                            isSearchActive = isSearchActive,
                            searchQuery = uiState.searchQuery,
                            palette = palette,
                            hairlineBorders = appearance.hairlineBorders,
                            onOpenSearch = { isSearchActive = true },
                            onCloseSearch = {
                                isSearchActive = false
                                onSearchQueryChange("")
                            },
                            onSearchQueryChange = onSearchQueryChange,
                            onOpenThemes = {
                                onTabSelected(HomeTab.SETTINGS)
                                onOpenAppearanceSettings()
                            },
                            onNewSecretChat = { onOpenDrawerDestination(DrawerDestination.NEW_SECRET_CHAT) },
                            onSavedMessages = onOpenSavedMessages,
                            onArchivedChats = {
                                onTabSelected(HomeTab.CHATS)
                                onTelegramFolderSelected(null)
                                onFolderSelected(ChatFolder.ALL)
                                if (!uiState.isArchivedExpanded) onToggleArchived()
                            },
                            onSettings = { onTabSelected(HomeTab.SETTINGS) },
                            onSignOut = onSignOut
                        )
                    }
                }
            },
            floatingActionButton = {
                if (effectiveTab == HomeTab.CHATS ||
                    (layoutMode == ChatLayoutMode.WHATSAPP && effectiveTab == HomeTab.CONTACTS)
                ) {
                    FloatingActionButton(
                        onClick = onOpenCompose,
                        shape = if (layoutMode == ChatLayoutMode.TELEGRAM) CircleShape else RoundedCornerShape(16.dp),
                        containerColor = palette.accent,
                        contentColor = palette.onAccent
                    ) {
                        Icon(
                            imageVector = if (layoutMode == ChatLayoutMode.TELEGRAM) {
                                Icons.Rounded.Edit
                            } else {
                                Icons.AutoMirrored.Rounded.Chat
                            },
                            contentDescription = "New chat"
                        )
                    }
                }
            },
            bottomBar = {
                if (layoutMode == ChatLayoutMode.WHATSAPP) {
                    NavigationBar(
                        containerColor = palette.topBarBg
                    ) {
                        val navItemColors = NavigationBarItemDefaults.colors(
                            selectedIconColor = palette.accent,
                            selectedTextColor = palette.accent,
                            indicatorColor = palette.accent.copy(alpha = 0.16f),
                            unselectedIconColor = palette.mutedMeta,
                            unselectedTextColor = palette.mutedMeta
                        )
                        NavigationBarItem(
                            selected = effectiveTab == HomeTab.CHATS,
                            onClick = { onTabSelected(HomeTab.CHATS) },
                            colors = navItemColors,
                            icon = {
                                BadgedBox(
                                    badge = {
                                        if (uiState.totalUnreadCount > 0) {
                                            Badge(
                                                containerColor = palette.accent,
                                                contentColor = palette.onAccent
                                            ) {
                                                Text(uiState.totalUnreadCount.toString())
                                            }
                                        }
                                    }
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Chat, contentDescription = "Chats")
                                }
                            },
                            label = { Text("Chats") }
                        )

                        NavigationBarItem(
                            selected = effectiveTab == HomeTab.UPDATES,
                            onClick = { onTabSelected(HomeTab.UPDATES) },
                            colors = navItemColors,
                            icon = {
                                BadgedBox(
                                    badge = {
                                        val unseen = uiState.stories.count { it.hasUnseen }
                                        if (unseen > 0) {
                                            Badge(
                                                containerColor = palette.accent,
                                                contentColor = palette.onAccent
                                            )
                                        }
                                    }
                                ) {
                                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "Updates")
                                }
                            },
                            label = { Text("Updates") }
                        )

                        NavigationBarItem(
                            selected = effectiveTab == HomeTab.CONTACTS,
                            onClick = { onTabSelected(HomeTab.CONTACTS) },
                            colors = navItemColors,
                            icon = { Icon(Icons.Rounded.Contacts, contentDescription = "Contacts") },
                            label = { Text("Contacts") }
                        )

                        NavigationBarItem(
                            selected = effectiveTab == HomeTab.SETTINGS,
                            onClick = { onTabSelected(HomeTab.SETTINGS) },
                            colors = navItemColors,
                            icon = { Icon(Icons.Rounded.Settings, contentDescription = "Settings") },
                            label = { Text("Settings") }
                        )
                    }
                }
            }
        ) { innerPadding ->
            AnimatedContent(
                targetState = effectiveTab,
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
                            layoutMode = layoutMode,
                            palette = palette,
                            isCompact = appearance.chatDensity == ChatDensity.COMPACT,
                            hairlineBorders = appearance.hairlineBorders,
                            availableUpdate = availableUpdate,
                            onOpenUpdater = onOpenUpdater,
                            onDismissUpdateBanner = onDismissUpdateBanner,
                            onStoryClick = onStoryClick,
                            onFolderSelected = onFolderSelected,
                            onTelegramFolderSelected = onTelegramFolderSelected,
                            onToggleArchived = onToggleArchived,
                            onChatClick = onChatClick,
                            onChatLongPress = onChatLongPress
                        )
                    }

                    HomeTab.UPDATES -> {
                        UpdatesTabContent(
                            stories = uiState.stories,
                            palette = palette,
                            onStoryClick = onStoryClick
                        )
                    }

                    HomeTab.CONTACTS -> {
                        ContactsTabContent(
                            contacts = uiState.contacts,
                            palette = palette,
                            onSelectContact = onSelectContact,
                            onNewSecretChat = { onOpenDrawerDestination(DrawerDestination.NEW_SECRET_CHAT) }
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TelegramHomeTopBar(
    isSearchActive: Boolean,
    searchQuery: String,
    palette: ChatColorPalette,
    hairlineBorders: Boolean,
    onMenuClick: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenThemes: () -> Unit
) {
    Surface(
        color = palette.topBarBg,
        shadowElevation = if (hairlineBorders) 0.dp else 1.dp
    ) {
        Column {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.topBarBg,
                    navigationIconContentColor = palette.topBarContent,
                    actionIconContentColor = palette.topBarContent,
                    titleContentColor = palette.topBarContent
                ),
                navigationIcon = {
                    if (isSearchActive) {
                        IconButton(onClick = onCloseSearch) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close search")
                        }
                    } else {
                        IconButton(onClick = onMenuClick) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open menu")
                        }
                    }
                },
                title = {
                    if (isSearchActive) {
                        InlineSearchField(
                            query = searchQuery,
                            placeholder = "Search chats and messages...",
                            textColor = palette.topBarContent,
                            mutedColor = palette.mutedMeta,
                            accentColor = palette.accent,
                            onQueryChange = onSearchQueryChange
                        )
                    } else {
                        Text(
                            text = "Lavishly",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                actions = {
                    if (isSearchActive) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    } else {
                        IconButton(onClick = onOpenThemes) {
                            Icon(Icons.Rounded.Palette, contentDescription = "Themes & Appearance")
                        }
                        IconButton(onClick = onOpenSearch) {
                            Icon(Icons.Rounded.Search, contentDescription = "Search")
                        }
                    }
                }
            )
            if (hairlineBorders) {
                HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WhatsAppHomeTopBar(
    selectedTab: HomeTab,
    isSearchActive: Boolean,
    searchQuery: String,
    palette: ChatColorPalette,
    hairlineBorders: Boolean,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenThemes: () -> Unit,
    onNewSecretChat: () -> Unit,
    onSavedMessages: () -> Unit,
    onArchivedChats: () -> Unit,
    onSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = palette.topBarBg,
        shadowElevation = if (hairlineBorders) 0.dp else 1.dp
    ) {
        Column {
            TopAppBar(
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = palette.topBarBg,
                    navigationIconContentColor = palette.topBarContent,
                    actionIconContentColor = palette.topBarContent,
                    titleContentColor = palette.topBarContent
                ),
                navigationIcon = {
                    if (isSearchActive) {
                        IconButton(onClick = onCloseSearch) {
                            Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close search")
                        }
                    }
                },
                title = {
                    if (isSearchActive) {
                        InlineSearchField(
                            query = searchQuery,
                            placeholder = "Search Lavishly...",
                            textColor = palette.topBarContent,
                            mutedColor = palette.mutedMeta,
                            accentColor = palette.accent,
                            onQueryChange = onSearchQueryChange
                        )
                    } else {
                        val title = when (selectedTab) {
                            HomeTab.UPDATES -> "Updates"
                            HomeTab.CONTACTS -> "Contacts"
                            else -> "Lavishly"
                        }
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (selectedTab == HomeTab.CHATS) palette.accent else palette.topBarContent
                        )
                    }
                },
                actions = {
                    if (isSearchActive) {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    } else {
                        IconButton(onClick = onOpenThemes) {
                            Icon(Icons.Rounded.Palette, contentDescription = "Themes & Appearance")
                        }
                        if (selectedTab == HomeTab.CHATS) {
                            IconButton(onClick = onOpenSearch) {
                                Icon(Icons.Rounded.Search, contentDescription = "Search")
                            }
                        }
                        Box {
                            IconButton(onClick = { menuExpanded = true }) {
                                Icon(Icons.Rounded.MoreVert, contentDescription = "More options")
                            }
                            DropdownMenu(
                                expanded = menuExpanded,
                                onDismissRequest = { menuExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("New Secret Chat") },
                                    leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onNewSecretChat()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Saved Messages") },
                                    leadingIcon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onSavedMessages()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Archived Chats") },
                                    leadingIcon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onArchivedChats()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Themes & Appearance") },
                                    leadingIcon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onOpenThemes()
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text("Settings") },
                                    leadingIcon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                                    onClick = {
                                        menuExpanded = false
                                        onSettings()
                                    }
                                )
                                HorizontalDivider()
                                DropdownMenuItem(
                                    text = { Text("Sign Out", color = MaterialTheme.colorScheme.error) },
                                    leadingIcon = {
                                        Icon(
                                            Icons.AutoMirrored.Rounded.Logout,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.error
                                        )
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        onSignOut()
                                    }
                                )
                            }
                        }
                    }
                }
            )
            if (hairlineBorders) {
                HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun InlineSearchField(
    query: String,
    placeholder: String,
    textColor: Color,
    mutedColor: Color,
    accentColor: Color,
    onQueryChange: (String) -> Unit
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = Alignment.CenterStart
    ) {
        if (query.isEmpty()) {
            Text(
                text = placeholder,
                style = MaterialTheme.typography.bodyLarge,
                color = mutedColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        BasicTextField(
            value = query,
            onValueChange = onQueryChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge.copy(color = textColor),
            cursorBrush = SolidColor(accentColor),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun ChatsHomeContent(
    uiState: ChatsUiState,
    layoutMode: ChatLayoutMode,
    palette: ChatColorPalette,
    isCompact: Boolean,
    hairlineBorders: Boolean,
    availableUpdate: AppReleaseInfo?,
    onOpenUpdater: () -> Unit,
    onDismissUpdateBanner: () -> Unit,
    onStoryClick: (StoryItem) -> Unit,
    onFolderSelected: (ChatFolder) -> Unit,
    onTelegramFolderSelected: (Int?) -> Unit,
    onToggleArchived: () -> Unit,
    onChatClick: (ChatItem) -> Unit,
    onChatLongPress: (ChatItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp)
    ) {
        if (availableUpdate != null) {
            item(key = "update_banner") {
                UpdateAvailableHomeBanner(
                    release = availableUpdate,
                    onOpenUpdater = onOpenUpdater,
                    onDismiss = onDismissUpdateBanner
                )
            }
        }

        if (layoutMode == ChatLayoutMode.TELEGRAM && uiState.searchQuery.isBlank() && uiState.stories.isNotEmpty()) {
            item(key = "stories_strip") {
                StoriesStrip(
                    stories = uiState.stories,
                    accentColor = palette.accent,
                    onStoryClick = onStoryClick
                )
            }
        }

        item(key = "folder_tabs_or_chips") {
            if (layoutMode == ChatLayoutMode.TELEGRAM) {
                TelegramFolderTabRow(
                    telegramFolders = uiState.telegramFolders,
                    selectedTelegramFolderId = uiState.selectedTelegramFolderId,
                    selectedFallbackFolder = uiState.selectedFolder,
                    fallbackFolderCounts = uiState.folderCounts,
                    totalUnreadCount = uiState.totalUnreadCount,
                    palette = palette,
                    onTelegramFolderSelected = onTelegramFolderSelected,
                    onFallbackFolderSelected = onFolderSelected
                )
            } else {
                FolderFilterRow(
                    selectedFolder = uiState.selectedFolder,
                    folderCounts = uiState.folderCounts,
                    palette = palette,
                    onFolderSelected = onFolderSelected
                )
            }
        }

        if (uiState.selectedTelegramFolderId == null &&
            uiState.selectedFolder == ChatFolder.ALL &&
            uiState.archivedChats.isNotEmpty()
        ) {
            item(key = "archived_chats") {
                ArchivedChatsExpandableCard(
                    archivedChats = uiState.archivedChats,
                    isExpanded = uiState.isArchivedExpanded,
                    onToggleExpand = onToggleArchived,
                    onChatClick = onChatClick,
                    onChatLongPress = onChatLongPress,
                    palette = palette,
                    isCompact = isCompact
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
                            text = "Try clearing your search or switching folder tabs.",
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
                    palette = palette,
                    isCompact = isCompact,
                    hairlineBorders = hairlineBorders,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    }
}

@Composable
private fun UpdatesTabContent(
    stories: List<StoryItem>,
    palette: ChatColorPalette,
    onStoryClick: (StoryItem) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "stories_header") {
            Text(
                text = "Status & Stories",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold,
                color = palette.accent
            )
        }

        if (stories.isEmpty()) {
            item(key = "no_stories") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("No active stories", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "Stories posted by your Telegram contacts will appear here automatically.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(stories, key = { it.id }) { story ->
                Surface(
                    onClick = { onStoryClick(story) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            border = BorderStroke(
                                2.dp,
                                if (story.hasUnseen) palette.accent else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier.padding(2.dp)
                        ) {
                            TelegramAvatar(
                                title = story.authorName,
                                initials = story.initials,
                                avatarColorHex = story.avatarColorHex,
                                avatarPath = story.avatarPath,
                                size = 50.dp,
                                modifier = Modifier.padding(3.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = story.authorName,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (story.caption.isNotBlank()) {
                                    "${story.timestampLabel} • ${story.caption}"
                                } else {
                                    story.timestampLabel
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContactsTabContent(
    contacts: List<ContactItem>,
    palette: ChatColorPalette,
    onSelectContact: (ContactItem) -> Unit,
    onNewSecretChat: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item(key = "secret_shortcut") {
            Surface(
                onClick = onNewSecretChat,
                shape = RoundedCornerShape(18.dp),
                color = SecretEmerald.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(44.dp),
                        shape = CircleShape,
                        color = SecretEmerald
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = null,
                                tint = Color.White
                            )
                        }
                    }
                    Column {
                        Text(
                            text = "New Secret Chat",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = SecretEmerald
                        )
                        Text(
                            text = "End-to-end encrypted with self-destruct timer",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        item(key = "contacts_label") {
            Text(
                text = "Contacts on Telegram (${contacts.size})",
                style = MaterialTheme.typography.labelLarge,
                color = palette.mutedMeta,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        items(contacts, key = { it.id }) { contact ->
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
                    TelegramAvatar(
                        title = contact.name,
                        initials = contact.initials,
                        avatarColorHex = contact.avatarColorHex,
                        avatarPath = contact.avatarPath,
                        size = 44.dp,
                        isOnline = contact.isOnline,
                        badgeBorderColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = contact.name,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                        Text(
                            text = contact.statusText,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (contact.isOnline) palette.accent else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun LavishlyDrawerSheet(
    userDisplayName: String,
    userPhoneNumber: String,
    userInitials: String,
    userAvatarColorHex: Long,
    userAvatarPath: String? = null,
    isDarkTheme: Boolean,
    archivedCount: Int,
    palette: ChatColorPalette? = null,
    onToggleDarkTheme: () -> Unit,
    onNewSecretChat: () -> Unit,
    onContacts: () -> Unit,
    onSavedMessages: () -> Unit,
    onArchivedChats: () -> Unit,
    onThemesAndAppearance: () -> Unit = {},
    onSettings: () -> Unit,
    onSignOut: () -> Unit
) {
    val accent = palette?.accent ?: MaterialTheme.colorScheme.primary

    ModalDrawerSheet(
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(24.dp),
            color = palette?.topBarBg ?: MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
            border = palette?.let { BorderStroke(0.5.dp, it.divider) }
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
                    TelegramAvatar(
                        title = userDisplayName.ifBlank { "Telegram Account" },
                        initials = userInitials,
                        avatarColorHex = userAvatarColorHex,
                        avatarPath = userAvatarPath,
                        size = 58.dp
                    )

                    IconButton(onClick = onToggleDarkTheme) {
                        Icon(
                            imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                            contentDescription = "Toggle theme",
                            tint = accent
                        )
                    }
                }

                Column {
                    Text(
                        text = userDisplayName.ifBlank { "Telegram Account" },
                        style = MaterialTheme.typography.titleLarge,
                        color = palette?.topBarContent ?: MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    if (userPhoneNumber.isNotBlank()) {
                        Text(
                            text = userPhoneNumber,
                            style = MaterialTheme.typography.bodyMedium,
                            color = palette?.mutedMeta ?: MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f)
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
                label = { Text("Themes & Appearance") },
                icon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent) },
                selected = false,
                onClick = onThemesAndAppearance,
                shape = RoundedCornerShape(16.dp)
            )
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
internal fun DrawerDestinationSheetContent(
    destination: DrawerDestination,
    contacts: List<ContactItem>,
    onSelectContact: (ContactItem) -> Unit,
    onSelectSecretContact: (ContactItem) -> Unit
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
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.height(380.dp)
                    ) {
                        items(contacts, key = { it.id }) { contact ->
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
                                    TelegramAvatar(
                                        title = contact.name,
                                        initials = contact.initials,
                                        avatarColorHex = contact.avatarColorHex,
                                        avatarPath = contact.avatarPath,
                                        size = 42.dp,
                                        isOnline = contact.isOnline,
                                        badgeBorderColor = MaterialTheme.colorScheme.surfaceContainerLow
                                    )
                                    Column {
                                        Text(
                                            contact.name,
                                            style = MaterialTheme.typography.bodyLarge,
                                            fontWeight = FontWeight.Medium
                                        )
                                        Text(
                                            contact.statusText,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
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
