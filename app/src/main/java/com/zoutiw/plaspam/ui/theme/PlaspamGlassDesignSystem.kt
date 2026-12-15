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
import androidx.compose.ui.composed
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
 * Adapts seamlessly between White-Background (#FFFFFF) 3D Glassmorphism
 * and Deep OLED Black (#000000 / #0B1120) high-contrast dark surfaces.
 */
object PlaspamGlassTokens {
    val LightPrimaryWhite = Color(0xFFFFFFFF)
    val LightSecondaryPearl = Color(0xFFF8FAFC)
    val LightSubtleIceSurface = Color(0xFFF4F7FB)
    val LightTextPrimary = Color(0xFF111827)
    val LightTextSecondary = Color(0xFF64748B)
    val LightCoolBorder = Color(0xFFE2E8F0)

    val DarkOledBlack = Color(0xFF000000)
    val DarkOledSurface = Color(0xFF0B1120)
    val DarkSecondarySlate = Color(0xFF0F172A)
    val DarkSubtleSurface = Color(0xFF131D31)
    val DarkTextPrimary = Color(0xFFF8FAFC)
    val DarkTextSecondary = Color(0xFF94A3B8)
    val DarkCoolBorder = Color(0xFF1E293B)

    val PrimaryWhite: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkOledSurface else LightPrimaryWhite

    val PrimaryBackground: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkOledBlack else LightPrimaryWhite

    val SecondaryPearl: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSecondarySlate else LightSecondaryPearl

    val SecondaryBackground: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSecondarySlate else LightSecondaryPearl

    val SubtleIceSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSubtleSurface else LightSubtleIceSurface

    val SubtleSurface: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkSubtleSurface else LightSubtleIceSurface

    val PrimaryIndigo: Color
        @Composable get() = if (LocalIsDarkTheme.current) Color(0xFF818CF8) else Color(0xFF5145E5)

    val SecondaryViolet: Color
        @Composable get() = if (LocalIsDarkTheme.current) Color(0xFFA78BFA) else Color(0xFF7C3AED)

    val HighlightPink = Color(0xFFFF2D95)

    val TextPrimary: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkTextPrimary else LightTextPrimary

    val TextSecondary: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkTextSecondary else LightTextSecondary

    val CoolBorder: Color
        @Composable get() = if (LocalIsDarkTheme.current) DarkCoolBorder else LightCoolBorder

    val SpecularRimLight: Color
        @Composable get() = if (LocalIsDarkTheme.current) Color(0x33FFFFFF) else Color(0xFFFFFFFF)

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

    val PearlOrbBrush: Brush
        @Composable get() = if (LocalIsDarkTheme.current) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF1E293B),
                    Color(0xFF131D31),
                    Color(0xFF0B1120)
                ),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFF4F7FB),
                    Color(0xFFE9EFF8)
                ),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        }

    val PearlOrbBorderBrush: Brush
        @Composable get() = if (LocalIsDarkTheme.current) {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFF334155),
                    Color(0xFF1E293B),
                    Color(0xFF312E81)
                ),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        } else {
            Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFFFFFF),
                    Color(0xFFD8E2F2),
                    Color(0xFFC7D2FE)
                ),
                start = Offset(0f, 0f),
                end = Offset(120f, 120f)
            )
        }
}

/**
 * Applies a realistic 3D Glass Card surface that adapts between white pearl glass
 * and Deep OLED dark glass with crisp low-glare borders.
 */
fun Modifier.plaspamWhiteGlassCard(
    cornerRadius: Dp = 22.dp,
    elevation: Dp = 6.dp,
    surfaceColor: Color? = null,
    secondaryColor: Color? = null
): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val resolvedSurface = surfaceColor ?: if (isDark) PlaspamGlassTokens.DarkOledSurface else PlaspamGlassTokens.LightPrimaryWhite
    val resolvedSecondary = secondaryColor ?: if (isDark) PlaspamGlassTokens.DarkSecondarySlate else PlaspamGlassTokens.LightSecondaryPearl
    val shape = RoundedCornerShape(cornerRadius)
    val borderColors = if (isDark) {
        listOf(
            Color(0xFF334155),
            Color(0xFF1E293B),
            Color(0xFF0F172A)
        )
    } else {
        listOf(
            Color(0xFFFFFFFF),
            Color(0xFFE2E8F0),
            Color(0xFFD8E2F2)
        )
    }
    this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
            spotColor = PlaspamGlassTokens.SoftIndigoShadow
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(
                colors = listOf(resolvedSurface, resolvedSecondary)
            ),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(colors = borderColors),
            shape = shape
        )
}

/**
 * Applies a realistic 3D Circular Glass Orb look that adapts to Deep OLED dark mode.
 */
fun Modifier.plaspam3DGlassOrb(
    elevation: Dp = 5.dp,
    isActive: Boolean = false,
    tint: Color? = null
): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val bgBrush = when {
        isActive && isDark -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF312E81),
                Color(0xFF1E1B4B),
                Color(0xFF4C1D95)
            )
        )
        isActive -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFEEF2FF),
                Color(0xFFE0E7FF),
                Color(0xFFF3E8FF)
            )
        )
        tint != null && isDark -> Brush.linearGradient(
            colors = listOf(
                Color(0xFF1E293B),
                tint.copy(alpha = 0.28f)
            )
        )
        tint != null -> Brush.linearGradient(
            colors = listOf(
                Color(0xFFFFFFFF),
                tint
            )
        )
        else -> PlaspamGlassTokens.PearlOrbBrush
    }
    val borderBrush = if (isActive) {
        Brush.linearGradient(
            colors = listOf(
                Color(0xFF818CF8),
                Color(0xFF7C3AED),
                Color(0xFFEC4899)
            )
        )
    } else {
        PlaspamGlassTokens.PearlOrbBorderBrush
    }
    val highlightAlpha = if (isDark) 0.18f else 0.85f
    this
        .shadow(
            elevation = elevation,
            shape = CircleShape,
            ambientColor = if (isActive) Color(0x445145E5) else Color(0x2464748B),
            spotColor = if (isActive) Color(0x447C3AED) else Color(0x245145E5)
        )
        .clip(CircleShape)
        .background(brush = bgBrush, shape = CircleShape)
        .drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            drawArc(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = highlightAlpha),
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
            brush = borderBrush,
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
 * Applies a 3D Frosted Glass Pill treatment for secondary/inactive tabs and chips,
 * adapting seamlessly to OLED dark mode.
 */
fun Modifier.plaspam3DFrostedWhitePill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 3.dp
): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgColors = if (isDark) {
        listOf(Color(0xFF131D31), Color(0xFF0B1120))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFF1F5FB))
    }
    val borderColors = if (isDark) {
        listOf(Color(0xFF334155), Color(0xFF1E293B))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFD8E2F2))
    }
    this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = Color(0x1F5145E5),
            spotColor = Color(0x1F5145E5)
        )
        .clip(shape)
        .background(
            brush = Brush.verticalGradient(colors = bgColors),
            shape = shape
        )
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(colors = borderColors),
            shape = shape
        )
}

/**
 * Renders the signature Plaspam 3D-inspired brand wordmark:
 * Adapts "Plas" to high-contrast light/dark ink and "pam" to vibrant electric indigo-violet.
 */
@Composable
fun PlaspamBrandWordmark(
    fontSize: TextUnit = 22.sp,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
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
                            colors = if (isDark) {
                                listOf(Color(0xFF818CF8), Color(0xFFA78BFA))
                            } else {
                                listOf(Color(0xFF5145E5), Color(0xFF7C3AED))
                            }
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
