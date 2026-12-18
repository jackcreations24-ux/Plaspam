package com.zoutiw.plaspam.data.model

enum class PostType {
    TEXT,
    IMAGE,
    VIDEO,
    AUDIO,
    KNOWLEDGE,
    LIVE
}

enum class MessageStatus {
    SENDING,
    SENT,
    DELIVERED,
    READ,
    FAILED
}

enum class NotificationType {
    LIKE,
    COMMENT,
    FOLLOW,
    MESSAGE,
    PURCHASE
}

data class User(
    val id: String,
    val username: String,
    val name: String,
    val avatarUrl: String,
    val bio: String,
    val interests: List<String> = emptyList(),
    val followersCount: Int = 0,
    val followingCount: Int = 0,
    val isFollowing: Boolean = false,
    val isVerified: Boolean = false,
    val coverUrl: String = "",
    val isOnline: Boolean = false,
    val lastActiveAtMs: Long = 0L
)

data class PersonalAutoReplyConfig(
    val enabled: Boolean = false,
    val message: String = "",
    val updatedAtMs: Long = 0L
)

data class KnowledgeModule(
    val title: String,
    val durationOrLength: String,
    val contentSnippet: String
)

data class KnowledgeContent(
    val id: String,
    val title: String,
    val summary: String,
    val fullGuide: String,
    val resourceType: String = "Masterclass",
    val modules: List<KnowledgeModule> = emptyList(),
    val buyerWatermarkId: String? = null
)

data class Post(
    val id: String,
    val author: User,
    val type: PostType,
    val title: String,
    val content: String,
    val mediaUrl: String = "",
    val thumbnailUrl: String = "",
    val durationMs: Long = 0L,
    val viewsCount: Int = 0,
    val sharesCount: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLiked: Boolean = false,
    val isSaved: Boolean = false,
    val timestamp: Long = System.currentTimeMillis(),
    val priceUsd: Double = 0.0,
    val isPurchased: Boolean = false,
    val knowledgeDetails: KnowledgeContent? = null,
    val tags: List<String> = emptyList()
)

data class Comment(
    val id: String,
    val postId: String,
    val author: User,
    val text: String,
    val timestamp: Long = System.currentTimeMillis(),
    val likesCount: Int = 0,
    val isLiked: Boolean = false,
    val reactions: Map<String, Int> = mapOf("❤️" to 0, "🔥" to 0, "💡" to 0, "👏" to 0, "😂" to 0),
    val userReaction: String? = null,
    val latestReaction: String? = null,
    val parentCommentId: String? = null,
    val replies: List<Comment> = emptyList()
) {
    val totalReactionsCount: Int
        get() = maxOf(likesCount, reactions.values.sum())
}

enum class AttachmentType {
    DOCUMENT,
    IMAGE,
    VIDEO,
    AUDIO,
    LOCATION,
    CONTACT
}

data class MessageAttachment(
    val id: String = java.util.UUID.randomUUID().toString(),
    val type: AttachmentType,
    val uri: String? = null,
    val fileName: String? = null,
    val fileSize: Long = 0L,
    val formattedSize: String = "",
    val mimeType: String? = null,
    val durationSeconds: Int? = null,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val locationName: String? = null,
    val locationAddress: String? = null,
    val contactName: String? = null,
    val contactPhone: String? = null,
    val extraData: Map<String, String> = emptyMap()
)

data class Message(
    val id: String,
    val conversationId: String,
    val senderId: String,
    val text: String,
    val mediaUrl: String? = null,
    val mediaType: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val status: MessageStatus = MessageStatus.SENT,
    val isOutgoing: Boolean = true,
    val attachment: MessageAttachment? = null
)

enum class MessagePreviewType {
    TEXT,
    PHOTO,
    VIDEO,
    DOCUMENT,
    VOICE,
    LOCATION,
    CONTACT
}

enum class ConversationCategory {
    ALL,
    UNREAD,
    PRIVATE,
    GROUPS,
    PINNED
}

data class Conversation(
    val id: String,
    val participant: User,
    val lastMessage: String,
    val lastTimestamp: Long = System.currentTimeMillis(),
    val unreadCount: Int = 0,
    val isOnline: Boolean = false,
    val isPinned: Boolean = false,
    val isMuted: Boolean = false,
    val isArchived: Boolean = false,
    val pinnedAtMs: Long = 0L,
    val isGroup: Boolean = false,
    val isVerified: Boolean = false,
    val messageType: MessagePreviewType = MessagePreviewType.TEXT,
    val lastMessageStatus: MessageStatus = MessageStatus.SENT,
    val isLastMessageOutgoing: Boolean = false,
    val formattedTime: String? = null,
    val groupMembersCount: Int? = null,
    val mediaAttachmentName: String? = null,
    val isTyping: Boolean = false,
    val lastActiveAtMs: Long = 0L
)

data class NotificationItem(
    val id: String,
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String = "",
    val title: String,
    val message: String,
    val type: NotificationType,
    val targetId: String,
    val thumbnailUrl: String? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false
)

data class StatusItem(
    val id: String,
    val author: User,
    val title: String = "",
    val content: String,
    val timestamp: Long = System.currentTimeMillis(),
    val viewsCount: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val isLikedByMe: Boolean = false,
    val myReactionId: String? = null,
    val reactionsCount: Int = 0,
    val latestReactorName: String? = null,
    val latestReactorAvatarUrl: String? = null,
    val latestReactionId: String? = null,
    val mediaUrl: String? = null,
    val mediaType: String = "TEXT",
    val backgroundGradientIndex: Int = 0,
    val audioTrackTitle: String = "",
    val audioTrackUri: String? = null,
    val categoryBadge: String = "Ide Itil",
    val privacyAudience: String = "Tout kontak",
    val durationHours: Int = 24,
    val fontStyleIndex: Int = 0,
    val textAlignIndex: Int = 0,
    val giftId: String? = null,
    val stickerId: String? = null,
    val voiceDurationSeconds: Int = 0
)

// ==================== LIVE ROOM DOMAIN MODELS ====================

enum class LiveGiftCategory(val displayTitle: String) {
    RICHES_LAJAN("Richès & Lajan"),
    DIAMONDS_BIJOU("Diamonds & Bijou"),
    LUXURY_LIFESTYLE("Luxury & Lifestyle"),
    GIFTS_SURPRISES("Gifts & Surprises"),
    VIP_PREMIUM("VIP & Premium"),
    ACHIEVEMENTS_REWARDS("Achievements & Rewards"),
    POPULAR("Popular"),
    LOVE("Love"),
    LUXURY("Luxury"),
    CRYSTAL("Crystal"),
    VIP("VIP"),
    CARS("Cars"),
    FANTASY("Fantasy")
}

data class LiveGiftItem(
    val id: String,
    val name: String,
    val subtitle: String,
    val category: LiveGiftCategory,
    val coinPrice: Int,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val accentGoldHex: Long = 0xFFFFD54F,
    val isFullScreen3DShowcase: Boolean = false,
    val isVipExclusive: Boolean = false,
    val statusArtworkId: String? = null,
    val assetFilePath: String? = null
)

data class LiveSupporter(
    val user: User,
    val totalCoinsContributed: Int,
    val rank: Int,
    val vipLevel: Int = 1,
    val badgeTitle: String = "VIP"
)

enum class LiveChatMessageType {
    USER_MESSAGE,
    SYSTEM_JOIN,
    GIFT_SENT,
    HOST_ANNOUNCEMENT,
    MODERATION_ALERT
}

data class LiveChatMessage(
    val id: String,
    val roomId: String,
    val sender: User,
    val text: String,
    val type: LiveChatMessageType = LiveChatMessageType.USER_MESSAGE,
    val vipLevel: Int = 0,
    val isTopSupporter: Boolean = false,
    val isModerator: Boolean = false,
    val giftId: String? = null,
    val giftName: String? = null,
    val giftComboCount: Int = 1,
    val giftCoins: Int = 0,
    val timestamp: Long = System.currentTimeMillis()
)

data class LiveGuestParticipant(
    val user: User,
    val isMicMuted: Boolean = false,
    val isCameraOff: Boolean = false,
    val isSpeaking: Boolean = false,
    val streamUrl: String = "",
    val joinedAtMs: Long = System.currentTimeMillis()
)

enum class GuestInviteStatus {
    PENDING,
    ACCEPTED,
    REJECTED
}

data class LiveGuestInvitation(
    val id: String,
    val roomId: String,
    val targetUser: User,
    val invitedByHost: Boolean = true,
    val status: GuestInviteStatus = GuestInviteStatus.PENDING,
    val timestamp: Long = System.currentTimeMillis()
)

data class LiveBattleJudge(
    val user: User,
    val roleLabel: String = "VIP Jij",
    val scoreForA: Int = 0,
    val scoreForB: Int = 0,
    val hasScored: Boolean = false
)

data class LiveBattleGiftContributor(
    val user: User,
    val giftCoinsContributed: Int,
    val lastGiftName: String = "",
    val giftCount: Int = 1,
    val contenderSide: Int = 1 // 1 = Contender A, 2 = Contender B
)

data class LivePKBattleState(
    val isActive: Boolean = false,
    val opponentUser: User,
    val opponentStreamUrl: String = "",
    val hostScore: Int = 0,
    val opponentScore: Int = 0,
    val remainingSeconds: Int = 180,
    val winningStreak: Int = 0,
    val isCoHostBattle: Boolean = false,
    val organizerHost: User? = null,
    val contenderA: User? = null,
    val contenderAStreamUrl: String = "",
    val contenderB: User? = null,
    val contenderBStreamUrl: String = "",
    val giftScoreA: Int = 0,
    val giftScoreB: Int = 0,
    val giftsCountA: Int = 0,
    val giftsCountB: Int = 0,
    val lastGiftLabelA: String = "",
    val lastGiftLabelB: String = "",
    val topContributorsA: List<LiveBattleGiftContributor> = emptyList(),
    val topContributorsB: List<LiveBattleGiftContributor> = emptyList(),
    val judgePointsPerScoreUnit: Int = 100,
    val judges: List<LiveBattleJudge> = emptyList()
) {
    val judgeScoreSumA: Int
        get() = judges.sumOf { it.scoreForA }

    val judgeScoreSumB: Int
        get() = judges.sumOf { it.scoreForB }

    val judgeBonusPointsA: Int
        get() = judgeScoreSumA * judgePointsPerScoreUnit

    val judgeBonusPointsB: Int
        get() = judgeScoreSumB * judgePointsPerScoreUnit

    val effectiveGiftScoreA: Int
        get() = if (isCoHostBattle || giftScoreA > 0) giftScoreA else hostScore

    val effectiveGiftScoreB: Int
        get() = if (isCoHostBattle || giftScoreB > 0) giftScoreB else opponentScore

    val totalScoreA: Int
        get() = if (isCoHostBattle || judges.isNotEmpty()) (effectiveGiftScoreA + judgeBonusPointsA) else hostScore

    val totalScoreB: Int
        get() = if (isCoHostBattle || judges.isNotEmpty()) (effectiveGiftScoreB + judgeBonusPointsB) else opponentScore

    val leadingContenderSide: Int
        get() = when {
            totalScoreA > totalScoreB -> 1
            totalScoreB > totalScoreA -> 2
            else -> 0
        }

    val giftLeadingSide: Int
        get() = when {
            effectiveGiftScoreA > effectiveGiftScoreB -> 1
            effectiveGiftScoreB > effectiveGiftScoreA -> 2
            else -> 0
        }

    val giftScoreDelta: Int
        get() = kotlin.math.abs(effectiveGiftScoreA - effectiveGiftScoreB)

    val totalScoreDelta: Int
        get() = kotlin.math.abs(totalScoreA - totalScoreB)
}

enum class LiveStreamEffect(val label: String, val description: String) {
    NONE("Natural HD", "Original studio lighting"),
    CYBER_VIOLET("Neon Violet", "Deep violet & electric blue rim glow"),
    VELVET_GOLD("Imperial Gold", "Warm golden hour skin tone & soft bloom"),
    CRYSTAL_FROST("Crystal HD", "High-contrast diamond clarity"),
    MIDNIGHT_PULSE("Tokyo Pulse", "Cyberpunk magenta & cyan ambiance")
}

enum class LiveStreamConnectionState {
    CONNECTING,
    LIVE_OPTIMAL,
    RECONNECTING,
    PERMISSION_REQUIRED,
    STREAM_ENDED,
    ERROR
}

data class LiveRoomSession(
    val id: String,
    val postId: String,
    val host: User,
    val title: String,
    val topicTag: String = "Masterclass Live",
    val streamUrl: String = "",
    val thumbnailUrl: String = "",
    val isHostBroadcast: Boolean = false,
    val isLive: Boolean = true,
    val startedAtMs: Long = System.currentTimeMillis(),
    val viewerCount: Int = 0,
    val peakViewerCount: Int = 0,
    val likesCount: Int = 0,
    val totalDiamondsEarned: Int = 0,
    val roomGoalTitle: String = "",
    val roomGoalTargetCoins: Int = 0,
    val activeEffect: LiveStreamEffect = LiveStreamEffect.NONE,
    val isSlowModeEnabled: Boolean = false,
    val isGiftSoundEnabled: Boolean = true,
    val allowGuestRequests: Boolean = true
)

sealed class LiveCoinTransactionResult {
    data class Success(
        val transactionId: String,
        val newCoinBalance: Int,
        val gift: LiveGiftItem,
        val comboCount: Int
    ) : LiveCoinTransactionResult()

    data class InsufficientCoins(
        val currentBalance: Int,
        val requiredCoins: Int
    ) : LiveCoinTransactionResult()

    data class DuplicateOrRejected(
        val reason: String
    ) : LiveCoinTransactionResult()
}


