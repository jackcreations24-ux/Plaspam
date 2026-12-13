package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.Animated3DEmojiSticker
import com.zoutiw.plaspam.ui.components.AnimatedStickerVisual
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatBackgroundPresets
import com.zoutiw.plaspam.ui.components.ChatForwardedBubbleBadge
import com.zoutiw.plaspam.ui.components.ChatMessageReactionBadge
import com.zoutiw.plaspam.ui.components.ChatQuotedReplyBubbleHeader
import com.zoutiw.plaspam.ui.components.ForwardedMessageMeta
import com.zoutiw.plaspam.ui.components.InlineRich3DEmojiText
import com.zoutiw.plaspam.ui.components.QuotedReplyMessageMeta
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix
import com.zoutiw.plaspam.ui.components.extractSingleAnimatedEmoji
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.components.resolveAnimatedSticker
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

/**
 * Optimized Elastic Media & Text Message Bubble:
 * - Media (Image/Video): Appears with NO bubble background at all (as if no bubble exists), elastic sizing, timestamp floating at bottom-right inside overlay.
 * - Text: Slightly bolder text (FontWeight.Medium), timestamp close to text without unnecessary gap.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MessageBubble(
    message: Message,
    onRetry: () -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null,
    knownUsers: List<User> = emptyList(),
    senderAvatarUrl: String = "",
    partnerName: String = "Patnè",
    bgPreset: ChatBackgroundPreset = ChatBackgroundPresets.first(),
    searchQuery: String = "",
    isCurrentSearchMatch: Boolean = false,
    isSelected: Boolean = false,
    isSelectionMode: Boolean = false,
    isFavorited: Boolean = false,
    isLocked: Boolean = false,
    reactionEmoji: String? = null,
    onToggleReaction: ((String) -> Unit)? = null,
    onLongPressMessage: (() -> Unit)? = null,
    onClickMessage: (() -> Unit)? = null
) {
    val (forwardedMeta, afterFwdText) = remember(message.text) {
        extractForwardedMessagePrefix(message.text)
    }
    val (quotedReplyMeta, afterQuoteText) = remember(afterFwdText) {
        extractQuotedReplyPrefix(afterFwdText)
    }
    val (replyMediaPreview, effectiveMessageText) = remember(afterQuoteText) {
        extractReplyMediaPrefix(afterQuoteText)
    }
    val effectiveMessage = remember(message, effectiveMessageText) {
        if (effectiveMessageText == message.text) message else message.copy(text = effectiveMessageText)
    }
    // Preserve original background/bubble styling when the message is a forwarded message
    val effectiveBgPreset = remember(forwardedMeta, bgPreset) {
        if (forwardedMeta != null && forwardedMeta.bgSpec.isNotBlank()) {
            resolveChatBackgroundPreset(forwardedMeta.bgSpec)
        } else {
            bgPreset
        }
    }
    val isSearchMatched = remember(effectiveMessage, searchQuery) {
        searchQuery.isNotBlank() && extractSearchableMessageText(effectiveMessage).contains(searchQuery, ignoreCase = true)
    }
    val isOut = effectiveMessage.isOutgoing
    val context = LocalContext.current

    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    val (cleanText, inline3DEmojis) = remember(effectiveMessage.text) {
        parseTextAnd3DEmojis(effectiveMessage.text, emojiRepo)
    }

    val single3DEmojiFilePath: String? = remember(effectiveMessage.mediaType, effectiveMessage.mediaUrl, cleanText, inline3DEmojis) {
        when {
            (effectiveMessage.mediaType == "EMOJI_3D" || effectiveMessage.mediaUrl?.contains("emojis/") == true) && !effectiveMessage.mediaUrl.isNullOrBlank() ->
                effectiveMessage.mediaUrl
            effectiveMessage.mediaType == null && cleanText.isBlank() && inline3DEmojis.size == 1 ->
                inline3DEmojis.firstOrNull()?.filePath
            else -> null
        }
    }

    val matchedSticker = remember(effectiveMessage.mediaUrl, effectiveMessage.mediaType, effectiveMessage.text, single3DEmojiFilePath) {
        if (single3DEmojiFilePath != null) null
        else resolveAnimatedSticker(effectiveMessage.mediaUrl, effectiveMessage.mediaType, effectiveMessage.text)
            ?: extractSingleAnimatedEmoji(effectiveMessage.text, effectiveMessage.mediaType)
    }

    val is3DEmoji = single3DEmojiFilePath != null
    val isMedia = (effectiveMessage.mediaType == "IMAGE" || effectiveMessage.mediaType == "VIDEO") && matchedSticker == null && !is3DEmoji

    val formattedTime = remember(effectiveMessage.timestamp) {
        val date = java.util.Date(effectiveMessage.timestamp)
        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
        sdf.format(date)
    }

    // Harmonized 3D Glassmorphism styling for incoming and outgoing bubbles adapted to effectiveBgPreset
    val textColor = if (isOut) {
        Color.White
    } else {
        effectiveBgPreset.incomingTextColor
    }

    val timeColor = if (isOut) {
        Color.White.copy(alpha = 0.82f)
    } else {
        effectiveBgPreset.incomingSecondaryTextColor
    }

    val statusIconTint = if (isOut) {
        Color.White.copy(alpha = 0.90f)
    } else {
        Color.Transparent
    }

    val framelessTimeColor = if (bgPreset.isDark) {
        Color.White.copy(alpha = 0.85f)
    } else {
        PlaspamGlassTokens.TextSecondary
    }

    // Tailored 3D glass bubble corner shapes (asymmetrical tail pointing to sender)
    val bubbleShape = if (isOut) {
        // Outgoing: tail at bottom-right pointing to current user
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 5.dp)
    } else {
        // Incoming: tail at bottom-left pointing to partner
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 5.dp, bottomEnd = 20.dp)
    }

    val bubbleBorderBrush = remember(isOut, effectiveBgPreset.id, isCurrentSearchMatch, isSearchMatched) {
        when {
            isCurrentSearchMatch -> Brush.linearGradient(
                colors = listOf(
                    Color(0xFFFBBF24),
                    effectiveBgPreset.accentColor,
                    Color(0xFFFDE047)
                )
            )
            isSearchMatched -> Brush.linearGradient(
                colors = listOf(
                    effectiveBgPreset.accentColor,
                    Color(0xFFFDE047).copy(alpha = 0.85f)
                )
            )
            isOut -> effectiveBgPreset.outgoingBorderBrush
            else -> effectiveBgPreset.incomingBorderBrush
        }
    }

    val bubbleBorderWidth = when {
        isCurrentSearchMatch -> 2.2.dp
        isSearchMatched -> 1.5.dp
        else -> 1.dp
    }

    val bubbleBackgroundBrush = remember(isOut, effectiveBgPreset.id) {
        if (isOut) {
            effectiveBgPreset.outgoingBubbleBrush
        } else {
            effectiveBgPreset.incomingBubbleBrush
        }
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (isSelected) {
                    bgPreset.accentColor.copy(alpha = if (bgPreset.isDark) 0.24f else 0.14f)
                } else {
                    Color.Transparent
                }
            )
            .combinedClickable(
                onClick = { onClickMessage?.invoke() },
                onLongClick = { onLongPressMessage?.invoke() }
            )
            .padding(
                start = if (isOut) 48.dp else 0.dp,
                end = if (isOut) 0.dp else 48.dp,
                top = 2.dp,
                bottom = 2.dp
            )
            .testTag("chat_message_bubble_${effectiveMessage.id}")
            .then(
                if (isSelected) {
                    Modifier.testTag("chat_message_selected_${effectiveMessage.id}")
                } else {
                    Modifier
                }
            )
            .then(
                if (isCurrentSearchMatch) {
                    Modifier.testTag("chat_message_active_search_match")
                } else if (isSearchMatched) {
                    Modifier.testTag("chat_message_search_match_${effectiveMessage.id}")
                } else {
                    Modifier
                }
            ),
        contentAlignment = if (isOut) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        Column(
            horizontalAlignment = if (isOut) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            if (replyMediaPreview != null) {
                ReplyMediaThumbnailPreview(
                    replyMedia = replyMediaPreview,
                    messageId = effectiveMessage.id,
                    onOpenMedia = onOpenMedia
                )
            }
            if (single3DEmojiFilePath != null) {
                // Single 3D Emoji / Sticker -> Frameless 96.dp with Expression-Matched 60FPS Animation!
                val stickerTimeColor = framelessTimeColor
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .wrapContentSize()
                        .testTag("emoji_3d_bubble_${effectiveMessage.id}")
                ) {
                    if (forwardedMeta != null) {
                        ChatForwardedBubbleBadge(
                            forwardedMeta = forwardedMeta,
                            isOutgoing = false,
                            bgPreset = effectiveBgPreset,
                            messageId = effectiveMessage.id
                        )
                    }
                    Animated3DEmojiSticker(
                        filePath = single3DEmojiFilePath,
                        contentDescription = effectiveMessage.text.ifBlank { "3D Emoji Sticker" },
                        size = 96.dp
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        MessageMetaBadges(
                            messageId = effectiveMessage.id,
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
                                status = effectiveMessage.status,
                                messageId = effectiveMessage.id,
                                onRetry = onRetry,
                                tint = stickerTimeColor,
                                isOnDarkBubble = bgPreset.isDark
                            )
                        }
                    }
                }
            } else if (matchedSticker != null) {
                // Animated Sticker / Animated Emoji message (transparent background + live animation + timestamp below)
                val stickerTimeColor = framelessTimeColor
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .wrapContentSize()
                        .testTag("sticker_bubble_${effectiveMessage.id}")
                ) {
                    if (forwardedMeta != null) {
                        ChatForwardedBubbleBadge(
                            forwardedMeta = forwardedMeta,
                            isOutgoing = false,
                            bgPreset = effectiveBgPreset,
                            messageId = effectiveMessage.id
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
                            messageId = effectiveMessage.id,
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
                                status = effectiveMessage.status,
                                messageId = effectiveMessage.id,
                                onRetry = onRetry,
                                tint = stickerTimeColor,
                                isOnDarkBubble = false
                            )
                        }
                    }
                }
            } else if (isMedia && effectiveMessage.mediaUrl != null) {
                MediaMessageBubbleContent(
                    message = effectiveMessage,
                    isOut = isOut,
                    formattedTime = formattedTime,
                    textColor = textColor,
                    timeColor = timeColor,
                    statusIconTint = statusIconTint,
                    bubbleShape = bubbleShape,
                    bubbleBackgroundBrush = bubbleBackgroundBrush,
                    bubbleBorderBrush = bubbleBorderBrush,
                    bubbleBorderWidth = bubbleBorderWidth,
                    effectiveBgPreset = effectiveBgPreset,
                    forwardedMeta = forwardedMeta,
                    quotedReplyMeta = quotedReplyMeta,
                    searchQuery = searchQuery,
                    isLocked = isLocked,
                    isFavorited = isFavorited,
                    onRetry = onRetry,
                    onOpenMedia = onOpenMedia,
                    onLongPressMessage = onLongPressMessage
                )
            } else if (effectiveMessage.mediaType == "AUDIO") {
                AudioVoiceBubbleContent(
                    message = effectiveMessage,
                    context = context,
                    isOut = isOut,
                    formattedTime = formattedTime,
                    framelessTimeColor = framelessTimeColor,
                    senderAvatarUrl = senderAvatarUrl,
                    bgPreset = bgPreset,
                    isLocked = isLocked,
                    isFavorited = isFavorited,
                    onRetry = onRetry
                )
            } else {
                // 3D Glassmorphism Text, Document, Location, or Contact Bubble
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
                            // Top 3D glass specular sheen reflection along upper edge of the bubble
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
                    // Subtle translucent backdrop blur layer inside incoming glass bubbles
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

                    when (effectiveMessage.mediaType) {
                        "DOCUMENT" -> {
                            DocumentMessageBubbleContent(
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
                        }
                        "LOCATION" -> {
                            LocationMessageBubbleContent(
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
                        }
                        "CONTACT" -> {
                            ContactMessageBubbleContent(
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
                        }
                        else -> {
                            RegularTextMessageBubbleContent(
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
                                onRetry = onRetry
                            )
                        }
                    }
                }
            }
            if (!reactionEmoji.isNullOrBlank()) {
                ChatMessageReactionBadge(
                    reactionEmoji = reactionEmoji,
                    messageId = effectiveMessage.id,
                    isOutgoing = isOut,
                    bgPreset = effectiveBgPreset,
                    onClick = { onToggleReaction?.invoke(reactionEmoji) }
                )
            }
        }
    }
}

@Composable
private fun RegularTextMessageBubbleContent(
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
    onRetry: () -> Unit
) {
    // Regular Text or Multi-Emoji Message:
    // Renders 2+ 3D emojis or text mixed with 3D emojis inline like letters (non-animated)!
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
                messageId = message.id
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
