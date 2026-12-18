package com.zoutiw.plaspam

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.ui.screens.ProfileScreen
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.launch

@Composable
internal fun PlaspamProfileTabHost(
    targetAuthorId: String?,
    currentUser: User,
    allPosts: List<Post>,
    conversations: List<Conversation>,
    statuses: List<StatusItem>,
    notifications: List<NotificationItem>,
    followingIds: Set<String>,
    commentsMap: Map<String, List<Comment>>,
    liveSessions: List<LiveRoomSession>,
    isInitialLoading: Boolean,
    authState: AuthUiState,
    authViewModel: AuthViewModel,
    settingsManager: SettingsManager?,
    appSettings: AppSettings,
    repository: PlaspamRepository,
    firestoreRepository: PlaspamFirestoreRepository?,
    playbackViewModel: PlaybackViewModel,
    navController: PlaspamNavController,
    onOpenSettings: () -> Unit,
    onOpenPrivacySettings: () -> Unit,
    onOpenStudioBoard: () -> Unit,
    onEditProfileSheetChanged: (Boolean) -> Unit,
    onSharePost: (Post) -> Unit,
    onLogout: () -> Unit,
    coroutineScope: CoroutineScope
) {
    val isOwn = (targetAuthorId == null || targetAuthorId == currentUser.id)
    val visitedPublicProfile by remember(targetAuthorId, isOwn) {
        if (!isOwn && !targetAuthorId.isNullOrBlank() && targetAuthorId != "usr_guest") {
            repository.observePublicProfile(targetAuthorId)
        } else flowOf(null)
    }.collectAsState(initial = null)

    val targetUser = if (isOwn) {
        currentUser
    } else {
        val safeAuthorId = targetAuthorId.orEmpty()
        val fromConv = conversations.find { it.participant.id == safeAuthorId }?.participant
        val fromPost = allPosts.find { it.author.id == safeAuthorId }?.author
        val fromStatus = statuses.find { it.author.id == safeAuthorId }?.author
        val fromNotif = notifications.find {
            it.senderId == safeAuthorId || (it.type == NotificationType.FOLLOW && it.targetId == safeAuthorId)
        }?.let { n ->
            User(
                id = safeAuthorId,
                username = n.senderName.lowercase().replace(" ", "").ifBlank { "itilizate" },
                name = n.senderName.ifBlank { "Itilizatè Plaspam" },
                avatarUrl = n.senderAvatarUrl.orEmpty(),
                bio = ""
            )
        }
        val baseCandidate = fromConv ?: fromPost ?: fromStatus ?: fromNotif ?: User(
            id = safeAuthorId,
            username = visitedPublicProfile?.username?.removePrefix("@")?.ifBlank { null }
                ?: safeAuthorId.removePrefix("@").takeIf { !safeAuthorId.contains("_") && safeAuthorId.length <= 30 }
                ?: "itilizate",
            name = visitedPublicProfile?.displayName?.ifBlank { null } ?: "Itilizatè Plaspam",
            avatarUrl = visitedPublicProfile?.avatarUrl.orEmpty(),
            coverUrl = visitedPublicProfile?.coverUrl.orEmpty(),
            bio = visitedPublicProfile?.bio.orEmpty()
        )
        val cloud = visitedPublicProfile
        val isFollowingResolved = (safeAuthorId in followingIds) ||
            (fromConv?.isFollowing == true) || (fromPost?.isFollowing == true) || (fromStatus?.isFollowing == true)
        baseCandidate.copy(
            id = cloud?.uid?.ifBlank { null } ?: safeAuthorId,
            username = cloud?.username?.removePrefix("@")?.ifBlank { null } ?: baseCandidate.username,
            name = cloud?.displayName?.ifBlank { null } ?: baseCandidate.name,
            avatarUrl = cloud?.avatarUrl?.ifBlank { null } ?: baseCandidate.avatarUrl,
            coverUrl = cloud?.coverUrl?.ifBlank { null } ?: baseCandidate.coverUrl,
            bio = cloud?.bio?.ifBlank { null } ?: baseCandidate.bio,
            isVerified = cloud?.isVerified ?: baseCandidate.isVerified,
            followersCount = maxOf(cloud?.followersCount?.toInt()?.coerceAtLeast(0) ?: 0, baseCandidate.followersCount),
            followingCount = maxOf(cloud?.followingCount?.toInt()?.coerceAtLeast(0) ?: 0, baseCandidate.followingCount),
            isOnline = cloud?.isOnline ?: baseCandidate.isOnline,
            lastActiveAtMs = maxOf(cloud?.lastActiveAt ?: 0L, baseCandidate.lastActiveAtMs),
            isFollowing = isFollowingResolved
        )
    }

    ProfileScreen(
        user = targetUser,
        currentUser = currentUser,
        allPosts = allPosts,
        liveSessions = liveSessions,
        isBiometricEnabled = isOwn && authState.isBiometricEnabled,
        onToggleBiometric = { if (isOwn) authViewModel.toggleBiometricEnabled(it) },
        onLockSession = { if (isOwn) authViewModel.lockSessionLocally() },
        onLogout = { if (isOwn) onLogout() },
        settingsManager = settingsManager,
        appSettings = appSettings,
        onOpenSettings = if (isOwn) onOpenSettings else null,
        onOpenPrivacySettings = if (isOwn) onOpenPrivacySettings else null,
        privacySettings = if (isOwn) authState.privacySettings else UserPrivacySettings(),
        userEmail = if (isOwn) authState.email else "",
        userPhone = if (isOwn) authState.phoneNumberE164 else "",
        isOwnProfile = isOwn,
        onBack = { if (!navController.popBack()) navController.navigateToTab(PlaspamDestination.FEED) },
        onUpdateProfile = { name, username, bio, interests ->
            if (isOwn) {
                val latestAvatar = repository.currentUser.value.avatarUrl
                val updated = repository.currentUser.value.copy(name = name, username = username, bio = bio, interests = interests, avatarUrl = latestAvatar)
                repository.currentUser.value = updated
                authViewModel.syncUpdatedProfile(name, username, bio, latestAvatar, updated.coverUrl)
                coroutineScope.launch { repository.syncPublicProfile(updated) }
            }
        },
        onUpdateAvatar = { newAvatarUrl ->
            if (isOwn) {
                val updated = repository.currentUser.value.copy(avatarUrl = newAvatarUrl)
                repository.currentUser.value = updated
                authViewModel.onProfilePhotoSelected(newAvatarUrl)
                coroutineScope.launch { repository.syncPublicProfile(updated) }
            }
        },
        onUpdateCover = { newCoverUrl ->
            if (isOwn) {
                val updated = repository.currentUser.value.copy(coverUrl = newCoverUrl)
                repository.currentUser.value = updated
                authViewModel.onCoverPhotoSelected(newCoverUrl)
                coroutineScope.launch { repository.syncPublicProfile(updated) }
            }
        },
        onLike = { p -> coroutineScope.launch { repository.toggleLike(p.id, p.isLiked, p.likesCount) } },
        onComment = { },
        onSave = { p -> coroutineScope.launch { repository.toggleSave(p.id, p.isSaved) } },
        onShare = onSharePost,
        onFollowAuthor = { authorId, isFollowing -> coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) } },
        onOpenWatchMode = { playbackViewModel.playPost(it, startInWatchMode = true) },
        onOpenKnowledge = { navController.navigateToTab(PlaspamDestination.KNOWLEDGE) },
        onOpenAuthorProfile = { navController.openAuthorProfile(it) },
        onEditPost = { post, title, content -> if (isOwn) coroutineScope.launch { repository.updatePost(post.id, title, content) } },
        onDeletePost = { post -> if (isOwn) coroutineScope.launch { repository.deletePost(post.id) } },
        commentsMap = commentsMap,
        onAddComment = { postId, text, parentId -> coroutineScope.launch { repository.addComment(postId, text, parentId) } },
        onLikeComment = { postId, commentId -> repository.likeComment(postId, commentId) },
        onReactComment = { postId, commentId, reaction -> repository.reactToComment(postId, commentId, reaction) },
        isLoading = isInitialLoading,
        onOpenStudioBoard = if (isOwn) onOpenStudioBoard else ({}),
        onEditProfileSheetChanged = onEditProfileSheetChanged,
        firestoreRepository = firestoreRepository,
        userRole = if (isOwn) authState.userRole else UserRole.USER
    )
}
