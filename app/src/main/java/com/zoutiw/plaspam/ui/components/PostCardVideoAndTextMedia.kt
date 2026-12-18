package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeOff
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
@Composable
internal fun PostVideoMedia(
    post: Post,
    onOpenWatchMode: (Post) -> Unit,
    isInlinePlaying: Boolean,
    isMuted: Boolean,
    currentPositionMs: Long,
    effectiveDurationMs: Long,
    onToggleMute: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onAttachPlayerView: ((PlayerView) -> Unit)?,
    onDetachPlayerView: ((PlayerView) -> Unit)?
) {
    val density = LocalDensity.current
    val progressThickness = with(density) { 3.toDp() }
    var isScrubbing by remember(post.id) { mutableStateOf(false) }
    var scrubProgress by remember(post.id) { mutableFloatStateOf(0f) }

    val localCtx = LocalContext.current
    val durationMs = (if (isInlinePlaying && effectiveDurationMs > 0L) effectiveDurationMs else post.durationMs).coerceAtLeast(1L)
    val activePosMs = if (isInlinePlaying) currentPositionMs.coerceIn(0L, durationMs) else 0L
    val rawProgress = (activePosMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    val isRecordedBundle = remember(post.mediaUrl) {
        RecordedVideoBundleHelper.isRecordedCameraVideoUri(localCtx, post.mediaUrl)
    }
    var recordedBundleFrames by remember(post.mediaUrl) {
        mutableStateOf<List<android.graphics.Bitmap>>(emptyList())
    }
    LaunchedEffect(post.mediaUrl, isInlinePlaying, isRecordedBundle) {
        if (isInlinePlaying && isRecordedBundle && recordedBundleFrames.isEmpty()) {
            recordedBundleFrames = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                RecordedVideoBundleHelper.loadRecordedVideoFrames(localCtx, post.mediaUrl)
            }
        }
    }
    remember(recordedBundleFrames, activePosMs, durationMs) {
        RecordedVideoBundleHelper.frameForPosition(
            frames = recordedBundleFrames,
            positionMs = activePosMs,
            startMs = 0L,
            endMs = durationMs
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(16f / 9f)
            .background(Color.Black)
            .clickable { onOpenWatchMode(post) }
            .testTag("feed_video_player_${post.id}"),
        contentAlignment = Alignment.Center
    ) {
        SmartVideoThumbnailImage(
            videoUrl = post.mediaUrl,
            customThumbnailUrl = post.thumbnailUrl,
            contentDescription = post.title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Automatic inline video playback surface when inside the active Feed reading zone
        if (isInlinePlaying && onAttachPlayerView != null) {
            AndroidView(
                factory = { ctx ->
                    val playerView = try {
                        android.view.LayoutInflater.from(ctx)
                            .inflate(com.zoutiw.plaspam.R.layout.plaspam_texture_player_view, null) as PlayerView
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
                        setBackgroundColor(android.graphics.Color.TRANSPARENT)
                        onAttachPlayerView(this)
                    }
                },
                update = { view ->
                    onAttachPlayerView(view)
                },
                onRelease = { view ->
                    onDetachPlayerView?.invoke(view)
                },
                modifier = Modifier.fillMaxSize()
            )
        }

        // Top-Right Mute / Unmute Button (Transparent background)
        IconButton(
            onClick = onToggleMute,
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(10.dp)
                .size(36.dp)
                .testTag("feed_video_mute_btn_${post.id}")
        ) {
            Icon(
                imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                contentDescription = if (isMuted) "Limen son" else "Koupe son",
                tint = Color.White,
                modifier = Modifier.size(22.dp)
            )
        }

        // Timestamps floating right above the bottom-edge progress line (Zero background)
        val timeTextShadow = Shadow(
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
            Text(
                text = formatDuration(
                    if (isScrubbing) (scrubProgress * durationMs).toLong() else activePosMs
                ),
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    shadow = timeTextShadow
                ),
                color = Color.White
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

        // Bottom-edge WatchMode Progress Bar placed directly on the player's bottom border line (0dp padding, 0 background)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxWidth()
                .height(24.dp)
                .align(Alignment.BottomCenter)
                .testTag("feed_video_progress_slider_${post.id}")
                .pointerInput(post.id, durationMs) {
                    detectHorizontalDragGestures(
                        onDragStart = { offset ->
                            isScrubbing = true
                            scrubProgress = (offset.x / this.size.width).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            isScrubbing = false
                            val targetMs = (scrubProgress * durationMs).toLong()
                            onSeekTo(targetMs)
                        },
                        onDragCancel = {
                            isScrubbing = false
                        },
                        onHorizontalDrag = { change, _ ->
                            change.consume()
                            scrubProgress = (change.position.x / this.size.width).coerceIn(0f, 1f)
                        }
                    )
                }
                .pointerInput(post.id, durationMs) {
                    detectTapGestures { offset ->
                        val progress = (offset.x / this.size.width).coerceIn(0f, 1f)
                        val targetMs = (progress * durationMs).toLong()
                        onSeekTo(targetMs)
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
                    .background(PlaspamIndigoPrimary)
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
                        y = (thumbSize - progressThickness) / 2
                    )
                    .size(thumbSize)
                    .background(Color.White, CircleShape)
                    .shadow(2.dp, CircleShape)
            )
        }
    }
}

@Composable
internal fun PostColoredTextMedia(post: Post) {
    val studioStyle = remember(post.mediaUrl) { parseStudioTextPostStyle(post.mediaUrl) }
    if (studioStyle != null && studioStyle.hasColoredBg) {
        var isCardTextExpanded by remember(post.id) { mutableStateOf(false) }
        val context = LocalContext.current
        val emojiRepo = remember { EmojiRepository.getInstance(context) }
        val (cleanCaption, inline3DEmojis) = remember(post.content) {
            parseTextAnd3DEmojis(post.content, emojiRepo)
        }
        val cardFontFamily = remember(studioStyle.fontEnum) {
            FontFamily(Font(studioStyle.fontEnum.fontResId, studioStyle.fontEnum.fontWeight))
        }
        val cardFontStyle = if (studioStyle.isItalic) FontStyle.Italic else FontStyle.Normal
        val cardTextAlign = studioStyle.textAlign
        val boxAlignment = when (cardTextAlign) {
            TextAlign.Center -> Alignment.Center
            TextAlign.End -> Alignment.CenterEnd
            else -> Alignment.CenterStart
        }
        val columnAlignment = when (cardTextAlign) {
            TextAlign.Center -> Alignment.CenterHorizontally
            TextAlign.End -> Alignment.End
            else -> Alignment.Start
        }
        val dynamicFontSize = when {
            cleanCaption.length <= 75 -> 22.sp
            cleanCaption.length <= 165 -> 19.sp
            else -> 16.5.sp
        }
        val dynamicLineHeight = when {
            cleanCaption.length <= 75 -> 30.sp
            cleanCaption.length <= 165 -> 26.sp
            else -> 23.sp
        }
        val isLongColoredText = cleanCaption.length > 220 || cleanCaption.count { it == '\n' } >= 7
        val cardMaxLines = if (isCardTextExpanded) Int.MAX_VALUE else 7

        // Edge-to-edge inside the PostCard media slot (matching Photo & Video media layout in PostCard)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .defaultMinSize(minHeight = 250.dp)
                .background(Brush.linearGradient(studioStyle.preset.colors))
                .then(
                    if (isLongColoredText) {
                        Modifier.clickable { isCardTextExpanded = !isCardTextExpanded }
                    } else {
                        Modifier
                    }
                )
                .padding(horizontal = 22.dp, vertical = 28.dp)
                .testTag("post_colored_bg_card_${post.id}"),
            contentAlignment = boxAlignment
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = columnAlignment,
                verticalArrangement = Arrangement.Center
            ) {
                if (inline3DEmojis.isNotEmpty()) {
                    val displayedCardRawText = remember(post.content, isCardTextExpanded, isLongColoredText) {
                        if (!isCardTextExpanded && isLongColoredText) {
                            truncateRawCaptionPreserving3DTokens(post.content, 220) + "..."
                        } else {
                            post.content
                        }
                    }
                    InlineRich3DEmojiText(
                        text = displayedCardRawText,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = cardFontFamily,
                            fontStyle = cardFontStyle,
                            fontWeight = FontWeight.Bold,
                            fontSize = dynamicFontSize,
                            lineHeight = dynamicLineHeight,
                            textAlign = cardTextAlign,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.30f),
                                offset = Offset(0f, 2f),
                                blurRadius = 6f
                            )
                        ),
                        color = Color.White,
                        inlineEmojiSize = 26.sp,
                        maxLines = cardMaxLines,
                        modifier = Modifier.fillMaxWidth()
                    )
                } else {
                    val displayedCardCaption = if (!isCardTextExpanded && isLongColoredText) {
                        post.content.take(220).trimEnd() + "..."
                    } else {
                        post.content
                    }
                    Text(
                        text = displayedCardCaption,
                        style = MaterialTheme.typography.headlineSmall.copy(
                            fontFamily = cardFontFamily,
                            fontStyle = cardFontStyle,
                            fontWeight = FontWeight.Bold,
                            fontSize = dynamicFontSize,
                            lineHeight = dynamicLineHeight,
                            color = Color.White,
                            textAlign = cardTextAlign,
                            shadow = Shadow(
                                color = Color.Black.copy(alpha = 0.30f),
                                offset = Offset(0f, 2f),
                                blurRadius = 6f
                            )
                        ),
                        textAlign = cardTextAlign,
                        maxLines = cardMaxLines,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (isLongColoredText) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Color.Black.copy(alpha = 0.24f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.38f)),
                        modifier = Modifier.clickable { isCardTextExpanded = !isCardTextExpanded }
                    ) {
                        Text(
                            text = if (isCardTextExpanded) "Wè mwens" else "...Wè plis",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White
                            ),
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    } else if (post.mediaUrl.isNotBlank() && !post.mediaUrl.startsWith("BG_PRESET_")) {
        // If post has an attached photo or video media URL, display it properly
        Box(
            modifier = Modifier.fillMaxWidth()
        ) {
            AsyncImage(
                model = post.mediaUrl,
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 10f)
            )
        }
    }
}
