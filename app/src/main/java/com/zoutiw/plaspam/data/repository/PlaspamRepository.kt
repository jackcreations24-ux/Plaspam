package com.zoutiw.plaspam.data.repository

import android.content.Context
import android.util.Log
import com.zoutiw.plaspam.auth.PersistedSessionSnapshot
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.PlaspamDatabase
import com.zoutiw.plaspam.data.model.Comment
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LivePKBattleState
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.NotificationItem
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.data.remote.PlaspamRealMessagingRepository
import com.zoutiw.plaspam.data.remote.PlaspamRealSocialAndStatusRepository
import com.zoutiw.plaspam.data.settings.SettingsManager
import java.util.concurrent.atomic.AtomicBoolean
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CoroutineExceptionHandler
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

@OptIn(ExperimentalCoroutinesApi::class)
class PlaspamRepository(private val context: Context) {

    private val appContext: Context = context.applicationContext ?: context
    private val db: PlaspamDatabase = PlaspamDatabaseHelper.buildDatabase(appContext)
    private val dao: PlaspamDao = db.plaspamDao()
    private val scopeExceptionHandler = CoroutineExceptionHandler { _, throwable ->
        Log.e("PlaspamRepository", "Uncaught background coroutine exception", throwable)
    }
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob() + scopeExceptionHandler)
    private val idSequence = AtomicLong(0L)
    private val socialRepo = PlaspamRealSocialAndStatusRepository(appContext)
    private val realMessagingRepo = PlaspamRealMessagingRepository(appContext)

    private val isClosed = AtomicBoolean(false)

    private fun uniqueId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${idSequence.incrementAndGet()}"

    fun close() {
        if (!isClosed.compareAndSet(false, true)) return
        runCatching { coroutineScope.cancel() }
        synchronized(PlaspamDatabaseHelper.recoveryLock) {
            runCatching { db.close() }
        }
    }

    private val cachedSessionSnapshot = runCatching {
        SessionPersistenceManager(appContext).peekCachedSnapshot()
    }.getOrNull()

    val currentUser = MutableStateFlow(buildUserFromSnapshot(cachedSessionSnapshot))

    private fun buildUserFromSnapshot(snapshot: PersistedSessionSnapshot?): User {
        val uid = snapshot?.uid?.takeIf { !snapshot.explicitlyLoggedOut && it.isNotBlank() }.orEmpty()
        val cover = if (uid.isNotBlank()) {
            runCatching { SettingsManager.getInstance(appContext).getCustomCoverUrl(uid).orEmpty() }.getOrDefault("")
        } else ""
        return User(
            id = uid.ifBlank { "usr_guest" },
            username = snapshot?.username?.ifBlank { "itilizate" } ?: "itilizate",
            name = snapshot?.displayName?.ifBlank { "Itilizatè Plaspam" } ?: "Itilizatè Plaspam",
            avatarUrl = snapshot?.photoUrl.orEmpty(),
            bio = snapshot?.bio?.ifBlank { "Byenveni sou Plaspam!" } ?: "Byenveni sou Plaspam!",
            interests = emptyList(),
            followersCount = 0,
            followingCount = 0,
            isFollowing = false,
            isVerified = snapshot?.isVerifiedBadge ?: false,
            coverUrl = cover
        )
    }

    fun syncWithSessionSnapshot(snapshot: PersistedSessionSnapshot?) {
        if (snapshot == null || snapshot.explicitlyLoggedOut || snapshot.uid.isBlank()) return
        val existing = currentUser.value
        val cover = snapshot.coverUrl.ifBlank {
            runCatching { SettingsManager.getInstance(appContext).getCustomCoverUrl(snapshot.uid).orEmpty() }.getOrDefault("")
        }.ifBlank { existing.coverUrl }
        val updated = existing.copy(
            id = snapshot.uid,
            username = snapshot.username.ifBlank { existing.username },
            name = snapshot.displayName.ifBlank { existing.name },
            avatarUrl = snapshot.photoUrl.ifBlank { existing.avatarUrl },
            bio = snapshot.bio.ifBlank { existing.bio },
            isVerified = snapshot.isVerifiedBadge || existing.isVerified,
            coverUrl = cover
        )
        if (updated != existing) {
            currentUser.value = updated
        }
    }

    private val statusesDelegate = PlaspamStatusesAndNotificationsDelegate(
        context = appContext, dao = dao, coroutineScope = coroutineScope,
        currentUser = currentUser, uniqueId = ::uniqueId, socialRepo = socialRepo
    )

    private lateinit var liveBattleDelegate: PlaspamLiveBattleDelegate

    private val liveRoomDelegate = PlaspamLiveRoomAndGiftsDelegate(
        dao = dao, currentUser = currentUser, uniqueId = ::uniqueId,
        onGiftAppliedToBattle = { roomId, sender, giftName, comboCount, totalCost, side ->
            if (::liveBattleDelegate.isInitialized) {
                liveBattleDelegate.applyGiftToBattle(roomId, sender, giftName, comboCount, totalCost, side)
            }
        }
    )

    private val feedDelegate = PlaspamFeedSocialDelegate(
        context = appContext, dao = dao, coroutineScope = coroutineScope,
        currentUser = currentUser, uniqueId = ::uniqueId, socialRepo = socialRepo,
        onHostFollowingUpdated = { authorId, newFollowing ->
            liveRoomDelegate.updateHostFollowing(authorId, newFollowing)
        },
        onFollowingCountUpdated = { count ->
            val current = currentUser.value
            if (current.followingCount != count) currentUser.value = current.copy(followingCount = count)
        }
    )

    private val messagingDelegate = PlaspamMessagingDelegate(
        context = appContext, dao = dao, coroutineScope = coroutineScope,
        currentUser = currentUser, uniqueId = ::uniqueId,
        realMessagingRepo = realMessagingRepo, socialRepo = socialRepo,
        followingIdsFlow = feedDelegate.followingIdsFlow
    )

    val commentsFlow: StateFlow<Map<String, List<Comment>>> = combine(
        feedDelegate.commentsFlow, statusesDelegate.statusCommentsFlow
    ) { feedComments, statusComments ->
        LinkedHashMap<String, List<Comment>>(feedComments.size + statusComments.size).apply {
            putAll(feedComments)
            putAll(statusComments)
        }
    }.stateIn(coroutineScope, SharingStarted.Eagerly, emptyMap())

    val conversationsFlow: StateFlow<List<Conversation>> = messagingDelegate.conversationsFlow
    val personalAutoReplyConfig: StateFlow<PersonalAutoReplyConfig> = messagingDelegate.personalAutoReplyConfig
    val statusesFlow: StateFlow<List<StatusItem>> = statusesDelegate.statusesFlow
    val postsFlow: Flow<List<Post>> = feedDelegate.postsFlow
    val followingIdsFlow: Flow<Set<String>> = feedDelegate.followingIdsFlow
    val notificationsFlow: Flow<List<NotificationItem>> = statusesDelegate.notificationsFlow
    val userCoinBalance: StateFlow<Int> = liveRoomDelegate.userCoinBalance
    val liveSessionsFlow: StateFlow<List<LiveRoomSession>> = liveRoomDelegate.liveSessionsFlow
    val liveGiftCatalog: List<LiveGiftItem> = liveRoomDelegate.liveGiftCatalog
    val liveSupportersByRoom: StateFlow<Map<String, List<LiveSupporter>>> = liveRoomDelegate.liveSupportersByRoom
    val liveChatByRoom: StateFlow<Map<String, List<LiveChatMessage>>> = liveRoomDelegate.liveChatByRoom
    val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>> = liveRoomDelegate.liveGuestsByRoom
    val liveInvitationsByRoom: StateFlow<Map<String, List<LiveGuestInvitation>>> = liveRoomDelegate.liveInvitationsByRoom
    val mutedUsersByRoom: StateFlow<Map<String, Set<String>>> = liveRoomDelegate.mutedUsersByRoom
    val blockedUserIds: StateFlow<Set<String>> = liveRoomDelegate.blockedUserIds
    val livePKBattleByRoom: StateFlow<Map<String, LivePKBattleState>>

    init {
        liveBattleDelegate = PlaspamLiveBattleDelegate(
            currentUser = currentUser,
            liveSessionsFlow = liveRoomDelegate.liveSessionsFlow,
            liveGuestsByRoom = liveRoomDelegate.liveGuestsByRoom,
            liveSupportersByRoom = liveRoomDelegate.liveSupportersByRoom,
            appendLiveChatMessage = liveRoomDelegate::appendLiveChatMessage,
            uniqueId = ::uniqueId
        )
        livePKBattleByRoom = liveBattleDelegate.livePKBattleByRoom

        coroutineScope.launch {
            PlaspamDatabaseHelper.validateIntegrityOnBackground(
                appContext = appContext,
                db = db,
                isClosing = { isClosed.get() }
            )
            if (isClosed.get()) return@launch
            runCatching {
                dao.deleteLegacyDemoPosts()
                dao.deleteLegacyDemoMessages()
                dao.deleteLegacyDemoNotifications()
            }
            if (isClosed.get()) return@launch
            if (cachedSessionSnapshot == null) {
                runCatching { SessionPersistenceManager(appContext).reconcileAndLoadSnapshot() }
                    .getOrNull()?.let { syncWithSessionSnapshot(it) }
            }
        }

        coroutineScope.launch {
            currentUser
                .flatMapLatest { user ->
                    val authUid = realMessagingRepo.authenticatedUid()
                    if (!authUid.isNullOrBlank() && user.id == authUid && user.id != "usr_guest") {
                        realMessagingRepo.observePublicProfile(authUid)
                    } else flowOf(null)
                }
                .collectLatest { cloudProfile ->
                    if (cloudProfile != null) {
                        runCatching {
                            val current = currentUser.value
                            val targetFollowers = cloudProfile.followersCount.toInt().coerceAtLeast(0)
                            val targetFollowing = maxOf(cloudProfile.followingCount.toInt().coerceAtLeast(0), current.followingCount)
                            val resolvedAvatar = if (current.avatarUrl.isBlank() && cloudProfile.avatarUrl.isNotBlank()) cloudProfile.avatarUrl else current.avatarUrl
                            val resolvedCover = if (cloudProfile.coverUrl.isNotBlank() && (current.coverUrl.isBlank() || current.coverUrl.startsWith("file://"))) {
                                SettingsManager.getInstance(appContext).setCustomCoverUrl(current.id, cloudProfile.coverUrl)
                                cloudProfile.coverUrl
                            } else current.coverUrl
                            if (current.followersCount != targetFollowers || current.followingCount != targetFollowing ||
                                current.avatarUrl != resolvedAvatar || current.coverUrl != resolvedCover
                            ) {
                                currentUser.value = current.copy(
                                    followersCount = targetFollowers, followingCount = targetFollowing,
                                    avatarUrl = resolvedAvatar, coverUrl = resolvedCover
                                )
                            }
                        }
                    }
                }
        }
    }

    fun clearUserDataOnLogout() {
        currentUser.value = User(
            id = "usr_guest", username = "itilizate", name = "Itilizatè Plaspam",
            avatarUrl = "", bio = "Byenveni sou Plaspam!", interests = emptyList(),
            followersCount = 0, followingCount = 0, isFollowing = false, isVerified = false
        )
    }

    fun postUsefulIdeaAsync(
        title: String, content: String, mediaUrl: String? = null, mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0, audioTrackTitle: String = "", audioTrackUri: String? = null,
        categoryBadge: String = "Ide Itil", privacyAudience: String = "Tout kontak",
        durationHours: Int = 24, fontStyleIndex: Int = 0, textAlignIndex: Int = 0,
        giftId: String? = null, stickerId: String? = null, voiceDurationSeconds: Int = 0
    ) = statusesDelegate.postUsefulIdeaAsync(
        title, content, mediaUrl, mediaType, backgroundGradientIndex, audioTrackTitle,
        audioTrackUri, categoryBadge, privacyAudience, durationHours, fontStyleIndex, textAlignIndex,
        giftId, stickerId, voiceDurationSeconds
    )

    suspend fun postUsefulIdea(
        title: String, content: String, mediaUrl: String? = null, mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0, audioTrackTitle: String = "", audioTrackUri: String? = null,
        categoryBadge: String = "Ide Itil", privacyAudience: String = "Tout kontak",
        durationHours: Int = 24, fontStyleIndex: Int = 0, textAlignIndex: Int = 0,
        giftId: String? = null, stickerId: String? = null, voiceDurationSeconds: Int = 0
    ) = statusesDelegate.postUsefulIdea(
        title, content, mediaUrl, mediaType, backgroundGradientIndex, audioTrackTitle,
        audioTrackUri, categoryBadge, privacyAudience, durationHours, fontStyleIndex, textAlignIndex,
        giftId, stickerId, voiceDurationSeconds
    )

    fun syncStatusDetails(ownerUid: String, statusId: String) = statusesDelegate.syncStatusDetails(ownerUid, statusId)
    suspend fun markStatusViewed(statusId: String) = statusesDelegate.markStatusViewed(statusId)
    suspend fun toggleStatusLike(statusId: String) = statusesDelegate.toggleStatusLike(statusId)
    suspend fun reactToStatus(statusId: String, reactionId: String) = statusesDelegate.reactToStatus(statusId, reactionId)
    suspend fun updateStatus(
        statusId: String, title: String, content: String, mediaUrl: String?,
        backgroundGradientIndex: Int, categoryBadge: String, privacyAudience: String,
        fontStyleIndex: Int, textAlignIndex: Int
    ): Result<Unit> = statusesDelegate.updateStatus(
        statusId, title, content, mediaUrl, backgroundGradientIndex,
        categoryBadge, privacyAudience, fontStyleIndex, textAlignIndex
    )
    suspend fun deleteStatus(statusId: String): Result<Unit> = statusesDelegate.deleteStatus(statusId)

    suspend fun recordInteraction(postId: String, boost: Float = 2.5f) = feedDelegate.recordInteraction(postId, boost)
    suspend fun toggleLike(postId: String, currentLiked: Boolean, currentCount: Int) = feedDelegate.toggleLike(postId, currentLiked, currentCount)
    suspend fun toggleSave(postId: String, currentSaved: Boolean) = feedDelegate.toggleSave(postId, currentSaved)
    suspend fun toggleFollowAuthor(authorId: String, currentFollowing: Boolean) {
        feedDelegate.toggleFollowAuthor(authorId, currentFollowing)
        messagingDelegate.updateParticipantFollowState(authorId, !currentFollowing)
    }
    suspend fun purchaseKnowledge(post: Post): Boolean = feedDelegate.purchaseKnowledge(post)
    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) {
        if (runCatching { dao.getStatusById(postId) }.getOrNull() != null) statusesDelegate.addStatusComment(postId, text, parentCommentId)
        else feedDelegate.addComment(postId, text, parentCommentId)
    }
    fun likeComment(postId: String, commentId: String) = feedDelegate.likeComment(postId, commentId)
    fun reactToComment(postId: String, commentId: String, reaction: String) = feedDelegate.reactToComment(postId, commentId, reaction)
    suspend fun createKnowledgePost(title: String, content: String, priceUsd: Double, resourceType: String, tags: List<String>, mediaUrl: String = "") =
        feedDelegate.createKnowledgePost(title, content, priceUsd, resourceType, tags, mediaUrl)
    suspend fun createGeneralPost(title: String, content: String, mediaUrl: String, type: PostType, tags: List<String>, priceUsd: Double = 0.0, customThumbnailUrl: String = ""): String =
        feedDelegate.createGeneralPost(title, content, mediaUrl, type, tags, priceUsd, customThumbnailUrl)
    suspend fun updatePost(postId: String, title: String, content: String) = feedDelegate.updatePost(postId, title, content)
    suspend fun updatePostAdvanced(postId: String, title: String, content: String, thumbnailUrl: String, priceUsd: Double, tags: List<String>) =
        feedDelegate.updatePostAdvanced(postId, title, content, thumbnailUrl, priceUsd, tags)
    suspend fun deletePost(postId: String) = feedDelegate.deletePost(postId)

    fun getMessages(conversationId: String): Flow<List<Message>> = messagingDelegate.getMessages(conversationId)
    suspend fun sendMessage(conversationId: String, text: String, mediaUrl: String? = null, mediaType: String? = null, isOutgoing: Boolean = true) =
        messagingDelegate.sendMessage(conversationId, text, mediaUrl, mediaType, isOutgoing)
    fun setActiveOpenConversation(conversationId: String?) = messagingDelegate.setActiveOpenConversation(conversationId)
    suspend fun setTypingStatus(conversationId: String, isTyping: Boolean) = messagingDelegate.setTypingStatus(conversationId, isTyping)
    suspend fun updatePresence(isOnline: Boolean, showActivityStatus: Boolean, showLastSeen: Boolean) =
        messagingDelegate.updatePresence(isOnline, showActivityStatus, showLastSeen)
    fun updatePresenceAsync(isOnline: Boolean, showActivityStatus: Boolean, showLastSeen: Boolean) {
        coroutineScope.launch { messagingDelegate.updatePresence(isOnline, showActivityStatus, showLastSeen) }
    }
    suspend fun markConversationAsRead(conversationId: String) = messagingDelegate.markConversationAsRead(conversationId)
    fun ensureDirectConversation(user: User, initialLastMessage: String = ""): Conversation = messagingDelegate.ensureDirectConversation(user, initialLastMessage)
    suspend fun retryMessage(messageId: String, conversationId: String = "") = messagingDelegate.retryMessage(messageId, conversationId)
    suspend fun savePersonalAutoReplyConfig(enabled: Boolean, message: String) = messagingDelegate.savePersonalAutoReplyConfig(enabled, message)
    suspend fun fetchSyncedPublicProfile(uid: String, username: String = ""): User? = messagingDelegate.fetchSyncedPublicProfile(uid, username)
    fun observePublicProfile(uid: String) = realMessagingRepo.observePublicProfile(uid)
    suspend fun syncPublicProfile(user: User, isOnline: Boolean = true, showActivityStatus: Boolean = true, showLastSeen: Boolean = true) =
        realMessagingRepo.syncPublicProfile(user, isOnline, showActivityStatus, showLastSeen)

    suspend fun markNotificationRead(id: String) = statusesDelegate.markNotificationRead(id)
    suspend fun markAllNotificationsRead() = statusesDelegate.markAllNotificationsRead()
    suspend fun notifyPayoutProcessed(methodDetails: String) = statusesDelegate.notifyPayoutProcessed(methodDetails)

    fun getOrCreateLiveRoomForPost(post: Post): LiveRoomSession = liveRoomDelegate.getOrCreateLiveRoomForPost(post)
    suspend fun startHostLiveSession(title: String, description: String, topicTag: String, activeEffect: LiveStreamEffect = LiveStreamEffect.NONE, allowGuests: Boolean = true): LiveRoomSession =
        liveRoomDelegate.startHostLiveSession(title, description, topicTag, activeEffect, allowGuests)
    fun joinLiveRoom(roomId: String) = liveRoomDelegate.joinLiveRoom(roomId)
    fun leaveLiveRoom(roomId: String) = liveRoomDelegate.leaveLiveRoom(roomId)
    suspend fun endHostLiveSession(roomId: String): LiveRoomSession? = liveRoomDelegate.endHostLiveSession(roomId)
    fun sendLiveChatMessage(roomId: String, text: String): Boolean = liveRoomDelegate.sendLiveChatMessage(roomId, text)
    fun appendLiveChatMessage(roomId: String, message: LiveChatMessage) = liveRoomDelegate.appendLiveChatMessage(roomId, message)
    fun sendLiveGiftVerified(roomId: String, giftId: String, comboCount: Int = 1, clientRequestId: String, targetContenderSide: Int = 1): LiveCoinTransactionResult =
        liveRoomDelegate.sendLiveGiftVerified(roomId, giftId, comboCount, clientRequestId, targetContenderSide)
    fun rechargeCoinWallet(amount: Int) = liveRoomDelegate.rechargeCoinWallet(amount)
    fun sendLiveReactions(roomId: String, count: Int = 1) = liveRoomDelegate.sendLiveReactions(roomId, count)
    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) = liveRoomDelegate.inviteGuestToLiveRoom(roomId, targetUser)
    fun requestToJoinAsGuest(roomId: String) = liveRoomDelegate.requestToJoinAsGuest(roomId)
    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) = liveRoomDelegate.respondToGuestInvitation(roomId, invitationId, accept)
    fun toggleGuestMic(roomId: String, userId: String) = liveRoomDelegate.toggleGuestMic(roomId, userId)
    fun toggleGuestCamera(roomId: String, userId: String) = liveRoomDelegate.toggleGuestCamera(roomId, userId)
    fun removeGuestParticipant(roomId: String, userId: String) = liveRoomDelegate.removeGuestParticipant(roomId, userId)

    fun togglePKBattle(roomId: String, enable: Boolean) = liveBattleDelegate.togglePKBattle(roomId, enable)
    fun startCoHostPKBattle(roomId: String, contenderA: User, contenderB: User, selectedJudges: List<User>): LivePKBattleState =
        liveBattleDelegate.startCoHostPKBattle(roomId, contenderA, contenderB, selectedJudges)
    fun submitJudgeScoreForBattle(roomId: String, judgeUserId: String, scoreForA: Int, scoreForB: Int) =
        liveBattleDelegate.submitJudgeScoreForBattle(roomId, judgeUserId, scoreForA, scoreForB)
    fun tickPKBattle(roomId: String, hostBoost: Int = 0, opponentBoost: Int = 0) =
        liveBattleDelegate.tickPKBattle(roomId, hostBoost, opponentBoost)
    fun updateLiveRoomSettings(roomId: String, effect: LiveStreamEffect? = null, slowMode: Boolean? = null, giftSound: Boolean? = null, allowGuests: Boolean? = null) =
        liveRoomDelegate.updateLiveRoomSettings(roomId, effect, slowMode, giftSound, allowGuests)
    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) = liveRoomDelegate.muteUserInLiveRoom(roomId, userId, mute)
    fun blockUserFromLive(userId: String) = liveRoomDelegate.blockUserFromLive(userId)
    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) = liveRoomDelegate.reportLiveRoomOrUser(roomId, targetUserId, reason)

    fun getChatBackground(conversationId: String): String = messagingDelegate.getChatBackground(conversationId)
    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAllChats: Boolean = false) = messagingDelegate.saveChatBackground(conversationId, bgSpec, applyToAllChats)
    fun resetChatBackground(conversationId: String) = messagingDelegate.resetChatBackground(conversationId)
    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean = messagingDelegate.getChatBackgroundDoodlesEnabled(conversationId)
    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) = messagingDelegate.setChatBackgroundDoodlesEnabled(conversationId, enabled)
    fun setConversationsPinned(conversationIds: Collection<String>, pinned: Boolean) = messagingDelegate.setConversationsPinned(conversationIds, pinned)
    fun setConversationsArchived(conversationIds: Collection<String>, archived: Boolean) = messagingDelegate.setConversationsArchived(conversationIds, archived)
    fun setConversationsMuted(conversationIds: Collection<String>, muted: Boolean) = messagingDelegate.setConversationsMuted(conversationIds, muted)
    suspend fun deleteConversationsForMe(conversationIds: Collection<String>) = messagingDelegate.deleteConversationsForMe(conversationIds)
    suspend fun deleteAndResetConversationsForEveryone(conversationIds: Collection<String>) = messagingDelegate.deleteAndResetConversationsForEveryone(conversationIds)

    companion object {
        @Volatile
        private var INSTANCE: PlaspamRepository? = null

        fun getInstance(context: Context): PlaspamRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: PlaspamRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
