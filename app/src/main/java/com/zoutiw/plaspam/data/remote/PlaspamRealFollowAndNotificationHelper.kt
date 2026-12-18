package com.zoutiw.plaspam.data.remote

import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.data.local.FollowEdgeEntity
import com.zoutiw.plaspam.data.local.NotificationEntity
import com.zoutiw.plaspam.data.model.User
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

internal class PlaspamRealFollowAndNotificationHelper(
    private val dbProvider: () -> FirebaseFirestore,
    private val authenticatedUidProvider: () -> String?,
    private val isValidCloudId: (String) -> Boolean
) {
    private val db: FirebaseFirestore
        get() = dbProvider()

    fun observeMyFollowingEdges(myUid: String): Flow<List<FollowEdgeEntity>> = flow {
        if (myUid.isBlank() || authenticatedUidProvider() != myUid) {
            emit(emptyList())
            return@flow
        }
        val query = db.collection("follows").whereEqualTo("followerUid", myUid)
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val parsed = runCatching {
                        doc.toObject(CloudFollowEdgeDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull() ?: return@mapNotNull null
                    val target = parsed.targetUid.trim()
                    if (target.isBlank()) return@mapNotNull null
                    FollowEdgeEntity(
                        edgeId = "${myUid}--$target",
                        followerUid = myUid,
                        targetUid = target,
                        createdAt = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis()
                    )
                }
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeMyFollowingEdges stream error", error)
        emit(emptyList())
    }

    suspend fun toggleFollow(
        currentUser: User,
        targetUid: String,
        shouldFollow: Boolean
    ): Result<Boolean> = runCatching {
        val myUid = authenticatedUidProvider()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou swiv moun.")
        if (!isValidCloudId(targetUid) || targetUid == myUid) {
            return@runCatching shouldFollow
        }
        val followId = "${myUid}--${targetUid}"
        val followRef = db.collection("follows").document(followId)
        val targetProfileRef = db.collection("public_profiles").document(targetUid)
        val myProfileRef = db.collection("public_profiles").document(myUid)

        val existingFollow = runCatching { followRef.get().await() }.getOrNull()
        val targetProfileSnap = runCatching { targetProfileRef.get().await() }.getOrNull()
        val myProfileSnap = runCatching { myProfileRef.get().await() }.getOrNull()

        val batch = db.batch()
        if (shouldFollow) {
            if (existingFollow == null || !existingFollow.exists()) {
                batch.set(
                    followRef,
                    mapOf(
                        "followerUid" to myUid,
                        "targetUid" to targetUid,
                        "followerName" to currentUser.name.trim().ifBlank { currentUser.username }.take(80),
                        "followerUsername" to currentUser.username.removePrefix("@").trim().take(50),
                        "followerAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(currentUser.avatarUrl),
                        "createdAt" to FieldValue.serverTimestamp()
                    )
                )
                if (targetProfileSnap != null && targetProfileSnap.exists()) {
                    val prevFollowers = (targetProfileSnap.getLong("followersCount") ?: 0L).coerceAtLeast(0L)
                    batch.update(
                        targetProfileRef,
                        mapOf(
                            "followersCount" to (prevFollowers + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (myProfileSnap != null && myProfileSnap.exists()) {
                    val prevFollowing = (myProfileSnap.getLong("followingCount") ?: 0L).coerceAtLeast(0L)
                    batch.update(
                        myProfileRef,
                        mapOf(
                            "followingCount" to (prevFollowing + 1L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
        } else {
            if (existingFollow != null && existingFollow.exists()) {
                batch.delete(followRef)
                if (targetProfileSnap != null && targetProfileSnap.exists()) {
                    val prevFollowers = (targetProfileSnap.getLong("followersCount") ?: 0L).coerceAtLeast(0L)
                    batch.update(
                        targetProfileRef,
                        mapOf(
                            "followersCount" to (prevFollowers - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
                if (myProfileSnap != null && myProfileSnap.exists()) {
                    val prevFollowing = (myProfileSnap.getLong("followingCount") ?: 0L).coerceAtLeast(0L)
                    batch.update(
                        myProfileRef,
                        mapOf(
                            "followingCount" to (prevFollowing - 1L).coerceAtLeast(0L),
                            "updatedAt" to FieldValue.serverTimestamp()
                        )
                    )
                }
            }
        }

        withTimeoutOrNull(3000L) { batch.commit().await() }

        if (shouldFollow) {
            val senderLabel = currentUser.name.ifBlank { "@${currentUser.username}" }
            sendNotification(
                recipientUid = targetUid,
                sender = currentUser,
                title = "Nouvo Abòne",
                message = "$senderLabel kòmanse swiv ou sou Plaspam.",
                type = "FOLLOW",
                targetId = myUid,
                thumbnailUrl = currentUser.avatarUrl.ifBlank { null }
            )
        }
        shouldFollow
    }

    fun observeMyNotifications(myUid: String): Flow<List<NotificationEntity>> = flow {
        if (myUid.isBlank() || authenticatedUidProvider() != myUid) {
            emit(emptyList())
            return@flow
        }
        val query = db.collection("users")
            .document(myUid)
            .collection("notifications")
            .orderBy("createdAt", Query.Direction.DESCENDING)
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                snapshot.documents.mapNotNull { doc ->
                    val parsed = runCatching {
                        doc.toObject(CloudNotificationDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull() ?: return@mapNotNull null
                    val nid = doc.id.ifBlank { parsed.notificationId }
                    if (nid.isBlank() || parsed.title.isBlank()) return@mapNotNull null
                    NotificationEntity(
                        id = nid,
                        recipientId = parsed.recipientId.ifBlank { myUid },
                        senderId = parsed.senderId,
                        senderName = parsed.senderName,
                        senderAvatarUrl = parsed.senderAvatarUrl,
                        title = parsed.title,
                        message = parsed.message,
                        type = parsed.type,
                        targetId = parsed.targetId,
                        thumbnailUrl = parsed.thumbnailUrl,
                        timestamp = parsed.createdAt?.toDate()?.time ?: System.currentTimeMillis(),
                        isRead = parsed.isRead
                    )
                }
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeMyNotifications error", error)
        emit(emptyList())
    }

    suspend fun sendNotification(
        recipientUid: String,
        sender: User,
        title: String,
        message: String,
        type: String,
        targetId: String,
        thumbnailUrl: String? = null
    ) {
        val myUid = authenticatedUidProvider() ?: return
        if (!isValidCloudId(recipientUid) || sender.id != myUid) return
        val notifId = "notif_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val payload = hashMapOf<String, Any?>(
            "notificationId" to notifId,
            "recipientId" to recipientUid,
            "senderId" to myUid,
            "senderName" to sender.name.trim().ifBlank { sender.username }.take(80),
            "senderAvatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(sender.avatarUrl),
            "title" to title.trim().ifBlank { "Plaspam" }.take(120),
            "message" to message.trim().ifBlank { "Nouvo aktivite sou Plaspam." }.take(500),
            "type" to type,
            "targetId" to targetId.trim().take(128),
            "thumbnailUrl" to thumbnailUrl?.let {
                com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(it).ifBlank { null }
            },
            "isRead" to false,
            "createdAt" to FieldValue.serverTimestamp()
        )
        runCatching {
            withTimeoutOrNull(2500L) {
                db.collection("users")
                    .document(recipientUid)
                    .collection("notifications")
                    .document(notifId)
                    .set(payload)
                    .await()
            }
        }
    }

    suspend fun markNotificationRead(myUid: String, notificationId: String) {
        val authUid = authenticatedUidProvider() ?: return
        val resolvedUid = myUid.takeIf { it == authUid } ?: authUid
        if (!isValidCloudId(notificationId)) return
        runCatching {
            db.collection("users")
                .document(resolvedUid)
                .collection("notifications")
                .document(notificationId)
                .update("isRead", true)
                .await()
        }.onFailure { err ->
            Log.w(TAG, "markNotificationRead failed for $notificationId", err)
        }
    }

    suspend fun markAllNotificationsRead(myUid: String, notificationIds: List<String>) {
        val authUid = authenticatedUidProvider() ?: return
        val resolvedUid = myUid.takeIf { it == authUid } ?: authUid
        val validIds = notificationIds.filter { isValidCloudId(it) }.distinct()
        if (validIds.isEmpty()) return
        validIds.chunked(400).forEach { chunk ->
            runCatching {
                val batch = db.batch()
                val colRef = db.collection("users").document(resolvedUid).collection("notifications")
                chunk.forEach { nid ->
                    batch.update(colRef.document(nid), "isRead", true)
                }
                batch.commit().await()
            }.onFailure { err ->
                Log.w(TAG, "markAllNotificationsRead batch failed", err)
            }
        }
    }

    companion object {
        private const val TAG = "PlaspamRealSocial"
    }
}
