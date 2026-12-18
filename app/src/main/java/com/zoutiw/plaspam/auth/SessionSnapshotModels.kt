package com.zoutiw.plaspam.auth

import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.ActivityStatusAudience
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole

data class PersistedSessionSnapshot(
    val uid: String = "",
    val email: String = "",
    val phoneNumberE164: String = "",
    val phoneVerified: Boolean = false,
    val username: String = "",
    val displayName: String = "",
    val bio: String = "",
    val photoUrl: String = "",
    val coverUrl: String = "",
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val userRole: UserRole = UserRole.USER,
    val isVerifiedBadge: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val discoverableByPhone: Boolean = true,
    val showPhoneNumber: Boolean = false,
    val showEmail: Boolean = false,
    val emailVisibility: String = ProfileVisibilityAudience.ONLY_ME.wireValue,
    val phoneVisibility: String = ProfileVisibilityAudience.ONLY_ME.wireValue,
    val showActivityStatus: Boolean = true,
    val activityStatusVisibility: String = ActivityStatusAudience.EVERYONE.wireValue,
    val showLastSeen: Boolean = true,
    val showBioAndDetails: Boolean = true,
    val isBiometricEnabled: Boolean = true,
    val lastAuthStep: AuthStep = AuthStep.WELCOME,
    val selectedCountryIso: String = SUPPORTED_COUNTRIES.first().isoCode,
    val welcomeLanguageCode: String = "ht",
    val explicitlyLoggedOut: Boolean = false,
    val lastUpdatedEpochMs: Long = 0L,
    val lastAppVersionCode: Long = 0L,
    val lastPackageUpdateTime: Long = 0L
) {
    fun toUserPrivacySettings(): UserPrivacySettings {
        return UserPrivacySettings(
            discoverableByPhone = discoverableByPhone,
            showPhoneNumber = showPhoneNumber,
            showEmail = showEmail,
            emailVisibility = ProfileVisibilityAudience.fromWire(emailVisibility),
            phoneVisibility = ProfileVisibilityAudience.fromWire(phoneVisibility),
            showActivityStatus = showActivityStatus,
            activityStatusVisibility = ActivityStatusAudience.fromWire(activityStatusVisibility),
            showLastSeen = showLastSeen,
            showBioAndDetails = showBioAndDetails
        )
    }

    val isAuthenticatedSession: Boolean
        get() = !explicitlyLoggedOut &&
            uid.isNotBlank() &&
            accountStatus == AccountStatus.ACTIVE &&
            (lastAuthStep == AuthStep.AUTHENTICATED || (username.length >= 3 && onboardingCompleted))

    val hasResumableOnboardingOrAuthProgress: Boolean
        get() = !explicitlyLoggedOut && (
            uid.isNotBlank() ||
                lastAuthStep in setOf(
                    AuthStep.USERNAME_SETUP,
                    AuthStep.PROFILE_SETUP,
                    AuthStep.AUTHENTICATED
                )
            )

    fun resolveSelectedCountry(): CountryDialCode {
        return SUPPORTED_COUNTRIES.firstOrNull {
            it.isoCode.equals(selectedCountryIso, ignoreCase = true)
        } ?: SUPPORTED_COUNTRIES.first()
    }

    fun resolveEffectiveAuthStep(): AuthStep {
        if (explicitlyLoggedOut) return AuthStep.WELCOME
        if (accountStatus != AccountStatus.ACTIVE && uid.isNotBlank()) {
            return AuthStep.ACCOUNT_RESTRICTED
        }
        if (isAuthenticatedSession) {
            return AuthStep.AUTHENTICATED
        }
        if (uid.isNotBlank()) {
            return when {
                username.length < 3 -> AuthStep.USERNAME_SETUP
                !onboardingCompleted -> AuthStep.PROFILE_SETUP
                else -> AuthStep.AUTHENTICATED
            }
        }
        return AuthStep.WELCOME
    }
}
