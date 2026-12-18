package com.zoutiw.plaspam.ui.screens

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamContactsAndRecoveryRepository
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.remote.SavedContactsSnapshotState
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.NativeAndroidContactsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val contactsRepository = remember(context) {
        runCatching { PlaspamContactsAndRecoveryRepository(context) }.getOrNull()
    }
    val moderationRepository = remember(context) {
        runCatching { PlaspamFirestoreRepository(context) }.getOrNull()
    }
    val settingsManager = remember(context) {
        runCatching { SettingsManager(context) }.getOrNull()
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
    var isRefreshingContacts by remember { mutableStateOf(false) }
    var detectedDeviceContacts by remember { mutableStateOf<List<DetectedDeviceContact>>(emptyList()) }
    remember(context) {
        ChatDraftLocalStore.getDeletedConversationIds(context)
        true
    }
    val deletedConversationIds by ChatDraftLocalStore.deletedConversationIdsFlow.collectAsStateWithLifecycle()

    LaunchedEffect(subScreen, currentUser.id) {
        if ((subScreen == MessagingSubScreen.Contacts || subScreen == MessagingSubScreen.AddContact) &&
            NativeAndroidContactsHelper.hasReadContactsPermission(context)
        ) {
            val scanned = withContext(Dispatchers.IO) {
                NativeAndroidContactsHelper.scanDeviceContacts(context)
            }
            val matched = if (contactsRepository != null && scanned.isNotEmpty()) {
                runCatching { contactsRepository.matchDeviceContactsWithPlaspam(scanned) }.getOrDefault(scanned)
            } else {
                scanned
            }
            detectedDeviceContacts = matched
        }
    }

    val syncBlockUserToAccount: (User, Boolean) -> Unit = { targetUser, isNowBlocked ->
        if (isNowBlocked) {
            settingsManager?.blockUser(
                BlockedUserRecord(
                    blockedUid = targetUser.id,
                    blockedUsername = targetUser.username,
                    blockedDisplayName = targetUser.name,
                    blockedAvatarUrl = targetUser.avatarUrl,
                    reason = "Bloke depi mesajri"
                )
            )
            coroutineScope.launch {
                moderationRepository?.blockUser(
                    blockedUid = targetUser.id,
                    blockedUsername = targetUser.username,
                    blockedDisplayName = targetUser.name,
                    blockedAvatarUrl = targetUser.avatarUrl,
                    reason = "Bloke depi mesajri"
                )
            }
        } else {
            settingsManager?.unblockUser(targetUser.id)
            coroutineScope.launch {
                moderationRepository?.unblockUser(targetUser.id)
            }
        }
    }

    val savedContactsFlow = remember(contactsRepository, currentUser.id) {
        contactsRepository?.observeSavedContacts(currentUser.id)
    }
    val savedContactsState by (savedContactsFlow?.collectAsStateWithLifecycle(
        initialValue = SavedContactsSnapshotState()
    ) ?: remember { mutableStateOf(SavedContactsSnapshotState()) })

    val blockedUsersFlow = remember(settingsManager) { settingsManager?.blockedUsers }
    val localBlockedUsers by (blockedUsersFlow?.collectAsStateWithLifecycle(
        initialValue = emptyList()
    ) ?: remember { mutableStateOf(emptyList()) })
    val submittedReportsFlow = remember(settingsManager) { settingsManager?.submittedReports }
    val submittedReports by (submittedReportsFlow?.collectAsStateWithLifecycle(
        initialValue = emptyList()
    ) ?: remember { mutableStateOf(emptyList()) })

    val cloudBlockedFlow = remember(moderationRepository, currentUser.id) {
        moderationRepository?.observeBlockedUsers(currentUser.id)
    }
    val cloudBlockedUsers by (cloudBlockedFlow?.collectAsStateWithLifecycle(
        initialValue = emptyList()
    ) ?: remember { mutableStateOf(emptyList()) })

    val effectiveBlockedUsers = remember(localBlockedUsers, cloudBlockedUsers) {
        val mappedCloud = cloudBlockedUsers.map { c ->
            BlockedUserRecord(
                blockedUid = c.blockedUid,
                blockedUsername = c.blockedUsername,
                blockedDisplayName = c.blockedDisplayName,
                blockedAvatarUrl = c.blockedAvatarUrl,
                reason = c.reason,
                blockedAtMs = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
        (mappedCloud + localBlockedUsers).distinctBy { it.blockedUid }
    }
    val blockedIds = remember(effectiveBlockedUsers) {
        effectiveBlockedUsers.map { it.blockedUid }.toSet()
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

    val readStateVersion = PlaspamChatStateStore.readConversationState.size
    val allUnfilteredConversations = remember(conversations, createdConversations.size, readStateVersion) {
        val base = PlaspamChatStateStore.applyReadState(conversations)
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
            context = context,
            user = user,
            allUnfilteredConversations = allUnfilteredConversations,
            createdConversations = createdConversations,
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
            context = context,
            currentUser = currentUser,
            activeConversationId = activeConversationId,
            allUnfilteredConversations = allUnfilteredConversations,
            createdConversations = createdConversations,
            targetUsers = targetUsers,
            sourceMsg = sourceMsg,
            sourceBgSpec = sourceBgSpec,
            openSingleTarget = openSingleTarget,
            onSendMessage = onSendMessage,
            onSelectConversation = onSelectConversation
        )
    }

    if (activeConversationId != null) {
        LaunchedEffect(activeConversationId) {
            PlaspamChatStateStore.markConversationRead(activeConversationId)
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
                PlaspamChatStateStore.markConversationRead(activeConversationId)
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
            onSyncBlockUserToAccount = syncBlockUserToAccount,
            pendingLaunchAction = pendingChatLaunchAction,
            onConsumePendingLaunchAction = { pendingChatLaunchAction = null },
            modifier = modifier
        )
    } else if (subScreen == MessagingSubScreen.Conversations) {
        ConversationListView(
            conversations = allConversations,
            statuses = statuses,
            currentUser = currentUser,
            onSelectConversation = { convId ->
                PlaspamChatStateStore.markConversationRead(convId)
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
            modifier = modifier
        )
    } else {
        MessagingContactsAndGroupsRouter(
            currentSub = subScreen,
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
            contactsRepository = contactsRepository,
            savedContactsState = savedContactsState,
            isRefreshingContacts = isRefreshingContacts,
            onSetRefreshingContacts = { isRefreshingContacts = it },
            pendingSyncContactIds = pendingSyncContactIds,
            cloudSyncedContactIds = cloudSyncedContactIds,
            contactPhoneById = contactPhoneById,
            contactDocIdByUserId = contactDocIdByUserId,
            onDeleteLocalContactId = { deletedLocalContactIds = deletedLocalContactIds + it },
            detectedDeviceContacts = detectedDeviceContacts,
            onUpdateDetectedDeviceContacts = { detectedDeviceContacts = it },
            detectedPhoneContacts = detectedPhoneContacts,
            coroutineScope = coroutineScope,
            modifier = modifier
        )
    }

    previewAvatarUser?.let { targetUser ->
        MessagingPreviewAvatarSheet(
            targetUser = targetUser,
            currentUser = currentUser,
            allUnfilteredConversations = allUnfilteredConversations,
            deletedConversationIds = deletedConversationIds,
            blockedIds = blockedIds,
            createdConversations = createdConversations,
            onDismiss = { previewAvatarUser = null },
            onOpenAuthorProfile = onOpenAuthorProfile,
            onOpenOrCreateChatForUser = openOrCreateChatForUser,
            onSetPendingLaunchAction = { pendingChatLaunchAction = it },
            onSyncBlockUserToAccount = syncBlockUserToAccount,
            onShareContact = { contactToShare = it },
            onDeleteConversationsForMe = onDeleteConversationsForMe,
            onFollowAuthor = onFollowAuthor
        )
    }

    if (showBlockedUsersSheet) {
        MessagingBlockedUsersModal(
            effectiveBlockedUsers = effectiveBlockedUsers,
            submittedReports = submittedReports,
            settingsManager = settingsManager,
            moderationRepository = moderationRepository,
            allUnfilteredConversations = allUnfilteredConversations,
            coroutineScope = coroutineScope,
            onDismiss = { showBlockedUsersSheet = false }
        )
    }

    contactToShare?.let { target ->
        MessagingShareContactModal(
            target = target,
            phoneNum = contactPhoneById[target.id].orEmpty(),
            knownContactUsers = knownContactUsers,
            currentUser = currentUser,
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
