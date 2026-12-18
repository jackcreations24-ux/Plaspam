package com.zoutiw.plaspam.ui.screens

import android.app.Activity
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.PostCard
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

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
                ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
            } else {
                ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
            }
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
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
        Box(
            modifier = Modifier
                .let { if (isFullScreen) it.fillMaxSize() else it.fillMaxWidth().height(250.dp) }
                .windowInsetsPadding(if (isFullScreen) WindowInsets(0, 0, 0, 0) else WindowInsets.statusBars)
                .offset { IntOffset(0, if (isFullScreen) 0 else animatedDragOffsetY.roundToInt()) }
                .background(Color.Black)
                .testTag("main_video_player_container")
                .let { mod ->
                    if (isFullScreen) mod else mod.pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragEnd = {
                                if (dragOffsetY > 60f) {
                                    playbackViewModel.minimizeToMiniPlayer()
                                    onBack()
                                } else {
                                    dragOffsetY = 0f
                                }
                            },
                            onDragCancel = { dragOffsetY = 0f },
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
                RecordedVideoBundleHelper.isRecordedCameraVideoUri(context, post.mediaUrl)
            }
            var recordedBundleFrames by remember(post.mediaUrl) {
                mutableStateOf<List<Bitmap>>(emptyList())
            }
            LaunchedEffect(post.mediaUrl, isRecordedBundle) {
                if (isRecordedBundle) {
                    recordedBundleFrames = withContext(Dispatchers.IO) {
                        RecordedVideoBundleHelper.loadRecordedVideoFrames(context, post.mediaUrl)
                    }
                }
            }
            val activeDurationMs = (if (playbackUiState.durationMs > 0L) playbackUiState.durationMs else post.durationMs).coerceAtLeast(1L)
            val activeRecordedFrame = remember(recordedBundleFrames, playbackUiState.currentPositionMs, activeDurationMs) {
                RecordedVideoBundleHelper.frameForPosition(
                    frames = recordedBundleFrames,
                    positionMs = playbackUiState.currentPositionMs,
                    startMs = 0L,
                    endMs = activeDurationMs
                )
            }

            AndroidView(
                factory = { ctx ->
                    val playerView = try {
                        LayoutInflater.from(ctx)
                            .inflate(R.layout.plaspam_texture_player_view, null) as PlayerView
                    } catch (_: Exception) {
                        PlayerView(ctx)
                    }
                    playerView.apply {
                        useController = false
                        resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.BLACK)
                        playbackViewModel.attachPlayerView(this)
                    }
                },
                update = { view -> playbackViewModel.attachPlayerView(view) },
                onRelease = { view -> playbackViewModel.detachPlayerView(view) },
                modifier = Modifier.fillMaxSize()
            )

            val cachedRecordedBitmap = remember(activeRecordedFrame) { activeRecordedFrame?.asImageBitmap() }
            if (!playbackViewModel.hasRenderedHardwareFrame && cachedRecordedBitmap != null) {
                Image(
                    bitmap = cachedRecordedBitmap,
                    contentDescription = post.title,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.fillMaxSize()
                )
            }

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
                    color = PlaspamIndigoPrimary,
                    trackColor = Color.White.copy(alpha = 0.22f)
                )
            }

            androidx.compose.animation.AnimatedVisibility(
                visible = areControlsVisible,
                enter = fadeIn(),
                exit = fadeOut(),
                modifier = Modifier.fillMaxSize()
            ) {
                WatchModeControlsOverlay(
                    playbackUiState = playbackUiState,
                    playbackViewModel = playbackViewModel,
                    durationMs = durationMs,
                    rawProgress = rawProgress,
                    progressThickness = progressThickness,
                    isSettingsOpen = isSettingsOpen,
                    onSetSettingsOpen = { isSettingsOpen = it },
                    currentPlaybackSpeed = currentPlaybackSpeed,
                    onSetPlaybackSpeed = { currentPlaybackSpeed = it },
                    isFullScreen = isFullScreen,
                    onToggleFullScreen = { isFullScreen = !isFullScreen },
                    isScrubbing = isScrubbing,
                    onSetScrubbing = { isScrubbing = it },
                    scrubProgress = scrubProgress,
                    onSetScrubProgress = { scrubProgress = it },
                    onInteraction = { controlsInteractionKey++ },
                    onBack = onBack
                )
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            LazyColumn(
                state = listState,
                modifier = Modifier.fillMaxSize()
            ) {
                item(key = "metadata_card") {
                    WatchModeMetadataCard(
                        post = post,
                        comments = comments,
                        currentUser = currentUser,
                        isDescriptionExpanded = isDescriptionExpanded,
                        onToggleDescription = { isDescriptionExpanded = !isDescriptionExpanded },
                        isMenuExpanded = isMenuExpanded,
                        onSetMenuExpanded = { isMenuExpanded = it },
                        onOpenAuthorProfile = onOpenAuthorProfile,
                        onFollowAuthor = onFollowAuthor,
                        onLike = onLike,
                        onShare = onShare,
                        onSave = onSave,
                        onReportPost = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar("Rapò a voye avèk siksè pou modération.")
                            }
                        },
                        onOpenComments = {
                            activeCommentPost = post
                            isCommentsSheetOpen = true
                        }
                    )
                }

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
                        onOpenAuthorProfile = onOpenAuthorProfile,
                        currentUserId = currentUser?.id.orEmpty()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                }

                item { Spacer(modifier = Modifier.height(80.dp)) }
            }

            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .windowInsetsPadding(WindowInsets.navigationBars)
            )
        }
    }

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
