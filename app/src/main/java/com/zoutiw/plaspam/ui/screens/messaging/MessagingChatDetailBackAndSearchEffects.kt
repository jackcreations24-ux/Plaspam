package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.focus.FocusRequester
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import kotlinx.coroutines.delay

@Composable
internal fun ChatDetailBackHandlerAndScrollEffects(
    conversation: Conversation?,
    messages: List<Message>,
    visibleMessages: List<Message>,
    timelineItemCount: Int,
    isPartnerTyping: Boolean,
    listState: LazyListState,
    chatSearchFocusRequester: FocusRequester,
    isChatSearchActive: Boolean,
    chatSearchQuery: String,
    matchedMessageCount: Int,
    currentMatchedListIndex: Int?,
    showQrCodeScreen: Boolean,
    showForwardContactsModal: Boolean,
    showClearAllMessagesDialog: Boolean,
    showMuteNotificationsModal: Boolean,
    showContactInfoModal: Boolean,
    showDeleteConversationDialog: Boolean,
    selectedMessageIds: List<String>,
    replyingToMessage: Message?,
    pendingLabVideoUri: Uri?,
    voiceSession: ChatVoiceRecorderSession,
    viewingMediaUrl: String?,
    showChangeBgSheet: Boolean,
    attachmentPanelOpen: Boolean,
    emojiSheetOpen: Boolean,
    showMenu: Boolean,
    showLocationDialog: Boolean,
    showContactsScreen: Boolean,
    onMarkRead: () -> Unit,
    onUpdateActiveMatchPointer: (Int) -> Unit,
    onCloseQrCode: () -> Unit,
    onCloseForwardModal: () -> Unit,
    onCloseClearAllDialog: () -> Unit,
    onCloseMuteModal: () -> Unit,
    onCloseContactInfoModal: () -> Unit,
    onCloseDeleteConvDialog: () -> Unit,
    onClearSelection: () -> Unit,
    onClearPendingLabVideo: () -> Unit,
    onClearViewingMedia: () -> Unit,
    onCloseChangeBgSheet: () -> Unit,
    onCloseMenu: () -> Unit,
    onCloseChatSearch: () -> Unit,
    onCloseLocationDialog: () -> Unit,
    onCloseContactsScreen: () -> Unit,
    onCloseAttachmentPanel: () -> Unit,
    onCloseEmojiSheet: () -> Unit,
    onClearReply: () -> Unit
) {
    LaunchedEffect(conversation?.id, messages.lastOrNull { !it.isOutgoing }?.id) { onMarkRead() }

    LaunchedEffect(visibleMessages.lastOrNull()?.id, timelineItemCount, isPartnerTyping) {
        if (timelineItemCount > 0 && (!isChatSearchActive || chatSearchQuery.isBlank())) {
            val targetIdx = (if (isPartnerTyping) timelineItemCount else timelineItemCount - 1)
                .coerceAtLeast(0)
            listState.animateScrollToItem(targetIdx)
        }
    }

    LaunchedEffect(chatSearchQuery, matchedMessageCount) {
        onUpdateActiveMatchPointer((matchedMessageCount - 1).coerceAtLeast(0))
    }

    LaunchedEffect(isChatSearchActive) {
        if (isChatSearchActive) {
            delay(80)
            try { chatSearchFocusRequester.requestFocus() } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isChatSearchActive, chatSearchQuery, currentMatchedListIndex) {
        if (isChatSearchActive && chatSearchQuery.isNotBlank() && currentMatchedListIndex != null) {
            listState.animateScrollToItem(currentMatchedListIndex)
        }
    }

    BackHandler(
        enabled = showQrCodeScreen || showForwardContactsModal || showClearAllMessagesDialog ||
            showMuteNotificationsModal || showContactInfoModal || showDeleteConversationDialog ||
            selectedMessageIds.isNotEmpty() || replyingToMessage != null || pendingLabVideoUri != null ||
            voiceSession.phase != VoiceRecorderPhase.IDLE || viewingMediaUrl != null || showChangeBgSheet ||
            isChatSearchActive || attachmentPanelOpen || emojiSheetOpen || showMenu ||
            showLocationDialog || showContactsScreen
    ) {
        when {
            showQrCodeScreen -> onCloseQrCode()
            showForwardContactsModal -> onCloseForwardModal()
            showClearAllMessagesDialog -> onCloseClearAllDialog()
            showMuteNotificationsModal -> onCloseMuteModal()
            showContactInfoModal -> onCloseContactInfoModal()
            showDeleteConversationDialog -> onCloseDeleteConvDialog()
            selectedMessageIds.isNotEmpty() -> onClearSelection()
            pendingLabVideoUri != null -> onClearPendingLabVideo()
            voiceSession.phase != VoiceRecorderPhase.IDLE -> voiceSession.cancelRecording()
            viewingMediaUrl != null -> onClearViewingMedia()
            showChangeBgSheet -> onCloseChangeBgSheet()
            showMenu -> onCloseMenu()
            isChatSearchActive -> onCloseChatSearch()
            showLocationDialog -> onCloseLocationDialog()
            showContactsScreen -> onCloseContactsScreen()
            attachmentPanelOpen -> onCloseAttachmentPanel()
            emojiSheetOpen -> onCloseEmojiSheet()
            replyingToMessage != null -> onClearReply()
        }
    }
}
