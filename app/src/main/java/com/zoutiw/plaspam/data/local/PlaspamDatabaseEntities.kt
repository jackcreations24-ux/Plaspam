package com.zoutiw.plaspam.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatarUrl: String,
    val authorIsFollowing: Boolean,
    val type: String,
    val title: String,
    val content: String,
    val mediaUrl: String,
    val thumbnailUrl: String,
    val durationMs: Long,
    val viewsCount: Int,
    val sharesCount: Int = 0,
    val likesCount: Int,
    val commentsCount: Int,
    val isLiked: Boolean,
    val isSaved: Boolean,
    val timestamp: Long,
    val priceUsd: Double,
    val isPurchased: Boolean,
    val tags: String
)

@Entity(tableName = "saved_posts")
data class SavedPostEntity(
    @PrimaryKey val postId: String,
    val savedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "purchased_knowledge")
data class PurchasedKnowledgeEntity(
    @PrimaryKey val knowledgeId: String,
    val watermarkId: String,
    val purchasedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "messages")
data class MessageEntity(
    @PrimaryKey val id: String,
    val conversationId: String,
    val senderId: String,
    val text: String,
    val mediaUrl: String?,
    val mediaType: String?,
    val timestamp: Long,
    val status: String,
    val isOutgoing: Boolean
)

@Entity(tableName = "notifications")
data class NotificationEntity(
    @PrimaryKey val id: String,
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String = "",
    val title: String,
    val message: String,
    val type: String,
    val targetId: String,
    val thumbnailUrl: String? = null,
    val timestamp: Long,
    val isRead: Boolean
)

@Entity(tableName = "follow_edges")
data class FollowEdgeEntity(
    @PrimaryKey val edgeId: String, // "{followerUid}--{targetUid}"
    val followerUid: String,
    val targetUid: String,
    val targetName: String = "",
    val targetUsername: String = "",
    val targetAvatarUrl: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "statuses")
data class StatusEntity(
    @PrimaryKey val id: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatarUrl: String,
    val authorIsVerified: Boolean = false,
    val title: String = "",
    val content: String,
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
    val voiceDurationSeconds: Int = 0,
    val viewsCount: Int = 0,
    val likesCount: Int = 0,
    val commentsCount: Int = 0,
    val reactionsCount: Int = 0,
    val latestReactorName: String? = null,
    val latestReactorAvatarUrl: String? = null,
    val latestReactionId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "status_reactions")
data class StatusReactionEntity(
    @PrimaryKey val reactionKey: String, // "{statusId}--{reactorUid}"
    val statusId: String,
    val reactorUid: String,
    val reactorName: String,
    val reactorAvatarUrl: String = "",
    val reactionId: String? = null,
    val isLiked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "status_comments")
data class StatusCommentEntity(
    @PrimaryKey val id: String,
    val statusId: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String = "",
    val authorAvatarUrl: String = "",
    val text: String,
    val parentCommentId: String? = null,
    val timestamp: Long = System.currentTimeMillis()
)
