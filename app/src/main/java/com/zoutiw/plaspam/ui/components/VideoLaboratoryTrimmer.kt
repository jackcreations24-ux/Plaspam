package com.zoutiw.plaspam.ui.components


import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// Maximum allowable video duration: 3 minutes 50 seconds (230,000 ms)
const val MAX_VIDEO_CUT_DURATION_MS = 230_000L

/**
 * Helper to format milliseconds to MM:SS
 */
fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

/**
 * Unified Video Trimming Laboratory for Plaspam (used by both Studio Piblikasyon and Private Chat).
 *
 * Features:
 * - Harmonized 3D Glassmorphism Indigo/Violet/Cyan theme matching Plaspam.
 * - Full-length multi-frame video filmstrip preview rendered directly inside the timeline channel.
 * - Interactive tap-and-drag scrubbing plus left/right tactile trim brackets (no extra preset buttons).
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
        com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUriStr)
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

    // Trim window boundaries in ms
    var startTrimMs by remember(initialTrimBounds) { mutableLongStateOf(initialTrimBounds.first) }
    var endTrimMs by remember(initialTrimBounds, initialDetectedDurationMs) {
        mutableLongStateOf(min(initialTrimBounds.second, MAX_VIDEO_CUT_DURATION_MS))
    }

    // Load real captured multi-frame sequence if this video was recorded with Plaspam Camera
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

    // Companion recorded voice audio player (for videos recorded with Plaspam Camera)
    val companionVoicePlayer = remember(cleanBaseUriStr) {
        RecordedVideoBundleHelper.loadRecordedVoicePlayer(context, cleanBaseUriStr)
    }

    // Extract real equidistant video frames across the full length of the video for the timeline channel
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

    // Media3 ExoPlayer instance configured for zero-latency startup & frame-accurate scrubbing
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

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
                        exoRenderedFirstFrame = false
                    }
                })
            }
        } catch (_: Exception) {
            null
        }
    }

    // Smooth 30fps playhead tracking loop (zero re-seek jitter)
    LaunchedEffect(isPlaying, exoPlayer, exoRenderedFirstFrame, startTrimMs, endTrimMs) {
        if (isPlaying) {
            var lastWallTick = android.os.SystemClock.elapsedRealtime()
            while (isPlaying) {
                val now = android.os.SystemClock.elapsedRealtime()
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
            try {
                companionVoicePlayer?.release()
            } catch (_: Exception) {}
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

    // Harmonized Plaspam 3D Glassmorphism Studio Backdrop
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
            // ========================================================
            // 1. TOP HEADER: Close Orb, Title & Harmonized Apply Button
            // ========================================================
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = {
                        try { companionVoicePlayer?.pause() } catch (_: Exception) {}
                        try { exoPlayer?.pause() } catch (_: Exception) {}
                        onDismiss()
                    },
                    modifier = Modifier
                        .size(40.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Fèmen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                Text(
                    text = "Koupe Videyo (Cut)",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 16.sp
                    ),
                    color = Color.White
                )

                Button(
                    onClick = {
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
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = PlaspamGlassTokens.PrimaryIndigo,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    modifier = Modifier
                        .height(38.dp)
                        .shadow(6.dp, RoundedCornerShape(14.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color.White.copy(alpha = 0.45f),
                                    PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.55f)
                                )
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .testTag("video_trimmer_apply_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Aplike",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }
            }

            // ========================================================
            // 2. EDGE-TO-EDGE FULL-WIDTH VIDEO PREVIEW PLAYER VIEWPORT (0 HORIZONTAL PADDING, NO ROUNDED CORNERS)
            // ========================================================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(vertical = 4.dp)
                    .clip(androidx.compose.ui.graphics.RectangleShape)
                    .background(Color(0xFF050811))
                    .testTag("video_trimmer_preview_viewport"),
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
                                resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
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

                // Display high-res preview frame for recorded camera bundles, while paused/scrubbing,
                // or before ExoPlayer renders its first hardware frame (guarantees 100% non-black preview)
                val activeDisplayFrames = if (recordedPlaybackFrames.isNotEmpty()) {
                    recordedPlaybackFrames
                } else {
                    filmstripFrames
                }
                val activePreviewBitmap = remember(activeDisplayFrames, currentPositionMs, totalDurationMs) {
                    RecordedVideoBundleHelper.frameForPosition(
                        frames = activeDisplayFrames,
                        positionMs = currentPositionMs,
                        startMs = 0L,
                        endMs = totalDurationMs
                    )
                }
                val cachedPreviewImageBitmap = remember(activePreviewBitmap) {
                    activePreviewBitmap?.asImageBitmap()
                }
                val shouldShowFrameOverlay = (!exoRenderedFirstFrame || exoPlayer == null) && cachedPreviewImageBitmap != null
                if (shouldShowFrameOverlay && cachedPreviewImageBitmap != null) {
                    Image(
                        bitmap = cachedPreviewImageBitmap,
                        contentDescription = "Preview videyo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("video_trimmer_active_frame_preview")
                    )
                } else if (!exoRenderedFirstFrame && cachedPreviewImageBitmap == null) {
                    AsyncImage(
                        model = videoUri.toString(),
                        contentDescription = "Preview videyo",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Play / Pause Overlay Center Button
                Box(
                    modifier = Modifier
                        .size(58.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.78f),
                                    Color(0xFF0F172A).copy(alpha = 0.82f)
                                )
                            )
                        )
                        .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .clickable {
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
                        }
                        .testTag("video_trimmer_play_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Poz" else "Jwe",
                        tint = Color.White,
                        modifier = Modifier.size(30.dp)
                    )
                }

                // Current scrubber time badge on bottom left of player
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.78f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(12.dp)
                ) {
                    Text(
                        text = "${formatDurationMs(currentPositionMs)} / ${formatDurationMs(totalDurationMs)}",
                        color = Color.White,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            // ========================================================
            // 3. FULL-LENGTH VIDEO FILMSTRIP PREVIEW CHANNEL
            // ========================================================
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                // Selected Duration Readout Row (centered duration badge only, no start/end timestamps)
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

                // Interactive Full-Length Video Filmstrip Channel (48.dp height, sharp rectangular edges like WhatsApp)
                BoxWithConstraints(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RectangleShape)
                        .background(Color(0xFF0F172A))
                        .border(
                            width = 1.dp,
                            color = Color.White.copy(alpha = 0.16f),
                            shape = RectangleShape
                        )
                        .pointerInput(totalDurationMs, startTrimMs, endTrimMs) {
                            detectTapGestures { tapOffset ->
                                val widthPx = size.width.toFloat().coerceAtLeast(1f)
                                val tappedMs = ((tapOffset.x / widthPx) * totalDurationMs.toFloat())
                                    .toLong()
                                    .coerceIn(startTrimMs, endTrimMs)
                                currentPositionMs = tappedMs
                                try { exoPlayer?.seekTo(tappedMs) } catch (_: Exception) {}
                                try { companionVoicePlayer?.seekTo(tappedMs.toInt()) } catch (_: Exception) {}
                            }
                        }
                        .testTag("video_trimmer_timeline")
                ) {
                    val trackWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                    val totalMsSafe = totalDurationMs.coerceAtLeast(1000L).toFloat()

                    // Real Video Frame-by-Frame Filmstrip across the entire video length
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("video_trimmer_filmstrip_row"),
                        horizontalArrangement = Arrangement.spacedBy(1.dp)
                    ) {
                        val frames = filmstripFrames
                        val slotCount = frames.size.coerceAtLeast(8)
                        repeat(slotCount) { idx ->
                            val frameBmp = frames.getOrNull(idx)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(Color(0xFF1E293B)),
                                contentAlignment = Alignment.Center
                            ) {
                                if (frameBmp != null) {
                                    Image(
                                        bitmap = frameBmp.asImageBitmap(),
                                        contentDescription = null,
                                        contentScale = ContentScale.Crop,
                                        modifier = Modifier.fillMaxSize()
                                    )
                                } else {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .background(
                                                Brush.verticalGradient(
                                                    listOf(
                                                        Color(0xFF1E293B),
                                                        Color(0xFF312E81).copy(alpha = 0.70f),
                                                        Color(0xFF0F172A)
                                                    )
                                                )
                                            )
                                    )
                                }
                            }
                        }
                    }

                    // Calculate pixel bounds of the active trim window
                    val startX = (startTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(0f, trackWidthPx)
                    val endX = (endTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX + 30f, trackWidthPx)
                    val playheadX = (currentPositionMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX, endX)

                    // Dimmed overlays outside the trim window + Harmonized Indigo-Cyan Trim Frame & Playhead
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        // Left trimmed-out dimmed region
                        if (startX > 0f) {
                            drawRect(
                                color = Color(0xFF050811).copy(alpha = 0.72f),
                                topLeft = Offset(0f, 0f),
                                size = Size(startX, size.height)
                            )
                        }

                        // Right trimmed-out dimmed region
                        if (endX < size.width) {
                            drawRect(
                                color = Color(0xFF050811).copy(alpha = 0.72f),
                                topLeft = Offset(endX, 0f),
                                size = Size(size.width - endX, size.height)
                            )
                        }

                        // Active Trim Window Border (3.dp thickness, simple sharp rectangular frame like WhatsApp, zero rounded corners)
                        drawRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.PrimaryIndigo,
                                    Color(0xFF38BDF8),
                                    PlaspamGlassTokens.SecondaryViolet
                                ),
                                startX = startX,
                                endX = endX
                            ),
                            topLeft = Offset(startX, 1.5.dp.toPx()),
                            size = Size((endX - startX).coerceAtLeast(1f), size.height - 3.dp.toPx()),
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Luminous White Playhead Needle (2.dp simple line like WhatsApp)
                        drawLine(
                            color = Color.White,
                            start = Offset(playheadX, 0f),
                            end = Offset(playheadX, size.height),
                            strokeWidth = 2.dp.toPx()
                        )
                    }

                    // Interactive Left Bracket Handle (sleek rectangular handle like WhatsApp, zero rounded corners)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset(startX.roundToInt(), 0) }
                            .width(16.dp)
                            .fillMaxHeight()
                            .clip(RectangleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet
                                    )
                                )
                            )
                            .pointerInput(totalDurationMs) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                                    val newStart = (startTrimMs + deltaMs).coerceIn(0L, endTrimMs - 1000L)
                                    if (endTrimMs - newStart <= MAX_VIDEO_CUT_DURATION_MS) {
                                        startTrimMs = newStart
                                        currentPositionMs = newStart
                                        try { exoPlayer?.seekTo(newStart) } catch (_: Exception) {}
                                        try { companionVoicePlayer?.seekTo(newStart.toInt()) } catch (_: Exception) {}
                                    }
                                }
                            }
                            .testTag("video_trimmer_left_handle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(16.dp)
                                .background(Color.White.copy(alpha = 0.95f))
                        )
                    }

                    // Interactive Right Bracket Handle (sleek rectangular handle like WhatsApp, zero rounded corners)
                    Box(
                        modifier = Modifier
                            .offset { IntOffset((endX - 16.dp.toPx()).roundToInt(), 0) }
                            .width(16.dp)
                            .fillMaxHeight()
                            .clip(RectangleShape)
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet
                                    )
                                )
                            )
                            .pointerInput(totalDurationMs) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                                    val newEnd = (endTrimMs + deltaMs).coerceIn(startTrimMs + 1000L, totalDurationMs)
                                    if (newEnd - startTrimMs <= MAX_VIDEO_CUT_DURATION_MS) {
                                        endTrimMs = newEnd
                                    } else {
                                        endTrimMs = startTrimMs + MAX_VIDEO_CUT_DURATION_MS
                                    }
                                    try { exoPlayer?.seekTo(endTrimMs) } catch (_: Exception) {}
                                    try { companionVoicePlayer?.seekTo(endTrimMs.toInt()) } catch (_: Exception) {}
                                    currentPositionMs = endTrimMs
                                }
                            }
                            .testTag("video_trimmer_right_handle"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(2.5.dp)
                                .height(16.dp)
                                .background(Color.White.copy(alpha = 0.95f))
                        )
                    }
                }
            }
        }
    }
}

/**
 * Shared helper for resolving recorded camera video bundles (captured multi-frame sequences,
 * companion 12kHz PCM/WAV voice tracks, `#t=start,end` trim bounds, and exact `_dur<N>ms` metadata)
 * across VideoLaboratoryTrimmer, MessagingScreen, PostCard, and WatchModeScreen.
 */
object RecordedVideoBundleHelper {

    fun extractBaseName(uriStr: String): String {
        val clean = cleanUriPath(uriStr)
        val fileName = try {
            Uri.parse(clean).lastPathSegment.orEmpty().ifBlank { clean.substringAfterLast("/") }
        } catch (_: Exception) {
            clean.substringAfterLast("/")
        }
        return fileName.substringBeforeLast(".")
    }

    fun isRecordedCameraVideoUri(context: Context, uriStr: String): Boolean {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return false
        if (baseName.startsWith("chat_camera_video_", ignoreCase = true)) return true
        val frame0 = java.io.File(context.cacheDir, "${baseName}_frame_0.jpg")
        val frameSingle = java.io.File(context.cacheDir, "${baseName}_frame.jpg")
        return frame0.exists() || frameSingle.exists()
    }

    fun extractTrimWindowMs(uriStr: String, totalDurationMs: Long): Pair<Long, Long> {
        val safeTotal = totalDurationMs.coerceAtLeast(1000L)
        if (uriStr.contains("#t=")) {
            val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val rawStart = parts[0].toDoubleOrNull() ?: 0.0
                val rawEnd = parts[1].toDoubleOrNull() ?: 0.0
                if (rawEnd > rawStart) {
                    val startMs = if (rawEnd > 1000.0) rawStart.toLong() else (rawStart * 1000.0).toLong()
                    val endMs = if (rawEnd > 1000.0) rawEnd.toLong() else (rawEnd * 1000.0).toLong()
                    val clampedStart = startMs.coerceIn(0L, (safeTotal - 500L).coerceAtLeast(0L))
                    val clampedEnd = endMs.coerceIn(clampedStart + 500L, max(safeTotal, endMs))
                    return clampedStart to clampedEnd
                }
            }
        }
        return 0L to safeTotal
    }

    fun hasTrimSegment(uriStr: String): Boolean {
        if (!uriStr.contains("#t=")) return false
        val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
        if (parts.size < 2) return false
        val rawStart = parts[0].toDoubleOrNull() ?: return false
        val rawEnd = parts[1].toDoubleOrNull() ?: return false
        return rawEnd > rawStart
    }

    fun formatTrimSegmentLabel(uriStr: String): String {
        if (!hasTrimSegment(uriStr)) return ""
        val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
        val rawStart = parts.getOrNull(0)?.toDoubleOrNull() ?: 0.0
        val rawEnd = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0
        val startMs = if (rawEnd > 1000.0) rawStart.toLong() else (rawStart * 1000.0).toLong()
        val endMs = if (rawEnd > 1000.0) rawEnd.toLong() else (rawEnd * 1000.0).toLong()
        return "${formatDurationMs(startMs)} - ${formatDurationMs(endMs)}"
    }

    fun buildTrimmedUri(
        rawUriStr: String,
        startTrimMs: Long,
        endTrimMs: Long
    ): String {
        val cleanBase = rawUriStr.substringBefore("#")
        val existingThumb = VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(rawUriStr)
        val safeStartMs = startTrimMs.coerceAtLeast(0L)
        val safeEndMs = max(safeStartMs + 1000L, endTrimMs)
        val startSec = safeStartMs / 1000L
        val endSec = max(startSec + 1L, (safeEndMs + 500L) / 1000L)
        val trimmedWithFragment = "$cleanBase#t=$startSec,$endSec"
        return if (existingThumb.isNotBlank()) {
            VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(trimmedWithFragment, existingThumb)
        } else {
            trimmedWithFragment
        }
    }

    fun buildClippedMediaItem(
        rawUriStr: String,
        resolvedPlayableUriStr: String,
        explicitStartMs: Long = -1L,
        explicitEndMs: Long = -1L
    ): MediaItem {
        var clipStartMs = 0L
        var clipEndMs = 0L
        if (explicitStartMs >= 0L && explicitEndMs > explicitStartMs) {
            clipStartMs = explicitStartMs
            clipEndMs = explicitEndMs
        } else if (rawUriStr.contains("#t=")) {
            val parts = rawUriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val s = parts[0].toDoubleOrNull() ?: 0.0
                val e = parts[1].toDoubleOrNull() ?: 0.0
                if (e > s) {
                    clipStartMs = if (e > 1000.0) s.toLong() else (s * 1000.0).toLong()
                    clipEndMs = if (e > 1000.0) e.toLong() else (e * 1000.0).toLong()
                }
            }
        }
        val builder = MediaItem.Builder().setUri(resolvedPlayableUriStr)
        if (clipEndMs > clipStartMs) {
            builder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clipStartMs)
                    .setEndPositionMs(clipEndMs)
                    .build()
            )
        }
        return builder.build()
    }

    fun extractAccurateVideoDurationMs(
        context: Context,
        rawUriStr: String,
        resolvedUriStr: String = rawUriStr,
        respectTrimFragment: Boolean = false
    ): Long {
        if (respectTrimFragment && rawUriStr.contains("#t=")) {
            val parts = rawUriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val rawStart = parts[0].toDoubleOrNull() ?: 0.0
                val rawEnd = parts[1].toDoubleOrNull() ?: 0.0
                if (rawEnd > rawStart) {
                    val durMs = if (rawEnd > 1000.0) {
                        (rawEnd - rawStart).toLong()
                    } else {
                        ((rawEnd - rawStart) * 1000.0).toLong()
                    }
                    if (durMs >= 1000L) return durMs
                }
            }
        }

        // 1. Check if the recorded video URI encodes the exact recorded duration (_dur<N>ms.mp4)
        val durRegex = Regex("_dur(\\d+)ms", RegexOption.IGNORE_CASE)
        val match = durRegex.find(rawUriStr) ?: durRegex.find(resolvedUriStr)
        val encodedDurMs = match?.groupValues?.getOrNull(1)?.toLongOrNull()

        // 2. Check companion metadata file if present
        val baseName = extractBaseName(rawUriStr)
        val metaDurMs = try {
            val metaFile = java.io.File(context.cacheDir, "${baseName}_meta.txt")
            if (metaFile.exists()) {
                metaFile.readLines()
                    .firstOrNull { it.startsWith("durationMs=") }
                    ?.substringAfter("durationMs=")
                    ?.trim()
                    ?.toLongOrNull()
            } else null
        } catch (_: Exception) {
            null
        }

        val retriever = MediaMetadataRetriever()
        return try {
            val configured = configureRetrieverForVideoUri(context, retriever, cleanUriPath(rawUriStr), cleanUriPath(resolvedUriStr))
            val dur = if (configured) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } else 0L
            when {
                encodedDurMs != null && encodedDurMs > 0L -> encodedDurMs
                metaDurMs != null && metaDurMs > 0L -> metaDurMs
                dur > 0L -> dur
                else -> 15_000L
            }
        } catch (_: Exception) {
            when {
                encodedDurMs != null && encodedDurMs > 0L -> encodedDurMs
                metaDurMs != null && metaDurMs > 0L -> metaDurMs
                else -> 15_000L
            }
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    private val framesMemoryCache = android.util.LruCache<String, List<Bitmap>>(12)

    /**
     * Builds a zero-latency, production-grade [ExoPlayer] configured for instantaneous local/cached
     * startup (< 80ms buffer threshold) and frame-accurate `CLOSEST_SYNC` scrubbing.
     */
    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    fun createZeroLatencyExoPlayer(context: Context): ExoPlayer {
        val loadControl = androidx.media3.exoplayer.DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                1_500,  // minBufferMs
                15_000, // maxBufferMs
                80,     // bufferForPlaybackMs (instant startup)
                160     // bufferForPlaybackAfterRebufferMs
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        return ExoPlayer.Builder(context.applicationContext)
            .setLoadControl(loadControl)
            .setSeekParameters(androidx.media3.exoplayer.SeekParameters.CLOSEST_SYNC)
            .build()
    }

    fun loadRecordedVideoFrames(context: Context, uriStr: String): List<Bitmap> {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return emptyList()
        framesMemoryCache.get(baseName)?.takeIf { it.isNotEmpty() }?.let { return it }

        val frames = mutableListOf<Bitmap>()
        try {
            for (idx in 0 until 24) {
                val frameFile = java.io.File(context.cacheDir, "${baseName}_frame_$idx.jpg")
                if (!frameFile.exists() || frameFile.length() == 0L) break
                val decoded = android.graphics.BitmapFactory.decodeFile(frameFile.absolutePath)
                if (decoded != null) {
                    frames.add(decoded)
                }
            }
            if (frames.isEmpty()) {
                val singleFrameFile = java.io.File(context.cacheDir, "${baseName}_frame.jpg")
                if (singleFrameFile.exists() && singleFrameFile.length() > 0L) {
                    val decoded = android.graphics.BitmapFactory.decodeFile(singleFrameFile.absolutePath)
                    if (decoded != null) {
                        frames.add(decoded)
                    }
                }
            }
        } catch (_: Exception) {}
        if (frames.isNotEmpty()) {
            framesMemoryCache.put(baseName, frames)
        }
        return frames
    }

    fun loadRecordedVoicePlayer(context: Context, uriStr: String): LocalWavAudioPlayer? {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return null
        return try {
            val voiceFile = java.io.File(context.cacheDir, "${baseName}_voice.wav")
            if (voiceFile.exists() && voiceFile.length() > 44L) {
                LocalWavAudioPlayer.fromFile(voiceFile)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun frameForPosition(
        frames: List<Bitmap>,
        positionMs: Long,
        startMs: Long = 0L,
        endMs: Long
    ): Bitmap? {
        if (frames.isEmpty()) return null
        if (frames.size == 1) return frames.first()
        val span = (endMs - startMs).coerceAtLeast(1L)
        val relative = (positionMs - startMs).coerceIn(0L, span)
        val fraction = relative.toFloat() / span.toFloat()
        val index = (fraction * (frames.size - 1)).roundToInt().coerceIn(0, frames.lastIndex)
        return frames[index]
    }
}

private fun configureRetrieverForVideoUri(
    context: Context,
    retriever: MediaMetadataRetriever,
    rawUriStr: String,
    resolvedUriStr: String
): Boolean {
    val candidates = listOf(rawUriStr, resolvedUriStr).distinct()
    for (candidate in candidates) {
        try {
            when {
                candidate.startsWith("file:///android_asset/") -> {
                    val assetPath = candidate.removePrefix("file:///android_asset/")
                    context.assets.openFd(assetPath).use { afd ->
                        retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                    return true
                }
                candidate.startsWith("file://") -> {
                    val parsed = Uri.parse(candidate)
                    val path = parsed.path
                    if (!path.isNullOrBlank()) {
                        retriever.setDataSource(path)
                    } else {
                        retriever.setDataSource(context, parsed)
                    }
                    return true
                }
                candidate.startsWith("content://") || candidate.startsWith("android.resource://") -> {
                    retriever.setDataSource(context, Uri.parse(candidate))
                    return true
                }
                candidate.startsWith("http://") || candidate.startsWith("https://") -> {
                    retriever.setDataSource(candidate, HashMap())
                    return true
                }
                else -> {
                    retriever.setDataSource(context, Uri.parse(candidate))
                    return true
                }
            }
        } catch (_: Exception) {
            // Try next candidate
        }
    }
    return false
}

private fun extractVideoTotalDurationMs(
    context: Context,
    rawUriStr: String,
    resolvedUriStr: String
): Long = RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
    context = context,
    rawUriStr = rawUriStr,
    resolvedUriStr = resolvedUriStr,
    respectTrimFragment = false
)

/**
 * Samples [frameCount] equidistant frames across the entire duration of the video so the user
 * can visually inspect the video's progression inside the timeline channel.
 */
private fun extractVideoFilmstripFrames(
    context: Context,
    rawUriStr: String,
    resolvedUriStr: String,
    durationMs: Long,
    frameCount: Int
): List<Bitmap> {
    // 1. Prefer real multi-frame sequence captured during Plaspam Camera video recording
    val recordedFrames = RecordedVideoBundleHelper.loadRecordedVideoFrames(context, rawUriStr)
    if (recordedFrames.isNotEmpty()) {
        val results = mutableListOf<Bitmap>()
        for (i in 0 until frameCount) {
            val fraction = i.toFloat() / (frameCount - 1).coerceAtLeast(1).toFloat()
            val idx = (fraction * (recordedFrames.size - 1)).roundToInt().coerceIn(0, recordedFrames.lastIndex)
            val src = recordedFrames[idx]
            val scaled = Bitmap.createScaledBitmap(src, 120, 160, true)
            results.add(scaled)
        }
        return results
    }

    val results = mutableListOf<Bitmap>()
    val retriever = MediaMetadataRetriever()
    try {
        val configured = configureRetrieverForVideoUri(context, retriever, rawUriStr, resolvedUriStr)
        if (configured) {
            val safeDurationUs = (durationMs.coerceAtLeast(1000L)) * 1000L
            for (i in 0 until frameCount) {
                val fraction = i.toFloat() / (frameCount - 1).coerceAtLeast(1).toFloat()
                val timeUs = (safeDurationUs * fraction).toLong()
                val rawFrame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                if (rawFrame != null) {
                    val scaled = Bitmap.createScaledBitmap(rawFrame, 120, 160, true)
                    results.add(scaled)
                }
            }
        }
    } catch (_: Exception) {
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }

    if (results.isEmpty()) {
        // Fallback untitled visual filmstrip frames when running in headless JVM tests
        for (i in 0 until frameCount) {
            results.add(createFallbackFilmstripFrame(i, frameCount))
        }
    }
    return results
}

private fun cleanUriPath(uriStr: String): String = uriStr.substringBefore("#").substringBefore("?")

private fun createFallbackFilmstripFrame(index: Int, total: Int): Bitmap {
    val bmp = Bitmap.createBitmap(96, 128, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val progress = index.toFloat() / total.coerceAtLeast(1).toFloat()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f,
            0f,
            0f,
            128f,
            intArrayOf(
                0xFF1E1B4B.toInt(),
                0xFF4F46E5.toInt(),
                0xFF0EA5E9.toInt()
            ),
            floatArrayOf(0f, 0.5f + progress * 0.25f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, 96f, 128f, paint)
    return bmp
}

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
        com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(cleanBaseUriStr)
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

    // Media3 ExoPlayer instance using the existing zero-latency ExoPlayer builder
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

                    override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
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
            var lastTick = android.os.SystemClock.elapsedRealtime()
            while (isPlaying) {
                val now = android.os.SystemClock.elapsedRealtime()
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
                    try {
                        exoPlayer?.seekTo(0L)
                    } catch (_: Exception) {}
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
            // 1. Header Row: Title + Selected Duration & Range Badges + Fullscreen Action
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .clip(CircleShape)
                            .background(PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.ContentCut,
                            contentDescription = "Koupe Segman Videyo",
                            tint = Color(0xFF38BDF8),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Koupe Segman Videyo",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.5.sp
                            ),
                            color = Color.White
                        )
                        Text(
                            text = "${formatDurationMs(startTrimMs)} - ${formatDurationMs(endTrimMs)}",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 10.5.sp
                            ),
                            color = Color(0xFF7DD3FC),
                            modifier = Modifier.testTag("feed_video_trimmer_range_badge")
                        )
                    }
                }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.30f),
                        border = BorderStroke(1.dp, Color(0xFF38BDF8).copy(alpha = 0.65f))
                    ) {
                        Text(
                            text = "Dire: ${formatDurationMs(selectedDurationMs)}",
                            color = Color(0xFF7DD3FC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier
                                .padding(horizontal = 9.dp, vertical = 4.dp)
                                .testTag("feed_video_trimmer_duration_badge")
                        )
                    }

                    if (onOpenFullScreenTrimmer != null) {
                        IconButton(
                            onClick = {
                                isPlaying = false
                                try { exoPlayer?.pause() } catch (_: Exception) {}
                                onOpenFullScreenTrimmer()
                            },
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.10f))
                                .testTag("feed_video_trimmer_fullscreen_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Fullscreen,
                                contentDescription = "Ouvri trimmer plein ekran",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 2. Media3 ExoPlayer Video Preview Viewport
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0xFF050811))
                    .testTag("feed_video_trimmer_player_view"),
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
                                resizeMode = androidx.media3.ui.AspectRatioFrameLayout.RESIZE_MODE_FIT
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

                if (!exoRenderedFirstFrame || exoPlayer == null) {
                    SmartVideoThumbnailImage(
                        videoUrl = videoUrl,
                        customThumbnailUrl = customThumbnailUrl,
                        contentDescription = "Preview segman videyo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Play / Pause Button
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.85f),
                                    Color(0xFF0F172A).copy(alpha = 0.85f)
                                )
                            )
                        )
                        .border(1.2.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                        .clickable {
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
                        }
                        .testTag("feed_video_trimmer_play_pause_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                        contentDescription = if (isPlaying) "Poz" else "Jwe",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }

                // Top-Right Mute / Unmute Toggle
                IconButton(
                    onClick = {
                        isMuted = !isMuted
                        try {
                            exoPlayer?.volume = if (isMuted) 0f else 1f
                        } catch (_: Exception) {}
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color(0xFF0F172A).copy(alpha = 0.72f))
                        .testTag("feed_video_trimmer_mute_btn")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = if (isMuted) "Limen son" else "Koupe son",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }

                // Bottom-Left Current Playhead Timecode Badge
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF0F172A).copy(alpha = 0.78f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.22f)),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${formatDurationMs(currentPositionMs)} / ${formatDurationMs(totalDurationMs)}",
                        color = Color.White,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .padding(horizontal = 8.dp, vertical = 3.dp)
                            .testTag("feed_video_trimmer_timecode_badge")
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // 3. Interactive Filmstrip Timeline Channel with Left & Right Handles
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(42.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF090D1A))
                    .border(1.dp, Color.White.copy(alpha = 0.16f), RoundedCornerShape(8.dp))
                    .pointerInput(totalDurationMs, startTrimMs, endTrimMs) {
                        detectTapGestures { tapOffset ->
                            val widthPx = size.width.toFloat().coerceAtLeast(1f)
                            val tappedMs = ((tapOffset.x / widthPx) * totalDurationMs.toFloat())
                                .toLong()
                                .coerceIn(startTrimMs, endTrimMs)
                            currentPositionMs = tappedMs
                            try {
                                exoPlayer?.seekTo((tappedMs - startTrimMs).coerceAtLeast(0L))
                            } catch (_: Exception) {}
                        }
                    }
                    .testTag("feed_video_trimmer_timeline")
            ) {
                val trackWidthPx = constraints.maxWidth.toFloat().coerceAtLeast(1f)
                val totalMsSafe = totalDurationMs.coerceAtLeast(1_000L).toFloat()

                Row(
                    modifier = Modifier.fillMaxSize(),
                    horizontalArrangement = Arrangement.spacedBy(1.dp)
                ) {
                    val frames = filmstripFrames
                    val slotCount = frames.size.coerceAtLeast(8)
                    repeat(slotCount) { idx ->
                        val frameBmp = frames.getOrNull(idx)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(Color(0xFF1E293B))
                        ) {
                            if (frameBmp != null) {
                                Image(
                                    bitmap = frameBmp.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }
                    }
                }

                val startX = (startTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(0f, trackWidthPx)
                val endX = (endTrimMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX + 24f, trackWidthPx)
                val playheadX = (currentPositionMs.toFloat() / totalMsSafe * trackWidthPx).coerceIn(startX, endX)

                Canvas(modifier = Modifier.fillMaxSize()) {
                    if (startX > 0f) {
                        drawRect(
                            color = Color(0xFF050811).copy(alpha = 0.72f),
                            topLeft = Offset(0f, 0f),
                            size = Size(startX, size.height)
                        )
                    }
                    if (endX < size.width) {
                        drawRect(
                            color = Color(0xFF050811).copy(alpha = 0.72f),
                            topLeft = Offset(endX, 0f),
                            size = Size(size.width - endX, size.height)
                        )
                    }
                    drawRect(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                PlaspamGlassTokens.PrimaryIndigo,
                                Color(0xFF38BDF8),
                                PlaspamGlassTokens.SecondaryViolet
                            ),
                            startX = startX,
                            endX = endX
                        ),
                        topLeft = Offset(startX, 1.5.dp.toPx()),
                        size = Size((endX - startX).coerceAtLeast(1f), size.height - 3.dp.toPx()),
                        style = Stroke(width = 2.5.dp.toPx())
                    )
                    drawLine(
                        color = Color.White,
                        start = Offset(playheadX, 0f),
                        end = Offset(playheadX, size.height),
                        strokeWidth = 2.dp.toPx()
                    )
                }

                // Left Trim Handle
                Box(
                    modifier = Modifier
                        .offset { IntOffset(startX.roundToInt(), 0) }
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(PlaspamGlassTokens.PrimaryIndigo, PlaspamGlassTokens.SecondaryViolet)
                            )
                        )
                        .pointerInput(totalDurationMs) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                                val newStart = (startTrimMs + deltaMs).coerceIn(0L, endTrimMs - 1_000L)
                                applyNewTrimRange(newStart, endTrimMs)
                            }
                        }
                        .testTag("feed_video_trimmer_left_handle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(14.dp)
                            .background(Color.White)
                    )
                }

                // Right Trim Handle
                Box(
                    modifier = Modifier
                        .offset { IntOffset((endX - 14.dp.toPx()).roundToInt(), 0) }
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(PlaspamGlassTokens.PrimaryIndigo, PlaspamGlassTokens.SecondaryViolet)
                            )
                        )
                        .pointerInput(totalDurationMs) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                val deltaMs = (dragAmount.x / trackWidthPx * totalMsSafe).toLong()
                                val newEnd = (endTrimMs + deltaMs).coerceIn(startTrimMs + 1_000L, totalDurationMs)
                                applyNewTrimRange(startTrimMs, newEnd)
                            }
                        }
                        .testTag("feed_video_trimmer_right_handle"),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(2.dp)
                            .height(14.dp)
                            .background(Color.White)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // 4. Dual-Handle RangeSlider for precise segment selection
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

            // Start & End Timecode Readout Labels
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

            // 5. Quick Segment Preset Chips (5s, 10s, 15s, Reset)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("feed_video_trimmer_presets_row"),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val presets = listOf(
                    Triple("5s", 5_000L, "feed_video_trimmer_preset_5s"),
                    Triple("10s", 10_000L, "feed_video_trimmer_preset_10s"),
                    Triple("15s", 15_000L, "feed_video_trimmer_preset_15s")
                )
                presets.forEach { (label, targetDurMs, tag) ->
                    val effectiveTargetEnd = (startTrimMs + targetDurMs).coerceAtMost(totalDurationMs)
                    val isSelected = kotlin.math.abs((endTrimMs - startTrimMs) - (effectiveTargetEnd - startTrimMs)) < 400L &&
                        effectiveTargetEnd > startTrimMs
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else Color.White.copy(alpha = 0.08f),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) Color(0xFF38BDF8) else Color.White.copy(alpha = 0.16f)
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable {
                                val newEnd = (startTrimMs + targetDurMs).coerceAtMost(totalDurationMs)
                                val newStart = if (newEnd - startTrimMs < 1_000L) 0L else startTrimMs
                                applyNewTrimRange(newStart, (newStart + targetDurMs).coerceAtMost(totalDurationMs))
                            }
                            .testTag(tag)
                    ) {
                        Text(
                            text = "✂ $label",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                // Reset Segment Button
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color.White.copy(alpha = 0.10f),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.20f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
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
                        .testTag("feed_video_trimmer_reset_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reyinisyalize",
                            tint = Color(0xFF7DD3FC),
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Reyinisyalize",
                            color = Color(0xFF7DD3FC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

