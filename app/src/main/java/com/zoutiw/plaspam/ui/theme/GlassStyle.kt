package com.zoutiw.plaspam.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Centralized GlassStyle object providing reusable modifiers and design tokens for
 * translucent white backgrounds, soft edge specular highlights, and subtle glass-effect shadows.
 *
 * Adheres strictly to the Plaspam White-Background (#FFFFFF) 3D Glassmorphism design language.
 */
object GlassStyle {
    // Translucent White Levels
    val TranslucentWhite98 = Color(0xFAFFFFFF)
    val TranslucentWhite95 = Color(0xF2FFFFFF)
    val TranslucentWhite90 = Color(0xE6FFFFFF)
    val TranslucentWhite85 = Color(0xD9FFFFFF)
    val TranslucentWhite80 = Color(0xCCFFFFFF)
    val TranslucentWhite70 = Color(0xB3FFFFFF)
    val TranslucentWhite50 = Color(0x80FFFFFF)
    val TranslucentWhite30 = Color(0x4DFFFFFF)
    val TranslucentWhite15 = Color(0x26FFFFFF)

    // Soft Ambient Shadows
    val SoftIndigoShadow = Color(0x1F5145E5)
    val SoftAmbientShadow = Color(0x181E293B)
    val SoftPinkShadow = Color(0x28FF2D95)

    // Highlight & Rim Colors
    val SpecularRimLight = Color(0xFFFFFFFF)
    val SoftBorderLight = Color(0x4DE2E8F0)
    val SoftLavenderBorder = Color(0x33C7D2FE)

    /**
     * Vertical translucent white gradient brush with subtle pearlescent bottom tint.
     */
    fun translucentWhiteBrush(
        topAlpha: Float = 0.95f,
        bottomAlpha: Float = 0.85f,
        secondaryTint: Color = Color(0xFFF8FAFC)
    ): Brush {
        return Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topAlpha),
                secondaryTint.copy(alpha = bottomAlpha)
            )
        )
    }

    /**
     * Top-edge specular highlight border brush for refined glass edges.
     */
    fun softEdgeHighlightBrush(
        topAlpha: Float = 0.85f,
        bottomAlpha: Float = 0.20f
    ): Brush {
        return Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = topAlpha),
                Color(0xFFE2E8F0).copy(alpha = (topAlpha + bottomAlpha) / 2f),
                Color(0xFFCBD5E1).copy(alpha = bottomAlpha)
            )
        )
    }

    /**
     * Modifier providing a translucent white background with clipping.
     */
    fun translucentBackground(
        shape: Shape = RoundedCornerShape(20.dp),
        alpha: Float = 0.90f,
        tint: Color = Color.White
    ): Modifier {
        return Modifier
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        tint.copy(alpha = alpha),
                        Color(0xFFF8FAFC).copy(alpha = (alpha * 0.92f).coerceAtLeast(0.1f))
                    )
                ),
                shape = shape
            )
    }

    /**
     * Modifier providing soft edge highlights with a fine specular gradient border.
     */
    fun softEdgeHighlight(
        shape: Shape = RoundedCornerShape(20.dp),
        strokeWidth: Dp = 1.dp,
        topAlpha: Float = 0.85f,
        bottomAlpha: Float = 0.20f
    ): Modifier {
        return Modifier.border(
            width = strokeWidth,
            brush = softEdgeHighlightBrush(topAlpha, bottomAlpha),
            shape = shape
        )
    }

    /**
     * Modifier providing subtle glass-effect shadows without dark muddiness.
     */
    fun glassShadow(
        elevation: Dp = 6.dp,
        shape: Shape = RoundedCornerShape(20.dp),
        shadowColor: Color = SoftIndigoShadow
    ): Modifier {
        return Modifier.shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
    }

    /**
     * Complete 3D Glass Card modifier combining subtle shadow, translucent background,
     * soft edge highlight, and an optional specular gloss reflection.
     */
    fun card(
        cornerRadius: Dp = 20.dp,
        elevation: Dp = 6.dp,
        backgroundAlpha: Float = 0.92f,
        borderAlpha: Float = 0.65f,
        shadowColor: Color = SoftIndigoShadow
    ): Modifier {
        val shape = RoundedCornerShape(cornerRadius)
        return Modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = backgroundAlpha),
                        Color(0xFFF8FAFC).copy(alpha = backgroundAlpha * 0.95f)
                    )
                ),
                shape = shape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = borderAlpha),
                        Color(0xFFE2E8F0).copy(alpha = borderAlpha * 0.6f),
                        Color(0xFFD8E2F2).copy(alpha = borderAlpha * 0.3f)
                    )
                ),
                shape = shape
            )
    }

    /**
     * 3D Glass Orb modifier for circular action buttons, navigation icons, and avatars.
     */
    fun orb(
        elevation: Dp = 5.dp,
        isActive: Boolean = false,
        tint: Color? = null
    ): Modifier {
        val shadowColor = if (isActive) Color(0x445145E5) else Color(0x201E293B)
        return Modifier
            .shadow(
                elevation = elevation,
                shape = CircleShape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(CircleShape)
            .background(
                brush = when {
                    isActive -> {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFEEF2FF),
                                Color(0xFFE0E7FF),
                                Color(0xFFF3E8FF)
                            )
                        )
                    }
                    tint != null -> {
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.95f),
                                tint.copy(alpha = 0.35f)
                            )
                        )
                    }
                    else -> {
                        Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF),
                                Color(0xFFF8FAFC),
                                Color(0xFFE9EFF8)
                            )
                        )
                    }
                },
                shape = CircleShape
            )
            .drawWithContent {
                drawContent()
                if (size.width <= 1f || size.height <= 1f) return@drawWithContent
                // Top-left glossy specular highlight crescent
                drawArc(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.85f),
                            Color.Transparent
                        )
                    ),
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(size.width * 0.08f, size.height * 0.06f),
                    size = Size(size.width * 0.84f, size.height * 0.55f),
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }
            .border(
                width = if (isActive) 1.5.dp else 1.dp,
                brush = if (isActive) {
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF818CF8),
                            Color(0xFF7C3AED),
                            Color(0xFFEC4899)
                        )
                    )
                } else {
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            Color(0xFFD8E2F2),
                            Color(0xFFC7D2FE)
                        )
                    )
                },
                shape = CircleShape
            )
    }

    /**
     * 3D Glass Pill modifier for tags, badges, chips, and primary/secondary button containers.
     */
    fun pill(
        cornerRadius: Dp = 50.dp,
        elevation: Dp = 4.dp,
        gradient: Brush? = null,
        shadowColor: Color = Color(0x1F5145E5)
    ): Modifier {
        val shape = RoundedCornerShape(cornerRadius)
        val defaultGradient = Brush.verticalGradient(
            colors = listOf(
                Color.White.copy(alpha = 0.95f),
                Color(0xFFF1F5FB).copy(alpha = 0.88f)
            )
        )
        return Modifier
            .shadow(
                elevation = elevation,
                shape = shape,
                ambientColor = shadowColor,
                spotColor = shadowColor
            )
            .clip(shape)
            .background(brush = gradient ?: defaultGradient, shape = shape)
            .drawWithContent {
                drawContent()
                if (size.width <= 1f || size.height <= 1f) return@drawWithContent
                // Top specular reflection sheen
                drawRoundRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = (size.height * 0.55f).coerceAtLeast(1f)
                    ),
                    topLeft = Offset(size.width * 0.03f, size.height * 0.04f),
                    size = Size(size.width * 0.94f, size.height * 0.48f),
                    cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
                )
            }
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.75f),
                        Color(0xFFD8E2F2).copy(alpha = 0.35f)
                    )
                ),
                shape = shape
            )
    }
}

// =========================================================================
// CONVENIENCE MODIFIER EXTENSIONS
// =========================================================================

/**
 * Applies a translucent white background with a subtle vertical gradient.
 */
fun Modifier.translucentWhiteBackground(
    shape: Shape = RoundedCornerShape(20.dp),
    alpha: Float = 0.90f
): Modifier = this.then(GlassStyle.translucentBackground(shape = shape, alpha = alpha))

/**
 * Applies a soft edge specular highlight border.
 */
fun Modifier.softEdgeHighlight(
    shape: Shape = RoundedCornerShape(20.dp),
    strokeWidth: Dp = 1.dp,
    topAlpha: Float = 0.85f,
    bottomAlpha: Float = 0.20f
): Modifier = this.then(
    GlassStyle.softEdgeHighlight(
        shape = shape,
        strokeWidth = strokeWidth,
        topAlpha = topAlpha,
        bottomAlpha = bottomAlpha
    )
)

/**
 * Applies a subtle glass-effect shadow.
 */
fun Modifier.subtleGlassShadow(
    elevation: Dp = 6.dp,
    shape: Shape = RoundedCornerShape(20.dp),
    shadowColor: Color = GlassStyle.SoftIndigoShadow
): Modifier = this.then(
    GlassStyle.glassShadow(
        elevation = elevation,
        shape = shape,
        shadowColor = shadowColor
    )
)

/**
 * Applies a unified 3D glass card surface.
 */
fun Modifier.glassCard(
    cornerRadius: Dp = 20.dp,
    elevation: Dp = 6.dp,
    backgroundAlpha: Float = 0.92f,
    borderAlpha: Float = 0.65f,
    shadowColor: Color = GlassStyle.SoftIndigoShadow
): Modifier = this.then(
    GlassStyle.card(
        cornerRadius = cornerRadius,
        elevation = elevation,
        backgroundAlpha = backgroundAlpha,
        borderAlpha = borderAlpha,
        shadowColor = shadowColor
    )
)

/**
 * Applies a 3D circular glass orb.
 */
fun Modifier.glassOrb(
    elevation: Dp = 5.dp,
    isActive: Boolean = false,
    tint: Color? = null
): Modifier = this.then(
    GlassStyle.orb(
        elevation = elevation,
        isActive = isActive,
        tint = tint
    )
)

/**
 * Applies a 3D glass pill surface.
 */
fun Modifier.glassPill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 4.dp,
    gradient: Brush? = null,
    shadowColor: Color = GlassStyle.SoftIndigoShadow
): Modifier = this.then(
    GlassStyle.pill(
        cornerRadius = cornerRadius,
        elevation = elevation,
        gradient = gradient,
        shadowColor = shadowColor
    )
)

/**
 * Convenient accessor to GlassStyle via MaterialTheme.
 */
val MaterialTheme.glassStyle: GlassStyle
    get() = GlassStyle
