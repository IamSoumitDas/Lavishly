package com.soumit.lavishly.ui.chat.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.CheckBox
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Keyboard
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Poll
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonChecked
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SecondaryTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatLayoutMode
import kotlinx.coroutines.delay
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveFloatingComposer(
    draftText: String,
    replyingTo: ChatMessage?,
    editingMessage: ChatMessage?,
    isRecordingVoice: Boolean,
    recordingSeconds: Int,
    isEmojiPanelOpen: Boolean,
    onDraftChange: (String) -> Unit,
    onToggleEmojiPanel: () -> Unit,
    onOpenAttachments: () -> Unit,
    onSendClick: () -> Unit,
    onSendSilentClick: () -> Unit,
    onStartRecording: () -> Unit,
    onCancelRecording: () -> Unit,
    onSendRecording: () -> Unit,
    onClearReplyOrEdit: () -> Unit,
    onAppendEmoji: (String) -> Unit,
    onSendSticker: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    appearance: AppearancePreferences? = null,
    palette: ChatColorPalette? = null,
    onCameraClick: () -> Unit = {},
    isVideoNoteMode: Boolean = false,
    onToggleRecordMode: () -> Unit = {},
    onStartVideoNoteRecording: () -> Unit = {},
    onOpenSchedulePicker: () -> Unit = {}
) {
    val haptics = LocalHapticFeedback.current
    val layoutMode = appearance?.chatLayoutMode ?: ChatLayoutMode.TELEGRAM
    val hairlineBorders = appearance?.hairlineBorders ?: false
    val composerBg = palette?.composerBg ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val composerText = palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface
    val mutedColor = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary
    val onAccentColor = palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary
    val dividerColor = palette?.divider ?: MaterialTheme.colorScheme.outlineVariant
    val borderStroke = if (palette != null && hairlineBorders) BorderStroke(0.5.dp, dividerColor) else null
    val shadowElev = if (palette != null && hairlineBorders) 0.dp else 1.dp

    var sendOptionsExpanded by remember { mutableStateOf(false) }
    var showModeQuickActionPill by remember { mutableStateOf(false) }

    LaunchedEffect(showModeQuickActionPill, isVideoNoteMode) {
        if (showModeQuickActionPill) {
            delay(3_200L)
            showModeQuickActionPill = false
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AnimatedVisibility(visible = replyingTo != null || editingMessage != null) {
            val isEditing = editingMessage != null
            val title = if (isEditing) "Edit Message" else "Reply to ${replyingTo?.senderName.orEmpty()}"
            val snippet = (editingMessage ?: replyingTo)?.previewSnippet().orEmpty()

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = composerBg,
                border = borderStroke,
                tonalElevation = if (palette != null) 0.dp else 2.dp,
                shadowElevation = shadowElev,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (isEditing) Icons.Rounded.Edit else Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(28.dp)
                            .clip(RoundedCornerShape(50))
                            .background(accentColor)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.labelLarge,
                            color = accentColor,
                            maxLines = 1
                        )
                        Text(
                            text = snippet,
                            style = MaterialTheme.typography.bodySmall,
                            color = mutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onClearReplyOrEdit,
                        modifier = Modifier.size(28.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = "Cancel",
                            tint = mutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }

        AnimatedVisibility(
            visible = showModeQuickActionPill &&
                layoutMode == ChatLayoutMode.TELEGRAM &&
                !isRecordingVoice &&
                draftText.isBlank(),
            modifier = Modifier.align(Alignment.End)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = composerBg,
                border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.4f)),
                shadowElevation = 2.dp,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable {
                        showModeQuickActionPill = false
                        if (isVideoNoteMode) {
                            onStartVideoNoteRecording()
                        } else {
                            onStartRecording()
                        }
                    }
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isVideoNoteMode) Icons.Rounded.RadioButtonChecked else Icons.Rounded.Mic,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = if (isVideoNoteMode) {
                            "Video message • Tap to record"
                        } else {
                            "Voice note • Tap to record"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = composerText
                    )
                }
            }
        }

        AnimatedContent(
            targetState = isRecordingVoice,
            label = "composerRecordingSwitch"
        ) { recording ->
            if (recording) {
                VoiceRecordingBar(
                    seconds = recordingSeconds,
                    composerBg = composerBg,
                    textColor = composerText,
                    mutedColor = mutedColor,
                    accentColor = accentColor,
                    onAccentColor = onAccentColor,
                    onCancel = onCancelRecording,
                    onSend = onSendRecording
                )
            } else {
                val hasText = draftText.isNotBlank()
                val emojiIcon = if (isEmojiPanelOpen) {
                    Icons.Rounded.Keyboard
                } else {
                    Icons.Rounded.EmojiEmotions
                }

                when (layoutMode) {
                    // Matches Telegram ChatActivityEnterView:
                    // [Emoji/Stickers] [Input Field] [Attach] [Mic <-> Video Note / Send]
                    ChatLayoutMode.TELEGRAM -> {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(26.dp),
                            color = composerBg,
                            border = borderStroke,
                            shadowElevation = shadowElev,
                            tonalElevation = if (palette != null) 0.dp else 2.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = onToggleEmojiPanel,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = emojiIcon,
                                        contentDescription = "Emoji & Stickers",
                                        tint = if (isEmojiPanelOpen) accentColor else mutedColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                ComposerInputField(
                                    draftText = draftText,
                                    onDraftChange = onDraftChange,
                                    textColor = composerText,
                                    placeholderColor = mutedColor,
                                    cursorColor = accentColor,
                                    modifier = Modifier
                                        .weight(1f)
                                        .padding(horizontal = 2.dp)
                                )

                                IconButton(
                                    onClick = onOpenAttachments,
                                    modifier = Modifier.size(40.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AttachFile,
                                        contentDescription = "Attach media",
                                        tint = mutedColor,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }

                                Box {
                                    Surface(
                                        modifier = Modifier
                                            .padding(end = 2.dp)
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .combinedClickable(
                                                onClick = {
                                                    if (hasText) {
                                                        onSendClick()
                                                    } else {
                                                        haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                                        onToggleRecordMode()
                                                        showModeQuickActionPill = true
                                                    }
                                                },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    if (hasText) {
                                                        sendOptionsExpanded = true
                                                    } else {
                                                        showModeQuickActionPill = false
                                                        if (isVideoNoteMode) {
                                                            onStartVideoNoteRecording()
                                                        } else {
                                                            onStartRecording()
                                                        }
                                                    }
                                                }
                                            ),
                                        shape = CircleShape,
                                        color = if (hasText) accentColor else accentColor.copy(alpha = 0.14f),
                                        contentColor = if (hasText) onAccentColor else accentColor
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            AnimatedContent(
                                                targetState = when {
                                                    hasText -> 0
                                                    isVideoNoteMode -> 2
                                                    else -> 1
                                                },
                                                label = "telegramSendOrRecordIcon"
                                            ) { iconMode ->
                                                Icon(
                                                    imageVector = when (iconMode) {
                                                        0 -> Icons.AutoMirrored.Rounded.Send
                                                        2 -> Icons.Rounded.Videocam
                                                        else -> Icons.Rounded.Mic
                                                    },
                                                    contentDescription = when (iconMode) {
                                                        0 -> "Send (long press for silent or schedule)"
                                                        2 -> "Video note mode (tap to switch, hold to record)"
                                                        else -> "Voice note mode (tap to switch, hold to record)"
                                                    },
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }

                                    SendLongPressMenu(
                                        expanded = sendOptionsExpanded && hasText,
                                        onDismiss = { sendOptionsExpanded = false },
                                        onSendSilent = {
                                            sendOptionsExpanded = false
                                            onSendSilentClick()
                                        },
                                        onSchedule = {
                                            sendOptionsExpanded = false
                                            onOpenSchedulePicker()
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Matches WhatsApp Android composer:
                    // ([Emoji] [Input Field] [Attach] [Camera]) + (Mic / Send FAB)
                    ChatLayoutMode.WHATSAPP -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(26.dp),
                                color = composerBg,
                                border = borderStroke,
                                shadowElevation = shadowElev,
                                tonalElevation = if (palette != null) 0.dp else 2.dp
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 4.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(onClick = onToggleEmojiPanel) {
                                        Icon(
                                            imageVector = emojiIcon,
                                            contentDescription = "Emoji & Stickers",
                                            tint = if (isEmojiPanelOpen) accentColor else mutedColor
                                        )
                                    }

                                    ComposerInputField(
                                        draftText = draftText,
                                        onDraftChange = onDraftChange,
                                        textColor = composerText,
                                        placeholderColor = mutedColor,
                                        cursorColor = accentColor,
                                        modifier = Modifier.weight(1f)
                                    )

                                    IconButton(onClick = onOpenAttachments) {
                                        Icon(
                                            imageVector = Icons.Rounded.AttachFile,
                                            contentDescription = "Attach media",
                                            tint = mutedColor
                                        )
                                    }

                                    if (!hasText) {
                                        IconButton(onClick = onCameraClick) {
                                            Icon(
                                                imageVector = Icons.Rounded.CameraAlt,
                                                contentDescription = "Take photo with camera",
                                                tint = mutedColor
                                            )
                                        }
                                    }
                                }
                            }

                            Box {
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .combinedClickable(
                                            onClick = {
                                                if (hasText) onSendClick() else onStartRecording()
                                            },
                                            onLongClick = {
                                                if (hasText) {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    sendOptionsExpanded = true
                                                }
                                            }
                                        ),
                                    shape = CircleShape,
                                    color = accentColor,
                                    contentColor = onAccentColor,
                                    shadowElevation = 1.dp
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (hasText) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                                            contentDescription = if (hasText) {
                                                "Send (long press for silent or schedule)"
                                            } else {
                                                "Record voice message"
                                            },
                                            modifier = Modifier.size(21.dp)
                                        )
                                    }
                                }

                                SendLongPressMenu(
                                    expanded = sendOptionsExpanded && hasText,
                                    onDismiss = { sendOptionsExpanded = false },
                                    onSendSilent = {
                                        sendOptionsExpanded = false
                                        onSendSilentClick()
                                    },
                                    onSchedule = {
                                        sendOptionsExpanded = false
                                        onOpenSchedulePicker()
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        AnimatedVisibility(visible = isEmojiPanelOpen) {
            EmojiAndStickerPanel(
                onEmojiClick = onAppendEmoji,
                onStickerClick = onSendSticker
            )
        }
    }
}

@Composable
private fun SendLongPressMenu(
    expanded: Boolean,
    onDismiss: () -> Unit,
    onSendSilent: () -> Unit,
    onSchedule: () -> Unit
) {
    DropdownMenu(
        expanded = expanded,
        onDismissRequest = onDismiss
    ) {
        DropdownMenuItem(
            text = { Text("Send Without Sound") },
            leadingIcon = {
                Icon(Icons.AutoMirrored.Rounded.VolumeOff, contentDescription = null)
            },
            onClick = onSendSilent
        )
        DropdownMenuItem(
            text = { Text("Schedule Message") },
            leadingIcon = {
                Icon(Icons.Rounded.Schedule, contentDescription = null)
            },
            onClick = onSchedule
        )
    }
}

@Composable
private fun ComposerInputField(
    draftText: String,
    onDraftChange: (String) -> Unit,
    textColor: Color,
    placeholderColor: Color,
    cursorColor: Color,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(vertical = 8.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        if (draftText.isEmpty()) {
            Text(
                text = "Message",
                style = MaterialTheme.typography.bodyLarge,
                color = placeholderColor
            )
        }
        BasicTextField(
            value = draftText,
            onValueChange = onDraftChange,
            maxLines = 5,
            textStyle = MaterialTheme.typography.bodyLarge.copy(
                color = textColor
            ),
            cursorBrush = SolidColor(cursorColor),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun VoiceRecordingBar(
    seconds: Int,
    composerBg: Color,
    textColor: Color,
    mutedColor: Color,
    accentColor: Color,
    onAccentColor: Color,
    onCancel: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val pulseTransition = rememberInfiniteTransition(label = "micPulse")
    val dotAlpha by pulseTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "pulseAlpha"
    )

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = composerBg,
        tonalElevation = 2.dp,
        modifier = modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .alpha(dotAlpha)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.error)
                )
                Text(
                    text = ChatMessage.formatDuration(seconds),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor
                )
                Text(
                    text = "Recording voice...",
                    style = MaterialTheme.typography.bodyMedium,
                    color = mutedColor
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TextButton(onClick = onCancel) {
                    Text("Cancel", color = MaterialTheme.colorScheme.error)
                }
                Surface(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onSend),
                    shape = CircleShape,
                    color = accentColor
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.Send,
                            contentDescription = "Send voice message",
                            tint = onAccentColor,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun EmojiAndStickerPanel(
    onEmojiClick: (String) -> Unit,
    onStickerClick: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    val emojis = remember {
        listOf(
            "😀", "😂", "🥹", "😍", "🤩", "😎", "🥳", "🤔",
            "🙌", "👍", "🔥", "❤️", "✨", "🎉", "🚀", "👀",
            "💯", "🙏", "🤝", "☕", "🎧", "📱", "💡", "⚡"
        )
    }
    val stickers = remember {
        listOf(
            "🦊" to "Cozy Fox",
            "🚀" to "Ship It!",
            "🎉" to "Congrats!",
            "☕" to "Coffee Break",
            "🔥" to "Pure Fire",
            "💎" to "Lavish"
        )
    }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            SecondaryTabRow(
                selectedTabIndex = selectedTab,
                containerColor = Color.Transparent
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Emoji") }
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Stickers") }
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            if (selectedTab == 0) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    emojis.forEach { emoji ->
                        Surface(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onEmojiClick(emoji) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surface
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(text = emoji, fontSize = 22.sp)
                            }
                        }
                    }
                }
            } else {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    stickers.forEach { (emoji, label) ->
                        Surface(
                            modifier = Modifier
                                .clip(RoundedCornerShape(16.dp))
                                .clickable { onStickerClick(emoji, label) },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                        ) {
                            Column(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(text = emoji, fontSize = 30.sp)
                                Text(
                                    text = label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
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
fun AttachmentPickerSheet(
    onDismiss: () -> Unit,
    onOpenPollCreator: () -> Unit,
    onPickPhoto: () -> Unit = {},
    onPickDocument: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        AttachmentPickerSheetContent(
            onOpenPollCreator = onOpenPollCreator,
            onPickPhoto = onPickPhoto,
            onPickDocument = onPickDocument
        )
    }
}

@Composable
internal fun AttachmentPickerSheetContent(
    onOpenPollCreator: () -> Unit,
    onPickPhoto: () -> Unit = {},
    onPickDocument: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "Share to Chat",
            style = MaterialTheme.typography.titleLarge
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AttachmentTile(
                icon = Icons.Rounded.PhotoLibrary,
                label = "Photo",
                tint = Color(0xFF006494),
                onClick = onPickPhoto,
                modifier = Modifier.weight(1f)
            )
            AttachmentTile(
                icon = Icons.Rounded.Description,
                label = "Document",
                tint = Color(0xFF006B5E),
                onClick = onPickDocument,
                modifier = Modifier.weight(1f)
            )
            AttachmentTile(
                icon = Icons.Rounded.Poll,
                label = "Poll",
                tint = Color(0xFF984061),
                onClick = onOpenPollCreator,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun AttachmentTile(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Column(
            modifier = Modifier.padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(44.dp),
                shape = CircleShape,
                color = tint.copy(alpha = 0.16f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(imageVector = icon, contentDescription = null, tint = tint)
                }
            }
            Text(text = label, style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun CreatePollDialog(
    onDismiss: () -> Unit,
    onCreatePoll: (question: String, options: List<String>, isAnonymous: Boolean) -> Unit
) {
    Dialog(onDismissRequest = onDismiss) {
        CreatePollDialogContent(
            onDismiss = onDismiss,
            onCreatePoll = onCreatePoll
        )
    }
}

@Composable
internal fun CreatePollDialogContent(
    onDismiss: () -> Unit,
    onCreatePoll: (question: String, options: List<String>, isAnonymous: Boolean) -> Unit
) {
    var question by remember { mutableStateOf("") }
    val options = remember { mutableStateListOf("", "") }
    var isAnonymous by remember { mutableStateOf(true) }

    Surface(
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 6.dp
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "New Poll",
                style = MaterialTheme.typography.titleLarge
            )

            OutlinedTextField(
                value = question,
                onValueChange = { question = it },
                label = { Text("Ask a question") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            )

            options.forEachIndexed { index, value ->
                OutlinedTextField(
                    value = value,
                    onValueChange = { options[index] = it },
                    label = { Text("Option ${index + 1}") },
                    singleLine = true,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (options.size < 4) {
                TextButton(onClick = { options.add("") }) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Add an option")
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Anonymous Voting", style = MaterialTheme.typography.bodyMedium)
                Switch(checked = isAnonymous, onCheckedChange = { isAnonymous = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel")
                }
                Spacer(modifier = Modifier.width(8.dp))
                Button(
                    onClick = { onCreatePoll(question, options.toList(), isAnonymous) },
                    enabled = question.isNotBlank() && options.count { it.isNotBlank() } >= 2,
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Text("Create")
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MessageContextActionsSheet(
    message: ChatMessage,
    allowForward: Boolean = true,
    onDismiss: () -> Unit,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onPinToggle: () -> Unit,
    onForward: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        MessageContextActionsSheetContent(
            message = message,
            allowForward = allowForward,
            onReact = onReact,
            onReply = onReply,
            onCopy = onCopy,
            onEdit = onEdit,
            onPinToggle = onPinToggle,
            onForward = onForward,
            onSelect = onSelect,
            onDelete = onDelete
        )
    }
}

@Composable
internal fun MessageContextActionsSheetContent(
    message: ChatMessage,
    allowForward: Boolean = true,
    onReact: (String) -> Unit,
    onReply: () -> Unit,
    onCopy: () -> Unit,
    onEdit: () -> Unit,
    onPinToggle: () -> Unit,
    onForward: () -> Unit,
    onSelect: () -> Unit,
    onDelete: () -> Unit
) {
    val quickEmojis = remember { listOf("❤️", "👍", "🔥", "😂", "😮", "😢", "🙏") }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 26.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                quickEmojis.forEach { emoji ->
                    val isActive = message.reactions.any { it.emoji == emoji && it.isSelectedByMe }
                    Surface(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .clickable { onReact(emoji) },
                        shape = CircleShape,
                        color = if (isActive) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            Color.Transparent
                        }
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(text = emoji, fontSize = 22.sp)
                        }
                    }
                }
            }
        }

        MessageSheetAction(Icons.AutoMirrored.Rounded.Reply, "Reply", onClick = onReply)
        if (message.content is MessageContent.Text) {
            MessageSheetAction(Icons.Rounded.ContentCopy, "Copy Text", onClick = onCopy)
        }
        if (message.isFromMe && message.content is MessageContent.Text) {
            MessageSheetAction(Icons.Rounded.Edit, "Edit", onClick = onEdit)
        }
        MessageSheetAction(
            Icons.Rounded.PushPin,
            if (message.isPinned) "Unpin Message" else "Pin Message",
            onClick = onPinToggle
        )
        if (allowForward) {
            MessageSheetAction(Icons.AutoMirrored.Rounded.Forward, "Forward", onClick = onForward)
        }
        MessageSheetAction(Icons.Rounded.CheckBox, "Select", onClick = onSelect)
        MessageSheetAction(
            icon = Icons.Rounded.DeleteOutline,
            label = "Delete",
            tint = MaterialTheme.colorScheme.error,
            onClick = onDelete
        )
    }
}

@Composable
private fun MessageSheetAction(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint)
            Text(text = label, style = MaterialTheme.typography.bodyLarge, color = tint)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForwardMessageSheet(
    targets: List<ChatItem>,
    onDismiss: () -> Unit,
    onSelectTarget: (ChatItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ForwardMessageSheetContent(
            targets = targets,
            onSelectTarget = onSelectTarget
        )
    }
}

@Composable
internal fun ForwardMessageSheetContent(
    targets: List<ChatItem>,
    onSelectTarget: (ChatItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(text = "Forward to...", style = MaterialTheme.typography.titleLarge)

        LazyColumn(
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(targets, key = { it.id }) { target ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onSelectTarget(target) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(42.dp),
                            shape = CircleShape,
                            color = Color(target.avatarColorHex)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(target.initials, color = Color.White, fontWeight = FontWeight.Bold)
                            }
                        }
                        Text(
                            text = target.title,
                            style = MaterialTheme.typography.bodyLarge,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatProfileInfoSheet(
    chat: ChatItem,
    messages: List<ChatMessage>,
    onDismiss: () -> Unit,
    onToggleMute: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMediaGallery: () -> Unit = {}
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        ChatProfileInfoSheetContent(
            chat = chat,
            messages = messages,
            onToggleMute = onToggleMute,
            onOpenSearch = onOpenSearch,
            onOpenMediaGallery = onOpenMediaGallery
        )
    }
}

@Composable
internal fun ChatProfileInfoSheetContent(
    chat: ChatItem,
    messages: List<ChatMessage>,
    onToggleMute: () -> Unit,
    onOpenSearch: () -> Unit,
    onOpenMediaGallery: () -> Unit = {}
) {
    val mediaCount = messages.count { it.content is MessageContent.Photo }
    val filesCount = messages.count { it.content is MessageContent.Document }
    val voiceCount = messages.count {
        it.content is MessageContent.VoiceNote || it.content is MessageContent.VideoNote
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.size(78.dp),
            shape = CircleShape,
            color = Color(chat.avatarColorHex)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Text(
                    text = chat.initials,
                    style = MaterialTheme.typography.headlineMedium,
                    color = Color.White
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = chat.title, style = MaterialTheme.typography.titleLarge)
            Text(
                text = if (chat.isOnline) "online" else "cloud chat • ${chat.chatType.name.lowercase().replace('_', ' ')}",
                style = MaterialTheme.typography.bodyMedium,
                color = if (chat.isOnline) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedButton(
                onClick = onToggleMute,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = if (chat.isMuted) Icons.Rounded.NotificationsActive else Icons.AutoMirrored.Rounded.VolumeOff,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(if (chat.isMuted) "Unmute" else "Mute")
            }
            OutlinedButton(
                onClick = onOpenSearch,
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Search")
            }
        }

        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Shared Content", style = MaterialTheme.typography.titleMedium)
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = mediaCount > 0, onClick = onOpenMediaGallery)
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Photos & Media: $mediaCount", style = MaterialTheme.typography.bodyMedium)
                    if (mediaCount > 0) {
                        Text(
                            "View Gallery",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
                Text("Documents & Files: $filesCount", style = MaterialTheme.typography.bodyMedium)
                Text("Voice & Video Messages: $voiceCount", style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleMessageSheet(
    messagePreview: String,
    allowSendWhenOnline: Boolean,
    onDismiss: () -> Unit,
    onConfirmSchedule: (scheduleAtEpochSeconds: Long?, sendWhenOnline: Boolean) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }

    val nowSeconds = remember { System.currentTimeMillis() / 1000L }
    val tonightEpoch = remember {
        Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 20)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            if (timeInMillis <= System.currentTimeMillis() + 60_000L) {
                add(Calendar.DAY_OF_YEAR, 1)
            }
        }.timeInMillis / 1000L
    }
    val tomorrowMorningEpoch = remember {
        Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 1)
            set(Calendar.HOUR_OF_DAY, 9)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
        }.timeInMillis / 1000L
    }
    val timeFormat = remember { SimpleDateFormat("EEE, MMM d 'at' HH:mm", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = "Schedule Message",
                style = MaterialTheme.typography.titleLarge
            )
            Text(
                text = "\"$messagePreview\"",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

            MessageSheetAction(
                icon = Icons.Rounded.Schedule,
                label = "In 15 minutes (${timeFormat.format(Date((nowSeconds + 900L) * 1000L))})",
                onClick = { onConfirmSchedule(nowSeconds + 900L, false) }
            )
            MessageSheetAction(
                icon = Icons.Rounded.Schedule,
                label = "In 1 hour (${timeFormat.format(Date((nowSeconds + 3600L) * 1000L))})",
                onClick = { onConfirmSchedule(nowSeconds + 3600L, false) }
            )
            MessageSheetAction(
                icon = Icons.Rounded.Schedule,
                label = "Evening (${timeFormat.format(Date(tonightEpoch * 1000L))})",
                onClick = { onConfirmSchedule(tonightEpoch, false) }
            )
            MessageSheetAction(
                icon = Icons.Rounded.Schedule,
                label = "Tomorrow morning (${timeFormat.format(Date(tomorrowMorningEpoch * 1000L))})",
                onClick = { onConfirmSchedule(tomorrowMorningEpoch, false) }
            )
            if (allowSendWhenOnline) {
                MessageSheetAction(
                    icon = Icons.Rounded.Wifi,
                    label = "Send when online",
                    tint = MaterialTheme.colorScheme.primary,
                    onClick = { onConfirmSchedule(null, true) }
                )
            }
            MessageSheetAction(
                icon = Icons.Rounded.Edit,
                label = "Pick custom date & time...",
                tint = MaterialTheme.colorScheme.primary,
                onClick = { showDatePicker = true }
            )
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        selectedDateMillis = datePickerState.selectedDateMillis ?: System.currentTimeMillis()
                        showDatePicker = false
                        showTimePicker = true
                    }
                ) {
                    Text("Next")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showTimePicker) {
        val calNow = remember { Calendar.getInstance().apply { add(Calendar.MINUTE, 10) } }
        val timePickerState = rememberTimePickerState(
            initialHour = calNow.get(Calendar.HOUR_OF_DAY),
            initialMinute = calNow.get(Calendar.MINUTE),
            is24Hour = true
        )
        Dialog(onDismissRequest = { showTimePicker = false }) {
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Choose send time",
                        style = MaterialTheme.typography.titleMedium
                    )
                    TimePicker(state = timePickerState)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { showTimePicker = false }) {
                            Text("Cancel")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val utcCal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
                                    timeInMillis = selectedDateMillis ?: System.currentTimeMillis()
                                }
                                val localCal = Calendar.getInstance().apply {
                                    set(Calendar.YEAR, utcCal.get(Calendar.YEAR))
                                    set(Calendar.MONTH, utcCal.get(Calendar.MONTH))
                                    set(Calendar.DAY_OF_MONTH, utcCal.get(Calendar.DAY_OF_MONTH))
                                    set(Calendar.HOUR_OF_DAY, timePickerState.hour)
                                    set(Calendar.MINUTE, timePickerState.minute)
                                    set(Calendar.SECOND, 0)
                                }
                                val minAllowed = (System.currentTimeMillis() / 1000L) + 30L
                                val chosen = (localCal.timeInMillis / 1000L).coerceAtLeast(minAllowed)
                                showTimePicker = false
                                onConfirmSchedule(chosen, false)
                            }
                        ) {
                            Text("Schedule")
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduledMessagesQueueSheet(
    scheduledMessages: List<ChatMessage>,
    onDismiss: () -> Unit,
    onSendNow: (String) -> Unit,
    onDelete: (String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val dateFormat = remember { SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "Scheduled Messages (${scheduledMessages.size})",
                style = MaterialTheme.typography.titleLarge
            )

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(scheduledMessages, key = { it.id }) { msg ->
                    val whenLabel = when {
                        msg.scheduleWhenOnline -> "Send when online"
                        msg.scheduledForEpochSeconds != null ->
                            "Scheduled for ${dateFormat.format(Date(msg.scheduledForEpochSeconds * 1000L))}"
                        else -> "Scheduled"
                    }
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = whenLabel,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = msg.previewSnippet(),
                                style = MaterialTheme.typography.bodyLarge
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { onDelete(msg.id) }) {
                                    Text("Delete", color = MaterialTheme.colorScheme.error)
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Button(
                                    onClick = { onSendNow(msg.id) },
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Send Now")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
