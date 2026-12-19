package com.zoutiw.plaspam

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.messaging.rememberMessagingViewModel
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.MiniPlayerFloating
import com.zoutiw.plaspam.ui.components.PlaspamBottomNav
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.components.PlaspamTopBar
import com.zoutiw.plaspam.ui.components.VoiceSearchDialog
import com.zoutiw.plaspam.ui.navigation.rememberPlaspamNavController
import com.zoutiw.plaspam.ui.screens.AuthScreen
import com.zoutiw.plaspam.util.PlaspamDeepLinkTarget
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.flowOf

@Composable
fun PlaspamMainApp(
    activity: FragmentActivity,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    settingsManager: SettingsManager? = null,
    appSettings: AppSettings = AppSettings(),
    pendingDeepLinkConversationId: String? = null,
    onConsumeDeepLinkConversation: () -> Unit = {},
    pendingDeepLinkTarget: PlaspamDeepLinkTarget? = null,
    onConsumeDeepLinkTarget: () -> Unit = {},
    authViewModel: AuthViewModel = viewModel(),
    playbackViewModelOverride: PlaybackViewModel? = null
) {
    val authState by authViewModel.uiState.collectAsState()

    if (authState.step != AuthStep.AUTHENTICATED || authState.isSessionLockedLocally) {
        AuthScreen(
            state = authState,
            onAuthSuccess = { authViewModel.onAuthSuccess() },
            onAuthError = { authViewModel.onAuthError(it) },
            onUnlockBiometric = { authViewModel.unlockSessionBiometrically(activity) { } },
            authViewModel = authViewModel,
            activity = activity,
            settingsManager = settingsManager
        )
        return
    }

    val playbackViewModel: PlaybackViewModel = playbackViewModelOverride ?: viewModel()
    val messagingViewModel: MessagingViewModel = rememberMessagingViewModel()
    val uiScopeErrorHandler = remember {
        CoroutineExceptionHandler { _, throwable ->
            android.util.Log.e("PlaspamMainApp", "Uncaught UI coroutine error", throwable)
        }
    }
    val coroutineScope = rememberCoroutineScope { uiScopeErrorHandler }
    val repository = remember { PlaspamRepository.getInstance(activity.applicationContext) }
    val firestoreRepository = remember(authState.currentUserId) {
        runCatching { PlaspamFirestoreRepository(activity.applicationContext) }.getOrNull()
    }

    val playbackState by playbackViewModel.uiState.collectAsState()
    val posts by repository.postsFlow.collectAsState(initial = emptyList())
    val followingIds by repository.followingIdsFlow.collectAsState(initial = emptySet())
    val emptyBlockedFlow = remember { flowOf(emptyList<com.zoutiw.plaspam.data.model.BlockedUserRecord>()) }
    val blockedUsers by (settingsManager?.blockedUsers ?: emptyBlockedFlow).collectAsState(initial = emptyList())
    val visiblePosts = remember(posts, blockedUsers) {
        val blockedIds = blockedUsers.map { it.blockedUid }.toSet()
        if (blockedIds.isEmpty()) posts else posts.filter { it.author.id !in blockedIds }
    }
    val commentsMap by repository.commentsFlow.collectAsState()
    val conversations by repository.conversationsFlow.collectAsState()
    val statuses by repository.statusesFlow.collectAsState()
    val notifications by repository.notificationsFlow.collectAsState(initial = emptyList())
    val currentUser by repository.currentUser.collectAsState()
    val personalAutoReplyConfig by repository.personalAutoReplyConfig.collectAsState()
    val liveSessions by repository.liveSessionsFlow.collectAsState()

    var isInitialLoading by remember(authState.currentUserId) { mutableStateOf(posts.isEmpty()) }
    LaunchedEffect(authState.step, authState.currentUserId) {
        if (authState.step == AuthStep.AUTHENTICATED) {
            if (posts.isEmpty()) {
                isInitialLoading = true
                delay(250)
            }
            isInitialLoading = false
        }
    }
    LaunchedEffect(
        authState.step, authState.currentUserId, authState.usernameInput,
        authState.displayName, authState.photoUrl, authState.coverUrl,
        authState.bioInput, authState.isVerifiedBadge
    ) {
        if (authState.step == AuthStep.AUTHENTICATED) {
            val uid = authState.currentUserId
            if (!uid.isNullOrBlank()) {
                val baseUser = repository.currentUser.value
                val updatedUser = baseUser.copy(
                    id = uid,
                    name = authState.displayName.ifBlank { baseUser.name },
                    username = authState.usernameInput.ifBlank { authState.email.substringBefore("@") }.ifBlank { baseUser.username },
                    avatarUrl = authState.photoUrl.ifBlank { baseUser.avatarUrl },
                    coverUrl = authState.coverUrl.ifBlank { baseUser.coverUrl },
                    bio = authState.bioInput.ifBlank { baseUser.bio },
                    isVerified = authState.isVerifiedBadge || baseUser.isVerified
                )
                if (updatedUser != baseUser) {
                    repository.currentUser.value = updatedUser
                }
            }
        }
    }

    val navController = rememberPlaspamNavController()
    val currentDestination = navController.currentDestination
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var isSettingsOpen by rememberSaveable { mutableStateOf(false) }
    var isPrivacySettingsOpen by rememberSaveable { mutableStateOf(false) }
    var isAccountPasswordOpen by rememberSaveable { mutableStateOf(false) }
    var isAccountRecoveryOpen by rememberSaveable { mutableStateOf(false) }
    var isPersonalAutoReplyOpen by rememberSaveable { mutableStateOf(false) }
    var showCreateKnowledgeInFeed by rememberSaveable { mutableStateOf(false) }
    var viewingStatusId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeConversationId by rememberSaveable { mutableStateOf<String?>(null) }
    var activeLiveRoomId by rememberSaveable { mutableStateOf<String?>(null) }
    var isStudioBoardOpen by rememberSaveable { mutableStateOf(false) }
    var isPayoutSetupOpen by rememberSaveable { mutableStateOf(false) }
    var isLiveRoomsOpen by rememberSaveable { mutableStateOf(false) }
    var showCreateLiveFromRoomsSheet by remember { mutableStateOf(false) }
    var isLiveSummaryOpen by rememberSaveable { mutableStateOf(false) }
    var lastEndedLiveSession by remember { mutableStateOf<LiveRoomSession?>(null) }
    var savedPaymentMethod by remember(currentUser.id) {
        mutableStateOf(settingsManager?.getPayoutMethod(currentUser.id) ?: "")
    }
    var isBarsVisible by remember { mutableStateOf(true) }
    var isChatCameraOverlayActive by remember { mutableStateOf(false) }
    var isEditProfileSheetOpen by remember { mutableStateOf(false) }
    var activeSharePost by remember { mutableStateOf<Post?>(null) }

    val resetTransientOverlays: () -> Unit = {
        isSettingsOpen = false; isPrivacySettingsOpen = false
        isAccountPasswordOpen = false; isAccountRecoveryOpen = false
        isPersonalAutoReplyOpen = false; isSearchActive = false
    }

    PlaspamAppEffectsHost(
        activity = activity,
        authState = authState,
        currentUser = currentUser,
        posts = posts,
        conversations = conversations,
        repository = repository,
        playbackViewModel = playbackViewModel,
        navController = navController,
        pendingDeepLinkConversationId = pendingDeepLinkConversationId,
        onConsumeDeepLinkConversation = onConsumeDeepLinkConversation,
        pendingDeepLinkTarget = pendingDeepLinkTarget,
        onConsumeDeepLinkTarget = onConsumeDeepLinkTarget,
        showCreateLiveFromRoomsSheet = showCreateLiveFromRoomsSheet,
        onShowCreateLiveFromRoomsSheetChange = { showCreateLiveFromRoomsSheet = it },
        isLiveSummaryOpen = isLiveSummaryOpen,
        onLiveSummaryOpenChange = { isLiveSummaryOpen = it },
        isLiveRoomsOpen = isLiveRoomsOpen,
        onLiveRoomsOpenChange = { isLiveRoomsOpen = it },
        isPayoutSetupOpen = isPayoutSetupOpen,
        onPayoutSetupOpenChange = { isPayoutSetupOpen = it },
        isStudioBoardOpen = isStudioBoardOpen,
        onStudioBoardOpenChange = { isStudioBoardOpen = it },
        viewingStatusId = viewingStatusId,
        onViewingStatusIdChange = { viewingStatusId = it },
        activeConversationId = activeConversationId,
        onActiveConversationIdChange = { activeConversationId = it },
        isPersonalAutoReplyOpen = isPersonalAutoReplyOpen,
        onPersonalAutoReplyOpenChange = { isPersonalAutoReplyOpen = it },
        isAccountPasswordOpen = isAccountPasswordOpen,
        onAccountPasswordOpenChange = { isAccountPasswordOpen = it },
        isAccountRecoveryOpen = isAccountRecoveryOpen,
        onAccountRecoveryOpenChange = { isAccountRecoveryOpen = it },
        isPrivacySettingsOpen = isPrivacySettingsOpen,
        onPrivacySettingsOpenChange = { isPrivacySettingsOpen = it },
        isSettingsOpen = isSettingsOpen,
        onSettingsOpenChange = { isSettingsOpen = it },
        isSearchActive = isSearchActive,
        onClearSearch = { isSearchActive = false; searchQuery = "" },
        showCreateKnowledgeInFeed = showCreateKnowledgeInFeed,
        onShowCreateKnowledgeInFeedChange = { showCreateKnowledgeInFeed = it },
        onResetOverlaysForDeepLink = resetTransientOverlays
    )

    val handleLogout = {
        resetTransientOverlays(); searchQuery = ""
        showVoiceSearchDialog = false; showCreateKnowledgeInFeed = false
        viewingStatusId = null; activeConversationId = null; activeLiveRoomId = null
        isStudioBoardOpen = false; isPayoutSetupOpen = false
        isLiveRoomsOpen = false; showCreateLiveFromRoomsSheet = false; isLiveSummaryOpen = false
        navController.resetOnLogout()
        repository.clearUserDataOnLogout()
        authViewModel.logout(activity)
    }

    if (showVoiceSearchDialog) {
        VoiceSearchDialog(
            onDismiss = { showVoiceSearchDialog = false },
            onSelectQuery = { query ->
                searchQuery = query; isSearchActive = true; showVoiceSearchDialog = false
            }
        )
    }

    val currentConvId = activeConversationId
    val activeMessagesFlow = remember(repository, currentConvId) {
        if (currentConvId != null) repository.getMessages(currentConvId) else flowOf(emptyList())
    }
    val activeMessages by activeMessagesFlow.collectAsState(initial = emptyList())
    val unreadNotifsCount = remember(notifications) { notifications.count { !it.isRead } }
    val readConversationsSnapshot = messagingViewModel.readStateVersion()
    val unreadMessagesCount = remember(conversations, readConversationsSnapshot) {
        messagingViewModel.applyReadState(conversations).sumOf { it.unreadCount }
    }

    if (PlaspamFullScreenModalHost(
            isLiveRoomsOpen = isLiveRoomsOpen,
            onDismissLiveRooms = { isLiveRoomsOpen = false },
            showCreateLiveFromRoomsSheet = showCreateLiveFromRoomsSheet,
            onShowCreateLiveFromRoomsSheetChange = { showCreateLiveFromRoomsSheet = it },
            isLiveSummaryOpen = isLiveSummaryOpen,
            onDismissLiveSummary = { isLiveSummaryOpen = false; lastEndedLiveSession = null },
            lastEndedLiveSession = lastEndedLiveSession,
            onLastEndedLiveSessionChange = { lastEndedLiveSession = it },
            activeLiveRoomId = activeLiveRoomId,
            onActiveLiveRoomIdChange = { activeLiveRoomId = it },
            onShowLiveSummary = { isLiveSummaryOpen = it },
            isPayoutSetupOpen = isPayoutSetupOpen,
            onDismissPayoutSetup = { isPayoutSetupOpen = false },
            isStudioBoardOpen = isStudioBoardOpen,
            onDismissStudioBoard = { isStudioBoardOpen = false },
            onOpenPayoutSetup = { isPayoutSetupOpen = true },
            savedPaymentMethod = savedPaymentMethod,
            onSavedPaymentMethodChange = { savedPaymentMethod = it },
            currentUser = currentUser,
            posts = posts,
            commentsMap = commentsMap,
            conversations = conversations,
            liveSessions = liveSessions,
            repository = repository,
            playbackViewModel = playbackViewModel,
            playbackState = playbackState,
            settingsManager = settingsManager,
            navController = navController,
            activeSharePost = activeSharePost,
            onActiveSharePostChange = { activeSharePost = it },
            onNavigateToChatFromShare = { convId ->
                activeSharePost = null
                playbackViewModel.minimizeToMiniPlayer()
                activeConversationId = convId
                navController.navigateToTab(PlaspamDestination.MESSAGES)
            },
            coroutineScope = coroutineScope
        )
    ) {
        return
    }

    LaunchedEffect(
        currentDestination, isSettingsOpen, isAccountPasswordOpen, isAccountRecoveryOpen,
        isPersonalAutoReplyOpen, isSearchActive, isLiveRoomsOpen, activeLiveRoomId, viewingStatusId
    ) {
        if (currentDestination != PlaspamDestination.FEED || isSettingsOpen ||
            isAccountPasswordOpen || isAccountRecoveryOpen || isPersonalAutoReplyOpen ||
            isSearchActive || isLiveRoomsOpen || activeLiveRoomId != null || viewingStatusId != null
        ) {
            playbackViewModel.stopFeedInlinePlayback()
        }
    }

    val isSubOverlayBlockingChrome = activeConversationId != null || isSettingsOpen ||
        isPrivacySettingsOpen || isAccountPasswordOpen || isAccountRecoveryOpen || isPersonalAutoReplyOpen
    val isTopBarVisible = currentDestination != PlaspamDestination.MESSAGES &&
        currentDestination != PlaspamDestination.PROFILE && !isSettingsOpen &&
        !isPrivacySettingsOpen && !isAccountPasswordOpen && !isAccountRecoveryOpen && !isPersonalAutoReplyOpen

    Scaffold(
        topBar = {
            if (isTopBarVisible) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != PlaspamDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
                ) {
                    PlaspamTopBar(
                        unreadNotificationsCount = unreadNotifsCount,
                        onOpenNotifications = {
                            isSearchActive = false
                            navController.navigateToTab(PlaspamDestination.NOTIFICATIONS)
                        },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        isSearchActive = isSearchActive,
                        onSearchActiveChange = { isSearchActive = it },
                        onVoiceSearchClick = { showVoiceSearchDialog = true },
                        onOpenLiveRooms = { isLiveRoomsOpen = true }
                    )
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (isTopBarVisible) innerPadding.calculateTopPadding() else 0.dp)
        ) {
            PlaspamTabRouterContent(
                activity = activity,
                navController = navController,
                authViewModel = authViewModel,
                authState = authState,
                repository = repository,
                firestoreRepository = firestoreRepository,
                playbackViewModel = playbackViewModel,
                playbackState = playbackState,
                settingsManager = settingsManager,
                appSettings = appSettings,
                visiblePosts = visiblePosts,
                allPosts = posts,
                commentsMap = commentsMap,
                conversations = conversations,
                statuses = statuses,
                notifications = notifications,
                followingIds = followingIds,
                currentUser = currentUser,
                personalAutoReplyConfig = personalAutoReplyConfig,
                liveSessions = liveSessions,
                activeMessages = activeMessages,
                isInitialLoading = isInitialLoading,
                isSearchActive = isSearchActive,
                searchQuery = searchQuery,
                onSearchQueryChange = { searchQuery = it },
                onSearchActiveChange = { isSearchActive = it },
                onShowVoiceSearchDialog = { showVoiceSearchDialog = true },
                isSettingsOpen = isSettingsOpen,
                onSettingsOpenChange = { isSettingsOpen = it },
                isPrivacySettingsOpen = isPrivacySettingsOpen,
                onPrivacySettingsOpenChange = { isPrivacySettingsOpen = it },
                isAccountPasswordOpen = isAccountPasswordOpen,
                onAccountPasswordOpenChange = { isAccountPasswordOpen = it },
                isAccountRecoveryOpen = isAccountRecoveryOpen,
                onAccountRecoveryOpenChange = { isAccountRecoveryOpen = it },
                isPersonalAutoReplyOpen = isPersonalAutoReplyOpen,
                onPersonalAutoReplyOpenChange = { isPersonalAutoReplyOpen = it },
                showCreateKnowledgeInFeed = showCreateKnowledgeInFeed,
                onShowCreateKnowledgeInFeedChange = { showCreateKnowledgeInFeed = it },
                activeConversationId = activeConversationId,
                onActiveConversationIdChange = { activeConversationId = it },
                onViewingStatusIdChange = { viewingStatusId = it },
                onActiveLiveRoomIdChange = { activeLiveRoomId = it },
                onStudioBoardOpenChange = { isStudioBoardOpen = it },
                onBarsVisibleChange = { isBarsVisible = it },
                onChatCameraOverlayActiveChange = { isChatCameraOverlayActive = it },
                onEditProfileSheetChanged = { isEditProfileSheetOpen = it },
                onSharePost = { activeSharePost = it },
                onLogout = handleLogout,
                coroutineScope = coroutineScope
            )

            val miniPlayerProgress = if (playbackState.durationMs > 0L) {
                (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else 0f

            MiniPlayerFloating(
                visible = playbackState.isMiniPlayerActive && playbackState.activePost != null && viewingStatusId == null,
                post = playbackState.activePost,
                isPlaying = playbackState.isPlaying,
                exoPlayer = playbackViewModel.exoPlayer,
                onTogglePlayPause = { playbackViewModel.togglePlayPause() },
                onClickMiniPlayer = { playbackViewModel.setInWatchMode(true) },
                onClose = { playbackViewModel.closeMiniPlayer() },
                progress = miniPlayerProgress,
                onAttachPlayerView = { playbackViewModel.attachPlayerView(it) },
                onDetachPlayerView = { playbackViewModel.detachPlayerView(it) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = if (!isSubOverlayBlockingChrome && viewingStatusId == null && !isChatCameraOverlayActive) 86.dp else 16.dp)
            )

            if (!isSubOverlayBlockingChrome && viewingStatusId == null && !isChatCameraOverlayActive && !isEditProfileSheetOpen) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != PlaspamDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    PlaspamBottomNav(
                        currentDestination = currentDestination,
                        onNavigate = { dest ->
                            navController.navigateToTab(dest)
                            resetTransientOverlays(); searchQuery = ""
                            if (dest != PlaspamDestination.MESSAGES) activeConversationId = null
                        },
                        onOpenCreateKnowledge = {
                            navController.navigateToTab(PlaspamDestination.FEED)
                            isSettingsOpen = false; isPrivacySettingsOpen = false
                            isAccountPasswordOpen = false; isAccountRecoveryOpen = false
                            isPersonalAutoReplyOpen = false; activeConversationId = null
                            showCreateKnowledgeInFeed = true
                        },
                        unreadMessagesCount = unreadMessagesCount,
                        unreadNotificationsCount = unreadNotifsCount,
                        userAvatarUrl = currentUser.avatarUrl
                    )
                }
            }
        }

        PlaspamStatusAndShareOverlays(
            viewingStatusId = viewingStatusId,
            onDismissStatusViewer = { viewingStatusId = null },
            statuses = statuses,
            commentsMap = commentsMap,
            conversations = conversations,
            currentUser = currentUser,
            repository = repository,
            navController = navController,
            activeSharePost = activeSharePost,
            onActiveSharePostChange = { activeSharePost = it },
            onNavigateToChatFromShare = { convId ->
                activeSharePost = null
                activeConversationId = convId
                navController.navigateToTab(PlaspamDestination.MESSAGES)
            },
            coroutineScope = coroutineScope
        )
    }
}
