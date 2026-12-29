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
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.ui.theme.CustomThemeColors
import com.example.ui.theme.LocalAppThemeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Full-screen luminous optical backdrop crafted with rich, drifting radial spheres
 * and subtle flowing caustic light ribbons so crystal-clear magnifying-lens glass
 * surfaces visibly refract light across all Android versions (API 24–36+).
 */
@Composable
fun LiquidGlassBackdrop(modifier: Modifier = Modifier) {
    val colors = LocalAppThemeColors.current
    val transition = rememberInfiniteTransition(label = "crystal_lens_orbs")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (PI * 2).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 15000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orb_phase"
    )
    val shimmerPhase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 11000, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "ribbon_phase"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        val w = size.width
        val h = size.height
        val minDim = size.minDimension

        // Vivid drifting orb A (top-left)
        val orbACenter = Offset(
            x = w * (0.14f + 0.14f * sin(phase)),
            y = h * (0.14f + 0.08f * cos(phase))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbA,
                    colors.orbA.copy(alpha = colors.orbA.alpha * 0.45f),
                    Color.Transparent
                ),
                center = orbACenter,
                radius = minDim * 0.90f
            ),
            radius = minDim * 0.90f,
            center = orbACenter
        )

        // Vivid drifting orb B (mid-right)
        val orbBCenter = Offset(
            x = w * (0.86f + 0.10f * cos(phase * 0.85f + 0.4f)),
            y = h * (0.40f + 0.12f * sin(phase * 0.85f + 0.4f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbB,
                    colors.orbB.copy(alpha = colors.orbB.alpha * 0.42f),
                    Color.Transparent
                ),
                center = orbBCenter,
                radius = minDim * 0.88f
            ),
            radius = minDim * 0.88f,
            center = orbBCenter
        )

        // Vivid drifting orb C (bottom-center/left)
        val orbCCenter = Offset(
            x = w * (0.30f + 0.16f * cos(phase * 0.7f + 1.5f)),
            y = h * (0.84f + 0.08f * sin(phase * 0.7f + 1.5f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.orbC,
                    colors.orbC.copy(alpha = colors.orbC.alpha * 0.38f),
                    Color.Transparent
                ),
                center = orbCCenter,
                radius = minDim * 0.84f
            ),
            radius = minDim * 0.84f,
            center = orbCCenter
        )

        // Crisp subtle fourth highlight orb so center lenses catch visible color
        val orbDCenter = Offset(
            x = w * (0.56f + 0.18f * sin(phase * 0.6f + 2.3f)),
            y = h * (0.52f + 0.14f * cos(phase * 0.6f + 2.3f))
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    colors.glassCaustic.copy(alpha = if (colors.isDark) 0.24f else 0.34f),
                    Color.Transparent
                ),
                center = orbDCenter,
                radius = minDim * 0.56f
            ),
            radius = minDim * 0.56f,
            center = orbDCenter
        )

        // Diagonal optical light ribbon moving smoothly across the background
        val ribbonX = w * (0.15f + 0.7f * shimmerPhase)
        drawLine(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.glassHighlight.copy(alpha = if (colors.isDark) 0.06f else 0.28f),
                    Color.Transparent
                ),
                start = Offset(ribbonX - w * 0.25f, 0f),
                end = Offset(ribbonX + w * 0.25f, h)
            ),
            start = Offset(ribbonX - w * 0.25f, 0f),
            end = Offset(ribbonX + w * 0.25f, h),
            strokeWidth = minDim * 0.42f,
            cap = StrokeCap.Round
        )
    }
}

/**
 * Applies a crystal-clear magnifying-lens liquid glass finish:
 * - Highly transparent fill so background orbs clearly show through
 * - Curved upper dome specular highlight mimicking a glass magnifying lens
 * - Lower caustic glow where light exits the convex glass
 * - Double optical rim border (outer luminous edge + fine inner refraction highlight)
 */
fun Modifier.frostedGlass(
    shape: Shape,
    colors: CustomThemeColors,
    baseColor: Color = colors.glassBg,
    borderWidth: Dp = 1.15.dp,
    elevation: Dp = 0.dp,
    rimTopColor: Color = colors.glassRimTop,
    rimBottomColor: Color = colors.glassRimBottom,
    sheenAlphaMultiplier: Float = 1f,
    accentBorderTint: Color? = null
): Modifier {
    val topSpecAlpha = (colors.glassHighlight.alpha * sheenAlphaMultiplier).coerceIn(0f, 0.95f)
    val rimColors = if (accentBorderTint != null) {
        listOf(
            rimTopColor,
            accentBorderTint.copy(alpha = (accentBorderTint.alpha * 1.1f).coerceAtMost(1f)),
            rimBottomColor,
            colors.glassInnerRim
        )
    } else {
        listOf(
            rimTopColor,
            colors.glassInnerRim,
            colors.glassTint.copy(alpha = (colors.glassTint.alpha * 2.2f).coerceAtMost(0.55f)),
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
        .drawWithContent {
            val w = size.width
            val h = size.height

            // 1. Optical curved lens dome sheen (behind content so text stays sharp)
            val domePath = Path().apply {
                moveTo(0f, 0f)
                lineTo(w, 0f)
                lineTo(w, h * 0.34f)
                quadraticTo(w * 0.5f, h * 0.56f, 0f, h * 0.34f)
                close()
            }
            clipPath(domePath) {
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            colors.glassHighlight.copy(alpha = topSpecAlpha * 0.72f),
                            colors.glassHighlight.copy(alpha = topSpecAlpha * 0.14f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = h * 0.56f
                    )
                )
            }

            // 2. Crisp magnifying-lens caustic crescent along bottom-right curve
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        colors.glassCaustic.copy(alpha = (colors.glassCaustic.alpha * sheenAlphaMultiplier).coerceAtMost(0.55f)),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.72f, h * 1.04f),
                    radius = maxOf(w, h) * 0.62f
                ),
                radius = maxOf(w, h) * 0.62f,
                center = Offset(w * 0.72f, h * 1.04f)
            )

            // Draw actual composable content crisply
            drawContent()

            // 3. Delicate glass specular reflection edge on top + thin inner refraction line
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        colors.glassHighlight.copy(alpha = topSpecAlpha * 0.85f),
                        Color.Transparent,
                        colors.glassInnerRim.copy(alpha = (colors.glassInnerRim.alpha * 0.9f).coerceAtMost(0.75f))
                    ),
                    start = Offset(0f, 0f),
                    end = Offset(w, h)
                ),
                topLeft = Offset(2.dp.toPx(), 2.dp.toPx()),
                size = Size(
                    width = (w - 4.dp.toPx()).coerceAtLeast(0f),
                    height = (h - 4.dp.toPx()).coerceAtLeast(0f)
                ),
                cornerRadius = CornerRadius(18.dp.toPx(), 18.dp.toPx()),
                style = Stroke(width = 0.7.dp.toPx())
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
 * Convenience optical rim border for Material components that manage their own fill.
 */
fun frostedRimBorder(
    colors: CustomThemeColors,
    width: Dp = 1.dp,
    accent: Color? = null
): BorderStroke {
    val stops = if (accent != null) {
        listOf(colors.glassRimTop, accent, colors.glassRimBottom, colors.glassInnerRim)
    } else {
        listOf(colors.glassRimTop, colors.glassInnerRim, colors.glassTint.copy(alpha = 0.36f), colors.glassRimBottom)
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
    pressedScale: Float = 0.955f,
    onClick: () -> Unit
): Modifier = composed {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) pressedScale else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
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

/**
 * Draws an animated diagonal optical glint sweeping slowly across a glass lens surface.
 */
fun Modifier.lensShimmerSweep(
    colors: CustomThemeColors,
    active: Boolean = true,
    durationMillis: Int = 3400
): Modifier = composed {
    if (!active) return@composed this
    val transition = rememberInfiniteTransition(label = "lens_shimmer")
    val progress by transition.animateFloat(
        initialValue = -0.6f,
        targetValue = 1.6f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = durationMillis, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )
    this.drawWithContent {
        drawContent()
        val w = size.width
        val h = size.height
        val xCenter = w * progress
        val band = w * 0.48f
        drawRect(
            brush = Brush.linearGradient(
                colors = listOf(
                    Color.Transparent,
                    colors.glassHighlight.copy(alpha = if (colors.isDark) 0.24f else 0.42f),
                    Color.Transparent
                ),
                start = Offset(xCenter - band, 0f),
                end = Offset(xCenter + band, h)
            )
        )
    }
}
