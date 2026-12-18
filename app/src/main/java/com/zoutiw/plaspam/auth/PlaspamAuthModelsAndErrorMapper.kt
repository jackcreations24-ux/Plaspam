package com.zoutiw.plaspam.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole

enum class AuthStep {
    LOADING,
    WELCOME,
    SIGN_IN,
    USERNAME_SETUP,
    PROFILE_SETUP,
    ACCOUNT_RECOVERY,
    ACCOUNT_RESTRICTED,
    AUTHENTICATED
}

enum class UsernameAvailabilityState {
    IDLE,
    CHECKING,
    AVAILABLE,
    TAKEN,
    INVALID
}

data class AuthUiState(
    val step: AuthStep = AuthStep.LOADING,
    val currentUserId: String? = null,
    val email: String = "",
    val phoneNumberE164: String = "",
    val phoneVerified: Boolean = false,
    val selectedCountry: CountryDialCode = SUPPORTED_COUNTRIES.first(),
    val optionalSelectedCountry: CountryDialCode? = null,
    val isCountryAutoDetected: Boolean = false,
    val isDetectingCountry: Boolean = false,
    val countryLocationMessage: String? = null,
    val usernameInput: String = "",
    val usernameAvailability: UsernameAvailabilityState = UsernameAvailabilityState.IDLE,
    val usernameFeedbackMessage: String? = null,
    val displayName: String = "",
    val bioInput: String = "",
    val photoUrl: String = "",
    val coverUrl: String = "",
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val userRole: UserRole = UserRole.USER,
    val isVerifiedBadge: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val privacySettings: UserPrivacySettings = UserPrivacySettings(),
    val isLoading: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isBiometricAvailable: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val isSessionLockedLocally: Boolean = false,
    val hasPasswordAuth: Boolean = false
)

internal const val PLASPAM_VERIFIED_IDENTITY_PREFS = "plaspam_verified_identity_prefs"

internal fun mapPlaspamFirebaseAuthError(throwable: Throwable): String {
    val rawMsg = throwable.message.orEmpty()
    return when {
        throwable is FirebaseAuthInvalidCredentialsException ->
            "Enfòmasyon koneksyon yo pa valab. Tanpri verifye epi eseye ankò."
        throwable is FirebaseTooManyRequestsException ->
            "Twòp tantativ koneksyon soti nan aparèy sa a. Pou sekirite, tanpri tann kèk minit anvan ou eseye ankò."
        throwable is FirebaseNetworkException ->
            "Erè koneksyon entènèt. Verifye rezo w epi eseye ankò."
        throwable is FirebaseAuthMissingActivityForRecaptchaException ->
            "Verifikasyon sekirite aparèy la mande yon ekran aktif. Tanpri eseye ankò."
        rawMsg.contains("deja pran", ignoreCase = true) ->
            rawMsg
        else -> "Yon erè sekirite rive pandan otantifikasyon an. Tanpri eseye ankò."
    }
}
