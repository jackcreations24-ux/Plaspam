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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.cos
import kotlin.math.sin

enum class StatusGiftArtType {
    ROYAL_BOX,
    VIP_DIAMOND,
    GOLD_CROWN,
    CHAMPION_TROPHY,
    TREASURE_CHEST,
    ROSE_BOUQUET,
    ROCKET_BOOST,
    STAR_MEDAL,
    PHOENIX_FIRE,
    GALAXY_ORB,
    GOLDEN_MIC,
    CRYSTAL_HEART,
    LUXURY_CAR,
    MAGIC_WAND
}

data class StatusGiftItem(
    val id: String,
    val label: String,
    val tierBadge: String,
    val artType: StatusGiftArtType,
    val accentHex: Long,
    val secondaryHex: Long
)

val StatusGiftCatalog = listOf(
    StatusGiftItem("gift_royal", "Kado Rwayal", "VIP", StatusGiftArtType.ROYAL_BOX, 0xFFF59E0B, 0xFFEF4444),
    StatusGiftItem("gift_diamond", "Dyaman VIP", "500 Pts", StatusGiftArtType.VIP_DIAMOND, 0xFF38BDF8, 0xFF6366F1),
    StatusGiftItem("gift_crown", "Kouwòn Lò", "Rwayal", StatusGiftArtType.GOLD_CROWN, 0xFFFBBF24, 0xFFD97706),
    StatusGiftItem("gift_trophy", "Tròfe Lò", "Chanpyon", StatusGiftArtType.CHAMPION_TROPHY, 0xFFEAB308, 0xFFF59E0B),
    StatusGiftItem("gift_treasure", "Kòf Trezò", "1000 Pts", StatusGiftArtType.TREASURE_CHEST, 0xFFD97706, 0xFFFDE047),
    StatusGiftItem("gift_rose", "Bouke Roz", "Prestige", StatusGiftArtType.ROSE_BOUQUET, 0xFFF43F5E, 0xFFEC4899),
    StatusGiftItem("gift_rocket", "Boost Pro", "Turbo", StatusGiftArtType.ROCKET_BOOST, 0xFF22D3EE, 0xFF3B82F6),
    StatusGiftItem("gift_medal", "Meday Etwal", "Elit", StatusGiftArtType.STAR_MEDAL, 0xFFA855F7, 0xFFFBBF24),
    StatusGiftItem("gift_phoenix", "Feniks Dife", "Mitik", StatusGiftArtType.PHOENIX_FIRE, 0xFFF97316, 0xFFEF4444),
    StatusGiftItem("gift_galaxy", "Sfè Galaksi", "Kosmik", StatusGiftArtType.GALAXY_ORB, 0xFF818CF8, 0xFF22D3EE),
    StatusGiftItem("gift_mic", "Mikwo Lò", "Studio", StatusGiftArtType.GOLDEN_MIC, 0xFFFACC15, 0xFFF59E0B),
    StatusGiftItem("gift_crystal_heart", "Kè Kristal", "Liks", StatusGiftArtType.CRYSTAL_HEART, 0xFFEC4899, 0xFFF43F5E),
    StatusGiftItem("gift_sportscar", "Supermachin", "Eksklizif", StatusGiftArtType.LUXURY_CAR, 0xFF06B6D4, 0xFF3B82F6),
    StatusGiftItem("gift_magic_wand", "Bagèt Majik", "Majik", StatusGiftArtType.MAGIC_WAND, 0xFFC084FC, 0xFFFDE047)
)

/**
 * Resplendent Custom Canvas vector artwork for Status Gifts (Kado).
 */
@Composable
fun StatusGiftArtwork(
    gift: StatusGiftItem,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "gift_art_${gift.id}")
    val pulse by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "gift_pulse"
    )
    val shimmerPhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "gift_shimmer"
    )

    val primary = Color(gift.accentHex)
    val secondary = Color(gift.secondaryHex)
    val goldHighlight = Color(0xFFFEF08A)

    Canvas(modifier = modifier.size(size)) {
        if (this.size.minDimension <= 1f) return@Canvas
        val w = this.size.width
        val h = this.size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = ((w.coerceAtMost(h) / 2f) * pulse).coerceAtLeast(1f)

        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    goldHighlight.copy(alpha = 0.42f),
                    primary.copy(alpha = 0.36f),
                    secondary.copy(alpha = 0.16f),
                    Color.Transparent
                )
            ),
            radius = (r * 1.12f).coerceAtLeast(1f),
            center = Offset(cx, cy)
        )

        for (rayIdx in 0 until 8) {
            val rayAngle = Math.toRadians((shimmerPhase * 0.65f + rayIdx * 45f).toDouble())
            val innerR = r * 0.30f
            val outerR = if (rayIdx % 2 == 0) r * 0.96f else r * 0.78f
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(
                        goldHighlight.copy(alpha = 0.48f),
                        primary.copy(alpha = 0.22f),
                        Color.Transparent
                    ),
                    start = Offset(cx, cy),
                    end = Offset(
                        cx + (cos(rayAngle) * outerR).toFloat(),
                        cy + (sin(rayAngle) * outerR).toFloat()
                    )
                ),
                start = Offset(
                    cx + (cos(rayAngle) * innerR).toFloat(),
                    cy + (sin(rayAngle) * innerR).toFloat()
                ),
                end = Offset(
                    cx + (cos(rayAngle) * outerR).toFloat(),
                    cy + (sin(rayAngle) * outerR).toFloat()
                ),
                strokeWidth = (w * 0.048f).coerceAtLeast(1.5f),
                cap = StrokeCap.Round
            )
        }

        for (i in 0 until 6) {
            val angleRad = Math.toRadians((shimmerPhase + i * 60f).toDouble())
            val orbitR = if (i % 2 == 0) r * 0.84f else r * 0.72f
            val sx = cx + (cos(angleRad) * orbitR).toFloat()
            val sy = cy + (sin(angleRad) * orbitR).toFloat()
            val starSize = (w * if (i % 2 == 0) 0.068f else 0.048f).coerceAtLeast(1.8f)

            drawLine(
                color = Color(0xFFFFFBEB).copy(alpha = 0.92f),
                start = Offset(sx - starSize, sy),
                end = Offset(sx + starSize, sy),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.1f),
                cap = StrokeCap.Round
            )
            drawLine(
                color = Color(0xFFFFFBEB).copy(alpha = 0.92f),
                start = Offset(sx, sy - starSize),
                end = Offset(sx, sy + starSize),
                strokeWidth = (w * 0.025f).coerceAtLeast(1.1f),
                cap = StrokeCap.Round
            )
            drawCircle(
                color = goldHighlight,
                radius = starSize * 0.42f,
                center = Offset(sx, sy)
            )
        }

        drawStatusGiftGeometry(
            artType = gift.artType,
            w = w,
            cx = cx,
            cy = cy,
            r = r,
            primary = primary,
            secondary = secondary,
            goldHighlight = goldHighlight
        )
    }
}

/**
 * Resplendent, open-floating showcase for a Status Gift (Kado) in both the Studio Preview
 * and the Posted Status Feed / Reading Mode.
 */
@Composable
fun ResplendentStatusGiftShowcase(
    gift: StatusGiftItem,
    artworkSize: Dp = 68.dp,
    onRemove: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "resplendent_gift_${gift.id}")
    val floatOffset by infiniteTransition.animateFloat(
        initialValue = -3.5f,
        targetValue = 3.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "resplendent_float"
    )
    val haloScale by infiniteTransition.animateFloat(
        initialValue = 0.94f,
        targetValue = 1.12f,
        animationSpec = infiniteRepeatable(
            animation = tween(1100, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "resplendent_halo"
    )

    val primaryColor = Color(gift.accentHex)
    val secondaryColor = Color(gift.secondaryHex)

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier.graphicsLayer {
            translationY = floatOffset
        }
    ) {
        Box(contentAlignment = Alignment.Center) {
            Box(
                modifier = Modifier
                    .size(artworkSize * 1.25f)
                    .graphicsLayer {
                        scaleX = haloScale
                        scaleY = haloScale
                    }
                    .background(
                        brush = Brush.radialGradient(
                            colors = listOf(
                                Color(0xFFFEF08A).copy(alpha = 0.45f),
                                primaryColor.copy(alpha = 0.32f),
                                secondaryColor.copy(alpha = 0.14f),
                                Color.Transparent
                            )
                        ),
                        shape = CircleShape
                    )
            )

            StatusGiftArtwork(
                gift = gift,
                size = artworkSize
            )

            if (onRemove != null) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(20.dp)
                        .clip(CircleShape)
                        .background(Color.Black.copy(alpha = 0.55f))
                        .clickable { onRemove() },
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Retire kado",
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp),
            modifier = Modifier
                .clip(RoundedCornerShape(50))
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Black.copy(alpha = 0.34f),
                            primaryColor.copy(alpha = 0.44f),
                            Color.Black.copy(alpha = 0.34f)
                        )
                    )
                )
                .padding(horizontal = 10.dp, vertical = 3.dp)
        ) {
            Text(
                text = "💎 ${gift.label}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    fontSize = 11.sp,
                    shadow = Shadow(
                        color = primaryColor,
                        offset = Offset(0f, 1f),
                        blurRadius = 8f
                    )
                )
            )
            Text(
                text = "• ${gift.tierBadge}",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFFFEF08A),
                    fontSize = 9.5.sp
                )
            )
        }
    }
}
