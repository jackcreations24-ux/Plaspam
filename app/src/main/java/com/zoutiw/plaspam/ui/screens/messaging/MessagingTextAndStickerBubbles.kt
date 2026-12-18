package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.Animated3DEmojiSticker
import com.zoutiw.plaspam.ui.components.AnimatedSticker
import com.zoutiw.plaspam.ui.components.AnimatedStickerVisual
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatForwardedBubbleBadge
import com.zoutiw.plaspam.ui.components.ChatQuotedReplyBubbleHeader
import com.zoutiw.plaspam.ui.components.CurvedTurnArrowIcon
import com.zoutiw.plaspam.ui.components.ForwardedMessageMeta
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.QuotedReplyMessageMeta

@Composable
internal fun BoxScope.SwipeReplyIndicatorOverlay(
    messageId: String,
    swipeProgress: Float,
    bgPreset: ChatBackgroundPreset
) {
    val readyToReply = swipeProgress >= 1f
    Box(
        modifier = Modifier
            .align(Alignment.CenterEnd)
            .padding(end = 6.dp)
            .size(32.dp)
            .scale(0.65f + 0.35f * swipeProgress)
            .alpha(swipeProgress)
            .clip(CircleShape)
            .background(
                if (readyToReply) {
                    bgPreset.accentColor
                } else if (bgPreset.isDark) {
                    Color(0xFF1E293B).copy(alpha = 0.92f)
                } else {
                    Color.White.copy(alpha = 0.94f)
                },
                CircleShape
            )
            .border(
                width = 1.dp,
                color = if (readyToReply) Color.White.copy(alpha = 0.7f) else bgPreset.accentColor.copy(alpha = 0.45f),
                shape = CircleShape
            )
            .testTag("chat_swipe_reply_indicator_$messageId"),
        contentAlignment = Alignment.Center
    ) {
        CurvedTurnArrowIcon(
            turnLeft = true,
            tint = if (readyToReply) Color.White else bgPreset.accentColor,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
internal fun Single3DEmojiBubbleContent(
    message: Message,
    filePath: String,
    isOut: Boolean,
    formattedTime: String,
    stickerTimeColor: Color,
    isDarkBg: Boolean,
    effectiveBgPreset: ChatBackgroundPreset,
    forwardedMeta: ForwardedMessageMeta?,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .wrapContentSize()
            .testTag("emoji_3d_bubble_${message.id}")
    ) {
        if (forwardedMeta != null) {
            ChatForwardedBubbleBadge(
                forwardedMeta = forwardedMeta,
                isOutgoing = false,
                bgPreset = effectiveBgPreset,
                messageId = message.id
            )
        }
        Animated3DEmojiSticker(
            filePath = filePath,
            contentDescription = message.text.ifBlank { "3D Emoji Sticker" },
            size = 96.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            MessageMetaBadges(
                messageId = message.id,
                isLocked = isLocked,
                isFavorited = isFavorited,
                iconTint = stickerTimeColor
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = stickerTimeColor
            )
            if (isOut) {
                MessageStatusIndicatorIcons(
                    status = message.status,
                    messageId = message.id,
                    onRetry = onRetry,
                    tint = stickerTimeColor,
                    isOnDarkBubble = isDarkBg
                )
            }
        }
    }
}

@Composable
internal fun AnimatedStickerBubbleContent(
    message: Message,
    matchedSticker: AnimatedSticker,
    isOut: Boolean,
    formattedTime: String,
    stickerTimeColor: Color,
    effectiveBgPreset: ChatBackgroundPreset,
    forwardedMeta: ForwardedMessageMeta?,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .wrapContentSize()
            .testTag("sticker_bubble_${message.id}")
    ) {
        if (forwardedMeta != null) {
            ChatForwardedBubbleBadge(
                forwardedMeta = forwardedMeta,
                isOutgoing = false,
                bgPreset = effectiveBgPreset,
                messageId = message.id
            )
        }
        AnimatedStickerVisual(
            sticker = matchedSticker,
            size = 92.dp
        )
        Spacer(modifier = Modifier.height(2.dp))
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            MessageMetaBadges(
                messageId = message.id,
                isLocked = isLocked,
                isFavorited = isFavorited,
                iconTint = stickerTimeColor
            )
            Text(
                text = formattedTime,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Medium
                ),
                color = stickerTimeColor
            )
            if (isOut) {
                MessageStatusIndicatorIcons(
                    status = message.status,
                    messageId = message.id,
                    onRetry = onRetry,
                    tint = stickerTimeColor,
                    isOnDarkBubble = false
                )
            }
        }
    }
}

@Composable
internal fun RegularTextMessageBubbleContent(
    message: Message,
    isOut: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    effectiveBgPreset: ChatBackgroundPreset,
    forwardedMeta: ForwardedMessageMeta?,
    quotedReplyMeta: QuotedReplyMessageMeta?,
    inline3DEmojis: List<EmojiItem>,
    searchQuery: String,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit,
    onJumpToQuoted: (() -> Unit)? = null
) {
    Column(
        modifier = Modifier
            .wrapContentSize()
            .padding(start = 12.dp, end = 12.dp, top = 7.dp, bottom = 6.dp)
    ) {
        if (forwardedMeta != null) {
            ChatForwardedBubbleBadge(
                forwardedMeta = forwardedMeta,
                isOutgoing = isOut,
                bgPreset = effectiveBgPreset,
                messageId = message.id
            )
        }
        if (quotedReplyMeta != null) {
            ChatQuotedReplyBubbleHeader(
                quotedMeta = quotedReplyMeta,
                isOutgoing = isOut,
                bgPreset = effectiveBgPreset,
                messageId = message.id,
                onClick = onJumpToQuoted
            )
        }
        if (inline3DEmojis.isNotEmpty()) {
            InlineRich3DEmojiText(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    lineHeight = 22.sp
                ),
                color = textColor,
                searchHighlightQuery = searchQuery
            )
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(2.dp),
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
                    style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
        } else {
            ChatBubbleTextWithTimestamp(
                text = message.text,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = FontWeight.Normal,
                    fontSize = 16.sp,
                    lineHeight = 21.5.sp
                ),
                color = textColor,
                timeContent = {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                        modifier = Modifier.padding(bottom = 1.dp)
                    ) {
                        MessageMetaBadges(
                            messageId = message.id,
                            isLocked = isLocked,
                            isFavorited = isFavorited,
                            iconTint = timeColor
                        )
                        Text(
                            text = formattedTime,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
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
                },
                modifier = Modifier.wrapContentSize(),
                highlightQuery = searchQuery
            )
        }
    }
}
