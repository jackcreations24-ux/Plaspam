package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.ui.components.BlockUserConfirmationSheet
import com.zoutiw.plaspam.ui.components.BlockedUsersManagementSheet
import com.zoutiw.plaspam.ui.components.ChatImageLaboratory
import com.zoutiw.plaspam.ui.components.PostCommentsBottomSheet
import com.zoutiw.plaspam.ui.components.ReportUserModerationSheet
import com.zoutiw.plaspam.util.ProfilePhotoManager
import com.zoutiw.plaspam.util.ProfilePhotoSetupSheet
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun ProfileOverlaysHost(
    user: User,
    displayUser: User,
    currentUser: User,
    isOwnProfile: Boolean,
    allPosts: List<Post>,
    effectiveUserPosts: List<Post>,
    commentsMap: Map<String, List<Comment>>,
    showEditProfileSheet: Boolean,
    onDismissEditProfileSheet: () -> Unit,
    editName: String,
    onEditNameChange: (String) -> Unit,
    editUsername: String,
    onEditUsernameChange: (String) -> Unit,
    editLocation: String,
    onEditLocationChange: (String) -> Unit,
    editProfession: String,
    onEditProfessionChange: (String) -> Unit,
    editBio: String,
    onEditBioChange: (String) -> Unit,
    editInterests: String,
    onEditInterestsChange: (String) -> Unit,
    editAvatarUrl: String,
    onEditAvatarUrlChange: (String) -> Unit,
    coverUrl: String,
    effectiveRole: UserRole,
    remainingUsernameChangesThisMonth: Int,
    isSavingProfile: Boolean,
    isCheckingUsername: Boolean,
    usernameAvailabilityStatus: UsernameAvailabilityStatus?,
    editProfileErrorMessage: String?,
    onOpenPhotoSetup: () -> Unit,
    onOpenCoverPicker: () -> Unit,
    onSubmitProfile: () -> Unit,
    activeCommentPost: Post?,
    onDismissCommentPost: () -> Unit,
    onAddComment: (String, String, String?) -> Unit,
    onLikeComment: (String, String) -> Unit,
    onReactComment: (String, String, String) -> Unit,
    onOpenAuthorProfile: (String) -> Unit,
    editingPost: Post?,
    editPostTitle: String,
    onEditPostTitleChange: (String) -> Unit,
    editPostContent: String,
    onEditPostContentChange: (String) -> Unit,
    onDismissEditingPost: () -> Unit,
    onSaveEditedPost: (Post, String, String) -> Unit,
    selectedPreviewPost: Post?,
    onUpdatePreviewPost: (Post?) -> Unit,
    onLikePost: (Post) -> Unit,
    onCommentPost: (Post) -> Unit,
    onSavePost: (Post) -> Unit,
    onSharePost: (Post) -> Unit,
    onFollowAuthor: (String, Boolean) -> Unit,
    onOpenWatchMode: (Post) -> Unit,
    onOpenKnowledge: (Post) -> Unit,
    viewingAvatarFull: Boolean,
    onDismissViewingAvatar: () -> Unit,
    applyNewAvatarImmediately: (String) -> Unit,
    showPhotoSetupSheet: Boolean,
    onDismissPhotoSetupSheet: () -> Unit,
    onUpdateAvatar: (String) -> Unit,
    onUpdateCover: (String) -> Unit,
    onOpenImageLaboratoryForAvatar: (Uri) -> Unit,
    showBlockUserSheet: Boolean,
    onDismissBlockUserSheet: () -> Unit,
    showReportUserSheet: Boolean,
    onOpenReportSheetForTarget: (User) -> Unit,
    onDismissReportUserSheet: () -> Unit,
    showBlockedUsersListSheet: Boolean,
    onDismissBlockedUsersListSheet: () -> Unit,
    onOpenBlockNewUserFromList: () -> Unit,
    onOpenReportNewUserFromList: () -> Unit,
    effectiveModerationTarget: User,
    moderationTargetOverride: User?,
    communityCandidates: List<User>,
    blockedUsersList: List<BlockedUserRecord>,
    submittedReportsList: List<UserModerationReport>,
    moderationController: ProfileModerationController,
    activeLabImageUri: Uri?,
    isEditingCoverInLab: Boolean,
    onCloseImageLaboratory: () -> Unit,
    onUpdateCustomCoverUri: (String?) -> Unit,
    effectiveSettingsManager: SettingsManager,
    firestoreRepository: PlaspamFirestoreRepository?,
    coroutineScope: CoroutineScope
) {
    val context = LocalContext.current

    if (isOwnProfile && showEditProfileSheet) {
        ProfileEditDetailsSheet(
            editName = editName,
            onNameChange = onEditNameChange,
            editUsername = editUsername,
            onUsernameChange = onEditUsernameChange,
            editLocation = editLocation,
            onLocationChange = onEditLocationChange,
            editProfession = editProfession,
            onProfessionChange = onEditProfessionChange,
            editBio = editBio,
            onBioChange = onEditBioChange,
            editInterests = editInterests,
            onInterestsChange = onEditInterestsChange,
            editAvatarUrl = editAvatarUrl,
            coverUrl = coverUrl,
            effectiveRole = effectiveRole,
            remainingUsernameChangesThisMonth = remainingUsernameChangesThisMonth,
            isSavingProfile = isSavingProfile,
            isCheckingUsername = isCheckingUsername,
            usernameAvailabilityStatus = usernameAvailabilityStatus,
            editProfileErrorMessage = editProfileErrorMessage,
            onOpenPhotoSetup = onOpenPhotoSetup,
            onOpenCoverPicker = onOpenCoverPicker,
            onDismiss = onDismissEditProfileSheet,
            onSubmitProfile = onSubmitProfile
        )
    }

    activeCommentPost?.let { target ->
        val livePost = effectiveUserPosts.find { it.id == target.id }
            ?: allPosts.find { it.id == target.id }
            ?: target
        val comments = commentsMap[livePost.id] ?: emptyList()
        PostCommentsBottomSheet(
            post = livePost,
            comments = comments,
            onDismissRequest = onDismissCommentPost,
            onAddComment = onAddComment,
            onLikeComment = { commentId -> onLikeComment(livePost.id, commentId) },
            onReactComment = { commentId, reaction -> onReactComment(livePost.id, commentId, reaction) },
            onUserClick = { authorId ->
                onDismissCommentPost()
                if (authorId != user.id) {
                    onOpenAuthorProfile(authorId)
                }
            },
            currentUser = currentUser
        )
    }

    if (isOwnProfile) {
        editingPost?.let { postToEdit ->
            ProfileEditPostBottomSheet(
                editPostTitle = editPostTitle,
                onTitleChange = onEditPostTitleChange,
                editPostContent = editPostContent,
                onContentChange = onEditPostContentChange,
                onDismiss = onDismissEditingPost,
                onSave = {
                    onSaveEditedPost(postToEdit, editPostTitle.trim(), editPostContent.trim())
                    onDismissEditingPost()
                }
            )
        }
    }

    selectedPreviewPost?.let { previewPost ->
        ProfilePostPreviewDialog(
            post = previewPost,
            onDismiss = { onUpdatePreviewPost(null) },
            onLike = {
                onLikePost(previewPost)
                onUpdatePreviewPost(
                    previewPost.copy(
                        isLiked = !previewPost.isLiked,
                        likesCount = if (previewPost.isLiked) (previewPost.likesCount - 1).coerceAtLeast(0) else previewPost.likesCount + 1
                    )
                )
            },
            onComment = {
                onUpdatePreviewPost(null)
                onCommentPost(previewPost)
            },
            onSave = {
                onSavePost(previewPost)
                onUpdatePreviewPost(previewPost.copy(isSaved = !previewPost.isSaved))
            },
            onShare = {
                onUpdatePreviewPost(null)
                onSharePost(previewPost)
            },
            onFollowAuthor = onFollowAuthor,
            onOpenWatchMode = {
                onUpdatePreviewPost(null)
                onOpenWatchMode(it)
            },
            onOpenKnowledge = {
                onUpdatePreviewPost(null)
                onOpenKnowledge(it)
            },
            currentUserId = currentUser.id
        )
    }

    if (viewingAvatarFull) {
        ProfileAvatarFullscreenDialog(
            user = user,
            displayUser = displayUser,
            isOwnProfile = isOwnProfile,
            onDismiss = onDismissViewingAvatar,
            onDeleteAvatar = { applyNewAvatarImmediately(ProfilePhotoManager.DEFAULT_AVATAR_URL) },
            onOpenPhotoSetup = onOpenPhotoSetup
        )
    }

    if (isOwnProfile && showPhotoSetupSheet) {
        ProfilePhotoSetupSheet(
            currentPhotoUrl = if (showEditProfileSheet) editAvatarUrl else user.avatarUrl,
            currentUid = user.id,
            onPhotoSelected = { selectedUri ->
                val resolved = ProfilePhotoManager.resolveDisplayAvatar(selectedUri)
                if (showEditProfileSheet) {
                    onEditAvatarUrlChange(resolved)
                    onUpdateAvatar(resolved)
                } else {
                    applyNewAvatarImmediately(resolved)
                }
            },
            onOpenImageLaboratory = onOpenImageLaboratoryForAvatar,
            onDismiss = onDismissPhotoSetupSheet
        )
    }

    if (showBlockUserSheet) {
        BlockUserConfirmationSheet(
            targetUser = effectiveModerationTarget,
            isOwnProfileContext = isOwnProfile && moderationTargetOverride?.id == user.id,
            communityCandidates = communityCandidates,
            isSubmitting = moderationController.isSubmittingModeration,
            onConfirmBlock = { target, reasonText ->
                moderationController.performBlockUser(target, reasonText)
            },
            onOpenReportInstead = { target ->
                onDismissBlockUserSheet()
                onOpenReportSheetForTarget(target)
            },
            onDismiss = onDismissBlockUserSheet
        )
    }

    if (showReportUserSheet) {
        ReportUserModerationSheet(
            targetUser = effectiveModerationTarget,
            isOwnProfileContext = isOwnProfile && moderationTargetOverride?.id == user.id,
            communityCandidates = communityCandidates,
            isSubmitting = moderationController.isSubmittingModeration,
            submittedReport = moderationController.latestSubmittedReport,
            errorMessage = moderationController.reportErrorMessage,
            onSubmitReport = { target, reason, details, alsoBlock ->
                moderationController.performReportUser(target, reason, details, alsoBlock)
            },
            onDismiss = onDismissReportUserSheet
        )
    }

    if (isOwnProfile && showBlockedUsersListSheet) {
        BlockedUsersManagementSheet(
            blockedUsers = blockedUsersList,
            submittedReports = submittedReportsList,
            onUnblockUser = { uid -> moderationController.performUnblockUser(uid) },
            onOpenBlockNewUser = onOpenBlockNewUserFromList,
            onOpenReportNewUser = onOpenReportNewUserFromList,
            onDismiss = onDismissBlockedUsersListSheet
        )
    }

    if (isOwnProfile && activeLabImageUri != null) {
        ChatImageLaboratory(
            imageUri = activeLabImageUri,
            onDismiss = onCloseImageLaboratory,
            onSendEditedImage = { editedUri, _ ->
                val editingCoverNow = isEditingCoverInLab
                onCloseImageLaboratory()
                if (editingCoverNow) {
                    coroutineScope.launch {
                        val compressedCover = withContext(Dispatchers.IO) {
                            ProfilePhotoManager.compressCoverToDataUri(context, Uri.parse(editedUri))
                        } ?: editedUri
                        onUpdateCustomCoverUri(compressedCover)
                        effectiveSettingsManager.setCustomCoverUrl(user.id, compressedCover)
                        onUpdateCover(compressedCover)
                        firestoreRepository?.updateCoverPhotoUrl(compressedCover)
                        Toast.makeText(context, "Banyè pwofil ou modifye avèk siksè!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    coroutineScope.launch {
                        val compressedAvatar = withContext(Dispatchers.IO) {
                            ProfilePhotoManager.compressAvatarToDataUri(context, Uri.parse(editedUri))
                        } ?: ProfilePhotoManager.resolveDisplayAvatar(editedUri)
                        if (showEditProfileSheet) {
                            onEditAvatarUrlChange(compressedAvatar)
                            onUpdateAvatar(compressedAvatar)
                        } else {
                            applyNewAvatarImmediately(compressedAvatar)
                        }
                        Toast.makeText(context, "Foto pwofil ou modifye avèk siksè!", Toast.LENGTH_SHORT).show()
                    }
                }
            }
        )
    }
}
