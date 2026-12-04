package com.soumit.lavishly.ui.settings.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.RestartAlt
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
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.data.settings.HapticIntensity
import com.soumit.lavishly.data.settings.NotificationPreferences
import com.soumit.lavishly.data.settings.PrivacyPreferences
import com.soumit.lavishly.data.settings.StoragePreferences
import com.soumit.lavishly.data.settings.ThemeMode
import com.soumit.lavishly.data.settings.UserProfile
import com.soumit.lavishly.data.telegram.TelegramBackgroundItem
import com.soumit.lavishly.data.telegram.TelegramBackgroundKind
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.TelegramBackgroundLayer
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.performExpressiveHaptic
import com.soumit.lavishly.ui.components.rememberHapticOnClick
import com.soumit.lavishly.ui.login.LoginUiState
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorConcept
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ChatThemeCategory
import com.soumit.lavishly.ui.theme.ChatWallpaperCanvas
import com.soumit.lavishly.ui.theme.ThoughtCloudPuffTail
import com.soumit.lavishly.ui.theme.WallpaperPattern
import com.soumit.lavishly.ui.theme.bubbleShapeFor
import com.soumit.lavishly.ui.theme.chatBubbleDecoration
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditProfileSheet(
    profile: UserProfile,
    onDismiss: () -> Unit,
    onSave: (displayName: String, username: String, bio: String, avatarColorHex: Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        EditProfileSheetContent(
            profile = profile,
            onSave = onSave
        )
    }
}

@Composable
internal fun EditProfileSheetContent(
    profile: UserProfile,
    onSave: (displayName: String, username: String, bio: String, avatarColorHex: Long) -> Unit
) {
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
            .ifEmpty { "U" }
    }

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

        TelegramAvatar(
            title = displayName.ifBlank { "Profile" },
            initials = previewInitials,
            avatarColorHex = selectedColor,
            avatarPath = profile.avatarPath,
            size = 84.dp
        )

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
            onClick = rememberHapticOnClick { onSave(displayName, username, bio, selectedColor) },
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppearanceSettingsSheet(
    appearance: AppearancePreferences,
    onDismiss: () -> Unit,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    telegramBackgrounds: List<TelegramBackgroundItem> = emptyList(),
    onSelectChatColorConcept: (ChatColorConcept, Boolean) -> Unit = { _, _ -> },
    onApplyThemeAppWideChange: (Boolean) -> Unit = {},
    onBubbleStyleChange: (BubbleStyle) -> Unit = {},
    onBubbleFillModeChange: (BubbleFillMode) -> Unit = {},
    onWallpaperPatternChange: (WallpaperPattern) -> Unit = {},
    onChatDensityChange: (ChatDensity) -> Unit = {},
    onHairlineBordersChange: (Boolean) -> Unit = {},
    onUseTelegramWallpaperChange: (Boolean) -> Unit = {},
    onSelectTelegramBackground: (Long?) -> Unit = {},
    onAmoledBlackModeChange: (Boolean) -> Unit = {},
    onBlurEffectsChange: (Boolean) -> Unit = {},
    onNavBarBlurChange: (Boolean) -> Unit = {},
    onFloatingNavBarChange: (Boolean) -> Unit = {},
    onHapticFeedbackChange: (Boolean) -> Unit = {},
    onHapticIntensityChange: (HapticIntensity) -> Unit = {},
    onResetAppearance: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        AppearanceSettingsSheetContent(
            appearance = appearance,
            isDarkTheme = isDarkTheme,
            telegramBackgrounds = telegramBackgrounds,
            onThemeModeChange = onThemeModeChange,
            onDynamicColorChange = onDynamicColorChange,
            onFontSizeChange = onFontSizeChange,
            onCornerRadiusChange = onCornerRadiusChange,
            onSelectChatColorConcept = onSelectChatColorConcept,
            onApplyThemeAppWideChange = onApplyThemeAppWideChange,
            onBubbleStyleChange = onBubbleStyleChange,
            onBubbleFillModeChange = onBubbleFillModeChange,
            onWallpaperPatternChange = onWallpaperPatternChange,
            onChatDensityChange = onChatDensityChange,
            onHairlineBordersChange = onHairlineBordersChange,
            onUseTelegramWallpaperChange = onUseTelegramWallpaperChange,
            onSelectTelegramBackground = onSelectTelegramBackground,
            onAmoledBlackModeChange = onAmoledBlackModeChange,
            onBlurEffectsChange = onBlurEffectsChange,
            onNavBarBlurChange = onNavBarBlurChange,
            onFloatingNavBarChange = onFloatingNavBarChange,
            onHapticFeedbackChange = onHapticFeedbackChange,
            onHapticIntensityChange = onHapticIntensityChange,
            onResetAppearance = onResetAppearance
        )
    }
}

@Composable
internal fun AppearanceSettingsSheetContent(
    appearance: AppearancePreferences,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onFontSizeChange: (Int) -> Unit,
    onCornerRadiusChange: (Int) -> Unit,
    isDarkTheme: Boolean = isSystemInDarkTheme(),
    telegramBackgrounds: List<TelegramBackgroundItem> = emptyList(),
    onSelectChatColorConcept: (ChatColorConcept, Boolean) -> Unit = { _, _ -> },
    onApplyThemeAppWideChange: (Boolean) -> Unit = {},
    onBubbleStyleChange: (BubbleStyle) -> Unit = {},
    onBubbleFillModeChange: (BubbleFillMode) -> Unit = {},
    onWallpaperPatternChange: (WallpaperPattern) -> Unit = {},
    onChatDensityChange: (ChatDensity) -> Unit = {},
    onHairlineBordersChange: (Boolean) -> Unit = {},
    onUseTelegramWallpaperChange: (Boolean) -> Unit = {},
    onSelectTelegramBackground: (Long?) -> Unit = {},
    onAmoledBlackModeChange: (Boolean) -> Unit = {},
    onBlurEffectsChange: (Boolean) -> Unit = {},
    onNavBarBlurChange: (Boolean) -> Unit = {},
    onFloatingNavBarChange: (Boolean) -> Unit = {},
    onHapticFeedbackChange: (Boolean) -> Unit = {},
    onHapticIntensityChange: (HapticIntensity) -> Unit = {},
    onResetAppearance: () -> Unit = {}
) {
    val activePalette = appearance.chatColorConcept.palette(
        dark = isDarkTheme,
        materialColorScheme = MaterialTheme.colorScheme
    )
    val activeTelegramBg = remember(
        appearance.useTelegramWallpaper,
        appearance.selectedTelegramBackgroundId,
        telegramBackgrounds
    ) {
        if (!appearance.useTelegramWallpaper) null
        else if (appearance.selectedTelegramBackgroundId != null) {
            telegramBackgrounds.firstOrNull { it.id == appearance.selectedTelegramBackgroundId }
                ?: telegramBackgrounds.firstOrNull { it.isDefault }
                ?: telegramBackgrounds.firstOrNull()
        } else {
            telegramBackgrounds.firstOrNull { it.isDefault } ?: telegramBackgrounds.firstOrNull()
        }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var keepStyleOnColorSwitch by remember { mutableStateOf(false) }
    var showResetConfirmation by remember { mutableStateOf(false) }

    LaunchedEffect(showResetConfirmation) {
        if (showResetConfirmation) {
            kotlinx.coroutines.delay(kotlin.time.Duration.parse("2.4s"))
            showResetConfirmation = false
        }
    }

    val isCustomized = remember(appearance) {
        appearance != AppearancePreferences()
    }

    val classicThemes = remember {
        ChatColorConcept.entries.filter { it.category == ChatThemeCategory.CLASSIC }
    }
    val babyThemes = remember {
        ChatColorConcept.entries.filter { it.category == ChatThemeCategory.CUTE_BABY }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Customize Lavishly", style = MaterialTheme.typography.titleLarge)
                Text(
                    text = "${appearance.chatColorConcept.displayName} • ${appearance.bubbleStyle.label} • ${appearance.messageFontSizeSp}sp",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            val view = LocalView.current
            TextButton(
                enabled = isCustomized,
                onClick = {
                    performExpressiveHaptic(view, appearance.hapticIntensity)
                    onResetAppearance()
                    showResetConfirmation = true
                }
            ) {
                Icon(
                    imageVector = Icons.Rounded.RestartAlt,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(if (isCustomized) "Reset all" else "Default")
            }
        }

        AnimatedVisibility(visible = showResetConfirmation) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 6.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Restored default Material You + Telegram appearance",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Live Interactive Mini Chat Preview pinned above tabs & scroll controls
        LiveChatThemeMiniPreview(
            appearance = appearance,
            palette = activePalette,
            isDarkTheme = isDarkTheme,
            telegramBackground = activeTelegramBg,
            modifier = Modifier.padding(horizontal = 20.dp)
        )

        Spacer(modifier = Modifier.height(10.dp))

        SecondaryTabRow(
            selectedTabIndex = selectedTab,
            containerColor = Color.Transparent,
            modifier = Modifier.padding(horizontal = 12.dp)
        ) {
            Tab(
                selected = selectedTab == 0,
                onClick = rememberHapticOnClick { selectedTab = 0 },
                text = { Text("Theme") }
            )
            Tab(
                selected = selectedTab == 1,
                onClick = rememberHapticOnClick { selectedTab = 1 },
                text = { Text("Chat & Bubbles") }
            )
            Tab(
                selected = selectedTab == 2,
                onClick = rememberHapticOnClick { selectedTab = 2 },
                text = { Text("Glass & Feel") }
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f, fill = false)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            when (selectedTab) {
                0 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Theme Mode", style = MaterialTheme.typography.titleSmall)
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
                        title = "AMOLED Pure Black",
                        subtitle = "True #000000 canvas when dark mode is active",
                        checked = appearance.amoledBlackMode,
                        onCheckedChange = onAmoledBlackModeChange
                    )

                    SwitchSettingRow(
                        title = "Material You Dynamic Color",
                        subtitle = "Adapts Material You palette from your wallpaper",
                        checked = appearance.dynamicColor,
                        onCheckedChange = onDynamicColorChange
                    )

                    SwitchSettingRow(
                        title = "Apply palette across entire app",
                        subtitle = "Colors Home, Chats list, Settings & Lock screen",
                        checked = appearance.applyThemeAppWide,
                        onCheckedChange = onApplyThemeAppWideChange
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Color Palettes", style = MaterialTheme.typography.titleSmall)
                        FilterChip(
                            selected = keepStyleOnColorSwitch,
                            onClick = rememberHapticOnClick {
                                keepStyleOnColorSwitch = !keepStyleOnColorSwitch
                            },
                            label = {
                                Text(
                                    text = "Keep bubble style",
                                    style = MaterialTheme.typography.labelSmall
                                )
                            }
                        )
                    }

                    ThemeColorGroupRow(
                        title = "Classic & Telegram",
                        concepts = classicThemes,
                        selectedConcept = appearance.chatColorConcept,
                        isDarkTheme = isDarkTheme,
                        onSelect = { concept ->
                            onSelectChatColorConcept(concept, !keepStyleOnColorSwitch)
                        }
                    )

                    ThemeColorGroupRow(
                        title = "Pastel & Cute",
                        concepts = babyThemes,
                        selectedConcept = appearance.chatColorConcept,
                        isDarkTheme = isDarkTheme,
                        onSelect = { concept ->
                            onSelectChatColorConcept(concept, !keepStyleOnColorSwitch)
                        }
                    )
                }

                1 -> {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Chat Background", style = MaterialTheme.typography.titleSmall)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = appearance.useTelegramWallpaper,
                                onClick = { onUseTelegramWallpaperChange(true) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2)
                            ) {
                                Text("Telegram Cloud", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                            SegmentedButton(
                                selected = !appearance.useTelegramWallpaper,
                                onClick = { onUseTelegramWallpaperChange(false) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2)
                            ) {
                                Text("Pattern Canvas", maxLines = 1, overflow = TextOverflow.Ellipsis)
                            }
                        }

                        if (appearance.useTelegramWallpaper) {
                            if (telegramBackgrounds.isNotEmpty()) {
                                TelegramBackgroundPickerRow(
                                    backgrounds = telegramBackgrounds,
                                    selectedBackgroundId = appearance.selectedTelegramBackgroundId,
                                    isDarkTheme = isDarkTheme,
                                    fallbackColor = activePalette.canvasBg,
                                    onSelect = onSelectTelegramBackground
                                )
                            } else {
                                Text(
                                    text = "Cloud wallpapers appear once synced from your Telegram account. Switch to Pattern Canvas to customize locally.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        } else {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(end = 4.dp)
                            ) {
                                items(WallpaperPattern.entries, key = { it.name }) { pattern ->
                                    FilterChip(
                                        selected = appearance.wallpaperPattern == pattern,
                                        onClick = { onWallpaperPatternChange(pattern) },
                                        label = { Text(pattern.label) }
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Bubble Shape", style = MaterialTheme.typography.titleSmall)
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            contentPadding = PaddingValues(end = 4.dp)
                        ) {
                            items(BubbleStyle.entries, key = { it.name }) { style ->
                                FilterChip(
                                    selected = appearance.bubbleStyle == style,
                                    onClick = { onBubbleStyleChange(style) },
                                    label = { Text(style.label) }
                                )
                            }
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Outgoing Bubble Fill", style = MaterialTheme.typography.titleSmall)
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            BubbleFillMode.entries.forEachIndexed { index, mode ->
                                SegmentedButton(
                                    selected = appearance.bubbleFillMode == mode,
                                    onClick = { onBubbleFillModeChange(mode) },
                                    shape = SegmentedButtonDefaults.itemShape(
                                        index = index,
                                        count = BubbleFillMode.entries.size
                                    )
                                ) {
                                    Text(mode.label)
                                }
                            }
                        }
                    }

                    SwitchSettingRow(
                        title = "Compact Message Spacing",
                        subtitle = "Fit more messages on screen with tighter padding",
                        checked = appearance.chatDensity == ChatDensity.COMPACT,
                        onCheckedChange = { compact ->
                            onChatDensityChange(if (compact) ChatDensity.COMPACT else ChatDensity.COMFORTABLE)
                        }
                    )

                    SwitchSettingRow(
                        title = "Crisp Hairline Borders",
                        subtitle = "Subtle 0.5dp outline on cards, bubbles & header",
                        checked = appearance.hairlineBorders,
                        onCheckedChange = onHairlineBordersChange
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

                else -> {
                    SwitchSettingRow(
                        title = "Floating Pill Navigation Bar",
                        subtitle = "Detached glass capsule synced with Home pager drag",
                        checked = appearance.floatingNavBarEnabled,
                        onCheckedChange = onFloatingNavBarChange
                    )
                    SwitchSettingRow(
                        title = "Liquid-Glass Nav Bar Blur",
                        subtitle = "Refractive backdrop blur on floating navigation pill",
                        checked = appearance.navBarBlurEnabled,
                        onCheckedChange = onNavBarBlurChange
                    )
                    SwitchSettingRow(
                        title = "Motion & Backdrop Blur",
                        subtitle = "Horizontal subtitle blur & glass blur across screens",
                        checked = appearance.blurEffectsEnabled,
                        onCheckedChange = onBlurEffectsChange
                    )
                    SwitchSettingRow(
                        title = "Tactile Haptic Feedback",
                        subtitle = "Expressive haptic feedback on taps and gestures",
                        checked = appearance.hapticFeedbackEnabled,
                        onCheckedChange = onHapticFeedbackChange
                    )

                    if (appearance.hapticFeedbackEnabled) {
                        val view = LocalView.current
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = "Haptic Intensity",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                HapticIntensity.entries.forEachIndexed { index, intensity ->
                                    SegmentedButton(
                                        selected = appearance.hapticIntensity == intensity,
                                        onClick = {
                                            performExpressiveHaptic(view, intensity)
                                            onHapticIntensityChange(intensity)
                                        },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = HapticIntensity.entries.size
                                        )
                                    ) {
                                        Text(intensity.label)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveChatThemeMiniPreview(
    appearance: AppearancePreferences,
    palette: ChatColorPalette,
    isDarkTheme: Boolean,
    telegramBackground: TelegramBackgroundItem? = null,
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val isBoldMode = appearance.bubbleFillMode == BubbleFillMode.BOLD_ACCENT
    val isFluffy = appearance.bubbleStyle == BubbleStyle.FLUFFY_CLOUD
    val hasEars = appearance.bubbleStyle == BubbleStyle.BEAR_EAR
    val isThought = appearance.bubbleStyle == BubbleStyle.THOUGHT_CLOUD

    val incomingShape = remember(appearance.bubbleStyle, appearance.bubbleCornerRadiusDp, density) {
        bubbleShapeFor(
            style = appearance.bubbleStyle,
            isFromMe = false,
            isFirstInGroup = true,
            isLastInGroup = true,
            density = density,
            cornerRadiusDp = appearance.bubbleCornerRadiusDp
        )
    }
    val outgoingShape = remember(appearance.bubbleStyle, appearance.bubbleCornerRadiusDp, density) {
        bubbleShapeFor(
            style = appearance.bubbleStyle,
            isFromMe = true,
            isFirstInGroup = true,
            isLastInGroup = true,
            density = density,
            cornerRadiusDp = appearance.bubbleCornerRadiusDp
        )
    }

    val outgoingBg = if (isBoldMode) palette.boldOutgoingBubble else palette.softOutgoingBubble
    val outgoingFg = if (isBoldMode) palette.boldOutgoingText else palette.softOutgoingText
    val outgoingGradient = if (isBoldMode) palette.boldOutgoingGradient else null
    val borderStroke = if (appearance.hairlineBorders) {
        BorderStroke(
            if (isFluffy || hasEars) 1.dp else 0.5.dp,
            palette.accent.copy(alpha = 0.45f)
        )
    } else {
        null
    }
    val incomingBorder = if (appearance.hairlineBorders) {
        BorderStroke(if (isFluffy || hasEars) 1.dp else 0.5.dp, palette.divider)
    } else {
        null
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        color = palette.canvasBg,
        border = BorderStroke(1.dp, palette.divider)
    ) {
        Column {
            // Mini Telegram Top Bar preview
            Surface(color = palette.topBarBg) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = null,
                        tint = palette.topBarContent,
                        modifier = Modifier.size(14.dp)
                    )
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(palette.accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "M",
                            color = palette.onAccent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Maya Lin",
                            color = palette.topBarContent,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                        Text(
                            text = "online",
                            color = palette.topBarSubtitle,
                            fontSize = 9.sp,
                            maxLines = 1
                        )
                    }
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = palette.topBarContent,
                        modifier = Modifier.size(13.dp)
                    )
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = null,
                        tint = palette.topBarContent,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }
            HorizontalDivider(color = palette.divider, thickness = 0.5.dp)

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (isThought) 128.dp else 118.dp)
            ) {
                if (appearance.useTelegramWallpaper && telegramBackground != null) {
                    TelegramBackgroundLayer(
                        background = telegramBackground,
                        isDarkTheme = isDarkTheme,
                        fallbackColor = palette.canvasBg
                    )
                    if (telegramBackground.kind is TelegramBackgroundKind.Fill) {
                        ChatWallpaperCanvas(
                            pattern = appearance.wallpaperPattern,
                            tint = palette.patternTint
                        )
                    }
                } else {
                    ChatWallpaperCanvas(
                        pattern = appearance.wallpaperPattern,
                        tint = palette.patternTint
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // Incoming preview bubble
                    Box(modifier = Modifier.align(Alignment.Start)) {
                        Surface(
                            shape = incomingShape,
                            color = palette.incomingBubble,
                            border = incomingBorder,
                            shadowElevation = if (appearance.hairlineBorders) 0.dp else 0.5.dp
                        ) {
                            Text(
                                text = "Love this ${appearance.chatColorConcept.displayName} vibe!",
                                color = palette.incomingText,
                                fontSize = (appearance.messageFontSizeSp - 2).coerceAtLeast(11).sp,
                                modifier = Modifier
                                    .chatBubbleDecoration(
                                        style = appearance.bubbleStyle,
                                        accentColor = palette.accent,
                                        fgColor = palette.incomingText,
                                        isAccentSurface = false
                                    )
                                    .padding(
                                        start = if (isFluffy) 14.dp else 11.dp,
                                        end = if (isFluffy) 14.dp else 11.dp,
                                        top = if (hasEars) 13.dp else 7.dp,
                                        bottom = 7.dp
                                    )
                            )
                        }
                        if (isThought) {
                            ThoughtCloudPuffTail(
                                isFromMe = false,
                                bgColor = palette.incomingBubble,
                                hairlineBorder = incomingBorder,
                                shadowElevation = 0.5.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .offset(x = 6.dp, y = 9.dp)
                            )
                        }
                    }

                    // Outgoing preview bubble
                    Box(modifier = Modifier.align(Alignment.End)) {
                        Surface(
                            shape = outgoingShape,
                            color = if (outgoingGradient != null) Color.Transparent else outgoingBg,
                            border = borderStroke,
                            shadowElevation = if (appearance.hairlineBorders) 0.dp else 0.5.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .let { base ->
                                        if (outgoingGradient != null) {
                                            base.background(Brush.linearGradient(outgoingGradient))
                                        } else {
                                            base
                                        }
                                    }
                                    .chatBubbleDecoration(
                                        style = appearance.bubbleStyle,
                                        accentColor = palette.accent,
                                        fgColor = outgoingFg,
                                        isAccentSurface = isBoldMode
                                    )
                                    .padding(
                                        start = if (isFluffy) 14.dp else 11.dp,
                                        end = if (isFluffy) 14.dp else 11.dp,
                                        top = if (hasEars) 13.dp else 7.dp,
                                        bottom = 7.dp
                                    ),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Text(
                                    text = "So crisp & cute!",
                                    color = outgoingFg,
                                    fontSize = (appearance.messageFontSizeSp - 2).coerceAtLeast(11).sp
                                )
                                Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    tint = palette.readTick,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                        }
                        if (isThought) {
                            ThoughtCloudPuffTail(
                                isFromMe = true,
                                bgColor = outgoingBg,
                                hairlineBorder = borderStroke,
                                shadowElevation = 0.5.dp,
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .offset(x = (-6).dp, y = 9.dp)
                            )
                        }
                    }
                }
            }

            // Mini Unified Telegram Composer indicator strip
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    color = palette.composerBg,
                    border = if (appearance.hairlineBorders) BorderStroke(0.5.dp, palette.divider) else null
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEmotions,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Message",
                            color = palette.mutedMeta,
                            fontSize = 11.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(13.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeColorGroupRow(
    title: String,
    concepts: List<ChatColorConcept>,
    selectedConcept: ChatColorConcept,
    isDarkTheme: Boolean,
    onSelect: (ChatColorConcept) -> Unit
) {
    val materialScheme = MaterialTheme.colorScheme
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(title, style = MaterialTheme.typography.titleSmall)
    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        contentPadding = PaddingValues(end = 4.dp)
    ) {
        items(concepts, key = { it.name }) { concept ->
                val p = concept.palette(dark = isDarkTheme, materialColorScheme = materialScheme)
                val selected = concept == selectedConcept
                val previewOutColor = if (concept.defaultConfig.bubbleFill == BubbleFillMode.BOLD_ACCENT) {
                    p.boldOutgoingBubble
                } else {
                    p.softOutgoingBubble
                }

                Surface(
                    modifier = Modifier
                        .width(106.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .hapticClickable { onSelect(concept) },
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    border = if (selected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(54.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(p.canvasBg)
                                .border(0.5.dp, p.divider, RoundedCornerShape(12.dp))
                                .padding(6.dp)
                        ) {
                            // Mini incoming bubble
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopStart)
                                    .widthIn(min = 38.dp)
                                    .height(14.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(p.incomingBubble)
                            )
                            // Mini outgoing bubble
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .widthIn(min = 44.dp)
                                    .height(16.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .let { base ->
                                        val grad = if (concept.defaultConfig.bubbleFill == BubbleFillMode.BOLD_ACCENT) {
                                            p.boldOutgoingGradient
                                        } else {
                                            null
                                        }
                                        if (grad != null) base.background(Brush.linearGradient(grad))
                                        else base.background(previewOutColor)
                                    }
                            )
                            if (selected) {
                                Surface(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .size(18.dp),
                                    shape = CircleShape,
                                    color = MaterialTheme.colorScheme.primary
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Rounded.Check,
                                            contentDescription = "Selected",
                                            tint = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                    }
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(p.accent)
                            )
                            Text(
                                text = concept.displayName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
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
private fun TelegramBackgroundPickerRow(
    backgrounds: List<TelegramBackgroundItem>,
    selectedBackgroundId: Long?,
    isDarkTheme: Boolean,
    fallbackColor: Color,
    onSelect: (Long?) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text("Telegram Account Wallpapers", style = MaterialTheme.typography.titleSmall)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = PaddingValues(end = 4.dp)
        ) {
            item(key = "chat_default") {
                val isSelected = selectedBackgroundId == null
                Surface(
                    modifier = Modifier
                        .width(74.dp)
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .hapticClickable { onSelect(null) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = if (isSelected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.RestartAlt,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = "Chat\nDefault",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                            )
                        }
                    }
                }
            }

            items(backgrounds, key = { it.id }) { bg ->
                val isSelected = selectedBackgroundId == bg.id
                Surface(
                    modifier = Modifier
                        .width(74.dp)
                        .height(96.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .hapticClickable { onSelect(bg.id) },
                    shape = RoundedCornerShape(16.dp),
                    border = if (isSelected) {
                        BorderStroke(2.dp, MaterialTheme.colorScheme.primary)
                    } else {
                        BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
                    }
                ) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        TelegramBackgroundLayer(
                            background = bg,
                            isDarkTheme = isDarkTheme,
                            fallbackColor = fallbackColor
                        )
                        if (isSelected) {
                            Surface(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(5.dp)
                                    .size(18.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primary
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = "Selected",
                                        tint = MaterialTheme.colorScheme.onPrimary,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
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
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        NotificationsSettingsSheetContent(
            notifications = notifications,
            onPrivateChange = onPrivateChange,
            onGroupsChange = onGroupsChange,
            onChannelsChange = onChannelsChange,
            onInAppSoundsChange = onInAppSoundsChange,
            onVibrateChange = onVibrateChange,
            onPreviewChange = onPreviewChange
        )
    }
}

@Composable
internal fun NotificationsSettingsSheetContent(
    notifications: NotificationPreferences,
    onPrivateChange: (Boolean) -> Unit,
    onGroupsChange: (Boolean) -> Unit,
    onChannelsChange: (Boolean) -> Unit,
    onInAppSoundsChange: (Boolean) -> Unit,
    onVibrateChange: (Boolean) -> Unit,
    onPreviewChange: (Boolean) -> Unit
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrivacySecuritySheet(
    privacy: PrivacyPreferences,
    onDismiss: () -> Unit,
    onPasscodeChange: (Boolean) -> Unit,
    onChangePasscodeClick: () -> Unit,
    onLockAppNowClick: () -> Unit,
    onBiometricChange: (Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        PrivacySecuritySheetContent(
            privacy = privacy,
            onPasscodeChange = onPasscodeChange,
            onChangePasscodeClick = onChangePasscodeClick,
            onLockAppNowClick = onLockAppNowClick,
            onBiometricChange = onBiometricChange
        )
    }
}

@Composable
internal fun PrivacySecuritySheetContent(
    privacy: PrivacyPreferences,
    onPasscodeChange: (Boolean) -> Unit,
    onChangePasscodeClick: () -> Unit,
    onLockAppNowClick: () -> Unit,
    onBiometricChange: (Boolean) -> Unit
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

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        DataStorageSheetContent(
            storage = storage,
            onClearCache = onClearCache,
            onAutoMobileChange = onAutoMobileChange,
            onAutoWifiChange = onAutoWifiChange,
            onAutoRoamingChange = onAutoRoamingChange
        )
    }
}

@Composable
internal fun DataStorageSheetContent(
    storage: StoragePreferences,
    onClearCache: () -> Unit,
    onAutoMobileChange: (Boolean) -> Unit,
    onAutoWifiChange: (Boolean) -> Unit,
    onAutoRoamingChange: (Boolean) -> Unit
) {
    val totalBytes = storage.totalCacheBytes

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
                        Text("Lavishly Cache", style = MaterialTheme.typography.titleMedium)
                        Text(
                            text = "${storage.formattedTotalSize()} on device",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    OutlinedButton(
                        onClick = onClearCache,
                        enabled = totalBytes > 0L,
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

                StorageRow("Telegram Media Files", storage.formattedTdlibMediaSize())
                StorageRow("App & Update Cache", storage.formattedAppCacheSize())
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
            .hapticClickable { onCheckedChange(!checked) },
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
