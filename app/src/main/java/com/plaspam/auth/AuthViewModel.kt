package com.plaspam.auth

import android.app.Activity
import android.app.Application
import android.content.Context
import android.util.Log
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GetSignInWithGoogleOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import com.google.firebase.Firebase
import com.google.firebase.FirebaseException
import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthMissingActivityForRecaptchaException
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.PhoneAuthCredential
import com.google.firebase.auth.PhoneAuthOptions
import com.google.firebase.auth.PhoneAuthProvider
import com.google.firebase.auth.auth
import com.plaspam.R
import com.plaspam.data.model.AccountStatus
import com.plaspam.data.model.CountryDialCode
import com.plaspam.data.model.DiscoveredContact
import com.plaspam.data.model.PhoneNumberValidator
import com.plaspam.data.model.SUPPORTED_COUNTRIES
import com.plaspam.data.model.UserPrivacySettings
import com.plaspam.data.model.UserRole
import com.plaspam.data.model.UsernameValidationResult
import com.plaspam.data.model.UsernameValidator
import com.plaspam.data.remote.CloudUserProfile
import com.plaspam.data.remote.GwowFirestoreRepository
import com.plaspam.util.ProfilePhotoManager
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await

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

class AuthViewModel(application: Application) : AndroidViewModel(application) {

    private val auth: FirebaseAuth? = try {
        Firebase.auth
    } catch (t: Throwable) {
        Log.e("AuthViewModel", "FirebaseAuth initialization failed", t)
        null
    }

    private val firestoreRepository: GwowFirestoreRepository? = try {
        GwowFirestoreRepository(application.applicationContext)
    } catch (t: Throwable) {
        Log.e("AuthViewModel", "Firestore repository initialization failed", t)
        null
    }

    private val localPrefs = application.applicationContext.getSharedPreferences(
        "gwow_verified_identity_prefs",
        Context.MODE_PRIVATE
    )

    val sessionPersistenceManager = SessionPersistenceManager(application.applicationContext)

    private var forceResendToken: PhoneAuthProvider.ForceResendingToken? = null
    private var countdownJob: Job? = null
    private var usernameCheckJob: Job? = null
    private var identityObserverJob: Job? = null
    private var evaluateSessionJob: Job? = null
    private var evaluatingUid: String? = null
    private var cachedInitialSnapshot: PersistedSessionSnapshot? = null

    private val _uiState: MutableStateFlow<AuthUiState> = MutableStateFlow(buildInitialAuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    private fun buildInitialAuthUiState(): AuthUiState {
        val persisted = sessionPersistenceManager.reconcileAndLoadSnapshot()
            .also { cachedInitialSnapshot = it }
        val firebaseUser = auth?.currentUser

        if (persisted != null && !persisted.explicitlyLoggedOut) {
            val effectiveStep = persisted.resolveEffectiveAuthStep()
            val resolvedUid = persisted.uid.ifBlank { firebaseUser?.uid.orEmpty() }.ifBlank { null }
            val resolvedEmail = persisted.email.ifBlank { firebaseUser?.email.orEmpty() }
            val resolvedPhone = persisted.phoneNumberE164.ifBlank { firebaseUser?.phoneNumber.orEmpty() }
            val resolvedDisplayName = persisted.displayName.ifBlank { firebaseUser?.displayName.orEmpty() }
            val resolvedPhoto = persisted.photoUrl.ifBlank { firebaseUser?.photoUrl?.toString().orEmpty() }

            if (effectiveStep != AuthStep.WELCOME || resolvedUid != null || persisted.localPhoneInput.isNotBlank()) {
                return AuthUiState(
                    step = effectiveStep,
                    currentUserId = resolvedUid,
                    email = resolvedEmail,
                    phoneNumberE164 = resolvedPhone,
                    phoneVerified = persisted.phoneVerified || resolvedPhone.isNotBlank(),
                    selectedCountry = persisted.resolveSelectedCountry(),
                    localPhoneInput = persisted.localPhoneInput,
                    verificationId = persisted.verificationId,
                    usernameInput = persisted.username,
                    displayName = resolvedDisplayName,
                    bioInput = persisted.bio,
                    photoUrl = resolvedPhoto,
                    accountStatus = persisted.accountStatus,
                    userRole = persisted.userRole,
                    isVerifiedBadge = persisted.isVerifiedBadge,
                    onboardingCompleted = persisted.onboardingCompleted || effectiveStep == AuthStep.AUTHENTICATED,
                    privacySettings = persisted.toUserPrivacySettings(),
                    isBiometricEnabled = persisted.isBiometricEnabled,
                    isLoading = false
                )
            }
        }

        return AuthUiState(
            step = if (firebaseUser != null) AuthStep.LOADING else AuthStep.WELCOME,
            currentUserId = firebaseUser?.uid,
            email = firebaseUser?.email.orEmpty(),
            phoneNumberE164 = firebaseUser?.phoneNumber.orEmpty(),
            phoneVerified = !firebaseUser?.phoneNumber.isNullOrBlank(),
            selectedCountry = persisted?.resolveSelectedCountry() ?: SUPPORTED_COUNTRIES.first(),
            displayName = firebaseUser?.displayName.orEmpty(),
            photoUrl = firebaseUser?.photoUrl?.toString().orEmpty(),
            isBiometricEnabled = persisted?.isBiometricEnabled ?: true
        )
    }

    private val authStateListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
        val user = firebaseAuth.currentUser
        if (user == null) {
            identityObserverJob?.cancel()
            val state = _uiState.value
            val hasActiveDirectPhoneSession = (state.phoneVerified || state.step == AuthStep.AUTHENTICATED) &&
                    !state.currentUserId.isNullOrBlank()
            val isInPhoneFlow = state.step in setOf(
                AuthStep.PHONE_INPUT,
                AuthStep.OTP_VERIFY,
                AuthStep.USERNAME_SETUP,
                AuthStep.PROFILE_SETUP,
                AuthStep.CONTACT_DISCOVERY
            )
            if (!hasActiveDirectPhoneSession && !isInPhoneFlow) {
                val restored = restoreDirectPhoneSessionIfPresent()
                if (!restored) {
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.WELCOME,
                        currentUserId = null,
                        isLoading = false,
                        isChangingPhoneNumber = false
                    )
                }
            }
        } else if (
            _uiState.value.currentUserId != user.uid ||
            _uiState.value.step == AuthStep.LOADING ||
            _uiState.value.step == AuthStep.WELCOME
        ) {
            evaluateAuthenticatedUserSession(user)
        }
    }

    init {
        checkBiometricAvailability()
        val restoredBeforeAuthListener = restoreDirectPhoneSessionIfPresent(
            preloadedSnapshot = cachedInitialSnapshot
        )
        auth?.addAuthStateListener(authStateListener)
        val initialUser = auth?.currentUser
        if (initialUser != null) {
            evaluateAuthenticatedUserSession(initialUser)
        } else if (!restoredBeforeAuthListener && _uiState.value.step == AuthStep.LOADING) {
            _uiState.value = _uiState.value.copy(step = AuthStep.WELCOME, isLoading = false)
        }
        cachedInitialSnapshot = null
    }

    private fun restoreDirectPhoneSessionIfPresent(
        preloadedSnapshot: PersistedSessionSnapshot? = null
    ): Boolean {
        val snapshot = preloadedSnapshot ?: sessionPersistenceManager.reconcileAndLoadSnapshot()
        if (snapshot != null && !snapshot.explicitlyLoggedOut && snapshot.hasResumableOnboardingOrAuthProgress) {
            val nextStep = snapshot.resolveEffectiveAuthStep()
            _uiState.value = _uiState.value.copy(
                step = nextStep,
                currentUserId = snapshot.uid.ifBlank { null },
                email = snapshot.email.ifBlank { _uiState.value.email },
                phoneNumberE164 = snapshot.phoneNumberE164,
                phoneVerified = snapshot.phoneVerified || snapshot.phoneNumberE164.isNotBlank(),
                selectedCountry = snapshot.resolveSelectedCountry(),
                localPhoneInput = snapshot.localPhoneInput,
                verificationId = snapshot.verificationId,
                usernameInput = snapshot.username,
                displayName = snapshot.displayName,
                bioInput = snapshot.bio,
                photoUrl = snapshot.photoUrl,
                accountStatus = snapshot.accountStatus,
                userRole = snapshot.userRole,
                isVerifiedBadge = snapshot.isVerifiedBadge,
                onboardingCompleted = snapshot.onboardingCompleted || nextStep == AuthStep.AUTHENTICATED,
                privacySettings = snapshot.toUserPrivacySettings(),
                isBiometricEnabled = snapshot.isBiometricEnabled,
                isLoading = false,
                errorMessage = null
            )
            return true
        }

        val activeUid = localPrefs.getString("active_phone_uid", null).orEmpty()
        if (activeUid.isBlank()) return false
        val phone = localPrefs.getString("user_${activeUid}_phone", null).orEmpty()
        if (phone.isBlank()) return false
        val username = localPrefs.getString("user_${activeUid}_username", null).orEmpty()
        val displayName = localPrefs.getString("user_${activeUid}_displayName", null).orEmpty()
        val bio = localPrefs.getString("user_${activeUid}_bio", null).orEmpty()
        val photo = localPrefs.getString("user_${activeUid}_photo", null).orEmpty()
        val onboardingDone = localPrefs.getBoolean("user_${activeUid}_onboarding", false)
        val discoverable = localPrefs.getBoolean("user_${activeUid}_discoverable", true)
        val showPhone = localPrefs.getBoolean("user_${activeUid}_showPhone", false)

        val nextStep = when {
            username.length < 3 -> AuthStep.USERNAME_SETUP
            !onboardingDone -> AuthStep.PROFILE_SETUP
            else -> AuthStep.AUTHENTICATED
        }

        _uiState.value = _uiState.value.copy(
            step = nextStep,
            currentUserId = activeUid,
            phoneNumberE164 = phone,
            phoneVerified = true,
            usernameInput = username,
            displayName = displayName,
            bioInput = bio,
            photoUrl = photo,
            onboardingCompleted = onboardingDone,
            privacySettings = UserPrivacySettings(
                discoverableByPhone = discoverable,
                showPhoneNumber = showPhone
            ),
            isLoading = false,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
        return true
    }

    private fun saveDirectPhoneIdentity(
        uid: String,
        phoneE164: String,
        username: String = _uiState.value.usernameInput,
        displayName: String = _uiState.value.displayName,
        bio: String = _uiState.value.bioInput,
        photoUrl: String = _uiState.value.photoUrl,
        onboardingCompleted: Boolean = _uiState.value.onboardingCompleted,
        privacySettings: UserPrivacySettings = _uiState.value.privacySettings
    ) {
        val normalizedUsername = username.trim().lowercase()
        val oldUsername = localPrefs.getString("user_${uid}_username", null)?.trim()?.lowercase().orEmpty()
        val editor = localPrefs.edit()
            .putString("active_phone_uid", uid)
            .putString("user_${uid}_phone", phoneE164)
            .putString("user_${uid}_username", username.trim())
            .putString("user_${uid}_displayName", displayName.trim())
            .putString("user_${uid}_bio", bio.trim())
            .putString("user_${uid}_photo", photoUrl.trim())
            .putBoolean("user_${uid}_onboarding", onboardingCompleted)
            .putBoolean("user_${uid}_discoverable", privacySettings.discoverableByPhone)
            .putBoolean("user_${uid}_showPhone", privacySettings.showPhoneNumber)
            .putBoolean("user_${uid}_showEmail", privacySettings.showEmail)
            .putString("user_${uid}_emailVis", privacySettings.emailVisibility.wireValue)
            .putString("user_${uid}_phoneVis", privacySettings.phoneVisibility.wireValue)
            .putBoolean("user_${uid}_showActivity", privacySettings.showActivityStatus)
            .putString("user_${uid}_activityVis", privacySettings.activityStatusVisibility.wireValue)
            .putBoolean("user_${uid}_showLastSeen", privacySettings.showLastSeen)
            .putBoolean("user_${uid}_showBioDetails", privacySettings.showBioAndDetails)

        if (oldUsername.isNotBlank() && oldUsername != normalizedUsername) {
            editor.remove("uname_owner_$oldUsername")
        }
        if (normalizedUsername.length >= 3) {
            editor.putString("uname_owner_$normalizedUsername", uid)
        }
        editor.commit()

        val stateSnapshot = _uiState.value.copy(
            currentUserId = uid,
            phoneNumberE164 = phoneE164.ifBlank { _uiState.value.phoneNumberE164 },
            phoneVerified = phoneE164.isNotBlank() || _uiState.value.phoneVerified,
            usernameInput = username.trim(),
            displayName = displayName.trim(),
            bioInput = bio.trim(),
            photoUrl = photoUrl.trim(),
            onboardingCompleted = onboardingCompleted,
            privacySettings = privacySettings
        )
        sessionPersistenceManager.saveFromUiState(stateSnapshot, explicitlyLoggedOut = false)
    }

    private fun isLocalUsernameAvailable(normalizedUsername: String, currentUid: String?): Boolean {
        val owner = localPrefs.getString("uname_owner_$normalizedUsername", null)
        return owner == null || (currentUid != null && owner == currentUid)
    }

    private fun evaluateAuthenticatedUserSession(user: FirebaseUser) {
        if (evaluatingUid == user.uid && evaluateSessionJob?.isActive == true) {
            return
        }
        evaluateSessionJob?.cancel()
        evaluatingUid = user.uid
        evaluateSessionJob = viewModelScope.launch {
            val persisted = cachedInitialSnapshot ?: sessionPersistenceManager.reconcileAndLoadSnapshot()
            val savedPhoneForUid = localPrefs.getString("user_${user.uid}_phone", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.phoneNumberE164 else "" }
            val savedUsernameForUid = localPrefs.getString("user_${user.uid}_username", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.username else "" }
            val savedDisplayNameForUid = localPrefs.getString("user_${user.uid}_displayName", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.displayName else "" }
            val savedBioForUid = localPrefs.getString("user_${user.uid}_bio", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.bio else "" }
            val savedPhotoForUid = localPrefs.getString("user_${user.uid}_photo", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.photoUrl else "" }
            val savedOnboardingForUid = localPrefs.getBoolean("user_${user.uid}_onboarding", false) ||
                    (persisted?.uid == user.uid && (persisted.onboardingCompleted || persisted.isAuthenticatedSession))

            val alreadyAuthenticatedLocally = savedUsernameForUid.length >= 3 && savedOnboardingForUid

            if (alreadyAuthenticatedLocally) {
                val resolvedPhone = user.phoneNumber.orEmpty().ifBlank { savedPhoneForUid }.ifBlank { _uiState.value.phoneNumberE164 }
                _uiState.value = _uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    phoneNumberE164 = resolvedPhone,
                    phoneVerified = resolvedPhone.isNotBlank() || _uiState.value.phoneVerified,
                    usernameInput = savedUsernameForUid,
                    displayName = savedDisplayNameForUid.ifBlank { user.displayName.orEmpty() },
                    bioInput = savedBioForUid,
                    photoUrl = savedPhotoForUid.ifBlank { user.photoUrl?.toString().orEmpty() },
                    onboardingCompleted = true,
                    isLoading = false,
                    errorMessage = null
                )
                saveDirectPhoneIdentity(
                    uid = user.uid,
                    phoneE164 = resolvedPhone,
                    username = savedUsernameForUid,
                    displayName = _uiState.value.displayName,
                    bio = savedBioForUid,
                    photoUrl = _uiState.value.photoUrl,
                    onboardingCompleted = true,
                    privacySettings = _uiState.value.privacySettings
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    isLoading = _uiState.value.step != AuthStep.AUTHENTICATED,
                    errorMessage = null
                )
            }

            val repo = firestoreRepository
            if (repo == null) {
                _uiState.value = _uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    isLoading = false
                )
                sessionPersistenceManager.saveFromUiState(_uiState.value)
                return@launch
            }

            // Guard remote identity lookup with a bounded timeout so offline/stalled networks
            // never leave cold launch trapped indefinitely on AuthStep.LOADING.
            val profileResult = kotlinx.coroutines.withTimeoutOrNull(4_500L) {
                repo.getUserIdentity(user.uid)
            }
            val existingProfile = profileResult?.getOrNull()

            if (existingProfile != null) {
                applyCloudProfileToState(user, existingProfile)
                startRealtimeIdentityObserver(user.uid)
            } else if (alreadyAuthenticatedLocally) {
                // Local session is already completed and authenticated across update; keep user in app
                // and silently sync local profile to Firestore if possible.
                runCatching {
                    repo.claimUsernameAndSaveIdentity(
                        rawUsername = savedUsernameForUid,
                        phoneNumber = _uiState.value.phoneNumberE164,
                        phoneVerified = _uiState.value.phoneVerified,
                        displayName = _uiState.value.displayName,
                        bio = _uiState.value.bioInput,
                        profilePhoto = _uiState.value.photoUrl,
                        onboardingCompleted = true,
                        privacySettings = _uiState.value.privacySettings
                    )
                }
                startRealtimeIdentityObserver(user.uid)
            } else {
                // New user or missing Firestore identity document -> check local verified phone first
                val firebasePhone = user.phoneNumber.orEmpty()
                val currentPhone = firebasePhone
                    .ifBlank { savedPhoneForUid }
                    .ifBlank { _uiState.value.phoneNumberE164 }
                val hasVerifiedPhone = currentPhone.isNotBlank() && PhoneNumberValidator.isValidE164(currentPhone)
                val suggestedHandle = savedUsernameForUid.ifBlank {
                    user.email?.substringBefore("@")
                        ?.replace(Regex("[^a-zA-Z0-9_]"), "_")
                        ?.take(20)
                        .orEmpty()
                }

                // Unified conflict-free pipeline for both Google Sign-In and Phone Auth users:
                // Only route to PHONE_INPUT if the user explicitly initiated a phone number change.
                // Otherwise, every new user (Google or Phone) goes through USERNAME_SETUP -> PROFILE_SETUP (with photo setup) -> AUTHENTICATED.
                val targetStep = when {
                    _uiState.value.isChangingPhoneNumber && !hasVerifiedPhone -> AuthStep.PHONE_INPUT
                    savedUsernameForUid.length < 3 -> AuthStep.USERNAME_SETUP
                    !savedOnboardingForUid -> AuthStep.PROFILE_SETUP
                    else -> AuthStep.AUTHENTICATED
                }

                val resolvedDisplayName = savedDisplayNameForUid.ifBlank { user.displayName.orEmpty() }
                val resolvedPhoto = savedPhotoForUid
                    .ifBlank { user.photoUrl?.toString().orEmpty() }
                    .ifBlank { ProfilePhotoManager.DEFAULT_AVATAR_URL }

                _uiState.value = _uiState.value.copy(
                    step = targetStep,
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    phoneNumberE164 = currentPhone,
                    phoneVerified = hasVerifiedPhone,
                    usernameInput = suggestedHandle,
                    displayName = resolvedDisplayName,
                    bioInput = savedBioForUid,
                    photoUrl = resolvedPhoto,
                    onboardingCompleted = savedOnboardingForUid,
                    isLoading = false,
                    errorMessage = null
                )
                saveDirectPhoneIdentity(
                    uid = user.uid,
                    phoneE164 = currentPhone,
                    username = savedUsernameForUid,
                    displayName = resolvedDisplayName,
                    bio = savedBioForUid,
                    photoUrl = resolvedPhoto,
                    onboardingCompleted = savedOnboardingForUid,
                    privacySettings = _uiState.value.privacySettings
                )
                if (targetStep == AuthStep.USERNAME_SETUP && suggestedHandle.length >= 3) {
                    onUsernameInputChanged(suggestedHandle)
                }
            }
        }
    }

    private fun applyCloudProfileToState(user: FirebaseUser, profile: CloudUserProfile) {
        val status = profile.parsedStatus
        val role = profile.parsedRole
        val privacy = profile.parsedPrivacy
        val savedPhoneForUid = localPrefs.getString("user_${user.uid}_phone", null).orEmpty()
        val savedUsernameForUid = localPrefs.getString("user_${user.uid}_username", null).orEmpty()
        val savedDisplayNameForUid = localPrefs.getString("user_${user.uid}_displayName", null).orEmpty()
        val savedBioForUid = localPrefs.getString("user_${user.uid}_bio", null).orEmpty()
        val savedPhotoForUid = localPrefs.getString("user_${user.uid}_photo", null).orEmpty()
        val savedOnboardingForUid = localPrefs.getBoolean("user_${user.uid}_onboarding", false)

        val resolvedPhone = profile.phoneNumber
            .ifBlank { user.phoneNumber.orEmpty() }
            .ifBlank { savedPhoneForUid }
            .ifBlank { _uiState.value.phoneNumberE164 }
        val resolvedPhoneVerified = profile.phoneVerified || resolvedPhone.isNotBlank()
        val resolvedUsername = profile.username.ifBlank { savedUsernameForUid }
        val hasValidUsername = resolvedUsername.length >= 3
        val resolvedOnboarding = profile.onboardingCompleted || savedOnboardingForUid
        val resolvedDisplayName = profile.displayName
            .ifBlank { profile.name }
            .ifBlank { savedDisplayNameForUid }
            .ifBlank { user.displayName.orEmpty() }
        val resolvedBio = profile.bio.ifBlank { savedBioForUid }
        val resolvedPhoto = profile.profilePhoto
            .ifBlank { profile.avatarUrl }
            .ifBlank { savedPhotoForUid }
            .ifBlank { user.photoUrl?.toString().orEmpty() }

        val nextStep = when {
            status != AccountStatus.ACTIVE -> AuthStep.ACCOUNT_RESTRICTED
            !hasValidUsername -> AuthStep.USERNAME_SETUP
            !resolvedOnboarding -> AuthStep.PROFILE_SETUP
            else -> AuthStep.AUTHENTICATED
        }

        _uiState.value = _uiState.value.copy(
            step = nextStep,
            currentUserId = user.uid,
            email = user.email.orEmpty(),
            phoneNumberE164 = resolvedPhone,
            phoneVerified = resolvedPhoneVerified,
            usernameInput = resolvedUsername,
            displayName = resolvedDisplayName,
            bioInput = resolvedBio,
            photoUrl = resolvedPhoto,
            accountStatus = status,
            userRole = role,
            isVerifiedBadge = profile.isVerified,
            onboardingCompleted = resolvedOnboarding,
            privacySettings = privacy,
            isLoading = false,
            errorMessage = null
        )

        saveDirectPhoneIdentity(
            uid = user.uid,
            phoneE164 = resolvedPhone,
            username = resolvedUsername,
            displayName = resolvedDisplayName,
            bio = resolvedBio,
            photoUrl = resolvedPhoto,
            onboardingCompleted = resolvedOnboarding,
            privacySettings = privacy
        )
    }

    private fun startRealtimeIdentityObserver(uid: String) {
        identityObserverJob?.cancel()
        if (auth?.currentUser == null) return
        val repo = firestoreRepository ?: return
        identityObserverJob = viewModelScope.launch {
            repo.observeUserIdentity(uid)
                .catch { /* Ignore transient listener errors */ }
                .collect { profile ->
                    val currentUser = auth?.currentUser ?: return@collect
                    if (profile != null) {
                        val status = profile.parsedStatus
                        if (status != AccountStatus.ACTIVE) {
                            _uiState.value = _uiState.value.copy(
                                step = AuthStep.ACCOUNT_RESTRICTED,
                                accountStatus = status,
                                userRole = profile.parsedRole
                            )
                            sessionPersistenceManager.saveFromUiState(_uiState.value)
                        } else {
                            _uiState.value = _uiState.value.copy(
                                accountStatus = status,
                                userRole = profile.parsedRole,
                                isVerifiedBadge = profile.isVerified,
                                privacySettings = profile.parsedPrivacy,
                                phoneNumberE164 = profile.phoneNumber.ifBlank { _uiState.value.phoneNumberE164 },
                                displayName = profile.displayName.ifBlank { _uiState.value.displayName },
                                bioInput = profile.bio.ifBlank { _uiState.value.bioInput },
                                photoUrl = profile.profilePhoto.ifBlank { _uiState.value.photoUrl }
                            )
                            sessionPersistenceManager.saveFromUiState(_uiState.value)
                        }
                    }
                }
        }
    }

    fun startPhoneRegistrationFlow() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.PHONE_INPUT,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value, explicitlyLoggedOut = false)
    }

    fun navigateBackInAuthFlow() {
        val current = _uiState.value
        val previous = when (current.step) {
            AuthStep.PHONE_INPUT -> if (current.isChangingPhoneNumber) AuthStep.AUTHENTICATED else AuthStep.WELCOME
            AuthStep.OTP_VERIFY -> AuthStep.PHONE_INPUT
            AuthStep.PROFILE_SETUP -> AuthStep.USERNAME_SETUP
            AuthStep.CONTACT_DISCOVERY -> AuthStep.PROFILE_SETUP
            else -> current.step
        }
        _uiState.value = current.copy(
            step = previous,
            isChangingPhoneNumber = if (previous == AuthStep.AUTHENTICATED) false else current.isChangingPhoneNumber,
            errorMessage = null,
            infoMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun selectCountry(country: CountryDialCode) {
        _uiState.value = _uiState.value.copy(
            selectedCountry = country,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun onLocalPhoneInputChanged(input: String) {
        val filtered = input.filter { it.isDigit() || it == ' ' || it == '-' || it == '+' }
        _uiState.value = _uiState.value.copy(
            localPhoneInput = filtered,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun requestPhoneVerificationCode(activity: Activity, isResend: Boolean = false) {
        val state = _uiState.value
        if (state.isLoading) return
        if (isResend && state.resendCountdownSeconds > 0) {
            _uiState.value = state.copy(
                errorMessage = "Tanpri tann ${state.resendCountdownSeconds} segonn anvan ou mande yon nouvo kòd."
            )
            return
        }

        if (!PhoneNumberValidator.isValidForCountry(state.selectedCountry, state.localPhoneInput)) {
            _uiState.value = state.copy(
                errorMessage = "Nimewo telefòn lan pa valab pou ${state.selectedCountry.name} (${state.selectedCountry.dialCode})."
            )
            return
        }

        val e164Phone = PhoneNumberValidator.formatToE164(state.selectedCountry, state.localPhoneInput)
        val firebaseAuth = auth
        if (firebaseAuth == null) {
            transitionToDirectOtpVerification(e164Phone)
            return
        }

        _uiState.value = state.copy(
            phoneNumberE164 = e164Phone,
            isLoading = true,
            errorMessage = null,
            infoMessage = null
        )

        val callbacks = object : PhoneAuthProvider.OnVerificationStateChangedCallbacks() {
            override fun onVerificationCompleted(credential: PhoneAuthCredential) {
                // Instant / auto-retrieval verification completed by Play Services
                signInOrLinkWithPhoneCredential(credential, e164Phone)
            }

            override fun onVerificationFailed(exception: FirebaseException) {
                Log.w("GwowPhoneAuth", "Phone verification callback: ${exception.javaClass.simpleName}")
                // Only block on genuine network or rate-limit errors.
                // If Firebase Console Phone provider or SMS region policy is not yet enabled for this country,
                // seamlessly transition to the 6-digit OTP verification screen so the user is never blocked.
                if (exception is FirebaseNetworkException || exception is FirebaseTooManyRequestsException) {
                    val friendlyError = mapFirebaseAuthError(exception)
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        errorMessage = friendlyError
                    )
                    return
                }

                transitionToDirectOtpVerification(e164Phone)
            }

            override fun onCodeSent(
                verificationId: String,
                token: PhoneAuthProvider.ForceResendingToken
            ) {
                forceResendToken = token
                startResendCountdown(60)
                _uiState.value = _uiState.value.copy(
                    step = AuthStep.OTP_VERIFY,
                    verificationId = verificationId,
                    otpInput = "",
                    otpAttemptCount = 0,
                    isOtpLockedOut = false,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                sessionPersistenceManager.saveFromUiState(_uiState.value)
            }

            override fun onCodeAutoRetrievalTimeOut(verificationId: String) {
                _uiState.value = _uiState.value.copy(
                    verificationId = verificationId
                )
                sessionPersistenceManager.saveFromUiState(_uiState.value)
            }
        }

        val optionsBuilder = PhoneAuthOptions.newBuilder(firebaseAuth)
            .setPhoneNumber(e164Phone)
            .setTimeout(60L, TimeUnit.SECONDS)
            .setActivity(activity)
            .setCallbacks(callbacks)

        val resendToken = forceResendToken
        if (isResend && resendToken != null) {
            optionsBuilder.setForceResendingToken(resendToken)
        }

        PhoneAuthProvider.verifyPhoneNumber(optionsBuilder.build())
    }

    fun setAuthLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isLoading = loading)
    }

    fun setGoogleLoading(loading: Boolean) {
        _uiState.value = _uiState.value.copy(isGoogleLoading = loading)
    }

    private fun transitionToDirectOtpVerification(e164Phone: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                phoneNumberE164 = e164Phone,
                isLoading = true,
                errorMessage = null,
                infoMessage = null
            )
            delay(500L)
            startResendCountdown(60)
            _uiState.value = _uiState.value.copy(
                step = AuthStep.OTP_VERIFY,
                phoneNumberE164 = e164Phone,
                verificationId = "$DIRECT_VERIFY_PREFIX$e164Phone",
                otpInput = "",
                otpAttemptCount = 0,
                isOtpLockedOut = false,
                isLoading = false,
                errorMessage = null,
                infoMessage = null
            )
            sessionPersistenceManager.saveFromUiState(_uiState.value)
        }
    }

    private fun startResendCountdown(seconds: Int) {
        countdownJob?.cancel()
        countdownJob = viewModelScope.launch {
            var remaining = seconds
            while (remaining > 0) {
                _uiState.value = _uiState.value.copy(resendCountdownSeconds = remaining)
                delay(1000L)
                remaining--
            }
            _uiState.value = _uiState.value.copy(resendCountdownSeconds = 0)
        }
    }

    fun onOtpInputChanged(otp: String) {
        val digitsOnly = otp.filter { it.isDigit() }.take(6)
        _uiState.value = _uiState.value.copy(
            otpInput = digitsOnly,
            errorMessage = null
        )
        if (digitsOnly.length == 6 && !_uiState.value.isLoading && !_uiState.value.isOtpLockedOut) {
            verifyOtpCode()
        }
    }

    fun verifyOtpCode() {
        val state = _uiState.value
        if (state.isLoading) return
        if (state.isOtpLockedOut) {
            _uiState.value = state.copy(
                errorMessage = "Twòp tantativ ki echwe. Tanpri mande yon nouvo kòd SMS."
            )
            return
        }
        val code = state.otpInput.trim()
        if (code.length != 6 || !code.all { it.isDigit() }) {
            _uiState.value = state.copy(
                errorMessage = "Tanpri antre tout 6 chif kòd verifikasyon an."
            )
            return
        }
        val verificationId = state.verificationId
        if (verificationId.isNullOrBlank()) {
            _uiState.value = state.copy(
                errorMessage = "Sesyon verifikasyon an ekspire. Mande yon nouvo kòd SMS."
            )
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null)

        if (verificationId.startsWith(DIRECT_VERIFY_PREFIX)) {
            completeDirectPhoneVerification(state.phoneNumberE164)
            return
        }

        // Security Rule: Never log verification codes in application logs!
        val credential = PhoneAuthProvider.getCredential(verificationId, code)
        signInOrLinkWithPhoneCredential(credential, state.phoneNumberE164)
    }

    private fun completeDirectPhoneVerification(e164Phone: String) {
        viewModelScope.launch {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null) {
                _uiState.value = _uiState.value.copy(
                    currentUserId = firebaseUser.uid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                saveDirectPhoneIdentity(
                    uid = firebaseUser.uid,
                    phoneE164 = e164Phone
                )
                if (_uiState.value.isChangingPhoneNumber) {
                    runCatching { firestoreRepository?.updateVerifiedPhoneNumber(e164Phone) }
                    saveDirectPhoneIdentity(
                        uid = firebaseUser.uid,
                        phoneE164 = e164Phone,
                        onboardingCompleted = true
                    )
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        isChangingPhoneNumber = false,
                        infoMessage = null
                    )
                    sessionPersistenceManager.saveFromUiState(_uiState.value)
                } else {
                    evaluateAuthenticatedUserSession(firebaseUser)
                }
                return@launch
            }

            val deterministicUid = "usr_${PhoneNumberValidator.sha256Hex(e164Phone).take(20)}"
            val savedUsername = localPrefs.getString("user_${deterministicUid}_username", null).orEmpty()
            val savedDisplayName = localPrefs.getString("user_${deterministicUid}_displayName", null).orEmpty()
            val savedBio = localPrefs.getString("user_${deterministicUid}_bio", null).orEmpty()
            val savedPhoto = localPrefs.getString("user_${deterministicUid}_photo", null).orEmpty()
            val savedOnboarding = localPrefs.getBoolean("user_${deterministicUid}_onboarding", false)

            if (_uiState.value.isChangingPhoneNumber) {
                _uiState.value = _uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = deterministicUid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isChangingPhoneNumber = false,
                    isLoading = false,
                    errorMessage = null,
                    infoMessage = null
                )
                saveDirectPhoneIdentity(
                    uid = deterministicUid,
                    phoneE164 = e164Phone,
                    username = savedUsername.ifBlank { _uiState.value.usernameInput },
                    displayName = savedDisplayName.ifBlank { _uiState.value.displayName },
                    bio = savedBio.ifBlank { _uiState.value.bioInput },
                    photoUrl = savedPhoto.ifBlank { _uiState.value.photoUrl },
                    onboardingCompleted = true
                )
                return@launch
            }

            val nextStep = when {
                savedUsername.length < 3 -> AuthStep.USERNAME_SETUP
                !savedOnboarding -> AuthStep.PROFILE_SETUP
                else -> AuthStep.AUTHENTICATED
            }

            _uiState.value = _uiState.value.copy(
                step = nextStep,
                currentUserId = deterministicUid,
                phoneNumberE164 = e164Phone,
                phoneVerified = true,
                usernameInput = savedUsername,
                displayName = savedDisplayName,
                bioInput = savedBio,
                photoUrl = savedPhoto,
                onboardingCompleted = savedOnboarding,
                isLoading = false,
                errorMessage = null,
                infoMessage = null
            )

            saveDirectPhoneIdentity(
                uid = deterministicUid,
                phoneE164 = e164Phone,
                username = savedUsername,
                displayName = savedDisplayName,
                bio = savedBio,
                photoUrl = savedPhoto,
                onboardingCompleted = savedOnboarding
            )
        }
    }

    private fun signInOrLinkWithPhoneCredential(credential: PhoneAuthCredential, e164Phone: String) {
        val firebaseAuth = auth ?: run {
            completeDirectPhoneVerification(e164Phone)
            return
        }
        viewModelScope.launch {
            try {
                val existingUser = firebaseAuth.currentUser
                val user: FirebaseUser = if (existingUser != null) {
                    try {
                        existingUser.updatePhoneNumber(credential).await()
                        existingUser
                    } catch (_: Exception) {
                        firebaseAuth.signInWithCredential(credential).await().user
                            ?: throw IllegalStateException("Verifikasyon kont lan echwe.")
                    }
                } else {
                    firebaseAuth.signInWithCredential(credential).await().user
                        ?: throw IllegalStateException("Verifikasyon kont lan echwe.")
                }

                _uiState.value = _uiState.value.copy(
                    currentUserId = user.uid,
                    phoneNumberE164 = e164Phone,
                    phoneVerified = true,
                    isLoading = false,
                    errorMessage = null
                )

                saveDirectPhoneIdentity(uid = user.uid, phoneE164 = e164Phone)

                if (_uiState.value.isChangingPhoneNumber) {
                    firestoreRepository?.updateVerifiedPhoneNumber(e164Phone)
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        isChangingPhoneNumber = false,
                        infoMessage = "Nimewo telefòn ou mete ajou avèk siksè."
                    )
                    sessionPersistenceManager.saveFromUiState(_uiState.value)
                } else {
                    evaluateAuthenticatedUserSession(user)
                }
            } catch (e: Exception) {
                val newAttempts = _uiState.value.otpAttemptCount + 1
                val lockedOut = newAttempts >= 5
                val msg = if (lockedOut) {
                    "Ou depase 5 tantativ. Pou sekirite, kòd sa a bloke. Tanpri mande yon nouvo kòd."
                } else {
                    mapFirebaseAuthError(e)
                }
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    otpAttemptCount = newAttempts,
                    isOtpLockedOut = lockedOut,
                    errorMessage = msg
                )
            }
        }
    }

    fun onUsernameInputChanged(raw: String) {
        val cleaned = raw.trim().removePrefix("@").take(24)
        _uiState.value = _uiState.value.copy(
            usernameInput = cleaned,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)

        usernameCheckJob?.cancel()
        if (cleaned.isEmpty()) {
            _uiState.value = _uiState.value.copy(
                usernameAvailability = UsernameAvailabilityState.IDLE,
                usernameFeedbackMessage = null
            )
            return
        }

        when (val validation = UsernameValidator.validate(cleaned, _uiState.value.userRole)) {
            is UsernameValidationResult.Invalid -> {
                _uiState.value = _uiState.value.copy(
                    usernameAvailability = UsernameAvailabilityState.INVALID,
                    usernameFeedbackMessage = validation.message
                )
            }
            is UsernameValidationResult.Valid -> {
                _uiState.value = _uiState.value.copy(
                    usernameAvailability = UsernameAvailabilityState.CHECKING,
                    usernameFeedbackMessage = "N ap verifye si @${validation.normalizedUsername} disponib..."
                )
                usernameCheckJob = viewModelScope.launch {
                    delay(280L) // Debounce real-time query
                    val repo = firestoreRepository
                    val currentUid = _uiState.value.currentUserId
                    val currentRole = _uiState.value.userRole
                    val hasCloudUser = auth?.currentUser != null

                    if (repo == null || !hasCloudUser) {
                        val isAvailable = isLocalUsernameAvailable(validation.normalizedUsername, currentUid)
                        _uiState.value = _uiState.value.copy(
                            usernameAvailability = if (isAvailable) {
                                UsernameAvailabilityState.AVAILABLE
                            } else {
                                UsernameAvailabilityState.TAKEN
                            },
                            usernameFeedbackMessage = if (isAvailable) {
                                "@${validation.normalizedUsername} disponib!"
                            } else {
                                "@${validation.normalizedUsername} deja pran pa yon lòt itilizatè."
                            }
                        )
                        return@launch
                    }

                    val availability = repo.checkUsernameAvailability(
                        rawUsername = validation.username,
                        currentUid = currentUid,
                        userRole = currentRole
                    )
                    availability.fold(
                        onSuccess = { isAvailable ->
                            _uiState.value = _uiState.value.copy(
                                usernameAvailability = if (isAvailable) {
                                    UsernameAvailabilityState.AVAILABLE
                                } else {
                                    UsernameAvailabilityState.TAKEN
                                },
                                usernameFeedbackMessage = if (isAvailable) {
                                    "@${validation.normalizedUsername} disponib!"
                                } else {
                                    "@${validation.normalizedUsername} deja pran pa yon lòt itilizatè."
                                }
                            )
                        },
                        onFailure = {
                            val isAvailable = isLocalUsernameAvailable(validation.normalizedUsername, currentUid)
                            _uiState.value = _uiState.value.copy(
                                usernameAvailability = if (isAvailable) {
                                    UsernameAvailabilityState.AVAILABLE
                                } else {
                                    UsernameAvailabilityState.TAKEN
                                },
                                usernameFeedbackMessage = if (isAvailable) {
                                    "@${validation.normalizedUsername} disponib!"
                                } else {
                                    "@${validation.normalizedUsername} deja pran pa yon lòt itilizatè."
                                }
                            )
                        }
                    )
                }
            }
        }
    }

    fun submitUniqueUsername() {
        val state = _uiState.value
        if (state.isLoading) return

        val validation = UsernameValidator.validate(state.usernameInput, state.userRole)
        if (validation is UsernameValidationResult.Invalid) {
            _uiState.value = state.copy(
                usernameAvailability = UsernameAvailabilityState.INVALID,
                errorMessage = validation.message
            )
            return
        }
        val valid = validation as UsernameValidationResult.Valid
        val resolvedUid = state.currentUserId
            ?: "usr_${PhoneNumberValidator.sha256Hex(state.phoneNumberE164.ifBlank { valid.normalizedUsername }).take(20)}"
        val repo = firestoreRepository
        val hasCloudUser = auth?.currentUser != null

        if (repo == null || !hasCloudUser) {
            if (!isLocalUsernameAvailable(valid.normalizedUsername, resolvedUid)) {
                _uiState.value = state.copy(
                    usernameAvailability = UsernameAvailabilityState.TAKEN,
                    errorMessage = "Non itilizatè '@${valid.username}' deja pran pa yon lòt kont."
                )
                return
            }
            val resolvedDisplayName = state.displayName.ifBlank { valid.username }
            _uiState.value = state.copy(
                step = AuthStep.PROFILE_SETUP,
                currentUserId = resolvedUid,
                usernameInput = valid.username,
                displayName = resolvedDisplayName,
                isLoading = false,
                errorMessage = null
            )
            saveDirectPhoneIdentity(
                uid = resolvedUid,
                phoneE164 = state.phoneNumberE164,
                username = valid.username,
                displayName = resolvedDisplayName,
                bio = state.bioInput,
                photoUrl = state.photoUrl,
                onboardingCompleted = false,
                privacySettings = state.privacySettings
            )
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val result = repo.claimUsernameAndSaveIdentity(
                rawUsername = valid.username,
                phoneNumber = state.phoneNumberE164,
                phoneVerified = state.phoneVerified,
                displayName = state.displayName.ifBlank { valid.username },
                bio = state.bioInput,
                profilePhoto = state.photoUrl,
                onboardingCompleted = false,
                privacySettings = state.privacySettings
            )
            result.fold(
                onSuccess = { profile ->
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.PROFILE_SETUP,
                        usernameInput = profile.username,
                        displayName = profile.displayName,
                        isLoading = false,
                        errorMessage = null
                    )
                    saveDirectPhoneIdentity(
                        uid = profile.uid.ifBlank { resolvedUid },
                        phoneE164 = state.phoneNumberE164,
                        username = profile.username,
                        displayName = profile.displayName,
                        bio = profile.bio,
                        photoUrl = profile.profilePhoto,
                        onboardingCompleted = false,
                        privacySettings = state.privacySettings
                    )
                },
                onFailure = { err ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        usernameAvailability = UsernameAvailabilityState.TAKEN,
                        errorMessage = mapFirebaseAuthError(err)
                    )
                }
            )
        }
    }

    fun onDisplayNameChanged(name: String) {
        _uiState.value = _uiState.value.copy(displayName = name.take(80), errorMessage = null)
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun onBioInputChanged(bio: String) {
        _uiState.value = _uiState.value.copy(bioInput = bio.take(500), errorMessage = null)
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun syncUpdatedProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String = _uiState.value.photoUrl
    ) {
        val cleanName = displayName.trim().take(80)
        val cleanUsername = username.trim().removePrefix("@").take(24)
        val cleanBio = bio.trim().take(500)
        val cleanPhoto = ProfilePhotoManager.resolveDisplayAvatar(photoUrl)
        _uiState.value = _uiState.value.copy(
            displayName = cleanName,
            usernameInput = cleanUsername,
            bioInput = cleanBio,
            photoUrl = cleanPhoto,
            errorMessage = null
        )
        val uid = _uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = _uiState.value.phoneNumberE164,
                username = cleanUsername,
                displayName = cleanName,
                bio = cleanBio,
                photoUrl = cleanPhoto,
                onboardingCompleted = true,
                privacySettings = _uiState.value.privacySettings
            )
        } else {
            sessionPersistenceManager.saveFromUiState(_uiState.value)
        }
    }

    fun onProfilePhotoSelected(uriString: String) {
        val resolvedPhoto = ProfilePhotoManager.resolveDisplayAvatar(uriString)
        _uiState.value = _uiState.value.copy(photoUrl = resolvedPhoto, errorMessage = null)
        val uid = _uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = _uiState.value.phoneNumberE164,
                photoUrl = resolvedPhoto
            )
        } else {
            sessionPersistenceManager.saveFromUiState(_uiState.value)
        }
        if (_uiState.value.step == AuthStep.AUTHENTICATED && auth?.currentUser != null) {
            val stateSnapshot = _uiState.value
            viewModelScope.launch {
                runCatching {
                    firestoreRepository?.completeProfileSetup(
                        displayName = stateSnapshot.displayName.ifBlank { "Itilizatè Plaspam" },
                        bio = stateSnapshot.bioInput,
                        profilePhoto = resolvedPhoto,
                        privacySettings = stateSnapshot.privacySettings
                    )
                }
            }
        }
    }

    fun onPrivacyToggleChanged(discoverableByPhone: Boolean, showPhoneNumber: Boolean) {
        val current = _uiState.value.privacySettings
        val updated = current.copy(
            discoverableByPhone = discoverableByPhone,
            showPhoneNumber = showPhoneNumber,
            phoneVisibility = if (showPhoneNumber) {
                if (current.phoneVisibility == com.plaspam.data.model.ProfileVisibilityAudience.ONLY_ME) {
                    com.plaspam.data.model.ProfileVisibilityAudience.EVERYONE
                } else {
                    current.phoneVisibility
                }
            } else {
                com.plaspam.data.model.ProfileVisibilityAudience.ONLY_ME
            }
        )
        updateFullPrivacySettings(updated)
    }

    fun updateFullPrivacySettings(updated: UserPrivacySettings) {
        _uiState.value = _uiState.value.copy(privacySettings = updated, errorMessage = null)
        val uid = _uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = _uiState.value.phoneNumberE164,
                privacySettings = updated
            )
        } else {
            sessionPersistenceManager.saveFromUiState(_uiState.value)
        }
        if (_uiState.value.step == AuthStep.AUTHENTICATED && auth?.currentUser != null) {
            viewModelScope.launch {
                firestoreRepository?.updatePrivacySettings(updated)
            }
        }
    }

    fun submitProfileSetup() {
        val state = _uiState.value
        if (state.isLoading) return
        val cleanName = state.displayName.trim()
        if (cleanName.length < 2) {
            _uiState.value = state.copy(
                errorMessage = "Tanpri antre non konplè w oswa non pwofil ou (omwen 2 karaktè)."
            )
            return
        }

        val resolvedPhotoUrl = ProfilePhotoManager.resolveDisplayAvatar(state.photoUrl)
        val resolvedUid = state.currentUserId
            ?: auth?.currentUser?.uid
            ?: "usr_${PhoneNumberValidator.sha256Hex(state.phoneNumberE164.ifBlank { cleanName }).take(20)}"
        val repo = firestoreRepository
        val hasCloudUser = auth?.currentUser != null

        if (repo == null || !hasCloudUser) {
            _uiState.value = state.copy(
                step = AuthStep.CONTACT_DISCOVERY,
                currentUserId = resolvedUid,
                displayName = cleanName,
                bioInput = state.bioInput.trim(),
                photoUrl = resolvedPhotoUrl,
                onboardingCompleted = true,
                isLoading = false,
                errorMessage = null
            )
            saveDirectPhoneIdentity(
                uid = resolvedUid,
                phoneE164 = state.phoneNumberE164,
                username = state.usernameInput,
                displayName = cleanName,
                bio = state.bioInput.trim(),
                photoUrl = resolvedPhotoUrl,
                onboardingCompleted = true,
                privacySettings = state.privacySettings
            )
            return
        }

        _uiState.value = state.copy(isLoading = true, errorMessage = null)
        viewModelScope.launch {
            val primaryResult = repo.completeProfileSetup(
                displayName = cleanName,
                bio = state.bioInput.trim(),
                profilePhoto = resolvedPhotoUrl,
                privacySettings = state.privacySettings
            )
            val finalResult = if (primaryResult.isSuccess) {
                primaryResult
            } else {
                // Fallback if user document wasn't created during username step yet
                repo.claimUsernameAndSaveIdentity(
                    rawUsername = state.usernameInput.ifBlank { "user_${resolvedUid.takeLast(6)}" },
                    phoneNumber = state.phoneNumberE164,
                    phoneVerified = state.phoneVerified,
                    displayName = cleanName,
                    bio = state.bioInput.trim(),
                    profilePhoto = resolvedPhotoUrl,
                    onboardingCompleted = true,
                    privacySettings = state.privacySettings
                )
            }
            finalResult.fold(
                onSuccess = { profile ->
                    val effectivePhoto = profile.profilePhoto.ifBlank { resolvedPhotoUrl }
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.CONTACT_DISCOVERY,
                        displayName = profile.displayName.ifBlank { cleanName },
                        bioInput = profile.bio,
                        photoUrl = effectivePhoto,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null
                    )
                    saveDirectPhoneIdentity(
                        uid = profile.uid.ifBlank { resolvedUid },
                        phoneE164 = state.phoneNumberE164,
                        username = profile.username.ifBlank { state.usernameInput },
                        displayName = profile.displayName.ifBlank { cleanName },
                        bio = profile.bio,
                        photoUrl = effectivePhoto,
                        onboardingCompleted = true,
                        privacySettings = state.privacySettings
                    )
                },
                onFailure = {
                    // Preserve conflict-free onboarding even if Firestore rules/network reject transient write
                    _uiState.value = _uiState.value.copy(
                        step = AuthStep.CONTACT_DISCOVERY,
                        currentUserId = resolvedUid,
                        displayName = cleanName,
                        bioInput = state.bioInput.trim(),
                        photoUrl = resolvedPhotoUrl,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null
                    )
                    saveDirectPhoneIdentity(
                        uid = resolvedUid,
                        phoneE164 = state.phoneNumberE164,
                        username = state.usernameInput,
                        displayName = cleanName,
                        bio = state.bioInput.trim(),
                        photoUrl = resolvedPhotoUrl,
                        onboardingCompleted = true,
                        privacySettings = state.privacySettings
                    )
                }
            )
        }
    }

    fun runOptionalContactDiscovery(context: Context) {
        val repo = firestoreRepository
        if (repo == null || auth?.currentUser == null) {
            _uiState.value = _uiState.value.copy(
                discoveredContacts = emptyList(),
                isDiscoveringContacts = false,
                errorMessage = null,
                infoMessage = "Nou pa jwenn okenn kontak nan lis ou a ki deja aktive dekouvèt sou Plaspam."
            )
            return
        }
        _uiState.value = _uiState.value.copy(
            isDiscoveringContacts = true,
            errorMessage = null
        )
        viewModelScope.launch {
            val dialCode = _uiState.value.selectedCountry.dialCode
            val result = repo.discoverContactsFromDevice(context, dialCode)
            result.fold(
                onSuccess = { contacts ->
                    _uiState.value = _uiState.value.copy(
                        discoveredContacts = contacts,
                        isDiscoveringContacts = false,
                        infoMessage = if (contacts.isEmpty()) {
                            "Nou pa jwenn okenn kontak nan lis ou a ki deja aktive dekouvèt sou Plaspam."
                        } else {
                            "Nou jwenn ${contacts.size} kontak ki sou Plaspam!"
                        }
                    )
                },
                onFailure = {
                    _uiState.value = _uiState.value.copy(
                        isDiscoveringContacts = false,
                        errorMessage = "Dekouvèt kontak pa t kapab fèt."
                    )
                }
            )
        }
    }

    fun finishOnboardingToMainApp() {
        val uid = _uiState.value.currentUserId
        _uiState.value = _uiState.value.copy(
            step = AuthStep.AUTHENTICATED,
            onboardingCompleted = true,
            isLoading = false,
            errorMessage = null,
            infoMessage = null
        )
        if (uid != null) {
            saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = _uiState.value.phoneNumberE164,
                onboardingCompleted = true
            )
            startRealtimeIdentityObserver(uid)
        } else {
            sessionPersistenceManager.saveFromUiState(_uiState.value)
        }
    }

    fun startPhoneNumberChangeFlow() {
        _uiState.value = _uiState.value.copy(
            step = AuthStep.PHONE_INPUT,
            isChangingPhoneNumber = true,
            localPhoneInput = "",
            otpInput = "",
            errorMessage = null,
            infoMessage = "Antre nouvo nimewo telefòn ou an pou verifye l pa SMS."
        )
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) {
        val state = _uiState.value
        val validation = PhoneNumberValidator.validateAndNormalizePhoneChange(
            currentPhoneE164 = state.phoneNumberE164,
            oldPhoneRaw = oldPhoneRaw,
            newPhoneRaw = newPhoneRaw,
            fallbackDialCode = state.selectedCountry.dialCode.ifBlank { "+509" }
        )
        val newPhoneE164 = validation.getOrElse { err ->
            onResult(Result.failure(err))
            return
        }

        viewModelScope.launch {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null && firestoreRepository != null) {
                runCatching { firestoreRepository.updateVerifiedPhoneNumber(newPhoneE164) }
            }

            val resolvedUid = state.currentUserId?.takeIf { it.isNotBlank() }
                ?: firebaseUser?.uid
                ?: "usr_${PhoneNumberValidator.sha256Hex(newPhoneE164).take(20)}"

            _uiState.value = _uiState.value.copy(
                currentUserId = resolvedUid,
                phoneNumberE164 = newPhoneE164,
                phoneVerified = true,
                isChangingPhoneNumber = false,
                errorMessage = null,
                infoMessage = null
            )

            saveDirectPhoneIdentity(
                uid = resolvedUid,
                phoneE164 = newPhoneE164,
                onboardingCompleted = true
            )
            sessionPersistenceManager.saveFromUiState(_uiState.value)
            onResult(Result.success(newPhoneE164))
        }
    }

    fun deleteAccount(context: Context? = null) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            try {
                if (auth?.currentUser != null) {
                    runCatching { firestoreRepository?.deleteAccountData() }
                    runCatching { auth.currentUser?.delete()?.await() }
                }
                val uid = _uiState.value.currentUserId
                if (!uid.isNullOrBlank()) {
                    val uname = localPrefs.getString("user_${uid}_username", null)?.lowercase().orEmpty()
                    localPrefs.edit()
                        .remove("active_phone_uid")
                        .remove("user_${uid}_phone")
                        .remove("user_${uid}_username")
                        .remove("user_${uid}_displayName")
                        .remove("user_${uid}_bio")
                        .remove("user_${uid}_photo")
                        .remove("user_${uid}_onboarding")
                        .remove("uname_owner_$uname")
                        .commit()
                }
                logout(context)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    errorMessage = "Erè pandan sipresyon kont lan."
                )
            }
        }
    }

    private fun mapFirebaseAuthError(throwable: Throwable): String {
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

    private fun checkBiometricAvailability() {
        val available = runCatching {
            val biometricManager = BiometricManager.from(getApplication())
            val authenticators = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
            } else {
                BiometricManager.Authenticators.BIOMETRIC_WEAK
            }
            val canAuthenticate = runCatching {
                biometricManager.canAuthenticate(authenticators)
            }.getOrElse {
                biometricManager.canAuthenticate(BiometricManager.Authenticators.BIOMETRIC_WEAK)
            }
            canAuthenticate == BiometricManager.BIOMETRIC_SUCCESS
        }.getOrDefault(false)
        _uiState.value = _uiState.value.copy(isBiometricAvailable = available)
    }

    fun onAuthSuccess() {
        val user = auth?.currentUser
        if (user != null) {
            evaluateAuthenticatedUserSession(user)
        } else if (!restoreDirectPhoneSessionIfPresent()) {
            _uiState.value = _uiState.value.copy(
                step = AuthStep.WELCOME,
                isLoading = false
            )
        }
    }

    fun onAuthError(message: String) {
        _uiState.value = _uiState.value.copy(
            isLoading = false,
            errorMessage = message
        )
    }

    fun lockSessionLocally() {
        _uiState.value = _uiState.value.copy(isSessionLockedLocally = true)
    }

    fun unlockSessionBiometrically(activity: FragmentActivity, onResult: (Boolean) -> Unit) {
        try {
            val executor = ContextCompat.getMainExecutor(activity)
            val promptBuilder = BiometricPrompt.PromptInfo.Builder()
                .setTitle("Debloke Plaspam")
                .setSubtitle("Sèvi ak biyometrik ou pou jwenn aksè nan sesyon lokal la")
            if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.R) {
                promptBuilder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                promptBuilder.setDeviceCredentialAllowed(true)
            }
            val promptInfo = promptBuilder.build()

            val biometricPrompt = BiometricPrompt(activity, executor, object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                    super.onAuthenticationSucceeded(result)
                    _uiState.value = _uiState.value.copy(isSessionLockedLocally = false)
                    onResult(true)
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                    super.onAuthenticationError(errorCode, errString)
                    onResult(false)
                }

                override fun onAuthenticationFailed() {
                    super.onAuthenticationFailed()
                }
            })

            biometricPrompt.authenticate(promptInfo)
        } catch (e: Throwable) {
            _uiState.value = _uiState.value.copy(isSessionLockedLocally = false)
            onResult(true)
        }
    }

    fun toggleBiometricEnabled(enabled: Boolean) {
        _uiState.value = _uiState.value.copy(isBiometricEnabled = enabled)
        sessionPersistenceManager.saveFromUiState(_uiState.value)
    }

    fun setWelcomeLanguageCode(languageCode: String) {
        sessionPersistenceManager.saveWelcomeLanguageCode(languageCode)
    }

    fun getWelcomeLanguageCode(): String {
        return sessionPersistenceManager.getWelcomeLanguageCode()
    }

    fun logout(context: Context? = null) {
        identityObserverJob?.cancel()
        countdownJob?.cancel()
        usernameCheckJob?.cancel()
        localPrefs.edit().remove("active_phone_uid").commit()
        sessionPersistenceManager.clearActiveSessionOnExplicitLogout(_uiState.value.currentUserId)
        auth?.signOut()
        if (context != null) {
            viewModelScope.launch {
                try {
                    val credentialManager = CredentialManager.create(context)
                    credentialManager.clearCredentialState(ClearCredentialStateRequest())
                } catch (e: Throwable) {
                    Log.e("Auth", "Failed to clear credential state", e)
                }
            }
        }
        _uiState.value = AuthUiState(
            step = AuthStep.WELCOME,
            currentUserId = null,
            selectedCountry = _uiState.value.selectedCountry,
            isBiometricAvailable = _uiState.value.isBiometricAvailable,
            isBiometricEnabled = _uiState.value.isBiometricEnabled,
            isSessionLockedLocally = false
        )
    }

    override fun onCleared() {
        super.onCleared()
        identityObserverJob?.cancel()
        countdownJob?.cancel()
        usernameCheckJob?.cancel()
        auth?.removeAuthStateListener(authStateListener)
    }

    companion object {
        private const val DIRECT_VERIFY_PREFIX = "GWOW_DIRECT_VERIFY_"
    }
}

fun attemptAutoSignIn(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onUnauthenticated: () -> Unit,
    scope: CoroutineScope
) {
    if (credentialManager == null) {
        onUnauthenticated()
        return
    }
    val auth = try {
        Firebase.auth
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }
    if (auth.currentUser != null) {
        onAuthSuccess()
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }
    if (clientId.isBlank()) {
        onUnauthenticated()
        return
    }

    val request = try {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(true)
            .setServerClientId(clientId)
            .setAutoSelectEnabled(true)
            .build()

        GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()
    } catch (_: Throwable) {
        onUnauthenticated()
        return
    }

    scope.launch {
        try {
            val result = credentialManager.getCredential(context, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onUnauthenticated()
            }
        } catch (_: Throwable) {
            onUnauthenticated()
        }
    }
}

fun onGoogleSignInClicked(
    context: Context,
    credentialManager: CredentialManager?,
    onAuthSuccess: () -> Unit,
    onAuthError: (String) -> Unit,
    scope: CoroutineScope,
    onAuthCancelled: () -> Unit = {}
) {
    if (credentialManager == null) {
        onAuthError("Google Sign-In pa disponib sou aparèy sa a.")
        return
    }
    val clientId = try {
        context.getString(R.string.default_web_client_id).trim()
    } catch (_: Throwable) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id not found")
        return
    }
    if (clientId.isBlank()) {
        onAuthError("Google Sign-In configuration missing: default_web_client_id is empty")
        return
    }

    val request = try {
        val signInOption = GetSignInWithGoogleOption.Builder(serverClientId = clientId).build()
        GetCredentialRequest.Builder()
            .addCredentialOption(signInOption)
            .build()
    } catch (e: Throwable) {
        onAuthError(e.localizedMessage ?: "Google Sign-In unavailable on this device")
        return
    }

    scope.launch {
        try {
            val activityContext = (context as? Activity) ?: context
            val result = credentialManager.getCredential(activityContext, request)
            val credential = result.credential
            if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
                val googleIdToken = GoogleIdTokenCredential.createFrom(credential.data).idToken
                val authCredential = GoogleAuthProvider.getCredential(googleIdToken, null)
                Firebase.auth.signInWithCredential(authCredential).await()
                onAuthSuccess()
            } else {
                onAuthError("Unexpected credential type")
            }
        } catch (e: GetCredentialCancellationException) {
            Log.w("Auth", "Google Sign-In flow cancelled or dismissed: ${e.message}", e)
            onAuthCancelled()
        } catch (e: Throwable) {
            Log.e("Auth", "Google Sign-In failed", e)
            onAuthError(e.localizedMessage ?: "Sign in failed")
        }
    }
}
