package com.soumit.lavishly.preview

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AttachFile
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Done
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.EmojiEmotions
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.Photo
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.PreviewLightDark
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.soumit.lavishly.data.chat.ChatMessage
import com.soumit.lavishly.data.chat.MessageContent
import com.soumit.lavishly.data.chats.ChatItem
import com.soumit.lavishly.data.chats.ChatType
import com.soumit.lavishly.data.chats.MessageDeliveryStatus
import com.soumit.lavishly.ui.theme.LavishlyTheme
import kotlin.math.roundToInt

/**
 * Unified, deduplicated Chat Screen theme catalog.
 *
 * Architecture designed for Settings -> Chat Themes:
 * 1. [ChatColorConcept] (13 distinct base color worlds—zero overlapping look-alikes)
 * 2. [ChatThemeConfig] (mix & match BubbleStyle, BubbleFillMode, WallpaperPattern,
 *    HeaderStyle, ComposerStyle, and ChatDensity so any theme always feels fresh)
 *
 * Open in Android Studio's Split / Design pane to inspect all themes in Light & Dark mode.
 */

// =============================================================================
// PART 1: CLASSIC, VIBRANT & PRO COLOR CONCEPTS (01 - 07)
// =============================================================================

@PreviewLightDark
@Composable
fun Theme01_WhatsAppEmeraldPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.WHATSAPP_EMERALD,
        config = ChatColorConcept.WHATSAPP_EMERALD.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme02_CobaltBluePreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.COBALT_BLUE,
        config = ChatColorConcept.COBALT_BLUE.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme03_OceanicAuroraPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.OCEANIC_AURORA,
        config = ChatColorConcept.OCEANIC_AURORA.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme04_SunsetGradientPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.SUNSET_GRADIENT,
        config = ChatColorConcept.SUNSET_GRADIENT.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme05_NoirChampagneGoldPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.NOIR_GOLD,
        config = ChatColorConcept.NOIR_GOLD.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme06_CyberNeonPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.CYBER_NEON,
        config = ChatColorConcept.CYBER_NEON.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme07_SwissMonochromePreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.SWISS_MONO,
        config = ChatColorConcept.SWISS_MONO.defaultConfig
    )
}

// =============================================================================
// PART 2: CUTE & BABY PASTEL COLOR CONCEPTS (08 - 13)
// =============================================================================

@PreviewLightDark
@Composable
fun Theme08_BabyBlushPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.BABY_BLUSH,
        config = ChatColorConcept.BABY_BLUSH.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme09_BabySkyCloudPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.BABY_SKY,
        config = ChatColorConcept.BABY_SKY.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme10_HoneybearCreamPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.HONEYBEAR,
        config = ChatColorConcept.HONEYBEAR.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme11_LavenderBobaPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.LAVENDER_BOBA,
        config = ChatColorConcept.LAVENDER_BOBA.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme12_MatchaMilkPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.MATCHA_MILK,
        config = ChatColorConcept.MATCHA_MILK.defaultConfig
    )
}

@PreviewLightDark
@Composable
fun Theme13_MilkTeaTeddyPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.MILK_TEA_TEDDY,
        config = ChatColorConcept.MILK_TEA_TEDDY.defaultConfig
    )
}

// =============================================================================
// PART 3: REMIX SHOWCASE (Same Base Color, Different Layout / Fill / Pattern)
// Demonstrates how users can customize any theme in Settings so it stays fresh.
// =============================================================================

@PreviewLightDark
@Composable
fun Remix01_BabyBlushBoldEditorialPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.BABY_BLUSH,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            density = ChatDensity.COMFORTABLE,
            draftText = "Same blush color, sleek bold fill!"
        )
    )
}

@PreviewLightDark
@Composable
fun Remix02_CobaltBlueCompactProPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.COBALT_BLUE,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.MINIMAL_COMPACT,
            composerStyle = ComposerStyle.FLUSH_BAR,
            density = ChatDensity.COMPACT,
            hairlineBorders = true,
            draftText = "Dense pro mode on Cobalt"
        )
    )
}

@PreviewLightDark
@Composable
fun Remix03_MilkTeaPaperStationeryPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.MILK_TEA_TEDDY,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.GRID,
            headerStyle = HeaderStyle.WHATSAPP,
            composerStyle = ComposerStyle.FLUSH_BAR,
            density = ChatDensity.COMFORTABLE,
            hairlineBorders = true,
            draftText = "Stationery sepia remix"
        )
    )
}

@PreviewLightDark
@Composable
fun Remix04_WhatsAppEmeraldSecretOverlayPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.WHATSAPP_EMERALD,
        config = ChatColorConcept.WHATSAPP_EMERALD.defaultConfig.copy(draftText = ""),
        chat = PreviewDemoData.secretChat,
        messages = PreviewDemoData.secretMessages
    )
}

// =============================================================================
// PART 4: BABYISH & CLOUDY CHAT CARD DESIGNS (01 - 06)
// Real custom cloud silhouettes, thought-cloud puff tails, stitched baby
// blanket pillows, bear-ear kawaii cards, glossy jelly bubbles & lullaby glow.
// =============================================================================

@PreviewLightDark
@Composable
fun Baby01_FluffyScallopedCloudPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.BABY_SKY,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.FLUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.CLOUDS,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            hairlineBorders = true,
            draftText = "Fluffy scalloped clouds ☁️"
        )
    )
}

@PreviewLightDark
@Composable
fun Baby02_ThoughtCloudPuffTailPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.LAVENDER_BOBA,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.THOUGHT_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            headerStyle = HeaderStyle.CUTE_SPARKLE,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            hairlineBorders = true,
            draftText = "Daydreaming in cloud puffs ✨"
        )
    )
}

@PreviewLightDark
@Composable
fun Baby03_QuiltStitchPillowPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.HONEYBEAR,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.QUILT_STITCH,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            hairlineBorders = true,
            draftText = "Stitched baby blanket card 🧸"
        )
    )
}

@PreviewLightDark
@Composable
fun Baby04_BearEarKawaiiCardsPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.BABY_BLUSH,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.BEAR_EAR,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.HEARTS,
            headerStyle = HeaderStyle.CUTE_HEART,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            hairlineBorders = true,
            draftText = "Bear ears on every group 🐻💕"
        )
    )
}

@PreviewLightDark
@Composable
fun Baby05_JellyBubbleGlossPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.MATCHA_MILK,
        config = ChatThemeConfig(
            bubbleStyle = BubbleStyle.JELLY_GLOSS,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.CUTE_SPARKLE,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            hairlineBorders = true,
            draftText = "Glossy pastel bath bubbles 🫧"
        )
    )
}

@PreviewLightDark
@Composable
fun Baby06_LullabyNightlightPreview() {
    ThemePreviewHost(
        colorConcept = ChatColorConcept.LULLABY_NIGHTLIGHT,
        config = ChatColorConcept.LULLABY_NIGHTLIGHT.defaultConfig
    )
}

// =============================================================================
// THEME SYSTEM MODELS (14 BASE COLOR CONCEPTS + CUSTOMIZATION AXES)
// =============================================================================

enum class BubbleStyle {
    WHATSAPP_TOP_TAIL,
    TELEGRAM_BOTTOM_TAIL,
    PUFFY_CLOUD,
    FLUFFY_CLOUD,
    THOUGHT_CLOUD,
    QUILT_STITCH,
    BEAR_EAR,
    JELLY_GLOSS,
    SQUIRCLE,
    COMPACT_PRO
}

enum class BubbleFillMode {
    SOFT_TINT,
    BOLD_ACCENT
}

enum class WallpaperPattern {
    NONE,
    DOTS,
    HEARTS,
    STARS,
    CLOUDS,
    GRID
}

enum class HeaderStyle {
    WHATSAPP,
    CENTERED_AVATAR,
    MINIMAL_COMPACT,
    CUTE_HEART,
    CUTE_SPARKLE
}

enum class ComposerStyle {
    WHATSAPP_FAB,
    UNIFIED_PILL,
    FLUSH_BAR
}

enum class ChatDensity {
    COMFORTABLE,
    COMPACT
}

data class ChatThemeConfig(
    val bubbleStyle: BubbleStyle,
    val bubbleFill: BubbleFillMode,
    val wallpaper: WallpaperPattern,
    val headerStyle: HeaderStyle,
    val composerStyle: ComposerStyle,
    val density: ChatDensity = ChatDensity.COMFORTABLE,
    val hairlineBorders: Boolean = false,
    val draftText: String = "Looks super clean!"
)

data class ChatColorPalette(
    val canvasBg: Color,
    val patternTint: Color,
    val topBarBg: Color,
    val topBarContent: Color,
    val topBarSubtitle: Color,
    val incomingBubble: Color,
    val incomingText: Color,
    val softOutgoingBubble: Color,
    val softOutgoingText: Color,
    val boldOutgoingBubble: Color,
    val boldOutgoingText: Color,
    val boldOutgoingGradient: List<Color>? = null,
    val accent: Color,
    val onAccent: Color,
    val readTick: Color,
    val mutedMeta: Color,
    val composerBg: Color,
    val datePillBg: Color,
    val divider: Color
)

enum class ChatColorConcept(
    val displayName: String,
    val defaultConfig: ChatThemeConfig
) {
    WHATSAPP_EMERALD(
        displayName = "Emerald Classic",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.WHATSAPP_TOP_TAIL,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.WHATSAPP,
            composerStyle = ComposerStyle.WHATSAPP_FAB
        )
    ),
    COBALT_BLUE(
        displayName = "Cobalt Blue",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.TELEGRAM_BOTTOM_TAIL,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.MINIMAL_COMPACT,
            composerStyle = ComposerStyle.UNIFIED_PILL
        )
    ),
    OCEANIC_AURORA(
        displayName = "Oceanic Aurora",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.TELEGRAM_BOTTOM_TAIL,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.WHATSAPP,
            composerStyle = ComposerStyle.WHATSAPP_FAB
        )
    ),
    SUNSET_GRADIENT(
        displayName = "Sunset Gradient",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            draftText = "Vibrant gradient DM ✨"
        )
    ),
    NOIR_GOLD(
        displayName = "Champagne Gold",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.WHATSAPP,
            composerStyle = ComposerStyle.FLUSH_BAR,
            hairlineBorders = true
        )
    ),
    CYBER_NEON(
        displayName = "Cyber Neon",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.GRID,
            headerStyle = HeaderStyle.MINIMAL_COMPACT,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            hairlineBorders = true
        )
    ),
    SWISS_MONO(
        displayName = "Swiss Monochrome",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            headerStyle = HeaderStyle.MINIMAL_COMPACT,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            hairlineBorders = true
        )
    ),
    BABY_BLUSH(
        displayName = "Baby Blush",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.HEARTS,
            headerStyle = HeaderStyle.CUTE_HEART,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            draftText = "Strawberry milk pink 💕"
        )
    ),
    BABY_SKY(
        displayName = "Baby Sky",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.CLOUDS,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            draftText = "Fluffy pastel clouds ☁️"
        )
    ),
    HONEYBEAR(
        displayName = "Honeybear",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            headerStyle = HeaderStyle.CUTE_SPARKLE,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            draftText = "Warm honey & cream 🍯"
        )
    ),
    LAVENDER_BOBA(
        displayName = "Lavender Boba",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            headerStyle = HeaderStyle.CUTE_SPARKLE,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            draftText = "Boba run after 5? 🧋"
        )
    ),
    MATCHA_MILK(
        displayName = "Matcha Milk",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.WHATSAPP_TOP_TAIL,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.WHATSAPP,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            draftText = "Iced matcha latte 🍵"
        )
    ),
    MILK_TEA_TEDDY(
        displayName = "Milk Tea Teddy",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.WHATSAPP_FAB,
            draftText = "Cozy oat milk tea 🧸"
        )
    ),
    LULLABY_NIGHTLIGHT(
        displayName = "Lullaby Moon",
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.THOUGHT_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            headerStyle = HeaderStyle.CENTERED_AVATAR,
            composerStyle = ComposerStyle.UNIFIED_PILL,
            hairlineBorders = true,
            draftText = "Sleepy moon & stars 🌙"
        )
    );

    fun palette(dark: Boolean): ChatColorPalette = when (this) {
        WHATSAPP_EMERALD -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF0B141A),
                patternTint = Color(0xFF182229),
                topBarBg = Color(0xFF1F2C34),
                topBarContent = Color(0xFFE9EDEF),
                topBarSubtitle = Color(0xFF8696A0),
                incomingBubble = Color(0xFF1F2C34),
                incomingText = Color(0xFFE9EDEF),
                softOutgoingBubble = Color(0xFF005C4B),
                softOutgoingText = Color(0xFFE9EDEF),
                boldOutgoingBubble = Color(0xFF00A884),
                boldOutgoingText = Color(0xFF06211B),
                accent = Color(0xFF00A884),
                onAccent = Color(0xFF0B141A),
                readTick = Color(0xFF53BDEB),
                mutedMeta = Color(0xFF8696A0),
                composerBg = Color(0xFF1F2C34),
                datePillBg = Color(0xFF182229),
                divider = Color(0xFF233138)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFEFEAE2),
                patternTint = Color(0xFFDCD5CA),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF111B21),
                topBarSubtitle = Color(0xFF667781),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF111B21),
                softOutgoingBubble = Color(0xFFD9FDD3),
                softOutgoingText = Color(0xFF111B21),
                boldOutgoingBubble = Color(0xFF008069),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF00A884),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF53BDEB),
                mutedMeta = Color(0xFF667781),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFFFFFFF),
                divider = Color(0xFFE9EDEF)
            )
        }

        COBALT_BLUE -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF0E141B),
                patternTint = Color(0xFF192430),
                topBarBg = Color(0xFF141C26),
                topBarContent = Color(0xFFF3F6FA),
                topBarSubtitle = Color(0xFF60A5FA),
                incomingBubble = Color(0xFF1B2430),
                incomingText = Color(0xFFF3F6FA),
                softOutgoingBubble = Color(0xFF1D3557),
                softOutgoingText = Color(0xFFF3F6FA),
                boldOutgoingBubble = Color(0xFF2C6BED),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF3B82F6),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF93C5FD),
                mutedMeta = Color(0xFF8B9AB0),
                composerBg = Color(0xFF1B2430),
                datePillBg = Color(0xFF17202B),
                divider = Color(0xFF243040)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFFFFF),
                patternTint = Color(0xFFE2E8F0),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF0F172A),
                topBarSubtitle = Color(0xFF2563EB),
                incomingBubble = Color(0xFFF1F5F9),
                incomingText = Color(0xFF0F172A),
                softOutgoingBubble = Color(0xFFE1EEFF),
                softOutgoingText = Color(0xFF0F2747),
                boldOutgoingBubble = Color(0xFF2C6BED),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF2C6BED),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFBFDBFE),
                mutedMeta = Color(0xFF64748B),
                composerBg = Color(0xFFF1F5F9),
                datePillBg = Color(0xFFF1F5F9),
                divider = Color(0xFFE2E8F0)
            )
        }

        OCEANIC_AURORA -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF06131A),
                patternTint = Color(0xFF0E2936),
                topBarBg = Color(0xFF0A1D26),
                topBarContent = Color(0xFFE6FAFF),
                topBarSubtitle = Color(0xFF2DD4BF),
                incomingBubble = Color(0xFF0F2633),
                incomingText = Color(0xFFE6FAFF),
                softOutgoingBubble = Color(0xFF113E47),
                softOutgoingText = Color(0xFFE6FAFF),
                boldOutgoingBubble = Color(0xFF0D9488),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF0F766E), Color(0xFF0369A1)),
                accent = Color(0xFF14B8A6),
                onAccent = Color(0xFF042F2E),
                readTick = Color(0xFF67E8F9),
                mutedMeta = Color(0xFF7EA9BA),
                composerBg = Color(0xFF0F2633),
                datePillBg = Color(0xFF0C212B),
                divider = Color(0xFF153240)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFF0FDFA),
                patternTint = Color(0xFF99F6E4),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF0F2E36),
                topBarSubtitle = Color(0xFF0D9488),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF0F2E36),
                softOutgoingBubble = Color(0xFFCCFBF1),
                softOutgoingText = Color(0xFF0F2E36),
                boldOutgoingBubble = Color(0xFF0D9488),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF0D9488), Color(0xFF0284C7)),
                accent = Color(0xFF0D9488),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFA5F3FC),
                mutedMeta = Color(0xFF527D87),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFCCFBF1),
                divider = Color(0xFFCCFBF1)
            )
        }

        SUNSET_GRADIENT -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF000000),
                patternTint = Color(0xFF27272A),
                topBarBg = Color(0xFF0A0A0C),
                topBarContent = Color(0xFFFFFFFF),
                topBarSubtitle = Color(0xFFF472B6),
                incomingBubble = Color(0xFF1F1F24),
                incomingText = Color(0xFFFFFFFF),
                softOutgoingBubble = Color(0xFF3B1D3B),
                softOutgoingText = Color(0xFFFDF2F8),
                boldOutgoingBubble = Color(0xFF8B5CF6),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF7C3AED), Color(0xFFEC4899), Color(0xFFF97316)),
                accent = Color(0xFFEC4899),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFFDE68A),
                mutedMeta = Color(0xFFA1A1AA),
                composerBg = Color(0xFF1A1A1E),
                datePillBg = Color(0xFF18181B),
                divider = Color(0xFF27272A)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFFFFF),
                patternTint = Color(0xFFFBCFE8),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF18181B),
                topBarSubtitle = Color(0xFFDB2777),
                incomingBubble = Color(0xFFF3F4F6),
                incomingText = Color(0xFF18181B),
                softOutgoingBubble = Color(0xFFFCE7F3),
                softOutgoingText = Color(0xFF500724),
                boldOutgoingBubble = Color(0xFF8B5CF6),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF6D28D9), Color(0xFFDB2777), Color(0xFFEA580C)),
                accent = Color(0xFFDB2777),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFFEF08A),
                mutedMeta = Color(0xFF71717A),
                composerBg = Color(0xFFF4F4F5),
                datePillBg = Color(0xFFF4F4F5),
                divider = Color(0xFFE4E4E7)
            )
        }

        NOIR_GOLD -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF000000),
                patternTint = Color(0xFF262011),
                topBarBg = Color(0xFF090909),
                topBarContent = Color(0xFFFAF6EE),
                topBarSubtitle = Color(0xFFD4AF37),
                incomingBubble = Color(0xFF121212),
                incomingText = Color(0xFFFAF6EE),
                softOutgoingBubble = Color(0xFF1E1A11),
                softOutgoingText = Color(0xFFFFF8E6),
                boldOutgoingBubble = Color(0xFFD4AF37),
                boldOutgoingText = Color(0xFF171203),
                accent = Color(0xFFD4AF37),
                onAccent = Color(0xFF171203),
                readTick = Color(0xFFE7C65B),
                mutedMeta = Color(0xFF9E947B),
                composerBg = Color(0xFF121212),
                datePillBg = Color(0xFF14120D),
                divider = Color(0xFF332B14)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFAF8F5),
                patternTint = Color(0xFFE8DEC4),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF1F1A12),
                topBarSubtitle = Color(0xFF9A7B1C),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF1F1A12),
                softOutgoingBubble = Color(0xFFF6EED9),
                softOutgoingText = Color(0xFF292009),
                boldOutgoingBubble = Color(0xFFB58E24),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFB58E24),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFB58E24),
                mutedMeta = Color(0xFF857960),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFF2ECE0),
                divider = Color(0xFFE5D8B3)
            )
        }

        CYBER_NEON -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF080A14),
                patternTint = Color(0xFF141933),
                topBarBg = Color(0xFF0D1021),
                topBarContent = Color(0xFFEAF2FF),
                topBarSubtitle = Color(0xFF22D3EE),
                incomingBubble = Color(0xFF12162B),
                incomingText = Color(0xFFEAF2FF),
                softOutgoingBubble = Color(0xFF241B4D),
                softOutgoingText = Color(0xFFF5F3FF),
                boldOutgoingBubble = Color(0xFF4F46E5),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF4F46E5), Color(0xFF0891B2)),
                accent = Color(0xFF22D3EE),
                onAccent = Color(0xFF041C24),
                readTick = Color(0xFF22D3EE),
                mutedMeta = Color(0xFF8B95C9),
                composerBg = Color(0xFF12162B),
                datePillBg = Color(0xFF131830),
                divider = Color(0xFF3730A3)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFF4F5FF),
                patternTint = Color(0xFFE0E2FF),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF141236),
                topBarSubtitle = Color(0xFF0891B2),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF141236),
                softOutgoingBubble = Color(0xFFE2E0FF),
                softOutgoingText = Color(0xFF1E1B4B),
                boldOutgoingBubble = Color(0xFF4F46E5),
                boldOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingGradient = listOf(Color(0xFF4F46E5), Color(0xFF0891B2)),
                accent = Color(0xFF6366F1),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF0891B2),
                mutedMeta = Color(0xFF636694),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFE8E9FF),
                divider = Color(0xFFC7D2FE)
            )
        }

        SWISS_MONO -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF000000),
                patternTint = Color(0xFF1F1F23),
                topBarBg = Color(0xFF000000),
                topBarContent = Color(0xFFFFFFFF),
                topBarSubtitle = Color(0xFFA1A1AA),
                incomingBubble = Color(0xFF18181B),
                incomingText = Color(0xFFFFFFFF),
                softOutgoingBubble = Color(0xFF27272A),
                softOutgoingText = Color(0xFFFFFFFF),
                boldOutgoingBubble = Color(0xFFF4F4F5),
                boldOutgoingText = Color(0xFF09090B),
                accent = Color(0xFFFFFFFF),
                onAccent = Color(0xFF09090B),
                readTick = Color(0xFF09090B),
                mutedMeta = Color(0xFF71717A),
                composerBg = Color(0xFF141416),
                datePillBg = Color(0xFF18181B),
                divider = Color(0xFF27272A)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFFFFF),
                patternTint = Color(0xFFE4E4E7),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF09090B),
                topBarSubtitle = Color(0xFF52525B),
                incomingBubble = Color(0xFFF4F4F5),
                incomingText = Color(0xFF09090B),
                softOutgoingBubble = Color(0xFFE4E4E7),
                softOutgoingText = Color(0xFF09090B),
                boldOutgoingBubble = Color(0xFF18181B),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF18181B),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFD4D4D8),
                mutedMeta = Color(0xFF71717A),
                composerBg = Color(0xFFF4F4F5),
                datePillBg = Color(0xFFF4F4F5),
                divider = Color(0xFFE4E4E7)
            )
        }

        BABY_BLUSH -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF1D1317),
                patternTint = Color(0xFF381F29),
                topBarBg = Color(0xFF28181F),
                topBarContent = Color(0xFFFFEDF3),
                topBarSubtitle = Color(0xFFF9A8D4),
                incomingBubble = Color(0xFF2A1B21),
                incomingText = Color(0xFFFFEDF3),
                softOutgoingBubble = Color(0xFF59253A),
                softOutgoingText = Color(0xFFFFF1F6),
                boldOutgoingBubble = Color(0xFFDB2777),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFF472B6),
                onAccent = Color(0xFF260915),
                readTick = Color(0xFFF9A8D4),
                mutedMeta = Color(0xFFC49AA8),
                composerBg = Color(0xFF2A1B21),
                datePillBg = Color(0xFF2E1B23),
                divider = Color(0xFF3D242E)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFF5F8),
                patternTint = Color(0xFFFBCFE8),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF4A1D2F),
                topBarSubtitle = Color(0xFFEC4899),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF4A1D2F),
                softOutgoingBubble = Color(0xFFFFDCE8),
                softOutgoingText = Color(0xFF4A1D2F),
                boldOutgoingBubble = Color(0xFFEC4899),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFF472B6),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFEC4899),
                mutedMeta = Color(0xFF9D6B7D),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFFFE8F0),
                divider = Color(0xFFFCE7F3)
            )
        }

        BABY_SKY -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF0D1724),
                patternTint = Color(0xFF1A2D45),
                topBarBg = Color(0xFF132233),
                topBarContent = Color(0xFFEAF4FF),
                topBarSubtitle = Color(0xFF93C5FD),
                incomingBubble = Color(0xFF16273B),
                incomingText = Color(0xFFEAF4FF),
                softOutgoingBubble = Color(0xFF1E3F66),
                softOutgoingText = Color(0xFFF0F8FF),
                boldOutgoingBubble = Color(0xFF3B82F6),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF60A5FA),
                onAccent = Color(0xFF081B33),
                readTick = Color(0xFF93C5FD),
                mutedMeta = Color(0xFF8FAAC7),
                composerBg = Color(0xFF16273B),
                datePillBg = Color(0xFF16273B),
                divider = Color(0xFF20364F)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFF0F8FF),
                patternTint = Color(0xFFBAE6FD),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF16324F),
                topBarSubtitle = Color(0xFF3B82F6),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF16324F),
                softOutgoingBubble = Color(0xFFCFE9FF),
                softOutgoingText = Color(0xFF102A43),
                boldOutgoingBubble = Color(0xFF3B82F6),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF60A5FA),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF2563EB),
                mutedMeta = Color(0xFF64829E),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFE0F2FE),
                divider = Color(0xFFE0F2FE)
            )
        }

        HONEYBEAR -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF1B170E),
                patternTint = Color(0xFF362C17),
                topBarBg = Color(0xFF251F12),
                topBarContent = Color(0xFFFFF8E1),
                topBarSubtitle = Color(0xFFFCD34D),
                incomingBubble = Color(0xFF282216),
                incomingText = Color(0xFFFFF8E1),
                softOutgoingBubble = Color(0xFF4D3B14),
                softOutgoingText = Color(0xFFFFFBEB),
                boldOutgoingBubble = Color(0xFFD97706),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFF59E0B),
                onAccent = Color(0xFF261904),
                readTick = Color(0xFFFBBF24),
                mutedMeta = Color(0xFFB8A67D),
                composerBg = Color(0xFF282216),
                datePillBg = Color(0xFF2C2415),
                divider = Color(0xFF3B311D)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFFBEB),
                patternTint = Color(0xFFFDE68A),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF452B08),
                topBarSubtitle = Color(0xFFD97706),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF452B08),
                softOutgoingBubble = Color(0xFFFEF0B8),
                softOutgoingText = Color(0xFF452B08),
                boldOutgoingBubble = Color(0xFFF59E0B),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFF59E0B),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFD97706),
                mutedMeta = Color(0xFF947644),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFFEF3C7),
                divider = Color(0xFFFEF3C7)
            )
        }

        LAVENDER_BOBA -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF151221),
                patternTint = Color(0xFF2D2447),
                topBarBg = Color(0xFF1E1930),
                topBarContent = Color(0xFFF3ECFF),
                topBarSubtitle = Color(0xFFC4B5FD),
                incomingBubble = Color(0xFF211C36),
                incomingText = Color(0xFFF3ECFF),
                softOutgoingBubble = Color(0xFF3E2B66),
                softOutgoingText = Color(0xFFFAF5FF),
                boldOutgoingBubble = Color(0xFF9333EA),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFA855F7),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFD8B4FE),
                mutedMeta = Color(0xFFA799C4),
                composerBg = Color(0xFF211C36),
                datePillBg = Color(0xFF251E3B),
                divider = Color(0xFF2F264A)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFF7F3FF),
                patternTint = Color(0xFFDDD6FE),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF2E1A47),
                topBarSubtitle = Color(0xFF9333EA),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF2E1A47),
                softOutgoingBubble = Color(0xFFE9D8FD),
                softOutgoingText = Color(0xFF2E1A47),
                boldOutgoingBubble = Color(0xFF9333EA),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFA855F7),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF9333EA),
                mutedMeta = Color(0xFF7B6796),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFEDE9FE),
                divider = Color(0xFFEDE9FE)
            )
        }

        MATCHA_MILK -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF0E1B15),
                patternTint = Color(0xFF1D382B),
                topBarBg = Color(0xFF14261E),
                topBarContent = Color(0xFFE9FBF1),
                topBarSubtitle = Color(0xFF6EE7B7),
                incomingBubble = Color(0xFF172C22),
                incomingText = Color(0xFFE9FBF1),
                softOutgoingBubble = Color(0xFF1B4A35),
                softOutgoingText = Color(0xFFECFDF5),
                boldOutgoingBubble = Color(0xFF10B981),
                boldOutgoingText = Color(0xFF032418),
                accent = Color(0xFF34D399),
                onAccent = Color(0xFF052E1E),
                readTick = Color(0xFF6EE7B7),
                mutedMeta = Color(0xFF83B09B),
                composerBg = Color(0xFF172C22),
                datePillBg = Color(0xFF172C22),
                divider = Color(0xFF213D2F)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFF2FBF6),
                patternTint = Color(0xFFA7F3D0),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF123524),
                topBarSubtitle = Color(0xFF059669),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF123524),
                softOutgoingBubble = Color(0xFFCEF6E2),
                softOutgoingText = Color(0xFF0E3323),
                boldOutgoingBubble = Color(0xFF10B981),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF10B981),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF059669),
                mutedMeta = Color(0xFF5A8570),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFD1FAE5),
                divider = Color(0xFFD1FAE5)
            )
        }

        MILK_TEA_TEDDY -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF191411),
                patternTint = Color(0xFF2E251F),
                topBarBg = Color(0xFF231C18),
                topBarContent = Color(0xFFF9F1E7),
                topBarSubtitle = Color(0xFFE6B88A),
                incomingBubble = Color(0xFF261F1A),
                incomingText = Color(0xFFF9F1E7),
                softOutgoingBubble = Color(0xFF4A3829),
                softOutgoingText = Color(0xFFFAF3EB),
                boldOutgoingBubble = Color(0xFFC27A40),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFD99B66),
                onAccent = Color(0xFF21150B),
                readTick = Color(0xFFE6B88A),
                mutedMeta = Color(0xFFB39E8C),
                composerBg = Color(0xFF261F1A),
                datePillBg = Color(0xFF29211B),
                divider = Color(0xFF382D25)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFAF3EB),
                patternTint = Color(0xFFE7D3BE),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF3B2818),
                topBarSubtitle = Color(0xFFB4692E),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF3B2818),
                softOutgoingBubble = Color(0xFFF0DFCA),
                softOutgoingText = Color(0xFF3B2818),
                boldOutgoingBubble = Color(0xFFC27A40),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFC27A40),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFFB4692E),
                mutedMeta = Color(0xFF8C725D),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFF2E6D8),
                divider = Color(0xFFF2E6D8)
            )
        }

        LULLABY_NIGHTLIGHT -> if (dark) {
            ChatColorPalette(
                canvasBg = Color(0xFF121526),
                patternTint = Color(0xFF2E3459),
                topBarBg = Color(0xFF191D33),
                topBarContent = Color(0xFFF3F4FF),
                topBarSubtitle = Color(0xFFFDE68A),
                incomingBubble = Color(0xFF1E233D),
                incomingText = Color(0xFFF3F4FF),
                softOutgoingBubble = Color(0xFF2D335E),
                softOutgoingText = Color(0xFFFFFBEB),
                boldOutgoingBubble = Color(0xFF6366F1),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFFFCD34D),
                onAccent = Color(0xFF1E1B4B),
                readTick = Color(0xFFFDE68A),
                mutedMeta = Color(0xFF9EA6CC),
                composerBg = Color(0xFF1E233D),
                datePillBg = Color(0xFF212642),
                divider = Color(0xFF363D66)
            )
        } else {
            ChatColorPalette(
                canvasBg = Color(0xFFFFFAF2),
                patternTint = Color(0xFFFDE68A),
                topBarBg = Color(0xFFFFFFFF),
                topBarContent = Color(0xFF252847),
                topBarSubtitle = Color(0xFF6366F1),
                incomingBubble = Color(0xFFFFFFFF),
                incomingText = Color(0xFF252847),
                softOutgoingBubble = Color(0xFFEAEBFF),
                softOutgoingText = Color(0xFF252847),
                boldOutgoingBubble = Color(0xFF6366F1),
                boldOutgoingText = Color(0xFFFFFFFF),
                accent = Color(0xFF818CF8),
                onAccent = Color(0xFFFFFFFF),
                readTick = Color(0xFF4F46E5),
                mutedMeta = Color(0xFF7B80A6),
                composerBg = Color(0xFFFFFFFF),
                datePillBg = Color(0xFFFEF3C7),
                divider = Color(0xFFE0E7FF)
            )
        }
    }
}

// =============================================================================
// UNIFIED RENDERER
// =============================================================================

@Composable
private fun ThemePreviewHost(
    colorConcept: ChatColorConcept,
    config: ChatThemeConfig,
    chat: ChatItem = PreviewDemoData.mayaChat,
    messages: List<ChatMessage> = PreviewDemoData.standardMessages.take(5)
) {
    val dark = isSystemInDarkTheme()
    val palette = colorConcept.palette(dark)

    LavishlyTheme(darkTheme = dark, dynamicColor = false) {
        ThemedChatScreen(
            themeName = colorConcept.displayName,
            chat = chat,
            messages = messages,
            palette = palette,
            config = config
        )
    }
}

@Composable
private fun ThemedChatScreen(
    themeName: String,
    chat: ChatItem,
    messages: List<ChatMessage>,
    palette: ChatColorPalette,
    config: ChatThemeConfig
) {
    val isSecret = chat.chatType == ChatType.SECRET
    val isCompact = config.density == ChatDensity.COMPACT

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(palette.canvasBg)
    ) {
        ThemedTopBar(
            themeName = themeName,
            chat = chat,
            palette = palette,
            config = config
        )

        Box(modifier = Modifier.weight(1f)) {
            ThemedWallpaperCanvas(
                pattern = config.wallpaper,
                tint = palette.patternTint
            )

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(
                    horizontal = if (isCompact) 8.dp else 10.dp,
                    vertical = if (isCompact) 6.dp else 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(if (isCompact) 2.dp else 3.dp)
            ) {
                if (isSecret) {
                    item(key = "secret_notice") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = palette.datePillBg,
                                border = if (config.hairlineBorders) {
                                    BorderStroke(0.5.dp, palette.divider)
                                } else {
                                    null
                                },
                                shadowElevation = if (config.hairlineBorders) 0.dp else 0.5.dp
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = "End-to-end encrypted • 15s auto-burn active",
                                        color = palette.mutedMeta,
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Medium
                                    )
                                }
                            }
                        }
                    }
                }

                itemsIndexed(messages, key = { _, msg -> msg.id }) { index, msg ->
                    val prev = messages.getOrNull(index - 1)
                    val next = messages.getOrNull(index + 1)
                    val showDate = (prev == null) || (prev.dateGroup != msg.dateGroup)
                    val isFirstInGroup = showDate || (prev.isFromMe != msg.isFromMe)
                    val isLastInGroup = (next == null) || (next.dateGroup != msg.dateGroup) || (next.isFromMe != msg.isFromMe)
                    val density = LocalDensity.current

                    if (showDate) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = if (isCompact) 6.dp else 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            val dateShape = when (config.bubbleStyle) {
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
                            Surface(
                                shape = dateShape,
                                color = palette.datePillBg,
                                border = if (config.hairlineBorders) {
                                    BorderStroke(0.5.dp, palette.divider)
                                } else {
                                    null
                                },
                                shadowElevation = if (config.hairlineBorders) 0.dp else 0.5.dp
                            ) {
                                Text(
                                    text = msg.dateGroup,
                                    color = palette.mutedMeta,
                                    fontSize = if (isCompact) 10.5.sp else 11.5.sp,
                                    fontWeight = FontWeight.Medium,
                                    modifier = Modifier.padding(
                                        horizontal = if (config.bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 16.dp else 11.dp,
                                        vertical = if (config.bubbleStyle == BubbleStyle.FLUFFY_CLOUD) 6.dp else 4.dp
                                    )
                                )
                            }
                        }
                    }

                    ThemedMessageBubble(
                        message = msg,
                        palette = palette,
                        config = config,
                        isFirstInGroup = isFirstInGroup,
                        isLastInGroup = isLastInGroup,
                        shape = remember(config.bubbleStyle, msg.isFromMe, isFirstInGroup, isLastInGroup, density) {
                            bubbleShapeFor(
                                style = config.bubbleStyle,
                                isFromMe = msg.isFromMe,
                                isFirstInGroup = isFirstInGroup,
                                isLastInGroup = isLastInGroup,
                                density = density
                            )
                        },
                        topSpacer = if (isFirstInGroup && index > 0) {
                            if (isCompact) 4.dp else 6.dp
                        } else {
                            1.dp
                        }
                    )
                }
            }
        }

        ThemedComposerBar(
            palette = palette,
            config = config,
            isSecret = isSecret
        )
    }
}

@Composable
private fun ThemedTopBar(
    themeName: String,
    chat: ChatItem,
    palette: ChatColorPalette,
    config: ChatThemeConfig
) {
    val isSecret = chat.chatType == ChatType.SECRET

    Surface(
        color = palette.topBarBg,
        shadowElevation = if (config.hairlineBorders) 0.dp else 1.dp
    ) {
        Column {
            when (config.headerStyle) {
                HeaderStyle.CENTERED_AVATAR -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .align(Alignment.CenterStart)
                                .size(22.dp)
                        )
                        Column(
                            modifier = Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(palette.accent.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(Color(chat.avatarColorHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(chat.initials, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = chat.title,
                                color = palette.topBarContent,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .align(Alignment.CenterEnd)
                                .size(21.dp)
                        )
                    }
                }

                HeaderStyle.MINIMAL_COMPACT -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(21.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(
                                    if (config.bubbleStyle == BubbleStyle.COMPACT_PRO) {
                                        RoundedCornerShape(8.dp)
                                    } else {
                                        CircleShape
                                    }
                                )
                                .background(Color(chat.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.initials, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = chat.title,
                                color = palette.topBarContent,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "online • $themeName",
                                color = palette.topBarSubtitle,
                                fontSize = 11.5.sp,
                                maxLines = 1
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.Search,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier
                                .padding(horizontal = 9.dp)
                                .size(20.dp)
                        )
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .padding(end = 8.dp)
                                .size(20.dp)
                        )
                    }
                }

                HeaderStyle.WHATSAPP,
                HeaderStyle.CUTE_HEART,
                HeaderStyle.CUTE_SPARKLE -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .padding(horizontal = 8.dp)
                                .size(22.dp)
                        )
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Color(chat.avatarColorHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(chat.initials, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isSecret) {
                                    Icon(
                                        imageVector = Icons.Rounded.Lock,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                                Text(
                                    text = chat.title,
                                    color = palette.topBarContent,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                if (config.headerStyle == HeaderStyle.CUTE_HEART) {
                                    Icon(
                                        imageVector = Icons.Rounded.Favorite,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                } else if (config.headerStyle == HeaderStyle.CUTE_SPARKLE) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        tint = palette.accent,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isSecret) "secret chat" else "online • $themeName",
                                color = palette.topBarSubtitle,
                                fontSize = 12.sp,
                                maxLines = 1
                            )
                        }
                        if (isSecret) {
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = palette.accent,
                                modifier = Modifier
                                    .padding(horizontal = 10.dp)
                                    .size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Videocam,
                                contentDescription = null,
                                tint = palette.topBarContent,
                                modifier = Modifier
                                    .padding(horizontal = 9.dp)
                                    .size(22.dp)
                            )
                            Icon(
                                imageVector = Icons.Rounded.Call,
                                contentDescription = null,
                                tint = palette.topBarContent,
                                modifier = Modifier
                                    .padding(horizontal = 9.dp)
                                    .size(20.dp)
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.MoreVert,
                            contentDescription = null,
                            tint = palette.topBarContent,
                            modifier = Modifier
                                .padding(end = 10.dp, start = 2.dp)
                                .size(22.dp)
                        )
                    }
                }
            }

            if (config.hairlineBorders || config.headerStyle == HeaderStyle.CENTERED_AVATAR || config.headerStyle == HeaderStyle.MINIMAL_COMPACT) {
                HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
            }
        }
    }
}

@Composable
private fun ThemedComposerBar(
    palette: ChatColorPalette,
    config: ChatThemeConfig,
    isSecret: Boolean
) {
    val hasDraft = config.draftText.isNotEmpty()
    val placeholder = config.draftText.ifEmpty {
        if (isSecret) "Secret message" else "Message"
    }

    when (config.composerStyle) {
        ComposerStyle.WHATSAPP_FAB -> {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = palette.composerBg,
                    border = if (config.hairlineBorders) BorderStroke(0.5.dp, palette.divider) else null,
                    shadowElevation = if (config.hairlineBorders) 0.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(46.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEmotions,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = placeholder,
                            color = if (hasDraft) palette.topBarContent else palette.mutedMeta,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(21.dp)
                        )
                        if (!hasDraft) {
                            Icon(
                                imageVector = Icons.Rounded.CameraAlt,
                                contentDescription = null,
                                tint = palette.mutedMeta,
                                modifier = Modifier.size(21.dp)
                            )
                        }
                    }
                }

                Surface(
                    modifier = Modifier.size(46.dp),
                    shape = CircleShape,
                    color = palette.accent,
                    shadowElevation = 1.dp
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (hasDraft) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = palette.onAccent,
                            modifier = Modifier.size(21.dp)
                        )
                    }
                }
            }
        }

        ComposerStyle.UNIFIED_PILL -> {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            ) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = CircleShape,
                    color = palette.composerBg,
                    border = if (config.hairlineBorders) BorderStroke(0.5.dp, palette.divider) else null,
                    shadowElevation = if (config.hairlineBorders) 0.dp else 1.dp
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            modifier = Modifier.size(34.dp),
                            shape = CircleShape,
                            color = palette.accent.copy(alpha = 0.14f)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Rounded.Add,
                                    contentDescription = null,
                                    tint = palette.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Text(
                            text = placeholder,
                            color = if (hasDraft) palette.topBarContent else palette.mutedMeta,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )

                        Icon(
                            imageVector = Icons.Rounded.EmojiEmotions,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(20.dp)
                        )

                        Surface(
                            modifier = Modifier.size(36.dp),
                            shape = CircleShape,
                            color = palette.accent
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (hasDraft) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                                    contentDescription = null,
                                    tint = palette.onAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        ComposerStyle.FLUSH_BAR -> {
            Surface(color = palette.composerBg) {
                Column {
                    HorizontalDivider(color = palette.divider, thickness = 0.5.dp)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .padding(horizontal = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.EmojiEmotions,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(22.dp)
                        )
                        Text(
                            text = placeholder,
                            color = if (hasDraft) palette.topBarContent else palette.mutedMeta,
                            fontSize = 15.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Rounded.AttachFile,
                            contentDescription = null,
                            tint = palette.mutedMeta,
                            modifier = Modifier.size(21.dp)
                        )
                        Icon(
                            imageVector = if (hasDraft) Icons.AutoMirrored.Rounded.Send else Icons.Rounded.Mic,
                            contentDescription = null,
                            tint = palette.accent,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}

private fun bubbleShapeFor(
    style: BubbleStyle,
    isFromMe: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    density: Density
): Shape = when (style) {
    BubbleStyle.WHATSAPP_TOP_TAIL -> if (isFromMe) {
        RoundedCornerShape(
            topStart = 12.dp,
            topEnd = if (isFirstInGroup) 3.dp else 12.dp,
            bottomStart = 12.dp,
            bottomEnd = 12.dp
        )
    } else {
        RoundedCornerShape(
            topStart = if (isFirstInGroup) 3.dp else 12.dp,
            topEnd = 12.dp,
            bottomStart = 12.dp,
            bottomEnd = 12.dp
        )
    }

    BubbleStyle.TELEGRAM_BOTTOM_TAIL -> if (isFromMe) {
        RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = 16.dp,
            bottomEnd = if (isLastInGroup) 4.dp else 16.dp
        )
    } else {
        RoundedCornerShape(
            topStart = 16.dp,
            topEnd = 16.dp,
            bottomStart = if (isLastInGroup) 4.dp else 16.dp,
            bottomEnd = 16.dp
        )
    }

    BubbleStyle.PUFFY_CLOUD -> if (isFromMe) {
        RoundedCornerShape(
            topStart = 22.dp,
            bottomStart = 22.dp,
            topEnd = if (isFirstInGroup) 22.dp else 10.dp,
            bottomEnd = 8.dp
        )
    } else {
        RoundedCornerShape(
            topEnd = 22.dp,
            bottomEnd = 22.dp,
            topStart = if (isFirstInGroup) 22.dp else 10.dp,
            bottomStart = 8.dp
        )
    }

    BubbleStyle.FLUFFY_CLOUD -> fluffyCloudShape(
        density = density,
        lobeWidthDp = 22.dp,
        depthDp = 4.5.dp,
        cornerDp = 18.dp
    )

    BubbleStyle.THOUGHT_CLOUD,
    BubbleStyle.JELLY_GLOSS -> RoundedCornerShape(26.dp)

    BubbleStyle.QUILT_STITCH -> RoundedCornerShape(24.dp)

    BubbleStyle.BEAR_EAR -> bearEarBubbleShape(
        density = density,
        isFromMe = isFromMe,
        showEars = isFirstInGroup
    )

    BubbleStyle.SQUIRCLE -> RoundedCornerShape(18.dp)
    BubbleStyle.COMPACT_PRO -> RoundedCornerShape(10.dp)
}

private fun fluffyCloudShape(
    density: Density,
    lobeWidthDp: Dp = 22.dp,
    depthDp: Dp = 4.5.dp,
    cornerDp: Dp = 18.dp
): Shape = GenericShape { size, _ ->
    val w = size.width
    val h = size.height
    val inset = with(density) { depthDp.toPx() }.coerceAtMost(minOf(w, h) * 0.14f)
    val lobeW = with(density) { lobeWidthDp.toPx() }.coerceAtLeast(16f)
    val r = with(density) { cornerDp.toPx() }.coerceAtMost((minOf(w, h) - inset * 2f) * 0.42f)

    val topSpan = (w - 2f * (inset + r)).coerceAtLeast(lobeW)
    val topCount = (topSpan / lobeW).roundToInt().coerceAtLeast(2)
    val topStep = (w - 2f * (inset + r)) / topCount

    val sideSpan = (h - 2f * (inset + r)).coerceAtLeast(lobeW)
    val sideCount = (sideSpan / lobeW).roundToInt().coerceAtLeast(1)
    val sideStep = (h - 2f * (inset + r)) / sideCount

    moveTo(inset, inset + r)
    quadraticTo(inset, inset, inset + r, inset)

    // Top lobes
    for (i in 0 until topCount) {
        val x0 = inset + r + i * topStep
        val x1 = x0 + topStep
        quadraticTo((x0 + x1) * 0.5f, 0f, x1, inset)
    }

    quadraticTo(w - inset, inset, w - inset, inset + r)

    // Right lobes
    for (i in 0 until sideCount) {
        val y0 = inset + r + i * sideStep
        val y1 = y0 + sideStep
        quadraticTo(w, (y0 + y1) * 0.5f, w - inset, y1)
    }

    quadraticTo(w - inset, h - inset, w - inset - r, h - inset)

    // Bottom lobes
    for (i in 0 until topCount) {
        val x0 = w - inset - r - i * topStep
        val x1 = x0 - topStep
        quadraticTo((x0 + x1) * 0.5f, h, x1, h - inset)
    }

    quadraticTo(inset, h - inset, inset, h - inset - r)

    // Left lobes
    for (i in 0 until sideCount) {
        val y0 = h - inset - r - i * sideStep
        val y1 = y0 - sideStep
        quadraticTo(0f, (y0 + y1) * 0.5f, inset, y1)
    }

    close()
}

private fun bearEarBubbleShape(
    density: Density,
    isFromMe: Boolean,
    showEars: Boolean
): Shape = if (!showEars) {
    RoundedCornerShape(22.dp)
} else {
    GenericShape { size, _ ->
        val w = size.width
        val h = size.height
        val earH = with(density) { 8.dp.toPx() }
        val earW = with(density) { 14.dp.toPx() }
        val earGap = with(density) { 5.dp.toPx() }
        val r = with(density) { 20.dp.toPx() }.coerceAtMost((h - earH) * 0.45f)

        moveTo(0f, earH + r)
        quadraticTo(0f, earH, r, earH)

        if (!isFromMe && w > r * 2f + earW * 2f + earGap) {
            val e1Start = r + with(density) { 2.dp.toPx() }
            lineTo(e1Start, earH)
            quadraticTo(e1Start + earW * 0.5f, -earH * 0.15f, e1Start + earW, earH)
            val e2Start = e1Start + earW + earGap
            lineTo(e2Start, earH)
            quadraticTo(e2Start + earW * 0.5f, -earH * 0.15f, e2Start + earW, earH)
        } else if (isFromMe && w > r * 2f + earW * 2f + earGap) {
            val e2End = w - r - with(density) { 2.dp.toPx() }
            val e2Start = e2End - earW
            val e1End = e2Start - earGap
            val e1Start = e1End - earW
            lineTo(e1Start, earH)
            quadraticTo(e1Start + earW * 0.5f, -earH * 0.15f, e1End, earH)
            lineTo(e2Start, earH)
            quadraticTo(e2Start + earW * 0.5f, -earH * 0.15f, e2End, earH)
        }

        lineTo(w - r, earH)
        quadraticTo(w, earH, w, earH + r)
        lineTo(w, h - r)
        quadraticTo(w, h, w - r, h)
        lineTo(r, h)
        quadraticTo(0f, h, 0f, h - r)
        close()
    }
}

@Composable
private fun ThemedMessageBubble(
    message: ChatMessage,
    palette: ChatColorPalette,
    config: ChatThemeConfig,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    shape: Shape,
    topSpacer: Dp
) {
    val isBoldMode = config.bubbleFill == BubbleFillMode.BOLD_ACCENT
    val gradientColors = if (message.isFromMe && isBoldMode) palette.boldOutgoingGradient else null

    val bgColor = when {
        !message.isFromMe -> palette.incomingBubble
        isBoldMode -> palette.boldOutgoingBubble
        else -> palette.softOutgoingBubble
    }
    val fgColor = when {
        !message.isFromMe -> palette.incomingText
        isBoldMode -> palette.boldOutgoingText
        else -> palette.softOutgoingText
    }

    val isAccentSurface = message.isFromMe && isBoldMode
    val metaColor = if (isAccentSurface) fgColor.copy(alpha = 0.78f) else palette.mutedMeta
    val isCompact = config.density == ChatDensity.COMPACT
    val isFluffy = config.bubbleStyle == BubbleStyle.FLUFFY_CLOUD
    val hasEars = config.bubbleStyle == BubbleStyle.BEAR_EAR && isFirstInGroup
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
        message.reactions.isNotEmpty() -> 12.dp
        isFluffy -> 12.dp
        isCompact -> 6.dp
        else -> 9.dp
    }
    val bodySp = if (isCompact) 14.sp else 15.sp
    val showThoughtPuffs = config.bubbleStyle == BubbleStyle.THOUGHT_CLOUD && isLastInGroup

    val border = if (config.hairlineBorders) {
        BorderStroke(
            if (isFluffy || config.bubbleStyle == BubbleStyle.BEAR_EAR) 1.dp else 0.5.dp,
            if (message.isFromMe) palette.accent.copy(alpha = 0.45f) else palette.divider
        )
    } else {
        null
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = topSpacer),
        horizontalAlignment = if (message.isFromMe) Alignment.End else Alignment.Start
    ) {
        Box {
            Surface(
                modifier = Modifier.widthIn(min = 84.dp, max = 300.dp),
                shape = shape,
                color = if (gradientColors != null) Color.Transparent else bgColor,
                border = border,
                shadowElevation = if (config.hairlineBorders) 0.dp else 0.5.dp
            ) {
                val contentModifier = Modifier
                    .let { base ->
                        if (gradientColors != null) {
                            base.background(Brush.linearGradient(gradientColors))
                        } else {
                            base
                        }
                    }
                    .let { base ->
                        when (config.bubbleStyle) {
                            BubbleStyle.QUILT_STITCH -> base.drawWithContent {
                                drawContent()
                                val insetPx = 4.5.dp.toPx()
                                val dashPx = 4.5.dp.toPx()
                                val gapPx = 3.5.dp.toPx()
                                drawRoundRect(
                                    color = if (isAccentSurface) {
                                        fgColor.copy(alpha = 0.45f)
                                    } else {
                                        palette.accent.copy(alpha = 0.38f)
                                    },
                                    topLeft = Offset(insetPx, insetPx),
                                    size = Size(size.width - insetPx * 2f, size.height - insetPx * 2f),
                                    cornerRadius = CornerRadius(19.5.dp.toPx(), 19.5.dp.toPx()),
                                    style = Stroke(
                                        width = 1.dp.toPx(),
                                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(dashPx, gapPx), 0f)
                                    )
                                )
                            }

                            BubbleStyle.JELLY_GLOSS -> base.drawWithContent {
                                drawContent()
                                val padX = 14.dp.toPx()
                                val padY = 4.dp.toPx()
                                val glossH = 8.dp.toPx()
                                if (size.width > padX * 2f + 16f) {
                                    drawRoundRect(
                                        brush = Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.42f),
                                                Color.White.copy(alpha = 0.0f)
                                            ),
                                            startY = padY,
                                            endY = padY + glossH
                                        ),
                                        topLeft = Offset(padX, padY),
                                        size = Size(size.width - padX * 2f, glossH),
                                        cornerRadius = CornerRadius(glossH, glossH)
                                    )
                                }
                            }

                            else -> base
                        }
                    }

                Column(
                    modifier = contentModifier.padding(
                        start = hPad,
                        end = hPad,
                        top = vPadTop,
                        bottom = vPadBottom
                    ),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    if (!message.forwardedFrom.isNullOrBlank()) {
                        Text(
                            text = "Forwarded from ${message.forwardedFrom}",
                            color = if (isAccentSurface) fgColor.copy(alpha = 0.85f) else palette.accent,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    message.replyTo?.let { reply ->
                        val replyAccent = if (isAccentSurface) fgColor else palette.accent
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(fgColor.copy(alpha = 0.08f))
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                            horizontalArrangement = Arrangement.spacedBy(7.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .width(2.5.dp)
                                    .height(24.dp)
                                    .clip(CircleShape)
                                    .background(replyAccent)
                            )
                            Column {
                                Text(
                                    text = reply.senderName,
                                    color = replyAccent,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1
                                )
                                Text(
                                    text = reply.snippet,
                                    color = metaColor,
                                    fontSize = 11.5.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    when (val content = message.content) {
                        is MessageContent.Text -> {
                            Text(
                                text = content.text,
                                color = fgColor,
                                fontSize = bodySp,
                                lineHeight = (bodySp.value + 5f).sp
                            )
                        }

                        is MessageContent.Photo -> {
                            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(if (isCompact) 114.dp else 128.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(
                                            Brush.linearGradient(
                                                listOf(
                                                    Color(content.gradientStartHex),
                                                    Color(content.gradientEndHex)
                                                )
                                            )
                                        )
                                        .padding(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .align(Alignment.TopStart)
                                            .clip(CircleShape)
                                            .background(Color.Black.copy(alpha = 0.3f))
                                            .padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Photo,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text("Photo", color = Color.White, fontSize = 10.5.sp)
                                    }
                                    Text(
                                        text = content.title,
                                        color = Color.White,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.align(Alignment.BottomStart)
                                    )
                                }
                                if (content.caption.isNotBlank()) {
                                    Text(
                                        text = content.caption,
                                        color = fgColor,
                                        fontSize = if (isCompact) 13.sp else 14.sp
                                    )
                                }
                            }
                        }

                        is MessageContent.VoiceNote -> {
                            val waveColor = if (isAccentSurface) fgColor else palette.accent
                            Row(
                                modifier = Modifier.widthIn(min = 195.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape)
                                        .background(waveColor),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = if (message.id == "m4") Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        contentDescription = null,
                                        tint = if (isAccentSurface) palette.boldOutgoingBubble else palette.onAccent,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(20.dp),
                                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        content.waveform.forEachIndexed { idx, amp ->
                                            val active = idx < (content.waveform.size * 0.42f).roundToInt()
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height((5 + amp * 13).dp)
                                                    .clip(CircleShape)
                                                    .background(
                                                        if (active) waveColor else metaColor.copy(alpha = 0.4f)
                                                    )
                                            )
                                        }
                                    }
                                    Text(
                                        text = ChatMessage.formatDuration(content.durationSeconds),
                                        color = metaColor,
                                        fontSize = 10.5.sp
                                    )
                                }
                            }
                        }

                        is MessageContent.Document -> {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(RoundedCornerShape(9.dp))
                                        .background(
                                            if (isAccentSurface) fgColor.copy(alpha = 0.2f)
                                            else palette.accent.copy(alpha = 0.16f)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Description,
                                        contentDescription = null,
                                        tint = if (isAccentSurface) fgColor else palette.accent,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = content.fileName,
                                        color = fgColor,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${content.mimeLabel} • ${content.fileSize}",
                                        color = metaColor,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }

                        else -> {
                            Text(
                                text = message.previewSnippet(),
                                color = fgColor,
                                fontSize = bodySp
                            )
                        }
                    }

                    Row(
                        modifier = Modifier.align(Alignment.End),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (message.selfDestructDurationSeconds > 0) {
                            val timerTint = if (isAccentSurface) fgColor else palette.accent
                            Icon(
                                imageVector = Icons.Rounded.Timer,
                                contentDescription = null,
                                tint = timerTint,
                                modifier = Modifier.size(11.dp)
                            )
                            Text(
                                text = "${message.selfDestructDurationSeconds}s",
                                color = timerTint,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        if (message.isPinned) {
                            Icon(
                                imageVector = Icons.Rounded.PushPin,
                                contentDescription = null,
                                tint = metaColor,
                                modifier = Modifier.size(10.5.dp)
                            )
                        }
                        if (message.isEdited) {
                            Text(text = "edited", color = metaColor, fontSize = 10.5.sp)
                        }
                        Text(text = message.timestamp, color = metaColor, fontSize = 10.5.sp)
                        if (message.isFromMe) {
                            when (message.deliveryStatus) {
                                MessageDeliveryStatus.NONE -> Unit
                                MessageDeliveryStatus.SENT -> Icon(
                                    imageVector = Icons.Rounded.Done,
                                    contentDescription = null,
                                    tint = metaColor,
                                    modifier = Modifier.size(13.dp)
                                )

                                MessageDeliveryStatus.READ -> Icon(
                                    imageVector = Icons.Rounded.DoneAll,
                                    contentDescription = null,
                                    tint = palette.readTick,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (showThoughtPuffs) {
                val puffBorder = if (config.hairlineBorders) {
                    BorderStroke(0.5.dp, if (message.isFromMe) palette.accent.copy(alpha = 0.45f) else palette.divider)
                } else {
                    null
                }
                Box(
                    modifier = Modifier
                        .align(if (message.isFromMe) Alignment.BottomEnd else Alignment.BottomStart)
                        .offset(
                            x = if (message.isFromMe) (-6).dp else 6.dp,
                            y = 11.dp
                        )
                ) {
                    Surface(
                        modifier = Modifier.size(9.dp),
                        shape = CircleShape,
                        color = bgColor,
                        border = puffBorder,
                        shadowElevation = if (config.hairlineBorders) 0.dp else 0.5.dp
                    ) {}
                    Surface(
                        modifier = Modifier
                            .offset(x = if (message.isFromMe) 7.dp else (-7).dp, y = 7.dp)
                            .size(5.dp),
                        shape = CircleShape,
                        color = bgColor,
                        border = puffBorder,
                        shadowElevation = if (config.hairlineBorders) 0.dp else 0.5.dp
                    ) {}
                }
            }

            if (message.reactions.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .align(if (message.isFromMe) Alignment.BottomEnd else Alignment.BottomStart)
                        .offset(x = if (message.isFromMe) (-8).dp else 8.dp, y = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    message.reactions.forEach { reaction ->
                        Surface(
                            shape = CircleShape,
                            color = palette.topBarBg,
                            shadowElevation = 1.dp,
                            border = BorderStroke(0.5.dp, palette.divider)
                        ) {
                            Text(
                                text = if (reaction.count > 1) "${reaction.emoji} ${reaction.count}" else reaction.emoji,
                                fontSize = 11.sp,
                                color = palette.topBarContent,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
        }

        if (message.reactions.isNotEmpty() || showThoughtPuffs) {
            Spacer(modifier = Modifier.height(if (showThoughtPuffs && message.reactions.isEmpty()) 14.dp else 10.dp))
        }
    }
}

@Composable
private fun ThemedWallpaperCanvas(
    pattern: WallpaperPattern,
    tint: Color
) {
    if (pattern == WallpaperPattern.NONE) return

    Canvas(modifier = Modifier.fillMaxSize()) {
        when (pattern) {
            WallpaperPattern.NONE -> Unit

            WallpaperPattern.DOTS -> {
                val step = 28.dp.toPx()
                val radius = 1.3.dp.toPx()
                var y = step / 2f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) step / 2f else step
                    while (x < size.width) {
                        drawCircle(color = tint, radius = radius, center = Offset(x, y))
                        x += step
                    }
                    y += step
                    row++
                }
            }

            WallpaperPattern.GRID -> {
                val step = 32.dp.toPx()
                val stroke = 0.6.dp.toPx()
                var x = step
                while (x < size.width) {
                    drawLine(color = tint, start = Offset(x, 0f), end = Offset(x, size.height), strokeWidth = stroke)
                    x += step
                }
                var y = step
                while (y < size.height) {
                    drawLine(color = tint, start = Offset(0f, y), end = Offset(size.width, y), strokeWidth = stroke)
                    y += step
                }
            }

            WallpaperPattern.HEARTS -> {
                val step = 54.dp.toPx()
                val s = 5.dp.toPx()
                var y = step / 2f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) step * 0.45f else step * 0.95f
                    while (x < size.width) {
                        val path = Path().apply {
                            moveTo(x, y + s * 0.85f)
                            cubicTo(x - s * 1.3f, y, x - s * 0.7f, y - s * 1.1f, x, y - s * 0.35f)
                            cubicTo(x + s * 0.7f, y - s * 1.1f, x + s * 1.3f, y, x, y + s * 0.85f)
                            close()
                        }
                        drawPath(path = path, color = tint, style = Stroke(width = 1.3.dp.toPx()))
                        x += step
                    }
                    y += step
                    row++
                }
            }

            WallpaperPattern.STARS -> {
                val step = 52.dp.toPx()
                val r = 4.dp.toPx()
                var y = step / 2f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) step * 0.4f else step * 0.9f
                    while (x < size.width) {
                        val path = Path().apply {
                            moveTo(x, y - r)
                            quadraticTo(x, y, x + r, y)
                            quadraticTo(x, y, x, y + r)
                            quadraticTo(x, y, x - r, y)
                            quadraticTo(x, y, x, y - r)
                            close()
                        }
                        drawPath(path = path, color = tint)
                        x += step
                    }
                    y += step
                    row++
                }
            }

            WallpaperPattern.CLOUDS -> {
                val step = 64.dp.toPx()
                val r = 6.dp.toPx()
                var y = step * 0.5f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) step * 0.4f else step * 0.9f
                    while (x < size.width) {
                        drawCircle(color = tint.copy(alpha = 0.45f), radius = r, center = Offset(x, y))
                        drawCircle(color = tint.copy(alpha = 0.45f), radius = r * 0.8f, center = Offset(x - r * 0.75f, y + r * 0.2f))
                        drawCircle(color = tint.copy(alpha = 0.45f), radius = r * 0.75f, center = Offset(x + r * 0.75f, y + r * 0.2f))
                        x += step
                    }
                    y += step
                    row++
                }
            }
        }
    }
}
