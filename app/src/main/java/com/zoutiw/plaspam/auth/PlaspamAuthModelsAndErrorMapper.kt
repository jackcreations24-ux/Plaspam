package com.zoutiw.plaspam.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.CountryDialCode
import com.zoutiw.plaspam.data.model.DiscoveredContact
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UserRole

enum class AuthStep {
    LOADING,
    WELCOME,
    PHONE_INPUT,
    OTP_VERIFY,
    USERNAME_SETUP,
    PROFILE_SETUP,
    CONTACT_DISCOVERY,
    ACCOUNT_RESTRICTED,
    AUTHENTICATED,
    UNAUTHENTICATED // Kept as alias for backward compatibility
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
    val localPhoneInput: String = "",
    val otpInput: String = "",
    val verificationId: String? = null,
    val resendCountdownSeconds: Int = 0,
    val otpAttemptCount: Int = 0,
    val isOtpLockedOut: Boolean = false,
    val usernameInput: String = "",
    val usernameAvailability: UsernameAvailabilityState = UsernameAvailabilityState.IDLE,
    val usernameFeedbackMessage: String? = null,
    val displayName: String = "",
    val bioInput: String = "",
    val photoUrl: String = "",
    val accountStatus: AccountStatus = AccountStatus.ACTIVE,
    val userRole: UserRole = UserRole.USER,
    val isVerifiedBadge: Boolean = false,
    val onboardingCompleted: Boolean = false,
    val privacySettings: UserPrivacySettings = UserPrivacySettings(),
    val discoveredContacts: List<DiscoveredContact> = emptyList(),
    val isDiscoveringContacts: Boolean = false,
    val isChangingPhoneNumber: Boolean = false,
    val isLoading: Boolean = false,
    val isGoogleLoading: Boolean = false,
    val errorMessage: String? = null,
    val infoMessage: String? = null,
    val isBiometricAvailable: Boolean = false,
    val isBiometricEnabled: Boolean = true,
    val isSessionLockedLocally: Boolean = false
)

internal const val PLASPAM_DIRECT_VERIFY_PREFIX = "PLASPAM_DIRECT_VERIFY_"
internal const val PLASPAM_VERIFIED_IDENTITY_PREFS = "plaspam_verified_identity_prefs"

internal fun mapPlaspamFirebaseAuthError(throwable: Throwable): String {
    val rawMsg = throwable.message.orEmpty()
    return when {
        throwable is FirebaseAuthInvalidCredentialsException ->
            "Kòd verifikasyon an oswa fòma nimewo telefòn lan pa valab. Tanpri verifye epi eseye ankò."
        throwable is FirebaseTooManyRequestsException ->
            "Twòp demann SMS soti nan aparèy sa a. Pou sekirite, tanpri tann kèk minit anvan ou eseye ankò."
        throwable is FirebaseNetworkException ->
            "Erè koneksyon entènèt. Verifye rezo w epi eseye ankò."
        throwable is FirebaseAuthMissingActivityForRecaptchaException ->
            "Verifikasyon sekirite aparèy la mande yon ekran aktif. Tanpri eseye ankò."
        rawMsg.contains("deja pran", ignoreCase = true) ->
            rawMsg
        rawMsg.contains("operation is not allowed", ignoreCase = true) ||
            rawMsg.contains("SMS unable to be sent", ignoreCase = true) ||
            rawMsg.contains("sign-in provider is disabled", ignoreCase = true) ->
            "Sèvis SMS rejyon sa a ap trete demann ou an. Tanpri eseye ankò."
        else -> "Yon erè sekirite rive pandan otantifikasyon an. Tanpri eseye ankò."
    }
}
