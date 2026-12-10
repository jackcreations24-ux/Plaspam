package com.zoutiw.plaspam.ui.screens


import android.app.Activity
import com.zoutiw.plaspam.ui.components.PostCard
import android.app.PictureInPictureParams
import android.content.Intent
import android.os.Build
import android.util.Rational
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Forward10
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Replay10
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.CompactEmojiPicker
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.formatDuration
import com.zoutiw.plaspam.ui.theme.GwowIndigoPrimary
import com.zoutiw.plaspam.ui.theme.GwowRose
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
fun WatchModeScreen(
    post: Post,
    allRecommendedPosts: List<Post>,
    comments: List<Comment>,
    playbackViewModel: PlaybackViewModel,
    currentUser: User? = null,
    onBack: () -> Unit,
    onLike: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String) -> Unit = {},
    onReactComment: (String, String) -> Unit = { _, _ -> },
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onLikeCommentForPost: (String, String) -> Unit = { _, commentId -> onLikeComment(commentId) },
    onReactCommentForPost: (String, String, String) -> Unit = { _, commentId, reaction -> onReactComment(commentId, reaction) },
    onSelectRecommendedPost: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit = onSelectRecommendedPost,
    onOpenAuthorProfile: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var isDescriptionExpanded by remember { mutableStateOf(false) }
    var isCommentsSheetOpen by remember { mutableStateOf(false) }
    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var isMenuExpanded by remember { mutableStateOf(false) }
    var isFullScreen by remember { mutableStateOf(false) }

    val playbackUiState by playbackViewModel.uiState.collectAsStateWithLifecycle()
    var areControlsVisible by remember { mutableStateOf(true) }
    var controlsInteractionKey by remember { mutableIntStateOf(0) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var currentPlaybackSpeed by remember { mutableFloatStateOf(1f) }
    var isScrubbing by remember { mutableStateOf(false) }
    var scrubProgress by remember { mutableFloatStateOf(0f) }

    val density = LocalDensity.current
    val progressThickness = with(density) { 3.toDp() }

    var dragOffsetY by remember { mutableFloatStateOf(0f) }
    val animatedDragOffsetY by animateFloatAsState(
        targetValue = dragOffsetY,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "dragOffset"
    )

    // Auto-hide controls after 2.5 seconds (2500 ms) of inactivity when video is playing
    LaunchedEffect(areControlsVisible, playbackUiState.isPlaying, controlsInteractionKey, isSettingsOpen, isScrubbing) {
        if (areControlsVisible && playbackUiState.isPlaying && !isSettingsOpen && !isScrubbing) {
            delay(2500L)
            areControlsVisible = false
        }
    }

    LaunchedEffect(post.id) {
        isDescriptionExpanded = false
        listState.scrollToItem(0)
    }

    LaunchedEffect(isFullScreen) {
        if (activity != null) {
            activity.requestedOrientation = if (isFullScreen) {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = android.content.pm.ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    BackHandler {
        if (isFullScreen) {
            isFullScreen = false
        } else {
            playbackViewModel.minimizeToMiniPlayer()
            onBack()
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // PINNED TOP: Full-bleed Edge-to-Edge Video Player (250 dp height or full screen, flush to both screen edges without borders)
        Box(
            modifier = Modifier
                .let { if (isFullScreen) it.fillMaxSize() else it.fillMaxWidth().height(250.dp) }
                .windowInsetsPadding(if (isFullScreen) WindowInsets(0, 0, 0, 0) else WindowInsets.statusBars)
                .offset { IntOffset(0, if (isFullScreen) 0 else animatedDragOffsetY.roundToInt()) }
                .background(Color.Black)
                .testTag("main_video_player_container")
                .let { modifier ->
                    if (isFullScreen) modifier else modifier.pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffsetY > 60f) {
                                    playbackViewModel.minimizeToMiniPlayer()
                                    onBack()
                                } else {
                                    dragOffsetY = 0f
                                }
                            },
                            onDragCancel = {
                                dragOffsetY = 0f
                            },
                            onVerticalDrag = { change, dragAmount ->
                                if (dragAmount > 0 || dragOffsetY > 0f) {
                                    change.consume()
                                    dragOffsetY = (dragOffsetY + dragAmount * 0.85f).coerceAtLeast(0f)
                                    if (dragOffsetY > 130f) {
                                        dragOffsetY = 0f
                                        playbackViewModel.minimizeToMiniPlayer()
                                        onBack()
                                    }
                                }
                            }
                        )
                    }
                }
        ) {
            val isRecordedBundle = remember(post.mediaUrl) {
                com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.isRecordedCameraVideoUri(context, post.mediaUrl)
            }
            var recordedBundleFrames by remember(post.mediaUrl) {
                mutableStateOf<List<android.graphics.Bitmap>>(emptyList())
            }
            LaunchedEffect(post.mediaUrl, isRecordedBundle) {
                if (isRecordedBundle) {
                    recordedBundleFrames = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                        com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.loadRecordedVideoFrames(context, post.mediaUrl)
                    }
                }
            }
            val activeDurationMs = (if (playbackUiState.durationMs > 0L) playbackUiState.durationMs else post.durationMs).coerceAtLeast(1L)
            val activeRecordedFrame = remember(
                recordedBundleFrames,
                playbackUiState.currentPositionMs,
                activeDurationMs
            ) {
                com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.frameForPosition(
                    frames = recordedBundleFrames,
                    positionMs = playbackUiState.currentPositionMs,
                    startMs = 0L,
                    endMs = activeDurationMs
                )
            }

            // Video playback surface
            AndroidView(
                factory = { ctx ->
                    val playerView = try {
                        android.view.LayoutInflater.from(ctx)
                            .inflate(com.zoutiw.plaspam.R.layout.gwow_texture_player_view, null) as PlayerView
                    } catch (_: Exception) {
                        PlayerView(ctx)
                    }
                    playerView.apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = android.view.ViewGroup.LayoutParams(
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT,
                            android.view.ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        playbackViewModel.attachPlayerView(this)
                    }
                },
                update = { view ->
                    playbackViewModel.attachPlayerView(view)
                },
                onRelease = { view ->
                    playbackViewModel.detachPlayerView(view)
                },
                modifier = Modifier.fillMaxSize()
            )

            val cachedRecordedBitmap = remember(activeRecordedFrame) {
                activeRecordedFrame?.asImageBitmap()
            }
            if (!playbackViewModel.hasRenderedHardwareFrame && cachedRecordedBitmap != null) {
                androidx.compose.foundation.Image(
                    bitmap = cachedRecordedBitmap,
                    contentDescription = post.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

            // Touch surface to toggle controls
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) {
                        areControlsVisible = !areControlsVisible
                        controlsInteractionKey++
                    }
            )

            // Down-arrow button placed directly in front of the video player (TopStart)
            IconButton(
                onClick = {
                    playbackViewModel.minimizeToMiniPlayer()
                    onBack()
                },
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(10.dp)
                    .size(38.dp)
                    .testTag("watch_mode_down_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = "Minimize videyo a",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }

            val durationMs = playbackUiState.durationMs.coerceAtLeast(1L)
            val currentPosMs = playbackUiState.currentPositionMs
            val rawProgress = (currentPosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)

            // SLEEK FOOTER PROGRESS LINE (Visible when full controls are hidden, exactly 3px using true Kotlin Compose measurement)
            androidx.compose.animation.AnimatedVisibility(
                visible = !areControlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.align(Alignment.BottomCenter)
            ) {
                LinearProgressIndicator(
                    progress = { rawProgress },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(progressThickness),
                    color = GwowIndigoPrimary,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
            }

                    // ULTRA-PERSONALIZED CONTROLS OVERLAY (Fades in/out, auto-hides after 2.5s)
                    androidx.compose.animation.AnimatedVisibility(
                        visible = areControlsVisible,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                        ) {
                            // Top Right: PiP & Settings (Paramèt)
                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                IconButton(
                                    onClick = {
                                        controlsInteractionKey++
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
                                            isSettingsOpen = !isSettingsOpen
                                            controlsInteractionKey++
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
                                            isSettingsOpen = false
                                            controlsInteractionKey++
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
                                                currentPlaybackSpeed = nextSpeed
                                                playbackViewModel.exoPlayer?.setPlaybackSpeed(nextSpeed)
                                                controlsInteractionKey++
                                            }
                                        )
                                        DropdownMenuItem(
                                            text = { Text(if (playbackUiState.isMuted) "Limen Son (Unmute)" else "Koupe Son (Mute)") },
                                            onClick = {
                                                playbackViewModel.toggleMute()
                                                controlsInteractionKey++
                                            }
                                        )
                                    }
                                }
                            }

                            // Center Playback Controls: Replay 10s, Play/Pause, Forward 10s
                            Row(
                                modifier = Modifier.align(Alignment.Center),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(22.dp)
                            ) {
                                IconButton(
                                    onClick = {
                                        controlsInteractionKey++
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
                                        controlsInteractionKey++
                                        playbackViewModel.togglePlayPause()
                                    },
                                    shape = CircleShape,
                                    color = GwowIndigoPrimary,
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
                                        controlsInteractionKey++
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

                            // Timestamps floating right above the bottom-edge progress line (Zero background)
                            val timeTextShadow = androidx.compose.ui.graphics.Shadow(
                                color = Color.Black.copy(alpha = 0.8f),
                                blurRadius = 6f
                            )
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
                                        isFullScreen = !isFullScreen
                                        controlsInteractionKey++
                                    },
                                    modifier = Modifier
                                        .size(32.dp)
                                        .testTag("video_fullscreen_btn")
                                ) {
                                    androidx.compose.foundation.Canvas(
                                        modifier = Modifier.size(20.dp)
                                    ) {
                                        val strokeWidth = 2.2f
                                        val color = Color.White
                                        if (isFullScreen) {
                                            // Inward diagonal arrows (collapse / exit fullscreen, matching icons8_0a3e336a.png)
                                            // Top-right arrow pointing down-left
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.55f), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width * 0.7f, 0f), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width, size.height * 0.3f), strokeWidth)

                                            // Bottom-left arrow pointing up-right
                                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height * 0.45f), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width * 0.3f, size.height), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(0f, size.height * 0.7f), strokeWidth)
                                        } else {
                                            // Outward diagonal arrows (expand to fullscreen)
                                            // Arrow pointing to top-right
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.45f, size.height * 0.45f), androidx.compose.ui.geometry.Offset(size.width, 0f), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width * 0.7f, 0f), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width, 0f), androidx.compose.ui.geometry.Offset(size.width, size.height * 0.3f), strokeWidth)

                                            // Arrow pointing to bottom-left
                                            drawLine(color, androidx.compose.ui.geometry.Offset(size.width * 0.55f, size.height * 0.55f), androidx.compose.ui.geometry.Offset(0f, size.height), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(size.width * 0.3f, size.height), strokeWidth)
                                            drawLine(color, androidx.compose.ui.geometry.Offset(0f, size.height), androidx.compose.ui.geometry.Offset(0f, size.height * 0.7f), strokeWidth)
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
                                                isScrubbing = true
                                                scrubProgress = (offset.x / this.size.width).coerceIn(0f, 1f)
                                                controlsInteractionKey++
                                            },
                                            onDragEnd = {
                                                isScrubbing = false
                                                val targetMs = (scrubProgress * durationMs).toLong()
                                                playbackViewModel.seekTo(targetMs)
                                                controlsInteractionKey++
                                            },
                                            onDragCancel = {
                                                isScrubbing = false
                                            },
                                            onHorizontalDrag = { change, _ ->
                                                change.consume()
                                                scrubProgress = (change.position.x / this.size.width).coerceIn(0f, 1f)
                                                controlsInteractionKey++
                                            }
                                        )
                                    }
                                    .pointerInput(Unit) {
                                        detectTapGestures { offset ->
                                            val progress = (offset.x / this.size.width).coerceIn(0f, 1f)
                                            val targetMs = (progress * durationMs).toLong()
                                            playbackViewModel.seekTo(targetMs)
                                            controlsInteractionKey++
                                        }
                                    },
                                contentAlignment = Alignment.BottomStart
                            ) {
                                val currentFraction = (if (isScrubbing) scrubProgress else rawProgress).coerceIn(0f, 1f)
                                val activeWidth = maxWidth * currentFraction

                                // Inactive track (3px exact measurement flush at 0dp bottom edge)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .height(progressThickness)
                                        .background(Color.White.copy(alpha = 0.32f))
                                )

                                // Active track (3px exact measurement flush at 0dp bottom edge)
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .width(activeWidth)
                                        .height(progressThickness)
                                        .background(GwowIndigoPrimary)
                                )

                                // Sleek Thumb dot centered vertically on the bottom 3px line without lifting the bar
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
        }

        // SCROLLABLE BODY: Metadata card is attached as the first item and moves naturally with the scroll!
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                // ITEM 0: Metadata Section (Border removed, flush and seamless with background)
                item(key = "metadata_card") {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("metadata_card")
                    ) {
                        // ROW 1: Title/Short description, author name, view count, likes count, "... More"
                        Column {
                            Text(
                                text = post.title,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${post.viewsCount} vues • ${post.likesCount} likes",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )

                                Spacer(modifier = Modifier.weight(1f))

                                TextButton(
                                    onClick = { isDescriptionExpanded = !isDescriptionExpanded },
                                    modifier = Modifier.testTag("more_description_btn")
                                ) {
                                    Text(
                                        text = if (isDescriptionExpanded) "Mwens" else "... Plis",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }

                            AnimatedVisibility(
                                visible = isDescriptionExpanded,
                                enter = expandVertically() + fadeIn(),
                                exit = shrinkVertically() + fadeOut()
                            ) {
                                Text(
                                    text = post.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.88f),
                                    modifier = Modifier.padding(top = 8.dp, bottom = 4.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // ROW 2: Author avatar, refined Follow button, Like, Share, Save, and "..." menu (Report)
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            AsyncImage(
                                model = post.author.avatarUrl,
                                contentDescription = "Avatar ${post.author.name}",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .clickable { onOpenAuthorProfile(post.author.id) }
                            )

                            Spacer(modifier = Modifier.width(8.dp))

                            // Swiv / Ap swiv button (refined & smaller)
                            Button(
                                onClick = { onFollowAuthor(post.author.id, post.author.isFollowing) },
                                shape = RoundedCornerShape(14.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (post.author.isFollowing) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primary,
                                    contentColor = if (post.author.isFollowing) MaterialTheme.colorScheme.onSurfaceVariant else Color.White
                                ),
                                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 10.dp, vertical = 2.dp),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("watch_follow_btn")
                            ) {
                                Text(
                                    text = if (post.author.isFollowing) "Ap swiv" else "Swiv",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }

                            Spacer(modifier = Modifier.weight(1f))

                            // Like Button
                            IconButton(
                                onClick = { onLike(post) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("watch_like_btn")
                            ) {
                                Icon(
                                    imageVector = if (post.isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = if (post.isLiked) "Retire like" else "Renmen",
                                    tint = if (post.isLiked) GwowRose else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Share Button
                            IconButton(
                                onClick = { onShare(post) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("watch_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Pataje",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // Save Button
                            IconButton(
                                onClick = { onSave(post) },
                                modifier = Modifier
                                    .size(38.dp)
                                    .testTag("watch_save_btn")
                            ) {
                                Icon(
                                    imageVector = if (post.isSaved) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                    contentDescription = "Sove",
                                    tint = if (post.isSaved) GwowIndigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            // "..." Menu with Report
                            Box {
                                IconButton(
                                    onClick = { isMenuExpanded = true },
                                    modifier = Modifier
                                        .size(38.dp)
                                        .testTag("watch_more_menu_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.MoreVert,
                                        contentDescription = "Plis opsyon",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                DropdownMenu(
                                    expanded = isMenuExpanded,
                                    onDismissRequest = { isMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Siyale (Report)") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = Icons.Default.Flag,
                                                contentDescription = null,
                                                tint = GwowRose
                                            )
                                        },
                                        onClick = {
                                            isMenuExpanded = false
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar("Rapò a voye avèk siksè pou modération.")
                                            }
                                        }
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // ROW 3: Compact comment entry trigger (menm wotè ak yon liy tèks, avèk foto profil user a)
                        Surface(
                            onClick = {
                                activeCommentPost = post
                                isCommentsSheetOpen = true
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(32.dp)
                                .testTag("comment_input_field")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = currentUser?.avatarUrl ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?w=150",
                                    contentDescription = "Foto profil",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clip(CircleShape)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (comments.isEmpty()) "Ajoute yon kòmantè..." else "Kòmantè (${comments.size}) • Ajoute pa w la...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f),
                                    modifier = Modifier.weight(1f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.SentimentSatisfiedAlt,
                                    contentDescription = "Emoji",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // ITEM 1: Recommended Posts & Videos Section Header & Native Plaspam PostCard Stream
                item(key = "recommended_header") {
                    Text(
                        text = "Lòt videyo rekòmande",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 10.dp)
                    )
                }

                items(allRecommendedPosts.filter { it.id != post.id }.distinctBy { it.id }, key = { "rec_${it.id}" }) { recPost ->
                    PostCard(
                        post = recPost,
                        showDescription = true,
                        onLike = onLike,
                        onComment = { rPost ->
                            activeCommentPost = rPost
                            isCommentsSheetOpen = true
                        },
                        onSave = onSave,
                        onShare = onShare,
                        onFollowAuthor = onFollowAuthor,
                        onOpenWatchMode = { rPost -> onSelectRecommendedPost(rPost) },
                        onOpenKnowledge = { kPost -> onOpenKnowledge(kPost) },
                        onOpenAuthorProfile = onOpenAuthorProfile
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }

    // App's Primary Comment Bottom Sheet (supports active video post or any PostCard in WatchMode)
    if (isCommentsSheetOpen) {
        val rawTarget = activeCommentPost ?: post
        val targetPost = allRecommendedPosts.find { it.id == rawTarget.id }
            ?: if (rawTarget.id == post.id) post else rawTarget
        val targetComments = commentsMap[targetPost.id] ?: if (targetPost.id == post.id) comments else emptyList()
        PostCommentsBottomSheet(
            post = targetPost,
            comments = targetComments,
            onDismissRequest = {
                isCommentsSheetOpen = false
                activeCommentPost = null
            },
            onAddComment = onAddComment,
            onLikeComment = { commentId ->
                if (targetPost.id == post.id) {
                    onLikeComment(commentId)
                } else {
                    onLikeCommentForPost(targetPost.id, commentId)
                }
            },
            onReactComment = { commentId, reaction ->
                if (targetPost.id == post.id) {
                    onReactComment(commentId, reaction)
                } else {
                    onReactCommentForPost(targetPost.id, commentId, reaction)
                }
            },
            onUserClick = onOpenAuthorProfile,
            currentUser = currentUser
        )
    }
}
