package com.zoutiw.plaspam.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatQuickReactionPopupBar
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
internal fun ChatDetailConversationBody(
    conversation: Conversation?,
    activeConvId: String,
    partnerDisplayName: String,
    isPartnerOnline: Boolean,
    isPartnerTyping: Boolean,
    activeBgPreset: ChatBackgroundPreset,
    customBgImageUri: String?,
    chatBgDoodlesEnabled: Boolean,
    listState: LazyListState,
    visibleMessages: List<Message>,
    timelineSnapshot: ChatTimelineSnapshot,
    selectedMessages: List<Message>,
    selectedMessageIds: List<String>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    messageReactions: Map<String, String>,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    contactCustomInfo: ContactCustomInfo,
    attachmentPanelOpen: Boolean,
    emojiSheetOpen: Boolean,
    showMenu: Boolean,
    showInChatCameraOverlay: Boolean,
    isChatSearchActive: Boolean,
    chatSearchQuery: String,
    matchedMessageIndices: List<Int>,
    safeMatchPointer: Int,
    currentMatchedMessageId: String?,
    headerNotice: String?,
    headerNoticeRequiresSettings: Boolean,
    replyingToMessage: Message?,
    pendingAttachment: PendingChatAttachment?,
    voiceSession: ChatVoiceRecorderSession,
    currentUserAvatarUrl: String,
    plaspamContacts: List<User>,
    allConversations: List<Conversation>,
    personalAutoReplyEnabled: Boolean,
    chatSearchFocusRequester: FocusRequester,
    composerFocusRequester: FocusRequester,
    keyboardController: SoftwareKeyboardController?,
    coroutineScope: CoroutineScope,
    launchers: ChatDetailMediaLaunchers,
    onBack: () -> Unit,
    onHidePanels: () -> Unit,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    onSetEmojiSheetOpen: (Boolean) -> Unit,
    onClearSelection: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onSetReplyingToMessage: (Message?) -> Unit,
    onSetPendingAttachment: (PendingChatAttachment?) -> Unit,
    onUpdateFavoriteIds: (Set<String>) -> Unit,
    onUpdateLockedIds: (Set<String>) -> Unit,
    onUpdateMessageReactions: (Map<String, String>) -> Unit,
    onDeleteUnlockedMessages: (List<String>) -> Unit,
    onOpenForwardModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onOpenContactInfo: (ContactCustomInfo) -> Unit,
    onOpenMuteModal: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onShowMenuChange: (Boolean) -> Unit,
    onOpenChatSearch: () -> Unit,
    onCloseChatSearch: () -> Unit,
    onChatSearchQueryChange: (String) -> Unit,
    onActiveMatchPointerChange: (Int) -> Unit,
    onShowChangeBgSheet: () -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    onShowNotice: (String?) -> Unit,
    onDismissHeaderNotice: () -> Unit,
    onOpenPersonalAutoReply: (() -> Unit)?,
    onRetryMessage: (String) -> Unit,
    onOpenMedia: (String, String) -> Unit,
    onOpenContactChat: ((String, String, String?) -> Unit)?,
    onSendRecordedVoiceNoteNow: () -> Unit,
    onTriggerCameraCapture: () -> Unit,
    onTriggerContactPick: () -> Unit,
    onUnblockContact: () -> Unit,
    onSendMessage: (String, String?, String?, Boolean) -> Unit,
    onTypingChanged: ((Boolean) -> Unit)?
) {
    val context = LocalContext.current
    val hasCustomBgImage = customBgImageUri != null
    ChatDetailWallpaperContainer(
        activeBgPreset = activeBgPreset,
        customBgImageUri = customBgImageUri,
        chatBgDoodlesEnabled = chatBgDoodlesEnabled
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {
            ChatDetailTopHeader(
                conversation = conversation,
                activeConvId = activeConvId,
                partnerDisplayName = partnerDisplayName,
                isPartnerOnline = isPartnerOnline,
                isPartnerTyping = isPartnerTyping,
                activeBgPreset = activeBgPreset,
                hasCustomBgImage = hasCustomBgImage,
                selectedMessages = selectedMessages,
                favoriteMessageIds = favoriteMessageIds,
                lockedMessageIds = lockedMessageIds,
                muteConfig = muteConfig,
                phoneNotifSyncState = phoneNotifSyncState,
                attachmentPanelOpen = attachmentPanelOpen,
                emojiSheetOpen = emojiSheetOpen,
                showMenu = showMenu,
                isChatSearchActive = isChatSearchActive,
                visibleMessages = visibleMessages,
                onBack = onBack,
                onHidePanels = onHidePanels,
                onClearSelection = onClearSelection,
                onReplyToSelected = { targetMsg ->
                    onHidePanels()
                    onClearSelection()
                    onSetReplyingToMessage(targetMsg)
                    coroutineScope.launch {
                        delay(60L)
                        try { composerFocusRequester.requestFocus() } catch (_: Exception) {}
                        keyboardController?.show()
                    }
                },
                onUpdateFavoriteIds = onUpdateFavoriteIds,
                onUpdateLockedIds = onUpdateLockedIds,
                onDeleteUnlockedMessages = onDeleteUnlockedMessages,
                onOpenForwardModal = onOpenForwardModal,
                onOpenQrCodeScreen = onOpenQrCodeScreen,
                onOpenContactInfo = onOpenContactInfo,
                onOpenMuteModal = onOpenMuteModal,
                onShowMenuChange = onShowMenuChange,
                onOpenChatSearch = onOpenChatSearch,
                onShowChangeBgSheet = onShowChangeBgSheet,
                onShowClearAllMessagesDialog = onShowClearAllMessagesDialog,
                onShowDeleteConversationDialog = onShowDeleteConversationDialog,
                onShowNotice = { onShowNotice(it) },
                personalAutoReplyEnabled = personalAutoReplyEnabled,
                onOpenPersonalAutoReply = onOpenPersonalAutoReply
            )

            AnimatedVisibility(
                visible = selectedMessages.isNotEmpty(),
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                val activeReactionForSelection = remember(selectedMessages, messageReactions) {
                    val firstId = selectedMessages.firstOrNull()?.id ?: return@remember null
                    val r = messageReactions[firstId]
                    if (r != null && selectedMessages.all { messageReactions[it.id] == r }) r else null
                }
                ChatQuickReactionPopupBar(
                    currentReaction = activeReactionForSelection,
                    selectedCount = selectedMessages.size,
                    bgPreset = activeBgPreset,
                    onSelectReaction = { chosenEmoji ->
                        onUpdateMessageReactions(
                            ChatDraftLocalStore.applyReactionToMessages(
                                context = context,
                                conversationId = activeConvId,
                                messageIds = selectedMessages.map { it.id },
                                emoji = chosenEmoji
                            )
                        )
                        onClearSelection()
                    }
                )
            }

            headerNotice?.let { notice ->
                ChatDetailHeaderNoticeBanner(
                    notice = notice,
                    requiresSettings = headerNoticeRequiresSettings,
                    onDismiss = onDismissHeaderNotice
                )
            }

            AnimatedVisibility(
                visible = isChatSearchActive,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                ChatInConversationSearchBar(
                    query = chatSearchQuery,
                    onQueryChange = onChatSearchQueryChange,
                    onClearQuery = {
                        onChatSearchQueryChange("")
                        onActiveMatchPointerChange(0)
                    },
                    onCloseSearch = {
                        onCloseChatSearch()
                        keyboardController?.hide()
                    },
                    matchedMessages = remember(matchedMessageIndices, visibleMessages) {
                        matchedMessageIndices.mapNotNull { idx -> visibleMessages.getOrNull(idx) }
                    },
                    activeMatchOrd = safeMatchPointer,
                    onSelectMatchOrd = { selectedOrd ->
                        if (matchedMessageIndices.isNotEmpty()) {
                            val clamped = selectedOrd.coerceIn(0, matchedMessageIndices.lastIndex)
                            onActiveMatchPointerChange(clamped)
                            val targetListIdx = timelineSnapshot.listIndexForVisibleMessageIndex(matchedMessageIndices[clamped])
                            if (targetListIdx >= 0) {
                                coroutineScope.launch { listState.animateScrollToItem(targetListIdx) }
                            }
                        }
                    },
                    onPreviousMatch = {
                        if (matchedMessageIndices.isNotEmpty()) {
                            val nextOrd = if (safeMatchPointer > 0) safeMatchPointer - 1 else matchedMessageIndices.lastIndex
                            onActiveMatchPointerChange(nextOrd)
                            val targetListIdx = timelineSnapshot.listIndexForVisibleMessageIndex(matchedMessageIndices[nextOrd])
                            if (targetListIdx >= 0) {
                                coroutineScope.launch { listState.animateScrollToItem(targetListIdx) }
                            }
                        }
                    },
                    onNextMatch = {
                        if (matchedMessageIndices.isNotEmpty()) {
                            val nextOrd = if (safeMatchPointer < matchedMessageIndices.lastIndex) safeMatchPointer + 1 else 0
                            onActiveMatchPointerChange(nextOrd)
                            val targetListIdx = timelineSnapshot.listIndexForVisibleMessageIndex(matchedMessageIndices[nextOrd])
                            if (targetListIdx >= 0) {
                                coroutineScope.launch { listState.animateScrollToItem(targetListIdx) }
                            }
                        }
                    },
                    partnerName = conversation?.participant?.name ?: "Patnè",
                    bgPreset = activeBgPreset,
                    hasCustomBgImage = hasCustomBgImage,
                    focusRequester = chatSearchFocusRequester
                )
            }

            ChatDetailMessagesList(
                listState = listState,
                activeConvId = activeConvId,
                conversation = conversation,
                timelineSnapshot = timelineSnapshot,
                currentUserAvatarUrl = currentUserAvatarUrl,
                plaspamContacts = plaspamContacts,
                allConversations = allConversations,
                activeBgPreset = activeBgPreset,
                hasCustomBgImage = hasCustomBgImage,
                isChatSearchActive = isChatSearchActive,
                chatSearchQuery = chatSearchQuery,
                currentMatchedMessageId = currentMatchedMessageId,
                selectedMessageIds = selectedMessageIds,
                favoriteMessageIds = favoriteMessageIds,
                lockedMessageIds = lockedMessageIds,
                messageReactions = messageReactions,
                isPartnerTyping = isPartnerTyping,
                attachmentPanelOpen = attachmentPanelOpen,
                emojiSheetOpen = emojiSheetOpen,
                onClosePanels = onHidePanels,
                onRetryMessage = onRetryMessage,
                onOpenMedia = onOpenMedia,
                onOpenContactChat = onOpenContactChat,
                onToggleMessageSelection = onToggleSelection,
                onHideKeyboardAndSelect = { msgId ->
                    keyboardController?.hide()
                    onToggleSelection(msgId)
                },
                onUpdateMessageReactions = onUpdateMessageReactions,
                onQuickReply = { msg ->
                    onHidePanels()
                    onClearSelection()
                    onSetReplyingToMessage(msg)
                    coroutineScope.launch {
                        delay(60L)
                        try { composerFocusRequester.requestFocus() } catch (_: Exception) {}
                        keyboardController?.show()
                    }
                },
                onJumpToMessage = { targetMsgId ->
                    val targetIdx = timelineSnapshot.listIndexForMessageId(targetMsgId)
                    if (targetIdx >= 0) coroutineScope.launch { listState.animateScrollToItem(targetIdx) }
                },
                modifier = Modifier.weight(1f)
            )

            ChatComposerDockSection(
                activeConvId = activeConvId,
                partnerDisplayName = partnerDisplayName,
                conversationIdOrEmpty = conversation?.id.orEmpty(),
                activeBgPreset = activeBgPreset,
                hasCustomBgImage = hasCustomBgImage,
                isBlocked = contactCustomInfo.isBlocked,
                replyingToMessage = replyingToMessage,
                onClearReply = { onSetReplyingToMessage(null) },
                pendingAttachment = pendingAttachment,
                onClearPendingAttachment = { onSetPendingAttachment(null) },
                attachmentPanelOpen = attachmentPanelOpen,
                onSetAttachmentPanelOpen = onSetAttachmentPanelOpen,
                emojiSheetOpen = emojiSheetOpen,
                onSetEmojiSheetOpen = onSetEmojiSheetOpen,
                showInChatCameraOverlay = showInChatCameraOverlay,
                voiceSession = voiceSession,
                onSendRecordedVoiceNoteNow = onSendRecordedVoiceNoteNow,
                onTriggerCameraCapture = onTriggerCameraCapture,
                onTriggerLocationShare = launchers.triggerLocationShare,
                onTriggerContactPick = onTriggerContactPick,
                onUnblockContact = onUnblockContact,
                onShowBlockedNotice = { onShowNotice(it) },
                onSendMessage = onSendMessage,
                onSchedulePartnerAutoReply = {},
                recordAudioPermissionLauncher = launchers.recordAudioPermissionLauncher,
                documentPickerLauncher = launchers.documentPickerLauncher,
                photoPickerLauncher = launchers.photoPickerLauncher,
                audioPickerLauncher = launchers.audioPickerLauncher,
                videoPickerLauncher = launchers.videoPickerLauncher,
                composerFocusRequester = composerFocusRequester,
                onTypingChanged = onTypingChanged
            )
        }
    }
}

