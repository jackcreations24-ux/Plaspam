package com.zoutiw.plaspam.messaging

import android.app.Application
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.LocalViewModelStoreOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.local.VoiceDraftData
import com.zoutiw.plaspam.data.model.BlockedUserRecord
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.model.UserModerationReport
import com.zoutiw.plaspam.data.remote.CloudBlockedUser
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamContactsAndRecoveryRepository
import com.zoutiw.plaspam.data.remote.PlaspamFirestoreRepository
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.remote.RefreshContactsOutcome
import com.zoutiw.plaspam.data.remote.SaveContactOutcome
import com.zoutiw.plaspam.data.remote.SavedContactsSnapshotState
import com.zoutiw.plaspam.data.repository.PlaspamRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import com.zoutiw.plaspam.util.DetectedDeviceContact
import com.zoutiw.plaspam.util.NativeAndroidContactsHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Presentation ViewModel owning all Messaging, Contacts, Moderation, and Local Chat Preference
 * operations so MessagingScreen, ConversationListView, and ChatDetailView stay purely declarative.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class MessagingViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    val prefs = MessagingChatPreferencesDelegate(appContext)

    private val contactsRepository: PlaspamContactsAndRecoveryRepository? = runCatching {
        PlaspamContactsAndRecoveryRepository(appContext)
    }.getOrNull()

    private val moderationRepository: PlaspamFirestoreRepository? = runCatching {
        PlaspamFirestoreRepository(appContext)
    }.getOrNull()

    private val settingsManager: SettingsManager? = runCatching {
        SettingsManager.getInstance(appContext)
    }.getOrNull()

    private val repository: PlaspamRepository? = runCatching {
        PlaspamRepository.getInstance(appContext)
    }.getOrNull()

    private val realMessagingRepo: PlaspamRealMessagingRepository? = runCatching {
        PlaspamRealMessagingRepository(appContext)
    }.getOrNull()

    private val boundUserId = MutableStateFlow("")

    val savedContactsState: StateFlow<SavedContactsSnapshotState> = boundUserId
        .flatMapLatest { uid ->
            if (uid.isBlank()) flowOf(SavedContactsSnapshotState())
            else contactsRepository?.observeSavedContacts(uid) ?: flowOf(SavedContactsSnapshotState())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SavedContactsSnapshotState())

    private val cloudBlockedUsers: StateFlow<List<CloudBlockedUser>> = boundUserId
        .flatMapLatest { uid ->
            if (uid.isBlank()) flowOf(emptyList())
            else moderationRepository?.observeBlockedUsers(uid) ?: flowOf(emptyList())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val submittedReports: StateFlow<List<UserModerationReport>> =
        (settingsManager?.submittedReports ?: flowOf(emptyList()))
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val effectiveBlockedUsers: StateFlow<List<BlockedUserRecord>> = combine(
        settingsManager?.blockedUsers ?: flowOf(emptyList()),
        cloudBlockedUsers
    ) { localBlocked, cloudBlocked ->
        val mappedCloud = cloudBlocked.map { c ->
            BlockedUserRecord(
                blockedUid = c.blockedUid,
                blockedUsername = c.blockedUsername,
                blockedDisplayName = c.blockedDisplayName,
                blockedAvatarUrl = c.blockedAvatarUrl,
                reason = c.reason,
                blockedAtMs = c.createdAt?.toDate()?.time ?: System.currentTimeMillis()
            )
        }
        (mappedCloud + localBlocked).distinctBy { it.blockedUid }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    val blockedIds: StateFlow<Set<String>> = effectiveBlockedUsers
        .map { records -> records.map { it.blockedUid }.toSet() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    val followingIds: StateFlow<Set<String>> = (repository?.followingIdsFlow ?: flowOf(emptySet()))
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptySet())

    private val _detectedDeviceContacts = MutableStateFlow<List<DetectedDeviceContact>>(emptyList())
    val detectedDeviceContacts: StateFlow<List<DetectedDeviceContact>> = _detectedDeviceContacts.asStateFlow()

    private val _isRefreshingContacts = MutableStateFlow(false)
    val isRefreshingContacts: StateFlow<Boolean> = _isRefreshingContacts.asStateFlow()

    init {
        prefs.warmConversationMeta()
    }

    fun bindUser(userId: String) {
        if (boundUserId.value != userId) {
            boundUserId.value = userId
        }
    }

    fun getMessagesFlow(conversationId: String): Flow<List<Message>> =
        repository?.getMessages(conversationId) ?: flowOf(emptyList())

    fun syncBlockUserToAccount(targetUser: User, isNowBlocked: Boolean) {
        if (isNowBlocked) {
            settingsManager?.blockUser(
                BlockedUserRecord(
                    blockedUid = targetUser.id,
                    blockedUsername = targetUser.username,
                    blockedDisplayName = targetUser.name,
                    blockedAvatarUrl = targetUser.avatarUrl,
                    reason = "Bloke depi mesajri"
                )
            )
            viewModelScope.launch {
                moderationRepository?.blockUser(
                    blockedUid = targetUser.id,
                    blockedUsername = targetUser.username,
                    blockedDisplayName = targetUser.name,
                    blockedAvatarUrl = targetUser.avatarUrl,
                    reason = "Bloke depi mesajri"
                )
            }
        } else {
            settingsManager?.unblockUser(targetUser.id)
            viewModelScope.launch {
                moderationRepository?.unblockUser(targetUser.id)
            }
        }
    }

    fun unblockUserEverywhere(blockedUid: String, conversations: List<Conversation>) {
        settingsManager?.unblockUser(blockedUid)
        prefs.setContactBlocked("conv_$blockedUid", false)
        conversations
            .filter { !it.isGroup && it.participant.id == blockedUid }
            .forEach { conv -> prefs.setContactBlocked(conv.id, false) }
        viewModelScope.launch {
            moderationRepository?.unblockUser(blockedUid)
        }
    }

    fun refreshSavedContactsFromCloud(onResult: (Result<RefreshContactsOutcome>?) -> Unit) {
        if (_isRefreshingContacts.value) return
        _isRefreshingContacts.value = true
        viewModelScope.launch {
            val res = runCatching { contactsRepository?.refreshSavedContactsFromCloud() }.getOrNull()
            _isRefreshingContacts.value = false
            onResult(res)
        }
    }

    fun scanDeviceContactsIfPermitted() {
        if (!NativeAndroidContactsHelper.hasReadContactsPermission(appContext)) return
        viewModelScope.launch {
            val scanned = withContext(Dispatchers.IO) {
                NativeAndroidContactsHelper.scanDeviceContacts(appContext)
            }
            val matched = if (contactsRepository != null && scanned.isNotEmpty()) {
                runCatching { contactsRepository.matchDeviceContactsWithPlaspam(scanned) }.getOrDefault(scanned)
            } else {
                scanned
            }
            _detectedDeviceContacts.value = matched
        }
    }

    suspend fun matchDeviceContactsWithPlaspam(scanned: List<DetectedDeviceContact>): List<DetectedDeviceContact> {
        val enriched = contactsRepository?.matchDeviceContactsWithPlaspam(scanned) ?: scanned
        _detectedDeviceContacts.value = enriched
        return enriched
    }

    fun markContactSyncedToDevice(userId: String) {
        viewModelScope.launch { contactsRepository?.markContactSyncedToDevice(userId) }
    }

    fun deleteSavedContact(docId: String, onMessage: (String) -> Unit) {
        viewModelScope.launch {
            val result = contactsRepository?.deleteSavedContact(docId)
            val msg = if (result == null || result.isSuccess) {
                "Kontak siprime definitifman."
            } else {
                "Kontak la retire lokalman; senkronizasyon ap fini ak kont ou."
            }
            onMessage(msg)
        }
    }

    suspend fun saveContactOfflineFirst(
        firstName: String,
        lastName: String,
        phoneNumber: String,
        countryDialCode: String,
        username: String,
        bio: String,
        avatarUrl: String,
        syncedToDevice: Boolean
    ): Result<SaveContactOutcome>? {
        return contactsRepository?.saveContactOfflineFirst(
            firstName = firstName,
            lastName = lastName,
            phoneNumber = phoneNumber,
            countryDialCode = countryDialCode,
            username = username,
            bio = bio,
            avatarUrl = avatarUrl,
            syncedToDevice = syncedToDevice
        )
    }

    fun resolvePartnerSavedCoverUrl(participantId: String?): String {
        val pid = participantId.orEmpty()
        if (pid.isBlank()) return ""
        return settingsManager?.getCustomCoverUrl(pid).orEmpty()
    }

    fun observePartnerPublicProfile(participant: User?): Flow<CloudPublicProfile?> = flow {
        val repo = realMessagingRepo ?: return@flow
        val pid = participant?.id.orEmpty()
        val safeUsername = participant?.username?.takeIf { it.isNotBlank() }
        val resolvedUid = if (
            pid.isNotBlank() &&
            !pid.startsWith("contact_") &&
            !pid.startsWith("local_") &&
            !pid.startsWith("saved_")
        ) {
            pid
        } else if (safeUsername != null) {
            runCatching { repo.resolveUserByUsername(safeUsername)?.id }.getOrNull().orEmpty()
        } else {
            ""
        }
        if (resolvedUid.isNotBlank()) {
            repo.observePublicProfile(resolvedUid).collect { fetched ->
                if (fetched != null) emit(fetched)
            }
        }
    }

    val deletedConversationIds: StateFlow<Set<String>> = prefs.deletedConversationIdsFlow
    val pinnedConversationIds: StateFlow<Set<String>> = prefs.pinnedConversationIdsFlow
    val archivedConversationIds: StateFlow<Set<String>> = prefs.archivedConversationIdsFlow
    val muteConfigsMap: StateFlow<Map<String, ConversationMuteConfig>> = prefs.muteConfigsFlow
    val draftsMap: StateFlow<Map<String, String>> = prefs.draftsFlow
    val voiceDraftsMap: StateFlow<Map<String, VoiceDraftData>> = prefs.voiceDraftsFlow
    val contactCustomInfoMap: StateFlow<Map<String, ContactCustomInfo>> = prefs.contactCustomInfoFlow

    fun readStateVersion(): Int = prefs.readConversationStateSize
    fun applyReadState(conversations: List<Conversation>): List<Conversation> = prefs.applyReadState(conversations)
    fun markConversationRead(conversationId: String) = prefs.markConversationRead(conversationId)
    fun restoreDeletedConversation(conversationId: String) = prefs.restoreDeletedConversation(conversationId)
    fun getConversationPinnedAtMs(conversationId: String): Long = prefs.getConversationPinnedAtMs(conversationId)
    fun getConversationMuteConfig(conversationId: String, defaultMuted: Boolean): ConversationMuteConfig =
        prefs.getConversationMuteConfig(conversationId, defaultMuted)
    fun getPhoneNotificationSyncState(
        conversationId: String,
        conversationTitle: String,
        defaultMuted: Boolean = false
    ): PhoneNotificationSyncState = prefs.getPhoneNotificationSyncState(conversationId, conversationTitle, defaultMuted)
    fun loadChatDetailSnapshot(
        conversationId: String,
        partnerDisplayName: String,
        defaultMuted: Boolean
    ): ChatDetailLocalSnapshot = prefs.loadChatDetailSnapshot(conversationId, partnerDisplayName, defaultMuted)

    // Convenience forwards to prefs so composables never reference ChatDraftLocalStore directly
    fun getDraft(conversationId: String): String = prefs.getDraft(conversationId)
    fun saveDraft(conversationId: String, text: String) = prefs.saveDraft(conversationId, text)
    fun clearDraft(conversationId: String) = prefs.clearDraft(conversationId)
    fun getVoiceDraft(conversationId: String): VoiceDraftData? = prefs.getVoiceDraft(conversationId)
    fun saveVoiceDraft(conversationId: String, draft: VoiceDraftData) = prefs.saveVoiceDraft(conversationId, draft)
    fun clearVoiceDraft(conversationId: String, deleteFile: Boolean = true) = prefs.clearVoiceDraft(conversationId, deleteFile)
    fun getChatBackground(conversationId: String): String = loadChatDetailSnapshot(conversationId, "", false).chatBackgroundSpec
    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean = loadChatDetailSnapshot(conversationId, "", false).doodlesEnabled
    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAll: Boolean = false) =
        prefs.saveChatBackground(conversationId, bgSpec, applyToAll)
    fun resetChatBackground(conversationId: String) = prefs.resetChatBackground(conversationId)
    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) =
        prefs.setChatBackgroundDoodlesEnabled(conversationId, enabled)
    fun persistGalleryImageAsChatBackground(conversationId: String, sourceUri: Uri): String =
        prefs.persistGalleryImageAsChatBackground(conversationId, sourceUri)
    fun getContactCustomInfo(conversationId: String): ContactCustomInfo = prefs.getContactCustomInfo(conversationId)
    fun saveContactNicknameAndNote(conversationId: String, nickname: String, note: String): ContactCustomInfo =
        prefs.saveContactNicknameAndNote(conversationId, nickname, note)
    fun setContactBlocked(conversationId: String, blocked: Boolean): ContactCustomInfo =
        prefs.setContactBlocked(conversationId, blocked)
    fun toggleBlockContact(conversationId: String): ContactCustomInfo = prefs.toggleBlockContact(conversationId)
    fun toggleFavoriteMessages(conversationId: String, messageIds: Collection<String>): Pair<Boolean, Set<String>> =
        prefs.toggleFavoriteMessages(conversationId, messageIds)
    fun toggleLockMessages(conversationId: String, messageIds: Collection<String>): Pair<Boolean, Set<String>> =
        prefs.toggleLockMessages(conversationId, messageIds)
    fun markMessagesDeleted(conversationId: String, messageIds: Collection<String>): Set<String> =
        prefs.markMessagesDeleted(conversationId, messageIds)
    fun markMessageDeleted(conversationId: String, messageId: String): Set<String> =
        prefs.markMessageDeleted(conversationId, messageId)
    fun clearAllConversationMessages(
        conversationId: String,
        allMessageIds: Collection<String>,
        keepLockedMessages: Boolean
    ): Set<String> = prefs.clearAllConversationMessages(conversationId, allMessageIds, keepLockedMessages)
    fun deleteEntireConversation(
        conversationId: String,
        allMessageIds: Collection<String>,
        resetCustomBackground: Boolean
    ): Set<String> = prefs.deleteEntireConversation(conversationId, allMessageIds, resetCustomBackground)
    fun toggleMessageReaction(conversationId: String, messageId: String, emoji: String): Map<String, String> =
        prefs.toggleMessageReaction(conversationId, messageId, emoji)
    fun applyReactionToMessages(
        conversationId: String,
        messageIds: Collection<String>,
        emoji: String
    ): Map<String, String> = prefs.applyReactionToMessages(conversationId, messageIds, emoji)
    fun syncConversationMuteWithPhone(
        conversationId: String,
        conversationTitle: String,
        defaultMuted: Boolean
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> =
        prefs.syncConversationMuteWithPhone(conversationId, conversationTitle, defaultMuted)
    fun muteConversationForDuration(
        conversationId: String,
        conversationTitle: String,
        durationCode: String,
        showSilentVisualNotification: Boolean,
        vibrateEnabled: Boolean
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> =
        prefs.muteConversationForDuration(
            conversationId, conversationTitle, durationCode, showSilentVisualNotification, vibrateEnabled
        )
    fun unmuteConversation(
        conversationId: String,
        conversationTitle: String
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> =
        prefs.unmuteConversation(conversationId, conversationTitle)
    fun openSystemNotificationSettings(conversationId: String, conversationTitle: String) =
        prefs.openSystemNotificationSettings(conversationId, conversationTitle)
}

@Composable
internal fun rememberMessagingViewModel(override: MessagingViewModel? = null): MessagingViewModel {
    if (override != null) return override
    val owner = LocalViewModelStoreOwner.current
    if (owner != null) {
        return viewModel(viewModelStoreOwner = owner)
    }
    val app = LocalContext.current.applicationContext as Application
    return remember(app) { MessagingViewModel(app) }
}
