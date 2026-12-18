package com.zoutiw.plaspam.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.zoutiw.plaspam.data.local.StatusEntity

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudFollowEdgeDoc(
    @DocumentId val id: String = "",
    val followerUid: String = "",
    val targetUid: String = "",
    val followerName: String = "",
    val followerUsername: String = "",
    val followerAvatarUrl: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudStatusDoc(
    @DocumentId val id: String = "",
    val userId: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarUrl: String = "",
    val authorIsVerified: Boolean = false,
    val title: String = "",
    val content: String = "",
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
    val voiceDurationSeconds: Int = 0,
    val viewsCount: Long = 0L,
    val likesCount: Long = 0L,
    val commentsCount: Long = 0L,
    val reactionsCount: Long = 0L,
    val latestReactorUid: String = "",
    val latestReactorName: String = "",
    val latestReactorAvatarUrl: String = "",
    val latestReactionId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class SharedStatusesSyncBatch(
    val statuses: List<StatusEntity>,
    val isAuthoritative: Boolean
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudStatusReactionDoc(
    @DocumentId val id: String = "",
    val reactorUid: String = "",
    val statusId: String = "",
    val reactorName: String = "",
    val reactorAvatarUrl: String = "",
    val reactionId: String? = null,
    val isLiked: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudStatusCommentDoc(
    @DocumentId val id: String = "",
    val commentId: String = "",
    val statusId: String = "",
    val authorUid: String = "",
    val authorName: String = "",
    val authorUsername: String = "",
    val authorAvatarUrl: String = "",
    val text: String = "",
    val parentCommentId: String? = null,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudNotificationDoc(
    @DocumentId val id: String = "",
    val notificationId: String = "",
    val recipientId: String = "",
    val senderId: String = "",
    val senderName: String = "",
    val senderAvatarUrl: String = "",
    val title: String = "",
    val message: String = "",
    val type: String = "MESSAGE",
    val targetId: String = "",
    val thumbnailUrl: String? = null,
    val isRead: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

internal fun parseStatusEntity(doc: DocumentSnapshot): StatusEntity? {
    if (!doc.exists()) return null
    val parsed = runCatching {
        doc.toObject(CloudStatusDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    }.getOrNull() ?: return null
    val statusId = doc.id.ifBlank { parsed.id }
    val ownerUid = parsed.userId.ifBlank { doc.reference.parent.parent?.id.orEmpty() }
    if (statusId.isBlank() || ownerUid.isBlank() || parsed.content.isBlank()) return null

    return StatusEntity(
        id = statusId,
        authorId = ownerUid,
        authorName = parsed.authorName.ifBlank { parsed.authorUsername.ifBlank { "Itilizatè Plaspam" } },
        authorUsername = parsed.authorUsername.removePrefix("@").ifBlank { "itilizate" },
        authorAvatarUrl = parsed.authorAvatarUrl,
        authorIsVerified = parsed.authorIsVerified,
        title = parsed.title,
        content = parsed.content,
        mediaUrl = parsed.mediaUrl,
        mediaType = parsed.mediaType,
        backgroundGradientIndex = parsed.backgroundGradientIndex,
        audioTrackTitle = parsed.audioTrackTitle,
        audioTrackUri = parsed.audioTrackUri,
        categoryBadge = parsed.categoryBadge,
        privacyAudience = parsed.privacyAudience,
        durationHours = parsed.durationHours,
        fontStyleIndex = parsed.fontStyleIndex,
        textAlignIndex = parsed.textAlignIndex,
        voiceDurationSeconds = parsed.voiceDurationSeconds,
        viewsCount = parsed.viewsCount.toInt().coerceAtLeast(0),
        likesCount = parsed.likesCount.toInt().coerceAtLeast(0),
        commentsCount = parsed.commentsCount.toInt().coerceAtLeast(0),
        reactionsCount = parsed.reactionsCount.toInt().coerceAtLeast(0),
        latestReactorName = parsed.latestReactorName.ifBlank { null },
        latestReactorAvatarUrl = parsed.latestReactorAvatarUrl.ifBlank { null },
        latestReactionId = parsed.latestReactionId,
        timestamp = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis()
    )
}
