package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import kotlin.math.roundToInt

@Composable
fun VoiceSwipeUpLockPill(
    dragOffsetY: Float,
    onTapLock: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "lock_bounce")
    val bounceOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = -6f,
        animationSpec = infiniteRepeatable(
            animation = tween(650, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "lock_bounce_y"
    )

    val upwardProgress = (-dragOffsetY / 110f).coerceIn(0f, 1f)
    val scale = 1f + (upwardProgress * 0.14f)

    Box(
        modifier = modifier
            .offset { IntOffset(0, (bounceOffset + dragOffsetY.coerceIn(-90f, 0f) * 0.45f).roundToInt()) }
            .scale(scale)
            .width(42.dp)
            .height(74.dp)
            .plaspam3DFrostedWhitePill(cornerRadius = 21.dp, elevation = 8.dp)
            .clickable { onTapLock() }
            .testTag("voice_swipe_lock_indicator"),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = Icons.Default.Lock,
                contentDescription = "Glise monte pou bloke",
                tint = if (upwardProgress > 0.65f) PlaspamGlassTokens.HighlightPink else PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(19.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Icon(
                imageVector = Icons.Default.KeyboardArrowUp,
                contentDescription = null,
                tint = PlaspamGlassTokens.TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
fun HoldVoiceRecordingInlineBar(
    elapsedMillis: Long,
    waveformAmplitudes: List<Float>,
    dragOffsetX: Float,
    onCancelClick: () -> Unit,
    onPauseClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rec_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "rec_dot_alpha"
    )

    val totalSeconds = (elapsedMillis / 1000L).toInt()
    val formattedTimer = String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60)
    val cancelProgress = (-dragOffsetX / 130f).coerceIn(0f, 1f)

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(38.dp)
            .padding(horizontal = 6.dp)
            .testTag("voice_hold_recording_bar"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(9.dp)
                    .alpha(pulseAlpha)
                    .background(Color(0xFFEF4444), CircleShape)
            )
            Text(
                text = formattedTimer,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 13.5.sp
                ),
                color = PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.testTag("voice_recording_timer")
            )
            val isDark = LocalIsDarkTheme.current
            Box(
                modifier = Modifier
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(if (isDark) Color(0xFF3F1219) else Color(0xFFFFE4E6))
                    .border(1.dp, if (isDark) Color(0xFFFB7185).copy(alpha = 0.55f) else Color(0xFFFECDD3), CircleShape)
                    .clickable { onPauseClick() }
                    .testTag("voice_hold_pause_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Pause,
                    contentDescription = "Poz anrejistreman pou koute",
                    tint = if (isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48),
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        LiveVoiceWaveformCanvas(
            amplitudes = waveformAmplitudes,
            isPreviewMode = false,
            previewProgress = 0f,
            onSeek = {},
            modifier = Modifier
                .weight(1f)
                .height(26.dp)
                .padding(horizontal = 6.dp)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier
                .offset { IntOffset((dragOffsetX * 0.45f).roundToInt(), 0) }
                .alpha(1f - cancelProgress * 0.6f)
                .clickable { onCancelClick() }
                .testTag("voice_slide_to_cancel_hint")
        ) {
            Icon(
                imageVector = if (cancelProgress > 0.55f) Icons.Default.DeleteOutline else Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                contentDescription = "Glise pou anile",
                tint = if (cancelProgress > 0.55f) Color(0xFFEF4444) else PlaspamGlassTokens.TextSecondary,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = "Glise pou anile",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp
                ),
                color = if (cancelProgress > 0.55f) Color(0xFFEF4444) else PlaspamGlassTokens.TextSecondary
            )
        }
    }
}
