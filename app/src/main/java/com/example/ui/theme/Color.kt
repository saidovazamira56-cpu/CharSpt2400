package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// 1. DARK THEME — «Приятный чёрный»
// Clean graphite canvas with plain transparent glass & subtle tones (no harsh glow)
// ==========================================
val DarkBg = Color(0xFF101218)
val DarkSurface = Color(0xFF191C24)
val DarkGlass = Color(0x28FFFFFF)           // Plain transparent glass (~16% alpha)
val DarkGlassHighlight = Color(0x1FFFFFFF)
val DarkGlassTint = Color(0x148BBFFF)
val DarkGlassCaustic = Color(0x00000000)
val DarkGlassRimTop = Color(0x47FFFFFF)     // Clean thin light edge
val DarkGlassRimBottom = Color(0x1FFFFFFF)  // Subtle bottom edge
val DarkGlassInnerRim = Color(0x00000000)
val DarkGlassShadow = Color(0x38000000)
val DarkInputFill = Color(0x2E1A1E28)
val DarkPrimary = Color(0xFF8BBFFF)
val DarkSecondary = Color(0xFFB7A6FF)
val DarkTertiary = Color(0xFF6FE8C6)
val DarkTextPrimary = Color(0xFFF5F7FC)
val DarkTextSecondary = Color(0xFFB0B8CC)
val DarkOnPrimary = Color(0xFF081220)
val DarkUserBubbleBg = Color(0x2E6BA3FF)
val DarkUserBubbleBorder = Color(0x5E9EC0FF)
val DarkErrorBg = Color(0x2BFF5C6C)
val DarkErrorBorder = Color(0x78FF7A87)
val DarkOrbA = Color(0x295892F0)
val DarkOrbB = Color(0x24846CE8)
val DarkOrbC = Color(0x1F3EC4A8)

// ==========================================
// 2. LIGHT THEME — «Приятный белый»
// Soft porcelain canvas with plain clear glass & calm pastel tones
// ==========================================
val LightBg = Color(0xFFF0F3F8)
val LightSurface = Color(0xFFFFFFFF)
val LightGlass = Color(0x59FFFFFF)          // Plain clear glass (~35% alpha)
val LightGlassHighlight = Color(0x40FFFFFF)
val LightGlassTint = Color(0x102563EB)
val LightGlassCaustic = Color(0x00000000)
val LightGlassRimTop = Color(0xCCFFFFFF)    // Clean crisp white edge
val LightGlassRimBottom = Color(0x2E1E293B) // Delicate soft border
val LightGlassInnerRim = Color(0x00000000)
val LightGlassShadow = Color(0x1418305E)
val LightInputFill = Color(0x66FFFFFF)
val LightPrimary = Color(0xFF2563EB)
val LightSecondary = Color(0xFF6B5CE7)
val LightTertiary = Color(0xFF0EA89B)
val LightTextPrimary = Color(0xFF121826)
val LightTextSecondary = Color(0xFF47536A)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightUserBubbleBg = Color(0x212563EB)
val LightUserBubbleBorder = Color(0x4A3B82F6)
val LightErrorBg = Color(0x1FDC3545)
val LightErrorBorder = Color(0x66DC3545)
val LightOrbA = Color(0x2E8DB8FF)
val LightOrbB = Color(0x29B7A6FF)
val LightOrbC = Color(0x2474DEC9)

// ==========================================
// 3. PURE OLED DARK THEME — «OLED чёрный»
// True #000000 canvas with plain transparent dark glass & crisp thin edge
// ==========================================
val OledBg = Color(0xFF000000)
val OledSurface = Color(0xFF0A0C12)
val OledGlass = Color(0x1FFFFFFF)           // Clean transparent glass (~12% alpha)
val OledGlassHighlight = Color(0x1AFFFFFF)
val OledGlassTint = Color(0x1272DAFF)
val OledGlassCaustic = Color(0x00000000)
val OledGlassRimTop = Color(0x40FFFFFF)
val OledGlassRimBottom = Color(0x1AFFFFFF)
val OledGlassInnerRim = Color(0x00000000)
val OledGlassShadow = Color(0x4D000000)
val OledInputFill = Color(0x24141824)
val OledPrimary = Color(0xFF72DAFF)
val OledSecondary = Color(0xFFC49BFF)
val OledTertiary = Color(0xFF52EDB8)
val OledTextPrimary = Color(0xFFFFFFFF)
val OledTextSecondary = Color(0xFFB4BCCF)
val OledOnPrimary = Color(0xFF03141C)
val OledUserBubbleBg = Color(0x265AC8FA)
val OledUserBubbleBorder = Color(0x577CE0FF)
val OledErrorBg = Color(0x2EFF4D5E)
val OledErrorBorder = Color(0x78FF6B79)
val OledOrbA = Color(0x1E27B6E8)
val OledOrbB = Color(0x19794EE0)
val OledOrbC = Color(0x141CC496)

// Backward compatibility aliases
val SlateBg = DarkBg
val SlateSurface = DarkSurface
val SlateGlass = DarkGlass
val AmberPrimary = DarkPrimary
val AmberSecondary = DarkSecondary
val AmberLightAccent = DarkTertiary
val SlateTextPrimary = DarkTextPrimary
val SlateTextSecondary = DarkTextSecondary
val ExpressiveBg = OledBg
val ExpressiveSurface = OledSurface
val ExpressiveGlass = OledGlass
val ExpressivePrimary = OledPrimary
val ExpressiveSecondary = OledSecondary
val ExpressiveTertiary = OledTertiary
val ExpressiveTextPrimary = OledTextPrimary
val ExpressiveTextSecondary = OledTextSecondary
