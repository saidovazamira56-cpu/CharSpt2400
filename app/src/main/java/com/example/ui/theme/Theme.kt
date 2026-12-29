package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// Custom theme color bundle representing crystal-clear magnifying-lens liquid glass palette
data class CustomThemeColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val glassBg: Color,
    val glassHighlight: Color,
    val glassTint: Color,
    val glassCaustic: Color,
    val glassRimTop: Color,
    val glassRimBottom: Color,
    val glassInnerRim: Color,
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
    glassCaustic = DarkGlassCaustic,
    glassRimTop = DarkGlassRimTop,
    glassRimBottom = DarkGlassRimBottom,
    glassInnerRim = DarkGlassInnerRim,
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
    activePill = DarkPrimary.copy(alpha = 0.24f)
)

val lightThemeColors = CustomThemeColors(
    isDark = false,
    background = LightBg,
    surface = LightSurface,
    glassBg = LightGlass,
    glassHighlight = LightGlassHighlight,
    glassTint = LightGlassTint,
    glassCaustic = LightGlassCaustic,
    glassRimTop = LightGlassRimTop,
    glassRimBottom = LightGlassRimBottom,
    glassInnerRim = LightGlassInnerRim,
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
    activePill = LightPrimary.copy(alpha = 0.18f)
)

val oledThemeColors = CustomThemeColors(
    isDark = true,
    background = OledBg,
    surface = OledSurface,
    glassBg = OledGlass,
    glassHighlight = OledGlassHighlight,
    glassTint = OledGlassTint,
    glassCaustic = OledGlassCaustic,
    glassRimTop = OledGlassRimTop,
    glassRimBottom = OledGlassRimBottom,
    glassInnerRim = OledGlassInnerRim,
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
    activePill = OledPrimary.copy(alpha = 0.24f)
)

// Data class representing a selectable theme choice inside the application settings
data class ThemeOption(
    val key: String,
    val name: String,
    val description: String,
    val colors: CustomThemeColors
)

val ThemeOptionsList = listOf(
    ThemeOption("LIGHT", "Приятный белый", "Светлый перламутр и прозрачное стекло-лупа", lightThemeColors),
    ThemeOption("DARK", "Приятный чёрный", "Глубокий графит и кристальное стекло с бликами", darkThemeColors),
    ThemeOption("DARK_OLED", "OLED чёрный", "Чистый чёрный экран и ледяной ободок линзы", oledThemeColors)
)

val LocalAppThemeColors = staticCompositionLocalOf {
    darkThemeColors
}

@Composable
private fun animateThemeColor(target: Color, label: String): Color {
    return animateColorAsState(
        targetValue = target,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = label
    ).value
}

@Composable
fun MyApplicationTheme(
    themeKey: String = "DARK",
    content: @Composable () -> Unit,
) {
    val activeOption = ThemeOptionsList.find { it.key == themeKey } ?: ThemeOptionsList[1]
    val target = activeOption.colors

    // Smoothly morph every color token when switching between Light / Dark / OLED
    val activeColors = CustomThemeColors(
        isDark = target.isDark,
        background = animateThemeColor(target.background, "theme_bg"),
        surface = animateThemeColor(target.surface, "theme_surface"),
        glassBg = animateThemeColor(target.glassBg, "theme_glass_bg"),
        glassHighlight = animateThemeColor(target.glassHighlight, "theme_glass_highlight"),
        glassTint = animateThemeColor(target.glassTint, "theme_glass_tint"),
        glassCaustic = animateThemeColor(target.glassCaustic, "theme_glass_caustic"),
        glassRimTop = animateThemeColor(target.glassRimTop, "theme_rim_top"),
        glassRimBottom = animateThemeColor(target.glassRimBottom, "theme_rim_bottom"),
        glassInnerRim = animateThemeColor(target.glassInnerRim, "theme_inner_rim"),
        glassShadow = animateThemeColor(target.glassShadow, "theme_shadow"),
        inputFill = animateThemeColor(target.inputFill, "theme_input"),
        primary = animateThemeColor(target.primary, "theme_primary"),
        secondary = animateThemeColor(target.secondary, "theme_secondary"),
        tertiary = animateThemeColor(target.tertiary, "theme_tertiary"),
        textPrimary = animateThemeColor(target.textPrimary, "theme_text_primary"),
        textSecondary = animateThemeColor(target.textSecondary, "theme_text_secondary"),
        onPrimary = animateThemeColor(target.onPrimary, "theme_on_primary"),
        userBubbleBg = animateThemeColor(target.userBubbleBg, "theme_user_bg"),
        userBubbleBorder = animateThemeColor(target.userBubbleBorder, "theme_user_border"),
        errorBg = animateThemeColor(target.errorBg, "theme_error_bg"),
        errorBorder = animateThemeColor(target.errorBorder, "theme_error_border"),
        orbA = animateThemeColor(target.orbA, "theme_orb_a"),
        orbB = animateThemeColor(target.orbB, "theme_orb_b"),
        orbC = animateThemeColor(target.orbC, "theme_orb_c"),
        activePill = animateThemeColor(target.activePill, "theme_active_pill")
    )

    val materialColorScheme = if (target.isDark) {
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
