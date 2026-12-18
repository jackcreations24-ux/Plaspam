package com.zoutiw.plaspam.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.POPULAR_ANIMATED_STICKERS
import com.zoutiw.plaspam.ui.components.PostReactionOption
import com.zoutiw.plaspam.ui.components.StatusGiftCatalog
import com.zoutiw.plaspam.ui.components.StatusGradientPresets
import com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle
import com.zoutiw.plaspam.ui.components.statusDoodleWallpaper
import kotlinx.coroutines.launch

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
    currentUser: User? = null,
    onFollowAuthor: ((authorId: String, currentFollowing: Boolean) -> Unit)? = null,
    onReactStatus: ((statusId: String, reactionId: String) -> Unit)? = null,
    onSyncStatusDetails: ((ownerUid: String, statusId: String) -> Unit)? = null,
    onEditStatus: ((StatusEditPayload) -> Unit)? = null,
    onDeleteStatus: ((String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    LaunchedEffect(statuses.isEmpty()) {
        if (statuses.isEmpty()) onDismiss()
    }
    if (statuses.isEmpty()) {
        Box(
            modifier = modifier
                .fillMaxSize()
                .background(Color.Black)
                .testTag("plaspam_status_feed")
        )
        return
    }

    val initialIndex = statuses.indexOfFirst { it.id == initialStatusId }.let { if (it >= 0) it else 0 }
    val pagerState = rememberPagerState(initialPage = initialIndex, pageCount = { statuses.size })
    val hostContext = LocalContext.current
    val emojiRepository = remember(hostContext) { EmojiRepository.getInstance(hostContext) }
    val allReactionEmojis = emojiRepository.emojis.value

    LaunchedEffect(statuses.size) {
        if (statuses.isNotEmpty() && pagerState.currentPage >= statuses.size) {
            pagerState.scrollToPage((statuses.size - 1).coerceAtLeast(0))
        }
    }

    LaunchedEffect(pagerState.currentPage, statuses) {
        if (pagerState.currentPage in statuses.indices) {
            val activeStat = statuses[pagerState.currentPage]
            onMarkStatusViewed?.invoke(activeStat.id)
            onSyncStatusDetails?.invoke(activeStat.author.id, activeStat.id)
        }
    }
    LaunchedEffect(initialStatusId) {
        if (initialStatusId != null) {
            onMarkStatusViewed?.invoke(initialStatusId)
            statuses.find { it.id == initialStatusId }?.let { activeStat ->
                onSyncStatusDetails?.invoke(activeStat.author.id, activeStat.id)
            }
        }
    }

    val likedStates = remember { mutableStateMapOf<String, Boolean>() }
    val likesCountMap = remember { mutableStateMapOf<String, Int>() }
    val followOptimisticMap = remember { mutableStateMapOf<String, Boolean>() }
    val playingVoiceMap = remember { mutableStateMapOf<String, Boolean>() }
    val mutedAudioTrackMap = remember { mutableStateMapOf<String, Boolean>() }
    val expandedDescriptionsMap = remember { mutableStateMapOf<String, Boolean>() }
    val selectedReactionOptionMap = remember { mutableStateMapOf<String, PostReactionOption>() }
    val latestReactorAvatarMap = remember { mutableStateMapOf<String, String>() }
    val latestReactorNameMap = remember { mutableStateMapOf<String, String>() }
    val latestReactionOptionMap = remember { mutableStateMapOf<String, PostReactionOption>() }
    val reactionLottieTriggerMap = remember { mutableStateMapOf<String, Int>() }

    var reactionPickerStatusId by remember { mutableStateOf<String?>(null) }
    var readingModeStatusId by remember { mutableStateOf<String?>(null) }
    var showCommentsForStatusId by remember { mutableStateOf<String?>(null) }
    var shareSheetStatus by remember { mutableStateOf<StatusItem?>(null) }
    var ownerMenuStatusId by remember { mutableStateOf<String?>(null) }
    var editingStatus by remember { mutableStateOf<StatusItem?>(null) }
    var deletingStatus by remember { mutableStateOf<StatusItem?>(null) }

    val scope = rememberCoroutineScope()
    val animOffsetX = remember { Animatable(0f) }
    val dismissThreshold = 140f
    val isOverlayModalOpen = editingStatus != null || deletingStatus != null || ownerMenuStatusId != null

    BackHandler {
        when {
            deletingStatus != null -> deletingStatus = null
            editingStatus != null -> editingStatus = null
            ownerMenuStatusId != null -> ownerMenuStatusId = null
            readingModeStatusId != null -> readingModeStatusId = null
            showCommentsForStatusId != null -> showCommentsForStatusId = null
            shareSheetStatus != null -> shareSheetStatus = null
            else -> scope.launch {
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
            .pointerInput(isOverlayModalOpen) {
                if (isOverlayModalOpen) return@pointerInput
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
                        scope.launch { animOffsetX.snapTo(animOffsetX.value + dragAmount) }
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
            userScrollEnabled = !isOverlayModalOpen,
            modifier = Modifier.fillMaxSize()
        ) { pageIndex ->
            if (pageIndex !in statuses.indices) return@VerticalPager
            val stat = statuses[pageIndex]
            LaunchedEffect(stat.id, stat.isLikedByMe, stat.likesCount) {
                likedStates.remove(stat.id)
                likesCountMap.remove(stat.id)
            }
            LaunchedEffect(stat.author.id, stat.author.isFollowing) {
                followOptimisticMap.remove(stat.author.id)
            }
            LaunchedEffect(stat.id, stat.myReactionId, stat.latestReactionId) {
                if (!stat.myReactionId.isNullOrBlank()) selectedReactionOptionMap.remove(stat.id)
                if (!stat.latestReactionId.isNullOrBlank()) {
                    latestReactionOptionMap.remove(stat.id)
                    latestReactorAvatarMap.remove(stat.id)
                    latestReactorNameMap.remove(stat.id)
                }
            }

            val isLiked = likedStates[stat.id] ?: stat.isLikedByMe
            val likesCount = likesCountMap[stat.id] ?: stat.likesCount
            val isOwnStatus = currentUser != null && stat.author.id == currentUser.id
            val isFollowed = followOptimisticMap[stat.author.id] ?: stat.author.isFollowing
            val isPlayingVoice = playingVoiceMap[stat.id] ?: false
            val isCurrentPage = pagerState.currentPage == pageIndex
            val isAudioOrVoiceType = stat.mediaType == "VOICE" || stat.mediaType == "AUDIO"
            val voiceAudioUri = remember(stat.mediaUrl, stat.audioTrackUri, stat.mediaType) {
                if (isAudioOrVoiceType || stat.voiceDurationSeconds > 0) {
                    stat.mediaUrl?.substringBefore("#")?.takeIf { it.isNotBlank() && !it.startsWith("BG_PRESET_") }
                        ?: stat.audioTrackUri?.takeIf { it.isNotBlank() }
                } else null
            }
            val bgAudioUri = remember(stat.audioTrackUri, isAudioOrVoiceType) {
                if (!isAudioOrVoiceType) stat.audioTrackUri?.takeIf { it.isNotBlank() } else null
            }
            val isBgAudioMuted = mutedAudioTrackMap[stat.id] ?: false

            LaunchedEffect(isCurrentPage, stat.id) {
                if (!isCurrentPage && playingVoiceMap[stat.id] == true) playingVoiceMap[stat.id] = false
            }

            val voiceContext = LocalContext.current
            val shouldPlayVoiceAudio = (isCurrentPage || readingModeStatusId == stat.id) &&
                !isOverlayModalOpen && isPlayingVoice && !voiceAudioUri.isNullOrBlank()
            DisposableEffect(shouldPlayVoiceAudio, voiceAudioUri, stat.id) {
                val player = if (shouldPlayVoiceAudio && voiceAudioUri != null) {
                    try {
                        val resolvedUri = com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(voiceAudioUri)
                        ExoPlayer.Builder(voiceContext.applicationContext).build().apply {
                            repeatMode = Player.REPEAT_MODE_OFF
                            setMediaItem(MediaItem.fromUri(resolvedUri))
                            prepare()
                            playWhenReady = true
                        }
                    } catch (_: Throwable) { null }
                } else null
                val listener = object : Player.Listener {
                    override fun onPlaybackStateChanged(playbackState: Int) {
                        if (playbackState == Player.STATE_ENDED) playingVoiceMap[stat.id] = false
                    }
                    override fun onPlayerError(error: PlaybackException) {
                        playingVoiceMap[stat.id] = false
                    }
                }
                if (player != null) player.addListener(listener)
                else if (shouldPlayVoiceAudio) playingVoiceMap[stat.id] = false
                onDispose {
                    try { player?.removeListener(listener); player?.stop(); player?.release() } catch (_: Throwable) {}
                }
            }

            val shouldPlayBgAudio = isCurrentPage && readingModeStatusId == null &&
                !isOverlayModalOpen && !isPlayingVoice && !isBgAudioMuted && !bgAudioUri.isNullOrBlank()
            DisposableEffect(shouldPlayBgAudio, bgAudioUri, stat.id) {
                val bgPlayer = if (shouldPlayBgAudio && bgAudioUri != null) {
                    try {
                        val resolvedUri = com.zoutiw.plaspam.playback.PlaybackViewModel.resolvePlayableMediaUrl(bgAudioUri)
                        ExoPlayer.Builder(voiceContext.applicationContext).build().apply {
                            repeatMode = Player.REPEAT_MODE_ONE
                            setMediaItem(MediaItem.fromUri(resolvedUri))
                            prepare()
                            playWhenReady = true
                        }
                    } catch (_: Throwable) { null }
                } else null
                onDispose {
                    try { bgPlayer?.stop(); bgPlayer?.release() } catch (_: Throwable) {}
                }
            }

            val infiniteTransition = rememberInfiniteTransition(label = "disc")
            val voiceWavePhase by infiniteTransition.animateFloat(
                initialValue = 0.35f,
                targetValue = 1.0f,
                animationSpec = infiniteRepeatable(
                    animation = tween(520, easing = FastOutSlowInEasing),
                    repeatMode = RepeatMode.Reverse
                ),
                label = "voice_wave_phase"
            )

            val studioTextStyle = remember(stat.mediaUrl) { parseStudioTextPostStyle(stat.mediaUrl) }
            val hasVisualMedia = !isAudioOrVoiceType &&
                !stat.mediaUrl.isNullOrBlank() && !stat.mediaUrl.startsWith("BG_PRESET_")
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

                if (hasVisualMedia && stat.mediaUrl != null) {
                    PlaspamStatusVisualMediaBackdrop(
                        stat = stat,
                        mediaUrl = stat.mediaUrl,
                        gradientPreset = gradientPreset,
                        isCurrentPage = isCurrentPage,
                        isMediaLoadingOverride = isMediaLoadingOverride
                    )
                }

                PlaspamStatusTopHeader(
                    stat = stat,
                    isOwnStatus = isOwnStatus,
                    isFollowed = isFollowed,
                    ownerMenuExpanded = ownerMenuStatusId == stat.id,
                    onOpenOwnerMenu = { ownerMenuStatusId = stat.id },
                    onDismissOwnerMenu = { ownerMenuStatusId = null },
                    onEditClick = { ownerMenuStatusId = null; editingStatus = stat },
                    onDeleteClick = { ownerMenuStatusId = null; deletingStatus = stat },
                    onFollowClick = {
                        followOptimisticMap[stat.author.id] = !isFollowed
                        onFollowAuthor?.invoke(stat.author.id, isFollowed)
                    },
                    onCloseClick = {
                        scope.launch {
                            animOffsetX.animateTo(1200f, tween(200))
                            onDismiss()
                        }
                    }
                )

                PlaspamStatusCenterContent(
                    stat = stat,
                    hasVisualMedia = hasVisualMedia,
                    gradientPreset = gradientPreset,
                    matchedGift = matchedGift,
                    matchedSticker = matchedSticker,
                    isPlayingVoice = isPlayingVoice,
                    voiceWavePhase = voiceWavePhase,
                    studioTextStyle = studioTextStyle,
                    resolvedHorizontalAlignment = resolvedHorizontalAlignment,
                    resolvedTextAlign = resolvedTextAlign,
                    resolvedFontFamily = resolvedFontFamily,
                    resolvedFontStyle = resolvedFontStyle,
                    onToggleVoicePlay = { playingVoiceMap[stat.id] = !isPlayingVoice }
                )

                PlaspamStatusBottomAndActions(
                    stat = stat,
                    hasVisualMedia = hasVisualMedia,
                    gradientPreset = gradientPreset,
                    resolvedFontFamily = resolvedFontFamily,
                    resolvedFontStyle = resolvedFontStyle,
                    bgAudioUri = bgAudioUri,
                    isBgAudioMuted = isBgAudioMuted,
                    onToggleBgAudioMuted = { mutedAudioTrackMap[stat.id] = !isBgAudioMuted },
                    isDescriptionExpanded = expandedDescriptionsMap[stat.id] ?: false,
                    onExpandDescription = { expandedDescriptionsMap[stat.id] = true },
                    onOpenReadingMode = { readingModeStatusId = stat.id },
                    isLiked = isLiked,
                    likesCount = likesCount,
                    resolvedCommentsCount = maxOf(commentsMap[stat.id]?.size ?: 0, stat.commentsCount),
                    allReactionEmojis = allReactionEmojis,
                    selectedReactionOverride = selectedReactionOptionMap[stat.id],
                    latestReactionOverride = latestReactionOptionMap[stat.id],
                    latestReactorAvatarOverride = latestReactorAvatarMap[stat.id],
                    latestReactorNameOverride = latestReactorNameMap[stat.id],
                    reactionLottieTrigger = reactionLottieTriggerMap[stat.id] ?: 0,
                    isReactionPickerVisible = reactionPickerStatusId == stat.id,
                    onLikeClick = {
                        if (reactionPickerStatusId == stat.id) {
                            reactionPickerStatusId = null
                        } else {
                            val newState = !isLiked
                            likedStates[stat.id] = newState
                            likesCountMap[stat.id] = (likesCount + if (newState) 1 else -1).coerceAtLeast(0)
                            onLikeStatus(stat.id)
                        }
                    },
                    onToggleReactionPicker = {
                        reactionPickerStatusId = if (reactionPickerStatusId == stat.id) null else stat.id
                    },
                    onOpenComments = { showCommentsForStatusId = stat.id },
                    onShareClick = {
                        onShareStatus(stat)
                        if (enableInternalShareSheet) shareSheetStatus = stat
                    },
                    onSelectReaction = { option ->
                        selectedReactionOptionMap[stat.id] = option
                        latestReactionOptionMap[stat.id] = option
                        latestReactorNameMap[stat.id] = currentUser?.name?.ifBlank { currentUser.username }.orEmpty()
                        latestReactorAvatarMap[stat.id] = currentUser?.avatarUrl.orEmpty()
                        reactionLottieTriggerMap[stat.id] = (reactionLottieTriggerMap[stat.id] ?: 0) + 1
                        reactionPickerStatusId = null
                        onReactStatus?.invoke(stat.id, option.id)
                    },
                    onDismissReactionPicker = { reactionPickerStatusId = null }
                )
            }
        }

        PlaspamStatusFeedModalsHost(
            statuses = statuses,
            readingModeStatusId = readingModeStatusId,
            onCloseReadingMode = { readingModeStatusId = null },
            isStatusPlayingVoice = { id -> playingVoiceMap[id] ?: false },
            onToggleStatusVoicePlay = { id -> playingVoiceMap[id] = !(playingVoiceMap[id] ?: false) },
            showCommentsForStatusId = showCommentsForStatusId,
            onDismissComments = { showCommentsForStatusId = null },
            commentsMap = commentsMap,
            onAddComment = onAddComment,
            onLikeComment = onLikeComment,
            onReactComment = onReactComment,
            onOpenAuthorProfile = onOpenAuthorProfile,
            shareSheetStatus = shareSheetStatus,
            onDismissShareSheet = { shareSheetStatus = null },
            onReportStatus = onReportStatus,
            editingStatus = editingStatus,
            onDismissEdit = { editingStatus = null },
            onEditStatus = onEditStatus,
            deletingStatus = deletingStatus,
            onDismissDelete = { deletingStatus = null },
            onConfirmDelete = { deleteId ->
                deletingStatus = null
                if (readingModeStatusId == deleteId) readingModeStatusId = null
                if (showCommentsForStatusId == deleteId) showCommentsForStatusId = null
                if (shareSheetStatus?.id == deleteId) shareSheetStatus = null
                onDeleteStatus?.invoke(deleteId)
            }
        )
    }
}
