package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPickerModal
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatCameraGalleryOverlay
import com.zoutiw.plaspam.ui.components.ChatClearAllMessagesConfirmDialog
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.ChatDeleteConversationConfirmDialog
import com.zoutiw.plaspam.ui.components.ChatForwardMessageContactsModal
import com.zoutiw.plaspam.ui.components.ChatImageLaboratory
import com.zoutiw.plaspam.ui.components.ChatMuteNotificationsModal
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
    gwowContacts: List<User>,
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
    postNotificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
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

    // Fullscreen Media Gallery Viewer Overlay
    viewingMediaUrl?.let { activeViewingMediaUrl ->
        val conversationMediaItems = remember(visibleMessages, activeViewingMediaUrl, viewingMediaType) {
            val itemsFromMessages = visibleMessages
                .mapNotNull { msg ->
                    val url = msg.mediaUrl?.takeIf { it.isNotBlank() }
                    val type = msg.mediaType
                    if ((type == "IMAGE" || type == "VIDEO") && url != null) {
                        ConversationMediaGalleryItem(
                            url = url,
                            type = type,
                            messageId = msg.id
                        )
                    } else {
                        null
                    }
                }
                .distinctBy { it.url }
            val activeType = viewingMediaType ?: "IMAGE"
            if (itemsFromMessages.none { it.url == activeViewingMediaUrl }) {
                itemsFromMessages + ConversationMediaGalleryItem(url = activeViewingMediaUrl, type = activeType)
            } else {
                itemsFromMessages
            }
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
            }
        )
    }

    // In-Chat Camera Overlay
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

    // Plaspam Image Laboratory
    if (pendingLabImageUri != null) {
        ChatImageLaboratory(
            imageUri = pendingLabImageUri,
            onDismiss = { onSetPendingLabImageUri(null) },
            onSendEditedImage = { editedUri, caption ->
                onSetPendingLabImageUri(null)
                onSendMessage(
                    caption.ifBlank { "📷 Foto" },
                    editedUri,
                    "IMAGE",
                    true
                )
            }
        )
    }

    // Video Laboratory Trimmer
    if (pendingLabVideoUri != null) {
        VideoLaboratoryTrimmer(
            videoUri = pendingLabVideoUri,
            onDismiss = { onSetPendingLabVideoUri(null) },
            onApplyTrim = { trimmedUri, startMs, endMs ->
                onSetPendingLabVideoUri(null)
                val trimDurationSec = ((endMs - startMs).coerceAtLeast(1000L)) / 1000L
                val mins = trimDurationSec / 60
                val secs = trimDurationSec % 60
                val durFormatted = String.format("%d:%02d", mins, secs)
                onSendMessage(
                    "🎥 Videyo ($durFormatted)",
                    trimmedUri,
                    "VIDEO",
                    true
                )
            }
        )
    }

    // Change Private Chat Background Modal Bottom Sheet
    if (showChangeBgSheet) {
        ChatBackgroundPickerModal(
            currentBgSpec = activeChatBgSpec,
            doodlesEnabled = chatBgDoodlesEnabled,
            participantName = conversation?.participant?.name ?: "kontak sa a",
            onSelectPreset = { preset ->
                val newSpec = "preset:${preset.id}"
                onSetActiveChatBgSpec(newSpec)
                ChatDraftLocalStore.saveChatBackground(
                    context = context,
                    conversationId = activeConvId,
                    bgSpec = newSpec
                )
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
                ChatDraftLocalStore.resetChatBackground(context, activeConvId)
                ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(context, activeConvId, true)
                onShowNotice("Background chat la reyinisyalize nan modèl klasik la")
            },
            onToggleDoodles = { enabled ->
                onSetChatBgDoodlesEnabled(enabled)
                ChatDraftLocalStore.setChatBackgroundDoodlesEnabled(
                    context = context,
                    conversationId = activeConvId,
                    enabled = enabled
                )
            },
            onApplyToAllChats = {
                ChatDraftLocalStore.saveChatBackground(
                    context = context,
                    conversationId = activeConvId,
                    bgSpec = activeChatBgSpec,
                    applyToAllChats = true
                )
                onDismissChangeBgSheet()
                onShowNotice("Background sa a aplike pou tout konvèsasyon prive ou yo!")
            },
            onDismiss = onDismissChangeBgSheet
        )
    }

    // Forward / Share Selected Message(s)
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
            contacts = gwowContacts.ifEmpty { MockChatData.sampleUsers },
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
                        onForwardMessageToUsers(
                            selectedUsers,
                            msgItem,
                            itemSourceBgSpec,
                            openChatAfterSend && isLastItem
                        )
                    } else {
                        val (_, afterFwd) = extractForwardedMessagePrefix(msgItem.text)
                        val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
                        val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
                        val senderLabel = if (msgItem.isOutgoing) {
                            "Ou menm"
                        } else {
                            conversation?.participant?.name ?: "Manm Plaspam"
                        }
                        val encoded = encodeForwardedMessagePrefix(
                            bgSpec = itemSourceBgSpec,
                            originalSenderName = senderLabel,
                            text = cleanBody
                        )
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
                Toast.makeText(
                    context,
                    "Mesaj transfere bay $recipientNames",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }

    // Clear All Messages Confirmation Dialog
    if (showClearAllMessagesDialog) {
        val lockedVisibleCount = remember(visibleMessages, lockedMessageIds) {
            visibleMessages.count { it.id in lockedMessageIds }
        }
        ChatClearAllMessagesConfirmDialog(
            partnerName = conversation?.participant?.name ?: "Patnè",
            totalVisibleMessages = visibleMessages.size,
            lockedMessagesCount = lockedVisibleCount,
            bgPreset = activeBgPreset,
            onDismiss = onDismissClearAllMessagesDialog,
            onConfirmClearAll = { keepLocked ->
                onDismissClearAllMessagesDialog()
                onClearSelection()
                onClearReply()
                val updatedDeleted = ChatDraftLocalStore.clearAllConversationMessages(
                    context = context,
                    conversationId = activeConvId,
                    allMessageIds = messages.map { it.id },
                    keepLockedMessages = keepLocked
                )
                onRefreshAfterClearAll(updatedDeleted)
                onShowNotice(
                    if (keepLocked && lockedVisibleCount > 0) {
                        "Mesaj yo netwaye ($lockedVisibleCount mesaj kadnase konsève 🔒)"
                    } else {
                        "Tout mesaj nan konvèsasyon sa a netwaye!"
                    }
                )
            }
        )
    }

    // Mute Notifications Modal
    if (showMuteNotificationsModal) {
        ChatMuteNotificationsModal(
            partnerName = partnerDisplayName,
            currentConfig = muteConfig,
            phoneSyncState = phoneNotifSyncState,
            bgPreset = activeBgPreset,
            onDismiss = onDismissMuteModal,
            onApplyMute = { durationCode, showSilentVisual, vibrate ->
                onDismissMuteModal()
                val updated = ChatDraftLocalStore.muteConversationForDuration(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    durationCode = durationCode,
                    showSilentVisualNotification = showSilentVisual,
                    vibrateEnabled = vibrate
                )
                val syncedPhone = ChatDraftLocalStore.getPhoneNotificationSyncState(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName
                )
                onUpdateMuteAndPhoneState(updated, syncedPhone)
                onShowNotice("🔕 ${updated.formattedStatusLabel()} • Senkronize ak paramèt telefòn ou")
            },
            onUnmute = {
                onDismissMuteModal()
                val updated = ChatDraftLocalStore.unmuteConversation(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName
                )
                val syncedPhone = ChatDraftLocalStore.getPhoneNotificationSyncState(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName
                )
                onUpdateMuteAndPhoneState(updated, syncedPhone)
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                    ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
                ) {
                    try {
                        postNotificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } catch (_: Exception) {
                        onShowNotice("🔕 Son konvèsasyon an louvri, men otorizasyon notifikasyon sistèm lan refize.")
                    }
                } else {
                    onShowNotice("🔔 Notifikasyon ak son re-aktive • Senkronize ak paramèt telefòn ou")
                }
            },
            onOpenPhoneNotificationSettings = {
                ChatDraftLocalStore.openSystemNotificationSettingsForConversation(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName
                )
            }
        )
    }

    // Contact Info Modal Bottom Sheet
    if (showContactInfoModal) {
        ChatContactInfoModalSheet(
            conversation = conversation,
            contactCustomInfo = contactCustomInfo,
            muteConfig = muteConfig,
            phoneSyncState = phoneNotifSyncState,
            visibleMessages = visibleMessages,
            favoriteMessageIds = favoriteMessageIds,
            lockedMessageIds = lockedMessageIds,
            bgPreset = activeBgPreset,
            onDismiss = onDismissContactInfoModal,
            onAvatarClick = onAvatarClick,
            onOpenFullProfile = { u ->
                onOpenAuthorProfile?.invoke(u.id)
            },
            onStartAudioCall = {
                onShowNotice("Apèl odyo konekte ak $partnerDisplayName...")
            },
            onStartVideoCall = {
                onShowNotice("Apèl videyo nan kòmansman ak $partnerDisplayName...")
            },
            onOpenSearchInChat = onOpenSearchInChat,
            onOpenMuteModal = {
                val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                    context = context,
                    conversationId = activeConvId,
                    conversationTitle = partnerDisplayName,
                    defaultMuted = conversation?.isMuted == true
                )
                onOpenMuteModal(syncedCfg, syncedPhone)
            },
            onOpenQrCodeScreen = {
                keyboardController?.hide()
                onOpenQrCodeScreen()
            },
            onOpenChangeBackground = {
                keyboardController?.hide()
                onOpenChangeBgSheet()
            },
            onSaveNicknameAndNote = { nickname, note ->
                val updated = ChatDraftLocalStore.saveContactNicknameAndNote(
                    context = context,
                    conversationId = activeConvId,
                    customNickname = nickname,
                    personalNote = note
                )
                onUpdateContactCustomInfo(updated)
                onShowNotice(
                    if (nickname.isNotBlank()) {
                        "Ti non kontak anrejistre: ${nickname.trim()}"
                    } else {
                        "Enfòmasyon kontak mete ajou"
                    }
                )
            },
            onToggleBlockContact = {
                val updated = ChatDraftLocalStore.toggleBlockContact(
                    context = context,
                    conversationId = activeConvId
                )
                onUpdateContactCustomInfo(updated)
                onShowNotice(
                    if (updated.isBlocked) {
                        "🚫 Ou bloke $partnerDisplayName"
                    } else {
                        "🔓 Ou debloke $partnerDisplayName"
                    }
                )
            },
            onShareContactToChatOrExternal = { name, phone, avatarUrl ->
                onSetPendingAttachment(
                    PendingChatAttachment.Contact(
                        name = name,
                        phone = phone,
                        avatarUrl = avatarUrl
                    )
                )
                onShowNotice("Kontak $name pare pou pataje nan chat la")
            },
            onOpenMediaViewer = { mediaUrl, mediaType ->
                if (mediaUrl.isNotBlank()) {
                    onOpenMediaViewer(mediaUrl, mediaType)
                }
            },
            onJumpToMessage = onJumpToMessage,
            onRequestClearMessages = {
                if (visibleMessages.isEmpty()) {
                    onShowNotice("Konvèsasyon sa a deja vid.")
                } else {
                    onOpenClearMessagesFromInfo()
                }
            },
            onRequestDeleteConversation = onOpenDeleteConversationFromInfo
        )
    }

    // Delete Entire Conversation Confirmation Dialog
    if (showDeleteConversationDialog) {
        ChatDeleteConversationConfirmDialog(
            partnerName = partnerDisplayName,
            totalVisibleMessages = visibleMessages.size,
            bgPreset = activeBgPreset,
            onDismiss = onDismissDeleteConversationDialog,
            onConfirmDeleteConversation = { resetBgToo ->
                onDismissDeleteConversationDialog()
                onClearSelection()
                onClearReply()
                ChatDraftLocalStore.deleteEntireConversation(
                    context = context,
                    conversationId = activeConvId,
                    allMessageIds = messages.map { it.id },
                    resetCustomBackground = resetBgToo
                )
                Toast.makeText(
                    context,
                    "Konvèsasyon ak $partnerDisplayName efase",
                    Toast.LENGTH_SHORT
                ).show()
                if (onDeleteConversation != null) {
                    onDeleteConversation()
                } else {
                    onBack()
                }
            }
        )
    }
}
