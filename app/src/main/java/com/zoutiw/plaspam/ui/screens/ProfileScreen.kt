package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Download
import android.content.Context
import android.widget.Toast
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.AlternateEmail
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.PlaspamLegacyPrefsMigrator
import com.zoutiw.plaspam.util.PlaspamFormattingUtils
import com.zoutiw.plaspam.data.model.AppSettings
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.domain.usecase.CheckUsernameAvailabilityUseCase
import com.zoutiw.plaspam.domain.usecase.UpdateUserProfileUseCase
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.ui.components.BlockUserConfirmationSheet
import com.zoutiw.plaspam.ui.components.BlockedUsersManagementSheet
import com.zoutiw.plaspam.ui.components.PostCard
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.ProfileBlockedUserBanner
import com.zoutiw.plaspam.ui.components.ProfileStudioBoard
import com.zoutiw.plaspam.ui.components.ReportUserModerationSheet
import com.zoutiw.plaspam.ui.components.ChatImageLaboratory
import com.zoutiw.plaspam.ui.components.SkeletonPostCard
import com.zoutiw.plaspam.ui.components.SkeletonProfileHeader
import androidx.compose.runtime.collectAsState
import java.util.UUID
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamBrandWordmark
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard
import com.zoutiw.plaspam.util.ProfilePhotoManager
import com.zoutiw.plaspam.util.ProfilePhotoSetupSheet
import androidx.compose.material.icons.filled.WorkspacePremium
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class ProfileContentTab(
    val title: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POSTS("Pòs", Icons.Filled.GridView, Icons.Filled.GridView, "profile_tab_posts"),
    MEDIA("Medya", Icons.Filled.Image, Icons.Outlined.Image, "profile_tab_media"),
    SAVED("Sove", Icons.Filled.Bookmark, Icons.Outlined.BookmarkBorder, "profile_tab_saved")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
    firestoreRepository: PlaspamFirestoreRepository? = null,
    userRole: UserRole = UserRole.USER,
    liveSessions: List<com.zoutiw.plaspam.data.model.LiveRoomSession> = emptyList(),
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

    // General Image Laboratory state for editing selected cover or avatar
    var activeLabImageUri by remember { mutableStateOf<Uri?>(null) }
    var isEditingCoverInLab by remember { mutableStateOf(false) }

    // Block & Report moderation state (persisted via SettingsManager + synced with Firestore)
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
    var revealBlockedPostsTemporarily by remember(user.id) { mutableStateOf(false) }
    var isSubmittingModeration by remember { mutableStateOf(false) }
    var latestSubmittedReport by remember { mutableStateOf<UserModerationReport?>(null) }
    var reportErrorMessage by remember { mutableStateOf<String?>(null) }

    val activeBlockRecord = remember(blockedUsersList, user.id, isOwnProfile) {
        if (isOwnProfile) null else blockedUsersList.firstOrNull { it.blockedUid == user.id }
    }
    val isTargetUserBlocked = activeBlockRecord != null

    // Sync blocked users from Cloud Firestore when authenticated
    LaunchedEffect(firestoreRepository, currentUser.id) {
        if (firestoreRepository != null) {
            runCatching {
                firestoreRepository.getBlockedUsers().getOrNull()
            }.getOrNull()?.let { cloudList ->
                if (cloudList.isNotEmpty()) {
                    val mapped = cloudList.map { c ->
                        BlockedUserRecord(
                            blockedUid = c.blockedUid.ifBlank { c.id },
                            blockedUsername = c.blockedUsername,
                            blockedDisplayName = c.blockedDisplayName,
                            blockedAvatarUrl = c.blockedAvatarUrl,
                            reason = c.reason,
                            blockedAtMs = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    effectiveSettingsManager.syncBlockedUsersFromCloud(mapped)
                }
            }
        }
    }

    val performBlockUser: (User, String) -> Unit = { target, reasonText ->
        isSubmittingModeration = true
        val record = BlockedUserRecord(
            blockedUid = target.id,
            blockedUsername = target.username,
            blockedDisplayName = target.name,
            blockedAvatarUrl = target.avatarUrl,
            reason = reasonText.ifBlank { "Bloke pa itilizatè" },
            blockedAtMs = System.currentTimeMillis()
        )
        effectiveSettingsManager.blockUser(record)
        if (target.isFollowing) {
            onFollowAuthor(target.id, false)
        }
        revealBlockedPostsTemporarily = false
        coroutineScope.launch {
            if (firestoreRepository != null && target.id != currentUser.id) {
                runCatching {
                    firestoreRepository.blockUser(
                        blockedUid = target.id,
                        blockedUsername = target.username,
                        blockedDisplayName = target.name,
                        blockedAvatarUrl = target.avatarUrl,
                        reason = record.reason
                    )
                }
            }
            isSubmittingModeration = false
            showBlockUserSheet = false
            Toast.makeText(
                context,
                "Kont @${target.username} bloke avèk siksè.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val performUnblockUser: (String) -> Unit = { blockedUid ->
        val existingRecord = blockedUsersList.firstOrNull { it.blockedUid == blockedUid }
        effectiveSettingsManager.unblockUser(blockedUid)
        coroutineScope.launch {
            if (firestoreRepository != null) {
                runCatching {
                    firestoreRepository.unblockUser(blockedUid)
                }
            }
            val handleLabel = existingRecord?.blockedUsername?.let { "@$it" } ?: "Itilizatè a"
            Toast.makeText(
                context,
                "$handleLabel debloke avèk siksè.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val performReportUser: (User, UserReportReason, String, Boolean) -> Unit = { target, reason, details, alsoBlock ->
        if (target.id == currentUser.id) {
            reportErrorMessage = "Ou pa kapab siyale pwòp kont ou."
        } else {
            isSubmittingModeration = true
            reportErrorMessage = null
            coroutineScope.launch {
                val cloudReport = if (firestoreRepository != null) {
                    runCatching {
                        firestoreRepository.reportUser(
                            reportedUid = target.id,
                            reportedUsername = target.username,
                            reportedDisplayName = target.name,
                            reason = reason,
                            details = details,
                            alsoBlock = alsoBlock
                        ).getOrNull()
                    }.getOrNull()
                } else {
                    null
                }

                val reportRecord = UserModerationReport(
                    reportId = cloudReport?.reportId?.ifBlank { null }
                        ?: "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                    reporterUid = currentUser.id,
                    reportedUid = target.id,
                    reportedUsername = target.username,
                    reportedDisplayName = target.name,
                    reason = reason,
                    details = details,
                    alsoBlocked = alsoBlock,
                    status = cloudReport?.status ?: "pending",
                    createdAtMs = System.currentTimeMillis()
                )
                effectiveSettingsManager.recordUserReport(reportRecord)

                if (alsoBlock) {
                    effectiveSettingsManager.blockUser(
                        BlockedUserRecord(
                            blockedUid = target.id,
                            blockedUsername = target.username,
                            blockedDisplayName = target.name,
                            blockedAvatarUrl = target.avatarUrl,
                            reason = "Bloke pandan rapò: ${reason.title}",
                            blockedAtMs = System.currentTimeMillis()
                        )
                    )
                    if (target.isFollowing) {
                        onFollowAuthor(target.id, false)
                    }
                    revealBlockedPostsTemporarily = false
                }

                isSubmittingModeration = false
                latestSubmittedReport = reportRecord
                Toast.makeText(
                    context,
                    "Rapò sou @${target.username} voye bay ekip moderasyon Plaspam!",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    // Reset owner-only states whenever switching to a visited profile
    LaunchedEffect(user.id, isOwnProfile) {
        showOverflowMenu = false
        if (!isOwnProfile) {
            showEditProfileSheet = false
            showPhotoSetupSheet = false
            showBlockedUsersListSheet = false
            activeLabImageUri = null
            isEditingCoverInLab = false
            editingPost = null
            if (selectedTab >= 2) {
                selectedTab = 0
            }
        }
    }

    // Notify parent (MainActivity) whenever any profile sheet is open so PlaspamBottomNav hides cleanly
    val isAnyProfileSheetOpen = (isOwnProfile && (
        showEditProfileSheet ||
            showPhotoSetupSheet ||
            showBlockedUsersListSheet ||
            activeLabImageUri != null ||
            editingPost != null
        )) ||
        showBlockUserSheet ||
        showReportUserSheet
    LaunchedEffect(isAnyProfileSheetOpen) {
        onEditProfileSheetChanged(isAnyProfileSheetOpen)
    }
    DisposableEffect(Unit) {
        onDispose {
            onEditProfileSheetChanged(false)
        }
    }

    BackHandler(enabled = isOwnProfile && activeLabImageUri != null) {
        activeLabImageUri = null
        isEditingCoverInLab = false
    }

    BackHandler(enabled = !(isOwnProfile && activeLabImageUri != null) && showReportUserSheet) {
        showReportUserSheet = false
        latestSubmittedReport = null
        reportErrorMessage = null
    }

    BackHandler(enabled = !showReportUserSheet && showBlockUserSheet) {
        showBlockUserSheet = false
    }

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

    var customCoverUri by rememberSaveable(user.id) {
        mutableStateOf<String?>(effectiveSettingsManager.getCustomCoverUrl(user.id))
    }
    var customLocation by rememberSaveable(user.id) {
        mutableStateOf(effectiveSettingsManager.getCustomLocation(user.id).orEmpty())
    }
    var customProfession by rememberSaveable(user.id) {
        mutableStateOf(effectiveSettingsManager.getCustomProfession(user.id).orEmpty())
    }

    val coverUrl = customCoverUri.orEmpty()

    // Android Zero-Permission Photo Picker for Cover Image
    val coverPhotoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
                context = context,
                sourceUri = uri,
                uid = "${user.id}_cover"
            )
            val fileUri = Uri.parse(persisted)
            isEditingCoverInLab = true
            activeLabImageUri = fileUri
        }
    }

    // Domain UseCases for atomic username checking & profile updating
    val checkUsernameAvailabilityUseCase = remember(firestoreRepository) {
        firestoreRepository?.let { CheckUsernameAvailabilityUseCase(it) }
    }
    val updateUserProfileUseCase = remember(firestoreRepository, checkUsernameAvailabilityUseCase) {
        if (firestoreRepository != null && checkUsernameAvailabilityUseCase != null) {
            UpdateUserProfileUseCase(firestoreRepository, checkUsernameAvailabilityUseCase)
        } else {
            null
        }
    }

    // Local fallback rate-limit prefs for 2x/month username changes when testing offline
    val rateLimitPrefs = remember(context, user.id) {
        context.getSharedPreferences("plaspam_username_limit_${user.id}", Context.MODE_PRIVATE).also { prefs ->
            PlaspamLegacyPrefsMigrator.migrateIfNeeded(
                context = context,
                legacyPrefsName = "gwow_username_limit_${user.id}",
                targetPrefs = prefs
            )
        }
    }
    var localLastUsernameChangeMs by remember(user.id) {
        mutableLongStateOf(rateLimitPrefs.getLong("lastUsernameChangeMs", 0L))
    }
    var localUsernameChangeCountMonth by remember(user.id) {
        mutableIntStateOf(rateLimitPrefs.getInt("usernameChangeCountMonth", 0))
    }

    var cloudProfile by remember { mutableStateOf<CloudUserProfile?>(null) }
    var isSavingProfile by remember { mutableStateOf(false) }
    var isCheckingUsername by remember { mutableStateOf(false) }
    var usernameAvailabilityStatus by remember { mutableStateOf<UsernameAvailabilityStatus?>(null) }
    var editProfileErrorMessage by remember { mutableStateOf<String?>(null) }

    // Form state for Edit Profile Sheet
    var editName by remember(user.name) { mutableStateOf(user.name) }
    var editUsername by remember(user.username) { mutableStateOf(user.username) }
    var editBio by remember(user.bio) { mutableStateOf(user.bio) }
    var editAvatarUrl by remember(user.avatarUrl) { mutableStateOf(ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl)) }
    var editLocation by remember(customLocation) { mutableStateOf(customLocation) }
    var editProfession by remember(customProfession) { mutableStateOf(customProfession) }
    var editInterests by remember(user.interests) { mutableStateOf(user.interests.joinToString(", ")) }

    // Helper to apply a new profile photo immediately and sync to Firestore & local session
    val applyNewAvatarImmediately: (String) -> Unit = { rawUri ->
        val resolved = ProfilePhotoManager.resolveDisplayAvatar(rawUri)
        editAvatarUrl = resolved
        onUpdateAvatar(resolved)
        coroutineScope.launch {
            if (updateUserProfileUseCase != null) {
                runCatching {
                    updateUserProfileUseCase(
                        displayName = user.name,
                        rawUsername = user.username,
                        bio = user.bio,
                        profilePhoto = resolved
                    ).getOrNull()?.let { updatedCloud ->
                        cloudProfile = updatedCloud
                    }
                }
            }
        }
        Toast.makeText(context, "Foto pwofil ou mete ajou!", Toast.LENGTH_SHORT).show()
    }

    // Effective role & monthly quota calculation (cloudProfile belongs strictly to the signed-in owner)
    val effectiveRole = if (isOwnProfile) (cloudProfile?.parsedRole ?: userRole) else userRole
    val nowMs = System.currentTimeMillis()
    val effectiveChangesUsedThisMonth = remember(cloudProfile, localLastUsernameChangeMs, localUsernameChangeCountMonth, showEditProfileSheet) {
        val cloudChanges = cloudProfile?.effectiveUsernameChangesInCurrentWindow(System.currentTimeMillis())
        val localElapsed = System.currentTimeMillis() - localLastUsernameChangeMs
        val localChanges = if (localLastUsernameChangeMs > 0L && localElapsed < CloudUserProfile.USERNAME_CHANGE_WINDOW_MS) {
            localUsernameChangeCountMonth
        } else {
            0
        }
        maxOf(cloudChanges ?: 0, localChanges)
    }
    val remainingUsernameChangesThisMonth = remember(effectiveRole, effectiveChangesUsedThisMonth) {
        if (effectiveRole == UserRole.SUPER_ADMIN) {
            CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH
        } else {
            (CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH - effectiveChangesUsedThisMonth).coerceAtLeast(0)
        }
    }

    // Refresh cloud profile & reset sheet state when opening Edit Profile sheet (owner only)
    LaunchedEffect(showEditProfileSheet, isOwnProfile) {
        if (isOwnProfile && showEditProfileSheet) {
            editName = user.name
            editUsername = user.username
            editBio = user.bio
            editAvatarUrl = ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl)
            editLocation = customLocation
            editProfession = customProfession
            editInterests = user.interests.joinToString(", ")
            editProfileErrorMessage = null
            if (firestoreRepository != null) {
                runCatching {
                    firestoreRepository.getUserIdentity().getOrNull()
                }.getOrNull()?.let { fetched ->
                    cloudProfile = fetched
                }
            }
        }
    }

    // Live debounced username validation & availability check via CheckUsernameAvailabilityUseCase
    LaunchedEffect(editUsername, showEditProfileSheet, effectiveRole, remainingUsernameChangesThisMonth) {
        if (!showEditProfileSheet) return@LaunchedEffect
        editProfileErrorMessage = null
        val cleanedInput = editUsername.trim().removePrefix("@")
        val currentNormalized = UsernameValidator.normalize(user.username)
        val inputNormalized = UsernameValidator.normalize(cleanedInput)

        // Step 1: Immediate synchronous validation (format + Gwowapp/GrowApp/prefix/suffix protection)
        val syncValidation = UsernameValidator.validate(cleanedInput, effectiveRole)
        if (syncValidation is UsernameValidationResult.Invalid) {
            isCheckingUsername = false
            usernameAvailabilityStatus = UsernameAvailabilityStatus.InvalidOrReserved(syncValidation.message)
            return@LaunchedEffect
        }

        // Step 2: Check if unchanged from current username
        if (inputNormalized == currentNormalized) {
            isCheckingUsername = false
            usernameAvailabilityStatus = UsernameAvailabilityStatus.Unchanged(
                username = cleanedInput,
                normalizedUsername = inputNormalized,
                remainingChangesThisMonth = remainingUsernameChangesThisMonth
            )
            return@LaunchedEffect
        }

        // Step 3: Check 2-times-per-month rate limit before hitting network
        if (effectiveRole != UserRole.SUPER_ADMIN && remainingUsernameChangesThisMonth <= 0) {
            isCheckingUsername = false
            val daysLeft = cloudProfile?.daysUntilNextUsernameChangeWindow(System.currentTimeMillis())
                ?: run {
                    val remainingWindowMs = (CloudUserProfile.USERNAME_CHANGE_WINDOW_MS - (System.currentTimeMillis() - localLastUsernameChangeMs)).coerceAtLeast(0L)
                    val dayMs = 24L * 60L * 60L * 1000L
                    ((remainingWindowMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
                }
            usernameAvailabilityStatus = UsernameAvailabilityStatus.MonthlyLimitReached(
                message = "Ou kapab chanje @username ou sèlman 2 fwa pa mwa. Tanpri tann $daysLeft jou anvan ou chanje l ankò.",
                daysRemaining = daysLeft
            )
            return@LaunchedEffect
        }

        // Step 4: Debounced atomic check against Firestore `usernames` collection
        if (checkUsernameAvailabilityUseCase != null) {
            isCheckingUsername = true
            delay(280L)
            val status = checkUsernameAvailabilityUseCase(
                rawUsername = cleanedInput,
                currentProfile = cloudProfile,
                currentUid = user.id,
                fallbackRole = effectiveRole
            )
            isCheckingUsername = false
            usernameAvailabilityStatus = if (status is UsernameAvailabilityStatus.Error) {
                // When offline or unauthenticated in preview mode, fall back to valid available status
                UsernameAvailabilityStatus.Available(
                    username = cleanedInput,
                    normalizedUsername = inputNormalized,
                    remainingChangesThisMonth = remainingUsernameChangesThisMonth
                )
            } else {
                status
            }
        } else {
            isCheckingUsername = false
            usernameAvailabilityStatus = UsernameAvailabilityStatus.Available(
                username = cleanedInput,
                normalizedUsername = inputNormalized,
                remainingChangesThisMonth = remainingUsernameChangesThisMonth
            )
        }
    }

    // Real user posts from repository strictly (clean, zero fake preview data)
    val realUserPosts = remember(allPosts, user) {
        allPosts.filter { it.author.id == user.id }.map { it.copy(author = user) }
    }
    var localPreviewPosts by remember(user.id) {
        mutableStateOf<List<Post>>(emptyList())
    }
    val effectiveUserPosts = realUserPosts

    val mediaPosts = remember(effectiveUserPosts) {
        effectiveUserPosts.filter {
            it.type == PostType.IMAGE || it.type == PostType.VIDEO || it.thumbnailUrl.isNotBlank() || it.mediaUrl.isNotBlank()
        }
    }

    val savedPosts = remember(allPosts, isOwnProfile) {
        if (!isOwnProfile) {
            emptyList()
        } else {
            allPosts.filter { it.isSaved }
        }
    }

    val activeGridPosts = remember(selectedTab, mediaPosts, savedPosts, isOwnProfile) {
        when {
            selectedTab == 1 -> mediaPosts
            isOwnProfile && selectedTab == 2 -> savedPosts
            else -> effectiveUserPosts
        }
    }

    val gridRows = remember(activeGridPosts) {
        activeGridPosts.chunked(3)
    }

    // Statistics calculation using real data strictly
    val friendsCountText = remember(user.followersCount) {
        PlaspamFormattingUtils.formatCompactCount(user.followersCount)
    }
    val groupsCountText = remember {
        "0"
    }
    val postsCountText = remember(realUserPosts.size) {
        PlaspamFormattingUtils.formatCompactCount(realUserPosts.size)
    }
    val savedCountText = remember(allPosts) {
        val realSavedCount = allPosts.count { it.isSaved }
        PlaspamFormattingUtils.formatCompactCount(realSavedCount)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .testTag("profile_screen")
    ) {
        // ==================================================
        // UNIFIED EDGE-TO-EDGE SCROLLABLE PROFILE CONTENT
        // (Cover starts at y = 0.dp directly behind native status bar)
        // ==================================================
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .testTag("profile_lazy_column"),
            contentPadding = PaddingValues(top = 0.dp, bottom = 104.dp)
        ) {
            if (isLoading) {
                item(key = "skeleton_header") {
                    SkeletonProfileHeader()
                }
                item(key = "skeleton_card_1") {
                    SkeletonPostCard()
                }
            } else {
                // ==================================================
                // SECTIONS A, B, C, D, E — FULL-BLEED COVER UP TO
                // NATIVE STATUS BAR, OVERLAPPING AVATAR, IDENTITY,
                // AND SINGLE "Edit Pwofil" BUTTON
                // ==================================================
                item(key = "profile_header_identity") {
                    ProfileHeaderAndIdentitySection(
                        user = user,
                        coverUrl = coverUrl,
                        location = customLocation,
                        profession = customProfession,
                        isOnline = isOwnProfile && !isTargetUserBlocked,
                        isOwnProfile = isOwnProfile,
                        userRole = effectiveRole,
                        privacySettings = if (isOwnProfile) (cloudProfile?.parsedPrivacy ?: privacySettings) else privacySettings,
                        userEmail = if (isOwnProfile) userEmail else "",
                        userPhone = if (isOwnProfile) (cloudProfile?.phoneNumber?.ifBlank { userPhone } ?: userPhone) else userPhone,
                        isTargetUserBlocked = isTargetUserBlocked,
                        blockedUsersCount = blockedUsersList.size,
                        onBack = onBack,
                        showOverflowMenu = showOverflowMenu,
                        onToggleOverflowMenu = { showOverflowMenu = it },
                        onOpenSettings = if (isOwnProfile) onOpenSettings else null,
                        onOpenPrivacySettings = if (isOwnProfile) onOpenPrivacySettings else null,
                        onLockSession = if (isOwnProfile) onLockSession else ({}),
                        onLogout = if (isOwnProfile) onLogout else ({}),
                        onChangeCoverClick = {
                            if (isOwnProfile) {
                                coverPhotoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            }
                        },
                        onAvatarClick = { viewingAvatarFull = true },
                        onAvatarCameraClick = { if (isOwnProfile) showPhotoSetupSheet = true },
                        onEditProfileClick = { if (isOwnProfile) showEditProfileSheet = true },
                        onFollowToggle = {
                            if (isTargetUserBlocked) {
                                performUnblockUser(user.id)
                            } else {
                                onFollowAuthor(user.id, !user.isFollowing)
                            }
                        },
                        onOpenStudioBoard = if (isOwnProfile) onOpenStudioBoard else ({}),
                        onBlockUserClick = {
                            if (isTargetUserBlocked) {
                                performUnblockUser(user.id)
                            } else {
                                moderationTargetOverride = user
                                showBlockUserSheet = true
                            }
                        },
                        onReportUserClick = {
                            moderationTargetOverride = user
                            latestSubmittedReport = null
                            reportErrorMessage = null
                            showReportUserSheet = true
                        },
                        onOpenBlockedUsersList = {
                            if (isOwnProfile) showBlockedUsersListSheet = true
                        }
                    )
                }

                // ==================================================
                // BLOCKED USER BANNER (Shown when viewing a blocked user's profile)
                // ==================================================
                if (!isOwnProfile && isTargetUserBlocked) {
                    item(key = "profile_blocked_user_banner") {
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileBlockedUserBanner(
                            targetUser = user,
                            blockReason = activeBlockRecord?.reason.orEmpty(),
                            revealBlockedPosts = revealBlockedPostsTemporarily,
                            onToggleRevealPosts = {
                                revealBlockedPostsTemporarily = !revealBlockedPostsTemporarily
                            },
                            onUnblockClick = { performUnblockUser(user.id) },
                            onReportClick = {
                                moderationTargetOverride = user
                                latestSubmittedReport = null
                                reportErrorMessage = null
                                showReportUserSheet = true
                            },
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                    }
                }

                // ==================================================
                // SECTION 5 — COMPACT STATISTICS PANEL
                // ==================================================
                item(key = "profile_statistics") {
                    Spacer(modifier = Modifier.height(12.dp))
                    ProfileStatisticsPanel(
                        friendsCount = friendsCountText,
                        groupsCount = groupsCountText,
                        postsCount = postsCountText,
                        savedCount = savedCountText,
                        isOwnProfile = isOwnProfile,
                        modifier = Modifier.padding(horizontal = 16.dp)
                    )
                }

                // ==================================================
                // SECTION 6 & 7 — PROFILE CONTENT TABS & STREAM
                // (Hidden when target user is blocked unless temporarily revealed)
                // ==================================================
                if (!isTargetUserBlocked || revealBlockedPostsTemporarily) {
                    item(key = "profile_content_tabs") {
                        Spacer(modifier = Modifier.height(12.dp))
                        ProfileContentTabsRow(
                            selectedTabIndex = selectedTab,
                            onSelectTab = { selectedTab = it },
                            isOwnProfile = isOwnProfile,
                            modifier = Modifier.padding(horizontal = 16.dp)
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    if (selectedTab == 0) {
                        if (effectiveUserPosts.isEmpty()) {
                            item(key = "profile_empty_state_posts") {
                                ProfileEmptyTabState(selectedTabIndex = 0, isOwnProfile = isOwnProfile)
                            }
                        } else {
                            items(
                                items = effectiveUserPosts,
                                key = { post -> "profile_native_post_${post.id}" }
                            ) { post ->
                                PostCard(
                                    post = post,
                                showDescription = true,
                                onLike = { targetPost ->
                                    onLike(targetPost)
                                    localPreviewPosts = localPreviewPosts.map { p ->
                                        if (p.id == targetPost.id) {
                                            p.copy(
                                                isLiked = !p.isLiked,
                                                likesCount = if (p.isLiked) (p.likesCount - 1).coerceAtLeast(0) else p.likesCount + 1
                                            )
                                        } else p
                                    }
                                },
                                onComment = { targetPost ->
                                    onComment(targetPost)
                                    activeCommentPost = targetPost
                                },
                                onSave = { targetPost ->
                                    onSave(targetPost)
                                    localPreviewPosts = localPreviewPosts.map { p ->
                                        if (p.id == targetPost.id) p.copy(isSaved = !p.isSaved) else p
                                    }
                                },
                                onShare = onShare,
                                onFollowAuthor = onFollowAuthor,
                                onOpenWatchMode = onOpenWatchMode,
                                onOpenKnowledge = onOpenKnowledge,
                                onOpenAuthorProfile = { authorId ->
                                    if (authorId != user.id) {
                                        onOpenAuthorProfile(authorId)
                                    }
                                },
                                onEditPost = if (isOwnProfile && post.author.id == user.id) {
                                    { targetPost ->
                                        editingPost = targetPost
                                        editPostTitle = targetPost.title
                                        editPostContent = targetPost.content
                                    }
                                } else null,
                                onDeletePost = if (isOwnProfile && post.author.id == user.id) {
                                    { targetPost ->
                                        onDeletePost(targetPost)
                                        localPreviewPosts = localPreviewPosts.filterNot { it.id == targetPost.id }
                                    }
                                } else null
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                        }
                    }
                } else if (selectedTab == 1 || (isOwnProfile && selectedTab == 2)) {
                    if (activeGridPosts.isEmpty()) {
                        item(key = "profile_empty_state") {
                            ProfileEmptyTabState(selectedTabIndex = selectedTab, isOwnProfile = isOwnProfile)
                        }
                    } else {
                        items(
                            items = gridRows,
                            key = { row -> "grid_row_${selectedTab}_${row.firstOrNull()?.id ?: "empty"}" }
                        ) { rowItems ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp)
                                    .padding(bottom = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                for (colIndex in 0 until 3) {
                                    val post = rowItems.getOrNull(colIndex)
                                    if (post != null) {
                                        ProfileMediaGridTile(
                                            post = post,
                                            onClick = {
                                                when (post.type) {
                                                    PostType.VIDEO -> onOpenWatchMode(post)
                                                    PostType.KNOWLEDGE -> onOpenKnowledge(post)
                                                    else -> selectedPreviewPost = post
                                                }
                                            },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.88f)
                                                .testTag("profile_grid_tile_${post.id}")
                                        )
                                    } else {
                                        Spacer(
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(0.88f)
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else if (isOwnProfile && selectedTab == 3) {
                    item(key = "profile_studio_board") {
                        ProfileStudioBoard(
                            currentUser = user,
                            userPosts = effectiveUserPosts,
                            liveSessions = liveSessions,
                            onEditPost = { post ->
                                editingPost = post
                                editPostTitle = post.title
                                editPostContent = post.content
                            },
                            onDeletePost = { post ->
                                onDeletePost(post)
                                localPreviewPosts = localPreviewPosts.filterNot { it.id == post.id }
                            },
                            onToggleVisibility = { post ->
                                // Toggle visibility handled
                            },
                            onOpenPayouts = {
                                // Payout requested
                            }
                        )
                    }
                }
                }
            }
        }

        // ==================================================
        // EDIT PROFILE MODAL SHEET (Simple surface background + 3D styled controls,
        // CheckUsernameAvailabilityUseCase, 2x/month limit, and full UpdateUserProfileUseCase)
        // ==================================================
        if (isOwnProfile && showEditProfileSheet) {
            val isUsernameInvalidOrBlocked = usernameAvailabilityStatus is UsernameAvailabilityStatus.InvalidOrReserved ||
                usernameAvailabilityStatus is UsernameAvailabilityStatus.Taken ||
                usernameAvailabilityStatus is UsernameAvailabilityStatus.MonthlyLimitReached
            val canSubmitProfile = !isSavingProfile &&
                !isCheckingUsername &&
                editName.trim().isNotBlank() &&
                !isUsernameInvalidOrBlocked

            val isDarkSheet = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
            val fieldColors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PlaspamGlassTokens.PrimaryIndigo,
                unfocusedBorderColor = PlaspamGlassTokens.CoolBorder,
                errorBorderColor = MaterialTheme.colorScheme.error,
                focusedLabelColor = PlaspamGlassTokens.PrimaryIndigo,
                unfocusedLabelColor = PlaspamGlassTokens.TextSecondary,
                focusedTextColor = PlaspamGlassTokens.TextPrimary,
                unfocusedTextColor = PlaspamGlassTokens.TextPrimary,
                unfocusedContainerColor = if (isDarkSheet) Color(0xFF0F172A) else Color(0xFFFBFDFF),
                focusedContainerColor = if (isDarkSheet) Color(0xFF131D31) else Color.White
            )

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { if (!isSavingProfile) showEditProfileSheet = false },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {}
                        .testTag("profile_edit_details_sheet"),
                    shape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp),
                    color = PlaspamGlassTokens.PrimaryBackground,
                    tonalElevation = if (isDarkSheet) 0.dp else 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        // Top Drag Handle Pill
                        Box(
                            modifier = Modifier
                                .align(Alignment.CenterHorizontally)
                                .width(42.dp)
                                .height(4.dp)
                                .clip(RoundedCornerShape(50))
                                .background(PlaspamGlassTokens.CoolBorder)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3D Styled Sheet Header Row
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(38.dp)
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 5.dp,
                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                            shadowColor = Color(0x447C3AED)
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                Column {
                                    Text(
                                        text = "Edit Pwofil",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 18.sp
                                        ),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Mete enfòmasyon pwofil ou ajou",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Medium
                                        ),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }
                            }

                            // 3D Glass Orb Close Button
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(38.dp)
                                    .plaspam3DGlassOrb(elevation = 4.dp)
                                    .clickable(enabled = !isSavingProfile) { showEditProfileSheet = false }
                                    .testTag("close_edit_profile_sheet_btn"),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fèmen",
                                    tint = PlaspamGlassTokens.TextPrimary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))

                        // 3D Frosted Glass Pill for Monthly Username Change Quota (2x/month limit)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspam3DFrostedWhitePill(cornerRadius = 14.dp, elevation = 2.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("username_monthly_limit_badge")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (effectiveRole == UserRole.SUPER_ADMIN) {
                                        "Super Admin • Chanjman @username san limit & non ofisyèl otorize"
                                    } else {
                                        "Ou ka chanje @username ou 2 fwa pa mwa • Disponib: $remainingUsernameChangesThisMonth/2"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = PlaspamGlassTokens.TextPrimary
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3D Profile Photo Setup Row inside Edit Pwofil Sheet (Identical for Google & Phone users)
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
                                .clickable { showPhotoSetupSheet = true }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("edit_profile_change_photo_row")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .plaspam3DGlassOrb(elevation = 4.dp, isActive = true)
                                            .border(
                                                width = 2.dp,
                                                brush = Brush.linearGradient(
                                                    colors = listOf(
                                                        Color.White,
                                                        PlaspamGlassTokens.PrimaryIndigo,
                                                        PlaspamGlassTokens.SecondaryViolet
                                                    )
                                                ),
                                                shape = CircleShape
                                            )
                                            .padding(2.dp)
                                            .clip(CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        AsyncImage(
                                            model = ProfilePhotoManager.resolveDisplayAvatar(editAvatarUrl),
                                            contentDescription = "Foto Pwofil",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Text(
                                        text = "Foto Pwofil",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 14.sp
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 3.dp,
                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                            shadowColor = Color(0x337C3AED)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("edit_profile_open_photo_sheet_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.CameraAlt,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Chanje",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        // 3D Cover Banner Setup Row inside Edit Pwofil Sheet
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspam3DFrostedWhitePill(cornerRadius = 16.dp, elevation = 2.dp)
                                .clickable {
                                    coverPhotoPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp)
                                .testTag("edit_profile_change_cover_row")
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp, 36.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .border(
                                                width = 1.5.dp,
                                                color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.35f),
                                                shape = RoundedCornerShape(8.dp)
                                            )
                                    ) {
                                        AsyncImage(
                                            model = coverUrl,
                                            contentDescription = "Banyè Kouvèti",
                                            contentScale = ContentScale.Crop,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }

                                    Column {
                                        Text(
                                            text = "Banyè Kouvèti",
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontWeight = FontWeight.ExtraBold,
                                                fontSize = 14.sp
                                            ),
                                            color = PlaspamGlassTokens.TextPrimary
                                        )
                                        Text(
                                            text = "Chanje foto kouvèti pwofil ou a",
                                            style = MaterialTheme.typography.labelSmall.copy(
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Medium
                                            ),
                                            color = PlaspamGlassTokens.TextSecondary
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 3.dp,
                                            gradient = Brush.linearGradient(
                                                colors = listOf(
                                                    Color(0xFF3B82F6),
                                                    Color(0xFF1D4ED8)
                                                )
                                            ),
                                            shadowColor = Color(0x331D4ED8)
                                        )
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                        .testTag("edit_profile_open_cover_picker_btn"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = "Chanje",
                                            color = Color.White,
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 11.5.sp
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        // 3D Glass Framed Form Fields
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .plaspamWhiteGlassCard(
                                    cornerRadius = 18.dp,
                                    elevation = 3.dp,
                                    surfaceColor = PlaspamGlassTokens.PrimaryWhite,
                                    secondaryColor = PlaspamGlassTokens.SecondaryPearl
                                )
                                .padding(12.dp)
                        ) {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                OutlinedTextField(
                                    value = editName,
                                    onValueChange = { editName = it },
                                    label = { Text("Non konplè") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.Person,
                                            contentDescription = null,
                                            tint = PlaspamGlassTokens.PrimaryIndigo,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("edit_profile_name_input")
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = editUsername,
                                    onValueChange = { editUsername = it },
                                    label = { Text("Non itilizatè (@username)") },
                                    leadingIcon = {
                                        Icon(
                                            imageVector = Icons.Default.AlternateEmail,
                                            contentDescription = null,
                                            tint = if (isUsernameInvalidOrBlocked) {
                                                MaterialTheme.colorScheme.error
                                            } else {
                                                PlaspamGlassTokens.PrimaryIndigo
                                            },
                                            modifier = Modifier.size(18.dp)
                                        )
                                    },
                                    trailingIcon = {
                                        when {
                                            isCheckingUsername -> {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(18.dp),
                                                    strokeWidth = 2.dp,
                                                    color = PlaspamGlassTokens.PrimaryIndigo
                                                )
                                            }
                                            isUsernameInvalidOrBlocked -> {
                                                Icon(
                                                    imageVector = Icons.Default.ErrorOutline,
                                                    contentDescription = "Non itilizatè pa valab",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                            usernameAvailabilityStatus is UsernameAvailabilityStatus.Available -> {
                                                Icon(
                                                    imageVector = Icons.Default.CheckCircle,
                                                    contentDescription = "Disponib",
                                                    tint = PlaspamEmerald,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    },
                                    isError = isUsernameInvalidOrBlocked,
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("edit_profile_username_input")
                                )

                                // Live Username Validation / Availability Feedback Pill
                                val statusSnapshot = usernameAvailabilityStatus
                                if (statusSnapshot != null && statusSnapshot !is UsernameAvailabilityStatus.Unchanged) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    val (statusText, statusColor, statusBg) = when (statusSnapshot) {
                                        is UsernameAvailabilityStatus.Available -> Triple(
                                            "✓ @${statusSnapshot.normalizedUsername} disponib",
                                            if (isDarkSheet) Color(0xFF34D399) else Color(0xFF047857),
                                            if (isDarkSheet) Color(0xFF064E3B) else Color(0xFFECFDF5)
                                        )
                                        is UsernameAvailabilityStatus.InvalidOrReserved -> Triple(
                                            statusSnapshot.message,
                                            if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                                            if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                                        )
                                        is UsernameAvailabilityStatus.Taken -> Triple(
                                            statusSnapshot.message,
                                            if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                                            if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                                        )
                                        is UsernameAvailabilityStatus.MonthlyLimitReached -> Triple(
                                            statusSnapshot.message,
                                            if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                                            if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                                        )
                                        is UsernameAvailabilityStatus.Error -> Triple(
                                            statusSnapshot.message,
                                            if (isDarkSheet) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.error,
                                            if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2)
                                        )
                                        is UsernameAvailabilityStatus.Unchanged -> Triple("", Color.Unspecified, Color.Transparent)
                                    }
                                    if (statusText.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(statusBg)
                                                .border(
                                                    width = 1.dp,
                                                    color = statusColor.copy(alpha = 0.28f),
                                                    shape = RoundedCornerShape(10.dp)
                                                )
                                                .padding(horizontal = 10.dp, vertical = 6.dp)
                                                .testTag("edit_profile_username_status")
                                        ) {
                                            Text(
                                                text = statusText,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    lineHeight = 15.sp
                                                ),
                                                color = statusColor
                                            )
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = editLocation,
                                        onValueChange = { editLocation = it },
                                        label = { Text("Kote w ye") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                    OutlinedTextField(
                                        value = editProfession,
                                        onValueChange = { editProfession = it },
                                        label = { Text("Pwofesyon") },
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = fieldColors,
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = editBio,
                                    onValueChange = { editBio = it },
                                    label = { Text("Biyografi") },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("edit_profile_bio_input")
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                OutlinedTextField(
                                    value = editInterests,
                                    onValueChange = { editInterests = it },
                                    label = { Text("Enterè (separe pa vigil)") },
                                    singleLine = true,
                                    shape = RoundedCornerShape(14.dp),
                                    colors = fieldColors,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        // Explicit Error Banner if save fails
                        editProfileErrorMessage?.let { errMsg ->
                            Spacer(modifier = Modifier.height(10.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(if (isDarkSheet) Color(0xFF3F1219) else Color(0xFFFEF2F2))
                                    .border(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.35f), RoundedCornerShape(12.dp))
                                    .padding(horizontal = 12.dp, vertical = 8.dp)
                                    .testTag("edit_profile_error_banner")
                            ) {
                                Text(
                                    text = errMsg,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        // 3D Glossy Pill Save Button ("Sove Chanjman yo")
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .minimumInteractiveComponentSize()
                                .height(50.dp)
                                .then(
                                    if (canSubmitProfile) {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 16.dp,
                                            elevation = 6.dp,
                                            gradient = Brush.horizontalGradient(
                                                colors = listOf(
                                                    PlaspamGlassTokens.PrimaryIndigo,
                                                    PlaspamGlassTokens.SecondaryViolet
                                                )
                                            ),
                                            shadowColor = Color(0x555145E5)
                                        )
                                    } else {
                                        Modifier
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(Color(0xFFCBD5E1))
                                    }
                                )
                                .clickable(enabled = canSubmitProfile) {
                                    val cleanName = editName.trim().ifEmpty { user.name }
                                    val cleanRawUsername = editUsername.trim().removePrefix("@").ifEmpty { user.username }
                                    val cleanBio = editBio.trim()
                                    val tags = editInterests.split(",").map { it.trim() }.filter { it.isNotEmpty() }

                                    val validation = UsernameValidator.validate(cleanRawUsername, effectiveRole)
                                    if (validation is UsernameValidationResult.Invalid) {
                                        editProfileErrorMessage = validation.message
                                        return@clickable
                                    }
                                    val valid = validation as UsernameValidationResult.Valid
                                    val isUsernameChanged = !valid.normalizedUsername.equals(
                                        UsernameValidator.normalize(user.username),
                                        ignoreCase = true
                                    )

                                    if (isUsernameChanged && effectiveRole != UserRole.SUPER_ADMIN && remainingUsernameChangesThisMonth <= 0) {
                                        editProfileErrorMessage = "Ou kapab chanje @username ou sèlman 2 fwa pa mwa."
                                        return@clickable
                                    }

                                    coroutineScope.launch {
                                        isSavingProfile = true
                                        editProfileErrorMessage = null
                                        val resolvedAvatarToSave = ProfilePhotoManager.resolveDisplayAvatar(editAvatarUrl)
                                        try {
                                            if (updateUserProfileUseCase != null) {
                                                val result = updateUserProfileUseCase(
                                                    displayName = cleanName,
                                                    rawUsername = valid.username,
                                                    bio = cleanBio,
                                                    profilePhoto = resolvedAvatarToSave
                                                )
                                                val err = result.exceptionOrNull()
                                                if (err != null) {
                                                    val msg = err.localizedMessage.orEmpty()
                                                    // If error is only because Firebase Auth session is offline/preview, fall through to local save
                                                    if (msg.contains("authenticated", ignoreCase = true)) {
                                                        // Proceed with local update below
                                                    } else {
                                                        editProfileErrorMessage = msg.ifBlank { "Nou pa t kapab sove pwofil la." }
                                                        isSavingProfile = false
                                                        return@launch
                                                    }
                                                } else {
                                                    cloudProfile = result.getOrNull()
                                                }
                                            }

                                            if (isUsernameChanged) {
                                                val updatedCount = (effectiveChangesUsedThisMonth + 1)
                                                    .coerceAtMost(CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH)
                                                val changeTimeMs = System.currentTimeMillis()
                                                localLastUsernameChangeMs = changeTimeMs
                                                localUsernameChangeCountMonth = updatedCount
                                                rateLimitPrefs.edit()
                                                    .putLong("lastUsernameChangeMs", changeTimeMs)
                                                    .putInt("usernameChangeCountMonth", updatedCount)
                                                    .apply()
                                            }

                                            val cleanLoc = editLocation.trim()
                                            val cleanProf = editProfession.trim()
                                            customLocation = cleanLoc
                                            customProfession = cleanProf
                                            effectiveSettingsManager.setCustomLocation(user.id, cleanLoc)
                                            effectiveSettingsManager.setCustomProfession(user.id, cleanProf)
                                            customCoverUri?.let { uriToPersist ->
                                                effectiveSettingsManager.setCustomCoverUrl(user.id, uriToPersist)
                                            }
                                            onUpdateAvatar(resolvedAvatarToSave)
                                            onUpdateProfile(
                                                cleanName,
                                                valid.username,
                                                cleanBio,
                                                tags
                                            )
                                            Toast.makeText(
                                                context,
                                                "Pwofil ou mete ajou avèk siksè!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            isSavingProfile = false
                                            showEditProfileSheet = false
                                        } catch (e: Exception) {
                                            editProfileErrorMessage = e.localizedMessage ?: "Erè pandan n ap sove chanjman yo."
                                            isSavingProfile = false
                                        }
                                    }
                                }
                                .testTag("save_profile_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isSavingProfile) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(18.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                    Text(
                                        text = "N ap sove...",
                                        color = Color.White,
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 14.sp
                                    )
                                }
                            } else {
                                Text(
                                    text = "Sove Chanjman yo",
                                    color = if (canSubmitProfile) Color.White else Color(0xFF64748B),
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                    }
                }
            }
        }

        // Native PostCommentsBottomSheet when tapping "Kòmante" on a PostCard in the Pòs tab
        activeCommentPost?.let { target ->
            val livePost = effectiveUserPosts.find { it.id == target.id }
                ?: allPosts.find { it.id == target.id }
                ?: target
            val comments = commentsMap[livePost.id] ?: emptyList()
            PostCommentsBottomSheet(
                post = livePost,
                comments = comments,
                onDismissRequest = { activeCommentPost = null },
                onAddComment = { postId, text, parentId ->
                    onAddComment(postId, text, parentId)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == postId) p.copy(commentsCount = p.commentsCount + 1) else p
                    }
                },
                onLikeComment = { commentId -> onLikeComment(livePost.id, commentId) },
                onReactComment = { commentId, reaction -> onReactComment(livePost.id, commentId, reaction) },
                onUserClick = { authorId ->
                    activeCommentPost = null
                    if (authorId != user.id) {
                        onOpenAuthorProfile(authorId)
                    }
                },
                currentUser = currentUser
            )
        }

        // Edit Post Modal Sheet when tapping "Edite piblikasyon" in the centralized PostCard 3-dot menu (Owner only)
        if (isOwnProfile) {
            editingPost?.let { postToEdit ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.6f))
                    .clickable { editingPost = null },
                contentAlignment = Alignment.BottomCenter
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable(enabled = false) {},
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 8.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .imePadding()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Edite Piblikasyon",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            IconButton(onClick = { editingPost = null }) {
                                Icon(imageVector = Icons.Default.Close, contentDescription = "Fèmen")
                            }
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editPostTitle,
                            onValueChange = { editPostTitle = it },
                            label = { Text("Tit piblikasyon an") },
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        OutlinedTextField(
                            value = editPostContent,
                            onValueChange = { editPostContent = it },
                            label = { Text("Kontni / Deskripsyon") },
                            minLines = 3,
                            maxLines = 6,
                            modifier = Modifier.fillMaxWidth()
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Button(
                            onClick = {
                                val updatedTitle = editPostTitle.trim()
                                val updatedContent = editPostContent.trim()
                                onEditPost(postToEdit, updatedTitle, updatedContent)
                                localPreviewPosts = localPreviewPosts.map { p ->
                                    if (p.id == postToEdit.id) {
                                        p.copy(title = updatedTitle, content = updatedContent)
                                    } else p
                                }
                                editingPost = null
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("save_edited_post_btn")
                        ) {
                            Text("Sove Piblikasyon", fontWeight = FontWeight.Bold)
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                    }
                }
            }
            }
        }

        // Fullscreen Media / Post Viewer Dialog when tapping a photo tile
        val previewPost = selectedPreviewPost
        if (previewPost != null) {
            ProfilePostPreviewDialog(
                post = previewPost,
                onDismiss = { selectedPreviewPost = null },
                onLike = {
                    onLike(previewPost)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == previewPost.id) {
                            p.copy(
                                isLiked = !p.isLiked,
                                likesCount = if (p.isLiked) (p.likesCount - 1).coerceAtLeast(0) else p.likesCount + 1
                            )
                        } else p
                    }
                    selectedPreviewPost = previewPost.copy(
                        isLiked = !previewPost.isLiked,
                        likesCount = if (previewPost.isLiked) (previewPost.likesCount - 1).coerceAtLeast(0) else previewPost.likesCount + 1
                    )
                },
                onComment = {
                    selectedPreviewPost = null
                    onComment(previewPost)
                    activeCommentPost = previewPost
                },
                onSave = {
                    onSave(previewPost)
                    localPreviewPosts = localPreviewPosts.map { p ->
                        if (p.id == previewPost.id) p.copy(isSaved = !p.isSaved) else p
                    }
                    selectedPreviewPost = previewPost.copy(isSaved = !previewPost.isSaved)
                },
                onShare = {
                    selectedPreviewPost = null
                    onShare(previewPost)
                },
                onFollowAuthor = onFollowAuthor,
                onOpenWatchMode = {
                    selectedPreviewPost = null
                    onOpenWatchMode(it)
                },
                onOpenKnowledge = {
                    selectedPreviewPost = null
                    onOpenKnowledge(it)
                }
            )
        }

        // Fullscreen Avatar Viewer Dialog when tapping the profile avatar with photo actions (delete, add new, download, share) - buttons only
        if (viewingAvatarFull) {
            val avatarPickerLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.PickVisualMedia()
            ) { uri ->
                if (uri != null) {
                    val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
                        context = context,
                        sourceUri = uri,
                        uid = user.id
                    )
                    applyNewAvatarImmediately(persisted)
                    viewingAvatarFull = false
                }
            }

            Dialog(
                onDismissRequest = { viewingAvatarFull = false },
                properties = DialogProperties(usePlatformDefaultWidth = false)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.95f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Top bar close button
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.End
                        ) {
                            IconButton(
                                onClick = { viewingAvatarFull = false },
                                modifier = Modifier
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .testTag("close_avatar_preview_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Fèmen",
                                    tint = Color.White
                                )
                            }
                        }

                        // Center image
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentAlignment = Alignment.Center
                        ) {
                            AsyncImage(
                                model = ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl),
                                contentDescription = user.name,
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1f)
                                    .clip(CircleShape)
                            )
                        }

                        // Bottom action buttons row (No title, buttons only: Delete, Add/Change, Download, Share)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 16.dp),
                            horizontalArrangement = Arrangement.SpaceEvenly,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isOwnProfile) {
                                // Delete Avatar Button
                                IconButton(
                                    onClick = {
                                        applyNewAvatarImmediately(ProfilePhotoManager.DEFAULT_AVATAR_URL)
                                        viewingAvatarFull = false
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color.Red.copy(alpha = 0.25f), CircleShape)
                                        .testTag("delete_avatar_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Efase",
                                        tint = Color.Red
                                    )
                                }

                                // Add New / Change Avatar Button
                                IconButton(
                                    onClick = {
                                        viewingAvatarFull = false
                                        showPhotoSetupSheet = true
                                    },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                        .testTag("add_new_avatar_btn")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CameraAlt,
                                        contentDescription = "Ajoute nouvo",
                                        tint = Color.White
                                    )
                                }
                            }

                            // Download / Save Avatar Button
                            IconButton(
                                onClick = {
                                    android.widget.Toast.makeText(context, "Foto pwofil la telechaje avèk siksè!", android.widget.Toast.LENGTH_SHORT).show()
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .testTag("download_avatar_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Telechaje",
                                    tint = Color.White
                                )
                            }

                            // Share Avatar Button
                            IconButton(
                                onClick = {
                                    val sendIntent = android.content.Intent().apply {
                                        action = android.content.Intent.ACTION_SEND
                                        putExtra(android.content.Intent.EXTRA_TEXT, "Gade foto pwofil mwen sou Plaspam: ${user.avatarUrl}")
                                        type = "text/plain"
                                    }
                                    val shareIntent = android.content.Intent.createChooser(sendIntent, null)
                                    context.startActivity(shareIntent)
                                },
                                modifier = Modifier
                                    .size(48.dp)
                                    .background(Color.White.copy(alpha = 0.2f), CircleShape)
                                    .testTag("share_avatar_btn")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Share,
                                    contentDescription = "Pataje",
                                    tint = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        // Unified 3D Profile Photo Setup Sheet (Owner only)
        if (isOwnProfile && showPhotoSetupSheet) {
            ProfilePhotoSetupSheet(
                currentPhotoUrl = if (showEditProfileSheet) editAvatarUrl else user.avatarUrl,
                currentUid = user.id,
                onPhotoSelected = { selectedUri ->
                    val resolved = ProfilePhotoManager.resolveDisplayAvatar(selectedUri)
                    if (showEditProfileSheet) {
                        editAvatarUrl = resolved
                        onUpdateAvatar(resolved)
                    } else {
                        applyNewAvatarImmediately(resolved)
                    }
                },
                onOpenImageLaboratory = { labUri ->
                    isEditingCoverInLab = false
                    activeLabImageUri = labUri
                },
                onDismiss = { showPhotoSetupSheet = false }
            )
        }

        // Block User Confirmation Sheet
        if (showBlockUserSheet) {
            BlockUserConfirmationSheet(
                targetUser = effectiveModerationTarget,
                isOwnProfileContext = isOwnProfile && moderationTargetOverride?.id == user.id,
                communityCandidates = communityCandidates,
                isSubmitting = isSubmittingModeration,
                onConfirmBlock = { target, reasonText ->
                    performBlockUser(target, reasonText)
                },
                onOpenReportInstead = { target ->
                    showBlockUserSheet = false
                    moderationTargetOverride = target
                    latestSubmittedReport = null
                    reportErrorMessage = null
                    showReportUserSheet = true
                },
                onDismiss = { showBlockUserSheet = false }
            )
        }

        // Report User Moderation Sheet
        if (showReportUserSheet) {
            ReportUserModerationSheet(
                targetUser = effectiveModerationTarget,
                isOwnProfileContext = isOwnProfile && moderationTargetOverride?.id == user.id,
                communityCandidates = communityCandidates,
                isSubmitting = isSubmittingModeration,
                submittedReport = latestSubmittedReport,
                errorMessage = reportErrorMessage,
                onSubmitReport = { target, reason, details, alsoBlock ->
                    performReportUser(target, reason, details, alsoBlock)
                },
                onDismiss = {
                    showReportUserSheet = false
                    latestSubmittedReport = null
                    reportErrorMessage = null
                }
            )
        }

        // Blocked Users & Moderation History Sheet (Owner only)
        if (isOwnProfile && showBlockedUsersListSheet) {
            BlockedUsersManagementSheet(
                blockedUsers = blockedUsersList,
                submittedReports = submittedReportsList,
                onUnblockUser = { uid -> performUnblockUser(uid) },
                onOpenBlockNewUser = {
                    showBlockedUsersListSheet = false
                    moderationTargetOverride = communityCandidates.firstOrNull() ?: user
                    showBlockUserSheet = true
                },
                onOpenReportNewUser = {
                    showBlockedUsersListSheet = false
                    moderationTargetOverride = communityCandidates.firstOrNull() ?: user
                    latestSubmittedReport = null
                    reportErrorMessage = null
                    showReportUserSheet = true
                },
                onDismiss = { showBlockedUsersListSheet = false }
            )
        }

        // Fullscreen General Image Laboratory for Profile Photos & Cover Banners (Owner only)
        val currentLabUri = activeLabImageUri
        if (isOwnProfile && currentLabUri != null) {
            ChatImageLaboratory(
                imageUri = currentLabUri,
                onDismiss = {
                    activeLabImageUri = null
                    isEditingCoverInLab = false
                },
                onSendEditedImage = { editedUri, _ ->
                    if (isEditingCoverInLab) {
                        customCoverUri = editedUri
                        effectiveSettingsManager.setCustomCoverUrl(user.id, editedUri)
                        Toast.makeText(context, "Banyè pwofil ou modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
                    } else {
                        val resolved = ProfilePhotoManager.resolveDisplayAvatar(editedUri)
                        if (showEditProfileSheet) {
                            editAvatarUrl = resolved
                            onUpdateAvatar(resolved)
                        } else {
                            applyNewAvatarImmediately(resolved)
                        }
                        Toast.makeText(context, "Foto pwofil ou modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
                    }
                    activeLabImageUri = null
                    isEditingCoverInLab = false
                }
            )
        }
    }
}

@Composable
private fun ProfileTopAppBar(
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onOpenPrivacySettings: (() -> Unit)? = null,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    isOwnProfile: Boolean = true,
    targetUsername: String = "",
    isTargetUserBlocked: Boolean = false,
    blockedUsersCount: Int = 0,
    onBlockUserClick: () -> Unit = {},
    onReportUserClick: () -> Unit = {},
    onOpenBlockedUsersList: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showLogoutConfirmDialog by remember { mutableStateOf(false) }

    LaunchedEffect(isOwnProfile) {
        if (!isOwnProfile) {
            showLogoutConfirmDialog = false
        }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        // Left: 3D Glass Orb Back Button
        Box(
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .size(40.dp)
                .plaspam3DGlassOrb(elevation = 4.dp)
                .clickable { onBack?.invoke() }
                .testTag("profile_back_btn"),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Retounen",
                tint = PlaspamGlassTokens.PrimaryIndigo,
                modifier = Modifier.size(20.dp)
            )
        }

        // Center: Plaspam Brand Wordmark inside subtle 3D Frosted Glass Pill for crisp contrast on banner
        Box(
            modifier = Modifier
                .plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 3.dp)
                .padding(horizontal = 14.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            PlaspamBrandWordmark(
                fontSize = 21.sp,
                modifier = Modifier.testTag("profile_brand_wordmark")
            )
        }

        // Right: 3D Glass Orb Overflow Menu Button (Strictly role-dispatched: Owner vs Visitor)
        Box {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .plaspam3DGlassOrb(elevation = 4.dp)
                    .clickable { onToggleOverflowMenu(true) }
                    .testTag("profile_overflow_menu_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Plis opsyon",
                    tint = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = showOverflowMenu,
                onDismissRequest = { onToggleOverflowMenu(false) }
            ) {
                if (isOwnProfile) {
                    // ==========================================
                    // ROLE 1: PROFILE OWNER CONTROLS ONLY
                    // (Moderation management, Privacy & Visibility, App Settings, Session Lock & Logout)
                    // ==========================================
                    DropdownMenuItem(
                        text = { Text("Kont Bloke & Moderasyon ($blockedUsersCount)") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onOpenBlockedUsersList()
                        },
                        modifier = Modifier.testTag("profile_overflow_blocked_users_list")
                    )
                    DropdownMenuItem(
                        text = { Text("Siyale yon Kont") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onReportUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_report_user")
                    )
                    if (onOpenPrivacySettings != null) {
                        DropdownMenuItem(
                            text = { Text("Konfidansyalite & Vizibilite") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onToggleOverflowMenu(false)
                                onOpenPrivacySettings()
                            },
                            modifier = Modifier.testTag("profile_privacy_settings_menu_item")
                        )
                    }
                    if (onOpenSettings != null) {
                        DropdownMenuItem(
                            text = { Text("Paramèt") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Default.Settings,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                onToggleOverflowMenu(false)
                                onOpenSettings()
                            },
                            modifier = Modifier.testTag("settings_btn")
                        )
                    }
                    DropdownMenuItem(
                        text = { Text("Bloke Sesyon") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onLockSession()
                        },
                        modifier = Modifier.testTag("profile_lock_session_menu_item")
                    )
                    DropdownMenuItem(
                        text = { Text("Dekonekte", color = MaterialTheme.colorScheme.error) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.Logout,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            showLogoutConfirmDialog = true
                        },
                        modifier = Modifier.testTag("profile_logout_menu_item")
                    )
                } else {
                    // ==========================================
                    // ROLE 2: VISITOR CONTROLS ONLY
                    // (Report & Block target user only — NO settings, NO privacy config, NO session controls)
                    // ==========================================
                    DropdownMenuItem(
                        text = { Text("Siyale @$targetUsername") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Default.Flag,
                                contentDescription = null,
                                tint = Color(0xFFDC2626),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onReportUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_report_user")
                    )
                    DropdownMenuItem(
                        text = {
                            Text(
                                text = if (isTargetUserBlocked) "Debloke @$targetUsername" else "Bloke @$targetUsername",
                                color = if (isTargetUserBlocked) PlaspamGlassTokens.PrimaryIndigo else MaterialTheme.colorScheme.error
                            )
                        },
                        leadingIcon = {
                            Icon(
                                imageVector = if (isTargetUserBlocked) Icons.Default.LockOpen else Icons.Default.Block,
                                contentDescription = null,
                                tint = if (isTargetUserBlocked) PlaspamGlassTokens.PrimaryIndigo else MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        onClick = {
                            onToggleOverflowMenu(false)
                            onBlockUserClick()
                        },
                        modifier = Modifier.testTag("profile_overflow_block_user")
                    )
                }
            }
        }
    }

    if (isOwnProfile && showLogoutConfirmDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutConfirmDialog = false },
            icon = {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.Logout,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = "Dekonekte nan Plaspam?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = "Èske ou sèten ou vle dekonekte nan kont ou a? Ou ka toujou rekonekte nenpòt lè avèk nimewo telefòn ou oswa kont Google ou.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutConfirmDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    ),
                    modifier = Modifier.testTag("profile_confirm_logout_btn")
                ) {
                    Text("Dekonekte", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showLogoutConfirmDialog = false },
                    modifier = Modifier.testTag("profile_cancel_logout_btn")
                ) {
                    Text("Anile")
                }
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ProfileHeaderAndIdentitySection(
    user: User,
    coverUrl: String,
    location: String,
    profession: String,
    isOnline: Boolean,
    isOwnProfile: Boolean,
    userRole: UserRole = UserRole.USER,
    privacySettings: UserPrivacySettings = UserPrivacySettings(),
    userEmail: String = "",
    userPhone: String = "",
    isTargetUserBlocked: Boolean = false,
    blockedUsersCount: Int = 0,
    onBack: (() -> Unit)?,
    showOverflowMenu: Boolean,
    onToggleOverflowMenu: (Boolean) -> Unit,
    onOpenSettings: (() -> Unit)?,
    onOpenPrivacySettings: (() -> Unit)? = null,
    onLockSession: () -> Unit,
    onLogout: () -> Unit,
    onChangeCoverClick: () -> Unit,
    onAvatarClick: () -> Unit,
    onAvatarCameraClick: () -> Unit = {},
    onEditProfileClick: () -> Unit,
    onFollowToggle: () -> Unit,
    onOpenStudioBoard: () -> Unit,
    onBlockUserClick: () -> Unit = {},
    onReportUserClick: () -> Unit = {},
    onOpenBlockedUsersList: () -> Unit = {}
) {
    val coverBannerShape = RoundedCornerShape(
        topStart = 0.dp,
        topEnd = 0.dp,
        bottomStart = 22.dp,
        bottomEnd = 22.dp
    )

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PlaspamGlassTokens.PrimaryBackground)
            .statusBarsPadding()
    ) {
        val isDarkHeader = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
        Box(modifier = Modifier.fillMaxWidth()) {
            // 1. Full-Width Cover Banner Reaching Directly Under Native Status Bar
            // (0.dp horizontal padding, flat top corners, 22.dp rounded bottom corners)
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(234.dp)
                    .clip(coverBannerShape)
                    .border(
                        width = 1.5.dp,
                        brush = Brush.linearGradient(
                            colors = if (isDarkHeader) {
                                listOf(
                                    Color(0xFF334155),
                                    Color(0xFF312E81),
                                    Color(0xFF4C1D95)
                                )
                            } else {
                                listOf(
                                    Color(0xFFFFFFFF).copy(alpha = 0.7f),
                                    Color(0xFFC7D2FE),
                                    Color(0xFFE9D5FF)
                                )
                            }
                        ),
                        shape = coverBannerShape
                    )
                    .background(PlaspamGlassTokens.SubtleIceSurface)
            ) {
                AsyncImage(
                    model = coverUrl,
                    contentDescription = "Foto kouvèti pwofil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("profile_cover_image")
                )

                // Overlaid Top Bar with 3D Glass Orbs & Plaspam Wordmark
                ProfileTopAppBar(
                    onBack = onBack,
                    showOverflowMenu = showOverflowMenu,
                    onToggleOverflowMenu = onToggleOverflowMenu,
                    onOpenSettings = onOpenSettings,
                    onOpenPrivacySettings = onOpenPrivacySettings,
                    onLockSession = onLockSession,
                    onLogout = onLogout,
                    isOwnProfile = isOwnProfile,
                    targetUsername = user.username,
                    isTargetUserBlocked = isTargetUserBlocked,
                    blockedUsersCount = blockedUsersCount,
                    onBlockUserClick = onBlockUserClick,
                    onReportUserClick = onReportUserClick,
                    onOpenBlockedUsersList = onOpenBlockedUsersList,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                // Studio Board (3D Golden Medal Orb) & Cover Camera (3D Blue Glass Orb) at bottom-right of cover
                if (isOwnProfile) {
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 16.dp, bottom = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // 3D Glossy Golden Medal Orb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xFFFDE047),
                                            Color(0xFFF59E0B),
                                            Color(0xFFD97706)
                                        )
                                    ),
                                    shadowColor = Color(0x55F59E0B)
                                )
                                .clickable { onOpenStudioBoard() }
                                .testTag("profile_open_studio_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.WorkspacePremium,
                                contentDescription = "Ouvri Studio Board",
                                tint = Color(0xFF1E293B),
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // 3D Translucent Blue-Glass Camera Orb
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .size(38.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = Brush.linearGradient(
                                        colors = listOf(
                                            Color(0xCC3B82F6),
                                            Color(0xCC1D4ED8)
                                        )
                                    ),
                                    shadowColor = Color(0x441D4ED8)
                                )
                                .clickable { onChangeCoverClick() }
                                .testTag("profile_cover_camera_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Chanje foto kouvèti",
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }

            // 2. Identity Row (Name, Verified Badge, @username + Role Badge, 3D Glossy "Edit Pwofil" Pill, and Metadata)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 242.dp, start = 136.dp, end = 16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Name + Verified Badge + @username + Role/Access Badge
                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = user.name,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 18.sp,
                                    lineHeight = 22.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier
                                    .weight(1f, fill = false)
                                    .testTag("profile_display_name")
                            )
                            if (user.isVerified) {
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verifye",
                                    tint = Color(0xFF1877F2),
                                    modifier = Modifier
                                        .size(18.dp)
                                        .testTag("profile_verified_badge")
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(1.dp))

                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "@${user.username}",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                color = PlaspamGlassTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.testTag("profile_username")
                            )

                            if (userRole != UserRole.USER) {
                                val roleLabel = when (userRole) {
                                    UserRole.SUPER_ADMIN -> "Super Admin"
                                    UserRole.MODERATOR -> "Moderatè"
                                    UserRole.FINANCE_MANAGER -> "Finans"
                                    UserRole.SUPPORT_AGENT -> "Sipò"
                                    UserRole.USER -> ""
                                }
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.12f))
                                        .padding(horizontal = 7.dp, vertical = 2.dp)
                                        .testTag("profile_role_access_badge")
                                ) {
                                    Text(
                                        text = roleLabel,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        ),
                                        color = PlaspamGlassTokens.PrimaryIndigo
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // 3D Glossy Violet-Pink "Pwofil" Edit Pill Button (or Follow/Unblock CTA when visiting another user)
                    if (isOwnProfile) {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .plaspam3DGlossyPill(
                                    cornerRadius = 50.dp,
                                    elevation = 5.dp,
                                    gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                    shadowColor = Color(0x447C3AED)
                                )
                                .clickable { onEditProfileClick() }
                                .padding(horizontal = 14.dp, vertical = 6.dp)
                                .testTag("edit_profile_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text(
                                    text = "Pwofil",
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    maxLines = 1
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .height(36.dp)
                                .then(
                                    if (isTargetUserBlocked) {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 4.dp,
                                            gradient = Brush.horizontalGradient(
                                                colors = listOf(
                                                    PlaspamGlassTokens.PrimaryIndigo,
                                                    PlaspamGlassTokens.SecondaryViolet
                                                )
                                            )
                                        )
                                    } else if (user.isFollowing) {
                                        Modifier.plaspam3DFrostedWhitePill(cornerRadius = 50.dp, elevation = 3.dp)
                                    } else {
                                        Modifier.plaspam3DGlossyPill(
                                            cornerRadius = 50.dp,
                                            elevation = 5.dp,
                                            gradient = PlaspamGlassTokens.GlossyVioletPinkGradient
                                        )
                                    }
                                )
                                .clickable { onFollowToggle() }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("follow_creator_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when {
                                    isTargetUserBlocked -> "Debloke"
                                    user.isFollowing -> "Ap Swiv"
                                    else -> "+ Swiv"
                                },
                                color = if (!isTargetUserBlocked && user.isFollowing) {
                                    PlaspamGlassTokens.TextPrimary
                                } else {
                                    Color.White
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.ExtraBold,
                                maxLines = 1
                            )
                        }
                    }
                }

                // Visible Contact & Activity Status Chips (Owner sees own settings; Visitor never sees owner's private contact fallback)
                val effectiveEmail = userEmail.trim().ifBlank { if (isOwnProfile) "${user.username.lowercase()}@plaspam.com" else "" }
                val effectivePhone = userPhone.trim().ifBlank { if (isOwnProfile) "+509 3700-0000" else "" }
                val showEmailChip = effectiveEmail.isNotBlank() && privacySettings.isEmailVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)
                val showPhoneChip = effectivePhone.isNotBlank() && privacySettings.isPhoneVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)
                val canSeeActivity = privacySettings.isActivityStatusVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)

                if (showEmailChip || showPhoneChip || (isOnline && canSeeActivity) || (isOwnProfile && onOpenPrivacySettings != null)) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        if (isOnline && canSeeActivity) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PlaspamEmerald.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, PlaspamEmerald.copy(alpha = 0.35f)),
                                modifier = Modifier.testTag("profile_activity_status_badge")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(7.dp)
                                            .clip(CircleShape)
                                            .background(PlaspamEmerald)
                                    )
                                    Text(
                                        text = if (privacySettings.showLastSeen) "Anliy kounye a" else "Aktif",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PlaspamEmerald
                                    )
                                }
                            }
                        }

                        if (showEmailChip) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("profile_visible_email_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AlternateEmail,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = effectiveEmail,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (showPhoneChip) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.25f)),
                                modifier = Modifier.testTag("profile_visible_phone_chip")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = effectivePhone,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = PlaspamGlassTokens.TextPrimary,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }

                        if (isOwnProfile && onOpenPrivacySettings != null) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = PlaspamGlassTokens.SubtleIceSurface,
                                border = BorderStroke(1.dp, PlaspamGlassTokens.CoolBorder),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable { onOpenPrivacySettings() }
                                    .testTag("profile_quick_privacy_btn")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Lock,
                                        contentDescription = null,
                                        tint = PlaspamGlassTokens.PrimaryIndigo,
                                        modifier = Modifier.size(11.dp)
                                    )
                                    Text(
                                        text = "Konfidansyalite",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        color = PlaspamGlassTokens.PrimaryIndigo
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. Overlapping Circular Avatar with Luminous 3D Iridescent Glass Ring
            val canSeeOnlineDot = privacySettings.isActivityStatusVisibleTo(isOwner = isOwnProfile, isFollower = user.isFollowing)
            Box(
                modifier = Modifier
                    .padding(start = 18.dp, top = 174.dp)
                    .size(110.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .plaspam3DGlassOrb(elevation = 8.dp, isActive = true)
                        .border(
                            width = 3.5.dp,
                            brush = Brush.linearGradient(
                                colors = listOf(
                                    Color.White,
                                    Color(0xFFA5B4FC),
                                    Color(0xFFC084FC),
                                    Color.White
                                )
                            ),
                            shape = CircleShape
                        )
                        .padding(4.dp)
                        .clip(CircleShape)
                        .clickable { onAvatarClick() }
                        .testTag("profile_avatar_image")
                ) {
                    AsyncImage(
                        model = ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl),
                        contentDescription = "Foto pwofil ${user.name}",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // 3D Camera Badge on Own Avatar OR Online Indicator Orb
                if (isOwnProfile) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 2.dp, bottom = 2.dp)
                            .size(30.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 4.dp,
                                gradient = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                shadowColor = Color(0x447C3AED)
                            )
                            .border(2.dp, PlaspamGlassTokens.PrimaryBackground, CircleShape)
                            .clickable { onAvatarCameraClick() }
                            .testTag("profile_avatar_camera_badge"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.CameraAlt,
                            contentDescription = "Konfigire Foto Pwofil",
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                } else if (isOnline && canSeeOnlineDot) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(end = 4.dp, bottom = 4.dp)
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(PlaspamGlassTokens.PrimaryBackground)
                            .padding(2.5.dp)
                            .background(
                                brush = Brush.verticalGradient(
                                    colors = listOf(Color(0xFF34D399), PlaspamEmerald)
                                ),
                                shape = CircleShape
                            )
                            .testTag("profile_online_indicator")
                    )
                }
            }
        }

        // 4. Horizontal Location & Profession Metadata Row (side-by-side cleanly aligned below the Avatar)
        val canShowDetails = isOwnProfile || privacySettings.showBioAndDetails
        val hasLocation = canShowDetails && location.isNotBlank()
        val hasProfession = canShowDetails && profession.isNotBlank()
        if (hasLocation || hasProfession) {
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("profile_location_profession_row"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (hasLocation) {
                    Row(
                        modifier = if (hasProfession) Modifier.weight(1f, fill = false) else Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = "Adrès",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = location,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_location_text")
                        )
                    }
                }

                if (hasLocation && hasProfession) {
                    Text(
                        text = "|",
                        style = MaterialTheme.typography.labelMedium.copy(fontSize = 12.5.sp),
                        color = Color(0xFFCBD5E1)
                    )
                }

                if (hasProfession) {
                    Row(
                        modifier = if (hasLocation) Modifier.weight(1f, fill = false) else Modifier,
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Work,
                            contentDescription = "Pwofesyon",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(14.dp)
                        )
                        Text(
                            text = profession,
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            ),
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.testTag("profile_profession_text")
                        )
                    }
                }
            }
        }

        // 5. Biography Row (respects showBioAndDetails privacy setting)
        if (user.bio.isNotBlank() && (isOwnProfile || privacySettings.showBioAndDetails)) {
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = user.bio,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    fontWeight = FontWeight.Normal
                ),
                color = PlaspamGlassTokens.TextPrimary.copy(alpha = 0.92f),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .testTag("profile_bio_text")
            )
        }
    }
}

/**
 * Section 5 — White 3D Glass Statistics Panel (Zanmi, Gwoup, Pòs, Sove)
 */
@Composable
private fun ProfileStatisticsPanel(
    friendsCount: String,
    groupsCount: String,
    postsCount: String,
    savedCount: String,
    isOwnProfile: Boolean = true,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(
                cornerRadius = 20.dp,
                elevation = 5.dp,
                surfaceColor = PlaspamGlassTokens.PrimaryWhite,
                secondaryColor = PlaspamGlassTokens.SubtleIceSurface
            )
            .testTag("profile_statistics_panel")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 12.dp, horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ProfileStatisticMetricItem(
                icon = Icons.Default.People,
                value = friendsCount,
                label = "Zanmi",
                tint = Color(0xFF3B82F6),
                modifier = Modifier.weight(1f)
            )

            ProfileStatisticDivider()

            ProfileStatisticMetricItem(
                icon = Icons.Default.Groups,
                value = groupsCount,
                label = "Gwoup",
                tint = Color(0xFF6366F1),
                modifier = Modifier.weight(1f)
            )

            ProfileStatisticDivider()

            ProfileStatisticMetricItem(
                icon = Icons.Default.Image,
                value = postsCount,
                label = "Pòs",
                tint = Color(0xFF8B5CF6),
                modifier = Modifier.weight(1f)
            )

            if (isOwnProfile) {
                ProfileStatisticDivider()

                ProfileStatisticMetricItem(
                    icon = Icons.Default.Bookmark,
                    value = savedCount,
                    label = "Sove",
                    tint = Color(0xFFA855F7),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ProfileStatisticMetricItem(
    icon: ImageVector,
    value: String,
    label: String,
    tint: Color = PlaspamGlassTokens.PrimaryIndigo,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = tint,
                modifier = Modifier.size(18.dp)
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.5.sp
                ),
                color = PlaspamGlassTokens.TextPrimary,
                maxLines = 1
            )
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium
            ),
            color = PlaspamGlassTokens.TextSecondary,
            maxLines = 1
        )
    }
}

@Composable
private fun ProfileStatisticDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(30.dp)
            .background(PlaspamGlassTokens.CoolBorder)
    )
}

/**
 * Section 6 — 3D Glossy & Frosted Glass Profile Content Tabs Row (Pòs, Medya, Sove)
 */
@Composable
private fun ProfileContentTabsRow(
    selectedTabIndex: Int,
    onSelectTab: (Int) -> Unit,
    isOwnProfile: Boolean = true,
    modifier: Modifier = Modifier
) {
    val tabs = if (isOwnProfile) {
        ProfileContentTab.entries
    } else {
        listOf(ProfileContentTab.POSTS, ProfileContentTab.MEDIA)
    }
    Row(
        modifier = modifier
            .fillMaxWidth()
            .testTag("profile_tabs_row"),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        tabs.forEachIndexed { index, tab ->
            val isSelected = selectedTabIndex == index
            Box(
                modifier = Modifier
                    .weight(1f)
                    .minimumInteractiveComponentSize()
                    .height(42.dp)
                    .then(
                        if (isSelected) {
                            Modifier.plaspam3DGlossyPill(
                                cornerRadius = 50.dp,
                                elevation = 6.dp,
                                gradient = Brush.horizontalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.PrimaryIndigo,
                                        PlaspamGlassTokens.SecondaryViolet
                                    )
                                ),
                                shadowColor = Color(0x555145E5)
                            )
                        } else {
                            Modifier.plaspam3DFrostedWhitePill(
                                cornerRadius = 50.dp,
                                elevation = 3.dp
                            )
                        }
                    )
                    .clickable { onSelectTab(index) }
                    .testTag(tab.testTag),
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Icon(
                        imageVector = if (isSelected) tab.selectedIcon else tab.unselectedIcon,
                        contentDescription = null,
                        tint = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = tab.title,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = 13.sp,
                            fontWeight = FontWeight.ExtraBold
                        ),
                        color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

/**
 * Section 7 — Individual Media Grid Tile
 */
@Composable
private fun ProfileMediaGridTile(
    post: Post,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val imageUrl = post.thumbnailUrl.ifBlank { post.mediaUrl }
    val isVideo = post.type == PostType.VIDEO

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .clickable(onClick = onClick)
    ) {
        if (isVideo) {
            com.zoutiw.plaspam.ui.components.SmartVideoThumbnailImage(
                videoUrl = post.mediaUrl,
                customThumbnailUrl = post.thumbnailUrl,
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            AsyncImage(
                model = imageUrl,
                contentDescription = post.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        }

        // Bottom dark scrim for crisp metric readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.72f)
                        )
                    )
                )
        )

        // Bottom-left media type indicator + view count, Bottom-right heart + likes count
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = if (isVideo) Icons.Default.PlayArrow else Icons.Default.Image,
                    contentDescription = if (isVideo) "Videyo" else "Foto",
                    tint = Color.White,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = PlaspamFormattingUtils.formatCompactCount(post.viewsCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Favorite,
                    contentDescription = "Renmen",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
                Text(
                    text = PlaspamFormattingUtils.formatCompactCount(post.likesCount),
                    color = Color.White,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
private fun ProfileEmptyTabState(selectedTabIndex: Int, isOwnProfile: Boolean = true) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 24.dp, vertical = 36.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = when (selectedTabIndex) {
                0 -> Icons.Default.GridView
                1 -> Icons.Default.Image
                else -> Icons.Default.BookmarkBorder
            },
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f),
            modifier = Modifier.size(36.dp)
        )
        Text(
            text = when (selectedTabIndex) {
                0 -> if (isOwnProfile) "Ou poko pibliye okenn pòs." else "Itilizatè sa a poko pibliye okenn pòs."
                1 -> if (isOwnProfile) "Ou poko gen okenn foto oswa videyo nan medya w." else "Itilizatè sa a poko gen okenn foto oswa videyo."
                else -> "Ou poko sove okenn kontni nan achiv ou."
            },
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ProfilePostPreviewDialog(
    post: Post,
    onDismiss: () -> Unit,
    onLike: () -> Unit,
    onComment: () -> Unit,
    onSave: () -> Unit,
    onShare: () -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = 0.88f))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(enabled = false) { }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                            .testTag("close_post_preview_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = Color.White
                        )
                    }
                }

                PostCard(
                    post = post,
                    showDescription = true,
                    onLike = { onLike() },
                    onComment = { onComment() },
                    onSave = { onSave() },
                    onShare = { onShare() },
                    onFollowAuthor = onFollowAuthor,
                    onOpenWatchMode = onOpenWatchMode,
                    onOpenKnowledge = onOpenKnowledge,
                    onOpenAuthorProfile = { onDismiss() }
                )
            }
        }
    }
}
