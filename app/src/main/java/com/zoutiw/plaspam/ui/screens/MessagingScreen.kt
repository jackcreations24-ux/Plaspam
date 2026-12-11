package com.zoutiw.plaspam.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.mock.MockChatData
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.ChatContactInfoModalSheet
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload
import com.zoutiw.plaspam.ui.components.encodeForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix
import com.zoutiw.plaspam.ui.components.resolveChatBackgroundPreset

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
    onTogglePartnerOnline: ((conversationId: String, isOnline: Boolean) -> Unit)? = null,
    onSimulatePartnerRead: ((conversationId: String) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var subScreen by remember { mutableStateOf<MessagingSubScreen>(MessagingSubScreen.Conversations) }
    val gwowContacts = remember { mutableStateListOf(*MockChatData.sampleUsers.toTypedArray()) }
    val createdConversations = remember { mutableStateListOf<Conversation>() }
    var groupSelectedIds by remember { mutableStateOf(setOf<String>()) }
    var previewAvatarUser by remember { mutableStateOf<User?>(null) }
    var deletedConversationIds by remember {
        mutableStateOf(ChatDraftLocalStore.getDeletedConversationIds(context))
    }

    val readStateVersion = MockChatData.readConversationState.size
    val allUnfilteredConversations = remember(conversations, createdConversations.size, readStateVersion) {
        val base = if (conversations.isEmpty()) emptyList() else MockChatData.getEffectiveConversations(conversations)
        createdConversations + base.filter { b -> createdConversations.none { it.id == b.id } }
    }

    val allConversations = remember(allUnfilteredConversations, deletedConversationIds) {
        allUnfilteredConversations.filter { it.id !in deletedConversationIds }
    }

    val knownContactUsers = remember(currentUser, gwowContacts.size, allUnfilteredConversations) {
        (listOf(currentUser) + gwowContacts + allUnfilteredConversations.map { it.participant } + MockChatData.sampleUsers)
            .distinctBy { it.id }
    }

    val openOrCreateChatForUser: (User) -> Unit = { user ->
        subScreen = MessagingSubScreen.Conversations
        previewAvatarUser = null
        val matching = allUnfilteredConversations.find {
            !it.isGroup && (
                it.participant.id == user.id ||
                    it.id == "conv_${user.id}" ||
                    (user.name.isNotBlank() && it.participant.name.equals(user.name.trim(), ignoreCase = true))
                )
        }
        if (matching != null) {
            deletedConversationIds = ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = matching.id
            )
            onEnsureConversation?.invoke(matching.participant)
            onSelectConversation(matching.id)
        } else {
            val ensuredConv = onEnsureConversation?.invoke(user) ?: Conversation(
                id = if (user.id.startsWith("conv_")) user.id else "conv_${user.id}",
                participant = user,
                lastMessage = "Kòmanse yon konvèsasyon ak ${user.name}",
                lastTimestamp = System.currentTimeMillis(),
                unreadCount = 0,
                isOnline = true,
                isVerified = user.isVerified,
                formattedTime = "kounye a"
            )
            deletedConversationIds = ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = ensuredConv.id
            )
            if (createdConversations.none { it.id == ensuredConv.id }) {
                createdConversations.add(0, ensuredConv)
            }
            onSelectConversation(ensuredConv.id)
        }
    }

    val openOrCreateChatForContact: (name: String, phone: String, avatarUrl: String?) -> Unit = { name, phone, avatarUrl ->
        val (resolvedUser, isNewUser) = resolveOrCreateSharedContactUser(
            name = name,
            phone = phone,
            payloadAvatarUrl = avatarUrl,
            knownUsers = knownContactUsers,
            phoneContacts = MockChatData.samplePhoneContacts
        )
        if (isNewUser && gwowContacts.none { it.id == resolvedUser.id }) {
            gwowContacts.add(0, resolvedUser)
        } else {
            val existingIdx = gwowContacts.indexOfFirst { it.id == resolvedUser.id }
            if (existingIdx >= 0 && gwowContacts[existingIdx].avatarUrl != resolvedUser.avatarUrl && resolvedUser.avatarUrl.isNotBlank()) {
                gwowContacts[existingIdx] = resolvedUser
            }
        }
        openOrCreateChatForUser(resolvedUser)
    }

    val forwardMessageToUsers: (List<User>, Message, String, Boolean) -> Unit = { targetUsers, sourceMsg, sourceBgSpec, openSingleTarget ->
        val (existingFwd, afterFwd) = extractForwardedMessagePrefix(sourceMsg.text)
        val (_, afterQuote) = extractQuotedReplyPrefix(afterFwd)
        val (_, cleanBody) = extractReplyMediaPrefix(afterQuote)
        val effectiveBgSpec = existingFwd?.bgSpec?.takeIf { it.isNotBlank() } ?: sourceBgSpec
        val originalSenderName = existingFwd?.originalSenderName?.takeIf { it.isNotBlank() }
            ?: if (sourceMsg.isOutgoing) {
                currentUser.name
            } else {
                allUnfilteredConversations.find { it.id == activeConversationId }?.participant?.name ?: "Manm Plaspam"
            }

        val forwardedPayloadText = encodeForwardedMessagePrefix(
            bgSpec = effectiveBgSpec,
            originalSenderName = originalSenderName,
            text = cleanBody
        )

        var lastTargetConvId: String? = null
        targetUsers.forEach { user ->
            val existingConv = allUnfilteredConversations.find { !it.isGroup && it.participant.id == user.id }
            val targetConvId = if (existingConv != null) {
                existingConv.id
            } else {
                val newConvId = "conv_${user.id}"
                val newConv = Conversation(
                    id = newConvId,
                    participant = user,
                    lastMessage = cleanBody.ifBlank { "Mesaj transfere" },
                    lastTimestamp = System.currentTimeMillis(),
                    unreadCount = 0,
                    isOnline = true,
                    isVerified = user.isVerified,
                    formattedTime = "kounye a"
                )
                createdConversations.add(0, newConv)
                newConvId
            }
            deletedConversationIds = ChatDraftLocalStore.restoreDeletedConversation(
                context = context,
                conversationId = targetConvId
            )
            lastTargetConvId = targetConvId
            onSendMessage(
                targetConvId,
                forwardedPayloadText,
                sourceMsg.mediaUrl,
                sourceMsg.mediaType,
                true
            )
        }
        val targetConvToOpen = lastTargetConvId
        if (openSingleTarget && targetUsers.size == 1 && targetConvToOpen != null) {
            onSelectConversation(targetConvToOpen)
        }
    }

    if (activeConversationId != null) {
        LaunchedEffect(activeConversationId) {
            MockChatData.markConversationRead(activeConversationId)
            onMarkConversationRead(activeConversationId)
        }
        val activeConv = allUnfilteredConversations.find { it.id == activeConversationId }
        ChatDetailView(
            conversation = activeConv,
            messages = messages,
            currentUserAvatarUrl = currentUser.avatarUrl,
            gwowContacts = knownContactUsers,
            allConversations = allConversations,
            onForwardMessageToUsers = forwardMessageToUsers,
            onBack = onBackToList,
            onDeleteConversation = {
                createdConversations.removeAll { it.id == activeConversationId }
                deletedConversationIds = ChatDraftLocalStore.getDeletedConversationIds(context)
                onBackToList()
            },
            onSendMessage = { text, mediaUrl, mediaType, isOutgoing ->
                onSendMessage(activeConversationId, text, mediaUrl, mediaType, isOutgoing)
            },
            onRetryMessage = onRetryMessage,
            onMarkRead = {
                MockChatData.markConversationRead(activeConversationId)
                onMarkConversationRead(activeConversationId)
            },
            onAvatarClick = { user -> previewAvatarUser = user },
            onOpenAuthorProfile = onOpenAuthorProfile,
            onOpenContactChat = openOrCreateChatForContact,
            onTogglePartnerOnline = { isOnline ->
                onTogglePartnerOnline?.invoke(activeConversationId, isOnline)
            },
            onSimulatePartnerRead = {
                onSimulatePartnerRead?.invoke(activeConversationId)
            },
            modifier = modifier
        )
    } else {
        when (val currentSub = subScreen) {
            MessagingSubScreen.Conversations -> {
                ConversationListView(
                    conversations = allConversations,
                    statuses = statuses,
                    currentUser = currentUser,
                    onSelectConversation = { convId ->
                        MockChatData.markConversationRead(convId)
                        onMarkConversationRead(convId)
                        onSelectConversation(convId)
                    },
                    onOpenContacts = { subScreen = MessagingSubScreen.Contacts },
                    onPostStatus = onPostStatus,
                    onPostStatusRich = onPostStatusRich,
                    commentsMap = commentsMap,
                    onAddComment = onAddComment,
                    onLikeComment = onLikeComment,
                    onReactComment = onReactComment,
                    onOpenStatus = onOpenStatus,
                    onAvatarClick = { user -> previewAvatarUser = user },
                    onCameraOverlayVisibilityChanged = onCameraOverlayVisibilityChanged,
                    modifier = modifier
                )
            }
            MessagingSubScreen.Contacts -> {
                ContactsListScreen(
                    contacts = gwowContacts,
                    onBack = { subScreen = MessagingSubScreen.Conversations },
                    onSelectContact = { user -> openOrCreateChatForUser(user) },
                    onOpenAddContact = { subScreen = MessagingSubScreen.AddContact },
                    onOpenGroupSelect = {
                        groupSelectedIds = emptySet()
                        subScreen = MessagingSubScreen.GroupSelectMembers
                    },
                    onAvatarClick = { user -> previewAvatarUser = user },
                    modifier = modifier
                )
            }
            MessagingSubScreen.AddContact -> {
                AddContactScreen(
                    onBack = { subScreen = MessagingSubScreen.Contacts },
                    onContactSaved = { newUser ->
                        gwowContacts.add(0, newUser)
                    },
                    modifier = modifier
                )
            }
            MessagingSubScreen.GroupSelectMembers -> {
                GroupMemberSelectionScreen(
                    contacts = gwowContacts,
                    selectedUserIds = groupSelectedIds,
                    onToggleSelectUser = { userId ->
                        groupSelectedIds = if (groupSelectedIds.contains(userId)) {
                            groupSelectedIds - userId
                        } else {
                            groupSelectedIds + userId
                        }
                    },
                    onBack = { subScreen = MessagingSubScreen.Contacts },
                    onNext = {
                        subScreen = MessagingSubScreen.GroupFinalize(groupSelectedIds)
                    },
                    modifier = modifier
                )
            }
            is MessagingSubScreen.GroupFinalize -> {
                GroupFinalizeScreen(
                    selectedUserIds = currentSub.selectedIds,
                    allUsers = gwowContacts,
                    onBack = { subScreen = MessagingSubScreen.GroupSelectMembers },
                    onGroupCreated = { name, desc, memberIds ->
                        val groupId = "group_${System.currentTimeMillis()}"
                        val groupUser = User(
                            id = groupId,
                            username = name.lowercase().replace(" ", "_"),
                            name = name,
                            avatarUrl = "https://images.unsplash.com/photo-1522071820081-009f0129c71c?auto=format&fit=crop&w=400&q=80",
                            bio = desc.ifBlank { "Gwoup Plaspam • ${memberIds.size + 1} manm" }
                        )
                        createdConversations.add(
                            0,
                            Conversation(
                                id = groupId,
                                participant = groupUser,
                                lastMessage = desc.ifBlank { "Gwoup \"$name\" kreye" },
                                lastTimestamp = System.currentTimeMillis(),
                                unreadCount = 0,
                                isGroup = true,
                                groupMembersCount = memberIds.size + 1,
                                isOnline = true,
                                formattedTime = "kounye a"
                            )
                        )
                        subScreen = MessagingSubScreen.Conversations
                        onSelectConversation(groupId)
                    },
                    modifier = modifier
                )
            }
        }
    }

    previewAvatarUser?.let { targetUser ->
        val targetConv = remember(targetUser.id, allUnfilteredConversations) {
            allUnfilteredConversations.find { !it.isGroup && it.participant.id == targetUser.id }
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
        }
        var targetCustomInfo by remember(targetConv.id) {
            mutableStateOf(
                ChatDraftLocalStore.getContactCustomInfo(context, targetConv.id)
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
        val targetBgPreset = remember(targetBgSpec) {
            resolveChatBackgroundPreset(targetBgSpec)
        }

        ChatContactInfoModalSheet(
            conversation = targetConv,
            contactCustomInfo = targetCustomInfo,
            muteConfig = targetMuteConfig,
            phoneSyncState = targetPhoneSync,
            visibleMessages = emptyList(),
            favoriteMessageIds = emptySet(),
            lockedMessageIds = emptySet(),
            bgPreset = targetBgPreset,
            onDismiss = { previewAvatarUser = null },
            onOpenFullProfile = { u ->
                previewAvatarUser = null
                onOpenAuthorProfile?.invoke(u.id)
            },
            onStartChat = { u ->
                previewAvatarUser = null
                openOrCreateChatForUser(u)
            },
            onStartAudioCall = {
                previewAvatarUser = null
                Toast.makeText(context, "Apèl odyo konekte ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
            },
            onStartVideoCall = {
                previewAvatarUser = null
                Toast.makeText(context, "Apèl videyo nan kòmansman ak $targetEffectiveName...", Toast.LENGTH_SHORT).show()
            },
            onOpenSearchInChat = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenMuteModal = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenQrCodeScreen = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onOpenChangeBackground = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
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
                targetCustomInfo = ChatDraftLocalStore.toggleBlockContact(
                    context = context,
                    conversationId = targetConv.id
                )
            },
            onShareContactToChatOrExternal = { name, phone, _ ->
                previewAvatarUser = null
                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, "Kontak Plaspam: $name ($phone)")
                }
                context.startActivity(Intent.createChooser(shareIntent, "Pataje kontak $name"))
            },
            onOpenMediaViewer = { _, _ -> },
            onJumpToMessage = { _ -> },
            onRequestClearMessages = {
                previewAvatarUser = null
                openOrCreateChatForUser(targetUser)
            },
            onRequestDeleteConversation = {
                previewAvatarUser = null
                ChatDraftLocalStore.deleteEntireConversation(
                    context = context,
                    conversationId = targetConv.id,
                    allMessageIds = emptyList(),
                    resetCustomBackground = false
                )
                createdConversations.removeAll { it.id == targetConv.id }
                deletedConversationIds = ChatDraftLocalStore.getDeletedConversationIds(context)
                Toast.makeText(context, "Konvèsasyon ak $targetEffectiveName efase", Toast.LENGTH_SHORT).show()
            }
        )
    }
}
