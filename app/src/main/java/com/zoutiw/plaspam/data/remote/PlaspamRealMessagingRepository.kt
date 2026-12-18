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
import com.zoutiw.plaspam.data.model.MessagePreviewType
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.util.ChatMessagePreviewFormatter
import java.util.UUID
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Real-time Cloud Firestore repository for:
 * 1. Public profile sync (`/public_profiles/{uid}`)
 * 2. Real 1-to-1 user messaging (`/conversations/{dmId}` + `/messages/{messageId}`)
 * 3. Optional personalized auto-reply settings (`/users/{uid}/messaging_settings/auto_reply`)
 */
class PlaspamRealMessagingRepository(
    private val context: Context,
    private val dbOverride: FirebaseFirestore? = null
) {

    constructor(context: Context) : this(
        context = context.applicationContext,
        dbOverride = null
    )

    private val db: FirebaseFirestore
        get() = dbOverride ?: FirebaseFirestore.getInstance()

    private val auth get() = Firebase.auth

    private val prefsAndAutoReplyHelper = PlaspamRealMessagingPrefsAndAutoReplyHelper(
        context = context.applicationContext,
        dbProvider = { db },
        authenticatedUidProvider = ::authenticatedUid,
        validIdRegex = VALID_ID_REGEX,
        sendRealMessageAction = ::sendRealMessage
    )

    fun authenticatedUid(): String? = runCatching { auth.currentUser?.uid }.getOrNull()?.takeIf { it.isNotBlank() }

    fun deterministicDmConversationId(uidA: String, uidB: String): String {
        val cleanA = uidA.trim().replace("--", "_")
        val cleanB = uidB.trim().replace("--", "_")
        val sorted = listOf(cleanA, cleanB).sorted()
        return "dm--${sorted[0]}--${sorted[1]}"
    }

    fun isDeterministicDmId(conversationId: String): Boolean {
        return conversationId.startsWith("dm--") && conversationId.split("--").size == 3
    }

    fun extractPartnerUidFromDmId(conversationId: String, myUid: String): String? {
        if (!isDeterministicDmId(conversationId)) return null
        val parts = conversationId.split("--")
        val a = parts.getOrNull(1).orEmpty()
        val b = parts.getOrNull(2).orEmpty()
        return when {
            a == myUid && b.isNotBlank() && b != myUid -> b
            b == myUid && a.isNotBlank() && a != myUid -> a
            else -> null
        }
    }

    suspend fun syncPublicProfile(
        user: User,
        isOnline: Boolean = true,
        showActivityStatus: Boolean = true,
        showLastSeen: Boolean = true
    ): Result<Unit> = runCatching {
        val myUid = authenticatedUid()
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
            "avatarUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(user.avatarUrl),
            "coverUrl" to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(user.coverUrl),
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
        val myUid = authenticatedUid() ?: return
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
        if (cleanUid.isBlank() || authenticatedUid() == null) return null
        return runCatching {
            val snap = db.collection("public_profiles").document(cleanUid).get().await()
            if (!snap.exists()) null else snap.toObject(CloudPublicProfile::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
        }.getOrNull()
    }

    fun observePublicProfile(uid: String): Flow<CloudPublicProfile?> = flow {
        val cleanUid = uid.trim()
        if (cleanUid.isBlank() || authenticatedUid() == null) {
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
        if (authenticatedUid() == null) return null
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

    fun observeMyConversations(myUid: String): Flow<List<CloudConversationDoc>> =
        observeMyConversationsWithMeta(myUid).map { it.conversations }

    fun observeMyConversationsWithMeta(myUid: String): Flow<CloudConversationsSnapshot> = flow {
        if (myUid.isBlank() || authenticatedUid() != myUid) {
            emit(CloudConversationsSnapshot(emptyList(), isFromCache = true))
            return@flow
        }
        val query = db.collection("conversations")
            .whereArrayContains("participantIds", myUid)
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    runCatching { parseConversationDoc(doc) }.getOrNull()
                }.sortedByDescending { it.lastMessageAt?.toDate()?.time ?: it.updatedAt?.toDate()?.time ?: 0L }
                CloudConversationsSnapshot(
                    conversations = list,
                    isFromCache = snapshot.metadata.isFromCache
                )
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeMyConversationsWithMeta stream error", error)
        emit(CloudConversationsSnapshot(emptyList(), isFromCache = true))
    }

    fun observeMessages(conversationId: String): Flow<List<CloudMessageDoc>> =
        observeMessagesWithMeta(conversationId).map { it.messages }

    fun observeMessagesWithMeta(conversationId: String): Flow<CloudMessagesSnapshot> = flow {
        if (conversationId.isBlank() || authenticatedUid() == null) {
            emit(CloudMessagesSnapshot(emptyList(), isFromCache = true))
            return@flow
        }
        val query = db.collection("conversations")
            .document(conversationId)
            .collection("messages")
            .orderBy("createdAt", Query.Direction.ASCENDING)
        emitAll(
            query.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                val list = snapshot.documents.mapNotNull { doc ->
                    runCatching { parseMessageDoc(doc) }.getOrNull()
                }
                CloudMessagesSnapshot(
                    messages = list,
                    isFromCache = snapshot.metadata.isFromCache
                )
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeMessagesWithMeta stream error for $conversationId", error)
        emit(CloudMessagesSnapshot(emptyList(), isFromCache = true))
    }

    suspend fun sendRealMessage(
        conversationId: String,
        sender: User,
        recipient: User,
        text: String,
        mediaUrl: String? = null,
        mediaType: String? = null,
        isAutoReply: Boolean = false
    ): Result<String> = runCatching {
        val myUid = authenticatedUid()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou voye mesaj reyèl.")
        val recipientUid = recipient.id.trim()
        require(recipientUid.isNotBlank() && recipientUid != myUid) {
            "Destinataire mesaj la pa valab."
        }
        val targetConvId = if (isDeterministicDmId(conversationId)) {
            conversationId
        } else {
            deterministicDmConversationId(myUid, recipientUid)
        }
        val msgId = "msg_${UUID.randomUUID().toString().replace("-", "").take(20)}"
        val wireMediaType = mapMediaTypeToWire(mediaType)
        val cleanText = text.trim().take(4000)
        val cleanMediaUrl = mediaUrl.orEmpty().trim().take(1500)
        val nowMs = System.currentTimeMillis()

        val convRef = db.collection("conversations").document(targetConvId)
        val msgRef = convRef.collection("messages").document(msgId)

        val existingConv = runCatching { convRef.get().await() }.getOrNull()
        val participantsSorted = listOf(myUid, recipientUid).sorted()

        val namesMap = linkedMapOf(
            myUid to sender.name.ifBlank { sender.username }.take(80),
            recipientUid to recipient.name.ifBlank { recipient.username }.take(80)
        )
        val usernamesMap = linkedMapOf(
            myUid to sender.username.removePrefix("@").take(50),
            recipientUid to recipient.username.removePrefix("@").take(50)
        )
        val avatarsMap = linkedMapOf(
            myUid to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(sender.avatarUrl),
            recipientUid to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(recipient.avatarUrl)
        )
        val coversMap = linkedMapOf(
            myUid to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(sender.coverUrl),
            recipientUid to com.zoutiw.plaspam.util.PlaspamImageModelResolver.sanitizeCloudImageField(recipient.coverUrl)
        )

        val existingDelivered = extractLongMap(existingConv, "deliveredTimestamps")
        existingDelivered[myUid] = nowMs

        val existingRead = extractLongMap(existingConv, "readTimestamps")
        existingRead[myUid] = nowMs

        val previewText = ChatMessagePreviewFormatter.formatConversationLastMessagePreview(
            rawText = cleanText,
            mediaType = wireMediaType
        ).take(4000)

        val batch = db.batch()
        if (existingConv != null && existingConv.exists()) {
            batch.update(
                convRef,
                mapOf(
                    "participantNames" to namesMap,
                    "participantUsernames" to usernamesMap,
                    "participantAvatars" to avatarsMap,
                    "participantCovers" to coversMap,
                    "lastMessage" to previewText,
                    "lastSenderId" to myUid,
                    "lastMessageType" to wireMediaType,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "deliveredTimestamps" to existingDelivered,
                    "readTimestamps" to existingRead,
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        } else {
            batch.set(
                convRef,
                mapOf(
                    "conversationId" to targetConvId,
                    "participantIds" to participantsSorted,
                    "participantNames" to namesMap,
                    "participantUsernames" to usernamesMap,
                    "participantAvatars" to avatarsMap,
                    "participantCovers" to coversMap,
                    "lastMessage" to previewText,
                    "lastSenderId" to myUid,
                    "lastMessageType" to wireMediaType,
                    "lastMessageAt" to FieldValue.serverTimestamp(),
                    "deliveredTimestamps" to existingDelivered,
                    "readTimestamps" to existingRead,
                    "createdAt" to FieldValue.serverTimestamp(),
                    "updatedAt" to FieldValue.serverTimestamp()
                )
            )
        }
        batch.commit().await()
        targetConvId
    }

    fun observePersonalAutoReplyConfig(myUid: String): Flow<PersonalAutoReplyConfig> =
        prefsAndAutoReplyHelper.observePersonalAutoReplyConfig(myUid)

    suspend fun savePersonalAutoReplyConfig(enabled: Boolean, message: String): Result<PersonalAutoReplyConfig> =
        prefsAndAutoReplyHelper.savePersonalAutoReplyConfig(enabled, message)

    fun observeConversationPrefs(myUid: String): Flow<Map<String, CloudConversationPrefDoc>> =
        prefsAndAutoReplyHelper.observeConversationPrefs(myUid)

    suspend fun upsertConversationPref(
        conversationId: String,
        pinned: Boolean,
        pinnedAtMs: Long,
        archived: Boolean,
        archivedAtMs: Long,
        muted: Boolean,
        clearedBeforeMs: Long,
        hiddenFromList: Boolean
    ): Result<Unit> = prefsAndAutoReplyHelper.upsertConversationPref(
        conversationId, pinned, pinnedAtMs, archived, archivedAtMs, muted, clearedBeforeMs, hiddenFromList
    )

    suspend fun deleteConversationPref(conversationId: String): Result<Unit> =
        prefsAndAutoReplyHelper.deleteConversationPref(conversationId)

    suspend fun deleteAndResetConversationForEveryone(conversationId: String): Result<Unit> =
        prefsAndAutoReplyHelper.deleteAndResetConversationForEveryone(conversationId)

    suspend fun maybeDispatchPersonalAutoReply(
        conversation: CloudConversationDoc,
        latestIncomingMessage: CloudMessageDoc,
        currentUser: User,
        config: PersonalAutoReplyConfig
    ): Boolean = prefsAndAutoReplyHelper.maybeDispatchPersonalAutoReply(
        conversation, latestIncomingMessage, currentUser, config
    )

    fun recordManualReplyTimestamp(conversationId: String, timestampMs: Long = System.currentTimeMillis()) =
        prefsAndAutoReplyHelper.recordManualReplyTimestamp(conversationId, timestampMs)

    suspend fun setTypingTimestamp(conversationId: String, requestedUid: String, isTyping: Boolean) {
        setTypingTimestamp(conversationId, isTyping)
    }

    suspend fun setTypingTimestamp(conversationId: String, isTyping: Boolean) {
        val myUid = authenticatedUid() ?: return
        val cleanConvId = conversationId.trim()
        if (cleanConvId.isBlank()) return
        val ref = db.collection("conversations").document(cleanConvId)
        val ts = if (isTyping) System.currentTimeMillis() else 0L
        runCatching {
            ref.update("typingTimestamps.$myUid", ts).await()
        }
    }

    suspend fun markConversationRead(conversationId: String, requestedUid: String = "") {
        val myUid = authenticatedUid() ?: return
        val cleanConvId = conversationId.trim()
        if (cleanConvId.isBlank()) return
        val ref = db.collection("conversations").document(cleanConvId)
        val now = System.currentTimeMillis()
        runCatching {
            ref.update(
                mapOf(
                    "readTimestamps.$myUid" to now,
                    "deliveredTimestamps.$myUid" to now
                )
            ).await()
        }
    }

    suspend fun markConversationDelivered(conversationId: String, requestedUid: String = "") {
        val myUid = authenticatedUid() ?: return
        val cleanConvId = conversationId.trim()
        if (cleanConvId.isBlank()) return
        val ref = db.collection("conversations").document(cleanConvId)
        val now = System.currentTimeMillis()
        runCatching {
            ref.update("deliveredTimestamps.$myUid", now).await()
        }
    }

    companion object {
        private const val TAG = "PlaspamRealMessagingRepository"
        private val VALID_ID_REGEX = Regex("^[a-zA-Z0-9_-]{1,128}$")

        private fun mapMediaTypeToWire(mediaType: String?): String {
            return when (mediaType?.lowercase()) {
                "image", "photo" -> "image"
                "video" -> "video"
                "audio", "voice" -> "audio"
                "document" -> "document"
                "location" -> "location"
                "contact" -> "contact"
                else -> "text"
            }
        }

        fun previewTypeFromWire(wireType: String?): MessagePreviewType {
            return when (wireType?.lowercase()) {
                "image", "photo" -> MessagePreviewType.PHOTO
                "video" -> MessagePreviewType.VIDEO
                "audio", "voice" -> MessagePreviewType.VOICE
                "document" -> MessagePreviewType.DOCUMENT
                "location" -> MessagePreviewType.LOCATION
                "contact" -> MessagePreviewType.CONTACT
                else -> MessagePreviewType.TEXT
            }
        }

        fun roomMediaTypeFromWire(wireType: String?): String {
            return wireType?.lowercase() ?: "text"
        }

        private fun extractLongMap(snap: DocumentSnapshot?, key: String): MutableMap<String, Long> {
            val raw = snap?.get(key) as? Map<*, *> ?: return mutableMapOf()
            val result = mutableMapOf<String, Long>()
            for ((k, v) in raw) {
                if (k is String) {
                    when (v) {
                        is Number -> result[k] = v.toLong()
                        is String -> v.toLongOrNull()?.let { result[k] = it }
                    }
                }
            }
            return result
        }
    }
}

