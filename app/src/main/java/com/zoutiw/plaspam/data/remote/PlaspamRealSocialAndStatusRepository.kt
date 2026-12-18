package com.zoutiw.plaspam.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.R
import com.zoutiw.plaspam.data.local.FollowEdgeEntity
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.local.StatusCommentEntity
import com.zoutiw.plaspam.data.local.StatusEntity
import com.zoutiw.plaspam.data.local.StatusReactionEntity
import com.zoutiw.plaspam.data.model.User
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

class PlaspamRealSocialAndStatusRepository(
    private val context: Context,
    private val dbOverride: FirebaseFirestore? = null
) {
    constructor(context: Context) : this(
        context = context.applicationContext,
        dbOverride = null
    )

    private val db: FirebaseFirestore
        get() = dbOverride ?: resolveFirestore(context.applicationContext)

    private val auth get() = Firebase.auth

    private val followAndNotificationHelper = PlaspamRealFollowAndNotificationHelper(
        dbProvider = { db },
        authenticatedUidProvider = ::authenticatedUid,
        isValidCloudId = ::isValidCloudId
    )

    fun authenticatedUid(): String? = runCatching { auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }

    private fun isValidCloudId(id: String): Boolean {
        if (id.isBlank() || id.length > 128) return false
        if (id == "usr_guest" || id.startsWith("contact_") || id.startsWith("local_") || id.startsWith("saved_")) {
            return false
        }
        return VALID_ID_REGEX.matches(id)
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // 1. REAL FOLLOW GRAPH SYNC (/follows/{followerUid}--{targetUid})
    // ─────────────────────────────────────────────────────────────────────────────

    fun observeMyFollowingEdges(myUid: String): Flow<List<FollowEdgeEntity>> =
        followAndNotificationHelper.observeMyFollowingEdges(myUid)

    suspend fun toggleFollow(
        currentUser: User,
        targetUid: String,
        shouldFollow: Boolean
    ): Result<Boolean> = followAndNotificationHelper.toggleFollow(currentUser, targetUid, shouldFollow)

    // ─────────────────────────────────────────────────────────────────────────────
    // 2. REAL STATUSES, REACTIONS & COMMENTS (/users/{uid}/statuses/{statusId})
    // ─────────────────────────────────────────────────────────────────────────────

    suspend fun createStatus(
        status: StatusEntity,
        author: User
    ): Result<Unit> = runCatching {
        val myUid = authenticatedUid() ?: return@runCatching
        if (author.id != myUid || !isValidCloudId(status.id)) return@runCatching
        val safeContent = status.content.trim().ifBlank { status.title.trim() }.ifBlank { "Estati Plaspam" }.take(2000)
        val safeBadge = status.categoryBadge.trim().ifBlank { "Ide Itil" }.take(80)
        val safeAudience = status.privacyAudience.trim().ifBlank { "Tout kontak" }.take(60)
        val wireMediaType = when (status.mediaType.uppercase()) {
            "IMAGE", "VIDEO", "VOICE", "AUDIO", "TEXT" -> status.mediaType.uppercase()
            else -> "TEXT"
        }

        val payload = hashMapOf<String, Any?>(
            "userId" to myUid,
            "authorName" to author.name.trim().ifBlank { author.username }.take(80),
            "authorUsername" to author.username.removePrefix("@").trim().take(50),
            "authorAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(author.avatarUrl),
            "authorIsVerified" to author.isVerified,
            "title" to status.title.trim().take(200),
            "content" to safeContent,
            "mediaUrl" to status.mediaUrl?.take(1500),
            "mediaType" to wireMediaType,
            "backgroundGradientIndex" to status.backgroundGradientIndex.coerceAtLeast(0),
            "audioTrackTitle" to status.audioTrackTitle.trim().take(200),
            "audioTrackUri" to status.audioTrackUri?.take(1500),
            "categoryBadge" to safeBadge,
            "privacyAudience" to safeAudience,
            "durationHours" to status.durationHours.coerceAtLeast(1),
            "fontStyleIndex" to status.fontStyleIndex.coerceAtLeast(0),
            "textAlignIndex" to status.textAlignIndex.coerceAtLeast(0),
            "voiceDurationSeconds" to status.voiceDurationSeconds.coerceAtLeast(0),
            "viewsCount" to 0L,
            "likesCount" to 0L,
            "commentsCount" to 0L,
            "reactionsCount" to 0L,
            "latestReactorUid" to "",
            "latestReactorName" to "",
            "latestReactorAvatarUrl" to "",
            "latestReactionId" to null,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        withTimeoutOrNull(3500L) {
            db.collection("users")
                .document(myUid)
                .collection("statuses")
                .document(status.id)
                .set(payload)
                .await()
        }
    }

    suspend fun updateStatus(status: StatusEntity): Result<Unit> = runCatching {
        val myUid = authenticatedUid()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou modifye estati.")
        if (status.authorId != myUid || !isValidCloudId(status.id)) {
            return@runCatching
        }
        val safeContent = status.content.trim().take(2000)
        require(safeContent.isNotBlank()) { "Tèks estati a pa kapab vid." }
        val safeBadge = status.categoryBadge.trim().ifBlank { "Ide Itil" }.take(80)
        val safeAudience = status.privacyAudience.trim().ifBlank { "Tout kontak" }.take(60)
        val safeTitle = status.title.trim().take(200)
        val safeMediaUrl = status.mediaUrl?.take(1500)

        val updates = hashMapOf<String, Any?>(
            "title" to safeTitle,
            "content" to safeContent,
            "mediaUrl" to safeMediaUrl,
            "backgroundGradientIndex" to status.backgroundGradientIndex.coerceAtLeast(0),
            "categoryBadge" to safeBadge,
            "privacyAudience" to safeAudience,
            "fontStyleIndex" to status.fontStyleIndex.coerceAtLeast(0),
            "textAlignIndex" to status.textAlignIndex.coerceAtLeast(0),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        withTimeoutOrNull(4000L) {
            db.collection("users")
                .document(myUid)
                .collection("statuses")
                .document(status.id)
                .update(updates)
                .await()
        }
    }

    suspend fun deleteStatus(ownerUid: String, statusId: String): Result<Unit> = runCatching {
        val myUid = authenticatedUid()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou efase estati.")
        if (ownerUid != myUid || !isValidCloudId(statusId)) {
            return@runCatching
        }
        withTimeoutOrNull(4000L) {
            db.collection("users")
                .document(myUid)
                .collection("statuses")
                .document(statusId)
                .delete()
                .await()
        }
    }

    fun observeSharedStatuses(myUid: String): Flow<List<StatusEntity>> =
        observeSharedStatusesWithSyncState(myUid).map { it.statuses }

    fun observeSharedStatusesWithSyncState(myUid: String): Flow<SharedStatusesSyncBatch> = flow {
        if (myUid.isBlank() || authenticatedUid() != myUid) {
            emit(SharedStatusesSyncBatch(emptyList(), isAuthoritative = false))
            return@flow
        }
        val ownStatusesFlow = db.collection("users")
            .document(myUid)
            .collection("statuses")
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                SharedStatusesSyncBatch(
                    statuses = snapshot.documents.mapNotNull { parseStatusEntity(it) },
                    isAuthoritative = true
                )
            }
            .catch { error ->
                if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
                emit(SharedStatusesSyncBatch(emptyList(), isAuthoritative = false))
            }

        val publicStatusesFlow = db.collectionGroup("statuses")
            .whereIn("privacyAudience", listOf("Piblik", "Tout kontak", "Zanmi"))
            .snapshots(MetadataChanges.INCLUDE)
            .map { snapshot ->
                SharedStatusesSyncBatch(
                    statuses = snapshot.documents.mapNotNull { parseStatusEntity(it) },
                    isAuthoritative = true
                )
            }
            .catch { error ->
                if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
                emit(SharedStatusesSyncBatch(emptyList(), isAuthoritative = false))
            }

        emitAll(
            combine(ownStatusesFlow, publicStatusesFlow) { ownBatch, sharedBatch ->
                SharedStatusesSyncBatch(
                    statuses = (ownBatch.statuses + sharedBatch.statuses)
                        .distinctBy { it.id }
                        .sortedByDescending { it.timestamp },
                    isAuthoritative = ownBatch.isAuthoritative && sharedBatch.isAuthoritative
                )
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeSharedStatuses error", error)
        emit(SharedStatusesSyncBatch(emptyList(), isAuthoritative = false))
    }

    fun observeStatusReactions(ownerUid: String, statusId: String): Flow<List<StatusReactionEntity>> = flow {
        if (authenticatedUid() == null || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) {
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
        if (authenticatedUid() == null || !isValidCloudId(ownerUid) || !isValidCloudId(statusId)) {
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
        val myUid = authenticatedUid() ?: return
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
                        "reactorAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(currentUser.avatarUrl),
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
                    "latestReactorAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(latestReactorAvatarUrl),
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
                sendNotification(
                    recipientUid = ownerUid,
                    sender = currentUser,
                    title = "Reyaksyon sou Estati",
                    message = message,
                    type = "LIKE",
                    targetId = statusId,
                    thumbnailUrl = currentUser.avatarUrl.ifBlank { null }
                )
            }
        }
    }

    suspend fun incrementStatusViews(ownerUid: String, statusId: String, newViewsCount: Int) {
        val myUid = authenticatedUid() ?: return
        if (!isValidCloudId(ownerUid) || !isValidCloudId(statusId)) return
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
        val myUid = authenticatedUid() ?: return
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
                    "authorAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(author.avatarUrl),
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
                sendNotification(
                    recipientUid = ownerUid,
                    sender = author,
                    title = "Kòmantè sou Estati",
                    message = "$senderLabel kòmante sou estati w la: \"${comment.text.trim().take(40)}\"",
                    type = "COMMENT",
                    targetId = statusId,
                    thumbnailUrl = author.avatarUrl.ifBlank { null }
                )
            }
        }
    }

    // ─────────────────────────────────────────────────────────────────────────────
    // 3. REAL NOTIFICATIONS (/users/{uid}/notifications/{notificationId})
    // ─────────────────────────────────────────────────────────────────────────────

    fun observeMyNotifications(myUid: String): Flow<List<NotificationEntity>> =
        followAndNotificationHelper.observeMyNotifications(myUid)

    suspend fun sendNotification(
        recipientUid: String,
        sender: User,
        title: String,
        message: String,
        type: String,
        targetId: String,
        thumbnailUrl: String? = null
    ) = followAndNotificationHelper.sendNotification(recipientUid, sender, title, message, type, targetId, thumbnailUrl)

    suspend fun markNotificationRead(myUid: String, notificationId: String) =
        followAndNotificationHelper.markNotificationRead(myUid, notificationId)

    suspend fun markAllNotificationsRead(myUid: String, notificationIds: List<String>) =
        followAndNotificationHelper.markAllNotificationsRead(myUid, notificationIds)

    companion object {
        private const val TAG = "PlaspamRealSocial"
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_\\-]+$")

        private fun resolveFirestore(appContext: Context): FirebaseFirestore =
            kotlin.runCatching {
                val app = FirebaseApp.getApps(appContext).firstOrNull()
                    ?: FirebaseApp.initializeApp(appContext)
                    ?: FirebaseApp.getInstance()
                val dbId = kotlin.runCatching {
                    appContext.getString(R.string.firestore_database_id)
                }.getOrDefault("(default)")
                FirebaseFirestore.getInstance(app, dbId)
            }.getOrElse { FirebaseFirestore.getInstance() }
    }
}
