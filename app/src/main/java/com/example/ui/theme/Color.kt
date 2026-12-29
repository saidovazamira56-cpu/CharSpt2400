package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ==========================================
// 1. DARK THEME — «Приятный чёрный»
// Velvet charcoal canvas with vivid drifting orbs & crystal-clear lens glass
// ==========================================
val DarkBg = Color(0xFF0E1016)
val DarkSurface = Color(0xFF171A23)
val DarkGlass = Color(0x36FFFFFF)           // Transparent clear lens (~21% alpha)
val DarkGlassHighlight = Color(0x73FFFFFF)  // Crisp magnifying-glass top specular arc
val DarkGlassTint = Color(0x1F7FB4FF)       // Subtle cool optical tint
val DarkGlassCaustic = Color(0x3393D1FF)    // Bottom caustic refraction glint
val DarkGlassRimTop = Color(0xCCFFFFFF)     // Bright upper lens edge
val DarkGlassRimBottom = Color(0x47A3C8FF)  // Luminous cool bottom edge
val DarkGlassInnerRim = Color(0x38D6ECFF)   // Fine inner optical refraction line
val DarkGlassShadow = Color(0x66000000)
val DarkInputFill = Color(0x301B2130)
val DarkPrimary = Color(0xFF8BBFFF)
val DarkSecondary = Color(0xFFB7A6FF)
val DarkTertiary = Color(0xFF6FE8C6)
val DarkTextPrimary = Color(0xFFF5F7FC)
val DarkTextSecondary = Color(0xFFB3BBD0)
val DarkOnPrimary = Color(0xFF081220)
val DarkUserBubbleBg = Color(0x3D6BA3FF)
val DarkUserBubbleBorder = Color(0xA6A6CCFF)
val DarkErrorBg = Color(0x33FF5C6C)
val DarkErrorBorder = Color(0x99FF7A87)
val DarkOrbA = Color(0x705892F0)
val DarkOrbB = Color(0x66846CE8)
val DarkOrbC = Color(0x523EC4A8)

// ==========================================
// 2. LIGHT THEME — «Приятный белый»
// Luminous pearl sky canvas with clear sapphire/mint orbs & crystal lens glass
// ==========================================
val LightBg = Color(0xFFEDF2FA)
val LightSurface = Color(0xFFFFFFFF)
val LightGlass = Color(0x4DFFFFFF)          // Crystal-clear airy lens (~30% alpha)
val LightGlassHighlight = Color(0xD9FFFFFF) // Sharp glossy dome reflection
val LightGlassTint = Color(0x1A3B7CFF)      // Delicate optical sapphire tint
val LightGlassCaustic = Color(0x3878C2FF)   // Soft watery caustic reflection
val LightGlassRimTop = Color(0xFFFFFFFF)    // Pure white upper lens rim
val LightGlassRimBottom = Color(0x4A2B55A8) // Subtle refracted sapphire bottom rim
val LightGlassInnerRim = Color(0x80FFFFFF)  // Inner crisp glass ring
val LightGlassShadow = Color(0x1F18305E)
val LightInputFill = Color(0x52FFFFFF)
val LightPrimary = Color(0xFF2563EB)
val LightSecondary = Color(0xFF6B5CE7)
val LightTertiary = Color(0xFF0EA89B)
val LightTextPrimary = Color(0xFF121826)
val LightTextSecondary = Color(0xFF47536A)
val LightOnPrimary = Color(0xFFFFFFFF)
val LightUserBubbleBg = Color(0x2E2563EB)
val LightUserBubbleBorder = Color(0x7A3B82F6)
val LightErrorBg = Color(0x24DC3545)
val LightErrorBorder = Color(0x80DC3545)
val LightOrbA = Color(0x7A8DB8FF)
val LightOrbB = Color(0x6EB7A6FF)
val LightOrbC = Color(0x6674DEC9)

// ==========================================
// 3. PURE OLED DARK THEME — «OLED чёрный»
// True #000000 canvas with electric aurora orbs & crystal obsidian lens glass
// ==========================================
val OledBg = Color(0xFF000000)
val OledSurface = Color(0xFF0A0C12)
val OledGlass = Color(0x29FFFFFF)           // Ultra-clear lens over pure black (~16% alpha)
val OledGlassHighlight = Color(0x6BFFFFFF)  // Sharp icy top lens arc
val OledGlassTint = Color(0x2268DCFF)       // Crisp cyan refraction tint
val OledGlassCaustic = Color(0x3D6BE4FF)    // Vivid bottom caustic glow
val OledGlassRimTop = Color(0xD9FFFFFF)     // High-contrast upper edge
val OledGlassRimBottom = Color(0x5268DCFF)  // Luminous ice-cyan bottom edge
val OledGlassInnerRim = Color(0x40BFF0FF)   // Fine inner ice refraction line
val OledGlassShadow = Color(0x8C000000)
val OledInputFill = Color(0x24141824)
val OledPrimary = Color(0xFF72DAFF)
val OledSecondary = Color(0xFFC49BFF)
val OledTertiary = Color(0xFF52EDB8)
val OledTextPrimary = Color(0xFFFFFFFF)
val OledTextSecondary = Color(0xFFBAC2D4)
val OledOnPrimary = Color(0xFF03141C)
val OledUserBubbleBg = Color(0x385AC8FA)
val OledUserBubbleBorder = Color(0x997CE0FF)
val OledErrorBg = Color(0x38FF4D5E)
val OledErrorBorder = Color(0x99FF6B79)
val OledOrbA = Color(0x6627B6E8)
val OledOrbB = Color(0x59794EE0)
val OledOrbC = Color(0x471CC496)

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
