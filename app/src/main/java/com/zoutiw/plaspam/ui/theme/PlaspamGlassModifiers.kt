package com.zoutiw.plaspam.ui.theme

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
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
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.R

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
        listOf(Color(0xFF3B4C66), Color(0xFF283548), Color(0xFF162135))
    } else {
        listOf(Color(0xFFFFFFFF), Color(0xFFE2E8F0), Color(0xFFD8E2F2))
    }
    this
        .shadow(
            elevation = elevation,
            shape = shape,
            ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
            spotColor = PlaspamGlassTokens.SoftIndigoShadow
        )
        .clip(shape)
        .background(brush = Brush.verticalGradient(colors = listOf(resolvedSurface, resolvedSecondary)), shape = shape)
        .border(width = 1.dp, brush = Brush.verticalGradient(colors = borderColors), shape = shape)
}

fun Modifier.plaspam3DGlassOrb(
    elevation: Dp = 5.dp,
    isActive: Boolean = false,
    tint: Color? = null
): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val bgBrush = when {
        isActive && isDark -> Brush.linearGradient(colors = listOf(Color(0xFF312E81), Color(0xFF1E1B4B), Color(0xFF4C1D95)))
        isActive -> Brush.linearGradient(colors = listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF), Color(0xFFF3E8FF)))
        tint != null && isDark -> Brush.linearGradient(colors = listOf(Color(0xFF1E293B), tint.copy(alpha = 0.28f)))
        tint != null -> Brush.linearGradient(colors = listOf(Color(0xFFFFFFFF), tint))
        else -> PlaspamGlassTokens.PearlOrbBrush
    }
    val borderBrush = if (isActive) {
        Brush.linearGradient(colors = listOf(Color(0xFF818CF8), Color(0xFF7C3AED), Color(0xFFEC4899)))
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
                brush = Brush.verticalGradient(colors = listOf(Color.White.copy(alpha = highlightAlpha), Color.Transparent)),
                startAngle = 195f,
                sweepAngle = 150f,
                useCenter = false,
                topLeft = Offset(size.width * 0.08f, size.height * 0.06f),
                size = Size(size.width * 0.84f, size.height * 0.55f),
                style = Stroke(width = 1.6.dp.toPx())
            )
        }
        .border(width = if (isActive) 1.5.dp else 1.dp, brush = borderBrush, shape = CircleShape)
}

fun Modifier.plaspam3DGlossyPill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 6.dp,
    gradient: Brush = PlaspamGlassTokens.BrandVioletGradient,
    shadowColor: Color = Color(0x445145E5)
): Modifier {
    val shape = RoundedCornerShape(cornerRadius)
    return this
        .shadow(elevation = elevation, shape = shape, ambientColor = shadowColor, spotColor = shadowColor)
        .clip(shape)
        .background(brush = gradient, shape = shape)
        .drawWithContent {
            drawContent()
            if (size.width <= 1f || size.height <= 1f) return@drawWithContent
            drawRoundRect(
                brush = Brush.verticalGradient(
                    colors = listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.08f), Color.Transparent),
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
            brush = Brush.verticalGradient(colors = listOf(Color.White.copy(alpha = 0.65f), Color.White.copy(alpha = 0.18f))),
            shape = shape
        )
}

fun Modifier.plaspam3DFrostedWhitePill(
    cornerRadius: Dp = 50.dp,
    elevation: Dp = 3.dp
): Modifier = composed {
    val isDark = LocalIsDarkTheme.current
    val shape = RoundedCornerShape(cornerRadius)
    val bgColors = if (isDark) listOf(Color(0xFF162135), Color(0xFF0E1626)) else listOf(Color(0xFFFFFFFF), Color(0xFFF1F5FB))
    val borderColors = if (isDark) listOf(Color(0xFF425470), Color(0xFF283548)) else listOf(Color(0xFFFFFFFF), Color(0xFFD8E2F2))
    this
        .shadow(elevation = elevation, shape = shape, ambientColor = Color(0x1F0055F0), spotColor = Color(0x1F0055F0))
        .clip(shape)
        .background(brush = Brush.verticalGradient(colors = bgColors), shape = shape)
        .border(width = 1.dp, brush = Brush.verticalGradient(colors = borderColors), shape = shape)
}

@Composable
fun PlaspamLogoMark(
    size: Dp = 36.dp,
    modifier: Modifier = Modifier,
    withNeutralBadge: Boolean = false,
    contentDescription: String? = "PLASPAM"
) {
    val isDark = LocalIsDarkTheme.current
    if (withNeutralBadge) {
        val corner = (size * 0.28f).coerceAtLeast(10.dp)
        val badgeBg = if (isDark) Color(0xFF0E1626) else Color(0xFFFFFFFF)
        val badgeBorder = if (isDark) Color(0xFF283548) else Color(0xFFE2E8F0)
        Box(
            modifier = modifier
                .size(size)
                .shadow(
                    elevation = 6.dp,
                    shape = RoundedCornerShape(corner),
                    ambientColor = PlaspamBrandBlue.copy(alpha = if (isDark) 0.25f else 0.14f),
                    spotColor = PlaspamBrandBlue.copy(alpha = if (isDark) 0.25f else 0.14f)
                )
                .clip(RoundedCornerShape(corner))
                .background(badgeBg)
                .border(1.dp, badgeBorder, RoundedCornerShape(corner))
                .padding(size * 0.14f),
            contentAlignment = Alignment.Center
        ) {
            Image(
                painter = painterResource(id = R.drawable.plaspam_logo_mark),
                contentDescription = contentDescription,
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * 0.72f)
            )
        }
    } else {
        Image(
            painter = painterResource(id = R.drawable.plaspam_logo_mark),
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
    }
}

@Composable
fun PlaspamBrandWordmark(
    fontSize: TextUnit = 22.sp,
    showLogoMark: Boolean = true,
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val brandBlue = if (isDark) PlaspamBrandBlueBright else PlaspamBrandBlue
    val iconSize = (fontSize.value * 1.18f).dp.coerceIn(20.dp, 36.dp)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        if (showLogoMark) {
            PlaspamLogoMark(size = iconSize, contentDescription = null)
        }
        Text(
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = PlaspamGlassTokens.TextPrimary, fontWeight = FontWeight.ExtraBold)) {
                    append("Plas")
                }
                withStyle(SpanStyle(color = brandBlue, fontWeight = FontWeight.ExtraBold)) {
                    append("pam")
                }
            },
            fontSize = fontSize,
            letterSpacing = (-0.5).sp
        )
    }
}
