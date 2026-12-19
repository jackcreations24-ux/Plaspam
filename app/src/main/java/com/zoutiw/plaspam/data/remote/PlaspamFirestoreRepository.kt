package com.zoutiw.plaspam.data.remote

import android.content.Context
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.util.PlaspamImageModelResolver
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class PlaspamFirestoreRepository(private val db: FirebaseFirestore) {

    constructor(context: Context) : this(
        try {
            FirebaseFirestore.getInstance(
                FirebaseApp.getApps(context.applicationContext).firstOrNull()
                    ?: FirebaseApp.initializeApp(context.applicationContext)
                    ?: FirebaseApp.getInstance(),
                try { context.applicationContext.getString(R.string.firestore_database_id) } catch (_: Throwable) { "(default)" }
            )
        } catch (_: Throwable) {
            FirebaseFirestore.getInstance()
        }
    )

    private val auth: FirebaseAuth? get() = runCatching { Firebase.auth }.getOrNull()
    private val contentDelegate = PlaspamFirestoreContentAndModerationDelegate(db, ::requireUserId)

    private fun requireUserId(): String {
        return auth?.currentUser?.uid
            ?: throw IllegalStateException("User must be authenticated before accessing Firestore.")
    }

    private fun sanitizeValidUsername(
        raw: String,
        fallbackUid: String,
        userRole: UserRole = UserRole.USER
    ): Pair<String, String> {
        return when (val result = UsernameValidator.validate(raw, userRole)) {
            is UsernameValidationResult.Valid -> result.username to result.normalizedUsername
            is UsernameValidationResult.Invalid -> {
                val safeSuffix = fallbackUid.filter { it.isLetterOrDigit() }.take(8).ifBlank { "user123" }
                val candidate = "user_${safeSuffix}".take(24)
                candidate to candidate.lowercase()
            }
        }
    }

    suspend fun getUserIdentity(userId: String? = auth?.currentUser?.uid): Result<CloudUserProfile?> = runCatching {
        val targetUid = userId ?: requireUserId()
        val docRef = db.collection("users").document(targetUid)
        try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) null else snapshot.toSafeCloudUserProfile()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    fun observeUserIdentity(userId: String? = auth?.currentUser?.uid): Flow<CloudUserProfile?> = flow {
        val targetUid = userId ?: auth?.currentUser?.uid
        if (targetUid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val docRef = db.collection("users").document(targetUid)
        emitAll(
            docRef.snapshots()
                .map { snapshot -> if (!snapshot.exists()) null else snapshot.toSafeCloudUserProfile() }
                .catch { error ->
                    if (error is Exception) handleFirestoreError(error, OperationType.GET, docRef.path)
                    emit(null)
                }
        )
    }

    suspend fun checkUsernameAvailability(
        rawUsername: String,
        currentUid: String? = auth?.currentUser?.uid,
        userRole: UserRole = UserRole.USER
    ): Result<Boolean> = runCatching {
        val validation = UsernameValidator.validate(rawUsername, userRole)
        if (validation is UsernameValidationResult.Invalid) {
            throw IllegalArgumentException(validation.message)
        }
        val valid = validation as UsernameValidationResult.Valid
        val docRef = db.collection("usernames").document(valid.normalizedUsername)
        try {
            val snap = docRef.get().await()
            if (!snap.exists()) {
                true
            } else {
                val ownerUid = snap.getString("uid")
                currentUid != null && ownerUid == currentUid
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    suspend fun claimUsernameAndSaveIdentity(
        rawUsername: String,
        phoneNumber: String = "",
        phoneVerified: Boolean = false,
        displayName: String = "",
        bio: String = "",
        profilePhoto: String = "",
        onboardingCompleted: Boolean = false,
        privacySettings: UserPrivacySettings? = null,
        coverUrl: String? = null
    ): Result<CloudUserProfile> = runCatching {
        val uid = requireUserId()
        executeClaimUsernameAndSaveIdentity(
            db = db,
            uid = uid,
            rawUsername = rawUsername,
            phoneNumber = phoneNumber,
            phoneVerified = phoneVerified,
            displayName = displayName,
            bio = bio,
            profilePhoto = profilePhoto,
            onboardingCompleted = onboardingCompleted,
            privacySettings = privacySettings,
            coverUrl = coverUrl,
            getUserIdentity = { getUserIdentity(it) },
            syncPhoneDiscoveryIndex = { syncPhoneDiscoveryIndex(it) },
            syncPublicProfileProjection = { syncPublicProfileProjection(it) }
        )
    }

    suspend fun syncPublicProfileProjection(profile: CloudUserProfile) {
        val uid = profile.uid.ifBlank { profile.id }.ifBlank { auth?.currentUser?.uid.orEmpty() }
        if (uid.isBlank() || uid != auth?.currentUser?.uid) return
        val uname = profile.username.trim().removePrefix("@").ifBlank { "user_${uid.take(6)}" }.take(50)
        val publicRef = db.collection("public_profiles").document(uid)
        val existingPublic = runCatching { publicRef.get().await() }.getOrNull()
        val existingFollowers = (existingPublic?.getLong("followersCount") ?: 0L).coerceAtLeast(0L)
        val existingFollowing = (existingPublic?.getLong("followingCount") ?: 0L).coerceAtLeast(0L)
        val existingIsOnline = existingPublic?.getBoolean("isOnline") ?: false
        val existingLastActive = (existingPublic?.getLong("lastActiveAt") ?: 0L).coerceAtLeast(0L)

        val safeAvatar = PlaspamImageModelResolver.sanitizeCloudImageField(
            profile.avatarUrl.ifBlank { profile.profilePhoto }
        )
        val safeCover = PlaspamImageModelResolver.sanitizeCloudImageField(profile.coverUrl)

        val payload = mapOf(
            "uid" to uid,
            "username" to uname,
            "normalizedUsername" to uname.lowercase().take(50),
            "displayName" to profile.displayName.ifBlank { profile.name }.ifBlank { uname }.take(80),
            "avatarUrl" to safeAvatar,
            "coverUrl" to safeCover,
            "bio" to profile.bio.take(500),
            "isVerified" to profile.isVerified,
            "followersCount" to maxOf(profile.followersCount.coerceAtLeast(0L), existingFollowers),
            "followingCount" to maxOf(profile.followingCount.coerceAtLeast(0L), existingFollowing),
            "isOnline" to existingIsOnline,
            "lastActiveAt" to existingLastActive,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        runCatching { publicRef.set(payload).await() }
    }

    suspend fun updateCoverPhotoUrl(coverUrl: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanCover = PlaspamImageModelResolver.sanitizeCloudImageField(coverUrl)
        val userRef = db.collection("users").document(uid)
        val existing = getUserIdentity(uid).getOrNull()
        if (existing != null) {
            userRef.update(mapOf("coverUrl" to cleanCover, "updatedAt" to FieldValue.serverTimestamp())).await()
            syncPublicProfileProjection(existing.copy(coverUrl = cleanCover))
        }
    }

    suspend fun completeProfileSetup(
        displayName: String,
        bio: String,
        profilePhoto: String,
        privacySettings: UserPrivacySettings = UserPrivacySettings()
    ): Result<CloudUserProfile> = runCatching {
        val uid = requireUserId()
        val existing = getUserIdentity(uid).getOrThrow()
            ?: throw IllegalStateException("User identity must be initialized with a username before completing profile.")
        claimUsernameAndSaveIdentity(
            rawUsername = existing.username,
            phoneNumber = existing.phoneNumber,
            phoneVerified = existing.phoneVerified,
            displayName = displayName.trim().ifBlank { existing.displayName },
            bio = bio.trim(),
            profilePhoto = profilePhoto.trim(),
            onboardingCompleted = true,
            privacySettings = privacySettings
        ).getOrThrow()
    }

    suspend fun updatePrivacySettings(
        discoverableByPhone: Boolean,
        showPhoneNumber: Boolean
    ): Result<UserPrivacySettings> = runCatching {
        val uid = requireUserId()
        val existingPrivacy = getUserIdentity(uid).getOrNull()?.parsedPrivacy ?: UserPrivacySettings()
        val newSettings = existingPrivacy.copy(
            discoverableByPhone = discoverableByPhone,
            showPhoneNumber = showPhoneNumber,
            phoneVisibility = if (showPhoneNumber) {
                if (existingPrivacy.phoneVisibility == ProfileVisibilityAudience.ONLY_ME) {
                    ProfileVisibilityAudience.EVERYONE
                } else {
                    existingPrivacy.phoneVisibility
                }
            } else {
                ProfileVisibilityAudience.ONLY_ME
            }
        )
        updatePrivacySettings(newSettings).getOrThrow()
    }

    suspend fun updatePrivacySettings(newSettings: UserPrivacySettings): Result<UserPrivacySettings> = runCatching {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        try {
            userRef.update(
                mapOf("privacySettings" to newSettings.toMap(), "updatedAt" to FieldValue.serverTimestamp())
            ).await()
            getUserIdentity(uid).getOrNull()?.let { syncPhoneDiscoveryIndex(it) }
            newSettings
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            throw e
        }
    }

    suspend fun updateVerifiedPhoneNumber(newPhoneE164: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        if (!PhoneNumberValidator.isValidE164(newPhoneE164)) {
            throw IllegalArgumentException("Fòma nimewo telefòn lan pa valab (E.164 obligatwa).")
        }
        val oldPhone = getUserIdentity(uid).getOrNull()?.phoneNumber.orEmpty()
        val userRef = db.collection("users").document(uid)
        try {
            if (oldPhone.isNotBlank() && oldPhone != newPhoneE164 && PhoneNumberValidator.isValidE164(oldPhone)) {
                val oldHash = PhoneNumberValidator.sha256Hex(oldPhone)
                runCatching { db.collection("phone_hashes").document(oldHash).delete().await() }
            }
            userRef.update(
                mapOf(
                    "phoneNumber" to newPhoneE164.trim(),
                    "phoneVerified" to true,
                    "updatedAt" to FieldValue.serverTimestamp(),
                    "lastLoginAt" to FieldValue.serverTimestamp()
                )
            ).await()
            getUserIdentity(uid).getOrNull()?.let { syncPhoneDiscoveryIndex(it) }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, userRef.path)
            throw e
        }
    }

    private suspend fun syncPhoneDiscoveryIndex(profile: CloudUserProfile) {
        val phone = profile.phoneNumber.trim()
        if (!PhoneNumberValidator.isValidE164(phone)) return
        val phoneHash = PhoneNumberValidator.sha256Hex(phone)
        val hashRef = db.collection("phone_hashes").document(phoneHash)

        if (profile.parsedPrivacy.discoverableByPhone && profile.parsedStatus == AccountStatus.ACTIVE) {
            val payload = mapOf(
                "uid" to profile.uid.ifBlank { profile.id },
                "phoneHash" to phoneHash,
                "username" to profile.username,
                "displayName" to profile.displayName.ifBlank { profile.name },
                "profilePhoto" to profile.profilePhoto.ifBlank { profile.avatarUrl },
                "isVerified" to profile.isVerified,
                "discoverableByPhone" to true,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            runCatching { hashRef.set(payload).await() }
        } else {
            runCatching { hashRef.delete().await() }
        }
    }

    suspend fun deleteAccountData(): Result<Unit> = runCatching {
        val uid = requireUserId()
        val existing = getUserIdentity(uid).getOrNull()
        val userRef = db.collection("users").document(uid)
        try {
            if (existing != null) {
                if (existing.normalizedUsername.isNotBlank()) {
                    runCatching { db.collection("usernames").document(existing.normalizedUsername).delete().await() }
                }
                if (PhoneNumberValidator.isValidE164(existing.phoneNumber)) {
                    val hash = PhoneNumberValidator.sha256Hex(existing.phoneNumber)
                    runCatching { db.collection("phone_hashes").document(hash).delete().await() }
                }
            }
            userRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, userRef.path)
            throw e
        }
    }

    suspend fun upsertUserProfile(
        username: String,
        name: String,
        bio: String = "",
        avatarUrl: String = "",
        followersCount: Long = 0L,
        followingCount: Long = 0L,
        phoneNumber: String = "",
        phoneVerified: Boolean = false,
        onboardingCompleted: Boolean = true,
        privacySettings: UserPrivacySettings = UserPrivacySettings()
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val (validUsername, _) = sanitizeValidUsername(username, uid)
        claimUsernameAndSaveIdentity(
            rawUsername = validUsername,
            phoneNumber = phoneNumber,
            phoneVerified = phoneVerified,
            displayName = name.take(80).ifBlank { "Plaspam Creator" },
            bio = bio.take(500),
            profilePhoto = PlaspamImageModelResolver.sanitizeCloudImageField(avatarUrl),
            onboardingCompleted = onboardingCompleted,
            privacySettings = privacySettings
        ).getOrThrow()
        uid
    }

    suspend fun createCloudPost(
        title: String,
        content: String,
        postType: String = "TEXT",
        mediaUrl: String = "",
        priceUsd: Double = 0.0
    ): Result<String> = contentDelegate.createCloudPost(title, content, postType, mediaUrl, priceUsd)

    suspend fun getUserPosts(): Result<List<CloudPostItem>> = contentDelegate.getUserPosts()

    suspend fun getPostById(ownerUserId: String, postId: String): Result<CloudPostItem?> =
        contentDelegate.getPostById(ownerUserId, postId)

    fun observeUserPosts(userId: String? = auth?.currentUser?.uid): Flow<List<CloudPostItem>> =
        contentDelegate.observeUserPosts(userId)

    suspend fun createCloudStatus(
        title: String,
        content: String,
        mediaType: String = "TEXT",
        categoryBadge: String = "Ide Itil"
    ): Result<String> = contentDelegate.createCloudStatus(title, content, mediaType, categoryBadge)

    fun observeUserStatuses(userId: String? = auth?.currentUser?.uid): Flow<List<CloudStatusItem>> =
        contentDelegate.observeUserStatuses(userId)

    suspend fun blockUser(
        blockedUid: String,
        blockedUsername: String,
        blockedDisplayName: String = "",
        blockedAvatarUrl: String = "",
        reason: String = "Bloke pa itilizatè"
    ): Result<CloudBlockedUser> =
        contentDelegate.blockUser(blockedUid, blockedUsername, blockedDisplayName, blockedAvatarUrl, reason)

    suspend fun unblockUser(blockedUid: String): Result<Unit> = contentDelegate.unblockUser(blockedUid)

    suspend fun isUserBlocked(blockedUid: String): Result<Boolean> = contentDelegate.isUserBlocked(blockedUid)

    suspend fun getBlockedUsers(): Result<List<CloudBlockedUser>> = contentDelegate.getBlockedUsers()

    fun observeBlockedUsers(userId: String? = auth?.currentUser?.uid): Flow<List<CloudBlockedUser>> =
        contentDelegate.observeBlockedUsers(userId)

    suspend fun reportUser(
        reportedUid: String,
        reportedUsername: String,
        reportedDisplayName: String = "",
        reason: UserReportReason,
        details: String = "",
        alsoBlock: Boolean = false
    ): Result<CloudUserReport> =
        contentDelegate.reportUser(reportedUid, reportedUsername, reportedDisplayName, reason, details, alsoBlock)

    suspend fun getMySubmittedReports(): Result<List<CloudUserReport>> = contentDelegate.getMySubmittedReports()
}
