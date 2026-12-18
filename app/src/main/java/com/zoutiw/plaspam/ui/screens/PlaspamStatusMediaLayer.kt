package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.StatusGradientPreset
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun PlaspamStatusVisualMediaBackdrop(
    stat: StatusItem,
    mediaUrl: String,
    gradientPreset: StatusGradientPreset,
    isCurrentPage: Boolean,
    isMediaLoadingOverride: Boolean?
) {
    val customThumbUrl = remember(mediaUrl) {
        if (mediaUrl.contains("#thumb=")) {
            mediaUrl.substringAfter("#thumb=").substringBefore("#").ifBlank { null }
        } else null
    }
    // 1. Ambient Glass Blur Reflection Backdrop
    AsyncImage(
        model = customThumbUrl ?: mediaUrl.substringBefore("#"),
        contentDescription = null,
        contentScale = ContentScale.Crop,
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black),
        alpha = 0.32f
    )
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    listOf(
                        gradientPreset.colors.first().copy(alpha = 0.72f),
                        Color.Black.copy(alpha = 0.65f),
                        gradientPreset.colors.last().copy(alpha = 0.88f)
                    )
                )
            )
    )

    // 2. Naturally Fitted Foreground Image or Video Player
    val cleanMediaUrl = mediaUrl.substringBefore("#")
    val isVideoStatus = stat.mediaType == "VIDEO" || cleanMediaUrl.endsWith(".mp4", ignoreCase = true)
    val context = LocalContext.current
    var isVideoBuffering by remember(stat.id, mediaUrl, isCurrentPage) {
        mutableStateOf(isVideoStatus && isCurrentPage)
    }
    var isImageLoading by remember(stat.id, mediaUrl) {
        mutableStateOf(!isVideoStatus)
    }

    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        if (isVideoStatus && isCurrentPage) {
            var isStatusVideoPlaying by remember(stat.id, mediaUrl) { mutableStateOf(true) }
            val statusPlayer = remember(stat.id, mediaUrl) {
                try {
                    ExoPlayer.Builder(context.applicationContext).build().apply {
                        repeatMode = Player.REPEAT_MODE_ONE
                        val trimRange = if (mediaUrl.contains("#t=")) {
                            val parts = mediaUrl.substringAfter("#t=").substringBefore("#").split(",")
                            val s = parts.getOrNull(0)?.toLongOrNull() ?: 0L
                            val e = parts.getOrNull(1)?.toLongOrNull() ?: 0L
                            if (e > s) {
                                val startMs = if (e > 1000L) s else s * 1000L
                                val endMs = if (e > 1000L) e else e * 1000L
                                startMs to endMs
                            } else null
                        } else null
                        val resolvedUri = com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(cleanMediaUrl)
                        val itemBuilder = MediaItem.Builder().setUri(resolvedUri)
                        if (trimRange != null) {
                            itemBuilder.setClippingConfiguration(
                                MediaItem.ClippingConfiguration.Builder()
                                    .setStartPositionMs(trimRange.first)
                                    .setEndPositionMs(trimRange.second)
                                    .build()
                            )
                        }
                        setMediaItem(itemBuilder.build())
                        prepare()
                        playWhenReady = true
                    }
                } catch (_: Exception) {
                    isVideoBuffering = false
                    null
                }
            }
            DisposableEffect(stat.id, mediaUrl, statusPlayer) {
                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        isVideoBuffering = playbackState == Player.STATE_BUFFERING ||
                            playbackState == Player.STATE_IDLE
                    }

                    override fun onRenderedFirstFrame() {
                        isVideoBuffering = false
                    }

                    override fun onPlayerError(error: PlaybackException) {
                        isVideoBuffering = false
                    }
                }
                if (statusPlayer != null) {
                    statusPlayer.addListener(listener)
                    if (statusPlayer.playbackState == Player.STATE_READY ||
                        statusPlayer.playbackState == Player.STATE_ENDED
                    ) {
                        isVideoBuffering = false
                    }
                } else {
                    isVideoBuffering = false
                }
                onDispose {
                    try {
                        statusPlayer?.removeListener(listener)
                        statusPlayer?.stop()
                        statusPlayer?.release()
                    } catch (_: Exception) {}
                }
            }
            if (statusPlayer != null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .clickable {
                            try {
                                if (isStatusVideoPlaying) {
                                    statusPlayer.playWhenReady = false
                                    statusPlayer.pause()
                                    isStatusVideoPlaying = false
                                } else {
                                    if (statusPlayer.playbackState == Player.STATE_ENDED) {
                                        statusPlayer.seekTo(0L)
                                    }
                                    statusPlayer.playWhenReady = true
                                    statusPlayer.play()
                                    isStatusVideoPlaying = true
                                }
                            } catch (_: Exception) {}
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AndroidView(
                        factory = { ctx ->
                            val pv = try {
                                android.view.LayoutInflater.from(ctx)
                                    .inflate(com.zoutiw.plaspam.R.layout.plaspam_texture_player_view, null) as PlayerView
                            } catch (_: Exception) {
                                PlayerView(ctx)
                            }
                            pv.apply {
                                player = statusPlayer
                                useController = false
                                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                            }
                        },
                        update = { view ->
                            if (view.player != statusPlayer) view.player = statusPlayer
                        },
                        onRelease = { view -> view.player = null },
                        modifier = Modifier.fillMaxSize()
                    )
                    if (!isStatusVideoPlaying && !isVideoBuffering) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.55f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Jwe",
                                tint = Color.White,
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }
                }
            }
        } else {
            AsyncImage(
                model = customThumbUrl ?: cleanMediaUrl,
                contentDescription = null,
                contentScale = ContentScale.Fit,
                onLoading = { isImageLoading = true },
                onSuccess = { isImageLoading = false },
                onError = { isImageLoading = false },
                modifier = Modifier.fillMaxSize()
            )
        }

        val showMediaSpinner = isMediaLoadingOverride ?: if (isVideoStatus && isCurrentPage) {
            isVideoBuffering
        } else {
            isImageLoading
        }

        AnimatedVisibility(
            visible = showMediaSpinner,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(180))
        ) {
            Box(
                modifier = Modifier
                    .size(60.dp)
                    .clip(CircleShape)
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(1.dp, Color.White.copy(alpha = 0.22f), CircleShape)
                    .testTag("status_media_loading_spinner"),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .size(30.dp)
                        .testTag("status_media_loading_spinner_${stat.id}"),
                    color = Color.White,
                    trackColor = PlaspamIndigoPrimary.copy(alpha = 0.35f),
                    strokeWidth = 3.dp
                )
            }
        }
    }
}
