package com.zoutiw.plaspam

import androidx.activity.compose.BackHandler
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.auth.AuthUiState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.navigation.PlaspamNavController
import com.zoutiw.plaspam.util.PlaspamDeepLinkTarget

@Composable
internal fun PlaspamAppEffectsHost(
    activity: FragmentActivity,
    authState: AuthUiState,
    currentUser: User,
    posts: List<Post>,
    conversations: List<Conversation>,
    repository: PlaspamRepository,
    playbackViewModel: PlaybackViewModel,
    navController: PlaspamNavController,
    pendingDeepLinkConversationId: String?,
    onConsumeDeepLinkConversation: () -> Unit,
    pendingDeepLinkTarget: PlaspamDeepLinkTarget?,
    onConsumeDeepLinkTarget: () -> Unit,
    showCreateLiveFromRoomsSheet: Boolean,
    onShowCreateLiveFromRoomsSheetChange: (Boolean) -> Unit,
    isLiveSummaryOpen: Boolean,
    onLiveSummaryOpenChange: (Boolean) -> Unit,
    isLiveRoomsOpen: Boolean,
    onLiveRoomsOpenChange: (Boolean) -> Unit,
    isPayoutSetupOpen: Boolean,
    onPayoutSetupOpenChange: (Boolean) -> Unit,
    isStudioBoardOpen: Boolean,
    onStudioBoardOpenChange: (Boolean) -> Unit,
    viewingStatusId: String?,
    onViewingStatusIdChange: (String?) -> Unit,
    activeConversationId: String?,
    onActiveConversationIdChange: (String?) -> Unit,
    isPersonalAutoReplyOpen: Boolean,
    onPersonalAutoReplyOpenChange: (Boolean) -> Unit,
    isAccountPasswordOpen: Boolean,
    onAccountPasswordOpenChange: (Boolean) -> Unit,
    isAccountRecoveryOpen: Boolean,
    onAccountRecoveryOpenChange: (Boolean) -> Unit,
    isPrivacySettingsOpen: Boolean,
    onPrivacySettingsOpenChange: (Boolean) -> Unit,
    isSettingsOpen: Boolean,
    onSettingsOpenChange: (Boolean) -> Unit,
    isSearchActive: Boolean,
    onClearSearch: () -> Unit,
    showCreateKnowledgeInFeed: Boolean,
    onShowCreateKnowledgeInFeedChange: (Boolean) -> Unit,
    onResetOverlaysForDeepLink: () -> Unit
) {
    LaunchedEffect(pendingDeepLinkConversationId) {
        val convId = pendingDeepLinkConversationId?.takeIf { it.isNotBlank() } ?: return@LaunchedEffect
        onResetOverlaysForDeepLink()
        onViewingStatusIdChange(null)
        onActiveConversationIdChange(convId)
        navController.navigateToTab(PlaspamDestination.MESSAGES)
        runCatching { repository.markConversationAsRead(convId) }
        onConsumeDeepLinkConversation()
    }

    LaunchedEffect(pendingDeepLinkTarget, posts) {
        val target = pendingDeepLinkTarget ?: return@LaunchedEffect
        when (target) {
            is PlaspamDeepLinkTarget.PostTarget -> {
                val matchedPost = posts.find { it.id == target.postId }
                if (matchedPost != null) {
                    onResetOverlaysForDeepLink()
                    onActiveConversationIdChange(null)
                    onViewingStatusIdChange(null)
                    if (matchedPost.type == PostType.VIDEO) playbackViewModel.playPost(matchedPost, startInWatchMode = true)
                    else navController.navigateToTab(PlaspamDestination.FEED)
                    onConsumeDeepLinkTarget()
                } else if (posts.isNotEmpty()) {
                    navController.navigateToTab(PlaspamDestination.FEED)
                    onConsumeDeepLinkTarget()
                }
            }
            is PlaspamDeepLinkTarget.ProfileTarget -> {
                val cleanHandle = target.handleOrId.trim().lowercase()
                val matchedUid = posts.find {
                    it.author.id == target.handleOrId || it.author.username.equals(cleanHandle, ignoreCase = true)
                }?.author?.id ?: conversations.find {
                    it.participant.id == target.handleOrId || it.participant.username.equals(cleanHandle, ignoreCase = true)
                }?.participant?.id ?: target.handleOrId
                onResetOverlaysForDeepLink()
                onActiveConversationIdChange(null)
                onViewingStatusIdChange(null)
                navController.openAuthorProfile(matchedUid)
                onConsumeDeepLinkTarget()
            }
        }
    }

    LaunchedEffect(activeConversationId) {
        repository.setActiveOpenConversation(activeConversationId)
    }

    val lifecycleOwner = LocalLifecycleOwner.current
    LaunchedEffect(currentUser.id, authState.privacySettings) {
        if (currentUser.id != "usr_guest") {
            repository.updatePresenceAsync(
                isOnline = true,
                showActivityStatus = authState.privacySettings.showActivityStatus,
                showLastSeen = authState.privacySettings.showLastSeen
            )
        }
    }
    DisposableEffect(lifecycleOwner, currentUser.id, authState.privacySettings) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> {
                    playbackViewModel.onAppForegrounded()
                    if (currentUser.id != "usr_guest") {
                        repository.updatePresenceAsync(
                            isOnline = true,
                            showActivityStatus = authState.privacySettings.showActivityStatus,
                            showLastSeen = authState.privacySettings.showLastSeen
                        )
                    }
                }
                Lifecycle.Event.ON_STOP -> {
                    playbackViewModel.onAppBackgrounded()
                    if (!activity.isChangingConfigurations && currentUser.id != "usr_guest") {
                        repository.updatePresenceAsync(
                            isOnline = false,
                            showActivityStatus = authState.privacySettings.showActivityStatus,
                            showLastSeen = authState.privacySettings.showLastSeen
                        )
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    BackHandler(enabled = showCreateLiveFromRoomsSheet) { onShowCreateLiveFromRoomsSheetChange(false) }
    BackHandler(enabled = isLiveSummaryOpen) { onLiveSummaryOpenChange(false) }
    BackHandler(enabled = isLiveRoomsOpen) { onLiveRoomsOpenChange(false) }
    BackHandler(enabled = isPayoutSetupOpen) { onPayoutSetupOpenChange(false) }
    BackHandler(enabled = isStudioBoardOpen) { onStudioBoardOpenChange(false) }
    BackHandler(enabled = viewingStatusId != null) { onViewingStatusIdChange(null) }
    BackHandler(enabled = !isPersonalAutoReplyOpen && activeConversationId != null) { onActiveConversationIdChange(null) }
    BackHandler(enabled = isPersonalAutoReplyOpen) { onPersonalAutoReplyOpenChange(false) }
    BackHandler(enabled = !isPersonalAutoReplyOpen && isAccountPasswordOpen) { onAccountPasswordOpenChange(false) }
    BackHandler(enabled = !isPersonalAutoReplyOpen && !isAccountPasswordOpen && isAccountRecoveryOpen) { onAccountRecoveryOpenChange(false) }
    BackHandler(enabled = !isPersonalAutoReplyOpen && !isAccountPasswordOpen && !isAccountRecoveryOpen && isPrivacySettingsOpen) {
        onPrivacySettingsOpenChange(false)
    }
    BackHandler(
        enabled = !isPersonalAutoReplyOpen && !isAccountPasswordOpen &&
            !isAccountRecoveryOpen && !isPrivacySettingsOpen && isSettingsOpen
    ) { onSettingsOpenChange(false) }
    BackHandler(enabled = isSearchActive) { onClearSearch() }
    BackHandler(enabled = showCreateKnowledgeInFeed) { onShowCreateKnowledgeInFeedChange(false) }
    BackHandler(
        enabled = viewingStatusId == null && activeConversationId == null && !isSettingsOpen &&
            !isPrivacySettingsOpen && !isAccountPasswordOpen && !isAccountRecoveryOpen &&
            !isPersonalAutoReplyOpen && !isSearchActive && !showCreateKnowledgeInFeed &&
            navController.canPopBack()
    ) { navController.popBack() }
}
