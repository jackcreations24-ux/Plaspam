package com.zoutiw.plaspam.ui.screens


import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.ModeComment
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.ui.components.AnimatedStickerVisual
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiImage
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.POPULAR_ANIMATED_STICKERS
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.PostReactionOption
import com.zoutiw.plaspam.ui.components.PostReactionPickerOverlay
import com.zoutiw.plaspam.ui.components.PostReactionStore
import com.zoutiw.plaspam.ui.components.ResplendentStatusGiftShowcase
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.components.StatusGiftArtwork
import com.zoutiw.plaspam.ui.components.StatusGiftCatalog
import com.zoutiw.plaspam.ui.theme.PlaspamCategoryBadge
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.components.buildStatusSmartStyledText
import com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle
import com.zoutiw.plaspam.ui.components.statusDoodleWallpaper
import com.airbnb.lottie.compose.LottieAnimation
import com.airbnb.lottie.compose.LottieCompositionSpec
import com.airbnb.lottie.compose.animateLottieCompositionAsState
import com.airbnb.lottie.compose.rememberLottieComposition
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/**
 * Self-contained 60 FPS Lottie JSON animation for Status Emoji Reactions.
 * Features celebratory sparkle stars and radial burst rays with a 100% transparent background (zero background fill).
 */
val STATUS_REACTION_LOTTIE_JSON = """
{
  "v": "5.7.4",
  "fr": 60,
  "ip": 0,
  "op": 60,
  "w": 200,
  "h": 200,
  "nm": "StatusReactionSparkleBurst",
  "ddd": 0,
  "assets": [],
  "layers": [
    {
      "ddd": 0,
      "ind": 1,
      "ty": 4,
      "nm": "SparkleStarBurst",
      "sr": 1,
      "ks": {
        "o": {
          "a": 1,
          "k": [
            { "t": 0, "s": [100], "e": [90] },
            { "t": 35, "s": [90], "e": [0] },
            { "t": 60, "s": [0] }
          ]
        },
        "r": {
          "a": 1,
          "k": [
            { "t": 0, "s": [0], "e": [90] },
            { "t": 60, "s": [90] }
          ]
        },
        "p": { "a": 0, "k": [100, 100, 0] },
        "a": { "a": 0, "k": [0, 0, 0] },
        "s": {
          "a": 1,
          "k": [
            { "t": 0, "s": [40, 40, 100], "e": [125, 125, 100] },
            { "t": 35, "s": [125, 125, 100], "e": [145, 145, 100] },
            { "t": 60, "s": [145, 145, 100] }
          ]
        }
      },
      "ao": 0,
      "shapes": [
        {
          "ty": "gr",
          "it": [
            {
              "ty": "sr",
              "sy": 1,
              "d": 1,
              "pt": { "a": 0, "k": 8 },
              "p": { "a": 0, "k": [0, 0] },
              "r": { "a": 0, "k": 0 },
              "ir": { "a": 0, "k": 34 },
              "is": { "a": 0, "k": 0 },
              "or": { "a": 0, "k": 76 },
              "os": { "a": 0, "k": 0 },
              "nm": "SparkleRays"
            },
            {
              "ty": "st",
              "c": { "a": 0, "k": [1, 0.84, 0.25, 1] },
              "o": { "a": 0, "k": 100 },
              "w": { "a": 0, "k": 4 },
              "lc": 2,
              "lj": 2,
              "nm": "GoldSparkleStroke"
            },
            {
              "ty": "tr",
              "p": { "a": 0, "k": [0, 0] },
              "a": { "a": 0, "k": [0, 0] },
              "s": { "a": 0, "k": [100, 100] },
              "r": { "a": 0, "k": 0 },
              "o": { "a": 0, "k": 100 }
            }
          ],
          "nm": "SparkleGroup"
        }
      ],
      "ip": 0,
      "op": 60,
      "st": 0,
      "bm": 0
    }
  ]
}
""".trimIndent()

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun PlaspamStatusFeedScreen(
    statuses: List<StatusItem>,
    initialStatusId: String?,
    onDismiss: () -> Unit,
    onLikeStatus: (String) -> Unit,
    onShareStatus: (StatusItem) -> Unit,
    onMarkStatusViewed: ((String) -> Unit)? = null,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    isMediaLoadingOverride: Boolean? = null,
    enableInternalShareSheet: Boolean = true,
    onReportStatus: ((String, String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val initialIndex = statuses.indexOfFirst { it.id == initialStatusId }.let { if (it >= 0) it else 0 }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { statuses.size })

    LaunchedEffect(pagerState.currentPage) {
        if (pagerState.currentPage in statuses.indices) {
            onMarkStatusViewed?.invoke(statuses[pagerState.currentPage].id)
        }
    }
    LaunchedEffect(initialStatusId) {
        if (initialStatusId != null) {
            onMarkStatusViewed?.invoke(initialStatusId)
        }
    }

    val likedStates = remember { mutableStateMapOf<String, Boolean>() }
    val likesCountMap = remember { mutableStateMapOf<String, Int>() }
    val followedStates = remember { mutableStateMapOf<String, Boolean>() }
    val playingVoiceMap = remember { mutableStateMapOf<String, Boolean>() }
    val expandedDescriptionsMap = remember { mutableStateMapOf<String, Boolean>() }
    val selectedReactionOptionMap = remember { mutableStateMapOf<String, PostReactionOption>() }
    val latestReactorAvatarMap = remember { mutableStateMapOf<String, String>() }
    val latestReactorNameMap = remember { mutableStateMapOf<String, String>() }
    val latestReactionOptionMap = remember { mutableStateMapOf<String, PostReactionOption>() }
    val reactionLottieTriggerMap = remember { mutableStateMapOf<String, Int>() }

    // Long-press reaction picker state per status ID
    var reactionPickerStatusId by remember { mutableStateOf<String?>(null) }

    // Dedicated reading mode state per status ID
    var readingModeStatusId by remember { mutableStateOf<String?>(null) }

    // Comments sheet state
    var showCommentsForStatusId by remember { mutableStateOf<String?>(null) }

    // Internal Share & Report bottom sheet state
    var shareSheetStatus by remember { mutableStateOf<StatusItem?>(null) }

    val scope = rememberCoroutineScope()
    val animOffsetX = remember { Animatable(0f) }
    val dismissThreshold = 140f

    // Optimized Back Navigation for Status Screen
    BackHandler {
        if (readingModeStatusId != null) {
            readingModeStatusId = null
        } else if (showCommentsForStatusId != null) {
            showCommentsForStatusId = null
        } else if (shareSheetStatus != null) {
            shareSheetStatus = null
        } else {
            scope.launch {
                animOffsetX.animateTo(1200f, tween(200))
                onDismiss()
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("plaspam_status_feed")
            .pointerInput(Unit) {
                detectHorizontalDragGestures(
                    onDragEnd = {
                        if (kotlin.math.abs(animOffsetX.value) > dismissThreshold) {
                            scope.launch {
                                val targetX = if (animOffsetX.value > 0) 1200f else -1200f
                                animOffsetX.animateTo(targetX, tween(200))
                                onDismiss()
                            }
                        } else {
                            scope.launch {
                                animOffsetX.animateTo(
                                    0f,
                                    spring(
                                        dampingRatio = Spring.DampingRatioMediumBouncy,
                                        stiffness = Spring.StiffnessLow
                                    )
                                )
                            }
                        }
                    },
                    onHorizontalDrag = { change, dragAmount ->
                        change.consume()
                        scope.launch {
                            animOffsetX.snapTo(animOffsetX.value + dragAmount)
                        }
                    }
                )
            }
            .graphicsLayer {
                translationX = animOffsetX.value
                alpha = (1f - (kotlin.math.abs(animOffsetX.value) / 500f)).coerceIn(0f, 1f)
                val scale = (1f - (kotlin.math.abs(animOffsetX.value) / 1200f)).coerceIn(0.85f, 1f)
                scaleX = scale
                scaleY = scale
            }
    ) {
        VerticalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            val stat = statuses[pageIndex]
            val isLiked = likedStates[stat.id] ?: false
            val likesCount = likesCountMap[stat.id] ?: stat.viewsCount
            val isFollowed = followedStates[stat.author.id] ?: false
            val isPlayingVoice = playingVoiceMap[stat.id] ?: false

            LaunchedEffect(isPlayingVoice, stat.id) {
                if (isPlayingVoice) {
                    val waitMs = (stat.voiceDurationSeconds.coerceAtLeast(5) * 1000L).coerceAtMost(8000L)
                    delay(waitMs)
                    playingVoiceMap[stat.id] = false
                }
            }

            // Infinite rotation for music vinyl disc & voice waveform animation
            val infiniteTransition = rememberInfiniteTransition(label = "disc")
            val discRotation by infiniteTransition.animateFloat(
                initialValue = 0f,
                targetValue = 360f,
                animationSpec = infiniteRepeatable(
                    animation = tween(4000, easing = LinearEasing),
                    repeatMode = RepeatMode.Restart
                ),
                label = "disc_rotation"
            )
            val voiceWavePhase by infiniteTransition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(520, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "voice_wave_phase"
            )

            val studioTextStyle = remember(stat.mediaUrl) {
                parseStudioTextPostStyle(stat.mediaUrl)
            }
            val hasVisualMedia = !stat.mediaUrl.isNullOrBlank() && !stat.mediaUrl.startsWith("BG_PRESET_")

            val gradientPreset = StatusGradientPresets[
                stat.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)
            ]

            val matchedGift = remember(stat.giftId) {
                stat.giftId?.let { id -> StatusGiftCatalog.find { it.id == id } }
            }
            val matchedSticker = remember(stat.stickerId) {
                stat.stickerId?.let { id -> POPULAR_ANIMATED_STICKERS.find { it.id == id } }
            }

            val resolvedTextAlign = studioTextStyle?.textAlign ?: when (stat.textAlignIndex) {
                1 -> TextAlign.Start
                2 -> TextAlign.End
                else -> TextAlign.Center
            }
            val resolvedHorizontalAlignment = when (resolvedTextAlign) {
                TextAlign.Start -> Alignment.Start
                TextAlign.End -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
            val resolvedFontFamily = if (studioTextStyle != null) {
                remember(studioTextStyle.fontEnum) {
                    FontFamily(Font(studioTextStyle.fontEnum.fontResId, studioTextStyle.fontEnum.fontWeight))
                }
            } else {
                when (stat.fontStyleIndex) {
                    1 -> FontFamily.Serif
                    2 -> FontFamily.Monospace
                    else -> FontFamily.SansSerif
                }
            }
            val resolvedFontStyle = if (studioTextStyle != null) {
                if (studioTextStyle.isItalic) FontStyle.Italic else FontStyle.Normal
            } else {
                if (stat.fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusDoodleWallpaper(gradientPreset)
            ) {
                if (studioTextStyle?.hasColoredBg == true) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Brush.linearGradient(studioTextStyle.preset.colors))
                    )
                }

                // Background visual asset / custom photo with Ambient Glass Reflection Effect & Natural Fit (Zero Distortion)
                if (hasVisualMedia && stat.mediaUrl != null) {
                    val customThumbUrl = remember(stat.mediaUrl) {
                        if (stat.mediaUrl.contains("#thumb=")) {
                            stat.mediaUrl.substringAfter("#thumb=").substringBefore("#").ifBlank { null }
                        } else null
                    }
                    // 1. Ambient Glass Blur Reflection Backdrop (casts image colors/light across the app)
                    AsyncImage(
                        model = customThumbUrl ?: stat.mediaUrl.substringBefore("#"),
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

                    // 2. Naturally Fitted Foreground Image or Video Player (Supports all photo/video formats cleanly without borders or unnecessary padding)
                    val cleanMediaUrl = stat.mediaUrl.substringBefore("#")
                    val isVideoStatus = stat.mediaType == "VIDEO" || cleanMediaUrl.endsWith(".mp4", ignoreCase = true)
                    val context = LocalContext.current
                    val isCurrentPage = pagerState.currentPage == pageIndex
                    var isVideoBuffering by remember(stat.id, stat.mediaUrl, isCurrentPage) {
                        mutableStateOf(isVideoStatus && isCurrentPage)
                    }
                    var isImageLoading by remember(stat.id, stat.mediaUrl) {
                        mutableStateOf(!isVideoStatus)
                    }

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isVideoStatus && isCurrentPage) {
                            var isStatusVideoPlaying by remember(stat.id, stat.mediaUrl) { mutableStateOf(true) }
                            val statusPlayer = remember(stat.id, stat.mediaUrl) {
                                try {
                                    ExoPlayer.Builder(context.applicationContext).build().apply {
                                        repeatMode = Player.REPEAT_MODE_ONE
                                        val trimRange = if (stat.mediaUrl.contains("#t=")) {
                                            val parts = stat.mediaUrl.substringAfter("#t=").substringBefore("#").split(",")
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
                            DisposableEffect(stat.id, stat.mediaUrl, statusPlayer) {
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
                                            if (view.player != statusPlayer) {
                                                view.player = statusPlayer
                                            }
                                        },
                                        onRelease = { view ->
                                            view.player = null
                                        },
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

                        // Loading Spinner Indicator while Status Media (Photo / Video) is loading or buffering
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
                                    .border(
                                        width = 1.dp,
                                        color = Color.White.copy(alpha = 0.22f),
                                        shape = CircleShape
                                    )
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

                // 1. Top Story Header (Author info, Category, Privacy Audience, Follow & Close)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.TopStart)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(
                                    Brush.sweepGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent, PlaspamEmerald)),
                                    CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = stat.author.avatarUrl,
                                contentDescription = stat.author.name,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(
                                    text = stat.author.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = PlaspamCyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "@${stat.author.username} • ${stat.privacyAudience}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("status_header_userdata")
                            )
                        }

                        // Follow Button
                        if (!isFollowed) {
                            Button(
                                onClick = { followedStates[stat.author.id] = true },
                                colors = ButtonDefaults.buttonColors(containerColor = PlaspamRose),
                                shape = RoundedCornerShape(20.dp),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Text(
                                    text = "Swiv",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                        }

                        IconButton(
                            onClick = {
                                scope.launch {
                                    animOffsetX.animateTo(1200f, tween(200))
                                    onDismiss()
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Fèmen",
                                tint = Color.White
                            )
                        }
                    }
                }

                // 2. REAL STATUS CONTENT SPACE ("Vrè Espas Kontni Estati a" — Center Stage of the Status Viewer)
                // Renders the exact unified Status Content, Font Style, Alignment, VIP Kado Artwork, Animated Sticker,
                // or Voice Studio Player created inside Studio Estati!
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.Center)
                        .padding(start = 24.dp, end = 76.dp, top = 84.dp, bottom = 140.dp)
                        .testTag("status_real_content_canvas"),
                    horizontalAlignment = resolvedHorizontalAlignment,
                    verticalArrangement = Arrangement.Center
                ) {
                    // Separated VIP Kado Badge & Animated Sticker Badge on the Real Status Canvas
                    if (matchedGift != null || matchedSticker != null) {
                        Row(
                            modifier = Modifier.padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (matchedGift != null) {
                                ResplendentStatusGiftShowcase(
                                    gift = matchedGift,
                                    artworkSize = 80.dp,
                                    modifier = Modifier.testTag("status_viewer_gift_badge")
                                )
                            }

                            if (matchedSticker != null) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = Color.Black.copy(alpha = 0.50f),
                                    border = BorderStroke(1.2.dp, gradientPreset.accentColor.copy(alpha = 0.8f)),
                                    modifier = Modifier.testTag("status_viewer_sticker_badge")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AnimatedStickerVisual(
                                            sticker = matchedSticker,
                                            size = 36.dp
                                        )
                                        Text(
                                            text = matchedSticker.name,
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Interactive Voice Studio Player when mediaType == "VOICE"
                    if (stat.mediaType == "VOICE" || stat.voiceDurationSeconds > 0) {
                        val totalSecs = stat.voiceDurationSeconds.coerceAtLeast(5)
                        val mins = totalSecs / 60
                        val secs = totalSecs % 60
                        val formattedDuration = String.format("%02d:%02d", mins, secs)

                        Surface(
                            shape = RoundedCornerShape(24.dp),
                            color = Color(0xFF0F172A).copy(alpha = 0.76f),
                            border = BorderStroke(1.2.dp, gradientPreset.accentColor.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp)
                                .testTag("status_viewer_voice_player")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = gradientPreset.accentColor,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            playingVoiceMap[stat.id] = !isPlayingVoice
                                        }
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = if (isPlayingVoice) Icons.Default.Pause else Icons.Default.PlayArrow,
                                            contentDescription = "Jwe estati vokal",
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                                        modifier = Modifier.height(28.dp)
                                    ) {
                                        val barWeights = listOf(0.45f, 0.8f, 1f, 0.65f, 0.9f, 0.55f, 0.85f, 1f, 0.7f, 0.5f, 0.8f, 0.6f)
                                        barWeights.forEachIndexed { idx, baseWeight ->
                                            val factor = if (isPlayingVoice) {
                                                ((baseWeight * voiceWavePhase) + ((idx % 3) * 0.12f)).coerceIn(0.25f, 1f)
                                            } else {
                                                baseWeight * 0.5f
                                            }
                                            Box(
                                                modifier = Modifier
                                                    .width(4.dp)
                                                    .height((26f * factor).dp)
                                                    .clip(CircleShape)
                                                    .background(gradientPreset.accentColor)
                                            )
                                        }
                                    }
                                    Text(
                                        text = if (isPlayingVoice) {
                                            "🔊 Ap jwe estati vokal la ($formattedDuration)"
                                        } else {
                                            "🎙️ Estati Vokal Studio • $formattedDuration"
                                        },
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Primary Status Content Text rendered in the center ONLY for pure text/voice statuses
                    // (For photo/video statuses, NO text or title overlays the media; description is placed at bottom-left below the diamond badge)
                    val isVisualMediaStatus = hasVisualMedia ||
                        stat.mediaType == "PHOTO" ||
                        stat.mediaType == "IMAGE" ||
                        stat.mediaType == "VIDEO"
                    val displayStatusContent = if (stat.mediaType == "VIDEO" && stat.content == "📱 Videyo Pòtrè") "" else stat.content
                    if (!isVisualMediaStatus && displayStatusContent.isNotBlank()) {
                        val dynamicFontSize = when {
                            displayStatusContent.length <= 60 -> 28.sp
                            displayStatusContent.length <= 140 -> 23.sp
                            displayStatusContent.length <= 260 -> 19.sp
                            else -> 16.5.sp
                        }
                        val dynamicLineHeight = when {
                            displayStatusContent.length <= 60 -> 36.sp
                            displayStatusContent.length <= 140 -> 30.sp
                            displayStatusContent.length <= 260 -> 26.sp
                            else -> 23.sp
                        }

                        val styledStatusText = remember(displayStatusContent) {
                            buildStatusSmartStyledText(
                                rawText = displayStatusContent,
                                hashtagColor = Color(0xFF7DD3FC),
                                mentionColor = Color(0xFFFEF08A)
                            )
                        }

                        val resolvedTextStyle = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = resolvedFontFamily,
                            fontStyle = resolvedFontStyle,
                            fontWeight = studioTextStyle?.fontEnum?.fontWeight
                                ?: (if (displayStatusContent.length <= 160) FontWeight.ExtraBold else FontWeight.Bold),
                            fontSize = dynamicFontSize,
                            lineHeight = dynamicLineHeight,
                            color = Color.White,
                            textAlign = resolvedTextAlign,
                            shadow = if (studioTextStyle == null && stat.fontStyleIndex == 3) {
                                Shadow(
                                    color = gradientPreset.accentColor,
                                    offset = Offset(0f, 0f),
                                    blurRadius = 20f
                                )
                            } else {
                                Shadow(
                                    color = Color.Black.copy(alpha = 0.45f),
                                    offset = Offset(0f, 2f),
                                    blurRadius = 8f
                                )
                            }
                        )

                        if (displayStatusContent.contains("[emoji3d:")) {
                            InlineRich3DEmojiText(
                                text = displayStatusContent,
                                style = resolvedTextStyle,
                                color = Color.White,
                                inlineEmojiSize = 26.sp,
                                maxLines = 10,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("status_real_content_text")
                            )
                        } else {
                            Text(
                                text = styledStatusText,
                                style = resolvedTextStyle,
                                textAlign = resolvedTextAlign,
                                maxLines = 10,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("status_real_content_text")
                            )
                        }
                    }
                }

                // 3. Bottom Bar & Interactive Actions Rail (Category diamond badge, plain bottom-left description below it, Lekti Konplè & Audio Ticker)
                val isVisualMediaForBottom = hasVisualMedia ||
                    stat.mediaType == "PHOTO" ||
                    stat.mediaType == "IMAGE" ||
                    stat.mediaType == "VIDEO"
                val bottomDescriptionText = if (stat.mediaType == "VIDEO" && stat.content == "📱 Videyo Pòtrè") "" else stat.content.trim()

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomStart)
                        .navigationBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 12.dp),
                        horizontalAlignment = Alignment.Start,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val durLabel = if (stat.durationHours == 168) "7 Jou" else "${stat.durationHours}h"
                        val badgeText = "💎 ${stat.categoryBadge} • $durLabel"

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Surface(
                                color = PlaspamIndigoPrimary.copy(alpha = 0.92f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.weight(1f, fill = false)
                            ) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            // Compact "Wè tout" button on the same line right next to "...24h" without an icon
                            Surface(
                                color = Color.White.copy(alpha = 0.22f),
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { readingModeStatusId = stat.id }
                                    .testTag("status_we_tout_btn")
                            ) {
                                Text(
                                    text = "Wè tout",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                                    maxLines = 1
                                )
                            }
                        }

                        // Description placed at bottom-left directly below the diamond #Plaspam 24h badge,
                        // with normal text size, no background, styled by the modern Tt font selector,
                        // and truncated after 100 characters with a "..." button to read more.
                        if (isVisualMediaForBottom && bottomDescriptionText.isNotBlank()) {
                            val isDescriptionExpanded = expandedDescriptionsMap[stat.id] ?: false
                            val isLongDescription = bottomDescriptionText.length > 100
                            val visibleDescriptionText = if (isLongDescription && !isDescriptionExpanded) {
                                bottomDescriptionText.take(100).trimEnd()
                            } else {
                                bottomDescriptionText
                            }

                            val styledDescriptionText = remember(visibleDescriptionText) {
                                buildStatusSmartStyledText(
                                    rawText = visibleDescriptionText,
                                    hashtagColor = Color(0xFF7DD3FC),
                                    mentionColor = Color(0xFFFEF08A)
                                )
                            }
                            val bottomDescriptionStyle = MaterialTheme.typography.bodyMedium.copy(
                                fontFamily = resolvedFontFamily,
                                fontStyle = resolvedFontStyle,
                                fontWeight = if (stat.fontStyleIndex == 0 || stat.fontStyleIndex == 3) FontWeight.SemiBold else FontWeight.Normal,
                                fontSize = 14.sp,
                                lineHeight = 20.sp,
                                color = Color.White,
                                textAlign = TextAlign.Start,
                                shadow = if (stat.fontStyleIndex == 3) {
                                    Shadow(
                                        color = gradientPreset.accentColor,
                                        offset = Offset(0f, 0f),
                                        blurRadius = 14f
                                    )
                                } else {
                                    Shadow(
                                        color = Color.Black.copy(alpha = 0.6f),
                                        offset = Offset(0f, 1f),
                                        blurRadius = 4f
                                    )
                                }
                            )

                            Column(
                                horizontalAlignment = Alignment.Start,
                                verticalArrangement = Arrangement.spacedBy(4.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (visibleDescriptionText.contains("[emoji3d:")) {
                                    InlineRich3DEmojiText(
                                        text = visibleDescriptionText,
                                        style = bottomDescriptionStyle,
                                        color = Color.White,
                                        inlineEmojiSize = 16.sp,
                                        maxLines = if (isDescriptionExpanded) 10 else 5,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("status_bottom_description_text")
                                    )
                                } else {
                                    Text(
                                        text = styledDescriptionText,
                                        style = bottomDescriptionStyle,
                                        textAlign = TextAlign.Start,
                                        maxLines = if (isDescriptionExpanded) 10 else 5,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("status_bottom_description_text")
                                    )
                                }

                                if (isLongDescription && !isDescriptionExpanded) {
                                    Text(
                                        text = "...",
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            color = PlaspamCyanAccent
                                        ),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { expandedDescriptionsMap[stat.id] = true }
                                            .padding(horizontal = 4.dp, vertical = 2.dp)
                                            .testTag("status_description_more_btn")
                                    )
                                }
                            }
                        }

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.padding(top = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = gradientPreset.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = stat.audioTrackTitle,
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.92f)),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Right-side Vertical Interactive Actions Bar (Fixed width so buttons NEVER shift or squeeze the left column)
                    val defaultQuickReactions = PostReactionStore.defaultQuickReactions
                    val defaultReactorAvatar = stat.author.avatarUrl
                    val defaultReactorOption = if (pageIndex % 2 == 0) {
                        defaultQuickReactions.getOrElse(2) { defaultQuickReactions.first() } // "Ri" 3D
                    } else {
                        defaultQuickReactions.getOrElse(3) { defaultQuickReactions.first() } // "Dife" 3D
                    }
                    val currentReactorAvatar = latestReactorAvatarMap[stat.id] ?: defaultReactorAvatar
                    val currentReactorName = latestReactorNameMap[stat.id] ?: stat.author.name.ifBlank { "Manm Plaspam" }
                    val currentReactorOption = latestReactionOptionMap[stat.id] ?: defaultReactorOption
                    val userSelectedReaction = selectedReactionOptionMap[stat.id]
                    val reactionLottieTrigger = reactionLottieTriggerMap[stat.id] ?: 0

                    val reactionEmojiPopScale = remember(stat.id) { Animatable(1f) }
                    LaunchedEffect(reactionLottieTrigger) {
                        if (reactionLottieTrigger > 0) {
                            reactionEmojiPopScale.snapTo(0.45f)
                            reactionEmojiPopScale.animateTo(
                                targetValue = 1f,
                                animationSpec = spring(
                                    dampingRatio = Spring.DampingRatioLowBouncy,
                                    stiffness = Spring.StiffnessMedium
                                )
                            )
                        }
                    }

                    val reactionLottieComposition by rememberLottieComposition(
                        LottieCompositionSpec.JsonString(STATUS_REACTION_LOTTIE_JSON)
                    )
                    val reactionLottieProgress by animateLottieCompositionAsState(
                        composition = reactionLottieComposition,
                        iterations = 1,
                        speed = 1.25f,
                        isPlaying = reactionLottieTrigger > 0,
                        restartOnPlay = true
                    )

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier
                            .width(56.dp)
                            .padding(bottom = 4.dp)
                    ) {
                        // Latest Reactor Avatar with frameless 3D reaction emoji + transparent Lottie burst at bottom-left
                        Box(
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("status_last_reactor_box"),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = currentReactorAvatar,
                                contentDescription = "Dènye reyaksyon pa $currentReactorName",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .border(1.5.dp, Color.White.copy(alpha = 0.85f), CircleShape)
                                    .testTag("status_last_reactor_avatar")
                            )

                            // Frameless 3D Emoji + Transparent Lottie Sparkle Burst at bottom-left of the reactor's avatar (zero background color, no ring or border)
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .size(28.dp)
                                    .graphicsLayer {
                                        scaleX = reactionEmojiPopScale.value
                                        scaleY = reactionEmojiPopScale.value
                                    }
                                    .testTag("status_last_reactor_emoji_badge"),
                                contentAlignment = Alignment.Center
                            ) {
                                if (reactionLottieTrigger > 0) {
                                    LottieAnimation(
                                        composition = reactionLottieComposition,
                                        progress = { reactionLottieProgress },
                                        modifier = Modifier
                                            .size(28.dp)
                                            .testTag("status_reaction_lottie_animation")
                                    )
                                }
                                Plaspam3DEmojiImage(
                                    filePath = currentReactorOption.filePath,
                                    contentDescription = currentReactorOption.label,
                                    size = 20.dp,
                                    eagerInlineLoad = true,
                                    modifier = Modifier.testTag("status_last_reactor_3d_emoji_${currentReactorOption.id}")
                                )
                            }
                        }

                        // Like Button (normal tap = Like count increments/decrements; long-press = floating 3D reaction bar; never duplicates 3D emoji)
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .combinedClickable(
                                        onClick = {
                                            if (reactionPickerStatusId == stat.id) {
                                                reactionPickerStatusId = null
                                            } else {
                                                val newState = !isLiked
                                                likedStates[stat.id] = newState
                                                likesCountMap[stat.id] = likesCount + if (newState) 1 else -1
                                                onLikeStatus(stat.id)
                                            }
                                        },
                                        onLongClick = {
                                            reactionPickerStatusId = if (reactionPickerStatusId == stat.id) null else stat.id
                                        }
                                    )
                                    .testTag("status_like_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) PlaspamRose else Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = "${likesCountMap[stat.id] ?: likesCount}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                ),
                                modifier = Modifier.testTag("status_likes_count")
                            )
                        }

                        // Comments Button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = { showCommentsForStatusId = stat.id },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ModeComment,
                                    contentDescription = "Kòmantè",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "${commentsMap[stat.id]?.size ?: 24}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }

                        // Share Button
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    onShareStatus(stat)
                                    if (enableInternalShareSheet) {
                                        shareSheetStatus = stat
                                    }
                                },
                                modifier = Modifier
                                    .size(44.dp)
                                    .testTag("status_share_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Pataje",
                                    tint = Color.White,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = "Pataje",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
                        }
                    }
                }

                // 4. Floating 3D Reaction Picker Overlay (Positioned independently in the Box so it NEVER shifts or overflows any buttons)
                AnimatedVisibility(
                    visible = reactionPickerStatusId == stat.id,
                    enter = fadeIn() + slideInVertically { it / 2 },
                    exit = fadeOut() + slideOutVertically { it / 2 },
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .navigationBarsPadding()
                        .padding(start = 16.dp, end = 72.dp, bottom = 128.dp)
                        .testTag("status_reaction_picker")
                ) {
                    PostReactionPickerOverlay(
                        postId = stat.id,
                        selectedReaction = selectedReactionOptionMap[stat.id],
                        onSelectReaction = { option ->
                            selectedReactionOptionMap[stat.id] = option
                            latestReactionOptionMap[stat.id] = option
                            latestReactorNameMap[stat.id] = "Ou menm"
                            reactionLottieTriggerMap[stat.id] = (reactionLottieTriggerMap[stat.id] ?: 0) + 1
                            reactionPickerStatusId = null
                        },
                        onDismiss = {
                            reactionPickerStatusId = null
                        }
                    )
                }
            }
        }

        // Dedicated Status Detail View ("Detay Estati" — Clean Banner + Plain Description without BG or Borders)
        if (readingModeStatusId != null) {
            val currentReadingStat = statuses.find { it.id == readingModeStatusId }
            if (currentReadingStat != null) {
                val readingPreset = StatusGradientPresets[
                    currentReadingStat.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)
                ]
                val readingGift = remember(currentReadingStat.giftId) {
                    currentReadingStat.giftId?.let { id -> StatusGiftCatalog.find { it.id == id } }
                }
                val readingSticker = remember(currentReadingStat.stickerId) {
                    currentReadingStat.stickerId?.let { id -> POPULAR_ANIMATED_STICKERS.find { it.id == id } }
                }
                val hasBannerMedia = !currentReadingStat.mediaUrl.isNullOrBlank() &&
                    !currentReadingStat.mediaUrl.startsWith("BG_PRESET_")
                val durLabel = if (currentReadingStat.durationHours == 168) "7 Jou" else "${currentReadingStat.durationHours}h"

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                        .testTag("status_detail_screen")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    ) {
                        // Compact Top Header clearly identifying this screen as "Detay Estati"
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                                .testTag("status_detail_header"),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.weight(1f)
                            ) {
                                AsyncImage(
                                    model = currentReadingStat.author.avatarUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(38.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = currentReadingStat.author.name,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Surface(
                                            color = PlaspamIndigoPrimary.copy(alpha = 0.12f),
                                            shape = RoundedCornerShape(50),
                                            modifier = Modifier.testTag("status_detail_badge")
                                        ) {
                                            Text(
                                                text = "Detay Estati",
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontWeight = FontWeight.Bold,
                                                    color = PlaspamIndigoPrimary
                                                ),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Text(
                                        text = "@${currentReadingStat.author.username} • ${currentReadingStat.privacyAudience}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            IconButton(
                                onClick = { readingModeStatusId = null },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                                    .testTag("status_detail_close_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fèmen Detay",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Status Content presented as an edge-to-edge Banner (without any custom doodle card)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 180.dp)
                                .testTag("status_detail_banner")
                        ) {
                            if (hasBannerMedia && !currentReadingStat.mediaUrl.isNullOrBlank()) {
                                AsyncImage(
                                    model = currentReadingStat.mediaUrl.substringBefore("#"),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(240.dp),
                                    contentScale = ContentScale.Crop
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(180.dp)
                                        .background(Brush.linearGradient(readingPreset.colors))
                                )
                            }

                            // Subtle overlay for Gift / Sticker if present on the status
                            if (readingGift != null || readingSticker != null) {
                                Row(
                                    modifier = Modifier
                                        .align(Alignment.Center)
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (readingGift != null) {
                                        ResplendentStatusGiftShowcase(
                                            gift = readingGift,
                                            artworkSize = 64.dp
                                        )
                                    }
                                    if (readingSticker != null) {
                                        AnimatedStickerVisual(sticker = readingSticker, size = 36.dp)
                                    }
                                }
                            }

                            // Compact category & duration badge tucked cleanly at bottom-left of the banner
                            Surface(
                                color = Color.Black.copy(alpha = 0.55f),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(horizontal = 16.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = "💎 ${currentReadingStat.categoryBadge} • $durLabel",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    ),
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Plain, borderless, backgroundless Description / Long Text directly below the Banner
                        if (currentReadingStat.content.isNotBlank()) {
                            val styledDetailText = remember(currentReadingStat.content) {
                                buildStatusSmartStyledText(
                                    rawText = currentReadingStat.content,
                                    hashtagColor = PlaspamIndigoPrimary,
                                    mentionColor = PlaspamRose
                                )
                            }
                            Text(
                                text = styledDetailText,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    lineHeight = 26.sp,
                                    color = MaterialTheme.colorScheme.onBackground
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                                    .testTag("status_detail_description")
                            )
                        }

                        // Subtle Audio Track line
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.MusicNote,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = currentReadingStat.audioTrackTitle,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.Medium
                                )
                            )
                        }
                    }
                }
            }
        }

        // Unified Comments Bottom Sheet Dialog
        showCommentsForStatusId?.let { currentStatusId ->
            val statusComments = commentsMap[currentStatusId] ?: emptyList()

            PostCommentsBottomSheet(
                postId = currentStatusId,
                comments = statusComments,
                onDismissRequest = { showCommentsForStatusId = null },
                onAddComment = onAddComment,
                onLikeComment = { commentId -> onLikeComment(currentStatusId, commentId) },
                onReactComment = { commentId, reaction -> onReactComment(currentStatusId, commentId, reaction) },
                onUserClick = onOpenAuthorProfile
            )
        }

        // Share & Report Status Bottom Sheet Dialog
        shareSheetStatus?.let { targetStat ->
            val syntheticPost = remember(targetStat) {
                Post(
                    id = targetStat.id,
                    author = targetStat.author,
                    type = PostType.TEXT,
                    title = targetStat.title,
                    content = targetStat.content,
                    mediaUrl = targetStat.mediaUrl ?: "",
                    timestamp = targetStat.timestamp
                )
            }
            SharePostBottomSheet(
                post = syntheticPost,
                conversations = emptyList(),
                onSendToChat = { _, _ -> },
                onNavigateToChat = {},
                onReportContent = { reason ->
                    onReportStatus?.invoke(targetStat.id, reason)
                },
                onDismiss = { shareSheetStatus = null }
            )
        }
    }
}
