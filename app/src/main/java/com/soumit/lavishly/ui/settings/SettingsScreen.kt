package com.soumit.lavishly.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Devices
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.data.updater.UpdaterStatus
import com.soumit.lavishly.ui.settings.components.AppearanceSettingsSheet
import com.soumit.lavishly.ui.settings.components.DataStorageSheet
import com.soumit.lavishly.ui.settings.components.EditProfileSheet
import com.soumit.lavishly.ui.settings.components.NotificationsSettingsSheet
import com.soumit.lavishly.ui.settings.components.PrivacySecuritySheet
import com.soumit.lavishly.ui.theme.LavishlyTheme
import com.soumit.lavishly.ui.updater.AppUpdaterUiState

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    isDarkTheme: Boolean,
    onOpenSavedMessages: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    updaterUiState: AppUpdaterUiState = AppUpdaterUiState(),
    onCheckUpdatesClick: () -> Unit = {},
    onToggleAutoCheckUpdates: (Boolean) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.snackbarMessage) {
        val msg = uiState.snackbarMessage ?: return@LaunchedEffect
        onShowMessage(msg)
        viewModel.clearSnackbar()
    }

    SettingsScreen(
        uiState = uiState,
        isDarkTheme = isDarkTheme,
        updaterUiState = updaterUiState,
        onEditProfileClick = { viewModel.openSheet(SettingsSheetType.EDIT_PROFILE) },
        onAppearanceClick = { viewModel.openSheet(SettingsSheetType.APPEARANCE) },
        onNotificationsClick = { viewModel.openSheet(SettingsSheetType.NOTIFICATIONS) },
        onPrivacyClick = { viewModel.openSheet(SettingsSheetType.PRIVACY) },
        onStorageClick = { viewModel.openSheet(SettingsSheetType.STORAGE) },
        onToggleDarkThemeQuick = { viewModel.toggleDarkThemeQuick(isDarkTheme) },
        onToggleDynamicColorQuick = {
            viewModel.setDynamicColor(!uiState.settings.appearance.dynamicColor)
        },
        onSavedMessagesClick = onOpenSavedMessages,
        onDevicesClick = { viewModel.openSheet(SettingsSheetType.PRIVACY) },
        onFoldersInfoClick = { onShowMessage("Chat Folders can be switched directly from Chats Home!") },
        onAboutClick = onCheckUpdatesClick,
        onCheckUpdatesClick = onCheckUpdatesClick,
        onToggleAutoCheckUpdates = onToggleAutoCheckUpdates,
        onSignOut = onSignOut
    )

    when (uiState.activeSheet) {
        SettingsSheetType.EDIT_PROFILE -> {
            EditProfileSheet(
                profile = uiState.settings.profile,
                onDismiss = viewModel::dismissSheet,
                onSave = viewModel::saveProfile
            )
        }

        SettingsSheetType.APPEARANCE -> {
            AppearanceSettingsSheet(
                appearance = uiState.settings.appearance,
                onDismiss = viewModel::dismissSheet,
                onThemeModeChange = viewModel::setThemeMode,
                onDynamicColorChange = viewModel::setDynamicColor,
                onFontSizeChange = viewModel::setMessageFontSize,
                onCornerRadiusChange = viewModel::setBubbleCornerRadius
            )
        }

        SettingsSheetType.NOTIFICATIONS -> {
            NotificationsSettingsSheet(
                notifications = uiState.settings.notifications,
                onDismiss = viewModel::dismissSheet,
                onPrivateChange = viewModel::setPrivateNotifications,
                onGroupsChange = viewModel::setGroupNotifications,
                onChannelsChange = viewModel::setChannelNotifications,
                onInAppSoundsChange = viewModel::setInAppSounds,
                onVibrateChange = viewModel::setVibrate,
                onPreviewChange = viewModel::setMessagePreview
            )
        }

        SettingsSheetType.PRIVACY -> {
            PrivacySecuritySheet(
                privacy = uiState.settings.privacy,
                onDismiss = viewModel::dismissSheet,
                onTwoFactorChange = viewModel::setTwoFactorEnabled,
                onPasscodeChange = viewModel::setPasscodeLockEnabled,
                onChangePasscodeClick = viewModel::startPasscodeSetup,
                onLockAppNowClick = viewModel::lockAppNow,
                onBiometricChange = viewModel::setBiometricUnlockEnabled,
                onLastSeenChange = viewModel::setLastSeenVisibility,
                onTerminateSession = viewModel::terminateSession,
                onTerminateAllOthers = viewModel::terminateAllOtherSessions
            )
        }

        SettingsSheetType.STORAGE -> {
            DataStorageSheet(
                storage = uiState.settings.storage,
                onDismiss = viewModel::dismissSheet,
                onClearCache = viewModel::clearCache,
                onAutoMobileChange = viewModel::setAutoDownloadMobile,
                onAutoWifiChange = viewModel::setAutoDownloadWifi,
                onAutoRoamingChange = viewModel::setAutoDownloadRoaming
            )
        }

        null -> Unit
    }
}

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    isDarkTheme: Boolean,
    onEditProfileClick: () -> Unit,
    onAppearanceClick: () -> Unit,
    onNotificationsClick: () -> Unit,
    onPrivacyClick: () -> Unit,
    onStorageClick: () -> Unit,
    onToggleDarkThemeQuick: () -> Unit,
    onToggleDynamicColorQuick: () -> Unit,
    onSavedMessagesClick: () -> Unit,
    onDevicesClick: () -> Unit,
    onFoldersInfoClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    updaterUiState: AppUpdaterUiState = AppUpdaterUiState(),
    onCheckUpdatesClick: () -> Unit = {},
    onToggleAutoCheckUpdates: (Boolean) -> Unit = {}
) {
    val profile = uiState.settings.profile
    val appearance = uiState.settings.appearance
    val notifications = uiState.settings.notifications
    val privacy = uiState.settings.privacy
    val storage = uiState.settings.storage

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "header_title") {
            Text(
                text = "Settings",
                style = MaterialTheme.typography.headlineMedium,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
        }

        item(key = "profile_hero") {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(68.dp),
                            shape = CircleShape,
                            color = Color(profile.avatarColorHex)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = profile.initials,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = Color.White
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = profile.displayName,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "@${profile.username} • ${profile.phoneNumber}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onEditProfileClick,
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Edit,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Edit")
                        }
                    }

                    if (profile.bio.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = profile.bio,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            )
                        }
                    }
                }
            }
        }

        item(key = "quick_appearance") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DarkMode,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                            Column {
                                Text("Dark Theme", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    "Mode: ${appearance.themeMode.label}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = isDarkTheme,
                            onCheckedChange = { onToggleDarkThemeQuick() }
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary
                            )
                            Column {
                                Text("Dynamic Color", style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                                Text(
                                    "Material You wallpaper palette",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        Switch(
                            checked = appearance.dynamicColor,
                            onCheckedChange = { onToggleDynamicColorQuick() }
                        )
                    }
                }
            }
        }

        item(key = "telegram_settings_group") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsRowItem(
                        icon = Icons.Rounded.Palette,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Chat Appearance & Typography",
                        subtitle = "${appearance.messageFontSizeSp}sp text • ${appearance.bubbleCornerRadiusDp}dp corners",
                        onClick = onAppearanceClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Notifications,
                        iconTint = Color(0xFFE65100),
                        title = "Notifications and Sounds",
                        subtitle = buildString {
                            val enabledCount = listOf(
                                notifications.privateChats,
                                notifications.groupChats,
                                notifications.channels
                            ).count { it }
                            append("$enabledCount of 3 categories active")
                        },
                        onClick = onNotificationsClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Lock,
                        iconTint = Color(0xFF006B5E),
                        title = "Privacy and Security",
                        subtitle = if (privacy.twoFactorEnabled) {
                            "2FA On • ${privacy.activeSessions.size} active sessions"
                        } else {
                            "${privacy.activeSessions.size} active sessions"
                        },
                        onClick = onPrivacyClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Storage,
                        iconTint = Color(0xFF6750A4),
                        title = "Data and Storage",
                        subtitle = "${storage.totalCacheMb} MB cached media",
                        onClick = onStorageClick
                    )
                }
            }
        }

        item(key = "shortcuts_group") {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    SettingsRowItem(
                        icon = Icons.Rounded.Bookmark,
                        iconTint = Color(0xFF006494),
                        title = "Saved Messages",
                        subtitle = "Your personal encrypted cloud storage",
                        onClick = onSavedMessagesClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.Devices,
                        iconTint = Color(0xFF2E7D32),
                        title = "Devices",
                        subtitle = "${privacy.activeSessions.size} connected devices",
                        onClick = onDevicesClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.Rounded.FolderCopy,
                        iconTint = Color(0xFF984061),
                        title = "Chat Folders",
                        subtitle = "All, Unread, Personal, Groups, Channels, Bots",
                        onClick = onFoldersInfoClick
                    )
                    SettingsRowDivider()
                    SettingsRowItem(
                        icon = Icons.AutoMirrored.Rounded.HelpOutline,
                        iconTint = MaterialTheme.colorScheme.onSurfaceVariant,
                        title = "About Lavishly",
                        subtitle = "Version ${updaterUiState.currentVersion} • ${updaterUiState.repoDisplay}",
                        onClick = onAboutClick
                    )
                }
            }
        }

        item(key = "app_updates_card") {
            val updateSubtitle = when (val status = updaterUiState.status) {
                is UpdaterStatus.Checking -> "Checking GitHub Releases..."
                is UpdaterStatus.UpdateAvailable -> "New release ${status.release.tagName} available!"
                is UpdaterStatus.Downloading -> "Downloading update (${(status.progress * 100).toInt()}%)"
                is UpdaterStatus.ReadyToInstall -> "Ready to install ${status.release.tagName}"
                is UpdaterStatus.UpToDate -> "Up to date • ${status.checkedAtLabel}"
                is UpdaterStatus.NoReleasePublished -> "Connected to ${updaterUiState.repoDisplay}"
                is UpdaterStatus.Error -> "Check failed • Tap to retry"
                UpdaterStatus.Idle -> updaterUiState.lastCheckedLabel ?: "GitHub • ${updaterUiState.repoDisplay}"
            }

            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 6.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(18.dp))
                            .clickable(onClick = onCheckUpdatesClick)
                            .padding(horizontal = 16.dp, vertical = 13.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(40.dp),
                            shape = RoundedCornerShape(13.dp),
                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.SystemUpdate,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(21.dp)
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "App Updates",
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = updateSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = if (updaterUiState.status is UpdaterStatus.UpdateAvailable) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        FilledTonalButton(
                            onClick = onCheckUpdatesClick,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Check")
                        }
                    }

                    SettingsRowDivider()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-check on launch",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "v${updaterUiState.currentVersion} • ${updaterUiState.repoDisplay}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = updaterUiState.autoCheckOnLaunch,
                            onCheckedChange = onToggleAutoCheckUpdates
                        )
                    }
                }
            }
        }

        item(key = "sign_out_btn") {
            OutlinedButton(
                onClick = onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(18.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.5f)),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("Sign Out")
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 13.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.size(40.dp),
            shape = RoundedCornerShape(13.dp),
            color = iconTint.copy(alpha = 0.14f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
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

@Composable
private fun SettingsRowDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(start = 70.dp, end = 16.dp),
        color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
    )
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    LavishlyTheme(dynamicColor = false) {
        SettingsScreen(
            uiState = SettingsUiState(),
            isDarkTheme = false,
            onEditProfileClick = {},
            onAppearanceClick = {},
            onNotificationsClick = {},
            onPrivacyClick = {},
            onStorageClick = {},
            onToggleDarkThemeQuick = {},
            onToggleDynamicColorQuick = {},
            onSavedMessagesClick = {},
            onDevicesClick = {},
            onFoldersInfoClick = {},
            onAboutClick = {},
            onSignOut = {}
        )
    }
}
