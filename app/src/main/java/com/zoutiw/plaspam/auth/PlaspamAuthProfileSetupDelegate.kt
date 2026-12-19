package com.zoutiw.plaspam.auth

import com.google.firebase.auth.FirebaseAuth
import com.zoutiw.plaspam.data.model.PhoneNumberValidator
import com.zoutiw.plaspam.data.model.ProfileVisibilityAudience
import com.zoutiw.plaspam.data.model.UserPrivacySettings
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.util.ProfilePhotoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

internal class PlaspamAuthProfileSetupDelegate(
    private val auth: FirebaseAuth?,
    private val firestoreRepository: PlaspamFirestoreRepository?,
    private val sessionPersistenceManager: SessionPersistenceManager,
    private val sessionDelegate: PlaspamAuthSessionStorageDelegate,
    private val uiState: MutableStateFlow<AuthUiState>,
    private val scope: CoroutineScope
) {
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
}
