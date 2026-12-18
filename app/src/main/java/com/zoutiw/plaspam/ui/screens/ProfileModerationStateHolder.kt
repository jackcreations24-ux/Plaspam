package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.net.Uri
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.util.ProfilePhotoManager
import java.io.File
import java.util.UUID
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal fun isAccessibleLocalOrCloudImage(raw: String?): Boolean {
    val clean = raw?.trim().orEmpty()
    if (clean.isBlank()) return false
    if (clean.startsWith("data:image", ignoreCase = true) ||
        clean.startsWith("https://", ignoreCase = true) ||
        clean.startsWith("http://", ignoreCase = true)
    ) {
        return true
    }
    if (clean.startsWith("file://", ignoreCase = true)) {
        val path = runCatching { Uri.parse(clean).path }.getOrNull().orEmpty()
        return path.isNotBlank() && File(path).exists()
    }
    return true
}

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
    coroutineScope: CoroutineScope,
    user: User,
    currentUser: User,
    blockedUsersList: List<BlockedUserRecord>,
    effectiveSettingsManager: SettingsManager,
    firestoreRepository: PlaspamFirestoreRepository?,
    onFollowAuthor: (String, Boolean) -> Unit,
    onCloseBlockSheet: () -> Unit
): ProfileModerationController {
    var revealBlockedPostsTemporarily by remember(user.id) { mutableStateOf(false) }
    var isSubmittingModeration by remember { mutableStateOf(false) }
    var latestSubmittedReport by remember { mutableStateOf<UserModerationReport?>(null) }
    var reportErrorMessage by remember { mutableStateOf<String?>(null) }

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
            onFollowAuthor(target.id, true)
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
            onCloseBlockSheet()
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
                        onFollowAuthor(target.id, true)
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

    return ProfileModerationController(
        isSubmittingModeration = isSubmittingModeration,
        latestSubmittedReport = latestSubmittedReport,
        reportErrorMessage = reportErrorMessage,
        revealBlockedPostsTemporarily = revealBlockedPostsTemporarily,
        onToggleRevealBlockedPosts = { revealBlockedPostsTemporarily = !revealBlockedPostsTemporarily },
        clearReportFeedback = {
            latestSubmittedReport = null
            reportErrorMessage = null
        },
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
    context: Context,
    user: User,
    isOwnProfile: Boolean,
    effectiveSettingsManager: SettingsManager,
    firestoreRepository: PlaspamFirestoreRepository?,
    onUpdateAvatar: (String) -> Unit,
    onUpdateCover: (String) -> Unit
): ResolvedProfileMediaState {
    var remoteVisitedProfile by remember(user.id) {
        mutableStateOf<CloudPublicProfile?>(null)
    }
    LaunchedEffect(user.id, isOwnProfile) {
        if (!isOwnProfile && user.id.isNotBlank() && user.id != "usr_guest") {
            val repo = runCatching {
                PlaspamRealMessagingRepository(context.applicationContext)
            }.getOrNull() ?: return@LaunchedEffect
            val looksLocalId = user.id.startsWith("contact_") ||
                user.id.startsWith("saved_") ||
                user.id.startsWith("local_")
            if (looksLocalId && user.username.isNotBlank()) {
                val resolved = runCatching { repo.resolveUserByUsername(user.username) }.getOrNull()
                if (resolved != null) {
                    remoteVisitedProfile = CloudPublicProfile(
                        id = resolved.id,
                        uid = resolved.id,
                        username = resolved.username,
                        normalizedUsername = resolved.username.lowercase(),
                        displayName = resolved.name,
                        avatarUrl = resolved.avatarUrl,
                        coverUrl = resolved.coverUrl,
                        bio = resolved.bio,
                        isVerified = resolved.isVerified,
                        followersCount = resolved.followersCount.toLong(),
                        followingCount = resolved.followingCount.toLong(),
                        isOnline = resolved.isOnline,
                        lastActiveAt = resolved.lastActiveAtMs
                    )
                }
            } else {
                repo.observePublicProfile(user.id).collect { fetched ->
                    if (fetched != null) {
                        remoteVisitedProfile = fetched
                    }
                }
            }
        } else {
            remoteVisitedProfile = null
        }
    }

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
        val initial = if (isOwnProfile) {
            displayUser.coverUrl.takeIf { isAccessibleLocalOrCloudImage(it) }
                ?: effectiveSettingsManager.getCustomCoverUrl(displayUser.id).takeIf { isAccessibleLocalOrCloudImage(it) }
                ?: ""
        } else {
            displayUser.coverUrl.takeIf { isAccessibleLocalOrCloudImage(it) }.orEmpty()
        }
        mutableStateOf<String?>(initial.ifBlank { null })
    }
    LaunchedEffect(displayUser.id, displayUser.coverUrl, isOwnProfile) {
        if (displayUser.coverUrl.isNotBlank() && isAccessibleLocalOrCloudImage(displayUser.coverUrl)) {
            if (customCoverUri != displayUser.coverUrl) {
                customCoverUri = displayUser.coverUrl
                if (isOwnProfile) {
                    effectiveSettingsManager.setCustomCoverUrl(displayUser.id, displayUser.coverUrl)
                }
            }
        }
        if (isOwnProfile && displayUser.id.isNotBlank() && displayUser.id != "usr_guest") {
            val remoteProfile = runCatching {
                PlaspamRealMessagingRepository(context.applicationContext)
                    .fetchPublicProfile(displayUser.id)
            }.getOrNull()
            if (remoteProfile != null && remoteProfile.coverUrl.isNotBlank() &&
                (customCoverUri.isNullOrBlank() || customCoverUri?.startsWith("file://") == true)
            ) {
                customCoverUri = remoteProfile.coverUrl
                effectiveSettingsManager.setCustomCoverUrl(displayUser.id, remoteProfile.coverUrl)
                onUpdateCover(remoteProfile.coverUrl)
            }
            val localAvatar = displayUser.avatarUrl
            if (localAvatar.startsWith("file://") && isAccessibleLocalOrCloudImage(localAvatar)) {
                val compressedAvatar = withContext(Dispatchers.IO) {
                    ProfilePhotoManager.compressAvatarToDataUri(context, Uri.parse(localAvatar))
                }
                if (!compressedAvatar.isNullOrBlank()) {
                    onUpdateAvatar(compressedAvatar)
                }
            }
            val localCover = customCoverUri.orEmpty()
            if (localCover.startsWith("file://") && isAccessibleLocalOrCloudImage(localCover)) {
                val compressedCover = withContext(Dispatchers.IO) {
                    ProfilePhotoManager.compressCoverToDataUri(context, Uri.parse(localCover))
                }
                if (!compressedCover.isNullOrBlank()) {
                    customCoverUri = compressedCover
                    effectiveSettingsManager.setCustomCoverUrl(displayUser.id, compressedCover)
                    onUpdateCover(compressedCover)
                    runCatching { firestoreRepository?.updateCoverPhotoUrl(compressedCover) }
                }
            }
        }
    }

    var customLocation by rememberSaveable(user.id) {
        mutableStateOf(effectiveSettingsManager.getCustomLocation(user.id).orEmpty())
    }
    var customProfession by rememberSaveable(user.id) {
        mutableStateOf(effectiveSettingsManager.getCustomProfession(user.id).orEmpty())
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
