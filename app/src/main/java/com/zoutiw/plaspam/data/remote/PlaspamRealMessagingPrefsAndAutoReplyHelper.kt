package com.zoutiw.plaspam.data.remote

import android.content.Context
import android.util.Log
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.snapshots
import com.zoutiw.plaspam.data.model.PersonalAutoReplyConfig
import com.zoutiw.plaspam.data.model.User
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull

internal class PlaspamRealMessagingPrefsAndAutoReplyHelper(
    private val context: Context,
    private val dbProvider: () -> FirebaseFirestore,
    private val authenticatedUidProvider: () -> String?,
    private val validIdRegex: Regex,
    private val sendRealMessageAction: suspend (
        conversationId: String,
        sender: User,
        recipient: User,
        text: String,
        mediaUrl: String?,
        mediaType: String?,
        isAutoReply: Boolean
    ) -> Result<String>
) {
    private val db: FirebaseFirestore
        get() = dbProvider()

    private val autoReplyGuardPrefs by lazy {
        context.getSharedPreferences("plaspam_auto_reply_guard_v1", Context.MODE_PRIVATE)
    }

    fun observeConversationPrefs(myUid: String): Flow<Map<String, CloudConversationPrefDoc>> = flow {
        if (myUid.isBlank() || authenticatedUidProvider() != myUid) {
            emit(emptyMap())
            return@flow
        }
        val colRef = db.collection("users")
            .document(myUid)
            .collection("conversation_prefs")
        emitAll(
            colRef.snapshots(MetadataChanges.INCLUDE).map { snapshot ->
                val map = LinkedHashMap<String, CloudConversationPrefDoc>(snapshot.documents.size)
                snapshot.documents.forEach { doc ->
                    val parsed = runCatching { parseConversationPrefDoc(doc) }.getOrNull()
                    if (parsed != null && parsed.conversationId.isNotBlank()) {
                        map[parsed.conversationId] = parsed
                    }
                }
                map
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        Log.w(TAG, "observeConversationPrefs stream error", error)
        emit(emptyMap())
    }

    suspend fun upsertConversationPref(
        conversationId: String,
        pinned: Boolean,
        pinnedAtMs: Long,
        archived: Boolean,
        archivedAtMs: Long,
        muted: Boolean,
        clearedBeforeMs: Long,
        hiddenFromList: Boolean
    ): Result<Unit> {
        return try {
            val myUid = authenticatedUidProvider()
                ?: return Result.failure(IllegalStateException("Itilizatè a dwe konekte."))
            val cleanConvId = conversationId.trim()
            if (cleanConvId.isBlank() || cleanConvId.length > 128 || !validIdRegex.matches(cleanConvId)) {
                return Result.failure(IllegalArgumentException("ID konvèsasyon pa valab."))
            }
            val payload = mapOf(
                "ownerUid" to myUid,
                "conversationId" to cleanConvId,
                "pinned" to pinned,
                "pinnedAtMs" to pinnedAtMs.coerceAtLeast(0L),
                "archived" to archived,
                "archivedAtMs" to archivedAtMs.coerceAtLeast(0L),
                "muted" to muted,
                "clearedBeforeMs" to clearedBeforeMs.coerceAtLeast(0L),
                "hiddenFromList" to hiddenFromList,
                "updatedAt" to FieldValue.serverTimestamp()
            )
            val docRef = db.collection("users")
                .document(myUid)
                .collection("conversation_prefs")
                .document(cleanConvId)
            val task = docRef.set(payload)
            withTimeoutOrNull(3000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "upsertConversationPref failed for $conversationId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteConversationPref(conversationId: String): Result<Unit> {
        return try {
            val myUid = authenticatedUidProvider()
                ?: return Result.failure(IllegalStateException("Itilizatè a dwe konekte."))
            val cleanConvId = conversationId.trim()
            if (cleanConvId.isBlank() || cleanConvId.length > 128 || !validIdRegex.matches(cleanConvId)) {
                return Result.success(Unit)
            }
            val task = db.collection("users")
                .document(myUid)
                .collection("conversation_prefs")
                .document(cleanConvId)
                .delete()
            withTimeoutOrNull(3000L) { task.await() }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "deleteConversationPref failed for $conversationId", e)
            Result.failure(e)
        }
    }

    suspend fun deleteAndResetConversationForEveryone(conversationId: String): Result<Unit> {
        return try {
            val myUid = authenticatedUidProvider()
                ?: return Result.failure(IllegalStateException("Itilizatè a dwe konekte pou reset konvèsasyon an."))
            val cleanConvId = conversationId.trim()
            if (cleanConvId.isBlank() || cleanConvId.length > 128 || !validIdRegex.matches(cleanConvId)) {
                return Result.success(Unit)
            }
            val convRef = db.collection("conversations").document(cleanConvId)
            val messagesCol = convRef.collection("messages")

            while (true) {
                val snap = withTimeoutOrNull(5000L) {
                    messagesCol.limit(400).get().await()
                } ?: break
                if (snap.isEmpty) break
                val batch = db.batch()
                snap.documents.forEach { msgDoc ->
                    batch.delete(msgDoc.reference)
                }
                withTimeoutOrNull(5000L) { batch.commit().await() }
                if (snap.size() < 400) break
            }

            val convSnap = withTimeoutOrNull(4000L) { convRef.get().await() }
            if (convSnap != null && convSnap.exists()) {
                withTimeoutOrNull(4000L) { convRef.delete().await() }
            }

            runCatching {
                db.collection("users")
                    .document(myUid)
                    .collection("conversation_prefs")
                    .document(cleanConvId)
                    .delete()
                    .await()
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "deleteAndResetConversationForEveryone failed for $conversationId", e)
            Result.failure(e)
        }
    }

    fun observePersonalAutoReplyConfig(myUid: String): Flow<PersonalAutoReplyConfig> = flow {
        if (myUid.isBlank() || authenticatedUidProvider() != myUid) {
            emit(PersonalAutoReplyConfig())
            return@flow
        }
        val docRef = db.collection("users")
            .document(myUid)
            .collection("messaging_settings")
            .document("auto_reply")
        emitAll(
            docRef.snapshots(MetadataChanges.INCLUDE).map { snap ->
                if (!snap.exists()) {
                    PersonalAutoReplyConfig(enabled = false, message = "", updatedAtMs = 0L)
                } else {
                    val parsed = runCatching {
                        snap.toObject(CloudAutoReplyConfigDoc::class.java, DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                    }.getOrNull()
                    PersonalAutoReplyConfig(
                        enabled = parsed?.enabled ?: false,
                        message = parsed?.message.orEmpty(),
                        updatedAtMs = parsed?.updatedAt?.toDate()?.time ?: 0L
                    )
                }
            }
        )
    }.catch { error ->
        if (error is CancellationException && error.cause !is FirebaseFirestoreException) throw error
        emit(PersonalAutoReplyConfig())
    }

    suspend fun savePersonalAutoReplyConfig(
        enabled: Boolean,
        message: String
    ): Result<PersonalAutoReplyConfig> = runCatching {
        val myUid = authenticatedUidProvider()
            ?: throw IllegalStateException("Itilizatè a dwe konekte pou sove paramèt repons otomatik li.")
        val cleanMessage = message.trim().take(300)
        val nowMs = System.currentTimeMillis()
        val docRef = db.collection("users")
            .document(myUid)
            .collection("messaging_settings")
            .document("auto_reply")
        val payload = mapOf(
            "ownerUid" to myUid,
            "enabled" to enabled,
            "message" to cleanMessage,
            "updatedAt" to FieldValue.serverTimestamp()
        )
        val task = docRef.set(payload)
        withTimeoutOrNull(2500L) { task.await() }
        PersonalAutoReplyConfig(
            enabled = enabled,
            message = cleanMessage,
            updatedAtMs = nowMs
        )
    }

    suspend fun maybeDispatchPersonalAutoReply(
        conversation: CloudConversationDoc,
        latestIncomingMessage: CloudMessageDoc,
        currentUser: User,
        config: PersonalAutoReplyConfig
    ): Boolean {
        val myUid = authenticatedUidProvider() ?: return false
        if (currentUser.id != myUid) return false
        if (!config.enabled || config.message.trim().isBlank()) return false
        if (latestIncomingMessage.senderId.isBlank() || latestIncomingMessage.senderId == myUid) return false
        if (latestIncomingMessage.isAutoReply) return false

        val incomingMsgId = latestIncomingMessage.messageId.ifBlank { latestIncomingMessage.id }
        val convId = conversation.conversationId.ifBlank { conversation.id }
        if (incomingMsgId.isBlank() || convId.isBlank()) return false

        val incomingTsMs = latestIncomingMessage.createdAt?.toDate()?.time ?: System.currentTimeMillis()
        if (config.updatedAtMs > 0L && incomingTsMs + 10_000L < config.updatedAtMs) {
            return false
        }

        val lastRepliedIncomingId = autoReplyGuardPrefs.getString("last_msg_$convId", null)
        if (lastRepliedIncomingId == incomingMsgId) return false

        val lastAutoReplyAtMs = autoReplyGuardPrefs.getLong("last_auto_at_$convId", 0L)
        val lastManualReplyAtMs = autoReplyGuardPrefs.getLong("last_manual_at_$convId", 0L)
        if (lastAutoReplyAtMs > 0L && lastAutoReplyAtMs >= lastManualReplyAtMs) {
            return false
        }

        val nowMs = System.currentTimeMillis()
        autoReplyGuardPrefs.edit()
            .putString("last_msg_$convId", incomingMsgId)
            .putLong("last_auto_at_$convId", nowMs)
            .apply()

        val senderUid = latestIncomingMessage.senderId
        val recipientUser = User(
            id = senderUid,
            username = conversation.participantUsernames[senderUid].orEmpty().ifBlank { "itilizate" },
            name = conversation.participantNames[senderUid].orEmpty().ifBlank { "Kontak Plaspam" },
            avatarUrl = conversation.participantAvatars[senderUid].orEmpty(),
            bio = "",
            coverUrl = conversation.participantCovers[senderUid].orEmpty()
        )

        val result = sendRealMessageAction(
            convId,
            currentUser,
            recipientUser,
            config.message.trim(),
            null,
            "TEXT",
            true
        )
        return result.isSuccess
    }

    fun recordManualReplyTimestamp(conversationId: String, timestampMs: Long = System.currentTimeMillis()) {
        if (conversationId.isBlank()) return
        autoReplyGuardPrefs.edit()
            .putLong("last_manual_at_$conversationId", timestampMs)
            .apply()
    }

    companion object {
        private const val TAG = "PlaspamRealMessaging"
    }
}
