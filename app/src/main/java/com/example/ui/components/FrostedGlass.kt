package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.LocalAppThemeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Calm full-screen backdrop with subtle, slow-moving atmospheric tones
 * so plain transparent glass surfaces stay clean and readable with no harsh glow or stripes.
 */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    val colors = LocalAppThemeColors.current
    val transition = rememberInfiniteTransition(label = "glass_backdrop_orbs")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 22000, easing = LinearEasing),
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

        // Soft ambient tone A (top-left)
        val orbACenter = Offset(
            x = w * (0.18f + 0.06f * sin(phase)),
            y = h * (0.16f + 0.04f * cos(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbA,
                    colors.orbA.copy(alpha = colors.orbA.alpha * 0.35f),
                    Color.Transparent
                ),
                center = orbACenter,
                radius = minDim * 0.90f
            ),
            radius = minDim * 0.90f,
            center = orbACenter
        )

        // Soft ambient tone B (mid-right)
        val orbBCenter = Offset(
            x = w * (0.84f + 0.05f * cos(phase * 0.85f + 0.4f)),
            y = h * (0.44f + 0.06f * sin(phase * 0.85f + 0.4f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbB,
                    colors.orbB.copy(alpha = colors.orbB.alpha * 0.32f),
                    Color.Transparent
                ),
                center = orbBCenter,
                radius = minDim * 0.88f
            ),
            radius = minDim * 0.88f,
            center = orbBCenter
        )

        // Soft ambient tone C (bottom-left)
        val orbCCenter = Offset(
            x = w * (0.28f + 0.07f * cos(phase * 0.7f + 1.4f)),
            y = h * (0.84f + 0.04f * sin(phase * 0.7f + 1.4f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbC,
                    colors.orbC.copy(alpha = colors.orbC.alpha * 0.30f),
                    Color.Transparent
                ),
                center = orbCCenter,
                radius = minDim * 0.82f
            ),
            radius = minDim * 0.82f,
            center = orbCCenter
        )
    }
}

/**
 * Applies a plain, clean transparent glass surface:
 * translucent background fill, subtle ambient shadow, and a single crisp thin border.
 * No extra glows, caustics, inner stripes, or moving glints.
 */
fun Modifier.frostedGlass(
    shape: Shape,
    colors: CustomThemeColors,
    baseColor: Color = colors.glassBg,
    borderWidth: Dp = 1.dp,
    elevation: Dp = 0.dp,
    rimTopColor: Color = colors.glassRimTop,
    rimBottomColor: Color = colors.glassRimBottom,
    @Suppress("UNUSED_PARAMETER") sheenAlphaMultiplier: Float = 1f,
    accentBorderTint: Color? = null
): Modifier {
    val borderColors = if (accentBorderTint != null) {
        listOf(
            accentBorderTint,
            rimBottomColor
        )
    } else {
        listOf(
            rimTopColor,
            rimBottomColor
        )
    }

    val withShadow = if (elevation > 0.dp) {
        this.shadow(
            elevation = (elevation * 0.45f),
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
        .border(
            border = BorderStroke(
                width = borderWidth,
                brush = Brush.linearGradient(
                    colors = borderColors,
                    start = Offset(0f, 0f),
                    end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                )
            ),
            shape = shape
        )
}

/**
 * Convenience clean glass border for Material components that manage their own fill.
 */
fun frostedRimBorder(
    colors: CustomThemeColors,
    width: Dp = 1.dp,
    accent: Color? = null
): BorderStroke {
    val stops = if (accent != null) {
        listOf(accent, colors.glassRimBottom)
    } else {
        listOf(colors.glassRimTop, colors.glassRimBottom)
    }
    return BorderStroke(
        width = width,
        brush = Brush.linearGradient(colors = stops)
    )
}

/**
 * Adds a smooth spring-based tactile press scale to any clickable element.
 */
fun Modifier.springClickable(
    enabled: Boolean = true,
    pressedScale: Float = 0.96f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioNoBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "spring_press_scale"
    )
    this
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .clickable(
            interactionSource = interactionSource,
            indication = null,
            enabled = enabled,
            onClick = onClick
        )
}
