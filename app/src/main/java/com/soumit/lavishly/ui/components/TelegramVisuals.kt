package com.soumit.lavishly.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.soumit.lavishly.data.chat.MessageTextEntity
import com.soumit.lavishly.data.chat.MessageTextEntityType
import com.soumit.lavishly.data.telegram.TelegramBackgroundItem
import com.soumit.lavishly.data.telegram.TelegramBackgroundKind
import com.soumit.lavishly.ui.secret.SecretEmerald
import java.io.File
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TelegramAvatar(
    title: String,
    initials: String,
    avatarColorHex: Long,
    modifier: Modifier = Modifier,
    avatarPath: String? = null,
    size: Dp = 48.dp,
    isSavedMessages: Boolean = false,
    isOnline: Boolean = false,
    isSecret: Boolean = false,
    badgeBorderColor: Color = MaterialTheme.colorScheme.surface
) {
    val avatarFile = remember(avatarPath) {
        avatarPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
    }

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.BottomEnd
    ) {
        Surface(
            modifier = Modifier.fillMaxSize(),
            shape = CircleShape,
            color = Color(avatarColorHex)
        ) {
            Box(contentAlignment = Alignment.Center) {
                when {
                    isSavedMessages -> {
                        Icon(
                            imageVector = Icons.Rounded.Bookmark,
                            contentDescription = title,
                            tint = Color.White,
                            modifier = Modifier.size(size * 0.46f)
                        )
                    }
                    avatarFile != null -> {
                        AsyncImage(
                            model = avatarFile,
                            contentDescription = title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                    else -> {
                        Text(
                            text = initials,
                            style = if (size >= 56.dp) {
                                MaterialTheme.typography.titleLarge
                            } else if (size >= 40.dp) {
                                MaterialTheme.typography.titleMedium
                            } else {
                                MaterialTheme.typography.labelLarge
                            },
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }
            }
        }

        if (isSecret) {
            Surface(
                modifier = Modifier.size((size * 0.38f).coerceIn(14.dp, 22.dp)),
                shape = CircleShape,
                color = SecretEmerald,
                border = BorderStroke(1.5.dp, badgeBorderColor)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Encrypted",
                        tint = Color.White,
                        modifier = Modifier.size((size * 0.22f).coerceIn(9.dp, 13.dp))
                    )
                }
            }
        } else if (isOnline) {
            val dotSize = (size * 0.28f).coerceIn(10.dp, 15.dp)
            Box(
                modifier = Modifier
                    .size(dotSize)
                    .clip(CircleShape)
                    .background(badgeBorderColor)
                    .padding(2.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF22C55E))
            )
        }
    }
}

@Composable
fun TelegramBackgroundLayer(
    background: TelegramBackgroundItem?,
    isDarkTheme: Boolean,
    fallbackColor: Color,
    modifier: Modifier = Modifier
) {
    if (background == null) {
        Box(modifier = modifier.fillMaxSize().background(fallbackColor))
        return
    }

    when (val kind = background.kind) {
        is TelegramBackgroundKind.Wallpaper -> {
            val wallpaperFile = remember(kind.localPath) {
                kind.localPath?.takeIf { it.isNotBlank() }?.let(::File)?.takeIf { it.exists() && it.length() > 0L }
            }
            Box(modifier = modifier.fillMaxSize().background(fallbackColor)) {
                if (wallpaperFile != null) {
                    AsyncImage(
                        model = wallpaperFile,
                        contentDescription = background.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (kind.isBlurred) Modifier.blur(14.dp) else Modifier)
                    )
                    if (isDarkTheme) {
                        val dimAlpha = (background.darkThemeDimming / 100f).coerceIn(0.18f, 0.72f)
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = dimAlpha))
                        )
                    }
                }
            }
        }

        is TelegramBackgroundKind.Fill -> {
            val brush = remember(kind.colorsRgb, kind.rotationAngle) {
                createGradientBrush(kind.colorsRgb, kind.rotationAngle)
            }
            Box(modifier = modifier.fillMaxSize().background(brush))
        }

        is TelegramBackgroundKind.Pattern -> {
            val brush = remember(kind.colorsRgb, kind.rotationAngle) {
                createGradientBrush(kind.colorsRgb, kind.rotationAngle)
            }
            val rasterPatternFile = remember(kind.patternPath) {
                val path = kind.patternPath ?: return@remember null
                if (path.endsWith(".tgv", ignoreCase = true)) return@remember null
                File(path).takeIf { it.exists() && it.length() > 0L }
            }
            Box(modifier = modifier.fillMaxSize().background(brush)) {
                if (rasterPatternFile != null) {
                    AsyncImage(
                        model = rasterPatternFile,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha((kind.intensity / 100f).coerceIn(0.08f, 0.35f))
                    )
                }
            }
        }

        is TelegramBackgroundKind.ChatTheme -> {
            Box(modifier = modifier.fillMaxSize().background(fallbackColor))
        }
    }
}

private fun createGradientBrush(colorsRgb: List<Int>, rotationAngle: Int): Brush {
    val cols = colorsRgb.map(::Color)
    if (cols.isEmpty()) return Brush.verticalGradient(listOf(Color(0xFF1F3A52), Color(0xFF0E1D2A)))
    if (cols.size == 1) return Brush.verticalGradient(listOf(cols[0], cols[0]))
    val rad = Math.toRadians(rotationAngle.toDouble())
    val dx = cos(rad).toFloat()
    val dy = sin(rad).toFloat()
    return Brush.linearGradient(
        colors = cols,
        start = Offset(0f, 0f),
        end = Offset(600f * (0.5f + dx), 1000f * (0.5f + dy))
    )
}

@Composable
fun FormattedMessageText(
    text: String,
    entities: List<MessageTextEntity>,
    searchQuery: String,
    contentColor: Color,
    accentColor: Color,
    fontSizeSp: Int = 16,
    modifier: Modifier = Modifier,
    onTextLayout: (TextLayoutResult) -> Unit = {},
    onMentionOrHashtagClick: (String) -> Unit = {}
) {
    val hasSpoilers = remember(entities) { entities.any { it.type == MessageTextEntityType.SPOILER } }
    var spoilersRevealed by remember(text) { mutableStateOf(false) }

    val highlightBg = MaterialTheme.colorScheme.tertiary
    val highlightFg = MaterialTheme.colorScheme.onTertiary

    val annotated = remember(
        text,
        entities,
        searchQuery,
        spoilersRevealed,
        contentColor,
        accentColor,
        highlightBg,
        highlightFg
    ) {
        buildAnnotatedString {
            append(text)
            val n = text.length

            entities.forEach { entity ->
                val start = entity.offset.coerceIn(0, n)
                val end = (entity.offset + entity.length).coerceIn(start, n)
                if (end <= start) return@forEach

                when (entity.type) {
                    MessageTextEntityType.BOLD -> addStyle(
                        SpanStyle(fontWeight = FontWeight.Bold),
                        start,
                        end
                    )
                    MessageTextEntityType.ITALIC -> addStyle(
                        SpanStyle(fontStyle = FontStyle.Italic),
                        start,
                        end
                    )
                    MessageTextEntityType.UNDERLINE -> addStyle(
                        SpanStyle(textDecoration = TextDecoration.Underline),
                        start,
                        end
                    )
                    MessageTextEntityType.STRIKETHROUGH -> addStyle(
                        SpanStyle(textDecoration = TextDecoration.LineThrough),
                        start,
                        end
                    )
                    MessageTextEntityType.CODE,
                    MessageTextEntityType.PRE -> addStyle(
                        SpanStyle(
                            fontFamily = FontFamily.Monospace,
                            background = contentColor.copy(alpha = 0.1f)
                        ),
                        start,
                        end
                    )
                    MessageTextEntityType.URL -> {
                        val rawUrl = text.substring(start, end)
                        val normalized = if (rawUrl.startsWith("http://") || rawUrl.startsWith("https://")) {
                            rawUrl
                        } else {
                            "https://$rawUrl"
                        }
                        addLink(
                            url = LinkAnnotation.Url(
                                url = normalized,
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = accentColor,
                                        textDecoration = TextDecoration.Underline
                                    )
                                )
                            ),
                            start = start,
                            end = end
                        )
                    }
                    MessageTextEntityType.TEXT_URL -> {
                        val target = entity.url?.takeIf { it.isNotBlank() }
                        if (target != null) {
                            addLink(
                                url = LinkAnnotation.Url(
                                    url = target,
                                    styles = TextLinkStyles(
                                        style = SpanStyle(
                                            color = accentColor,
                                            textDecoration = TextDecoration.Underline
                                        )
                                    )
                                ),
                                start = start,
                                end = end
                            )
                        } else {
                            addStyle(
                                SpanStyle(
                                    color = accentColor,
                                    textDecoration = TextDecoration.Underline
                                ),
                                start,
                                end
                            )
                        }
                    }
                    MessageTextEntityType.MENTION,
                    MessageTextEntityType.HASHTAG -> {
                        val token = text.substring(start, end)
                        addLink(
                            clickable = LinkAnnotation.Clickable(
                                tag = "token_$start",
                                styles = TextLinkStyles(
                                    style = SpanStyle(
                                        color = accentColor,
                                        fontWeight = FontWeight.Medium
                                    )
                                ),
                                linkInteractionListener = { onMentionOrHashtagClick(token) }
                            ),
                            start = start,
                            end = end
                        )
                    }
                    MessageTextEntityType.SPOILER -> {
                        if (!spoilersRevealed) {
                            addStyle(
                                SpanStyle(
                                    color = Color.Transparent,
                                    background = contentColor.copy(alpha = 0.25f)
                                ),
                                start,
                                end
                            )
                        } else {
                            addStyle(
                                SpanStyle(
                                    background = contentColor.copy(alpha = 0.08f)
                                ),
                                start,
                                end
                            )
                        }
                    }
                }
            }

            val trimmed = searchQuery.trim()
            if (trimmed.isNotEmpty()) {
                val lowerText = text.lowercase()
                val lowerQuery = trimmed.lowercase()
                var idx = 0
                while (true) {
                    val found = lowerText.indexOf(lowerQuery, idx)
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
                    idx = found + lowerQuery.length
                }
            }
        }
    }

    Text(
        text = annotated,
        style = MaterialTheme.typography.bodyLarge.copy(
            fontSize = fontSizeSp.sp,
            lineHeight = (fontSizeSp + 4).sp
        ),
        color = contentColor,
        onTextLayout = onTextLayout,
        modifier = if (hasSpoilers && !spoilersRevealed) {
            modifier.clickable { spoilersRevealed = true }
        } else {
            modifier
        }
    )
}
