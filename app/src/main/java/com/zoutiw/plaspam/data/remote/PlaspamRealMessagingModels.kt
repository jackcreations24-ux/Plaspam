package com.zoutiw.plaspam.data.remote

import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp
import com.zoutiw.plaspam.data.model.User

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudPublicProfile(
    @DocumentId val id: String = "",
    val uid: String = "",
    val username: String = "",
    val normalizedUsername: String = "",
    val displayName: String = "",
    val avatarUrl: String = "",
    val coverUrl: String = "",
    val bio: String = "",
    val isVerified: Boolean = false,
    val followersCount: Long = 0L,
    val followingCount: Long = 0L,
    val isOnline: Boolean = false,
    val lastActiveAt: Long = 0L,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toUser(existingFollowState: Boolean = false): User = User(
        id = uid.ifBlank { id },
        username = username.removePrefix("@").ifBlank { "itilizate" },
        name = displayName.ifBlank { username.removePrefix("@").ifBlank { "Itilizatè Plaspam" } },
        avatarUrl = avatarUrl,
        bio = bio,
        followersCount = followersCount.toInt().coerceAtLeast(0),
        followingCount = followingCount.toInt().coerceAtLeast(0),
        isFollowing = existingFollowState,
        isVerified = isVerified,
        coverUrl = coverUrl,
        isOnline = isOnline,
        lastActiveAtMs = lastActiveAt
    )
}

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudConversationDoc(
    @DocumentId val id: String = "",
    val conversationId: String = "",
    val participantIds: List<String> = emptyList(),
    val participantNames: Map<String, String> = emptyMap(),
    val participantUsernames: Map<String, String> = emptyMap(),
    val participantAvatars: Map<String, String> = emptyMap(),
    val participantCovers: Map<String, String> = emptyMap(),
    val lastMessage: String = "",
    val lastSenderId: String = "",
    val lastMessageType: String = "TEXT",
    @ServerTimestamp val lastMessageAt: Timestamp? = null,
    val deliveredTimestamps: Map<String, Long> = emptyMap(),
    val readTimestamps: Map<String, Long> = emptyMap(),
    val typingTimestamps: Map<String, Long> = emptyMap(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudMessageDoc(
    @DocumentId val id: String = "",
    val messageId: String = "",
    val conversationId: String = "",
    val senderId: String = "",
    val recipientId: String = "",
    val text: String = "",
    val mediaUrl: String = "",
    val mediaType: String = "TEXT",
    val isAutoReply: Boolean = false,
    @ServerTimestamp val createdAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudAutoReplyConfigDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val enabled: Boolean = false,
    val message: String = "",
    @ServerTimestamp val updatedAt: Timestamp? = null
)

@androidx.annotation.Keep
@IgnoreExtraProperties
data class CloudConversationPrefDoc(
    @DocumentId val id: String = "",
    val ownerUid: String = "",
    val conversationId: String = "",
    val pinned: Boolean = false,
    val pinnedAtMs: Long = 0L,
    val archived: Boolean = false,
    val archivedAtMs: Long = 0L,
    val muted: Boolean = false,
    val clearedBeforeMs: Long = 0L,
    val hiddenFromList: Boolean = false,
    @ServerTimestamp val updatedAt: Timestamp? = null
)

data class CloudConversationsSnapshot(
    val conversations: List<CloudConversationDoc> = emptyList(),
    val isFromCache: Boolean = true
)

data class CloudMessagesSnapshot(
    val messages: List<CloudMessageDoc> = emptyList(),
    val isFromCache: Boolean = true
)

internal fun parseConversationDoc(doc: DocumentSnapshot): CloudConversationDoc? {
    if (!doc.exists()) return null
    val data = doc.data ?: return null
    val participantIds = (data["participantIds"] as? List<*>)?.mapNotNull { it as? String } ?: emptyList()
    if (participantIds.size != 2) return null

    fun parseStringMap(key: String): Map<String, String> =
        (data[key] as? Map<*, *>)?.mapNotNull { (k, v) ->
            val ks = k as? String ?: return@mapNotNull null
            val vs = v as? String ?: return@mapNotNull null
            ks to vs
        }?.toMap().orEmpty()

    fun parseLongMap(key: String): Map<String, Long> =
        (data[key] as? Map<*, *>)?.mapNotNull { (k, v) ->
            val ks = k as? String ?: return@mapNotNull null
            val vl = (v as? Number)?.toLong() ?: return@mapNotNull null
            ks to vl
        }?.toMap().orEmpty()

    return CloudConversationDoc(
        id = doc.id,
        conversationId = (data["conversationId"] as? String).orEmpty().ifBlank { doc.id },
        participantIds = participantIds,
        participantNames = parseStringMap("participantNames"),
        participantUsernames = parseStringMap("participantUsernames"),
        participantAvatars = parseStringMap("participantAvatars"),
        participantCovers = parseStringMap("participantCovers"),
        lastMessage = (data["lastMessage"] as? String).orEmpty(),
        lastSenderId = (data["lastSenderId"] as? String).orEmpty(),
        lastMessageType = (data["lastMessageType"] as? String).orEmpty().ifBlank { "TEXT" },
        lastMessageAt = doc.getTimestamp("lastMessageAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
        deliveredTimestamps = parseLongMap("deliveredTimestamps"),
        readTimestamps = parseLongMap("readTimestamps"),
        typingTimestamps = parseLongMap("typingTimestamps"),
        createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
        updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    )
}

internal fun parseMessageDoc(doc: DocumentSnapshot): CloudMessageDoc? {
    if (!doc.exists()) return null
    val data = doc.data ?: return null
    return CloudMessageDoc(
        id = doc.id,
        messageId = (data["messageId"] as? String).orEmpty().ifBlank { doc.id },
        conversationId = (data["conversationId"] as? String).orEmpty(),
        senderId = (data["senderId"] as? String).orEmpty(),
        recipientId = (data["recipientId"] as? String).orEmpty(),
        text = (data["text"] as? String).orEmpty(),
        mediaUrl = (data["mediaUrl"] as? String).orEmpty(),
        mediaType = (data["mediaType"] as? String).orEmpty().ifBlank { "TEXT" },
        isAutoReply = data["isAutoReply"] as? Boolean ?: false,
        createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    )
}

internal fun parseConversationPrefDoc(doc: DocumentSnapshot): CloudConversationPrefDoc? {
    if (!doc.exists()) return null
    val data = doc.data ?: return null
    return CloudConversationPrefDoc(
        id = doc.id,
        ownerUid = (data["ownerUid"] as? String).orEmpty(),
        conversationId = (data["conversationId"] as? String).orEmpty().ifBlank { doc.id },
        pinned = data["pinned"] as? Boolean ?: false,
        pinnedAtMs = (data["pinnedAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
        archived = data["archived"] as? Boolean ?: false,
        archivedAtMs = (data["archivedAtMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
        muted = data["muted"] as? Boolean ?: false,
        clearedBeforeMs = (data["clearedBeforeMs"] as? Number)?.toLong()?.coerceAtLeast(0L) ?: 0L,
        hiddenFromList = data["hiddenFromList"] as? Boolean ?: false,
        updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
    )
}
