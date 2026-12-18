package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.net.Uri
import android.os.SystemClock
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.min

/**
 * Unified Video Trimming Laboratory for Plaspam (used by both Studio Piblikasyon and Private Chat).
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun VideoLaboratoryTrimmer(
    videoUri: Uri,
    onDismiss: () -> Unit,
    onApplyTrim: (trimmedUri: String, startMs: Long, endMs: Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanBaseUriStr = remember(videoUri) { videoUri.toString().substringBefore("#") }
    val resolvedPlayableUriStr = remember(cleanBaseUriStr) {
        PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUriStr)
    }

    val initialDetectedDurationMs = remember(cleanBaseUriStr, resolvedPlayableUriStr) {
        extractVideoTotalDurationMs(context, cleanBaseUriStr, resolvedPlayableUriStr)
    }

    val initialTrimBounds = remember(videoUri, initialDetectedDurationMs) {
        RecordedVideoBundleHelper.extractTrimWindowMs(videoUri.toString(), initialDetectedDurationMs)
    }

    var totalDurationMs by remember(initialDetectedDurationMs) { mutableLongStateOf(initialDetectedDurationMs) }
    var currentPositionMs by remember(initialTrimBounds) { mutableLongStateOf(initialTrimBounds.first) }
    var isPlaying by remember { mutableStateOf(false) }
    var exoRenderedFirstFrame by remember(resolvedPlayableUriStr) { mutableStateOf(false) }

    var startTrimMs by remember(initialTrimBounds) { mutableLongStateOf(initialTrimBounds.first) }
    var endTrimMs by remember(initialTrimBounds, initialDetectedDurationMs) {
        mutableLongStateOf(min(initialTrimBounds.second, MAX_VIDEO_CUT_DURATION_MS))
    }

    val recordedPlaybackFrames by produceState<List<Bitmap>>(
        initialValue = remember(cleanBaseUriStr) {
            RecordedVideoBundleHelper.loadRecordedVideoFrames(context, cleanBaseUriStr)
        },
        key1 = cleanBaseUriStr
    ) {
        if (value.isEmpty()) {
            value = withContext(Dispatchers.IO) {
                RecordedVideoBundleHelper.loadRecordedVideoFrames(context, cleanBaseUriStr)
            }
        }
    }

    val companionVoicePlayer = remember(cleanBaseUriStr) {
        RecordedVideoBundleHelper.loadRecordedVoicePlayer(context, cleanBaseUriStr)
    }

    val filmstripFrames by produceState<List<Bitmap>>(
        initialValue = emptyList(),
        key1 = cleanBaseUriStr,
        key2 = totalDurationMs
    ) {
        value = withContext(Dispatchers.IO) {
            extractVideoFilmstripFrames(
                context = context,
                rawUriStr = cleanBaseUriStr,
                resolvedUriStr = resolvedPlayableUriStr,
                durationMs = totalDurationMs,
                frameCount = 10
            )
        }
    }

    val exoPlayer = remember(resolvedPlayableUriStr) {
        try {
            val resolvedUri = Uri.parse(resolvedPlayableUriStr)
            RecordedVideoBundleHelper.createZeroLatencyExoPlayer(context).apply {
                setMediaItem(MediaItem.fromUri(resolvedUri))
                prepare()
                playWhenReady = false
                addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        exoRenderedFirstFrame = true
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            val dur = duration
                            if (dur > 0) {
                                totalDurationMs = dur
                                if (endTrimMs > dur || endTrimMs == 0L || endTrimMs == 30_000L) {
                                    endTrimMs = min(dur, MAX_VIDEO_CUT_DURATION_MS)
                                }
                            }
                        }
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

    LaunchedEffect(isPlaying, exoPlayer, exoRenderedFirstFrame, startTrimMs, endTrimMs) {
        if (isPlaying) {
            var lastWallTick = SystemClock.elapsedRealtime()
            while (isPlaying) {
                val now = SystemClock.elapsedRealtime()
                val deltaMs = (now - lastWallTick).coerceIn(16L, 200L)
                lastWallTick = now

                val nextPos = if (exoRenderedFirstFrame && exoPlayer != null && exoPlayer.isPlaying) {
                    try {
                        exoPlayer.currentPosition.coerceAtLeast(startTrimMs)
                    } catch (_: Exception) {
                        currentPositionMs + deltaMs
                    }
                } else {
                    currentPositionMs + deltaMs
                }

                if (nextPos >= endTrimMs) {
                    try {
                        exoPlayer?.seekTo(startTrimMs)
                        exoPlayer?.pause()
                    } catch (_: Exception) {}
                    try {
                        companionVoicePlayer?.pause()
                        companionVoicePlayer?.seekTo(startTrimMs.toInt())
                    } catch (_: Exception) {}
                    isPlaying = false
                    currentPositionMs = startTrimMs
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
            try {
                exoPlayer?.stop()
                exoPlayer?.release()
            } catch (_: Exception) {}
        }
    }

    BackHandler {
        try { companionVoicePlayer?.pause() } catch (_: Exception) {}
        try { exoPlayer?.pause() } catch (_: Exception) {}
        onDismiss()
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0B1021),
                        Color(0xFF131C38),
                        Color(0xFF090D1A)
                    )
                )
            )
            .testTag("video_laboratory_root")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
        ) {
            VideoLabTopBar(
                onClose = {
                    try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                    try { exoPlayer?.pause() } catch (_: Exception) {}
                    onDismiss()
                },
                onApply = {
                    try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                    try { exoPlayer?.pause() } catch (_: Exception) {}
                    val selectedDuration = (endTrimMs - startTrimMs).coerceAtLeast(1000L)
                    val finalUri = RecordedVideoBundleHelper.buildTrimmedUri(
                        rawUriStr = videoUri.toString(),
                        startTrimMs = startTrimMs,
                        endTrimMs = endTrimMs
                    )
                    Toast.makeText(
                        context,
                        "Videyo koupe avèk siksè (${formatDurationMs(selectedDuration)})!",
                        Toast.LENGTH_SHORT
                    ).show()
                    onApplyTrim(finalUri, startTrimMs, endTrimMs)
                }
            )

            VideoLabPreviewViewport(
                videoUri = videoUri,
                exoPlayer = exoPlayer,
                exoRenderedFirstFrame = exoRenderedFirstFrame,
                recordedPlaybackFrames = recordedPlaybackFrames,
                filmstripFrames = filmstripFrames,
                currentPositionMs = currentPositionMs,
                totalDurationMs = totalDurationMs,
                isPlaying = isPlaying,
                onTogglePlayPause = {
                    if (isPlaying) {
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                        try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                        isPlaying = false
                    } else {
                        if (currentPositionMs >= endTrimMs || currentPositionMs < startTrimMs) {
                            currentPositionMs = startTrimMs
                            try { exoPlayer?.seekTo(startTrimMs) } catch (_: Exception) {}
                        }
                        try {
                            companionVoicePlayer?.seekTo(currentPositionMs.toInt())
                            companionVoicePlayer?.start()
                        } catch (_: Exception) {}
                        try { exoPlayer?.play() } catch (_: Exception) {}
                        isPlaying = true
                    }
                },
                modifier = Modifier.weight(1f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    val selectedDur = (endTrimMs - startTrimMs).coerceAtLeast(0L)
                    val isExceeded = selectedDur > MAX_VIDEO_CUT_DURATION_MS
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isExceeded) {
                            Color(0xFFEF4444).copy(alpha = 0.22f)
                        } else {
                            PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.25f)
                        },
                        border = BorderStroke(
                            1.dp,
                            if (isExceeded) Color(0xFFEF4444) else Color(0xFF38BDF8).copy(alpha = 0.65f)
                        )
                    ) {
                        Text(
                            text = "Dire: ${formatDurationMs(selectedDur)}",
                            color = if (isExceeded) Color(0xFFFF6B6B) else Color(0xFF7DD3FC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .padding(horizontal = 12.dp, vertical = 4.dp)
                                .testTag("video_trimmer_duration_label")
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                VideoFilmstripTrimChannel(
                    filmstripFrames = filmstripFrames,
                    totalDurationMs = totalDurationMs,
                    startTrimMs = startTrimMs,
                    endTrimMs = endTrimMs,
                    currentPositionMs = currentPositionMs,
                    channelHeight = 48.dp,
                    channelShape = RectangleShape,
                    channelBackground = Color(0xFF0F172A),
                    handleWidth = 16.dp,
                    handleGripWidth = 2.5.dp,
                    handleGripHeight = 16.dp,
                    frameStrokeWidth = 3.dp,
                    minEndGapPx = 30f,
                    timelineTag = "video_trimmer_timeline",
                    filmstripRowTag = "video_trimmer_filmstrip_row",
                    leftHandleTag = "video_trimmer_left_handle",
                    rightHandleTag = "video_trimmer_right_handle",
                    showEmptyFrameGradient = true,
                    onTapPosition = { tappedMs ->
                        currentPositionMs = tappedMs
                        try { exoPlayer?.seekTo(tappedMs) } catch (_: Exception) {}
                        try { companionVoicePlayer?.seekTo(tappedMs.toInt()) } catch (_: Exception) {}
                    },
                    onDragStartDeltaMs = { deltaMs ->
                        val newStart = (startTrimMs + deltaMs).coerceIn(0L, endTrimMs - 1000L)
                        if (endTrimMs - newStart <= MAX_VIDEO_CUT_DURATION_MS) {
                            startTrimMs = newStart
                            currentPositionMs = newStart
                            try { exoPlayer?.seekTo(newStart) } catch (_: Exception) {}
                            try { companionVoicePlayer?.seekTo(newStart.toInt()) } catch (_: Exception) {}
                        }
                    },
                    onDragEndDeltaMs = { deltaMs ->
                        val newEnd = (endTrimMs + deltaMs).coerceIn(startTrimMs + 1000L, totalDurationMs)
                        endTrimMs = if (newEnd - startTrimMs <= MAX_VIDEO_CUT_DURATION_MS) {
                            newEnd
                        } else {
                            startTrimMs + MAX_VIDEO_CUT_DURATION_MS
                        }
                        try { exoPlayer?.seekTo(endTrimMs) } catch (_: Exception) {}
                        try { companionVoicePlayer?.seekTo(endTrimMs.toInt()) } catch (_: Exception) {}
                        currentPositionMs = endTrimMs
                    }
                )
            }
        }
    }
}
