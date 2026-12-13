package com.zoutiw.plaspam

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.ThemeMode
import com.zoutiw.plaspam.data.settings.SettingsManager
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoutiw.plaspam.auth.AuthStep
import com.zoutiw.plaspam.auth.AuthViewModel
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.playback.PlaybackViewModel
import com.zoutiw.plaspam.ui.components.CreatePostBottomSheet
import com.zoutiw.plaspam.ui.components.PlaspamBottomNav
import com.zoutiw.plaspam.ui.components.PlaspamDestination
import com.zoutiw.plaspam.ui.components.PlaspamTopBar
import com.zoutiw.plaspam.ui.components.MiniPlayerFloating
import com.zoutiw.plaspam.ui.components.SharePostBottomSheet
import com.zoutiw.plaspam.ui.components.VoiceSearchDialog
import com.zoutiw.plaspam.ui.components.PlaspamSearchContent
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.ui.screens.AuthScreen
import com.zoutiw.plaspam.ui.screens.FeedScreen
import com.zoutiw.plaspam.ui.screens.KnowledgeScreen
import com.zoutiw.plaspam.ui.screens.LiveRoomsScreen
import com.zoutiw.plaspam.ui.screens.LiveEndSummaryScreen
import com.zoutiw.plaspam.ui.screens.LiveStudioRoomScreen
import com.zoutiw.plaspam.ui.screens.MessagingScreen
import com.zoutiw.plaspam.ui.screens.NotificationsScreen
import com.zoutiw.plaspam.ui.screens.PrivacySettingsScreen
import com.zoutiw.plaspam.ui.screens.ProfileScreen
import com.zoutiw.plaspam.ui.screens.ProfilePayoutSetupScreen
import com.zoutiw.plaspam.ui.screens.ProfileStudioBoardScreen
import com.zoutiw.plaspam.ui.screens.SettingsScreen
import com.zoutiw.plaspam.ui.screens.PlaspamStatusFeedScreen
import com.zoutiw.plaspam.ui.screens.WatchModeScreen
import com.zoutiw.plaspam.ui.theme.PlaspamTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        runCatching {
            com.google.firebase.FirebaseApp.initializeApp(applicationContext)
        }.onFailure { t ->
            android.util.Log.e("MainActivity", "FirebaseApp init failed", t)
        }
        runCatching {
            enableEdgeToEdge()
        }.onFailure { t ->
            android.util.Log.w("MainActivity", "enableEdgeToEdge failed", t)
        }
        setContent {
            val context = applicationContext
            val settingsManager = remember { SettingsManager(context) }
            val settings by settingsManager.settings.collectAsState()

            val systemDark = isSystemInDarkTheme()
            val isDarkTheme = when (settings.themeMode) {
                ThemeMode.SYSTEM -> systemDark
                ThemeMode.LIGHT -> false
                ThemeMode.DARK -> true
            }

            val currentDensity = LocalDensity.current
            val customDensity = remember(currentDensity, settings.textScale) {
                val safeDensity = currentDensity.density.takeIf { it.isFinite() && it > 0f } ?: 1f
                val safeFontScale = (currentDensity.fontScale * settings.textScale.scale)
                    .takeIf { it.isFinite() && it > 0f }
                    ?.coerceIn(0.75f, 2.0f) ?: 1f
                Density(
                    density = safeDensity,
                    fontScale = safeFontScale
                )
            }

            CompositionLocalProvider(
                LocalDensity provides customDensity,
                com.zoutiw.plaspam.ui.theme.LocalAppLanguage provides settings.language
            ) {
                PlaspamTheme(darkTheme = isDarkTheme) {
                    PlaspamMainApp(
                        activity = this,
                        isDarkTheme = isDarkTheme,
                        settingsManager = settingsManager,
                        appSettings = settings,
                        onToggleDarkTheme = {
                            val newMode = if (isDarkTheme) ThemeMode.LIGHT else ThemeMode.DARK
                            settingsManager.setThemeMode(newMode)
                        }
                    )
                }
            }
        }
    }
}

@Composable
fun PlaspamMainApp(
    activity: FragmentActivity,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    settingsManager: SettingsManager? = null,
    appSettings: AppSettings = AppSettings(),
    authViewModel: AuthViewModel = viewModel(),
    playbackViewModelOverride: PlaybackViewModel? = null
) {
    val authState by authViewModel.uiState.collectAsState()

    // Authentication Gate & Local Biometric Lock (Must run before instantiating feature repositories or ExoPlayer)
    if (authState.step != AuthStep.AUTHENTICATED || authState.isSessionLockedLocally) {
        AuthScreen(
            state = authState,
            onAuthSuccess = { authViewModel.onAuthSuccess() },
            onAuthError = { authViewModel.onAuthError(it) },
            onUnlockBiometric = {
                authViewModel.unlockSessionBiometrically(activity) { }
            },
            authViewModel = authViewModel,
            activity = activity,
            settingsManager = settingsManager
        )
        return
    }

    val playbackViewModel: PlaybackViewModel = playbackViewModelOverride ?: viewModel()
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { PlaspamRepository.getInstance(activity.applicationContext) }
    val firestoreRepository = remember(authState.currentUserId) {
        runCatching {
            com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository(activity.applicationContext)
        }.getOrNull()
    }

    val playbackState by playbackViewModel.uiState.collectAsState()

    val posts by repository.postsFlow.collectAsState(initial = emptyList())
    val blockedUsers by (settingsManager?.blockedUsers ?: kotlinx.coroutines.flow.flowOf(emptyList())).collectAsState(initial = emptyList())
    val visiblePosts = remember(posts, blockedUsers) {
        val blockedIds = blockedUsers.map { it.blockedUid }.toSet()
        if (blockedIds.isEmpty()) posts else posts.filter { it.author.id !in blockedIds }
    }
    val commentsMap by repository.commentsFlow.collectAsState()
    val conversations by repository.conversationsFlow.collectAsState()
    val statuses by repository.statusesFlow.collectAsState()
    val notifications by repository.notificationsFlow.collectAsState(initial = emptyList())
    val currentUser by repository.currentUser.collectAsState()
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
        authState.step,
        authState.currentUserId,
        authState.usernameInput,
        authState.displayName,
        authState.photoUrl,
        authState.bioInput,
        authState.isVerifiedBadge
    ) {
        if (authState.step == AuthStep.AUTHENTICATED) {
            val uid = authState.currentUserId
            if (!uid.isNullOrBlank()) {
                val baseUser = repository.currentUser.value
                val resolvedName = authState.displayName.ifBlank { baseUser.name }
                val resolvedUsername = authState.usernameInput
                    .ifBlank { authState.email.substringBefore("@") }
                    .ifBlank { baseUser.username }
                val resolvedAvatar = authState.photoUrl.ifBlank { baseUser.avatarUrl }
                val resolvedBio = authState.bioInput.ifBlank { baseUser.bio }
                repository.currentUser.value = baseUser.copy(
                    id = uid,
                    name = resolvedName,
                    username = resolvedUsername,
                    avatarUrl = resolvedAvatar,
                    bio = resolvedBio,
                    isVerified = authState.isVerifiedBadge || baseUser.isVerified
                )
            }
        }
    }

    var currentDestination by remember { mutableStateOf(PlaspamDestination.FEED) }
    var selectedAuthorId by remember { mutableStateOf<String?>(null) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var isPrivacySettingsOpen by remember { mutableStateOf(false) }
    var showCreateKnowledgeInFeed by remember { mutableStateOf(false) }
    var viewingStatusId by remember { mutableStateOf<String?>(null) }
    var activeConversationId by remember { mutableStateOf<String?>(null) }
    var activeLiveRoomId by remember { mutableStateOf<String?>(null) }
    var isStudioBoardOpen by remember { mutableStateOf(false) }
    var isPayoutSetupOpen by remember { mutableStateOf(false) }
    var isLiveRoomsOpen by remember { mutableStateOf(false) }
    var showCreateLiveFromRoomsSheet by remember { mutableStateOf(false) }
    var isLiveSummaryOpen by remember { mutableStateOf(false) }
    var lastEndedLiveSession by remember { mutableStateOf<com.zoutiw.plaspam.data.model.LiveRoomSession?>(null) }
    var savedPaymentMethod by remember(currentUser.id) {
        mutableStateOf(settingsManager?.getPayoutMethod(currentUser.id) ?: "")
    }
    var isBarsVisible by remember { mutableStateOf(true) }
    var isChatCameraOverlayActive by remember { mutableStateOf(false) }
    var isEditProfileSheetOpen by remember { mutableStateOf(false) }

    // Multi-tier optimized BackHandler system (Prioritizes deepest modal first)
    BackHandler(enabled = showCreateLiveFromRoomsSheet) {
        showCreateLiveFromRoomsSheet = false
    }

    BackHandler(enabled = isLiveSummaryOpen) {
        isLiveSummaryOpen = false
    }

    BackHandler(enabled = isLiveRoomsOpen) {
        isLiveRoomsOpen = false
    }

    BackHandler(enabled = isPayoutSetupOpen) {
        isPayoutSetupOpen = false
    }

    BackHandler(enabled = isStudioBoardOpen) {
        isStudioBoardOpen = false
    }

    BackHandler(enabled = viewingStatusId != null) {
        viewingStatusId = null
    }

    BackHandler(enabled = activeConversationId != null) {
        activeConversationId = null
    }

    BackHandler(enabled = selectedAuthorId != null) {
        selectedAuthorId = null
    }

    BackHandler(enabled = isPrivacySettingsOpen) {
        isPrivacySettingsOpen = false
    }

    BackHandler(enabled = !isPrivacySettingsOpen && isSettingsOpen) {
        isSettingsOpen = false
    }

    BackHandler(enabled = isSearchActive) {
        isSearchActive = false
        searchQuery = ""
    }

    BackHandler(enabled = showCreateKnowledgeInFeed) {
        showCreateKnowledgeInFeed = false
    }

    BackHandler(
        enabled = currentDestination != PlaspamDestination.FEED &&
                viewingStatusId == null &&
                activeConversationId == null &&
                selectedAuthorId == null &&
                !isSettingsOpen &&
                !isPrivacySettingsOpen &&
                !isSearchActive &&
                !showCreateKnowledgeInFeed
    ) {
        currentDestination = PlaspamDestination.FEED
    }

    val handleLogout = {
        isSettingsOpen = false
        isPrivacySettingsOpen = false
        isSearchActive = false
        searchQuery = ""
        showVoiceSearchDialog = false
        showCreateKnowledgeInFeed = false
        viewingStatusId = null
        activeConversationId = null
        activeLiveRoomId = null
        isStudioBoardOpen = false
        isPayoutSetupOpen = false
        isLiveRoomsOpen = false
        showCreateLiveFromRoomsSheet = false
        isLiveSummaryOpen = false
        selectedAuthorId = null
        currentDestination = PlaspamDestination.FEED
        repository.clearUserDataOnLogout()
        authViewModel.logout(activity)
    }

    if (showVoiceSearchDialog) {
        VoiceSearchDialog(
            onDismiss = { showVoiceSearchDialog = false },
            onSelectQuery = { query ->
                searchQuery = query
                isSearchActive = true
                showVoiceSearchDialog = false
            }
        )
    }

    var activeSharePost by remember { mutableStateOf<Post?>(null) }
    val currentConvId = activeConversationId
    val activeMessages by (if (currentConvId != null) repository.getMessages(currentConvId) else kotlinx.coroutines.flow.flowOf(emptyList()))
        .collectAsState(initial = emptyList())

    val unreadNotifsCount = remember(notifications) { notifications.count { !it.isRead } }
    val readConversationsSnapshot = com.zoutiw.plaspam.data.local.PlaspamChatStateStore.readConversationState.size
    val unreadMessagesCount = remember(conversations, readConversationsSnapshot) {
        com.zoutiw.plaspam.data.local.PlaspamChatStateStore.applyReadState(conversations).sumOf { it.unreadCount }
    }

    // Dedicated Full-Screen Live Rooms Screen
    if (isLiveRoomsOpen) {
        LiveRoomsScreen(
            currentUser = currentUser,
            liveSessions = liveSessions,
            onBack = { isLiveRoomsOpen = false },
            onOpenLiveRoom = { roomId ->
                isLiveRoomsOpen = false
                activeLiveRoomId = roomId
            },
            onGoLiveStudio = {
                showCreateLiveFromRoomsSheet = true
            },
            modifier = Modifier.fillMaxSize()
        )

        if (showCreateLiveFromRoomsSheet) {
            CreatePostBottomSheet(
                currentUser = currentUser,
                initialType = PostType.LIVE,
                onPublishPost = { title, content, price, _, tags, mediaUrl, type ->
                    coroutineScope.launch {
                        repository.createGeneralPost(
                            title = title,
                            content = content,
                            mediaUrl = mediaUrl,
                            type = type,
                            tags = tags,
                            priceUsd = price
                        )
                    }
                    showCreateLiveFromRoomsSheet = false
                    isLiveRoomsOpen = false
                },
                onStartLiveBroadcast = { title, description, topicTag ->
                    coroutineScope.launch {
                        playbackViewModel.closeMiniPlayer()
                        val newRoom = repository.startHostLiveSession(
                            title = title,
                            description = description,
                            topicTag = topicTag
                        )
                        showCreateLiveFromRoomsSheet = false
                        isLiveRoomsOpen = false
                        activeLiveRoomId = newRoom.id
                    }
                },
                onDismiss = { showCreateLiveFromRoomsSheet = false }
            )
        }
        return
    }

    // Dedicated Full-Screen Live End Summary Screen
    if (isLiveSummaryOpen) {
        val ended = lastEndedLiveSession
        val elapsedMinutes = ended?.let {
            (((System.currentTimeMillis() - it.startedAtMs).coerceAtLeast(60_000L)) / 60_000L).toInt()
        } ?: 0
        LiveEndSummaryScreen(
            totalViewers = ended?.viewerCount ?: 0,
            peakViewers = ended?.peakViewerCount ?: 0,
            diamondsEarned = ended?.totalDiamondsEarned ?: 0,
            durationMinutes = elapsedMinutes,
            onDismiss = {
                isLiveSummaryOpen = false
                lastEndedLiveSession = null
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // Dedicated Full-Screen Live Studio Room (Host Broadcast & Viewer Experience)
    activeLiveRoomId?.let { currentRoomId ->
        LiveStudioRoomScreen(
            roomId = currentRoomId,
            repository = repository,
            onCloseRoom = {
                val endedSession = liveSessions.find { it.id == currentRoomId }
                lastEndedLiveSession = endedSession
                val shouldShowSummary = endedSession?.isHostBroadcast == true
                activeLiveRoomId = null
                isLiveSummaryOpen = shouldShowSummary
            },
            onOpenUserProfile = { userId ->
                activeLiveRoomId = null
                selectedAuthorId = userId
                currentDestination = PlaspamDestination.PROFILE
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // Dedicated Full-Screen Payout Setup Screen
    if (isPayoutSetupOpen) {
        ProfilePayoutSetupScreen(
            currentUser = currentUser,
            onBack = { isPayoutSetupOpen = false },
            onSavePaymentMethod = { methodType, details ->
                val formattedMethod = "$methodType ($details)"
                savedPaymentMethod = formattedMethod
                settingsManager?.setPayoutMethod(currentUser.id, formattedMethod)
                coroutineScope.launch {
                    repository.notifyPayoutProcessed(formattedMethod)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // Dedicated Full-Screen Studio Board Screen
    if (isStudioBoardOpen) {
        ProfileStudioBoardScreen(
            currentUser = currentUser,
            userPosts = posts.filter { it.author.id == currentUser.id }.map { it.copy(author = currentUser) },
            onBack = { isStudioBoardOpen = false },
            onEditPost = { post, title, content, thumbnailUrl ->
                coroutineScope.launch { repository.updatePost(post.id, title, content) }
            },
            onEditPostAdvanced = { post, title, content, thumb, price, tags, audience, isVisible ->
                coroutineScope.launch {
                    repository.updatePostAdvanced(post.id, title, content, thumb, price, tags)
                }
            },
            onDeletePost = { post ->
                coroutineScope.launch { repository.deletePost(post.id) }
            },
            onToggleVisibility = { post -> },
            onOpenPayoutSetup = { isPayoutSetupOpen = true },
            savedPaymentMethod = savedPaymentMethod,
            liveSessions = liveSessions,
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // Dedicated Watch Mode (when active)
    val watchTargetPost = playbackState.activePost
    if (playbackState.isInWatchMode && watchTargetPost != null) {
        val activePost = posts.find { it.id == watchTargetPost.id } ?: watchTargetPost
        val postComments = commentsMap[activePost.id] ?: emptyList()

        WatchModeScreen(
            post = activePost,
            allRecommendedPosts = posts,
            comments = postComments,
            playbackViewModel = playbackViewModel,
            currentUser = currentUser,
            onBack = {
                playbackViewModel.minimizeToMiniPlayer()
            },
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
            onShare = { p -> activeSharePost = p },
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
            onLikeComment = { commentId ->
                repository.likeComment(activePost.id, commentId)
            },
            onReactComment = { commentId, reaction ->
                repository.reactToComment(activePost.id, commentId, reaction)
            },
            commentsMap = commentsMap,
            onLikeCommentForPost = { postId, commentId ->
                repository.likeComment(postId, commentId)
            },
            onReactCommentForPost = { postId, commentId, reaction ->
                repository.reactToComment(postId, commentId, reaction)
            },
            onSelectRecommendedPost = { recPost ->
                when (recPost.type) {
                    com.zoutiw.plaspam.data.model.PostType.KNOWLEDGE -> {
                        playbackViewModel.minimizeToMiniPlayer()
                        currentDestination = PlaspamDestination.KNOWLEDGE
                    }
                    else -> {
                        playbackViewModel.playPost(recPost, startInWatchMode = true)
                    }
                }
            },
            onOpenKnowledge = {
                playbackViewModel.minimizeToMiniPlayer()
                currentDestination = PlaspamDestination.KNOWLEDGE
            },
            onOpenAuthorProfile = { authorId ->
                playbackViewModel.setInWatchMode(false)
                selectedAuthorId = authorId
                currentDestination = PlaspamDestination.PROFILE
            }
        )

        activeSharePost?.let { sharePost ->
            SharePostBottomSheet(
                post = sharePost,
                conversations = conversations,
                onSendToChat = { convId, text ->
                    coroutineScope.launch {
                        repository.sendMessage(convId, text, null, null)
                    }
                },
                onNavigateToChat = { convId ->
                    activeSharePost = null
                    playbackViewModel.minimizeToMiniPlayer()
                    activeConversationId = convId
                    currentDestination = PlaspamDestination.MESSAGES
                },
                onShareToStatus = { title, content ->
                    val parsedStyle = com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle(sharePost.mediaUrl)
                    val alignIdx = when (parsedStyle?.textAlign) {
                        androidx.compose.ui.text.style.TextAlign.Start -> 1
                        androidx.compose.ui.text.style.TextAlign.End -> 2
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
                onDismiss = { activeSharePost = null }
            )
        }
        return
    }

    LaunchedEffect(
        currentDestination,
        isSettingsOpen,
        isSearchActive,
        isLiveRoomsOpen,
        activeLiveRoomId,
        viewingStatusId
    ) {
        if (
            currentDestination != PlaspamDestination.FEED ||
            isSettingsOpen ||
            isSearchActive ||
            isLiveRoomsOpen ||
            activeLiveRoomId != null ||
            viewingStatusId != null
        ) {
            playbackViewModel.stopFeedInlinePlayback()
        }
    }

    // Standard Scaffold with TopBar only (Floating BottomNav placed inside Box overlay)
    Scaffold(
        topBar = {
            if (currentDestination != PlaspamDestination.MESSAGES && currentDestination != PlaspamDestination.PROFILE && !isSettingsOpen && !isPrivacySettingsOpen) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != PlaspamDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
                ) {
                    PlaspamTopBar(
                        unreadNotificationsCount = unreadNotifsCount,
                        onOpenNotifications = {
                            isSearchActive = false
                            currentDestination = PlaspamDestination.NOTIFICATIONS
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
        val isTopBarVisible = currentDestination != PlaspamDestination.MESSAGES && currentDestination != PlaspamDestination.PROFILE && !isSettingsOpen && !isPrivacySettingsOpen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (isTopBarVisible) innerPadding.calculateTopPadding() else 0.dp)
        ) {
            // Main Destination Views or Plaspam Search View
            if (isPrivacySettingsOpen) {
                PrivacySettingsScreen(
                    privacySettings = authState.privacySettings,
                    isPrivateProfile = appSettings.isPrivateProfile,
                    userEmail = authState.email,
                    userPhoneNumber = authState.phoneNumberE164,
                    username = authState.usernameInput.ifBlank { currentUser.username },
                    isBiometricEnabled = authState.isBiometricEnabled,
                    onUpdatePrivacySettings = { updatedPrivacy ->
                        authViewModel.updateFullPrivacySettings(updatedPrivacy)
                    },
                    onTogglePrivateProfile = { settingsManager?.setPrivateProfile(it) },
                    onToggleBiometric = { authViewModel.toggleBiometricEnabled(it) },
                    onChangePhoneNumber = {
                        isPrivacySettingsOpen = false
                        isSettingsOpen = false
                        authViewModel.startPhoneNumberChangeFlow()
                    },
                    onSubmitPhoneNumberChange = { oldPhone, newPhone, onResult ->
                        authViewModel.changePhoneNumberAutomatically(oldPhone, newPhone, onResult)
                    },
                    onBack = { isPrivacySettingsOpen = false },
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isSettingsOpen) {
                SettingsScreen(
                    settings = appSettings,
                    onBack = { isSettingsOpen = false },
                    onThemeChange = { settingsManager?.setThemeMode(it) },
                    onLanguageChange = { settingsManager?.setLanguage(it) },
                    onTextScaleChange = { settingsManager?.setTextScale(it) },
                    onPrivateProfileToggle = { settingsManager?.setPrivateProfile(it) },
                    onDataSaverToggle = { settingsManager?.setDataSaver(it) },
                    onVideoQualityChange = { settingsManager?.setVideoQuality(it) },
                    onAutoplayWifiToggle = { settingsManager?.setAutoplayWifiOnly(it) },
                    onMuteByDefaultToggle = { settingsManager?.setMuteByDefault(it) },
                    onBackgroundAudioToggle = { settingsManager?.setBackgroundAudio(it) },
                    onSoundEffectsToggle = { settingsManager?.setSoundEffects(it) },
                    onAudioNormalizationToggle = { settingsManager?.setAudioNormalization(it) },
                    isBiometricEnabled = authState.isBiometricEnabled,
                    onToggleBiometric = { authViewModel.toggleBiometricEnabled(it) },
                    onLockSession = { authViewModel.lockSessionLocally() },
                    onLogout = handleLogout,
                    verifiedPhoneNumber = authState.phoneNumberE164,
                    discoverableByPhone = authState.privacySettings.discoverableByPhone,
                    showPhoneNumber = authState.privacySettings.showPhoneNumber,
                    onUpdatePhonePrivacy = { discoverable, showPhone ->
                        authViewModel.onPrivacyToggleChanged(discoverable, showPhone)
                    },
                    onOpenPrivacySettings = {
                        isPrivacySettingsOpen = true
                    },
                    onChangePhoneNumber = {
                        isSettingsOpen = false
                        authViewModel.startPhoneNumberChangeFlow()
                    },
                    onDeleteAccount = {
                        isSettingsOpen = false
                        authViewModel.deleteAccount(activity)
                    },
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isSearchActive) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .clickable(
                            indication = null,
                            interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                        ) {
                            isSearchActive = false
                            searchQuery = ""
                        }
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clickable(
                                indication = null,
                                interactionSource = remember { androidx.compose.foundation.interaction.MutableInteractionSource() }
                            ) {} // Consume clicks inside search content so it doesn't dismiss when tapping content
                    ) {
                        PlaspamSearchContent(
                            posts = visiblePosts,
                            searchQuery = searchQuery,
                            onSearchQueryChange = { searchQuery = it },
                            onSelectPost = { p ->
                                isSearchActive = false
                                if (p.type == com.zoutiw.plaspam.data.model.PostType.VIDEO) {
                                    playbackViewModel.playPost(p, startInWatchMode = true)
                                } else {
                                    currentDestination = PlaspamDestination.FEED
                                }
                            },
                            onSelectKnowledge = { _ ->
                                isSearchActive = false
                                currentDestination = PlaspamDestination.KNOWLEDGE
                            },
                            onSelectAuthor = { authorId ->
                                isSearchActive = false
                                selectedAuthorId = authorId
                                currentDestination = PlaspamDestination.PROFILE
                            },
                            onOpenVoiceSearch = { showVoiceSearchDialog = true },
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }
            } else {
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = {
                        fadeIn(animationSpec = tween(220)) togetherWith fadeOut(animationSpec = tween(180))
                    },
                    label = "main_screen_tab_transition",
                    modifier = Modifier.fillMaxSize()
                ) { destination ->
                    when (destination) {
                PlaspamDestination.FEED -> {
                    FeedScreen(
                        posts = visiblePosts,
                        commentsMap = commentsMap,
                        onLike = { p ->
                            coroutineScope.launch { repository.toggleLike(p.id, p.isLiked, p.likesCount) }
                        },
                        onSave = { p ->
                            coroutineScope.launch { repository.toggleSave(p.id, p.isSaved) }
                        },
                        onShare = { p -> activeSharePost = p },
                        onFollowAuthor = { authorId, isFollowing ->
                            coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) }
                        },
                        onOpenWatchMode = { p ->
                            coroutineScope.launch { repository.recordInteraction(p.id, 3.5f) }
                            playbackViewModel.playPost(p, startInWatchMode = true)
                        },
                        onOpenKnowledge = { p ->
                            coroutineScope.launch { repository.recordInteraction(p.id, 3.0f) }
                            currentDestination = PlaspamDestination.KNOWLEDGE
                        },
                        onOpenAuthorProfile = { authorId ->
                            selectedAuthorId = authorId
                            currentDestination = PlaspamDestination.PROFILE
                        },
                        onAddComment = { postId, text, parentId ->
                            coroutineScope.launch { repository.addComment(postId, text, parentId) }
                        },
                        onLikeComment = { postId, commentId ->
                            repository.likeComment(postId, commentId)
                        },
                        onReactComment = { postId, commentId, reaction ->
                            repository.reactToComment(postId, commentId, reaction)
                        },
                        isLoading = isInitialLoading,
                        currentUser = currentUser,
                        onCreateKnowledge = { title, content, price, category, tags ->
                            coroutineScope.launch {
                                repository.createKnowledgePost(title, content, price, category, tags)
                            }
                        },
                        onCreatePost = { title, content, mediaUrl, type, tags, price ->
                            coroutineScope.launch {
                                if (type == com.zoutiw.plaspam.data.model.PostType.KNOWLEDGE || price > 0.0) {
                                    repository.createKnowledgePost(
                                        title = title,
                                        content = content,
                                        priceUsd = price,
                                        resourceType = "Masterclass Dijital",
                                        tags = tags,
                                        mediaUrl = mediaUrl
                                    )
                                } else {
                                    repository.createGeneralPost(
                                        title = title,
                                        content = content,
                                        mediaUrl = mediaUrl,
                                        type = type,
                                        tags = tags,
                                        priceUsd = price
                                    )
                                }
                            }
                        },
                        liveSessions = liveSessions,
                        onOpenLiveRoom = { roomId ->
                            playbackViewModel.closeMiniPlayer()
                            activeLiveRoomId = roomId
                        },
                        onOpenLiveRoomForPost = { livePost ->
                            playbackViewModel.closeMiniPlayer()
                            val room = repository.getOrCreateLiveRoomForPost(livePost)
                            activeLiveRoomId = room.id
                        },
                        onStartLiveBroadcast = { title, description, topicTag ->
                            coroutineScope.launch {
                                playbackViewModel.closeMiniPlayer()
                                val newRoom = repository.startHostLiveSession(
                                    title = title,
                                    description = description,
                                    topicTag = topicTag
                                )
                                activeLiveRoomId = newRoom.id
                            }
                        },
                        requestOpenCreateKnowledge = showCreateKnowledgeInFeed,
                        onResetCreateKnowledgeRequest = { showCreateKnowledgeInFeed = false },
                        onShowBarsChanged = { isBarsVisible = it },
                        activeVideoPostId = playbackState.activePost?.id,
                        isVideoPlayingInline = playbackState.isInlineFeedPlayback && !playbackState.isMiniPlayerActive && !playbackState.isInWatchMode,
                        isVideoMuted = playbackState.isMuted,
                        currentVideoPositionMs = playbackState.currentPositionMs,
                        currentVideoDurationMs = playbackState.durationMs,
                        onAutoPlayVideo = { p ->
                            playbackViewModel.playFeedInline(p)
                        },
                        onStopAutoPlayVideo = {
                            playbackViewModel.stopFeedInlinePlayback()
                        },
                        onToggleVideoMute = { _ ->
                            playbackViewModel.toggleMute()
                        },
                        onSeekVideoTo = { p, targetMs ->
                            if (playbackState.activePost?.id != p.id) {
                                playbackViewModel.playFeedInline(p)
                            }
                            playbackViewModel.seekTo(targetMs)
                        },
                        onAttachPlayerView = { playbackViewModel.attachPlayerView(it) },
                        onDetachPlayerView = { playbackViewModel.detachPlayerView(it) }
                    )
                }

                PlaspamDestination.KNOWLEDGE -> {
                    KnowledgeScreen(
                        posts = visiblePosts,
                        onPurchaseKnowledge = { post ->
                            coroutineScope.launch { repository.purchaseKnowledge(post) }
                        },
                        onCreateKnowledge = { title, content, price, category, tags ->
                            coroutineScope.launch {
                                repository.createKnowledgePost(title, content, price, category, tags)
                            }
                        }
                    )
                }

                PlaspamDestination.MESSAGES -> {
                    MessagingScreen(
                        conversations = conversations,
                        statuses = statuses,
                        onCameraOverlayVisibilityChanged = { isChatCameraOverlayActive = it },
                        activeConversationId = activeConversationId,
                        messages = activeMessages,
                        currentUser = currentUser,
                        onSelectConversation = { convId ->
                            activeConversationId = convId
                            coroutineScope.launch { repository.markConversationAsRead(convId) }
                        },
                        onEnsureConversation = { user ->
                            repository.ensureDirectConversation(user)
                        },
                        onBackToList = { activeConversationId = null },
                        onSendMessage = { convId, text, mediaUrl, mediaType, isOutgoing ->
                            coroutineScope.launch {
                                repository.sendMessage(convId, text, mediaUrl, mediaType, isOutgoing)
                            }
                        },
                        onRetryMessage = { msgId ->
                            coroutineScope.launch { repository.retryMessage(msgId, activeConversationId ?: "") }
                        },
                        onMarkConversationRead = { convId ->
                            coroutineScope.launch { repository.markConversationAsRead(convId) }
                        },
                        onTogglePartnerOnline = { convId, isOnline ->
                            coroutineScope.launch { repository.setPartnerOnlineStatus(convId, isOnline) }
                        },
                        onSimulatePartnerRead = { convId ->
                            coroutineScope.launch { repository.markConversationReadByRecipient(convId) }
                        },
                        onPostStatus = { title, content ->
                            coroutineScope.launch { repository.postUsefulIdea(title, content) }
                        },
                        onPostStatusRich = { payload ->
                            coroutineScope.launch {
                                repository.postUsefulIdea(
                                    title = payload.title,
                                    content = payload.content,
                                    mediaUrl = payload.mediaUrl,
                                    mediaType = payload.mediaType,
                                    backgroundGradientIndex = payload.backgroundGradientIndex,
                                    audioTrackTitle = payload.audioTrackTitle,
                                    categoryBadge = payload.categoryBadge,
                                    privacyAudience = payload.privacyAudience,
                                    durationHours = payload.durationHours,
                                    fontStyleIndex = payload.fontStyleIndex,
                                    textAlignIndex = payload.textAlignIndex,
                                    giftId = payload.giftId,
                                    stickerId = payload.stickerId,
                                    voiceDurationSeconds = payload.voiceDurationSeconds
                                )
                            }
                        },
                        commentsMap = commentsMap,
                        onAddComment = { postId, text, parentId ->
                            coroutineScope.launch { repository.addComment(postId, text, parentId) }
                        },
                        onLikeComment = { postId, commentId ->
                            repository.likeComment(postId, commentId)
                        },
                        onReactComment = { postId, commentId, reaction ->
                            repository.reactToComment(postId, commentId, reaction)
                        },
                        onOpenStatus = { statId ->
                            viewingStatusId = statId
                        },
                        onOpenAuthorProfile = { authorId ->
                            activeConversationId = null
                            selectedAuthorId = authorId
                            currentDestination = PlaspamDestination.PROFILE
                        }
                    )
                }

                PlaspamDestination.NOTIFICATIONS -> {
                    NotificationsScreen(
                        notifications = notifications,
                        onSelectNotification = { notif ->
                            coroutineScope.launch {
                                repository.markNotificationRead(notif.id)
                            }
                            when (notif.type) {
                                NotificationType.MESSAGE -> {
                                    currentDestination = PlaspamDestination.MESSAGES
                                }
                                NotificationType.PURCHASE -> {
                                    currentDestination = PlaspamDestination.KNOWLEDGE
                                }
                                NotificationType.LIKE, NotificationType.COMMENT -> {
                                    val target = posts.find { it.id == notif.targetId }
                                    if (target != null && target.type == com.zoutiw.plaspam.data.model.PostType.VIDEO) {
                                        playbackViewModel.playPost(target, startInWatchMode = true)
                                    } else {
                                        currentDestination = PlaspamDestination.FEED
                                    }
                                }
                                NotificationType.FOLLOW -> {
                                    currentDestination = PlaspamDestination.PROFILE
                                }
                            }
                        },
                        onMarkAllRead = {
                            coroutineScope.launch {
                                notifications.forEach { repository.markNotificationRead(it.id) }
                            }
                        }
                    )
                }

                PlaspamDestination.PROFILE -> {
                    val targetUser = if (selectedAuthorId != null) {
                        if (selectedAuthorId == currentUser.id) currentUser
                        else posts.find { it.author.id == selectedAuthorId }?.author
                             ?: statuses.find { it.author.id == selectedAuthorId }?.author
                             ?: conversations.find { it.participant.id == selectedAuthorId }?.participant
                             ?: currentUser
                    } else {
                        currentUser
                    }
                    val isOwn = (selectedAuthorId == null || selectedAuthorId == currentUser.id)

                    ProfileScreen(
                        user = targetUser,
                        allPosts = posts,
                        liveSessions = liveSessions,
                        isBiometricEnabled = isOwn && authState.isBiometricEnabled,
                        onToggleBiometric = { enabled -> if (isOwn) authViewModel.toggleBiometricEnabled(enabled) },
                        onLockSession = { if (isOwn) authViewModel.lockSessionLocally() },
                        onLogout = { if (isOwn) handleLogout() },
                        settingsManager = settingsManager,
                        appSettings = appSettings,
                        onOpenSettings = if (isOwn) ({ isSettingsOpen = true }) else null,
                        onOpenPrivacySettings = if (isOwn) ({ isPrivacySettingsOpen = true }) else null,
                        privacySettings = if (isOwn) authState.privacySettings else com.zoutiw.plaspam.data.model.UserPrivacySettings(),
                        userEmail = if (isOwn) authState.email else "",
                        userPhone = if (isOwn) authState.phoneNumberE164 else "",
                        isOwnProfile = isOwn,
                        onBack = {
                            if (selectedAuthorId != null) {
                                selectedAuthorId = null
                            } else {
                                currentDestination = PlaspamDestination.FEED
                            }
                        },
                        onUpdateProfile = { name, username, bio, interests ->
                            if (isOwn) {
                                val latestAvatar = repository.currentUser.value.avatarUrl
                                repository.currentUser.value = repository.currentUser.value.copy(
                                    name = name,
                                    username = username,
                                    bio = bio,
                                    interests = interests,
                                    avatarUrl = latestAvatar
                                )
                                authViewModel.syncUpdatedProfile(
                                    displayName = name,
                                    username = username,
                                    bio = bio,
                                    photoUrl = latestAvatar
                                )
                            }
                        },
                        onUpdateAvatar = { newAvatarUrl ->
                            if (isOwn) {
                                repository.currentUser.value = repository.currentUser.value.copy(
                                    avatarUrl = newAvatarUrl
                                )
                                authViewModel.onProfilePhotoSelected(newAvatarUrl)
                            }
                        },
                        onLike = { p ->
                            coroutineScope.launch { repository.toggleLike(p.id, p.isLiked, p.likesCount) }
                        },
                        onComment = { },
                        onSave = { p ->
                            coroutineScope.launch { repository.toggleSave(p.id, p.isSaved) }
                        },
                        onShare = { p -> activeSharePost = p },
                        onFollowAuthor = { authorId, isFollowing ->
                            coroutineScope.launch { repository.toggleFollowAuthor(authorId, isFollowing) }
                        },
                        onOpenWatchMode = { p ->
                            playbackViewModel.playPost(p, startInWatchMode = true)
                        },
                        onOpenKnowledge = {
                            currentDestination = PlaspamDestination.KNOWLEDGE
                        },
                        onOpenAuthorProfile = { authorId ->
                            selectedAuthorId = authorId
                            currentDestination = PlaspamDestination.PROFILE
                        },
                        onEditPost = { post, title, content ->
                            if (isOwn) {
                                coroutineScope.launch { repository.updatePost(post.id, title, content) }
                            }
                        },
                        onDeletePost = { post ->
                            if (isOwn) {
                                coroutineScope.launch { repository.deletePost(post.id) }
                            }
                        },
                        currentUser = currentUser,
                        commentsMap = commentsMap,
                        onAddComment = { postId, text, parentId ->
                            coroutineScope.launch { repository.addComment(postId, text, parentId) }
                        },
                        onLikeComment = { postId, commentId ->
                            repository.likeComment(postId, commentId)
                        },
                        onReactComment = { postId, commentId, reaction ->
                            repository.reactToComment(postId, commentId, reaction)
                        },
                        isLoading = isInitialLoading,
                        onOpenStudioBoard = if (isOwn) ({ isStudioBoardOpen = true }) else ({}),
                        onEditProfileSheetChanged = { isEditProfileSheetOpen = it },
                        firestoreRepository = firestoreRepository,
                        userRole = if (isOwn) authState.userRole else com.zoutiw.plaspam.data.model.UserRole.USER
                    )
                }
            }
        }
    }

            // In-App Docked Miniplayer: Docked at bottom right above the bottom nav & safe area!
            val miniPlayerProgress = if (playbackState.durationMs > 0L) {
                (playbackState.currentPositionMs.toFloat() / playbackState.durationMs.toFloat()).coerceIn(0f, 1f)
            } else {
                0f
            }
            MiniPlayerFloating(
                visible = playbackState.isMiniPlayerActive && playbackState.activePost != null && viewingStatusId == null,
                post = playbackState.activePost,
                isPlaying = playbackState.isPlaying,
                exoPlayer = playbackViewModel.exoPlayer,
                onTogglePlayPause = { playbackViewModel.togglePlayPause() },
                onClickMiniPlayer = {
                    playbackViewModel.setInWatchMode(true)
                },
                onClose = {
                    playbackViewModel.closeMiniPlayer()
                },
                progress = miniPlayerProgress,
                onAttachPlayerView = { playbackViewModel.attachPlayerView(it) },
                onDetachPlayerView = { playbackViewModel.detachPlayerView(it) },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = if (activeConversationId == null && !isSettingsOpen && !isPrivacySettingsOpen && viewingStatusId == null && !isChatCameraOverlayActive) 86.dp else 16.dp)
            )

            // Modern Floating Overlay Bottom Navigation Bar (Hidden when viewing status, in chat, settings, privacy settings, camera overlay, or edit profile sheet active)
            if (activeConversationId == null && !isSettingsOpen && !isPrivacySettingsOpen && viewingStatusId == null && !isChatCameraOverlayActive && !isEditProfileSheetOpen) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != PlaspamDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    PlaspamBottomNav(
                        currentDestination = currentDestination,
                        onNavigate = { dest ->
                            currentDestination = dest
                            isSettingsOpen = false
                            isSearchActive = false
                            searchQuery = ""
                            if (dest == PlaspamDestination.PROFILE) {
                                selectedAuthorId = null
                            }
                            if (dest != PlaspamDestination.MESSAGES) {
                                activeConversationId = null
                            }
                        },
                        onOpenCreateKnowledge = {
                            currentDestination = PlaspamDestination.FEED
                            isSettingsOpen = false
                            activeConversationId = null
                            showCreateKnowledgeInFeed = true
                        },
                        unreadMessagesCount = unreadMessagesCount,
                        unreadNotificationsCount = unreadNotifsCount,
                        userAvatarUrl = currentUser.avatarUrl
                    )
                }
            }
        }

        // Fullscreen Status / Vertical Story Viewer with smooth animated entrance and exit
        AnimatedVisibility(
            visible = viewingStatusId != null,
            enter = slideInVertically(
                initialOffsetY = { it },
                animationSpec = tween(320, easing = FastOutSlowInEasing)
            ) + fadeIn(animationSpec = tween(250)),
            exit = slideOutVertically(
                targetOffsetY = { it },
                animationSpec = tween(280, easing = FastOutSlowInEasing)
            ) + fadeOut(animationSpec = tween(200))
        ) {
            if (viewingStatusId != null) {
                PlaspamStatusFeedScreen(
                    statuses = statuses,
                    initialStatusId = viewingStatusId,
                    onDismiss = { viewingStatusId = null },
                    onLikeStatus = { statId -> coroutineScope.launch { repository.recordInteraction(statId, 2.0f) } },
                    onShareStatus = { stat ->
                        activeSharePost = Post(
                            id = stat.id,
                            author = stat.author,
                            type = com.zoutiw.plaspam.data.model.PostType.TEXT,
                            title = stat.title,
                            content = stat.content,
                            timestamp = stat.timestamp
                        )
                    },
                    commentsMap = commentsMap,
                    onAddComment = { postId, text, parentId ->
                        coroutineScope.launch { repository.addComment(postId, text, parentId) }
                    },
                    onLikeComment = { postId, commentId ->
                        repository.likeComment(postId, commentId)
                    },
                    onReactComment = { postId, commentId, reaction ->
                        repository.reactToComment(postId, commentId, reaction)
                    },
                    onOpenAuthorProfile = { authorId ->
                        viewingStatusId = null
                        selectedAuthorId = authorId
                        currentDestination = PlaspamDestination.PROFILE
                    },
                    enableInternalShareSheet = false,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        activeSharePost?.let { sharePost ->
            SharePostBottomSheet(
                post = sharePost,
                conversations = conversations,
                onSendToChat = { convId, text ->
                    coroutineScope.launch {
                        repository.sendMessage(convId, text, null, null)
                    }
                },
                onNavigateToChat = { convId ->
                    activeSharePost = null
                    activeConversationId = convId
                    currentDestination = PlaspamDestination.MESSAGES
                },
                onShareToStatus = { title, content ->
                    val parsedStyle = com.zoutiw.plaspam.ui.components.parseStudioTextPostStyle(sharePost.mediaUrl)
                    val alignIdx = when (parsedStyle?.textAlign) {
                        androidx.compose.ui.text.style.TextAlign.Start -> 1
                        androidx.compose.ui.text.style.TextAlign.End -> 2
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
                onDismiss = { activeSharePost = null }
            )
        }
    }
}

