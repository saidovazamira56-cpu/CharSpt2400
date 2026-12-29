package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Custom theme color bundle representing frosted liquid glass palette
data class CustomThemeColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val glassBg: Color,
    val glassHighlight: Color,
    val glassTint: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val glassShadow: Color,
    val inputFill: Color,
    val primary: Color,
    val secondary: Color,
    val tertiary: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val onPrimary: Color,
    val userBubbleBg: Color,
    val userBubbleBorder: Color,
    val errorBg: Color,
    val errorBorder: Color,
    val orbA: Color,
    val orbB: Color,
    val orbC: Color,
    val activePill: Color
)

val darkThemeColors = CustomThemeColors(
    isDark = true,
    background = DarkBg,
    surface = DarkSurface,
    glassBg = DarkGlass,
    glassHighlight = DarkGlassHighlight,
    glassTint = DarkGlassTint,
    glassRimTop = DarkGlassRimTop,
    glassRimBottom = DarkGlassRimBottom,
    glassShadow = DarkGlassShadow,
    inputFill = DarkInputFill,
    primary = DarkPrimary,
    secondary = DarkSecondary,
    tertiary = DarkTertiary,
    textPrimary = DarkTextPrimary,
    textSecondary = DarkTextSecondary,
    onPrimary = DarkOnPrimary,
    userBubbleBg = DarkUserBubbleBg,
    userBubbleBorder = DarkUserBubbleBorder,
    errorBg = DarkErrorBg,
    errorBorder = DarkErrorBorder,
    orbA = DarkOrbA,
    orbB = DarkOrbB,
    orbC = DarkOrbC,
    activePill = DarkPrimary.copy(alpha = 0.22f)
)

val lightThemeColors = CustomThemeColors(
    isDark = false,
    background = LightBg,
    surface = LightSurface,
    glassBg = LightGlass,
    glassHighlight = LightGlassHighlight,
    glassTint = LightGlassTint,
    glassRimTop = LightGlassRimTop,
    glassRimBottom = LightGlassRimBottom,
    glassShadow = LightGlassShadow,
    inputFill = LightInputFill,
    primary = LightPrimary,
    secondary = LightSecondary,
    tertiary = LightTertiary,
    textPrimary = LightTextPrimary,
    textSecondary = LightTextSecondary,
    onPrimary = LightOnPrimary,
    userBubbleBg = LightUserBubbleBg,
    userBubbleBorder = LightUserBubbleBorder,
    errorBg = LightErrorBg,
    errorBorder = LightErrorBorder,
    orbA = LightOrbA,
    orbB = LightOrbB,
    orbC = LightOrbC,
    activePill = LightPrimary.copy(alpha = 0.16f)
)

val oledThemeColors = CustomThemeColors(
    isDark = true,
    background = OledBg,
    surface = OledSurface,
    glassBg = OledGlass,
    glassHighlight = OledGlassHighlight,
    glassTint = OledGlassTint,
    glassRimTop = OledGlassRimTop,
    glassRimBottom = OledGlassRimBottom,
    glassShadow = OledGlassShadow,
    inputFill = OledInputFill,
    primary = OledPrimary,
    secondary = OledSecondary,
    tertiary = OledTertiary,
    textPrimary = OledTextPrimary,
    textSecondary = OledTextSecondary,
    onPrimary = OledOnPrimary,
    userBubbleBg = OledUserBubbleBg,
    userBubbleBorder = OledUserBubbleBorder,
    errorBg = OledErrorBg,
    errorBorder = OledErrorBorder,
    orbA = OledOrbA,
    orbB = OledOrbB,
    orbC = OledOrbC,
    activePill = OledPrimary.copy(alpha = 0.22f)
)

// Data class representing a selectable theme choice inside the application settings
data class ThemeOption(
    val key: String,
    val name: String,
    val description: String,
    val colors: CustomThemeColors
)

val ThemeOptionsList = listOf(
    ThemeOption("LIGHT", "Приятный белый", "Мягкий светлый фон и матовое молочное стекло", lightThemeColors),
    ThemeOption("DARK", "Приятный чёрный", "Бархатный графит и дымчатое матовое стекло", darkThemeColors),
    ThemeOption("DARK_OLED", "OLED чёрный", "Глубокий чёрный экран и ледяной контур стекла", oledThemeColors)
)

val LocalAppThemeColors = staticCompositionLocalOf {
    darkThemeColors
}

@Composable
fun MyApplicationTheme(
    themeKey: String = "DARK",
    content: @Composable () -> Unit,
) {
    val activeOption = ThemeOptionsList.find { it.key == themeKey } ?: ThemeOptionsList[1]
    val activeColors = activeOption.colors

    val materialColorScheme = if (activeColors.isDark) {
        darkColorScheme(
            primary = activeColors.primary,
            secondary = activeColors.secondary,
            tertiary = activeColors.tertiary,
            background = activeColors.background,
            surface = activeColors.surface,
            onBackground = activeColors.textPrimary,
            onSurface = activeColors.textPrimary,
            onPrimary = activeColors.onPrimary,
            surfaceVariant = activeColors.glassBg,
            onSurfaceVariant = activeColors.textSecondary
        )
    } else {
        lightColorScheme(
            primary = activeColors.primary,
            secondary = activeColors.secondary,
            tertiary = activeColors.tertiary,
            background = activeColors.background,
            surface = activeColors.surface,
            onBackground = activeColors.textPrimary,
            onSurface = activeColors.textPrimary,
            onPrimary = activeColors.onPrimary,
            surfaceVariant = activeColors.glassBg,
            onSurfaceVariant = activeColors.textSecondary
        )
    }

    CompositionLocalProvider(
        LocalAppThemeColors provides activeColors
    ) {
        MaterialTheme(
            colorScheme = materialColorScheme,
            typography = Typography,
            content = content
        )
    }
}
