@file:OptIn(ExperimentalMaterial3ExpressiveApi::class)

package com.soumit.lavishly.ui.theme

import android.os.Build
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.soumit.lavishly.data.settings.AppearancePreferences
import com.soumit.lavishly.data.settings.HapticIntensity

val LocalLavishlyAppearance = staticCompositionLocalOf { AppearancePreferences() }
val LocalHapticEnabled = compositionLocalOf { true }
val LocalHapticIntensity = compositionLocalOf { HapticIntensity.LIGHT }
val LocalBlurEffectEnabled = compositionLocalOf { true }
val LocalNavBarBlurEffectEnabled = compositionLocalOf { true }
val LocalNavBarIsFloating = compositionLocalOf { true }

private val DarkColorScheme = darkColorScheme(
    primary = TgDarkPrimary,
    onPrimary = TgDarkOnPrimary,
    primaryContainer = TgDarkPrimaryContainer,
    onPrimaryContainer = TgDarkOnPrimaryContainer,
    secondary = TgDarkSecondary,
    onSecondary = TgDarkOnSecondary,
    secondaryContainer = TgDarkSecondaryContainer,
    onSecondaryContainer = TgDarkOnSecondaryContainer,
    tertiary = TgDarkTertiary,
    onTertiary = TgDarkOnTertiary,
    tertiaryContainer = TgDarkTertiaryContainer,
    onTertiaryContainer = TgDarkOnTertiaryContainer,
    error = TgDarkError,
    onError = TgDarkOnError,
    errorContainer = TgDarkErrorContainer,
    onErrorContainer = TgDarkOnErrorContainer,
    background = TgDarkBackground,
    onBackground = TgDarkOnBackground,
    surface = TgDarkSurface,
    onSurface = TgDarkOnSurface,
    surfaceVariant = TgDarkSurfaceVariant,
    onSurfaceVariant = TgDarkOnSurfaceVariant,
    outline = TgDarkOutline,
    outlineVariant = TgDarkOutlineVariant
)

private val LightColorScheme = lightColorScheme(
    primary = TgLightPrimary,
    onPrimary = TgLightOnPrimary,
    primaryContainer = TgLightPrimaryContainer,
    onPrimaryContainer = TgLightOnPrimaryContainer,
    secondary = TgLightSecondary,
    onSecondary = TgLightOnSecondary,
    secondaryContainer = TgLightSecondaryContainer,
    onSecondaryContainer = TgLightOnSecondaryContainer,
    tertiary = TgLightTertiary,
    onTertiary = TgLightOnTertiary,
    tertiaryContainer = TgLightTertiaryContainer,
    onTertiaryContainer = TgLightOnTertiaryContainer,
    error = TgLightError,
    onError = TgLightOnError,
    errorContainer = TgLightErrorContainer,
    onErrorContainer = TgLightOnErrorContainer,
    background = TgLightBackground,
    onBackground = TgLightOnBackground,
    surface = TgLightSurface,
    onSurface = TgLightOnSurface,
    surfaceVariant = TgLightSurfaceVariant,
    onSurfaceVariant = TgLightOnSurfaceVariant,
    outline = TgLightOutline,
    outlineVariant = TgLightOutlineVariant
)

@Composable
fun LavishlyTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    chatColorConcept: ChatColorConcept = ChatColorConcept.MATERIAL_YOU,
    applyThemeAppWide: Boolean = true,
    appearance: AppearancePreferences = AppearancePreferences(),
    content: @Composable () -> Unit
) {
    val fallbackScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }

        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val baseScheme = if (applyThemeAppWide) {
        chatColorConcept.toMaterialColorScheme(dark = darkTheme, fallbackScheme = fallbackScheme)
    } else {
        fallbackScheme
    }

    val targetColorScheme = if (darkTheme && appearance.amoledBlackMode) {
        baseScheme.copy(
            background = Color.Black,
            surface = Color.Black,
            surfaceContainerLowest = Color.Black,
            surfaceContainerLow = Color(0xFF0A0A0D),
            surfaceContainer = Color(0xFF101114),
            surfaceContainerHigh = Color(0xFF18191E),
            surfaceContainerHighest = Color(0xFF212228)
        )
    } else {
        baseScheme
    }

    val animatedColorScheme = animateColorScheme(targetColorScheme)

    MaterialExpressiveTheme(
        colorScheme = animatedColorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = Typography
    ) {
        CompositionLocalProvider(
            LocalLavishlyAppearance provides appearance,
            LocalHapticEnabled provides appearance.hapticFeedbackEnabled,
            LocalHapticIntensity provides appearance.hapticIntensity,
            LocalBlurEffectEnabled provides appearance.blurEffectsEnabled,
            LocalNavBarBlurEffectEnabled provides appearance.navBarBlurEnabled,
            LocalNavBarIsFloating provides appearance.floatingNavBarEnabled
        ) {
            content()
        }
    }
}

@Composable
private fun animateColorScheme(targetColorScheme: ColorScheme): ColorScheme {
    val spec = MaterialTheme.motionScheme.slowEffectsSpec<Color>()

    @Composable
    fun anim(target: Color) = animateColorAsState(
        targetValue = target,
        animationSpec = spec,
        label = "themeColor"
    ).value

    return targetColorScheme.copy(
        primary = anim(targetColorScheme.primary),
        onPrimary = anim(targetColorScheme.onPrimary),
        primaryContainer = anim(targetColorScheme.primaryContainer),
        onPrimaryContainer = anim(targetColorScheme.onPrimaryContainer),
        inversePrimary = anim(targetColorScheme.inversePrimary),
        secondary = anim(targetColorScheme.secondary),
        onSecondary = anim(targetColorScheme.onSecondary),
        secondaryContainer = anim(targetColorScheme.secondaryContainer),
        onSecondaryContainer = anim(targetColorScheme.onSecondaryContainer),
        tertiary = anim(targetColorScheme.tertiary),
        onTertiary = anim(targetColorScheme.onTertiary),
        tertiaryContainer = anim(targetColorScheme.tertiaryContainer),
        onTertiaryContainer = anim(targetColorScheme.onTertiaryContainer),
        background = anim(targetColorScheme.background),
        onBackground = anim(targetColorScheme.onBackground),
        surface = anim(targetColorScheme.surface),
        onSurface = anim(targetColorScheme.onSurface),
        surfaceVariant = anim(targetColorScheme.surfaceVariant),
        onSurfaceVariant = anim(targetColorScheme.onSurfaceVariant),
        surfaceTint = anim(targetColorScheme.surfaceTint),
        inverseSurface = anim(targetColorScheme.inverseSurface),
        inverseOnSurface = anim(targetColorScheme.inverseOnSurface),
        error = anim(targetColorScheme.error),
        onError = anim(targetColorScheme.onError),
        errorContainer = anim(targetColorScheme.errorContainer),
        onErrorContainer = anim(targetColorScheme.onErrorContainer),
        outline = anim(targetColorScheme.outline),
        outlineVariant = anim(targetColorScheme.outlineVariant),
        scrim = anim(targetColorScheme.scrim),
        surfaceBright = anim(targetColorScheme.surfaceBright),
        surfaceContainer = anim(targetColorScheme.surfaceContainer),
        surfaceContainerHigh = anim(targetColorScheme.surfaceContainerHigh),
        surfaceContainerHighest = anim(targetColorScheme.surfaceContainerHighest),
        surfaceContainerLow = anim(targetColorScheme.surfaceContainerLow),
        surfaceContainerLowest = anim(targetColorScheme.surfaceContainerLowest),
        surfaceDim = anim(targetColorScheme.surfaceDim)
    )
}
