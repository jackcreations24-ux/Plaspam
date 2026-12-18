package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatClearAllMessagesConfirmDialog
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.ChatDeleteConversationConfirmDialog
import com.zoutiw.plaspam.ui.components.ChatMuteNotificationsModal

@Composable
internal fun ChatDetailActionDialogsHost(
    conversation: Conversation?,
    activeConvId: String,
    partnerDisplayName: String,
    activeBgPreset: ChatBackgroundPreset,
    messages: List<Message>,
    visibleMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    contactCustomInfo: ContactCustomInfo,
    showClearAllMessagesDialog: Boolean,
    showMuteNotificationsModal: Boolean,
    showContactInfoModal: Boolean,
    showDeleteConversationDialog: Boolean,
    onSetPendingAttachment: (PendingChatAttachment?) -> Unit,
    onOpenChangeBgSheet: () -> Unit,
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
    onShowNotice: (String) -> Unit,
    onAvatarClick: ((User) -> Unit)?,
    onOpenAuthorProfile: ((String) -> Unit)?,
    onDeleteConversation: (() -> Unit)?,
    onBack: () -> Unit,
    postNotificationPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    onFollowAuthor: ((authorId: String, currentFollowing: Boolean) -> Unit)? = null,
    onSyncBlockUserToAccount: ((user: User, isNowBlocked: Boolean) -> Unit)? = null,
    currentUserId: String = ""
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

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
                conversation?.participant?.let { targetUser ->
                    onSyncBlockUserToAccount?.invoke(targetUser, updated.isBlocked)
                }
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
            onRequestDeleteConversation = onOpenDeleteConversationFromInfo,
            onFollowToggle = { targetUser, currentFollowing ->
                onFollowAuthor?.invoke(targetUser.id, currentFollowing)
            },
            currentUserId = currentUserId
        )
    }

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
