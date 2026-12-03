package com.soumit.lavishly.ui.settings.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Computer
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.data.settings.LastSeenVisibility
import com.soumit.lavishly.data.settings.NotificationPreferences
import com.soumit.lavishly.data.settings.PrivacyPreferences
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.data.settings.UserProfile
import com.soumit.lavishly.ui.login.LoginUiState
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, username: String, bio: String, avatarColorHex: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var displayName by remember(profile) { mutableStateOf(profile.displayName) }
    var username by remember(profile) { mutableStateOf(profile.username) }
    var bio by remember(profile) { mutableStateOf(profile.bio) }
    var selectedColor by remember(profile) { mutableLongStateOf(profile.avatarColorHex) }

    val previewInitials = remember(displayName) {
        displayName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "S" }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Edit Profile",
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.align(Alignment.Start)
            )

            Surface(
                modifier = Modifier.size(84.dp),
                shape = CircleShape,
                color = Color(selectedColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = previewInitials,
                        style = MaterialTheme.typography.headlineLarge,
                        color = Color.White
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LoginUiState.AVATAR_PALETTE.forEach { hex ->
                    val active = hex == selectedColor
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .then(
                                if (active) {
                                    Modifier.border(2.5.dp, MaterialTheme.colorScheme.onSurface, CircleShape)
                                } else {
                                    Modifier
                                }
                            )
                            .clickable { selectedColor = hex },
                        contentAlignment = Alignment.Center
                    ) {
                        if (active) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it.take(40) },
                label = { Text("Display Name") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = username,
                onValueChange = { username = it.filter { c -> c.isLetterOrDigit() || c == '_' }.take(32) },
                label = { Text("Username") },
                prefix = { Text("@") },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it.take(100) },
                label = { Text("Bio") },
                supportingText = { Text("${bio.length}/100") },
                maxLines = 3,
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = { onSave(displayName, username, bio, selectedColor) },
                enabled = displayName.isNotBlank(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text("Save Profile")
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsSheet(
    appearance: AppearancePreferences,
    onDismiss: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCornerRadiusChange: (Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(text = "Appearance & Chat Style", style = MaterialTheme.typography.titleLarge)

            // Live Bubble Preview Card
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(appearance.bubbleCornerRadiusDp.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(
                            text = "Hey! How does this bubble corner look?",
                            fontSize = appearance.messageFontSizeSp.sp,
                            lineHeight = (appearance.messageFontSizeSp + 6).sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(appearance.bubbleCornerRadiusDp.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            text = "Clean, expressive & pure Material You!",
                            fontSize = appearance.messageFontSizeSp.sp,
                            lineHeight = (appearance.messageFontSizeSp + 6).sp,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Theme Mode", style = MaterialTheme.typography.labelLarge)
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = appearance.themeMode == mode,
                            onClick = { onThemeModeChange(mode) },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = ThemeMode.entries.size
                            )
                        ) {
                            Text(mode.label)
                        }
                    }
                }
            }

            SwitchSettingRow(
                title = "Material You Dynamic Color",
                subtitle = "Adapt app colors from your wallpaper (Android 12+)",
                checked = appearance.dynamicColor,
                onCheckedChange = onDynamicColorChange
            )

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Message Text Size", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${appearance.messageFontSizeSp} sp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = appearance.messageFontSizeSp.toFloat(),
                    onValueChange = { onFontSizeChange(it.roundToInt()) },
                    valueRange = 13f..22f,
                    steps = 8
                )
            }

            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text("Bubble Corner Radius", style = MaterialTheme.typography.titleSmall)
                    Text(
                        "${appearance.bubbleCornerRadiusDp} dp",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                Slider(
                    value = appearance.bubbleCornerRadiusDp.toFloat(),
                    onValueChange = { onCornerRadiusChange(it.roundToInt()) },
                    valueRange = 10f..26f,
                    steps = 7
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsSettingsSheet(
    notifications: NotificationPreferences,
    onDismiss: () -> Unit,
    onPrivateChange: (Boolean) -> Unit,
    onGroupsChange: (Boolean) -> Unit,
    onChannelsChange: (Boolean) -> Unit,
    onInAppSoundsChange: (Boolean) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onPreviewChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(text = "Notifications & Sounds", style = MaterialTheme.typography.titleLarge)

            SwitchSettingRow(
                title = "Private Chats",
                subtitle = "Alerts for direct messages",
                checked = notifications.privateChats,
                onCheckedChange = onPrivateChange
            )
            SwitchSettingRow(
                title = "Groups",
                subtitle = "Alerts for group mentions & replies",
                checked = notifications.groupChats,
                onCheckedChange = onGroupsChange
            )
            SwitchSettingRow(
                title = "Channels",
                subtitle = "Broadcast notifications",
                checked = notifications.channels,
                onCheckedChange = onChannelsChange
            )

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            SwitchSettingRow(
                title = "In-App Sounds",
                subtitle = "Play subtle chimes while chatting",
                checked = notifications.inAppSounds,
                onCheckedChange = onInAppSoundsChange
            )
            SwitchSettingRow(
                title = "Vibrate",
                subtitle = "Haptic feedback for incoming messages",
                checked = notifications.vibrate,
                onCheckedChange = onVibrateChange
            )
            SwitchSettingRow(
                title = "Message Preview",
                subtitle = "Show sender & message snippet in notifications",
                checked = notifications.messagePreview,
                onCheckedChange = onPreviewChange
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecuritySheet(
    privacy: PrivacyPreferences,
    onDismiss: () -> Unit,
    onTwoFactorChange: (Boolean) -> Unit,
    onPasscodeChange: (Boolean) -> Unit,
    onChangePasscodeClick: () -> Unit,
    onLockAppNowClick: () -> Unit,
    onBiometricChange: (Boolean) -> Unit,
    onLastSeenChange: (LastSeenVisibility) -> Unit,
    onTerminateSession: (String) -> Unit,
    onTerminateAllOthers: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(text = "Privacy & Security", style = MaterialTheme.typography.titleLarge)

            SwitchSettingRow(
                title = "Two-Step Verification",
                subtitle = if (privacy.twoFactorEnabled) "Enabled with cloud password" else "Off — tap to enable",
                checked = privacy.twoFactorEnabled,
                onCheckedChange = onTwoFactorChange
            )
            SwitchSettingRow(
                title = "Passcode Lock",
                subtitle = if (privacy.passcodeLockEnabled) "PIN protection active" else "Require PIN when opening Lavishly",
                checked = privacy.passcodeLockEnabled,
                onCheckedChange = onPasscodeChange
            )
            if (privacy.passcodeLockEnabled) {
                SwitchSettingRow(
                    title = "Unlock with Biometrics",
                    subtitle = "Use fingerprint or face unlock",
                    checked = privacy.biometricUnlockEnabled,
                    onCheckedChange = onBiometricChange
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onChangePasscodeClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Change PIN")
                    }
                    Button(
                        onClick = onLockAppNowClick,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Text("Lock App Now")
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Last Seen & Online", style = MaterialTheme.typography.titleSmall)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    LastSeenVisibility.entries.forEach { option ->
                        FilterChip(
                            selected = privacy.lastSeenVisibility == option,
                            onClick = { onLastSeenChange(option) },
                            label = { Text(option.label) }
                        )
                    }
                }
            }

            HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Active Sessions (${privacy.activeSessions.size})",
                    style = MaterialTheme.typography.titleMedium
                )
                if (privacy.activeSessions.size > 1) {
                    TextButton(onClick = onTerminateAllOthers) {
                        Text("Terminate others", color = MaterialTheme.colorScheme.error)
                    }
                }
            }

            privacy.activeSessions.forEach { session ->
                val icon = when {
                    session.deviceName.contains("Pixel", ignoreCase = true) -> Icons.Rounded.PhoneAndroid
                    session.deviceName.contains("Chrome", ignoreCase = true) -> Icons.Rounded.Public
                    else -> Icons.Rounded.Computer
                }
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = if (session.isCurrent) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = session.deviceName,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = "${session.platform} • ${session.location}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (session.isCurrent) {
                            Text(
                                text = "Current",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.SemiBold
                            )
                        } else {
                            TextButton(onClick = { onTerminateSession(session.id) }) {
                                Text("Revoke", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DataStorageSheet(
    storage: StoragePreferences,
    onDismiss: () -> Unit,
    onClearCache: () -> Unit,
    onAutoMobileChange: (Boolean) -> Unit,
    onAutoWifiChange: (Boolean) -> Unit,
    onAutoRoamingChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val total = storage.totalCacheMb

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(text = "Data & Storage", style = MaterialTheme.typography.titleLarge)

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainerLow,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text("Lavishly Cloud Cache", style = MaterialTheme.typography.titleMedium)
                            Text(
                                text = "$total MB on device",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        OutlinedButton(
                            onClick = onClearCache,
                            enabled = total > 0,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                contentColor = MaterialTheme.colorScheme.error
                            )
                        ) {
                            Icon(Icons.Rounded.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Clear Cache")
                        }
                    }

                    StorageRow("Photos", "${storage.photosCacheMb} MB")
                    StorageRow("Videos", "${storage.videosCacheMb} MB")
                    StorageRow("Voice & Audio", "${storage.voiceCacheMb} MB")
                    StorageRow("Documents", "${storage.documentsCacheMb} MB")
                }
            }

            Text("Automatic Media Download", style = MaterialTheme.typography.titleMedium)

            SwitchSettingRow(
                title = "When using Mobile Data",
                subtitle = "Photos & voice notes up to 5 MB",
                checked = storage.autoDownloadMobile,
                onCheckedChange = onAutoMobileChange
            )
            SwitchSettingRow(
                title = "When connected on Wi-Fi",
                subtitle = "Photos, videos & files up to 30 MB",
                checked = storage.autoDownloadWifi,
                onCheckedChange = onAutoWifiChange
            )
            SwitchSettingRow(
                title = "When Roaming",
                subtitle = "Keep off to save roaming charges",
                checked = storage.autoDownloadRoaming,
                onCheckedChange = onAutoRoamingChange
            )
        }
    }
}

@Composable
private fun StorageRow(label: String, sizeText: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = sizeText,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun SwitchSettingRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable { onCheckedChange(!checked) },
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}
