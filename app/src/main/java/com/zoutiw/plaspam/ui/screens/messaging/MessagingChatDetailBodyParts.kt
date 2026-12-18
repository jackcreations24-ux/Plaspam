package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay

@Composable
internal fun ChatDetailWallpaperContainer(
    activeBgPreset: ChatBackgroundPreset,
    customBgImageUri: String?,
    chatBgDoodlesEnabled: Boolean,
    content: @Composable () -> Unit
) {
    val hasCustomBg = !customBgImageUri.isNullOrBlank()
    Box(
        modifier = Modifier
            .fillMaxSize()
            .then(
                if (!hasCustomBg) {
                    Modifier
                        .chatDoodleWallpaper(
                            baseColor = activeBgPreset.gradientColors.firstOrNull()
                                ?: PlaspamGlassTokens.PrimaryWhite,
                            patternColor = activeBgPreset.doodleColor,
                            baseBrush = activeBgPreset.brush,
                            showDoodles = chatBgDoodlesEnabled,
                            drawBase = true
                        )
                        .drawBehind {
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(activeBgPreset.ambientTopColor, Color.Transparent),
                                    center = Offset(size.width * 0.16f, size.height * 0.18f),
                                    radius = size.width * 0.68f
                                ),
                                center = Offset(size.width * 0.16f, size.height * 0.18f),
                                radius = size.width * 0.68f
                            )
                            drawCircle(
                                brush = Brush.radialGradient(
                                    colors = listOf(activeBgPreset.ambientBottomColor, Color.Transparent),
                                    center = Offset(size.width * 0.85f, size.height * 0.82f),
                                    radius = size.width * 0.62f
                                ),
                                center = Offset(size.width * 0.85f, size.height * 0.82f),
                                radius = size.width * 0.62f
                            )
                        }
                } else {
                    Modifier.background(Color.Black)
                }
            )
            .testTag("chat_detail_wallpaper_root")
    ) {
        if (hasCustomBg) {
            AsyncImage(
                model = customBgImageUri,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.24f))
                    .then(
                        if (chatBgDoodlesEnabled) {
                            Modifier.chatDoodleWallpaper(
                                baseColor = Color.Transparent,
                                patternColor = Color.White.copy(alpha = 0.09f),
                                showDoodles = true,
                                drawBase = false
                            )
                        } else {
                            Modifier
                        }
                    )
            )
        }
        content()
    }
}

@Composable
internal fun ChatDetailHeaderNoticeBanner(
    notice: String?,
    requiresSettings: Boolean,
    onDismiss: () -> Unit,
    onOpenPersonalAutoReply: (() -> Unit)? = null
) {
    val context = LocalContext.current
    if (!notice.isNullOrBlank()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 6.dp)
                .testTag("chat_header_notice_banner"),
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFEF3C7)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = notice,
                    color = Color(0xFF92400E),
                    fontSize = 12.5.sp,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                if (requiresSettings) {
                    TextButton(
                        onClick = {
                            RuntimePermissionUtils.openAppPermissionSettings(context)
                            onDismiss()
                        }
                    ) {
                        Text(
                            text = "Paramèt",
                            color = PlaspamGlassTokens.PrimaryIndigo,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                TextButton(onClick = onDismiss) {
                    Text(
                        text = "OK",
                        color = Color(0xFF92400E),
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChatDetailMessagesList(
    listState: LazyListState,
    activeConvId: String,
    conversation: Conversation?,
    timelineSnapshot: ChatTimelineSnapshot,
    currentUserAvatarUrl: String,
    plaspamContacts: List<User>,
    allConversations: List<Conversation>,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean = false,
    isChatSearchActive: Boolean,
    chatSearchQuery: String,
    currentMatchedMessageId: String?,
    selectedMessageIds: List<String>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    messageReactions: Map<String, String>,
    isPartnerTyping: Boolean,
    attachmentPanelOpen: Boolean,
    emojiSheetOpen: Boolean,
    onClosePanels: () -> Unit,
    onRetryMessage: (String) -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onOpenContactChat: ((String, String, String?) -> Unit)?,
    onToggleMessageSelection: (String) -> Unit,
    onHideKeyboardAndSelect: (String) -> Unit,
    onUpdateMessageReactions: (Map<String, String>) -> Unit,
    onQuickReply: (Message) -> Unit,
    onJumpToMessage: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val partnerName = conversation?.participant?.name ?: "Patnè"
    val partnerAvatar = conversation?.participant?.avatarUrl.orEmpty()
    val knownUsers = if (plaspamContacts.isNotEmpty()) {
        plaspamContacts
    } else {
        allConversations.map { it.participant }
    }

    val stickyDateLabel by remember(timelineSnapshot, listState) {
        derivedStateOf {
            val firstIdx = listState.firstVisibleItemIndex
            val item = timelineSnapshot.items.getOrNull(firstIdx) ?: return@derivedStateOf null
            if (item is ChatTimelineItem.DateSeparator && listState.firstVisibleItemScrollOffset == 0) {
                null
            } else {
                item.dateLabel
            }
        }
    }
    var showFloatingDateBadge by remember { mutableStateOf(false) }
    LaunchedEffect(listState.isScrollInProgress, stickyDateLabel) {
        if (listState.isScrollInProgress && !stickyDateLabel.isNullOrBlank()) {
            showFloatingDateBadge = true
        } else if (showFloatingDateBadge) {
            delay(1100L)
            showFloatingDateBadge = false
        }
    }

    Box(modifier = modifier.fillMaxWidth()) {
        LazyColumn(
            state = listState,
            modifier = Modifier
                .fillMaxSize()
                .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                    detectTapGestures {
                        if (attachmentPanelOpen || emojiSheetOpen) {
                            onClosePanels()
                        }
                    }
                }
                .testTag("chat_messages_list"),
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(
                items = timelineSnapshot.items,
                key = { it.stableKey },
                contentType = { item ->
                    when (item) {
                        is ChatTimelineItem.DateSeparator -> "date_separator"
                        is ChatTimelineItem.MessageEntry -> "message"
                    }
                }
            ) { timelineItem ->
                when (timelineItem) {
                    is ChatTimelineItem.DateSeparator -> {
                        ChatDateSeparatorRow(
                            dayKey = timelineItem.dayKey,
                            label = timelineItem.dateLabel,
                            activeBgPreset = activeBgPreset,
                            hasCustomBgImage = hasCustomBgImage
                        )
                    }
                    is ChatTimelineItem.MessageEntry -> {
                        val msg = timelineItem.message
                        MessageBubble(
                            message = msg,
                            onRetry = { onRetryMessage(msg.id) },
                            onOpenMedia = onOpenMedia,
                            onOpenContactChat = onOpenContactChat,
                            knownUsers = knownUsers,
                            senderAvatarUrl = if (msg.isOutgoing) currentUserAvatarUrl else partnerAvatar,
                            partnerName = partnerName,
                            bgPreset = activeBgPreset,
                            searchQuery = if (isChatSearchActive) chatSearchQuery else "",
                            isCurrentSearchMatch = currentMatchedMessageId == msg.id,
                            isSelected = msg.id in selectedMessageIds,
                            isSelectionMode = selectedMessageIds.isNotEmpty(),
                            isFavorited = msg.id in favoriteMessageIds,
                            isLocked = msg.id in lockedMessageIds,
                            reactionEmoji = messageReactions[msg.id],
                            onToggleReaction = { chosenEmoji ->
                                ChatDraftLocalStore.toggleMessageReaction(
                                    context = context,
                                    conversationId = activeConvId,
                                    messageId = msg.id,
                                    emoji = chosenEmoji
                                )
                                onUpdateMessageReactions(
                                    ChatDraftLocalStore.getMessageReactions(context, activeConvId)
                                )
                            },
                            onLongPressMessage = { onHideKeyboardAndSelect(msg.id) },
                            onClickMessage = {
                                if (selectedMessageIds.isNotEmpty()) {
                                    onToggleMessageSelection(msg.id)
                                } else if (attachmentPanelOpen || emojiSheetOpen) {
                                    onClosePanels()
                                }
                            },
                            onQuickReply = { onQuickReply(msg) },
                            onJumpToMessage = onJumpToMessage
                        )
                    }
                }
            }

            if (isPartnerTyping) {
                item(
                    key = "chat_partner_typing_bubble",
                    contentType = "typing_indicator"
                ) {
                    ChatTypingBubbleItem(
                        partnerName = partnerName,
                        partnerAvatar = partnerAvatar.ifBlank { null },
                        bgPreset = activeBgPreset
                    )
                }
            }
        }

        ChatFloatingStickyDateBadge(
            visible = showFloatingDateBadge,
            label = stickyDateLabel,
            activeBgPreset = activeBgPreset,
            hasCustomBgImage = hasCustomBgImage,
            modifier = Modifier
                .align(Alignment.TopCenter)
                .padding(top = 8.dp)
        )
    }
}
