package com.zoutiw.plaspam.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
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

    private val auth: FirebaseAuth? get() = runCatching { Firebase.auth }.getOrNull()

    private val followAndNotificationHelper = PlaspamRealFollowAndNotificationHelper(
        dbProvider = { db },
        authenticatedUidProvider = ::authenticatedUid,
        isValidCloudId = ::isValidCloudId
    )

    private val engagementHelper = PlaspamRealStatusEngagementHelper(
        dbProvider = { db },
        authenticatedUidProvider = ::authenticatedUid,
        isValidCloudId = ::isValidCloudId,
        sendNotificationAction = ::sendNotification
    )

    fun authenticatedUid(): String? = runCatching { auth?.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }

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

    fun observeStatusReactions(ownerUid: String, statusId: String): Flow<List<StatusReactionEntity>> =
        engagementHelper.observeStatusReactions(ownerUid, statusId)

    fun observeStatusComments(ownerUid: String, statusId: String): Flow<List<StatusCommentEntity>> =
        engagementHelper.observeStatusComments(ownerUid, statusId)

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
    ) = engagementHelper.syncStatusReactionAndAggregate(
        ownerUid, statusId, currentUser, myReaction, totalLikes, totalReactions,
        latestReactorName, latestReactorAvatarUrl, latestReactionId, latestReactorUid
    )

    suspend fun incrementStatusViews(ownerUid: String, statusId: String, newViewsCount: Int) =
        engagementHelper.incrementStatusViews(ownerUid, statusId, newViewsCount)

    suspend fun addStatusComment(
        ownerUid: String,
        statusId: String,
        comment: StatusCommentEntity,
        author: User,
        totalCommentsCount: Int
    ) = engagementHelper.addStatusComment(ownerUid, statusId, comment, author, totalCommentsCount)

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
