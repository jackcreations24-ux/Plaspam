package com.zoutiw.plaspam.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ForwardedMessageMeta
import com.zoutiw.plaspam.ui.components.QuotedReplyMessageMeta

@Composable
internal fun StandardChatBubbleCard(
    effectiveMessage: Message,
    context: Context,
    knownUsers: List<User>,
    isOut: Boolean,
    isSelectionMode: Boolean,
    isCurrentSearchMatch: Boolean,
    isGiftMessage: Boolean,
    formattedTime: String,
    textColor: Color,
    timeColor: Color,
    statusIconTint: Color,
    bubbleShape: RoundedCornerShape,
    bubbleBackgroundBrush: Brush,
    bubbleBorderBrush: Brush,
    bubbleBorderWidth: Dp,
    bgPreset: ChatBackgroundPreset,
    effectiveBgPreset: ChatBackgroundPreset,
    forwardedMeta: ForwardedMessageMeta?,
    quotedReplyMeta: QuotedReplyMessageMeta?,
    inline3DEmojis: List<EmojiItem>,
    searchQuery: String,
    isLocked: Boolean,
    isFavorited: Boolean,
    onRetry: () -> Unit,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)?,
    onClickMessage: (() -> Unit)?,
    onJumpToMessage: ((String) -> Unit)?
) {
    Box(
        modifier = Modifier
            .wrapContentSize()
            .widthIn(min = 44.dp, max = 320.dp)
            .shadow(
                elevation = if (isCurrentSearchMatch) 10.dp else if (isOut) 6.dp else 5.dp,
                shape = bubbleShape,
                ambientColor = if (isCurrentSearchMatch) Color(0xFFFBBF24).copy(alpha = 0.45f) else effectiveBgPreset.accentColor.copy(alpha = 0.24f),
                spotColor = if (isCurrentSearchMatch) Color(0xFFFBBF24).copy(alpha = 0.52f) else effectiveBgPreset.accentColor.copy(alpha = 0.28f)
            )
            .clip(bubbleShape)
            .background(brush = bubbleBackgroundBrush, shape = bubbleShape)
            .border(width = bubbleBorderWidth, brush = bubbleBorderBrush, shape = bubbleShape)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = if (isOut) 0.24f else if (effectiveBgPreset.isDark) 0.14f else 0.68f),
                            Color.Transparent
                        ),
                        startY = 0f,
                        endY = size.height * 0.32f
                    ),
                    size = Size(size.width, size.height * 0.32f)
                )
            }
    ) {
        if (!isOut) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(10.dp)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                effectiveBgPreset.accentColor.copy(alpha = 0.06f),
                                Color.Transparent
                            )
                        )
                    )
            )
        }

        when {
            isGiftMessage || effectiveMessage.mediaType == "GIFT" -> GiftMessageBubbleContent(
                message = effectiveMessage,
                isOut = isOut,
                formattedTime = formattedTime,
                timeColor = timeColor,
                statusIconTint = statusIconTint,
                onRetry = onRetry
            )
            effectiveMessage.mediaType == "DOCUMENT" -> DocumentMessageBubbleContent(
                message = effectiveMessage,
                context = context,
                isOut = isOut,
                formattedTime = formattedTime,
                textColor = textColor,
                timeColor = timeColor,
                statusIconTint = statusIconTint,
                bgPreset = bgPreset,
                searchQuery = searchQuery,
                onRetry = onRetry
            )
            effectiveMessage.mediaType == "LOCATION" -> LocationMessageBubbleContent(
                message = effectiveMessage,
                context = context,
                isOut = isOut,
                formattedTime = formattedTime,
                textColor = textColor,
                timeColor = timeColor,
                statusIconTint = statusIconTint,
                bgPreset = bgPreset,
                searchQuery = searchQuery,
                onRetry = onRetry
            )
            effectiveMessage.mediaType == "CONTACT" -> ContactMessageBubbleContent(
                message = effectiveMessage,
                context = context,
                knownUsers = knownUsers,
                isOut = isOut,
                isSelectionMode = isSelectionMode,
                formattedTime = formattedTime,
                textColor = textColor,
                timeColor = timeColor,
                statusIconTint = statusIconTint,
                bgPreset = bgPreset,
                searchQuery = searchQuery,
                onRetry = onRetry,
                onOpenContactChat = onOpenContactChat,
                onClickMessage = onClickMessage
            )
            else -> RegularTextMessageBubbleContent(
                message = effectiveMessage,
                isOut = isOut,
                formattedTime = formattedTime,
                textColor = textColor,
                timeColor = timeColor,
                statusIconTint = statusIconTint,
                effectiveBgPreset = effectiveBgPreset,
                forwardedMeta = forwardedMeta,
                quotedReplyMeta = quotedReplyMeta,
                inline3DEmojis = inline3DEmojis,
                searchQuery = searchQuery,
                isLocked = isLocked,
                isFavorited = isFavorited,
                onRetry = onRetry,
                onJumpToQuoted = quotedReplyMeta?.let { meta ->
                    onJumpToMessage?.let { jump -> { jump(meta.messageId) } }
                }
            )
        }
    }
}
