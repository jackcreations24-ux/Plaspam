package com.zoutiw.plaspam.profile

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.data.model.UserRole
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.CloudUserProfile
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.domain.usecase.UsernameAvailabilityStatus
import java.util.UUID
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Presentation ViewModel owning Profile moderation, media sync/compression,
 * settings preferences, and profile edit/username validation flows.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ProfileViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    val mediaDelegate = ProfileMediaAndEditDelegate(appContext)

    private val defaultSettingsManager: SettingsManager by lazy {
        SettingsManager(appContext)
    }

    private val settingsManagerFlow = MutableStateFlow(defaultSettingsManager)
    private var boundFirestoreRepository: PlaspamFirestoreRepository? = null

    val blockedUsers: StateFlow<List<BlockedUserRecord>> = settingsManagerFlow
        .flatMapLatest { it.blockedUsers }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val submittedReports: StateFlow<List<UserModerationReport>> = settingsManagerFlow
        .flatMapLatest { it.submittedReports }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _visitedRemoteProfile = MutableStateFlow<CloudPublicProfile?>(null)
    val visitedRemoteProfile: StateFlow<CloudPublicProfile?> = _visitedRemoteProfile.asStateFlow()

    private val visitedTargetKey = MutableStateFlow<Pair<User, Boolean>?>(null)

    private val _cloudProfile = MutableStateFlow<CloudUserProfile?>(null)
    val cloudProfile: StateFlow<CloudUserProfile?> = _cloudProfile.asStateFlow()

    private val _isSubmittingModeration = MutableStateFlow(false)
    val isSubmittingModeration: StateFlow<Boolean> = _isSubmittingModeration.asStateFlow()

    private val _latestSubmittedReport = MutableStateFlow<UserModerationReport?>(null)
    val latestSubmittedReport: StateFlow<UserModerationReport?> = _latestSubmittedReport.asStateFlow()

    private val _reportErrorMessage = MutableStateFlow<String?>(null)
    val reportErrorMessage: StateFlow<String?> = _reportErrorMessage.asStateFlow()

    init {
        viewModelScope.launch {
            visitedTargetKey
                .flatMapLatest { pair ->
                    if (pair == null) flowOf(null)
                    else mediaDelegate.observeVisitedPublicProfile(pair.first, pair.second)
                }
                .collect { fetched ->
                    _visitedRemoteProfile.value = fetched
                }
        }
    }

    fun bindDependencies(
        settingsManager: SettingsManager?,
        firestoreRepository: PlaspamFirestoreRepository?
    ) {
        val nextSettings = settingsManager ?: defaultSettingsManager
        if (settingsManagerFlow.value !== nextSettings) {
            settingsManagerFlow.value = nextSettings
        }
        if (firestoreRepository != null) {
            boundFirestoreRepository = firestoreRepository
        }
    }

    fun observeVisitedProfile(user: User, isOwnProfile: Boolean) {
        visitedTargetKey.value = user to isOwnProfile
    }

    fun syncBlockedUsersFromCloud() {
        val repo = boundFirestoreRepository ?: return
        viewModelScope.launch {
            runCatching { repo.getBlockedUsers().getOrNull() }.getOrNull()?.let { cloudList ->
                if (cloudList.isNotEmpty()) {
                    val mapped = cloudList.map { c ->
                        BlockedUserRecord(
                            blockedUid = c.blockedUid.ifBlank { c.id },
                            blockedUsername = c.blockedUsername,
                            blockedDisplayName = c.blockedDisplayName,
                            blockedAvatarUrl = c.blockedAvatarUrl,
                            reason = c.reason,
                            blockedAtMs = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                        )
                    }
                    settingsManagerFlow.value.syncBlockedUsersFromCloud(mapped)
                }
            }
        }
    }

    fun blockUser(
        target: User,
        currentUserId: String,
        reasonText: String,
        onUnfollowIfNeeded: () -> Unit,
        onCompleted: (String) -> Unit
    ) {
        _isSubmittingModeration.value = true
        val record = BlockedUserRecord(
            blockedUid = target.id,
            blockedUsername = target.username,
            blockedDisplayName = target.name,
            blockedAvatarUrl = target.avatarUrl,
            reason = reasonText.ifBlank { "Bloke pa itilizatè" },
            blockedAtMs = System.currentTimeMillis()
        )
        settingsManagerFlow.value.blockUser(record)
        if (target.isFollowing) onUnfollowIfNeeded()
        viewModelScope.launch {
            val repo = boundFirestoreRepository
            if (repo != null && target.id != currentUserId) {
                runCatching {
                    repo.blockUser(
                        blockedUid = target.id,
                        blockedUsername = target.username,
                        blockedDisplayName = target.name,
                        blockedAvatarUrl = target.avatarUrl,
                        reason = record.reason
                    )
                }
            }
            _isSubmittingModeration.value = false
            onCompleted("Kont @${target.username} bloke avèk siksè.")
        }
    }

    fun unblockUser(blockedUid: String, onCompleted: (String) -> Unit) {
        val existingRecord = blockedUsers.value.firstOrNull { it.blockedUid == blockedUid }
        settingsManagerFlow.value.unblockUser(blockedUid)
        viewModelScope.launch {
            boundFirestoreRepository?.let { repo ->
                runCatching { repo.unblockUser(blockedUid) }
            }
            val handleLabel = existingRecord?.blockedUsername?.let { "@$it" } ?: "Itilizatè a"
            onCompleted("$handleLabel debloke avèk siksè.")
        }
    }

    fun reportUser(
        target: User,
        currentUserId: String,
        reason: UserReportReason,
        details: String,
        alsoBlock: Boolean,
        onUnfollowIfNeeded: () -> Unit,
        onDidBlock: () -> Unit,
        onToast: (String) -> Unit
    ) {
        if (target.id == currentUserId) {
            _reportErrorMessage.value = "Ou pa kapab siyale pwòp kont ou."
            return
        }
        _isSubmittingModeration.value = true
        _reportErrorMessage.value = null
        viewModelScope.launch {
            val cloudReport = boundFirestoreRepository?.let { repo ->
                runCatching {
                    repo.reportUser(
                        reportedUid = target.id,
                        reportedUsername = target.username,
                        reportedDisplayName = target.name,
                        reason = reason,
                        details = details,
                        alsoBlock = alsoBlock
                    ).getOrNull()
                }.getOrNull()
            }
            val reportRecord = UserModerationReport(
                reportId = cloudReport?.reportId?.ifBlank { null }
                    ?: "rep_${UUID.randomUUID().toString().replace("-", "").take(12)}",
                reporterUid = currentUserId,
                reportedUid = target.id,
                reportedUsername = target.username,
                reportedDisplayName = target.name,
                reason = reason,
                details = details,
                alsoBlocked = alsoBlock,
                status = cloudReport?.status ?: "pending",
                createdAtMs = System.currentTimeMillis()
            )
            settingsManagerFlow.value.recordUserReport(reportRecord)
            if (alsoBlock) {
                settingsManagerFlow.value.blockUser(
                    BlockedUserRecord(
                        blockedUid = target.id,
                        blockedUsername = target.username,
                        blockedDisplayName = target.name,
                        blockedAvatarUrl = target.avatarUrl,
                        reason = "Bloke pandan rapò: ${reason.title}",
                        blockedAtMs = System.currentTimeMillis()
                    )
                )
                if (target.isFollowing) onUnfollowIfNeeded()
                onDidBlock()
            }
            _isSubmittingModeration.value = false
            _latestSubmittedReport.value = reportRecord
            onToast("Rapò sou @${target.username} voye bay ekip moderasyon Plaspam!")
        }
    }

    fun clearReportFeedback() {
        _latestSubmittedReport.value = null
        _reportErrorMessage.value = null
    }

    fun loadInitialCover(displayUser: User, isOwnProfile: Boolean): String? =
        mediaDelegate.loadInitialCover(displayUser, isOwnProfile, settingsManagerFlow.value)

    fun saveCustomCover(userId: String, coverUrl: String) =
        mediaDelegate.saveCustomCover(settingsManagerFlow.value, userId, coverUrl)

    fun loadCustomLocation(userId: String): String =
        mediaDelegate.loadCustomLocation(settingsManagerFlow.value, userId)

    fun saveCustomLocation(userId: String, location: String) =
        mediaDelegate.saveCustomLocation(settingsManagerFlow.value, userId, location)

    fun loadCustomProfession(userId: String): String =
        mediaDelegate.loadCustomProfession(settingsManagerFlow.value, userId)

    fun saveCustomProfession(userId: String, profession: String) =
        mediaDelegate.saveCustomProfession(settingsManagerFlow.value, userId, profession)

    fun persistPickedCoverUri(userId: String, sourceUri: Uri): Uri =
        mediaDelegate.persistPickedCoverUri(userId, sourceUri)

    suspend fun compressAvatarToDataUri(rawUri: String): String =
        mediaDelegate.compressAvatarToDataUri(rawUri)

    suspend fun compressCoverToDataUri(rawUri: String): String =
        mediaDelegate.compressCoverToDataUri(rawUri)

    suspend fun syncOwnCloudMediaAndCover(
        displayUser: User,
        currentCoverUri: String?,
        onResolvedCover: (String) -> Unit,
        onUpdateAvatar: (String) -> Unit,
        onUpdateCover: (String) -> Unit
    ) {
        if (displayUser.id.isBlank() || displayUser.id == "usr_guest") return
        val remoteCover = mediaDelegate.fetchOwnPublicCoverUrl(displayUser.id)
        var workingCover = currentCoverUri
        if (!remoteCover.isNullOrBlank() &&
            (workingCover.isNullOrBlank() || workingCover.startsWith("file://"))
        ) {
            workingCover = remoteCover
            onResolvedCover(remoteCover)
            saveCustomCover(displayUser.id, remoteCover)
            onUpdateCover(remoteCover)
        }
        val localAvatar = displayUser.avatarUrl
        if (localAvatar.startsWith("file://") && isAccessibleProfileImageUri(localAvatar)) {
            val compressedAvatar = mediaDelegate.compressAvatarToDataUri(localAvatar)
            if (compressedAvatar.isNotBlank() && compressedAvatar != localAvatar) {
                onUpdateAvatar(compressedAvatar)
            }
        }
        val localCover = workingCover.orEmpty()
        if (localCover.startsWith("file://") && isAccessibleProfileImageUri(localCover)) {
            val compressedCover = mediaDelegate.compressCoverToDataUri(localCover)
            if (compressedCover.isNotBlank() && compressedCover != localCover) {
                onResolvedCover(compressedCover)
                saveCustomCover(displayUser.id, compressedCover)
                onUpdateCover(compressedCover)
                runCatching { boundFirestoreRepository?.updateCoverPhotoUrl(compressedCover) }
            }
        }
    }

    fun updateCoverInCloud(coverUrl: String) {
        viewModelScope.launch {
            runCatching { boundFirestoreRepository?.updateCoverPhotoUrl(coverUrl) }
        }
    }

    fun refreshOwnCloudIdentity() {
        val repo = boundFirestoreRepository ?: return
        viewModelScope.launch {
            runCatching { repo.getUserIdentity().getOrNull() }
                .getOrNull()?.let { _cloudProfile.value = it }
        }
    }

    fun readUsernameRateLimit(userId: String): Pair<Long, Int> =
        mediaDelegate.readUsernameRateLimit(userId)

    fun recordUsernameChange(userId: String, newCount: Int): Pair<Long, Int> =
        mediaDelegate.recordUsernameChange(userId, newCount)

    suspend fun checkUsernameAvailability(
        rawUsername: String,
        currentUid: String,
        fallbackRole: UserRole
    ): UsernameAvailabilityStatus? = mediaDelegate.checkUsernameAvailability(
        firestoreRepository = boundFirestoreRepository,
        rawUsername = rawUsername,
        currentProfile = _cloudProfile.value,
        currentUid = currentUid,
        fallbackRole = fallbackRole
    )

    suspend fun saveProfileToCloud(
        displayName: String,
        rawUsername: String,
        bio: String,
        profilePhoto: String
    ): Result<CloudUserProfile>? {
        val result = mediaDelegate.updateUserProfile(
            firestoreRepository = boundFirestoreRepository,
            displayName = displayName,
            rawUsername = rawUsername,
            bio = bio,
            profilePhoto = profilePhoto
        )
        result?.getOrNull()?.let { _cloudProfile.value = it }
        return result
    }
}

@Composable
internal fun rememberProfileViewModel(
    settingsManager: SettingsManager? = null,
    firestoreRepository: PlaspamFirestoreRepository? = null,
    override: ProfileViewModel? = null
): ProfileViewModel {
    val vm = if (override != null) {
        override
    } else {
        val owner = LocalViewModelStoreOwner.current
        if (owner != null) {
            viewModel(viewModelStoreOwner = owner)
        } else {
            val app = LocalContext.current.applicationContext as Application
            remember(app) { ProfileViewModel(app) }
        }
    }
    remember(vm, settingsManager, firestoreRepository) {
        vm.bindDependencies(settingsManager, firestoreRepository)
        true
    }
    return vm
}
