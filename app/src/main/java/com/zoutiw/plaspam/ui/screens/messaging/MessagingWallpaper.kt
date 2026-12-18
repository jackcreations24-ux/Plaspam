package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

/**
 * Seamless Vector Doodle Pattern Wallpaper (WhatsApp/Telegram style) rendered via [Modifier.drawWithCache].
 * Draws 10 fine-line motifs (speech bubble, paper plane, musical note, heart, camera, microphone,
 * star, smiley, graduation cap, and education open book) with balanced spacing, natural rotation,
 * and enhanced vector size & visibility across both Light and Dark themes.
 */
internal fun Modifier.chatDoodleWallpaper(
    baseColor: Color,
    patternColor: Color,
    baseBrush: Brush? = null,
    showDoodles: Boolean = true,
    drawBase: Boolean = true
): Modifier = this.drawWithCache {
    val cellSizePx = 50.dp.toPx()
    val iconRadiusPx = 13.dp.toPx()
    val strokePx = 1.65.dp.toPx()
    val strokeStyle = Stroke(
        width = strokePx,
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val miniStrokeStyle = Stroke(
        width = 1.3.dp.toPx(),
        cap = StrokeCap.Round,
        join = StrokeJoin.Round
    )
    val reusablePath = Path()

    onDrawBehind {
        if (drawBase) {
            if (baseBrush != null) {
                drawRect(brush = baseBrush)
            } else {
                drawRect(color = baseColor)
            }
        }

        if (!showDoodles) return@onDrawBehind

        val cols = (size.width / cellSizePx).toInt() + 2
        val rows = (size.height / cellSizePx).toInt() + 2

        for (row in 0 until rows) {
            val rowOffsetX = if (row % 2 == 1) cellSizePx * 0.5f else 0f
            for (col in 0 until cols) {
                val seed = (row * 11 + col * 17) and 0x7FFFFFFF
                val jitterX = (((seed % 5) - 2) * 0.035f) * cellSizePx
                val jitterY = ((((seed / 5) % 5) - 2) * 0.035f) * cellSizePx

                val cx = col * cellSizePx + rowOffsetX + cellSizePx * 0.38f + jitterX
                val cy = row * cellSizePx + cellSizePx * 0.38f + jitterY
                if (cx - iconRadiusPx * 2f > size.width || cy - iconRadiusPx * 2f > size.height) continue

                val motifType = (row * 3 + col) % 10
                val angleDeg = when (seed % 8) {
                    0 -> -20f
                    1 -> 15f
                    2 -> -12f
                    3 -> 18f
                    4 -> -8f
                    5 -> 12f
                    6 -> -15f
                    else -> 8f
                }

                withTransform({
                    rotate(degrees = angleDeg, pivot = Offset(cx, cy))
                }) {
                    drawChatDoodleMotif(
                        motifType = motifType,
                        cx = cx,
                        cy = cy,
                        r = iconRadiusPx,
                        color = patternColor,
                        stroke = strokeStyle,
                        path = reusablePath
                    )
                }

                val ax = cx + cellSizePx * 0.48f
                val ay = cy + cellSizePx * 0.46f
                if (ax < size.width && ay < size.height) {
                    val accentR = iconRadiusPx * 0.22f
                    when ((row + col) % 3) {
                        0 -> {
                            drawCircle(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                radius = accentR,
                                center = Offset(ax, ay),
                                style = miniStrokeStyle
                            )
                        }
                        1 -> {
                            drawLine(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                start = Offset(ax - accentR, ay),
                                end = Offset(ax + accentR, ay),
                                strokeWidth = miniStrokeStyle.width,
                                cap = StrokeCap.Round
                            )
                            drawLine(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                start = Offset(ax, ay - accentR),
                                end = Offset(ax, ay + accentR),
                                strokeWidth = miniStrokeStyle.width,
                                cap = StrokeCap.Round
                            )
                        }
                        else -> {
                            drawCircle(
                                color = patternColor.copy(alpha = patternColor.alpha * 0.85f),
                                radius = accentR * 0.55f,
                                center = Offset(ax, ay)
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun DrawScope.drawChatDoodleMotif(
    motifType: Int,
    cx: Float,
    cy: Float,
    r: Float,
    color: Color,
    stroke: Stroke,
    path: Path
) {
    when (motifType) {
        0 -> {
            path.reset()
            path.addRoundRect(
                androidx.compose.ui.geometry.RoundRect(
                    left = cx - r * 0.92f,
                    top = cy - r * 0.75f,
                    right = cx + r * 0.92f,
                    bottom = cy + r * 0.52f,
                    cornerRadius = CornerRadius(r * 0.42f, r * 0.42f)
                )
            )
            drawPath(path = path, color = color, style = stroke)
            path.reset()
            path.moveTo(cx - r * 0.45f, cy + r * 0.52f)
            path.lineTo(cx - r * 0.72f, cy + r * 0.85f)
            path.lineTo(cx - r * 0.12f, cy + r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.52f, cy - r * 0.25f),
                end = Offset(cx + r * 0.52f, cy - r * 0.25f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.52f, cy + r * 0.12f),
                end = Offset(cx + r * 0.20f, cy + r * 0.12f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        1 -> {
            path.reset()
            path.moveTo(cx - r * 0.92f, cy + r * 0.08f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.22f, cy + r * 0.86f)
            path.lineTo(cx - r * 0.14f, cy + r * 0.22f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx + r * 0.92f, cy - r * 0.78f),
                end = Offset(cx - r * 0.14f, cy + r * 0.22f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        2 -> {
            val noteR = r * 0.27f
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx - r * 0.44f, cy + r * 0.50f),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = noteR,
                center = Offset(cx + r * 0.36f, cy + r * 0.34f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.17f, cy + r * 0.50f)
            path.lineTo(cx - r * 0.17f, cy - r * 0.56f)
            path.lineTo(cx + r * 0.63f, cy - r * 0.74f)
            path.lineTo(cx + r * 0.63f, cy + r * 0.34f)
            drawPath(path = path, color = color, style = stroke)
            drawLine(
                color = color,
                start = Offset(cx - r * 0.17f, cy - r * 0.28f),
                end = Offset(cx + r * 0.63f, cy - r * 0.46f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        3 -> {
            path.reset()
            path.moveTo(cx, cy + r * 0.78f)
            path.cubicTo(
                cx - r * 1.12f, cy + r * 0.12f,
                cx - r * 0.96f, cy - r * 0.86f,
                cx, cy - r * 0.28f
            )
            path.cubicTo(
                cx + r * 0.96f, cy - r * 0.86f,
                cx + r * 1.12f, cy + r * 0.12f,
                cx, cy + r * 0.78f
            )
            drawPath(path = path, color = color, style = stroke)
        }
        4 -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.92f, cy - r * 0.52f),
                size = Size(r * 1.84f, r * 1.32f),
                cornerRadius = CornerRadius(r * 0.28f, r * 0.28f),
                style = stroke
            )
            path.reset()
            path.moveTo(cx - r * 0.42f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.26f, cy - r * 0.78f)
            path.lineTo(cx + r * 0.42f, cy - r * 0.52f)
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = r * 0.36f,
                center = Offset(cx, cy + r * 0.14f),
                style = stroke
            )
        }
        5 -> {
            drawRoundRect(
                color = color,
                topLeft = Offset(cx - r * 0.34f, cy - r * 0.84f),
                size = Size(r * 0.68f, r * 1.10f),
                cornerRadius = CornerRadius(r * 0.34f, r * 0.34f),
                style = stroke
            )
            drawArc(
                color = color,
                startAngle = 0f,
                sweepAngle = 180f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.62f, cy - r * 0.46f),
                size = Size(r * 1.24f, r * 1.04f),
                style = stroke
            )
            drawLine(
                color = color,
                start = Offset(cx, cy + r * 0.58f),
                end = Offset(cx, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.34f, cy + r * 0.88f),
                end = Offset(cx + r * 0.34f, cy + r * 0.88f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
        }
        6 -> {
            path.reset()
            path.moveTo(cx, cy - r * 0.88f)
            path.quadraticTo(cx, cy, cx + r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy + r * 0.88f)
            path.quadraticTo(cx, cy, cx - r * 0.88f, cy)
            path.quadraticTo(cx, cy, cx, cy - r * 0.88f)
            path.close()
            drawPath(path = path, color = color, style = stroke)
            drawCircle(
                color = color,
                radius = stroke.width * 0.8f,
                center = Offset(cx + r * 0.58f, cy - r * 0.58f)
            )
        }
        7 -> {
            drawCircle(
                color = color,
                radius = r * 0.86f,
                center = Offset(cx, cy),
                style = stroke
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx - r * 0.30f, cy - r * 0.20f)
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.85f,
                center = Offset(cx + r * 0.30f, cy - r * 0.20f)
            )
            drawArc(
                color = color,
                startAngle = 25f,
                sweepAngle = 130f,
                useCenter = false,
                topLeft = Offset(cx - r * 0.46f, cy - r * 0.24f),
                size = Size(r * 0.92f, r * 0.70f),
                style = stroke
            )
        }
        8 -> {
            path.reset()
            path.moveTo(cx, cy - r * 0.72f)
            path.lineTo(cx + r * 0.96f, cy - r * 0.18f)
            path.lineTo(cx, cy + r * 0.34f)
            path.lineTo(cx - r * 0.96f, cy - r * 0.18f)
            path.close()
            drawPath(path = path, color = color, style = stroke)

            path.reset()
            path.moveTo(cx - r * 0.54f, cy + r * 0.06f)
            path.lineTo(cx - r * 0.54f, cy + r * 0.52f)
            path.quadraticTo(cx, cy + r * 0.84f, cx + r * 0.54f, cy + r * 0.52f)
            path.lineTo(cx + r * 0.54f, cy + r * 0.06f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx + r * 0.78f, cy - r * 0.08f),
                end = Offset(cx + r * 0.78f, cy + r * 0.58f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawCircle(
                color = color,
                radius = stroke.width * 0.9f,
                center = Offset(cx + r * 0.78f, cy + r * 0.64f)
            )
        }
        else -> {
            path.reset()
            path.moveTo(cx, cy - r * 0.56f)
            path.quadraticTo(cx - r * 0.48f, cy - r * 0.74f, cx - r * 0.92f, cy - r * 0.52f)
            path.lineTo(cx - r * 0.92f, cy + r * 0.58f)
            path.quadraticTo(cx - r * 0.48f, cy + r * 0.38f, cx, cy + r * 0.60f)
            path.quadraticTo(cx + r * 0.48f, cy + r * 0.38f, cx + r * 0.92f, cy + r * 0.58f)
            path.lineTo(cx + r * 0.92f, cy - r * 0.52f)
            path.quadraticTo(cx + r * 0.48f, cy - r * 0.74f, cx, cy - r * 0.56f)
            drawPath(path = path, color = color, style = stroke)

            drawLine(
                color = color,
                start = Offset(cx, cy - r * 0.56f),
                end = Offset(cx, cy + r * 0.60f),
                strokeWidth = stroke.width,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.68f, cy - r * 0.16f),
                end = Offset(cx - r * 0.24f, cy - r * 0.08f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx - r * 0.68f, cy + r * 0.14f),
                end = Offset(cx - r * 0.24f, cy + r * 0.22f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx + r * 0.24f, cy - r * 0.08f),
                end = Offset(cx + r * 0.68f, cy - r * 0.16f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
            drawLine(
                color = color,
                start = Offset(cx + r * 0.24f, cy + r * 0.22f),
                end = Offset(cx + r * 0.68f, cy + r * 0.14f),
                strokeWidth = stroke.width * 0.85f,
                cap = StrokeCap.Round
            )
        }
    }
}

/**
 * Default chat-style profile cover background that matches Plaspam's chat doodle wallpaper
 * aesthetic and automatically adapts to the active Light or OLED Dark theme.
 */
@Composable
fun ProfileDefaultChatStyleCoverBackground(
    modifier: Modifier = Modifier
) {
    val isDark = LocalIsDarkTheme.current
    val activePreset = remember(isDark) {
        resolveChatBackgroundPreset("default", isDarkTheme = isDark)
    }

    Box(
        modifier = modifier
            .chatDoodleWallpaper(
                baseColor = activePreset.gradientColors.first(),
                patternColor = activePreset.doodleColor,
                baseBrush = activePreset.brush,
                showDoodles = true,
                drawBase = true
            )
            .drawBehind {
                // Subtle ambient glows matching private chat conversation depth
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(activePreset.ambientTopColor, Color.Transparent),
                        center = Offset(size.width * 0.18f, size.height * 0.25f),
                        radius = size.width * 0.65f
                    ),
                    center = Offset(size.width * 0.18f, size.height * 0.25f),
                    radius = size.width * 0.65f
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(activePreset.ambientBottomColor, Color.Transparent),
                        center = Offset(size.width * 0.84f, size.height * 0.78f),
                        radius = size.width * 0.6f
                    ),
                    center = Offset(size.width * 0.84f, size.height * 0.78f),
                    radius = size.width * 0.6f
                )
            }
    )
}

