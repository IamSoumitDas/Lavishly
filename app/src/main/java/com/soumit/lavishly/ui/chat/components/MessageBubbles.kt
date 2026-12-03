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
import androidx.compose.material.icons.rounded.Videocam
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import android.widget.VideoView
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ThoughtCloudPuffTail
import com.soumit.lavishly.ui.theme.bubbleShapeFor
import com.soumit.lavishly.ui.theme.chatBubbleDecoration
import com.soumit.lavishly.ui.theme.fluffyCloudShape
import java.io.File
import kotlin.math.roundToInt

@Composable
fun DateGroupHeader(
    dateLabel: String,
    palette: ChatColorPalette? = null,
    bubbleStyle: BubbleStyle = BubbleStyle.WHATSAPP_TOP_TAIL,
    hairlineBorders: Boolean = false,
    isCompact: Boolean = false
) {
    val density = LocalDensity.current
    val dateShape = if (palette == null) {
        RoundedCornerShape(50)
    } else {
        when (bubbleStyle) {
            BubbleStyle.FLUFFY_CLOUD -> remember(density) {
                fluffyCloudShape(density, lobeWidthDp = 12.dp, depthDp = 3.dp, cornerDp = 12.dp)
            }
            BubbleStyle.PUFFY_CLOUD,
            BubbleStyle.THOUGHT_CLOUD,
            BubbleStyle.QUILT_STITCH,
            BubbleStyle.BEAR_EAR,
            BubbleStyle.JELLY_GLOSS -> CircleShape
            else -> RoundedCornerShape(8.dp)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = if (isCompact) 6.dp else 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = dateShape,
            color = palette?.datePillBg ?: MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.85f),
            border = if (palette != null && hairlineBorders) {
                BorderStroke(0.5.dp, palette.divider)
            } else {
                null
            },
            shadowElevation = if (palette != null && !hairlineBorders) 0.5.dp else 0.dp
        ) {
            Text(
                text = dateLabel,
                style = MaterialTheme.typography.labelMedium,
                fontSize = if (isCompact) 11.sp else 12.sp,
                color = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = if (palette != null && bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 16.dp else 13.dp,
                    vertical = if (palette != null && bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 6.dp else 4.5.dp
                )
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
    isPlayingVideoNote: Boolean = false,
    onToggleVideoNotePlay: () -> Unit = {},
    messageFontSizeSp: Int = 16,
    bubbleCornerRadiusDp: Int = 22,
    nowEpochMillis: Long = 0L,
    isBurning: Boolean = false,
    appearance: AppearancePreferences? = null,
    palette: ChatColorPalette? = null
) {
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current
    var dragOffsetX by remember(message.id) { mutableFloatStateOf(0f) }
    var triggeredSwipeHaptic by remember(message.id) { mutableFloatStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(targetValue = dragOffsetX, label = "swipeReplyX")
    val burnAlpha by animateFloatAsState(targetValue = if (isBurning) 0f else 1f, label = "burnAlpha")
    val burnScale by animateFloatAsState(targetValue = if (isBurning) 0.86f else 1f, label = "burnScale")

    val activeAccent = palette?.accent ?: MaterialTheme.colorScheme.primary
    val isCompact = appearance?.chatDensity == ChatDensity.COMPACT
    val activeBubbleStyle = appearance?.bubbleStyle ?: BubbleStyle.SQUIRCLE
    val activeFillMode = appearance?.bubbleFillMode ?: BubbleFillMode.SOFT_TINT
    val activeHairlineBorders = appearance?.hairlineBorders ?: false
    val isBoldMode = palette != null && activeFillMode == BubbleFillMode.BOLD_ACCENT
    val isAccentSurface = palette != null && message.isFromMe && isBoldMode
    val gradientColors = if (isAccentSurface) palette?.boldOutgoingGradient else null

    val rowHighlightColor by animateColorAsState(
        targetValue = when {
            isSelected -> activeAccent.copy(alpha = 0.14f)
            isHighlighted -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
            else -> Color.Transparent
        },
        label = "rowHighlight"
    )

    val bubbleShape = remember(
        appearance?.bubbleStyle,
        message.isFromMe,
        isFirstInGroup,
        isLastInGroup,
        bubbleCornerRadiusDp,
        density
    ) {
        if (appearance != null) {
            bubbleShapeFor(
                style = activeBubbleStyle,
                isFromMe = message.isFromMe,
                isFirstInGroup = isFirstInGroup,
                isLastInGroup = isLastInGroup,
                density = density,
                cornerRadiusDp = bubbleCornerRadiusDp
            )
        } else {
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
    }

    val bubbleContainerColor = if (palette != null) {
        when {
            !message.isFromMe -> palette.incomingBubble
            isBoldMode -> palette.boldOutgoingBubble
            else -> palette.softOutgoingBubble
        }
    } else {
        if (message.isFromMe) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }
    }
    val bubbleContentColor = if (palette != null) {
        when {
            !message.isFromMe -> palette.incomingText
            isBoldMode -> palette.boldOutgoingText
            else -> palette.softOutgoingText
        }
    } else {
        if (message.isFromMe) {
            MaterialTheme.colorScheme.onPrimaryContainer
        } else {
            MaterialTheme.colorScheme.onSurface
        }
    }
    val metaColor = if (palette != null) {
        if (isAccentSurface) bubbleContentColor.copy(alpha = 0.78f) else palette.mutedMeta
    } else {
        bubbleContentColor.copy(alpha = 0.72f)
    }
    val readTickColor = palette?.readTick ?: MaterialTheme.colorScheme.primary
    val replyAccentColor = if (isAccentSurface) bubbleContentColor else activeAccent

    val isFluffy = appearance != null && activeBubbleStyle == BubbleStyle.FLUFFY_CLOUD
    val hasEars = appearance != null && activeBubbleStyle == BubbleStyle.BEAR_EAR && isFirstInGroup
    val showThoughtPuffs = appearance != null && activeBubbleStyle == BubbleStyle.THOUGHT_CLOUD && isLastInGroup

    val hPad = when {
        isFluffy -> 16.dp
        isCompact -> 10.dp
        else -> 13.dp
    }
    val vPadTop = when {
        hasEars -> 15.dp
        isFluffy -> 12.dp
        isCompact -> 6.dp
        else -> 9.dp
    }
    val vPadBottom = when {
        isFluffy -> 12.dp
        isCompact -> 6.dp
        else -> 9.dp
    }
    val bubbleBorder = if (palette != null && activeHairlineBorders) {
        BorderStroke(
            if (isFluffy || activeBubbleStyle == BubbleStyle.BEAR_EAR) 1.dp else 0.5.dp,
            if (message.isFromMe) palette.accent.copy(alpha = 0.45f) else palette.divider
        )
    } else {
        null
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
                start = if (isCompact) 8.dp else 12.dp,
                end = if (isCompact) 8.dp else 12.dp,
                top = if (isFirstInGroup) (if (isCompact) 3.5.dp else 5.dp) else 1.5.dp,
                bottom = if (isLastInGroup) (if (isCompact) 3.5.dp else 5.dp) else 1.5.dp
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
                Box {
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
                        color = if (gradientColors != null) Color.Transparent else bubbleContainerColor,
                        contentColor = bubbleContentColor,
                        border = bubbleBorder,
                        shadowElevation = if (palette != null && !activeHairlineBorders) 0.5.dp else 0.dp,
                        tonalElevation = if (palette != null) 0.dp else if (message.isFromMe) 1.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .then(
                                    if (gradientColors != null) {
                                        Modifier.background(Brush.linearGradient(gradientColors))
                                    } else {
                                        Modifier
                                    }
                                )
                                .then(
                                    if (palette != null) {
                                        Modifier.chatBubbleDecoration(
                                            style = activeBubbleStyle,
                                            accentColor = activeAccent,
                                            fgColor = bubbleContentColor,
                                            isAccentSurface = isAccentSurface
                                        )
                                    } else {
                                        Modifier
                                    }
                                )
                                .padding(
                                    start = hPad,
                                    end = hPad,
                                    top = vPadTop,
                                    bottom = vPadBottom
                                ),
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            if (!message.isFromMe && showSenderName && isFirstInGroup) {
                                Text(
                                    text = message.senderName,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (palette != null) palette.accent else Color(message.senderColorHex)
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
                                        tint = replyAccentColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = "Forwarded from ${message.forwardedFrom}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = replyAccentColor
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
                                    color = if (isAccentSurface) {
                                        Color.White.copy(alpha = 0.16f)
                                    } else if (palette != null) {
                                        palette.accent.copy(alpha = 0.08f)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                                    }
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
                                                .background(replyAccentColor)
                                        )
                                        Column {
                                            Text(
                                                text = reply.senderName,
                                                style = MaterialTheme.typography.labelMedium,
                                                fontWeight = FontWeight.SemiBold,
                                                color = replyAccentColor,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = reply.snippet,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = metaColor,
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
                                    textColor = bubbleContentColor,
                                    accentColor = if (isAccentSurface) bubbleContentColor.copy(alpha = 0.2f) else activeAccent,
                                    iconTint = if (isAccentSurface) bubbleContentColor else (palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary)
                                )
                            }

                            is MessageContent.VoiceNote -> {
                                val waveColor = if (isAccentSurface) bubbleContentColor else activeAccent
                                VoiceNoteContentCard(
                                    content = content,
                                    isPlaying = isPlayingVoice,
                                    progress = if (isPlayingVoice) voicePlaybackProgress else 0f,
                                    onTogglePlay = onToggleVoicePlay,
                                    accentColor = waveColor,
                                    playIconTint = if (isAccentSurface) {
                                        palette?.boldOutgoingBubble ?: MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary
                                    },
                                    metaColor = metaColor
                                )
                            }

                            is MessageContent.VideoNote -> {
                                VideoNoteContentCard(
                                    content = content,
                                    isPlaying = isPlayingVideoNote,
                                    accentColor = activeAccent,
                                    onTogglePlay = onToggleVideoNotePlay
                                )
                            }

                            is MessageContent.Poll -> {
                                PollContentCard(
                                    content = content,
                                    onVote = onVotePoll,
                                    accentColor = activeAccent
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
                                        tint = if (urgent) MaterialTheme.colorScheme.error else metaColor,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = "${secsLeft}s",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (urgent) MaterialTheme.colorScheme.error else metaColor
                                    )
                                }
                            }
                            if (message.isPinned) {
                                Icon(
                                    imageVector = Icons.Rounded.PushPin,
                                    contentDescription = "Pinned",
                                    tint = metaColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (message.isSilent) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsOff,
                                    contentDescription = "Silent",
                                    tint = metaColor,
                                    modifier = Modifier.size(12.dp)
                                )
                            }
                            if (message.isEdited) {
                                Text(
                                    text = "edited",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = metaColor
                                )
                            }
                            Text(
                                text = message.timestamp,
                                style = MaterialTheme.typography.labelSmall,
                                color = metaColor
                            )
                            if (message.isFromMe) {
                                when (message.deliveryStatus) {
                                    MessageDeliveryStatus.NONE -> Unit
                                    MessageDeliveryStatus.SENT -> Icon(
                                        imageVector = Icons.Rounded.Done,
                                        contentDescription = "Sent",
                                        tint = metaColor,
                                        modifier = Modifier.size(14.dp)
                                    )

                                    MessageDeliveryStatus.READ -> Icon(
                                        imageVector = Icons.Rounded.DoneAll,
                                        contentDescription = "Read",
                                        tint = readTickColor,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                    }

                    if (showThoughtPuffs) {
                        ThoughtCloudPuffTail(
                            isFromMe = message.isFromMe,
                            bgColor = bubbleContainerColor,
                            hairlineBorder = bubbleBorder,
                            shadowElevation = if (activeHairlineBorders) 0.dp else 0.5.dp,
                            modifier = Modifier
                                .align(if (message.isFromMe) Alignment.BottomEnd else Alignment.BottomStart)
                                .offset(
                                    x = if (message.isFromMe) (-6).dp else 6.dp,
                                    y = 11.dp
                                )
                        )
                    }
                }

                if (showThoughtPuffs && message.reactions.isEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (message.reactions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = if (showThoughtPuffs) 12.dp else 4.dp),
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
                                    activeAccent
                                } else {
                                    palette?.topBarBg ?: MaterialTheme.colorScheme.surfaceContainerHigh
                                },
                                border = if (reaction.isSelectedByMe) null else BorderStroke(
                                    0.75.dp,
                                    palette?.divider ?: MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                                )
                            ) {
                                Text(
                                    text = "${reaction.emoji} ${reaction.count}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reaction.isSelectedByMe) {
                                        palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary
                                    } else {
                                        palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface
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
    textColor: Color,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = MaterialTheme.colorScheme.onPrimary
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = accentColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Description,
                    contentDescription = null,
                    tint = iconTint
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
    onTogglePlay: () -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    playIconTint: Color = MaterialTheme.colorScheme.onPrimary,
    metaColor: Color = MaterialTheme.colorScheme.onSurfaceVariant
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
            color = accentColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause voice note" else "Play voice note",
                    tint = playIconTint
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
                                    accentColor
                                } else {
                                    metaColor.copy(alpha = 0.38f)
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
                color = metaColor
            )
        }
    }
}

@Composable
private fun PollContentCard(
    content: MessageContent.Poll,
    onVote: (String) -> Unit,
    accentColor: Color = MaterialTheme.colorScheme.primary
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
                    BorderStroke(1.5.dp, accentColor)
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
                                color = accentColor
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
                            color = if (isChosen) accentColor else MaterialTheme.colorScheme.secondary,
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

@Composable
private fun VideoNoteContentCard(
    content: MessageContent.VideoNote,
    isPlaying: Boolean,
    accentColor: Color,
    onTogglePlay: () -> Unit
) {
    val videoFile = remember(content.localPath) {
        content.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    val thumbFile = remember(content.thumbnailPath) {
        content.thumbnailPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }

    Box(
        modifier = Modifier
            .size(196.dp)
            .clip(CircleShape)
            .clickable(onClick = onTogglePlay)
            .background(
                Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.55f),
                        Color(0xFF141C24)
                    )
                )
            ),
        contentAlignment = Alignment.Center
    ) {
        if (isPlaying && videoFile != null) {
            AndroidView(
                factory = { ctx ->
                    VideoView(ctx).apply {
                        setVideoPath(videoFile.absolutePath)
                        setOnPreparedListener { mp ->
                            mp.isLooping = false
                            start()
                        }
                        setOnCompletionListener {
                            onTogglePlay()
                        }
                        setOnErrorListener { _, _, _ ->
                            onTogglePlay()
                            true
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
            )
        } else if (thumbFile != null) {
            AsyncImage(
                model = thumbFile,
                contentDescription = "Video message",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color.Transparent,
            border = BorderStroke(
                width = if (isPlaying) 2.5.dp else 1.5.dp,
                color = if (isPlaying) accentColor else Color.White.copy(alpha = 0.35f)
            )
        ) {}

        if (!isPlaying || videoFile == null) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.48f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause video note" else "Play video note",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }

        Surface(
            shape = RoundedCornerShape(50),
            color = Color.Black.copy(alpha = 0.52f),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 10.dp)
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Videocam,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = ChatMessage.formatDuration(content.durationSeconds),
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White
                )
            }
        }
    }
}
