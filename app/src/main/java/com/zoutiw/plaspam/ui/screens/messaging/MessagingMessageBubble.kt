package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatBackgroundPresets
import com.zoutiw.plaspam.ui.components.ChatMessageReactionBadge
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix
import com.zoutiw.plaspam.ui.components.extractSingleAnimatedEmoji
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.components.resolveAnimatedSticker
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.launch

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
    onClickMessage: (() -> Unit)? = null,
    onQuickReply: (() -> Unit)? = null,
    onJumpToMessage: ((String) -> Unit)? = null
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
    val isGiftMessage = remember(effectiveMessage.text, effectiveMessage.mediaType) {
        effectiveMessage.text.contains("[3d:") || effectiveMessage.text.startsWith("🎁") || effectiveMessage.mediaType == "GIFT"
    }

    val formattedTime = remember(effectiveMessage.timestamp) {
        val date = java.util.Date(effectiveMessage.timestamp)
        val sdf = java.text.SimpleDateFormat("h:mm a", java.util.Locale.getDefault())
        sdf.format(date)
    }

    val textColor = if (isOut) Color.White else effectiveBgPreset.incomingTextColor
    val timeColor = if (isOut) Color.White.copy(alpha = 0.82f) else effectiveBgPreset.incomingSecondaryTextColor
    val statusIconTint = if (isOut) Color.White.copy(alpha = 0.90f) else Color.Transparent
    val framelessTimeColor = if (bgPreset.isDark) Color.White.copy(alpha = 0.85f) else PlaspamGlassTokens.TextSecondary

    val bubbleShape = if (isOut) {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 20.dp, bottomEnd = 5.dp)
    } else {
        RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomStart = 5.dp, bottomEnd = 20.dp)
    }

    val bubbleBorderBrush = remember(isOut, effectiveBgPreset.id, isCurrentSearchMatch, isSearchMatched) {
        when {
            isCurrentSearchMatch -> Brush.linearGradient(
                colors = listOf(Color(0xFFFBBF24), effectiveBgPreset.accentColor, Color(0xFFFDE047))
            )
            isSearchMatched -> Brush.linearGradient(
                colors = listOf(effectiveBgPreset.accentColor, Color(0xFFFDE047).copy(alpha = 0.85f))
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
        if (isOut) effectiveBgPreset.outgoingBubbleBrush else effectiveBgPreset.incomingBubbleBrush
    }

    val coroutineScope = rememberCoroutineScope()
    val hapticFeedback = LocalHapticFeedback.current
    val density = LocalDensity.current
    val maxLeftSwipePx = remember(density) { with(density) { 78.dp.toPx() } }
    val swipeTriggerThresholdPx = remember(density) { with(density) { 50.dp.toPx() } }
    val swipeOffsetX = remember(effectiveMessage.id) { Animatable(0f) }
    var hapticFiredForSwipe by remember(effectiveMessage.id) { mutableStateOf(false) }

    val swipeReplyModifier = if (onQuickReply != null && !isSelectionMode) {
        Modifier.pointerInput(effectiveMessage.id, isSelectionMode) {
            detectHorizontalDragGestures(
                onDragStart = { hapticFiredForSwipe = false },
                onDragEnd = {
                    val triggered = swipeOffsetX.value <= -swipeTriggerThresholdPx
                    coroutineScope.launch {
                        swipeOffsetX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f)
                        )
                    }
                    if (triggered) onQuickReply.invoke()
                },
                onDragCancel = {
                    coroutineScope.launch {
                        swipeOffsetX.animateTo(
                            targetValue = 0f,
                            animationSpec = spring(dampingRatio = 0.72f, stiffness = 500f)
                        )
                    }
                },
                onHorizontalDrag = { change, dragAmount ->
                    val current = swipeOffsetX.value
                    val next = (current + dragAmount).coerceIn(-maxLeftSwipePx, 0f)
                    if (next < 0f || current < 0f) {
                        change.consume()
                        coroutineScope.launch { swipeOffsetX.snapTo(next) }
                        if (!hapticFiredForSwipe && next <= -swipeTriggerThresholdPx) {
                            hapticFiredForSwipe = true
                            hapticFeedback.performHapticFeedback(HapticFeedbackType.LongPress)
                        } else if (hapticFiredForSwipe && next > -swipeTriggerThresholdPx * 0.8f) {
                            hapticFiredForSwipe = false
                        }
                    }
                }
            )
        }
    } else {
        Modifier
    }

    val swipeProgress = ((-swipeOffsetX.value) / swipeTriggerThresholdPx).coerceIn(0f, 1f)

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
            .then(swipeReplyModifier)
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
            .then(if (isSelected) Modifier.testTag("chat_message_selected_${effectiveMessage.id}") else Modifier)
            .then(
                when {
                    isCurrentSearchMatch -> Modifier.testTag("chat_message_active_search_match")
                    isSearchMatched -> Modifier.testTag("chat_message_search_match_${effectiveMessage.id}")
                    else -> Modifier
                }
            ),
        contentAlignment = if (isOut) Alignment.CenterEnd else Alignment.CenterStart
    ) {
        if (swipeOffsetX.value < -2f) {
            SwipeReplyIndicatorOverlay(
                messageId = effectiveMessage.id,
                swipeProgress = swipeProgress,
                bgPreset = bgPreset
            )
        }

        Column(
            horizontalAlignment = if (isOut) Alignment.End else Alignment.Start,
            verticalArrangement = Arrangement.spacedBy(0.dp),
            modifier = Modifier.graphicsLayer {
                translationX = swipeOffsetX.value
            }
        ) {
            if (replyMediaPreview != null) {
                ReplyMediaThumbnailPreview(
                    replyMedia = replyMediaPreview,
                    messageId = effectiveMessage.id,
                    onOpenMedia = onOpenMedia
                )
            }
            if (single3DEmojiFilePath != null) {
                Single3DEmojiBubbleContent(
                    message = effectiveMessage,
                    filePath = single3DEmojiFilePath,
                    isOut = isOut,
                    formattedTime = formattedTime,
                    stickerTimeColor = framelessTimeColor,
                    isDarkBg = bgPreset.isDark,
                    effectiveBgPreset = effectiveBgPreset,
                    forwardedMeta = forwardedMeta,
                    isLocked = isLocked,
                    isFavorited = isFavorited,
                    onRetry = onRetry
                )
            } else if (matchedSticker != null) {
                AnimatedStickerBubbleContent(
                    message = effectiveMessage,
                    matchedSticker = matchedSticker,
                    isOut = isOut,
                    formattedTime = formattedTime,
                    stickerTimeColor = framelessTimeColor,
                    effectiveBgPreset = effectiveBgPreset,
                    forwardedMeta = forwardedMeta,
                    isLocked = isLocked,
                    isFavorited = isFavorited,
                    onRetry = onRetry
                )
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
                    onLongPressMessage = onLongPressMessage,
                    onJumpToQuoted = quotedReplyMeta?.let { meta ->
                        onJumpToMessage?.let { jump -> { jump(meta.messageId) } }
                    }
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
                    onRetry = onRetry,
                    onLongPressMessage = onLongPressMessage
                )
            } else {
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
