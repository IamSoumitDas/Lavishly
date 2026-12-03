package com.soumit.lavishly.ui.chat.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import java.io.File
import kotlin.math.roundToInt

@Composable
fun DateGroupHeader(dateLabel: String) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f)
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun ExpressiveMessageRow(
    message: ChatMessage,
    showSenderName: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    isSelected: Boolean,
    isMultiSelectMode: Boolean,
    isHighlighted: Boolean,
    searchQuery: String,
    isPlayingVoice: Boolean,
    voicePlaybackProgress: Float,
    onMessageClick: () -> Unit,
    onMessageLongPress: () -> Unit,
    onSwipeToReply: () -> Unit,
    onReplyQuoteClick: (String) -> Unit,
    onReactionClick: (String) -> Unit,
    onToggleVoicePlay: () -> Unit,
    onVotePoll: (String) -> Unit,
    modifier: Modifier = Modifier,
    onPhotoClick: () -> Unit = {},
    messageFontSizeSp: Int = 16,
    bubbleCornerRadiusDp: Int = 22,
    nowEpochMillis: Long = 0L,
    isBurning: Boolean = false
) {
    val haptics = LocalHapticFeedback.current
    var dragOffsetX by remember(message.id) { mutableFloatStateOf(0f) }
    var triggeredSwipeHaptic by remember(message.id) { mutableFloatStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(targetValue = dragOffsetX, label = "swipeReplyX")
    val burnAlpha by animateFloatAsState(targetValue = if (isBurning) 0f else 1f, label = "burnAlpha")
    val burnScale by animateFloatAsState(targetValue = if (isBurning) 0.86f else 1f, label = "burnScale")

    val rowHighlightColor by animateColorAsState(
        targetValue = when {
            isSelected -> MaterialTheme.colorScheme.primary.copy(alpha = 0.14f)
            isHighlighted -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
            else -> Color.Transparent
        },
        label = "rowHighlight"
    )

    val bubbleShape = remember(message.isFromMe, isFirstInGroup, isLastInGroup, bubbleCornerRadiusDp) {
        val outer = bubbleCornerRadiusDp.dp
        val inner = (bubbleCornerRadiusDp * 0.32f).coerceAtLeast(5f).dp
        if (message.isFromMe) {
            RoundedCornerShape(
                topStart = outer,
                bottomStart = outer,
                topEnd = if (isFirstInGroup) outer else inner,
                bottomEnd = if (isLastInGroup) 6.dp else inner
            )
        } else {
            RoundedCornerShape(
                topEnd = outer,
                bottomEnd = outer,
                topStart = if (isFirstInGroup) outer else inner,
                bottomStart = if (isLastInGroup) 6.dp else inner
            )
        }
    }

    val bubbleContainerColor = if (message.isFromMe) {
        MaterialTheme.colorScheme.primaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val bubbleContentColor = if (message.isFromMe) {
        MaterialTheme.colorScheme.onPrimaryContainer
    } else {
        MaterialTheme.colorScheme.onSurface
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .alpha(burnAlpha)
            .scale(burnScale)
            .background(rowHighlightColor)
            .pointerInput(message.id, isMultiSelectMode) {
                if (isMultiSelectMode) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffsetX <= -72f) {
                            onSwipeToReply()
                        }
                        dragOffsetX = 0f
                        triggeredSwipeHaptic = 0f
                    },
                    onDragCancel = {
                        dragOffsetX = 0f
                        triggeredSwipeHaptic = 0f
                    },
                    onHorizontalDrag = { _, dragAmount ->
                        val next = (dragOffsetX + dragAmount).coerceIn(-120f, 0f)
                        dragOffsetX = next
                        if (next <= -72f && triggeredSwipeHaptic == 0f) {
                            triggeredSwipeHaptic = 1f
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                        }
                    }
                )
            }
            .padding(
                start = 12.dp,
                end = 12.dp,
                top = if (isFirstInGroup) 5.dp else 1.5.dp,
                bottom = if (isLastInGroup) 5.dp else 1.5.dp
            )
    ) {
        if (animatedOffsetX < -16f) {
            Surface(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .padding(end = 10.dp)
                    .size(34.dp)
                    .alpha(((-animatedOffsetX) / 80f).coerceIn(0f, 1f)),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.Reply,
                        contentDescription = "Reply",
                        tint = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffsetX.roundToInt(), 0) },
            horizontalArrangement = if (message.isFromMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (isMultiSelectMode) {
                Icon(
                    imageVector = if (isSelected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                    contentDescription = if (isSelected) "Selected" else "Not selected",
                    tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(end = 10.dp, bottom = 8.dp)
                        .size(22.dp)
                        .clickable { onMessageClick() }
                )
            }

            if (!message.isFromMe && showSenderName) {
                if (isLastInGroup) {
                    Surface(
                        modifier = Modifier
                            .padding(end = 8.dp)
                            .size(32.dp),
                        shape = CircleShape,
                        color = Color(message.senderColorHex)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = message.senderName.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.width(40.dp))
                }
            }

            Column(
                horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
            ) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 92.dp, max = 304.dp)
                        .clip(bubbleShape)
                        .combinedClickable(
                            onClick = onMessageClick,
                            onLongClick = {
                                haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                onMessageLongPress()
                            }
                        ),
                    shape = bubbleShape,
                    color = bubbleContainerColor,
                    contentColor = bubbleContentColor,
                    tonalElevation = if (message.isFromMe) 1.dp else 2.dp
                ) {
                    Column(
                        modifier = Modifier.padding(horizontal = 13.dp, vertical = 9.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        if (!message.isFromMe && showSenderName && isFirstInGroup) {
                            Text(
                                text = message.senderName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(message.senderColorHex)
                            )
                        }

                        if (!message.forwardedFrom.isNullOrBlank()) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Forward,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Forwarded from ${message.forwardedFrom}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        message.replyTo?.let { reply ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { onReplyQuoteClick(reply.messageId) },
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(28.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(MaterialTheme.colorScheme.primary)
                                    )
                                    Column {
                                        Text(
                                            text = reply.senderName,
                                            style = MaterialTheme.typography.labelMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1
                                        )
                                        Text(
                                            text = reply.snippet,
                                            style = MaterialTheme.typography.labelMedium,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        when (val content = message.content) {
                            is MessageContent.Text -> {
                                HighlightedMessageText(
                                    text = content.text,
                                    query = searchQuery,
                                    contentColor = bubbleContentColor,
                                    fontSizeSp = messageFontSizeSp
                                )
                            }

                            is MessageContent.Photo -> {
                                PhotoContentCard(
                                    content = content,
                                    textColor = bubbleContentColor,
                                    onClick = onPhotoClick
                                )
                            }

                            is MessageContent.Document -> {
                                DocumentContentCard(
                                    content = content,
                                    textColor = bubbleContentColor
                                )
                            }

                            is MessageContent.VoiceNote -> {
                                VoiceNoteContentCard(
                                    content = content,
                                    isPlaying = isPlayingVoice,
                                    progress = if (isPlayingVoice) voicePlaybackProgress else 0f,
                                    onTogglePlay = onToggleVoicePlay
                                )
                            }

                            is MessageContent.Poll -> {
                                PollContentCard(
                                    content = content,
                                    onVote = onVotePoll
                                )
                            }

                            is MessageContent.Location -> {
                                LocationContentCard(
                                    content = content,
                                    textColor = bubbleContentColor
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.align(Alignment.End),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            message.destructAtEpochMillis?.let { destructAt ->
                                val secsLeft = ((destructAt - nowEpochMillis + 900L) / 1000L).coerceAtLeast(0L)
                                val urgent = secsLeft <= 5L
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Timer,
                                        contentDescription = "Self-destruct countdown",
                                        tint = if (urgent) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            bubbleContentColor.copy(alpha = 0.72f)
                                        },
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${secsLeft}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (urgent) {
                                            MaterialTheme.colorScheme.error
                                        } else {
                                            bubbleContentColor.copy(alpha = 0.75f)
                                        }
                                    )
                                }
                            }
                            if (message.isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pinned",
                                    tint = bubbleContentColor.copy(alpha = 0.65f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (message.isSilent) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = "Silent",
                                    tint = bubbleContentColor.copy(alpha = 0.65f),
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (message.isEdited) {
                                Text(
                                    text = "edited",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = bubbleContentColor.copy(alpha = 0.65f)
                                )
                            }
                            Text(
                                text = message.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = bubbleContentColor.copy(alpha = 0.72f)
                            )
                            if (message.isFromMe) {
                                when (message.deliveryStatus) {
                                    MessageDeliveryStatus.NONE -> Unit
                                    MessageDeliveryStatus.SENT -> Icon(
                                        imageVector = Icons.Rounded.Done,
                                        contentDescription = "Sent",
                                        tint = bubbleContentColor.copy(alpha = 0.72f),
                                        modifier = Modifier.size(14.dp)
                                    )

                                    MessageDeliveryStatus.READ -> Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = "Read",
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                if (message.reactions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        message.reactions.forEach { reaction ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onReactionClick(reaction.emoji) },
                                shape = RoundedCornerShape(50),
                                color = if (reaction.isSelectedByMe) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = if (reaction.isSelectedByMe) null else BorderStroke(
                                    1.dp,
                                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = "${reaction.emoji} ${reaction.count}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reaction.isSelectedByMe) {
                                        MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        MaterialTheme.colorScheme.onSurface
                                    },
                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HighlightedMessageText(
    text: String,
    query: String,
    contentColor: Color,
    fontSizeSp: Int = 16
) {
    val trimmed = query.trim()
    if (trimmed.isEmpty()) {
        Text(
            text = text,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontSize = fontSizeSp.sp,
                lineHeight = (fontSizeSp + 6).sp
            ),
            color = contentColor
        )
        return
    }

    val highlightBg = MaterialTheme.colorScheme.tertiary
    val highlightFg = MaterialTheme.colorScheme.onTertiary
    val annotated = remember(text, trimmed, highlightBg, highlightFg) {
        buildAnnotatedString {
            append(text)
            val lowerText = text.lowercase()
            val lowerQuery = trimmed.lowercase()
            var startIndex = 0
            while (true) {
                val found = lowerText.indexOf(lowerQuery, startIndex)
                if (found < 0) break
                addStyle(
                    style = SpanStyle(
                        background = highlightBg,
                        color = highlightFg,
                        fontWeight = FontWeight.Bold
                    ),
                    start = found,
                    end = found + lowerQuery.length
                )
                startIndex = found + lowerQuery.length
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp + 6).sp
        ),
        color = contentColor
    )
}

@Composable
private fun PhotoContentCard(
    content: MessageContent.Photo,
    textColor: Color,
    onClick: () -> Unit = {}
) {
    val localFile = remember(content.localPath) {
        content.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (localFile != null) 210.dp else 152.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onClick)
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(content.gradientStartHex),
                            Color(content.gradientEndHex)
                        )
                    )
                )
        ) {
            if (localFile != null) {
                AsyncImage(
                    model = localFile,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(14.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.28f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Photo,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Photo",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White
                            )
                        }
                    }

                    Text(
                        text = content.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.align(Alignment.BottomStart)
                    )
                }
            }
        }

        if (content.caption.isNotBlank()) {
            Text(
                text = content.caption,
                style = MaterialTheme.typography.bodyMedium,
                color = textColor
            )
        }
    }
}

@Composable
private fun DocumentContentCard(
    content: MessageContent.Document,
    textColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = content.fileName,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${content.mimeLabel} • ${content.fileSize}",
                style = MaterialTheme.typography.labelMedium,
                color = textColor.copy(alpha = 0.72f)
            )
        }
    }
}

@Composable
private fun VoiceNoteContentCard(
    content: MessageContent.VoiceNote,
    isPlaying: Boolean,
    progress: Float,
    onTogglePlay: () -> Unit
) {
    val activeBars = (content.waveform.size * progress).roundToInt()
    val remainingSeconds = ((1f - progress) * content.durationSeconds).roundToInt()

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.widthIn(min = 210.dp)
    ) {
        Surface(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .clickable(onClick = onTogglePlay),
            shape = CircleShape,
            color = MaterialTheme.colorScheme.primary
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                    tint = MaterialTheme.colorScheme.onPrimary
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(26.dp),
                horizontalArrangement = Arrangement.spacedBy(3.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                content.waveform.forEachIndexed { idx, amp ->
                    val filled = isPlaying && idx <= activeBars
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height((8 + amp * 16).dp)
                            .clip(RoundedCornerShape(50))
                            .background(
                                if (filled) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.35f)
                                }
                            )
                    )
                }
            }
            Text(
                text = ChatMessage.formatDuration(
                    if (isPlaying) remainingSeconds else content.durationSeconds
                ),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PollContentCard(
    content: MessageContent.Poll,
    onVote: (String) -> Unit
) {
    val totalVotes = content.options.sumOf { it.votes }

    Column(
        modifier = Modifier.widthIn(min = 230.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = content.question,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
        Text(
            text = if (content.isAnonymous) "Anonymous Poll" else "Public Poll",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        content.options.forEach { option ->
            val isChosen = option.id == content.selectedOptionId
            val fraction = if (totalVotes == 0) 0f else option.votes.toFloat() / totalVotes
            val percent = (fraction * 100).roundToInt()

            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onVote(option.id) },
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                border = if (isChosen) {
                    BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
                } else {
                    null
                }
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = option.text,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isChosen) FontWeight.SemiBold else FontWeight.Normal,
                            modifier = Modifier.weight(1f)
                        )
                        if (content.selectedOptionId != null) {
                            Text(
                                text = "$percent%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }

                    if (content.selectedOptionId != null) {
                        LinearProgressIndicator(
                            progress = { fraction },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(5.dp)
                                .clip(RoundedCornerShape(50)),
                            color = if (isChosen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
                        )
                    }
                }
            }
        }

        Text(
            text = if (totalVotes == 1) "1 vote" else "$totalVotes votes",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun LocationContentCard(
    content: MessageContent.Location,
    textColor: Color
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(92.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Location pin",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(34.dp)
                )
            }
        }
        Text(
            text = content.placeName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
        Text(
            text = content.address,
            style = MaterialTheme.typography.labelMedium,
            color = textColor.copy(alpha = 0.75f)
        )
    }
}
