package com.zoutiw.plaspam.domain.usecase

import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository

sealed class UsernameAvailabilityStatus {
    data class Unchanged(
        val username: String,
        val normalizedUsername: String,
        val remainingChangesThisMonth: Int
    ) : UsernameAvailabilityStatus()

    data class Available(
        val username: String,
        val normalizedUsername: String,
        val remainingChangesThisMonth: Int
    ) : UsernameAvailabilityStatus()

    data class Taken(
        val username: String,
        val normalizedUsername: String,
        val message: String
    ) : UsernameAvailabilityStatus()

    data class InvalidOrReserved(
        val message: String
    ) : UsernameAvailabilityStatus()

    data class MonthlyLimitReached(
        val message: String,
        val daysRemaining: Int
    ) : UsernameAvailabilityStatus()

    data class Error(
        val message: String
    ) : UsernameAvailabilityStatus()
}

/**
 * Verifies unique usernames before saving using the `usernames/{normalizedUsername}` collection
 * and enforces:
 * 1. Format & length rules (3..24 chars, alphanumeric + underscore).
 * 2. Brand & deceptive prefix/suffix protection (`Gwowapp`, `GrowApp`, `GrowAp`, `GwowAp`, `GwowUp`,
 *    plus official/admin prefixes & suffixes) — only `UserRole.SUPER_ADMIN` can claim these.
 * 3. Monthly rate limit (`lastUsernameChange` + `usernameChangeCountMonth` in Firestore):
 *    a regular user can change their `@username` at most 2 times per 30-day window.
 */
class CheckUsernameAvailabilityUseCase(
    private val firestoreRepository: PlaspamFirestoreRepository
) {
    suspend operator fun invoke(
        rawUsername: String,
        currentProfile: CloudUserProfile? = null,
        currentUid: String? = null,
        fallbackRole: UserRole = UserRole.USER
    ): UsernameAvailabilityStatus {
        val resolvedProfile = currentProfile ?: runCatching {
            firestoreRepository.getUserIdentity(currentUid).getOrNull()
        }.getOrNull()

        val effectiveRole = resolvedProfile?.parsedRole ?: fallbackRole
        val validation = UsernameValidator.validate(rawUsername, effectiveRole)
        if (validation is UsernameValidationResult.Invalid) {
            return UsernameAvailabilityStatus.InvalidOrReserved(validation.message)
        }
        val valid = validation as UsernameValidationResult.Valid

        val nowMs = System.currentTimeMillis()
        val remainingChanges = resolvedProfile?.remainingUsernameChangesThisMonth(nowMs)
            ?: CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH

        val existingNormalized = resolvedProfile?.normalizedUsername.orEmpty()
        if (existingNormalized.isNotBlank() && existingNormalized == valid.normalizedUsername) {
            return UsernameAvailabilityStatus.Unchanged(
                username = valid.username,
                normalizedUsername = valid.normalizedUsername,
                remainingChangesThisMonth = remainingChanges
            )
        }

        // If user is changing an existing username, verify the 2-times-per-month rate limit first
        if (existingNormalized.isNotBlank() && resolvedProfile != null && !resolvedProfile.canChangeUsername(nowMs)) {
            val daysLeft = resolvedProfile.daysUntilNextUsernameChangeWindow(nowMs)
            return UsernameAvailabilityStatus.MonthlyLimitReached(
                message = "Ou kapab chanje @username ou sèlman 2 fwa pa mwa. Tanpri tann $daysLeft jou anvan ou chanje l ankò.",
                daysRemaining = daysLeft
            )
        }

        val checkResult = firestoreRepository.checkUsernameAvailability(
            rawUsername = valid.username,
            currentUid = currentUid ?: resolvedProfile?.uid?.ifBlank { null },
            userRole = effectiveRole
        )

        return checkResult.fold(
            onSuccess = { isAvailable ->
                if (isAvailable) {
                    UsernameAvailabilityStatus.Available(
                        username = valid.username,
                        normalizedUsername = valid.normalizedUsername,
                        remainingChangesThisMonth = remainingChanges
                    )
                } else {
                    UsernameAvailabilityStatus.Taken(
                        username = valid.username,
                        normalizedUsername = valid.normalizedUsername,
                        message = "Non itilizatè '@${valid.username}' deja pran pa yon lòt itilizatè."
                    )
                }
            },
            onFailure = { err ->
                UsernameAvailabilityStatus.Error(
                    message = err.localizedMessage ?: " Nou pa t kapab verifye disponiblite non itilizatè a."
                )
            }
        )
    }
}
