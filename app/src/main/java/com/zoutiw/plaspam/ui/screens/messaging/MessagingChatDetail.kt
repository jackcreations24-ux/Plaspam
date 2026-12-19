package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.messaging.rememberMessagingViewModel
import com.zoutiw.plaspam.ui.components.ChatConversationQrScreen
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.extractCustomImageUriFromChatBackground
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch

@Composable
fun ChatDetailView(
    conversation: Conversation?,
    messages: List<Message>,
    onBack: () -> Unit,
    onDeleteConversation: (() -> Unit)? = null,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onRetryMessage: (String) -> Unit,
    onMarkRead: () -> Unit = {},
    onAvatarClick: ((User) -> Unit)? = null,
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    currentUserAvatarUrl: String = "",
    plaspamContacts: List<User> = emptyList(),
    allConversations: List<Conversation> = emptyList(),
    onForwardMessageToUsers: ((users: List<User>, message: Message, sourceBgSpec: String, openChatAfterSend: Boolean) -> Unit)? = null,
    onOpenContactChat: ((name: String, phone: String, avatarUrl: String?) -> Unit)? = null,
    initialLabImageUri: Uri? = null,
    initialPendingAttachment: PendingChatAttachment? = null,
    onTypingChanged: ((Boolean) -> Unit)? = null,
    currentUserId: String = "",
    personalAutoReplyEnabled: Boolean = false,
    onOpenPersonalAutoReply: (() -> Unit)? = null,
    onFollowAuthor: ((authorId: String, currentFollowing: Boolean) -> Unit)? = null,
    onSyncBlockUserToAccount: ((user: User, isNowBlocked: Boolean) -> Unit)? = null,
    pendingLaunchAction: PendingChatLaunchAction? = null,
    onConsumePendingLaunchAction: () -> Unit = {},
    messagingViewModel: MessagingViewModel = rememberMessagingViewModel(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val activeConvId = conversation?.id ?: "global_chat_draft"
    val isPartnerOnline = conversation?.isOnline ?: conversation?.participant?.isOnline ?: false
    val isPartnerTyping = conversation?.isTyping ?: false
    val voiceSession = remember { ChatVoiceRecorderSession(context) }
    val ui = rememberChatDetailUiState(
        activeConvId = activeConvId,
        conversation = conversation,
        initialLabImageUri = initialLabImageUri,
        initialPendingAttachment = initialPendingAttachment,
        voiceSession = voiceSession,
        messagingViewModel = messagingViewModel
    )
    val partnerDisplayName = ui.contactCustomInfo.effectiveDisplayName(
        conversation?.participant?.name ?: "Kontak Plaspam"
    )

    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        ui.attachmentPanelOpen = false
        ui.emojiSheetOpen = false
        ui.showInChatCameraOverlay = true
    }
    val triggerContactPick: () -> Unit = { ui.showContactsScreen = true }

    ChatDetailLifecycleAndVoiceEffects(
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        conversation = conversation,
        headerNotice = ui.headerNotice,
        voiceSession = voiceSession,
        onMarkRead = onMarkRead,
        onUpdateMuteAndPhoneState = { cfg, phone ->
            ui.muteConfig = cfg
            ui.phoneNotifSyncState = phone
        },
        onClearHeaderNotice = { ui.dismissHeaderNotice() },
        messagingViewModel = messagingViewModel
    )

    val launchers = rememberChatDetailMediaLaunchers(
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        conversation = conversation,
        voiceSession = voiceSession,
        hasPromptedAudioPerm = ui.hasPromptedAudioPerm,
        hasPromptedLocationPerm = ui.hasPromptedLocationPerm,
        onSetHasPromptedAudioPerm = { ui.hasPromptedAudioPerm = it },
        onSetHasPromptedLocationPerm = { ui.hasPromptedLocationPerm = it },
        onUpdateMuteAndPhoneState = { cfg, phone ->
            ui.muteConfig = cfg
            ui.phoneNotifSyncState = phone
        },
        onSetHeaderNotice = { msg, reqSettings ->
            ui.headerNotice = msg
            ui.headerNoticeRequiresSettings = reqSettings
        },
        onSetPendingAttachment = { ui.pendingAttachment = it },
        onSetPendingLabImageUri = { ui.pendingLabImageUri = it },
        onSetPendingLabVideoUri = { ui.pendingLabVideoUri = it },
        onSetActiveChatBgSpec = { ui.activeChatBgSpec = it },
        onOpenLocationDialog = { ui.showLocationDialog = true },
        messagingViewModel = messagingViewModel
    )

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        messagingViewModel.clearVoiceDraft(activeConvId, deleteFile = false)
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        val rawVoiceText = "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag"
        val finalVoicePayload = encodeSyncedReplyPayload(
            replyTarget = ui.replyingToMessage,
            partnerDisplayName = partnerDisplayName,
            rawBodyText = rawVoiceText
        )
        onSendMessage(finalVoicePayload, recorded.audioUriString, "AUDIO", true)
        if (ui.replyingToMessage != null) ui.replyingToMessage = null
    }

    val visibleMessages = remember(
        messages, messages.size, messages.lastOrNull()?.id,
        ui.locallyDeletedMessageIds.size, ui.locallyDeletedMediaUrls.size
    ) {
        messages.filter { msg ->
            msg.id !in ui.locallyDeletedMessageIds &&
                (msg.mediaUrl == null || msg.mediaUrl !in ui.locallyDeletedMediaUrls)
        }
    }
    val appLanguage = LocalAppLanguage.current
    val dayChangeTick = rememberChatDayChangeTick()
    val timelineSnapshot = remember(visibleMessages, appLanguage, dayChangeTick) {
        ChatDateTimelineFormatter.buildTimelineSnapshot(messages = visibleMessages, language = appLanguage)
    }
    val selectedMessages = remember(visibleMessages, ui.selectedMessageIds) {
        val byId = visibleMessages.associateBy { it.id }
        ui.selectedMessageIds.mapNotNull { byId[it] }
    }
    val matchedMessageIndices = remember(visibleMessages, ui.chatSearchQuery) {
        val q = ui.chatSearchQuery.trim()
        if (q.isEmpty()) emptyList()
        else visibleMessages.mapIndexedNotNull { index, msg ->
            if (extractSearchableMessageText(msg).contains(q, ignoreCase = true)) index else null
        }
    }
    val safeMatchPointer = if (matchedMessageIndices.isEmpty()) 0 else ui.activeMatchPointer.coerceIn(0, matchedMessageIndices.lastIndex)
    val currentMatchedVisibleIdx = matchedMessageIndices.getOrNull(safeMatchPointer)
    val currentMatchedListIndex = currentMatchedVisibleIdx
        ?.let { timelineSnapshot.listIndexForVisibleMessageIndex(it).takeIf { idx -> idx >= 0 } }
    val currentMatchedMessageId = currentMatchedVisibleIdx?.let { visibleMessages.getOrNull(it)?.id }

    ChatDetailBackHandlerAndScrollEffects(
        conversation = conversation, messages = messages, visibleMessages = visibleMessages,
        timelineItemCount = timelineSnapshot.items.size, isPartnerTyping = isPartnerTyping,
        listState = listState, chatSearchFocusRequester = ui.chatSearchFocusRequester,
        isChatSearchActive = ui.isChatSearchActive, chatSearchQuery = ui.chatSearchQuery,
        matchedMessageCount = matchedMessageIndices.size, currentMatchedListIndex = currentMatchedListIndex,
        showQrCodeScreen = ui.showQrCodeScreen, showForwardContactsModal = ui.showForwardContactsModal,
        showClearAllMessagesDialog = ui.showClearAllMessagesDialog, showMuteNotificationsModal = ui.showMuteNotificationsModal,
        showContactInfoModal = ui.showContactInfoModal, showDeleteConversationDialog = ui.showDeleteConversationDialog,
        selectedMessageIds = ui.selectedMessageIds, replyingToMessage = ui.replyingToMessage,
        pendingLabVideoUri = ui.pendingLabVideoUri, voiceSession = voiceSession,
        viewingMediaUrl = ui.viewingMediaUrl, showChangeBgSheet = ui.showChangeBgSheet,
        attachmentPanelOpen = ui.attachmentPanelOpen, emojiSheetOpen = ui.emojiSheetOpen,
        showMenu = ui.showMenu, showLocationDialog = ui.showLocationDialog, showContactsScreen = ui.showContactsScreen,
        onMarkRead = onMarkRead, onUpdateActiveMatchPointer = { ui.activeMatchPointer = it },
        onCloseQrCode = { ui.showQrCodeScreen = false }, onCloseForwardModal = { ui.showForwardContactsModal = false },
        onCloseClearAllDialog = { ui.showClearAllMessagesDialog = false }, onCloseMuteModal = { ui.showMuteNotificationsModal = false },
        onCloseContactInfoModal = { ui.showContactInfoModal = false }, onCloseDeleteConvDialog = { ui.showDeleteConversationDialog = false },
        onClearSelection = { ui.selectedMessageIds = emptyList() }, onClearPendingLabVideo = { ui.pendingLabVideoUri = null },
        onClearViewingMedia = { ui.viewingMediaUrl = null }, onCloseChangeBgSheet = { ui.showChangeBgSheet = false },
        onCloseMenu = { ui.showMenu = false }, onCloseChatSearch = { ui.closeChatSearch() },
        onCloseLocationDialog = { ui.showLocationDialog = false }, onCloseContactsScreen = { ui.showContactsScreen = false },
        onCloseAttachmentPanel = { ui.attachmentPanelOpen = false }, onCloseEmojiSheet = { ui.emojiSheetOpen = false },
        onClearReply = { ui.replyingToMessage = null }
    )

    ChatDetailPendingActionEffect(
        activeConvId = activeConvId, partnerDisplayName = partnerDisplayName,
        conversation = conversation, visibleMessages = visibleMessages,
        timelineSnapshot = timelineSnapshot, listState = listState,
        pendingLaunchAction = pendingLaunchAction, onConsumePendingLaunchAction = onConsumePendingLaunchAction,
        onOpenSearch = {
            ui.headerNotice = null
            ui.attachmentPanelOpen = false
            ui.emojiSheetOpen = false
            ui.isChatSearchActive = true
        },
        onOpenMute = { cfg, phone ->
            ui.muteConfig = cfg
            ui.phoneNotifSyncState = phone
            ui.showMuteNotificationsModal = true
        },
        onOpenQrCode = { ui.showQrCodeScreen = true },
        onOpenChangeBackground = {
            ui.attachmentPanelOpen = false
            ui.emojiSheetOpen = false
            ui.showChangeBgSheet = true
        },
        onOpenClearMessages = { ui.showClearAllMessagesDialog = true },
        onOpenMediaViewer = { url, type -> ui.viewingMediaType = type; ui.viewingMediaUrl = url },
        messagingViewModel = messagingViewModel
    )

    val isDarkTheme = LocalIsDarkTheme.current
    val activeBgPreset = remember(ui.activeChatBgSpec, isDarkTheme) {
        resolveChatBackgroundPreset(ui.activeChatBgSpec, isDarkTheme = isDarkTheme)
    }
    val customBgImageUri = remember(ui.activeChatBgSpec) {
        extractCustomImageUriFromChatBackground(ui.activeChatBgSpec)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (ui.showQrCodeScreen) {
            ChatConversationQrScreen(
                conversation = conversation,
                bgPreset = activeBgPreset,
                onBack = { ui.showQrCodeScreen = false },
                onShareQrDetailsToChat = { qrSummaryText -> onSendMessage(qrSummaryText, null, null, true) },
                modifier = Modifier.fillMaxSize()
            )
        } else if (ui.showContactsScreen) {
            ContactsListScreen(
                contacts = plaspamContacts,
                onBack = { ui.showContactsScreen = false },
                isShareMode = true,
                onSelectContact = { user ->
                    ui.showContactsScreen = false
                    val contactPhone = Regex("\\+?[0-9][0-9\\s-]{6,}").find(user.bio)?.value?.trim().orEmpty()
                    ui.pendingAttachment = PendingChatAttachment.Contact(user.name, contactPhone, user.avatarUrl)
                },
                onSelectPhoneContact = { phoneContact ->
                    ui.showContactsScreen = false
                    ui.pendingAttachment = PendingChatAttachment.Contact(phoneContact.name, phoneContact.phoneNumber, null)
                },
                onOpenAddContact = {}, onOpenGroupSelect = {}, onAvatarClick = onAvatarClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            ChatDetailConversationBody(
                conversation = conversation, activeConvId = activeConvId, partnerDisplayName = partnerDisplayName,
                isPartnerOnline = isPartnerOnline, isPartnerTyping = isPartnerTyping, activeBgPreset = activeBgPreset,
                customBgImageUri = customBgImageUri, chatBgDoodlesEnabled = ui.chatBgDoodlesEnabled, listState = listState,
                visibleMessages = visibleMessages, timelineSnapshot = timelineSnapshot, selectedMessages = selectedMessages,
                selectedMessageIds = ui.selectedMessageIds, favoriteMessageIds = ui.favoriteMessageIds,
                lockedMessageIds = ui.lockedMessageIds, messageReactions = ui.messageReactions,
                muteConfig = ui.muteConfig, phoneNotifSyncState = ui.phoneNotifSyncState,
                contactCustomInfo = ui.contactCustomInfo, attachmentPanelOpen = ui.attachmentPanelOpen,
                emojiSheetOpen = ui.emojiSheetOpen, showMenu = ui.showMenu, showInChatCameraOverlay = ui.showInChatCameraOverlay,
                isChatSearchActive = ui.isChatSearchActive, chatSearchQuery = ui.chatSearchQuery,
                matchedMessageIndices = matchedMessageIndices, safeMatchPointer = safeMatchPointer,
                currentMatchedMessageId = currentMatchedMessageId, headerNotice = ui.headerNotice,
                headerNoticeRequiresSettings = ui.headerNoticeRequiresSettings, replyingToMessage = ui.replyingToMessage,
                pendingAttachment = ui.pendingAttachment, voiceSession = voiceSession,
                currentUserAvatarUrl = currentUserAvatarUrl, plaspamContacts = plaspamContacts,
                allConversations = allConversations, personalAutoReplyEnabled = personalAutoReplyEnabled,
                chatSearchFocusRequester = ui.chatSearchFocusRequester, composerFocusRequester = ui.composerFocusRequester,
                keyboardController = keyboardController, coroutineScope = coroutineScope, launchers = launchers,
                onBack = onBack, onHidePanels = { ui.attachmentPanelOpen = false; ui.emojiSheetOpen = false },
                onSetAttachmentPanelOpen = { ui.attachmentPanelOpen = it }, onSetEmojiSheetOpen = { ui.emojiSheetOpen = it },
                onClearSelection = { ui.selectedMessageIds = emptyList() },
                onToggleSelection = { msgId ->
                    ui.selectedMessageIds = if (msgId in ui.selectedMessageIds) ui.selectedMessageIds.filterNot { it == msgId } else ui.selectedMessageIds + msgId
                },
                onSetReplyingToMessage = { ui.replyingToMessage = it }, onSetPendingAttachment = { ui.pendingAttachment = it },
                onToggleFavoriteSelection = { ids ->
                    val (nowFav, updatedSet) = messagingViewModel.toggleFavoriteMessages(activeConvId, ids)
                    ui.favoriteMessageIds = updatedSet
                    nowFav
                },
                onToggleLockSelection = { ids ->
                    val (nowLocked, updatedSet) = messagingViewModel.toggleLockMessages(activeConvId, ids)
                    ui.lockedMessageIds = updatedSet
                    nowLocked
                },
                onToggleMessageReaction = { messageId, emoji ->
                    ui.messageReactions = messagingViewModel.toggleMessageReaction(activeConvId, messageId, emoji)
                },
                onApplyReactionToSelection = { ids, emoji ->
                    ui.messageReactions = messagingViewModel.applyReactionToMessages(activeConvId, ids, emoji)
                },
                onDeleteUnlockedMessages = { idsToDelete ->
                    if (idsToDelete.isNotEmpty()) {
                        messagingViewModel.markMessagesDeleted(activeConvId, idsToDelete)
                        ui.locallyDeletedMessageIds.addAll(idsToDelete)
                        ui.selectedMessageIds = emptyList()
                    }
                },
                onOpenForwardModal = { ui.showForwardContactsModal = true }, onOpenQrCodeScreen = { ui.showQrCodeScreen = true },
                onRequestOpenContactInfo = {
                    ui.contactCustomInfo = messagingViewModel.getContactCustomInfo(activeConvId)
                    ui.showContactInfoModal = true
                },
                onRequestOpenMuteModal = {
                    val (cfg, phone) = messagingViewModel.syncConversationMuteWithPhone(
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName,
                        defaultMuted = conversation?.isMuted == true
                    )
                    ui.muteConfig = cfg
                    ui.phoneNotifSyncState = phone
                    ui.showMuteNotificationsModal = true
                },
                onShowMenuChange = { ui.showMenu = it }, onOpenChatSearch = { ui.isChatSearchActive = true },
                onCloseChatSearch = { ui.closeChatSearch() }, onChatSearchQueryChange = { ui.chatSearchQuery = it },
                onActiveMatchPointerChange = { ui.activeMatchPointer = it },
                onShowChangeBgSheet = { ui.showChangeBgSheet = true },
                onShowClearAllMessagesDialog = { ui.showClearAllMessagesDialog = true },
                onShowDeleteConversationDialog = { ui.showDeleteConversationDialog = true },
                onShowNotice = { ui.headerNotice = it }, onDismissHeaderNotice = { ui.dismissHeaderNotice() },
                onOpenPersonalAutoReply = onOpenPersonalAutoReply, onRetryMessage = onRetryMessage,
                onOpenMedia = { url, type -> ui.viewingMediaType = type; ui.viewingMediaUrl = url },
                onOpenContactChat = onOpenContactChat, onSendRecordedVoiceNoteNow = sendRecordedVoiceNoteNow,
                onTriggerCameraCapture = triggerCameraCapture, onTriggerContactPick = triggerContactPick,
                onUnblockContact = { ui.contactCustomInfo = messagingViewModel.setContactBlocked(activeConvId, false) },
                onSendMessage = onSendMessage, onTypingChanged = onTypingChanged,
                messagingViewModel = messagingViewModel
            )
        }

        ChatDetailModalsHost(
            conversation = conversation, activeConvId = activeConvId, partnerDisplayName = partnerDisplayName,
            activeBgPreset = activeBgPreset, activeChatBgSpec = ui.activeChatBgSpec, chatBgDoodlesEnabled = ui.chatBgDoodlesEnabled,
            messages = messages, visibleMessages = visibleMessages, selectedMessages = selectedMessages,
            favoriteMessageIds = ui.favoriteMessageIds, lockedMessageIds = ui.lockedMessageIds,
            muteConfig = ui.muteConfig, phoneNotifSyncState = ui.phoneNotifSyncState,
            contactCustomInfo = ui.contactCustomInfo, plaspamContacts = plaspamContacts, allConversations = allConversations,
            showLocationDialog = ui.showLocationDialog, viewingMediaUrl = ui.viewingMediaUrl, viewingMediaType = ui.viewingMediaType,
            showInChatCameraOverlay = ui.showInChatCameraOverlay, pendingLabImageUri = ui.pendingLabImageUri,
            pendingLabVideoUri = ui.pendingLabVideoUri, showChangeBgSheet = ui.showChangeBgSheet,
            showForwardContactsModal = ui.showForwardContactsModal, showClearAllMessagesDialog = ui.showClearAllMessagesDialog,
            showMuteNotificationsModal = ui.showMuteNotificationsModal, showContactInfoModal = ui.showContactInfoModal,
            showDeleteConversationDialog = ui.showDeleteConversationDialog,
            onDismissLocationDialog = { ui.showLocationDialog = false },
            onDismissViewingMedia = { ui.viewingMediaUrl = null; ui.viewingMediaType = null },
            onDismissCameraOverlay = { ui.showInChatCameraOverlay = false },
            onSetPendingLabImageUri = { ui.pendingLabImageUri = it }, onSetPendingLabVideoUri = { ui.pendingLabVideoUri = it },
            onSetPendingAttachment = { ui.pendingAttachment = it }, onSetActiveChatBgSpec = { ui.activeChatBgSpec = it },
            onSetChatBgDoodlesEnabled = { ui.chatBgDoodlesEnabled = it }, onDismissChangeBgSheet = { ui.showChangeBgSheet = false },
            onOpenChangeBgSheet = { ui.showChangeBgSheet = true }, onDismissForwardModal = { ui.showForwardContactsModal = false },
            onClearSelection = { ui.selectedMessageIds = emptyList() }, replyingToMessage = ui.replyingToMessage,
            onClearReply = { ui.replyingToMessage = null }, onDismissClearAllMessagesDialog = { ui.showClearAllMessagesDialog = false },
            onRefreshAfterClearAll = { deleted -> ui.locallyDeletedMessageIds.clear(); ui.locallyDeletedMessageIds.addAll(deleted) },
            onDismissMuteModal = { ui.showMuteNotificationsModal = false },
            onOpenMuteModal = { cfg, phone -> ui.muteConfig = cfg; ui.phoneNotifSyncState = phone; ui.showMuteNotificationsModal = true },
            onUpdateMuteAndPhoneState = { cfg, phone -> ui.muteConfig = cfg; ui.phoneNotifSyncState = phone },
            onDismissContactInfoModal = { ui.showContactInfoModal = false }, onUpdateContactCustomInfo = { ui.contactCustomInfo = it },
            onOpenSearchInChat = { ui.showContactInfoModal = false; ui.isChatSearchActive = true },
            onOpenQrCodeScreen = { ui.showContactInfoModal = false; ui.showQrCodeScreen = true },
            onJumpToMessage = { targetId ->
                val idx = timelineSnapshot.listIndexForMessageId(targetId)
                if (idx >= 0) coroutineScope.launch { listState.animateScrollToItem(idx) }
            },
            onOpenClearMessagesFromInfo = { ui.showContactInfoModal = false; ui.showClearAllMessagesDialog = true },
            onOpenDeleteConversationFromInfo = { ui.showContactInfoModal = false; ui.showDeleteConversationDialog = true },
            onDismissDeleteConversationDialog = { ui.showDeleteConversationDialog = false },
            onOpenMediaViewer = { url, type -> ui.viewingMediaType = type; ui.viewingMediaUrl = url },
            onDeleteMediaItem = { targetUrl, targetMsgId ->
                if (targetMsgId.isNotBlank()) {
                    messagingViewModel.markMessageDeleted(activeConvId, targetMsgId)
                    ui.locallyDeletedMessageIds.add(targetMsgId)
                }
                if (targetUrl.isNotBlank()) ui.locallyDeletedMediaUrls.add(targetUrl)
            },
            onOpenCameraFromViewer = { ui.viewingMediaUrl = null; triggerCameraCapture() },
            onOpenContactPicker = { ui.viewingMediaUrl = null; triggerContactPick() },
            onShowNotice = { ui.headerNotice = it }, onSendMessage = onSendMessage, onScheduleMediaReplyAck = {},
            onAvatarClick = onAvatarClick, onOpenAuthorProfile = onOpenAuthorProfile,
            onForwardMessageToUsers = onForwardMessageToUsers, onDeleteConversation = onDeleteConversation, onBack = onBack,
            bgGalleryPickerLauncher = launchers.bgGalleryPickerLauncher,
            postNotificationPermissionLauncher = launchers.postNotificationPermissionLauncher,
            onFollowAuthor = onFollowAuthor, onSyncBlockUserToAccount = onSyncBlockUserToAccount, currentUserId = currentUserId,
            messagingViewModel = messagingViewModel
        )
    }
}
