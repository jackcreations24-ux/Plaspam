package com.zoutiw.plaspam

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveableStateHolder
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.fragment.app.FragmentActivity
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.playback.PlaybackUiState
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.components.PlaspamSearchContent
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.ui.screens.FeedScreen
import com.zoutiw.plaspam.ui.screens.KnowledgeScreen
import com.zoutiw.plaspam.ui.screens.MessagingScreen
import com.zoutiw.plaspam.ui.screens.NotificationsScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun PlaspamTabRouterContent(
    activity: FragmentActivity,
    navController: PlaspamNavController,
    authViewModel: AuthViewModel,
    authState: AuthUiState,
    repository: PlaspamRepository,
    firestoreRepository: PlaspamFirestoreRepository?,
    playbackViewModel: PlaybackViewModel,
    playbackState: PlaybackUiState,
    settingsManager: SettingsManager?,
    appSettings: AppSettings,
    visiblePosts: List<Post>,
    allPosts: List<Post>,
    commentsMap: Map<String, List<Comment>>,
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    notifications: List<NotificationItem>,
    followingIds: Set<String>,
    currentUser: User,
    personalAutoReplyConfig: PersonalAutoReplyConfig,
    liveSessions: List<LiveRoomSession>,
    activeMessages: List<Message>,
    isInitialLoading: Boolean,
    isSearchActive: Boolean,
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    onSearchActiveChange: (Boolean) -> Unit,
    onShowVoiceSearchDialog: () -> Unit,
    isSettingsOpen: Boolean,
    onSettingsOpenChange: (Boolean) -> Unit,
    isPrivacySettingsOpen: Boolean,
    onPrivacySettingsOpenChange: (Boolean) -> Unit,
    isAccountPasswordOpen: Boolean,
    onAccountPasswordOpenChange: (Boolean) -> Unit,
    isAccountRecoveryOpen: Boolean,
    onAccountRecoveryOpenChange: (Boolean) -> Unit,
    isPersonalAutoReplyOpen: Boolean,
    onPersonalAutoReplyOpenChange: (Boolean) -> Unit,
    showCreateKnowledgeInFeed: Boolean,
    onShowCreateKnowledgeInFeedChange: (Boolean) -> Unit,
    activeConversationId: String?,
    onActiveConversationIdChange: (String?) -> Unit,
    onViewingStatusIdChange: (String?) -> Unit,
    onActiveLiveRoomIdChange: (String?) -> Unit,
    onStudioBoardOpenChange: (Boolean) -> Unit,
    onBarsVisibleChange: (Boolean) -> Unit,
    onChatCameraOverlayActiveChange: (Boolean) -> Unit,
    onEditProfileSheetChanged: (Boolean) -> Unit,
    onSharePost: (Post) -> Unit,
    onLogout: () -> Unit,
    coroutineScope: CoroutineScope
) {
    val hasSettingsOverlay = isPersonalAutoReplyOpen || isAccountPasswordOpen ||
        isAccountRecoveryOpen || isPrivacySettingsOpen || isSettingsOpen
    when {
        hasSettingsOverlay -> PlaspamSettingsOverlayRouter(
            activity = activity,
            authViewModel = authViewModel,
            authState = authState,
            repository = repository,
            settingsManager = settingsManager,
            appSettings = appSettings,
            currentUser = currentUser,
            personalAutoReplyConfig = personalAutoReplyConfig,
            isSettingsOpen = isSettingsOpen,
            onSettingsOpenChange = onSettingsOpenChange,
            isPrivacySettingsOpen = isPrivacySettingsOpen,
            onPrivacySettingsOpenChange = onPrivacySettingsOpenChange,
            isAccountPasswordOpen = isAccountPasswordOpen,
            onAccountPasswordOpenChange = onAccountPasswordOpenChange,
            isAccountRecoveryOpen = isAccountRecoveryOpen,
            onAccountRecoveryOpenChange = onAccountRecoveryOpenChange,
            isPersonalAutoReplyOpen = isPersonalAutoReplyOpen,
            onPersonalAutoReplyOpenChange = onPersonalAutoReplyOpenChange,
            onLogout = onLogout
        )
        isSearchActive -> Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.35f))
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() }
                ) { onSearchActiveChange(false); onSearchQueryChange("") }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable(indication = null, interactionSource = remember { MutableInteractionSource() }) {}
            ) {
                PlaspamSearchContent(
                    posts = visiblePosts,
                    searchQuery = searchQuery,
                    onSearchQueryChange = onSearchQueryChange,
                    onSelectPost = { p ->
                        onSearchActiveChange(false)
                        if (p.type == PostType.VIDEO) playbackViewModel.playPost(p, startInWatchMode = true)
                        else navController.navigateToTab(PlaspamDestination.FEED)
                    },
                    onSelectKnowledge = {
                        onSearchActiveChange(false)
                        navController.navigateToTab(PlaspamDestination.KNOWLEDGE)
                    },
                    onSelectAuthor = { authorId ->
                        onSearchActiveChange(false)
                        navController.openAuthorProfile(authorId)
                    },
                    onOpenVoiceSearch = onShowVoiceSearchDialog,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }
        else -> {
            val saveableStateHolder = rememberSaveableStateHolder()
            AnimatedContent(
                targetState = navController.currentDestination,
                transitionSpec = { fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180)) },
                label = "main_screen_tab_transition",
                modifier = Modifier.fillMaxSize()
            ) { destination ->
                saveableStateHolder.SaveableStateProvider(key = destination.name) {
                    when (destination) {
                        PlaspamDestination.FEED -> FeedScreen(
                            posts = visiblePosts,
                            commentsMap = commentsMap,
                            onLike = { p -> coroutineScope.launch { repository.toggleLike(p.id, p.isLiked, p.likesCount) } },
                            onSave = { p -> coroutineScope.launch { repository.toggleSave(p.id, p.isSaved) } },
                            onShare = onSharePost,
                            onFollowAuthor = { authorId, isFollowing -> coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) } },
                            onOpenWatchMode = { p ->
                                coroutineScope.launch { repository.recordInteraction(p.id, 3.5f) }
                                playbackViewModel.playPost(p, startInWatchMode = true)
                            },
                            onOpenKnowledge = { p ->
                                coroutineScope.launch { repository.recordInteraction(p.id, 3.0f) }
                                navController.navigateToTab(PlaspamDestination.KNOWLEDGE)
                            },
                            onOpenAuthorProfile = { navController.openAuthorProfile(it) },
                            onAddComment = { postId, text, parentId -> coroutineScope.launch { repository.addComment(postId, text, parentId) } },
                            onLikeComment = { postId, commentId -> repository.likeComment(postId, commentId) },
                            onReactComment = { postId, commentId, reaction -> repository.reactToComment(postId, commentId, reaction) },
                            isLoading = isInitialLoading,
                            currentUser = currentUser,
                            onCreateKnowledge = { title, content, price, category, tags ->
                                coroutineScope.launch { repository.createKnowledgePost(title, content, price, category, tags) }
                            },
                            onCreatePost = { title, content, mediaUrl, type, tags, price ->
                                coroutineScope.launch {
                                    if (type == PostType.KNOWLEDGE || price > 0.0) {
                                        repository.createKnowledgePost(title, content, price, "Masterclass Dijital", tags, mediaUrl)
                                    } else {
                                        repository.createGeneralPost(title, content, mediaUrl, type, tags, price)
                                    }
                                }
                            },
                            liveSessions = liveSessions,
                            onOpenLiveRoom = { roomId -> playbackViewModel.closeMiniPlayer(); onActiveLiveRoomIdChange(roomId) },
                            onOpenLiveRoomForPost = { livePost ->
                                playbackViewModel.closeMiniPlayer()
                                onActiveLiveRoomIdChange(repository.getOrCreateLiveRoomForPost(livePost).id)
                            },
                            onStartLiveBroadcast = { title, description, topicTag ->
                                coroutineScope.launch {
                                    playbackViewModel.closeMiniPlayer()
                                    val newRoom = repository.startHostLiveSession(title, description, topicTag)
                                    onActiveLiveRoomIdChange(newRoom.id)
                                }
                            },
                            requestOpenCreateKnowledge = showCreateKnowledgeInFeed,
                            onResetCreateKnowledgeRequest = { onShowCreateKnowledgeInFeedChange(false) },
                            onShowBarsChanged = onBarsVisibleChange,
                            activeVideoPostId = playbackState.activePost?.id,
                            isVideoPlayingInline = playbackState.isInlineFeedPlayback && !playbackState.isMiniPlayerActive && !playbackState.isInWatchMode,
                            isVideoMuted = playbackState.isMuted,
                            currentVideoPositionMs = playbackState.currentPositionMs,
                            currentVideoDurationMs = playbackState.durationMs,
                            onAutoPlayVideo = { playbackViewModel.playFeedInline(it) },
                            onStopAutoPlayVideo = { playbackViewModel.stopFeedInlinePlayback() },
                            onToggleVideoMute = { playbackViewModel.toggleMute() },
                            onSeekVideoTo = { p, targetMs ->
                                if (playbackState.activePost?.id != p.id) playbackViewModel.playFeedInline(p)
                                playbackViewModel.seekTo(targetMs)
                            },
                            onAttachPlayerView = { playbackViewModel.attachPlayerView(it) },
                            onDetachPlayerView = { playbackViewModel.detachPlayerView(it) }
                        )
                        PlaspamDestination.KNOWLEDGE -> KnowledgeScreen(
                            posts = visiblePosts,
                            onPurchaseKnowledge = { post -> coroutineScope.launch { repository.purchaseKnowledge(post) } },
                            onCreateKnowledge = { title, content, price, category, tags ->
                                coroutineScope.launch { repository.createKnowledgePost(title, content, price, category, tags) }
                            }
                        )
                        PlaspamDestination.MESSAGES -> MessagingScreen(
                            conversations = conversations,
                            statuses = statuses,
                            onCameraOverlayVisibilityChanged = onChatCameraOverlayActiveChange,
                            activeConversationId = activeConversationId,
                            messages = activeMessages,
                            currentUser = currentUser,
                            onSelectConversation = { convId ->
                                onActiveConversationIdChange(convId)
                                coroutineScope.launch { repository.markConversationAsRead(convId) }
                            },
                            onEnsureConversation = { repository.ensureDirectConversation(it) },
                            onBackToList = { onActiveConversationIdChange(null) },
                            onSendMessage = { convId, text, mediaUrl, mediaType, isOutgoing ->
                                coroutineScope.launch { repository.sendMessage(convId, text, mediaUrl, mediaType, isOutgoing) }
                            },
                            onRetryMessage = { msgId ->
                                coroutineScope.launch { repository.retryMessage(msgId, activeConversationId ?: "") }
                            },
                            onMarkConversationRead = { convId -> coroutineScope.launch { repository.markConversationAsRead(convId) } },
                            onTypingChanged = { convId, isTyping -> coroutineScope.launch { repository.setTypingStatus(convId, isTyping) } },
                            onPostStatus = { title, content -> coroutineScope.launch { repository.postUsefulIdea(title, content) } },
                            onPostStatusRich = { payload ->
                                coroutineScope.launch {
                                    repository.postUsefulIdea(
                                        payload.title, payload.content, payload.mediaUrl, payload.mediaType,
                                        payload.backgroundGradientIndex, payload.audioTrackTitle, payload.audioTrackUri,
                                        payload.categoryBadge, payload.privacyAudience, payload.durationHours,
                                        payload.fontStyleIndex, payload.textAlignIndex, payload.giftId,
                                        payload.stickerId, payload.voiceDurationSeconds
                                    )
                                }
                            },
                            commentsMap = commentsMap,
                            onAddComment = { postId, text, parentId -> coroutineScope.launch { repository.addComment(postId, text, parentId) } },
                            onLikeComment = { postId, commentId -> repository.likeComment(postId, commentId) },
                            onReactComment = { postId, commentId, reaction -> repository.reactToComment(postId, commentId, reaction) },
                            onOpenStatus = { onViewingStatusIdChange(it) },
                            onOpenAuthorProfile = { authorId ->
                                onActiveConversationIdChange(null)
                                navController.openAuthorProfile(authorId)
                            },
                            subScreenOverride = navController.messagingSubScreen,
                            onSubScreenChange = { navController.messagingSubScreen = it },
                            groupSelectedIdsOverride = navController.messagingGroupSelectedIds,
                            onGroupSelectedIdsChange = { navController.messagingGroupSelectedIds = it },
                            onEditStatus = { payload ->
                                coroutineScope.launch {
                                    repository.updateStatus(
                                        payload.statusId, payload.title, payload.content, payload.mediaUrl,
                                        payload.backgroundGradientIndex, payload.categoryBadge, payload.privacyAudience,
                                        payload.fontStyleIndex, payload.textAlignIndex
                                    )
                                }
                            },
                            onDeleteStatus = { statusId -> coroutineScope.launch { repository.deleteStatus(statusId) } },
                            personalAutoReplyEnabled = personalAutoReplyConfig.enabled,
                            onOpenPersonalAutoReply = { onPersonalAutoReplyOpenChange(true) },
                            onFollowAuthor = { authorId, isFollowing -> coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) } },
                            onSetConversationsPinned = { ids, pinned -> repository.setConversationsPinned(ids, pinned) },
                            onSetConversationsArchived = { ids, archived -> repository.setConversationsArchived(ids, archived) },
                            onSetConversationsMuted = { ids, muted -> repository.setConversationsMuted(ids, muted) },
                            onDeleteConversationsForMe = { ids ->
                                if (activeConversationId != null && activeConversationId in ids) onActiveConversationIdChange(null)
                                coroutineScope.launch { repository.deleteConversationsForMe(ids) }
                            },
                            onDeleteAndResetConversationsForEveryone = { ids ->
                                if (activeConversationId != null && activeConversationId in ids) onActiveConversationIdChange(null)
                                coroutineScope.launch { repository.deleteAndResetConversationsForEveryone(ids) }
                            }
                        )
                        PlaspamDestination.NOTIFICATIONS -> NotificationsScreen(
                            notifications = notifications,
                            onSelectNotification = { notif ->
                                coroutineScope.launch { repository.markNotificationRead(notif.id) }
                                when (notif.type) {
                                    NotificationType.MESSAGE -> {
                                        notif.targetId.takeIf { it.isNotBlank() }?.let { targetConvId ->
                                            onActiveConversationIdChange(targetConvId)
                                            coroutineScope.launch { repository.markConversationAsRead(targetConvId) }
                                        }
                                        navController.navigateToTab(PlaspamDestination.MESSAGES)
                                    }
                                    NotificationType.PURCHASE -> navController.navigateToTab(PlaspamDestination.KNOWLEDGE)
                                    NotificationType.LIKE, NotificationType.COMMENT -> {
                                        val target = allPosts.find { it.id == notif.targetId }
                                        if (target != null && target.type == PostType.VIDEO) playbackViewModel.playPost(target, startInWatchMode = true)
                                        else navController.navigateToTab(PlaspamDestination.FEED)
                                    }
                                    NotificationType.FOLLOW -> {
                                        val followAuthorId = notif.targetId.ifBlank { notif.senderId }.takeIf { it.isNotBlank() }
                                        if (followAuthorId != null) navController.openAuthorProfile(followAuthorId)
                                        else navController.navigateToTab(PlaspamDestination.PROFILE)
                                    }
                                }
                            },
                            onMarkAllRead = { coroutineScope.launch { repository.markAllNotificationsRead() } },
                            onMarkNotificationRead = { notif -> coroutineScope.launch { repository.markNotificationRead(notif.id) } }
                        )
                        PlaspamDestination.PROFILE -> PlaspamProfileTabHost(
                            targetAuthorId = navController.currentAuthorId,
                            currentUser = currentUser,
                            allPosts = allPosts,
                            conversations = conversations,
                            statuses = statuses,
                            notifications = notifications,
                            followingIds = followingIds,
                            commentsMap = commentsMap,
                            liveSessions = liveSessions,
                            isInitialLoading = isInitialLoading,
                            authState = authState,
                            authViewModel = authViewModel,
                            settingsManager = settingsManager,
                            appSettings = appSettings,
                            repository = repository,
                            firestoreRepository = firestoreRepository,
                            playbackViewModel = playbackViewModel,
                            navController = navController,
                            onOpenSettings = { onSettingsOpenChange(true) },
                            onOpenPrivacySettings = { onPrivacySettingsOpenChange(true) },
                            onOpenStudioBoard = { onStudioBoardOpenChange(true) },
                            onEditProfileSheetChanged = onEditProfileSheetChanged,
                            onSharePost = onSharePost,
                            onLogout = onLogout,
                            coroutineScope = coroutineScope
                        )
                    }
                }
            }
        }
    }
}
