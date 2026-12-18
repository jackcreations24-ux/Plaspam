package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.domain.usecase.CheckUsernameAvailabilityUseCase
import com.zoutiw.plaspam.domain.usecase.UpdateUserProfileUseCase
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.util.PlaspamFormattingUtils
import com.zoutiw.plaspam.util.ProfilePhotoManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    user: User,
    allPosts: List<Post>,
    isBiometricEnabled: Boolean,
    onToggleBiometric: (Boolean) -> Unit,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onUpdateProfile: (name: String, username: String, bio: String, interests: List<String>) -> Unit,
    onLike: (Post) -> Unit,
    onComment: (Post) -> Unit,
    onSave: (Post) -> Unit,
    onShare: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    commentsMap: Map<String, List<Comment>> = emptyMap(),
    onAddComment: (String, String, String?) -> Unit = { _, _, _ -> },
    onLikeComment: (String, String) -> Unit = { _, _ -> },
    onReactComment: (String, String, String) -> Unit = { _, _, _ -> },
    settingsManager: SettingsManager? = null,
    appSettings: AppSettings = AppSettings(),
    onOpenSettings: (() -> Unit)? = null,
    onOpenPrivacySettings: (() -> Unit)? = null,
    privacySettings: UserPrivacySettings = UserPrivacySettings(),
    userEmail: String = "",
    userPhone: String = "",
    isOwnProfile: Boolean = true,
    onBack: (() -> Unit)? = null,
    onOpenAuthorProfile: (String) -> Unit = {},
    onEditPost: (Post, String, String) -> Unit = { _, _, _ -> },
    onDeletePost: (Post) -> Unit = {},
    currentUser: User = user,
    isLoading: Boolean = false,
    onOpenStudioBoard: () -> Unit = {},
    onEditProfileSheetChanged: (Boolean) -> Unit = {},
    onUpdateAvatar: (String) -> Unit = {},
    onUpdateCover: (String) -> Unit = {},
    firestoreRepository: PlaspamFirestoreRepository? = null,
    userRole: UserRole = UserRole.USER,
    liveSessions: List<LiveRoomSession> = emptyList(),
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    var selectedTab by rememberSaveable { mutableIntStateOf(0) }
    var showEditProfileSheet by rememberSaveable { mutableStateOf(false) }
    var showPhotoSetupSheet by rememberSaveable { mutableStateOf(false) }
    var showBlockUserSheet by rememberSaveable { mutableStateOf(false) }
    var showReportUserSheet by rememberSaveable { mutableStateOf(false) }
    var showBlockedUsersListSheet by rememberSaveable { mutableStateOf(false) }

    var showOverflowMenu by remember { mutableStateOf(false) }
    var selectedPreviewPost by remember { mutableStateOf<Post?>(null) }
    var activeCommentPost by remember { mutableStateOf<Post?>(null) }
    var editingPost by remember { mutableStateOf<Post?>(null) }
    var editPostTitle by remember { mutableStateOf("") }
    var editPostContent by remember { mutableStateOf("") }
    var viewingAvatarFull by remember { mutableStateOf(false) }
    var activeLabImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditingCoverInLab by remember { mutableStateOf(false) }

    val effectiveSettingsManager = remember(settingsManager, context) {
        settingsManager ?: SettingsManager(context.applicationContext)
    }
    val blockedUsersList by effectiveSettingsManager.blockedUsers.collectAsState()
    val submittedReportsList by effectiveSettingsManager.submittedReports.collectAsState()
    val communityCandidates = remember(allPosts, currentUser.id, user.id) {
        allPosts.map { it.author }.filter { it.id != currentUser.id }.distinctBy { it.id }
    }
    var moderationTargetOverride by remember { mutableStateOf<User?>(null) }
    val effectiveModerationTarget = moderationTargetOverride ?: user
    val activeBlockRecord = remember(blockedUsersList, user.id, isOwnProfile) {
        if (isOwnProfile) null else blockedUsersList.firstOrNull { it.blockedUid == user.id }
    }
    val isTargetUserBlocked = activeBlockRecord != null

    val moderationController = rememberProfileModerationController(
        context = context,
        coroutineScope = coroutineScope,
        user = user,
        currentUser = currentUser,
        blockedUsersList = blockedUsersList,
        effectiveSettingsManager = effectiveSettingsManager,
        firestoreRepository = firestoreRepository,
        onFollowAuthor = onFollowAuthor,
        onCloseBlockSheet = { showBlockUserSheet = false }
    )

    val resolvedMedia = rememberResolvedProfileMediaState(
        context = context,
        user = user,
        isOwnProfile = isOwnProfile,
        effectiveSettingsManager = effectiveSettingsManager,
        firestoreRepository = firestoreRepository,
        onUpdateAvatar = onUpdateAvatar,
        onUpdateCover = onUpdateCover
    )
    val displayUser = resolvedMedia.displayUser
    val coverUrl = resolvedMedia.customCoverUri.orEmpty().ifBlank { displayUser.coverUrl }

    LaunchedEffect(user.id, isOwnProfile) {
        showOverflowMenu = false
        if (!isOwnProfile) {
            showEditProfileSheet = false
            showPhotoSetupSheet = false
            showBlockedUsersListSheet = false
            activeLabImageUri = null
            isEditingCoverInLab = false
            editingPost = null
            if (selectedTab >= 2) selectedTab = 0
        }
    }

    val isAnyProfileSheetOpen = (isOwnProfile && (
        showEditProfileSheet ||
            showPhotoSetupSheet ||
            showBlockedUsersListSheet ||
            activeLabImageUri != null ||
            editingPost != null
        )) || showBlockUserSheet || showReportUserSheet
    LaunchedEffect(isAnyProfileSheetOpen) { onEditProfileSheetChanged(isAnyProfileSheetOpen) }
    DisposableEffect(Unit) { onDispose { onEditProfileSheetChanged(false) } }

    BackHandler(enabled = isOwnProfile && activeLabImageUri != null) {
        activeLabImageUri = null
        isEditingCoverInLab = false
    }
    BackHandler(enabled = !(isOwnProfile && activeLabImageUri != null) && showReportUserSheet) {
        showReportUserSheet = false
        moderationController.clearReportFeedback()
    }
    BackHandler(enabled = !showReportUserSheet && showBlockUserSheet) { showBlockUserSheet = false }
    BackHandler(enabled = isOwnProfile && !showReportUserSheet && !showBlockUserSheet && showBlockedUsersListSheet) {
        showBlockedUsersListSheet = false
    }
    BackHandler(enabled = isOwnProfile && !showReportUserSheet && !showBlockUserSheet && !showBlockedUsersListSheet && showPhotoSetupSheet) {
        showPhotoSetupSheet = false
    }
    BackHandler(enabled = isOwnProfile && !showReportUserSheet && !showBlockUserSheet && !showBlockedUsersListSheet && !showPhotoSetupSheet && showEditProfileSheet) {
        showEditProfileSheet = false
    }
    BackHandler(
        enabled = !showReportUserSheet &&
            !showBlockUserSheet &&
            !(isOwnProfile && (showBlockedUsersListSheet || showPhotoSetupSheet || showEditProfileSheet || activeLabImageUri != null)) &&
            onBack != null
    ) {
        onBack?.invoke()
    }

    val coverPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
                context = context,
                sourceUri = uri,
                uid = "${user.id}_cover"
            )
            isEditingCoverInLab = true
            activeLabImageUri = Uri.parse(persisted)
        }
    }

    val editFormState = rememberProfileEditFormState(
        context = context,
        coroutineScope = coroutineScope,
        user = user,
        isOwnProfile = isOwnProfile,
        userRole = userRole,
        showEditProfileSheet = showEditProfileSheet,
        onCloseEditProfileSheet = { showEditProfileSheet = false },
        resolvedMedia = resolvedMedia,
        effectiveSettingsManager = effectiveSettingsManager,
        firestoreRepository = firestoreRepository,
        onUpdateAvatar = onUpdateAvatar,
        onUpdateCover = onUpdateCover,
        onUpdateProfile = onUpdateProfile
    )

    val realUserPosts = remember(allPosts, displayUser) {
        allPosts.filter { it.author.id == displayUser.id }.map { it.copy(author = displayUser) }
    }
    val mediaPosts = remember(realUserPosts) {
        realUserPosts.filter {
            it.type == PostType.IMAGE || it.type == PostType.VIDEO || it.thumbnailUrl.isNotBlank() || it.mediaUrl.isNotBlank()
        }
    }
    val savedPosts = remember(allPosts, isOwnProfile) {
        if (!isOwnProfile) emptyList() else allPosts.filter { it.isSaved }
    }
    val activeGridPosts = remember(selectedTab, mediaPosts, savedPosts, isOwnProfile) {
        when {
            selectedTab == 1 -> mediaPosts
            isOwnProfile && selectedTab == 2 -> savedPosts
            else -> realUserPosts
        }
    }
    val gridRows = remember(activeGridPosts) { activeGridPosts.chunked(3) }

    val friendsCountText = remember(displayUser.followersCount) { PlaspamFormattingUtils.formatCompactCount(displayUser.followersCount) }
    val followingCountText = remember(displayUser.followingCount) { PlaspamFormattingUtils.formatCompactCount(displayUser.followingCount) }
    val postsCountText = remember(realUserPosts.size) { PlaspamFormattingUtils.formatCompactCount(realUserPosts.size) }
    val savedCountText = remember(allPosts) { PlaspamFormattingUtils.formatCompactCount(allPosts.count { it.isSaved }) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen")
    ) {
        ProfileContentStream(
            isLoading = isLoading,
            user = user,
            displayUser = displayUser,
            currentUser = currentUser,
            isOwnProfile = isOwnProfile,
            coverUrl = coverUrl,
            customLocation = resolvedMedia.customLocation,
            customProfession = resolvedMedia.customProfession,
            effectiveRole = editFormState.effectiveRole,
            privacySettings = if (isOwnProfile) (editFormState.cloudProfile?.parsedPrivacy ?: privacySettings) else privacySettings,
            userEmail = userEmail,
            userPhone = if (isOwnProfile) (editFormState.cloudProfile?.phoneNumber?.ifBlank { userPhone } ?: userPhone) else userPhone,
            isTargetUserBlocked = isTargetUserBlocked,
            activeBlockRecord = activeBlockRecord,
            blockedUsersCount = blockedUsersList.size,
            revealBlockedPostsTemporarily = moderationController.revealBlockedPostsTemporarily,
            onToggleRevealBlockedPosts = moderationController.onToggleRevealBlockedPosts,
            showOverflowMenu = showOverflowMenu,
            onToggleOverflowMenu = { showOverflowMenu = it },
            onBack = onBack,
            onOpenSettings = onOpenSettings,
            onOpenPrivacySettings = onOpenPrivacySettings,
            onLockSession = onLockSession,
            onLogout = onLogout,
            onChangeCoverClick = {
                if (isOwnProfile) {
                    coverPhotoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            },
            onAvatarClick = { viewingAvatarFull = true },
            onAvatarCameraClick = { if (isOwnProfile) showPhotoSetupSheet = true },
            onEditProfileClick = { if (isOwnProfile) showEditProfileSheet = true },
            onFollowAuthor = onFollowAuthor,
            onOpenStudioBoard = onOpenStudioBoard,
            onBlockUserClick = {
                if (isTargetUserBlocked) {
                    moderationController.performUnblockUser(displayUser.id)
                } else {
                    moderationTargetOverride = displayUser
                    showBlockUserSheet = true
                }
            },
            onUnblockUserClick = moderationController.performUnblockUser,
            onReportUserClick = { target ->
                moderationTargetOverride = target
                moderationController.clearReportFeedback()
                showReportUserSheet = true
            },
            onOpenBlockedUsersList = { if (isOwnProfile) showBlockedUsersListSheet = true },
            friendsCountText = friendsCountText,
            followingCountText = followingCountText,
            groupsCountText = "0",
            postsCountText = postsCountText,
            savedCountText = savedCountText,
            selectedTab = selectedTab,
            onSelectTab = { selectedTab = it },
            effectiveUserPosts = realUserPosts,
            activeGridPosts = activeGridPosts,
            gridRows = gridRows,
            liveSessions = liveSessions,
            onLike = onLike,
            onComment = { targetPost ->
                onComment(targetPost)
                activeCommentPost = targetPost
            },
            onSave = onSave,
            onShare = onShare,
            onOpenWatchMode = onOpenWatchMode,
            onOpenKnowledge = onOpenKnowledge,
            onOpenAuthorProfile = onOpenAuthorProfile,
            onStartEditPost = { targetPost ->
                editingPost = targetPost
                editPostTitle = targetPost.title
                editPostContent = targetPost.content
            },
            onDeletePost = onDeletePost,
            onSelectPreviewPost = { selectedPreviewPost = it }
        )

        ProfileOverlaysHost(
            user = user,
            displayUser = displayUser,
            currentUser = currentUser,
            isOwnProfile = isOwnProfile,
            allPosts = allPosts,
            effectiveUserPosts = realUserPosts,
            commentsMap = commentsMap,
            showEditProfileSheet = showEditProfileSheet,
            onDismissEditProfileSheet = { showEditProfileSheet = false },
            editName = editFormState.editName,
            onEditNameChange = editFormState.onEditNameChange,
            editUsername = editFormState.editUsername,
            onEditUsernameChange = editFormState.onEditUsernameChange,
            editLocation = editFormState.editLocation,
            onEditLocationChange = editFormState.onEditLocationChange,
            editProfession = editFormState.editProfession,
            onEditProfessionChange = editFormState.onEditProfessionChange,
            editBio = editFormState.editBio,
            onEditBioChange = editFormState.onEditBioChange,
            editInterests = editFormState.editInterests,
            onEditInterestsChange = editFormState.onEditInterestsChange,
            editAvatarUrl = editFormState.editAvatarUrl,
            onEditAvatarUrlChange = editFormState.onEditAvatarUrlChange,
            coverUrl = coverUrl,
            effectiveRole = editFormState.effectiveRole,
            remainingUsernameChangesThisMonth = editFormState.remainingUsernameChangesThisMonth,
            isSavingProfile = editFormState.isSavingProfile,
            isCheckingUsername = editFormState.isCheckingUsername,
            usernameAvailabilityStatus = editFormState.usernameAvailabilityStatus,
            editProfileErrorMessage = editFormState.editProfileErrorMessage,
            onOpenPhotoSetup = { showPhotoSetupSheet = true },
            onOpenCoverPicker = {
                coverPhotoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
            },
            onSubmitProfile = editFormState.submitProfileEdits,
            activeCommentPost = activeCommentPost,
            onDismissCommentPost = { activeCommentPost = null },
            onAddComment = onAddComment,
            onLikeComment = onLikeComment,
            onReactComment = onReactComment,
            onOpenAuthorProfile = onOpenAuthorProfile,
            editingPost = editingPost,
            editPostTitle = editPostTitle,
            onEditPostTitleChange = { editPostTitle = it },
            editPostContent = editPostContent,
            onEditPostContentChange = { editPostContent = it },
            onDismissEditingPost = { editingPost = null },
            onSaveEditedPost = onEditPost,
            selectedPreviewPost = selectedPreviewPost,
            onUpdatePreviewPost = { selectedPreviewPost = it },
            onLikePost = onLike,
            onCommentPost = { targetPost ->
                onComment(targetPost)
                activeCommentPost = targetPost
            },
            onSavePost = onSave,
            onSharePost = onShare,
            onFollowAuthor = onFollowAuthor,
            onOpenWatchMode = onOpenWatchMode,
            onOpenKnowledge = onOpenKnowledge,
            viewingAvatarFull = viewingAvatarFull,
            onDismissViewingAvatar = { viewingAvatarFull = false },
            applyNewAvatarImmediately = editFormState.applyNewAvatarImmediately,
            showPhotoSetupSheet = showPhotoSetupSheet,
            onDismissPhotoSetupSheet = { showPhotoSetupSheet = false },
            onUpdateAvatar = onUpdateAvatar,
            onUpdateCover = onUpdateCover,
            onOpenImageLaboratoryForAvatar = { labUri ->
                isEditingCoverInLab = false
                activeLabImageUri = labUri
            },
            showBlockUserSheet = showBlockUserSheet,
            onDismissBlockUserSheet = { showBlockUserSheet = false },
            showReportUserSheet = showReportUserSheet,
            onOpenReportSheetForTarget = { target ->
                moderationTargetOverride = target
                moderationController.clearReportFeedback()
                showReportUserSheet = true
            },
            onDismissReportUserSheet = {
                showReportUserSheet = false
                moderationController.clearReportFeedback()
            },
            showBlockedUsersListSheet = showBlockedUsersListSheet,
            onDismissBlockedUsersListSheet = { showBlockedUsersListSheet = false },
            onOpenBlockNewUserFromList = {
                showBlockedUsersListSheet = false
                moderationTargetOverride = communityCandidates.firstOrNull() ?: user
                showBlockUserSheet = true
            },
            onOpenReportNewUserFromList = {
                showBlockedUsersListSheet = false
                moderationTargetOverride = communityCandidates.firstOrNull() ?: user
                moderationController.clearReportFeedback()
                showReportUserSheet = true
            },
            effectiveModerationTarget = effectiveModerationTarget,
            moderationTargetOverride = moderationTargetOverride,
            communityCandidates = communityCandidates,
            blockedUsersList = blockedUsersList,
            submittedReportsList = submittedReportsList,
            moderationController = moderationController,
            activeLabImageUri = activeLabImageUri,
            isEditingCoverInLab = isEditingCoverInLab,
            onCloseImageLaboratory = {
                activeLabImageUri = null
                isEditingCoverInLab = false
            },
            onUpdateCustomCoverUri = resolvedMedia.onUpdateCustomCoverUri,
            effectiveSettingsManager = effectiveSettingsManager,
            firestoreRepository = firestoreRepository,
            coroutineScope = coroutineScope
        )
    }
}
