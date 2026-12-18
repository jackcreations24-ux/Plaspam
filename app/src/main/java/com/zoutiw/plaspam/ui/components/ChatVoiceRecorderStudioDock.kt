package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlin.math.roundToInt

@Composable
fun LockedVoiceRecorderStudioDock(
    session: ChatVoiceRecorderSession,
    onCancel: () -> Unit,
    onSend: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isActivelyRecording = session.phase == VoiceRecorderPhase.LOCKED_RECORDING
    val infiniteTransition = rememberInfiniteTransition(label = "locked_rec_pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(550),
            repeatMode = RepeatMode.Reverse
        ),
        label = "locked_dot_alpha"
    )

    val totalSeconds = (session.elapsedMillis / 1000L).toInt()
    val displaySeconds = if (session.isPreviewPlaying) {
        (totalSeconds * session.previewProgress).roundToInt().coerceIn(0, totalSeconds)
    } else {
        totalSeconds
    }
    val formattedTimer = String.format("%d:%02d", displaySeconds / 60, displaySeconds % 60)
    val isDark = LocalIsDarkTheme.current

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 10.dp, vertical = 8.dp)
            .testTag("voice_locked_studio_dock"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                PlaspamGlassTokens.DarkInputContainer.copy(alpha = 0.96f),
                                PlaspamGlassTokens.DarkSheetElevated.copy(alpha = 0.96f)
                            )
                        } else {
                            listOf(
                                PlaspamGlassTokens.LightSubtleIceSurface.copy(alpha = 0.92f),
                                Color.White.copy(alpha = 0.96f)
                            )
                        }
                    )
                )
                .border(
                    width = 1.dp,
                    color = if (isDark) PlaspamGlassTokens.DarkInputBorder else PlaspamGlassTokens.CoolBorder.copy(alpha = 0.85f),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .plaspam3DGlassOrb(elevation = 4.dp, isActive = session.isPreviewPlaying)
                    .clickable { session.togglePreviewPlayback() }
                    .testTag("voice_preview_play_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (session.isPreviewPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (session.isPreviewPlaying) "Poz koute" else "Koute anvan ou voye",
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(19.dp)
                )
            }

            LiveVoiceWaveformCanvas(
                amplitudes = session.waveformAmplitudes,
                isPreviewMode = !isActivelyRecording || session.isPreviewPlaying,
                previewProgress = session.previewProgress,
                onSeek = { fraction ->
                    if (isActivelyRecording) session.pauseRecording()
                    session.seekPreviewTo(fraction)
                },
                modifier = Modifier
                    .weight(1f)
                    .height(30.dp)
                    .testTag("voice_locked_waveform")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(8.dp)
                        .alpha(if (isActivelyRecording) pulseAlpha else 0.45f)
                        .background(
                            if (isActivelyRecording) Color(0xFFEF4444) else PlaspamGlassTokens.PrimaryIndigo,
                            CircleShape
                        )
                )
                Text(
                    text = formattedTimer,
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.5.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.testTag("voice_locked_timer")
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .plaspam3DGlassOrb(
                        elevation = 4.dp,
                        tint = if (isDark) Color(0xFFEF4444) else Color(0xFFFFE4E6)
                    )
                    .clickable { onCancel() }
                    .testTag("voice_delete_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Efase anrejistreman vokal la",
                    tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFE11D48),
                    modifier = Modifier.size(20.dp)
                )
            }

            Surface(
                shape = RoundedCornerShape(20.dp),
                color = if (isDark) {
                    if (isActivelyRecording) Color(0xFF3F1219) else Color(0xFF1E2949)
                } else {
                    if (isActivelyRecording) Color(0xFFFFE4E6) else Color(0xFFEEF2FF)
                },
                border = BorderStroke(
                    1.dp,
                    if (isDark) {
                        if (isActivelyRecording) Color(0xFFFB7185).copy(alpha = 0.55f) else Color(0xFF818CF8).copy(alpha = 0.55f)
                    } else {
                        if (isActivelyRecording) Color(0xFFFECDD3) else Color(0xFFC7D2FE)
                    }
                ),
                modifier = Modifier
                    .height(38.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .clickable { session.togglePauseOrResume() }
                    .testTag("voice_record_pause_resume_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = if (isActivelyRecording) Icons.Default.Pause else Icons.Default.Mic,
                        contentDescription = if (isActivelyRecording) "Poz anrejistreman" else "Kontinye anrejistre",
                        tint = if (isActivelyRecording) (if (isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48)) else PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(17.dp)
                    )
                    Text(
                        text = if (isActivelyRecording) "Poz" else "Kontinye",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.5.sp
                        ),
                        color = if (isActivelyRecording) (if (isDark) Color(0xFFFDA4AF) else Color(0xFFE11D48)) else PlaspamGlassTokens.PrimaryIndigo
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (session.isViewOnce) {
                    PlaspamGlassTokens.PrimaryIndigo
                } else if (isDark) {
                    PlaspamGlassTokens.DarkInputContainer
                } else {
                    Color.White.copy(alpha = 0.92f)
                },
                border = BorderStroke(
                    width = 1.2.dp,
                    color = if (session.isViewOnce) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.InputBorder
                ),
                shadowElevation = if (isDark) 0.dp else if (session.isViewOnce) 5.dp else 2.dp,
                modifier = Modifier
                    .height(36.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { session.isViewOnce = !session.isViewOnce }
                    .testTag("voice_view_once_toggle_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .border(
                                width = 1.4.dp,
                                color = if (session.isViewOnce) Color.White else PlaspamGlassTokens.PrimaryIndigo,
                                shape = CircleShape
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "1",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 10.sp
                            ),
                            color = if (session.isViewOnce) Color.White else PlaspamGlassTokens.PrimaryIndigo
                        )
                    }
                    Text(
                        text = "1 fwa",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.5.sp
                        ),
                        color = if (session.isViewOnce) Color.White else PlaspamGlassTokens.TextPrimary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(42.dp)
                    .plaspam3DGlossyPill(
                        cornerRadius = 21.dp,
                        elevation = 7.dp,
                        gradient = PlaspamGlassTokens.BrandVioletGradient
                    )
                    .clickable { onSend() }
                    .testTag("voice_send_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Voye mesaj vokal la",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
fun LiveVoiceWaveformCanvas(
    amplitudes: List<Float>,
    isPreviewMode: Boolean,
    previewProgress: Float,
    onSeek: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val activeBrush = Brush.verticalGradient(
        colors = listOf(
            PlaspamGlassTokens.PrimaryIndigo,
            PlaspamGlassTokens.SecondaryViolet,
            PlaspamGlassTokens.HighlightPink
        )
    )
    val unplayedBrush = Brush.verticalGradient(
        colors = listOf(
            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.30f),
            PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.25f)
        )
    )

    Canvas(
        modifier = modifier
            .pointerInput(isPreviewMode) {
                detectTapGestures { offset ->
                    if (size.width > 0) {
                        val fraction = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeek(fraction)
                    }
                }
            }
            .pointerInput(isPreviewMode) {
                detectHorizontalDragGestures { change, _ ->
                    change.consume()
                    if (size.width > 0) {
                        val fraction = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                        onSeek(fraction)
                    }
                }
            }
    ) {
        val barCount = amplitudes.size.coerceAtLeast(1)
        val totalWidth = size.width
        val totalHeight = size.height
        val slotWidth = totalWidth / barCount.toFloat()
        val barWidth = (slotWidth * 0.56f).coerceIn(2.dp.toPx(), 4.5.dp.toPx())
        val cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)

        amplitudes.forEachIndexed { index, rawAmp ->
            val amp = rawAmp.coerceIn(0.14f, 1f)
            val barHeight = (totalHeight * amp).coerceAtLeast(4.dp.toPx())
            val x = index * slotWidth + (slotWidth - barWidth) / 2f
            val y = (totalHeight - barHeight) / 2f

            val barFraction = (index + 0.5f) / barCount.toFloat()
            val isHighlighted = !isPreviewMode || barFraction <= previewProgress

            drawRoundRect(
                brush = if (isHighlighted) activeBrush else unplayedBrush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = cornerRadius
            )
        }
    }
}
