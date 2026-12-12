package com.zoutiw.plaspam.auth

import android.content.Context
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
            ?: "usr_${PhoneNumberValidator.sha256Hex(state.phoneNumberE164.ifBlank { valid.normalizedUsername }).take(20)}"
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
            sessionDelegate.saveDirectPhoneIdentity(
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
                    sessionDelegate.saveDirectPhoneIdentity(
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
        photoUrl: String = uiState.value.photoUrl
    ) {
        val cleanName = displayName.trim().take(80)
        val cleanUsername = username.trim().removePrefix("@").take(24)
        val cleanBio = bio.trim().take(500)
        val cleanPhoto = ProfilePhotoManager.resolveDisplayAvatar(photoUrl)
        uiState.value = uiState.value.copy(
            displayName = cleanName,
            usernameInput = cleanUsername,
            bioInput = cleanBio,
            photoUrl = cleanPhoto,
            errorMessage = null
        )
        val uid = uiState.value.currentUserId
        if (!uid.isNullOrBlank()) {
            sessionDelegate.saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                username = cleanUsername,
                displayName = cleanName,
                bio = cleanBio,
                photoUrl = cleanPhoto,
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
            sessionDelegate.saveDirectPhoneIdentity(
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
            sessionDelegate.saveDirectPhoneIdentity(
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
            ?: "usr_${PhoneNumberValidator.sha256Hex(state.phoneNumberE164.ifBlank { cleanName }).take(20)}"
        val repo = firestoreRepository
        val hasCloudUser = auth?.currentUser != null

        if (repo == null || !hasCloudUser) {
            uiState.value = state.copy(
                step = AuthStep.CONTACT_DISCOVERY,
                currentUserId = resolvedUid,
                displayName = cleanName,
                bioInput = state.bioInput.trim(),
                photoUrl = resolvedPhotoUrl,
                onboardingCompleted = true,
                isLoading = false,
                errorMessage = null
            )
            sessionDelegate.saveDirectPhoneIdentity(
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
                    val effectivePhoto = profile.profilePhoto.ifBlank { resolvedPhotoUrl }
                    uiState.value = uiState.value.copy(
                        step = AuthStep.CONTACT_DISCOVERY,
                        displayName = profile.displayName.ifBlank { cleanName },
                        bioInput = profile.bio,
                        photoUrl = effectivePhoto,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null
                    )
                    sessionDelegate.saveDirectPhoneIdentity(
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
                    uiState.value = uiState.value.copy(
                        step = AuthStep.CONTACT_DISCOVERY,
                        currentUserId = resolvedUid,
                        displayName = cleanName,
                        bioInput = state.bioInput.trim(),
                        photoUrl = resolvedPhotoUrl,
                        onboardingCompleted = true,
                        isLoading = false,
                        errorMessage = null
                    )
                    sessionDelegate.saveDirectPhoneIdentity(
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
            uiState.value = uiState.value.copy(
                discoveredContacts = emptyList(),
                isDiscoveringContacts = false,
                errorMessage = null,
                infoMessage = "Nou pa jwenn okenn kontak nan lis ou a ki deja aktive dekouvèt sou Plaspam."
            )
            return
        }
        uiState.value = uiState.value.copy(
            isDiscoveringContacts = true,
            errorMessage = null
        )
        scope.launch {
            val dialCode = uiState.value.selectedCountry.dialCode
            val result = repo.discoverContactsFromDevice(context, dialCode)
            result.fold(
                onSuccess = { contacts ->
                    uiState.value = uiState.value.copy(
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
                    uiState.value = uiState.value.copy(
                        isDiscoveringContacts = false,
                        errorMessage = "Dekouvèt kontak pa t kapab fèt."
                    )
                }
            )
        }
    }

    fun finishOnboardingToMainApp() {
        val uid = uiState.value.currentUserId
        uiState.value = uiState.value.copy(
            step = AuthStep.AUTHENTICATED,
            onboardingCompleted = true,
            isLoading = false,
            errorMessage = null,
            infoMessage = null
        )
        if (uid != null) {
            sessionDelegate.saveDirectPhoneIdentity(
                uid = uid,
                phoneE164 = uiState.value.phoneNumberE164,
                onboardingCompleted = true
            )
            sessionDelegate.startRealtimeIdentityObserver(uid)
        } else {
            sessionPersistenceManager.saveFromUiState(uiState.value)
        }
    }

    fun cancelUsernameCheck() {
        usernameCheckJob?.cancel()
    }
}
