package com.zoutiw.plaspam.domain.usecase

import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository

/**
 * Orchestrates updating a user's profile in Plaspam:
 * - Validates displayName, bio, and username rules via [CheckUsernameAvailabilityUseCase].
 * - Enforces the 2-changes-per-month username limit tracked by `lastUsernameChange` in Firestore.
 * - Atomically reserves the new username in `usernames/{normalizedUsername}` (releasing the previous one)
 *   and updates `users/{uid}` in Cloud Firestore.
 */
class UpdateUserProfileUseCase(
    private val firestoreRepository: PlaspamFirestoreRepository,
    private val checkUsernameAvailabilityUseCase: CheckUsernameAvailabilityUseCase =
        CheckUsernameAvailabilityUseCase(firestoreRepository)
) {
    suspend operator fun invoke(
        displayName: String,
        rawUsername: String,
        bio: String,
        profilePhoto: String = "",
        phoneNumber: String = "",
        phoneVerified: Boolean = false,
        privacySettings: UserPrivacySettings? = null
    ): Result<CloudUserProfile> = runCatching {
        val cleanName = displayName.trim()
        if (cleanName.isEmpty()) {
            throw IllegalArgumentException("Non konplè a obligatwa.")
        }
        if (cleanName.length > 80) {
            throw IllegalArgumentException("Non konplè a pa dwe depase 80 karaktè.")
        }

        val cleanBio = bio.trim()
        if (cleanBio.length > 500) {
            throw IllegalArgumentException("Biyografi a pa dwe depase 500 karaktè.")
        }

        val currentProfile = firestoreRepository.getUserIdentity().getOrNull()
        val availability = checkUsernameAvailabilityUseCase(
            rawUsername = rawUsername,
            currentProfile = currentProfile
        )

        when (availability) {
            is UsernameAvailabilityStatus.InvalidOrReserved ->
                throw IllegalArgumentException(availability.message)
            is UsernameAvailabilityStatus.MonthlyLimitReached ->
                throw IllegalStateException(availability.message)
            is UsernameAvailabilityStatus.Taken ->
                throw IllegalStateException(availability.message)
            is UsernameAvailabilityStatus.Error ->
                throw IllegalStateException(availability.message)
            is UsernameAvailabilityStatus.Available,
            is UsernameAvailabilityStatus.Unchanged -> {
                firestoreRepository.claimUsernameAndSaveIdentity(
                    rawUsername = rawUsername.trim().removePrefix("@"),
                    phoneNumber = phoneNumber.ifBlank { currentProfile?.phoneNumber.orEmpty() },
                    phoneVerified = phoneVerified || (currentProfile?.phoneVerified == true),
                    displayName = cleanName,
                    bio = cleanBio,
                    profilePhoto = profilePhoto.ifBlank { currentProfile?.profilePhoto.orEmpty() },
                    onboardingCompleted = true,
                    privacySettings = privacySettings ?: currentProfile?.parsedPrivacy
                ).getOrThrow()
            }
        }
    }
}
