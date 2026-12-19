package com.zoutiw.plaspam.data.repository

import android.content.Context
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.MessageStatus
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.CloudConversationDoc
import com.zoutiw.plaspam.data.remote.CloudConversationPrefDoc
import com.zoutiw.plaspam.data.remote.CloudConversationsSnapshot
import com.zoutiw.plaspam.data.remote.CloudPublicProfile
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import java.util.Collections
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

internal class PlaspamMessagingDelegate(
    private val context: Context,
    private val dao: PlaspamDao,
    private val coroutineScope: CoroutineScope,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val realMessagingRepo: PlaspamRealMessagingRepository,
    private val socialRepo: PlaspamRealSocialAndStatusRepository,
    private val followingIdsFlow: Flow<Set<String>>
) {
    private val settingsManager = SettingsManager(context.applicationContext)

    private val _conversationsFlow = MutableStateFlow<List<Conversation>>(emptyList())
    val conversationsFlow: StateFlow<List<Conversation>> = _conversationsFlow.asStateFlow()

    val personalAutoReplyConfig: StateFlow<PersonalAutoReplyConfig> = settingsManager.personalAutoReply

    private val publicProfileCache = ConcurrentHashMap<String, CloudPublicProfile>()
    private val partnerProfileJobs = ConcurrentHashMap<String, Job>()
    private val cloudConversationsById = ConcurrentHashMap<String, CloudConversationDoc>()
    private val activeMessageListenerJobs = ConcurrentHashMap<String, Job>()

    private val latestCloudConversationsSnapshot = MutableStateFlow(CloudConversationsSnapshot())
    private val latestCloudPrefs = MutableStateFlow<Map<String, CloudConversationPrefDoc>>(emptyMap())
    private val knownCloudDmIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val typingExpiryTick = MutableStateFlow(0L)
    private val notifiedIncomingMessageIds = Collections.synchronizedSet(mutableSetOf<String>())
    private val sessionStartMs = System.currentTimeMillis()

    @Volatile
    private var activeOpenConversationId: String? = null
    @Volatile
    private var lastShowActivityStatus: Boolean = true
    @Volatile
    private var lastShowLastSeen: Boolean = true

    private var cloudSyncJob: Job? = null
    private var syncedUid: String? = null

    private val syncHelper = PlaspamMessagingSyncHelper(
        context = context,
        dao = dao,
        coroutineScope = coroutineScope,
        currentUser = currentUser,
        realMessagingRepo = realMessagingRepo,
        settingsManager = settingsManager,
        conversationsFlow = _conversationsFlow,
        publicProfileCache = publicProfileCache,
        partnerProfileJobs = partnerProfileJobs,
        cloudConversationsById = cloudConversationsById,
        activeMessageListenerJobs = activeMessageListenerJobs,
        latestCloudPrefs = latestCloudPrefs,
        knownCloudDmIds = knownCloudDmIds,
        notifiedIncomingMessageIds = notifiedIncomingMessageIds,
        sessionStartMs = sessionStartMs,
        getActiveOpenConversationId = { activeOpenConversationId },
        onMarkConversationAsRead = { markConversationAsRead(it) }
    )

    private val preferencesHelper = PlaspamMessagingPreferencesHelper(
        context = context,
        dao = dao,
        coroutineScope = coroutineScope,
        realMessagingRepo = realMessagingRepo,
        conversationsFlow = _conversationsFlow,
        latestCloudPrefs = latestCloudPrefs,
        onPurgeLocalConversation = { syncHelper.purgeLocalConversationAfterBilateralReset(it) }
    )

    private val sendDelegate = PlaspamMessagingSendDelegate(
        context = context,
        dao = dao,
        currentUser = currentUser,
        uniqueId = uniqueId,
        realMessagingRepo = realMessagingRepo,
        conversationsFlow = _conversationsFlow,
        publicProfileCache = publicProfileCache,
        latestCloudPrefs = latestCloudPrefs,
        syncHelper = syncHelper,
        preferencesHelper = preferencesHelper
    )

    init {
        coroutineScope.launch {
            currentUser.collectLatest { user ->
                val authUid = realMessagingRepo.authenticatedUid()
                if (!authUid.isNullOrBlank() && user.id == authUid && user.id != "usr_guest") {
                    if (syncedUid != authUid) {
                        startCloudSyncForUser(authUid)
                    }
                    realMessagingRepo.syncPublicProfile(
                        user = user,
                        isOnline = true,
                        showActivityStatus = lastShowActivityStatus,
                        showLastSeen = lastShowLastSeen
                    )
                } else if (user.id == "usr_guest") {
                    stopCloudSync()
                }
            }
        }

        coroutineScope.launch {
            combine(
                latestCloudConversationsSnapshot,
                latestCloudPrefs,
                followingIdsFlow,
                typingExpiryTick
            ) { cloudSnap, prefsMap, followingIds, _ ->
                Triple(cloudSnap, prefsMap, followingIds)
            }.collectLatest { (cloudSnap, prefsMap, followingIds) ->
                val myUid = syncedUid ?: return@collectLatest
                syncHelper.mergeCloudConversations(myUid, cloudSnap, prefsMap, followingIds)
            }
        }

        coroutineScope.launch {
            while (isActive) {
                delay(3000L)
                val now = System.currentTimeMillis()
                val hasActiveTyping = cloudConversationsById.values.any { doc ->
                    doc.typingTimestamps.values.any { ts -> ts > 0L && (now - ts) in 0L..10_000L }
                }
                if (hasActiveTyping) {
                    typingExpiryTick.value = now
                }
            }
        }
    }

    fun startCloudSyncForUser(myUid: String) {
        if (myUid.isBlank()) return
        stopCloudSync()
        syncedUid = myUid
        cloudSyncJob = coroutineScope.launch {
            launch {
                realMessagingRepo.observePersonalAutoReplyConfig(myUid).collectLatest { cloudConfig ->
                    settingsManager.setPersonalAutoReply(
                        enabled = cloudConfig.enabled,
                        message = cloudConfig.message,
                        updatedAtMs = cloudConfig.updatedAtMs
                    )
                }
            }

            launch {
                realMessagingRepo.observeConversationPrefs(myUid).collectLatest { prefsMap ->
                    prefsMap.forEach { (convId, pref) ->
                        ChatDraftLocalStore.setConversationPinned(context, convId, pref.pinned, pref.pinnedAtMs)
                        ChatDraftLocalStore.setConversationArchived(context, convId, pref.archived, pref.archivedAtMs)
                        if (pref.clearedBeforeMs > ChatDraftLocalStore.getClearedBeforeMs(context, convId)) {
                            ChatDraftLocalStore.setClearedBeforeMs(context, convId, pref.clearedBeforeMs)
                            runCatching { dao.deleteMessagesBefore(convId, pref.clearedBeforeMs) }
                        }
                        val localMuted = ChatDraftLocalStore.getConversationMuteConfig(context, convId).isCurrentlyActive()
                        if (localMuted != pref.muted) {
                            ChatDraftLocalStore.setConversationMutedInstant(
                                context = context,
                                conversationId = convId,
                                conversationTitle = "Konvèsasyon Plaspam",
                                muted = pref.muted
                            )
                        }
                    }
                    latestCloudPrefs.value = prefsMap
                }
            }

            launch {
                realMessagingRepo.observeMyConversationsWithMeta(myUid).collectLatest { snap ->
                    val currentCloudIds = snap.conversations
                        .map { it.conversationId.ifBlank { it.id } }
                        .filter { it.isNotBlank() }
                        .toSet()

                    snap.conversations.forEach { doc ->
                        val cid = doc.conversationId.ifBlank { doc.id }
                        if (cid.isNotBlank()) {
                            cloudConversationsById[cid] = doc
                            if (realMessagingRepo.isDeterministicDmId(cid)) {
                                knownCloudDmIds.add(cid)
                            }
                        }
                    }

                    if (!snap.isFromCache) {
                        val roomDmIds = runCatching { dao.getDistinctDmConversationIds() }.getOrDefault(emptyList())
                        val candidatesToCheck = (knownCloudDmIds.toSet() + roomDmIds)
                        val remotelyDeletedDms = candidatesToCheck.filter { dmId ->
                            realMessagingRepo.isDeterministicDmId(dmId) && dmId !in currentCloudIds
                        }
                        remotelyDeletedDms.forEach { removedDmId ->
                            syncHelper.purgeLocalConversationAfterBilateralReset(removedDmId)
                        }
                    }

                    latestCloudConversationsSnapshot.value = snap
                }
            }
        }
    }

    fun stopCloudSync() {
        cloudSyncJob?.cancel()
        cloudSyncJob = null
        syncedUid = null
        activeMessageListenerJobs.values.forEach { it.cancel() }
        activeMessageListenerJobs.clear()
        partnerProfileJobs.values.forEach { it.cancel() }
        partnerProfileJobs.clear()
        cloudConversationsById.clear()
        knownCloudDmIds.clear()
        latestCloudConversationsSnapshot.value = CloudConversationsSnapshot()
        latestCloudPrefs.value = emptyMap()
    }

    fun getMessages(conversationId: String): Flow<List<Message>> {
        if (realMessagingRepo.isDeterministicDmId(conversationId)) {
            syncHelper.ensureCloudMessageListener(conversationId)
        }
        return dao.getMessagesForConversation(conversationId)
            .catch { emit(emptyList()) }
            .map { entities ->
                entities.map { entity ->
                    Message(
                        id = entity.id,
                        conversationId = entity.conversationId,
                        senderId = entity.senderId,
                        text = entity.text,
                        mediaUrl = entity.mediaUrl,
                        mediaType = entity.mediaType,
                        timestamp = entity.timestamp,
                        status = try { MessageStatus.valueOf(entity.status) } catch (_: Exception) { MessageStatus.SENT },
                        isOutgoing = entity.isOutgoing
                    )
                }
            }
    }

    fun setActiveOpenConversation(conversationId: String?) {
        activeOpenConversationId = conversationId
        if (!conversationId.isNullOrBlank()) {
            coroutineScope.launch { markConversationAsRead(conversationId) }
        }
    }

    suspend fun setTypingStatus(conversationId: String, isTyping: Boolean) {
        val myUid = realMessagingRepo.authenticatedUid() ?: return
        if (!realMessagingRepo.isDeterministicDmId(conversationId)) return
        realMessagingRepo.setTypingTimestamp(conversationId, myUid, isTyping)
    }

    suspend fun updatePresence(isOnline: Boolean, showActivityStatus: Boolean, showLastSeen: Boolean) {
        lastShowActivityStatus = showActivityStatus
        lastShowLastSeen = showLastSeen
        realMessagingRepo.updatePresence(isOnline, showActivityStatus, showLastSeen)
    }

    suspend fun sendMessage(
        conversationId: String,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isOutgoing: Boolean = true
    ) = sendDelegate.sendMessage(conversationId, text, mediaUrl, mediaType, isOutgoing)

    suspend fun markConversationAsRead(conversationId: String) {
        PlaspamChatStateStore.markConversationRead(conversationId)
        val myUid = realMessagingRepo.authenticatedUid()
        val effectiveUserId = myUid ?: currentUser.value.id
        if (effectiveUserId.isNotBlank()) {
            val relatedNotifs = runCatching {
                dao.getUnreadNotificationsForTarget(effectiveUserId, NotificationType.MESSAGE.name, conversationId)
            }.getOrDefault(emptyList())
            runCatching {
                dao.markNotificationsReadForTarget(effectiveUserId, NotificationType.MESSAGE.name, conversationId)
            }
            if (relatedNotifs.isNotEmpty()) {
                coroutineScope.launch {
                    socialRepo.markAllNotificationsRead(effectiveUserId, relatedNotifs.map { it.id })
                }
            }
        }
        if (!myUid.isNullOrBlank() && realMessagingRepo.isDeterministicDmId(conversationId)) {
            coroutineScope.launch { realMessagingRepo.markConversationRead(conversationId, myUid) }
        }
        val currentList = PlaspamChatStateStore.applyReadState(_conversationsFlow.value)
        _conversationsFlow.value = currentList.map { conv ->
            if (conv.id == conversationId) conv.copy(unreadCount = 0) else conv
        }
    }

    fun ensureDirectConversation(user: User, initialLastMessage: String = ""): Conversation {
        val currentList = PlaspamChatStateStore.applyReadState(_conversationsFlow.value)
        val cleanName = user.name.trim()
        val cleanUsername = user.username.trim().removePrefix("@")
        val myUid = realMessagingRepo.authenticatedUid()
        val validMyUid = myUid?.takeIf { it.isNotBlank() }
        val canUseDeterministicDm = validMyUid != null &&
            user.id.isNotBlank() &&
            user.id != validMyUid &&
            user.id != "usr_guest" &&
            !user.id.startsWith("conv_") &&
            !user.id.startsWith("contact_") &&
            !user.id.startsWith("local_")
        val deterministicId = if (canUseDeterministicDm && validMyUid != null) {
            realMessagingRepo.deterministicDmConversationId(validMyUid, user.id)
        } else null

        val existing = currentList.find { conv ->
            !conv.isGroup && (
                (deterministicId != null && conv.id == deterministicId) ||
                    conv.participant.id == user.id ||
                    conv.id == "conv_${user.id}" ||
                    (cleanUsername.isNotBlank() && conv.participant.username.removePrefix("@").equals(cleanUsername, ignoreCase = true)) ||
                    (cleanName.isNotBlank() && conv.participant.name.equals(cleanName, ignoreCase = true))
                )
        }
        if (existing != null) {
            val resolvedAvatar = user.avatarUrl.ifBlank { existing.participant.avatarUrl }
            val resolvedCover = user.coverUrl.ifBlank { existing.participant.coverUrl }
            val updatedParticipant = existing.participant.copy(avatarUrl = resolvedAvatar, coverUrl = resolvedCover)
            val resolved = if (updatedParticipant != existing.participant) existing.copy(participant = updatedParticipant) else existing
            if (resolved != existing || _conversationsFlow.value.none { it.id == resolved.id }) {
                val baseList = _conversationsFlow.value.ifEmpty { currentList }
                _conversationsFlow.value = listOf(resolved) + baseList.filterNot { it.id == resolved.id }
            }
            if (realMessagingRepo.isDeterministicDmId(resolved.id)) {
                syncHelper.ensureCloudMessageListener(resolved.id)
                syncHelper.ensurePartnerProfileObserver(resolved.participant.id)
            }
            return resolved
        }

        val newConvId = deterministicId ?: if (user.id.startsWith("conv_")) user.id else "conv_${user.id}"
        val cachedCover = user.coverUrl.ifBlank { settingsManager.getCustomCoverUrl(user.id).orEmpty() }
        val cachedProfile = publicProfileCache[user.id]
        val hydratedUser = user.copy(
            coverUrl = cachedCover,
            isOnline = cachedProfile?.isOnline ?: user.isOnline,
            lastActiveAtMs = cachedProfile?.lastActiveAt ?: user.lastActiveAtMs
        )
        val newConv = Conversation(
            id = newConvId,
            participant = hydratedUser,
            lastMessage = initialLastMessage.ifBlank { "Kòmanse yon konvèsasyon ak ${user.name}" },
            lastTimestamp = System.currentTimeMillis(),
            unreadCount = 0,
            isOnline = hydratedUser.isOnline,
            isVerified = user.isVerified,
            formattedTime = "kounye a",
            lastActiveAtMs = hydratedUser.lastActiveAtMs
        )
        val baseList = _conversationsFlow.value.ifEmpty { currentList }
        _conversationsFlow.value = listOf(newConv) + baseList.filterNot { it.id == newConv.id }
        if (realMessagingRepo.isDeterministicDmId(newConvId)) {
            syncHelper.ensureCloudMessageListener(newConvId)
            syncHelper.ensurePartnerProfileObserver(user.id)
        }
        return newConv
    }

    suspend fun savePersonalAutoReplyConfig(enabled: Boolean, message: String): Result<PersonalAutoReplyConfig> {
        val nowMs = System.currentTimeMillis()
        settingsManager.setPersonalAutoReply(enabled, message, nowMs)
        val cloudResult = realMessagingRepo.savePersonalAutoReplyConfig(enabled, message)
        return if (cloudResult.isSuccess) cloudResult else Result.success(settingsManager.personalAutoReply.value)
    }

    suspend fun fetchSyncedPublicProfile(uid: String, username: String = ""): User? {
        val cleanUid = uid.trim()
        if (cleanUid.isNotBlank() && !cleanUid.startsWith("contact_") && !cleanUid.startsWith("local_")) {
            val cached = publicProfileCache[cleanUid]
            if (cached != null) return cached.toUser()
            val fetched = realMessagingRepo.fetchPublicProfile(cleanUid)
            if (fetched != null) {
                publicProfileCache[cleanUid] = fetched
                syncHelper.applyProfileSnapshotToConversations(fetched)
                return fetched.toUser()
            }
        }
        if (username.isNotBlank()) {
            return realMessagingRepo.resolveUserByUsername(username)
        }
        return null
    }

    fun updateParticipantFollowState(userId: String, isFollowing: Boolean) {
        if (userId.isBlank()) return
        _conversationsFlow.value = _conversationsFlow.value.map { conv ->
            if (conv.participant.id == userId) conv.copy(participant = conv.participant.copy(isFollowing = isFollowing)) else conv
        }
    }

    suspend fun retryMessage(messageId: String, conversationId: String = "") =
        sendDelegate.retryMessage(messageId, conversationId)

    fun getChatBackground(conversationId: String): String =
        preferencesHelper.getChatBackground(conversationId)

    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAllChats: Boolean = false) =
        preferencesHelper.saveChatBackground(conversationId, bgSpec, applyToAllChats)

    fun resetChatBackground(conversationId: String) =
        preferencesHelper.resetChatBackground(conversationId)

    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean =
        preferencesHelper.getChatBackgroundDoodlesEnabled(conversationId)

    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) =
        preferencesHelper.setChatBackgroundDoodlesEnabled(conversationId, enabled)

    fun setConversationsPinned(conversationIds: Collection<String>, pinned: Boolean) =
        preferencesHelper.setConversationsPinned(conversationIds, pinned)

    fun setConversationsArchived(conversationIds: Collection<String>, archived: Boolean) =
        preferencesHelper.setConversationsArchived(conversationIds, archived)

    fun setConversationsMuted(conversationIds: Collection<String>, muted: Boolean) =
        preferencesHelper.setConversationsMuted(conversationIds, muted)

    suspend fun deleteConversationsForMe(conversationIds: Collection<String>) =
        preferencesHelper.deleteConversationsForMe(conversationIds)

    suspend fun deleteAndResetConversationsForEveryone(conversationIds: Collection<String>) =
        preferencesHelper.deleteAndResetConversationsForEveryone(conversationIds)
}
