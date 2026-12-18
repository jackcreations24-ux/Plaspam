package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.os.SystemClock
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.min

/**
 * Inline Video Trimming UI Component for Studio Piblikasyon (Feed Post Creation).
 * Allows users to preview and select a specific segment (`startTrimMs` to `endTrimMs`) of a video
 * before sharing it to their feed, powered by the existing Media3 [ExoPlayer] implementation.
 */
@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FeedVideoTrimmerCard(
    videoUrl: String,
    customThumbnailUrl: String = "",
    onTrimChanged: (trimmedUri: String, startMs: Long, endMs: Long) -> Unit,
    onOpenFullScreenTrimmer: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanBaseUriStr = remember(videoUrl) {
        VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(videoUrl).substringBefore("#")
    }
    val resolvedPlayableUriStr = remember(cleanBaseUriStr) {
        PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUriStr)
    }

    val initialDetectedDurationMs = remember(cleanBaseUriStr, resolvedPlayableUriStr) {
        extractVideoTotalDurationMs(context, cleanBaseUriStr, resolvedPlayableUriStr).coerceAtLeast(3_000L)
    }

    val initialTrimWindow = remember(videoUrl, initialDetectedDurationMs) {
        RecordedVideoBundleHelper.extractTrimWindowMs(videoUrl, initialDetectedDurationMs)
    }

    var totalDurationMs by remember(initialDetectedDurationMs) {
        mutableLongStateOf(initialDetectedDurationMs)
    }
    var startTrimMs by remember(initialTrimWindow) {
        mutableLongStateOf(initialTrimWindow.first)
    }
    var endTrimMs by remember(initialTrimWindow, initialDetectedDurationMs) {
        mutableLongStateOf(min(initialTrimWindow.second, MAX_VIDEO_CUT_DURATION_MS))
    }
    var currentPositionMs by remember(initialTrimWindow) {
        mutableLongStateOf(initialTrimWindow.first)
    }
    var isPlaying by remember { mutableStateOf(false) }
    var isMuted by remember { mutableStateOf(true) }
    var exoRenderedFirstFrame by remember(resolvedPlayableUriStr) { mutableStateOf(false) }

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
                frameCount = 8
            )
        }
    }

    val exoPlayer = remember(resolvedPlayableUriStr) {
        try {
            RecordedVideoBundleHelper.createZeroLatencyExoPlayer(context).apply {
                volume = 0f
                setMediaItem(
                    RecordedVideoBundleHelper.buildClippedMediaItem(
                        rawUriStr = videoUrl,
                        resolvedPlayableUriStr = resolvedPlayableUriStr
                    )
                )
                prepare()
                playWhenReady = false
                addListener(object : Player.Listener {
                    override fun onRenderedFirstFrame() {
                        exoRenderedFirstFrame = true
                    }

                    override fun onPlaybackStateChanged(state: Int) {
                        if (state == Player.STATE_READY) {
                            val dur = duration
                            if (dur > 0 && !RecordedVideoBundleHelper.hasTrimSegment(videoUrl)) {
                                totalDurationMs = dur
                                if (endTrimMs > dur || endTrimMs == 0L) {
                                    endTrimMs = min(dur, MAX_VIDEO_CUT_DURATION_MS)
                                }
                            }
                        } else if (state == Player.STATE_ENDED) {
                            isPlaying = false
                            currentPositionMs = startTrimMs
                            try {
                                seekTo(0L)
                                pause()
                            } catch (_: Exception) {}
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

    fun applyNewTrimRange(newStartMs: Long, newEndMs: Long) {
        val safeTotal = totalDurationMs.coerceAtLeast(1_000L)
        val clampedStart = newStartMs.coerceIn(0L, (safeTotal - 1_000L).coerceAtLeast(0L))
        val clampedEnd = newEndMs
            .coerceIn(clampedStart + 1_000L, safeTotal)
            .coerceAtMost(clampedStart + MAX_VIDEO_CUT_DURATION_MS)
        startTrimMs = clampedStart
        endTrimMs = clampedEnd
        currentPositionMs = clampedStart
        try {
            exoPlayer?.setMediaItem(
                RecordedVideoBundleHelper.buildClippedMediaItem(
                    rawUriStr = videoUrl,
                    resolvedPlayableUriStr = resolvedPlayableUriStr,
                    explicitStartMs = clampedStart,
                    explicitEndMs = clampedEnd
                )
            )
            exoPlayer?.prepare()
            exoPlayer?.seekTo(0L)
        } catch (_: Exception) {}
        val trimmedUri = RecordedVideoBundleHelper.buildTrimmedUri(
            rawUriStr = videoUrl,
            startTrimMs = clampedStart,
            endTrimMs = clampedEnd
        )
        onTrimChanged(trimmedUri, clampedStart, clampedEnd)
    }

    LaunchedEffect(isPlaying, exoPlayer, startTrimMs, endTrimMs) {
        if (isPlaying) {
            var lastTick = SystemClock.elapsedRealtime()
            while (isPlaying) {
                val now = SystemClock.elapsedRealtime()
                val delta = (now - lastTick).coerceIn(16L, 200L)
                lastTick = now
                val nextPos = if (exoRenderedFirstFrame && exoPlayer != null && exoPlayer.isPlaying) {
                    try {
                        (startTrimMs + exoPlayer.currentPosition.coerceAtLeast(0L)).coerceAtMost(endTrimMs)
                    } catch (_: Exception) {
                        currentPositionMs + delta
                    }
                } else {
                    currentPositionMs + delta
                }
                if (nextPos >= endTrimMs) {
                    currentPositionMs = startTrimMs
                    try { exoPlayer?.seekTo(0L) } catch (_: Exception) {}
                } else {
                    currentPositionMs = nextPos
                }
                delay(40L)
            }
        }
    }

    DisposableEffect(exoPlayer) {
        onDispose {
            try {
                exoPlayer?.stop()
                exoPlayer?.release()
            } catch (_: Exception) {}
        }
    }

    val selectedDurationMs = (endTrimMs - startTrimMs).coerceAtLeast(1_000L)

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFF0F172A),
        border = BorderStroke(
            width = 1.dp,
            brush = Brush.horizontalGradient(
                colors = listOf(
                    PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.65f),
                    Color(0xFF38BDF8).copy(alpha = 0.50f),
                    PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.65f)
                )
            )
        ),
        modifier = modifier
            .fillMaxWidth()
            .testTag("feed_video_trimmer_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            FeedVideoTrimmerHeaderRow(
                startTrimMs = startTrimMs,
                endTrimMs = endTrimMs,
                selectedDurationMs = selectedDurationMs,
                onOpenFullScreenTrimmer = onOpenFullScreenTrimmer?.let { callback ->
                    {
                        isPlaying = false
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                        callback()
                    }
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            FeedVideoTrimmerPlayerViewport(
                exoPlayer = exoPlayer,
                exoRenderedFirstFrame = exoRenderedFirstFrame,
                videoUrl = videoUrl,
                customThumbnailUrl = customThumbnailUrl,
                isPlaying = isPlaying,
                isMuted = isMuted,
                currentPositionMs = currentPositionMs,
                totalDurationMs = totalDurationMs,
                onTogglePlayPause = {
                    if (isPlaying) {
                        isPlaying = false
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                    } else {
                        if (currentPositionMs >= endTrimMs || currentPositionMs < startTrimMs) {
                            currentPositionMs = startTrimMs
                            try { exoPlayer?.seekTo(0L) } catch (_: Exception) {}
                        }
                        isPlaying = true
                        try {
                            exoPlayer?.playWhenReady = true
                            exoPlayer?.play()
                        } catch (_: Exception) {}
                    }
                },
                onToggleMute = {
                    isMuted = !isMuted
                    try {
                        exoPlayer?.volume = if (isMuted) 0f else 1f
                    } catch (_: Exception) {}
                }
            )

            Spacer(modifier = Modifier.height(10.dp))

            VideoFilmstripTrimChannel(
                filmstripFrames = filmstripFrames,
                totalDurationMs = totalDurationMs,
                startTrimMs = startTrimMs,
                endTrimMs = endTrimMs,
                currentPositionMs = currentPositionMs,
                channelHeight = 42.dp,
                channelShape = RoundedCornerShape(8.dp),
                channelBackground = Color(0xFF090D1A),
                handleWidth = 14.dp,
                handleGripWidth = 2.dp,
                handleGripHeight = 14.dp,
                frameStrokeWidth = 2.5.dp,
                minEndGapPx = 24f,
                timelineTag = "feed_video_trimmer_timeline",
                filmstripRowTag = null,
                leftHandleTag = "feed_video_trimmer_left_handle",
                rightHandleTag = "feed_video_trimmer_right_handle",
                showEmptyFrameGradient = false,
                onTapPosition = { tappedMs ->
                    currentPositionMs = tappedMs
                    try {
                        exoPlayer?.seekTo((tappedMs - startTrimMs).coerceAtLeast(0L))
                    } catch (_: Exception) {}
                },
                onDragStartDeltaMs = { deltaMs ->
                    val newStart = (startTrimMs + deltaMs).coerceIn(0L, endTrimMs - 1_000L)
                    applyNewTrimRange(newStart, endTrimMs)
                },
                onDragEndDeltaMs = { deltaMs ->
                    val newEnd = (endTrimMs + deltaMs).coerceIn(startTrimMs + 1_000L, totalDurationMs)
                    applyNewTrimRange(startTrimMs, newEnd)
                }
            )

            Spacer(modifier = Modifier.height(6.dp))

            val sliderMax = totalDurationMs.coerceAtLeast(1_000L).toFloat()
            val sliderStart = startTrimMs.toFloat().coerceIn(0f, sliderMax)
            val sliderEnd = endTrimMs.toFloat().coerceIn(sliderStart, sliderMax)

            RangeSlider(
                value = sliderStart..sliderEnd,
                onValueChange = { range ->
                    val rawStart = range.start.toLong().coerceIn(0L, (totalDurationMs - 1_000L).coerceAtLeast(0L))
                    val rawEnd = range.endInclusive.toLong().coerceIn(rawStart + 1_000L, totalDurationMs)
                    applyNewTrimRange(rawStart, rawEnd)
                },
                valueRange = 0f..sliderMax,
                colors = SliderDefaults.colors(
                    thumbColor = Color(0xFF38BDF8),
                    activeTrackColor = PlaspamGlassTokens.PrimaryIndigo,
                    inactiveTrackColor = Color.White.copy(alpha = 0.18f)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(28.dp)
                    .testTag("feed_video_trimmer_range_slider")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Kòmansman: ${formatDurationMs(startTrimMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.testTag("feed_video_trimmer_start_label")
                )
                Text(
                    text = "Fen: ${formatDurationMs(endTrimMs)}",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    ),
                    color = Color.White.copy(alpha = 0.85f),
                    modifier = Modifier.testTag("feed_video_trimmer_end_label")
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            FeedVideoTrimmerPresetsRow(
                startTrimMs = startTrimMs,
                endTrimMs = endTrimMs,
                totalDurationMs = totalDurationMs,
                onSelectPresetDuration = { targetDurMs ->
                    val newEnd = (startTrimMs + targetDurMs).coerceAtMost(totalDurationMs)
                    val newStart = if (newEnd - startTrimMs < 1_000L) 0L else startTrimMs
                    applyNewTrimRange(newStart, (newStart + targetDurMs).coerceAtMost(totalDurationMs))
                },
                onReset = {
                    val resetEnd = min(totalDurationMs, MAX_VIDEO_CUT_DURATION_MS)
                    startTrimMs = 0L
                    endTrimMs = resetEnd
                    currentPositionMs = 0L
                    val cleanWithThumb = if (customThumbnailUrl.isNotBlank()) {
                        VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(cleanBaseUriStr, customThumbnailUrl)
                    } else {
                        cleanBaseUriStr
                    }
                    onTrimChanged(cleanWithThumb, 0L, resetEnd)
                }
            )
        }
    }
}
