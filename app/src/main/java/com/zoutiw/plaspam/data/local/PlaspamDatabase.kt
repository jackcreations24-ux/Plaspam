package com.zoutiw.plaspam.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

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

@Dao
interface PlaspamDao {
    @Query("SELECT * FROM posts ORDER BY timestamp DESC")
    fun getAllPosts(): Flow<List<PostEntity>>

    @Query("SELECT * FROM posts WHERE id = :id LIMIT 1")
    suspend fun getPostById(id: String): PostEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPosts(posts: List<PostEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPost(post: PostEntity)

    @Query("UPDATE posts SET isLiked = :isLiked, likesCount = :likesCount WHERE id = :postId")
    suspend fun updateLikeStatus(postId: String, isLiked: Boolean, likesCount: Int)

    @Query("UPDATE posts SET sharesCount = sharesCount + 1 WHERE id = :postId")
    suspend fun incrementSharesCount(postId: String)

    @Query("UPDATE posts SET viewsCount = viewsCount + 1 WHERE id = :postId AND authorId != :currentUserId")
    suspend fun incrementViewsCountIfNotAuthor(postId: String, currentUserId: String)

    @Query("UPDATE posts SET isLiked = 0, likesCount = 0")
    suspend fun clearAllPreRecordedReactions()

    @Query("UPDATE posts SET isSaved = :isSaved WHERE id = :postId")
    suspend fun updateSavedStatus(postId: String, isSaved: Boolean)

    @Query("UPDATE posts SET isPurchased = 1 WHERE id = :postId")
    suspend fun markPostPurchased(postId: String)

    @Query("UPDATE posts SET authorIsFollowing = :isFollowing WHERE authorId = :authorId")
    suspend fun updateAuthorFollowing(authorId: String, isFollowing: Boolean)

    @Query("UPDATE posts SET commentsCount = commentsCount + 1 WHERE id = :postId")
    suspend fun incrementCommentsCount(postId: String)

    @Query("UPDATE posts SET title = :title, content = :content WHERE id = :postId")
    suspend fun updatePostContent(postId: String, title: String, content: String)

    @Query("UPDATE posts SET title = :title, content = :content, thumbnailUrl = :thumbnailUrl, priceUsd = :priceUsd, tags = :tags WHERE id = :postId")
    suspend fun updatePostFull(
        postId: String,
        title: String,
        content: String,
        thumbnailUrl: String,
        priceUsd: Double,
        tags: String
    )

    @Query("DELETE FROM posts WHERE id = :postId")
    suspend fun deletePostById(postId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun savePostBookmark(saved: SavedPostEntity)

    @Query("DELETE FROM saved_posts WHERE postId = :postId")
    suspend fun removePostBookmark(postId: String)

    @Query("SELECT * FROM saved_posts")
    fun getAllSavedPosts(): Flow<List<SavedPostEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun recordPurchase(purchase: PurchasedKnowledgeEntity)

    @Query("SELECT * FROM purchased_knowledge WHERE knowledgeId = :knowledgeId LIMIT 1")
    suspend fun getPurchase(knowledgeId: String): PurchasedKnowledgeEntity?

    @Query("SELECT * FROM purchased_knowledge")
    fun getAllPurchases(): Flow<List<PurchasedKnowledgeEntity>>

    // Messages
    @Query("SELECT * FROM messages WHERE conversationId = :convId ORDER BY timestamp ASC")
    fun getMessagesForConversation(convId: String): Flow<List<MessageEntity>>

    @Query("SELECT * FROM messages WHERE id = :messageId LIMIT 1")
    suspend fun getMessageById(messageId: String): MessageEntity?

    @Query("SELECT * FROM messages WHERE conversationId = :convId AND isOutgoing = 0 AND timestamp > :sinceMs")
    suspend fun getIncomingMessagesAfter(convId: String, sinceMs: Long): List<MessageEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: String, status: String)

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND isOutgoing = 1 AND status != :status")
    suspend fun updateOutgoingMessagesStatusForConversation(convId: String, status: String)

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND isOutgoing = 1 AND timestamp <= :untilMs AND status IN ('SENDING', 'SENT', 'DELIVERED')")
    suspend fun markOutgoingMessagesReadUpTo(convId: String, untilMs: Long, status: String = "READ")

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND isOutgoing = 1 AND timestamp <= :untilMs AND status IN ('SENDING', 'SENT')")
    suspend fun markOutgoingMessagesDeliveredUpTo(convId: String, untilMs: Long, status: String = "DELIVERED")

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND status != :status")
    suspend fun markAllConversationMessagesStatus(convId: String, status: String)

    @Query("UPDATE messages SET status = :newStatus WHERE conversationId = :convId AND isOutgoing = 1 AND status = :oldStatus")
    suspend fun updateOutgoingMessageStatusByCurrent(convId: String, oldStatus: String, newStatus: String)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)

    @Query("DELETE FROM messages WHERE mediaUrl = :mediaUrl")
    suspend fun deleteMessageByMediaUrl(mediaUrl: String)

    @Query("DELETE FROM messages WHERE conversationId = :convId")
    suspend fun deleteMessagesForConversation(convId: String)

    @Query("DELETE FROM messages WHERE conversationId = :convId AND timestamp <= :untilMs")
    suspend fun deleteMessagesBefore(convId: String, untilMs: Long)

    @Query("SELECT DISTINCT conversationId FROM messages WHERE conversationId LIKE 'dm--%'")
    suspend fun getDistinctDmConversationIds(): List<String>

    // Follow Graph
    @Query("SELECT * FROM follow_edges WHERE followerUid = :followerUid")
    fun getFollowingEdges(followerUid: String): Flow<List<FollowEdgeEntity>>

    @Query("SELECT targetUid FROM follow_edges WHERE followerUid = :followerUid")
    suspend fun getFollowingTargetIdsOnce(followerUid: String): List<String>

    @Query("SELECT COUNT(*) FROM follow_edges WHERE targetUid = :targetUid")
    fun observeFollowersCountForUser(targetUid: String): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFollowEdge(edge: FollowEdgeEntity)

    @Query("DELETE FROM follow_edges WHERE followerUid = :followerUid AND targetUid = :targetUid")
    suspend fun deleteFollowEdge(followerUid: String, targetUid: String)

    @Query("DELETE FROM follow_edges WHERE followerUid = :followerUid")
    suspend fun clearFollowingEdgesForUser(followerUid: String)

    // Statuses, Reactions & Comments
    @Query("SELECT * FROM statuses ORDER BY timestamp DESC")
    fun getAllStatuses(): Flow<List<StatusEntity>>

    @Query("SELECT * FROM statuses ORDER BY timestamp DESC")
    suspend fun getAllStatusesOnce(): List<StatusEntity>

    @Query("SELECT * FROM statuses WHERE id = :statusId LIMIT 1")
    suspend fun getStatusById(statusId: String): StatusEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatus(status: StatusEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatuses(statuses: List<StatusEntity>)

    @Query(
        "UPDATE statuses SET title = :title, content = :content, mediaUrl = :mediaUrl, " +
            "backgroundGradientIndex = :backgroundGradientIndex, categoryBadge = :categoryBadge, " +
            "privacyAudience = :privacyAudience, fontStyleIndex = :fontStyleIndex, " +
            "textAlignIndex = :textAlignIndex WHERE id = :statusId"
    )
    suspend fun updateStatusContentAndStyle(
        statusId: String,
        title: String,
        content: String,
        mediaUrl: String?,
        backgroundGradientIndex: Int,
        categoryBadge: String,
        privacyAudience: String,
        fontStyleIndex: Int,
        textAlignIndex: Int
    )

    @Query("DELETE FROM statuses WHERE id = :statusId")
    suspend fun deleteStatusById(statusId: String)

    @Query("DELETE FROM status_reactions WHERE statusId = :statusId")
    suspend fun deleteStatusReactionsByStatusId(statusId: String)

    @Query("DELETE FROM status_comments WHERE statusId = :statusId")
    suspend fun deleteStatusCommentsByStatusId(statusId: String)

    @Transaction
    suspend fun deleteStatusCascade(statusId: String) {
        deleteStatusReactionsByStatusId(statusId)
        deleteStatusCommentsByStatusId(statusId)
        deleteStatusById(statusId)
    }

    @Query("UPDATE statuses SET viewsCount = viewsCount + 1 WHERE id = :statusId")
    suspend fun incrementStatusViewsCount(statusId: String)

    @Query(
        "UPDATE statuses SET likesCount = :likesCount, reactionsCount = :reactionsCount, " +
            "latestReactorName = :latestReactorName, latestReactorAvatarUrl = :latestReactorAvatarUrl, " +
            "latestReactionId = :latestReactionId WHERE id = :statusId"
    )
    suspend fun updateStatusReactionSummary(
        statusId: String,
        likesCount: Int,
        reactionsCount: Int,
        latestReactorName: String?,
        latestReactorAvatarUrl: String?,
        latestReactionId: String?
    )

    @Query("UPDATE statuses SET commentsCount = :commentsCount WHERE id = :statusId")
    suspend fun updateStatusCommentsCount(statusId: String, commentsCount: Int)

    @Query("SELECT * FROM status_reactions")
    fun getAllStatusReactions(): Flow<List<StatusReactionEntity>>

    @Query("SELECT * FROM status_reactions WHERE statusId = :statusId")
    suspend fun getReactionsForStatusOnce(statusId: String): List<StatusReactionEntity>

    @Query("SELECT * FROM status_reactions WHERE statusId = :statusId AND reactorUid = :reactorUid LIMIT 1")
    suspend fun getStatusReactionByUser(statusId: String, reactorUid: String): StatusReactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusReaction(reaction: StatusReactionEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusReactions(reactions: List<StatusReactionEntity>)

    @Transaction
    suspend fun applyStatusReactionUpdate(
        reaction: StatusReactionEntity,
        statusId: String,
        likesCount: Int,
        reactionsCount: Int,
        latestReactorName: String?,
        latestReactorAvatarUrl: String?,
        latestReactionId: String?
    ) {
        insertStatusReaction(reaction)
        updateStatusReactionSummary(
            statusId = statusId,
            likesCount = likesCount,
            reactionsCount = reactionsCount,
            latestReactorName = latestReactorName,
            latestReactorAvatarUrl = latestReactorAvatarUrl,
            latestReactionId = latestReactionId
        )
    }

    @Query("SELECT * FROM status_comments ORDER BY timestamp ASC")
    fun getAllStatusComments(): Flow<List<StatusCommentEntity>>

    @Query("SELECT * FROM status_comments WHERE statusId = :statusId ORDER BY timestamp ASC")
    suspend fun getCommentsForStatusOnce(statusId: String): List<StatusCommentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusComment(comment: StatusCommentEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStatusComments(comments: List<StatusCommentEntity>)

    // Notifications
    @Query("SELECT * FROM notifications WHERE recipientId = :recipientId ORDER BY timestamp DESC")
    fun getNotificationsForUser(recipientId: String): Flow<List<NotificationEntity>>

    @Query("SELECT * FROM notifications WHERE id = :id LIMIT 1")
    suspend fun getNotificationById(id: String): NotificationEntity?

    @Query("SELECT * FROM notifications WHERE recipientId = :recipientId AND type = :type AND targetId = :targetId AND isRead = 0")
    suspend fun getUnreadNotificationsForTarget(recipientId: String, type: String, targetId: String): List<NotificationEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotifications(notifications: List<NotificationEntity>)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientId = :recipientId AND type = :type AND targetId = :targetId")
    suspend fun markNotificationsReadForTarget(recipientId: String, type: String, targetId: String)

    @Query("UPDATE notifications SET isRead = 1 WHERE recipientId = :recipientId")
    suspend fun markAllNotificationsReadForUser(recipientId: String)

    @Query(
        "DELETE FROM posts WHERE authorId IN ('usr_sarah_102', 'usr_marcus_205') " +
            "OR authorId LIKE 'mock_%' " +
            "OR mediaUrl LIKE '%unsplash.com%' " +
            "OR mediaUrl LIKE '%commondatastorage.googleapis.com%' " +
            "OR thumbnailUrl LIKE '%unsplash.com%'"
    )
    suspend fun deleteLegacyDemoPosts()

    @Query(
        "DELETE FROM messages WHERE senderId IN ('usr_sarah_102', 'usr_marcus_205') " +
            "OR senderId LIKE 'mock_%' " +
            "OR mediaUrl LIKE '%unsplash.com%' " +
            "OR mediaUrl LIKE '%commondatastorage.googleapis.com%'"
    )
    suspend fun deleteLegacyDemoMessages()

    @Query(
        "DELETE FROM notifications WHERE targetId IN ('usr_sarah_102', 'usr_marcus_205') " +
            "OR targetId LIKE 'mock_%'"
    )
    suspend fun deleteLegacyDemoNotifications()
}

@Database(
    entities = [
        PostEntity::class,
        SavedPostEntity::class,
        PurchasedKnowledgeEntity::class,
        MessageEntity::class,
        NotificationEntity::class,
        FollowEdgeEntity::class,
        StatusEntity::class,
        StatusReactionEntity::class,
        StatusCommentEntity::class
    ],
    version = 4,
    exportSchema = false
)
abstract class PlaspamDatabase : RoomDatabase() {
    abstract fun plaspamDao(): PlaspamDao
}
