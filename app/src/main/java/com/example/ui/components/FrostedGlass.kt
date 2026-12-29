package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.LocalAppThemeColors
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen atmospheric backdrop crafted with multi-stop radial gradients so
 * frosted liquid glass surfaces refract softly across all Android versions (API 24–36+).
 */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    val colors = LocalAppThemeColors.current
    val transition = rememberInfiniteTransition(label = "liquid_glass_orbs")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (Math.PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val w = size.width
        val h = size.height
        val minDim = size.minDimension

        // Soft drifting orb A (top-left)
        val orbACenter = Offset(
            x = w * (0.16f + 0.06f * sin(phase)),
            y = h * (0.14f + 0.04f * cos(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbA, colors.orbA.copy(alpha = colors.orbA.alpha * 0.35f), Color.Transparent),
                center = orbACenter,
                radius = minDim * 0.92f
            ),
            radius = minDim * 0.92f,
            center = orbACenter
        )

        // Soft drifting orb B (mid-right)
        val orbBCenter = Offset(
            x = w * (0.86f + 0.05f * cos(phase * 0.8f)),
            y = h * (0.42f + 0.06f * sin(phase * 0.8f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbB, colors.orbB.copy(alpha = colors.orbB.alpha * 0.3f), Color.Transparent),
                center = orbBCenter,
                radius = minDim * 0.88f
            ),
            radius = minDim * 0.88f,
            center = orbBCenter
        )

        // Soft drifting orb C (bottom-center/left)
        val orbCCenter = Offset(
            x = w * (0.28f + 0.08f * cos(phase * 0.65f + 1.2f)),
            y = h * (0.84f + 0.04f * sin(phase * 0.65f + 1.2f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(colors.orbC, colors.orbC.copy(alpha = colors.orbC.alpha * 0.25f), Color.Transparent),
                center = orbCCenter,
                radius = minDim * 0.85f
            ),
            radius = minDim * 0.85f,
            center = orbCCenter
        )

        // Ultra-subtle frosted veil across canvas to unify light refraction
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(
                    colors.glassHighlight.copy(alpha = if (colors.isDark) 0.03f else 0.22f),
                    Color.Transparent,
                    colors.glassTint.copy(alpha = if (colors.isDark) 0.05f else 0.06f)
                )
            )
        )
    }
}

/**
 * Applies a layered matte frosted liquid glass finish:
 * subtle ambient elevation shadow, translucent frosted fill, inner top specular sheen,
 * and a multi-stop luminous rim border.
 */
fun Modifier.frostedGlass(
    shape: Shape,
    colors: CustomThemeColors,
    baseColor: Color = colors.glassBg,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    rimTopColor: Color = colors.glassRimTop,
    rimBottomColor: Color = colors.glassRimBottom,
    sheenAlphaMultiplier: Float = 1f,
    accentBorderTint: Color? = null
): Modifier {
    val topSheen = colors.glassHighlight.copy(
        alpha = (colors.glassHighlight.alpha * sheenAlphaMultiplier).coerceIn(0f, 1f)
    )
    val rimColors = if (accentBorderTint != null) {
        listOf(
            rimTopColor,
            accentBorderTint,
            rimBottomColor
        )
    } else {
        listOf(
            rimTopColor,
            colors.glassTint.copy(alpha = (colors.glassTint.alpha * 2.2f).coerceAtMost(0.45f)),
            rimBottomColor
        )
    }

    val withShadow = if (elevation > 0.dp) {
        this.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = colors.glassShadow,
            spotColor = colors.glassShadow,
            clip = false
        )
    } else {
        this
    }

    return withShadow
        .clip(shape)
        .background(baseColor)
        .drawBehind {
            // Top-to-bottom frosted inner sheen mimicking diffused matte light scatter
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        topSheen,
                        topSheen.copy(alpha = topSheen.alpha * 0.25f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.72f
                )
            )
            // Subtle bottom-right internal tint reflection
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color.Transparent,
                        colors.glassTint
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(size.width, size.height)
                )
            )
        }
        .border(
            border = BorderStroke(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = rimColors,
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
            shape = shape
        )
}

/**
 * Convenience frosted rim border for Material components that manage their own fill.
 */
fun frostedRimBorder(
    colors: CustomThemeColors,
    width: Dp = 1.dp,
    accent: Color? = null
): BorderStroke {
    val stops = if (accent != null) {
        listOf(colors.glassRimTop, accent, colors.glassRimBottom)
    } else {
        listOf(colors.glassRimTop, colors.glassTint.copy(alpha = 0.28f), colors.glassRimBottom)
    }
    return BorderStroke(
        width = width,
        brush = Brush.linearGradient(colors = stops)
    )
}
