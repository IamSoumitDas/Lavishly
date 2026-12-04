package com.soumit.lavishly.ui.chat.components

import android.graphics.BitmapFactory
import android.widget.VideoView
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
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
import androidx.compose.material.icons.automirrored.rounded.CallMade
import androidx.compose.material.icons.automirrored.rounded.CallMissed
import androidx.compose.material.icons.automirrored.rounded.CallReceived
import androidx.compose.material.icons.automirrored.rounded.Forward
import androidx.compose.material.icons.automirrored.rounded.Reply
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.RadioButtonUnchecked
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.IntrinsicMeasurable
import androidx.compose.ui.layout.IntrinsicMeasureScope
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Measurable
import androidx.compose.ui.layout.MeasurePolicy
import androidx.compose.ui.layout.MeasureResult
import androidx.compose.ui.layout.MeasureScope
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chat.MessageTextEntity
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.ui.components.FormattedMessageText
import com.soumit.lavishly.ui.components.TelegramAvatar
import com.soumit.lavishly.ui.theme.BubbleFillMode
import com.soumit.lavishly.ui.theme.BubbleStyle
import com.soumit.lavishly.ui.theme.ChatColorPalette
import com.soumit.lavishly.ui.theme.ChatDensity
import com.soumit.lavishly.ui.theme.ThoughtCloudPuffTail
import com.soumit.lavishly.ui.theme.bubbleShapeFor
import com.soumit.lavishly.ui.theme.chatBubbleDecoration
import com.soumit.lavishly.ui.theme.fluffyCloudShape
import java.io.File
import kotlin.math.ceil
import kotlin.math.floor
import kotlin.math.roundToInt

@Composable
fun DateGroupHeader(
    dateLabel: String,
    palette: ChatColorPalette? = null,
    bubbleStyle: BubbleStyle = BubbleStyle.TELEGRAM_BOTTOM_TAIL,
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
            .padding(vertical = if (isCompact) 4.dp else 6.dp),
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
                fontSize = if (isCompact) 11.sp else 11.5.sp,
                color = palette?.mutedMeta ?: MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(
                    horizontal = if (palette != null && bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 14.dp else 11.dp,
                    vertical = if (palette != null && bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 5.dp else 3.5.dp
                )
            )
        }
    }
}

@Composable
fun UnreadMessagesDivider(
    unreadCount: Int,
    palette: ChatColorPalette? = null,
    isCompact: Boolean = false
) {
    val accentColor = palette?.accent ?: MaterialTheme.colorScheme.primary
    val label = if (unreadCount > 1) "$unreadCount Unread Messages" else "Unread Messages"
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = if (isCompact) 4.dp else 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.75.dp,
            color = accentColor.copy(alpha = 0.35f)
        )
        Surface(
            shape = RoundedCornerShape(50),
            color = palette?.datePillBg ?: MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.9f),
            border = BorderStroke(0.75.dp, accentColor.copy(alpha = 0.4f))
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = accentColor,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 3.5.dp)
            )
        }
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            thickness = 0.75.dp,
            color = accentColor.copy(alpha = 0.35f)
        )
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
    palette: ChatColorPalette? = null,
    onMentionOrHashtagClick: (String) -> Unit = {},
    onDocumentClick: (ChatMessage) -> Unit = {},
    onLocationClick: (MessageContent.Location) -> Unit = {},
    onContactClick: (MessageContent.Contact) -> Unit = {}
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
    val hasHeaderOrReply = (!message.isFromMe && showSenderName && isFirstInGroup) ||
        !message.forwardedFrom.isNullOrBlank() ||
        message.replyTo != null
    val isBorderlessSticker = message.content is MessageContent.Sticker && !hasHeaderOrReply
    val isMediaWithCornerMeta = !hasHeaderOrReply && (
        (message.content is MessageContent.Photo && message.content.caption.isBlank()) ||
            (message.content is MessageContent.Video && message.content.caption.isBlank()) ||
            (message.content is MessageContent.Animation && message.content.caption.isBlank())
        )
    val isTextBubble = message.content is MessageContent.Text

    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val screenWidthDp = with(density) { containerWidthPx.toDp() }
    val avatarReserveDp = if (!message.isFromMe && showSenderName) 34.dp else 0.dp
    val selectReserveDp = if (isMultiSelectMode) 30.dp else 0.dp
    val maxBubbleWidth = ((screenWidthDp * 0.82f) - avatarReserveDp - selectReserveDp)
        .coerceIn(240.dp, 420.dp)
    val minBubbleWidth = when {
        isBorderlessSticker -> 0.dp
        isFluffy -> 72.dp
        else -> 48.dp
    }

    val hPad = when {
        isBorderlessSticker -> 2.dp
        isFluffy -> if (isCompact) 12.dp else 14.dp
        isCompact -> 9.dp
        else -> 11.dp
    }
    val vPadTop = when {
        isBorderlessSticker -> 2.dp
        hasEars -> 13.dp
        isFluffy -> if (isCompact) 9.dp else 10.dp
        isCompact -> 4.5.dp
        else -> 6.dp
    }
    val vPadBottom = when {
        isBorderlessSticker -> 2.dp
        isFluffy -> if (isCompact) 9.dp else 10.dp
        isCompact -> 4.5.dp
        else -> 6.dp
    }
    val bubbleBorder = if (!isBorderlessSticker && palette != null && activeHairlineBorders) {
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
                start = if (isCompact) 6.dp else 8.dp,
                end = if (isCompact) 6.dp else 8.dp,
                top = if (isFirstInGroup) (if (isCompact) 2.5.dp else 4.dp) else 1.dp,
                bottom = if (isLastInGroup) (if (isCompact) 2.5.dp else 4.dp) else 1.dp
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
                        .padding(end = 8.dp, bottom = 6.dp)
                        .size(22.dp)
                        .clickable { onMessageClick() }
                )
            }

            if (!message.isFromMe && showSenderName) {
                if (isLastInGroup) {
                    TelegramAvatar(
                        title = message.senderName,
                        initials = message.senderName.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                        avatarColorHex = message.senderColorHex,
                        avatarPath = message.senderAvatarPath,
                        size = 28.dp,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(34.dp))
                }
            }

            Column(
                horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
            ) {
                Box {
                    Surface(
                        modifier = Modifier
                            .widthIn(min = minBubbleWidth, max = maxBubbleWidth)
                            .clip(bubbleShape)
                            .combinedClickable(
                                onClick = onMessageClick,
                                onLongClick = {
                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    onMessageLongPress()
                                }
                            ),
                        shape = bubbleShape,
                        color = when {
                            isBorderlessSticker -> Color.Transparent
                            gradientColors != null -> Color.Transparent
                            else -> bubbleContainerColor
                        },
                        contentColor = bubbleContentColor,
                        border = bubbleBorder,
                        shadowElevation = if (isBorderlessSticker) 0.dp else if (palette != null && !activeHairlineBorders) 0.5.dp else 0.dp,
                        tonalElevation = if (isBorderlessSticker || palette != null) 0.dp else if (message.isFromMe) 1.dp else 2.dp
                    ) {
                        Column(
                            modifier = Modifier
                                .then(
                                    if (isTextBubble) {
                                        Modifier.width(IntrinsicSize.Max)
                                    } else {
                                        Modifier
                                    }
                                )
                                .then(
                                    if (!isBorderlessSticker && gradientColors != null) {
                                        Modifier.background(Brush.linearGradient(gradientColors))
                                    } else {
                                        Modifier
                                    }
                                )
                                .then(
                                    if (!isBorderlessSticker && palette != null) {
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
                            verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 3.dp)
                        ) {
                            if (!message.isFromMe && showSenderName && isFirstInGroup) {
                                Text(
                                    text = message.senderName,
                                    style = MaterialTheme.typography.labelMedium,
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
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "Forwarded from ${message.forwardedFrom}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = replyAccentColor
                                    )
                                }
                            }

                            message.replyTo?.let { reply ->
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .clickable { onReplyQuoteClick(reply.messageId) },
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isAccentSurface) {
                                        Color.White.copy(alpha = 0.16f)
                                    } else if (palette != null) {
                                        palette.accent.copy(alpha = 0.08f)
                                    } else {
                                        MaterialTheme.colorScheme.surface.copy(alpha = 0.55f)
                                    }
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(2.5.dp)
                                                .height(24.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(replyAccentColor)
                                        )
                                        Column {
                                            Text(
                                                text = reply.senderName,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.SemiBold,
                                                color = replyAccentColor,
                                                maxLines = 1
                                            )
                                            Text(
                                                text = reply.snippet,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = metaColor,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }

                            val renderMeta: @Composable (Color, Color) -> Unit = { mColor, tickColor ->
                                MessageMetaRow(
                                    message = message,
                                    nowEpochMillis = nowEpochMillis,
                                    metaColor = mColor,
                                    readTickColor = tickColor
                                )
                            }

                            when (val content = message.content) {
                                is MessageContent.Text -> {
                                    MessageTextWithInlineMeta(
                                        text = content.text,
                                        entities = content.entities,
                                        searchQuery = searchQuery,
                                        contentColor = bubbleContentColor,
                                        accentColor = if (isAccentSurface) bubbleContentColor else activeAccent,
                                        fontSizeSp = messageFontSizeSp,
                                        modifier = Modifier.fillMaxWidth(),
                                        onMentionOrHashtagClick = onMentionOrHashtagClick,
                                        metaContent = { renderMeta(metaColor, readTickColor) }
                                    )
                                }

                                is MessageContent.Photo -> {
                                    Box {
                                        PhotoContentCard(
                                            content = content,
                                            textColor = bubbleContentColor,
                                            onClick = {
                                                if (isMultiSelectMode) onMessageClick() else onPhotoClick()
                                            }
                                        )
                                        if (isMediaWithCornerMeta) {
                                            MediaCornerMetaPill(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(7.dp)
                                            ) {
                                                renderMeta(Color.White.copy(alpha = 0.92f), Color(0xFF7AD7FF))
                                            }
                                        }
                                    }
                                }

                                is MessageContent.Video -> {
                                    Box {
                                        VideoContentCard(
                                            content = content,
                                            textColor = bubbleContentColor,
                                            accentColor = activeAccent,
                                            onOpenViewer = {
                                                if (isMultiSelectMode) onMessageClick() else onPhotoClick()
                                            }
                                        )
                                        if (isMediaWithCornerMeta) {
                                            MediaCornerMetaPill(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(7.dp)
                                            ) {
                                                renderMeta(Color.White.copy(alpha = 0.92f), Color(0xFF7AD7FF))
                                            }
                                        }
                                    }
                                }

                                is MessageContent.Sticker -> {
                                    Box {
                                        StickerContentCard(
                                            content = content
                                        )
                                        if (isBorderlessSticker) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = palette?.datePillBg ?: Color.Black.copy(alpha = 0.42f),
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(2.dp)
                                            ) {
                                                Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                                                    renderMeta(
                                                        palette?.mutedMeta ?: Color.White.copy(alpha = 0.9f),
                                                        readTickColor
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                is MessageContent.Animation -> {
                                    Box {
                                        AnimationContentCard(
                                            content = content,
                                            textColor = bubbleContentColor
                                        )
                                        if (isMediaWithCornerMeta) {
                                            MediaCornerMetaPill(
                                                modifier = Modifier
                                                    .align(Alignment.BottomEnd)
                                                    .padding(7.dp)
                                            ) {
                                                renderMeta(Color.White.copy(alpha = 0.92f), Color(0xFF7AD7FF))
                                            }
                                        }
                                    }
                                }

                                is MessageContent.Audio -> {
                                    AudioContentCard(
                                        content = content,
                                        textColor = bubbleContentColor,
                                        metaColor = metaColor,
                                        accentColor = if (isAccentSurface) bubbleContentColor.copy(alpha = 0.22f) else activeAccent,
                                        iconTint = if (isAccentSurface) bubbleContentColor else (palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary),
                                        isPlaying = isPlayingVoice,
                                        progress = if (isPlayingVoice) voicePlaybackProgress else 0f,
                                        onTogglePlay = onToggleVoicePlay
                                    )
                                }

                                is MessageContent.Contact -> {
                                    ContactContentCard(
                                        content = content,
                                        textColor = bubbleContentColor,
                                        metaColor = metaColor,
                                        accentColor = activeAccent,
                                        onClick = {
                                            if (isMultiSelectMode) onMessageClick() else onContactClick(content)
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onMessageLongPress()
                                        }
                                    )
                                }

                                is MessageContent.Call -> {
                                    CallContentCard(
                                        content = content,
                                        textColor = bubbleContentColor,
                                        metaColor = metaColor,
                                        accentColor = activeAccent
                                    )
                                }

                                is MessageContent.Document -> {
                                    DocumentContentCard(
                                        content = content,
                                        textColor = bubbleContentColor,
                                        accentColor = if (isAccentSurface) bubbleContentColor.copy(alpha = 0.2f) else activeAccent,
                                        iconTint = if (isAccentSurface) bubbleContentColor else (palette?.onAccent ?: MaterialTheme.colorScheme.onPrimary),
                                        onClick = {
                                            if (isMultiSelectMode) onMessageClick() else onDocumentClick(message)
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onMessageLongPress()
                                        }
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
                                        textColor = bubbleContentColor,
                                        onClick = {
                                            if (isMultiSelectMode) onMessageClick() else onLocationClick(content)
                                        },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onMessageLongPress()
                                        }
                                    )
                                }
                            }

                            if (!isTextBubble && !isBorderlessSticker && !isMediaWithCornerMeta) {
                                Box(modifier = Modifier.align(Alignment.End)) {
                                    renderMeta(metaColor, readTickColor)
                                }
                            }
                        }
                    }

                    if (!isBorderlessSticker && showThoughtPuffs) {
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

                if (!isBorderlessSticker && showThoughtPuffs && message.reactions.isEmpty()) {
                    Spacer(modifier = Modifier.height(14.dp))
                }

                if (message.reactions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = if (!isBorderlessSticker && showThoughtPuffs) 12.dp else 3.dp),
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
private fun PhotoContentCard(
    content: MessageContent.Photo,
    textColor: Color,
    onClick: () -> Unit = {}
) {
    val localFile = remember(content.localPath) {
        content.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() }
    }
    val miniBitmap = remember(content.minithumbnailBytes) {
        content.minithumbnailBytes?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (localFile != null || miniBitmap != null) 210.dp else 152.dp)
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
            if (miniBitmap != null) {
                Image(
                    bitmap = miniBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (localFile != null) {
                AsyncImage(
                    model = localFile,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else if (miniBitmap == null) {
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
private fun VideoContentCard(
    content: MessageContent.Video,
    textColor: Color,
    accentColor: Color,
    onOpenViewer: () -> Unit = {}
) {
    val thumbFile = remember(content.thumbnailPath) {
        content.thumbnailPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    val miniBitmap = remember(content.minithumbnailBytes) {
        content.minithumbnailBytes?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(210.dp)
                .clip(RoundedCornerShape(16.dp))
                .clickable(onClick = onOpenViewer)
                .background(Color(0xFF141C24)),
            contentAlignment = Alignment.Center
        ) {
            if (miniBitmap != null) {
                Image(
                    bitmap = miniBitmap,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
            if (thumbFile != null) {
                AsyncImage(
                    model = thumbFile,
                    contentDescription = content.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Surface(
                modifier = Modifier.size(50.dp),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f),
                border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.85f))
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Play video",
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.58f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Videocam,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = ChatMessage.formatDuration(content.durationSeconds),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White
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
private fun StickerContentCard(
    content: MessageContent.Sticker
) {
    val stickerFile = remember(content.localPath, content.thumbnailPath) {
        val candidate = content.localPath ?: content.thumbnailPath
        candidate?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    Box(
        modifier = Modifier
            .size(156.dp)
            .padding(4.dp),
        contentAlignment = Alignment.Center
    ) {
        if (stickerFile != null) {
            AsyncImage(
                model = stickerFile,
                contentDescription = "Sticker ${content.emoji}",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Text(
                text = content.emoji.ifBlank { "🎨" },
                fontSize = 68.sp
            )
        }
    }
}

@Composable
private fun AnimationContentCard(
    content: MessageContent.Animation,
    textColor: Color
) {
    var isPlaying by remember(content.localPath) { mutableStateOf(false) }
    val mp4File = remember(content.localPath) {
        content.localPath?.takeIf { it.endsWith(".mp4", ignoreCase = true) }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    val thumbFile = remember(content.thumbnailPath, content.localPath) {
        val candidate = content.thumbnailPath ?: content.localPath
        candidate?.takeIf { it.isNotBlank() && !it.endsWith(".mp4", ignoreCase = true) }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    val miniBitmap = remember(content.minithumbnailBytes) {
        content.minithumbnailBytes?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(176.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = mp4File != null) { isPlaying = !isPlaying }
                .background(Color(0xFF1A222C)),
            contentAlignment = Alignment.Center
        ) {
            if (isPlaying && mp4File != null) {
                AndroidView(
                    factory = { ctx ->
                        VideoView(ctx).apply {
                            setVideoPath(mp4File.absolutePath)
                            setOnPreparedListener { mp ->
                                mp.isLooping = true
                                mp.setVolume(0f, 0f)
                                start()
                            }
                            setOnErrorListener { _, _, _ ->
                                isPlaying = false
                                true
                            }
                        }
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                if (miniBitmap != null) {
                    Image(
                        bitmap = miniBitmap,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (thumbFile != null) {
                    AsyncImage(
                        model = thumbFile,
                        contentDescription = "GIF",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }
                if (mp4File != null) {
                    Surface(
                        modifier = Modifier.size(42.dp),
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.5f)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Play GIF",
                                tint = Color.White,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }
                }
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.56f),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
            ) {
                Text(
                    text = "GIF",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                )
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
private fun AudioContentCard(
    content: MessageContent.Audio,
    textColor: Color,
    metaColor: Color,
    accentColor: Color,
    iconTint: Color,
    isPlaying: Boolean = false,
    progress: Float = 0f,
    onTogglePlay: () -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Surface(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .clickable(onClick = onTogglePlay),
                shape = CircleShape,
                color = accentColor
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause audio" else "Play audio",
                        tint = iconTint
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = content.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = textColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val meta = listOfNotNull(
                    content.performer.takeIf { it.isNotBlank() },
                    ChatMessage.formatDuration(content.durationSeconds),
                    content.fileSize.takeIf { it.isNotBlank() }
                ).joinToString(" • ")
                Text(
                    text = meta,
                    style = MaterialTheme.typography.labelMedium,
                    color = metaColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
        if (isPlaying || progress > 0f) {
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(3.dp)
                    .clip(RoundedCornerShape(50)),
                color = accentColor,
                trackColor = metaColor.copy(alpha = 0.25f)
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun ContactContentCard(
    content: MessageContent.Contact,
    textColor: Color,
    metaColor: Color,
    accentColor: Color,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .widthIn(min = 210.dp)
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 2.dp)
    ) {
        Surface(
            modifier = Modifier.size(42.dp),
            shape = CircleShape,
            color = accentColor.copy(alpha = 0.16f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = Icons.Rounded.Person,
                    contentDescription = null,
                    tint = accentColor
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = content.name,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            if (content.phoneNumber.isNotBlank()) {
                Text(
                    text = content.phoneNumber,
                    style = MaterialTheme.typography.labelMedium,
                    color = metaColor
                )
            }
        }
        if (content.phoneNumber.isNotBlank()) {
            Surface(
                modifier = Modifier.size(32.dp),
                shape = CircleShape,
                color = accentColor.copy(alpha = 0.14f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Phone,
                        contentDescription = "Call contact",
                        tint = accentColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CallContentCard(
    content: MessageContent.Call,
    textColor: Color,
    metaColor: Color,
    accentColor: Color
) {
    val icon = when {
        content.isMissed -> Icons.AutoMirrored.Rounded.CallMissed
        content.isOutgoing -> Icons.AutoMirrored.Rounded.CallMade
        else -> Icons.AutoMirrored.Rounded.CallReceived
    }
    val tint = if (content.isMissed) MaterialTheme.colorScheme.error else accentColor
    val label = when {
        content.isMissed -> if (content.isVideo) "Missed Video Call" else "Missed Call"
        content.isOutgoing -> if (content.isVideo) "Outgoing Video Call" else "Outgoing Call"
        else -> if (content.isVideo) "Incoming Video Call" else "Incoming Call"
    }

    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier.widthIn(min = 180.dp)
    ) {
        Surface(
            modifier = Modifier.size(38.dp),
            shape = CircleShape,
            color = tint.copy(alpha = 0.14f)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (content.isVideo && !content.isMissed) Icons.Rounded.Videocam else icon,
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
        }
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = textColor
            )
            Text(
                text = if (content.durationSeconds > 0) {
                    ChatMessage.formatDuration(content.durationSeconds)
                } else if (content.isMissed) {
                    "No answer"
                } else {
                    "Completed"
                },
                style = MaterialTheme.typography.labelMedium,
                color = metaColor
            )
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun DocumentContentCard(
    content: MessageContent.Document,
    textColor: Color,
    accentColor: Color = MaterialTheme.colorScheme.primary,
    iconTint: Color = MaterialTheme.colorScheme.onPrimary,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    val isLocalReady = remember(content.localPath) {
        content.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.exists() == true
    }
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick)
            .padding(vertical = 2.dp)
    ) {
        Surface(
            modifier = Modifier.size(44.dp),
            shape = RoundedCornerShape(14.dp),
            color = accentColor
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = if (isLocalReady) Icons.Rounded.Description else Icons.Rounded.Download,
                    contentDescription = if (isLocalReady) "Open file" else "Download file",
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
                text = "${content.mimeLabel} • ${content.fileSize}${if (isLocalReady) "" else " • Tap to download"}",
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LocationContentCard(
    content: MessageContent.Location,
    textColor: Color,
    onClick: () -> Unit = {},
    onLongClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(14.dp))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(98.dp),
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.tertiaryContainer
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Icon(
                    imageVector = Icons.Rounded.LocationOn,
                    contentDescription = "Location pin",
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier
                        .size(34.dp)
                        .align(Alignment.Center)
                )
                if (content.latitude != null && content.longitude != null) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.48f),
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(8.dp)
                    ) {
                        Text(
                            text = String.format(
                                java.util.Locale.US,
                                "%.4f, %.4f",
                                content.latitude,
                                content.longitude
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }
        Text(
            text = content.placeName,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            color = textColor
        )
        Text(
            text = "${content.address} • Tap for Maps",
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

private class TextLayoutResultHolder {
    var result: TextLayoutResult? = null
    var measuredWithoutResult: Boolean = false
}

@Composable
private fun MessageTextWithInlineMeta(
    text: String,
    entities: List<MessageTextEntity>,
    searchQuery: String,
    contentColor: Color,
    accentColor: Color,
    fontSizeSp: Int,
    modifier: Modifier = Modifier,
    onMentionOrHashtagClick: (String) -> Unit = {},
    metaContent: @Composable () -> Unit
) {
    val density = LocalDensity.current
    val layoutHolder = remember(text, fontSizeSp, searchQuery, entities) { TextLayoutResultHolder() }
    var relayoutTick by remember(text, fontSizeSp, searchQuery, entities) { mutableIntStateOf(0) }

    val inlineGapPx = with(density) { 8.dp.roundToPx() }
    val stackedTopGapPx = with(density) { 2.dp.roundToPx() }
    val baselineOffsetPx = with(density) { 1.dp.roundToPx() }

    val measurePolicy = remember(text, inlineGapPx, stackedTopGapPx, baselineOffsetPx, layoutHolder, relayoutTick) {
        object : MeasurePolicy {
            override fun MeasureScope.measure(
                measurables: List<Measurable>,
                constraints: Constraints
            ): MeasureResult {
                val textMeasurable = measurables[0]
                val metaMeasurable = measurables[1]

                val metaPlaceable = metaMeasurable.measure(
                    constraints.copy(minWidth = 0, minHeight = 0)
                )
                layoutHolder.measuredWithoutResult = false
                val textPlaceable = textMeasurable.measure(
                    constraints.copy(minWidth = 0, minHeight = 0)
                )
                val textLayout = layoutHolder.result
                if (textLayout == null) {
                    layoutHolder.measuredWithoutResult = true
                }

                val maxW = if (constraints.hasBoundedWidth) constraints.maxWidth else Int.MAX_VALUE

                if (textLayout != null && textLayout.lineCount > 0) {
                    val lastLine = textLayout.lineCount - 1
                    val isRtl = textLayout.getParagraphDirection(lastLine) == ResolvedTextDirection.Rtl
                    val lastLineRightPx = ceil(textLayout.getLineRight(lastLine)).toInt()
                    val lastLineLeftPx = floor(textLayout.getLineLeft(lastLine)).toInt()
                    val lastLineTopPx = floor(textLayout.getLineTop(lastLine)).toInt()
                    val lastLineBottomPx = ceil(textLayout.getLineBottom(lastLine)).toInt()

                    val fitsInline = if (!isRtl) {
                        lastLineRightPx + inlineGapPx + metaPlaceable.width <= maxW
                    } else {
                        lastLineLeftPx >= inlineGapPx + metaPlaceable.width
                    }

                    if (fitsInline) {
                        val contentWidth = if (!isRtl) {
                            maxOf(textPlaceable.width, lastLineRightPx + inlineGapPx + metaPlaceable.width)
                        } else {
                            textPlaceable.width
                        }
                        val totalWidth = contentWidth.coerceIn(constraints.minWidth, maxW)
                        val lastLineHeight = (lastLineBottomPx - lastLineTopPx).coerceAtLeast(metaPlaceable.height)
                        val metaY = (lastLineBottomPx - metaPlaceable.height + baselineOffsetPx)
                            .coerceAtLeast(lastLineTopPx + (lastLineHeight - metaPlaceable.height) / 2)
                            .coerceAtLeast(0)
                        val totalHeight = maxOf(
                            textPlaceable.height,
                            metaY + metaPlaceable.height
                        ).coerceAtLeast(constraints.minHeight)
                        val metaX = if (!isRtl) {
                            (totalWidth - metaPlaceable.width).coerceAtLeast(0)
                        } else {
                            0
                        }

                        return layout(totalWidth, totalHeight) {
                            textPlaceable.placeRelative(0, 0)
                            metaPlaceable.placeRelative(metaX, metaY)
                        }
                    }
                }

                val totalWidth = maxOf(textPlaceable.width, metaPlaceable.width)
                    .coerceIn(constraints.minWidth, maxW)
                val metaY = textPlaceable.height + stackedTopGapPx
                val totalHeight = (metaY + metaPlaceable.height).coerceAtLeast(constraints.minHeight)

                return layout(totalWidth, totalHeight) {
                    textPlaceable.placeRelative(0, 0)
                    metaPlaceable.placeRelative((totalWidth - metaPlaceable.width).coerceAtLeast(0), metaY)
                }
            }

            override fun IntrinsicMeasureScope.minIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int
            ): Int = maxOf(
                measurables[0].minIntrinsicWidth(height),
                measurables[1].minIntrinsicWidth(height)
            )

            override fun IntrinsicMeasureScope.maxIntrinsicWidth(
                measurables: List<IntrinsicMeasurable>,
                height: Int
            ): Int {
                val textW = measurables[0].maxIntrinsicWidth(height)
                val metaW = measurables[1].maxIntrinsicWidth(height)
                if (!text.contains('\n')) {
                    return textW + inlineGapPx + metaW
                }
                val lines = text.split('\n')
                val maxLineLen = lines.maxOfOrNull { it.length }?.coerceAtLeast(1) ?: 1
                val lastLineLen = lines.lastOrNull()?.length ?: 0
                val estimatedLastW = ((textW.toFloat() * lastLineLen) / maxLineLen).roundToInt()
                return maxOf(textW, estimatedLastW + inlineGapPx + metaW)
            }

            override fun IntrinsicMeasureScope.minIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int
            ): Int = measurables[0].minIntrinsicHeight(width)

            override fun IntrinsicMeasureScope.maxIntrinsicHeight(
                measurables: List<IntrinsicMeasurable>,
                width: Int
            ): Int = measurables[0].maxIntrinsicHeight(width)
        }
    }

    Layout(
        modifier = modifier,
        measurePolicy = measurePolicy,
        content = {
            FormattedMessageText(
                text = text,
                entities = entities,
                searchQuery = searchQuery,
                contentColor = contentColor,
                accentColor = accentColor,
                fontSizeSp = fontSizeSp,
                onMentionOrHashtagClick = onMentionOrHashtagClick,
                onTextLayout = { result ->
                    layoutHolder.result = result
                    if (layoutHolder.measuredWithoutResult) {
                        layoutHolder.measuredWithoutResult = false
                        relayoutTick++
                    }
                }
            )
            metaContent()
        }
    )
}

@Composable
private fun MediaCornerMetaPill(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(50),
        color = Color.Black.copy(alpha = 0.48f)
    ) {
        Box(modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.5.dp)) {
            content()
        }
    }
}

@Composable
private fun MessageMetaRow(
    message: ChatMessage,
    nowEpochMillis: Long,
    metaColor: Color,
    readTickColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp)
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
                    modifier = Modifier.size(11.dp)
                )
                Text(
                    text = "${secsLeft}s",
                    style = MaterialTheme.typography.labelSmall,
                    fontSize = 10.5.sp,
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
                modifier = Modifier.size(11.dp)
            )
        }
        if (message.isSilent) {
            Icon(
                imageVector = Icons.Rounded.NotificationsOff,
                contentDescription = "Silent",
                tint = metaColor,
                modifier = Modifier.size(11.dp)
            )
        }
        if (message.isChannelPost && message.viewCount > 0) {
            Icon(
                imageVector = Icons.Rounded.Visibility,
                contentDescription = "Views",
                tint = metaColor,
                modifier = Modifier.size(11.dp)
            )
            Text(
                text = formatCompactViewCount(message.viewCount),
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                color = metaColor
            )
        }
        if (message.isEdited) {
            Text(
                text = "edited",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 10.5.sp,
                color = metaColor
            )
        }
        Text(
            text = message.timestamp,
            style = MaterialTheme.typography.labelSmall,
            fontSize = 10.5.sp,
            color = metaColor
        )
        if (message.isFromMe) {
            when (message.deliveryStatus) {
                MessageDeliveryStatus.NONE -> Unit
                MessageDeliveryStatus.SENT -> Icon(
                    imageVector = Icons.Rounded.Done,
                    contentDescription = "Sent",
                    tint = metaColor,
                    modifier = Modifier.size(13.5.dp)
                )

                MessageDeliveryStatus.READ -> Icon(
                    imageVector = Icons.Rounded.DoneAll,
                    contentDescription = "Read",
                    tint = readTickColor,
                    modifier = Modifier.size(13.5.dp)
                )
            }
        }
    }
}

private fun formatCompactViewCount(count: Int): String = when {
    count >= 1_000_000 -> String.format(java.util.Locale.US, "%.1fM", count / 1_000_000f)
    count >= 1_000 -> String.format(java.util.Locale.US, "%.1fK", count / 1_000f)
    else -> count.toString()
}

@OptIn(ExperimentalFoundationApi::class, ExperimentalLayoutApi::class)
@Composable
fun MediaAlbumBubbleRow(
    messages: List<ChatMessage>,
    showSenderName: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    selectedMessageIds: Set<String>,
    isMultiSelectMode: Boolean,
    highlightedMessageId: String?,
    onTileClick: (ChatMessage) -> Unit,
    onTileLongPress: (ChatMessage) -> Unit,
    onSwipeToReply: (ChatMessage) -> Unit,
    onReplyQuoteClick: (String) -> Unit,
    onReactionClick: (String, String) -> Unit,
    modifier: Modifier = Modifier,
    bubbleCornerRadiusDp: Int = 22,
    nowEpochMillis: Long = 0L,
    appearance: AppearancePreferences? = null,
    palette: ChatColorPalette? = null
) {
    val lead = messages.firstOrNull() ?: return
    val tail = messages.last()
    val haptics = LocalHapticFeedback.current
    val density = LocalDensity.current

    val activeAccent = palette?.accent ?: MaterialTheme.colorScheme.primary
    val isCompact = appearance?.chatDensity == ChatDensity.COMPACT
    val activeBubbleStyle = appearance?.bubbleStyle ?: BubbleStyle.SQUIRCLE
    val activeFillMode = appearance?.bubbleFillMode ?: BubbleFillMode.SOFT_TINT
    val activeHairlineBorders = appearance?.hairlineBorders ?: false
    val isBoldMode = palette != null && activeFillMode == BubbleFillMode.BOLD_ACCENT
    val isAccentSurface = palette != null && lead.isFromMe && isBoldMode
    val gradientColors = if (isAccentSurface) palette?.boldOutgoingGradient else null

    val isHighlighted = messages.any { it.id == highlightedMessageId }
    val anySelected = messages.any { it.id in selectedMessageIds }
    val rowHighlightColor by animateColorAsState(
        targetValue = when {
            anySelected -> activeAccent.copy(alpha = 0.14f)
            isHighlighted -> MaterialTheme.colorScheme.tertiary.copy(alpha = 0.18f)
            else -> Color.Transparent
        },
        label = "albumRowHighlight"
    )

    val bubbleShape = remember(
        appearance?.bubbleStyle,
        lead.isFromMe,
        isFirstInGroup,
        isLastInGroup,
        bubbleCornerRadiusDp,
        density
    ) {
        if (appearance != null) {
            bubbleShapeFor(
                style = activeBubbleStyle,
                isFromMe = lead.isFromMe,
                isFirstInGroup = isFirstInGroup,
                isLastInGroup = isLastInGroup,
                density = density,
                cornerRadiusDp = bubbleCornerRadiusDp
            )
        } else {
            RoundedCornerShape(bubbleCornerRadiusDp.dp)
        }
    }

    val bubbleContainerColor = if (palette != null) {
        when {
            !lead.isFromMe -> palette.incomingBubble
            isBoldMode -> palette.boldOutgoingBubble
            else -> palette.softOutgoingBubble
        }
    } else {
        if (lead.isFromMe) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh
    }
    val bubbleContentColor = if (palette != null) {
        when {
            !lead.isFromMe -> palette.incomingText
            isBoldMode -> palette.boldOutgoingText
            else -> palette.softOutgoingText
        }
    } else {
        if (lead.isFromMe) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface
    }
    val metaColor = if (palette != null) {
        if (isAccentSurface) bubbleContentColor.copy(alpha = 0.78f) else palette.mutedMeta
    } else {
        bubbleContentColor.copy(alpha = 0.72f)
    }
    val readTickColor = palette?.readTick ?: MaterialTheme.colorScheme.primary

    val containerWidthPx = LocalWindowInfo.current.containerSize.width
    val screenWidthDp = with(density) { containerWidthPx.toDp() }
    val maxBubbleWidth = (screenWidthDp * 0.80f).coerceIn(240.dp, 360.dp)

    val captionText = remember(messages) {
        messages.firstNotNullOfOrNull { m ->
            when (val c = m.content) {
                is MessageContent.Photo -> c.caption.takeIf { it.isNotBlank() }
                is MessageContent.Video -> c.caption.takeIf { it.isNotBlank() }
                else -> null
            }
        }
    }

    var dragOffsetX by remember(lead.id) { mutableFloatStateOf(0f) }
    val animatedOffsetX by animateFloatAsState(targetValue = dragOffsetX, label = "albumSwipeX")

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(rowHighlightColor)
            .pointerInput(lead.id, isMultiSelectMode) {
                if (isMultiSelectMode) return@pointerInput
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (dragOffsetX <= -72f) onSwipeToReply(lead)
                        dragOffsetX = 0f
                    },
                    onDragCancel = { dragOffsetX = 0f },
                    onHorizontalDrag = { _, dragAmount ->
                        dragOffsetX = (dragOffsetX + dragAmount).coerceIn(-120f, 0f)
                    }
                )
            }
            .padding(
                start = if (isCompact) 6.dp else 8.dp,
                end = if (isCompact) 6.dp else 8.dp,
                top = if (isFirstInGroup) 3.dp else 1.dp,
                bottom = if (isLastInGroup) 3.dp else 1.dp
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .offset { IntOffset(animatedOffsetX.roundToInt(), 0) },
            horizontalArrangement = if (lead.isFromMe) Arrangement.End else Arrangement.Start,
            verticalAlignment = Alignment.Bottom
        ) {
            if (!lead.isFromMe && showSenderName) {
                if (isLastInGroup) {
                    TelegramAvatar(
                        title = lead.senderName,
                        initials = lead.senderName.firstOrNull()?.uppercaseChar()?.toString() ?: "U",
                        avatarColorHex = lead.senderColorHex,
                        avatarPath = lead.senderAvatarPath,
                        size = 28.dp,
                        modifier = Modifier.padding(end = 6.dp)
                    )
                } else {
                    Spacer(modifier = Modifier.width(34.dp))
                }
            }

            Column(horizontalAlignment = if (lead.isFromMe) Alignment.End else Alignment.Start) {
                Surface(
                    modifier = Modifier
                        .widthIn(min = 220.dp, max = maxBubbleWidth)
                        .clip(bubbleShape),
                    shape = bubbleShape,
                    color = if (gradientColors != null) Color.Transparent else bubbleContainerColor,
                    contentColor = bubbleContentColor,
                    border = if (palette != null && activeHairlineBorders) {
                        BorderStroke(0.5.dp, if (lead.isFromMe) palette.accent.copy(alpha = 0.45f) else palette.divider)
                    } else null,
                    shadowElevation = if (palette != null && !activeHairlineBorders) 0.5.dp else 0.dp
                ) {
                    Column(
                        modifier = Modifier
                            .then(if (gradientColors != null) Modifier.background(Brush.linearGradient(gradientColors)) else Modifier)
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!lead.isFromMe && showSenderName && isFirstInGroup) {
                            Text(
                                text = lead.senderName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = palette?.accent ?: Color(lead.senderColorHex),
                                modifier = Modifier.padding(horizontal = 4.dp)
                            )
                        }

                        lead.replyTo?.let { reply ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .clickable { onReplyQuoteClick(reply.messageId) },
                                shape = RoundedCornerShape(8.dp),
                                color = activeAccent.copy(alpha = 0.08f)
                            ) {
                                Text(
                                    text = "${reply.senderName}: ${reply.snippet}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = metaColor,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        Box {
                            Column(
                                modifier = Modifier.clip(RoundedCornerShape(14.dp)),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val displayed = messages.take(10)
                                val hasLeadHero = displayed.size % 2 == 1
                                if (hasLeadHero) {
                                    AlbumGridTile(
                                        msg = displayed.first(),
                                        selected = displayed.first().id in selectedMessageIds,
                                        isMultiSelectMode = isMultiSelectMode,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(172.dp),
                                        onClick = { onTileClick(displayed.first()) },
                                        onLongClick = {
                                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            onTileLongPress(displayed.first())
                                        }
                                    )
                                }
                                val remaining = if (hasLeadHero) displayed.drop(1) else displayed
                                remaining.chunked(2).forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        pair.forEach { item ->
                                            AlbumGridTile(
                                                msg = item,
                                                selected = item.id in selectedMessageIds,
                                                isMultiSelectMode = isMultiSelectMode,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(126.dp),
                                                onClick = { onTileClick(item) },
                                                onLongClick = {
                                                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                                    onTileLongPress(item)
                                                }
                                            )
                                        }
                                    }
                                }
                            }

                            if (captionText == null) {
                                MediaCornerMetaPill(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(6.dp)
                                ) {
                                    MessageMetaRow(
                                        message = tail,
                                        nowEpochMillis = nowEpochMillis,
                                        metaColor = Color.White.copy(alpha = 0.92f),
                                        readTickColor = Color(0xFF7AD7FF)
                                    )
                                }
                            }
                        }

                        if (!captionText.isNullOrBlank()) {
                            Text(
                                text = captionText,
                                style = MaterialTheme.typography.bodyMedium,
                                color = bubbleContentColor,
                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                            )
                            Box(
                                modifier = Modifier
                                    .align(Alignment.End)
                                    .padding(horizontal = 4.dp)
                            ) {
                                MessageMetaRow(
                                    message = tail,
                                    nowEpochMillis = nowEpochMillis,
                                    metaColor = metaColor,
                                    readTickColor = readTickColor
                                )
                            }
                        }
                    }
                }

                if (tail.reactions.isNotEmpty()) {
                    FlowRow(
                        modifier = Modifier.padding(top = 3.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        tail.reactions.forEach { reaction ->
                            Surface(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onReactionClick(tail.id, reaction.emoji) },
                                shape = RoundedCornerShape(50),
                                color = if (reaction.isSelectedByMe) activeAccent else (palette?.topBarBg ?: MaterialTheme.colorScheme.surfaceContainerHigh)
                            ) {
                                Text(
                                    text = "${reaction.emoji} ${reaction.count}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = if (reaction.isSelectedByMe) (palette?.onAccent ?: Color.White) else (palette?.topBarContent ?: MaterialTheme.colorScheme.onSurface),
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

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlbumGridTile(
    msg: ChatMessage,
    selected: Boolean,
    isMultiSelectMode: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val photo = msg.content as? MessageContent.Photo
    val video = msg.content as? MessageContent.Video
    val filePath = photo?.localPath ?: video?.thumbnailPath
    val file = remember(filePath) {
        filePath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }
    val miniBytes = photo?.minithumbnailBytes ?: video?.minithumbnailBytes
    val miniBitmap = remember(miniBytes) {
        miniBytes?.let { bytes ->
            runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap() }.getOrNull()
        }
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1A222C))
            .combinedClickable(onClick = onClick, onLongClick = onLongClick),
        contentAlignment = Alignment.Center
    ) {
        if (miniBitmap != null) {
            Image(
                bitmap = miniBitmap,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
        if (file != null) {
            AsyncImage(
                model = file,
                contentDescription = photo?.title ?: video?.title ?: "Album item",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else if (miniBitmap == null && photo != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.linearGradient(
                            colors = listOf(Color(photo.gradientStartHex), Color(photo.gradientEndHex))
                        )
                    )
            )
        }
        if (video != null) {
            Surface(
                modifier = Modifier.size(34.dp),
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.55f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = "Video",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
        if (isMultiSelectMode) {
            Icon(
                imageVector = if (selected) Icons.Rounded.CheckCircle else Icons.Rounded.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (selected) MaterialTheme.colorScheme.primary else Color.White,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
                    .size(20.dp)
            )
        }
    }
}
