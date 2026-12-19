package com.zoutiw.plaspam.data.remote

import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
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

internal class PlaspamRealMessagingProfileHelper(
    private val dbProvider: () -> FirebaseFirestore,
    private val authenticatedUidProvider: () -> String?
) {
    private val db: FirebaseFirestore get() = dbProvider()

    suspend fun syncPublicProfile(
        user: User,
        isOnline: Boolean = true,
        showActivityStatus: Boolean = true,
        showLastSeen: Boolean = true
    ): Result<Unit> = runCatching {
        val myUid = authenticatedUidProvider()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou senkronize pwofil piblik li.")
        if (user.id != myUid) return@runCatching
        val cleanUsername = user.username.trim().removePrefix("@").ifBlank { "user_${myUid.take(6)}" }.take(50)
        val effectiveOnline = isOnline && showActivityStatus
        val effectiveLastActive = if (showLastSeen || effectiveOnline) System.currentTimeMillis() else 0L
        val payload = mapOf(
            "uid" to myUid,
            "username" to cleanUsername,
            "normalizedUsername" to cleanUsername.lowercase().take(50),
            "displayName" to user.name.trim().ifBlank { cleanUsername }.take(80),
            "avatarUrl" to PlaspamImageModelResolver.sanitizeCloudImageField(user.avatarUrl),
            "coverUrl" to PlaspamImageModelResolver.sanitizeCloudImageField(user.coverUrl),
            "bio" to user.bio.trim().take(500),
            "isVerified" to user.isVerified,
            "followersCount" to user.followersCount.coerceAtLeast(0).toLong(),
            "followingCount" to user.followingCount.coerceAtLeast(0).toLong(),
            "isOnline" to effectiveOnline,
            "lastActiveAt" to effectiveLastActive,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        withTimeoutOrNull(3000L) {
            db.collection("public_profiles").document(myUid).set(payload).await()
        }
    }

    suspend fun updatePresence(
        isOnline: Boolean,
        showActivityStatus: Boolean = true,
        showLastSeen: Boolean = true
    ) {
        val myUid = authenticatedUidProvider() ?: return
        val effectiveOnline = isOnline && showActivityStatus
        val lastActiveAt = if (showLastSeen || effectiveOnline) System.currentTimeMillis() else 0L
        val profileRef = db.collection("public_profiles").document(myUid)
        runCatching {
            val snap = profileRef.get().await()
            if (snap.exists()) {
                profileRef.update(
                    mapOf(
                        "isOnline" to effectiveOnline,
                        "lastActiveAt" to lastActiveAt,
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                ).await()
            }
        }
    }

    suspend fun fetchPublicProfile(uid: String): CloudPublicProfile? {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank() || authenticatedUidProvider() == null) return null
        return runCatching {
            val snap = db.collection("public_profiles").document(cleanUid).get().await()
            if (!snap.exists()) null else snap.toObject(CloudPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrNull()
    }

    fun observePublicProfile(uid: String): Flow<CloudPublicProfile?> = flow {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank() || authenticatedUidProvider() == null) {
            emit(null)
            return@flow
        }
        val ref = db.collection("public_profiles").document(cleanUid)
        emitAll(
            ref.snapshots(MetadataChanges.INCLUDE).map { snap ->
                if (!snap.exists()) null
                else runCatching {
                    snap.toObject(CloudPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                }.getOrNull()
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        emit(null)
    }

    suspend fun resolveUserByUsername(rawUsername: String): User? {
        if (authenticatedUidProvider() == null) return null
        val normalized = rawUsername.trim().removePrefix("@").lowercase()
        if (normalized.length < 2) return null
        return runCatching {
            val unameSnap = db.collection("usernames").document(normalized).get().await()
            if (!unameSnap.exists()) return@runCatching null
            val targetUid = unameSnap.getString("uid").orEmpty().trim()
            if (targetUid.isBlank()) return@runCatching null
            val publicProfile = fetchPublicProfile(targetUid)
            if (publicProfile != null) {
                publicProfile.toUser()
            } else {
                User(
                    id = targetUid,
                    username = unameSnap.getString("username").orEmpty().ifBlank { normalized },
                    name = unameSnap.getString("displayName").orEmpty().ifBlank { normalized },
                    avatarUrl = unameSnap.getString("profilePhoto").orEmpty(),
                    bio = "",
                    isVerified = unameSnap.getBoolean("isVerified") ?: false,
                    coverUrl = ""
                )
            }
        }.getOrNull()
    }
}
