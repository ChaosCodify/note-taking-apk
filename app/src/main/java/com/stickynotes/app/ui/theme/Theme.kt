package com.stickynotes.app.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.sp

private val LightColors = lightColorScheme(
    primary = AmberPrimary,
    onPrimary = AmberOnPrimary,
    primaryContainer = AmberPrimaryContainer,
    onPrimaryContainer = AmberOnPrimaryContainer,
    secondary = AmberSecondary,
    secondaryContainer = AmberSecondaryContainer,
    onSecondaryContainer = AmberOnSecondaryContainer,
    background = AmberBackground,
    onBackground = AmberOnBackground,
    surface = AmberSurface,
    onSurface = AmberOnSurface,
    surfaceVariant = AmberSurfaceVariant,
    onSurfaceVariant = AmberOnSurfaceVariant,
    outline = AmberOutline
)

private val DarkColors = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = DarkPrimaryContainer,
    onPrimaryContainer = DarkOnPrimaryContainer,
    secondary = DarkSecondary,
    onSecondary = DarkOnSecondary,
    secondaryContainer = DarkSecondaryContainer,
    onSecondaryContainer = DarkOnSecondaryContainer,
    background = DarkBackground,
    onBackground = DarkOnBackground,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline
)

val LocalNotePalette = staticCompositionLocalOf { notePalette("dynamic", dark = false) }

val FONT_FAMILIES = listOf(
    "Default",
    "Sans Serif",
    "Serif",
    "Monospace",
    "Cursive"
)

fun fontFamilyFor(name: String): FontFamily = when (name) {
    "Sans Serif" -> FontFamily.SansSerif
    "Serif" -> FontFamily.Serif
    "Monospace" -> FontFamily.Monospace
    "Cursive" -> FontFamily.Cursive
    else -> FontFamily.Default
}

fun buildTypography(fontSize: Int, fontFamily: String): Typography {
    val family = fontFamilyFor(fontFamily)
    val size = fontSize.sp
    return Typography().run {
        Typography(
            displayLarge = displayLarge.copy(fontFamily = family, fontSize = (size.value * 2.85f).sp),
            displayMedium = displayMedium.copy(fontFamily = family, fontSize = (size.value * 2.3f).sp),
            displaySmall = displaySmall.copy(fontFamily = family, fontSize = (size.value * 1.8f).sp),
            headlineLarge = headlineLarge.copy(fontFamily = family, fontSize = (size.value * 1.65f).sp),
            headlineMedium = headlineMedium.copy(fontFamily = family, fontSize = (size.value * 1.4f).sp),
            headlineSmall = headlineSmall.copy(fontFamily = family, fontSize = (size.value * 1.2f).sp),
            titleLarge = titleLarge.copy(fontFamily = family, fontSize = (size.value * 1.2f).sp),
            titleMedium = titleMedium.copy(fontFamily = family, fontSize = (size.value * 1.1f).sp),
            titleSmall = titleSmall.copy(fontFamily = family, fontSize = (size.value * 1.0f).sp),
            bodyLarge = bodyLarge.copy(fontFamily = family, fontSize = size),
            bodyMedium = bodyMedium.copy(fontFamily = family, fontSize = (size.value * 0.93f).sp),
            bodySmall = bodySmall.copy(fontFamily = family, fontSize = (size.value * 0.86f).sp),
            labelLarge = labelLarge.copy(fontFamily = family, fontSize = (size.value * 0.9f).sp),
            labelMedium = labelMedium.copy(fontFamily = family, fontSize = (size.value * 0.8f).sp),
            labelSmall = labelSmall.copy(fontFamily = family, fontSize = (size.value * 0.7f).sp)
        )
    }
}

@Composable
fun StickNotesTheme(
    themeMode: String,
    dynamicColor: Boolean,
    themeId: String,
    fontFamily: String = "Default",
    fontSize: Int = 14,
    content: @Composable () -> Unit
) {
    val context = LocalContext.current
    val darkTheme = when (themeMode) {
        "light" -> false
        "dark" -> true
        else -> isSystemInDarkTheme()
    }
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }
    val typography = buildTypography(fontSize, fontFamily)
    CompositionLocalProvider(LocalNotePalette provides notePalette(themeId, dark = darkTheme)) {
        MaterialTheme(colorScheme = colorScheme, typography = typography, content = content)
    }
}
