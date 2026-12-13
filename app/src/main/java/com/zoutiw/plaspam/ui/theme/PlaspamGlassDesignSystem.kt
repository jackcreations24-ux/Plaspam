package com.zoutiw.plaspam.ui.theme

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/**
 * Reusable 3D Glassmorphism & Glossy Material Design System for Plaspam.
 * Designed specifically for the White-Background (#FFFFFF) visual architecture:
 * - Translucent white/pearl surfaces (#FFFFFF -> #F8FAFC)
 * - Soft ambient blue/violet/pink shadows
 * - Fine specular top-edge highlights and cool-gray/lavender borders
 * - Realistic 3D glossy pills and circular glass orbs
 */
object PlaspamGlassTokens {
    val PrimaryWhite = Color(0xFFFFFFFF)
    val PrimaryBackground = PrimaryWhite
    val SecondaryPearl = Color(0xFFF8FAFC)
    val SecondaryBackground = SecondaryPearl
    val SubtleIceSurface = Color(0xFFF4F7FB)
    val SubtleSurface = SubtleIceSurface
    val PrimaryIndigo = Color(0xFF5145E5)
    val SecondaryViolet = Color(0xFF7C3AED)
    val HighlightPink = Color(0xFFFF2D95)
    val TextPrimary = Color(0xFF111827)
    val TextSecondary = Color(0xFF64748B)
    val CoolBorder = Color(0xFFE2E8F0)
    val SpecularRimLight = Color(0xFFFFFFFF)
    val SoftIndigoShadow = Color(0x225145E5)
    val SoftPinkShadow = Color(0x33FF2D95)

    val BrandVioletGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF5145E5), Color(0xFF7C3AED))
    )

    val GlossyVioletPinkGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF5B4EFF), Color(0xFF8B5CF6), Color(0xFFD946EF))
    )

    val GlossyLivePinkGradient = Brush.linearGradient(
        colors = listOf(Color(0xFFFF2D95), Color(0xFFFF1E8A), Color(0xFFD946EF))
    )
    val LivePinkPurpleGradient = GlossyLivePinkGradient

    val PearlOrbBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFF4F7FB),
            Color(0xFFE9EFF8)
        ),
        start = Offset(0f, 0f),
        end = Offset(120f, 120f)
    )

    val PearlOrbBorderBrush = Brush.linearGradient(
        colors = listOf(
            Color(0xFFFFFFFF),
            Color(0xFFD8E2F2),
            Color(0xFFC7D2FE)
        ),
        start = Offset(0f, 0f),
        end = Offset(120f, 120f)
    )
}

/**
 * Applies a realistic 3D White Glass Card surface with a soft ambient shadow,
 * subtle pearl gradient, and a fine top specular rim highlight.
 */
fun Modifier.plaspamWhiteGlassCard(
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 6.dp,
    surfaceColor: Color = PlaspamGlassTokens.PrimaryWhite,
    secondaryColor: Color = PlaspamGlassTokens.SecondaryPearl
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
            spotColor = PlaspamGlassTokens.SoftIndigoShadow
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(surfaceColor, secondaryColor)
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFE2E8F0),
                    Color(0xFFD8E2F2)
                )
            ),
            shape = shape
        )
}

/**
 * Applies a realistic 3D Circular Glass Orb look (used for Header Bell/Search buttons,
 * Profile Back/Menu buttons, and Bottom Nav inactive orbs).
 */
fun Modifier.plaspam3DGlassOrb(
    elevation: Dp = 5.dp,
    isActive: Boolean = false,
    tint: Color? = null
): Modifier {
    return this
        .shadow(
            elevation = elevation,
            shape = CircleShape,
            ambientColor = if (isActive) Color(0x445145E5) else Color(0x2464748B),
            spotColor = if (isActive) Color(0x447C3AED) else Color(0x245145E5)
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
                            Color(0xFFFFFFFF),
                            tint
                        )
                    )
                }
                else -> {
                    PlaspamGlassTokens.PearlOrbBrush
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
                style = Stroke(width = 1.6.dp.toPx())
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
                PlaspamGlassTokens.PearlOrbBorderBrush
            },
            shape = CircleShape
        )
}

/**
 * Applies a realistic 3D Glossy Pill treatment with upper-edge specular reflection
 * (used for active Profile Tabs, "Edit Pwofil" button, and primary CTA pills).
 */
fun Modifier.plaspam3DGlossyPill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 6.dp,
    gradient: Brush = PlaspamGlassTokens.BrandVioletGradient,
    shadowColor: Color = Color(0x445145E5)
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = shadowColor,
            spotColor = shadowColor
        )
        .clip(shape)
        .background(brush = gradient, shape = shape)
        .drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            // Top half glossy glass reflection sheen
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.42f),
                        Color.White.copy(alpha = 0.08f),
                        Color.Transparent
                    ),
                    startY = 0f,
                    endY = size.height * 0.58f
                ),
                topLeft = Offset(size.width * 0.04f, size.height * 0.05f),
                size = Size(size.width * 0.92f, size.height * 0.48f),
                cornerRadius = CornerRadius(cornerRadius.toPx(), cornerRadius.toPx())
            )
        }
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color.White.copy(alpha = 0.65f),
                    Color.White.copy(alpha = 0.18f)
                )
            ),
            shape = shape
        )
}

/**
 * Applies a 3D Frosted White Glass Pill treatment for secondary/inactive tabs and chips.
 */
fun Modifier.plaspam3DFrostedWhitePill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 3.dp
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0x1F5145E5),
            spotColor = Color(0x1F5145E5)
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFF1F5FB)
                )
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFD8E2F2)
                )
            ),
            shape = shape
        )
}

/**
 * Renders the signature Plaspam 3D-inspired brand wordmark:
 * "Plas" in deep obsidian (#111827) + "pam" in electric indigo-violet gradient (#5145E5 -> #7C3AED).
 */
@Composable
fun PlaspamBrandWordmark(
    fontSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = buildAnnotatedString {
                withStyle(
                    SpanStyle(
                        color = PlaspamGlassTokens.TextPrimary,
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("Plas")
                }
                withStyle(
                    SpanStyle(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                PlaspamGlassTokens.PrimaryIndigo,
                                PlaspamGlassTokens.SecondaryViolet
                            )
                        ),
                        fontWeight = FontWeight.ExtraBold
                    )
                ) {
                    append("pam")
                }
            },
            fontSize = fontSize,
            letterSpacing = (-0.6).sp
        )
    }
}
