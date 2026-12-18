package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentHeight
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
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
import com.zoutiw.plaspam.ui.components.QuotedReplyMessageMeta
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
import com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage
import com.zoutiw.plaspam.ui.components.VideoThumbnailGenerator
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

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
    onLongPressMessage: (() -> Unit)?,
    onJumpToQuoted: (() -> Unit)? = null
) {
    val hasCustomCaption = message.mediaType == "IMAGE" &&
        message.text.isNotBlank() &&
        message.text != "📷 Foto" &&
        message.text != "📸 Foto Kamera"

    if (hasCustomCaption || forwardedMeta != null || quotedReplyMeta != null) {
        Column(
            modifier = Modifier
                .widthIn(min = 190.dp, max = 285.dp)
                .shadow(
                    elevation = if (isOut) 7.dp else 6.dp,
                    shape = bubbleShape,
                    ambientColor = if (isOut) PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.24f) else PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = if (isOut) PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.30f) else PlaspamGlassTokens.SoftIndigoShadow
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
                        messageId = message.id,
                        onClick = onJumpToQuoted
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
                            .plaspam3DGlassOrb(elevation = 6.dp, isActive = true),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayCircle,
                            contentDescription = "Jwe videyo",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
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
        val (videoBubbleWidth, videoBubbleHeight) = if (safeVideoAspect < 1.0f) {
            val targetHeight = 310.dp
            val rawWidth = targetHeight * safeVideoAspect
            val clampedWidth = rawWidth.coerceIn(160.dp, 260.dp)
            val naturalHeight = (clampedWidth / safeVideoAspect).coerceIn(180.dp, 350.dp)
            clampedWidth to naturalHeight
        } else {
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
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(bubbleShape)
                .background(
                    if (message.mediaType == "VIDEO") Color(0xFF070B14) else PlaspamGlassTokens.SubtleIceSurface,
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
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = true),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayCircle,
                        contentDescription = "Jwe videyo",
                        tint = PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(30.dp)
                    )
                }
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
