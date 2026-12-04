package com.soumit.lavishly.ui.chats.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Badge
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.PrimaryScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.chats.ChatFolder
import com.soumit.lavishly.data.chats.StoryItem
import com.soumit.lavishly.data.chats.TelegramChatFolder
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.components.hapticClickable
import com.soumit.lavishly.ui.theme.ChatColorPalette
import java.io.File

@Composable
fun ExpressiveDockedSearchBar(
    query: String,
    userInitials: String,
    userAvatarColorHex: Long,
    onQueryChange: (String) -> Unit,
    onMenuClick: () -> Unit,
    onAvatarClick: () -> Unit,
    modifier: Modifier = Modifier,
    userAvatarPath: String? = null,
    palette: ChatColorPalette? = null
) {
    val containerColor = palette?.composerBg ?: MaterialTheme.colorScheme.surfaceContainerHigh
    val contentColor = palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface
    val mutedColor = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        shape = RoundedCornerShape(28.dp),
        color = containerColor,
        tonalElevation = if (palette != null) 0.dp else 2.dp,
        border = palette?.let { BorderStroke(0.5.dp, it.divider) }
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onMenuClick) {
                Icon(
                    imageVector = Icons.Rounded.Menu,
                    contentDescription = "Open navigation menu",
                    tint = contentColor
                )
            }

            Box(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = 4.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (query.isEmpty()) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = mutedColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Search Lavishly",
                            style = MaterialTheme.typography.bodyLarge,
                            color = mutedColor,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(color = contentColor),
                    cursorBrush = SolidColor(accentColor),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (query.isNotEmpty()) {
                IconButton(onClick = { onQueryChange("") }) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Clear search",
                        tint = mutedColor
                    )
                }
            }

            TelegramAvatar(
                title = "My Profile",
                initials = userInitials,
                avatarColorHex = userAvatarColorHex,
                avatarPath = userAvatarPath,
                size = 36.dp,
                modifier = Modifier
                    .padding(end = 6.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onAvatarClick)
            )
        }
    }
}

@Composable
fun StoriesStrip(
    stories: List<StoryItem>,
    onStoryClick: (StoryItem) -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = MaterialTheme.colorScheme.primary
) {
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(stories, key = { it.id }) { story ->
            StoryAvatarTile(
                story = story,
                accentColor = accentColor,
                onClick = { onStoryClick(story) }
            )
        }
    }
}

@Composable
private fun StoryAvatarTile(
    story: StoryItem,
    accentColor: Color,
    onClick: () -> Unit
) {
    val ringBrush = if (story.hasUnseen) {
        Brush.linearGradient(
            colors = listOf(
                accentColor,
                MaterialTheme.colorScheme.tertiary
            )
        )
    } else {
        SolidColor(MaterialTheme.colorScheme.outlineVariant)
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .width(64.dp)
            .clip(RoundedCornerShape(16.dp))
            .hapticClickable(onClick = onClick)
            .padding(vertical = 2.dp)
    ) {
        Box(contentAlignment = Alignment.BottomEnd) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .border(
                        width = if (story.hasUnseen) 2.5.dp else 1.5.dp,
                        brush = ringBrush,
                        shape = CircleShape
                    )
                    .padding(4.dp),
                contentAlignment = Alignment.Center
            ) {
                TelegramAvatar(
                    title = story.authorName,
                    initials = story.initials,
                    avatarColorHex = story.avatarColorHex,
                    avatarPath = story.avatarPath,
                    size = 50.dp
                )
            }

            if (story.isOwnStory) {
                Surface(
                    modifier = Modifier.size(20.dp),
                    shape = CircleShape,
                    color = accentColor,
                    border = BorderStroke(2.dp, MaterialTheme.colorScheme.background)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "Add story",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(5.dp))

        Text(
            text = story.authorName,
            style = MaterialTheme.typography.labelMedium,
            color = if (story.hasUnseen) {
                MaterialTheme.colorScheme.onSurface
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun TelegramFolderTabRow(
    telegramFolders: List<TelegramChatFolder>,
    selectedTelegramFolderId: Int?,
    selectedFallbackFolder: ChatFolder,
    fallbackFolderCounts: Map<ChatFolder, Int>,
    totalUnreadCount: Int,
    palette: ChatColorPalette,
    onTelegramFolderSelected: (Int?) -> Unit,
    onFallbackFolderSelected: (ChatFolder) -> Unit,
    modifier: Modifier = Modifier
) {
    if (telegramFolders.isNotEmpty()) {
        val selectedIndex = if (selectedTelegramFolderId == null) {
            0
        } else {
            val idx = telegramFolders.indexOfFirst { it.id == selectedTelegramFolderId }
            if (idx >= 0) idx + 1 else 0
        }

        Column(modifier = modifier.fillMaxWidth()) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = Color.Transparent,
                contentColor = palette.accent,
                edgePadding = 12.dp,
                divider = {},
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedIndex, matchContentSize = true),
                        height = 3.dp,
                        color = palette.accent
                    )
                }
            ) {
                TelegramTabItem(
                    label = "All Chats",
                    unreadCount = totalUnreadCount,
                    selected = selectedIndex == 0,
                    palette = palette,
                    onClick = { onTelegramFolderSelected(null) }
                )
                telegramFolders.forEachIndexed { index, folder ->
                    val isSel = selectedIndex == index + 1
                    TelegramTabItem(
                        label = folder.title,
                        unreadCount = folder.unreadCount,
                        selected = isSel,
                        palette = palette,
                        onClick = { onTelegramFolderSelected(folder.id) }
                    )
                }
            }
            HorizontalDivider(color = palette.divider.copy(alpha = 0.5f), thickness = 0.5.dp)
        }
    } else {
        val folders = ChatFolder.entries
        val selectedIndex = folders.indexOf(selectedFallbackFolder).coerceAtLeast(0)
        Column(modifier = modifier.fillMaxWidth()) {
            PrimaryScrollableTabRow(
                selectedTabIndex = selectedIndex,
                containerColor = Color.Transparent,
                contentColor = palette.accent,
                edgePadding = 12.dp,
                divider = {},
                indicator = {
                    TabRowDefaults.PrimaryIndicator(
                        modifier = Modifier.tabIndicatorOffset(selectedIndex, matchContentSize = true),
                        height = 3.dp,
                        color = palette.accent
                    )
                }
            ) {
                folders.forEachIndexed { index, folder ->
                    val unread = if (folder == ChatFolder.ALL) {
                        totalUnreadCount
                    } else {
                        fallbackFolderCounts[folder] ?: 0
                    }
                    TelegramTabItem(
                        label = folder.label,
                        unreadCount = unread,
                        selected = index == selectedIndex,
                        palette = palette,
                        onClick = { onFallbackFolderSelected(folder) }
                    )
                }
            }
            HorizontalDivider(color = palette.divider.copy(alpha = 0.5f), thickness = 0.5.dp)
        }
    }
}

@Composable
private fun TelegramTabItem(
    label: String,
    unreadCount: Int,
    selected: Boolean,
    palette: ChatColorPalette,
    onClick: () -> Unit
) {
    Tab(
        selected = selected,
        onClick = onClick,
        text = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                    color = if (selected) palette.accent else palette.mutedMeta,
                    maxLines = 1
                )
                if (unreadCount > 0) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (selected) palette.accent else palette.mutedMeta.copy(alpha = 0.22f)
                    ) {
                        Text(
                            text = unreadCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) palette.onAccent else palette.mutedMeta,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    )
}

@Composable
fun FolderFilterRow(
    selectedFolder: ChatFolder,
    folderCounts: Map<ChatFolder, Int>,
    onFolderSelected: (ChatFolder) -> Unit,
    modifier: Modifier = Modifier,
    palette: ChatColorPalette? = null
) {
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary
    val onAccentColor = palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary

    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(ChatFolder.entries, key = { it.name }) { folder ->
            val selected = folder == selectedFolder
            val unread = folderCounts[folder] ?: 0
            FilterChip(
                selected = selected,
                onClick = { onFolderSelected(folder) },
                shape = RoundedCornerShape(50),
                label = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(folder.label)
                        if (unread > 0 && folder != ChatFolder.ALL) {
                            Badge(
                                containerColor = if (selected) accentColor else MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = if (selected) onAccentColor else MaterialTheme.colorScheme.onSurfaceVariant
                            ) {
                                Text(unread.toString())
                            }
                        }
                    }
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = accentColor.copy(alpha = 0.16f),
                    selectedLabelColor = accentColor
                ),
                border = if (selected) {
                    FilterChipDefaults.filterChipBorder(
                        enabled = true,
                        selected = true,
                        selectedBorderColor = accentColor.copy(alpha = 0.4f)
                    )
                } else {
                    FilterChipDefaults.filterChipBorder(enabled = true, selected = false)
                }
            )
        }
    }
}

@Composable
fun StoryViewerDialog(
    story: StoryItem,
    onDismiss: () -> Unit,
    onNextStory: () -> Unit,
    onReactionClick: () -> Unit
) {
    val progress = remember(story.id) { Animatable(0f) }

    LaunchedEffect(story.id) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 5000, easing = LinearEasing)
        )
        onNextStory()
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        StoryViewerCardContent(
            story = story,
            progressValue = progress.value,
            onDismiss = onDismiss,
            onNextStory = onNextStory,
            onReactionClick = onReactionClick
        )
    }
}

@Composable
internal fun StoryViewerCardContent(
    story: StoryItem,
    progressValue: Float,
    onDismiss: () -> Unit,
    onNextStory: () -> Unit,
    onReactionClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val mediaFile = remember(story.mediaPath) {
        story.mediaPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp)
            .height(500.dp),
        shape = RoundedCornerShape(28.dp),
        color = Color(story.gradientStartHex)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(story.gradientStartHex),
                            Color(story.gradientEndHex)
                        )
                    )
                )
        ) {
            if (mediaFile != null) {
                AsyncImage(
                    model = mediaFile,
                    contentDescription = story.authorName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.45f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.55f)
                                )
                            )
                        )
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    LinearProgressIndicator(
                        progress = { progressValue },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .clip(RoundedCornerShape(50)),
                        color = Color.White,
                        trackColor = Color.White.copy(alpha = 0.28f)
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            TelegramAvatar(
                                title = story.authorName,
                                initials = story.initials,
                                avatarColorHex = story.avatarColorHex,
                                avatarPath = story.avatarPath,
                                size = 38.dp
                            )
                            Column {
                                Text(
                                    text = story.authorName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = Color.White
                                )
                                Text(
                                    text = story.timestampLabel,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = Color.White.copy(alpha = 0.78f)
                                )
                            }
                        }

                        IconButton(onClick = onDismiss) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Close story",
                                tint = Color.White
                            )
                        }
                    }
                }

                if (story.caption.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = Color.Black.copy(alpha = 0.36f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = story.caption,
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onReactionClick) {
                        Icon(
                            imageVector = Icons.Rounded.FavoriteBorder,
                            contentDescription = null,
                            tint = Color.White
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("React", color = Color.White)
                    }

                    Surface(
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(onClick = onNextStory),
                        color = Color.White.copy(alpha = 0.22f),
                        shape = RoundedCornerShape(50)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Next",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
