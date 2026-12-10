package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatForwardedBubbleBadge
import com.zoutiw.plaspam.ui.components.ChatQuotedReplyBubbleHeader
import com.zoutiw.plaspam.ui.components.ForwardedMessageMeta
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
import com.zoutiw.plaspam.ui.components.QuotedReplyMessageMeta
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
import com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import com.zoutiw.plaspam.ui.theme.GwowGlassTokens
import com.zoutiw.plaspam.ui.theme.gwow3DGlassOrb
import kotlinx.coroutines.delay

@OptIn(ExperimentalFoundationApi::class)
@Composable
internal fun MediaMessageBubbleContent(
    message: Message,
    isOut: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    bubbleShape: RoundedCornerShape,
    bubbleBackgroundBrush: Brush,
    bubbleBorderBrush: Brush,
    bubbleBorderWidth: Dp,
    effectiveBgPreset: ChatBackgroundPreset,
    forwardedMeta: ForwardedMessageMeta?,
    quotedReplyMeta: QuotedReplyMessageMeta?,
    searchQuery: String,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onLongPressMessage: (() -> Unit)?
) {
    val hasCustomCaption = message.mediaType == "IMAGE" &&
        message.text.isNotBlank() &&
        message.text != "📷 Foto" &&
        message.text != "📸 Foto Kamera"

    if (hasCustomCaption || forwardedMeta != null || quotedReplyMeta != null) {
        // Image/Video with Caption, Forwarded badge, or Quoted Reply inside a 3D Glass Bubble
        Column(
            modifier = Modifier
                .widthIn(min = 190.dp, max = 285.dp)
                .shadow(
                    elevation = if (isOut) 7.dp else 6.dp,
                    shape = bubbleShape,
                    ambientColor = if (isOut) GwowGlassTokens.PrimaryIndigo.copy(alpha = 0.24f) else GwowGlassTokens.SoftIndigoShadow,
                    spotColor = if (isOut) GwowGlassTokens.SecondaryViolet.copy(alpha = 0.30f) else GwowGlassTokens.SoftIndigoShadow
                )
                .clip(bubbleShape)
                .background(brush = bubbleBackgroundBrush, shape = bubbleShape)
                .border(width = bubbleBorderWidth, brush = bubbleBorderBrush, shape = bubbleShape)
                .padding(4.dp)
        ) {
            if (forwardedMeta != null) {
                Box(modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)) {
                    ChatForwardedBubbleBadge(
                        forwardedMeta = forwardedMeta,
                        isOutgoing = isOut,
                        bgPreset = effectiveBgPreset,
                        messageId = message.id
                    )
                }
            }
            if (quotedReplyMeta != null) {
                Box(modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)) {
                    ChatQuotedReplyBubbleHeader(
                        quotedMeta = quotedReplyMeta,
                        isOutgoing = isOut,
                        bgPreset = effectiveBgPreset,
                        messageId = message.id
                    )
                }
            }
            if (message.mediaType == "VIDEO") {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .background(Color(0xFF070B14))
                        .combinedClickable(
                            onClick = {
                                val safeUrl = message.mediaUrl
                                val safeType = message.mediaType
                                if (!safeUrl.isNullOrBlank() && !safeType.isNullOrBlank()) {
                                    onOpenMedia(safeUrl, safeType)
                                }
                            },
                            onLongClick = { onLongPressMessage?.invoke() }
                        )
                        .testTag("chat_media_bubble_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    SmartVideoThumbnailImage(
                        videoUrl = message.mediaUrl.orEmpty(),
                        contentDescription = "Videyo preview",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("chat_video_thumbnail_${message.id}")
                    )
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .gwow3DGlassOrb(elevation = 6.dp, isActive = true),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Jwe videyo",
                            tint = GwowGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            } else {
                AsyncImage(
                    model = message.mediaUrl,
                    contentDescription = "Atachman imaj",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .heightIn(min = 120.dp, max = 350.dp)
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 8.dp, bottomEnd = 8.dp))
                        .combinedClickable(
                            onClick = {
                                val safeUrl = message.mediaUrl
                                val safeType = message.mediaType ?: "IMAGE"
                                if (!safeUrl.isNullOrBlank()) {
                                    onOpenMedia(safeUrl, safeType)
                                }
                            },
                            onLongClick = { onLongPressMessage?.invoke() }
                        )
                        .testTag("chat_media_bubble_${message.id}")
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 5.dp)
            ) {
                if (hasCustomCaption) {
                    InlineRich3DEmojiText(
                        text = message.text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Normal,
                            fontSize = 15.sp,
                            lineHeight = 20.sp
                        ),
                        color = textColor,
                        searchHighlightQuery = searchQuery
                    )
                }
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp),
                    modifier = Modifier
                        .align(Alignment.End)
                        .padding(top = 2.dp)
                ) {
                    MessageMetaBadges(
                        messageId = message.id,
                        isLocked = isLocked,
                        isFavorited = isFavorited,
                        iconTint = timeColor
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = timeColor
                    )
                    if (isOut) {
                        MessageStatusIndicatorIcons(
                            status = message.status,
                            messageId = message.id,
                            onRetry = onRetry,
                            tint = statusIconTint,
                            isOnDarkBubble = true
                        )
                    }
                }
            }
        }
    } else {
        // Media messages (Image without caption or Video) inside a 3D Glass Frame
        // Videos dynamically adapt to their natural aspect ratio (portrait 9:16, square 1:1, or landscape 16:9)
        // without forcing a fixed shape or cropping the frame.
        val localContext = LocalContext.current
        var videoAspectRatio by remember(message.mediaUrl, message.mediaType) {
            mutableStateOf(
                if (message.mediaType == "VIDEO") {
                    VideoThumbnailGenerator.getVideoAspectRatio(
                        context = localContext,
                        videoUrl = message.mediaUrl.orEmpty()
                    )
                } else {
                    1f
                }
            )
        }
        val safeVideoAspect = videoAspectRatio.coerceIn(0.40f, 2.40f)
        // Dynamically size the video bubble according to natural aspect ratio (portrait 9:16/3:4 or landscape 16:9/21:9)
        // without forcing any artificial box shape, letterboxing or frame distortion
        val (videoBubbleWidth, videoBubbleHeight) = if (safeVideoAspect < 1.0f) {
            // Portrait orientation (e.g. 9:16, 4:5, 3:4): anchor height and scale width naturally
            val targetHeight = 310.dp
            val rawWidth = targetHeight * safeVideoAspect
            val clampedWidth = rawWidth.coerceIn(160.dp, 260.dp)
            val naturalHeight = (clampedWidth / safeVideoAspect).coerceIn(180.dp, 350.dp)
            clampedWidth to naturalHeight
        } else {
            // Landscape or square orientation (e.g. 16:9, 4:3, 21:9): anchor width and scale height naturally
            val targetWidth = 268.dp
            val rawHeight = targetWidth / safeVideoAspect
            val clampedHeight = rawHeight.coerceIn(135.dp, 268.dp)
            val naturalWidth = (clampedHeight * safeVideoAspect).coerceIn(170.dp, 280.dp)
            naturalWidth to clampedHeight
        }

        Box(
            modifier = if (message.mediaType == "VIDEO") {
                Modifier
                    .width(videoBubbleWidth)
                    .height(videoBubbleHeight)
            } else {
                Modifier
                    .widthIn(min = 160.dp, max = 285.dp)
                    .heightIn(min = 120.dp, max = 360.dp)
            }
                .shadow(
                    elevation = 8.dp,
                    shape = bubbleShape,
                    ambientColor = GwowGlassTokens.SoftIndigoShadow,
                    spotColor = GwowGlassTokens.SoftIndigoShadow
                )
                .clip(bubbleShape)
                .background(
                    if (message.mediaType == "VIDEO") Color(0xFF070B14) else GwowGlassTokens.SubtleIceSurface,
                    bubbleShape
                )
                .border(1.2.dp, bubbleBorderBrush, bubbleShape)
                .combinedClickable(
                    onClick = {
                        val safeUrl = message.mediaUrl
                        val safeType = message.mediaType ?: "IMAGE"
                        if (!safeUrl.isNullOrBlank()) {
                            onOpenMedia(safeUrl, safeType)
                        }
                    },
                    onLongClick = { onLongPressMessage?.invoke() }
                )
                .testTag("chat_media_bubble_${message.id}"),
            contentAlignment = Alignment.Center
        ) {
            if (message.mediaType == "IMAGE") {
                AsyncImage(
                    model = message.mediaUrl,
                    contentDescription = "Atachman imaj",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minWidth = 180.dp, minHeight = 140.dp)
                        .wrapContentHeight()
                )
            } else {
                SmartVideoThumbnailImage(
                    videoUrl = message.mediaUrl.orEmpty(),
                    contentDescription = "Videyo preview",
                    contentScale = ContentScale.Crop,
                    onAspectRatioResolved = { resolvedRatio ->
                        if (resolvedRatio > 0.1f && kotlin.math.abs(resolvedRatio - videoAspectRatio) > 0.02f) {
                            videoAspectRatio = resolvedRatio
                        }
                    },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("chat_video_thumbnail_${message.id}")
                )
                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .gwow3DGlassOrb(
                            elevation = 6.dp,
                            isActive = true
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Jwe videyo",
                        tint = GwowGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(30.dp)
                    )
                }
                // Bottom-left video duration overlay (no background, clean MM:SS format)
                val contextForDuration = LocalContext.current
                val resolvedVideoDurMs = remember(message.mediaUrl) {
                    RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                        context = contextForDuration,
                        rawUriStr = message.mediaUrl.orEmpty(),
                        respectTrimFragment = true
                    )
                }
                val formattedVideoDur = remember(resolvedVideoDurMs) {
                    val totalSec = ((resolvedVideoDurMs + 450L) / 1000L).coerceAtLeast(1L)
                    String.format("%d:%02d", totalSec / 60, totalSec % 60)
                }
                Text(
                    text = formattedVideoDur,
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 11.sp
                    ),
                    color = Color.White,
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(8.dp)
                        .testTag("chat_video_duration_${message.id}")
                )
            }

            // Floating 3D glass timestamp overlay at bottom right
            Surface(
                shape = RoundedCornerShape(topStart = 12.dp, bottomEnd = 4.dp),
                color = Color(0xFF0F172A).copy(alpha = 0.62f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.28f)),
                modifier = Modifier.align(Alignment.BottomEnd)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    MessageMetaBadges(
                        messageId = message.id,
                        isLocked = isLocked,
                        isFavorited = isFavorited,
                        iconTint = Color.White
                    )
                    Text(
                        text = formattedTime,
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 9.5.sp),
                        color = Color.White
                    )
                    if (isOut) {
                        MessageStatusIndicatorIcons(
                            status = message.status,
                            messageId = message.id,
                            onRetry = onRetry,
                            tint = Color.White.copy(alpha = 0.9f),
                            isOnDarkBubble = true
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun AudioVoiceBubbleContent(
    message: Message,
    context: Context,
    isOut: Boolean,
    formattedTime: String,
    framelessTimeColor: Color,
    senderAvatarUrl: String,
    bgPreset: ChatBackgroundPreset,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit
) {
    // Voice Note Bubble: 85.dp circular user avatar ONLY (zero background color on bubble),
    // 2.dp progress ring with draggable microphone thumb for forward/backward scrubbing,
    // centered Play/Pause button featuring 70% opacity glass blur effect,
    // View-Once ("1 fwa") auto-lock after first listen, and timestamp directly below.
    val isViewOnceVoice = remember(message.text) { message.text.contains("[1_FWA]") }
    var viewOnceConsumed by remember(message.id) { mutableStateOf(false) }
    var isPlaying by remember(message.id) { mutableStateOf(false) }
    var progress by remember(message.id) { mutableFloatStateOf(0f) }
    var isDragging by remember(message.id) { mutableStateOf(false) }
    var voicePlayerRef by remember(message.id) { mutableStateOf<LocalWavAudioPlayer?>(null) }

    val primaryColor = if (viewOnceConsumed) framelessTimeColor else bgPreset.accentColor
    val trackColor = bgPreset.accentColor.copy(alpha = 0.22f)
    val resolvedAvatarUrl = senderAvatarUrl.ifBlank {
        "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
    }

    DisposableEffect(message.id) {
        onDispose {
            voicePlayerRef?.release()
            voicePlayerRef = null
        }
    }

    LaunchedEffect(isPlaying, isDragging) {
        if (isPlaying && !isDragging && !viewOnceConsumed) {
            val mediaUrlStr = message.mediaUrl.orEmpty()
            if (voicePlayerRef == null) {
                val parsedUri = try {
                    Uri.parse(mediaUrlStr)
                } catch (_: Exception) {
                    Uri.EMPTY
                }
                val mp = LocalWavAudioPlayer.fromUri(context, parsedUri, fallbackDurationSec = 6).apply {
                    if (progress > 0f && progress < 0.98f) {
                        seekTo((durationMs * progress).toInt())
                    }
                    start()
                }
                voicePlayerRef = mp
            } else {
                voicePlayerRef?.start()
            }

            val totalDurationMs = (voicePlayerRef?.durationMs?.takeIf { it > 500 } ?: 6000).toFloat()
            val stepMs = 50L
            while (isPlaying && !isDragging && progress < 1f) {
                delay(stepMs)
                val mp = voicePlayerRef
                if (mp != null) {
                    val dur = mp.durationMs.coerceAtLeast(1)
                    val pos = mp.currentPositionMs.coerceAtLeast(0)
                    progress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
                    if (!mp.isPlaying && pos >= dur - 80) {
                        progress = 1f
                        break
                    }
                } else {
                    progress = (progress + (stepMs / totalDurationMs)).coerceIn(0f, 1f)
                }
            }
            if (progress >= 1f && !isDragging) {
                isPlaying = false
                progress = 0f
                voicePlayerRef?.release()
                voicePlayerRef = null
                if (isViewOnceVoice) {
                    viewOnceConsumed = true
                }
            }
        } else if (!isPlaying) {
            if (voicePlayerRef?.isPlaying == true) {
                voicePlayerRef?.pause()
            }
        }
    }

    val updateProgressFromTouch: (Offset, Float, Float) -> Unit = { touchOffset, widthPx, heightPx ->
        if (!viewOnceConsumed) {
            val centerX = widthPx / 2f
            val centerY = heightPx / 2f
            val dx = touchOffset.x - centerX
            val dy = touchOffset.y - centerY
            var angleDeg = Math.toDegrees(kotlin.math.atan2(dy.toDouble(), dx.toDouble())).toFloat() + 90f
            if (angleDeg < 0f) angleDeg += 360f
            progress = (angleDeg / 360f).coerceIn(0f, 1f)
            val mp = voicePlayerRef
            if (mp != null) {
                mp.seekTo((mp.durationMs.coerceAtLeast(1) * progress).toInt())
            }
        }
    }

    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.wrapContentSize()
    ) {
        Box(
            modifier = Modifier
                .size(85.dp)
                .pointerInput(message.id, viewOnceConsumed) {
                    if (!viewOnceConsumed) {
                        detectDragGestures(
                            onDragStart = { startOffset ->
                                isDragging = true
                                updateProgressFromTouch(startOffset, size.width.toFloat(), size.height.toFloat())
                            },
                            onDragEnd = {
                                isDragging = false
                            },
                            onDragCancel = {
                                isDragging = false
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                updateProgressFromTouch(change.position, size.width.toFloat(), size.height.toFloat())
                            }
                        )
                    }
                }
                .pointerInput(message.id, viewOnceConsumed) {
                    detectTapGestures { tapOffset ->
                        if (viewOnceConsumed) {
                            Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                        } else {
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = tapOffset.x - centerX
                            val dy = tapOffset.y - centerY
                            val dist = kotlin.math.sqrt(dx * dx + dy * dy)
                            val innerBtnRadius = size.width * 0.22f
                            if (dist <= innerBtnRadius) {
                                if (!isPlaying && progress >= 1f) progress = 0f
                                isPlaying = !isPlaying
                            } else {
                                updateProgressFromTouch(tapOffset, size.width.toFloat(), size.height.toFloat())
                            }
                        }
                    }
                }
                .testTag("voice_avatar_bubble_${message.id}"),
            contentAlignment = Alignment.Center
        ) {
            // 1. User Avatar inside the 85.dp circle
            AsyncImage(
                model = resolvedAvatarUrl,
                contentDescription = "Avatar mesaj vokal",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(2.dp)
                    .clip(CircleShape)
                    .alpha(if (viewOnceConsumed) 0.45f else 1f)
            )

            // 2. 2.dp Progress Ring around the 85.dp avatar
            Canvas(
                modifier = Modifier.fillMaxSize()
            ) {
                val strokeWidthPx = 2.dp.toPx()
                val diameter = size.minDimension - strokeWidthPx
                val topLeftOffset = Offset(strokeWidthPx / 2f, strokeWidthPx / 2f)
                val arcSize = Size(diameter, diameter)

                // Subtle background ring track (2.dp)
                drawArc(
                    color = trackColor,
                    startAngle = -90f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )

                // Active progress arc (2.dp thickness)
                drawArc(
                    color = primaryColor,
                    startAngle = -90f,
                    sweepAngle = (progress * 360f).coerceIn(0f, 360f),
                    useCenter = false,
                    topLeft = topLeftOffset,
                    size = arcSize,
                    style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round)
                )
            }

            // 3. Draggable Small Microphone Icon Thumb along the 2.dp ring
            if (!viewOnceConsumed) {
                val angleRad = Math.toRadians((progress * 360.0) - 90.0)
                val ringRadiusDp = 41.5f
                val micOffsetX = (kotlin.math.cos(angleRad) * ringRadiusDp).dp
                val micOffsetY = (kotlin.math.sin(angleRad) * ringRadiusDp).dp

                Box(
                    modifier = Modifier
                        .offset(x = micOffsetX, y = micOffsetY)
                        .size(16.dp)
                        .background(primaryColor, CircleShape)
                        .border(1.dp, Color.White, CircleShape)
                        .testTag("voice_seek_mic_thumb_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Mic,
                        contentDescription = "Glise pou avanse oswa fè bak",
                        tint = Color.White,
                        modifier = Modifier.size(10.dp)
                    )
                }
            }

            // View-Once ("1") badge on top-right of the 85.dp avatar bubble
            if (isViewOnceVoice) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(22.dp)
                        .background(
                            if (viewOnceConsumed) Color(0xFF64748B) else GwowGlassTokens.PrimaryIndigo,
                            CircleShape
                        )
                        .border(1.5.dp, Color.White, CircleShape)
                        .testTag("voice_view_once_badge_${message.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "1",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 10.sp
                        ),
                        color = Color.White
                    )
                }
            }

            // 4. Centered Play/Pause (or Locked if View-Once consumed) button with 70% opacity glass blur effect
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .clickable {
                        if (viewOnceConsumed) {
                            Toast.makeText(context, "Mesaj vokal sa a te koute deja (1 sèl fwa)", Toast.LENGTH_SHORT).show()
                        } else {
                            if (!isPlaying && progress >= 1f) progress = 0f
                            isPlaying = !isPlaying
                        }
                    }
                    .testTag("voice_play_pause_btn_${message.id}"),
                contentAlignment = Alignment.Center
            ) {
                // Glass blur backdrop at 70% opacity
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .alpha(0.70f)
                        .blur(8.dp)
                        .background(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    Color.White.copy(alpha = 0.90f),
                                    Color(0xFFE2E8F0).copy(alpha = 0.75f)
                                )
                            ),
                            shape = CircleShape
                        )
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            color = Color.White.copy(alpha = 0.70f),
                            shape = CircleShape
                        )
                        .border(
                            width = 0.8.dp,
                            color = Color.White.copy(alpha = 0.70f),
                            shape = CircleShape
                        )
                )
                Icon(
                    imageVector = when {
                        viewOnceConsumed -> Icons.Default.Lock
                        isPlaying -> Icons.Default.Pause
                        else -> Icons.Default.PlayArrow
                    },
                    contentDescription = when {
                        viewOnceConsumed -> "Mesaj vokal koute deja"
                        isPlaying -> "Poz nòt vwa"
                        else -> "Jwe nòt vwa"
                    },
                    tint = GwowGlassTokens.TextPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(3.dp))

        // 5. Timestamp directly below the 85.dp voice avatar bubble
        val voiceTimeColor = framelessTimeColor
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp),
            modifier = Modifier.testTag("voice_timestamp_${message.id}")
        ) {
            MessageMetaBadges(
                messageId = message.id,
                isLocked = isLocked,
                isFavorited = isFavorited,
                iconTint = voiceTimeColor
            )
            Text(
                text = if (viewOnceConsumed) "Koute deja • $formattedTime" else formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = voiceTimeColor
            )
            if (isOut) {
                MessageStatusIndicatorIcons(
                    status = message.status,
                    messageId = message.id,
                    onRetry = onRetry,
                    tint = voiceTimeColor,
                    isOnDarkBubble = bgPreset.isDark
                )
            }
        }
    }
}
