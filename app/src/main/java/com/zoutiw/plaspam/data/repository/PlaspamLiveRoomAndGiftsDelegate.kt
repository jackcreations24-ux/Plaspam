package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.PlaspamDao
import com.zoutiw.plaspam.data.local.PostEntity
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PlaspamLiveRoomAndGiftsDelegate(
    private val dao: PlaspamDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val onGiftAppliedToBattle: (roomId: String, sender: User, giftName: String, comboCount: Int, totalCost: Int, targetContenderSide: Int) -> Unit
) {
    private val _userCoinBalance = MutableStateFlow(0)
    val userCoinBalance: StateFlow<Int> = _userCoinBalance.asStateFlow()

    private val processedGiftTransactions = mutableSetOf<String>()
    private val walletLock = Any()

    private val _liveSessionsFlow = MutableStateFlow<List<LiveRoomSession>>(emptyList())
    val liveSessionsFlow: StateFlow<List<LiveRoomSession>> = _liveSessionsFlow.asStateFlow()

    val liveGiftCatalog: List<LiveGiftItem> = buildPlaspamLiveGiftCatalog()

    private val _liveSupportersByRoom = MutableStateFlow<Map<String, List<LiveSupporter>>>(emptyMap())
    val liveSupportersByRoom: StateFlow<Map<String, List<LiveSupporter>>> = _liveSupportersByRoom.asStateFlow()

    private val _liveChatByRoom = MutableStateFlow<Map<String, List<LiveChatMessage>>>(emptyMap())
    val liveChatByRoom: StateFlow<Map<String, List<LiveChatMessage>>> = _liveChatByRoom.asStateFlow()

    private val guestsAndModeration = PlaspamLiveRoomGuestsAndModerationDelegate(
        dao = dao,
        currentUser = currentUser,
        uniqueId = uniqueId,
        liveSessionsState = _liveSessionsFlow,
        liveChatState = _liveChatByRoom,
        appendChatMessage = ::appendLiveChatMessage
    )

    val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>> get() = guestsAndModeration.liveGuestsByRoom
    val liveInvitationsByRoom: StateFlow<Map<String, List<LiveGuestInvitation>>> get() = guestsAndModeration.liveInvitationsByRoom
    val mutedUsersByRoom: StateFlow<Map<String, Set<String>>> get() = guestsAndModeration.mutedUsersByRoom
    val blockedUserIds: StateFlow<Set<String>> get() = guestsAndModeration.blockedUserIds

    fun updateHostFollowing(authorId: String, newFollowing: Boolean) {
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.host.id == authorId) {
                val delta = if (newFollowing) 1 else -1
                session.copy(
                    host = session.host.copy(
                        isFollowing = newFollowing,
                        followersCount = (session.host.followersCount + delta).coerceAtLeast(0)
                    )
                )
            } else session
        }
    }

    fun getOrCreateLiveRoomForPost(post: Post): LiveRoomSession {
        val existing = _liveSessionsFlow.value.find {
            it.id == post.id || it.postId == post.id || it.host.id == post.author.id
        }
        if (existing != null) return existing

        val isHost = post.author.id == currentUser.value.id
        val newSession = LiveRoomSession(
            id = "live_room_${post.id}",
            postId = post.id,
            host = post.author,
            title = post.title.ifBlank { "${post.author.name} • Live Session" },
            topicTag = post.tags.firstOrNull() ?: "Plaspam Live",
            streamUrl = post.mediaUrl,
            thumbnailUrl = post.thumbnailUrl.ifBlank { post.author.avatarUrl },
            isHostBroadcast = isHost,
            isLive = true,
            startedAtMs = System.currentTimeMillis(),
            viewerCount = post.viewsCount.coerceAtLeast(0),
            peakViewerCount = post.viewsCount.coerceAtLeast(0),
            likesCount = post.likesCount.coerceAtLeast(0),
            totalDiamondsEarned = 0
        )
        _liveSessionsFlow.value = listOf(newSession) + _liveSessionsFlow.value
        ensureRoomInitialChatAndSupporters(newSession)
        return newSession
    }

    private fun ensureRoomInitialChatAndSupporters(session: LiveRoomSession) {
        if (!_liveChatByRoom.value.containsKey(session.id)) {
            _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply {
                put(
                    session.id,
                    listOf(
                        LiveChatMessage(
                            id = "lmsg_welcome_${session.id}",
                            roomId = session.id,
                            sender = session.host,
                            text = "Byenvini nan sesyon an dirèk '${session.title}'! Pataje kesyon nou yo nan chat la.",
                            type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                            vipLevel = 10,
                            isModerator = true
                        )
                    )
                )
            }
        }
        if (!_liveSupportersByRoom.value.containsKey(session.id)) {
            _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
                put(session.id, emptyList())
            }
        }
    }

    suspend fun startHostLiveSession(
        title: String,
        description: String,
        topicTag: String,
        activeEffect: LiveStreamEffect = LiveStreamEffect.NONE,
        allowGuests: Boolean = true
    ): LiveRoomSession {
        val now = System.currentTimeMillis()
        val postId = "p_live_$now"
        val roomId = "live_room_host_$now"
        val hostUser = currentUser.value

        dao.insertPost(
            PostEntity(
                id = postId,
                authorId = hostUser.id,
                authorName = hostUser.name,
                authorUsername = hostUser.username,
                authorAvatarUrl = hostUser.avatarUrl,
                authorIsFollowing = false,
                type = PostType.LIVE.name,
                title = title.ifBlank { "${hostUser.name} • An Dirèk" },
                content = description.ifBlank { "Sesyon an dirèk ak kominote Plaspam la! Antre nan sal la pou chat ak kado 3D." },
                mediaUrl = "",
                thumbnailUrl = hostUser.avatarUrl,
                durationMs = 0L,
                viewsCount = 0,
                likesCount = 0,
                commentsCount = 0,
                isLiked = false,
                isSaved = false,
                timestamp = now,
                priceUsd = 0.0,
                isPurchased = true,
                tags = listOf(topicTag, "Live", "PlaspamStudio").filter { it.isNotBlank() }.joinToString(",")
            )
        )

        val newSession = LiveRoomSession(
            id = roomId,
            postId = postId,
            host = hostUser,
            title = title.ifBlank { "${hostUser.name} • Live Studio" },
            topicTag = topicTag.ifBlank { "Plaspam Live" },
            streamUrl = "",
            thumbnailUrl = hostUser.avatarUrl,
            isHostBroadcast = true,
            isLive = true,
            startedAtMs = now,
            viewerCount = 1,
            peakViewerCount = 1,
            likesCount = 0,
            totalDiamondsEarned = 0,
            roomGoalTitle = "Crystal Crown Goal",
            roomGoalTargetCoins = 25000,
            activeEffect = activeEffect,
            allowGuestRequests = allowGuests
        )

        _liveSessionsFlow.value = listOf(newSession) + _liveSessionsFlow.value
        _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply {
            put(
                roomId,
                listOf(
                    LiveChatMessage(
                        id = "lmsg_init_$now",
                        roomId = roomId,
                        sender = hostUser,
                        text = "Sesyon an dirèk kòmanse! Kamera ak odyo aktif nan Plaspam Live Room.",
                        type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                        vipLevel = 10,
                        isModerator = true
                    )
                )
            )
        }
        _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply { put(roomId, emptyList()) }
        guestsAndModeration.initEmptyInvitations(roomId)
        return newSession
    }

    fun joinLiveRoom(roomId: String) {
        val currentSession = _liveSessionsFlow.value.find { it.id == roomId } ?: return
        ensureRoomInitialChatAndSupporters(currentSession)

        val updatedViewerCount = currentSession.viewerCount + 1
        val updatedPeak = maxOf(currentSession.peakViewerCount, updatedViewerCount)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) session.copy(viewerCount = updatedViewerCount, peakViewerCount = updatedPeak)
            else session
        }

        val user = currentUser.value
        val existingMessages = _liveChatByRoom.value[roomId] ?: emptyList()
        if (existingMessages.none { it.type == LiveChatMessageType.SYSTEM_JOIN && it.sender.id == user.id }) {
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_join"),
                    roomId = roomId,
                    sender = user,
                    text = "antre nan sal an dirèk la 👋",
                    type = LiveChatMessageType.SYSTEM_JOIN,
                    vipLevel = 5
                )
            )
        }
    }

    fun leaveLiveRoom(roomId: String) {
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId && !session.isHostBroadcast) {
                session.copy(viewerCount = (session.viewerCount - 1).coerceAtLeast(1))
            } else session
        }
    }

    suspend fun endHostLiveSession(roomId: String): LiveRoomSession? {
        val session = _liveSessionsFlow.value.find { it.id == roomId } ?: return null
        val isAuthorizedHost = session.isHostBroadcast || session.host.id == currentUser.value.id
        if (!isAuthorizedHost) {
            leaveLiveRoom(roomId)
            return null
        }
        val endedSession = session.copy(isLive = false)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { if (it.id == roomId) endedSession else it }
        return endedSession
    }

    fun sendLiveChatMessage(roomId: String, text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        val user = currentUser.value
        val mutedSet = mutedUsersByRoom.value[roomId] ?: emptySet()
        if (mutedSet.contains(user.id)) return false

        val supporters = _liveSupportersByRoom.value[roomId] ?: emptyList()
        val userSupporter = supporters.find { it.user.id == user.id }

        val message = LiveChatMessage(
            id = uniqueId("lmsg"),
            roomId = roomId,
            sender = user,
            text = trimmed,
            type = LiveChatMessageType.USER_MESSAGE,
            vipLevel = userSupporter?.vipLevel ?: 5,
            isTopSupporter = (userSupporter?.rank ?: 99) <= 3,
            isModerator = _liveSessionsFlow.value.find { it.id == roomId }?.host?.id == user.id
        )
        appendLiveChatMessage(roomId, message)
        return true
    }

    fun appendLiveChatMessage(roomId: String, message: LiveChatMessage) {
        if (blockedUserIds.value.contains(message.sender.id)) return
        val mutedSet = mutedUsersByRoom.value[roomId] ?: emptySet()
        if (mutedSet.contains(message.sender.id) && message.type == LiveChatMessageType.USER_MESSAGE) return

        val currentList = _liveChatByRoom.value[roomId] ?: emptyList()
        _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply { put(roomId, (currentList + message).takeLast(80)) }
    }

    fun sendLiveGiftVerified(
        roomId: String,
        giftId: String,
        comboCount: Int = 1,
        clientRequestId: String,
        targetContenderSide: Int = 1
    ): LiveCoinTransactionResult {
        synchronized(walletLock) {
            if (clientRequestId.isBlank() || processedGiftTransactions.contains(clientRequestId)) {
                return LiveCoinTransactionResult.DuplicateOrRejected("Transaction already processed or invalid token.")
            }
            val safeCombo = comboCount.coerceIn(1, 99)
            val gift = liveGiftCatalog.find { it.id == giftId }
                ?: return LiveCoinTransactionResult.DuplicateOrRejected("Invalid gift identifier.")

            val totalCost = gift.coinPrice * safeCombo
            val currentBalance = _userCoinBalance.value
            if (currentBalance < totalCost) {
                return LiveCoinTransactionResult.InsufficientCoins(currentBalance = currentBalance, requiredCoins = totalCost)
            }

            processedGiftTransactions.add(clientRequestId)
            val newBalance = currentBalance - totalCost
            _userCoinBalance.value = newBalance

            _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
                if (session.id == roomId) {
                    session.copy(
                        totalDiamondsEarned = session.totalDiamondsEarned + totalCost,
                        likesCount = session.likesCount + (safeCombo * 5)
                    )
                } else session
            }

            val sender = currentUser.value
            onGiftAppliedToBattle(roomId, sender, gift.name, safeCombo, totalCost, targetContenderSide)

            val currentSupporters = (_liveSupportersByRoom.value[roomId] ?: emptyList()).toMutableList()
            val existingIdx = currentSupporters.indexOfFirst { it.user.id == sender.id }
            if (existingIdx >= 0) {
                val existing = currentSupporters[existingIdx]
                val updatedCoins = existing.totalCoinsContributed + totalCost
                val newVip = (5 + updatedCoins / 2500).coerceAtMost(10)
                currentSupporters[existingIdx] = existing.copy(
                    totalCoinsContributed = updatedCoins,
                    vipLevel = newVip,
                    badgeTitle = "VIP $newVip • Royal"
                )
            } else {
                val newVip = (5 + totalCost / 2500).coerceAtMost(10)
                currentSupporters.add(
                    LiveSupporter(
                        user = sender,
                        totalCoinsContributed = totalCost,
                        rank = currentSupporters.size + 1,
                        vipLevel = newVip,
                        badgeTitle = "VIP $newVip • Supporter"
                    )
                )
            }

            val rankedSupporters = currentSupporters
                .sortedByDescending { it.totalCoinsContributed }
                .mapIndexed { index, supporter -> supporter.copy(rank = index + 1) }

            _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply { put(roomId, rankedSupporters) }

            val userRank = rankedSupporters.find { it.user.id == sender.id }?.rank ?: 99
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_gift"),
                    roomId = roomId,
                    sender = sender,
                    text = "voye ${gift.name} x$safeCombo",
                    type = LiveChatMessageType.GIFT_SENT,
                    vipLevel = rankedSupporters.find { it.user.id == sender.id }?.vipLevel ?: 6,
                    isTopSupporter = userRank <= 3,
                    giftId = gift.id,
                    giftName = gift.name,
                    giftComboCount = safeCombo,
                    giftCoins = totalCost
                )
            )

            return LiveCoinTransactionResult.Success(
                transactionId = uniqueId("tx"),
                newCoinBalance = newBalance,
                gift = gift,
                comboCount = safeCombo
            )
        }
    }

    fun rechargeCoinWallet(amount: Int) {
        if (amount <= 0) return
        synchronized(walletLock) { _userCoinBalance.value += amount }
    }

    fun sendLiveReactions(roomId: String, count: Int = 1) {
        val increment = count.coerceIn(1, 20)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) session.copy(likesCount = session.likesCount + increment) else session
        }
    }

    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) = guestsAndModeration.inviteGuestToLiveRoom(roomId, targetUser)
    fun requestToJoinAsGuest(roomId: String) = guestsAndModeration.requestToJoinAsGuest(roomId)
    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) = guestsAndModeration.respondToGuestInvitation(roomId, invitationId, accept)
    fun toggleGuestMic(roomId: String, userId: String) = guestsAndModeration.toggleGuestMic(roomId, userId)
    fun toggleGuestCamera(roomId: String, userId: String) = guestsAndModeration.toggleGuestCamera(roomId, userId)
    fun removeGuestParticipant(roomId: String, userId: String) = guestsAndModeration.removeGuestParticipant(roomId, userId)
    fun updateLiveRoomSettings(roomId: String, effect: LiveStreamEffect? = null, slowMode: Boolean? = null, giftSound: Boolean? = null, allowGuests: Boolean? = null) =
        guestsAndModeration.updateLiveRoomSettings(roomId, effect, slowMode, giftSound, allowGuests)
    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) = guestsAndModeration.muteUserInLiveRoom(roomId, userId, mute)
    fun blockUserFromLive(userId: String) = guestsAndModeration.blockUserFromLive(userId)
    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) = guestsAndModeration.reportLiveRoomOrUser(roomId, targetUserId, reason)
}
