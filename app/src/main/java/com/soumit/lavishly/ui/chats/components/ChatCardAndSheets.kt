package com.soumit.lavishly.ui.chats.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.rounded.Archive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MarkChatRead
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.SmartToy
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Unarchive
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.ContactItem
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.components.hapticCombinedClickable
import com.soumit.lavishly.ui.secret.SecretEmerald
import com.soumit.lavishly.ui.secret.formatTimerLabel
import com.soumit.lavishly.ui.theme.ChatColorPalette

@Composable
fun ArchivedChatsExpandableCard(
    archivedChats: List<ChatItem>,
    isExpanded: Boolean,
    onToggleExpand: () -> Unit,
    onChatClick: (ChatItem) -> Unit,
    onChatLongPress: (ChatItem) -> Unit,
    modifier: Modifier = Modifier,
    palette: ChatColorPalette? = null,
    isCompact: Boolean = false
) {
    if (archivedChats.isEmpty()) return

    val totalArchivedUnread = archivedChats.sumOf { it.unreadCount }
    val chevronRotation by animateFloatAsState(
        targetValue = if (isExpanded) 180f else 0f,
        label = "archiveChevron"
    )
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary
    val containerColor = palette?.topBarBg ?: MaterialTheme.colorScheme.surfaceContainerLow

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(24.dp),
        color = containerColor,
        border = BorderStroke(
            0.75.dp,
            (palette?.divider ?: MaterialTheme.colorScheme.outlineVariant).copy(alpha = 0.6f)
        )
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .hapticClickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = if (isCompact) 9.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    modifier = Modifier.size(44.dp),
                    shape = CircleShape,
                    color = accentColor.copy(alpha = 0.14f)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Archive,
                            contentDescription = null,
                            tint = accentColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Archived Chats",
                        style = MaterialTheme.typography.titleMedium,
                        color = palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = archivedChats.joinToString(", ") { it.title },
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (totalArchivedUnread > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = MaterialTheme.colorScheme.surfaceContainerHighest
                    ) {
                        Text(
                            text = totalArchivedUnread.toString(),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Icon(
                    imageVector = Icons.Rounded.ExpandMore,
                    contentDescription = if (isExpanded) "Collapse archived" else "Expand archived",
                    tint = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.rotate(chevronRotation)
                )
            }

            AnimatedVisibility(visible = isExpanded) {
                Column(
                    modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HorizontalDivider(
                        color = (palette?.divider ?: MaterialTheme.colorScheme.outlineVariant).copy(alpha = 0.5f),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp)
                    )
                    archivedChats.forEach { chat ->
                        ExpressiveChatCard(
                            chat = chat,
                            onClick = { onChatClick(chat) },
                            onLongClick = { onChatLongPress(chat) },
                            containerColor = MaterialTheme.colorScheme.surface,
                            palette = palette,
                            isCompact = isCompact
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ExpressiveChatCard(
    chat: ChatItem,
    onClick: () -> Unit,
    onLongClick: () -> Unit,
    modifier: Modifier = Modifier,
    containerColor: Color = if (chat.isPinned) {
        MaterialTheme.colorScheme.surfaceContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerLow
    },
    palette: ChatColorPalette? = null,
    isCompact: Boolean = false,
    hairlineBorders: Boolean = false
) {
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary
    val onAccentColor = palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary
    val readTickColor = palette?.readTick ?: MaterialTheme.colorScheme.primary
    val titleColor = if (chat.chatType == ChatType.SECRET) {
        SecretEmerald
    } else {
        palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface
    }
    val metaColor = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant
    val cardShape = RoundedCornerShape(if (isCompact) 18.dp else 24.dp)
    val cardBg = if (palette != null) {
        if (chat.isPinned) palette.topBarBg else containerColor
    } else {
        containerColor
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(cardShape)
            .hapticCombinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            ),
        shape = cardShape,
        color = cardBg,
        border = if (hairlineBorders && palette != null) {
            BorderStroke(0.5.dp, palette.divider)
        } else {
            null
        },
        tonalElevation = if (chat.isPinned && palette == null) 1.dp else 0.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 14.dp,
                    vertical = if (isCompact) 9.dp else 11.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(13.dp)
        ) {
            ChatAvatarBadge(
                chat = chat,
                badgeBorderColor = cardBg
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        when (chat.chatType) {
                            ChatType.GROUP -> Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = null,
                                tint = metaColor,
                                modifier = Modifier.size(16.dp)
                            )

                            ChatType.CHANNEL -> Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = null,
                                tint = metaColor,
                                modifier = Modifier.size(16.dp)
                            )

                            ChatType.BOT -> Icon(
                                imageVector = Icons.Rounded.SmartToy,
                                contentDescription = null,
                                tint = metaColor,
                                modifier = Modifier.size(15.dp)
                            )

                            ChatType.SECRET -> Icon(
                                imageVector = Icons.Rounded.Lock,
                                contentDescription = "Secret chat",
                                tint = SecretEmerald,
                                modifier = Modifier.size(15.dp)
                            )

                            else -> Unit
                        }

                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = titleColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )

                        if (chat.isVerified) {
                            Icon(
                                imageVector = Icons.Rounded.Verified,
                                contentDescription = "Verified",
                                tint = accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        if (chat.isPremium) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = "Telegram Premium",
                                tint = accentColor,
                                modifier = Modifier.size(14.dp)
                            )
                        }

                        if (chat.isMuted) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.VolumeOff,
                                contentDescription = "Muted",
                                tint = metaColor.copy(alpha = 0.7f),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    }

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (chat.lastMessageFromMe && !chat.isTyping && chat.draftText.isNullOrBlank()) {
                            DeliveryReceiptIcon(
                                status = chat.deliveryStatus,
                                readColor = readTickColor,
                                mutedColor = metaColor
                            )
                        }
                        Text(
                            text = chat.timestamp,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (chat.unreadCount > 0 && !chat.isMuted) accentColor else metaColor
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    when {
                        chat.isTyping -> {
                            Text(
                                text = "typing...",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.Medium,
                                color = accentColor,
                                maxLines = 1,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        !chat.draftText.isNullOrBlank() -> {
                            val draftAnnotated = buildAnnotatedString {
                                withStyle(
                                    SpanStyle(
                                        color = MaterialTheme.colorScheme.error,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                ) {
                                    append("Draft: ")
                                }
                                append(chat.draftText)
                            }
                            Text(
                                text = draftAnnotated,
                                style = MaterialTheme.typography.bodyMedium,
                                color = metaColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        else -> {
                            val previewText = buildAnnotatedString {
                                if (!chat.senderPrefix.isNullOrBlank()) {
                                    withStyle(
                                        SpanStyle(
                                            color = titleColor,
                                            fontWeight = FontWeight.Medium
                                        )
                                    ) {
                                        append("${chat.senderPrefix}: ")
                                    }
                                }
                                append(chat.lastMessage)
                            }
                            Text(
                                text = previewText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = metaColor,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (chat.chatType == ChatType.SECRET && chat.selfDestructSeconds > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = SecretEmerald.copy(alpha = 0.14f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Self-destruct timer",
                                        tint = SecretEmerald,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = formatTimerLabel(chat.selfDestructSeconds),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = SecretEmerald,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }

                        if (chat.unreadMentionCount > 0) {
                            Surface(
                                modifier = Modifier.size(21.dp),
                                shape = CircleShape,
                                color = accentColor
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = "@",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = onAccentColor
                                    )
                                }
                            }
                        }

                        if (chat.unreadReactionCount > 0) {
                            Surface(
                                modifier = Modifier.size(21.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.error.copy(alpha = 0.15f)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = "Unread reactions",
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }

                        if (chat.unreadCount > 0) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = if (chat.isMuted) {
                                    MaterialTheme.colorScheme.surfaceContainerHighest
                                } else {
                                    accentColor
                                }
                            ) {
                                Text(
                                    text = chat.unreadCount.toString(),
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = if (chat.isMuted) {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    } else {
                                        onAccentColor
                                    },
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        } else if (chat.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = "Pinned",
                                tint = metaColor.copy(alpha = 0.75f),
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatAvatarBadge(
    chat: ChatItem,
    badgeBorderColor: Color = MaterialTheme.colorScheme.surface
) {
    TelegramAvatar(
        title = chat.title,
        initials = chat.initials,
        avatarColorHex = chat.avatarColorHex,
        avatarPath = chat.avatarPath,
        size = 52.dp,
        isSavedMessages = chat.chatType == ChatType.SAVED_MESSAGES,
        isOnline = chat.isOnline,
        isSecret = chat.chatType == ChatType.SECRET,
        badgeBorderColor = badgeBorderColor
    )
}

@Composable
private fun DeliveryReceiptIcon(
    status: MessageDeliveryStatus,
    readColor: Color = MaterialTheme.colorScheme.primary,
    mutedColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
) {
    when (status) {
        MessageDeliveryStatus.NONE -> Unit
        MessageDeliveryStatus.SENT -> Icon(
            imageVector = Icons.Rounded.Done,
            contentDescription = "Sent",
            tint = mutedColor,
            modifier = Modifier.size(15.dp)
        )

        MessageDeliveryStatus.READ -> Icon(
            imageVector = Icons.Rounded.DoneAll,
            contentDescription = "Read",
            tint = readColor,
            modifier = Modifier.size(15.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatQuickActionsSheet(
    chat: ChatItem,
    onDismiss: () -> Unit,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        ChatQuickActionsSheetContent(
            chat = chat,
            onTogglePin = onTogglePin,
            onToggleMute = onToggleMute,
            onToggleRead = onToggleRead,
            onToggleArchive = onToggleArchive,
            onDelete = onDelete
        )
    }
}

@Composable
internal fun ChatQuickActionsSheetContent(
    chat: ChatItem,
    onTogglePin: () -> Unit,
    onToggleMute: () -> Unit,
    onToggleRead: () -> Unit,
    onToggleArchive: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    ChatAvatarBadge(chat = chat, badgeBorderColor = MaterialTheme.colorScheme.surfaceContainerHigh)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = chat.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = when {
                                chat.isTyping -> "typing..."
                                chat.statusLabel.isNotBlank() -> chat.statusLabel
                                chat.isOnline -> "online"
                                else -> "last active ${chat.timestamp}"
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = if (chat.isOnline || chat.isTyping) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            }
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Text(
                        text = chat.lastMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        SheetActionRow(
            icon = Icons.Rounded.PushPin,
            label = if (chat.isPinned) "Unpin chat" else "Pin to top",
            onClick = onTogglePin
        )
        SheetActionRow(
            icon = if (chat.isMuted) Icons.Rounded.NotificationsActive else Icons.AutoMirrored.Rounded.VolumeOff,
            label = if (chat.isMuted) "Unmute notifications" else "Mute notifications",
            onClick = onToggleMute
        )
        SheetActionRow(
            icon = if (chat.unreadCount > 0) Icons.Rounded.MarkChatRead else Icons.Rounded.MarkChatUnread,
            label = if (chat.unreadCount > 0) "Mark as read" else "Mark as unread",
            onClick = onToggleRead
        )
        SheetActionRow(
            icon = if (chat.isArchived) Icons.Rounded.Unarchive else Icons.Rounded.Archive,
            label = if (chat.isArchived) "Unarchive chat" else "Archive chat",
            onClick = onToggleArchive
        )
        SheetActionRow(
            icon = Icons.Rounded.DeleteOutline,
            label = "Delete chat",
            tint = MaterialTheme.colorScheme.error,
            onClick = onDelete
        )
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    label: String,
    tint: Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .hapticClickable(onClick = onClick),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = tint)
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = tint
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ComposeNewChatSheet(
    contacts: List<ContactItem>,
    onDismiss: () -> Unit,
    onNewSecretChatClick: () -> Unit,
    onContactSelected: (ContactItem) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        shape = RoundedCornerShape(topStart = 32.dp, topEnd = 32.dp)
    ) {
        ComposeNewChatSheetContent(
            contacts = contacts,
            onNewSecretChatClick = onNewSecretChatClick,
            onContactSelected = onContactSelected
        )
    }
}

@Composable
internal fun ComposeNewChatSheetContent(
    contacts: List<ContactItem>,
    onNewSecretChatClick: () -> Unit,
    onContactSelected: (ContactItem) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 20.dp)
            .padding(bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            text = "New Message",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )

        ComposeShortcutPill(
            icon = Icons.Rounded.Lock,
            label = "New Secret Chat",
            onClick = onNewSecretChatClick,
            modifier = Modifier.fillMaxWidth()
        )

        Text(
            text = "Contacts",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 4.dp)
        )

        LazyColumn(
            contentPadding = PaddingValues(bottom = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(contacts, key = { it.id }) { contact ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .hapticClickable { onContactSelected(contact) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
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
                                color = if (contact.isOnline) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ComposeShortcutPill(
    icon: ImageVector,
    label: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .hapticClickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
                maxLines = 1
            )
        }
    }
}
