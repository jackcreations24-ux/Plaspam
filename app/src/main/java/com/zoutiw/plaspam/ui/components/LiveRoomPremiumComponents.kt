package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.delay

// ==================== PREMIUM LIVE ROOM DESIGN PALETTE ====================
val LiveObsidianBlack = Color(0xFF06040E)
val LiveDeepViolet = Color(0xFF1A0938)
val LiveElectricBlue = Color(0xFF00E5FF)
val LiveNeonPink = Color(0xFFFF1E8A)
val LiveImperialGold = Color(0xFFFFD54F)
val LiveGlassSurface = Color(0x88140C28)
val LiveGlassBorder = Color(0x4DFFFFFF)

data class ActiveGiftShowcaseEvent(
    val id: String,
    val sender: User,
    val gift: LiveGiftItem,
    val comboCount: Int
)

data class FloatingReactionParticle(
    val id: Long,
    val colorHex: Long,
    val startXFraction: Float,
    val driftAmplitude: Float,
    val createdAtMs: Long,
    val symbolType: Int // 0 = Heart, 1 = Diamond, 2 = Star/Spark
)

data class ActiveGiftCelebration(
    val id: Long,
    val gift: StatusGiftItem,
    val senderName: String,
    val senderHandle: String,
    val quantity: Int = 1
)

fun formatCompactNumber(value: Int): String {
    return when {
        value >= 1_000_000 -> String.format("%.1fM", value / 1_000_000f)
        value >= 1_000 -> String.format("%.1fK", value / 1_000f)
        else -> value.toString()
    }
}

fun formatElapsedDuration(startedAtMs: Long, nowMs: Long): String {
    val totalSec = ((nowMs - startedAtMs).coerceAtLeast(0L) / 1000L).toInt()
    val hrs = totalSec / 3600
    val mins = (totalSec % 3600) / 60
    val secs = totalSec % 60
    return if (hrs > 0) {
        String.format("%02d:%02d:%02d", hrs, mins, secs)
    } else {
        String.format("%02d:%02d", mins, secs)
    }
}

@Composable
fun GiftAnimationOverlay(
    celebration: ActiveGiftCelebration?,
    onAnimationFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRobolectric = remember {
        android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }
    LaunchedEffect(celebration?.id) {
        if (celebration != null && !isRobolectric) {
            delay(3600L)
            onAnimationFinished()
        }
    }

    AnimatedVisibility(
        visible = celebration != null,
        enter = fadeIn(tween(260)) + scaleIn(spring(dampingRatio = 0.68f), initialScale = 0.75f),
        exit = fadeOut(tween(280)) + scaleOut(tween(280))
    ) {
        val active = celebration ?: return@AnimatedVisibility
        Box(
            modifier = modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(
                        listOf(
                            LiveDeepViolet.copy(alpha = 0.92f),
                            LiveObsidianBlack.copy(alpha = 0.90f)
                        )
                    )
                )
                .border(1.5.dp, LiveImperialGold.copy(alpha = 0.8f), RoundedCornerShape(24.dp))
                .clickable { onAnimationFinished() }
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .testTag("gift_animation_overlay"),
            contentAlignment = Alignment.Center
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatusGiftArtwork(
                    gift = active.gift,
                    size = 56.dp
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${active.senderName} (${active.senderHandle})",
                        color = LiveImperialGold,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = "Voye ${active.gift.label} x${active.quantity}",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                }
            }
        }
    }
}
