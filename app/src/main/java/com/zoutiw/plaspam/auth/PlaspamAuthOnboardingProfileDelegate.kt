package com.zoutiw.plaspam.auth

import com.google.firebase.auth.FirebaseAuth
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.util.ProfilePhotoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal class PlaspamAuthOnboardingProfileDelegate(
    private val auth: FirebaseAuth?,
    private val firestoreRepository: PlaspamFirestoreRepository?,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val sessionDelegate: PlaspamAuthSessionStorageDelegate,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope
) {
    private var usernameCheckJob: Job? = null

    fun onUsernameInputChanged(raw: String) {
        val cleaned = raw.trim().removePrefix("@").take(24)
        uiState.value = uiState.value.copy(
            usernameInput = cleaned,
            errorMessage = null
        )
        sessionPersistenceManager.saveFromUiState(uiState.value)

        usernameCheckJob?.cancel()
        if (cleaned.isEmpty()) {
            uiState.value = uiState.value.copy(
                usernameAvailability = UsernameAvailabilityState.IDLE,
                usernameFeedbackMessage = null
            )
            return
        }

        when (val validation = UsernameValidator.validate(cleaned, uiState.value.userRole)) {
            is UsernameValidationResult.Invalid -> {
                uiState.value = uiState.value.copy(
                    usernameAvailability = UsernameAvailabilityState.INVALID,
                    usernameFeedbackMessage = validation.message
                )
            }
            is UsernameValidationResult.Valid -> {
                uiState.value = uiState.value.copy(
                    usernameAvailability = UsernameAvailabilityState.CHECKING,
                    usernameFeedbackMessage = "N ap verifye si @${validation.normalizedUsername} disponib..."
                )
                usernameCheckJob = scope.launch {
                    delay(280L)
                    val repo = firestoreRepository
                    val currentUid = uiState.value.currentUserId
                    val currentRole = uiState.value.userRole
                    val hasCloudUser = auth?.currentUser != null

                    if (repo == null || !hasCloudUser) {
                        val isAvailable = sessionDelegate.isLocalUsernameAvailable(validation.normalizedUsername, currentUid)
                        applyUsernameAvailabilityResult(validation.normalizedUsername, isAvailable)
                        return@launch
                    }

                    val availability = repo.checkUsernameAvailability(
                        rawUsername = validation.username,
                        currentUid = currentUid,
                        userRole = currentRole
                    )
                    availability.fold(
                        onSuccess = { isAvailable ->
                            applyUsernameAvailabilityResult(validation.normalizedUsername, isAvailable)
                        },
                        onFailure = {
                            val isAvailable = sessionDelegate.isLocalUsernameAvailable(validation.normalizedUsername, currentUid)
                            applyUsernameAvailabilityResult(validation.normalizedUsername, isAvailable)
                        }
                    )
                }
            }
        }
    }

    private fun applyUsernameAvailabilityResult(normalizedUsername: String, isAvailable: Boolean) {
        uiState.value = uiState.value.copy(
            usernameAvailability = if (isAvailable) {
                UsernameAvailabilityState.AVAILABLE
            } else {
                UsernameAvailabilityState.TAKEN
            },
            usernameFeedbackMessage = if (isAvailable) {
                "@$normalizedUsername disponib!"
            } else {
                "@$normalizedUsername deja pran pa yon lòt itilizatè."
            }
        )
    }

    fun submitUniqueUsername() {
        val state = uiState.value
        if (state.isLoading) return

        val validation = UsernameValidator.validate(state.usernameInput, state.userRole)
        if (validation is UsernameValidationResult.Invalid) {
            uiState.value = state.copy(
                usernameAvailability = UsernameAvailabilityState.INVALID,
                errorMessage = validation.message
            )
            return
        }
        val valid = validation as UsernameValidationResult.Valid
        val resolvedUid = state.currentUserId
            ?: auth?.currentUser?.uid
            ?: "usr_${PhoneNumberValidator.sha256Hex(valid.normalizedUsername).take(20)}"
        val repo = firestoreRepository
        val hasCloudUser = auth?.currentUser != null

        if (repo == null || !hasCloudUser) {
            if (!sessionDelegate.isLocalUsernameAvailable(valid.normalizedUsername, resolvedUid)) {
                uiState.value = state.copy(
                    usernameAvailability = UsernameAvailabilityState.TAKEN,
                    errorMessage = "Non itilizatè '@${valid.username}' deja pran pa yon lòt kont."
                )
                return
            }
            val resolvedDisplayName = state.displayName.ifBlank { valid.username }
            uiState.value = state.copy(
                step = AuthStep.PROFILE_SETUP,
                currentUserId = resolvedUid,
                usernameInput = valid.username,
                displayName = resolvedDisplayName,
                isLoading = false,
                errorMessage = null
            )
            sessionDelegate.saveVerifiedUserIdentity(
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

        uiState.value = state.copy(isLoading = true, errorMessage = null)
        scope.launch {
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
                    uiState.value = uiState.value.copy(
                        step = AuthStep.PROFILE_SETUP,
                        usernameInput = profile.username,
                        displayName = profile.displayName,
                        isLoading = false,
                        errorMessage = null
                    )
                    sessionDelegate.saveVerifiedUserIdentity(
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
                    uiState.value = uiState.value.copy(
                        isLoading = false,
                        usernameAvailability = UsernameAvailabilityState.TAKEN,
                        errorMessage = mapPlaspamFirebaseAuthError(err)
                    )
                }
            )
        }
    }

    fun onDisplayNameChanged(name: String) {
        uiState.value = uiState.value.copy(displayName = name.take(80), errorMessage = null)
        sessionPersistenceManager.saveFromUiState(uiState.value)
    }

    fun onBioInputChanged(bio: String) {
        uiState.value = uiState.value.copy(bioInput = bio.take(500), errorMessage = null)
        sessionPersistenceManager.saveFromUiState(uiState.value)
    }

    fun syncUpdatedProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String = uiState.value.photoUrl,
        coverUrl: String = uiState.value.coverUrl
    ) {
        val cleanName = displayName.trim().take(80)
        val cleanUsername = username.trim().removePrefix("@").take(24)
        val cleanBio = bio.trim().take(500)
        val cleanPhoto = ProfilePhotoManager.resolveDisplayAvatar(photoUrl)
        val cleanCover = coverUrl.trim()
        uiState.value = uiState.value.copy(
            displayName = cleanName,
            usernameInput = cleanUsername,
            bioInput = cleanBio,
            photoUrl = cleanPhoto,
            coverUrl = cleanCover,
            errorMessage = null
        )
        val uid = uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            sessionDelegate.saveVerifiedUserIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                username = cleanUsername,
                displayName = cleanName,
                bio = cleanBio,
                photoUrl = cleanPhoto,
                coverUrl = cleanCover,
                onboardingCompleted = true,
                privacySettings = uiState.value.privacySettings
            )
        } else {
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
    }

    fun onProfilePhotoSelected(uriString: String) {
        val resolvedPhoto = ProfilePhotoManager.resolveDisplayAvatar(uriString)
        uiState.value = uiState.value.copy(photoUrl = resolvedPhoto, errorMessage = null)
        val uid = uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            sessionDelegate.saveVerifiedUserIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                photoUrl = resolvedPhoto
            )
        } else {
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
        if (uiState.value.step == AuthStep.AUTHENTICATED && auth?.currentUser != null) {
            val stateSnapshot = uiState.value
            scope.launch {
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

    fun onCoverPhotoSelected(uriString: String) {
        val resolvedCover = uriString.trim()
        uiState.value = uiState.value.copy(coverUrl = resolvedCover, errorMessage = null)
        val uid = uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            sessionDelegate.saveVerifiedUserIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                coverUrl = resolvedCover
            )
        } else {
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
        if (uiState.value.step == AuthStep.AUTHENTICATED && auth?.currentUser != null) {
            scope.launch {
                runCatching {
                    firestoreRepository?.updateCoverPhotoUrl(resolvedCover)
                }
            }
        }
    }

    fun onPrivacyToggleChanged(discoverableByPhone: Boolean, showPhoneNumber: Boolean) {
        val current = uiState.value.privacySettings
        val updated = current.copy(
            discoverableByPhone = discoverableByPhone,
            showPhoneNumber = showPhoneNumber,
            phoneVisibility = if (showPhoneNumber) {
                if (current.phoneVisibility == ProfileVisibilityAudience.ONLY_ME) {
                    ProfileVisibilityAudience.EVERYONE
                } else {
                    current.phoneVisibility
                }
            } else {
                ProfileVisibilityAudience.ONLY_ME
            }
        )
        updateFullPrivacySettings(updated)
    }

    fun updateFullPrivacySettings(updated: UserPrivacySettings) {
        uiState.value = uiState.value.copy(privacySettings = updated, errorMessage = null)
        val uid = uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            sessionDelegate.saveVerifiedUserIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                privacySettings = updated
            )
        } else {
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
        if (uiState.value.step == AuthStep.AUTHENTICATED && auth?.currentUser != null) {
            scope.launch {
                firestoreRepository?.updatePrivacySettings(updated)
            }
        }
    }

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) {
        val state = uiState.value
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

        scope.launch {
            val firebaseUser = auth?.currentUser
            if (firebaseUser != null && firestoreRepository != null) {
                runCatching { firestoreRepository.updateVerifiedPhoneNumber(newPhoneE164) }
            }

            val resolvedUid = state.currentUserId?.takeIf { it.isNotBlank() }
                ?: firebaseUser?.uid
                ?: "usr_${PhoneNumberValidator.sha256Hex(newPhoneE164).take(20)}"

            uiState.value = uiState.value.copy(
                currentUserId = resolvedUid,
                phoneNumberE164 = newPhoneE164,
                phoneVerified = true,
                errorMessage = null,
                infoMessage = null
            )

            sessionDelegate.saveVerifiedUserIdentity(
                uid = resolvedUid,
                phoneE164 = newPhoneE164,
                onboardingCompleted = true
            )
            sessionPersistenceManager.saveFromUiState(uiState.value)
            onResult(Result.success(newPhoneE164))
        }
    }

    fun submitProfileSetup() {
        val state = uiState.value
        if (state.isLoading) return
        val cleanName = state.displayName.trim()
        if (cleanName.length < 2) {
            uiState.value = state.copy(
                errorMessage = "Tanpri antre non konplè w oswa non pwofil ou (omwen 2 karaktè)."
            )
            return
        }

        val resolvedPhotoUrl = ProfilePhotoManager.resolveDisplayAvatar(state.photoUrl)
        val resolvedUid = state.currentUserId
            ?: auth?.currentUser?.uid
            ?: "usr_${PhoneNumberValidator.sha256Hex(cleanName).take(20)}"
        val repo = firestoreRepository
        val hasCloudUser = auth?.currentUser != null

        if (repo == null || !hasCloudUser) {
            uiState.value = state.copy(
                step = AuthStep.AUTHENTICATED,
                currentUserId = resolvedUid,
                displayName = cleanName,
                bioInput = state.bioInput.trim(),
                photoUrl = resolvedPhotoUrl,
                onboardingCompleted = true,
                isLoading = false,
                errorMessage = null,
                infoMessage = null
            )
            sessionDelegate.saveVerifiedUserIdentity(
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

        uiState.value = state.copy(isLoading = true, errorMessage = null)
        scope.launch {
            val primaryResult = repo.completeProfileSetup(
                displayName = cleanName,
                bio = state.bioInput.trim(),
                profilePhoto = resolvedPhotoUrl,
                privacySettings = state.privacySettings
            )
            val finalResult = if (primaryResult.isSuccess) {
                primaryResult
            } else {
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
                    val effectiveUid = profile.uid.ifBlank { resolvedUid }
                    val effectivePhoto = profile.profilePhoto.ifBlank { resolvedPhotoUrl }
                    uiState.value = uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        currentUserId = effectiveUid,
                        displayName = profile.displayName.ifBlank { cleanName },
                        bioInput = profile.bio,
                        photoUrl = effectivePhoto,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null,
                        infoMessage = null
                    )
                    sessionDelegate.saveVerifiedUserIdentity(
                        uid = effectiveUid,
                        phoneE164 = state.phoneNumberE164,
                        username = profile.username.ifBlank { state.usernameInput },
                        displayName = profile.displayName.ifBlank { cleanName },
                        bio = profile.bio,
                        photoUrl = effectivePhoto,
                        onboardingCompleted = true,
                        privacySettings = state.privacySettings
                    )
                    sessionDelegate.startRealtimeIdentityObserver(effectiveUid)
                },
                onFailure = {
                    uiState.value = uiState.value.copy(
                        step = AuthStep.AUTHENTICATED,
                        currentUserId = resolvedUid,
                        displayName = cleanName,
                        bioInput = state.bioInput.trim(),
                        photoUrl = resolvedPhotoUrl,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null,
                        infoMessage = null
                    )
                    sessionDelegate.saveVerifiedUserIdentity(
                        uid = resolvedUid,
                        phoneE164 = state.phoneNumberE164,
                        username = state.usernameInput,
                        displayName = cleanName,
                        bio = state.bioInput.trim(),
                        photoUrl = resolvedPhotoUrl,
                        onboardingCompleted = true,
                        privacySettings = state.privacySettings
                    )
                    sessionDelegate.startRealtimeIdentityObserver(resolvedUid)
                }
            )
        }
    }

    fun cancelUsernameCheck() {
        usernameCheckJob?.cancel()
    }
}
