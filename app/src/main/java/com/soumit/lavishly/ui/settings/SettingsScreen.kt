package com.soumit.lavishly.ui.settings

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.BlurOn
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Contrast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.FolderCopy
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.SystemUpdate
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.ViewCarousel
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.soumit.lavishly.data.telegram.TelegramBackgroundItem
import com.soumit.lavishly.data.updater.UpdaterStatus
import com.soumit.lavishly.ui.components.ExpressiveCardData
import com.soumit.lavishly.ui.components.ExpressiveGroupedNavCard
import com.soumit.lavishly.ui.components.ExpressiveOverviewCard
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.expressiveGroupItemShape
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.rememberHapticOnClick
import com.soumit.lavishly.ui.settings.components.AppearanceSettingsSheet
import com.soumit.lavishly.ui.settings.components.DataStorageSheet
import com.soumit.lavishly.ui.settings.components.EditProfileSheet
import com.soumit.lavishly.ui.settings.components.NotificationsSettingsSheet
import com.soumit.lavishly.ui.settings.components.PrivacySecuritySheet
import com.soumit.lavishly.ui.updater.AppUpdaterUiState

@Composable
fun SettingsRoute(
    viewModel: SettingsViewModel,
    isDarkTheme: Boolean,
    onOpenSavedMessages: () -> Unit,
    onShowMessage: (String) -> Unit,
    onSignOut: () -> Unit,
    updaterUiState: AppUpdaterUiState = AppUpdaterUiState(),
    telegramBackgrounds: List<TelegramBackgroundItem> = emptyList(),
    onCheckUpdatesClick: () -> Unit = {},
    onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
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
        showHeaderTitle = false,
        onEditProfileClick = { viewModel.openSheet(SettingsSheetType.EDIT_PROFILE) },
        onAppearanceClick = { viewModel.openSheet(SettingsSheetType.APPEARANCE) },
        onNotificationsClick = { viewModel.openSheet(SettingsSheetType.NOTIFICATIONS) },
        onPrivacyClick = { viewModel.openSheet(SettingsSheetType.PRIVACY) },
        onStorageClick = { viewModel.openSheet(SettingsSheetType.STORAGE) },
        onToggleDarkThemeQuick = { viewModel.toggleDarkThemeQuick(isDarkTheme) },
        onToggleDynamicColorQuick = {
            viewModel.setDynamicColor(!uiState.settings.appearance.dynamicColor)
        },
        onToggleAmoledBlack = viewModel::setAmoledBlackMode,
        onToggleFloatingNavBar = viewModel::setFloatingNavBarEnabled,
        onToggleBlurEffects = { enabled ->
            viewModel.setBlurEffectsEnabled(enabled)
            viewModel.setNavBarBlurEnabled(enabled)
        },
        onToggleHaptics = viewModel::setHapticFeedbackEnabled,
        onSavedMessagesClick = onOpenSavedMessages,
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
                isDarkTheme = isDarkTheme,
                telegramBackgrounds = telegramBackgrounds,
                onDismiss = viewModel::dismissSheet,
                onThemeModeChange = viewModel::setThemeMode,
                onDynamicColorChange = viewModel::setDynamicColor,
                onFontSizeChange = viewModel::setMessageFontSize,
                onCornerRadiusChange = viewModel::setBubbleCornerRadius,
                onSelectChatColorConcept = viewModel::selectChatColorConcept,
                onApplyThemeAppWideChange = viewModel::setApplyThemeAppWide,
                onBubbleStyleChange = viewModel::setBubbleStyle,
                onBubbleFillModeChange = viewModel::setBubbleFillMode,
                onWallpaperPatternChange = viewModel::setWallpaperPattern,
                onChatDensityChange = viewModel::setChatDensity,
                onHairlineBordersChange = viewModel::setHairlineBorders,
                onUseTelegramWallpaperChange = viewModel::setUseTelegramWallpaper,
                onSelectTelegramBackground = viewModel::selectTelegramBackground,
                onAmoledBlackModeChange = viewModel::setAmoledBlackMode,
                onBlurEffectsChange = viewModel::setBlurEffectsEnabled,
                onNavBarBlurChange = viewModel::setNavBarBlurEnabled,
                onFloatingNavBarChange = viewModel::setFloatingNavBarEnabled,
                onHapticFeedbackChange = viewModel::setHapticFeedbackEnabled,
                onHapticIntensityChange = viewModel::setHapticIntensity,
                onResetAppearance = viewModel::resetAppearance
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
                onPasscodeChange = viewModel::setPasscodeLockEnabled,
                onChangePasscodeClick = viewModel::startPasscodeSetup,
                onLockAppNowClick = viewModel::lockAppNow,
                onBiometricChange = viewModel::setBiometricUnlockEnabled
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
    onFoldersInfoClick: () -> Unit,
    onAboutClick: () -> Unit,
    onSignOut: () -> Unit,
    modifier: Modifier = Modifier,
    updaterUiState: AppUpdaterUiState = AppUpdaterUiState(),
    onCheckUpdatesClick: () -> Unit = {},
    onToggleAutoCheckUpdates: (Boolean) -> Unit = {},
    showHeaderTitle: Boolean = true,
    onToggleAmoledBlack: (Boolean) -> Unit = {},
    onToggleFloatingNavBar: (Boolean) -> Unit = {},
    onToggleBlurEffects: (Boolean) -> Unit = {},
    onToggleHaptics: (Boolean) -> Unit = {}
) {
    val profile = uiState.settings.profile
    val appearance = uiState.settings.appearance
    val notifications = uiState.settings.notifications
    val privacy = uiState.settings.privacy
    val storage = uiState.settings.storage

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 14.dp, bottom = 104.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        if (showHeaderTitle) {
            item(key = "header_title") {
                Text(
                    text = "Settings",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 4.dp)
                )
            }
        }

        item(key = "profile_hero") {
            Card(
                shape = RoundedCornerShape(24.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f)
                ),
                elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.fillMaxWidth()) {
                    Icon(
                        imageVector = Icons.Rounded.VerifiedUser,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .size(144.dp)
                            .offset(x = 14.dp, y = 26.dp)
                            .alpha(0.16f)
                    )

                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            TelegramAvatar(
                                title = profile.displayName.ifBlank { "Telegram Account" },
                                initials = profile.initials,
                                avatarColorHex = profile.avatarColorHex,
                                avatarPath = profile.avatarPath,
                                size = 68.dp
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.displayName.ifBlank { "Telegram Account" },
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                                val metaLine = listOfNotNull(
                                    profile.username.takeIf { it.isNotBlank() }?.let { "@$it" },
                                    profile.phoneNumber.takeIf { it.isNotBlank() }
                                ).joinToString(" • ")
                                if (metaLine.isNotBlank()) {
                                    Text(
                                        text = metaLine,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.82f),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            FilledTonalButton(
                                onClick = rememberHapticOnClick(onEditProfileClick),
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
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.72f),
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
        }

        item(key = "expressive_theme_overview") {
            val activeBadges = buildList {
                add(if (appearance.floatingNavBarEnabled) "Floating Pill" else "Docked Nav")
                if (appearance.blurEffectsEnabled && appearance.navBarBlurEnabled) {
                    add("Liquid Glass")
                }
                if (isDarkTheme && appearance.amoledBlackMode) {
                    add("AMOLED Black")
                }
                if (appearance.hapticFeedbackEnabled) {
                    add("Haptics ${appearance.hapticIntensity.label}")
                }
            }
            ExpressiveOverviewCard(
                data = ExpressiveCardData(
                    title = "Theme & Expressive UI",
                    headline = appearance.chatColorConcept.displayName,
                    subhead = "${appearance.bubbleStyle.label} • ${appearance.messageFontSizeSp}sp • ${appearance.chatDensity.label}",
                    icon = Icons.Rounded.Palette,
                    backgroundIcon = Icons.Rounded.AutoAwesome,
                    badges = activeBadges,
                    secondaryBadgeIndices = setOf(0, 2),
                    onClick = onAppearanceClick
                )
            )
        }

        item(key = "quick_appearance_group") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Display, Glass & Tactile",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                )

                val quickCount = 6
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.DarkMode,
                    iconTint = MaterialTheme.colorScheme.primary,
                    title = "Dark Theme",
                    subtitle = "Mode: ${appearance.themeMode.label}",
                    checked = isDarkTheme,
                    onCheckedChange = { onToggleDarkThemeQuick() },
                    shape = expressiveGroupItemShape(0, quickCount)
                )
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.Contrast,
                    iconTint = MaterialTheme.colorScheme.secondary,
                    title = "AMOLED Pure Black",
                    subtitle = "True #000000 canvas when dark mode is active",
                    checked = appearance.amoledBlackMode,
                    onCheckedChange = onToggleAmoledBlack,
                    shape = expressiveGroupItemShape(1, quickCount)
                )
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.AutoAwesome,
                    iconTint = MaterialTheme.colorScheme.tertiary,
                    title = "Dynamic Color",
                    subtitle = "Material You wallpaper palette",
                    checked = appearance.dynamicColor,
                    onCheckedChange = { onToggleDynamicColorQuick() },
                    shape = expressiveGroupItemShape(2, quickCount)
                )
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.ViewCarousel,
                    iconTint = Color(0xFF006494),
                    title = "Floating Pill Nav Bar",
                    subtitle = if (appearance.floatingNavBarEnabled) {
                        "Detached glass capsule with pager drag"
                    } else {
                        "Standard docked short navigation bar"
                    },
                    checked = appearance.floatingNavBarEnabled,
                    onCheckedChange = onToggleFloatingNavBar,
                    shape = expressiveGroupItemShape(3, quickCount)
                )
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.BlurOn,
                    iconTint = Color(0xFF6750A4),
                    title = "Liquid-Glass & Motion Blur",
                    subtitle = "Refractive backdrop blur & subtitle motion blur",
                    checked = appearance.blurEffectsEnabled && appearance.navBarBlurEnabled,
                    onCheckedChange = onToggleBlurEffects,
                    shape = expressiveGroupItemShape(4, quickCount)
                )
                SettingsSwitchCardItem(
                    icon = Icons.Rounded.Vibration,
                    iconTint = Color(0xFF006B5E),
                    title = "Tactile Haptics",
                    subtitle = if (appearance.hapticFeedbackEnabled) {
                        "Intensity: ${appearance.hapticIntensity.label}"
                    } else {
                        "Off for taps and navigation"
                    },
                    checked = appearance.hapticFeedbackEnabled,
                    onCheckedChange = onToggleHaptics,
                    shape = expressiveGroupItemShape(5, quickCount)
                )
            }
        }

        item(key = "telegram_settings_group") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Preferences",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                )

                val prefCount = 4
                ExpressiveGroupedNavCard(
                    title = "Chat Appearance & Typography",
                    subtitle = "${appearance.chatColorConcept.displayName} • ${appearance.bubbleStyle.label} • ${appearance.messageFontSizeSp}sp",
                    icon = Icons.Rounded.Palette,
                    shape = expressiveGroupItemShape(0, prefCount),
                    badgeContainerColor = MaterialTheme.colorScheme.primary,
                    badgeContentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onAppearanceClick
                )
                val enabledCount = listOf(
                    notifications.privateChats,
                    notifications.groupChats,
                    notifications.channels
                ).count { it }
                ExpressiveGroupedNavCard(
                    title = "Notifications and Sounds",
                    subtitle = "$enabledCount of 3 categories active",
                    icon = Icons.Rounded.Notifications,
                    shape = expressiveGroupItemShape(1, prefCount),
                    badgeContainerColor = Color(0xFFE65100),
                    badgeContentColor = Color.White,
                    onClick = onNotificationsClick
                )
                ExpressiveGroupedNavCard(
                    title = "Privacy and Security",
                    subtitle = if (privacy.passcodeLockEnabled) "Passcode Lock active" else "Passcode Lock off",
                    icon = Icons.Rounded.Lock,
                    shape = expressiveGroupItemShape(2, prefCount),
                    badgeContainerColor = Color(0xFF006B5E),
                    badgeContentColor = Color.White,
                    onClick = onPrivacyClick
                )
                ExpressiveGroupedNavCard(
                    title = "Data and Storage",
                    subtitle = "${storage.formattedTotalSize()} cached media",
                    icon = Icons.Rounded.Storage,
                    shape = expressiveGroupItemShape(3, prefCount),
                    badgeContainerColor = Color(0xFF6750A4),
                    badgeContentColor = Color.White,
                    onClick = onStorageClick
                )
            }
        }

        item(key = "shortcuts_group") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Workspace & Info",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                )

                val shortcutCount = 3
                ExpressiveGroupedNavCard(
                    title = "Saved Messages",
                    subtitle = "Your personal encrypted cloud storage",
                    icon = Icons.Rounded.Bookmark,
                    shape = expressiveGroupItemShape(0, shortcutCount),
                    badgeContainerColor = Color(0xFF006494),
                    badgeContentColor = Color.White,
                    onClick = onSavedMessagesClick
                )
                ExpressiveGroupedNavCard(
                    title = "Chat Folders",
                    subtitle = "All, Unread, Personal, Groups, Channels, Bots",
                    icon = Icons.Rounded.FolderCopy,
                    shape = expressiveGroupItemShape(1, shortcutCount),
                    badgeContainerColor = Color(0xFF984061),
                    badgeContentColor = Color.White,
                    onClick = onFoldersInfoClick
                )
                ExpressiveGroupedNavCard(
                    title = "About Lavishly",
                    subtitle = "Version ${updaterUiState.currentVersion} • ${updaterUiState.repoDisplay}",
                    icon = Icons.AutoMirrored.Rounded.HelpOutline,
                    shape = expressiveGroupItemShape(2, shortcutCount),
                    badgeContainerColor = MaterialTheme.colorScheme.secondary,
                    badgeContentColor = MaterialTheme.colorScheme.onSecondary,
                    onClick = onAboutClick
                )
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

            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Software Updates",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 6.dp)
                )

                ExpressiveGroupedNavCard(
                    title = "App Updates",
                    subtitle = updateSubtitle,
                    icon = Icons.Rounded.SystemUpdate,
                    shape = expressiveGroupItemShape(0, 2),
                    badgeContainerColor = MaterialTheme.colorScheme.primary,
                    badgeContentColor = MaterialTheme.colorScheme.onPrimary,
                    onClick = onCheckUpdatesClick,
                    trailing = {
                        FilledTonalButton(
                            onClick = rememberHapticOnClick(onCheckUpdatesClick),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Check")
                        }
                    }
                )

                Card(
                    shape = expressiveGroupItemShape(1, 2),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                    ),
                    elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .hapticClickable { onToggleAutoCheckUpdates(!updaterUiState.autoCheckOnLaunch) }
                            .padding(horizontal = 18.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Auto-check on launch",
                                style = MaterialTheme.typography.bodyLarge,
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
                onClick = rememberHapticOnClick(onSignOut),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(20.dp),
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
    }
}

@Composable
private fun SettingsSwitchCardItem(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    shape: Shape
) {
    Card(
        shape = shape,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .hapticClickable { onCheckedChange(!checked) }
                .padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconTint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(21.dp)
                )
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Switch(
                checked = checked,
                onCheckedChange = onCheckedChange
            )
        }
    }
}
