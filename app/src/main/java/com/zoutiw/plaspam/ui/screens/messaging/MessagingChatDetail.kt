package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatConversationQrScreen
import com.zoutiw.plaspam.ui.components.ChatQuickReactionPopupBar
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.extractCustomImageUriFromChatBackground
import com.zoutiw.plaspam.ui.components.formatFileSize
import com.zoutiw.plaspam.ui.components.getDocumentMetadata
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.abs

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
    onTogglePartnerOnline: ((Boolean) -> Unit)? = null,
    onSimulatePartnerRead: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val listState = rememberLazyListState()
    val keyboardController = LocalSoftwareKeyboardController.current
    var showInChatCameraOverlay by remember { mutableStateOf(false) }
    val activeConvId = conversation?.id ?: "global_chat_draft"

    var partnerOnlineOverride by remember(activeConvId) {
        mutableStateOf<Boolean?>(null)
    }
    val isPartnerOnline = partnerOnlineOverride ?: ChatDraftLocalStore.getConversationOnlineStatus(
        context = context,
        conversationId = activeConvId,
        defaultOnline = conversation?.isOnline ?: false
    )

    var showMenu by remember { mutableStateOf(false) }
    var showChangeBgSheet by remember { mutableStateOf(false) }
    var isChatSearchActive by remember(activeConvId) { mutableStateOf(false) }
    var chatSearchQuery by remember(activeConvId) { mutableStateOf("") }
    var activeMatchPointer by remember(activeConvId) { mutableStateOf(0) }
    val chatSearchFocusRequester = remember { FocusRequester() }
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
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, activeConvId, partnerDisplayName) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    defaultMuted = conversation?.isMuted == true
                )
                muteConfig = syncedCfg
                phoneNotifSyncState = syncedPhone
                if (RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO) &&
                    headerNotice?.contains("mikwo", ignoreCase = true) == true
                ) {
                    headerNotice = null
                    headerNoticeRequiresSettings = false
                }
                if (RuntimePermissionUtils.hasPermission(context, Manifest.permission.ACCESS_COARSE_LOCATION) &&
                    headerNotice?.contains("lokalizasyon", ignoreCase = true) == true
                ) {
                    headerNotice = null
                    headerNoticeRequiresSettings = false
                }
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
        }
    }
    val postNotificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = activeConvId,
            conversationTitle = partnerDisplayName,
            defaultMuted = conversation?.isMuted == true
        )
        muteConfig = syncedCfg
        phoneNotifSyncState = syncedPhone
        headerNoticeRequiresSettings = false
        headerNotice = if (granted) {
            "🔔 Notifikasyon ak son re-aktive • Senkronize ak paramèt telefòn ou"
        } else {
            "🔕 Son konvèsasyon an louvri, men otorizasyon notifikasyon sistèm lan refize."
        }
    }
    var favoriteMessageIds by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getFavoriteMessageIds(context, activeConvId))
    }
    var lockedMessageIds by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getLockedMessageIds(context, activeConvId))
    }
    var messageReactions by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getMessageReactions(context, activeConvId))
    }
    var isPartnerTyping by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    var attachmentPanelOpen by remember { mutableStateOf(false) }
    var emojiSheetOpen by remember { mutableStateOf(false) }

    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        attachmentPanelOpen = false
        emojiSheetOpen = false
        showInChatCameraOverlay = true
    }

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

    LaunchedEffect(activeConvId) {
        if (!voiceSession.isActive && voiceSession.phase == VoiceRecorderPhase.IDLE) {
            val savedVoiceDraft = ChatDraftLocalStore.getVoiceDraft(context, activeConvId)
            if (savedVoiceDraft != null) {
                voiceSession.restoreFromDraft(savedVoiceDraft)
            }
        }
    }

    LaunchedEffect(voiceSession.phase, activeConvId) {
        if (voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
            val draft = voiceSession.buildVoiceDraftData()
            if (draft != null) {
                ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
            }
        }
    }

    DisposableEffect(activeConvId) {
        onDispose {
            if (voiceSession.isActive || voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED) {
                val draft = voiceSession.buildVoiceDraftData()
                if (draft != null) {
                    ChatDraftLocalStore.saveVoiceDraft(context, activeConvId, draft)
                }
            }
            voiceSession.releaseAll()
        }
    }

    LaunchedEffect(voiceSession.phase) {
        var tick = 0
        while (
            voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
            voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
        ) {
            delay(75L)
            tick++
            voiceSession.tickRecordingStep(75L, tick)
        }
    }

    LaunchedEffect(voiceSession.isPreviewPlaying) {
        while (voiceSession.isPreviewPlaying) {
            delay(80L)
            voiceSession.updatePreviewProgressTick()
        }
    }

    val recordAudioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            headerNotice = null
            headerNoticeRequiresSettings = false
            if (voiceSession.isActive) {
                voiceSession.startHardwareMicCaptureIfPermitted()
            } else {
                voiceSession.startRecording(initialLocked = true)
            }
        } else {
            if (voiceSession.isActive) {
                voiceSession.cancelRecording()
            }
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.RECORD_AUDIO,
                hasPromptedBefore = hasPromptedAudioPerm
            )
            hasPromptedAudioPerm = true
            headerNoticeRequiresSettings = permanentlyDenied
            headerNotice = if (permanentlyDenied) {
                "Otorizasyon mikwo bloke. Ouvè Paramèt pou aktive nòt vwa."
            } else {
                "Otorizasyon mikwo refize. Ou dwe aksepte l pou anrejistre nòt vwa."
            }
        }
    }

    val sendRecordedVoiceNoteNow: () -> Unit = {
        val recorded = voiceSession.finishAndBuildResult()
        ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = false)
        val viewOnceTag = if (recorded.isViewOnce) " [1_FWA]" else ""
        onSendMessage(
            "🎤 Nòt vwa (${recorded.formattedDuration})$viewOnceTag",
            recorded.audioUriString,
            "AUDIO",
            true
        )
        coroutineScope.launch {
            delay(1000)
            isPartnerTyping = true
            delay(2500)
            isPartnerTyping = false
            onSendMessage("Mwen tande nòt vwa a byen! M ap reponn ou touswit.", null, null, false)
        }
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, mime) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            pendingAttachment = PendingChatAttachment.Document(
                uri = uri,
                name = name,
                formattedSize = formattedSize,
                mimeType = mime
            )
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            pendingLabImageUri = uri
        }
    }

    val videoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            pendingLabVideoUri = uri
        }
    }

    val bgGalleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val savedSpec = ChatDraftLocalStore.persistGalleryImageAsChatBackground(
                context = context,
                conversationId = activeConvId,
                sourceUri = uri
            )
            activeChatBgSpec = savedSpec
            headerNotice = "Background foto galri a aplike avèk siksè!"
        }
    }

    val audioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val (name, size, _) = getDocumentMetadata(context, uri)
            val formattedSize = formatFileSize(size)
            pendingAttachment = PendingChatAttachment.Audio(
                uri = uri,
                name = name,
                formattedSize = formattedSize
            )
        }
    }

    val triggerContactPick: () -> Unit = {
        showContactsScreen = true
    }

    val locationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            headerNotice = null
            headerNoticeRequiresSettings = false
            showLocationDialog = true
        } else {
            val permanentlyDenied = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context = context,
                permission = Manifest.permission.ACCESS_COARSE_LOCATION,
                hasPromptedBefore = hasPromptedLocationPerm
            )
            hasPromptedLocationPerm = true
            headerNoticeRequiresSettings = permanentlyDenied
            headerNotice = if (permanentlyDenied) {
                "Otorizasyon lokalizasyon bloke. Ouvè Paramèt pou pataje kote w ye."
            } else {
                "Otorizasyon lokalizasyon refize. Ou dwe aksepte l pou pataje pozisyon ou."
            }
        }
    }

    val triggerLocationShare: () -> Unit = {
        val hasCoarse = RuntimePermissionUtils.hasPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )

        if (hasCoarse) {
            headerNoticeRequiresSettings = false
            showLocationDialog = true
        } else if (RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context, Manifest.permission.ACCESS_COARSE_LOCATION, hasPromptedLocationPerm
            )
        ) {
            RuntimePermissionUtils.openAppPermissionSettings(context)
        } else {
            hasPromptedLocationPerm = true
            try {
                locationPermissionLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
            } catch (_: Exception) {
                headerNoticeRequiresSettings = false
                headerNotice = "Otorizasyon lokalizasyon nesesè pou pataje pozisyon ou."
            }
        }
    }

    LaunchedEffect(conversation?.id, isPartnerTyping) {
        onMarkRead()
    }

    LaunchedEffect(messages.size, isPartnerTyping) {
        if (messages.isNotEmpty() && (!isChatSearchActive || chatSearchQuery.isBlank())) {
            listState.animateScrollToItem(if (isPartnerTyping) messages.size else messages.size - 1)
        }
    }

    BackHandler(
        enabled = showQrCodeScreen ||
            showForwardContactsModal ||
            showClearAllMessagesDialog ||
            showMuteNotificationsModal ||
            showContactInfoModal ||
            showDeleteConversationDialog ||
            selectedMessageIds.isNotEmpty() ||
            replyingToMessage != null ||
            pendingLabVideoUri != null ||
            voiceSession.phase != VoiceRecorderPhase.IDLE ||
            viewingMediaUrl != null ||
            showChangeBgSheet ||
            isChatSearchActive ||
            attachmentPanelOpen ||
            emojiSheetOpen ||
            showMenu ||
            showLocationDialog ||
            showContactsScreen
    ) {
        if (showQrCodeScreen) showQrCodeScreen = false
        else if (showForwardContactsModal) showForwardContactsModal = false
        else if (showClearAllMessagesDialog) showClearAllMessagesDialog = false
        else if (showMuteNotificationsModal) showMuteNotificationsModal = false
        else if (showContactInfoModal) showContactInfoModal = false
        else if (showDeleteConversationDialog) showDeleteConversationDialog = false
        else if (selectedMessageIds.isNotEmpty()) selectedMessageIds = emptyList()
        else if (pendingLabVideoUri != null) pendingLabVideoUri = null
        else if (voiceSession.phase != VoiceRecorderPhase.IDLE) voiceSession.cancelRecording()
        else if (viewingMediaUrl != null) viewingMediaUrl = null
        else if (showChangeBgSheet) showChangeBgSheet = false
        else if (showMenu) showMenu = false
        else if (isChatSearchActive) {
            isChatSearchActive = false
            chatSearchQuery = ""
            activeMatchPointer = 0
        }
        else if (showLocationDialog) showLocationDialog = false
        else if (showContactsScreen) showContactsScreen = false
        else if (attachmentPanelOpen) attachmentPanelOpen = false
        else if (emojiSheetOpen) emojiSheetOpen = false
        else if (replyingToMessage != null) replyingToMessage = null
    }

    val locallyDeletedMessageIds = remember(activeConvId) {
        val persisted = ChatDraftLocalStore.getDeletedMessageIds(context, activeConvId)
        mutableStateListOf(*persisted.toTypedArray())
    }
    val locallyDeletedMediaUrls = remember { mutableStateListOf<String>() }
    val visibleMessages = remember(messages, locallyDeletedMessageIds.size, locallyDeletedMediaUrls.size) {
        messages.filter { msg ->
            msg.id !in locallyDeletedMessageIds &&
                (msg.mediaUrl == null || msg.mediaUrl !in locallyDeletedMediaUrls)
        }
    }
    val selectedMessages = remember(visibleMessages, selectedMessageIds) {
        val byId = visibleMessages.associateBy { it.id }
        selectedMessageIds.mapNotNull { byId[it] }
    }

    val matchedMessageIndices = remember(visibleMessages, chatSearchQuery) {
        val q = chatSearchQuery.trim()
        if (q.isEmpty()) {
            emptyList()
        } else {
            visibleMessages.mapIndexedNotNull { index, msg ->
                if (extractSearchableMessageText(msg).contains(q, ignoreCase = true)) index else null
            }
        }
    }

    LaunchedEffect(chatSearchQuery, matchedMessageIndices.size) {
        activeMatchPointer = (matchedMessageIndices.size - 1).coerceAtLeast(0)
    }

    val safeMatchPointer = if (matchedMessageIndices.isEmpty()) {
        0
    } else {
        activeMatchPointer.coerceIn(0, matchedMessageIndices.lastIndex)
    }
    val currentMatchedListIndex = matchedMessageIndices.getOrNull(safeMatchPointer)
    val currentMatchedMessageId = currentMatchedListIndex?.let { visibleMessages.getOrNull(it)?.id }

    LaunchedEffect(isChatSearchActive) {
        if (isChatSearchActive) {
            delay(80)
            try {
                chatSearchFocusRequester.requestFocus()
            } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isChatSearchActive, chatSearchQuery, currentMatchedListIndex) {
        if (isChatSearchActive && chatSearchQuery.isNotBlank() && currentMatchedListIndex != null) {
            listState.animateScrollToItem(currentMatchedListIndex)
        }
    }

    LaunchedEffect(visibleMessages.size) {
        if (visibleMessages.isNotEmpty() && (!isChatSearchActive || chatSearchQuery.isBlank())) {
            listState.animateScrollToItem(visibleMessages.size - 1)
        }
    }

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
                onShareQrDetailsToChat = { qrSummaryText ->
                    onSendMessage(qrSummaryText, null, null, true)
                },
                modifier = Modifier.fillMaxSize()
            )
        } else if (showContactsScreen) {
            ContactsListScreen(
                contacts = plaspamContacts,
                onBack = { showContactsScreen = false },
                isShareMode = true,
                onSelectContact = { user ->
                    showContactsScreen = false
                    val contactPhone = Regex("\\+?[0-9][0-9\\s-]{6,}")
                        .find(user.bio)
                        ?.value
                        ?.trim()
                        .orEmpty()
                    pendingAttachment = PendingChatAttachment.Contact(
                        name = user.name,
                        phone = contactPhone,
                        avatarUrl = user.avatarUrl
                    )
                },
                onSelectPhoneContact = { phoneContact ->
                    showContactsScreen = false
                    pendingAttachment = PendingChatAttachment.Contact(
                        name = phoneContact.name,
                        phone = phoneContact.phoneNumber,
                        avatarUrl = null
                    )
                },
                onOpenAddContact = {},
                onOpenGroupSelect = {},
                onAvatarClick = onAvatarClick,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .background(PlaspamGlassTokens.PrimaryBackground)
                    .imePadding()
            ) {
                ChatDetailTopHeader(
                    conversation = conversation,
                    activeConvId = activeConvId,
                    partnerDisplayName = partnerDisplayName,
                    isPartnerOnline = isPartnerOnline,
                    isPartnerTyping = isPartnerTyping,
                    activeBgPreset = activeBgPreset,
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
                    onHidePanels = {
                        attachmentPanelOpen = false
                        emojiSheetOpen = false
                    },
                    onClearSelection = { selectedMessageIds = emptyList() },
                    onReplyToSelected = { replyingToMessage = it },
                    onUpdateFavoriteIds = { favoriteMessageIds = it },
                    onUpdateLockedIds = { lockedMessageIds = it },
                    onDeleteUnlockedMessages = { locallyDeletedMessageIds.addAll(it) },
                    onOpenForwardModal = { showForwardContactsModal = true },
                    onOpenQrCodeScreen = { showQrCodeScreen = true },
                    onOpenContactInfo = {
                        contactCustomInfo = it
                        showContactInfoModal = true
                    },
                    onOpenMuteModal = { cfg, phone ->
                        muteConfig = cfg
                        phoneNotifSyncState = phone
                        showMuteNotificationsModal = true
                    },
                    onShowMenuChange = { showMenu = it },
                    onOpenChatSearch = {
                        headerNotice = null
                        isChatSearchActive = true
                    },
                    onSetPartnerOnline = { online ->
                        partnerOnlineOverride = online
                        onTogglePartnerOnline?.invoke(online)
                    },
                    onSimulatePartnerRead = onSimulatePartnerRead,
                    onShowChangeBgSheet = { showChangeBgSheet = true },
                    onShowClearAllMessagesDialog = { showClearAllMessagesDialog = true },
                    onShowDeleteConversationDialog = { showDeleteConversationDialog = true },
                    onShowNotice = { headerNotice = it }
                )

                // Quick Reaction Popup Bar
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
                            val targetIds = selectedMessages.map { it.id }
                            messageReactions = ChatDraftLocalStore.applyReactionToMessages(
                                context = context,
                                conversationId = activeConvId,
                                messageIds = targetIds,
                                emoji = chosenEmoji
                            )
                            selectedMessageIds = emptyList()
                        }
                    )
                }

                // 3D Frosted Glass Header Notice Banner
                val notice = headerNotice
                if (notice != null) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                            .plaspamWhiteGlassCard(cornerRadius = 16.dp, elevation = 5.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = notice,
                                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold),
                                color = PlaspamGlassTokens.TextPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            if (headerNoticeRequiresSettings) {
                                Box(
                                    modifier = Modifier
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 12.dp,
                                            elevation = 3.dp,
                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                        )
                                        .clickable { RuntimePermissionUtils.openAppPermissionSettings(context) }
                                        .padding(horizontal = 10.dp, vertical = 4.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Paramèt",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                            }
                            Box(
                                modifier = Modifier
                                    .plaspam3DGlossyPill(
                                        cornerRadius = 12.dp,
                                        elevation = 3.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                    .clickable {
                                        headerNotice = null
                                        headerNoticeRequiresSettings = false
                                    }
                                    .padding(horizontal = 10.dp, vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Fèmen",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }

                // In-Chat Message Search Bar
                AnimatedVisibility(
                    visible = isChatSearchActive,
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut() + shrinkVertically()
                ) {
                    ChatInConversationSearchBar(
                        query = chatSearchQuery,
                        onQueryChange = { newQuery -> chatSearchQuery = newQuery },
                        onClearQuery = {
                            chatSearchQuery = ""
                            activeMatchPointer = 0
                        },
                        onCloseSearch = {
                            isChatSearchActive = false
                            chatSearchQuery = ""
                            activeMatchPointer = 0
                            keyboardController?.hide()
                        },
                        matchedMessages = remember(matchedMessageIndices, visibleMessages) {
                            matchedMessageIndices.mapNotNull { idx -> visibleMessages.getOrNull(idx) }
                        },
                        activeMatchOrd = safeMatchPointer,
                        onSelectMatchOrd = { selectedOrd ->
                            if (matchedMessageIndices.isNotEmpty()) {
                                val clamped = selectedOrd.coerceIn(0, matchedMessageIndices.lastIndex)
                                activeMatchPointer = clamped
                                val targetListIdx = matchedMessageIndices[clamped]
                                coroutineScope.launch {
                                    listState.animateScrollToItem(targetListIdx)
                                }
                            }
                        },
                        onPreviousMatch = {
                            if (matchedMessageIndices.isNotEmpty()) {
                                val nextOrd = if (safeMatchPointer > 0) safeMatchPointer - 1 else matchedMessageIndices.lastIndex
                                activeMatchPointer = nextOrd
                                val targetListIdx = matchedMessageIndices[nextOrd]
                                coroutineScope.launch {
                                    listState.animateScrollToItem(targetListIdx)
                                }
                            }
                        },
                        onNextMatch = {
                            if (matchedMessageIndices.isNotEmpty()) {
                                val nextOrd = if (safeMatchPointer < matchedMessageIndices.lastIndex) safeMatchPointer + 1 else 0
                                activeMatchPointer = nextOrd
                                val targetListIdx = matchedMessageIndices[nextOrd]
                                coroutineScope.launch {
                                    listState.animateScrollToItem(targetListIdx)
                                }
                            }
                        },
                        partnerName = conversation?.participant?.name ?: "Patnè",
                        bgPreset = activeBgPreset,
                        focusRequester = chatSearchFocusRequester
                    )
                }

                val wallpaperBaseColor = activeBgPreset.gradientColors.firstOrNull() ?: PlaspamGlassTokens.PrimaryWhite
                val doodleTint = if (customBgImageUri != null) {
                    Color.White.copy(alpha = 0.12f)
                } else {
                    activeBgPreset.doodleColor
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .chatDoodleWallpaper(
                            baseColor = wallpaperBaseColor,
                            patternColor = doodleTint,
                            baseBrush = if (customBgImageUri == null) activeBgPreset.brush else null,
                            showDoodles = chatBgDoodlesEnabled && customBgImageUri == null,
                            drawBase = customBgImageUri == null
                        )
                        .testTag("chat_wallpaper_container")
                ) {
                    if (customBgImageUri != null) {
                        AsyncImage(
                            model = customBgImageUri,
                            contentDescription = "Fon konvèsasyon pèsonalize",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("chat_custom_image_wallpaper")
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.22f))
                                .chatDoodleWallpaper(
                                    baseColor = Color.Transparent,
                                    patternColor = doodleTint,
                                    baseBrush = null,
                                    showDoodles = chatBgDoodlesEnabled,
                                    drawBase = false
                                )
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(220.dp)
                                .align(Alignment.TopEnd)
                                .offset(x = 60.dp, y = (-30).dp)
                                .blur(48.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            activeBgPreset.ambientTopColor,
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                        Box(
                            modifier = Modifier
                                .size(200.dp)
                                .align(Alignment.BottomStart)
                                .offset(x = (-50).dp, y = 40.dp)
                                .blur(48.dp)
                                .background(
                                    brush = Brush.radialGradient(
                                        colors = listOf(
                                            activeBgPreset.ambientBottomColor,
                                            Color.Transparent
                                        )
                                    ),
                                    shape = CircleShape
                                )
                        )
                    }

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Messages Bubble List
                        LazyColumn(
                            state = listState,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                    if (attachmentPanelOpen || emojiSheetOpen) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            attachmentPanelOpen = false
                                            emojiSheetOpen = false
                                        }
                                    }
                                }
                                .padding(horizontal = 14.dp),
                            contentPadding = PaddingValues(vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(visibleMessages.distinctBy { it.id }, key = { it.id }) { msg ->
                                val senderAvatar = if (msg.isOutgoing) {
                                    currentUserAvatarUrl
                                } else {
                                    conversation?.participant?.avatarUrl ?: ""
                                }
                                val toggleMsgSelection: () -> Unit = {
                                    selectedMessageIds = if (msg.id in selectedMessageIds) {
                                        selectedMessageIds.filterNot { it == msg.id }
                                    } else {
                                        selectedMessageIds + msg.id
                                    }
                                }
                                MessageBubble(
                                    message = msg,
                                    onRetry = { onRetryMessage(msg.id) },
                                    onOpenMedia = { url, type ->
                                        if (selectedMessageIds.isNotEmpty()) {
                                            toggleMsgSelection()
                                        } else {
                                            viewingMediaUrl = url
                                            viewingMediaType = type
                                        }
                                    },
                                    onOpenContactChat = onOpenContactChat,
                                    knownUsers = (plaspamContacts + allConversations.map { it.participant }).distinctBy { it.id },
                                    senderAvatarUrl = senderAvatar,
                                    partnerName = conversation?.participant?.name ?: "Patnè",
                                    bgPreset = activeBgPreset,
                                    searchQuery = if (isChatSearchActive) chatSearchQuery.trim() else "",
                                    isCurrentSearchMatch = isChatSearchActive &&
                                        chatSearchQuery.isNotBlank() &&
                                        msg.id == currentMatchedMessageId,
                                    isSelected = msg.id in selectedMessageIds,
                                    isSelectionMode = selectedMessageIds.isNotEmpty(),
                                    isFavorited = msg.id in favoriteMessageIds,
                                    isLocked = msg.id in lockedMessageIds,
                                    reactionEmoji = messageReactions[msg.id],
                                    onToggleReaction = { emoji ->
                                        ChatDraftLocalStore.toggleMessageReaction(
                                            context = context,
                                            conversationId = activeConvId,
                                            messageId = msg.id,
                                            emoji = emoji
                                        )
                                        messageReactions = ChatDraftLocalStore.getMessageReactions(
                                            context = context,
                                            conversationId = activeConvId
                                        )
                                    },
                                    onLongPressMessage = {
                                        keyboardController?.hide()
                                        toggleMsgSelection()
                                    },
                                    onClickMessage = {
                                        if (selectedMessageIds.isNotEmpty()) {
                                            toggleMsgSelection()
                                        }
                                    }
                                )
                            }

                            if (isPartnerTyping) {
                                item(key = "typing_bubble_indicator") {
                                    ChatTypingBubbleItem(
                                        partnerName = conversation?.participant?.name ?: "Patnè",
                                        partnerAvatar = conversation?.participant?.avatarUrl,
                                        bgPreset = activeBgPreset
                                    )
                                }
                            }
                        }

                        // Isolated Composer Dock (typing state stays local here)
                        ChatComposerDockSection(
                            activeConvId = activeConvId,
                            partnerDisplayName = partnerDisplayName,
                            conversationIdOrEmpty = conversation?.id.orEmpty(),
                            activeBgPreset = activeBgPreset,
                            isBlocked = contactCustomInfo.isBlocked,
                            replyingToMessage = replyingToMessage,
                            onClearReply = { replyingToMessage = null },
                            pendingAttachment = pendingAttachment,
                            onClearPendingAttachment = { pendingAttachment = null },
                            attachmentPanelOpen = attachmentPanelOpen,
                            onSetAttachmentPanelOpen = { attachmentPanelOpen = it },
                            emojiSheetOpen = emojiSheetOpen,
                            onSetEmojiSheetOpen = { emojiSheetOpen = it },
                            showInChatCameraOverlay = showInChatCameraOverlay,
                            voiceSession = voiceSession,
                            onSendRecordedVoiceNoteNow = sendRecordedVoiceNoteNow,
                            onTriggerCameraCapture = triggerCameraCapture,
                            onTriggerLocationShare = triggerLocationShare,
                            onTriggerContactPick = triggerContactPick,
                            onUnblockContact = {
                                contactCustomInfo = ChatDraftLocalStore.setContactBlocked(
                                    context = context,
                                    conversationId = activeConvId,
                                    blocked = false
                                )
                                headerNotice = "🔓 Ou debloke $partnerDisplayName"
                            },
                            onShowBlockedNotice = { headerNotice = it },
                            onSendMessage = onSendMessage,
                            onSchedulePartnerAutoReply = {
                                coroutineScope.launch {
                                    delay(700)
                                    isPartnerTyping = true
                                    delay(2800)
                                    isPartnerTyping = false
                                    val autoReplies = listOf(
                                        "Wi, mwen wè mesaj ou a! M ap prepare sa kounye a [3d:gestures_thumbs_up_gloss_001]",
                                        "Dakò nèt! Mèsi anpil pou enfòmasyon an [3d:love_ruby_red_heart_001]",
                                        "Bèl bagay! M ap rele w pita pou nou fini pale sou sa.",
                                        "Mwen resevwa l! Tout bagay an lò sou Plaspam [3d:luxury_blue_diamond_cut_001]"
                                    )
                                    onSendMessage(autoReplies.random(), null, null, false)
                                }
                            },
                            recordAudioPermissionLauncher = recordAudioPermissionLauncher,
                            documentPickerLauncher = documentPickerLauncher,
                            photoPickerLauncher = photoPickerLauncher,
                            audioPickerLauncher = audioPickerLauncher,
                            videoPickerLauncher = videoPickerLauncher
                        )
                    }
                }
            }
        }

        ChatDetailModalsHost(
            conversation = conversation,
            activeConvId = activeConvId,
            partnerDisplayName = partnerDisplayName,
            activeBgPreset = activeBgPreset,
            activeChatBgSpec = activeChatBgSpec,
            chatBgDoodlesEnabled = chatBgDoodlesEnabled,
            messages = messages,
            visibleMessages = visibleMessages,
            selectedMessages = selectedMessages,
            favoriteMessageIds = favoriteMessageIds,
            lockedMessageIds = lockedMessageIds,
            muteConfig = muteConfig,
            phoneNotifSyncState = phoneNotifSyncState,
            contactCustomInfo = contactCustomInfo,
            plaspamContacts = plaspamContacts,
            allConversations = allConversations,
            showLocationDialog = showLocationDialog,
            viewingMediaUrl = viewingMediaUrl,
            viewingMediaType = viewingMediaType,
            showInChatCameraOverlay = showInChatCameraOverlay,
            pendingLabImageUri = pendingLabImageUri,
            pendingLabVideoUri = pendingLabVideoUri,
            showChangeBgSheet = showChangeBgSheet,
            showForwardContactsModal = showForwardContactsModal,
            showClearAllMessagesDialog = showClearAllMessagesDialog,
            showMuteNotificationsModal = showMuteNotificationsModal,
            showContactInfoModal = showContactInfoModal,
            showDeleteConversationDialog = showDeleteConversationDialog,
            onDismissLocationDialog = { showLocationDialog = false },
            onDismissViewingMedia = { viewingMediaUrl = null },
            onDismissCameraOverlay = { showInChatCameraOverlay = false },
            onSetPendingLabImageUri = { pendingLabImageUri = it },
            onSetPendingLabVideoUri = { pendingLabVideoUri = it },
            onSetPendingAttachment = { pendingAttachment = it },
            onSetActiveChatBgSpec = { activeChatBgSpec = it },
            onSetChatBgDoodlesEnabled = { chatBgDoodlesEnabled = it },
            onDismissChangeBgSheet = { showChangeBgSheet = false },
            onOpenChangeBgSheet = {
                attachmentPanelOpen = false
                emojiSheetOpen = false
                showChangeBgSheet = true
            },
            onDismissForwardModal = { showForwardContactsModal = false },
            onClearSelection = { selectedMessageIds = emptyList() },
            onClearReply = { replyingToMessage = null },
            onDismissClearAllMessagesDialog = { showClearAllMessagesDialog = false },
            onRefreshAfterClearAll = { updatedDeleted ->
                locallyDeletedMessageIds.clear()
                locallyDeletedMessageIds.addAll(updatedDeleted)
                favoriteMessageIds = ChatDraftLocalStore.getFavoriteMessageIds(context, activeConvId)
                lockedMessageIds = ChatDraftLocalStore.getLockedMessageIds(context, activeConvId)
                messageReactions = ChatDraftLocalStore.getMessageReactions(context, activeConvId)
            },
            onDismissMuteModal = { showMuteNotificationsModal = false },
            onOpenMuteModal = { cfg, phone ->
                muteConfig = cfg
                phoneNotifSyncState = phone
                showMuteNotificationsModal = true
            },
            onUpdateMuteAndPhoneState = { cfg, phone ->
                muteConfig = cfg
                phoneNotifSyncState = phone
            },
            onDismissContactInfoModal = { showContactInfoModal = false },
            onUpdateContactCustomInfo = { contactCustomInfo = it },
            onOpenSearchInChat = {
                headerNotice = null
                attachmentPanelOpen = false
                emojiSheetOpen = false
                isChatSearchActive = true
            },
            onOpenQrCodeScreen = { showQrCodeScreen = true },
            onJumpToMessage = { targetMsgId ->
                val targetIdx = visibleMessages.indexOfFirst { it.id == targetMsgId }
                if (targetIdx >= 0) {
                    coroutineScope.launch {
                        listState.animateScrollToItem(targetIdx)
                    }
                }
            },
            onOpenClearMessagesFromInfo = { showClearAllMessagesDialog = true },
            onOpenDeleteConversationFromInfo = { showDeleteConversationDialog = true },
            onDismissDeleteConversationDialog = { showDeleteConversationDialog = false },
            onOpenMediaViewer = { mediaUrl, mediaType ->
                viewingMediaType = mediaType
                viewingMediaUrl = mediaUrl
            },
            onDeleteMediaItem = { targetUrl, targetMsgId ->
                locallyDeletedMediaUrls.add(targetUrl)
                if (targetMsgId.isNotBlank()) {
                    locallyDeletedMessageIds.add(targetMsgId)
                }
            },
            onOpenCameraFromViewer = triggerCameraCapture,
            onOpenContactPicker = triggerContactPick,
            onShowNotice = { headerNotice = it },
            onSendMessage = onSendMessage,
            onScheduleMediaReplyAck = {
                coroutineScope.launch {
                    delay(700)
                    isPartnerTyping = true
                    delay(2500)
                    isPartnerTyping = false
                    onSendMessage(
                        "Wi, mwen wè repons ou sou medya sa a! [3d:gestures_thumbs_up_gloss_001]",
                        null,
                        null,
                        false
                    )
                }
            },
            onAvatarClick = onAvatarClick,
            onOpenAuthorProfile = onOpenAuthorProfile,
            onForwardMessageToUsers = onForwardMessageToUsers,
            onDeleteConversation = onDeleteConversation,
            onBack = onBack,
            bgGalleryPickerLauncher = bgGalleryPickerLauncher,
            postNotificationPermissionLauncher = postNotificationPermissionLauncher
        )
    }
}
