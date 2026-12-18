package com.zoutiw.plaspam.data.local

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf

internal object ChatMessageMarkersStoreDelegate {
    private const val KEY_PREFIX_FAV_MSGS = "chat_fav_msgs_"
    private const val KEY_PREFIX_LOCKED_MSGS = "chat_locked_msgs_"
    private const val KEY_PREFIX_DELETED_MSGS = "chat_deleted_msgs_"
    private const val KEY_PREFIX_REACTIONS = "chat_msg_reactions_"

    private val memoryFavMsgsCache = mutableStateMapOf<String, Set<String>>()
    private val memoryLockedMsgsCache = mutableStateMapOf<String, Set<String>>()
    private val memoryDeletedMsgsCache = mutableStateMapOf<String, Set<String>>()
    private val memoryReactionsCache = mutableStateMapOf<String, Map<String, String>>()

    fun getFavoriteMessageIds(context: Context, conversationId: String): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryFavMsgsCache[key]
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_PREFIX_FAV_MSGS + key, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryFavMsgsCache[key] = saved
        return saved
    }

    fun toggleFavoriteMessage(context: Context, conversationId: String, messageId: String): Boolean {
        if (messageId.isBlank()) return false
        return toggleFavoriteMessages(context, conversationId, listOf(messageId))
    }

    fun toggleFavoriteMessages(context: Context, conversationId: String, messageIds: Collection<String>): Boolean {
        val validIds = messageIds.filter { it.isNotBlank() }
        if (validIds.isEmpty()) return false
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getFavoriteMessageIds(context, key).toMutableSet()
        val allAlreadyFav = validIds.all { it in current }
        val nowFavorited = if (allAlreadyFav) {
            current.removeAll(validIds.toSet())
            false
        } else {
            current.addAll(validIds)
            true
        }
        val updated = current.toSet()
        memoryFavMsgsCache[key] = updated
        try {
            chatDraftPrefs(context).edit().putStringSet(KEY_PREFIX_FAV_MSGS + key, updated).apply()
        } catch (_: Exception) {}
        return nowFavorited
    }

    fun getLockedMessageIds(context: Context, conversationId: String): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryLockedMsgsCache[key]
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_PREFIX_LOCKED_MSGS + key, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryLockedMsgsCache[key] = saved
        return saved
    }

    fun toggleLockMessage(context: Context, conversationId: String, messageId: String): Boolean {
        if (messageId.isBlank()) return false
        return toggleLockMessages(context, conversationId, listOf(messageId))
    }

    fun toggleLockMessages(context: Context, conversationId: String, messageIds: Collection<String>): Boolean {
        val validIds = messageIds.filter { it.isNotBlank() }
        if (validIds.isEmpty()) return false
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getLockedMessageIds(context, key).toMutableSet()
        val allAlreadyLocked = validIds.all { it in current }
        val nowLocked = if (allAlreadyLocked) {
            current.removeAll(validIds.toSet())
            false
        } else {
            current.addAll(validIds)
            true
        }
        val updated = current.toSet()
        memoryLockedMsgsCache[key] = updated
        try {
            chatDraftPrefs(context).edit().putStringSet(KEY_PREFIX_LOCKED_MSGS + key, updated).apply()
        } catch (_: Exception) {}
        return nowLocked
    }

    fun getDeletedMessageIds(context: Context, conversationId: String): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryDeletedMsgsCache[key]
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_PREFIX_DELETED_MSGS + key, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryDeletedMsgsCache[key] = saved
        return saved
    }

    fun markMessageDeleted(context: Context, conversationId: String, messageId: String) {
        if (messageId.isBlank()) return
        markMessagesDeleted(context, conversationId, listOf(messageId))
    }

    fun markMessagesDeleted(context: Context, conversationId: String, messageIds: Collection<String>) {
        val validIds = messageIds.filter { it.isNotBlank() }
        if (validIds.isEmpty()) return
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getDeletedMessageIds(context, key).toMutableSet()
        current.addAll(validIds)
        val updated = current.toSet()
        memoryDeletedMsgsCache[key] = updated
        try {
            chatDraftPrefs(context).edit().putStringSet(KEY_PREFIX_DELETED_MSGS + key, updated).apply()
        } catch (_: Exception) {}
    }

    fun clearAllConversationMessages(
        context: Context,
        conversationId: String,
        allMessageIds: Collection<String>,
        keepLockedMessages: Boolean = false
    ): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val lockedIds = if (keepLockedMessages) getLockedMessageIds(context, key) else emptySet()
        val idsToDelete = allMessageIds.filter { it.isNotBlank() && it !in lockedIds }
        val currentDeleted = getDeletedMessageIds(context, key).toMutableSet()
        currentDeleted.addAll(idsToDelete)
        val updatedDeleted = currentDeleted.toSet()
        memoryDeletedMsgsCache[key] = updatedDeleted

        val updatedFavs = getFavoriteMessageIds(context, key).filter { it !in idsToDelete }.toSet()
        memoryFavMsgsCache[key] = updatedFavs

        val updatedLocks = if (keepLockedMessages) lockedIds else emptySet()
        memoryLockedMsgsCache[key] = updatedLocks

        val updatedReactions = getMessageReactions(context, key).filterKeys { it !in idsToDelete }
        memoryReactionsCache[key] = updatedReactions

        try {
            val serializedReactions = updatedReactions.entries
                .map { "${it.key}|${it.value}" }
                .toSet()
            chatDraftPrefs(context).edit()
                .putStringSet(KEY_PREFIX_DELETED_MSGS + key, updatedDeleted)
                .putStringSet(KEY_PREFIX_FAV_MSGS + key, updatedFavs)
                .putStringSet(KEY_PREFIX_LOCKED_MSGS + key, updatedLocks)
                .putStringSet(KEY_PREFIX_REACTIONS + key, serializedReactions)
                .apply()
        } catch (_: Exception) {}
        return updatedDeleted
    }

    fun getMessageReactions(context: Context, conversationId: String): Map<String, String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryReactionsCache[key]
        if (cached != null) return cached
        val rawSet = try {
            chatDraftPrefs(context).getStringSet(KEY_PREFIX_REACTIONS + key, emptySet()) ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        val parsed = mutableMapOf<String, String>()
        rawSet.forEach { entry ->
            val sep = entry.indexOf('|')
            if (sep > 0 && sep < entry.length - 1) {
                val msgId = entry.substring(0, sep)
                val emoji = entry.substring(sep + 1)
                if (msgId.isNotBlank() && emoji.isNotBlank()) {
                    parsed[msgId] = emoji
                }
            }
        }
        val immutable = parsed.toMap()
        memoryReactionsCache[key] = immutable
        return immutable
    }

    fun toggleMessageReaction(
        context: Context,
        conversationId: String,
        messageId: String,
        emoji: String
    ): String? {
        if (messageId.isBlank() || emoji.isBlank()) return null
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getMessageReactions(context, key).toMutableMap()
        val existing = current[messageId]
        val newReaction = if (existing == emoji) {
            current.remove(messageId)
            null
        } else {
            current[messageId] = emoji
            emoji
        }
        persistReactionsMap(context, key, current)
        return newReaction
    }

    fun applyReactionToMessages(
        context: Context,
        conversationId: String,
        messageIds: Collection<String>,
        emoji: String
    ): Map<String, String> {
        val validIds = messageIds.filter { it.isNotBlank() }
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getMessageReactions(context, key).toMutableMap()
        if (validIds.isEmpty() || emoji.isBlank()) return current.toMap()
        val allHaveSameEmoji = validIds.all { current[it] == emoji }
        if (allHaveSameEmoji) {
            validIds.forEach { current.remove(it) }
        } else {
            validIds.forEach { current[it] = emoji }
        }
        return persistReactionsMap(context, key, current)
    }

    fun purgeMarkersForConversation(context: Context, key: String) {
        memoryFavMsgsCache.remove(key)
        memoryLockedMsgsCache.remove(key)
        memoryDeletedMsgsCache.remove(key)
        memoryReactionsCache.remove(key)
        try {
            chatDraftPrefs(context).edit()
                .remove(KEY_PREFIX_FAV_MSGS + key)
                .remove(KEY_PREFIX_LOCKED_MSGS + key)
                .remove(KEY_PREFIX_DELETED_MSGS + key)
                .remove(KEY_PREFIX_REACTIONS + key)
                .apply()
        } catch (_: Exception) {}
    }

    private fun persistReactionsMap(
        context: Context,
        key: String,
        map: Map<String, String>
    ): Map<String, String> {
        val immutable = map.toMap()
        memoryReactionsCache[key] = immutable
        try {
            val serialized = immutable.entries.map { "${it.key}|${it.value}" }.toSet()
            chatDraftPrefs(context).edit().putStringSet(KEY_PREFIX_REACTIONS + key, serialized).apply()
        } catch (_: Exception) {}
        return immutable
    }
}
