package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.playback.PlaybackUiState
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.formatDuration
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun WatchModeControlsOverlay(
    playbackUiState: PlaybackUiState,
    playbackViewModel: PlaybackViewModel,
    durationMs: Long,
    rawProgress: Float,
    progressThickness: Dp,
    isSettingsOpen: Boolean,
    onSetSettingsOpen: (Boolean) -> Unit,
    currentPlaybackSpeed: Float,
    onSetPlaybackSpeed: (Float) -> Unit,
    isFullScreen: Boolean,
    onToggleFullScreen: () -> Unit,
    isScrubbing: Boolean,
    onSetScrubbing: (Boolean) -> Unit,
    scrubProgress: Float,
    onSetScrubProgress: (Float) -> Unit,
    onInteraction: () -> Unit,
    onBack: () -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = {
                    onInteraction()
                    playbackViewModel.minimizeToMiniPlayer(forcePlay = true)
                    onBack()
                },
                modifier = Modifier
                    .size(36.dp)
                    .testTag("pip_button")
            ) {
                Icon(
                    imageVector = Icons.Default.PictureInPictureAlt,
                    contentDescription = "Picture in Picture",
                    tint = Color.White,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(8.dp))

            Box {
                IconButton(
                    onClick = {
                        onSetSettingsOpen(!isSettingsOpen)
                        onInteraction()
                    },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("video_settings_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = "Paramèt lektè",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                DropdownMenu(
                    expanded = isSettingsOpen,
                    onDismissRequest = {
                        onSetSettingsOpen(false)
                        onInteraction()
                    }
                ) {
                    DropdownMenuItem(
                        text = { Text("Vitès: ${currentPlaybackSpeed}x") },
                        onClick = {
                            val nextSpeed = when (currentPlaybackSpeed) {
                                0.75f -> 1.0f
                                1.0f -> 1.25f
                                1.25f -> 1.5f
                                1.5f -> 2.0f
                                else -> 0.75f
                            }
                            onSetPlaybackSpeed(nextSpeed)
                            playbackViewModel.exoPlayer?.setPlaybackSpeed(nextSpeed)
                            onInteraction()
                        }
                    )
                    DropdownMenuItem(
                        text = { Text(if (playbackUiState.isMuted) "Limen Son (Unmute)" else "Koupe Son (Mute)") },
                        onClick = {
                            playbackViewModel.toggleMute()
                            onInteraction()
                        }
                    )
                }
            }
        }

        Row(
            modifier = Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(22.dp)
        ) {
            IconButton(
                onClick = {
                    onInteraction()
                    val newPos = (playbackUiState.currentPositionMs - 10000L).coerceAtLeast(0L)
                    playbackViewModel.seekTo(newPos)
                },
                modifier = Modifier
                    .size(42.dp)
                    .testTag("video_replay_10_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Replay10,
                    contentDescription = "Fè 10 segonn dèyè",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }

            Surface(
                onClick = {
                    onInteraction()
                    playbackViewModel.togglePlayPause()
                },
                shape = CircleShape,
                color = PlaspamIndigoPrimary,
                modifier = Modifier
                    .size(56.dp)
                    .testTag("video_play_pause_btn")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.fillMaxSize()
                ) {
                    if (playbackUiState.isBuffering && playbackUiState.isPlaying) {
                        CircularProgressIndicator(
                            color = Color.White,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    } else {
                        Icon(
                            imageVector = if (playbackUiState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (playbackUiState.isPlaying) "Poz" else "Jwe",
                            tint = Color.White,
                            modifier = Modifier.size(34.dp)
                        )
                    }
                }
            }

            IconButton(
                onClick = {
                    onInteraction()
                    val newPos = (playbackUiState.currentPositionMs + 10000L).coerceAtMost(playbackUiState.durationMs)
                    playbackViewModel.seekTo(newPos)
                },
                modifier = Modifier
                    .size(42.dp)
                    .testTag("video_forward_10_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Forward10,
                    contentDescription = "Fè 10 segonn devan",
                    tint = Color.White,
                    modifier = Modifier.size(26.dp)
                )
            }
        }

        val timeTextShadow = Shadow(color = Color.Black.copy(alpha = 0.8f), blurRadius = 6f)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(start = 10.dp, end = 10.dp, bottom = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = formatDuration(
                        if (isScrubbing) (scrubProgress * durationMs).toLong() else playbackUiState.currentPositionMs
                    ),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        shadow = timeTextShadow
                    ),
                    color = Color.White
                )
                Text(
                    text = "/",
                    style = MaterialTheme.typography.labelSmall.copy(shadow = timeTextShadow),
                    color = Color.White.copy(alpha = 0.7f)
                )
                Text(
                    text = formatDuration(durationMs),
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Medium,
                        shadow = timeTextShadow
                    ),
                    color = Color.White.copy(alpha = 0.9f)
                )
            }

            IconButton(
                onClick = {
                    onToggleFullScreen()
                    onInteraction()
                },
                modifier = Modifier
                    .size(32.dp)
                    .testTag("video_fullscreen_btn")
            ) {
                Canvas(modifier = Modifier.size(20.dp)) {
                    val strokeWidth = 2.2f
                    val color = Color.White
                    if (isFullScreen) {
                        drawLine(color, Offset(size.width, 0f), Offset(size.width * 0.45f, size.height * 0.55f), strokeWidth)
                        drawLine(color, Offset(size.width, 0f), Offset(size.width * 0.7f, 0f), strokeWidth)
                        drawLine(color, Offset(size.width, 0f), Offset(size.width, size.height * 0.3f), strokeWidth)
                        drawLine(color, Offset(0f, size.height), Offset(size.width * 0.55f, size.height * 0.45f), strokeWidth)
                        drawLine(color, Offset(0f, size.height), Offset(size.width * 0.3f, size.height), strokeWidth)
                        drawLine(color, Offset(0f, size.height), Offset(0f, size.height * 0.7f), strokeWidth)
                    } else {
                        drawLine(color, Offset(size.width * 0.45f, size.height * 0.45f), Offset(size.width, 0f), strokeWidth)
                        drawLine(color, Offset(size.width, 0f), Offset(size.width * 0.7f, 0f), strokeWidth)
                        drawLine(color, Offset(size.width, 0f), Offset(size.width, size.height * 0.3f), strokeWidth)
                        drawLine(color, Offset(size.width * 0.55f, size.height * 0.55f), Offset(0f, size.height), strokeWidth)
                        drawLine(color, Offset(0f, size.height), Offset(size.width * 0.3f, size.height), strokeWidth)
                        drawLine(color, Offset(0f, size.height), Offset(0f, size.height * 0.7f), strokeWidth)
                    }
                }
            }
        }

        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .align(Alignment.BottomCenter)
                .testTag("video_progress_slider")
                .pointerInput(Unit) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            onSetScrubbing(true)
                            onSetScrubProgress((offset.x / this.size.width).coerceIn(0f, 1f))
                            onInteraction()
                        },
                        onDragEnd = {
                            onSetScrubbing(false)
                            val targetMs = (scrubProgress * durationMs).toLong()
                            playbackViewModel.seekTo(targetMs)
                            onInteraction()
                        },
                        onDragCancel = {
                            onSetScrubbing(false)
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            onSetScrubProgress((change.position.x / this.size.width).coerceIn(0f, 1f))
                            onInteraction()
                        }
                    )
                }
                .pointerInput(Unit) {
                    detectTapGestures { offset ->
                        val progress = (offset.x / this.size.width).coerceIn(0f, 1f)
                        val targetMs = (progress * durationMs).toLong()
                        playbackViewModel.seekTo(targetMs)
                        onInteraction()
                    }
                },
            contentAlignment = Alignment.BottomStart
        ) {
            val currentFraction = (if (isScrubbing) scrubProgress else rawProgress).coerceIn(0f, 1f)
            val activeWidth = maxWidth * currentFraction

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .height(progressThickness)
                    .background(Color.White.copy(alpha = 0.32f))
            )

            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .width(activeWidth)
                    .height(progressThickness)
                    .background(PlaspamIndigoPrimary)
            )

            val thumbSize = if (isScrubbing) 12.dp else 8.dp
            Box(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .offset(
                        x = (activeWidth - (thumbSize / 2)).coerceIn(
                            0.dp,
                            (maxWidth - thumbSize).coerceAtLeast(0.dp)
                        ),
                        y = -((thumbSize - progressThickness) / 2)
                    )
                    .size(thumbSize)
                    .background(Color.White, CircleShape)
                    .shadow(2.dp, CircleShape)
            )
        }
    }
}
