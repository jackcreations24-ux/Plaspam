package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.focus.FocusRequester
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.messaging.ChatDetailLocalSnapshot
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession

sealed class PendingChatLaunchAction {
    data object Search : PendingChatLaunchAction()
    data object Mute : PendingChatLaunchAction()
    data object QrCode : PendingChatLaunchAction()
    data object ChangeBackground : PendingChatLaunchAction()
    data object ClearMessages : PendingChatLaunchAction()
    data class JumpToMessage(val messageId: String) : PendingChatLaunchAction()
    data class MediaViewer(val mediaUrl: String, val mediaType: String) : PendingChatLaunchAction()
}

@Stable
internal class ChatDetailUiState(
    initialLocalSnapshot: ChatDetailLocalSnapshot,
    initialPhoneNotifSyncState: PhoneNotificationSyncState,
    initialLabImageUri: Uri?,
    initialPendingAttachment: PendingChatAttachment?,
    val voiceSession: ChatVoiceRecorderSession,
    val chatSearchFocusRequester: FocusRequester,
    val composerFocusRequester: FocusRequester
) {
    var showInChatCameraOverlay by mutableStateOf(false)
    var showMenu by mutableStateOf(false)
    var showChangeBgSheet by mutableStateOf(false)
    var isChatSearchActive by mutableStateOf(false)
    var chatSearchQuery by mutableStateOf("")
    var activeMatchPointer by mutableStateOf(0)

    var activeChatBgSpec by mutableStateOf(initialLocalSnapshot.chatBackgroundSpec)
    var chatBgDoodlesEnabled by mutableStateOf(initialLocalSnapshot.doodlesEnabled)
    var selectedMessageIds by mutableStateOf<List<String>>(emptyList())
    var replyingToMessage by mutableStateOf<Message?>(null)
    var showForwardContactsModal by mutableStateOf(false)
    var showQrCodeScreen by mutableStateOf(false)
    var showClearAllMessagesDialog by mutableStateOf(false)
    var showMuteNotificationsModal by mutableStateOf(false)
    var showContactInfoModal by mutableStateOf(false)
    var showDeleteConversationDialog by mutableStateOf(false)

    var contactCustomInfo by mutableStateOf(initialLocalSnapshot.contactCustomInfo)
    var muteConfig by mutableStateOf(initialLocalSnapshot.muteConfig)
    var phoneNotifSyncState by mutableStateOf(initialPhoneNotifSyncState)

    var headerNotice by mutableStateOf<String?>(null)
    var headerNoticeRequiresSettings by mutableStateOf(false)
    var hasPromptedAudioPerm by mutableStateOf(false)
    var hasPromptedLocationPerm by mutableStateOf(false)

    var favoriteMessageIds by mutableStateOf(initialLocalSnapshot.favoriteMessageIds)
    var lockedMessageIds by mutableStateOf(initialLocalSnapshot.lockedMessageIds)
    var messageReactions by mutableStateOf(initialLocalSnapshot.messageReactions)

    var attachmentPanelOpen by mutableStateOf(false)
    var emojiSheetOpen by mutableStateOf(false)
    var viewingMediaUrl by mutableStateOf<String?>(null)
    var viewingMediaType by mutableStateOf<String?>(null)
    var showLocationDialog by mutableStateOf(false)
    var showContactsScreen by mutableStateOf(false)
    var pendingLabImageUri by mutableStateOf<Uri?>(initialLabImageUri)
    var pendingLabVideoUri by mutableStateOf<Uri?>(null)
    var pendingAttachment by mutableStateOf<PendingChatAttachment?>(initialPendingAttachment)

    val locallyDeletedMessageIds = mutableStateListOf(*initialLocalSnapshot.deletedMessageIds.toTypedArray())
    val locallyDeletedMediaUrls = mutableStateListOf<String>()

    fun closeChatSearch() {
        isChatSearchActive = false
        chatSearchQuery = ""
        activeMatchPointer = 0
    }

    fun dismissHeaderNotice() {
        headerNotice = null
        headerNoticeRequiresSettings = false
    }
}

@Composable
internal fun rememberChatDetailUiState(
    activeConvId: String,
    conversation: Conversation?,
    initialLabImageUri: Uri?,
    initialPendingAttachment: PendingChatAttachment?,
    voiceSession: ChatVoiceRecorderSession,
    messagingViewModel: MessagingViewModel
): ChatDetailUiState {
    val initialLocalSnapshot = remember(activeConvId, conversation?.participant?.name, conversation?.isMuted) {
        messagingViewModel.loadChatDetailSnapshot(
            conversationId = activeConvId,
            partnerDisplayName = conversation?.participant?.name ?: "Kontak Plaspam",
            defaultMuted = conversation?.isMuted == true
        )
    }
    val partnerName = initialLocalSnapshot.contactCustomInfo.effectiveDisplayName(
        conversation?.participant?.name ?: "Kontak Plaspam"
    )
    val initialPhoneSync = remember(activeConvId, initialLocalSnapshot.muteConfig) {
        messagingViewModel.getPhoneNotificationSyncState(
            conversationId = activeConvId,
            conversationTitle = partnerName,
            defaultMuted = conversation?.isMuted == true
        )
    }
    val chatSearchFocusRequester = remember { FocusRequester() }
    val composerFocusRequester = remember { FocusRequester() }

    return remember(activeConvId, initialLabImageUri, initialPendingAttachment) {
        ChatDetailUiState(
            initialLocalSnapshot = initialLocalSnapshot,
            initialPhoneNotifSyncState = initialPhoneSync,
            initialLabImageUri = initialLabImageUri,
            initialPendingAttachment = initialPendingAttachment,
            voiceSession = voiceSession,
            chatSearchFocusRequester = chatSearchFocusRequester,
            composerFocusRequester = composerFocusRequester
        )
    }
}
