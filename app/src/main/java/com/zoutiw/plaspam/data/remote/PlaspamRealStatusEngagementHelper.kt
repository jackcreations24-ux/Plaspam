package com.zoutiw.plaspam.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.data.local.StatusCommentEntity
import com.zoutiw.plaspam.data.local.StatusReactionEntity
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.util.PlaspamImageModelResolver
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

internal class PlaspamRealStatusEngagementHelper(
    private val dbProvider: () -> FirebaseFirestore,
    private val authenticatedUidProvider: () -> String?,
    private val isValidCloudId: (String) -> Boolean,
    private val sendNotificationAction: suspend (
        recipientUid: String,
        sender: User,
        title: String,
        message: String,
        type: String,
        targetId: String,
        thumbnailUrl: String?
    ) -> Unit
) {
    private val db: FirebaseFirestore get() = dbProvider()

    fun observeStatusReactions(ownerUid: String, statusId: String): Flow<List<StatusReactionEntity>> = flow {
        if (authenticatedUidProvider() == null || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) {
            emit(emptyList())
            return@flow
        }
        val ref = db.collection("users").document(ownerUid).collection("statuses").document(statusId).collection("reactions")
        emitAll(
            ref.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val parsed = runCatching {
                        doc.toObject(CloudStatusReactionDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull() ?: return@mapNotNull null
                    val reactorUid = parsed.reactorUid.ifBlank { doc.id }
                    if (reactorUid.isBlank()) return@mapNotNull null
                    StatusReactionEntity(
                        reactionKey = "${statusId}--$reactorUid",
                        statusId = statusId,
                        reactorUid = reactorUid,
                        reactorName = parsed.reactorName.ifBlank { "Itilizatè Plaspam" },
                        reactorAvatarUrl = parsed.reactorAvatarUrl,
                        reactionId = parsed.reactionId,
                        isLiked = parsed.isLiked,
                        updatedAt = parsed.updatedAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                }
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        emit(emptyList())
    }

    fun observeStatusComments(ownerUid: String, statusId: String): Flow<List<StatusCommentEntity>> = flow {
        if (authenticatedUidProvider() == null || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) {
            emit(emptyList())
            return@flow
        }
        val query = db.collection("users")
            .document(ownerUid)
            .collection("statuses")
            .document(statusId)
            .collection("comments")
            .orderBy("createdAt", Query.Direction.ASCENDING)
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val parsed = runCatching {
                        doc.toObject(CloudStatusCommentDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull() ?: return@mapNotNull null
                    val cid = parsed.commentId.ifBlank { doc.id }
                    if (cid.isBlank() || parsed.text.isBlank()) return@mapNotNull null
                    StatusCommentEntity(
                        id = cid,
                        statusId = statusId,
                        authorId = parsed.authorUid,
                        authorName = parsed.authorName.ifBlank { "Itilizatè Plaspam" },
                        authorUsername = parsed.authorUsername,
                        authorAvatarUrl = parsed.authorAvatarUrl,
                        text = parsed.text,
                        parentCommentId = parsed.parentCommentId,
                        timestamp = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                }
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        emit(emptyList())
    }

    suspend fun syncStatusReactionAndAggregate(
        ownerUid: String,
        statusId: String,
        currentUser: User,
        myReaction: StatusReactionEntity,
        totalLikes: Int,
        totalReactions: Int,
        latestReactorName: String?,
        latestReactorAvatarUrl: String?,
        latestReactionId: String?,
        latestReactorUid: String?
    ) {
        val myUid = authenticatedUidProvider() ?: return
        if (currentUser.id != myUid || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) return
        val statusRef = db.collection("users").document(ownerUid).collection("statuses").document(statusId)
        val reactionRef = statusRef.collection("reactions").document(myUid)

        runCatching {
            val statusSnap = statusRef.get().await()
            if (!statusSnap.exists()) return
            val batch = db.batch()
            if (!myReaction.isLiked && myReaction.reactionId == null) {
                batch.delete(reactionRef)
            } else {
                batch.set(
                    reactionRef,
                    mapOf(
                        "reactorUid" to myUid,
                        "statusId" to statusId,
                        "reactorName" to currentUser.name.trim().ifBlank { currentUser.username }.take(80),
                        "reactorAvatarUrl" to PlaspamImageModelResolver.sanitizeCloudImageField(currentUser.avatarUrl),
                        "reactionId" to myReaction.reactionId,
                        "isLiked" to myReaction.isLiked,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
            }
            batch.update(
                statusRef,
                mapOf(
                    "likesCount" to totalLikes.coerceAtLeast(0).toLong(),
                    "reactionsCount" to totalReactions.coerceAtLeast(0).toLong(),
                    "latestReactorUid" to latestReactorUid.orEmpty().take(128),
                    "latestReactorName" to latestReactorName.orEmpty().take(80),
                    "latestReactorAvatarUrl" to PlaspamImageModelResolver.sanitizeCloudImageField(latestReactorAvatarUrl),
                    "latestReactionId" to latestReactionId,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            withTimeoutOrNull(3000L) { batch.commit().await() }

            if (ownerUid != myUid && (myReaction.isLiked || myReaction.reactionId != null)) {
                val senderLabel = currentUser.name.ifBlank { "@${currentUser.username}" }
                val message = if (myReaction.reactionId != null) {
                    "$senderLabel reyaji sou estati w la."
                } else {
                    "$senderLabel renmen estati w la."
                }
                sendNotificationAction(
                    ownerUid,
                    currentUser,
                    "Reyaksyon sou Estati",
                    message,
                    "LIKE",
                    statusId,
                    currentUser.avatarUrl.ifBlank { null }
                )
            }
        }
    }

    suspend fun incrementStatusViews(ownerUid: String, statusId: String, newViewsCount: Int) {
        if (authenticatedUidProvider() == null || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) return
        val statusRef = db.collection("users").document(ownerUid).collection("statuses").document(statusId)
        runCatching {
            val snap = statusRef.get().await()
            if (!snap.exists()) return
            statusRef.update(
                mapOf(
                    "viewsCount" to newViewsCount.coerceAtLeast(1).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            ).await()
        }
    }

    suspend fun addStatusComment(
        ownerUid: String,
        statusId: String,
        comment: StatusCommentEntity,
        author: User,
        totalCommentsCount: Int
    ) {
        val myUid = authenticatedUidProvider() ?: return
        if (author.id != myUid || !isValidCloudId(ownerUid) || !isValidCloudId(statusId) || !isValidCloudId(comment.id)) return
        val statusRef = db.collection("users").document(ownerUid).collection("statuses").document(statusId)
        val commentRef = statusRef.collection("comments").document(comment.id)
        runCatching {
            val statusSnap = statusRef.get().await()
            if (!statusSnap.exists()) return
            val batch = db.batch()
            batch.set(
                commentRef,
                mapOf(
                    "commentId" to comment.id,
                    "statusId" to statusId,
                    "authorUid" to myUid,
                    "authorName" to author.name.trim().ifBlank { author.username }.take(80),
                    "authorUsername" to author.username.removePrefix("@").trim().take(50),
                    "authorAvatarUrl" to PlaspamImageModelResolver.sanitizeCloudImageField(author.avatarUrl),
                    "text" to comment.text.trim().take(1000),
                    "parentCommentId" to comment.parentCommentId,
                    "createdAt" to FieldValue.serverTimestamp()
                )
            )
            batch.update(
                statusRef,
                mapOf(
                    "commentsCount" to totalCommentsCount.coerceAtLeast(1).toLong(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
            withTimeoutOrNull(3000L) { batch.commit().await() }

            if (ownerUid != myUid) {
                val senderLabel = author.name.ifBlank { "@${author.username}" }
                sendNotificationAction(
                    ownerUid,
                    author,
                    "Kòmantè sou Estati",
                    "$senderLabel kòmante sou estati w la: \"${comment.text.trim().take(40)}\"",
                    "COMMENT",
                    statusId,
                    author.avatarUrl.ifBlank { null }
                )
            }
        }
    }
}
