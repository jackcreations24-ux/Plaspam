package com.zoutiw.plaspam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.playback.PlaybackUiState
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.ui.screens.LiveEndSummaryScreen
import com.zoutiw.plaspam.ui.screens.LiveRoomsScreen
import com.zoutiw.plaspam.ui.screens.LiveStudioRoomScreen
import com.zoutiw.plaspam.ui.screens.PlaspamStatusFeedScreen
import com.zoutiw.plaspam.ui.screens.ProfilePayoutSetupScreen
import com.zoutiw.plaspam.ui.screens.ProfileStudioBoardScreen
import com.zoutiw.plaspam.ui.screens.WatchModeScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
internal fun PlaspamFullScreenModalHost(
    isLiveRoomsOpen: Boolean,
    onDismissLiveRooms: () -> Unit,
    showCreateLiveFromRoomsSheet: Boolean,
    onShowCreateLiveFromRoomsSheetChange: (Boolean) -> Unit,
    isLiveSummaryOpen: Boolean,
    onDismissLiveSummary: () -> Unit,
    lastEndedLiveSession: LiveRoomSession?,
    onLastEndedLiveSessionChange: (LiveRoomSession?) -> Unit,
    activeLiveRoomId: String?,
    onActiveLiveRoomIdChange: (String?) -> Unit,
    onShowLiveSummary: (Boolean) -> Unit,
    isPayoutSetupOpen: Boolean,
    onDismissPayoutSetup: () -> Unit,
    isStudioBoardOpen: Boolean,
    onDismissStudioBoard: () -> Unit,
    onOpenPayoutSetup: () -> Unit,
    savedPaymentMethod: String,
    onSavedPaymentMethodChange: (String) -> Unit,
    currentUser: User,
    posts: List<Post>,
    commentsMap: Map<String, List<Comment>>,
    conversations: List<Conversation>,
    liveSessions: List<LiveRoomSession>,
    repository: PlaspamRepository,
    playbackViewModel: PlaybackViewModel,
    playbackState: PlaybackUiState,
    settingsManager: SettingsManager?,
    navController: PlaspamNavController,
    activeSharePost: Post?,
    onActiveSharePostChange: (Post?) -> Unit,
    onNavigateToChatFromShare: (String) -> Unit,
    coroutineScope: CoroutineScope
): Boolean {
    if (isLiveRoomsOpen) {
        LiveRoomsScreen(
            currentUser = currentUser,
            liveSessions = liveSessions,
            onBack = onDismissLiveRooms,
            onOpenLiveRoom = { roomId ->
                onDismissLiveRooms()
                onActiveLiveRoomIdChange(roomId)
            },
            onGoLiveStudio = { onShowCreateLiveFromRoomsSheetChange(true) },
            modifier = Modifier.fillMaxSize()
        )
        if (showCreateLiveFromRoomsSheet) {
            CreatePostBottomSheet(
                currentUser = currentUser,
                initialType = PostType.LIVE,
                onPublishPost = { title, content, price, _, tags, mediaUrl, type ->
                    coroutineScope.launch {
                        repository.createGeneralPost(title, content, mediaUrl, type, tags, price)
                    }
                    onShowCreateLiveFromRoomsSheetChange(false)
                    onDismissLiveRooms()
                },
                onStartLiveBroadcast = { title, description, topicTag ->
                    coroutineScope.launch {
                        playbackViewModel.closeMiniPlayer()
                        val newRoom = repository.startHostLiveSession(title, description, topicTag)
                        onShowCreateLiveFromRoomsSheetChange(false)
                        onDismissLiveRooms()
                        onActiveLiveRoomIdChange(newRoom.id)
                    }
                },
                onDismiss = { onShowCreateLiveFromRoomsSheetChange(false) }
            )
        }
        return true
    }

    if (isLiveSummaryOpen) {
        val elapsedMinutes = lastEndedLiveSession?.let {
            (((System.currentTimeMillis() - it.startedAtMs).coerceAtLeast(60_000L)) / 60_000L).toInt()
        } ?: 0
        LiveEndSummaryScreen(
            totalViewers = lastEndedLiveSession?.viewerCount ?: 0,
            peakViewers = lastEndedLiveSession?.peakViewerCount ?: 0,
            diamondsEarned = lastEndedLiveSession?.totalDiamondsEarned ?: 0,
            durationMinutes = elapsedMinutes,
            onDismiss = onDismissLiveSummary,
            modifier = Modifier.fillMaxSize()
        )
        return true
    }

    activeLiveRoomId?.let { currentRoomId ->
        LiveStudioRoomScreen(
            roomId = currentRoomId,
            repository = repository,
            onCloseRoom = {
                val endedSession = liveSessions.find { it.id == currentRoomId }
                onLastEndedLiveSessionChange(endedSession)
                val shouldShowSummary = endedSession?.isHostBroadcast == true
                onActiveLiveRoomIdChange(null)
                onShowLiveSummary(shouldShowSummary)
            },
            onOpenUserProfile = { userId ->
                onActiveLiveRoomIdChange(null)
                navController.openAuthorProfile(userId)
            },
            modifier = Modifier.fillMaxSize()
        )
        return true
    }

    if (isPayoutSetupOpen) {
        ProfilePayoutSetupScreen(
            currentUser = currentUser,
            onBack = onDismissPayoutSetup,
            onSavePaymentMethod = { methodType, details ->
                val formattedMethod = "$methodType ($details)"
                onSavedPaymentMethodChange(formattedMethod)
                settingsManager?.setPayoutMethod(currentUser.id, formattedMethod)
                coroutineScope.launch { repository.notifyPayoutProcessed(formattedMethod) }
            },
            modifier = Modifier.fillMaxSize()
        )
        return true
    }

    if (isStudioBoardOpen) {
        ProfileStudioBoardScreen(
            currentUser = currentUser,
            userPosts = posts.filter { it.author.id == currentUser.id }.map { it.copy(author = currentUser) },
            onBack = onDismissStudioBoard,
            onEditPost = { post, title, content, _ ->
                coroutineScope.launch { repository.updatePost(post.id, title, content) }
            },
            onEditPostAdvanced = { post, title, content, thumb, price, tags, _, _ ->
                coroutineScope.launch { repository.updatePostAdvanced(post.id, title, content, thumb, price, tags) }
            },
            onDeletePost = { post ->
                coroutineScope.launch { repository.deletePost(post.id) }
            },
            onToggleVisibility = { },
            onOpenPayoutSetup = onOpenPayoutSetup,
            savedPaymentMethod = savedPaymentMethod,
            liveSessions = liveSessions,
            modifier = Modifier.fillMaxSize()
        )
        return true
    }

    val watchTargetPost = playbackState.activePost
    if (playbackState.isInWatchMode && watchTargetPost != null) {
        val activePost = posts.find { it.id == watchTargetPost.id } ?: watchTargetPost
        WatchModeScreen(
            post = activePost,
            allRecommendedPosts = posts,
            comments = commentsMap[activePost.id] ?: emptyList(),
            playbackViewModel = playbackViewModel,
            currentUser = currentUser,
            onBack = { playbackViewModel.minimizeToMiniPlayer() },
            onLike = { p ->
                val newLiked = !p.isLiked
                val newCount = if (newLiked) p.likesCount + 1 else (p.likesCount - 1).coerceAtLeast(0)
                playbackViewModel.updateActivePost { curr ->
                    if (curr.id == p.id) curr.copy(isLiked = newLiked, likesCount = newCount) else curr
                }
                coroutineScope.launch { repository.toggleLike(p.id, p.isLiked, p.likesCount) }
            },
            onSave = { p ->
                val newSaved = !p.isSaved
                playbackViewModel.updateActivePost { curr ->
                    if (curr.id == p.id) curr.copy(isSaved = newSaved) else curr
                }
                coroutineScope.launch { repository.toggleSave(p.id, p.isSaved) }
            },
            onShare = { p -> onActiveSharePostChange(p) },
            onFollowAuthor = { authorId, isFollowing ->
                val newFollowing = !isFollowing
                playbackViewModel.updateActivePost { curr ->
                    if (curr.author.id == authorId) curr.copy(author = curr.author.copy(isFollowing = newFollowing)) else curr
                }
                coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) }
            },
            onAddComment = { postId, text, parentId ->
                playbackViewModel.updateActivePost { curr ->
                    if (curr.id == postId) curr.copy(commentsCount = curr.commentsCount + 1) else curr
                }
                coroutineScope.launch { repository.addComment(postId, text, parentId) }
            },
            onLikeComment = { commentId -> repository.likeComment(activePost.id, commentId) },
            onReactComment = { commentId, reaction -> repository.reactToComment(activePost.id, commentId, reaction) },
            commentsMap = commentsMap,
            onLikeCommentForPost = { postId, commentId -> repository.likeComment(postId, commentId) },
            onReactCommentForPost = { postId, commentId, reaction -> repository.reactToComment(postId, commentId, reaction) },
            onSelectRecommendedPost = { recPost ->
                if (recPost.type == PostType.KNOWLEDGE) {
                    playbackViewModel.minimizeToMiniPlayer()
                    navController.navigateToTab(PlaspamDestination.KNOWLEDGE)
                } else {
                    playbackViewModel.playPost(recPost, startInWatchMode = true)
                }
            },
            onOpenKnowledge = {
                playbackViewModel.minimizeToMiniPlayer()
                navController.navigateToTab(PlaspamDestination.KNOWLEDGE)
            },
            onOpenAuthorProfile = { authorId ->
                playbackViewModel.setInWatchMode(false)
                navController.openAuthorProfile(authorId)
            }
        )

        activeSharePost?.let { sharePost ->
            PlaspamShareSheetHost(
                sharePost = sharePost,
                conversations = conversations,
                repository = repository,
                coroutineScope = coroutineScope,
                onNavigateToChat = onNavigateToChatFromShare,
                onDismiss = { onActiveSharePostChange(null) }
            )
        }
        return true
    }

    return false
}

@Composable
internal fun PlaspamStatusAndShareOverlays(
    viewingStatusId: String?,
    onDismissStatusViewer: () -> Unit,
    statuses: List<StatusItem>,
    commentsMap: Map<String, List<Comment>>,
    conversations: List<Conversation>,
    currentUser: User,
    repository: PlaspamRepository,
    navController: PlaspamNavController,
    activeSharePost: Post?,
    onActiveSharePostChange: (Post?) -> Unit,
    onNavigateToChatFromShare: (String) -> Unit,
    coroutineScope: CoroutineScope
) {
    AnimatedVisibility(
        visible = viewingStatusId != null,
        enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(320, easing = FastOutSlowInEasing)) +
            fadeIn(animationSpec = tween(250)),
        exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(280, easing = FastOutSlowInEasing)) +
            fadeOut(animationSpec = tween(200))
    ) {
        if (viewingStatusId != null) {
            PlaspamStatusFeedScreen(
                statuses = statuses,
                initialStatusId = viewingStatusId,
                onDismiss = onDismissStatusViewer,
                onLikeStatus = { statId -> coroutineScope.launch { repository.toggleStatusLike(statId) } },
                onMarkStatusViewed = { statId -> coroutineScope.launch { repository.markStatusViewed(statId) } },
                onShareStatus = { stat ->
                    onActiveSharePostChange(
                        Post(
                            id = stat.id, author = stat.author, type = PostType.TEXT,
                            title = stat.title, content = stat.content, timestamp = stat.timestamp
                        )
                    )
                },
                commentsMap = commentsMap,
                onAddComment = { postId, text, parentId -> coroutineScope.launch { repository.addComment(postId, text, parentId) } },
                onLikeComment = { postId, commentId -> repository.likeComment(postId, commentId) },
                onReactComment = { postId, commentId, reaction -> repository.reactToComment(postId, commentId, reaction) },
                onOpenAuthorProfile = { authorId ->
                    onDismissStatusViewer()
                    navController.openAuthorProfile(authorId)
                },
                enableInternalShareSheet = false,
                currentUser = currentUser,
                onFollowAuthor = { authorId, isFollowing -> coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) } },
                onReactStatus = { statId, reactionId -> coroutineScope.launch { repository.reactToStatus(statId, reactionId) } },
                onSyncStatusDetails = { ownerUid, statId -> repository.syncStatusDetails(ownerUid, statId) },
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
                modifier = Modifier.fillMaxSize()
            )
        }
    }

    activeSharePost?.let { sharePost ->
        PlaspamShareSheetHost(
            sharePost = sharePost,
            conversations = conversations,
            repository = repository,
            coroutineScope = coroutineScope,
            onNavigateToChat = onNavigateToChatFromShare,
            onDismiss = { onActiveSharePostChange(null) }
        )
    }
}

@Composable
private fun PlaspamShareSheetHost(
    sharePost: Post,
    conversations: List<Conversation>,
    repository: PlaspamRepository,
    coroutineScope: CoroutineScope,
    onNavigateToChat: (String) -> Unit,
    onDismiss: () -> Unit
) {
    SharePostBottomSheet(
        post = sharePost,
        conversations = conversations,
        onSendToChat = { convId, text -> coroutineScope.launch { repository.sendMessage(convId, text, null, null) } },
        onNavigateToChat = onNavigateToChat,
        onShareToStatus = { title, content ->
            val parsedStyle = parseStudioTextPostStyle(sharePost.mediaUrl)
            val alignIdx = when (parsedStyle?.textAlign) {
                TextAlign.Start -> 1
                TextAlign.End -> 2
                else -> 0
            }
            repository.postUsefulIdeaAsync(
                title = title,
                content = content,
                mediaUrl = sharePost.mediaUrl.ifBlank { null },
                mediaType = sharePost.type.name,
                backgroundGradientIndex = parsedStyle?.presetIndex ?: 0,
                fontStyleIndex = parsedStyle?.fontIndex ?: 0,
                textAlignIndex = alignIdx
            )
        },
        onDismiss = onDismiss
    )
}
