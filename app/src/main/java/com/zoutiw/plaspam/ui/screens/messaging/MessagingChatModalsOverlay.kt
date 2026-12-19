package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.ui.components.ChatBackgroundPickerModal
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatCameraGalleryOverlay
import com.zoutiw.plaspam.ui.components.ChatForwardMessageContactsModal
import com.zoutiw.plaspam.ui.components.ChatImageLaboratory
import com.zoutiw.plaspam.ui.components.VideoLaboratoryTrimmer
import com.zoutiw.plaspam.ui.components.WhatsAppLocationShareDialog
import com.zoutiw.plaspam.ui.components.encodeForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix

@Composable
internal fun ChatDetailModalsHost(
    conversation: Conversation?,
    activeConvId: String,
    partnerDisplayName: String,
    activeBgPreset: ChatBackgroundPreset,
    activeChatBgSpec: String,
    chatBgDoodlesEnabled: Boolean,
    messages: List<Message>,
    visibleMessages: List<Message>,
    selectedMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    contactCustomInfo: ContactCustomInfo,
    plaspamContacts: List<User>,
    allConversations: List<Conversation>,
    showLocationDialog: Boolean,
    viewingMediaUrl: String?,
    viewingMediaType: String?,
    showInChatCameraOverlay: Boolean,
    pendingLabImageUri: Uri?,
    pendingLabVideoUri: Uri?,
    showChangeBgSheet: Boolean,
    showForwardContactsModal: Boolean,
    showClearAllMessagesDialog: Boolean,
    showMuteNotificationsModal: Boolean,
    showContactInfoModal: Boolean,
    showDeleteConversationDialog: Boolean,
    onDismissLocationDialog: () -> Unit,
    onDismissViewingMedia: () -> Unit,
    onDismissCameraOverlay: () -> Unit,
    onSetPendingLabImageUri: (Uri?) -> Unit,
    onSetPendingLabVideoUri: (Uri?) -> Unit,
    onSetPendingAttachment: (PendingChatAttachment?) -> Unit,
    onSetActiveChatBgSpec: (String) -> Unit,
    onSetChatBgDoodlesEnabled: (Boolean) -> Unit,
    onDismissChangeBgSheet: () -> Unit,
    onOpenChangeBgSheet: () -> Unit,
    onDismissForwardModal: () -> Unit,
    onClearSelection: () -> Unit,
    replyingToMessage: Message? = null,
    onClearReply: () -> Unit,
    onDismissClearAllMessagesDialog: () -> Unit,
    onRefreshAfterClearAll: (Set<String>) -> Unit,
    onDismissMuteModal: () -> Unit,
    onOpenMuteModal: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onUpdateMuteAndPhoneState: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onDismissContactInfoModal: () -> Unit,
    onUpdateContactCustomInfo: (ContactCustomInfo) -> Unit,
    onOpenSearchInChat: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onJumpToMessage: (String) -> Unit,
    onOpenClearMessagesFromInfo: () -> Unit,
    onOpenDeleteConversationFromInfo: () -> Unit,
    onDismissDeleteConversationDialog: () -> Unit,
    onOpenMediaViewer: (url: String, type: String) -> Unit,
    onDeleteMediaItem: (targetUrl: String, targetMsgId: String) -> Unit,
    onOpenCameraFromViewer: () -> Unit,
    onOpenContactPicker: () -> Unit,
    onShowNotice: (String) -> Unit,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onScheduleMediaReplyAck: () -> Unit,
    onAvatarClick: ((User) -> Unit)?,
    onOpenAuthorProfile: ((String) -> Unit)?,
    onForwardMessageToUsers: ((users: List<User>, message: Message, sourceBgSpec: String, openChatAfterSend: Boolean) -> Unit)?,
    onDeleteConversation: (() -> Unit)?,
    onBack: () -> Unit,
    bgGalleryPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    postNotificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    onFollowAuthor: ((authorId: String, currentFollowing: Boolean) -> Unit)? = null,
    onSyncBlockUserToAccount: ((user: User, isNowBlocked: Boolean) -> Unit)? = null,
    currentUserId: String = "",
    messagingViewModel: MessagingViewModel
) {
    val context = LocalContext.current
    val primarySelectedMessage = selectedMessages.lastOrNull()

    if (showLocationDialog) {
        WhatsAppLocationShareDialog(
            onDismiss = onDismissLocationDialog,
            onShareLocation = { lat, lng, placeName, address ->
                onDismissLocationDialog()
                onSendMessage(
                    "$placeName|$address|$lat|$lng",
                    "https://maps.google.com/?q=$lat,$lng",
                    "LOCATION",
                    true
                )
            }
        )
    }

    viewingMediaUrl?.let { activeViewingMediaUrl ->
        val conversationMediaItems = remember(visibleMessages, activeViewingMediaUrl, viewingMediaType) {
            val itemsFromMessages = visibleMessages
                .mapNotNull { msg ->
                    val url = msg.mediaUrl?.takeIf { it.isNotBlank() }
                    val type = msg.mediaType
                    if ((type == "IMAGE" || type == "VIDEO") && url != null) {
                        ConversationMediaGalleryItem(url = url, type = type, messageId = msg.id)
                    } else null
                }
                .distinctBy { it.url }
            val activeType = viewingMediaType ?: "IMAGE"
            if (itemsFromMessages.none { it.url == activeViewingMediaUrl }) {
                itemsFromMessages + ConversationMediaGalleryItem(url = activeViewingMediaUrl, type = activeType)
            } else itemsFromMessages
        }
        FullScreenMediaDialog(
            mediaUrl = activeViewingMediaUrl,
            mediaType = viewingMediaType ?: "IMAGE",
            conversationImageUrls = conversationMediaItems.map { it.url },
            conversationMediaItems = conversationMediaItems,
            activeConvId = activeConvId,
            onDismiss = onDismissViewingMedia,
            onSendMessage = { replyText ->
                if (replyText.isNotBlank()) {
                    onSendMessage(replyText, null, null, true)
                }
                onDismissViewingMedia()
            },
            onSendReplyPayload = { textWithReplyMeta, attachmentUrl, attachmentType ->
                onSendMessage(textWithReplyMeta, attachmentUrl, attachmentType, true)
                onDismissViewingMedia()
                onScheduleMediaReplyAck()
            },
            onEditMedia = { targetUrl, targetType ->
                onDismissViewingMedia()
                if (targetType.equals("VIDEO", ignoreCase = true)) {
                    onSetPendingLabVideoUri(Uri.parse(targetUrl.substringBefore("#")))
                } else {
                    onSetPendingLabImageUri(Uri.parse(targetUrl))
                }
            },
            onDeleteMedia = { targetUrl, targetMsgId ->
                onDeleteMediaItem(targetUrl, targetMsgId)
            },
            onOpenCameraFromViewer = {
                onDismissViewingMedia()
                onOpenCameraFromViewer()
            },
            onOpenContactPicker = {
                onDismissViewingMedia()
                onOpenContactPicker()
            },
            onClearVoiceDraft = {
                messagingViewModel.clearVoiceDraft(activeConvId, deleteFile = true)
            }
        )
    }

    if (showInChatCameraOverlay) {
        ChatCameraGalleryOverlay(
            onDismiss = onDismissCameraOverlay,
            onImageSelected = { selectedOrCapturedUri ->
                onDismissCameraOverlay()
                onSetPendingLabImageUri(selectedOrCapturedUri)
            },
            onVideoCaptured = { videoUri, _ ->
                onDismissCameraOverlay()
                onSetPendingLabVideoUri(videoUri)
            }
        )
    }

    if (pendingLabImageUri != null) {
        ChatImageLaboratory(
            imageUri = pendingLabImageUri,
            onDismiss = { onSetPendingLabImageUri(null) },
            onSendEditedImage = { editedUri, caption ->
                onSetPendingLabImageUri(null)
                val rawBody = caption.ifBlank { "📷 Foto" }
                val finalPayload = encodeSyncedReplyPayload(
                    replyTarget = replyingToMessage,
                    partnerDisplayName = partnerDisplayName,
                    rawBodyText = rawBody
                )
                onSendMessage(finalPayload, editedUri, "IMAGE", true)
                if (replyingToMessage != null) onClearReply()
            }
        )
    }

    if (pendingLabVideoUri != null) {
        VideoLaboratoryTrimmer(
            videoUri = pendingLabVideoUri,
            onDismiss = { onSetPendingLabVideoUri(null) },
            onApplyTrim = { trimmedUri, startMs, endMs ->
                onSetPendingLabVideoUri(null)
                val trimDurationSec = ((endMs - startMs).coerceAtLeast(1000L)) / 1000L
                val durFormatted = String.format("%d:%02d", trimDurationSec / 60, trimDurationSec % 60)
                val rawBody = "🎥 Videyo ($durFormatted)"
                val finalPayload = encodeSyncedReplyPayload(
                    replyTarget = replyingToMessage,
                    partnerDisplayName = partnerDisplayName,
                    rawBodyText = rawBody
                )
                onSendMessage(finalPayload, trimmedUri, "VIDEO", true)
                if (replyingToMessage != null) onClearReply()
            }
        )
    }

    if (showChangeBgSheet) {
        ChatBackgroundPickerModal(
            currentBgSpec = activeChatBgSpec,
            doodlesEnabled = chatBgDoodlesEnabled,
            participantName = conversation?.participant?.name ?: "kontak sa a",
            onSelectPreset = { preset ->
                val newSpec = "preset:${preset.id}"
                onSetActiveChatBgSpec(newSpec)
                messagingViewModel.saveChatBackground(activeConvId, newSpec)
            },
            onPickFromGallery = {
                onDismissChangeBgSheet()
                try {
                    bgGalleryPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Erè galri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            onResetDefault = {
                onSetActiveChatBgSpec("preset:default")
                onSetChatBgDoodlesEnabled(true)
                messagingViewModel.resetChatBackground(activeConvId)
                messagingViewModel.setChatBackgroundDoodlesEnabled(activeConvId, true)
                onShowNotice("Background chat la reyinisyalize nan modèl klasik la")
            },
            onToggleDoodles = { enabled ->
                onSetChatBgDoodlesEnabled(enabled)
                messagingViewModel.setChatBackgroundDoodlesEnabled(activeConvId, enabled)
            },
            onApplyToAllChats = {
                messagingViewModel.saveChatBackground(activeConvId, activeChatBgSpec, applyToAll = true)
                onDismissChangeBgSheet()
                onShowNotice("Background sa a aplike pou tout konvèsasyon prive ou yo!")
            },
            onDismiss = onDismissChangeBgSheet
        )
    }

    if (showForwardContactsModal && primarySelectedMessage != null && selectedMessages.isNotEmpty()) {
        val msgsToForward = remember(selectedMessages) { selectedMessages.toList() }
        val (existingFwdMeta, _) = remember(primarySelectedMessage.text) {
            extractForwardedMessagePrefix(primarySelectedMessage.text)
        }
        val effectiveSourceBgSpec = existingFwdMeta?.bgSpec?.takeIf { it.isNotBlank() } ?: activeChatBgSpec
        val combinedPreview = remember(msgsToForward) {
            if (msgsToForward.size == 1) {
                extractSearchableMessageText(msgsToForward.first())
            } else {
                "${msgsToForward.size} mesaj seleksyone: " +
                    msgsToForward.joinToString(" • ") { extractSearchableMessageText(it).ifBlank { "Medya" } }
            }
        }
        ChatForwardMessageContactsModal(
            messageToForward = primarySelectedMessage,
            selectedMessagesCount = msgsToForward.size,
            sourceBgSpec = effectiveSourceBgSpec,
            contacts = plaspamContacts,
            conversations = allConversations,
            cleanMessagePreview = combinedPreview,
            onDismiss = onDismissForwardModal,
            onForwardToUsers = { selectedUsers, openChatAfterSend ->
                onDismissForwardModal()
                onClearSelection()
                msgsToForward.forEachIndexed { idx, msgItem ->
                    val (itemFwdMeta, _) = extractForwardedMessagePrefix(msgItem.text)
                    val itemSourceBgSpec = itemFwdMeta?.bgSpec?.takeIf { it.isNotBlank() } ?: activeChatBgSpec
                    val isLastItem = idx == msgsToForward.lastIndex
                    if (onForwardMessageToUsers != null) {
                        onForwardMessageToUsers(selectedUsers, msgItem, itemSourceBgSpec, openChatAfterSend && isLastItem)
                    } else {
                        val (_, afterFwd) = extractForwardedMessagePrefix(msgItem.text)
                        val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
                        val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
                        val senderLabel = if (msgItem.isOutgoing) "Ou menm" else (conversation?.participant?.name ?: "Manm Plaspam")
                        val encoded = encodeForwardedMessagePrefix(itemSourceBgSpec, senderLabel, cleanBody)
                        onSendMessage(encoded, msgItem.mediaUrl, msgItem.mediaType, true)
                    }
                }
                val recipientNames = selectedUsers.joinToString(", ") { it.name }
                onShowNotice(
                    if (msgsToForward.size > 1) {
                        "${msgsToForward.size} mesaj pataje bay $recipientNames avèk menm stil, medya ak background yo!"
                    } else {
                        "Mesaj la pataje bay $recipientNames avèk menm stil, medya ak background li!"
                    }
                )
                Toast.makeText(context, "Mesaj transfere bay $recipientNames", Toast.LENGTH_SHORT).show()
            }
        )
    }

    ChatDetailActionDialogsHost(
        conversation = conversation,
        activeConvId = activeConvId,
        partnerDisplayName = partnerDisplayName,
        activeBgPreset = activeBgPreset,
        messages = messages,
        visibleMessages = visibleMessages,
        favoriteMessageIds = favoriteMessageIds,
        lockedMessageIds = lockedMessageIds,
        muteConfig = muteConfig,
        phoneNotifSyncState = phoneNotifSyncState,
        contactCustomInfo = contactCustomInfo,
        showClearAllMessagesDialog = showClearAllMessagesDialog,
        showMuteNotificationsModal = showMuteNotificationsModal,
        showContactInfoModal = showContactInfoModal,
        showDeleteConversationDialog = showDeleteConversationDialog,
        onSetPendingAttachment = onSetPendingAttachment,
        onOpenChangeBgSheet = onOpenChangeBgSheet,
        onClearSelection = onClearSelection,
        onClearReply = onClearReply,
        onDismissClearAllMessagesDialog = onDismissClearAllMessagesDialog,
        onRefreshAfterClearAll = onRefreshAfterClearAll,
        onDismissMuteModal = onDismissMuteModal,
        onOpenMuteModal = onOpenMuteModal,
        onUpdateMuteAndPhoneState = onUpdateMuteAndPhoneState,
        onDismissContactInfoModal = onDismissContactInfoModal,
        onUpdateContactCustomInfo = onUpdateContactCustomInfo,
        onOpenSearchInChat = onOpenSearchInChat,
        onOpenQrCodeScreen = onOpenQrCodeScreen,
        onJumpToMessage = onJumpToMessage,
        onOpenClearMessagesFromInfo = onOpenClearMessagesFromInfo,
        onOpenDeleteConversationFromInfo = onOpenDeleteConversationFromInfo,
        onDismissDeleteConversationDialog = onDismissDeleteConversationDialog,
        onOpenMediaViewer = onOpenMediaViewer,
        onShowNotice = onShowNotice,
        onAvatarClick = onAvatarClick,
        onOpenAuthorProfile = onOpenAuthorProfile,
        onDeleteConversation = onDeleteConversation,
        onBack = onBack,
        postNotificationPermissionLauncher = postNotificationPermissionLauncher,
        onFollowAuthor = onFollowAuthor,
        onSyncBlockUserToAccount = onSyncBlockUserToAccount,
        currentUserId = currentUserId,
        messagingViewModel = messagingViewModel
    )
}
