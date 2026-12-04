package com.soumit.lavishly.ui.home

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.union
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Chat
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Chat
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.Contacts
import androidx.compose.material.icons.outlined.Settings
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
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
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
import com.soumit.lavishly.ui.chats.components.StoriesStrip
import com.soumit.lavishly.ui.chats.components.StoryViewerDialog
import com.soumit.lavishly.ui.chats.components.TelegramFolderTabRow
import com.soumit.lavishly.ui.components.ExpressiveCardData
import com.soumit.lavishly.ui.components.ExpressiveFloatingNavBar
import com.soumit.lavishly.ui.components.ExpressiveNavItem
import com.soumit.lavishly.ui.components.ExpressiveOverviewCard
import com.soumit.lavishly.ui.components.ExpressiveSubtitleTopBar
import com.soumit.lavishly.ui.components.ExpressiveTooltipIconButton
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.rememberHapticOnClick
import com.soumit.lavishly.ui.secret.SecretChatContactPickerContent
import com.soumit.lavishly.ui.secret.SecretEmerald
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.LocalLavishlyAppearance
import com.soumit.lavishly.ui.theme.LocalNavBarIsFloating
import com.soumit.lavishly.ui.updater.UpdateAvailableHomeBanner
import kotlinx.coroutines.launch
import top.ltfan.m3x.backdrop.BackdropHost
import top.ltfan.m3x.backdrop.captureBackdrop
import top.ltfan.m3x.backdrop.rememberBackdropLayer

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

    val navBarIsFloating = LocalNavBarIsFloating.current
    val backdrop = rememberBackdropLayer()
    val outerContainerColor = MaterialTheme.colorScheme.surfaceContainer

    val pagerState = rememberPagerState(
        initialPage = uiState.selectedTab.ordinal.coerceIn(0, 3),
        pageCount = { 4 }
    )

    // Keep HorizontalPager and ViewModel tab state in bidirectional sync
    LaunchedEffect(uiState.selectedTab) {
        val target = uiState.selectedTab.ordinal.coerceIn(0, 3)
        if (pagerState.currentPage != target && !pagerState.isScrollInProgress) {
            pagerState.animateScrollToPage(target)
        }
    }

    LaunchedEffect(pagerState.settledPage) {
        val pagedTab = HomeTab.entries.getOrNull(pagerState.settledPage) ?: HomeTab.CHATS
        if (pagedTab != uiState.selectedTab) {
            onTabSelected(pagedTab)
        }
    }

    val userInitials = remember(userDisplayName) {
        userDisplayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "U" }
    }

    BackHandler(enabled = isSearchActive || pagerState.currentPage != 0) {
        when {
            isSearchActive -> {
                isSearchActive = false
                onSearchQueryChange("")
            }
            pagerState.currentPage != 0 -> {
                scope.launch { pagerState.animateScrollToPage(0) }
                onTabSelected(HomeTab.CHATS)
            }
        }
    }

    LaunchedEffect(uiState.statusBannerMessage) {
        val msg = uiState.statusBannerMessage ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        onStatusMessageShown()
    }

    val activeFolderTitle = remember(uiState.telegramFolders, uiState.selectedTelegramFolderId, uiState.selectedFolder) {
        val tgId = uiState.selectedTelegramFolderId
        if (tgId != null) {
            uiState.telegramFolders.firstOrNull { it.id == tgId }?.title ?: "Chats"
        } else {
            uiState.selectedFolder.label
        }
    }

    val displayedTab = HomeTab.entries.getOrNull(pagerState.currentPage) ?: uiState.selectedTab
    val currentSubtitle = remember(
        displayedTab,
        uiState.totalUnreadCount,
        uiState.stories,
        uiState.contacts.size,
        activeFolderTitle
    ) {
        when (displayedTab) {
            HomeTab.CHATS -> {
                if (uiState.totalUnreadCount > 0) {
                    "$activeFolderTitle • ${uiState.totalUnreadCount} unread"
                } else {
                    activeFolderTitle
                }
            }
            HomeTab.UPDATES -> {
                val unseen = uiState.stories.count { it.hasUnseen }
                if (unseen > 0) "Updates • $unseen new" else "Updates & Stories"
            }
            HomeTab.CONTACTS -> "Contacts • ${uiState.contacts.size}"
            HomeTab.SETTINGS -> "Preferences & themes"
        }
    }

    val navItems = remember(uiState.totalUnreadCount, uiState.stories) {
        val unseenStories = uiState.stories.count { it.hasUnseen }
        listOf(
            ExpressiveNavItem(
                label = "Chats",
                iconUnselected = Icons.AutoMirrored.Outlined.Chat,
                iconSelected = Icons.AutoMirrored.Rounded.Chat,
                badgeCount = uiState.totalUnreadCount
            ),
            ExpressiveNavItem(
                label = "Updates",
                iconUnselected = Icons.Outlined.AutoAwesome,
                iconSelected = Icons.Rounded.AutoAwesome,
                showDotBadge = unseenStories > 0
            ),
            ExpressiveNavItem(
                label = "Contacts",
                iconUnselected = Icons.Outlined.Contacts,
                iconSelected = Icons.Rounded.Contacts
            ),
            ExpressiveNavItem(
                label = "Settings",
                iconUnselected = Icons.Outlined.Settings,
                iconSelected = Icons.Rounded.Settings
            )
        )
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = pagerState.currentPage == 0,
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
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(HomeTab.CHATS.ordinal)
                    }
                    onTabSelected(HomeTab.CHATS)
                    onTelegramFolderSelected(null)
                    onFolderSelected(ChatFolder.ALL)
                    if (!uiState.isArchivedExpanded) onToggleArchived()
                },
                onThemesAndAppearance = {
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(HomeTab.SETTINGS.ordinal)
                    }
                    onTabSelected(HomeTab.SETTINGS)
                    onOpenAppearanceSettings()
                },
                onSettings = {
                    scope.launch {
                        drawerState.close()
                        pagerState.animateScrollToPage(HomeTab.SETTINGS.ordinal)
                    }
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
            containerColor = outerContainerColor,
            contentWindowInsets = WindowInsets.safeDrawing,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = if (navBarIsFloating) {
                        Modifier.padding(bottom = 86.dp)
                    } else {
                        Modifier
                    }
                )
            },
            topBar = {
                if (displayedTab == HomeTab.SETTINGS && !isSearchActive) {
                    ExpressiveSubtitleTopBar(
                        title = "Settings",
                        subtitle = currentSubtitle,
                        titleColor = MaterialTheme.colorScheme.onSurface,
                        subtitleColor = palette.accent,
                        navigationIcon = {
                            ExpressiveTooltipIconButton(
                                tooltipText = "Menu",
                                onClick = { scope.launch { drawerState.open() } }
                            ) {
                                Icon(Icons.Rounded.Menu, contentDescription = "Open menu")
                            }
                        },
                        actions = {
                            ExpressiveTooltipIconButton(
                                tooltipText = "Themes & Appearance",
                                onClick = onOpenAppearanceSettings
                            ) {
                                Icon(Icons.Rounded.Palette, contentDescription = "Themes & Appearance")
                            }
                        }
                    )
                } else {
                    TelegramExpressiveTopBar(
                        subtitle = currentSubtitle,
                        isSearchActive = isSearchActive,
                        searchQuery = uiState.searchQuery,
                        palette = palette,
                        onMenuClick = { scope.launch { drawerState.open() } },
                        onOpenSearch = {
                            if (pagerState.currentPage != HomeTab.CHATS.ordinal) {
                                scope.launch { pagerState.animateScrollToPage(HomeTab.CHATS.ordinal) }
                                onTabSelected(HomeTab.CHATS)
                            }
                            isSearchActive = true
                        },
                        onCloseSearch = {
                            isSearchActive = false
                            onSearchQueryChange("")
                        },
                        onSearchQueryChange = onSearchQueryChange,
                        onOpenThemes = {
                            scope.launch { pagerState.animateScrollToPage(HomeTab.SETTINGS.ordinal) }
                            onTabSelected(HomeTab.SETTINGS)
                            onOpenAppearanceSettings()
                        }
                    )
                }
            },
            bottomBar = {
                if (!navBarIsFloating) {
                    ExpressiveFloatingNavBar(
                        items = navItems,
                        pagerState = pagerState,
                        coroutineScope = scope,
                        backdrop = backdrop,
                        accentColor = palette.accent,
                        onAccentColor = palette.onAccent
                    )
                }
            }
        ) { innerPadding ->
            BackdropHost(backdrop) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = innerPadding.calculateTopPadding())
                        .then(
                            if (!navBarIsFloating) {
                                Modifier.padding(bottom = innerPadding.calculateBottomPadding())
                            } else {
                                Modifier
                            }
                        )
                        .background(outerContainerColor)
                ) {
                    Surface(
                        modifier = Modifier
                            .fillMaxSize()
                            .captureBackdrop(backdrop),
                        color = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(
                            topStart = 32.dp,
                            topEnd = 32.dp
                        )
                    ) {
                        HorizontalPager(
                            state = pagerState,
                            modifier = Modifier.fillMaxSize(),
                            beyondViewportPageCount = 1
                        ) { page ->
                            when (page) {
                                0 -> ChatsHomeContent(
                                    uiState = uiState,
                                    palette = palette,
                                    isCompact = appearance.chatDensity == ChatDensity.COMPACT,
                                    hairlineBorders = appearance.hairlineBorders,
                                    bottomExtraPadding = if (navBarIsFloating) 112.dp else 88.dp,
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

                                1 -> UpdatesTabContent(
                                    stories = uiState.stories,
                                    palette = palette,
                                    bottomExtraPadding = if (navBarIsFloating) 112.dp else 24.dp,
                                    onStoryClick = onStoryClick
                                )

                                2 -> ContactsTabContent(
                                    contacts = uiState.contacts,
                                    palette = palette,
                                    bottomExtraPadding = if (navBarIsFloating) 112.dp else 88.dp,
                                    onSelectContact = onSelectContact,
                                    onNewSecretChat = { onOpenDrawerDestination(DrawerDestination.NEW_SECRET_CHAT) }
                                )

                                3 -> settingsContent()
                            }
                        }
                    }

                    val showFab = pagerState.currentPage == HomeTab.CHATS.ordinal ||
                        pagerState.currentPage == HomeTab.CONTACTS.ordinal

                    if (showFab) {
                        val fabBottomModifier = if (navBarIsFloating) {
                            Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(end = 20.dp, bottom = 92.dp)
                        } else {
                            Modifier
                                .windowInsetsPadding(WindowInsets.navigationBars)
                                .padding(end = 20.dp, bottom = 18.dp)
                        }

                        FloatingActionButton(
                            onClick = rememberHapticOnClick(onOpenCompose),
                            shape = CircleShape,
                            containerColor = palette.accent,
                            contentColor = palette.onAccent,
                            elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 3.dp),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .then(fabBottomModifier)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = "New chat"
                            )
                        }
                    }

                    if (navBarIsFloating) {
                        ExpressiveFloatingNavBar(
                            items = navItems,
                            pagerState = pagerState,
                            coroutineScope = scope,
                            backdrop = backdrop,
                            accentColor = palette.accent,
                            onAccentColor = palette.onAccent,
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .windowInsetsPadding(
                                    WindowInsets.navigationBars.union(WindowInsets(bottom = 14.dp))
                                )
                                .padding(horizontal = 18.dp)
                                .padding(bottom = 6.dp)
                                .fillMaxWidth()
                        )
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
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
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
private fun TelegramExpressiveTopBar(
    subtitle: String,
    isSearchActive: Boolean,
    searchQuery: String,
    palette: ChatColorPalette,
    onMenuClick: () -> Unit,
    onOpenSearch: () -> Unit,
    onCloseSearch: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onOpenThemes: () -> Unit
) {
    if (isSearchActive) {
        TopAppBar(
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = Color.Transparent,
                navigationIconContentColor = MaterialTheme.colorScheme.onSurface,
                actionIconContentColor = MaterialTheme.colorScheme.onSurface,
                titleContentColor = MaterialTheme.colorScheme.onSurface
            ),
            navigationIcon = {
                IconButton(onClick = rememberHapticOnClick(onCloseSearch)) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Close search")
                }
            },
            title = {
                InlineSearchField(
                    query = searchQuery,
                    placeholder = "Search chats and messages...",
                    textColor = MaterialTheme.colorScheme.onSurface,
                    mutedColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    accentColor = palette.accent,
                    onQueryChange = onSearchQueryChange
                )
            },
            actions = {
                if (searchQuery.isNotEmpty()) {
                    IconButton(onClick = rememberHapticOnClick { onSearchQueryChange("") }) {
                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                    }
                }
            }
        )
    } else {
        ExpressiveSubtitleTopBar(
            title = "Lavishly",
            subtitle = subtitle,
            titleColor = MaterialTheme.colorScheme.onSurface,
            subtitleColor = palette.accent,
            navigationIcon = {
                ExpressiveTooltipIconButton(
                    tooltipText = "Menu",
                    onClick = onMenuClick
                ) {
                    Icon(Icons.Rounded.Menu, contentDescription = "Open menu")
                }
            },
            actions = {
                ExpressiveTooltipIconButton(
                    tooltipText = "Themes & Appearance",
                    onClick = onOpenThemes
                ) {
                    Icon(Icons.Rounded.Palette, contentDescription = "Themes & Appearance")
                }
                ExpressiveTooltipIconButton(
                    tooltipText = "Search",
                    onClick = onOpenSearch
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = "Search")
                }
            }
        )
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
    palette: ChatColorPalette,
    isCompact: Boolean,
    hairlineBorders: Boolean,
    bottomExtraPadding: androidx.compose.ui.unit.Dp,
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
        contentPadding = PaddingValues(top = 8.dp, bottom = bottomExtraPadding),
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

        if (uiState.searchQuery.isBlank() && uiState.stories.isNotEmpty()) {
            item(key = "stories_strip") {
                StoriesStrip(
                    stories = uiState.stories,
                    accentColor = palette.accent,
                    onStoryClick = onStoryClick
                )
            }
        }

        item(key = "folder_tabs") {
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
                ExpressiveOverviewCard(
                    data = ExpressiveCardData(
                        title = "All Caught Up",
                        headline = "No chats here yet",
                        subhead = "Try clearing your search or switching folder tabs to browse conversations.",
                        icon = Icons.AutoMirrored.Rounded.Chat,
                        badges = listOf(uiState.selectedFolder.label)
                    ),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                )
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
    bottomExtraPadding: androidx.compose.ui.unit.Dp,
    onStoryClick: (StoryItem) -> Unit
) {
    val unseenCount = stories.count { it.hasUnseen }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomExtraPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "updates_overview") {
            ExpressiveOverviewCard(
                data = ExpressiveCardData(
                    title = "Status & Stories",
                    headline = if (stories.isEmpty()) "No active stories" else "${stories.size} Active Stories",
                    subhead = if (unseenCount > 0) {
                        "$unseenCount unseen updates from your Telegram contacts."
                    } else {
                        "Stories posted by your Telegram contacts appear here."
                    },
                    icon = Icons.Rounded.AutoAwesome,
                    badges = listOf(
                        "Unseen: $unseenCount",
                        "Total: ${stories.size}"
                    ),
                    accentColor = palette.accent,
                    onAccentColor = palette.onAccent
                )
            )
        }

        if (stories.isNotEmpty()) {
            items(stories, key = { it.id }) { story ->
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier
                        .fillMaxWidth()
                        .hapticClickable { onStoryClick(story) }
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
    bottomExtraPadding: androidx.compose.ui.unit.Dp,
    onSelectContact: (ContactItem) -> Unit,
    onNewSecretChat: () -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 16.dp, bottom = bottomExtraPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item(key = "secret_shortcut") {
            ExpressiveOverviewCard(
                data = ExpressiveCardData(
                    title = "Encrypted Chat",
                    headline = "New Secret Chat",
                    subhead = "End-to-end encrypted with self-destruct timers & key verification.",
                    icon = Icons.Rounded.Lock,
                    badges = listOf("E2E Encrypted", "Self-Destruct"),
                    accentColor = SecretEmerald,
                    onAccentColor = Color.White,
                    containerColor = SecretEmerald.copy(alpha = 0.12f),
                    onClick = onNewSecretChat
                )
            )
        }

        item(key = "contacts_label") {
            Text(
                text = "Contacts on Telegram (${contacts.size})",
                style = MaterialTheme.typography.labelLarge,
                color = palette.mutedMeta,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp)
            )
        }

        items(contacts, key = { it.id }) { contact ->
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier
                    .fillMaxWidth()
                    .hapticClickable { onSelectContact(contact) }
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
        drawerContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        drawerShape = RoundedCornerShape(topEnd = 32.dp, bottomEnd = 32.dp)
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

                    IconButton(onClick = rememberHapticOnClick(onToggleDarkTheme)) {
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
                onClick = rememberHapticOnClick(onNewSecretChat),
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Contacts") },
                icon = { Icon(Icons.Rounded.Contacts, contentDescription = null) },
                selected = false,
                onClick = rememberHapticOnClick(onContacts),
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Saved Messages") },
                icon = { Icon(Icons.Rounded.Bookmark, contentDescription = null) },
                selected = false,
                onClick = rememberHapticOnClick(onSavedMessages),
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Archived Chats") },
                icon = { Icon(Icons.Rounded.Archive, contentDescription = null) },
                badge = {
                    if (archivedCount > 0) Text(archivedCount.toString())
                },
                selected = false,
                onClick = rememberHapticOnClick(onArchivedChats),
                shape = RoundedCornerShape(16.dp)
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp))

            NavigationDrawerItem(
                label = { Text("Themes & Appearance") },
                icon = { Icon(Icons.Rounded.Palette, contentDescription = null, tint = accent) },
                selected = false,
                onClick = rememberHapticOnClick(onThemesAndAppearance),
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Settings") },
                icon = { Icon(Icons.Rounded.Settings, contentDescription = null) },
                selected = false,
                onClick = rememberHapticOnClick(onSettings),
                shape = RoundedCornerShape(16.dp)
            )
            NavigationDrawerItem(
                label = { Text("Sign Out") },
                icon = { Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null) },
                selected = false,
                onClick = rememberHapticOnClick(onSignOut),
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
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .hapticClickable { onSelectContact(contact) }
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
