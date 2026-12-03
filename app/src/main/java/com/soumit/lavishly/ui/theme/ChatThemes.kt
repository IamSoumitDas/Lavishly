package com.soumit.lavishly.ui.theme

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.roundToInt

enum class BubbleStyle(val label: String) {
    WHATSAPP_TOP_TAIL("WhatsApp Tail"),
    TELEGRAM_BOTTOM_TAIL("Telegram Tail"),
    PUFFY_CLOUD("Puffy"),
    FLUFFY_CLOUD("Fluffy Cloud"),
    THOUGHT_CLOUD("Thought Cloud"),
    QUILT_STITCH("Quilt Stitch"),
    BEAR_EAR("Bear Ear"),
    JELLY_GLOSS("Jelly Gloss"),
    SQUIRCLE("Squircle"),
    COMPACT_PRO("Compact")
}

enum class BubbleFillMode(val label: String) {
    SOFT_TINT("Soft Tint"),
    BOLD_ACCENT("Bold Fill")
}

enum class WallpaperPattern(val label: String) {
    NONE("None"),
    DOTS("Dots"),
    HEARTS("Hearts"),
    STARS("Stars"),
    CLOUDS("Clouds"),
    GRID("Grid")
}

enum class ChatLayoutMode(val label: String, val subtitle: String) {
    TELEGRAM("Telegram", "Unified input bar • Call/Search & More"),
    WHATSAPP("WhatsApp", "Split pill + Camera & FAB • Video/Call & More")
}

enum class ChatDensity(val label: String) {
    COMFORTABLE("Comfortable"),
    COMPACT("Compact")
}

enum class ChatThemeCategory(val label: String) {
    CLASSIC("Classic & Pro"),
    CUTE_BABY("Cute & Baby")
}

data class ChatThemeConfig(
    val bubbleStyle: BubbleStyle,
    val bubbleFill: BubbleFillMode,
    val wallpaper: WallpaperPattern,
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
    val category: ChatThemeCategory,
    val defaultConfig: ChatThemeConfig
) {
    WHATSAPP_EMERALD(
        displayName = "Emerald Classic",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.WHATSAPP_TOP_TAIL,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS
        )
    ),
    COBALT_BLUE(
        displayName = "Cobalt Blue",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.TELEGRAM_BOTTOM_TAIL,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE
        )
    ),
    OCEANIC_AURORA(
        displayName = "Oceanic Aurora",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.TELEGRAM_BOTTOM_TAIL,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.DOTS
        )
    ),
    SUNSET_GRADIENT(
        displayName = "Sunset Gradient",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            draftText = "Vibrant gradient DM ✨"
        )
    ),
    NOIR_GOLD(
        displayName = "Champagne Gold",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.NONE,
            hairlineBorders = true
        )
    ),
    CYBER_NEON(
        displayName = "Cyber Neon",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.COMPACT_PRO,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.GRID,
            hairlineBorders = true
        )
    ),
    SWISS_MONO(
        displayName = "Swiss Mono",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.BOLD_ACCENT,
            wallpaper = WallpaperPattern.NONE,
            hairlineBorders = true
        )
    ),
    MATERIAL_YOU(
        displayName = "Material You",
        category = ChatThemeCategory.CLASSIC,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.SQUIRCLE,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.NONE
        )
    ),
    BABY_BLUSH(
        displayName = "Baby Blush",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.BEAR_EAR,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.HEARTS,
            hairlineBorders = true,
            draftText = "Strawberry milk pink 💕"
        )
    ),
    BABY_SKY(
        displayName = "Baby Sky",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.FLUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.CLOUDS,
            hairlineBorders = true,
            draftText = "Fluffy pastel clouds ☁️"
        )
    ),
    HONEYBEAR(
        displayName = "Honeybear",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.QUILT_STITCH,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            hairlineBorders = true,
            draftText = "Warm honey & cream 🧸"
        )
    ),
    LAVENDER_BOBA(
        displayName = "Lavender Boba",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.THOUGHT_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            hairlineBorders = true,
            draftText = "Daydreaming in cloud puffs ✨"
        )
    ),
    MATCHA_MILK(
        displayName = "Matcha Milk",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.JELLY_GLOSS,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            hairlineBorders = true,
            draftText = "Iced matcha latte 🍵"
        )
    ),
    MILK_TEA_TEDDY(
        displayName = "Milk Tea Teddy",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.PUFFY_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.DOTS,
            draftText = "Cozy oat milk tea 🧸"
        )
    ),
    LULLABY_NIGHTLIGHT(
        displayName = "Lullaby Moon",
        category = ChatThemeCategory.CUTE_BABY,
        defaultConfig = ChatThemeConfig(
            bubbleStyle = BubbleStyle.THOUGHT_CLOUD,
            bubbleFill = BubbleFillMode.SOFT_TINT,
            wallpaper = WallpaperPattern.STARS,
            hairlineBorders = true,
            draftText = "Sleepy moon & stars 🌙"
        )
    );

    fun palette(
        dark: Boolean,
        materialColorScheme: ColorScheme? = null
    ): ChatColorPalette = when (this) {
        MATERIAL_YOU -> if (materialColorScheme != null) {
            ChatColorPalette(
                canvasBg = materialColorScheme.background,
                patternTint = materialColorScheme.outlineVariant.copy(alpha = 0.55f),
                topBarBg = materialColorScheme.surfaceContainerLow,
                topBarContent = materialColorScheme.onSurface,
                topBarSubtitle = materialColorScheme.primary,
                incomingBubble = materialColorScheme.surfaceContainerHigh,
                incomingText = materialColorScheme.onSurface,
                softOutgoingBubble = materialColorScheme.primaryContainer,
                softOutgoingText = materialColorScheme.onPrimaryContainer,
                boldOutgoingBubble = materialColorScheme.primary,
                boldOutgoingText = materialColorScheme.onPrimary,
                accent = materialColorScheme.primary,
                onAccent = materialColorScheme.onPrimary,
                readTick = materialColorScheme.primary,
                mutedMeta = materialColorScheme.onSurfaceVariant,
                composerBg = materialColorScheme.surfaceContainerHigh,
                datePillBg = materialColorScheme.surfaceContainerHigh,
                divider = materialColorScheme.outlineVariant.copy(alpha = 0.6f)
            )
        } else if (dark) {
            ChatColorPalette(
                canvasBg = TgDarkBackground,
                patternTint = TgDarkSurfaceVariant,
                topBarBg = TgDarkSurface,
                topBarContent = TgDarkOnSurface,
                topBarSubtitle = TgDarkPrimary,
                incomingBubble = TgDarkSurfaceVariant,
                incomingText = TgDarkOnSurface,
                softOutgoingBubble = TgDarkPrimaryContainer,
                softOutgoingText = TgDarkOnPrimaryContainer,
                boldOutgoingBubble = TgDarkPrimary,
                boldOutgoingText = TgDarkOnPrimary,
                accent = TgDarkPrimary,
                onAccent = TgDarkOnPrimary,
                readTick = TgDarkPrimary,
                mutedMeta = TgDarkOnSurfaceVariant,
                composerBg = TgDarkSurfaceVariant,
                datePillBg = TgDarkSurfaceVariant,
                divider = TgDarkOutlineVariant
            )
        } else {
            ChatColorPalette(
                canvasBg = TgLightBackground,
                patternTint = TgLightOutlineVariant,
                topBarBg = TgLightSurface,
                topBarContent = TgLightOnSurface,
                topBarSubtitle = TgLightPrimary,
                incomingBubble = TgLightSurfaceVariant,
                incomingText = TgLightOnSurface,
                softOutgoingBubble = TgLightPrimaryContainer,
                softOutgoingText = TgLightOnPrimaryContainer,
                boldOutgoingBubble = TgLightPrimary,
                boldOutgoingText = TgLightOnPrimary,
                accent = TgLightPrimary,
                onAccent = TgLightOnPrimary,
                readTick = TgLightPrimary,
                mutedMeta = TgLightOnSurfaceVariant,
                composerBg = TgLightSurfaceVariant,
                datePillBg = TgLightSurfaceVariant,
                divider = TgLightOutlineVariant
            )
        }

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

    fun toMaterialColorScheme(
        dark: Boolean,
        fallbackScheme: ColorScheme
    ): ColorScheme {
        if (this == MATERIAL_YOU) return fallbackScheme
        val p = palette(dark = dark, materialColorScheme = fallbackScheme)
        val appPrimary = when {
            dark -> p.accent
            this == HONEYBEAR -> Color(0xFFD97706)
            else -> p.boldOutgoingBubble
        }
        val appOnPrimary = if (dark) p.onAccent else p.boldOutgoingText
        val surfaceLow = if (p.topBarBg == p.canvasBg) p.incomingBubble else p.topBarBg
        return fallbackScheme.copy(
            primary = appPrimary,
            onPrimary = appOnPrimary,
            primaryContainer = p.softOutgoingBubble,
            onPrimaryContainer = p.softOutgoingText,
            secondary = appPrimary,
            onSecondary = appOnPrimary,
            secondaryContainer = p.datePillBg,
            onSecondaryContainer = p.topBarContent,
            tertiary = p.readTick,
            onTertiary = appOnPrimary,
            tertiaryContainer = p.softOutgoingBubble,
            onTertiaryContainer = p.softOutgoingText,
            background = p.canvasBg,
            onBackground = p.incomingText,
            surface = p.topBarBg,
            onSurface = p.topBarContent,
            surfaceVariant = p.incomingBubble,
            onSurfaceVariant = p.mutedMeta,
            surfaceContainerLowest = p.topBarBg,
            surfaceContainerLow = surfaceLow,
            surfaceContainer = p.incomingBubble,
            surfaceContainerHigh = p.datePillBg,
            surfaceContainerHighest = p.softOutgoingBubble,
            outline = p.divider,
            outlineVariant = p.divider
        )
    }
}

fun bubbleShapeFor(
    style: BubbleStyle,
    isFromMe: Boolean,
    isFirstInGroup: Boolean,
    isLastInGroup: Boolean,
    density: Density,
    cornerRadiusDp: Int = 18
): Shape = when (style) {
    BubbleStyle.WHATSAPP_TOP_TAIL -> if (isFromMe) {
        RoundedCornerShape(
            topStart = 12.dp,
            topEnd = if (isFirstInGroup) 3.dp else 7.dp,
            bottomStart = 12.dp,
            bottomEnd = if (isLastInGroup) 12.dp else 7.dp
        )
    } else {
        RoundedCornerShape(
            topStart = if (isFirstInGroup) 3.dp else 7.dp,
            topEnd = 12.dp,
            bottomStart = if (isLastInGroup) 12.dp else 7.dp,
            bottomEnd = 12.dp
        )
    }

    BubbleStyle.TELEGRAM_BOTTOM_TAIL -> if (isFromMe) {
        RoundedCornerShape(
            topStart = 16.dp,
            topEnd = if (isFirstInGroup) 16.dp else 6.dp,
            bottomStart = 16.dp,
            bottomEnd = if (isLastInGroup) 4.dp else 6.dp
        )
    } else {
        RoundedCornerShape(
            topStart = if (isFirstInGroup) 16.dp else 6.dp,
            topEnd = 16.dp,
            bottomStart = if (isLastInGroup) 4.dp else 6.dp,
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

    BubbleStyle.SQUIRCLE -> RoundedCornerShape(cornerRadiusDp.dp)
    BubbleStyle.COMPACT_PRO -> RoundedCornerShape(10.dp)
}

fun fluffyCloudShape(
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

    for (i in 0 until topCount) {
        val x0 = inset + r + i * topStep
        val x1 = x0 + topStep
        quadraticTo((x0 + x1) * 0.5f, 0f, x1, inset)
    }

    quadraticTo(w - inset, inset, w - inset, inset + r)

    for (i in 0 until sideCount) {
        val y0 = inset + r + i * sideStep
        val y1 = y0 + sideStep
        quadraticTo(w, (y0 + y1) * 0.5f, w - inset, y1)
    }

    quadraticTo(w - inset, h - inset, w - inset - r, h - inset)

    for (i in 0 until topCount) {
        val x0 = w - inset - r - i * topStep
        val x1 = x0 - topStep
        quadraticTo((x0 + x1) * 0.5f, h, x1, h - inset)
    }

    quadraticTo(inset, h - inset, inset, h - inset - r)

    for (i in 0 until sideCount) {
        val y0 = h - inset - r - i * sideStep
        val y1 = y0 - sideStep
        quadraticTo(0f, (y0 + y1) * 0.5f, inset, y1)
    }

    close()
}

fun bearEarBubbleShape(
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

fun Modifier.chatBubbleDecoration(
    style: BubbleStyle,
    accentColor: Color,
    fgColor: Color,
    isAccentSurface: Boolean
): Modifier = when (style) {
    BubbleStyle.QUILT_STITCH -> drawWithContent {
        drawContent()
        val insetPx = 4.5.dp.toPx()
        val dashPx = 4.5.dp.toPx()
        val gapPx = 3.5.dp.toPx()
        drawRoundRect(
            color = if (isAccentSurface) {
                fgColor.copy(alpha = 0.45f)
            } else {
                accentColor.copy(alpha = 0.38f)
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

    BubbleStyle.JELLY_GLOSS -> drawWithContent {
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

    else -> this
}

@Composable
fun ThoughtCloudPuffTail(
    isFromMe: Boolean,
    bgColor: Color,
    hairlineBorder: BorderStroke?,
    shadowElevation: Dp,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier) {
        Surface(
            modifier = Modifier.size(9.dp),
            shape = CircleShape,
            color = bgColor,
            border = hairlineBorder,
            shadowElevation = shadowElevation
        ) {}
        Surface(
            modifier = Modifier
                .offset(x = if (isFromMe) 7.dp else (-7).dp, y = 7.dp)
                .size(5.dp),
            shape = CircleShape,
            color = bgColor,
            border = hairlineBorder,
            shadowElevation = shadowElevation
        ) {}
    }
}

@Composable
fun ChatWallpaperCanvas(
    pattern: WallpaperPattern,
    tint: Color,
    modifier: Modifier = Modifier
) {
    if (pattern == WallpaperPattern.NONE) return

    Canvas(modifier = modifier.fillMaxSize()) {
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
