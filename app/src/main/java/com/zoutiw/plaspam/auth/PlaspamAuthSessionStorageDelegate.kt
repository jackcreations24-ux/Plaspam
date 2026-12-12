package com.zoutiw.plaspam.auth

import android.content.SharedPreferences
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.zoutiw.plaspam.data.model.AccountStatus
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.SUPPORTED_COUNTRIES
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.util.ProfilePhotoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

internal class PlaspamAuthSessionStorageDelegate(
    private val auth: FirebaseAuth?,
    private val firestoreRepository: PlaspamFirestoreRepository?,
    private val localPrefs: SharedPreferences,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope,
    private val onSuggestUsername: (String) -> Unit
) {
    private var identityObserverJob: Job? = null
    private var evaluateSessionJob: Job? = null
    private var evaluatingUid: String? = null
    var cachedInitialSnapshot: PersistedSessionSnapshot? = null

    fun buildInitialAuthUiState(): AuthUiState {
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

    fun restoreDirectPhoneSessionIfPresent(
        preloadedSnapshot: PersistedSessionSnapshot? = null
    ): Boolean {
        val snapshot = preloadedSnapshot ?: sessionPersistenceManager.reconcileAndLoadSnapshot()
        if (snapshot != null && !snapshot.explicitlyLoggedOut && snapshot.hasResumableOnboardingOrAuthProgress) {
            val nextStep = snapshot.resolveEffectiveAuthStep()
            uiState.value = uiState.value.copy(
                step = nextStep,
                currentUserId = snapshot.uid.ifBlank { null },
                email = snapshot.email.ifBlank { uiState.value.email },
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

        uiState.value = uiState.value.copy(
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
        sessionPersistenceManager.saveFromUiState(uiState.value)
        return true
    }

    fun saveDirectPhoneIdentity(
        uid: String,
        phoneE164: String,
        username: String = uiState.value.usernameInput,
        displayName: String = uiState.value.displayName,
        bio: String = uiState.value.bioInput,
        photoUrl: String = uiState.value.photoUrl,
        onboardingCompleted: Boolean = uiState.value.onboardingCompleted,
        privacySettings: UserPrivacySettings = uiState.value.privacySettings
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

        val stateSnapshot = uiState.value.copy(
            currentUserId = uid,
            phoneNumberE164 = phoneE164.ifBlank { uiState.value.phoneNumberE164 },
            phoneVerified = phoneE164.isNotBlank() || uiState.value.phoneVerified,
            usernameInput = username.trim(),
            displayName = displayName.trim(),
            bioInput = bio.trim(),
            photoUrl = photoUrl.trim(),
            onboardingCompleted = onboardingCompleted,
            privacySettings = privacySettings
        )
        sessionPersistenceManager.saveFromUiState(stateSnapshot, explicitlyLoggedOut = false)
    }

    fun isLocalUsernameAvailable(normalizedUsername: String, currentUid: String?): Boolean {
        val owner = localPrefs.getString("uname_owner_$normalizedUsername", null)
        return owner == null || (currentUid != null && owner == currentUid)
    }

    fun evaluateAuthenticatedUserSession(user: FirebaseUser) {
        if (evaluatingUid == user.uid && evaluateSessionJob?.isActive == true) {
            return
        }
        evaluateSessionJob?.cancel()
        evaluatingUid = user.uid
        evaluateSessionJob = scope.launch {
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
                val resolvedPhone = user.phoneNumber.orEmpty().ifBlank { savedPhoneForUid }.ifBlank { uiState.value.phoneNumberE164 }
                uiState.value = uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    phoneNumberE164 = resolvedPhone,
                    phoneVerified = resolvedPhone.isNotBlank() || uiState.value.phoneVerified,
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
                    displayName = uiState.value.displayName,
                    bio = savedBioForUid,
                    photoUrl = uiState.value.photoUrl,
                    onboardingCompleted = true,
                    privacySettings = uiState.value.privacySettings
                )
            } else {
                uiState.value = uiState.value.copy(
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    isLoading = uiState.value.step != AuthStep.AUTHENTICATED,
                    errorMessage = null
                )
            }

            val repo = firestoreRepository
            if (repo == null) {
                uiState.value = uiState.value.copy(
                    step = AuthStep.AUTHENTICATED,
                    isLoading = false
                )
                sessionPersistenceManager.saveFromUiState(uiState.value)
                return@launch
            }

            // Guard remote identity lookup with a bounded timeout so offline/stalled networks
            // never leave cold launch trapped indefinitely on AuthStep.LOADING.
            val profileResult = withTimeoutOrNull(4_500L) {
                repo.getUserIdentity(user.uid)
            }
            val existingProfile = profileResult?.getOrNull()

            if (existingProfile != null) {
                applyCloudProfileToState(user, existingProfile)
                startRealtimeIdentityObserver(user.uid)
            } else if (alreadyAuthenticatedLocally) {
                runCatching {
                    repo.claimUsernameAndSaveIdentity(
                        rawUsername = savedUsernameForUid,
                        phoneNumber = uiState.value.phoneNumberE164,
                        phoneVerified = uiState.value.phoneVerified,
                        displayName = uiState.value.displayName,
                        bio = uiState.value.bioInput,
                        profilePhoto = uiState.value.photoUrl,
                        onboardingCompleted = true,
                        privacySettings = uiState.value.privacySettings
                    )
                }
                startRealtimeIdentityObserver(user.uid)
            } else {
                val firebasePhone = user.phoneNumber.orEmpty()
                val currentPhone = firebasePhone
                    .ifBlank { savedPhoneForUid }
                    .ifBlank { uiState.value.phoneNumberE164 }
                val hasVerifiedPhone = currentPhone.isNotBlank() && PhoneNumberValidator.isValidE164(currentPhone)
                val suggestedHandle = savedUsernameForUid.ifBlank {
                    user.email?.substringBefore("@")
                        ?.replace(Regex("[^a-zA-Z0-9_]"), "_")
                        ?.take(20)
                        .orEmpty()
                }

                val targetStep = when {
                    uiState.value.isChangingPhoneNumber && !hasVerifiedPhone -> AuthStep.PHONE_INPUT
                    savedUsernameForUid.length < 3 -> AuthStep.USERNAME_SETUP
                    !savedOnboardingForUid -> AuthStep.PROFILE_SETUP
                    else -> AuthStep.AUTHENTICATED
                }

                val resolvedDisplayName = savedDisplayNameForUid.ifBlank { user.displayName.orEmpty() }
                val resolvedPhoto = savedPhotoForUid
                    .ifBlank { user.photoUrl?.toString().orEmpty() }
                    .ifBlank { ProfilePhotoManager.DEFAULT_AVATAR_URL }

                uiState.value = uiState.value.copy(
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
                    privacySettings = uiState.value.privacySettings
                )
                if (targetStep == AuthStep.USERNAME_SETUP && suggestedHandle.length >= 3) {
                    onSuggestUsername(suggestedHandle)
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
            .ifBlank { uiState.value.phoneNumberE164 }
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

        uiState.value = uiState.value.copy(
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

    fun startRealtimeIdentityObserver(uid: String) {
        identityObserverJob?.cancel()
        if (auth?.currentUser == null) return
        val repo = firestoreRepository ?: return
        identityObserverJob = scope.launch {
            repo.observeUserIdentity(uid)
                .catch { /* Ignore transient listener errors */ }
                .collect { profile ->
                    auth.currentUser ?: return@collect
                    if (profile != null) {
                        val status = profile.parsedStatus
                        if (status != AccountStatus.ACTIVE) {
                            uiState.value = uiState.value.copy(
                                step = AuthStep.ACCOUNT_RESTRICTED,
                                accountStatus = status,
                                userRole = profile.parsedRole
                            )
                            sessionPersistenceManager.saveFromUiState(uiState.value)
                        } else {
                            uiState.value = uiState.value.copy(
                                accountStatus = status,
                                userRole = profile.parsedRole,
                                isVerifiedBadge = profile.isVerified,
                                privacySettings = profile.parsedPrivacy,
                                phoneNumberE164 = profile.phoneNumber.ifBlank { uiState.value.phoneNumberE164 },
                                displayName = profile.displayName.ifBlank { uiState.value.displayName },
                                bioInput = profile.bio.ifBlank { uiState.value.bioInput },
                                photoUrl = profile.profilePhoto.ifBlank { uiState.value.photoUrl }
                            )
                            sessionPersistenceManager.saveFromUiState(uiState.value)
                        }
                    }
                }
        }
    }

    fun cancelIdentityObserver() {
        identityObserverJob?.cancel()
    }
}
