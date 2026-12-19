package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.sin

@Composable
internal fun SonicAudioWaveformScrubberRow(
    postId: String,
    isPlaying: Boolean,
    localPositionMs: Long,
    totalDurationMs: Long,
    progressFraction: Float,
    spectrumPhase: Float,
    baseWaveformHeights: List<Float>,
    onTogglePlay: () -> Unit,
    onSeekPosition: (Long) -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(48.dp)
                .shadow(8.dp, CircleShape)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = if (isPlaying) {
                            listOf(Color(0xFF06B6D4), Color(0xFF6366F1))
                        } else {
                            listOf(Color(0xFF6366F1), Color(0xFFEC4899))
                        }
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.65f), CircleShape)
                .clickable(onClick = onTogglePlay)
                .testTag("audio_capsule_play_btn_$postId"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isPlaying) "Poz Odyo" else "Jwe Odyo",
                tint = Color.White,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        Column(modifier = Modifier.weight(1f)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kapsil Odyo Masterclass",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.5.sp
                    ),
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = "${formatDuration(localPositionMs)} / ${formatDuration(totalDurationMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = Color(0xFF38BDF8),
                    modifier = Modifier.testTag("audio_capsule_time_$postId")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .pointerInput(postId, totalDurationMs) {
                        detectTapGestures { offset ->
                            val fraction = (offset.x / this.size.width).coerceIn(0f, 1f)
                            onSeekPosition((fraction * totalDurationMs).toLong())
                        }
                    }
                    .pointerInput(postId, totalDurationMs) {
                        detectHorizontalDragGestures { change, _ ->
                            change.consume()
                            val fraction = (change.position.x / this.size.width).coerceIn(0f, 1f)
                            onSeekPosition((fraction * totalDurationMs).toLong())
                        }
                    }
                    .testTag("audio_waveform_scrubber_$postId"),
                contentAlignment = Alignment.CenterStart
            ) {
                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    baseWaveformHeights.forEachIndexed { idx, baseHeight ->
                        val barFraction = idx.toFloat() / baseWaveformHeights.size.toFloat()
                        val isBarPlayed = barFraction <= progressFraction
                        val dynamicBoost = if (isPlaying) {
                            sin(spectrumPhase + idx * 0.7f) * 0.22f
                        } else {
                            0f
                        }
                        val heightFraction = (baseHeight + dynamicBoost).coerceIn(0.20f, 1.0f)

                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((32.dp * heightFraction).coerceAtLeast(6.dp))
                                .clip(RoundedCornerShape(50))
                                .background(
                                    if (isBarPlayed) {
                                        Brush.verticalGradient(
                                            colors = listOf(Color(0xFF22D3EE), Color(0xFFA855F7))
                                        )
                                    } else {
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                Color.White.copy(alpha = 0.30f),
                                                Color.White.copy(alpha = 0.16f)
                                            )
                                        )
                                    }
                                )
                        )
                    }
                }
            }
        }
    }
}
