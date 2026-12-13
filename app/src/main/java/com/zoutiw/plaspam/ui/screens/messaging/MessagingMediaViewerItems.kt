package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
import com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage
import com.zoutiw.plaspam.ui.components.formatDurationMs
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.delay

/**
 * 48.dp media preview attached directly on top of a sent message bubble when the user
 * replies to a specific image or video from the media gallery screen.
 */
@Composable
fun ReplyMediaThumbnailPreview(
    replyMedia: ReplyMediaPreviewInfo,
    messageId: String,
    onOpenMedia: (String, String) -> Unit,
    modifier: Modifier = Modifier
) {
    val previewShape = RoundedCornerShape(
        topStart = 12.dp,
        topEnd = 12.dp,
        bottomStart = 4.dp,
        bottomEnd = 4.dp
    )
    Box(
        modifier = modifier
            .size(48.dp)
            .shadow(
                elevation = 4.dp,
                shape = previewShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(previewShape)
            .background(Color(0xFF0F172A), previewShape)
            .border(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White.copy(alpha = 0.88f),
                        PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.55f)
                    )
                ),
                shape = previewShape
            )
            .clickable { onOpenMedia(replyMedia.mediaUrl, replyMedia.mediaType) }
            .testTag("reply_media_preview_$messageId"),
        contentAlignment = Alignment.Center
    ) {
        if (replyMedia.mediaType == "VIDEO") {
            SmartVideoThumbnailImage(
                videoUrl = replyMedia.mediaUrl,
                contentDescription = "Preview videyo reponn",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .size(18.dp)
                    .background(Color.Black.copy(alpha = 0.58f), CircleShape)
                    .border(0.8.dp, Color.White.copy(alpha = 0.85f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Videyo",
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }
        } else {
            AsyncImage(
                model = replyMedia.mediaUrl,
                contentDescription = "Preview imaj reponn",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }
    }
}

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun FullScreenVideoPagerItem(
    mediaUrl: String,
    isCurrentPage: Boolean,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanBaseUrl = remember(mediaUrl) { mediaUrl.substringBefore("#") }
    val resolvedPlayableUrl = remember(cleanBaseUrl) {
        PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUrl)
    }
    val sourceTotalDurationMs = remember(mediaUrl, resolvedPlayableUrl) {
        RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
            context = context,
            rawUriStr = mediaUrl,
            resolvedUriStr = resolvedPlayableUrl,
            respectTrimFragment = false
        )
    }
    val trimWindow = remember(mediaUrl, sourceTotalDurationMs) {
        RecordedVideoBundleHelper.extractTrimWindowMs(mediaUrl, sourceTotalDurationMs)
    }
    val clipStartMs = trimWindow.first
    val clipEndMs = trimWindow.second
    val effectiveDurationMs = (clipEndMs - clipStartMs).coerceAtLeast(1000L)

    var currentPositionMs by remember(mediaUrl) { mutableStateOf(clipStartMs) }
    var isVideoPlaying by remember(mediaUrl, isCurrentPage) { mutableStateOf(isCurrentPage) }
    var exoRenderedFirstFrame by remember(mediaUrl) { mutableStateOf(false) }

    val recordedFrames = remember(mediaUrl) {
        RecordedVideoBundleHelper.loadRecordedVideoFrames(context, cleanBaseUrl)
    }

    val companionVoicePlayer = remember(mediaUrl) {
        RecordedVideoBundleHelper.loadRecordedVoicePlayer(context, cleanBaseUrl)
    }

    val exoPlayer = remember(mediaUrl) {
        try {
            RecordedVideoBundleHelper.createZeroLatencyExoPlayer(context).apply {
                val itemBuilder = MediaItem.Builder().setUri(resolvedPlayableUrl)
                if (clipEndMs > clipStartMs && mediaUrl.contains("#t=")) {
                    itemBuilder.setClippingConfiguration(
                        MediaItem.ClippingConfiguration.Builder()
                            .setStartPositionMs(clipStartMs)
                            .setEndPositionMs(clipEndMs)
                            .build()
                    )
                }
                setMediaItem(itemBuilder.build())
                prepare()
                playWhenReady = isCurrentPage
                addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        exoRenderedFirstFrame = true
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        exoRenderedFirstFrame = false
                    }
                })
            }
        } catch (_: Exception) {
            null
        }
    }

    LaunchedEffect(isCurrentPage, exoPlayer, companionVoicePlayer) {
        if (!isCurrentPage) {
            isVideoPlaying = false
            try { exoPlayer?.pause() } catch (_: Exception) {}
            try { companionVoicePlayer?.pause() } catch (_: Exception) {}
        } else {
            isVideoPlaying = true
            try { exoPlayer?.play() } catch (_: Exception) {}
            try {
                companionVoicePlayer?.seekTo(clipStartMs.toInt())
                companionVoicePlayer?.start()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isVideoPlaying, exoPlayer, exoRenderedFirstFrame, clipStartMs, clipEndMs) {
        if (isVideoPlaying) {
            var lastTick = android.os.SystemClock.elapsedRealtime()
            while (isVideoPlaying) {
                val now = android.os.SystemClock.elapsedRealtime()
                val deltaMs = (now - lastTick).coerceIn(16L, 250L)
                lastTick = now

                val nextPos = if (exoRenderedFirstFrame && exoPlayer != null && exoPlayer.isPlaying) {
                    try {
                        val rawPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                        if (mediaUrl.contains("#t=")) clipStartMs + rawPos else rawPos
                    } catch (_: Exception) {
                        currentPositionMs + deltaMs
                    }
                } else {
                    currentPositionMs + deltaMs
                }

                if (nextPos >= clipEndMs) {
                    currentPositionMs = clipStartMs
                    isVideoPlaying = false
                    try {
                        exoPlayer?.seekTo(0L)
                        exoPlayer?.pause()
                    } catch (_: Exception) {}
                    try {
                        companionVoicePlayer?.pause()
                        companionVoicePlayer?.seekTo(clipStartMs.toInt())
                    } catch (_: Exception) {}
                    break
                } else {
                    currentPositionMs = nextPos
                }
                delay(33L)
            }
        }
    }

    DisposableEffect(exoPlayer, companionVoicePlayer) {
        onDispose {
            try { companionVoicePlayer?.release() } catch (_: Exception) {}
            try { exoPlayer?.release() } catch (_: Exception) {}
        }
    }

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (exoPlayer != null) {
            AndroidView(
                factory = { ctx ->
                    val playerView = try {
                        android.view.LayoutInflater.from(ctx)
                            .inflate(com.zoutiw.plaspam.R.layout.plaspam_texture_player_view, null) as PlayerView
                    } catch (_: Exception) {
                        PlayerView(ctx)
                    }
                    playerView.apply {
                        player = exoPlayer
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        val activeRecordedBitmap = remember(recordedFrames, currentPositionMs, sourceTotalDurationMs) {
            RecordedVideoBundleHelper.frameForPosition(
                frames = recordedFrames,
                positionMs = currentPositionMs,
                startMs = 0L,
                endMs = sourceTotalDurationMs
            )
        }
        val cachedRecordedImg = remember(activeRecordedBitmap) {
            activeRecordedBitmap?.asImageBitmap()
        }
        val shouldShowRecordedFrame = (!exoRenderedFirstFrame || exoPlayer == null) && cachedRecordedImg != null
        if (shouldShowRecordedFrame && cachedRecordedImg != null) {
            Image(
                bitmap = cachedRecordedImg,
                contentDescription = "Videyo anrejistre",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("fullscreen_video_recorded_frame")
            )
        } else if (!exoRenderedFirstFrame) {
            SmartVideoThumbnailImage(
                videoUrl = mediaUrl,
                contentDescription = "Videyo",
                contentScale = ContentScale.Fit,
                modifier = Modifier.fillMaxSize()
            )
        }

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.82f),
                            Color(0xFF0F172A).copy(alpha = 0.85f)
                        )
                    )
                )
                .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                .clickable {
                    if (isVideoPlaying) {
                        isVideoPlaying = false
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                        try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                    } else {
                        if (currentPositionMs >= clipEndMs || currentPositionMs < clipStartMs) {
                            currentPositionMs = clipStartMs
                            try { exoPlayer?.seekTo(0L) } catch (_: Exception) {}
                        }
                        try {
                            companionVoicePlayer?.seekTo(currentPositionMs.toInt())
                            companionVoicePlayer?.start()
                        } catch (_: Exception) {}
                        try { exoPlayer?.play() } catch (_: Exception) {}
                        isVideoPlaying = true
                    }
                }
                .testTag("fullscreen_video_play_pause_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (isVideoPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                contentDescription = if (isVideoPlaying) "Poz" else "Jwe",
                tint = Color.White,
                modifier = Modifier.size(34.dp)
            )
        }

        val elapsedInClipMs = (currentPositionMs - clipStartMs).coerceIn(0L, effectiveDurationMs)
        val progressFraction = (elapsedInClipMs.toFloat() / effectiveDurationMs.toFloat()).coerceIn(0f, 1f)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(start = 16.dp, end = 16.dp, bottom = 78.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF0F172A).copy(alpha = 0.82f))
                .border(1.dp, Color.White.copy(alpha = 0.18f), RoundedCornerShape(18.dp))
                .padding(horizontal = 14.dp, vertical = 10.dp)
                .testTag("fullscreen_video_controls_bar")
        ) {
            Slider(
                value = progressFraction,
                onValueChange = { frac ->
                    val targetMs = clipStartMs + (frac.coerceIn(0f, 1f) * effectiveDurationMs).toLong()
                    currentPositionMs = targetMs
                    val exoSeekMs = if (mediaUrl.contains("#t=")) (targetMs - clipStartMs).coerceAtLeast(0L) else targetMs
                    try { exoPlayer?.seekTo(exoSeekMs) } catch (_: Exception) {}
                    try { companionVoicePlayer?.seekTo(targetMs.toInt()) } catch (_: Exception) {}
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(24.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${formatDurationMs(elapsedInClipMs)} • ${formatDurationMs(effectiveDurationMs)}",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.testTag("fullscreen_video_duration_text")
                )
                Text(
                    text = if (isVideoPlaying) "Ap jwe" else "Poz",
                    color = Color(0xFF7DD3FC),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}
