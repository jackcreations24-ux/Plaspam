package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import kotlinx.coroutines.delay
import kotlin.math.sin

/**
 * Futuristic Audio Capsule ("Plaspam Sonic Capsule 2.0") with Developer Feature Announcement Console,
 * Live 28-bar Frequency Spectrum Visualizer, Touch-to-Seek Waveform Scrubber, Speed Cycler (1.0x–2.0x),
 * Spatial 3D HD Voice Clarity toggle, and Smart Interactive Chapters.
 */
@Composable
fun PlaspamSonicAudioCapsule(
    post: Post,
    isExternalPlaying: Boolean = false,
    externalPositionMs: Long = 0L,
    effectiveDurationMs: Long = post.durationMs,
    onSeekTo: (Long) -> Unit = {},
    onOpenWatchMode: (Post) -> Unit = {}
) {
    val isAnnouncementEnabled by SonicAudioAnnouncementStore.isAnnouncementBannerEnabled.collectAsState()
    val launchVersionTag by SonicAudioAnnouncementStore.launchVersionTag.collectAsState()

    val totalDurationMs = effectiveDurationMs.coerceAtLeast(post.durationMs).coerceAtLeast(180_000L)
    var isLocalPlaying by remember(post.id) { mutableStateOf(false) }
    val isPlaying = isLocalPlaying || isExternalPlaying

    var localPositionMs by remember(post.id) { mutableStateOf(externalPositionMs.coerceAtLeast(0L)) }
    LaunchedEffect(externalPositionMs) {
        if (externalPositionMs > 0L) {
            localPositionMs = externalPositionMs
        }
    }

    val speedOptions = remember { listOf(1.0f, 1.25f, 1.5f, 2.0f) }
    var speedIndex by remember(post.id) { mutableIntStateOf(0) }
    val currentSpeed = speedOptions[speedIndex]

    var isSpatialHdEnabled by remember(post.id) { mutableStateOf(true) }
    var showDeveloperAnnouncementDialog by remember(post.id) { mutableStateOf(false) }
    var spectrumPhase by remember(post.id) { mutableFloatStateOf(0f) }

    // Advance inline sonic playback & animate spectrum bars when playing
    LaunchedEffect(isPlaying, currentSpeed, totalDurationMs) {
        while (isPlaying) {
            delay(80L)
            spectrumPhase += 0.45f * currentSpeed
            val nextPos = localPositionMs + (80L * currentSpeed).toLong()
            localPositionMs = if (nextPos >= totalDurationMs) 0L else nextPos
        }
    }

    val progressFraction = (localPositionMs.toFloat() / totalDurationMs.toFloat()).coerceIn(0f, 1f)

    // Smart Chapters definition (Entwo 0%, Pwen Kle 35%, Konklizyon 75%)
    val chapters = remember {
        listOf(
            "Entwo" to 0f,
            "Pwen Kle" to 0.35f,
            "Konklizyon" to 0.75f
        )
    }
    val activeChapterIndex = when {
        progressFraction >= 0.75f -> 2
        progressFraction >= 0.35f -> 1
        else -> 0
    }

    val baseWaveformHeights = remember(post.id) {
        List(28) { idx ->
            val wave = sin(idx * 0.55f) * 0.35f + sin(idx * 1.15f) * 0.25f + 0.52f
            wave.coerceIn(0.22f, 1.0f)
        }
    }

    val coverBannerUrl = remember(post.thumbnailUrl, post.mediaUrl) {
        post.thumbnailUrl.ifBlank {
            VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(post.mediaUrl)
        }
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp)
            .clip(RoundedCornerShape(20.dp))
            .testTag("sonic_audio_capsule_${post.id}"),
        shape = RoundedCornerShape(20.dp),
        color = Color.Transparent,
        border = BorderStroke(
            width = 1.2.dp,
            brush = Brush.linearGradient(
                colors = listOf(
                    Color(0xFF06B6D4).copy(alpha = 0.85f),
                    Color(0xFF8B5CF6).copy(alpha = 0.85f),
                    Color(0xFFEC4899).copy(alpha = 0.75f)
                )
            )
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Color(0xFF0F172A),
                            Color(0xFF1E1B4B),
                            Color(0xFF2E1065)
                        )
                    )
                )
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            // Optional Banner Cover Image ("yon imaj ki tankou yon banyè") at the top of the Audio Capsule
            if (coverBannerUrl.isNotBlank()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.22f),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("audio_capsule_cover_banner_${post.id}")
                ) {
                    AsyncImage(
                        model = coverBannerUrl,
                        contentDescription = post.title,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        Color.Transparent,
                                        Color(0xFF0F172A).copy(alpha = 0.65f)
                                    )
                                )
                            )
                    )
                }
                Spacer(modifier = Modifier.height(10.dp))
            }

            // 1. Top Futuristic Launch & Developer Announcement Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (isAnnouncementEnabled) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF06B6D4).copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, Color(0xFF22D3EE).copy(alpha = 0.65f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showDeveloperAnnouncementDialog = true }
                            .testTag("audio_futuristic_badge_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.AutoAwesome,
                                contentDescription = "Nouvo Fonksyon",
                                tint = Color(0xFF22D3EE),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = launchVersionTag,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 10.sp
                                ),
                                color = Color(0xFFE0F2FE)
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.10f)
                    ) {
                        Text(
                            text = "PLASPAM SONIC STUDIO",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFFCBD5E1),
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color(0xFF8B5CF6).copy(alpha = 0.28f),
                        border = BorderStroke(1.dp, Color(0xFFC4B5FD).copy(alpha = 0.5f)),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { showDeveloperAnnouncementDialog = true }
                            .testTag("audio_dev_announcement_btn_${post.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Campaign,
                                contentDescription = "Anons Devlopè",
                                tint = Color(0xFFE9D5FF),
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Anons Dev",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 10.sp
                                ),
                                color = Color.White
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.White.copy(alpha = 0.12f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable { onOpenWatchMode(post) }
                            .testTag("audio_open_watch_mode_btn_${post.id}")
                    ) {
                        Text(
                            text = "Mòd Studio",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.sp
                            ),
                            color = Color(0xFFE2E8F0),
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // 2. Center Play/Pause 3D Neon Orb + Interactive 28-Bar Spectrum Waveform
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
                        .clickable { isLocalPlaying = !isLocalPlaying }
                        .testTag("audio_capsule_play_btn_${post.id}"),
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
                            modifier = Modifier.testTag("audio_capsule_time_${post.id}")
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    BoxWithConstraints(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .pointerInput(post.id, totalDurationMs) {
                                detectTapGestures { offset ->
                                    val fraction = (offset.x / this.size.width).coerceIn(0f, 1f)
                                    val targetMs = (fraction * totalDurationMs).toLong()
                                    localPositionMs = targetMs
                                    onSeekTo(targetMs)
                                }
                            }
                            .pointerInput(post.id, totalDurationMs) {
                                detectHorizontalDragGestures { change, _ ->
                                    change.consume()
                                    val fraction = (change.position.x / this.size.width).coerceIn(0f, 1f)
                                    val targetMs = (fraction * totalDurationMs).toLong()
                                    localPositionMs = targetMs
                                    onSeekTo(targetMs)
                                }
                            }
                            .testTag("audio_waveform_scrubber_${post.id}"),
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
                                    (sin(spectrumPhase + idx * 0.7f) * 0.22f)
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

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Bottom Futuristic Control Strip: Speed Cycler, Spatial 3D HD, Smart Chapters
            SonicAudioControlStrip(
                postId = post.id,
                currentSpeed = currentSpeed,
                onCycleSpeed = { speedIndex = (speedIndex + 1) % speedOptions.size },
                isSpatialHdEnabled = isSpatialHdEnabled,
                onToggleSpatialHd = { isSpatialHdEnabled = !isSpatialHdEnabled },
                chapters = chapters,
                activeChapterIndex = activeChapterIndex,
                onSelectChapterFraction = { startFraction ->
                    val targetMs = (startFraction * totalDurationMs).toLong()
                    localPositionMs = targetMs
                    onSeekTo(targetMs)
                }
            )
        }
    }

    if (showDeveloperAnnouncementDialog) {
        SonicDeveloperAnnouncementDialog(
            postId = post.id,
            isAnnouncementEnabled = isAnnouncementEnabled,
            onDismiss = { showDeveloperAnnouncementDialog = false },
            onActivateAndTest = {
                SonicAudioAnnouncementStore.setAnnouncementBannerEnabled(true)
                isLocalPlaying = true
                showDeveloperAnnouncementDialog = false
            }
        )
    }
}
