package com.zoutiw.plaspam.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.components.BlockedUsersManagementSheet
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.util.PlaspamShareLinks
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun MessagingPreviewAvatarSheet(
    targetUser: User,
    currentUser: User,
    allUnfilteredConversations: List<Conversation>,
    deletedConversationIds: Set<String>,
    blockedIds: Set<String>,
    createdConversations: SnapshotStateList<Conversation>,
    onDismiss: () -> Unit,
    onOpenAuthorProfile: ((String) -> Unit)?,
    onOpenOrCreateChatForUser: (User) -> Unit,
    onSetPendingLaunchAction: (PendingChatLaunchAction) -> Unit,
    onSyncBlockUserToAccount: (User, Boolean) -> Unit,
    onShareContact: (User) -> Unit,
    onDeleteConversationsForMe: (Set<String>) -> Unit,
    onFollowAuthor: ((String, Boolean) -> Unit)?
) {
    val context = LocalContext.current
    val previewRepo = remember(context) {
        runCatching { PlaspamRepository.getInstance(context) }.getOrNull()
    }
    val previewFollowingIdsFlow = remember(previewRepo) { previewRepo?.followingIdsFlow }
    val previewFollowingIds by (previewFollowingIdsFlow?.collectAsStateWithLifecycle(initialValue = emptySet())
        ?: remember { mutableStateOf(emptySet()) })
    val isDarkTheme = LocalIsDarkTheme.current
    val targetConv = remember(targetUser.id, allUnfilteredConversations, previewFollowingIds) {
        val baseConv = allUnfilteredConversations.find { !it.isGroup && it.participant.id == targetUser.id }
            ?: Conversation(
                id = "conv_${targetUser.id}",
                participant = targetUser,
                lastMessage = targetUser.bio.ifBlank { "Manm Plaspam" },
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = targetUser.isVerified,
                formattedTime = "kounye a"
            )
        val reactiveFollowing = baseConv.participant.isFollowing || (targetUser.id in previewFollowingIds)
        if (baseConv.participant.isFollowing != reactiveFollowing) {
            baseConv.copy(participant = baseConv.participant.copy(isFollowing = reactiveFollowing))
        } else {
            baseConv
        }
    }
    val targetMessagesFlow = remember(previewRepo, targetConv.id) {
        previewRepo?.getMessages(targetConv.id)
    }
    val targetMessages by (targetMessagesFlow?.collectAsStateWithLifecycle(initialValue = emptyList())
        ?: remember { mutableStateOf(emptyList()) })
    val targetDeletedIds = remember(targetConv.id, deletedConversationIds) {
        ChatDraftLocalStore.getDeletedMessageIds(context, targetConv.id)
    }
    val targetVisibleMessages = remember(targetMessages, targetDeletedIds) {
        targetMessages.filter { it.id !in targetDeletedIds }
    }
    val targetFavoriteIds = remember(targetConv.id) {
        ChatDraftLocalStore.getFavoriteMessageIds(context, targetConv.id)
    }
    val targetLockedIds = remember(targetConv.id) {
        ChatDraftLocalStore.getLockedMessageIds(context, targetConv.id)
    }
    var targetCustomInfo by remember(targetConv.id, blockedIds) {
        val baseInfo = ChatDraftLocalStore.getContactCustomInfo(context, targetConv.id)
        mutableStateOf(
            if (targetUser.id in blockedIds && !baseInfo.isBlocked) {
                baseInfo.copy(isBlocked = true)
            } else {
                baseInfo
            }
        )
    }
    val targetEffectiveName = targetCustomInfo.effectiveDisplayName(targetUser.name)
    val (targetMuteConfig, targetPhoneSync) = remember(targetConv.id, targetEffectiveName) {
        ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = targetConv.id,
            conversationTitle = targetEffectiveName,
            defaultMuted = targetConv.isMuted
        )
    }
    val targetBgSpec = remember(targetConv.id) {
        ChatDraftLocalStore.getChatBackground(context, targetConv.id)
    }
    val targetBgPreset = remember(targetBgSpec, isDarkTheme) {
        resolveChatBackgroundPreset(targetBgSpec, isDarkTheme = isDarkTheme)
    }

    ChatContactInfoModalSheet(
        conversation = targetConv,
        contactCustomInfo = targetCustomInfo,
        muteConfig = targetMuteConfig,
        phoneSyncState = targetPhoneSync,
        visibleMessages = targetVisibleMessages,
        favoriteMessageIds = targetFavoriteIds,
        lockedMessageIds = targetLockedIds,
        bgPreset = targetBgPreset,
        currentUserId = currentUser.id,
        onDismiss = onDismiss,
        onOpenFullProfile = { u ->
            onDismiss()
            onOpenAuthorProfile?.invoke(u.id)
        },
        onStartChat = { u ->
            onDismiss()
            onOpenOrCreateChatForUser(u)
        },
        onStartAudioCall = {
            onDismiss()
            Toast.makeText(context, "Apèl odyo konekte ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
        },
        onStartVideoCall = {
            onDismiss()
            Toast.makeText(context, "Apèl videyo nan kòmansman ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
        },
        onOpenSearchInChat = {
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.Search)
            onOpenOrCreateChatForUser(targetUser)
        },
        onOpenMuteModal = {
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.Mute)
            onOpenOrCreateChatForUser(targetUser)
        },
        onOpenQrCodeScreen = {
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.QrCode)
            onOpenOrCreateChatForUser(targetUser)
        },
        onOpenChangeBackground = {
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.ChangeBackground)
            onOpenOrCreateChatForUser(targetUser)
        },
        onSaveNicknameAndNote = { nickname, note ->
            targetCustomInfo = ChatDraftLocalStore.saveContactNicknameAndNote(
                context = context,
                conversationId = targetConv.id,
                customNickname = nickname,
                personalNote = note
            )
        },
        onToggleBlockContact = {
            val updated = ChatDraftLocalStore.toggleBlockContact(
                context = context,
                conversationId = targetConv.id
            )
            targetCustomInfo = updated
            onSyncBlockUserToAccount(targetUser, updated.isBlocked)
        },
        onShareContactToChatOrExternal = { _, _, _ ->
            onDismiss()
            onShareContact(targetUser)
        },
        onOpenMediaViewer = { mediaUrl, mediaType ->
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.MediaViewer(mediaUrl, mediaType))
            onOpenOrCreateChatForUser(targetUser)
        },
        onJumpToMessage = { messageId ->
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.JumpToMessage(messageId))
            onOpenOrCreateChatForUser(targetUser)
        },
        onRequestClearMessages = {
            onDismiss()
            onSetPendingLaunchAction(PendingChatLaunchAction.ClearMessages)
            onOpenOrCreateChatForUser(targetUser)
        },
        onRequestDeleteConversation = {
            onDismiss()
            ChatDraftLocalStore.deleteEntireConversation(
                context = context,
                conversationId = targetConv.id,
                allMessageIds = targetVisibleMessages.map { it.id },
                resetCustomBackground = false
            )
            createdConversations.removeAll { it.id == targetConv.id }
            onDeleteConversationsForMe(setOf(targetConv.id))
            Toast.makeText(context, "Konvèsasyon ak $targetEffectiveName efase", Toast.LENGTH_SHORT).show()
        },
        onFollowToggle = { u, currentFollowing ->
            onFollowAuthor?.invoke(u.id, currentFollowing)
        }
    )
}

@Composable
internal fun MessagingBlockedUsersModal(
    effectiveBlockedUsers: List<BlockedUserRecord>,
    submittedReports: List<UserModerationReport>,
    settingsManager: SettingsManager?,
    moderationRepository: PlaspamFirestoreRepository?,
    allUnfilteredConversations: List<Conversation>,
    coroutineScope: CoroutineScope,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    BlockedUsersManagementSheet(
        blockedUsers = effectiveBlockedUsers,
        submittedReports = submittedReports,
        onUnblockUser = { blockedUid ->
            settingsManager?.unblockUser(blockedUid)
            ChatDraftLocalStore.setContactBlocked(context, "conv_$blockedUid", false)
            allUnfilteredConversations
                .filter { !it.isGroup && it.participant.id == blockedUid }
                .forEach { conv ->
                    ChatDraftLocalStore.setContactBlocked(context, conv.id, false)
                }
            coroutineScope.launch {
                moderationRepository?.unblockUser(blockedUid)
            }
            Toast.makeText(context, "Kontak la debloke avèk siksè!", Toast.LENGTH_SHORT).show()
        },
        onOpenBlockNewUser = {
            onDismiss()
            Toast.makeText(
                context,
                "Louvri pwofil yon itilizatè oswa fich kontak li pou bloke l.",
                Toast.LENGTH_SHORT
            ).show()
        },
        onOpenReportNewUser = {
            onDismiss()
            Toast.makeText(
                context,
                "Louvri pwofil yon itilizatè pou rapòte l bay ekip moderasyon an.",
                Toast.LENGTH_SHORT
            ).show()
        },
        onDismiss = onDismiss
    )
}

@Composable
internal fun MessagingShareContactModal(
    target: User,
    phoneNum: String,
    knownContactUsers: List<User>,
    currentUser: User,
    allUnfilteredConversations: List<Conversation>,
    createdConversations: SnapshotStateList<Conversation>,
    onEnsureConversation: ((User) -> Conversation)?,
    onSendMessage: (String, String, String?, String?, Boolean) -> Unit,
    onSetSubScreen: (MessagingSubScreen) -> Unit,
    onSelectConversation: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val shareTargets = remember(knownContactUsers, currentUser.id) {
        knownContactUsers.filter { it.id != currentUser.id }
    }
    PlaspamShareContactSheet(
        contact = target,
        phoneNumber = phoneNum,
        shareTargets = shareTargets,
        onShareToChat = { recipientUser ->
            val existingConv = allUnfilteredConversations.find {
                !it.isGroup && it.participant.id == recipientUser.id
            }
            val targetConv = existingConv ?: onEnsureConversation?.invoke(recipientUser) ?: Conversation(
                id = if (recipientUser.id.startsWith("conv_")) recipientUser.id else "conv_${recipientUser.id}",
                participant = recipientUser,
                lastMessage = "👤 Kontak",
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = recipientUser.isVerified,
                formattedTime = "kounye a"
            )
            if (createdConversations.none { it.id == targetConv.id }) {
                createdConversations.add(0, targetConv)
            }
            ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = targetConv.id
            )
            val encodedContact = encodeContactAttachmentPayload(
                name = target.name,
                phone = phoneNum,
                avatarUrl = target.avatarUrl.takeIf { it.length <= 900 }
            )
            val mediaUrl = phoneNum.takeIf { it.isNotBlank() }?.let { "tel:$it" }
            onSendMessage(targetConv.id, encodedContact, mediaUrl, "CONTACT", true)
            onDismiss()
            onSetSubScreen(MessagingSubScreen.Conversations)
            onSelectConversation(targetConv.id)
            Toast.makeText(
                context,
                "Kontak ${target.name} pataje bay ${recipientUser.name}!",
                Toast.LENGTH_SHORT
            ).show()
        },
        onShareExternal = {
            val profileUrl = PlaspamShareLinks.shortProfileUrl(target.username.ifBlank { target.id })
            val shareBody = buildString {
                append("Kontak Plaspam: ${target.name}")
                if (target.username.isNotBlank()) append(" (@${target.username})")
                if (phoneNum.isNotBlank()) append("\n📞 $phoneNum")
                append("\n$profileUrl")
            }
            onDismiss()
            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, shareBody)
            }
            val launchedChooser = runCatching {
                val chooser = Intent.createChooser(shareIntent, "Pataje kontak ${target.name}").apply {
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                context.startActivity(chooser)
                true
            }.getOrDefault(false)
            if (!launchedChooser) {
                Toast.makeText(
                    context,
                    "Pa ka louvri meni pataj sou aparèy sa a.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onDismiss = onDismiss
    )
}
