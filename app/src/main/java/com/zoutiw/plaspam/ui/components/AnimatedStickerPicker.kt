package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.LottieConstants
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import kotlin.math.cos
import kotlin.math.sin

data class AnimatedSticker(
    val id: String,
    val name: String,
    val url: String,
    val emoji: String = "🔥",
    val accentColorHex: Long = 0xFFFF6B35,
    val lottieJson: String = DEFAULT_BURST_LOTTIE_JSON
)

/**
 * Self-contained valid Lottie JSON pulsing halo/sparkle vector animation so LottieCompositionSpec.JsonString
 * always loads and animates at 60fps offline or online without broken external URLs.
 */
private const val DEFAULT_BURST_LOTTIE_JSON = """{"v":"5.7.4","fr":60,"ip":0,"op":120,"w":200,"h":200,"nm":"StickerAura","ddd":0,"assets":[],"layers":[{"ddd":0,"ind":1,"ty":4,"nm":"PulseRing","sr":1,"ks":{"o":{"a":1,"k":[{"t":0,"s":[85],"e":[15]},{"t":60,"s":[15],"e":[85]},{"t":120,"s":[85]}]},"r":{"a":1,"k":[{"t":0,"s":[0],"e":[360]},{"t":120,"s":[360]}]},"p":{"a":0,"k":[100,100,0]},"a":{"a":0,"k":[0,0,0]},"s":{"a":1,"k":[{"t":0,"s":[75,75,100],"e":[112,112,100]},{"t":60,"s":[112,112,100],"e":[75,75,100]},{"t":120,"s":[75,75,100]}]}},"ao":0,"shapes":[{"ty":"gr","it":[{"d":1,"ty":"el","s":{"a":0,"k":[150,150]},"p":{"a":0,"k":[0,0]},"nm":"Ellipse"},{"ty":"st","c":{"a":0,"k":[0.39,0.4,0.95,1]},"o":{"a":0,"k":45},"w":{"a":0,"k":6},"lc":2,"lj":2,"d":[{"n":"d","nm":"dash","v":{"a":0,"k":18}},{"n":"g","nm":"gap","v":{"a":0,"k":14}}],"nm":"Stroke"},{"ty":"tr","p":{"a":0,"k":[0,0]},"a":{"a":0,"k":[0,0]},"s":{"a":0,"k":[100,100]},"r":{"a":0,"k":0},"o":{"a":0,"k":100}}],"nm":"RingGroup"}],"ip":0,"op":120,"st":0,"bm":0}]}"""

val POPULAR_ANIMATED_STICKERS = listOf(
    AnimatedSticker(
        id = "fire",
        name = "Dife",
        url = "sticker://fire",
        emoji = "🔥",
        accentColorHex = 0xFFFF5722
    ),
    AnimatedSticker(
        id = "heart",
        name = "Kè",
        url = "sticker://heart",
        emoji = "❤️",
        accentColorHex = 0xFFF43F5E
    ),
    AnimatedSticker(
        id = "rocket",
        name = "Wokèt",
        url = "sticker://rocket",
        emoji = "🚀",
        accentColorHex = 0xFF6366F1
    ),
    AnimatedSticker(
        id = "diamond",
        name = "Dyaman",
        url = "sticker://diamond",
        emoji = "💎",
        accentColorHex = 0xFF00E5FF
    ),
    AnimatedSticker(
        id = "trophy",
        name = "Tròfe",
        url = "sticker://trophy",
        emoji = "🏆",
        accentColorHex = 0xFFEAB308
    ),
    AnimatedSticker(
        id = "laugh",
        name = "Ri",
        url = "sticker://laugh",
        emoji = "😂",
        accentColorHex = 0xFF06B6D4
    ),
    AnimatedSticker(
        id = "party",
        name = "Fèt",
        url = "sticker://party",
        emoji = "🎉",
        accentColorHex = 0xFFA855F7
    ),
    AnimatedSticker(
        id = "clap",
        name = "Bravo",
        url = "sticker://clap",
        emoji = "👏",
        accentColorHex = 0xFF10B981
    ),
    AnimatedSticker(
        id = "idea",
        name = "Lide",
        url = "sticker://idea",
        emoji = "💡",
        accentColorHex = 0xFFFBBF24
    ),
    AnimatedSticker(
        id = "hundred",
        name = "100%",
        url = "sticker://hundred",
        emoji = "💯",
        accentColorHex = 0xFFEC4899
    )
)

/**
 * Resolves a sticker from its URL (`sticker://...` or legacy `.json` Lottie URL), mediaType, or message text.
 */
fun resolveAnimatedSticker(
    mediaUrl: String?,
    mediaType: String?,
    text: String
): AnimatedSticker? {
    val cleanUrl = mediaUrl?.trim().orEmpty()
    val cleanText = text.trim()

    if (cleanUrl.startsWith("sticker://")) {
        val id = cleanUrl.removePrefix("sticker://")
        POPULAR_ANIMATED_STICKERS.find { it.id.equals(id, ignoreCase = true) }?.let { return it }
    }

    if (cleanUrl.endsWith(".json", ignoreCase = true)) {
        return when {
            cleanUrl.contains("hx8xic79") || cleanText.contains("Dife", ignoreCase = true) -> POPULAR_ANIMATED_STICKERS[0]
            cleanUrl.contains("w98qtehc") || cleanText.contains("Kè", ignoreCase = true) -> POPULAR_ANIMATED_STICKERS[1]
            cleanUrl.contains("5tkjjgcp") || cleanText.contains("Wokèt", ignoreCase = true) -> POPULAR_ANIMATED_STICKERS[2]
            cleanUrl.contains("yd8fntwb") || cleanText.contains("Stwal", ignoreCase = true) -> POPULAR_ANIMATED_STICKERS[3]
            cleanUrl.contains("jcikwtux") || cleanText.contains("Tròfe", ignoreCase = true) -> POPULAR_ANIMATED_STICKERS[4]
            else -> POPULAR_ANIMATED_STICKERS.first()
        }
    }

    if (mediaType == "STICKER" || cleanText.startsWith("Sticker:", ignoreCase = true)) {
        val namePart = cleanText.removePrefix("Sticker:").trim()
        POPULAR_ANIMATED_STICKERS.find {
            namePart.contains(it.name, ignoreCase = true) || namePart.contains(it.emoji)
        }?.let { return it }
        return POPULAR_ANIMATED_STICKERS.first()
    }

    return null
}

/**
 * Checks if a text message is a standalone emoji (e.g. "🔥", "❤️", "🚀") so it can be rendered
 * as an animated emoji in the chat stream.
 */
fun extractSingleAnimatedEmoji(text: String, mediaType: String?): AnimatedSticker? {
    if (mediaType != null && mediaType != "TEXT" && mediaType != "STICKER") return null
    val trimmed = text.trim()
    if (trimmed.isEmpty() || trimmed.length > 4) return null

    // Match against known sticker emojis first
    POPULAR_ANIMATED_STICKERS.find { it.emoji == trimmed }?.let { return it }

    // Match against popular emojis from CompactEmojiPicker
    if (POPULAR_EMOJIS.contains(trimmed)) {
        return AnimatedSticker(
            id = "emoji_${trimmed.hashCode()}",
            name = trimmed,
            url = "sticker://emoji",
            emoji = trimmed,
            accentColorHex = 0xFF6366F1
        )
    }
    return null
}

/**
 * Renders a live, continuously animated Sticker / Emoji combining an embedded Lottie vector layer
 * with multi-axis keyframe motion (scale pulse, float, tilt, and orbiting sparkle particles).
 */
@Composable
fun AnimatedStickerVisual(
    sticker: AnimatedSticker,
    size: Dp = 46.dp,
    modifier: Modifier = Modifier
) {
    val composition by rememberLottieComposition(
        LottieCompositionSpec.JsonString(sticker.lottieJson)
    )
    val lottieProgress by animateLottieCompositionAsState(
        composition = composition,
        iterations = LottieConstants.IterateForever
    )

    val infiniteTransition = rememberInfiniteTransition(label = "sticker_anim_${sticker.id}")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.88f,
        targetValue = 1.14f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 720, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )
    val tiltAngle by infiniteTransition.animateFloat(
        initialValue = -9f,
        targetValue = 9f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "tilt_angle"
    )
    val floatOffsetY by infiniteTransition.animateFloat(
        initialValue = 2.5f,
        targetValue = -3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 680, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "float_y"
    )
    val orbitPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "orbit_phase"
    )

    val accentColor = Color(sticker.accentColorHex)
    val emojiFontSize = (size.value * 0.54f).sp

    Box(
        modifier = modifier.size(size),
        contentAlignment = Alignment.Center
    ) {
        // 1. Soft radial glow aura pulsing with the sticker
        Canvas(modifier = Modifier.fillMaxSize()) {
            if (this.size.minDimension <= 1f) return@Canvas
            val radius = (this.size.minDimension / 2f).coerceAtLeast(1f)
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        accentColor.copy(alpha = 0.28f * pulseScale.coerceIn(0.8f, 1.1f)),
                        accentColor.copy(alpha = 0.08f),
                        Color.Transparent
                    )
                ),
                radius = radius * 0.92f,
                center = center
            )

            // Orbiting sparkle dots
            val orbitR = radius * 0.76f
            for (i in 0 until 4) {
                val rad = Math.toRadians((orbitPhase + i * 90f).toDouble())
                val px = center.x + (cos(rad) * orbitR).toFloat()
                val py = center.y + (sin(rad) * orbitR).toFloat()
                drawCircle(
                    color = accentColor.copy(alpha = 0.65f),
                    radius = (radius * 0.07f).coerceAtLeast(2f),
                    center = Offset(px, py)
                )
            }

            // Subtle animated arc accent
            drawArc(
                color = accentColor.copy(alpha = 0.35f),
                startAngle = orbitPhase,
                sweepAngle = 70f,
                useCenter = false,
                style = Stroke(width = (radius * 0.055f).coerceAtLeast(1.5f), cap = StrokeCap.Round)
            )
        }

        // 2. Embedded Lottie vector layer
        LottieAnimation(
            composition = composition,
            progress = { lottieProgress },
            modifier = Modifier.fillMaxSize(0.92f)
        )

        // 3. Animated expressive Sticker / Emoji centerpiece
        Text(
            text = sticker.emoji,
            fontSize = emojiFontSize,
            modifier = Modifier
                .offset(y = floatOffsetY.dp)
                .scale(pulseScale)
                .rotate(tiltAngle)
        )
    }
}

@Composable
fun AnimatedStickerPicker(
    onStickerSelected: (AnimatedSticker) -> Unit,
    modifier: Modifier = Modifier
) {
    val gridRows = POPULAR_ANIMATED_STICKERS.chunked(5)

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.90f),
        tonalElevation = 3.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
            Text(
                text = "Sticker & Emoji",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                gridRows.forEach { rowStickers ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        rowStickers.forEach { sticker ->
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.surface)
                                    .clickable { onStickerSelected(sticker) }
                                    .padding(4.dp)
                                    .testTag("animated_sticker_item_${sticker.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                AnimatedStickerVisual(
                                    sticker = sticker,
                                    size = 46.dp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
