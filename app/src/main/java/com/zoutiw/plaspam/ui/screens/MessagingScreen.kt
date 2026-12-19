package com.zoutiw.plaspam.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.messaging.rememberMessagingViewModel
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload

@Composable
fun MessagingScreen(
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    activeConversationId: String?,
    messages: List<Message>,
    currentUser: User,
    onSelectConversation: (String) -> Unit,
    onBackToList: () -> Unit,
    onSendMessage: (conversationId: String, text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onRetryMessage: (messageId: String) -> Unit,
    onPostStatus: (title: String, content: String) -> Unit,
    onPostStatusRich: ((StatusSubmissionPayload) -> Unit)? = null,
    onMarkConversationRead: (String) -> Unit = {},
    onEnsureConversation: ((User) -> Conversation)? = null,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenStatus: ((String) -> Unit)? = null,
    onOpenAuthorProfile: ((String) -> Unit)? = null,
    onCameraOverlayVisibilityChanged: ((Boolean) -> Unit)? = null,
    onTypingChanged: ((conversationId: String, isTyping: Boolean) -> Unit)? = null,
    personalAutoReplyEnabled: Boolean = false,
    onOpenPersonalAutoReply: (() -> Unit)? = null,
    onFollowAuthor: ((authorId: String, currentFollowing: Boolean) -> Unit)? = null,
    onSetConversationsPinned: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onSetConversationsArchived: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onSetConversationsMuted: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onDeleteConversationsForMe: (Set<String>) -> Unit = {},
    onDeleteAndResetConversationsForEveryone: (Set<String>) -> Unit = {},
    subScreenOverride: MessagingSubScreen? = null,
    onSubScreenChange: ((MessagingSubScreen) -> Unit)? = null,
    groupSelectedIdsOverride: Set<String>? = null,
    onGroupSelectedIdsChange: ((Set<String>) -> Unit)? = null,
    onEditStatus: ((StatusEditPayload) -> Unit)? = null,
    onDeleteStatus: ((String) -> Unit)? = null,
    messagingViewModel: MessagingViewModel = rememberMessagingViewModel(),
    modifier: Modifier = Modifier
) {
    LaunchedEffect(currentUser.id) {
        messagingViewModel.bindUser(currentUser.id)
    }

    var internalSubScreen by rememberSaveable(stateSaver = MessagingSubScreenSaver) {
        mutableStateOf<MessagingSubScreen>(MessagingSubScreen.Conversations)
    }
    val subScreen = subScreenOverride ?: internalSubScreen
    val setSubScreen: (MessagingSubScreen) -> Unit = { next ->
        internalSubScreen = next
        onSubScreenChange?.invoke(next)
    }

    val plaspamContacts = remember { mutableStateListOf<User>() }
    val createdConversations = remember { mutableStateListOf<Conversation>() }
    var internalGroupSelectedIds by rememberSaveable { mutableStateOf(setOf<String>()) }
    val groupSelectedIds = groupSelectedIdsOverride ?: internalGroupSelectedIds
    val setGroupSelectedIds: (Set<String>) -> Unit = { next ->
        internalGroupSelectedIds = next
        onGroupSelectedIdsChange?.invoke(next)
    }
    var previewAvatarUser by remember { mutableStateOf<User?>(null) }
    var contactToShare by remember { mutableStateOf<User?>(null) }
    var deletedLocalContactIds by remember { mutableStateOf(setOf<String>()) }
    var pendingChatLaunchAction by remember { mutableStateOf<PendingChatLaunchAction?>(null) }
    var showBlockedUsersSheet by remember { mutableStateOf(false) }

    val deletedConversationIds by messagingViewModel.deletedConversationIds.collectAsStateWithLifecycle()
    val savedContactsState by messagingViewModel.savedContactsState.collectAsStateWithLifecycle()
    val submittedReports by messagingViewModel.submittedReports.collectAsStateWithLifecycle()
    val effectiveBlockedUsers by messagingViewModel.effectiveBlockedUsers.collectAsStateWithLifecycle()
    val blockedIds by messagingViewModel.blockedIds.collectAsStateWithLifecycle()
    val isRefreshingContacts by messagingViewModel.isRefreshingContacts.collectAsStateWithLifecycle()
    val detectedDeviceContacts by messagingViewModel.detectedDeviceContacts.collectAsStateWithLifecycle()

    LaunchedEffect(subScreen, currentUser.id) {
        if (subScreen == MessagingSubScreen.Contacts || subScreen == MessagingSubScreen.AddContact) {
            messagingViewModel.scanDeviceContactsIfPermitted()
        }
    }

    val cloudContactUsers = remember(savedContactsState.contacts) {
        savedContactsState.contacts.map { entry ->
            val c = entry.contact
            User(
                id = c.contactId.ifBlank { c.id },
                username = c.username.ifBlank { "kontak" },
                name = c.displayName.ifBlank { "${c.firstName} ${c.lastName}".trim() },
                avatarUrl = c.avatarUrl,
                bio = c.bio.ifBlank {
                    if (c.phoneNumber.isNotBlank()) c.phoneNumber else "Kontak Plaspam"
                }
            )
        }
    }
    val pendingSyncContactIds = remember(savedContactsState.contacts) {
        savedContactsState.contacts
            .filter { it.hasPendingWrites }
            .map { it.contact.contactId.ifBlank { it.contact.id } }
            .toSet()
    }
    val cloudSyncedContactIds = remember(savedContactsState.contacts) {
        savedContactsState.contacts
            .filter { !it.hasPendingWrites }
            .map { it.contact.contactId.ifBlank { it.contact.id } }
            .toSet()
    }
    val contactPhoneById = remember(savedContactsState.contacts) {
        savedContactsState.contacts.associate { entry ->
            val id = entry.contact.contactId.ifBlank { entry.contact.id }
            id to entry.contact.phoneNumber
        }
    }
    val contactDocIdByUserId = remember(savedContactsState.contacts) {
        savedContactsState.contacts.associate { entry ->
            val userId = entry.contact.contactId.ifBlank { entry.contact.id }
            val docId = entry.contact.id.ifBlank { entry.contact.contactId }
            userId to docId
        }
    }

    val mergedPlaspamContacts = remember(cloudContactUsers, plaspamContacts.size, blockedIds, deletedLocalContactIds) {
        (cloudContactUsers + plaspamContacts)
            .distinctBy { it.id }
            .filter { it.id !in blockedIds && it.id !in deletedLocalContactIds }
    }
    val detectedPhoneContacts = remember(detectedDeviceContacts, mergedPlaspamContacts) {
        val savedNames = mergedPlaspamContacts.map { it.name.trim().lowercase() }.toSet()
        detectedDeviceContacts
            .filter { it.phoneNumber.isNotBlank() && it.displayName.trim().lowercase() !in savedNames }
            .map { d ->
                PlaspamChatStateStore.PhoneContact(
                    id = d.id,
                    name = d.displayName,
                    phoneNumber = d.phoneNumber
                )
            }
    }

    val readStateVersion = messagingViewModel.readStateVersion()
    val allUnfilteredConversations = remember(conversations, createdConversations.size, readStateVersion) {
        val base = messagingViewModel.applyReadState(conversations)
        createdConversations + base.filter { b -> createdConversations.none { it.id == b.id } }
    }
    val allConversations = remember(allUnfilteredConversations, deletedConversationIds) {
        allUnfilteredConversations.filter { it.id !in deletedConversationIds }
    }
    val knownContactUsers = remember(currentUser, mergedPlaspamContacts, allUnfilteredConversations) {
        (listOf(currentUser) + mergedPlaspamContacts + allUnfilteredConversations.map { it.participant })
            .distinctBy { it.id }
    }

    val openOrCreateChatForUser: (User) -> Unit = { user ->
        setSubScreen(MessagingSubScreen.Conversations)
        previewAvatarUser = null
        openOrCreateChatForUserHelper(
            user = user,
            allUnfilteredConversations = allUnfilteredConversations,
            createdConversations = createdConversations,
            onRestoreDeletedConversation = messagingViewModel::restoreDeletedConversation,
            onEnsureConversation = onEnsureConversation,
            onSelectConversation = onSelectConversation
        )
    }

    val openOrCreateChatForContact: (name: String, phone: String, avatarUrl: String?) -> Unit = { name, phone, avatarUrl ->
        val (resolvedUser, isNewUser) = resolveOrCreateSharedContactUser(
            name = name,
            phone = phone,
            payloadAvatarUrl = avatarUrl,
            knownUsers = knownContactUsers,
            phoneContacts = emptyList()
        )
        if (isNewUser && plaspamContacts.none { it.id == resolvedUser.id }) {
            plaspamContacts.add(0, resolvedUser)
        } else {
            val existingIdx = plaspamContacts.indexOfFirst { it.id == resolvedUser.id }
            if (existingIdx >= 0 && plaspamContacts[existingIdx].avatarUrl != resolvedUser.avatarUrl && resolvedUser.avatarUrl.isNotBlank()) {
                plaspamContacts[existingIdx] = resolvedUser
            }
        }
        openOrCreateChatForUser(resolvedUser)
    }

    val forwardMessageToUsers: (List<User>, Message, String, Boolean) -> Unit = { targetUsers, sourceMsg, sourceBgSpec, openSingleTarget ->
        forwardMessageToUsersHelper(
            currentUser = currentUser,
            activeConversationId = activeConversationId,
            allUnfilteredConversations = allUnfilteredConversations,
            createdConversations = createdConversations,
            targetUsers = targetUsers,
            sourceMsg = sourceMsg,
            sourceBgSpec = sourceBgSpec,
            openSingleTarget = openSingleTarget,
            onRestoreDeletedConversation = messagingViewModel::restoreDeletedConversation,
            onSendMessage = onSendMessage,
            onSelectConversation = onSelectConversation
        )
    }

    if (activeConversationId != null) {
        LaunchedEffect(activeConversationId) {
            messagingViewModel.markConversationRead(activeConversationId)
            onMarkConversationRead(activeConversationId)
        }
        val activeConv = allUnfilteredConversations.find { it.id == activeConversationId }
        ChatDetailView(
            conversation = activeConv,
            messages = messages,
            currentUserAvatarUrl = currentUser.avatarUrl,
            plaspamContacts = knownContactUsers,
            allConversations = allConversations,
            onForwardMessageToUsers = forwardMessageToUsers,
            onBack = onBackToList,
            onDeleteConversation = {
                createdConversations.removeAll { it.id == activeConversationId }
                onDeleteConversationsForMe(setOf(activeConversationId))
                onBackToList()
            },
            onSendMessage = { text, mediaUrl, mediaType, isOutgoing ->
                onSendMessage(activeConversationId, text, mediaUrl, mediaType, isOutgoing)
            },
            onRetryMessage = onRetryMessage,
            onMarkRead = {
                messagingViewModel.markConversationRead(activeConversationId)
                onMarkConversationRead(activeConversationId)
            },
            onAvatarClick = { user -> previewAvatarUser = user },
            onOpenAuthorProfile = onOpenAuthorProfile,
            onOpenContactChat = openOrCreateChatForContact,
            onTypingChanged = { isTyping ->
                onTypingChanged?.invoke(activeConversationId, isTyping)
            },
            currentUserId = currentUser.id,
            personalAutoReplyEnabled = personalAutoReplyEnabled,
            onOpenPersonalAutoReply = onOpenPersonalAutoReply,
            onFollowAuthor = onFollowAuthor,
            onSyncBlockUserToAccount = messagingViewModel::syncBlockUserToAccount,
            pendingLaunchAction = pendingChatLaunchAction,
            onConsumePendingLaunchAction = { pendingChatLaunchAction = null },
            messagingViewModel = messagingViewModel,
            modifier = modifier
        )
    } else if (subScreen == MessagingSubScreen.Conversations) {
        ConversationListView(
            conversations = allConversations,
            statuses = statuses,
            currentUser = currentUser,
            onSelectConversation = { convId ->
                messagingViewModel.markConversationRead(convId)
                onMarkConversationRead(convId)
                onSelectConversation(convId)
            },
            onOpenContacts = { setSubScreen(MessagingSubScreen.Contacts) },
            onPostStatus = onPostStatus,
            onPostStatusRich = onPostStatusRich,
            commentsMap = commentsMap,
            onAddComment = onAddComment,
            onLikeComment = onLikeComment,
            onReactComment = onReactComment,
            onOpenStatus = onOpenStatus,
            onAvatarClick = { user -> previewAvatarUser = user },
            onCameraOverlayVisibilityChanged = onCameraOverlayVisibilityChanged,
            onSetConversationsPinned = onSetConversationsPinned,
            onSetConversationsArchived = onSetConversationsArchived,
            onSetConversationsMuted = onSetConversationsMuted,
            onDeleteConversationsForMe = { ids ->
                createdConversations.removeAll { it.id in ids }
                onDeleteConversationsForMe(ids)
            },
            onDeleteAndResetConversationsForEveryone = { ids ->
                createdConversations.removeAll { it.id in ids }
                onDeleteAndResetConversationsForEveryone(ids)
            },
            onEditStatus = onEditStatus,
            onDeleteStatus = onDeleteStatus,
            messagingViewModel = messagingViewModel,
            modifier = modifier
        )
    } else {
        MessagingContactsAndGroupsRouter(
            currentSub = subScreen,
            messagingViewModel = messagingViewModel,
            mergedPlaspamContacts = mergedPlaspamContacts,
            plaspamContacts = plaspamContacts,
            createdConversations = createdConversations,
            groupSelectedIds = groupSelectedIds,
            onSetGroupSelectedIds = setGroupSelectedIds,
            onSetSubScreen = setSubScreen,
            onOpenOrCreateChatForUser = openOrCreateChatForUser,
            onSelectConversation = onSelectConversation,
            onPreviewAvatar = { previewAvatarUser = it },
            onShareContact = { contactToShare = it },
            blockedUsersCount = effectiveBlockedUsers.size,
            onOpenBlockedUsers = { showBlockedUsersSheet = true },
            savedContactsState = savedContactsState,
            isRefreshingContacts = isRefreshingContacts,
            pendingSyncContactIds = pendingSyncContactIds,
            cloudSyncedContactIds = cloudSyncedContactIds,
            contactPhoneById = contactPhoneById,
            contactDocIdByUserId = contactDocIdByUserId,
            onDeleteLocalContactId = { deletedLocalContactIds = deletedLocalContactIds + it },
            detectedDeviceContacts = detectedDeviceContacts,
            detectedPhoneContacts = detectedPhoneContacts,
            modifier = modifier
        )
    }

    previewAvatarUser?.let { targetUser ->
        MessagingPreviewAvatarSheet(
            targetUser = targetUser,
            currentUser = currentUser,
            messagingViewModel = messagingViewModel,
            allUnfilteredConversations = allUnfilteredConversations,
            deletedConversationIds = deletedConversationIds,
            blockedIds = blockedIds,
            createdConversations = createdConversations,
            onDismiss = { previewAvatarUser = null },
            onOpenAuthorProfile = onOpenAuthorProfile,
            onOpenOrCreateChatForUser = openOrCreateChatForUser,
            onSetPendingLaunchAction = { pendingChatLaunchAction = it },
            onSyncBlockUserToAccount = messagingViewModel::syncBlockUserToAccount,
            onShareContact = { contactToShare = it },
            onDeleteConversationsForMe = onDeleteConversationsForMe,
            onFollowAuthor = onFollowAuthor
        )
    }

    if (showBlockedUsersSheet) {
        MessagingBlockedUsersModal(
            effectiveBlockedUsers = effectiveBlockedUsers,
            submittedReports = submittedReports,
            messagingViewModel = messagingViewModel,
            allUnfilteredConversations = allUnfilteredConversations,
            onDismiss = { showBlockedUsersSheet = false }
        )
    }

    contactToShare?.let { target ->
        MessagingShareContactModal(
            target = target,
            phoneNum = contactPhoneById[target.id].orEmpty(),
            knownContactUsers = knownContactUsers,
            currentUser = currentUser,
            messagingViewModel = messagingViewModel,
            allUnfilteredConversations = allUnfilteredConversations,
            createdConversations = createdConversations,
            onEnsureConversation = onEnsureConversation,
            onSendMessage = onSendMessage,
            onSetSubScreen = setSubScreen,
            onSelectConversation = onSelectConversation,
            onDismiss = { contactToShare = null }
        )
    }
}
