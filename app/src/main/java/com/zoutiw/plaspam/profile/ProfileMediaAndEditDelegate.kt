package com.zoutiw.plaspam.profile

import android.content.Context
import android.net.Uri
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.domain.usecase.CheckUsernameAvailabilityUseCase
import com.zoutiw.plaspam.domain.usecase.UpdateUserProfileUseCase
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.util.ProfilePhotoManager
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.withContext

internal fun isAccessibleProfileImageUri(raw: String?): Boolean {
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

/**
 * Isolates Profile persistence, media compression, cloud profile resolution,
 * and username availability/update use-cases from Compose UI files.
 */
class ProfileMediaAndEditDelegate(private val appContext: Context) {

    private val messagingRepo: PlaspamRealMessagingRepository? by lazy {
        runCatching { PlaspamRealMessagingRepository(appContext) }.getOrNull()
    }

    fun observeVisitedPublicProfile(user: User, isOwnProfile: Boolean): Flow<CloudPublicProfile?> = flow {
        if (isOwnProfile || user.id.isBlank() || user.id == "usr_guest") {
            emit(null)
            return@flow
        }
        val repo = messagingRepo ?: run {
            emit(null)
            return@flow
        }
        val looksLocalId = user.id.startsWith("contact_") ||
            user.id.startsWith("saved_") ||
            user.id.startsWith("local_")
        if (looksLocalId && user.username.isNotBlank()) {
            val resolved = runCatching { repo.resolveUserByUsername(user.username) }.getOrNull()
            if (resolved != null) {
                emit(
                    CloudPublicProfile(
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
                )
            }
        } else {
            repo.observePublicProfile(user.id).collect { fetched ->
                if (fetched != null) emit(fetched)
            }
        }
    }

    suspend fun fetchOwnPublicCoverUrl(userId: String): String? {
        if (userId.isBlank() || userId == "usr_guest") return null
        return runCatching {
            messagingRepo?.fetchPublicProfile(userId)?.coverUrl?.takeIf { it.isNotBlank() }
        }.getOrNull()
    }

    suspend fun compressAvatarToDataUri(rawUri: String): String {
        val resolvedRaw = ProfilePhotoManager.resolveDisplayAvatar(rawUri)
        return if (resolvedRaw.startsWith("file://") || resolvedRaw.startsWith("content://")) {
            withContext(Dispatchers.IO) {
                ProfilePhotoManager.compressAvatarToDataUri(appContext, Uri.parse(resolvedRaw))
            } ?: resolvedRaw
        } else {
            resolvedRaw
        }
    }

    suspend fun compressCoverToDataUri(rawUri: String): String {
        return if (rawUri.startsWith("file://") || rawUri.startsWith("content://")) {
            withContext(Dispatchers.IO) {
                ProfilePhotoManager.compressCoverToDataUri(appContext, Uri.parse(rawUri))
            } ?: rawUri
        } else {
            rawUri
        }
    }

    fun persistPickedCoverUri(userId: String, sourceUri: Uri): Uri {
        val persisted = ProfilePhotoManager.persistPickedUriToInternalStorage(
            context = appContext,
            sourceUri = sourceUri,
            uid = "${userId}_cover"
        )
        return Uri.parse(persisted)
    }

    fun loadInitialCover(
        displayUser: User,
        isOwnProfile: Boolean,
        settingsManager: SettingsManager
    ): String? {
        val candidate = if (isOwnProfile) {
            displayUser.coverUrl.takeIf { isAccessibleProfileImageUri(it) }
                ?: settingsManager.getCustomCoverUrl(displayUser.id).takeIf { isAccessibleProfileImageUri(it) }
                ?: ""
        } else {
            displayUser.coverUrl.takeIf { isAccessibleProfileImageUri(it) }.orEmpty()
        }
        return candidate.ifBlank { null }
    }

    fun saveCustomCover(settingsManager: SettingsManager, userId: String, coverUrl: String) {
        settingsManager.setCustomCoverUrl(userId, coverUrl)
    }

    fun loadCustomLocation(settingsManager: SettingsManager, userId: String): String =
        settingsManager.getCustomLocation(userId).orEmpty()

    fun saveCustomLocation(settingsManager: SettingsManager, userId: String, location: String) {
        settingsManager.setCustomLocation(userId, location)
    }

    fun loadCustomProfession(settingsManager: SettingsManager, userId: String): String =
        settingsManager.getCustomProfession(userId).orEmpty()

    fun saveCustomProfession(settingsManager: SettingsManager, userId: String, profession: String) {
        settingsManager.setCustomProfession(userId, profession)
    }

    fun readUsernameRateLimit(userId: String): Pair<Long, Int> {
        val prefs = appContext.getSharedPreferences("plaspam_username_limit_$userId", Context.MODE_PRIVATE)
        return prefs.getLong("lastUsernameChangeMs", 0L) to prefs.getInt("usernameChangeCountMonth", 0)
    }

    fun recordUsernameChange(userId: String, newCount: Int): Pair<Long, Int> {
        val prefs = appContext.getSharedPreferences("plaspam_username_limit_$userId", Context.MODE_PRIVATE)
        val clampedCount = newCount.coerceAtMost(CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH)
        val nowMs = System.currentTimeMillis()
        prefs.edit()
            .putLong("lastUsernameChangeMs", nowMs)
            .putInt("usernameChangeCountMonth", clampedCount)
            .apply()
        return nowMs to clampedCount
    }

    suspend fun checkUsernameAvailability(
        firestoreRepository: PlaspamFirestoreRepository?,
        rawUsername: String,
        currentProfile: CloudUserProfile?,
        currentUid: String,
        fallbackRole: UserRole
    ): UsernameAvailabilityStatus? {
        val repo = firestoreRepository ?: return null
        return CheckUsernameAvailabilityUseCase(repo)(
            rawUsername = rawUsername,
            currentProfile = currentProfile,
            currentUid = currentUid,
            fallbackRole = fallbackRole
        )
    }

    suspend fun updateUserProfile(
        firestoreRepository: PlaspamFirestoreRepository?,
        displayName: String,
        rawUsername: String,
        bio: String,
        profilePhoto: String
    ): Result<CloudUserProfile>? {
        val repo = firestoreRepository ?: return null
        val checkUseCase = CheckUsernameAvailabilityUseCase(repo)
        return UpdateUserProfileUseCase(repo, checkUseCase)(
            displayName = displayName,
            rawUsername = rawUsername,
            bio = bio,
            profilePhoto = profilePhoto
        )
    }
}
