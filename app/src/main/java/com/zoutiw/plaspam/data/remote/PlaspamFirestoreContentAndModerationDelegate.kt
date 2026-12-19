package com.zoutiw.plaspam.data.remote

import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.data.model.UserReportReason
import com.zoutiw.plaspam.util.PlaspamImageModelResolver
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

internal class PlaspamFirestoreContentAndModerationDelegate(
    private val db: FirebaseFirestore,
    private val requireUserId: () -> String
) {
    private val auth: FirebaseAuth? get() = runCatching { Firebase.auth }.getOrNull()

    suspend fun createCloudPost(
        title: String,
        content: String,
        postType: String = "TEXT",
        mediaUrl: String = "",
        priceUsd: Double = 0.0
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val postId = "post_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("users").document(uid).collection("posts").document(postId)
        val payload = mapOf(
            "userId" to uid,
            "title" to title.take(200).ifBlank { "Plaspam Post" },
            "content" to content.take(4000).ifBlank { "Kontni Plaspam" },
            "mediaUrl" to mediaUrl.take(1500),
            "postType" to postType,
            "priceUsd" to priceUsd.coerceAtLeast(0.0),
            "likesCount" to 0L,
            "commentsCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            postId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun getUserPosts(): Result<List<CloudPostItem>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("posts")
        try {
            val snapshot = colRef.get().await()
            snapshot.toObjects(CloudPostItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }

    suspend fun getPostById(ownerUserId: String, postId: String): Result<CloudPostItem?> = runCatching {
        val docRef = db.collection("users").document(ownerUserId).collection("posts").document(postId)
        try {
            val snapshot = docRef.get().await()
            snapshot.toObject(CloudPostItem::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    fun observeUserPosts(userId: String? = auth?.currentUser?.uid): Flow<List<CloudPostItem>> = flow {
        val targetUid = userId ?: "unauthenticated_user"
        val colRef = db.collection("users").document(targetUid).collection("posts")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudPostItem::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun createCloudStatus(
        title: String,
        content: String,
        mediaType: String = "TEXT",
        categoryBadge: String = "Ide Itil"
    ): Result<String> = runCatching {
        val uid = requireUserId()
        val statusId = "stat_${UUID.randomUUID().toString().replace("-", "").take(16)}"
        val docRef = db.collection("users").document(uid).collection("statuses").document(statusId)
        val payload = mapOf(
            "userId" to uid,
            "title" to title.take(200),
            "content" to content.take(2000).ifBlank { "Estati Plaspam" },
            "mediaType" to mediaType,
            "categoryBadge" to categoryBadge.take(80).ifBlank { "Ide Itil" },
            "viewsCount" to 0L,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            statusId
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    fun observeUserStatuses(userId: String? = auth?.currentUser?.uid): Flow<List<CloudStatusItem>> = flow {
        val targetUid = userId ?: "unauthenticated_user"
        val colRef = db.collection("users").document(targetUid).collection("statuses")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudStatusItem::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun blockUser(
        blockedUid: String,
        blockedUsername: String,
        blockedDisplayName: String = "",
        blockedAvatarUrl: String = "",
        reason: String = "Bloke pa itilizatè"
    ): Result<CloudBlockedUser> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank()) throw IllegalArgumentException("ID itilizatè pou bloke a obligatwa.")
        if (cleanTargetUid == uid) throw IllegalArgumentException("Ou pa kapab bloke pwòp kont ou.")
        val cleanUsername = blockedUsername.trim().removePrefix("@").ifBlank { "itilizate" }.take(80)
        val cleanDisplayName = blockedDisplayName.trim().ifBlank { cleanUsername }.take(100)
        val cleanAvatar = PlaspamImageModelResolver.sanitizeCloudImageField(blockedAvatarUrl)
        val cleanReason = reason.trim().ifBlank { "Bloke pa itilizatè" }.take(300)

        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        val payload = mapOf(
            "blockerUid" to uid,
            "blockedUid" to cleanTargetUid,
            "blockedUsername" to cleanUsername,
            "blockedDisplayName" to cleanDisplayName,
            "blockedAvatarUrl" to cleanAvatar,
            "reason" to cleanReason,
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            val snap = docRef.get().await()
            snap.toObject(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CloudBlockedUser(
                    id = cleanTargetUid,
                    blockerUid = uid,
                    blockedUid = cleanTargetUid,
                    blockedUsername = cleanUsername,
                    blockedDisplayName = cleanDisplayName,
                    blockedAvatarUrl = cleanAvatar,
                    reason = cleanReason
                )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docRef.path)
            throw e
        }
    }

    suspend fun unblockUser(blockedUid: String): Result<Unit> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank()) throw IllegalArgumentException("ID itilizatè pou debloke a obligatwa.")
        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        try {
            docRef.delete().await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docRef.path)
            throw e
        }
    }

    suspend fun isUserBlocked(blockedUid: String): Result<Boolean> = runCatching {
        val uid = requireUserId()
        val cleanTargetUid = blockedUid.trim()
        if (cleanTargetUid.isBlank() || cleanTargetUid == uid) return@runCatching false
        val docRef = db.collection("users").document(uid).collection("blocked_users").document(cleanTargetUid)
        try {
            docRef.get().await().exists()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.GET, docRef.path)
            throw e
        }
    }

    suspend fun getBlockedUsers(): Result<List<CloudBlockedUser>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("users").document(uid).collection("blocked_users")
        try {
            val snap = colRef.get().await()
            snap.toObjects(CloudBlockedUser::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }

    fun observeBlockedUsers(userId: String? = auth?.currentUser?.uid): Flow<List<CloudBlockedUser>> = flow {
        val targetUid = userId ?: auth?.currentUser?.uid
        if (targetUid.isNullOrBlank()) {
            emit(emptyList())
            return@flow
        }
        val colRef = db.collection("users").document(targetUid).collection("blocked_users")
        emitAll(
            colRef.snapshots()
                .map { snapshot ->
                    snapshot.documents.mapNotNull { doc ->
                        runCatching {
                            doc.toObject(
                                CloudBlockedUser::class.java,
                                DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                            )
                        }.getOrNull()
                    }
                }
                .catch { error ->
                    if (error is Exception) {
                        handleFirestoreError(error, OperationType.LIST, colRef.path)
                    }
                    emit(emptyList())
                }
        )
    }

    suspend fun reportUser(
        reportedUid: String,
        reportedUsername: String,
        reportedDisplayName: String = "",
        reason: UserReportReason,
        details: String = "",
        alsoBlock: Boolean = false
    ): Result<CloudUserReport> = runCatching {
        val uid = requireUserId()
        val cleanReportedUid = reportedUid.trim()
        if (cleanReportedUid.isBlank()) throw IllegalArgumentException("ID itilizatè pou siyale a obligatwa.")
        if (cleanReportedUid == uid) throw IllegalArgumentException("Ou pa kapab siyale pwòp kont ou.")
        val cleanUsername = reportedUsername.trim().removePrefix("@").ifBlank { "itilizate" }.take(80)
        val cleanDisplayName = reportedDisplayName.trim().ifBlank { cleanUsername }.take(100)
        val cleanDetails = details.trim().take(1000)
        val reportId = "rep_${UUID.randomUUID().toString().replace("-", "").take(16)}"

        val docRef = db.collection("user_reports").document(reportId)
        val payload = mapOf(
            "reportId" to reportId,
            "reporterUid" to uid,
            "reportedUid" to cleanReportedUid,
            "reportedUsername" to cleanUsername,
            "reportedDisplayName" to cleanDisplayName,
            "reason" to reason.wireValue,
            "details" to cleanDetails,
            "alsoBlocked" to alsoBlock,
            "status" to "pending",
            "createdAt" to FieldValue.serverTimestamp(),
            "updatedAt" to FieldValue.serverTimestamp()
        )
        try {
            docRef.set(payload).await()
            if (alsoBlock) {
                blockUser(
                    blockedUid = cleanReportedUid,
                    blockedUsername = cleanUsername,
                    blockedDisplayName = cleanDisplayName,
                    reason = "Bloke pandan rapò: ${reason.title}"
                ).getOrThrow()
            }
            val snap = docRef.get().await()
            snap.toObject(CloudUserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                ?: CloudUserReport(
                    id = reportId,
                    reportId = reportId,
                    reporterUid = uid,
                    reportedUid = cleanReportedUid,
                    reportedUsername = cleanUsername,
                    reportedDisplayName = cleanDisplayName,
                    reason = reason.wireValue,
                    details = cleanDetails,
                    alsoBlocked = alsoBlock,
                    status = "pending"
                )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docRef.path)
            throw e
        }
    }

    suspend fun getMySubmittedReports(): Result<List<CloudUserReport>> = runCatching {
        val uid = requireUserId()
        val colRef = db.collection("user_reports")
        try {
            val snap = colRef.whereEqualTo("reporterUid", uid).get().await()
            snap.toObjects(CloudUserReport::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.LIST, colRef.path)
            throw e
        }
    }
}
