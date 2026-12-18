package com.zoutiw.plaspam.data.remote

import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.util.PlaspamImageModelResolver
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.tasks.await

internal suspend fun executeClaimUsernameAndSaveIdentity(
    db: FirebaseFirestore,
    uid: String,
    rawUsername: String,
    phoneNumber: String,
    phoneVerified: Boolean,
    displayName: String,
    bio: String,
    profilePhoto: String,
    onboardingCompleted: Boolean,
    privacySettings: UserPrivacySettings?,
    coverUrl: String?,
    getUserIdentity: suspend (String) -> Result<CloudUserProfile?>,
    syncPhoneDiscoveryIndex: suspend (CloudUserProfile) -> Unit,
    syncPublicProfileProjection: suspend (CloudUserProfile) -> Unit
): CloudUserProfile {
    val cleanedRaw = rawUsername.trim().removePrefix("@")
    val targetNormalized = UsernameValidator.normalize(rawUsername)
    if (cleanedRaw.isEmpty()) throw IllegalArgumentException("Non itilizatè a obligatwa.")
    val normalizedPhone = phoneNumber.trim().takeIf { PhoneNumberValidator.isValidE164(it) }.orEmpty()

    val userRef = db.collection("users").document(uid)
    val usernameRef = db.collection("usernames").document(targetNormalized)

    try {
        db.runTransaction { transaction ->
            val usernameSnap = transaction.get(usernameRef)
            val userSnap = transaction.get(userRef)

            val existingProfile = if (userSnap.exists()) userSnap.toSafeCloudUserProfile() else null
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
                transaction.delete(db.collection("usernames").document(previousNormalized))
            }

            val resolvedDisplayName = displayName.trim()
                .ifBlank { existingProfile?.displayName.orEmpty() }
                .ifBlank { valid.username }
                .take(80)
            val resolvedPhoto = PlaspamImageModelResolver.sanitizeCloudImageField(
                profilePhoto.ifBlank { existingProfile?.profilePhoto.orEmpty() }
            )
            val resolvedCover = PlaspamImageModelResolver.sanitizeCloudImageField(
                coverUrl ?: existingProfile?.coverUrl.orEmpty()
            )
            val resolvedBio = bio.trim().ifBlank { existingProfile?.bio.orEmpty() }.take(500)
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
                transaction.set(
                    usernameRef,
                    mapOf(
                        "uid" to uid,
                        "username" to valid.username,
                        "normalizedUsername" to valid.normalizedUsername,
                        "displayName" to resolvedDisplayName,
                        "profilePhoto" to resolvedPhoto,
                        "isVerified" to resolvedVerified,
                        "createdAt" to FieldValue.serverTimestamp(),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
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
                    "coverUrl" to resolvedCover,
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
                transaction.set(
                    userRef,
                    mapOf(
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
                        "coverUrl" to resolvedCover,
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
                )
            }
        }.await()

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
                profilePhoto = PlaspamImageModelResolver.sanitizeCloudImageField(profilePhoto),
                avatarUrl = PlaspamImageModelResolver.sanitizeCloudImageField(profilePhoto),
                coverUrl = PlaspamImageModelResolver.sanitizeCloudImageField(coverUrl),
                bio = bio,
                onboardingCompleted = onboardingCompleted
            )

        syncPhoneDiscoveryIndex(updatedIdentity)
        syncPublicProfileProjection(updatedIdentity)
        return updatedIdentity
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        handleFirestoreError(e, OperationType.WRITE, userRef.path)
        throw e
    }
}
