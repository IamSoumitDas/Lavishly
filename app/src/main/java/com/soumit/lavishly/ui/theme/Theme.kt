package com.soumit.lavishly.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalContext
import com.soumit.lavishly.data.settings.AppearancePreferences

val LocalLavishlyAppearance = staticCompositionLocalOf { AppearancePreferences() }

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

    val colorScheme = if (applyThemeAppWide) {
        chatColorConcept.toMaterialColorScheme(dark = darkTheme, fallbackScheme = fallbackScheme)
    } else {
        fallbackScheme
    }

    CompositionLocalProvider(LocalLavishlyAppearance provides appearance) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
