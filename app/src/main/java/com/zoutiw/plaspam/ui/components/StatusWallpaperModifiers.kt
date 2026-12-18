package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.unit.dp

/**
 * Renders the Status Background according to [StatusGradientPreset.bgType]:
 * - [StatusBackgroundType.DOODLE_WALLPAPER]: Rich gradient + 13 custom vector motifs in a seamless repeating grid.
 * - [StatusBackgroundType.SIMPLE_SOLID]: Clean, uniform solid color background without seamless doodle pattern.
 * - [StatusBackgroundType.MULTICOLOR_SOFT_LIGHT]: Multicolor gradient with continuous, silky-smooth animated soft light halos.
 */
fun Modifier.statusDoodleWallpaper(
    preset: StatusGradientPreset
): Modifier = composed {
    val isAnimatedLight = preset.bgType == StatusBackgroundType.MULTICOLOR_SOFT_LIGHT
    val patternEntrance = remember(preset.id) { Animatable(0f) }
    LaunchedEffect(preset.id) {
        patternEntrance.snapTo(0f)
        patternEntrance.animateTo(
            targetValue = 1f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioLowBouncy,
                stiffness = Spring.StiffnessMediumLow
            )
        )
    }
    val entranceFactor = patternEntrance.value.coerceIn(0f, 1.12f)
    val entranceAlpha = patternEntrance.value.coerceIn(0f, 1f)

    val infiniteTransition = rememberInfiniteTransition(label = "status_soft_light")
    val lightPhase1 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isAnimatedLight) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light_phase_1"
    )
    val lightPhase2 by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = if (isAnimatedLight) 1f else 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "light_phase_2"
    )

    this.drawWithCache {
        val cellSizePx = 44.dp.toPx()
        val iconRadiusPx = 12.dp.toPx()
        val strokePx = 1.55.dp.toPx()
        val strokeStyle = Stroke(
            width = strokePx,
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val miniStrokeStyle = Stroke(
            width = 1.25.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val reusablePath = Path()
        val bgBrush = Brush.linearGradient(preset.colors)
        val patternColor = preset.doodleColor

        onDrawBehind {
            when (preset.bgType) {
                StatusBackgroundType.SIMPLE_SOLID -> {
                    drawRect(color = preset.colors.first())
                    val settleAlpha = ((1f - entranceAlpha) * 0.22f).coerceIn(0f, 0.22f)
                    if (settleAlpha > 0.005f) {
                        val bloomRadius = (size.maxDimension * (0.45f + 0.55f * entranceFactor)).coerceAtLeast(1f)
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    preset.accentColor.copy(alpha = settleAlpha),
                                    Color.Transparent
                                ),
                                center = Offset(size.width * 0.5f, size.height * 0.5f),
                                radius = bloomRadius
                            ),
                            radius = bloomRadius,
                            center = Offset(size.width * 0.5f, size.height * 0.5f)
                        )
                    }
                }

                StatusBackgroundType.MULTICOLOR_SOFT_LIGHT -> {
                    drawRect(brush = bgBrush)

                    val maxDim = size.maxDimension.coerceAtLeast(1f)
                    val minDim = size.minDimension.coerceAtLeast(1f)
                    val haloScale = 0.72f + 0.28f * entranceFactor

                    val center1 = Offset(
                        x = size.width * (0.16f + 0.68f * lightPhase1),
                        y = size.height * (0.20f + 0.32f * lightPhase2)
                    )
                    val radius1 = (maxDim * (0.58f + 0.14f * lightPhase1) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                preset.accentColor.copy(alpha = 0.45f * entranceAlpha),
                                preset.accentColor.copy(alpha = 0.16f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center1,
                            radius = radius1
                        ),
                        radius = radius1,
                        center = center1
                    )

                    val center2 = Offset(
                        x = size.width * (0.84f - 0.64f * lightPhase2),
                        y = size.height * (0.80f - 0.34f * lightPhase1)
                    )
                    val radius2 = (maxDim * (0.55f + 0.15f * lightPhase2) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                preset.secondaryGlowColor.copy(alpha = 0.42f * entranceAlpha),
                                preset.secondaryGlowColor.copy(alpha = 0.14f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center2,
                            radius = radius2
                        ),
                        radius = radius2,
                        center = center2
                    )

                    val center3 = Offset(
                        x = size.width * (0.38f + 0.24f * lightPhase2),
                        y = size.height * (0.42f + 0.18f * lightPhase1)
                    )
                    val radius3 = (minDim * (0.52f + 0.18f * lightPhase1) * haloScale).coerceAtLeast(1f)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color.White.copy(alpha = (0.20f + 0.08f * lightPhase1) * entranceAlpha),
                                Color.White.copy(alpha = 0.05f * entranceAlpha),
                                Color.Transparent
                            ),
                            center = center3,
                            radius = radius3
                        ),
                        radius = radius3,
                        center = center3
                    )
                }

                StatusBackgroundType.DOODLE_WALLPAPER -> {
                    drawRect(brush = bgBrush)

                    val motifScale = (0.68f + 0.32f * entranceFactor).coerceAtLeast(0.1f)
                    val animatedPatternColor = patternColor.copy(
                        alpha = (patternColor.alpha * entranceAlpha).coerceIn(0f, 1f)
                    )

                    drawCircle(
                        color = preset.accentColor.copy(alpha = 0.14f * entranceAlpha),
                        radius = size.minDimension * 0.46f * motifScale,
                        center = Offset(size.width * 0.85f, size.height * 0.2f)
                    )
                    drawCircle(
                        color = Color.White.copy(alpha = 0.06f * entranceAlpha),
                        radius = size.minDimension * 0.36f * motifScale,
                        center = Offset(size.width * 0.15f, size.height * 0.85f)
                    )

                    val cols = (size.width / cellSizePx).toInt() + 2
                    val rows = (size.height / cellSizePx).toInt() + 2

                    for (row in 0 until rows) {
                        val rowOffsetX = if (row % 2 == 1) cellSizePx * 0.48f else 0f
                        for (col in 0 until cols) {
                            val seed = (row * 13 + col * 19 + preset.id * 7) and 0x7FFFFFFF
                            val jitterX = (((seed % 5) - 2) * 0.03f) * cellSizePx
                            val jitterY = ((((seed / 5) % 5) - 2) * 0.03f) * cellSizePx

                            val cx = col * cellSizePx + rowOffsetX + cellSizePx * 0.36f + jitterX
                            val cy = row * cellSizePx + cellSizePx * 0.36f + jitterY
                            if (cx - iconRadiusPx * 2f > size.width || cy - iconRadiusPx * 2f > size.height) continue

                            val motifType = (row * 5 + col + preset.id) % 13
                            val baseAngleDeg = when (seed % 8) {
                                0 -> -18f
                                1 -> 14f
                                2 -> -11f
                                3 -> 16f
                                4 -> -7f
                                5 -> 11f
                                6 -> -14f
                                else -> 8f
                            }
                            val angleDeg = baseAngleDeg * (0.45f + 0.55f * entranceFactor)

                            withTransform({
                                rotate(degrees = angleDeg, pivot = Offset(cx, cy))
                            }) {
                                drawStatusDoodleMotif(
                                    motifType = motifType,
                                    cx = cx,
                                    cy = cy,
                                    r = iconRadiusPx * motifScale,
                                    color = animatedPatternColor,
                                    stroke = strokeStyle,
                                    path = reusablePath
                                )
                            }

                            val ax = cx + cellSizePx * 0.48f
                            val ay = cy + cellSizePx * 0.46f
                            if (ax < size.width && ay < size.height) {
                                val accentR = iconRadiusPx * 0.22f * motifScale
                                val microColor = animatedPatternColor.copy(
                                    alpha = (animatedPatternColor.alpha * 0.88f).coerceAtMost(1f)
                                )
                                when ((row + col + preset.id) % 3) {
                                    0 -> {
                                        drawCircle(
                                            color = microColor,
                                            radius = accentR,
                                            center = Offset(ax, ay),
                                            style = miniStrokeStyle
                                        )
                                    }
                                    1 -> {
                                        drawLine(
                                            color = microColor,
                                            start = Offset(ax - accentR, ay),
                                            end = Offset(ax + accentR, ay),
                                            strokeWidth = miniStrokeStyle.width,
                                            cap = StrokeCap.Round
                                        )
                                        drawLine(
                                            color = microColor,
                                            start = Offset(ax, ay - accentR),
                                            end = Offset(ax, ay + accentR),
                                            strokeWidth = miniStrokeStyle.width,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                    else -> {
                                        drawCircle(
                                            color = microColor,
                                            radius = accentR * 0.58f,
                                            center = Offset(ax, ay)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
