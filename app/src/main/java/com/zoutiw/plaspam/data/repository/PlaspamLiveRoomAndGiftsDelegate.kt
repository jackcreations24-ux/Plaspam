package com.zoutiw.plaspam.data.repository

import com.zoutiw.plaspam.data.local.GwowDao
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.PostEntity
import com.zoutiw.plaspam.data.model.GuestInviteStatus
import com.zoutiw.plaspam.data.model.LiveChatMessage
import com.zoutiw.plaspam.data.model.LiveChatMessageType
import com.zoutiw.plaspam.data.model.LiveCoinTransactionResult
import com.zoutiw.plaspam.data.model.LiveGiftItem
import com.zoutiw.plaspam.data.model.LiveGuestInvitation
import com.zoutiw.plaspam.data.model.LiveGuestParticipant
import com.zoutiw.plaspam.data.model.LiveRoomSession
import com.zoutiw.plaspam.data.model.LiveStreamEffect
import com.zoutiw.plaspam.data.model.LiveSupporter
import com.zoutiw.plaspam.data.model.NotificationType
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.data.model.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class PlaspamLiveRoomAndGiftsDelegate(
    private val dao: GwowDao,
    private val currentUser: StateFlow<User>,
    private val uniqueId: (String) -> String,
    private val onGiftAppliedToBattle: (roomId: String, sender: User, giftName: String, comboCount: Int, totalCost: Int, targetContenderSide: Int) -> Unit
) {
    private val _userCoinBalance = MutableStateFlow(18500)
    val userCoinBalance: StateFlow<Int> = _userCoinBalance.asStateFlow()

    private val processedGiftTransactions = mutableSetOf<String>()
    private val walletLock = Any()

    private val _liveSessionsFlow = MutableStateFlow(buildInitialPlaspamLiveSessions())
    val liveSessionsFlow: StateFlow<List<LiveRoomSession>> = _liveSessionsFlow.asStateFlow()

    val liveGiftCatalog: List<LiveGiftItem> = buildPlaspamLiveGiftCatalog()

    private val _liveSupportersByRoom = MutableStateFlow(buildInitialPlaspamLiveSupporters())
    val liveSupportersByRoom: StateFlow<Map<String, List<LiveSupporter>>> = _liveSupportersByRoom.asStateFlow()

    private val _liveChatByRoom = MutableStateFlow(buildInitialPlaspamLiveChats())
    val liveChatByRoom: StateFlow<Map<String, List<LiveChatMessage>>> = _liveChatByRoom.asStateFlow()

    private val _liveGuestsByRoom = MutableStateFlow(buildInitialPlaspamLiveGuests())
    val liveGuestsByRoom: StateFlow<Map<String, List<LiveGuestParticipant>>> = _liveGuestsByRoom.asStateFlow()

    private val _liveInvitationsByRoom = MutableStateFlow(buildInitialPlaspamLiveInvitations())
    val liveInvitationsByRoom: StateFlow<Map<String, List<LiveGuestInvitation>>> = _liveInvitationsByRoom.asStateFlow()

    private val _mutedUsersByRoom = MutableStateFlow<Map<String, Set<String>>>(emptyMap())
    val mutedUsersByRoom: StateFlow<Map<String, Set<String>>> = _mutedUsersByRoom.asStateFlow()

    private val _blockedUserIds = MutableStateFlow<Set<String>>(emptySet())
    val blockedUserIds: StateFlow<Set<String>> = _blockedUserIds.asStateFlow()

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
            } else {
                session
            }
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
            streamUrl = post.mediaUrl.ifBlank {
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4"
            },
            thumbnailUrl = post.thumbnailUrl.ifBlank { post.author.avatarUrl },
            isHostBroadcast = isHost,
            isLive = true,
            startedAtMs = System.currentTimeMillis() - 180_000L,
            viewerCount = maxOf(140, post.viewsCount / 4),
            peakViewerCount = maxOf(210, post.viewsCount / 3),
            likesCount = maxOf(1200, post.likesCount * 10),
            totalDiamondsEarned = 15400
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
                put(session.id, _liveSupportersByRoom.value["live_room_sarah_102"] ?: emptyList())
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
                mediaUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerBlazes.mp4",
                thumbnailUrl = hostUser.avatarUrl,
                durationMs = 0L,
                viewsCount = 1,
                likesCount = 1,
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
                        text = "Sesyon an dirèk kòmanse! Kamera ak odyo aktif nan Gwow Live Room.",
                        type = LiveChatMessageType.HOST_ANNOUNCEMENT,
                        vipLevel = 10,
                        isModerator = true
                    )
                )
            )
        }
        _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
            put(roomId, _liveSupportersByRoom.value["live_room_sarah_102"] ?: emptyList())
        }
        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                listOf(
                    LiveGuestInvitation(
                        id = "inv_host_sarah_$now",
                        roomId = roomId,
                        targetUser = User(
                            id = "usr_sarah_102",
                            username = "sarah.tech",
                            name = "Sarah Jean-Louis",
                            avatarUrl = "https://images.unsplash.com/photo-1494790108377-be9c29b29330?auto=format&fit=crop&w=400&q=80",
                            bio = "Android Architect",
                            isVerified = true
                        ),
                        invitedByHost = false,
                        status = GuestInviteStatus.PENDING
                    )
                )
            )
        }
        return newSession
    }

    fun joinLiveRoom(roomId: String) {
        val currentSession = _liveSessionsFlow.value.find { it.id == roomId } ?: return
        ensureRoomInitialChatAndSupporters(currentSession)

        val updatedViewerCount = currentSession.viewerCount + 1
        val updatedPeak = maxOf(currentSession.peakViewerCount, updatedViewerCount)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(viewerCount = updatedViewerCount, peakViewerCount = updatedPeak)
            } else {
                session
            }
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
            } else {
                session
            }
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
        _liveSessionsFlow.value = _liveSessionsFlow.value.map {
            if (it.id == roomId) endedSession else it
        }
        return endedSession
    }

    fun sendLiveChatMessage(roomId: String, text: String): Boolean {
        val trimmed = text.trim()
        if (trimmed.isEmpty()) return false
        val user = currentUser.value
        val mutedSet = _mutedUsersByRoom.value[roomId] ?: emptySet()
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
        if (_blockedUserIds.value.contains(message.sender.id)) return
        val mutedSet = _mutedUsersByRoom.value[roomId] ?: emptySet()
        if (mutedSet.contains(message.sender.id) && message.type == LiveChatMessageType.USER_MESSAGE) return

        val currentList = _liveChatByRoom.value[roomId] ?: emptyList()
        val updated = (currentList + message).takeLast(80)
        _liveChatByRoom.value = _liveChatByRoom.value.toMutableMap().apply { put(roomId, updated) }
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
                return LiveCoinTransactionResult.InsufficientCoins(
                    currentBalance = currentBalance,
                    requiredCoins = totalCost
                )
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
                } else {
                    session
                }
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

            _liveSupportersByRoom.value = _liveSupportersByRoom.value.toMutableMap().apply {
                put(roomId, rankedSupporters)
            }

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
        synchronized(walletLock) {
            _userCoinBalance.value += amount
        }
    }

    fun sendLiveReactions(roomId: String, count: Int = 1) {
        val increment = count.coerceIn(1, 20)
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(likesCount = session.likesCount + increment)
            } else {
                session
            }
        }
    }

    fun inviteGuestToLiveRoom(roomId: String, targetUser: User) {
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == targetUser.id && it.status == GuestInviteStatus.PENDING }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_${targetUser.id}"),
                    roomId = roomId,
                    targetUser = targetUser,
                    invitedByHost = true,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
        }
    }

    fun requestToJoinAsGuest(roomId: String) {
        val me = currentUser.value
        val currentInvites = (_liveInvitationsByRoom.value[roomId] ?: emptyList()).toMutableList()
        if (currentInvites.none { it.targetUser.id == me.id }) {
            currentInvites.add(
                0,
                LiveGuestInvitation(
                    id = uniqueId("inv_req_${me.id}"),
                    roomId = roomId,
                    targetUser = me,
                    invitedByHost = false,
                    status = GuestInviteStatus.PENDING
                )
            )
            _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
                put(roomId, currentInvites)
            }
            appendLiveChatMessage(
                roomId = roomId,
                message = LiveChatMessage(
                    id = uniqueId("lmsg_req"),
                    roomId = roomId,
                    sender = me,
                    text = "mande pou monte an dirèk kòm ko-animateur 🎙️",
                    type = LiveChatMessageType.SYSTEM_JOIN,
                    vipLevel = 5
                )
            )
        }
    }

    fun respondToGuestInvitation(roomId: String, invitationId: String, accept: Boolean) {
        val currentInvites = _liveInvitationsByRoom.value[roomId] ?: emptyList()
        val invite = currentInvites.find { it.id == invitationId } ?: return

        val updatedInvites = currentInvites.map {
            if (it.id == invitationId) {
                it.copy(status = if (accept) GuestInviteStatus.ACCEPTED else GuestInviteStatus.REJECTED)
            } else {
                it
            }
        }.filter { it.status == GuestInviteStatus.PENDING }

        _liveInvitationsByRoom.value = _liveInvitationsByRoom.value.toMutableMap().apply {
            put(roomId, updatedInvites)
        }

        if (accept) {
            val currentGuests = (_liveGuestsByRoom.value[roomId] ?: emptyList()).toMutableList()
            if (currentGuests.none { it.user.id == invite.targetUser.id } && currentGuests.size < 4) {
                currentGuests.add(
                    LiveGuestParticipant(
                        user = invite.targetUser,
                        isMicMuted = false,
                        isCameraOff = false,
                        isSpeaking = true,
                        streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ForBiggerEscapes.mp4"
                    )
                )
                _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
                    put(roomId, currentGuests)
                }
                appendLiveChatMessage(
                    roomId = roomId,
                    message = LiveChatMessage(
                        id = uniqueId("lmsg_guest_join"),
                        roomId = roomId,
                        sender = invite.targetUser,
                        text = "konekte sou sèn Multi-Guest Live la 🎥",
                        type = LiveChatMessageType.SYSTEM_JOIN,
                        vipLevel = 7
                    )
                )
            }
        }
    }

    fun toggleGuestMic(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(
                roomId,
                guests.map {
                    if (it.user.id == userId) it.copy(isMicMuted = !it.isMicMuted, isSpeaking = it.isMicMuted) else it
                }
            )
        }
    }

    fun toggleGuestCamera(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(roomId, guests.map { if (it.user.id == userId) it.copy(isCameraOff = !it.isCameraOff) else it })
        }
    }

    fun removeGuestParticipant(roomId: String, userId: String) {
        val guests = _liveGuestsByRoom.value[roomId] ?: return
        _liveGuestsByRoom.value = _liveGuestsByRoom.value.toMutableMap().apply {
            put(roomId, guests.filterNot { it.user.id == userId })
        }
    }

    fun updateLiveRoomSettings(
        roomId: String,
        effect: LiveStreamEffect? = null,
        slowMode: Boolean? = null,
        giftSound: Boolean? = null,
        allowGuests: Boolean? = null
    ) {
        _liveSessionsFlow.value = _liveSessionsFlow.value.map { session ->
            if (session.id == roomId) {
                session.copy(
                    activeEffect = effect ?: session.activeEffect,
                    isSlowModeEnabled = slowMode ?: session.isSlowModeEnabled,
                    isGiftSoundEnabled = giftSound ?: session.isGiftSoundEnabled,
                    allowGuestRequests = allowGuests ?: session.allowGuestRequests
                )
            } else {
                session
            }
        }
    }

    fun muteUserInLiveRoom(roomId: String, userId: String, mute: Boolean) {
        val currentSet = (_mutedUsersByRoom.value[roomId] ?: emptySet()).toMutableSet()
        if (mute) currentSet.add(userId) else currentSet.remove(userId)
        _mutedUsersByRoom.value = _mutedUsersByRoom.value.toMutableMap().apply { put(roomId, currentSet) }
    }

    fun blockUserFromLive(userId: String) {
        _blockedUserIds.value = _blockedUserIds.value + userId
        _liveChatByRoom.value = _liveChatByRoom.value.mapValues { (_, list) ->
            list.filterNot { it.sender.id == userId }
        }
    }

    suspend fun reportLiveRoomOrUser(roomId: String, targetUserId: String?, reason: String) {
        dao.insertNotification(
            NotificationEntity(
                id = uniqueId("notif_rep"),
                title = "Rapò Moderasyon Anrejistre",
                message = "Ekip sekirite Gwow Live resevwa rapò ou a ($reason).",
                type = NotificationType.MESSAGE.name,
                targetId = targetUserId ?: roomId,
                timestamp = System.currentTimeMillis(),
                isRead = false
            )
        )
    }
}
