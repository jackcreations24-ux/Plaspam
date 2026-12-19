package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.ConversationCategory
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.messaging.rememberMessagingViewModel
import com.zoutiw.plaspam.ui.components.StatusSubmissionPayload
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter

@Composable
fun ConversationListView(
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    currentUser: User,
    onSelectConversation: (String) -> Unit,
    onOpenContacts: () -> Unit = {},
    onPostStatus: (title: String, content: String) -> Unit,
    onPostStatusRich: ((StatusSubmissionPayload) -> Unit)? = null,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    onOpenStatus: ((String) -> Unit)? = null,
    onAvatarClick: ((User) -> Unit)? = null,
    onCameraOverlayVisibilityChanged: ((Boolean) -> Unit)? = null,
    onSetConversationsPinned: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onSetConversationsArchived: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onSetConversationsMuted: (Set<String>, Boolean) -> Unit = { _, _ -> },
    onDeleteConversationsForMe: (Set<String>) -> Unit = {},
    onDeleteAndResetConversationsForEveryone: (Set<String>) -> Unit = {},
    onEditStatus: ((StatusEditPayload) -> Unit)? = null,
    onDeleteStatus: ((String) -> Unit)? = null,
    messagingViewModel: MessagingViewModel = rememberMessagingViewModel(),
    modifier: Modifier = Modifier
) {
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(ConversationCategory.ALL) }
    var showCreateStatusSheet by remember { mutableStateOf(false) }
    var showInChatCameraOverlay by remember { mutableStateOf(false) }

    var selectedConversationIds by remember { mutableStateOf<Set<String>>(emptySet()) }
    var isViewingArchived by remember { mutableStateOf(false) }
    var showDeleteScopeDialog by remember { mutableStateOf(false) }
    val isSelectionMode = selectedConversationIds.isNotEmpty()

    BackHandler(enabled = isSelectionMode || isViewingArchived) {
        when {
            isSelectionMode -> selectedConversationIds = emptySet()
            isViewingArchived -> isViewingArchived = false
        }
    }

    LaunchedEffect(showInChatCameraOverlay) {
        onCameraOverlayVisibilityChanged?.invoke(showInChatCameraOverlay)
    }
    var pendingStatusShareUri by remember { mutableStateOf<Uri?>(null) }
    var pendingStatusShareMediaType by remember { mutableStateOf("IMAGE") }
    val plaspamContacts = remember { mutableStateListOf<User>() }
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val triggerCameraCapture: () -> Unit = {
        keyboardController?.hide()
        showInChatCameraOverlay = true
    }
    var viewingStatusId by remember { mutableStateOf<String?>(null) }
    val viewedStatusMap = remember { mutableStateMapOf<String, Boolean>() }
    var locallyPostedStatuses by remember { mutableStateOf<List<StatusItem>>(emptyList()) }

    val deletedConvIds by messagingViewModel.deletedConversationIds.collectAsStateWithLifecycle()
    val pinnedConvIds by messagingViewModel.pinnedConversationIds.collectAsStateWithLifecycle()
    val archivedConvIds by messagingViewModel.archivedConversationIds.collectAsStateWithLifecycle()
    val muteConfigsMap by messagingViewModel.muteConfigsMap.collectAsStateWithLifecycle()
    val draftsMap by messagingViewModel.draftsMap.collectAsStateWithLifecycle()
    val voiceDraftsMap by messagingViewModel.voiceDraftsMap.collectAsStateWithLifecycle()
    val contactCustomInfoMap by messagingViewModel.contactCustomInfoMap.collectAsStateWithLifecycle()

    val readStateVersion = messagingViewModel.readStateVersion()
    val effectiveConversations = remember(
        conversations, deletedConvIds, pinnedConvIds, archivedConvIds, muteConfigsMap, readStateVersion
    ) {
        messagingViewModel.applyReadState(conversations)
            .filter { it.id !in deletedConvIds }
            .map { conv ->
                val effectiveArchived = conv.id in archivedConvIds
                val effectivePinned = !effectiveArchived && (conv.id in pinnedConvIds)
                val effectivePinnedAt = if (effectivePinned) {
                    messagingViewModel.getConversationPinnedAtMs(conv.id)
                        .takeIf { it > 0L } ?: conv.pinnedAtMs
                } else {
                    0L
                }
                val effectiveMuted = (muteConfigsMap[conv.id]
                    ?: messagingViewModel.getConversationMuteConfig(conv.id, conv.isMuted))
                    .isCurrentlyActive()
                conv.copy(
                    isPinned = effectivePinned,
                    pinnedAtMs = effectivePinnedAt,
                    isArchived = effectiveArchived,
                    isMuted = effectiveMuted
                )
            }
            .sortedWith(
                compareByDescending<Conversation> { it.isPinned }
                    .thenByDescending { if (it.isPinned) it.pinnedAtMs else 0L }
                    .thenByDescending { it.lastTimestamp }
            )
    }

    val activeConversations = remember(effectiveConversations) { effectiveConversations.filter { !it.isArchived } }
    val archivedConversations = remember(effectiveConversations) { effectiveConversations.filter { it.isArchived } }
    val unreadArchivedCount = remember(archivedConversations) { archivedConversations.count { it.unreadCount > 0 } }
    val effectiveStatuses = remember(statuses, locallyPostedStatuses) {
        val existingIds = statuses.map { it.id }.toSet()
        locallyPostedStatuses.filter { it.id !in existingIds } + statuses
    }
    val totalUnreadCount = remember(activeConversations) { activeConversations.sumOf { it.unreadCount } }

    val filteredConversations = remember(activeConversations, searchQuery, selectedCategory) {
        activeConversations.filter { conv ->
            val matchesCategory = when (selectedCategory) {
                ConversationCategory.ALL -> true
                ConversationCategory.UNREAD -> conv.unreadCount > 0
                ConversationCategory.PRIVATE -> !conv.isGroup
                ConversationCategory.GROUPS -> conv.isGroup
                ConversationCategory.PINNED -> conv.isPinned
            }
            val cleanPreview = ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
                rawText = conv.lastMessage,
                mediaType = conv.messageType.name
            )
            val matchesQuery = if (searchQuery.isBlank()) true else {
                conv.participant.name.contains(searchQuery, ignoreCase = true) ||
                    cleanPreview.contains(searchQuery, ignoreCase = true) ||
                    conv.participant.username.contains(searchQuery, ignoreCase = true)
            }
            matchesCategory && matchesQuery
        }
    }

    val visibleSelectionPool = if (isViewingArchived) archivedConversations else filteredConversations
    val visibleSelectionPoolIds = remember(visibleSelectionPool) { visibleSelectionPool.map { it.id }.toSet() }
    LaunchedEffect(visibleSelectionPoolIds, isViewingArchived) {
        if (selectedConversationIds.isNotEmpty()) {
            val pruned = selectedConversationIds.intersect(visibleSelectionPoolIds)
            if (pruned != selectedConversationIds) selectedConversationIds = pruned
        }
    }

    val selectedConversations = remember(visibleSelectionPool, selectedConversationIds) {
        visibleSelectionPool.filter { it.id in selectedConversationIds }
    }
    val allSelectedPinned = remember(selectedConversations) {
        selectedConversations.isNotEmpty() && selectedConversations.all { it.isPinned }
    }
    val allSelectedMuted = remember(selectedConversations) {
        selectedConversations.isNotEmpty() && selectedConversations.all { it.isMuted }
    }

    val toggleConversationSelection: (String) -> Unit = { convId ->
        selectedConversationIds = if (convId in selectedConversationIds) {
            selectedConversationIds - convId
        } else {
            selectedConversationIds + convId
        }
    }
    val handleConversationTap: (Conversation) -> Unit = { conv ->
        if (isSelectionMode) {
            toggleConversationSelection(conv.id)
        } else {
            messagingViewModel.markConversationRead(conv.id)
            onSelectConversation(conv.id)
        }
    }

    val listState = rememberLazyListState()
    val isScrolled by remember {
        derivedStateOf { listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 20 }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            val headerMode = when {
                isSelectionMode -> 2
                isViewingArchived -> 1
                else -> 0
            }
            AnimatedContent(
                targetState = headerMode,
                transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(150)) },
                label = "chat_list_header_mode"
            ) { mode ->
                when (mode) {
                    2 -> ConversationSelectionActionHeader(
                        allSelectedPinned = allSelectedPinned,
                        allSelectedMuted = allSelectedMuted,
                        isArchivedView = isViewingArchived,
                        onCloseSelection = { selectedConversationIds = emptySet() },
                        onTogglePin = {
                            val ids = selectedConversationIds
                            val nextPinned = !allSelectedPinned
                            onSetConversationsPinned(ids, nextPinned)
                            selectedConversationIds = emptySet()
                            Toast.makeText(
                                context,
                                if (nextPinned) "Konvèsasyon epengle" else "Epengle retire",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onToggleMute = {
                            val ids = selectedConversationIds
                            val nextMuted = !allSelectedMuted
                            onSetConversationsMuted(ids, nextMuted)
                            selectedConversationIds = emptySet()
                            Toast.makeText(
                                context,
                                if (nextMuted) "Konvèsasyon mete an silans" else "Silans retire",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onToggleArchive = {
                            val ids = selectedConversationIds
                            val nextArchived = !isViewingArchived
                            onSetConversationsArchived(ids, nextArchived)
                            selectedConversationIds = emptySet()
                            if (isViewingArchived && archivedConversations.size <= ids.size) {
                                isViewingArchived = false
                            }
                            Toast.makeText(
                                context,
                                if (nextArchived) "Konvèsasyon achive" else "Konvèsasyon retire nan achiv",
                                Toast.LENGTH_SHORT
                            ).show()
                        },
                        onRequestDelete = {
                            if (selectedConversationIds.isNotEmpty()) showDeleteScopeDialog = true
                        }
                    )
                    1 -> ArchivedConversationsHeader(
                        archivedCount = archivedConversations.size,
                        onBack = { isViewingArchived = false }
                    )
                    else -> ChatListHeader(
                        isScrolled = isScrolled,
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        selectedCategory = selectedCategory,
                        onSelectCategory = { selectedCategory = it },
                        totalUnreadCount = totalUnreadCount,
                        onCameraClick = triggerCameraCapture,
                        onNewChatClick = onOpenContacts
                    )
                }
            }

            ConversationListLazyBody(
                listState = listState,
                isViewingArchived = isViewingArchived,
                archivedConversations = archivedConversations,
                unreadArchivedCount = unreadArchivedCount,
                filteredConversations = filteredConversations,
                effectiveStatuses = effectiveStatuses,
                currentUser = currentUser,
                viewedStatusMap = viewedStatusMap,
                searchQuery = searchQuery,
                selectedCategory = selectedCategory,
                selectedConversationIds = selectedConversationIds,
                isSelectionMode = isSelectionMode,
                onExitArchived = { isViewingArchived = false },
                onEnterArchived = {
                    selectedConversationIds = emptySet()
                    isViewingArchived = true
                },
                onAddStatus = { showCreateStatusSheet = true },
                onSelectStatus = { statId ->
                    viewedStatusMap[statId] = true
                    if (onOpenStatus != null) onOpenStatus(statId) else viewingStatusId = statId
                },
                onResetFilters = {
                    searchQuery = ""
                    selectedCategory = ConversationCategory.ALL
                },
                onConversationTap = handleConversationTap,
                onConversationLongClick = toggleConversationSelection,
                onAvatarClick = onAvatarClick,
                customInfoProvider = { convId ->
                    contactCustomInfoMap[convId] ?: messagingViewModel.getContactCustomInfo(convId)
                },
                draftProvider = { convId ->
                    draftsMap[convId] ?: messagingViewModel.getDraft(convId)
                },
                voiceDraftProvider = { convId ->
                    voiceDraftsMap[convId] ?: messagingViewModel.getVoiceDraft(convId)
                }
            )
        }

        ConversationListOverlays(
            context = context,
            currentUser = currentUser,
            effectiveStatuses = effectiveStatuses,
            archivedConversations = archivedConversations,
            plaspamContacts = plaspamContacts,
            commentsMap = commentsMap,
            selectedConversationIds = selectedConversationIds,
            isViewingArchived = isViewingArchived,
            showDeleteScopeDialog = showDeleteScopeDialog,
            viewingStatusId = viewingStatusId,
            showCreateStatusSheet = showCreateStatusSheet,
            showInChatCameraOverlay = showInChatCameraOverlay,
            pendingStatusShareUri = pendingStatusShareUri,
            pendingStatusShareMediaType = pendingStatusShareMediaType,
            onOpenStatus = onOpenStatus,
            onPostStatus = onPostStatus,
            onPostStatusRich = onPostStatusRich,
            onAddComment = onAddComment,
            onLikeComment = onLikeComment,
            onReactComment = onReactComment,
            onDeleteConversationsForMe = onDeleteConversationsForMe,
            onDeleteAndResetConversationsForEveryone = onDeleteAndResetConversationsForEveryone,
            onEditStatus = onEditStatus,
            onDeleteStatus = onDeleteStatus,
            onDismissDeleteDialog = { showDeleteScopeDialog = false },
            onClearSelection = { selectedConversationIds = emptySet() },
            onExitArchivedIfNeeded = { isViewingArchived = false },
            onDismissStatusViewer = { viewingStatusId = null },
            onMarkStatusViewed = { id -> viewedStatusMap[id] = true },
            onPrependLocalStatus = { richStatus -> locallyPostedStatuses = listOf(richStatus) + locallyPostedStatuses },
            onUpdateLocalStatus = { payload ->
                locallyPostedStatuses = locallyPostedStatuses.map { item ->
                    if (item.id == payload.statusId) {
                        item.copy(
                            title = payload.title,
                            content = payload.content,
                            mediaUrl = payload.mediaUrl,
                            backgroundGradientIndex = payload.backgroundGradientIndex,
                            categoryBadge = payload.categoryBadge,
                            privacyAudience = payload.privacyAudience,
                            fontStyleIndex = payload.fontStyleIndex,
                            textAlignIndex = payload.textAlignIndex
                        )
                    } else item
                }
            },
            onRemoveLocalStatus = { statusId -> locallyPostedStatuses = locallyPostedStatuses.filterNot { it.id == statusId } },
            onDismissCreateStatusSheet = { showCreateStatusSheet = false },
            onDismissCameraOverlay = { showInChatCameraOverlay = false },
            onCaptureCameraMedia = { uri, type ->
                showInChatCameraOverlay = false
                pendingStatusShareUri = uri
                pendingStatusShareMediaType = type
            },
            onDismissPendingStatusShare = { pendingStatusShareUri = null }
        )
    }
}
