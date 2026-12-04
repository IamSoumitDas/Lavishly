package com.soumit.lavishly.preview

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.soumit.lavishly.data.auth.CountryCodes
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.PollOption
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.ui.chats.DrawerDestination
import com.soumit.lavishly.ui.chats.HomeTab
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.ui.chat.ChatDetailScreen
import com.soumit.lavishly.ui.chat.components.AttachmentPickerSheet
import com.soumit.lavishly.ui.chat.components.ChatProfileInfoSheet
import com.soumit.lavishly.ui.chat.components.CreatePollDialog
import com.soumit.lavishly.ui.chat.components.ForwardMessageSheet
import com.soumit.lavishly.ui.chat.components.MessageContextActionsSheet
import com.soumit.lavishly.ui.chats.components.ChatQuickActionsSheet
import com.soumit.lavishly.ui.chats.components.ComposeNewChatSheet
import com.soumit.lavishly.ui.chats.components.StoryViewerDialog
import com.soumit.lavishly.ui.home.DrawerDestinationSheetContent
import com.soumit.lavishly.ui.home.HomeScreen
import com.soumit.lavishly.ui.home.LavishlyDrawerSheet
import com.soumit.lavishly.ui.lock.PasscodeLockScreen
import com.soumit.lavishly.ui.lock.PasscodeMode
import com.soumit.lavishly.ui.login.ApiCredentialsDialog
import com.soumit.lavishly.ui.login.LoginScreen
import com.soumit.lavishly.ui.login.components.CountryPickerBottomSheet
import com.soumit.lavishly.ui.media.MediaViewerScreen
import com.soumit.lavishly.ui.secret.EncryptionKeyIdenticonSheet
import com.soumit.lavishly.ui.secret.SecretChatContactPickerContent
import com.soumit.lavishly.ui.secret.SelfDestructTimerSheet
import com.soumit.lavishly.ui.settings.SettingsScreen
import com.soumit.lavishly.ui.settings.components.AppearanceSettingsSheet
import com.soumit.lavishly.ui.settings.components.DataStorageSheet
import com.soumit.lavishly.ui.settings.components.EditProfileSheet
import com.soumit.lavishly.ui.settings.components.NotificationsSettingsSheet
import com.soumit.lavishly.ui.settings.components.PrivacySecuritySheet
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.AppUpdaterModalSheet
import com.soumit.lavishly.ui.updater.AppUpdaterUiState
import com.soumit.lavishly.ui.updater.UpdateAvailableHomeBanner

/**
 * Debug-only launcher activity ("Lavishly Previews") for inspecting and interacting with
 * every screen, bottom sheet, dialog, and UI condition directly on a device or emulator.
 */
class PreviewGalleryActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val systemDark = isSystemInDarkTheme()
            var isDarkTheme by remember { mutableStateOf(systemDark) }
            var dynamicColor by remember { mutableStateOf(false) }

            LavishlyTheme(
                darkTheme = isDarkTheme,
                dynamicColor = dynamicColor
            ) {
                PreviewGalleryRoot(
                    isDarkTheme = isDarkTheme,
                    dynamicColor = dynamicColor,
                    onToggleDarkTheme = { isDarkTheme = !isDarkTheme },
                    onToggleDynamicColor = { dynamicColor = !dynamicColor }
                )
            }
        }
    }
}

private enum class GalleryCategory(val label: String) {
    ALL("All"),
    LOGIN("Login"),
    HOME("Home & Drawer"),
    CHAT("Chat & Secret"),
    MEDIA_LOCK("Media & Lock"),
    SETTINGS("Settings"),
    UPDATER("Updater")
}

private enum class PreviewKind(val label: String) {
    FULL_SCREEN("Screen"),
    SHEET("Sheet"),
    DIALOG("Dialog"),
    COMPONENT("Component")
}

private enum class PreviewEntryId {
    // Login
    LOGIN_PHONE_READY,
    LOGIN_PHONE_MISSING_API,
    LOGIN_QR,
    LOGIN_OTP_TIMER,
    LOGIN_OTP_ERROR,
    LOGIN_2FA_PASSWORD,
    LOGIN_2FA_ERROR,
    LOGIN_REGISTRATION,
    LOGIN_AUTHENTICATED,
    SHEET_COUNTRY_PICKER,
    DIALOG_API_SETUP,

    // Home & Drawer
    HOME_POPULATED_BANNER,
    HOME_ARCHIVED_EXPANDED,
    HOME_SEARCH_FILTERED,
    HOME_EMPTY,
    HOME_SETTINGS_TAB,
    SHEET_DRAWER,
    SHEET_CONTACTS,
    SHEET_CHAT_QUICK_ACTIONS,
    SHEET_COMPOSE_NEW_CHAT,
    DIALOG_STORY_VIEWER,

    // Chat & Secret
    CHAT_RICH,
    CHAT_SEARCH_TYPING,
    CHAT_MULTI_SELECT,
    CHAT_EMOJI_RECORDING,
    CHAT_EMPTY,
    CHAT_SECRET_ACTIVE,
    SHEET_MESSAGE_CONTEXT,
    SHEET_ATTACHMENTS,
    DIALOG_CREATE_POLL,
    SHEET_FORWARD_MESSAGE,
    SHEET_CHAT_INFO,
    SHEET_SECRET_KEY_IDENTICON,
    SHEET_SELF_DESTRUCT_TIMER,
    SHEET_NEW_SECRET_CHAT,

    // Media & Lock
    MEDIA_VIEWER,
    PASSCODE_UNLOCK,
    PASSCODE_CREATE,

    // Settings
    SETTINGS_SCREEN,
    SHEET_EDIT_PROFILE,
    SHEET_APPEARANCE,
    SHEET_NOTIFICATIONS,
    SHEET_PRIVACY,
    SHEET_DATA_STORAGE,

    // Updater
    UPDATER_HOME_BANNER,
    UPDATER_CHECKING,
    UPDATER_AVAILABLE,
    UPDATER_DOWNLOADING,
    UPDATER_READY_TO_INSTALL,
    UPDATER_NEEDS_PERMISSION,
    UPDATER_UP_TO_DATE,
    UPDATER_NO_RELEASE,
    UPDATER_ERROR
}

private data class GalleryEntry(
    val id: PreviewEntryId,
    val category: GalleryCategory,
    val kind: PreviewKind,
    val title: String,
    val subtitle: String
)

private val GALLERY_ENTRIES = listOf(
    // 1. Login
    GalleryEntry(
        PreviewEntryId.LOGIN_PHONE_READY,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • Phone Input (Connected)",
        "TDLib ready with country code and formatted number"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_PHONE_MISSING_API,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • Missing API Credentials + Error",
        "Shows Connect Telegram API prompt and error banner"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_QR,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • QR Code Sign-In",
        "QR card with live expiry countdown"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_OTP_TIMER,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • OTP Code (Timer Active)",
        "Telegram app code delivery with resend countdown"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_OTP_ERROR,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • OTP Code (Error + Resend Ready)",
        "SMS delivery error state with resend button active"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_2FA_PASSWORD,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • Two-Step Verification",
        "Password input with hint and recovery email"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_2FA_ERROR,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • 2FA Incorrect Password",
        "Shows 2FA error feedback card"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_REGISTRATION,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • New Account Profile Setup",
        "First/last name inputs and avatar color picker"
    ),
    GalleryEntry(
        PreviewEntryId.LOGIN_AUTHENTICATED,
        GalleryCategory.LOGIN,
        PreviewKind.FULL_SCREEN,
        "Login • Authenticated Success",
        "Signed-in confirmation card"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_COUNTRY_PICKER,
        GalleryCategory.LOGIN,
        PreviewKind.SHEET,
        "Country Picker Sheet",
        "Searchable list of country dial codes"
    ),
    GalleryEntry(
        PreviewEntryId.DIALOG_API_SETUP,
        GalleryCategory.LOGIN,
        PreviewKind.DIALOG,
        "Connect Telegram API Dialog",
        "Local api_id and api_hash configuration dialog"
    ),

    // 2. Home & Drawer
    GalleryEntry(
        PreviewEntryId.HOME_POPULATED_BANNER,
        GalleryCategory.HOME,
        PreviewKind.FULL_SCREEN,
        "Home • Populated + Update Banner",
        "Stories, folder badges, pinned/secret/group/channel/bot chats"
    ),
    GalleryEntry(
        PreviewEntryId.HOME_ARCHIVED_EXPANDED,
        GalleryCategory.HOME,
        PreviewKind.FULL_SCREEN,
        "Home • Archived Chats Expanded",
        "Archived expandable card open with muted/old threads"
    ),
    GalleryEntry(
        PreviewEntryId.HOME_SEARCH_FILTERED,
        GalleryCategory.HOME,
        PreviewKind.FULL_SCREEN,
        "Home • Search Query Active",
        "Docked search bar filtering chats in real time"
    ),
    GalleryEntry(
        PreviewEntryId.HOME_EMPTY,
        GalleryCategory.HOME,
        PreviewKind.FULL_SCREEN,
        "Home • Empty Results State",
        "Empty state card when no chats match filter/search"
    ),
    GalleryEntry(
        PreviewEntryId.HOME_SETTINGS_TAB,
        GalleryCategory.HOME,
        PreviewKind.FULL_SCREEN,
        "Home • Embedded Settings Tab",
        "Home bottom navigation switched to Settings"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_DRAWER,
        GalleryCategory.HOME,
        PreviewKind.SHEET,
        "Navigation Drawer Sheet",
        "Profile header, dark mode button, and drawer shortcuts"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_CONTACTS,
        GalleryCategory.HOME,
        PreviewKind.SHEET,
        "Contacts Drawer Sheet",
        "Interactive contact list with online indicators"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_CHAT_QUICK_ACTIONS,
        GalleryCategory.HOME,
        PreviewKind.SHEET,
        "Chat Long-Press Quick Actions",
        "Message preview header with Pin, Mute, Read, Archive, Delete"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_COMPOSE_NEW_CHAT,
        GalleryCategory.HOME,
        PreviewKind.SHEET,
        "Compose New Message Sheet",
        "Secret chat shortcut and contact list"
    ),
    GalleryEntry(
        PreviewEntryId.DIALOG_STORY_VIEWER,
        GalleryCategory.HOME,
        PreviewKind.DIALOG,
        "Story Viewer Dialog",
        "Animated gradient story viewer with progress bar"
    ),

    // 3. Chat & Secret
    GalleryEntry(
        PreviewEntryId.CHAT_RICH,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Chat • All Message Types",
        "Replies, reactions, photo, voice waveform, PDF, poll, location"
    ),
    GalleryEntry(
        PreviewEntryId.CHAT_SEARCH_TYPING,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Chat • In-Chat Search & Typing",
        "Search top bar with match navigation and typing indicator"
    ),
    GalleryEntry(
        PreviewEntryId.CHAT_MULTI_SELECT,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Chat • Multi-Select Toolbar",
        "Contextual selection bar with copy/forward/delete actions"
    ),
    GalleryEntry(
        PreviewEntryId.CHAT_EMOJI_RECORDING,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Chat • Emoji Panel & Voice Recording",
        "Expanded emoji/stickers tray and active voice recording pill"
    ),
    GalleryEntry(
        PreviewEntryId.CHAT_EMPTY,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Chat • Empty Conversation",
        "Empty state prompt in a fresh chat"
    ),
    GalleryEntry(
        PreviewEntryId.CHAT_SECRET_ACTIVE,
        GalleryCategory.CHAT,
        PreviewKind.FULL_SCREEN,
        "Secret Chat • Timer & Screen Guard",
        "Emerald header, countdown pills, and screenshot alert banner"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_MESSAGE_CONTEXT,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Message Context Actions Sheet",
        "Quick reaction bar + Reply, Copy, Edit, Pin, Forward, Delete"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_ATTACHMENTS,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Attachment Picker Sheet",
        "Share to chat options (Create Poll)"
    ),
    GalleryEntry(
        PreviewEntryId.DIALOG_CREATE_POLL,
        GalleryCategory.CHAT,
        PreviewKind.DIALOG,
        "Create Poll Dialog",
        "Interactive poll builder with dynamic options"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_FORWARD_MESSAGE,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Forward Message Sheet",
        "Target chat picker list"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_CHAT_INFO,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Chat Profile Info Sheet",
        "Avatar, mute/search actions, shared media counts"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_SECRET_KEY_IDENTICON,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Secret Key Identicon Sheet",
        "16x16 visual E2E key fingerprint and hex breakdown"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_SELF_DESTRUCT_TIMER,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "Self-Destruct Timer Sheet",
        "Timer options from Off to 1 minute"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_NEW_SECRET_CHAT,
        GalleryCategory.CHAT,
        PreviewKind.SHEET,
        "New Secret Chat Contact Picker",
        "E2E feature summary and contact list"
    ),

    // 4. Media & Lock
    GalleryEntry(
        PreviewEntryId.MEDIA_VIEWER,
        GalleryCategory.MEDIA_LOCK,
        PreviewKind.FULL_SCREEN,
        "Media Viewer Gallery",
        "Zoomable horizontal pager with bottom thumbnail strip"
    ),
    GalleryEntry(
        PreviewEntryId.PASSCODE_UNLOCK,
        GalleryCategory.MEDIA_LOCK,
        PreviewKind.FULL_SCREEN,
        "Passcode Lock • Unlock (PIN: 1234)",
        "4-dot PIN keypad with biometric unlock button"
    ),
    GalleryEntry(
        PreviewEntryId.PASSCODE_CREATE,
        GalleryCategory.MEDIA_LOCK,
        PreviewKind.FULL_SCREEN,
        "Passcode Lock • Create New PIN",
        "2-step PIN creation and confirmation flow"
    ),

    // 5. Settings
    GalleryEntry(
        PreviewEntryId.SETTINGS_SCREEN,
        GalleryCategory.SETTINGS,
        PreviewKind.FULL_SCREEN,
        "Settings • Populated Profile",
        "Profile hero card, appearance, storage, and update badge"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_EDIT_PROFILE,
        GalleryCategory.SETTINGS,
        PreviewKind.SHEET,
        "Edit Profile Sheet",
        "Display name, username, bio, and avatar palette"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_APPEARANCE,
        GalleryCategory.SETTINGS,
        PreviewKind.SHEET,
        "Appearance & Chat Style Sheet",
        "Live bubble preview, theme segmented row, font/corner sliders"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_NOTIFICATIONS,
        GalleryCategory.SETTINGS,
        PreviewKind.SHEET,
        "Notifications & Sounds Sheet",
        "Chat alerts, sounds, vibration, and preview switches"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_PRIVACY,
        GalleryCategory.SETTINGS,
        PreviewKind.SHEET,
        "Privacy & Security Sheet",
        "Passcode lock, biometrics, and Change PIN controls"
    ),
    GalleryEntry(
        PreviewEntryId.SHEET_DATA_STORAGE,
        GalleryCategory.SETTINGS,
        PreviewKind.SHEET,
        "Data & Storage Sheet",
        "Device cache breakdown and auto-download switches"
    ),

    // 6. Updater
    GalleryEntry(
        PreviewEntryId.UPDATER_HOME_BANNER,
        GalleryCategory.UPDATER,
        PreviewKind.COMPONENT,
        "Updater • Home Banner Card",
        "Compact top banner shown on Home when update is ready"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_CHECKING,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Checking GitHub",
        "Spinner state while querying latest release"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_AVAILABLE,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Update Available",
        "Markdown release notes, APK size, Download & Skip buttons"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_DOWNLOADING,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Downloading APK (64%)",
        "Linear progress indicator and byte counter"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_READY_TO_INSTALL,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Ready to Install",
        "Verified APK ready with Install Update CTA"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_NEEDS_PERMISSION,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Install Permission Needed",
        "Prompts user to grant unknown sources permission"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_UP_TO_DATE,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Up to Date",
        "Current build matches latest release"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_NO_RELEASE,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • No Release Published",
        "Repository has no published release tags yet"
    ),
    GalleryEntry(
        PreviewEntryId.UPDATER_ERROR,
        GalleryCategory.UPDATER,
        PreviewKind.SHEET,
        "Updater • Network Error",
        "Error card with Retry action"
    )
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PreviewGalleryRoot(
    isDarkTheme: Boolean,
    dynamicColor: Boolean,
    onToggleDarkTheme: () -> Unit,
    onToggleDynamicColor: () -> Unit
) {
    var selectedCategory by remember { mutableStateOf(GalleryCategory.ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeFullScreenId by remember { mutableStateOf<PreviewEntryId?>(null) }
    var activeOverlayId by remember { mutableStateOf<PreviewEntryId?>(null) }

    val filteredEntries = remember(selectedCategory, searchQuery) {
        val q = searchQuery.trim().lowercase()
        GALLERY_ENTRIES.filter { entry ->
            val categoryMatch = selectedCategory == GalleryCategory.ALL || entry.category == selectedCategory
            val queryMatch = q.isEmpty() ||
                entry.title.lowercase().contains(q) ||
                entry.subtitle.lowercase().contains(q) ||
                entry.category.label.lowercase().contains(q)
            categoryMatch && queryMatch
        }
    }

    if (activeFullScreenId != null) {
        BackHandler { activeFullScreenId = null }

        Box(modifier = Modifier.fillMaxSize()) {
            InteractiveFullScreenHost(
                entryId = activeFullScreenId!!,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                onClose = { activeFullScreenId = null }
            )

            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable { activeFullScreenId = null },
                shape = RoundedCornerShape(50),
                color = MaterialTheme.colorScheme.inverseSurface.copy(alpha = 0.88f),
                contentColor = MaterialTheme.colorScheme.inverseOnSurface,
                shadowElevation = 6.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = "Back to gallery",
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Gallery",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    } else {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                TopAppBar(
                    title = {
                        Column {
                            Text(
                                text = "Lavishly Previews",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${GALLERY_ENTRIES.size} screens, sheets & states",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    },
                    actions = {
                        IconButton(onClick = onToggleDynamicColor) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Toggle dynamic color",
                                tint = if (dynamicColor) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                        IconButton(onClick = onToggleDarkTheme) {
                            Icon(
                                imageVector = if (isDarkTheme) Icons.Rounded.LightMode else Icons.Rounded.DarkMode,
                                contentDescription = "Toggle light/dark theme"
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    placeholder = { Text("Search screens, sheets, or states...") },
                    leadingIcon = {
                        Icon(imageVector = Icons.Rounded.Search, contentDescription = null)
                    },
                    trailingIcon = {
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(imageVector = Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(18.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    )
                )

                Spacer(modifier = Modifier.height(10.dp))

                LazyRow(
                    contentPadding = PaddingValues(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(GalleryCategory.entries, key = { it.name }) { category ->
                        FilterChip(
                            selected = selectedCategory == category,
                            onClick = { selectedCategory = category },
                            label = { Text(category.label) },
                            shape = RoundedCornerShape(14.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filteredEntries, key = { it.id.name }) { entry ->
                        GalleryEntryCard(
                            entry = entry,
                            onClick = {
                                if (entry.kind == PreviewKind.FULL_SCREEN) {
                                    activeFullScreenId = entry.id
                                } else {
                                    activeOverlayId = entry.id
                                }
                            }
                        )
                    }
                }
            }
        }
    }

    activeOverlayId?.let { overlayId ->
        InteractiveOverlayHost(
            entryId = overlayId,
            isDarkTheme = isDarkTheme,
            onToggleDarkTheme = onToggleDarkTheme,
            onDismiss = { activeOverlayId = null }
        )
    }
}

@Composable
private fun GalleryEntryCard(
    entry: GalleryEntry,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = entry.kind.label,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = entry.category.label,
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = entry.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = entry.subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun InteractiveFullScreenHost(
    entryId: PreviewEntryId,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onClose: () -> Unit
) {
    when (entryId) {
        PreviewEntryId.LOGIN_PHONE_READY,
        PreviewEntryId.LOGIN_PHONE_MISSING_API,
        PreviewEntryId.LOGIN_QR,
        PreviewEntryId.LOGIN_OTP_TIMER,
        PreviewEntryId.LOGIN_OTP_ERROR,
        PreviewEntryId.LOGIN_2FA_PASSWORD,
        PreviewEntryId.LOGIN_2FA_ERROR,
        PreviewEntryId.LOGIN_REGISTRATION,
        PreviewEntryId.LOGIN_AUTHENTICATED -> {
            val initial = remember(entryId) {
                when (entryId) {
                    PreviewEntryId.LOGIN_PHONE_READY -> PreviewDemoData.loginPhoneReady
                    PreviewEntryId.LOGIN_PHONE_MISSING_API -> PreviewDemoData.loginPhoneMissingApiWithError
                    PreviewEntryId.LOGIN_QR -> PreviewDemoData.loginQrWaiting
                    PreviewEntryId.LOGIN_OTP_TIMER -> PreviewDemoData.loginOtpActive
                    PreviewEntryId.LOGIN_OTP_ERROR -> PreviewDemoData.loginOtpErrorResendReady
                    PreviewEntryId.LOGIN_2FA_PASSWORD -> PreviewDemoData.loginTwoFactorPassword
                    PreviewEntryId.LOGIN_2FA_ERROR -> PreviewDemoData.loginTwoFactorError
                    PreviewEntryId.LOGIN_REGISTRATION -> PreviewDemoData.loginRegistration
                    PreviewEntryId.LOGIN_AUTHENTICATED -> PreviewDemoData.loginAuthenticated
                    else -> PreviewDemoData.loginPhoneReady
                }
            }
            var state by remember(entryId) { mutableStateOf(initial) }

            LoginScreen(
                uiState = state,
                onPhoneNumberChange = { state = state.copy(phoneNumber = it, errorMessage = null) },
                onOpenCountryPicker = { state = state.copy(isCountrySheetVisible = true) },
                onDismissCountryPicker = { state = state.copy(isCountrySheetVisible = false) },
                onCountrySearchQueryChange = { q ->
                    val filtered = if (q.isBlank()) CountryCodes.all else CountryCodes.all.filter {
                        it.name.contains(q, ignoreCase = true) || it.dialCode.contains(q)
                    }
                    state = state.copy(countrySearchQuery = q, filteredCountries = filtered)
                },
                onCountrySelected = {
                    state = state.copy(selectedCountry = it, isCountrySheetVisible = false)
                },
                onSubmitPhone = {},
                onSwitchToQr = {},
                onRefreshQr = {},
                onSwitchToPhone = onClose,
                onOtpCodeChange = { state = state.copy(otpCode = it, errorMessage = null) },
                onSubmitOtp = {},
                onResendOtp = {},
                onPasswordChange = { state = state.copy(password = it, errorMessage = null) },
                onTogglePasswordVisibility = {
                    state = state.copy(isPasswordVisible = !state.isPasswordVisible)
                },
                onSubmitPassword = {},
                onFirstNameChange = { state = state.copy(firstName = it) },
                onLastNameChange = { state = state.copy(lastName = it) },
                onAvatarColorSelect = { state = state.copy(selectedAvatarColorHex = it) },
                onCompleteRegistration = {},
                onSignOut = onClose,
                onProceedToChats = onClose,
                onOpenApiSetup = { state = state.copy(isApiSetupDialogOpen = true) },
                onDismissApiSetup = { state = state.copy(isApiSetupDialogOpen = false) },
                onApiIdChange = { state = state.copy(apiIdInput = it) },
                onApiHashChange = { state = state.copy(apiHashInput = it) },
                onSaveApiCredentials = {
                    state = state.copy(
                        hasTelegramCredentials = true,
                        isApiSetupDialogOpen = false,
                        errorMessage = null
                    )
                }
            )
        }

        PreviewEntryId.HOME_POPULATED_BANNER,
        PreviewEntryId.HOME_ARCHIVED_EXPANDED,
        PreviewEntryId.HOME_SEARCH_FILTERED,
        PreviewEntryId.HOME_EMPTY,
        PreviewEntryId.HOME_SETTINGS_TAB -> {
            val initial = remember(entryId) {
                when (entryId) {
                    PreviewEntryId.HOME_POPULATED_BANNER -> PreviewDemoData.homePopulated
                    PreviewEntryId.HOME_ARCHIVED_EXPANDED -> PreviewDemoData.homeArchivedExpanded
                    PreviewEntryId.HOME_SEARCH_FILTERED -> PreviewDemoData.homeSearchFiltered
                    PreviewEntryId.HOME_EMPTY -> PreviewDemoData.homeEmpty
                    PreviewEntryId.HOME_SETTINGS_TAB -> PreviewDemoData.homePopulated.copy(
                        selectedTab = HomeTab.SETTINGS
                    )
                    else -> PreviewDemoData.homePopulated
                }
            }
            var homeState by remember(entryId) { mutableStateOf(initial) }
            var showBanner by remember(entryId) {
                mutableStateOf(entryId == PreviewEntryId.HOME_POPULATED_BANNER)
            }
            var settingsState by remember(entryId) {
                mutableStateOf(PreviewDemoData.settingsStatePopulated)
            }

            HomeScreen(
                uiState = homeState,
                userDisplayName = PreviewDemoData.USER_NAME,
                userPhoneNumber = PreviewDemoData.USER_PHONE,
                userAvatarColorHex = PreviewDemoData.USER_COLOR,
                isDarkTheme = isDarkTheme,
                onToggleDarkTheme = onToggleDarkTheme,
                onTabSelected = { homeState = homeState.copy(selectedTab = it) },
                onSearchQueryChange = { q ->
                    val filtered = PreviewDemoData.activeChats.filter {
                        q.isBlank() || it.title.contains(q, ignoreCase = true) ||
                            it.lastMessage.contains(q, ignoreCase = true)
                    }
                    homeState = homeState.copy(searchQuery = q, visibleChats = filtered)
                },
                onFolderSelected = { folder ->
                    val filtered = when (folder) {
                        ChatFolder.ALL -> PreviewDemoData.activeChats
                        ChatFolder.UNREAD -> PreviewDemoData.activeChats.filter { it.unreadCount > 0 }
                        ChatFolder.PERSONAL -> PreviewDemoData.activeChats.filter {
                            it.chatType.name in setOf("PRIVATE", "SECRET", "SAVED_MESSAGES")
                        }
                        ChatFolder.GROUPS -> PreviewDemoData.activeChats.filter { it.chatType.name == "GROUP" }
                        ChatFolder.CHANNELS -> PreviewDemoData.activeChats.filter { it.chatType.name == "CHANNEL" }
                        ChatFolder.BOTS -> PreviewDemoData.activeChats.filter { it.chatType.name == "BOT" }
                    }
                    homeState = homeState.copy(selectedFolder = folder, visibleChats = filtered)
                },
                onToggleArchived = {
                    homeState = homeState.copy(isArchivedExpanded = !homeState.isArchivedExpanded)
                },
                onStoryClick = { homeState = homeState.copy(activeStory = it) },
                onDismissStory = { homeState = homeState.copy(activeStory = null) },
                onNextStory = {
                    val currentIdx = homeState.stories.indexOfFirst { it.id == homeState.activeStory?.id }
                    val next = homeState.stories.getOrNull(currentIdx + 1)
                    homeState = homeState.copy(activeStory = next)
                },
                onStoryReact = {
                    homeState = homeState.copy(
                        activeStory = null,
                        statusBannerMessage = "Sent heart reaction"
                    )
                },
                onChatClick = { chat ->
                    homeState = homeState.copy(statusBannerMessage = "Tapped chat: ${chat.title}")
                },
                onChatLongPress = { homeState = homeState.copy(longPressedChat = it) },
                onDismissChatActions = { homeState = homeState.copy(longPressedChat = null) },
                onTogglePin = { homeState = homeState.copy(longPressedChat = null) },
                onToggleMute = { homeState = homeState.copy(longPressedChat = null) },
                onToggleRead = { homeState = homeState.copy(longPressedChat = null) },
                onToggleArchive = { homeState = homeState.copy(longPressedChat = null) },
                onDeleteChat = { homeState = homeState.copy(longPressedChat = null) },
                onOpenCompose = { homeState = homeState.copy(isComposeSheetOpen = true) },
                onDismissCompose = { homeState = homeState.copy(isComposeSheetOpen = false) },
                onSelectContact = { homeState = homeState.copy(isComposeSheetOpen = false) },
                onSelectSecretContact = { homeState = homeState.copy(activeDrawerDestination = null) },
                onOpenSavedMessages = {
                    homeState = homeState.copy(statusBannerMessage = "Opened Saved Messages")
                },
                onOpenDrawerDestination = { homeState = homeState.copy(activeDrawerDestination = it) },
                onDismissDrawerDestination = { homeState = homeState.copy(activeDrawerDestination = null) },
                onStatusMessageShown = { homeState = homeState.copy(statusBannerMessage = null) },
                onSignOut = onClose,
                availableUpdate = if (showBanner) PreviewDemoData.sampleRelease else null,
                onOpenUpdater = {
                    homeState = homeState.copy(statusBannerMessage = "Open Updater sheet from Updater section")
                },
                onDismissUpdateBanner = { showBanner = false },
                settingsContent = {
                    SettingsScreen(
                        uiState = settingsState,
                        isDarkTheme = isDarkTheme,
                        updaterUiState = PreviewDemoData.updaterAvailable,
                        onEditProfileClick = {
                            homeState = homeState.copy(statusBannerMessage = "Edit Profile tapped")
                        },
                        onAppearanceClick = {
                            homeState = homeState.copy(statusBannerMessage = "Appearance tapped")
                        },
                        onNotificationsClick = {
                            homeState = homeState.copy(statusBannerMessage = "Notifications tapped")
                        },
                        onPrivacyClick = {
                            homeState = homeState.copy(statusBannerMessage = "Privacy tapped")
                        },
                        onStorageClick = {
                            homeState = homeState.copy(statusBannerMessage = "Storage tapped")
                        },
                        onToggleDarkThemeQuick = onToggleDarkTheme,
                        onToggleDynamicColorQuick = {
                            val current = settingsState.settings.appearance
                            settingsState = settingsState.copy(
                                settings = settingsState.settings.copy(
                                    appearance = current.copy(dynamicColor = !current.dynamicColor)
                                )
                            )
                        },
                        onSavedMessagesClick = {},
                        onFoldersInfoClick = {},
                        onAboutClick = {},
                        onSignOut = onClose
                    )
                }
            )
        }

        PreviewEntryId.CHAT_RICH,
        PreviewEntryId.CHAT_SEARCH_TYPING,
        PreviewEntryId.CHAT_MULTI_SELECT,
        PreviewEntryId.CHAT_EMOJI_RECORDING,
        PreviewEntryId.CHAT_EMPTY,
        PreviewEntryId.CHAT_SECRET_ACTIVE -> {
            val initial = remember(entryId) {
                when (entryId) {
                    PreviewEntryId.CHAT_RICH -> PreviewDemoData.chatDetailRich
                    PreviewEntryId.CHAT_SEARCH_TYPING -> PreviewDemoData.chatDetailTypingAndSearch
                    PreviewEntryId.CHAT_MULTI_SELECT -> PreviewDemoData.chatDetailMultiSelect
                    PreviewEntryId.CHAT_EMOJI_RECORDING -> PreviewDemoData.chatDetailEmojiAndRecording
                    PreviewEntryId.CHAT_EMPTY -> PreviewDemoData.chatDetailEmpty
                    PreviewEntryId.CHAT_SECRET_ACTIVE -> PreviewDemoData.chatDetailSecret
                    else -> PreviewDemoData.chatDetailRich
                }
            }
            var chatState by remember(entryId) { mutableStateOf(initial) }
            val activeChat = chatState.chat ?: PreviewDemoData.mayaChat

            ChatDetailScreen(
                uiState = chatState,
                chat = activeChat,
                forwardTargets = PreviewDemoData.activeChats.filter { it.id != activeChat.id },
                onBack = onClose,
                onDraftChange = { chatState = chatState.copy(draftText = it) },
                onToggleEmojiPanel = {
                    chatState = chatState.copy(isEmojiPanelOpen = !chatState.isEmojiPanelOpen)
                },
                onOpenAttachments = { chatState = chatState.copy(isAttachmentSheetOpen = true) },
                onDismissAttachments = { chatState = chatState.copy(isAttachmentSheetOpen = false) },
                onSendText = {
                    val trimmed = chatState.draftText.trim()
                    if (trimmed.isNotEmpty()) {
                        val nextMsg = ChatMessage(
                            id = "demo_${System.currentTimeMillis()}",
                            chatId = activeChat.id,
                            senderName = "You",
                            senderColorHex = PreviewDemoData.USER_COLOR,
                            isFromMe = true,
                            timestamp = "Now",
                            dateGroup = "Today",
                            content = MessageContent.Text(trimmed)
                        )
                        chatState = chatState.copy(
                            messages = chatState.messages + nextMsg,
                            draftText = "",
                            replyingTo = null,
                            editingMessage = null
                        )
                    }
                },
                onSendSilent = {},
                onStartRecording = { chatState = chatState.copy(isRecordingVoice = true, recordingSeconds = 1) },
                onCancelRecording = { chatState = chatState.copy(isRecordingVoice = false, recordingSeconds = 0) },
                onSendRecording = { chatState = chatState.copy(isRecordingVoice = false, recordingSeconds = 0) },
                onClearReplyOrEdit = { chatState = chatState.copy(replyingTo = null, editingMessage = null) },
                onAppendEmoji = { emoji -> chatState = chatState.copy(draftText = chatState.draftText + emoji) },
                onSendSticker = { emoji, label ->
                    val nextMsg = ChatMessage(
                        id = "sticker_${System.currentTimeMillis()}",
                        chatId = activeChat.id,
                        senderName = "You",
                        senderColorHex = PreviewDemoData.USER_COLOR,
                        isFromMe = true,
                        timestamp = "Now",
                        dateGroup = "Today",
                        content = MessageContent.Text("$emoji $label")
                    )
                    chatState = chatState.copy(messages = chatState.messages + nextMsg)
                },
                onOpenPollCreator = {
                    chatState = chatState.copy(isAttachmentSheetOpen = false, isPollCreatorOpen = true)
                },
                onDismissPollCreator = { chatState = chatState.copy(isPollCreatorOpen = false) },
                onCreatePoll = { question, options, anonymous ->
                    val pollMsg = ChatMessage(
                        id = "poll_${System.currentTimeMillis()}",
                        chatId = activeChat.id,
                        senderName = "You",
                        senderColorHex = PreviewDemoData.USER_COLOR,
                        isFromMe = true,
                        timestamp = "Now",
                        dateGroup = "Today",
                        content = MessageContent.Poll(
                            question = question,
                            options = options.filter { it.isNotBlank() }.mapIndexed { idx, text ->
                                PollOption("opt_$idx", text, 0)
                            },
                            isAnonymous = anonymous
                        )
                    )
                    chatState = chatState.copy(
                        messages = chatState.messages + pollMsg,
                        isPollCreatorOpen = false
                    )
                },
                onMessageClick = { msg ->
                    if (chatState.isMultiSelectMode) {
                        val next = chatState.selectedMessageIds.toMutableSet()
                        if (!next.add(msg.id)) next.remove(msg.id)
                        chatState = chatState.copy(selectedMessageIds = next)
                    } else {
                        chatState = chatState.copy(contextMenuMessage = msg)
                    }
                },
                onMessageLongPress = { msg -> chatState = chatState.copy(contextMenuMessage = msg) },
                onDismissContextMenu = { chatState = chatState.copy(contextMenuMessage = null) },
                onSwipeToReply = { msg -> chatState = chatState.copy(replyingTo = msg) },
                onReplyToMessage = { msg ->
                    chatState = chatState.copy(replyingTo = msg, contextMenuMessage = null)
                },
                onEditMessage = { msg ->
                    val text = (msg.content as? MessageContent.Text)?.text.orEmpty()
                    chatState = chatState.copy(editingMessage = msg, draftText = text, contextMenuMessage = null)
                },
                onReact = { _, _ -> chatState = chatState.copy(contextMenuMessage = null) },
                onPinToggle = { chatState = chatState.copy(contextMenuMessage = null) },
                onVotePoll = { messageId, optionId ->
                    chatState = chatState.copy(
                        messages = chatState.messages.map { msg ->
                            val poll = msg.content as? MessageContent.Poll
                            if (msg.id == messageId && poll != null) {
                                msg.copy(content = poll.copy(selectedOptionId = optionId))
                            } else msg
                        }
                    )
                },
                onToggleVoicePlay = { msg ->
                    val nextId = if (chatState.playingVoiceMessageId == msg.id) null else msg.id
                    chatState = chatState.copy(playingVoiceMessageId = nextId, playingVoiceProgress = 0.5f)
                },
                onDeleteSingle = { id ->
                    chatState = chatState.copy(
                        messages = chatState.messages.filterNot { it.id == id },
                        contextMenuMessage = null
                    )
                },
                onSelectMessage = { msg ->
                    chatState = chatState.copy(
                        selectedMessageIds = chatState.selectedMessageIds + msg.id,
                        contextMenuMessage = null
                    )
                },
                onClearSelection = { chatState = chatState.copy(selectedMessageIds = emptySet()) },
                onDeleteSelected = {
                    val toDelete = chatState.selectedMessageIds
                    chatState = chatState.copy(
                        messages = chatState.messages.filterNot { it.id in toDelete },
                        selectedMessageIds = emptySet()
                    )
                },
                onOpenForward = { msg ->
                    chatState = chatState.copy(forwardingMessage = msg, contextMenuMessage = null)
                },
                onDismissForward = { chatState = chatState.copy(forwardingMessage = null) },
                onForwardToTarget = { target ->
                    chatState = chatState.copy(
                        forwardingMessage = null,
                        snackbarMessage = "Forwarded to ${target.title}"
                    )
                },
                onOpenSearch = { chatState = chatState.copy(isSearchOpen = true) },
                onCloseSearch = { chatState = chatState.copy(isSearchOpen = false, searchQuery = "") },
                onSearchQueryChange = { q -> chatState = chatState.copy(searchQuery = q) },
                onPrevSearchMatch = {},
                onNextSearchMatch = {},
                onOpenChatInfo = { chatState = chatState.copy(isChatInfoOpen = true) },
                onCloseChatInfo = { chatState = chatState.copy(isChatInfoOpen = false) },
                onToggleMute = {
                    chatState = chatState.copy(chat = activeChat.copy(isMuted = !activeChat.isMuted))
                },
                onClearHistory = { chatState = chatState.copy(messages = emptyList()) },
                onHighlightMessage = { chatState = chatState.copy(highlightedMessageId = it) },
                onOpenMediaViewer = { chatState = chatState.copy(viewingMediaMessageId = it) },
                onCloseMediaViewer = { chatState = chatState.copy(viewingMediaMessageId = null) },
                onOpenSelfDestructPicker = { chatState = chatState.copy(isSelfDestructPickerOpen = true) },
                onDismissSelfDestructPicker = { chatState = chatState.copy(isSelfDestructPickerOpen = false) },
                onSelectSelfDestructTimer = { sec ->
                    chatState = chatState.copy(
                        chat = activeChat.copy(selfDestructSeconds = sec),
                        isSelfDestructPickerOpen = false
                    )
                },
                onOpenEncryptionKeySheet = { chatState = chatState.copy(isEncryptionKeySheetOpen = true) },
                onDismissEncryptionKeySheet = { chatState = chatState.copy(isEncryptionKeySheetOpen = false) },
                onDismissScreenshotAlert = { chatState = chatState.copy(screenshotAlertBanner = null) },
                onShowSnackbar = { chatState = chatState.copy(snackbarMessage = it) },
                onClearSnackbar = { chatState = chatState.copy(snackbarMessage = null) }
            )
        }

        PreviewEntryId.MEDIA_VIEWER -> {
            MediaViewerScreen(
                items = PreviewDemoData.mediaGalleryItems,
                initialIndex = 0,
                onClose = onClose,
                onForwardMessage = {}
            )
        }

        PreviewEntryId.PASSCODE_UNLOCK -> {
            PasscodeLockScreen(
                mode = PasscodeMode.UNLOCK,
                expectedPin = "1234",
                biometricEnabled = true,
                onUnlocked = onClose,
                onSignOut = onClose
            )
        }

        PreviewEntryId.PASSCODE_CREATE -> {
            PasscodeLockScreen(
                mode = PasscodeMode.CREATE,
                expectedPin = "",
                biometricEnabled = false,
                onPinCreated = { onClose() },
                onCancelSetup = onClose
            )
        }

        PreviewEntryId.SETTINGS_SCREEN -> {
            var settingsState by remember { mutableStateOf(PreviewDemoData.settingsStatePopulated) }
            SettingsScreen(
                uiState = settingsState,
                isDarkTheme = isDarkTheme,
                updaterUiState = PreviewDemoData.updaterAvailable,
                onEditProfileClick = {},
                onAppearanceClick = {},
                onNotificationsClick = {},
                onPrivacyClick = {},
                onStorageClick = {},
                onToggleDarkThemeQuick = onToggleDarkTheme,
                onToggleDynamicColorQuick = {
                    val cur = settingsState.settings.appearance
                    settingsState = settingsState.copy(
                        settings = settingsState.settings.copy(
                            appearance = cur.copy(dynamicColor = !cur.dynamicColor)
                        )
                    )
                },
                onSavedMessagesClick = {},
                onFoldersInfoClick = {},
                onAboutClick = {},
                onSignOut = onClose
            )
        }

        else -> onClose()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InteractiveOverlayHost(
    entryId: PreviewEntryId,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    onDismiss: () -> Unit
) {
    when (entryId) {
        PreviewEntryId.SHEET_COUNTRY_PICKER -> {
            var query by remember { mutableStateOf("") }
            var selected by remember { mutableStateOf(CountryCodes.all[1]) }
            val filtered = remember(query) {
                if (query.isBlank()) CountryCodes.all else CountryCodes.all.filter {
                    it.name.contains(query, ignoreCase = true) || it.dialCode.contains(query)
                }
            }
            CountryPickerBottomSheet(
                countries = filtered,
                selectedCountry = selected,
                searchQuery = query,
                onSearchQueryChange = { query = it },
                onCountrySelected = {
                    selected = it
                    onDismiss()
                },
                onDismiss = onDismiss
            )
        }

        PreviewEntryId.DIALOG_API_SETUP -> {
            var apiId by remember { mutableStateOf("1234567") }
            var apiHash by remember { mutableStateOf("0123456789abcdef0123456789abcdef") }
            ApiCredentialsDialog(
                apiIdInput = apiId,
                apiHashInput = apiHash,
                apiSetupError = null,
                onApiIdChange = { apiId = it },
                onApiHashChange = { apiHash = it },
                onSave = onDismiss,
                onDismiss = onDismiss
            )
        }

        PreviewEntryId.SHEET_DRAWER -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
                LavishlyDrawerSheet(
                    userDisplayName = PreviewDemoData.USER_NAME,
                    userPhoneNumber = PreviewDemoData.USER_PHONE,
                    userInitials = "SD",
                    userAvatarColorHex = PreviewDemoData.USER_COLOR,
                    isDarkTheme = isDarkTheme,
                    archivedCount = PreviewDemoData.archivedChats.size,
                    onToggleDarkTheme = onToggleDarkTheme,
                    onNewSecretChat = onDismiss,
                    onContacts = onDismiss,
                    onSavedMessages = onDismiss,
                    onArchivedChats = onDismiss,
                    onSettings = onDismiss,
                    onSignOut = onDismiss
                )
            }
        }

        PreviewEntryId.SHEET_CONTACTS -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
                DrawerDestinationSheetContent(
                    destination = DrawerDestination.CONTACTS,
                    contacts = PreviewDemoData.contacts,
                    onSelectContact = { onDismiss() },
                    onSelectSecretContact = { onDismiss() }
                )
            }
        }

        PreviewEntryId.SHEET_CHAT_QUICK_ACTIONS -> {
            var chat by remember { mutableStateOf(PreviewDemoData.mayaChat) }
            ChatQuickActionsSheet(
                chat = chat,
                onDismiss = onDismiss,
                onTogglePin = { chat = chat.copy(isPinned = !chat.isPinned) },
                onToggleMute = { chat = chat.copy(isMuted = !chat.isMuted) },
                onToggleRead = { chat = chat.copy(unreadCount = if (chat.unreadCount > 0) 0 else 3) },
                onToggleArchive = { chat = chat.copy(isArchived = !chat.isArchived) },
                onDelete = onDismiss
            )
        }

        PreviewEntryId.SHEET_COMPOSE_NEW_CHAT -> {
            ComposeNewChatSheet(
                contacts = PreviewDemoData.contacts,
                onDismiss = onDismiss,
                onNewSecretChatClick = onDismiss,
                onContactSelected = { onDismiss() }
            )
        }

        PreviewEntryId.DIALOG_STORY_VIEWER -> {
            var idx by remember { mutableStateOf(1) }
            val story = PreviewDemoData.stories[idx % PreviewDemoData.stories.size]
            StoryViewerDialog(
                story = story,
                onDismiss = onDismiss,
                onNextStory = { idx++ },
                onReactionClick = onDismiss
            )
        }

        PreviewEntryId.SHEET_MESSAGE_CONTEXT -> {
            MessageContextActionsSheet(
                message = PreviewDemoData.standardMessages[1],
                allowForward = true,
                onDismiss = onDismiss,
                onReact = { onDismiss() },
                onReply = onDismiss,
                onCopy = onDismiss,
                onEdit = onDismiss,
                onPinToggle = onDismiss,
                onForward = onDismiss,
                onSelect = onDismiss,
                onDelete = onDismiss
            )
        }

        PreviewEntryId.SHEET_ATTACHMENTS -> {
            AttachmentPickerSheet(
                onDismiss = onDismiss,
                onOpenPollCreator = onDismiss
            )
        }

        PreviewEntryId.DIALOG_CREATE_POLL -> {
            CreatePollDialog(
                onDismiss = onDismiss,
                onCreatePoll = { _, _, _ -> onDismiss() }
            )
        }

        PreviewEntryId.SHEET_FORWARD_MESSAGE -> {
            ForwardMessageSheet(
                targets = PreviewDemoData.activeChats,
                onDismiss = onDismiss,
                onSelectTarget = { onDismiss() }
            )
        }

        PreviewEntryId.SHEET_CHAT_INFO -> {
            var chat by remember { mutableStateOf(PreviewDemoData.mayaChat) }
            ChatProfileInfoSheet(
                chat = chat,
                messages = PreviewDemoData.standardMessages,
                onDismiss = onDismiss,
                onToggleMute = { chat = chat.copy(isMuted = !chat.isMuted) },
                onOpenSearch = onDismiss,
                onOpenMediaGallery = onDismiss
            )
        }

        PreviewEntryId.SHEET_SECRET_KEY_IDENTICON -> {
            EncryptionKeyIdenticonSheet(
                peerName = PreviewDemoData.secretChat.title,
                keyHex = PreviewDemoData.SAMPLE_KEY_HEX,
                onDismiss = onDismiss
            )
        }

        PreviewEntryId.SHEET_SELF_DESTRUCT_TIMER -> {
            var timer by remember { mutableStateOf(15) }
            SelfDestructTimerSheet(
                currentSeconds = timer,
                onSelectTimer = { timer = it },
                onDismiss = onDismiss
            )
        }

        PreviewEntryId.SHEET_NEW_SECRET_CHAT -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
                SecretChatContactPickerContent(
                    contacts = PreviewDemoData.contacts,
                    onSelectContact = { onDismiss() }
                )
            }
        }

        PreviewEntryId.SHEET_EDIT_PROFILE -> {
            EditProfileSheet(
                profile = PreviewDemoData.settingsStatePopulated.settings.profile,
                onDismiss = onDismiss,
                onSave = { _, _, _, _ -> onDismiss() }
            )
        }

        PreviewEntryId.SHEET_APPEARANCE -> {
            var appearance by remember {
                mutableStateOf(
                    PreviewDemoData.settingsStatePopulated.settings.appearance.copy(
                        themeMode = if (isDarkTheme) ThemeMode.DARK else ThemeMode.LIGHT
                    )
                )
            }
            AppearanceSettingsSheet(
                appearance = appearance,
                onDismiss = onDismiss,
                onThemeModeChange = { mode ->
                    appearance = appearance.copy(themeMode = mode)
                    if ((mode == ThemeMode.DARK && !isDarkTheme) ||
                        (mode == ThemeMode.LIGHT && isDarkTheme)
                    ) {
                        onToggleDarkTheme()
                    }
                },
                onDynamicColorChange = { appearance = appearance.copy(dynamicColor = it) },
                onFontSizeChange = { appearance = appearance.copy(messageFontSizeSp = it) },
                onCornerRadiusChange = { appearance = appearance.copy(bubbleCornerRadiusDp = it) },
                isDarkTheme = isDarkTheme,
                onSelectChatColorConcept = { concept, applyDefaultStyle ->
                    appearance = if (applyDefaultStyle) {
                        val cfg = concept.defaultConfig
                        appearance.copy(
                            chatColorConcept = concept,
                            bubbleStyle = cfg.bubbleStyle,
                            bubbleFillMode = cfg.bubbleFill,
                            wallpaperPattern = cfg.wallpaper,
                            chatDensity = cfg.density,
                            hairlineBorders = cfg.hairlineBorders
                        )
                    } else {
                        appearance.copy(chatColorConcept = concept)
                    }
                },
                onApplyThemeAppWideChange = { appearance = appearance.copy(applyThemeAppWide = it) },
                onBubbleStyleChange = { appearance = appearance.copy(bubbleStyle = it) },
                onBubbleFillModeChange = { appearance = appearance.copy(bubbleFillMode = it) },
                onWallpaperPatternChange = { appearance = appearance.copy(wallpaperPattern = it) },
                onChatDensityChange = { appearance = appearance.copy(chatDensity = it) },
                onHairlineBordersChange = { appearance = appearance.copy(hairlineBorders = it) },
                onUseTelegramWallpaperChange = { appearance = appearance.copy(useTelegramWallpaper = it) },
                onAmoledBlackModeChange = { appearance = appearance.copy(amoledBlackMode = it) },
                onBlurEffectsChange = { appearance = appearance.copy(blurEffectsEnabled = it) },
                onNavBarBlurChange = { appearance = appearance.copy(navBarBlurEnabled = it) },
                onFloatingNavBarChange = { appearance = appearance.copy(floatingNavBarEnabled = it) },
                onHapticFeedbackChange = { appearance = appearance.copy(hapticFeedbackEnabled = it) },
                onHapticIntensityChange = { appearance = appearance.copy(hapticIntensity = it) },
                onResetAppearance = {
                    appearance = com.soumit.lavishly.data.settings.AppearancePreferences()
                }
            )
        }

        PreviewEntryId.SHEET_NOTIFICATIONS -> {
            var prefs by remember {
                mutableStateOf(PreviewDemoData.settingsStatePopulated.settings.notifications)
            }
            NotificationsSettingsSheet(
                notifications = prefs,
                onDismiss = onDismiss,
                onPrivateChange = { prefs = prefs.copy(privateChats = it) },
                onGroupsChange = { prefs = prefs.copy(groupChats = it) },
                onChannelsChange = { prefs = prefs.copy(channels = it) },
                onInAppSoundsChange = { prefs = prefs.copy(inAppSounds = it) },
                onVibrateChange = { prefs = prefs.copy(vibrate = it) },
                onPreviewChange = { prefs = prefs.copy(messagePreview = it) }
            )
        }

        PreviewEntryId.SHEET_PRIVACY -> {
            var privacy by remember {
                mutableStateOf(PreviewDemoData.settingsStatePopulated.settings.privacy)
            }
            PrivacySecuritySheet(
                privacy = privacy,
                onDismiss = onDismiss,
                onPasscodeChange = { privacy = privacy.copy(passcodeLockEnabled = it) },
                onChangePasscodeClick = onDismiss,
                onLockAppNowClick = onDismiss,
                onBiometricChange = { privacy = privacy.copy(biometricUnlockEnabled = it) }
            )
        }

        PreviewEntryId.SHEET_DATA_STORAGE -> {
            var storage by remember {
                mutableStateOf(PreviewDemoData.settingsStatePopulated.settings.storage)
            }
            DataStorageSheet(
                storage = storage,
                onDismiss = onDismiss,
                onClearCache = { storage = storage.copy(appCacheBytes = 0L, tdlibMediaBytes = 0L) },
                onAutoMobileChange = { storage = storage.copy(autoDownloadMobile = it) },
                onAutoWifiChange = { storage = storage.copy(autoDownloadWifi = it) },
                onAutoRoamingChange = { storage = storage.copy(autoDownloadRoaming = it) }
            )
        }

        PreviewEntryId.UPDATER_HOME_BANNER -> {
            val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
            ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 28.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Home Update Banner",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                    UpdateAvailableHomeBanner(
                        release = PreviewDemoData.sampleRelease,
                        onOpenUpdater = onDismiss,
                        onDismiss = onDismiss
                    )
                }
            }
        }

        PreviewEntryId.UPDATER_CHECKING,
        PreviewEntryId.UPDATER_AVAILABLE,
        PreviewEntryId.UPDATER_DOWNLOADING,
        PreviewEntryId.UPDATER_READY_TO_INSTALL,
        PreviewEntryId.UPDATER_NEEDS_PERMISSION,
        PreviewEntryId.UPDATER_UP_TO_DATE,
        PreviewEntryId.UPDATER_NO_RELEASE,
        PreviewEntryId.UPDATER_ERROR -> {
            val initial: AppUpdaterUiState = remember(entryId) {
                when (entryId) {
                    PreviewEntryId.UPDATER_CHECKING -> PreviewDemoData.updaterChecking
                    PreviewEntryId.UPDATER_AVAILABLE -> PreviewDemoData.updaterAvailable
                    PreviewEntryId.UPDATER_DOWNLOADING -> PreviewDemoData.updaterDownloading
                    PreviewEntryId.UPDATER_READY_TO_INSTALL -> PreviewDemoData.updaterReadyToInstall
                    PreviewEntryId.UPDATER_NEEDS_PERMISSION -> PreviewDemoData.updaterNeedsPermission
                    PreviewEntryId.UPDATER_UP_TO_DATE -> PreviewDemoData.updaterUpToDate
                    PreviewEntryId.UPDATER_NO_RELEASE -> PreviewDemoData.updaterNoRelease
                    PreviewEntryId.UPDATER_ERROR -> PreviewDemoData.updaterError
                    else -> PreviewDemoData.updaterAvailable
                }
            }
            var updaterState by remember(entryId) { mutableStateOf(initial) }
            AppUpdaterModalSheet(
                uiState = updaterState,
                onDismiss = onDismiss,
                onCheckNow = { updaterState = PreviewDemoData.updaterChecking },
                onStartDownload = { updaterState = PreviewDemoData.updaterDownloading },
                onCancelDownload = { updaterState = PreviewDemoData.updaterAvailable },
                onInstallApk = onDismiss,
                onOpenPermissionSettings = onDismiss,
                onSkipVersion = { onDismiss() },
                onClearSkipped = { updaterState = updaterState.copy(skippedVersion = null) },
                onToggleAutoCheck = { updaterState = updaterState.copy(autoCheckOnLaunch = it) },
                onOpenGitHub = {}
            )
        }

        else -> onDismiss()
    }
}
