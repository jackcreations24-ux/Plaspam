package com.zoutiw.plaspam.data.repository

import android.content.Context
import androidx.room.Room
import com.zoutiw.plaspam.auth.SessionPersistenceManager
import com.zoutiw.plaspam.data.local.GwowDao
import com.zoutiw.plaspam.data.local.GwowDatabase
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
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.StatusItem
import com.zoutiw.plaspam.data.model.User
import java.util.concurrent.atomic.AtomicLong
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.withTimeoutOrNull

typealias PlaspamRepository = GwowRepository

class GwowRepository(private val context: Context) {

    private val db: GwowDatabase = Room.databaseBuilder(
        context.applicationContext,
        GwowDatabase::class.java,
        "gwow_database.db"
    )
        .fallbackToDestructiveMigration(true)
        .fallbackToDestructiveMigrationOnDowngrade(true)
        .build()

    private val dao: GwowDao = db.gwowDao()
    private val coroutineScope = CoroutineScope(Dispatchers.IO + SupervisorJob())
    private val idSequence = AtomicLong(0L)

    private fun uniqueId(prefix: String): String =
        "${prefix}_${System.currentTimeMillis()}_${idSequence.incrementAndGet()}"

    fun close() {
        runCatching {
            val job = coroutineScope.coroutineContext[Job]
            coroutineScope.cancel()
            if (job != null) {
                runBlocking {
                    withTimeoutOrNull(2000L) {
                        job.join()
                    }
                }
            }
        }
        runCatching { db.close() }
    }

    private val initialPersistedSession = runCatching {
        SessionPersistenceManager(context.applicationContext).reconcileAndLoadSnapshot()
    }.getOrNull()

    val currentUser = MutableStateFlow(
        User(
            id = initialPersistedSession?.uid?.ifBlank { "usr_current_8921" } ?: "usr_current_8921",
            username = initialPersistedSession?.username?.ifBlank { "alex.gwow" } ?: "alex.gwow",
            name = initialPersistedSession?.displayName?.ifBlank { "Alexandre Dupont" } ?: "Alexandre Dupont",
            avatarUrl = initialPersistedSession?.photoUrl?.ifBlank {
                "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80"
            } ?: "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            bio = initialPersistedSession?.bio?.ifBlank {
                "Antreprenè dijital & kreyatè kontni edikatif. Mwen pataje estrateji AI, kodaj, ak biznis sou entènèt."
            } ?: "Antreprenè dijital & kreyatè kontni edikatif. Mwen pataje estrateji AI, kodaj, ak biznis sou entènèt.",
            interests = listOf("Teknoloji", "AI & Dev", "Finans", "Design UI/UX", "Konesans"),
            followersCount = 1420,
            followingCount = 388,
            isFollowing = false,
            isVerified = initialPersistedSession?.isVerifiedBadge ?: true
        )
    )

    private val statusesDelegate = PlaspamStatusesAndNotificationsDelegate(
        context = context,
        dao = dao,
        coroutineScope = coroutineScope,
        currentUser = currentUser,
        uniqueId = ::uniqueId
    )

    private val messagingDelegate = PlaspamMessagingDelegate(
        context = context,
        dao = dao,
        coroutineScope = coroutineScope,
        currentUser = currentUser,
        uniqueId = ::uniqueId
    )

    private lateinit var liveBattleDelegate: PlaspamLiveBattleDelegate

    private val liveRoomDelegate = PlaspamLiveRoomAndGiftsDelegate(
        dao = dao,
        currentUser = currentUser,
        uniqueId = ::uniqueId,
        onGiftAppliedToBattle = { roomId, sender, giftName, comboCount, totalCost, side ->
            liveBattleDelegate.applyGiftToBattle(roomId, sender, giftName, comboCount, totalCost, side)
        }
    )

    private val feedDelegate = PlaspamFeedSocialDelegate(
        context = context,
        dao = dao,
        currentUser = currentUser,
        uniqueId = ::uniqueId,
        onHostFollowingUpdated = { authorId, newFollowing ->
            liveRoomDelegate.updateHostFollowing(authorId, newFollowing)
        }
    )

    val commentsFlow: StateFlow<Map<String, List<Comment>>> = feedDelegate.commentsFlow
    val conversationsFlow: StateFlow<List<Conversation>> = messagingDelegate.conversationsFlow
    val statusesFlow: StateFlow<List<StatusItem>> = statusesDelegate.statusesFlow
    val postsFlow: Flow<List<Post>> = feedDelegate.postsFlow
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

        registerPlaspamKnowledgeBlueprints(feedDelegate.knowledgeDetailsMap)
        coroutineScope.launch {
            try {
                seedInitialDataIfNeeded()
            } catch (e: CancellationException) {
                throw e
            } catch (_: Throwable) {
                // Ignore transient DB closure or test teardown interruption
            }
        }
    }

    private suspend fun seedInitialDataIfNeeded() {
        val seededComments = seedPlaspamPostsAndCommentsIfNeeded(context, dao)
        feedDelegate.seedComments(seededComments)
        messagingDelegate.seedConversations(buildInitialPlaspamConversations())
        seedPlaspamMessagesAndNotifications(dao)
    }

    fun clearUserDataOnLogout() {
        currentUser.value = User(
            id = "usr_guest",
            username = "itilizate",
            name = "Itilizatè Plaspam",
            avatarUrl = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&w=400&q=80",
            bio = "Byenveni sou Plaspam!",
            interests = emptyList(),
            followersCount = 0,
            followingCount = 0,
            isFollowing = false,
            isVerified = false
        )
    }

    fun postUsefulIdeaAsync(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Gwow Master Vibes",
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) = statusesDelegate.postUsefulIdeaAsync(
        title, content, mediaUrl, mediaType, backgroundGradientIndex, audioTrackTitle,
        categoryBadge, privacyAudience, durationHours, fontStyleIndex, textAlignIndex,
        giftId, stickerId, voiceDurationSeconds
    )

    suspend fun postUsefulIdea(
        title: String,
        content: String,
        mediaUrl: String? = null,
        mediaType: String = "TEXT",
        backgroundGradientIndex: Int = 0,
        audioTrackTitle: String = "Odyo Pwofesyonèl - Gwow Master Vibes",
        categoryBadge: String = "Ide Itil",
        privacyAudience: String = "Tout kontak",
        durationHours: Int = 24,
        fontStyleIndex: Int = 0,
        textAlignIndex: Int = 0,
        giftId: String? = null,
        stickerId: String? = null,
        voiceDurationSeconds: Int = 0
    ) = statusesDelegate.postUsefulIdea(
        title, content, mediaUrl, mediaType, backgroundGradientIndex, audioTrackTitle,
        categoryBadge, privacyAudience, durationHours, fontStyleIndex, textAlignIndex,
        giftId, stickerId, voiceDurationSeconds
    )

    suspend fun recordInteraction(postId: String, boost: Float = 2.5f) =
        feedDelegate.recordInteraction(postId, boost)

    suspend fun toggleLike(postId: String, currentLiked: Boolean, currentCount: Int) =
        feedDelegate.toggleLike(postId, currentLiked, currentCount)

    suspend fun toggleSave(postId: String, currentSaved: Boolean) =
        feedDelegate.toggleSave(postId, currentSaved)

    suspend fun toggleFollowAuthor(authorId: String, currentFollowing: Boolean) =
        feedDelegate.toggleFollowAuthor(authorId, currentFollowing)

    suspend fun purchaseKnowledge(post: Post): Boolean =
        feedDelegate.purchaseKnowledge(post)

    suspend fun addComment(postId: String, text: String, parentCommentId: String? = null) =
        feedDelegate.addComment(postId, text, parentCommentId)

    fun likeComment(postId: String, commentId: String) =
        feedDelegate.likeComment(postId, commentId)

    fun reactToComment(postId: String, commentId: String, reaction: String) =
        feedDelegate.reactToComment(postId, commentId, reaction)

    suspend fun createKnowledgePost(
        title: String,
        content: String,
        priceUsd: Double,
        resourceType: String,
        tags: List<String>,
        mediaUrl: String = ""
    ) = feedDelegate.createKnowledgePost(title, content, priceUsd, resourceType, tags, mediaUrl)

    suspend fun createGeneralPost(
        title: String,
        content: String,
        mediaUrl: String,
        type: PostType,
        tags: List<String>,
        priceUsd: Double = 0.0,
        customThumbnailUrl: String = ""
    ): String = feedDelegate.createGeneralPost(title, content, mediaUrl, type, tags, priceUsd, customThumbnailUrl)

    suspend fun updatePost(postId: String, title: String, content: String) =
        feedDelegate.updatePost(postId, title, content)

    suspend fun updatePostAdvanced(
        postId: String,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: List<String>
    ) = feedDelegate.updatePostAdvanced(postId, title, content, thumbnailUrl, priceUsd, tags)

    suspend fun deletePost(postId: String) = feedDelegate.deletePost(postId)

    fun getMessages(conversationId: String): Flow<List<Message>> =
        messagingDelegate.getMessages(conversationId)

    suspend fun sendMessage(
        conversationId: String,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isOutgoing: Boolean = true
    ) = messagingDelegate.sendMessage(conversationId, text, mediaUrl, mediaType, isOutgoing)

    fun isPartnerOnline(conversationId: String): Boolean =
        messagingDelegate.isPartnerOnline(conversationId)

    suspend fun setPartnerOnlineStatus(conversationId: String, isOnline: Boolean) =
        messagingDelegate.setPartnerOnlineStatus(conversationId, isOnline)

    suspend fun markConversationReadByRecipient(conversationId: String) =
        messagingDelegate.markConversationReadByRecipient(conversationId)

    suspend fun markConversationAsRead(conversationId: String) =
        messagingDelegate.markConversationAsRead(conversationId)

    fun ensureDirectConversation(user: User, initialLastMessage: String = ""): Conversation =
        messagingDelegate.ensureDirectConversation(user, initialLastMessage)

    suspend fun retryMessage(messageId: String, conversationId: String = "") =
        messagingDelegate.retryMessage(messageId, conversationId)

    suspend fun markNotificationRead(id: String) =
        statusesDelegate.markNotificationRead(id)

    suspend fun notifyPayoutProcessed(methodDetails: String) =
        statusesDelegate.notifyPayoutProcessed(methodDetails)

    fun getOrCreateLiveRoomForPost(post: Post): LiveRoomSession =
        liveRoomDelegate.getOrCreateLiveRoomForPost(post)

    suspend fun startHostLiveSession(
        title: String,
        description: String,
        topicTag: String,
        activeEffect: LiveStreamEffect = LiveStreamEffect.NONE,
        allowGuests: Boolean = true
    ): LiveRoomSession = liveRoomDelegate.startHostLiveSession(title, description, topicTag, activeEffect, allowGuests)

    fun joinLiveRoom(roomId: String) = liveRoomDelegate.joinLiveRoom(roomId)

    fun leaveLiveRoom(roomId: String) = liveRoomDelegate.leaveLiveRoom(roomId)

    suspend fun endHostLiveSession(roomId: String): LiveRoomSession? =
        liveRoomDelegate.endHostLiveSession(roomId)

    fun sendLiveChatMessage(roomId: String, text: String): Boolean =
        liveRoomDelegate.sendLiveChatMessage(roomId, text)

    fun appendLiveChatMessage(roomId: String, message: LiveChatMessage) =
        liveRoomDelegate.appendLiveChatMessage(roomId, message)

    fun sendLiveGiftVerified(
        roomId: String,
        giftId: String,
        comboCount: Int = 1,
        clientRequestId: String,
        targetContenderSide: Int = 1
    ): LiveCoinTransactionResult =
        liveRoomDelegate.sendLiveGiftVerified(roomId, giftId, comboCount, clientRequestId, targetContenderSide)

    fun rechargeCoinWallet(amount: Int) = liveRoomDelegate.rechargeCoinWallet(amount)

    fun sendLiveReactions(roomId: String, count: Int = 1) =
        liveRoomDelegate.sendLiveReactions(roomId, count)

    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) =
        liveRoomDelegate.inviteGuestToLiveRoom(roomId, targetUser)

    fun requestToJoinAsGuest(roomId: String) = liveRoomDelegate.requestToJoinAsGuest(roomId)

    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) =
        liveRoomDelegate.respondToGuestInvitation(roomId, invitationId, accept)

    fun toggleGuestMic(roomId: String, userId: String) = liveRoomDelegate.toggleGuestMic(roomId, userId)

    fun toggleGuestCamera(roomId: String, userId: String) = liveRoomDelegate.toggleGuestCamera(roomId, userId)

    fun removeGuestParticipant(roomId: String, userId: String) =
        liveRoomDelegate.removeGuestParticipant(roomId, userId)

    fun togglePKBattle(roomId: String, enable: Boolean) = liveBattleDelegate.togglePKBattle(roomId, enable)

    fun startCoHostPKBattle(
        roomId: String,
        contenderA: User,
        contenderB: User,
        selectedJudges: List<User>
    ): LivePKBattleState = liveBattleDelegate.startCoHostPKBattle(roomId, contenderA, contenderB, selectedJudges)

    fun submitJudgeScoreForBattle(
        roomId: String,
        judgeUserId: String,
        scoreForA: Int,
        scoreForB: Int
    ) = liveBattleDelegate.submitJudgeScoreForBattle(roomId, judgeUserId, scoreForA, scoreForB)

    fun tickPKBattle(roomId: String, hostBoost: Int = 0, opponentBoost: Int = 0) =
        liveBattleDelegate.tickPKBattle(roomId, hostBoost, opponentBoost)

    fun updateLiveRoomSettings(
        roomId: String,
        effect: LiveStreamEffect? = null,
        slowMode: Boolean? = null,
        giftSound: Boolean? = null,
        allowGuests: Boolean? = null
    ) = liveRoomDelegate.updateLiveRoomSettings(roomId, effect, slowMode, giftSound, allowGuests)

    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) =
        liveRoomDelegate.muteUserInLiveRoom(roomId, userId, mute)

    fun blockUserFromLive(userId: String) = liveRoomDelegate.blockUserFromLive(userId)

    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) =
        liveRoomDelegate.reportLiveRoomOrUser(roomId, targetUserId, reason)

    fun getChatBackground(conversationId: String): String =
        messagingDelegate.getChatBackground(conversationId)

    fun saveChatBackground(conversationId: String, bgSpec: String, applyToAllChats: Boolean = false) =
        messagingDelegate.saveChatBackground(conversationId, bgSpec, applyToAllChats)

    fun resetChatBackground(conversationId: String) =
        messagingDelegate.resetChatBackground(conversationId)

    fun getChatBackgroundDoodlesEnabled(conversationId: String): Boolean =
        messagingDelegate.getChatBackgroundDoodlesEnabled(conversationId)

    fun setChatBackgroundDoodlesEnabled(conversationId: String, enabled: Boolean) =
        messagingDelegate.setChatBackgroundDoodlesEnabled(conversationId, enabled)

    companion object {
        @Volatile
        private var INSTANCE: GwowRepository? = null

        fun getInstance(context: Context): GwowRepository {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: GwowRepository(context.applicationContext).also { INSTANCE = it }
            }
        }
    }
}
