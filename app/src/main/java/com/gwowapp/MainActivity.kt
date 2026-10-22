package com.gwowapp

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
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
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
import com.gwowapp.data.model.AppSettings
import com.gwowapp.data.model.ThemeMode
import com.gwowapp.data.settings.SettingsManager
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.viewmodel.compose.viewModel
import com.gwowapp.auth.AuthStep
import com.gwowapp.auth.AuthViewModel
import com.gwowapp.data.model.NotificationType
import com.gwowapp.data.model.Post
import com.gwowapp.data.repository.GwowRepository
import com.gwowapp.playback.PlaybackViewModel
import com.gwowapp.ui.components.GwowBottomNav
import com.gwowapp.ui.components.GwowDestination
import com.gwowapp.ui.components.GwowTopBar
import com.gwowapp.ui.components.MiniPlayerFloating
import com.gwowapp.ui.components.SharePostBottomSheet
import com.gwowapp.ui.components.VoiceSearchDialog
import com.gwowapp.ui.components.YouTubeSearchContent
import com.gwowapp.ui.screens.AuthScreen
import com.gwowapp.ui.screens.FeedScreen
import com.gwowapp.ui.screens.KnowledgeScreen
import com.gwowapp.ui.screens.LiveStudioRoomScreen
import com.gwowapp.ui.screens.MessagingScreen
import com.gwowapp.ui.screens.NotificationsScreen
import com.gwowapp.ui.screens.ProfileScreen
import com.gwowapp.ui.screens.SettingsScreen
import com.gwowapp.ui.screens.StatusTikTokFeedScreen
import com.gwowapp.ui.screens.WatchModeScreen
import com.gwowapp.ui.theme.GwowTheme
import com.gwowapp.ui.theme.MyApplicationTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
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
                Density(
                    density = currentDensity.density,
                    fontScale = currentDensity.fontScale * settings.textScale.scale
                )
            }

            CompositionLocalProvider(LocalDensity provides customDensity) {
                GwowTheme(darkTheme = isDarkTheme) {
                    GwowMainApp(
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
fun GwowMainApp(
    activity: FragmentActivity,
    isDarkTheme: Boolean,
    onToggleDarkTheme: () -> Unit,
    settingsManager: SettingsManager? = null,
    appSettings: AppSettings = AppSettings(),
    authViewModel: AuthViewModel = viewModel(),
    playbackViewModel: PlaybackViewModel = viewModel()
) {
    val coroutineScope = rememberCoroutineScope()
    val repository = remember { GwowRepository(activity.applicationContext) }

    val authState by authViewModel.uiState.collectAsState()
    val playbackState by playbackViewModel.uiState.collectAsState()

    val posts by repository.postsFlow.collectAsState(initial = emptyList())
    val commentsMap by repository.commentsFlow.collectAsState()
    val conversations by repository.conversationsFlow.collectAsState()
    val statuses by repository.statusesFlow.collectAsState()
    val notifications by repository.notificationsFlow.collectAsState(initial = emptyList())
    val currentUser by repository.currentUser.collectAsState()
    val liveSessions by repository.liveSessionsFlow.collectAsState()

    var isInitialLoading by remember { mutableStateOf(true) }
    LaunchedEffect(Unit) {
        delay(700)
        isInitialLoading = false
    }

    var currentDestination by remember { mutableStateOf(GwowDestination.FEED) }
    var selectedAuthorId by remember { mutableStateOf<String?>(null) }
    var isSearchActive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var showVoiceSearchDialog by remember { mutableStateOf(false) }
    var isSettingsOpen by remember { mutableStateOf(false) }
    var showCreateKnowledgeInFeed by remember { mutableStateOf(false) }
    var viewingStatusId by remember { mutableStateOf<String?>(null) }
    var activeConversationId by remember { mutableStateOf<String?>(null) }
    var activeLiveRoomId by remember { mutableStateOf<String?>(null) }
    var isBarsVisible by remember { mutableStateOf(true) }

    // Multi-tier optimized BackHandler system (Prioritizes deepest modal first)
    BackHandler(enabled = viewingStatusId != null) {
        viewingStatusId = null
    }

    BackHandler(enabled = activeConversationId != null) {
        activeConversationId = null
    }

    BackHandler(enabled = selectedAuthorId != null) {
        selectedAuthorId = null
    }

    BackHandler(enabled = isSettingsOpen) {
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
        enabled = currentDestination != GwowDestination.FEED &&
                viewingStatusId == null &&
                activeConversationId == null &&
                selectedAuthorId == null &&
                !isSettingsOpen &&
                !isSearchActive &&
                !showCreateKnowledgeInFeed
    ) {
        currentDestination = GwowDestination.FEED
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
    val activeMessages by (if (activeConversationId != null) repository.getMessages(activeConversationId!!) else kotlinx.coroutines.flow.flowOf(emptyList()))
        .collectAsState(initial = emptyList())

    val unreadNotifsCount = remember(notifications) { notifications.count { !it.isRead } }
    val unreadMessagesCount = remember(conversations) { conversations.sumOf { it.unreadCount } }

    // Authentication Gate & Local Biometric Lock
    if (authState.step != AuthStep.AUTHENTICATED || authState.isSessionLockedLocally) {
        AuthScreen(
            state = authState,
            onEmailChanged = { authViewModel.onEmailChanged(it) },
            onOtpChanged = { authViewModel.onOtpChanged(it) },
            onSendEmailOtp = { authViewModel.sendEmailOtp() },
            onVerifyOtp = { authViewModel.verifyOtp() },
            onResendOtp = { authViewModel.resendOtp() },
            onUnlockBiometric = {
                authViewModel.unlockSessionBiometrically(activity) { }
            }
        )
        return
    }

    // Dedicated Full-Screen Live Studio Room (Host Broadcast & Viewer Experience)
    if (activeLiveRoomId != null) {
        LiveStudioRoomScreen(
            roomId = activeLiveRoomId!!,
            repository = repository,
            onCloseRoom = {
                activeLiveRoomId = null
            },
            onOpenUserProfile = { userId ->
                activeLiveRoomId = null
                selectedAuthorId = userId
                currentDestination = GwowDestination.PROFILE
            },
            modifier = Modifier.fillMaxSize()
        )
        return
    }

    // Dedicated Watch Mode (when active)
    if (playbackState.isInWatchMode && playbackState.activePost != null) {
        val activePost = posts.find { it.id == playbackState.activePost?.id } ?: playbackState.activePost!!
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
                    com.gwowapp.data.model.PostType.KNOWLEDGE -> {
                        playbackViewModel.minimizeToMiniPlayer()
                        currentDestination = GwowDestination.KNOWLEDGE
                    }
                    else -> {
                        playbackViewModel.playPost(recPost, startInWatchMode = true)
                    }
                }
            },
            onOpenKnowledge = {
                playbackViewModel.minimizeToMiniPlayer()
                currentDestination = GwowDestination.KNOWLEDGE
            },
            onOpenAuthorProfile = { authorId ->
                playbackViewModel.setInWatchMode(false)
                selectedAuthorId = authorId
                currentDestination = GwowDestination.PROFILE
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
                    currentDestination = GwowDestination.MESSAGES
                },
                onShareToStatus = { title, content ->
                    coroutineScope.launch {
                        repository.postUsefulIdea(title, content)
                    }
                },
                onDismiss = { activeSharePost = null }
            )
        }
        return
    }

    // Standard Scaffold with TopBar only (Floating BottomNav placed inside Box overlay)
    Scaffold(
        topBar = {
            if (currentDestination != GwowDestination.MESSAGES && currentDestination != GwowDestination.PROFILE && !isSettingsOpen) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != GwowDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { -it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { -it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150))
                ) {
                    GwowTopBar(
                        unreadNotificationsCount = unreadNotifsCount,
                        onOpenNotifications = {
                            isSearchActive = false
                            currentDestination = GwowDestination.NOTIFICATIONS
                        },
                        searchQuery = searchQuery,
                        onSearchQueryChange = { searchQuery = it },
                        isSearchActive = isSearchActive,
                        onSearchActiveChange = { isSearchActive = it },
                        onVoiceSearchClick = { showVoiceSearchDialog = true }
                    )
                }
            }
        }
    ) { innerPadding ->
        val isTopBarVisible = currentDestination != GwowDestination.MESSAGES && currentDestination != GwowDestination.PROFILE && !isSettingsOpen
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = if (isTopBarVisible) innerPadding.calculateTopPadding() else 0.dp)
        ) {
            // Main Destination Views or YouTube Search View
            if (isSettingsOpen) {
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
                    onLogout = { authViewModel.logout() },
                    modifier = Modifier.fillMaxSize()
                )
            } else if (isSearchActive) {
                YouTubeSearchContent(
                    posts = posts,
                    searchQuery = searchQuery,
                    onSearchQueryChange = { searchQuery = it },
                    onSelectPost = { p ->
                        isSearchActive = false
                        if (p.type == com.gwowapp.data.model.PostType.VIDEO) {
                            playbackViewModel.playPost(p, startInWatchMode = true)
                        } else {
                            currentDestination = GwowDestination.FEED
                        }
                    },
                    onSelectKnowledge = { _ ->
                        isSearchActive = false
                        currentDestination = GwowDestination.KNOWLEDGE
                    },
                    onSelectAuthor = { authorId ->
                        isSearchActive = false
                        selectedAuthorId = authorId
                        currentDestination = GwowDestination.PROFILE
                    },
                    onOpenVoiceSearch = { showVoiceSearchDialog = true },
                    modifier = Modifier.fillMaxSize()
                )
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
                GwowDestination.FEED -> {
                    FeedScreen(
                        posts = posts,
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
                            currentDestination = GwowDestination.KNOWLEDGE
                        },
                        onOpenAuthorProfile = { authorId ->
                            selectedAuthorId = authorId
                            currentDestination = GwowDestination.PROFILE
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
                        isLoading = isInitialLoading || posts.isEmpty(),
                        currentUser = currentUser,
                        onCreateKnowledge = { title, content, price, category, tags ->
                            coroutineScope.launch {
                                repository.createKnowledgePost(title, content, price, category, tags)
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
                        onShowBarsChanged = { isBarsVisible = it }
                    )
                }

                GwowDestination.KNOWLEDGE -> {
                    KnowledgeScreen(
                        posts = posts,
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

                GwowDestination.MESSAGES -> {
                    MessagingScreen(
                        conversations = conversations,
                        statuses = statuses,
                        activeConversationId = activeConversationId,
                        messages = activeMessages,
                        currentUser = currentUser,
                        onSelectConversation = { convId ->
                            activeConversationId = convId
                            coroutineScope.launch { repository.markConversationAsRead(convId) }
                        },
                        onBackToList = { activeConversationId = null },
                        onSendMessage = { convId, text, mediaUrl, mediaType, isOutgoing ->
                            coroutineScope.launch {
                                repository.sendMessage(convId, text, mediaUrl, mediaType, isOutgoing)
                            }
                        },
                        onRetryMessage = { msgId ->
                            coroutineScope.launch { repository.retryMessage(msgId) }
                        },
                        onMarkConversationRead = { convId ->
                            coroutineScope.launch { repository.markConversationAsRead(convId) }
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
                            currentDestination = GwowDestination.PROFILE
                        }
                    )
                }

                GwowDestination.NOTIFICATIONS -> {
                    NotificationsScreen(
                        notifications = notifications,
                        onSelectNotification = { notif ->
                            coroutineScope.launch {
                                repository.markNotificationRead(notif.id)
                            }
                            when (notif.type) {
                                NotificationType.MESSAGE -> {
                                    currentDestination = GwowDestination.MESSAGES
                                }
                                NotificationType.PURCHASE -> {
                                    currentDestination = GwowDestination.KNOWLEDGE
                                }
                                NotificationType.LIKE, NotificationType.COMMENT -> {
                                    val target = posts.find { it.id == notif.targetId }
                                    if (target != null && target.type == com.gwowapp.data.model.PostType.VIDEO) {
                                        playbackViewModel.playPost(target, startInWatchMode = true)
                                    } else {
                                        currentDestination = GwowDestination.FEED
                                    }
                                }
                                NotificationType.FOLLOW -> {
                                    currentDestination = GwowDestination.PROFILE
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

                GwowDestination.PROFILE -> {
                    val targetUser = if (selectedAuthorId != null) {
                        if (selectedAuthorId == currentUser.id) currentUser
                        else posts.find { it.author.id == selectedAuthorId }?.author
                             ?: statuses.find { it.author.id == selectedAuthorId }?.author
                             ?: conversations.find { it.participant.id == selectedAuthorId }?.participant
                             ?: com.gwowapp.data.mock.MockChatData.sampleUsers.find { it.id == selectedAuthorId }
                             ?: currentUser
                    } else {
                        currentUser
                    }
                    val isOwn = (selectedAuthorId == null || selectedAuthorId == currentUser.id)

                    ProfileScreen(
                        user = targetUser,
                        allPosts = posts,
                        isBiometricEnabled = authState.isBiometricEnabled,
                        onToggleBiometric = { authViewModel.toggleBiometricEnabled(it) },
                        onLockSession = { authViewModel.lockSessionLocally() },
                        onLogout = { authViewModel.logout() },
                        settingsManager = settingsManager,
                        appSettings = appSettings,
                        onOpenSettings = { isSettingsOpen = true },
                        isOwnProfile = isOwn,
                        onBack = {
                            if (selectedAuthorId != null) {
                                selectedAuthorId = null
                            } else {
                                currentDestination = GwowDestination.FEED
                            }
                        },
                        onUpdateProfile = { name, username, bio, interests ->
                            repository.currentUser.value = currentUser.copy(
                                name = name,
                                username = username,
                                bio = bio,
                                interests = interests
                            )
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
                            currentDestination = GwowDestination.KNOWLEDGE
                        },
                        onOpenAuthorProfile = { authorId ->
                            selectedAuthorId = authorId
                            currentDestination = GwowDestination.PROFILE
                        },
                        onEditPost = { post, title, content ->
                            coroutineScope.launch { repository.updatePost(post.id, title, content) }
                        },
                        onDeletePost = { post ->
                            coroutineScope.launch { repository.deletePost(post.id) }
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
                        isLoading = isInitialLoading || posts.isEmpty()
                    )
                }
            }
        }
    }

            // In-App Docked Miniplayer: Docked at bottom right above the bottom nav & safe area!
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
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 16.dp, bottom = if (activeConversationId == null && !isSettingsOpen && viewingStatusId == null) 86.dp else 16.dp)
            )

            // Modern Floating Overlay Bottom Navigation Bar (Hidden when viewing status, in chat, or settings, or scrolling down in feed)
            if (activeConversationId == null && !isSettingsOpen && viewingStatusId == null) {
                AnimatedVisibility(
                    visible = isBarsVisible || currentDestination != GwowDestination.FEED,
                    enter = slideInVertically(initialOffsetY = { it }, animationSpec = tween(200)) + fadeIn(animationSpec = tween(150)),
                    exit = slideOutVertically(targetOffsetY = { it }, animationSpec = tween(200)) + fadeOut(animationSpec = tween(150)),
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    GwowBottomNav(
                        currentDestination = currentDestination,
                        onNavigate = { dest ->
                            currentDestination = dest
                            isSettingsOpen = false
                            if (dest == GwowDestination.PROFILE) {
                                selectedAuthorId = null
                            }
                            if (dest != GwowDestination.MESSAGES) {
                                activeConversationId = null
                            }
                        },
                        onOpenCreateKnowledge = {
                            currentDestination = GwowDestination.FEED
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

        // Fullscreen Status / TikTok Story Viewer with smooth animated entrance and exit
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
                StatusTikTokFeedScreen(
                    statuses = statuses,
                    initialStatusId = viewingStatusId,
                    onDismiss = { viewingStatusId = null },
                    onLikeStatus = { statId -> coroutineScope.launch { repository.recordInteraction(statId, 2.0f) } },
                    onShareStatus = { stat ->
                        activeSharePost = Post(
                            id = stat.id,
                            author = stat.author,
                            type = com.gwowapp.data.model.PostType.TEXT,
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
                        currentDestination = GwowDestination.PROFILE
                    },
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
                    currentDestination = GwowDestination.MESSAGES
                },
                onShareToStatus = { title, content ->
                    coroutineScope.launch {
                        repository.postUsefulIdea(title, content)
                    }
                },
                onDismiss = { activeSharePost = null }
            )
        }
    }
}

// Test Compatibility Composables
@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(text = "Hello $name!", modifier = modifier)
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    MyApplicationTheme { Greeting("Android") }
}
