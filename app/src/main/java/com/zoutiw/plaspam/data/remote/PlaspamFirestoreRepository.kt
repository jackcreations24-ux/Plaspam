package com.zoutiw.plaspam.data.remote

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.provider.ContactsContract
import androidx.core.content.ContextCompat
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.Timestamp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.DiscoveredContact
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUserProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val userId: String = "",
    val phoneNumber: String = "",
    val phoneVerified: Boolean = false,
    val username: String = "",
    val normalizedUsername: String = "",
    val displayName: String = "",
    val name: String = "",
    val profilePhoto: String = "",
    val avatarUrl: String = "",
    val bio: String = "",
    val accountStatus: String = "active",
    val role: String = "user",
    val isVerified: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val privacySettings: Map<String, Any> = mapOf(
        "discoverableByPhone" to true,
        "showPhoneNumber" to false,
        "showEmail" to false,
        "emailVisibility" to "ONLY_ME",
        "phoneVisibility" to "ONLY_ME",
        "showActivityStatus" to true,
        "activityStatusVisibility" to "EVERYONE",
        "showLastSeen" to true,
        "showBioAndDetails" to true
    ),
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    @ServerTimestamp val lastUsernameChange: Timestamp? = null,
    val usernameChangeCountMonth: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null,
    @ServerTimestamp val lastLoginAt: Timestamp? = null
) {
    val parsedStatus: AccountStatus get() = AccountStatus.fromWire(accountStatus)
    val parsedRole: UserRole get() = UserRole.fromWire(role)
    val parsedPrivacy: UserPrivacySettings get() = UserPrivacySettings.fromMap(privacySettings)

    fun effectiveUsernameChangesInCurrentWindow(nowMs: Long = System.currentTimeMillis()): Int {
        val lastChangeDate = lastUsernameChange?.toDate() ?: return 0
        val elapsedMs = nowMs - lastChangeDate.time
        return if (elapsedMs >= USERNAME_CHANGE_WINDOW_MS) {
            0
        } else {
            usernameChangeCountMonth.toInt().coerceAtLeast(0)
        }
    }

    fun remainingUsernameChangesThisMonth(nowMs: Long = System.currentTimeMillis()): Int {
        if (parsedRole == UserRole.SUPER_ADMIN) return MAX_USERNAME_CHANGES_PER_MONTH
        return (MAX_USERNAME_CHANGES_PER_MONTH - effectiveUsernameChangesInCurrentWindow(nowMs)).coerceAtLeast(0)
    }

    fun canChangeUsername(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (parsedRole == UserRole.SUPER_ADMIN) return true
        return remainingUsernameChangesThisMonth(nowMs) > 0
    }

    fun daysUntilNextUsernameChangeWindow(nowMs: Long = System.currentTimeMillis()): Int {
        val lastChangeDate = lastUsernameChange?.toDate() ?: return 0
        val remainingMs = (USERNAME_CHANGE_WINDOW_MS - (nowMs - lastChangeDate.time)).coerceAtLeast(0L)
        val dayMs = 24L * 60L * 60L * 1000L
        return ((remainingMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
    }

    companion object {
        const val MAX_USERNAME_CHANGES_PER_MONTH = 2
        const val USERNAME_CHANGE_WINDOW_MS = 30L * 24L * 60L * 60L * 1000L
    }
}

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUsernameReservation(
    @DocumentId val id: String = "",
    val uid: String = "",
    val username: String = "",
    val normalizedUsername: String = "",
    val displayName: String = "",
    val profilePhoto: String = "",
    val isVerified: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPhoneHashEntry(
    @DocumentId val id: String = "",
    val uid: String = "",
    val phoneHash: String = "",
    val username: String = "",
    val displayName: String = "",
    val profilePhoto: String = "",
    val isVerified: Boolean = false,
    val discoverableByPhone: Boolean = true,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPostItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val mediaUrl: String = "",
    val postType: String = "TEXT",
    val priceUsd: Double = 0.0,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudStatusItem(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val content: String = "",
    val mediaType: String = "TEXT",
    val categoryBadge: String = "Ide Itil",
    val viewsCount: Long = 0L,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudBlockedUser(
    @DocumentId val id: String = "",
    val blockerUid: String = "",
    val blockedUid: String = "",
    val blockedUsername: String = "",
    val blockedDisplayName: String = "",
    val blockedAvatarUrl: String = "",
    val reason: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudUserReport(
    @DocumentId val id: String = "",
    val reportId: String = "",
    val reporterUid: String = "",
    val reportedUid: String = "",
    val reportedUsername: String = "",
    val reportedDisplayName: String = "",
    val reason: String = "spam",
    val details: String = "",
    val alsoBlocked: Boolean = false,
    val status: String = "pending",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    val parsedReason: UserReportReason get() = UserReportReason.fromWire(reason)
}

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

    private val auth get() = Firebase.auth

    private fun requireUserId(): String {
        return auth.currentUser?.uid
            ?: throw IllegalStateException("User must be authenticated before accessing Firestore.")
    }

    private fun sanitizeValidUsername(raw: String, fallbackUid: String, userRole: UserRole = UserRole.USER): Pair<String, String> {
        return when (val result = UsernameValidator.validate(raw, userRole)) {
            is UsernameValidationResult.Valid -> result.username to result.normalizedUsername
            is UsernameValidationResult.Invalid -> {
                val safeSuffix = fallbackUid.filter { it.isLetterOrDigit() }.take(8).ifBlank { "user123" }
                val candidate = "user_${safeSuffix}".take(24)
                candidate to candidate.lowercase()
            }
        }
    }

    suspend fun getUserIdentity(userId: String? = auth.currentUser?.uid): Result<CloudUserProfile?> = runCatching {
        val targetUid = userId ?: requireUserId()
        val docRef = db.collection("users").document(targetUid)
        try {
            val snapshot = docRef.get().await()
            if (!snapshot.exists()) {
                null
            } else {
                snapshot.toSafeCloudUserProfile()
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    fun observeUserIdentity(userId: String? = auth.currentUser?.uid): Flow<CloudUserProfile?> = flow {
        val targetUid = userId ?: auth.currentUser?.uid
        if (targetUid.isNullOrBlank()) {
            emit(null)
            return@flow
        }
        val docRef = db.collection("users").document(targetUid)
        emitAll(
            docRef.snapshots()
                .map { snapshot ->
                    if (!snapshot.exists()) {
                        null
                    } else {
                        snapshot.toSafeCloudUserProfile()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.GET, docRef.path)
                    }
                    emit(null)
                }
        )
    }

    suspend fun checkUsernameAvailability(
        rawUsername: String,
        currentUid: String? = auth.currentUser?.uid,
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

    /**
     * Atomically reserves a unique username in `usernames/{normalizedUsername}` and creates/updates
     * the authoritative user identity in `users/{uid}` inside a single Firestore transaction.
     * Enforces:
     * - Brand & deceptive prefix/suffix protection (only super_admin can claim protected handles)
     * - 2-changes-per-month rate limit tracked via `lastUsernameChange` and `usernameChangeCountMonth`
     * - Preservation of server-controlled fields (role, accountStatus, isVerified)
     */
    suspend fun claimUsernameAndSaveIdentity(
        rawUsername: String,
        phoneNumber: String = "",
        phoneVerified: Boolean = false,
        displayName: String = "",
        bio: String = "",
        profilePhoto: String = "",
        onboardingCompleted: Boolean = false,
        privacySettings: UserPrivacySettings? = null
    ): Result<CloudUserProfile> = runCatching {
        val uid = requireUserId()
        val cleanedRaw = rawUsername.trim().removePrefix("@")
        val targetNormalized = UsernameValidator.normalize(rawUsername)
        if (cleanedRaw.isEmpty()) {
            throw IllegalArgumentException("Non itilizatè a obligatwa.")
        }
        val normalizedPhone = phoneNumber.trim().takeIf { PhoneNumberValidator.isValidE164(it) }.orEmpty()

        val userRef = db.collection("users").document(uid)
        val usernameRef = db.collection("usernames").document(targetNormalized)

        try {
            db.runTransaction { transaction ->
                val usernameSnap = transaction.get(usernameRef)
                val userSnap = transaction.get(userRef)

                val existingProfile = if (userSnap.exists()) {
                    userSnap.toSafeCloudUserProfile()
                } else {
                    null
                }

                val effectiveRole = existingProfile?.parsedRole ?: UserRole.USER
                val validation = UsernameValidator.validate(rawUsername, effectiveRole)
                if (validation is UsernameValidationResult.Invalid) {
                    throw IllegalArgumentException(validation.message)
                }
                val valid = validation as UsernameValidationResult.Valid

                if (usernameSnap.exists()) {
                    val existingOwner = usernameSnap.getString("uid")
                    if (existingOwner != uid) {
                        throw IllegalStateException("Non itilizatè '@${valid.username}' deja pran pa yon lòt kont.")
                    }
                }

                val nowMs = System.currentTimeMillis()
                val previousNormalized = existingProfile?.normalizedUsername.orEmpty()
                val isChangingUsername = previousNormalized.isNotBlank() && previousNormalized != valid.normalizedUsername

                var newUsernameChangeCountMonth = existingProfile?.usernameChangeCountMonth ?: 0L
                if (isChangingUsername && existingProfile != null) {
                    if (!existingProfile.canChangeUsername(nowMs)) {
                        val daysLeft = existingProfile.daysUntilNextUsernameChangeWindow(nowMs)
                        throw IllegalStateException(
                            "Ou kapab chanje non itilizatè (@username) ou sèlman 2 fwa pa mwa. Tanpri tann $daysLeft jou anvan ou chanje l ankò."
                        )
                    }
                    newUsernameChangeCountMonth = (existingProfile.effectiveUsernameChangesInCurrentWindow(nowMs) + 1)
                        .coerceAtMost(CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH)
                        .toLong()
                    val oldUsernameRef = db.collection("usernames").document(previousNormalized)
                    transaction.delete(oldUsernameRef)
                }

                val resolvedDisplayName = displayName.trim()
                    .ifBlank { existingProfile?.displayName.orEmpty() }
                    .ifBlank { valid.username }
                    .take(80)
                val resolvedPhoto = profilePhoto.trim()
                    .ifBlank { existingProfile?.profilePhoto.orEmpty() }
                    .take(1000)
                val resolvedBio = bio.trim()
                    .ifBlank { existingProfile?.bio.orEmpty() }
                    .take(500)
                val resolvedPhone = normalizedPhone.ifBlank { existingProfile?.phoneNumber.orEmpty() }
                val resolvedPhoneVerified = phoneVerified || (existingProfile?.phoneVerified == true && resolvedPhone.isNotBlank())
                val resolvedPrivacy = privacySettings ?: existingProfile?.parsedPrivacy ?: UserPrivacySettings()
                val resolvedOnboarding = onboardingCompleted || (existingProfile?.onboardingCompleted == true)
                val resolvedRole = existingProfile?.role?.ifBlank { "user" } ?: "user"
                val resolvedStatus = existingProfile?.accountStatus?.ifBlank { "active" } ?: "active"
                val resolvedVerified = existingProfile?.isVerified ?: false
                val resolvedFollowers = existingProfile?.followersCount ?: 0L
                val resolvedFollowing = existingProfile?.followingCount ?: 0L

                if (usernameSnap.exists()) {
                    transaction.update(
                        usernameRef,
                        mapOf(
                            "username" to valid.username,
                            "displayName" to resolvedDisplayName,
                            "profilePhoto" to resolvedPhoto,
                            "isVerified" to resolvedVerified,
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                } else {
                    val usernamePayload = mapOf(
                        "uid" to uid,
                        "username" to valid.username,
                        "normalizedUsername" to valid.normalizedUsername,
                        "displayName" to resolvedDisplayName,
                        "profilePhoto" to resolvedPhoto,
                        "isVerified" to resolvedVerified,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                    transaction.set(usernameRef, usernamePayload)
                }

                if (userSnap.exists()) {
                    val updatePayload = mutableMapOf<String, Any>(
                        "phoneNumber" to resolvedPhone,
                        "phoneVerified" to resolvedPhoneVerified,
                        "username" to valid.username,
                        "normalizedUsername" to valid.normalizedUsername,
                        "displayName" to resolvedDisplayName,
                        "name" to resolvedDisplayName,
                        "profilePhoto" to resolvedPhoto,
                        "avatarUrl" to resolvedPhoto,
                        "bio" to resolvedBio,
                        "onboardingCompleted" to resolvedOnboarding,
                        "privacySettings" to resolvedPrivacy.toMap(),
                        "followersCount" to resolvedFollowers,
                        "followingCount" to resolvedFollowing,
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "lastLoginAt" to FieldValue.serverTimestamp()
                    )
                    if (isChangingUsername) {
                        updatePayload["lastUsernameChange"] = FieldValue.serverTimestamp()
                        updatePayload["usernameChangeCountMonth"] = newUsernameChangeCountMonth
                    }
                    transaction.update(userRef, updatePayload)
                } else {
                    val userPayload = mapOf(
                        "uid" to uid,
                        "userId" to uid,
                        "phoneNumber" to resolvedPhone,
                        "phoneVerified" to resolvedPhoneVerified,
                        "username" to valid.username,
                        "normalizedUsername" to valid.normalizedUsername,
                        "displayName" to resolvedDisplayName,
                        "name" to resolvedDisplayName,
                        "profilePhoto" to resolvedPhoto,
                        "avatarUrl" to resolvedPhoto,
                        "bio" to resolvedBio,
                        "accountStatus" to resolvedStatus,
                        "role" to resolvedRole,
                        "isVerified" to resolvedVerified,
                        "onboardingCompleted" to resolvedOnboarding,
                        "privacySettings" to resolvedPrivacy.toMap(),
                        "followersCount" to resolvedFollowers,
                        "followingCount" to resolvedFollowing,
                        "usernameChangeCountMonth" to 0L,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp(),
                        "lastLoginAt" to FieldValue.serverTimestamp()
                    )
                    transaction.set(userRef, userPayload)
                }
            }.await()

            // Sync phone hash index if phone is verified & valid E.164
            val updatedIdentity = getUserIdentity(uid).getOrNull()
                ?: CloudUserProfile(
                    id = uid,
                    uid = uid,
                    userId = uid,
                    phoneNumber = normalizedPhone,
                    phoneVerified = phoneVerified,
                    username = cleanedRaw,
                    normalizedUsername = targetNormalized,
                    displayName = displayName.ifBlank { cleanedRaw },
                    name = displayName.ifBlank { cleanedRaw },
                    profilePhoto = profilePhoto,
                    avatarUrl = profilePhoto,
                    bio = bio,
                    onboardingCompleted = onboardingCompleted
                )

            syncPhoneDiscoveryIndex(updatedIdentity)
            updatedIdentity
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, userRef.path)
            throw e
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
                if (existingPrivacy.phoneVisibility == com.zoutiw.plaspam.data.model.ProfileVisibilityAudience.ONLY_ME) {
                    com.zoutiw.plaspam.data.model.ProfileVisibilityAudience.EVERYONE
                } else {
                    existingPrivacy.phoneVisibility
                }
            } else {
                com.zoutiw.plaspam.data.model.ProfileVisibilityAudience.ONLY_ME
            }
        )
        updatePrivacySettings(newSettings).getOrThrow()
    }

    suspend fun updatePrivacySettings(
        newSettings: UserPrivacySettings
    ): Result<UserPrivacySettings> = runCatching {
        val uid = requireUserId()
        val userRef = db.collection("users").document(uid)
        try {
            userRef.update(
                mapOf(
                    "privacySettings" to newSettings.toMap(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
            val updated = getUserIdentity(uid).getOrNull()
            if (updated != null) {
                syncPhoneDiscoveryIndex(updated)
            }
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
        val existing = getUserIdentity(uid).getOrNull()
        val oldPhone = existing?.phoneNumber.orEmpty()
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

            val updated = getUserIdentity(uid).getOrNull()
            if (updated != null) {
                syncPhoneDiscoveryIndex(updated)
            }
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

    /**
     * Privacy-preserving Contact Discovery:
     * Reads device contacts only when READ_CONTACTS permission is granted, normalizes numbers to E.164,
     * hashes them with SHA-256 locally, and queries only opted-in discoverable accounts.
     */
    suspend fun discoverContactsFromDevice(
        context: Context,
        defaultDialCode: String = "+509"
    ): Result<List<DiscoveredContact>> = runCatching {
        val hasPermission = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.READ_CONTACTS
        ) == PackageManager.PERMISSION_GRANTED

        if (!hasPermission) {
            throw SecurityException("READ_CONTACTS permission is required for Contact Discovery.")
        }

        val contactPhoneMap = withContext(Dispatchers.IO) {
            val map = linkedMapOf<String, String>() // e164Phone -> contactDisplayName
            val resolver = context.contentResolver
            val projection = arrayOf(
                ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME,
                ContactsContract.CommonDataKinds.Phone.NUMBER
            )
            resolver.query(
                ContactsContract.CommonDataKinds.Phone.CONTENT_URI,
                projection,
                null,
                null,
                "${ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME} ASC"
            )?.use { cursor ->
                val nameIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.DISPLAY_NAME)
                val numIdx = cursor.getColumnIndex(ContactsContract.CommonDataKinds.Phone.NUMBER)
                while (cursor.moveToNext() && map.size < 200) {
                    val contactName = if (nameIdx >= 0) cursor.getString(nameIdx).orEmpty() else ""
                    val rawNumber = if (numIdx >= 0) cursor.getString(numIdx).orEmpty() else ""
                    val e164 = PhoneNumberValidator.normalizeContactPhoneToE164(rawNumber, defaultDialCode)
                    if (e164 != null && !map.containsKey(e164)) {
                        map[e164] = contactName.ifBlank { e164 }
                    }
                }
            }
            map
        }

        matchContactsByPhoneNumbers(contactPhoneMap).getOrThrow()
    }

    suspend fun matchContactsByPhoneNumbers(
        e164ToContactName: Map<String, String>
    ): Result<List<DiscoveredContact>> = runCatching {
        val currentUid = requireUserId()
        if (e164ToContactName.isEmpty()) return@runCatching emptyList()

        val hashToContactName = e164ToContactName.entries.associate { (e164, name) ->
            PhoneNumberValidator.sha256Hex(e164) to name
        }

        val discovered = mutableListOf<DiscoveredContact>()
        val allHashes = hashToContactName.keys.take(200)

        for (chunk in allHashes.chunked(10)) {
            val snap = db.collection("phone_hashes")
                .whereIn(FieldPath.documentId(), chunk)
                .get()
                .await()

            for (doc in snap.documents) {
                val entry = doc.toObject(CloudPhoneHashEntry::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                if (entry != null && entry.discoverableByPhone && entry.uid != currentUid) {
                    val contactName = hashToContactName[doc.id] ?: entry.displayName
                    discovered.add(
                        DiscoveredContact(
                            uid = entry.uid,
                            contactNameInPhone = contactName,
                            username = entry.username,
                            displayName = entry.displayName,
                            profilePhoto = entry.profilePhoto,
                            isVerified = entry.isVerified
                        )
                    )
                }
            }
        }
        discovered
    }

    suspend fun deleteAccountData(): Result<Unit> = runCatching {
        val uid = requireUserId()
        val existing = getUserIdentity(uid).getOrNull()
        val userRef = db.collection("users").document(uid)
        try {
            if (existing != null) {
                if (existing.normalizedUsername.isNotBlank()) {
                    runCatching {
                        db.collection("usernames").document(existing.normalizedUsername).delete().await()
                    }
                }
                if (PhoneNumberValidator.isValidE164(existing.phoneNumber)) {
                    val hash = PhoneNumberValidator.sha256Hex(existing.phoneNumber)
                    runCatching {
                        db.collection("phone_hashes").document(hash).delete().await()
                    }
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

    /**
     * Backward-compatible profile upsert that ensures full compliance with `users/{uid}` security rules.
     */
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
            profilePhoto = avatarUrl.take(1000),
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
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("users").document(uid).collection("posts").document(postId)
        val payload = mapOf(
            "userId" to uid,
            "title" to title.take(200).ifBlank { "Plaspam Post" },
            "content" to content.take(4000).ifBlank { "Kontni Plaspam" },
            "mediaUrl" to mediaUrl.take(1500),
            "postType" to postType,
            "priceUsd" to priceUsd.coerceAtLeast(0.0),
            "likesCount" to 0L,
            "commentsCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            postId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun getUserPosts(): Result<List<CloudPostItem>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("posts")
        try {
            val snapshot = colRef.get().await()
            snapshot.toObjects(CloudPostItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }

    suspend fun getPostById(ownerUserId: String, postId: String): Result<CloudPostItem?> = runCatching {
        val docRef = db.collection("users").document(ownerUserId).collection("posts").document(postId)
        try {
            val snapshot = docRef.get().await()
            snapshot.toObject(CloudPostItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    fun observeUserPosts(userId: String? = auth.currentUser?.uid): Flow<List<CloudPostItem>> = flow {
        val targetUid = userId ?: "unauthenticated_user"
        val colRef = db.collection("users").document(targetUid).collection("posts")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudPostItem::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun createCloudStatus(
        title: String,
        content: String,
        mediaType: String = "TEXT",
        categoryBadge: String = "Ide Itil"
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val statusId = "stat_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("users").document(uid).collection("statuses").document(statusId)
        val payload = mapOf(
            "userId" to uid,
            "title" to title.take(200),
            "content" to content.take(2000).ifBlank { "Estati Plaspam" },
            "mediaType" to mediaType,
            "categoryBadge" to categoryBadge.take(80).ifBlank { "Ide Itil" },
            "viewsCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            statusId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    fun observeUserStatuses(userId: String? = auth.currentUser?.uid): Flow<List<CloudStatusItem>> = flow {
        val targetUid = userId ?: "unauthenticated_user"
        val colRef = db.collection("users").document(targetUid).collection("statuses")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudStatusItem::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    /**
     * Blocks a target user by writing a validated block record under `users/{uid}/blocked_users/{blockedUid}`.
     * Prevents self-blocking.
     */
    suspend fun blockUser(
        blockedUid: String,
        blockedUsername: String,
        blockedDisplayName: String = "",
        blockedAvatarUrl: String = "",
        reason: String = "Bloke pa itilizatè"
    ): Result<CloudBlockedUser> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank()) {
            throw IllegalArgumentException("ID itilizatè pou bloke a obligatwa.")
        }
        if (cleanTargetUid == uid) {
            throw IllegalArgumentException("Ou pa kapab bloke pwòp kont ou.")
        }
        val cleanUsername = blockedUsername.trim().removePrefix("@").ifBlank { "itilizate" }.take(80)
        val cleanDisplayName = blockedDisplayName.trim().ifBlank { cleanUsername }.take(100)
        val cleanAvatar = blockedAvatarUrl.trim().take(1000)
        val cleanReason = reason.trim().ifBlank { "Bloke pa itilizatè" }.take(300)

        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        val payload = mapOf(
            "blockerUid" to uid,
            "blockedUid" to cleanTargetUid,
            "blockedUsername" to cleanUsername,
            "blockedDisplayName" to cleanDisplayName,
            "blockedAvatarUrl" to cleanAvatar,
            "reason" to cleanReason,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            val snap = docRef.get().await()
            snap.toObject(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CloudBlockedUser(
                    id = cleanTargetUid,
                    blockerUid = uid,
                    blockedUid = cleanTargetUid,
                    blockedUsername = cleanUsername,
                    blockedDisplayName = cleanDisplayName,
                    blockedAvatarUrl = cleanAvatar,
                    reason = cleanReason
                )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    /**
     * Unblocks a previously blocked user by deleting `users/{uid}/blocked_users/{blockedUid}`.
     */
    suspend fun unblockUser(blockedUid: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank()) {
            throw IllegalArgumentException("ID itilizatè pou debloke a obligatwa.")
        }
        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun isUserBlocked(blockedUid: String): Result<Boolean> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank() || cleanTargetUid == uid) return@runCatching false
        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        try {
            val snap = docRef.get().await()
            snap.exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    suspend fun getBlockedUsers(): Result<List<CloudBlockedUser>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("blocked_users")
        try {
            val snap = colRef.get().await()
            snap.toObjects(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }

    fun observeBlockedUsers(userId: String? = auth.currentUser?.uid): Flow<List<CloudBlockedUser>> = flow {
        val targetUid = userId ?: auth.currentUser?.uid
        if (targetUid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val colRef = db.collection("users").document(targetUid).collection("blocked_users")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudBlockedUser::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    /**
     * Submits a structured safety & moderation report to `user_reports/{reportId}`
     * and optionally blocks the reported user if `alsoBlock == true`.
     */
    suspend fun reportUser(
        reportedUid: String,
        reportedUsername: String,
        reportedDisplayName: String = "",
        reason: UserReportReason,
        details: String = "",
        alsoBlock: Boolean = false
    ): Result<CloudUserReport> = runCatching {
        val uid = requireUserId()
        val cleanReportedUid = reportedUid.trim()
        if (cleanReportedUid.isBlank()) {
            throw IllegalArgumentException("ID itilizatè pou siyale a obligatwa.")
        }
        if (cleanReportedUid == uid) {
            throw IllegalArgumentException("Ou pa kapab siyale pwòp kont ou.")
        }
        val cleanUsername = reportedUsername.trim().removePrefix("@").ifBlank { "itilizate" }.take(80)
        val cleanDisplayName = reportedDisplayName.trim().ifBlank { cleanUsername }.take(100)
        val cleanDetails = details.trim().take(1000)
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"

        val docRef = db.collection("user_reports").document(reportId)
        val payload = mapOf(
            "reportId" to reportId,
            "reporterUid" to uid,
            "reportedUid" to cleanReportedUid,
            "reportedUsername" to cleanUsername,
            "reportedDisplayName" to cleanDisplayName,
            "reason" to reason.wireValue,
            "details" to cleanDetails,
            "alsoBlocked" to alsoBlock,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            if (alsoBlock) {
                blockUser(
                    blockedUid = cleanReportedUid,
                    blockedUsername = cleanUsername,
                    blockedDisplayName = cleanDisplayName,
                    reason = "Bloke pandan rapò: ${reason.title}"
                ).getOrThrow()
            }
            val snap = docRef.get().await()
            snap.toObject(CloudUserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CloudUserReport(
                    id = reportId,
                    reportId = reportId,
                    reporterUid = uid,
                    reportedUid = cleanReportedUid,
                    reportedUsername = cleanUsername,
                    reportedDisplayName = cleanDisplayName,
                    reason = reason.wireValue,
                    details = cleanDetails,
                    alsoBlocked = alsoBlock,
                    status = "pending"
                )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun getMySubmittedReports(): Result<List<CloudUserReport>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("user_reports")
        try {
            val snap = colRef.whereEqualTo("reporterUid", uid).get().await()
            snap.toObjects(CloudUserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }
}

private fun Any?.toSafeTimestamp(): Timestamp? = when (this) {
    is Timestamp -> this
    is Number -> {
        val raw = this.toLong()
        val millis = if (raw in 1L..9_999_999_999L) raw * 1000L else raw
        if (millis > 0L) Timestamp(java.util.Date(millis)) else null
    }
    is Map<*, *> -> {
        val seconds = (this["seconds"] ?: this["_seconds"]) as? Number
        val nanos = (this["nanoseconds"] ?: this["_nanoseconds"]) as? Number
        if (seconds != null) {
            Timestamp(seconds.toLong(), (nanos?.toInt() ?: 0).coerceIn(0, 999_999_999))
        } else {
            null
        }
    }
    else -> null
}

private fun Any?.toSafeBoolean(default: Boolean): Boolean = when (this) {
    is Boolean -> this
    is Number -> this.toInt() != 0
    is String -> when (this.trim().lowercase()) {
        "true", "1", "yes", "on", "active", "enabled" -> true
        "false", "0", "no", "off", "inactive", "disabled" -> false
        else -> default
    }
    else -> default
}

private fun Any?.toSafeLong(default: Long): Long = when (this) {
    is Number -> this.toLong()
    is String -> this.trim().toLongOrNull() ?: this.trim().toDoubleOrNull()?.toLong() ?: default
    else -> default
}

fun parseCloudUserProfileFromMap(
    docId: String,
    data: Map<String, Any?>
): CloudUserProfile {
    val cleanId = docId.trim()
    val uid = (data["uid"] as? String)?.trim().orEmpty().ifBlank { cleanId }
    val userId = (data["userId"] as? String)?.trim().orEmpty().ifBlank { uid }
    val username = (data["username"] as? String)?.trim().orEmpty()
    val normalizedUsername = (data["normalizedUsername"] as? String)?.trim().orEmpty()
        .ifBlank { username.lowercase() }
    val displayName = (data["displayName"] as? String)?.trim().orEmpty()
        .ifBlank { (data["name"] as? String)?.trim().orEmpty() }
    val profilePhoto = (data["profilePhoto"] as? String)?.trim().orEmpty()
        .ifBlank { (data["avatarUrl"] as? String)?.trim().orEmpty() }
    val rawPrivacy = data["privacySettings"] as? Map<*, *>
    val safePrivacyMap = buildMap<String, Any> {
        put("discoverableByPhone", true)
        put("showPhoneNumber", false)
        put("showEmail", false)
        put("emailVisibility", "ONLY_ME")
        put("phoneVisibility", "ONLY_ME")
        put("showActivityStatus", true)
        put("activityStatusVisibility", "EVERYONE")
        put("showLastSeen", true)
        put("showBioAndDetails", true)
        rawPrivacy?.forEach { (k, v) ->
            if (k is String && v != null) {
                put(k, v)
            }
        }
    }

    return CloudUserProfile(
        id = cleanId.ifBlank { uid },
        uid = uid,
        userId = userId,
        phoneNumber = (data["phoneNumber"] as? String)?.trim().orEmpty(),
        phoneVerified = data["phoneVerified"].toSafeBoolean(false),
        username = username,
        normalizedUsername = normalizedUsername,
        displayName = displayName,
        name = (data["name"] as? String)?.trim().orEmpty().ifBlank { displayName },
        profilePhoto = profilePhoto,
        avatarUrl = (data["avatarUrl"] as? String)?.trim().orEmpty().ifBlank { profilePhoto },
        bio = (data["bio"] as? String).orEmpty(),
        accountStatus = (data["accountStatus"] as? String)?.trim().orEmpty().ifBlank { "active" },
        role = (data["role"] as? String)?.trim().orEmpty().ifBlank { "user" },
        isVerified = data["isVerified"].toSafeBoolean(false),
        onboardingCompleted = data["onboardingCompleted"].toSafeBoolean(false),
        privacySettings = safePrivacyMap,
        followersCount = data["followersCount"].toSafeLong(0L),
        followingCount = data["followingCount"].toSafeLong(0L),
        lastUsernameChange = data["lastUsernameChange"].toSafeTimestamp(),
        usernameChangeCountMonth = data["usernameChangeCountMonth"].toSafeLong(0L),
        createdAt = data["createdAt"].toSafeTimestamp(),
        updatedAt = data["updatedAt"].toSafeTimestamp(),
        lastLoginAt = data["lastLoginAt"].toSafeTimestamp()
    )
}

fun DocumentSnapshot.toSafeCloudUserProfile(): CloudUserProfile? {
    if (!exists()) return null
    val rawMap = runCatching { data }.getOrNull()
    if (rawMap != null) {
        return runCatching {
            parseCloudUserProfileFromMap(id, rawMap)
        }.getOrNull()
    }
    return runCatching {
        toObject(CloudUserProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    }.getOrNull()
}
