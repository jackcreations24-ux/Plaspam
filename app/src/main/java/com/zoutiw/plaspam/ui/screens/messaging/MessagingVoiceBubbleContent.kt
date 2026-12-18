package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.delay

@Composable
internal fun AudioVoiceBubbleContent(
    message: Message,
    context: Context,
    isOut: Boolean,
    formattedTime: String,
    framelessTimeColor: Color,
    senderAvatarUrl: String,
    bgPreset: ChatBackgroundPreset,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit,
    onLongPressMessage: (() -> Unit)? = null
) {
    // Voice Note Bubble: 85.dp circular user avatar ONLY (zero background color on bubble),
    // 2.dp progress ring with draggable microphone thumb for forward/backward scrubbing,
    // centered Play/Pause button featuring 70% opacity glass blur effect,
    // View-Once ("1 fwa") auto-lock after first listen, and timestamp directly below.
    val isViewOnceVoice = remember(message.text) { message.text.contains("[1_FWA]") }
    var viewOnceConsumed by remember(message.id) { mutableStateOf(false) }
    var isPlaying by remember(message.id) { mutableStateOf(false) }
    var progress by remember(message.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(message.id) { mutableStateOf(false) }
    var voicePlayerRef by remember(message.id) { mutableStateOf<LocalWavAudioPlayer?>(null) }

    val primaryColor = if (viewOnceConsumed) framelessTimeColor else bgPreset.accentColor
    val trackColor = bgPreset.accentColor.copy(alpha = 0.22f)
    val resolvedAvatarUrl = senderAvatarUrl

    DisposableEffect(message.id) {
        onDispose {
            voicePlayerRef?.release()
            voicePlayerRef = null
        }
    }

    LaunchedEffect(isPlaying, isDragging) {
        if (isPlaying && !isDragging && !viewOnceConsumed) {
            val mediaUrlStr = message.mediaUrl.orEmpty()
            if (voicePlayerRef == null) {
                val parsedUri = try {
                    Uri.parse(mediaUrlStr)
                } catch (_: Exception) {
                    Uri.EMPTY
                }
                val mp = LocalWavAudioPlayer.fromUri(context, parsedUri, fallbackDurationSec = 6).apply {
                    if (progress > 0f && progress < 0.98f) {
                        seekTo((durationMs * progress).toInt())
                    }
                    start()
                }
                voicePlayerRef = mp
            } else {
                voicePlayerRef?.start()
            }

            val totalDurationMs = (voicePlayerRef?.durationMs?.takeIf { it > 500 } ?: 6000).toFloat()
            val stepMs = 50L
            while (isPlaying && !isDragging && progress < 1f) {
                delay(stepMs)
                val mp = voicePlayerRef
                if (mp != null) {
                    val dur = mp.durationMs.coerceAtLeast(1)
                    val pos = mp.currentPositionMs.coerceAtLeast(0)
                    progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    if (!mp.isPlaying && pos >= dur - 80) {
                        progress = 1f
                        break
                    }
                } else {
                    progress = (progress + (stepMs / totalDurationMs)).coerceIn(0f, 1f)
                }
            }
            if (progress >= 1f && !isDragging) {
                isPlaying = false
                progress = 0f
                voicePlayerRef?.release()
                voicePlayerRef = null
                if (isViewOnceVoice) {
                    viewOnceConsumed = true
                }
            }
        } else if (!isPlaying) {
            if (voicePlayerRef?.isPlaying == true) {
                voicePlayerRef?.pause()
            }
        }
    }

    val updateProgressFromTouch: (Offset, Float, Float) -> Unit = { touchOffset, widthPx, heightPx ->
        if (!viewOnceConsumed) {
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f
            val dx = touchOffset.x - centerX
            val dy = touchOffset.y - centerY
            var angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
            if (angleDeg < 0f) angleDeg += 360f
            progress = (angleDeg / 360f).coerceIn(0f, 1f)
            val mp = voicePlayerRef
            if (mp != null) {
                mp.seekTo((mp.durationMs.coerceAtLeast(1) * progress).toInt())
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.wrapContentSize()
    ) {
        Box(
            modifier = Modifier
                .size(85.dp)
                .pointerInput(message.id, viewOnceConsumed) {
                    if (!viewOnceConsumed) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                updateProgressFromTouch(startOffset, size.width.toFloat(), size.height.toFloat())
                            },
                            onDragEnd = { isDragging = false },
                            onDragCancel = { isDragging = false },
                            onDrag = { change, _ ->
                                change.consume()
                                updateProgressFromTouch(change.position, size.width.toFloat(), size.height.toFloat())
                            }
                        )
                    }
                }
                .pointerInput(message.id, viewOnceConsumed) {
                    detectTapGestures(
                        onLongPress = { onLongPressMessage?.invoke() },
                        onTap = { tapOffset ->
                            if (viewOnceConsumed) {
                                Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                            } else {
                                val centerX = size.width / 2f
                                val centerY = size.height / 2f
                                val dx = tapOffset.x - centerX
                                val dy = tapOffset.y - centerY
                                val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                                val innerBtnRadius = size.width * 0.22f
                                if (dist <= innerBtnRadius) {
                                    if (!isPlaying && progress >= 1f) progress = 0f
                                    isPlaying = !isPlaying
                                } else {
                                    updateProgressFromTouch(tapOffset, size.width.toFloat(), size.height.toFloat())
                                }
                            }
                        }
                    )
                }
                .testTag("voice_avatar_bubble_${message.id}"),
            contentAlignment = Alignment.Center
        ) {
            AsyncImage(
                model = resolvedAvatarUrl,
                contentDescription = "Avatar mesaj vokal",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape)
                    .alpha(if (viewOnceConsumed) 0.45f else 1f)
            )

            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidthPx = 2.dp.toPx()
                val diameter = size.minDimension - strokeWidthPx
                val topLeftOffset = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)
                val arcSize = Size(diameter, diameter)

                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )

                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = (progress * 360f).coerceIn(0f, 360f),
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }

            if (!viewOnceConsumed) {
                val angleRad = Math.toRadians((progress * 360.0) - 90.0)
                val ringRadiusDp = 41.5f
                val micOffsetX = (kotlin.math.cos(angleRad) * ringRadiusDp).dp
                val micOffsetY = (kotlin.math.sin(angleRad) * ringRadiusDp).dp

                Box(
                    modifier = Modifier
                        .offset(x = micOffsetX, y = micOffsetY)
                        .size(16.dp)
                        .background(primaryColor, CircleShape)
                        .border(1.dp, Color.White, CircleShape)
                        .testTag("voice_seek_mic_thumb_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Glise pou avanse oswa fè bak",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            if (isViewOnceVoice) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .background(
                            if (viewOnceConsumed) Color(0xFF64748B) else PlaspamGlassTokens.PrimaryIndigo,
                            CircleShape
                        )
                        .border(1.5.dp, Color.White, CircleShape)
                        .testTag("voice_view_once_badge_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (viewOnceConsumed) {
                            Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                        } else {
                            if (!isPlaying && progress >= 1f) progress = 0f
                            isPlaying = !isPlaying
                        }
                    }
                    .testTag("voice_play_pause_btn_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.70f)
                        .blur(8.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.90f),
                                    Color(0xFFE2E8F0).copy(alpha = 0.75f)
                                )
                            ),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(color = Color.White.copy(alpha = 0.70f), shape = CircleShape)
                        .border(width = 0.8.dp, color = Color.White.copy(alpha = 0.70f), shape = CircleShape)
                )
                Icon(
                    imageVector = when {
                        viewOnceConsumed -> Icons.Default.Lock
                        isPlaying -> Icons.Default.Pause
                        else -> Icons.Default.PlayArrow
                    },
                    contentDescription = when {
                        viewOnceConsumed -> "Mesaj vokal koute deja"
                        isPlaying -> "Poz nòt vwa"
                        else -> "Jwe nòt vwa"
                    },
                    tint = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        val voiceTimeColor = framelessTimeColor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.testTag("voice_timestamp_${message.id}")
        ) {
            MessageMetaBadges(
                messageId = message.id,
                isLocked = isLocked,
                isFavorited = isFavorited,
                iconTint = voiceTimeColor
            )
            Text(
                text = if (viewOnceConsumed) "Koute deja • $formattedTime" else formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = voiceTimeColor
            )
            if (isOut) {
                MessageStatusIndicatorIcons(
                    status = message.status,
                    messageId = message.id,
                    onRetry = onRetry,
                    tint = voiceTimeColor,
                    isOnDarkBubble = bgPreset.isDark
                )
            }
        }
    }
}
