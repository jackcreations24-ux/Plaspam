package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.profile.ProfileViewModel
import com.zoutiw.plaspam.profile.isAccessibleProfileImageUri

internal class ProfileModerationController(
    val isSubmittingModeration: Boolean,
    val latestSubmittedReport: UserModerationReport?,
    val reportErrorMessage: String?,
    val revealBlockedPostsTemporarily: Boolean,
    val onToggleRevealBlockedPosts: () -> Unit,
    val clearReportFeedback: () -> Unit,
    val performBlockUser: (User, String) -> Unit,
    val performUnblockUser: (String) -> Unit,
    val performReportUser: (User, UserReportReason, String, Boolean) -> Unit
)

@Composable
internal fun rememberProfileModerationController(
    context: Context,
    user: User,
    currentUser: User,
    profileViewModel: ProfileViewModel,
    onFollowAuthor: (String, Boolean) -> Unit,
    onCloseBlockSheet: () -> Unit
): ProfileModerationController {
    var revealBlockedPostsTemporarily by remember(user.id) { mutableStateOf(false) }
    val isSubmittingModeration by profileViewModel.isSubmittingModeration.collectAsState()
    val latestSubmittedReport by profileViewModel.latestSubmittedReport.collectAsState()
    val reportErrorMessage by profileViewModel.reportErrorMessage.collectAsState()

    LaunchedEffect(currentUser.id) {
        profileViewModel.syncBlockedUsersFromCloud()
    }

    val performBlockUser: (User, String) -> Unit = { target, reasonText ->
        revealBlockedPostsTemporarily = false
        profileViewModel.blockUser(
            target = target,
            currentUserId = currentUser.id,
            reasonText = reasonText,
            onUnfollowIfNeeded = { onFollowAuthor(target.id, true) },
            onCompleted = { toastMsg ->
                onCloseBlockSheet()
                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    val performUnblockUser: (String) -> Unit = { blockedUid ->
        profileViewModel.unblockUser(blockedUid) { toastMsg ->
            Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
        }
    }

    val performReportUser: (User, UserReportReason, String, Boolean) -> Unit = { target, reason, details, alsoBlock ->
        profileViewModel.reportUser(
            target = target,
            currentUserId = currentUser.id,
            reason = reason,
            details = details,
            alsoBlock = alsoBlock,
            onUnfollowIfNeeded = { onFollowAuthor(target.id, true) },
            onDidBlock = { revealBlockedPostsTemporarily = false },
            onToast = { toastMsg ->
                Toast.makeText(context, toastMsg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    return ProfileModerationController(
        isSubmittingModeration = isSubmittingModeration,
        latestSubmittedReport = latestSubmittedReport,
        reportErrorMessage = reportErrorMessage,
        revealBlockedPostsTemporarily = revealBlockedPostsTemporarily,
        onToggleRevealBlockedPosts = { revealBlockedPostsTemporarily = !revealBlockedPostsTemporarily },
        clearReportFeedback = { profileViewModel.clearReportFeedback() },
        performBlockUser = performBlockUser,
        performUnblockUser = performUnblockUser,
        performReportUser = performReportUser
    )
}

internal data class ResolvedProfileMediaState(
    val displayUser: User,
    val customCoverUri: String?,
    val onUpdateCustomCoverUri: (String?) -> Unit,
    val customLocation: String,
    val onUpdateCustomLocation: (String) -> Unit,
    val customProfession: String,
    val onUpdateCustomProfession: (String) -> Unit
)

@Composable
internal fun rememberResolvedProfileMediaState(
    user: User,
    isOwnProfile: Boolean,
    profileViewModel: ProfileViewModel,
    onUpdateAvatar: (String) -> Unit,
    onUpdateCover: (String) -> Unit
): ResolvedProfileMediaState {
    LaunchedEffect(user.id, isOwnProfile) {
        profileViewModel.observeVisitedProfile(user, isOwnProfile)
    }
    val remoteVisitedProfile by profileViewModel.visitedRemoteProfile.collectAsState()

    val displayUser = remember(user, remoteVisitedProfile, isOwnProfile) {
        val cloud = remoteVisitedProfile
        if (isOwnProfile || cloud == null) {
            user
        } else {
            user.copy(
                id = cloud.uid.ifBlank { user.id },
                username = cloud.username.removePrefix("@").ifBlank { user.username },
                name = cloud.displayName.ifBlank { user.name },
                avatarUrl = cloud.avatarUrl.ifBlank { user.avatarUrl },
                coverUrl = cloud.coverUrl.ifBlank { user.coverUrl },
                bio = cloud.bio.ifBlank { user.bio },
                isVerified = cloud.isVerified || user.isVerified,
                followersCount = maxOf(cloud.followersCount.toInt().coerceAtLeast(0), user.followersCount),
                followingCount = maxOf(cloud.followingCount.toInt().coerceAtLeast(0), user.followingCount),
                isOnline = cloud.isOnline,
                lastActiveAtMs = maxOf(cloud.lastActiveAt, user.lastActiveAtMs)
            )
        }
    }

    var customCoverUri by rememberSaveable(displayUser.id, isOwnProfile) {
        mutableStateOf(profileViewModel.loadInitialCover(displayUser, isOwnProfile))
    }
    LaunchedEffect(displayUser.id, displayUser.coverUrl, isOwnProfile) {
        if (displayUser.coverUrl.isNotBlank() && isAccessibleProfileImageUri(displayUser.coverUrl)) {
            if (customCoverUri != displayUser.coverUrl) {
                customCoverUri = displayUser.coverUrl
                if (isOwnProfile) {
                    profileViewModel.saveCustomCover(displayUser.id, displayUser.coverUrl)
                }
            }
        }
        if (isOwnProfile) {
            profileViewModel.syncOwnCloudMediaAndCover(
                displayUser = displayUser,
                currentCoverUri = customCoverUri,
                onResolvedCover = { customCoverUri = it },
                onUpdateAvatar = onUpdateAvatar,
                onUpdateCover = onUpdateCover
            )
        }
    }

    var customLocation by rememberSaveable(user.id) {
        mutableStateOf(profileViewModel.loadCustomLocation(user.id))
    }
    var customProfession by rememberSaveable(user.id) {
        mutableStateOf(profileViewModel.loadCustomProfession(user.id))
    }

    return ResolvedProfileMediaState(
        displayUser = displayUser,
        customCoverUri = customCoverUri,
        onUpdateCustomCoverUri = { customCoverUri = it },
        customLocation = customLocation,
        onUpdateCustomLocation = { customLocation = it },
        customProfession = customProfession,
        onUpdateCustomProfession = { customProfession = it }
    )
}
