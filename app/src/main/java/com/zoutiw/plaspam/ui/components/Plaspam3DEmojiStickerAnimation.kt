package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.EmojiItem
import kotlin.math.cos
import kotlin.math.sin

// ============================================================================
// EXPRESSION-MATCHED 60FPS ANIMATED 3D STICKER ENGINE (FOR SINGLE EMOJI MESSAGES)
// When a user sends a single 3D emoji with no text, it renders as a large 96.dp
// frameless sticker with a rich Lottie-style motion + particle animation matching
// its exact facial expression or object category!
// ============================================================================

enum class EmojiAnimationArchetype {
    HEART_LOVE,       // Rhythmic lub-dub heartbeat + floating mini hearts & pink aura
    LAUGH_JOY,        // Bouncing laugh + playful head tilt & golden joy sparks
    SAD_TEARS,        // Gentle shiver + falling glowing teardrops
    ANGRY_FIRE,       // Rapid fiery shake + rising flame embers
    LUXURY_SPARKLE,   // Weightless levitation + rotating 4-point diamond prism sparkles
    GESTURE_PARTY     // Expressive wave/clap swing + celebratory confetti stars
}

fun resolveEmojiAnimationArchetype(
    filePathOrId: String,
    name: String = ""
): EmojiAnimationArchetype {
    val key = "$filePathOrId $name".lowercase()
    return when {
        key.contains("heart") || key.contains("love") || key.contains("kiss") ||
            key.contains("rose") || key.contains("lips") || key.contains("hug") ||
            key.contains("bunny") || key.contains("teddy") || key.contains("penguin") ||
            key.contains("kitty") || key.contains("panda") -> EmojiAnimationArchetype.HEART_LOVE

        key.contains("cry") || key.contains("sad") || key.contains("plead") ||
            key.contains("broken") -> EmojiAnimationArchetype.SAD_TEARS

        key.contains("angry") || key.contains("fire") || key.contains("flame") ->
            EmojiAnimationArchetype.ANGRY_FIRE

        key.contains("diamond") || key.contains("crystal") || key.contains("crown") ||
            key.contains("ring") || key.contains("butterfly") || key.contains("angel") ||
            key.contains("bow") || key.contains("handbag") || key.contains("car") ||
            key.contains("blossom") || key.contains("clover") -> EmojiAnimationArchetype.LUXURY_SPARKLE

        key.contains("laugh") || key.contains("smile") || key.contains("wink") ||
            key.contains("yummy") || key.contains("cool") || key.contains("star_struck") ||
            key.contains("blush") || key.contains("crazy") || key.contains("think") ||
            key.contains("shush") || key.contains("grimac") || key.contains("unamused") ->
            EmojiAnimationArchetype.LAUGH_JOY

        else -> EmojiAnimationArchetype.GESTURE_PARTY
    }
}

@Composable
fun Animated3DEmojiSticker(
    emojiItem: EmojiItem,
    stickerSize: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    Animated3DEmojiSticker(
        filePath = emojiItem.filePath,
        contentDescription = emojiItem.name,
        size = stickerSize,
        modifier = modifier
    )
}

@Composable
fun Animated3DEmojiSticker(
    filePath: String,
    contentDescription: String,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val archetype = remember(filePath, contentDescription) {
        resolveEmojiAnimationArchetype(filePath, contentDescription)
    }
    val infiniteTransition = rememberInfiniteTransition(label = "3d_emoji_sticker_anim")

    // 1. Primary Scale (lub-dub heartbeat for LOVE, bouncy squash for LAUGH, breathing for LUXURY)
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = when (archetype) {
            EmojiAnimationArchetype.HEART_LOVE -> infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1250
                    1.00f at 0 using FastOutSlowInEasing
                    1.18f at 220 using FastOutSlowInEasing
                    0.97f at 420 using FastOutSlowInEasing
                    1.13f at 640 using FastOutSlowInEasing
                    1.00f at 1050 using FastOutSlowInEasing
                    1.00f at 1250
                },
                repeatMode = RepeatMode.Restart
            )
            EmojiAnimationArchetype.LAUGH_JOY -> infiniteRepeatable(
                animation = tween(460, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
            EmojiAnimationArchetype.ANGRY_FIRE -> infiniteRepeatable(
                animation = tween(320, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
            else -> infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        },
        label = "sticker_scale"
    )

    // 2. Rotation / Tilt (waving/clapping swing, laughing tilt, angry shake)
    val rotationZ by infiniteTransition.animateFloat(
        initialValue = when (archetype) {
            EmojiAnimationArchetype.LAUGH_JOY -> -8f
            EmojiAnimationArchetype.GESTURE_PARTY -> -11f
            EmojiAnimationArchetype.ANGRY_FIRE -> -6f
            EmojiAnimationArchetype.SAD_TEARS -> -3f
            else -> -4f
        },
        targetValue = when (archetype) {
            EmojiAnimationArchetype.LAUGH_JOY -> 8f
            EmojiAnimationArchetype.GESTURE_PARTY -> 11f
            EmojiAnimationArchetype.ANGRY_FIRE -> 6f
            EmojiAnimationArchetype.SAD_TEARS -> 3f
            else -> 4f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (archetype) {
                    EmojiAnimationArchetype.ANGRY_FIRE -> 180
                    EmojiAnimationArchetype.LAUGH_JOY -> 380
                    EmojiAnimationArchetype.GESTURE_PARTY -> 520
                    else -> 1300
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sticker_rotation"
    )

    // 3. Vertical Bobbing / Levitation
    val bobOffsetDp by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (archetype == EmojiAnimationArchetype.LAUGH_JOY) 360 else 950,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sticker_bob"
    )

    // 4. Continuous 0..1 phase for Lottie-style expressive particles around the 3D sticker
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    Box(
        modifier = modifier.size(size + 22.dp),
        contentAlignment = Alignment.Center
    ) {
        // Lottie-style expressive particle layer behind & around the 3D object
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = this.size.minDimension * 0.40f

            when (archetype) {
                EmojiAnimationArchetype.HEART_LOVE -> {
                    // Soft pulsing pink aura + 4 rising mini hearts
                    drawCircle(
                        color = Color(0xFFFF2E93).copy(alpha = 0.14f * (1f - particlePhase * 0.5f)),
                        radius = baseR * (0.85f + particlePhase * 0.35f),
                        center = Offset(cx, cy)
                    )
                    val angles = listOf(-45f, 35f, -135f, 140f)
                    angles.forEachIndexed { idx, deg ->
                        val p = (particlePhase + idx * 0.25f) % 1f
                        val rad = Math.toRadians(deg.toDouble())
                        val dist = baseR * (0.65f + p * 0.45f)
                        val px = cx + (cos(rad) * dist).toFloat()
                        val py = cy + (sin(rad) * dist).toFloat() - (p * 18f)
                        drawCircle(
                            color = Color(0xFFFF4D8D).copy(alpha = (1f - p) * 0.85f),
                            radius = 4.5.dp.toPx() * (1f - p * 0.3f),
                            center = Offset(px, py)
                        )
                    }
                }

                EmojiAnimationArchetype.LAUGH_JOY,
                EmojiAnimationArchetype.GESTURE_PARTY -> {
                    // Celebratory golden & cyan burst sparkles
                    val colors = listOf(Color(0xFFFFD700), Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFF69F0AE))
                    for (i in 0 until 6) {
                        val p = (particlePhase + i * 0.16f) % 1f
                        val angle = Math.toRadians((i * 60.0) + p * 25.0)
                        val dist = baseR * (0.72f + p * 0.38f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = cy + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = (1f - p) * 0.9f),
                            radius = 3.8.dp.toPx() * (1f - p * 0.4f),
                            center = Offset(sx, sy)
                        )
                    }
                }

                EmojiAnimationArchetype.LUXURY_SPARKLE -> {
                    // Four-point diamond prism sparkles around the crystal/crown/butterfly
                    val offsets = listOf(
                        Offset(-baseR * 0.78f, -baseR * 0.62f),
                        Offset(baseR * 0.82f, -baseR * 0.48f),
                        Offset(-baseR * 0.70f, baseR * 0.68f),
                        Offset(baseR * 0.75f, baseR * 0.60f)
                    )
                    offsets.forEachIndexed { idx, off ->
                        val p = kotlin.math.abs(((particlePhase * 2f + idx * 0.35f) % 2f) - 1f)
                        val starR = 7.dp.toPx() * p
                        val sx = cx + off.x
                        val sy = cy + off.y
                        val starPath = Path().apply {
                            moveTo(sx, sy - starR)
                            quadraticTo(sx, sy, sx + starR, sy)
                            quadraticTo(sx, sy, sx, sy + starR)
                            quadraticTo(sx, sy, sx - starR, sy)
                            quadraticTo(sx, sy, sx, sy - starR)
                            close()
                        }
                        drawPath(
                            path = starPath,
                            color = Color(0xFFE0F7FA).copy(alpha = p * 0.95f)
                        )
                    }
                }

                EmojiAnimationArchetype.SAD_TEARS -> {
                    // Falling glowing sky-blue teardrops
                    val xOffsets = listOf(-baseR * 0.48f, baseR * 0.48f)
                    xOffsets.forEachIndexed { idx, dx ->
                        val p = (particlePhase + idx * 0.5f) % 1f
                        val tx = cx + dx
                        val ty = cy + (p * baseR * 0.95f)
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = (1f - p) * 0.85f),
                            radius = 4.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                    }
                }

                EmojiAnimationArchetype.ANGRY_FIRE -> {
                    // Fiery orange-red glow + rising embers
                    drawCircle(
                        color = Color(0xFFFF5722).copy(alpha = 0.16f),
                        radius = baseR * 0.95f,
                        center = Offset(cx, cy)
                    )
                    for (i in 0 until 4) {
                        val p = (particlePhase + i * 0.25f) % 1f
                        val ex = cx + ((i - 1.5f) * baseR * 0.45f)
                        val ey = cy + baseR * 0.3f - (p * baseR * 1.1f)
                        drawCircle(
                            color = Color(0xFFFF9800).copy(alpha = (1f - p) * 0.9f),
                            radius = 4.dp.toPx() * (1f - p * 0.3f),
                            center = Offset(ex, ey)
                        )
                    }
                }
            }
        }

        // The 3D Glossy Emoji Image with expression-matched 60FPS transform
        Plaspam3DEmojiImage(
            filePath = filePath,
            contentDescription = contentDescription,
            size = size,
            eagerInlineLoad = true,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.rotationZ = rotationZ
                translationY = bobOffsetDp.dp.toPx()
            }
        )
    }
}
