package com.zoutiw.plaspam.ui.screens

import android.content.Context
import android.widget.Toast
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.model.UsernameValidationResult
import com.zoutiw.plaspam.data.model.UsernameValidator
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import com.zoutiw.plaspam.profile.ProfileViewModel
import com.zoutiw.plaspam.util.ProfilePhotoManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

internal class ProfileEditFormState(
    val cloudProfile: CloudUserProfile?,
    val effectiveRole: UserRole,
    val remainingUsernameChangesThisMonth: Int,
    val isSavingProfile: Boolean,
    val isCheckingUsername: Boolean,
    val usernameAvailabilityStatus: UsernameAvailabilityStatus?,
    val editProfileErrorMessage: String?,
    val editName: String,
    val onEditNameChange: (String) -> Unit,
    val editUsername: String,
    val onEditUsernameChange: (String) -> Unit,
    val editBio: String,
    val onEditBioChange: (String) -> Unit,
    val editAvatarUrl: String,
    val onEditAvatarUrlChange: (String) -> Unit,
    val editLocation: String,
    val onEditLocationChange: (String) -> Unit,
    val editProfession: String,
    val onEditProfessionChange: (String) -> Unit,
    val editInterests: String,
    val onEditInterestsChange: (String) -> Unit,
    val applyNewAvatarImmediately: (String) -> Unit,
    val submitProfileEdits: () -> Unit
)

@Composable
internal fun rememberProfileEditFormState(
    context: Context,
    coroutineScope: CoroutineScope,
    user: User,
    isOwnProfile: Boolean,
    userRole: UserRole,
    showEditProfileSheet: Boolean,
    onCloseEditProfileSheet: () -> Unit,
    resolvedMedia: ResolvedProfileMediaState,
    profileViewModel: ProfileViewModel,
    onUpdateAvatar: (String) -> Unit,
    onUpdateCover: (String) -> Unit,
    onUpdateProfile: (name: String, username: String, bio: String, interests: List<String>) -> Unit
): ProfileEditFormState {
    val cloudProfile by profileViewModel.cloudProfile.collectAsState()
    val initialRateLimit = remember(user.id) { profileViewModel.readUsernameRateLimit(user.id) }
    var localLastUsernameChangeMs by remember(user.id) { mutableLongStateOf(initialRateLimit.first) }
    var localUsernameChangeCountMonth by remember(user.id) { mutableIntStateOf(initialRateLimit.second) }

    var isSavingProfile by remember { mutableStateOf(false) }
    var isCheckingUsername by remember { mutableStateOf(false) }
    var usernameAvailabilityStatus by remember { mutableStateOf<UsernameAvailabilityStatus?>(null) }
    var editProfileErrorMessage by remember { mutableStateOf<String?>(null) }

    var editName by remember(user.name) { mutableStateOf(user.name) }
    var editUsername by remember(user.username) { mutableStateOf(user.username) }
    var editBio by remember(user.bio) { mutableStateOf(user.bio) }
    var editAvatarUrl by remember(user.avatarUrl) { mutableStateOf(ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl)) }
    var editLocation by remember(resolvedMedia.customLocation) { mutableStateOf(resolvedMedia.customLocation) }
    var editProfession by remember(resolvedMedia.customProfession) { mutableStateOf(resolvedMedia.customProfession) }
    var editInterests by remember(user.interests) { mutableStateOf(user.interests.joinToString(", ")) }

    val applyNewAvatarImmediately: (String) -> Unit = { rawUri ->
        coroutineScope.launch {
            val finalAvatar = profileViewModel.compressAvatarToDataUri(rawUri)
            editAvatarUrl = finalAvatar
            onUpdateAvatar(finalAvatar)
            profileViewModel.saveProfileToCloud(
                displayName = user.name,
                rawUsername = user.username,
                bio = user.bio,
                profilePhoto = finalAvatar
            )
            Toast.makeText(context, "Foto pwofil ou mete ajou!", Toast.LENGTH_SHORT).show()
        }
    }

    val effectiveRole = if (isOwnProfile) (cloudProfile?.parsedRole ?: userRole) else userRole
    val effectiveChangesUsedThisMonth = remember(cloudProfile, localLastUsernameChangeMs, localUsernameChangeCountMonth, showEditProfileSheet) {
        val cloudChanges = cloudProfile?.effectiveUsernameChangesInCurrentWindow(System.currentTimeMillis())
        val localElapsed = System.currentTimeMillis() - localLastUsernameChangeMs
        val localChanges = if (localLastUsernameChangeMs > 0L && localElapsed < CloudUserProfile.USERNAME_CHANGE_WINDOW_MS) {
            localUsernameChangeCountMonth
        } else 0
        maxOf(cloudChanges ?: 0, localChanges)
    }
    val remainingUsernameChangesThisMonth = remember(effectiveRole, effectiveChangesUsedThisMonth) {
        if (effectiveRole == UserRole.SUPER_ADMIN) {
            CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH
        } else {
            (CloudUserProfile.MAX_USERNAME_CHANGES_PER_MONTH - effectiveChangesUsedThisMonth).coerceAtLeast(0)
        }
    }

    LaunchedEffect(showEditProfileSheet, isOwnProfile) {
        if (isOwnProfile && showEditProfileSheet) {
            editName = user.name
            editUsername = user.username
            editBio = user.bio
            editAvatarUrl = ProfilePhotoManager.resolveDisplayAvatar(user.avatarUrl)
            editLocation = resolvedMedia.customLocation
            editProfession = resolvedMedia.customProfession
            editInterests = user.interests.joinToString(", ")
            editProfileErrorMessage = null
            profileViewModel.refreshOwnCloudIdentity()
        }
    }

    LaunchedEffect(editUsername, showEditProfileSheet, effectiveRole, remainingUsernameChangesThisMonth) {
        if (!showEditProfileSheet) return@LaunchedEffect
        editProfileErrorMessage = null
        val cleanedInput = editUsername.trim().removePrefix("@")
        val currentNormalized = UsernameValidator.normalize(user.username)
        val inputNormalized = UsernameValidator.normalize(cleanedInput)

        val syncValidation = UsernameValidator.validate(cleanedInput, effectiveRole)
        if (syncValidation is UsernameValidationResult.Invalid) {
            isCheckingUsername = false
            usernameAvailabilityStatus = UsernameAvailabilityStatus.InvalidOrReserved(syncValidation.message)
            return@LaunchedEffect
        }
        if (inputNormalized == currentNormalized) {
            isCheckingUsername = false
            usernameAvailabilityStatus = UsernameAvailabilityStatus.Unchanged(
                username = cleanedInput,
                normalizedUsername = inputNormalized,
                remainingChangesThisMonth = remainingUsernameChangesThisMonth
            )
            return@LaunchedEffect
        }
        if (effectiveRole != UserRole.SUPER_ADMIN && remainingUsernameChangesThisMonth <= 0) {
            isCheckingUsername = false
            val daysLeft = cloudProfile?.daysUntilNextUsernameChangeWindow(System.currentTimeMillis()) ?: run {
                val remainingWindowMs = (CloudUserProfile.USERNAME_CHANGE_WINDOW_MS - (System.currentTimeMillis() - localLastUsernameChangeMs)).coerceAtLeast(0L)
                val dayMs = 24L * 60L * 60L * 1000L
                ((remainingWindowMs + dayMs - 1L) / dayMs).toInt().coerceAtLeast(1)
            }
            usernameAvailabilityStatus = UsernameAvailabilityStatus.MonthlyLimitReached(
                message = "Ou kapab chanje @username ou sèlman 2 fwa pa mwa. Tanpri tann $daysLeft jou anvan ou chanje l ankò.",
                daysRemaining = daysLeft
            )
            return@LaunchedEffect
        }
        isCheckingUsername = true
        delay(280L)
        val status = profileViewModel.checkUsernameAvailability(
            rawUsername = cleanedInput,
            currentUid = user.id,
            fallbackRole = effectiveRole
        )
        isCheckingUsername = false
        usernameAvailabilityStatus = if (status == null || status is UsernameAvailabilityStatus.Error) {
            UsernameAvailabilityStatus.Available(cleanedInput, inputNormalized, remainingUsernameChangesThisMonth)
        } else status
    }

    val submitProfileEdits: () -> Unit = submit@{
        val cleanName = editName.trim().ifEmpty { user.name }
        val cleanRawUsername = editUsername.trim().removePrefix("@").ifEmpty { user.username }
        val cleanBio = editBio.trim()
        val tags = editInterests.split(",").map { it.trim() }.filter { it.isNotEmpty() }
        val validation = UsernameValidator.validate(cleanRawUsername, effectiveRole)
        if (validation is UsernameValidationResult.Invalid) {
            editProfileErrorMessage = validation.message
            return@submit
        }
        val valid = validation as UsernameValidationResult.Valid
        val isUsernameChanged = !valid.normalizedUsername.equals(UsernameValidator.normalize(user.username), ignoreCase = true)
        if (isUsernameChanged && effectiveRole != UserRole.SUPER_ADMIN && remainingUsernameChangesThisMonth <= 0) {
            editProfileErrorMessage = "Ou kapab chanje @username ou sèlman 2 fwa pa mwa."
            return@submit
        }
        coroutineScope.launch {
            isSavingProfile = true
            editProfileErrorMessage = null
            val resolvedAvatarToSave = profileViewModel.compressAvatarToDataUri(editAvatarUrl)
            editAvatarUrl = resolvedAvatarToSave
            try {
                val result = profileViewModel.saveProfileToCloud(cleanName, valid.username, cleanBio, resolvedAvatarToSave)
                val err = result?.exceptionOrNull()
                if (err != null) {
                    val msg = err.localizedMessage.orEmpty()
                    if (!msg.contains("authenticated", ignoreCase = true)) {
                        editProfileErrorMessage = msg.ifBlank { "Nou pa t kapab sove pwofil la." }
                        isSavingProfile = false
                        return@launch
                    }
                }
                if (isUsernameChanged) {
                    val updated = profileViewModel.recordUsernameChange(user.id, effectiveChangesUsedThisMonth + 1)
                    localLastUsernameChangeMs = updated.first
                    localUsernameChangeCountMonth = updated.second
                }
                val cleanLoc = editLocation.trim()
                val cleanProf = editProfession.trim()
                resolvedMedia.onUpdateCustomLocation(cleanLoc)
                resolvedMedia.onUpdateCustomProfession(cleanProf)
                profileViewModel.saveCustomLocation(user.id, cleanLoc)
                profileViewModel.saveCustomProfession(user.id, cleanProf)
                resolvedMedia.customCoverUri?.let { uriToPersist ->
                    val finalCover = profileViewModel.compressCoverToDataUri(uriToPersist)
                    resolvedMedia.onUpdateCustomCoverUri(finalCover)
                    profileViewModel.saveCustomCover(user.id, finalCover)
                    onUpdateCover(finalCover)
                    profileViewModel.updateCoverInCloud(finalCover)
                }
                onUpdateAvatar(resolvedAvatarToSave)
                onUpdateProfile(cleanName, valid.username, cleanBio, tags)
                Toast.makeText(context, "Pwofil ou mete ajou avèk siksè!", Toast.LENGTH_SHORT).show()
                isSavingProfile = false
                onCloseEditProfileSheet()
            } catch (e: Exception) {
                editProfileErrorMessage = e.localizedMessage ?: "Erè pandan n ap sove chanjman yo."
                isSavingProfile = false
            }
        }
    }

    return ProfileEditFormState(
        cloudProfile = cloudProfile,
        effectiveRole = effectiveRole,
        remainingUsernameChangesThisMonth = remainingUsernameChangesThisMonth,
        isSavingProfile = isSavingProfile,
        isCheckingUsername = isCheckingUsername,
        usernameAvailabilityStatus = usernameAvailabilityStatus,
        editProfileErrorMessage = editProfileErrorMessage,
        editName = editName,
        onEditNameChange = { editName = it },
        editUsername = editUsername,
        onEditUsernameChange = { editUsername = it },
        editBio = editBio,
        onEditBioChange = { editBio = it },
        editAvatarUrl = editAvatarUrl,
        onEditAvatarUrlChange = { editAvatarUrl = it },
        editLocation = editLocation,
        onEditLocationChange = { editLocation = it },
        editProfession = editProfession,
        onEditProfessionChange = { editProfession = it },
        editInterests = editInterests,
        onEditInterestsChange = { editInterests = it },
        applyNewAvatarImmediately = applyNewAvatarImmediately,
        submitProfileEdits = submitProfileEdits
    )
}
