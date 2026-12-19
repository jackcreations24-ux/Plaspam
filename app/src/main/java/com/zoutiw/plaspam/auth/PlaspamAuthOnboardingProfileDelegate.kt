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

    private val setupDelegate = PlaspamAuthProfileSetupDelegate(
        auth = auth,
        firestoreRepository = firestoreRepository,
        sessionPersistenceManager = sessionPersistenceManager,
        sessionDelegate = sessionDelegate,
        uiState = uiState,
        scope = scope
    )

    fun onDisplayNameChanged(name: String) = setupDelegate.onDisplayNameChanged(name)

    fun onBioInputChanged(bio: String) = setupDelegate.onBioInputChanged(bio)

    fun syncUpdatedProfile(
        displayName: String,
        username: String,
        bio: String,
        photoUrl: String = uiState.value.photoUrl,
        coverUrl: String = uiState.value.coverUrl
    ) = setupDelegate.syncUpdatedProfile(displayName, username, bio, photoUrl, coverUrl)

    fun onProfilePhotoSelected(uriString: String) = setupDelegate.onProfilePhotoSelected(uriString)

    fun onCoverPhotoSelected(uriString: String) = setupDelegate.onCoverPhotoSelected(uriString)

    fun onPrivacyToggleChanged(discoverableByPhone: Boolean, showPhoneNumber: Boolean) =
        setupDelegate.onPrivacyToggleChanged(discoverableByPhone, showPhoneNumber)

    fun updateFullPrivacySettings(updated: UserPrivacySettings) =
        setupDelegate.updateFullPrivacySettings(updated)

    fun changePhoneNumberAutomatically(
        oldPhoneRaw: String,
        newPhoneRaw: String,
        onResult: (Result<String>) -> Unit
    ) = setupDelegate.changePhoneNumberAutomatically(oldPhoneRaw, newPhoneRaw, onResult)

    fun submitProfileSetup() = setupDelegate.submitProfileSetup()

    fun cancelUsernameCheck() {
        usernameCheckJob?.cancel()
    }
}
