package com.zoutiw.plaspam.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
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

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: MessageEntity)

    @Query("UPDATE messages SET status = :status WHERE id = :messageId")
    suspend fun updateMessageStatus(messageId: String, status: String)

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND isOutgoing = 1 AND status != :status")
    suspend fun updateOutgoingMessagesStatusForConversation(convId: String, status: String)

    @Query("UPDATE messages SET status = :status WHERE conversationId = :convId AND status != :status")
    suspend fun markAllConversationMessagesStatus(convId: String, status: String)

    @Query("UPDATE messages SET status = :newStatus WHERE conversationId = :convId AND isOutgoing = 1 AND status = :oldStatus")
    suspend fun updateOutgoingMessageStatusByCurrent(convId: String, oldStatus: String, newStatus: String)

    @Query("DELETE FROM messages WHERE id = :messageId")
    suspend fun deleteMessageById(messageId: String)

    @Query("DELETE FROM messages WHERE mediaUrl = :mediaUrl")
    suspend fun deleteMessageByMediaUrl(mediaUrl: String)

    // Notifications
    @Query("SELECT * FROM notifications WHERE recipientId = :recipientId ORDER BY timestamp DESC")
    fun getNotificationsForUser(recipientId: String): Flow<List<NotificationEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotification(notification: NotificationEntity)

    @Query("UPDATE notifications SET isRead = 1 WHERE id = :id")
    suspend fun markNotificationRead(id: String)

    @Query(
        "DELETE FROM posts WHERE authorId IN ('usr_sarah_102', 'usr_marcus_205', 'gwow_user') " +
            "OR authorId LIKE 'mock_%' " +
            "OR mediaUrl LIKE '%unsplash.com%' " +
            "OR mediaUrl LIKE '%commondatastorage.googleapis.com%' " +
            "OR thumbnailUrl LIKE '%unsplash.com%'"
    )
    suspend fun deleteLegacyDemoPosts()

    @Query(
        "DELETE FROM messages WHERE senderId IN ('usr_sarah_102', 'usr_marcus_205', 'gwow_user') " +
            "OR senderId LIKE 'mock_%' " +
            "OR conversationId = 'conv_gwow_secure' " +
            "OR mediaUrl LIKE '%unsplash.com%' " +
            "OR mediaUrl LIKE '%commondatastorage.googleapis.com%'"
    )
    suspend fun deleteLegacyDemoMessages()

    @Query(
        "DELETE FROM notifications WHERE targetId IN ('usr_sarah_102', 'usr_marcus_205', 'gwow_user', 'conv_gwow_secure') " +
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
        NotificationEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class PlaspamDatabase : RoomDatabase() {
    abstract fun plaspamDao(): PlaspamDao
}
