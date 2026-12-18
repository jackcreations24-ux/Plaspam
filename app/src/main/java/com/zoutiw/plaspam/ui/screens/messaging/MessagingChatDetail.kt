package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatConversationQrScreen
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.extractCustomImageUriFromChatBackground
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalAppLanguage
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import kotlinx.coroutines.launch

sealed class PendingChatLaunchAction {
    data object Search : PendingChatLaunchAction()
    data object Mute : PendingChatLaunchAction()
    data object QrCode : PendingChatLaunchAction()
    data object ChangeBackground : PendingChatLaunchAction()
    data object ClearMessages : PendingChatLaunchAction()
    data class JumpToMessage(val messageId: String) : PendingChatLaunchAction()
    data class MediaViewer(val mediaUrl: String, val mediaType: String) : PendingChatLaunchAction()
}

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    val coroutineScope = rememberCoroutineScope()
    val activeConvId = conversation?.id ?: "global_chat_draft"
    val isPartnerOnline = conversation?.isOnline ?: conversation?.participant?.isOnline ?: false
    val isPartnerTyping = conversation?.isTyping ?: false

    var showInChatCameraOverlay by remember { mutableStateOf(false) }
    var showMenu by remember { mutableStateOf(false) }
    var showChangeBgSheet by remember { mutableStateOf(false) }
    var isChatSearchActive by remember(activeConvId) { mutableStateOf(false) }
    var chatSearchQuery by remember(activeConvId) { mutableStateOf("") }
    var activeMatchPointer by remember(activeConvId) { mutableStateOf(0) }
    val chatSearchFocusRequester = remember { FocusRequester() }
    val composerFocusRequester = remember { FocusRequester() }
    var activeChatBgSpec by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getChatBackground(context, activeConvId))
    }
    var chatBgDoodlesEnabled by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getChatBackgroundDoodlesEnabled(context, activeConvId))
    }
    var selectedMessageIds by remember(activeConvId) { mutableStateOf<List<String>>(emptyList()) }
    var replyingToMessage by remember(activeConvId) { mutableStateOf<Message?>(null) }
    var showForwardContactsModal by remember(activeConvId) { mutableStateOf(false) }
    var showQrCodeScreen by remember(activeConvId) { mutableStateOf(false) }
    var showClearAllMessagesDialog by remember(activeConvId) { mutableStateOf(false) }
    var showMuteNotificationsModal by remember(activeConvId) { mutableStateOf(false) }
    var showContactInfoModal by remember(activeConvId) { mutableStateOf(false) }
    var showDeleteConversationDialog by remember(activeConvId) { mutableStateOf(false) }
    var contactCustomInfo by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getContactCustomInfo(context, activeConvId))
    }
    val partnerDisplayName = contactCustomInfo.effectiveDisplayName(
        conversation?.participant?.name ?: "Kontak Plaspam"
    )
    var muteConfig by remember(activeConvId) {
        mutableStateOf(
            ChatDraftLocalStore.getConversationMuteConfig(
                context = context,
                conversationId = activeConvId,
                defaultMuted = conversation?.isMuted == true
            )
        )
    }
    var phoneNotifSyncState by remember(activeConvId, muteConfig) {
        mutableStateOf(
            ChatDraftLocalStore.getPhoneNotificationSyncState(
                context = context,
                conversationId = activeConvId,
                conversationTitle = partnerDisplayName,
                defaultMuted = conversation?.isMuted == true
            )
        )
    }
    var headerNotice by remember { mutableStateOf<String?>(null) }
    var headerNoticeRequiresSettings by remember { mutableStateOf(false) }
    var hasPromptedAudioPerm by remember { mutableStateOf(false) }
    var hasPromptedLocationPerm by remember { mutableStateOf(false) }
    var favoriteMessageIds by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getFavoriteMessageIds(context, activeConvId))
    }
    var lockedMessageIds by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getLockedMessageIds(context, activeConvId))
    }
    var messageReactions by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getMessageReactions(context, activeConvId))
    }
    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }
    var viewingMediaUrl by remember { mutableStateOf<String?>(null) }
    var viewingMediaType by remember { mutableStateOf<String?>(null) }
    var showLocationDialog by remember { mutableStateOf(false) }
    var showContactsScreen by remember { mutableStateOf(false) }
    var pendingLabImageUri by remember(initialLabImageUri) { mutableStateOf<Uri?>(initialLabImageUri) }
    var pendingLabVideoUri by remember { mutableStateOf<Uri?>(null) }
    var pendingAttachment by remember(initialPendingAttachment) {
        mutableStateOf<PendingChatAttachment?>(initialPendingAttachment)
    }
    val voiceSession = remember { ChatVoiceRecorderSession(context) }

    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        attachmentPanelOpen = false
        emojiSheetOpen = false
        showInChatCameraOverlay = true
    }
    val triggerContactPick: () -> Unit = { showContactsScreen = true }

    ChatDetailLifecycleAndVoiceEffects(
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        conversation = conversation,
        headerNotice = headerNotice,
        voiceSession = voiceSession,
        onMarkRead = onMarkRead,
        onUpdateMuteAndPhoneState = { cfg, phone ->
            muteConfig = cfg
            phoneNotifSyncState = phone
        },
        onClearHeaderNotice = {
            headerNotice = null
            headerNoticeRequiresSettings = false
        }
    )

    val launchers = rememberChatDetailMediaLaunchers(
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        conversation = conversation,
        voiceSession = voiceSession,
        hasPromptedAudioPerm = hasPromptedAudioPerm,
        hasPromptedLocationPerm = hasPromptedLocationPerm,
        onSetHasPromptedAudioPerm = { hasPromptedAudioPerm = it },
        onSetHasPromptedLocationPerm = { hasPromptedLocationPerm = it },
        onUpdateMuteAndPhoneState = { cfg, phone ->
            muteConfig = cfg
            phoneNotifSyncState = phone
        },
        onSetHeaderNotice = { msg, reqSettings ->
            headerNotice = msg
            headerNoticeRequiresSettings = reqSettings
        },
        onSetPendingAttachment = { pendingAttachment = it },
        onSetPendingLabImageUri = { pendingLabImageUri = it },
        onSetPendingLabVideoUri = { pendingLabVideoUri = it },
        onSetActiveChatBgSpec = { activeChatBgSpec = it },
        onOpenLocationDialog = { showLocationDialog = true }
    )

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = false)
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        val rawVoiceText = "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag"
        val finalVoicePayload = encodeSyncedReplyPayload(
            replyTarget = replyingToMessage,
            partnerDisplayName = partnerDisplayName,
            rawBodyText = rawVoiceText
        )
        onSendMessage(finalVoicePayload, recorded.audioUriString, "AUDIO", true)
        if (replyingToMessage != null) replyingToMessage = null
    }

    val locallyDeletedMessageIds = remember(activeConvId) {
        val persisted = ChatDraftLocalStore.getDeletedMessageIds(context, activeConvId)
        mutableStateListOf(*persisted.toTypedArray())
    }
    val locallyDeletedMediaUrls = remember { mutableStateListOf<String>() }
    val visibleMessages = remember(
        messages, messages.size, messages.lastOrNull()?.id,
        locallyDeletedMessageIds.size, locallyDeletedMediaUrls.size
    ) {
        messages.filter { msg ->
            msg.id !in locallyDeletedMessageIds &&
                (msg.mediaUrl == null || msg.mediaUrl !in locallyDeletedMediaUrls)
        }
    }
    val appLanguage = LocalAppLanguage.current
    val dayChangeTick = rememberChatDayChangeTick()
    val timelineSnapshot = remember(visibleMessages, appLanguage, dayChangeTick) {
        ChatDateTimelineFormatter.buildTimelineSnapshot(
            messages = visibleMessages,
            language = appLanguage
        )
    }
    val selectedMessages = remember(visibleMessages, selectedMessageIds) {
        val byId = visibleMessages.associateBy { it.id }
        selectedMessageIds.mapNotNull { byId[it] }
    }
    val matchedMessageIndices = remember(visibleMessages, chatSearchQuery) {
        val q = chatSearchQuery.trim()
        if (q.isEmpty()) emptyList()
        else visibleMessages.mapIndexedNotNull { index, msg ->
            if (extractSearchableMessageText(msg).contains(q, ignoreCase = true)) index else null
        }
    }
    val safeMatchPointer = if (matchedMessageIndices.isEmpty()) 0 else activeMatchPointer.coerceIn(0, matchedMessageIndices.lastIndex)
    val currentMatchedVisibleIdx = matchedMessageIndices.getOrNull(safeMatchPointer)
    val currentMatchedListIndex = currentMatchedVisibleIdx
        ?.let { timelineSnapshot.listIndexForVisibleMessageIndex(it).takeIf { idx -> idx >= 0 } }
    val currentMatchedMessageId = currentMatchedVisibleIdx?.let { visibleMessages.getOrNull(it)?.id }

    ChatDetailBackHandlerAndScrollEffects(
        conversation = conversation,
        messages = messages,
        visibleMessages = visibleMessages,
        timelineItemCount = timelineSnapshot.items.size,
        isPartnerTyping = isPartnerTyping,
        listState = listState,
        chatSearchFocusRequester = chatSearchFocusRequester,
        isChatSearchActive = isChatSearchActive,
        chatSearchQuery = chatSearchQuery,
        matchedMessageCount = matchedMessageIndices.size,
        currentMatchedListIndex = currentMatchedListIndex,
        showQrCodeScreen = showQrCodeScreen,
        showForwardContactsModal = showForwardContactsModal,
        showClearAllMessagesDialog = showClearAllMessagesDialog,
        showMuteNotificationsModal = showMuteNotificationsModal,
        showContactInfoModal = showContactInfoModal,
        showDeleteConversationDialog = showDeleteConversationDialog,
        selectedMessageIds = selectedMessageIds,
        replyingToMessage = replyingToMessage,
        pendingLabVideoUri = pendingLabVideoUri,
        voiceSession = voiceSession,
        viewingMediaUrl = viewingMediaUrl,
        showChangeBgSheet = showChangeBgSheet,
        attachmentPanelOpen = attachmentPanelOpen,
        emojiSheetOpen = emojiSheetOpen,
        showMenu = showMenu,
        showLocationDialog = showLocationDialog,
        showContactsScreen = showContactsScreen,
        onMarkRead = onMarkRead,
        onUpdateActiveMatchPointer = { activeMatchPointer = it },
        onCloseQrCode = { showQrCodeScreen = false },
        onCloseForwardModal = { showForwardContactsModal = false },
        onCloseClearAllDialog = { showClearAllMessagesDialog = false },
        onCloseMuteModal = { showMuteNotificationsModal = false },
        onCloseContactInfoModal = { showContactInfoModal = false },
        onCloseDeleteConvDialog = { showDeleteConversationDialog = false },
        onClearSelection = { selectedMessageIds = emptyList() },
        onClearPendingLabVideo = { pendingLabVideoUri = null },
        onClearViewingMedia = { viewingMediaUrl = null },
        onCloseChangeBgSheet = { showChangeBgSheet = false },
        onCloseMenu = { showMenu = false },
        onCloseChatSearch = {
            isChatSearchActive = false
            chatSearchQuery = ""
            activeMatchPointer = 0
        },
        onCloseLocationDialog = { showLocationDialog = false },
        onCloseContactsScreen = { showContactsScreen = false },
        onCloseAttachmentPanel = { attachmentPanelOpen = false },
        onCloseEmojiSheet = { emojiSheetOpen = false },
        onClearReply = { replyingToMessage = null }
    )

    ChatDetailPendingActionEffect(
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        conversation = conversation,
        visibleMessages = visibleMessages,
        timelineSnapshot = timelineSnapshot,
        listState = listState,
        pendingLaunchAction = pendingLaunchAction,
        onConsumePendingLaunchAction = onConsumePendingLaunchAction,
        onOpenSearch = {
            headerNotice = null
            attachmentPanelOpen = false
            emojiSheetOpen = false
            isChatSearchActive = true
        },
        onOpenMute = { cfg, phone ->
            muteConfig = cfg
            phoneNotifSyncState = phone
            showMuteNotificationsModal = true
        },
        onOpenQrCode = { showQrCodeScreen = true },
        onOpenChangeBackground = {
            attachmentPanelOpen = false
            emojiSheetOpen = false
            showChangeBgSheet = true
        },
        onOpenClearMessages = { showClearAllMessagesDialog = true },
        onOpenMediaViewer = { url, type ->
            viewingMediaType = type
            viewingMediaUrl = url
        }
    )

    val isDarkTheme = LocalIsDarkTheme.current
    val activeBgPreset = remember(activeChatBgSpec, isDarkTheme) {
        resolveChatBackgroundPreset(activeChatBgSpec, isDarkTheme = isDarkTheme)
    }
    val customBgImageUri = remember(activeChatBgSpec) {
        extractCustomImageUriFromChatBackground(activeChatBgSpec)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (showQrCodeScreen) {
            ChatConversationQrScreen(
                conversation = conversation,
                bgPreset = activeBgPreset,
                onBack = { showQrCodeScreen = false },
                onShareQrDetailsToChat = { qrSummaryText -> onSendMessage(qrSummaryText, null, null, true) },
                modifier = Modifier.fillMaxSize()
            )
        } else if (showContactsScreen) {
            ContactsListScreen(
                contacts = plaspamContacts,
                onBack = { showContactsScreen = false },
                isShareMode = true,
                onSelectContact = { user ->
                    showContactsScreen = false
                    val contactPhone = Regex("\\+?[0-9][0-9\\s-]{6,}").find(user.bio)?.value?.trim().orEmpty()
                    pendingAttachment = PendingChatAttachment.Contact(user.name, contactPhone, user.avatarUrl)
                },
                onSelectPhoneContact = { phoneContact ->
                    showContactsScreen = false
                    pendingAttachment = PendingChatAttachment.Contact(phoneContact.name, phoneContact.phoneNumber, null)
                },
                onOpenAddContact = {},
                onOpenGroupSelect = {},
                onAvatarClick = onAvatarClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            val onDeleteUnlockedMessages: (List<String>) -> Unit = { idsToDelete ->
                if (idsToDelete.isNotEmpty()) {
                    ChatDraftLocalStore.markMessagesDeleted(context, activeConvId, idsToDelete)
                    locallyDeletedMessageIds.addAll(idsToDelete)
                    selectedMessageIds = emptyList()
                }
            }
            val onUnblockContact: () -> Unit = {
                ChatDraftLocalStore.setContactBlocked(context, activeConvId, false)
                contactCustomInfo = contactCustomInfo.copy(isBlocked = false)
            }
            val toggleSelection: (String) -> Unit = { msgId ->
                selectedMessageIds = if (msgId in selectedMessageIds) selectedMessageIds.filterNot { it == msgId } else selectedMessageIds + msgId
            }
            ChatDetailConversationBody(
                conversation = conversation, activeConvId = activeConvId, partnerDisplayName = partnerDisplayName,
                isPartnerOnline = isPartnerOnline, isPartnerTyping = isPartnerTyping, activeBgPreset = activeBgPreset,
                customBgImageUri = customBgImageUri, chatBgDoodlesEnabled = chatBgDoodlesEnabled, listState = listState,
                visibleMessages = visibleMessages, timelineSnapshot = timelineSnapshot, selectedMessages = selectedMessages, selectedMessageIds = selectedMessageIds,
                favoriteMessageIds = favoriteMessageIds, lockedMessageIds = lockedMessageIds, messageReactions = messageReactions,
                muteConfig = muteConfig, phoneNotifSyncState = phoneNotifSyncState, contactCustomInfo = contactCustomInfo,
                attachmentPanelOpen = attachmentPanelOpen, emojiSheetOpen = emojiSheetOpen, showMenu = showMenu,
                showInChatCameraOverlay = showInChatCameraOverlay, isChatSearchActive = isChatSearchActive,
                chatSearchQuery = chatSearchQuery, matchedMessageIndices = matchedMessageIndices, safeMatchPointer = safeMatchPointer,
                currentMatchedMessageId = currentMatchedMessageId, headerNotice = headerNotice,
                headerNoticeRequiresSettings = headerNoticeRequiresSettings, replyingToMessage = replyingToMessage,
                pendingAttachment = pendingAttachment, voiceSession = voiceSession, currentUserAvatarUrl = currentUserAvatarUrl,
                plaspamContacts = plaspamContacts, allConversations = allConversations, personalAutoReplyEnabled = personalAutoReplyEnabled,
                chatSearchFocusRequester = chatSearchFocusRequester, composerFocusRequester = composerFocusRequester,
                keyboardController = keyboardController, coroutineScope = coroutineScope, launchers = launchers,
                onBack = onBack, onHidePanels = { attachmentPanelOpen = false; emojiSheetOpen = false },
                onSetAttachmentPanelOpen = { attachmentPanelOpen = it }, onSetEmojiSheetOpen = { emojiSheetOpen = it },
                onClearSelection = { selectedMessageIds = emptyList() }, onToggleSelection = toggleSelection,
                onSetReplyingToMessage = { replyingToMessage = it }, onSetPendingAttachment = { pendingAttachment = it },
                onUpdateFavoriteIds = { favoriteMessageIds = it }, onUpdateLockedIds = { lockedMessageIds = it },
                onUpdateMessageReactions = { messageReactions = it }, onDeleteUnlockedMessages = onDeleteUnlockedMessages,
                onOpenForwardModal = { showForwardContactsModal = true }, onOpenQrCodeScreen = { showQrCodeScreen = true },
                onOpenContactInfo = { updated -> contactCustomInfo = updated; showContactInfoModal = true },
                onOpenMuteModal = { cfg, phone -> muteConfig = cfg; phoneNotifSyncState = phone; showMuteNotificationsModal = true },
                onShowMenuChange = { showMenu = it }, onOpenChatSearch = { isChatSearchActive = true },
                onCloseChatSearch = { isChatSearchActive = false; chatSearchQuery = ""; activeMatchPointer = 0 },
                onChatSearchQueryChange = { chatSearchQuery = it }, onActiveMatchPointerChange = { activeMatchPointer = it },
                onShowChangeBgSheet = { showChangeBgSheet = true }, onShowClearAllMessagesDialog = { showClearAllMessagesDialog = true },
                onShowDeleteConversationDialog = { showDeleteConversationDialog = true }, onShowNotice = { headerNotice = it },
                onDismissHeaderNotice = { headerNotice = null; headerNoticeRequiresSettings = false },
                onOpenPersonalAutoReply = onOpenPersonalAutoReply, onRetryMessage = onRetryMessage,
                onOpenMedia = { url, type -> viewingMediaType = type; viewingMediaUrl = url },
                onOpenContactChat = onOpenContactChat, onSendRecordedVoiceNoteNow = sendRecordedVoiceNoteNow,
                onTriggerCameraCapture = triggerCameraCapture, onTriggerContactPick = triggerContactPick,
                onUnblockContact = onUnblockContact, onSendMessage = onSendMessage, onTypingChanged = onTypingChanged
            )
        }

        ChatDetailModalsHost(
            conversation = conversation, activeConvId = activeConvId, partnerDisplayName = partnerDisplayName,
            activeBgPreset = activeBgPreset, activeChatBgSpec = activeChatBgSpec, chatBgDoodlesEnabled = chatBgDoodlesEnabled,
            messages = messages, visibleMessages = visibleMessages, selectedMessages = selectedMessages,
            favoriteMessageIds = favoriteMessageIds, lockedMessageIds = lockedMessageIds, muteConfig = muteConfig,
            phoneNotifSyncState = phoneNotifSyncState, contactCustomInfo = contactCustomInfo, plaspamContacts = plaspamContacts,
            allConversations = allConversations, showLocationDialog = showLocationDialog, viewingMediaUrl = viewingMediaUrl,
            viewingMediaType = viewingMediaType, showInChatCameraOverlay = showInChatCameraOverlay,
            pendingLabImageUri = pendingLabImageUri, pendingLabVideoUri = pendingLabVideoUri, showChangeBgSheet = showChangeBgSheet,
            showForwardContactsModal = showForwardContactsModal, showClearAllMessagesDialog = showClearAllMessagesDialog,
            showMuteNotificationsModal = showMuteNotificationsModal, showContactInfoModal = showContactInfoModal,
            showDeleteConversationDialog = showDeleteConversationDialog, onDismissLocationDialog = { showLocationDialog = false },
            onDismissViewingMedia = { viewingMediaUrl = null; viewingMediaType = null },
            onDismissCameraOverlay = { showInChatCameraOverlay = false },
            onSetPendingLabImageUri = { pendingLabImageUri = it }, onSetPendingLabVideoUri = { pendingLabVideoUri = it },
            onSetPendingAttachment = { pendingAttachment = it }, onSetActiveChatBgSpec = { activeChatBgSpec = it },
            onSetChatBgDoodlesEnabled = { chatBgDoodlesEnabled = it }, onDismissChangeBgSheet = { showChangeBgSheet = false },
            onOpenChangeBgSheet = { showChangeBgSheet = true }, onDismissForwardModal = { showForwardContactsModal = false },
            onClearSelection = { selectedMessageIds = emptyList() }, replyingToMessage = replyingToMessage,
            onClearReply = { replyingToMessage = null }, onDismissClearAllMessagesDialog = { showClearAllMessagesDialog = false },
            onRefreshAfterClearAll = { deleted -> locallyDeletedMessageIds.clear(); locallyDeletedMessageIds.addAll(deleted) },
            onDismissMuteModal = { showMuteNotificationsModal = false },
            onOpenMuteModal = { cfg, phone -> muteConfig = cfg; phoneNotifSyncState = phone; showMuteNotificationsModal = true },
            onUpdateMuteAndPhoneState = { cfg, phone -> muteConfig = cfg; phoneNotifSyncState = phone },
            onDismissContactInfoModal = { showContactInfoModal = false }, onUpdateContactCustomInfo = { contactCustomInfo = it },
            onOpenSearchInChat = { showContactInfoModal = false; isChatSearchActive = true },
            onOpenQrCodeScreen = { showContactInfoModal = false; showQrCodeScreen = true },
            onJumpToMessage = { targetId ->
                val idx = timelineSnapshot.listIndexForMessageId(targetId)
                if (idx >= 0) coroutineScope.launch { listState.animateScrollToItem(idx) }
            },
            onOpenClearMessagesFromInfo = { showContactInfoModal = false; showClearAllMessagesDialog = true },
            onOpenDeleteConversationFromInfo = { showContactInfoModal = false; showDeleteConversationDialog = true },
            onDismissDeleteConversationDialog = { showDeleteConversationDialog = false },
            onOpenMediaViewer = { url, type -> viewingMediaType = type; viewingMediaUrl = url },
            onDeleteMediaItem = { targetUrl, targetMsgId ->
                if (targetMsgId.isNotBlank()) {
                    ChatDraftLocalStore.markMessageDeleted(context, activeConvId, targetMsgId)
                    locallyDeletedMessageIds.add(targetMsgId)
                }
                if (targetUrl.isNotBlank()) locallyDeletedMediaUrls.add(targetUrl)
            },
            onOpenCameraFromViewer = { viewingMediaUrl = null; triggerCameraCapture() },
            onOpenContactPicker = { viewingMediaUrl = null; triggerContactPick() },
            onShowNotice = { headerNotice = it }, onSendMessage = onSendMessage, onScheduleMediaReplyAck = {},
            onAvatarClick = onAvatarClick, onOpenAuthorProfile = onOpenAuthorProfile,
            onForwardMessageToUsers = onForwardMessageToUsers, onDeleteConversation = onDeleteConversation, onBack = onBack,
            bgGalleryPickerLauncher = launchers.bgGalleryPickerLauncher,
            postNotificationPermissionLauncher = launchers.postNotificationPermissionLauncher,
            onFollowAuthor = onFollowAuthor, onSyncBlockUserToAccount = onSyncBlockUserToAccount, currentUserId = currentUserId
        )
    }
}
