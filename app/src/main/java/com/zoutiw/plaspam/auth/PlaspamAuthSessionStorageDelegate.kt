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

    fun buildInitialAuthUiStateFromCache(): AuthUiState? {
        val persisted = sessionPersistenceManager.peekCachedSnapshot()
            ?.also { cachedInitialSnapshot = it }
            ?: return null
        return buildAuthUiState(persisted)
    }

    fun buildInitialAuthUiState(): AuthUiState {
        val persisted = (sessionPersistenceManager.peekCachedSnapshot()
            ?: sessionPersistenceManager.reconcileAndLoadSnapshot())
            .also { cachedInitialSnapshot = it }
        return buildAuthUiState(persisted)
    }

    private fun buildAuthUiState(persisted: PersistedSessionSnapshot?): AuthUiState {
        val firebaseUser = auth?.currentUser

        if (persisted != null && !persisted.explicitlyLoggedOut) {
            val effectiveStep = persisted.resolveEffectiveAuthStep()
            val resolvedUid = persisted.uid.ifBlank { firebaseUser?.uid.orEmpty() }.ifBlank { null }
            val resolvedEmail = persisted.email.ifBlank { firebaseUser?.email.orEmpty() }
            val resolvedPhone = persisted.phoneNumberE164.ifBlank { firebaseUser?.phoneNumber.orEmpty() }
            val resolvedDisplayName = persisted.displayName.ifBlank { firebaseUser?.displayName.orEmpty() }
            val resolvedPhoto = persisted.photoUrl.ifBlank { firebaseUser?.photoUrl?.toString().orEmpty() }

            if (effectiveStep != AuthStep.WELCOME || resolvedUid != null) {
                return AuthUiState(
                    step = effectiveStep,
                    currentUserId = resolvedUid,
                    email = resolvedEmail,
                    phoneNumberE164 = resolvedPhone,
                    phoneVerified = persisted.phoneVerified || resolvedPhone.isNotBlank(),
                    selectedCountry = persisted.resolveSelectedCountry(),
                    usernameInput = persisted.username,
                    displayName = resolvedDisplayName,
                    bioInput = persisted.bio,
                    photoUrl = resolvedPhoto,
                    coverUrl = persisted.coverUrl,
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

    fun restorePersistedSessionIfPresent(
        preloadedSnapshot: PersistedSessionSnapshot? = null
    ): Boolean {
        val snapshot = preloadedSnapshot
            ?: sessionPersistenceManager.peekCachedSnapshot()
            ?: sessionPersistenceManager.reconcileAndLoadSnapshot()
        if (snapshot != null && !snapshot.explicitlyLoggedOut && snapshot.hasResumableOnboardingOrAuthProgress) {
            val nextStep = snapshot.resolveEffectiveAuthStep()
            uiState.value = uiState.value.copy(
                step = nextStep,
                currentUserId = snapshot.uid.ifBlank { null },
                email = snapshot.email.ifBlank { uiState.value.email },
                phoneNumberE164 = snapshot.phoneNumberE164,
                phoneVerified = snapshot.phoneVerified || snapshot.phoneNumberE164.isNotBlank(),
                selectedCountry = snapshot.resolveSelectedCountry(),
                usernameInput = snapshot.username,
                displayName = snapshot.displayName,
                bioInput = snapshot.bio,
                photoUrl = snapshot.photoUrl,
                coverUrl = snapshot.coverUrl,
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
        return false
    }

    fun saveVerifiedUserIdentity(
        uid: String,
        phoneE164: String,
        username: String = uiState.value.usernameInput,
        displayName: String = uiState.value.displayName,
        bio: String = uiState.value.bioInput,
        photoUrl: String = uiState.value.photoUrl,
        coverUrl: String = uiState.value.coverUrl,
        onboardingCompleted: Boolean = uiState.value.onboardingCompleted,
        privacySettings: UserPrivacySettings = uiState.value.privacySettings
    ) {
        val normalizedUsername = username.trim().lowercase()
        val oldUsername = localPrefs.getString("user_${uid}_username", null)?.trim()?.lowercase().orEmpty()
        val editor = localPrefs.edit()
            .putString("active_plaspam_uid", uid)
            .putString("user_${uid}_phone", SessionCryptoHelper.encryptField(phoneE164))
            .putString("user_${uid}_username", username.trim())
            .putString("user_${uid}_displayName", displayName.trim())
            .putString("user_${uid}_bio", bio.trim())
            .putString("user_${uid}_photo", photoUrl.trim())
            .putString("user_${uid}_cover", coverUrl.trim())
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
        editor.apply()

        val stateSnapshot = uiState.value.copy(
            currentUserId = uid,
            phoneNumberE164 = phoneE164.ifBlank { uiState.value.phoneNumberE164 },
            phoneVerified = phoneE164.isNotBlank() || uiState.value.phoneVerified,
            usernameInput = username.trim(),
            displayName = displayName.trim(),
            bioInput = bio.trim(),
            photoUrl = photoUrl.trim(),
            coverUrl = coverUrl.trim(),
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
          try {
            val persisted = cachedInitialSnapshot
                ?: sessionPersistenceManager.peekCachedSnapshot()
                ?: kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    sessionPersistenceManager.reconcileAndLoadSnapshot()
                }
            val savedPhoneForUid = SessionCryptoHelper.decryptField(
                localPrefs.getString("user_${user.uid}_phone", null).orEmpty()
            ).ifBlank { if (persisted?.uid == user.uid) persisted.phoneNumberE164 else "" }
            val savedUsernameForUid = localPrefs.getString("user_${user.uid}_username", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.username else "" }
            val savedDisplayNameForUid = localPrefs.getString("user_${user.uid}_displayName", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.displayName else "" }
            val savedBioForUid = localPrefs.getString("user_${user.uid}_bio", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.bio else "" }
            val savedPhotoForUid = localPrefs.getString("user_${user.uid}_photo", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.photoUrl else "" }
            val savedCoverForUid = localPrefs.getString("user_${user.uid}_cover", null).orEmpty()
                .ifBlank { if (persisted?.uid == user.uid) persisted.coverUrl else "" }
            val savedOnboardingForUid = localPrefs.getBoolean("user_${user.uid}_onboarding", false) ||
                (persisted?.uid == user.uid && (persisted.onboardingCompleted || persisted.isAuthenticatedSession))

            val alreadyAuthenticatedLocally = savedUsernameForUid.length >= 3 && savedOnboardingForUid

            if (alreadyAuthenticatedLocally) {
                val resolvedPhone = user.phoneNumber.orEmpty().ifBlank { savedPhoneForUid }.ifBlank { uiState.value.phoneNumberE164 }
                val currentState = uiState.value
                val updatedState = currentState.copy(
                    step = AuthStep.AUTHENTICATED,
                    currentUserId = user.uid,
                    email = user.email.orEmpty(),
                    phoneNumberE164 = resolvedPhone,
                    phoneVerified = resolvedPhone.isNotBlank() || currentState.phoneVerified,
                    usernameInput = savedUsernameForUid,
                    displayName = savedDisplayNameForUid.ifBlank { user.displayName.orEmpty() },
                    bioInput = savedBioForUid,
                    photoUrl = savedPhotoForUid.ifBlank { user.photoUrl?.toString().orEmpty() },
                    coverUrl = savedCoverForUid,
                    onboardingCompleted = true,
                    isLoading = false,
                    errorMessage = null
                )
                if (updatedState != currentState) {
                    uiState.value = updatedState
                    saveVerifiedUserIdentity(
                        uid = user.uid,
                        phoneE164 = resolvedPhone,
                        username = savedUsernameForUid,
                        displayName = updatedState.displayName,
                        bio = savedBioForUid,
                        photoUrl = updatedState.photoUrl,
                        coverUrl = updatedState.coverUrl,
                        onboardingCompleted = true,
                        privacySettings = updatedState.privacySettings
                    )
                }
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
                        privacySettings = uiState.value.privacySettings,
                        coverUrl = uiState.value.coverUrl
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
                saveVerifiedUserIdentity(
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
          } catch (ce: kotlin.coroutines.cancellation.CancellationException) {
            throw ce
          } catch (t: Throwable) {
            android.util.Log.w("PlaspamAuthSession", "Session evaluation failed safely", t)
            if (uiState.value.step == AuthStep.LOADING) {
                uiState.value = uiState.value.copy(step = AuthStep.WELCOME, isLoading = false)
            }
          }
        }
    }

    private fun applyCloudProfileToState(user: FirebaseUser, profile: CloudUserProfile) {
        val status = profile.parsedStatus
        val role = profile.parsedRole
        val privacy = profile.parsedPrivacy
        val savedPhoneForUid = SessionCryptoHelper.decryptField(
            localPrefs.getString("user_${user.uid}_phone", null).orEmpty()
        )
        val savedUsernameForUid = localPrefs.getString("user_${user.uid}_username", null).orEmpty()
        val savedDisplayNameForUid = localPrefs.getString("user_${user.uid}_displayName", null).orEmpty()
        val savedBioForUid = localPrefs.getString("user_${user.uid}_bio", null).orEmpty()
        val savedPhotoForUid = localPrefs.getString("user_${user.uid}_photo", null).orEmpty()
        val savedCoverForUid = localPrefs.getString("user_${user.uid}_cover", null).orEmpty()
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
        val resolvedCover = profile.coverUrl
            .ifBlank { savedCoverForUid }

        val currentState = uiState.value
        val isAlreadyActiveAuth = currentState.step == AuthStep.AUTHENTICATED &&
            currentState.currentUserId == user.uid
        val nextStep = when {
            status != AccountStatus.ACTIVE -> AuthStep.ACCOUNT_RESTRICTED
            isAlreadyActiveAuth -> AuthStep.AUTHENTICATED
            !hasValidUsername -> AuthStep.USERNAME_SETUP
            !resolvedOnboarding -> AuthStep.PROFILE_SETUP
            else -> AuthStep.AUTHENTICATED
        }
        val finalOnboarding = resolvedOnboarding || isAlreadyActiveAuth

        val updatedState = currentState.copy(
            step = nextStep,
            currentUserId = user.uid,
            email = user.email.orEmpty(),
            phoneNumberE164 = resolvedPhone,
            phoneVerified = resolvedPhoneVerified,
            usernameInput = resolvedUsername.ifBlank { currentState.usernameInput },
            displayName = resolvedDisplayName,
            bioInput = resolvedBio,
            photoUrl = resolvedPhoto,
            coverUrl = resolvedCover,
            accountStatus = status,
            userRole = role,
            isVerifiedBadge = profile.isVerified,
            onboardingCompleted = finalOnboarding,
            privacySettings = privacy,
            isLoading = false,
            errorMessage = null
        )

        if (updatedState != currentState) {
            uiState.value = updatedState
            saveVerifiedUserIdentity(
                uid = user.uid,
                phoneE164 = resolvedPhone,
                username = updatedState.usernameInput,
                displayName = resolvedDisplayName,
                bio = resolvedBio,
                photoUrl = resolvedPhoto,
                coverUrl = resolvedCover,
                onboardingCompleted = finalOnboarding,
                privacySettings = privacy
            )
        }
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
                        val currentState = uiState.value
                        val status = profile.parsedStatus
                        val nextState = if (status != AccountStatus.ACTIVE) {
                            currentState.copy(
                                step = AuthStep.ACCOUNT_RESTRICTED,
                                accountStatus = status,
                                userRole = profile.parsedRole
                            )
                        } else {
                            currentState.copy(
                                accountStatus = status,
                                userRole = profile.parsedRole,
                                isVerifiedBadge = profile.isVerified,
                                privacySettings = profile.parsedPrivacy,
                                phoneNumberE164 = profile.phoneNumber.ifBlank { currentState.phoneNumberE164 },
                                displayName = profile.displayName.ifBlank { currentState.displayName },
                                bioInput = profile.bio.ifBlank { currentState.bioInput },
                                photoUrl = profile.profilePhoto.ifBlank { profile.avatarUrl }.ifBlank { currentState.photoUrl },
                                coverUrl = profile.coverUrl.ifBlank { currentState.coverUrl }
                            )
                        }
                        if (nextState != currentState) {
                            uiState.value = nextState
                            sessionPersistenceManager.saveFromUiState(nextState)
                        }
                    }
                }
        }
    }

    fun cancelIdentityObserver() {
        identityObserverJob?.cancel()
    }
}
