package com.gwowapp.ui.screens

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
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.compose.runtime.DisposableEffect
import com.gwowapp.data.model.Comment
import com.gwowapp.data.model.StatusItem
import com.gwowapp.ui.components.AnimatedStickerVisual
import com.gwowapp.ui.components.POPULAR_ANIMATED_STICKERS
import com.gwowapp.ui.components.PostCommentsBottomSheet
import com.gwowapp.ui.components.ResplendentStatusGiftShowcase
import com.gwowapp.ui.components.StatusGiftArtwork
import com.gwowapp.ui.components.StatusGiftCatalog
import com.gwowapp.ui.components.StatusGradientPresets
import com.gwowapp.ui.components.buildStatusSmartStyledText
import com.gwowapp.ui.components.statusDoodleWallpaper
import com.gwowapp.ui.theme.GwowCyanAccent
import com.gwowapp.ui.theme.GwowEmerald
import com.gwowapp.ui.theme.GwowIndigoPrimary
import com.gwowapp.ui.theme.GwowRose
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatusTikTokFeedScreen(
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

    // Dedicated reading mode state per status ID
    var readingModeStatusId by remember { mutableStateOf<String?>(null) }

    // Comments sheet state
    var showCommentsForStatusId by remember { mutableStateOf<String?>(null) }

    val scope = rememberCoroutineScope()
    val animOffsetX = remember { Animatable(0f) }
    val dismissThreshold = 140f

    // Optimized Back Navigation for Status Screen
    BackHandler {
        if (readingModeStatusId != null) {
            readingModeStatusId = null
        } else if (showCommentsForStatusId != null) {
            showCommentsForStatusId = null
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
            .testTag("status_tiktok_feed")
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
            val likesCount = likesCountMap[stat.id] ?: (stat.viewsCount.coerceAtLeast(15))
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

            val gradientPreset = StatusGradientPresets[
                stat.backgroundGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)
            ]

            val matchedGift = remember(stat.giftId) {
                stat.giftId?.let { id -> StatusGiftCatalog.find { it.id == id } }
            }
            val matchedSticker = remember(stat.stickerId) {
                stat.stickerId?.let { id -> POPULAR_ANIMATED_STICKERS.find { it.id == id } }
            }

            val resolvedTextAlign = when (stat.textAlignIndex) {
                1 -> TextAlign.Start
                2 -> TextAlign.End
                else -> TextAlign.Center
            }
            val resolvedHorizontalAlignment = when (stat.textAlignIndex) {
                1 -> Alignment.Start
                2 -> Alignment.End
                else -> Alignment.CenterHorizontally
            }
            val resolvedFontFamily = when (stat.fontStyleIndex) {
                1 -> FontFamily.Serif
                2 -> FontFamily.Monospace
                else -> FontFamily.SansSerif
            }

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .statusDoodleWallpaper(gradientPreset)
            ) {
                // Background visual asset / custom photo with Ambient Glass Reflection Effect & Natural Fit (Zero Distortion)
                if (!stat.mediaUrl.isNullOrBlank()) {
                    // 1. Ambient Glass Blur Reflection Backdrop (casts image colors/light across the app)
                    AsyncImage(
                        model = stat.mediaUrl,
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

                    // 2. Naturally Fitted Foreground Image (Zero distortion, preserving exact aspect ratio with glass frame)
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 96.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = Color.Black.copy(alpha = 0.45f),
                            border = BorderStroke(1.dp, Color.White.copy(alpha = 0.28f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .wrapContentHeight()
                                .shadow(16.dp, RoundedCornerShape(20.dp))
                        ) {
                            AsyncImage(
                                model = stat.mediaUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .wrapContentHeight()
                                    .clip(RoundedCornerShape(20.dp))
                            )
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
                                    Brush.sweepGradient(listOf(GwowIndigoPrimary, GwowCyanAccent, GwowEmerald)),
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
                                    tint = GwowCyanAccent,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                            Text(
                                text = "@${stat.author.username} • ${stat.categoryBadge} • ${stat.privacyAudience}",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        // Follow Button
                        if (!isFollowed) {
                            Button(
                                onClick = { followedStates[stat.author.id] = true },
                                colors = ButtonDefaults.buttonColors(containerColor = GwowRose),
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
                    // Video Story Mode Badge when mediaType == "VIDEO"
                    if (stat.mediaType == "VIDEO") {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color.Black.copy(alpha = 0.55f),
                            border = BorderStroke(1.dp, gradientPreset.accentColor.copy(alpha = 0.7f)),
                            modifier = Modifier.padding(bottom = 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = null,
                                    tint = gradientPreset.accentColor,
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = "Videyo Story HD",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White
                                    )
                                )
                            }
                        }
                    }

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

                    // Primary Status Content Text rendered directly on the Real Status Canvas
                    if (stat.content.isNotBlank()) {
                        val dynamicFontSize = when {
                            stat.content.length <= 60 -> 28.sp
                            stat.content.length <= 140 -> 23.sp
                            stat.content.length <= 260 -> 19.sp
                            else -> 16.5.sp
                        }
                        val dynamicLineHeight = when {
                            stat.content.length <= 60 -> 36.sp
                            stat.content.length <= 140 -> 30.sp
                            stat.content.length <= 260 -> 26.sp
                            else -> 23.sp
                        }

                        val styledStatusText = remember(stat.content) {
                            buildStatusSmartStyledText(
                                rawText = stat.content,
                                hashtagColor = Color(0xFF7DD3FC),
                                mentionColor = Color(0xFFFEF08A)
                            )
                        }

                        Text(
                            text = styledStatusText,
                            style = MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = resolvedFontFamily,
                                fontStyle = if (stat.fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
                                fontWeight = if (stat.content.length <= 160) FontWeight.ExtraBold else FontWeight.Bold,
                                fontSize = dynamicFontSize,
                                lineHeight = dynamicLineHeight,
                                color = Color.White,
                                textAlign = resolvedTextAlign,
                                shadow = if (stat.fontStyleIndex == 3) {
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
                            ),
                            textAlign = resolvedTextAlign,
                            maxLines = 10,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("status_real_content_text")
                        )
                    }
                }

                // 3. Bottom Bar & Interactive Actions Rail (No duplicate Title/Description — only Category pill, Lekti Konplè & Audio Ticker)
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        val hasDistinctLegacyTitle = stat.title.isNotBlank() &&
                            !stat.title.equals(stat.content, ignoreCase = true) &&
                            !stat.title.equals(stat.categoryBadge, ignoreCase = true)

                        val badgeText = if (hasDistinctLegacyTitle) {
                            "✨ ${stat.categoryBadge} • ${stat.title}"
                        } else {
                            val durLabel = if (stat.durationHours == 168) "7 Jou" else "${stat.durationHours}h"
                            "✨ ${stat.categoryBadge} • $durLabel"
                        }

                        Surface(
                            color = GwowIndigoPrimary.copy(alpha = 0.92f),
                            shape = RoundedCornerShape(50)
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

                        // Dedicated Read Mode Trigger Button
                        Button(
                            onClick = { readingModeStatusId = stat.id },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.2f)),
                            shape = RoundedCornerShape(18.dp),
                            modifier = Modifier.height(36.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.MenuBook,
                                contentDescription = null,
                                tint = GwowCyanAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Lekti Konplè (Mòd Espesyal)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            )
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

                    // Right-side TikTok Interactive Actions Bar
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.padding(bottom = 4.dp)
                    ) {
                        // Profile Rotating Disc avatar
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .rotate(discRotation)
                                .background(
                                    Brush.sweepGradient(listOf(Color.DarkGray, Color.LightGray, Color.DarkGray)),
                                    CircleShape
                                )
                                .padding(2.dp)
                                .clip(CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = stat.author.avatarUrl,
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(42.dp)
                                    .clip(CircleShape)
                            )
                        }

                        // Like Button with heart pop effect
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            IconButton(
                                onClick = {
                                    val newState = !isLiked
                                    likedStates[stat.id] = newState
                                    likesCountMap[stat.id] = likesCount + if (newState) 1 else -1
                                    onLikeStatus(stat.id)
                                },
                                modifier = Modifier.size(44.dp)
                            ) {
                                Icon(
                                    imageVector = if (isLiked) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                    contentDescription = "Like",
                                    tint = if (isLiked) GwowRose else Color.White,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                            Text(
                                text = "${likesCountMap[stat.id] ?: likesCount}",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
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
                                onClick = { onShareStatus(stat) },
                                modifier = Modifier.size(44.dp)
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
            }
        }

        // Dedicated Full Reading Page View (Paj Lekti Espesyal Total)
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
                val readingTextAlign = when (currentReadingStat.textAlignIndex) {
                    1 -> TextAlign.Start
                    2 -> TextAlign.End
                    else -> TextAlign.Center
                }
                val readingFontFamily = when (currentReadingStat.fontStyleIndex) {
                    1 -> FontFamily.Serif
                    2 -> FontFamily.Monospace
                    else -> FontFamily.SansSerif
                }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .navigationBarsPadding()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(24.dp)
                    ) {
                        // Header bar with close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                AsyncImage(
                                    model = currentReadingStat.author.avatarUrl,
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(40.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = currentReadingStat.author.name,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                                    )
                                    Text(
                                        text = "@${currentReadingStat.author.username} • ${currentReadingStat.privacyAudience}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            IconButton(
                                onClick = { readingModeStatusId = null },
                                modifier = Modifier
                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fèmen Lekti"
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(
                                text = "✨ ${currentReadingStat.categoryBadge}",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                ),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }

                        Spacer(modifier = Modifier.height(18.dp))

                        // Live Styled Status Canvas Preview inside Full Reading Mode
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .statusDoodleWallpaper(readingPreset)
                                .border(
                                    width = 1.2.dp,
                                    color = readingPreset.accentColor.copy(alpha = 0.55f),
                                    shape = RoundedCornerShape(24.dp)
                                )
                                .padding(horizontal = 22.dp, vertical = 32.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                if (readingGift != null) {
                                    ResplendentStatusGiftShowcase(
                                        gift = readingGift,
                                        artworkSize = 74.dp
                                    )
                                }
                                if (readingSticker != null) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AnimatedStickerVisual(sticker = readingSticker, size = 34.dp)
                                        Text(
                                            text = readingSticker.name,
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White
                                            )
                                        )
                                    }
                                }
                                val styledReadingText = remember(currentReadingStat.content) {
                                    buildStatusSmartStyledText(
                                        rawText = currentReadingStat.content,
                                        hashtagColor = Color(0xFF7DD3FC),
                                        mentionColor = Color(0xFFFEF08A)
                                    )
                                }
                                Text(
                                    text = styledReadingText,
                                    style = MaterialTheme.typography.headlineSmall.copy(
                                        fontFamily = readingFontFamily,
                                        fontStyle = if (currentReadingStat.fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        lineHeight = 32.sp,
                                        textAlign = readingTextAlign
                                    ),
                                    textAlign = readingTextAlign
                                )
                            }
                        }

                        if (!currentReadingStat.mediaUrl.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(18.dp))
                            AsyncImage(
                                model = currentReadingStat.mediaUrl,
                                contentDescription = null,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(220.dp)
                                    .clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))

                        // Full Content Text with optimized readability
                        Text(
                            text = currentReadingStat.content,
                            style = MaterialTheme.typography.bodyLarge.copy(
                                lineHeight = 28.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        )

                        Spacer(modifier = Modifier.height(14.dp))

                        Row(verticalAlignment = Alignment.CenterVertically) {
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
                                    fontWeight = FontWeight.SemiBold
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(32.dp))

                        Button(
                            onClick = { readingModeStatusId = null },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp),
                            shape = RoundedCornerShape(25.dp)
                        ) {
                            Text(
                                text = "Retounen nan Feed Estati a",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }
        }

        // Unified Comments Bottom Sheet Dialog
        if (showCommentsForStatusId != null) {
            val currentStatusId = showCommentsForStatusId!!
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
    }
}

