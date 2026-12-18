package com.zoutiw.plaspam.data.local

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object ChatConversationMetaStoreDelegate {
    private const val KEY_PREFIX_CONTACT_NICKNAME = "chat_contact_nick_"
    private const val KEY_PREFIX_CONTACT_NOTE = "chat_contact_note_"
    private const val KEY_PREFIX_CONTACT_BLOCKED = "chat_contact_blocked_"

    private const val KEY_DELETED_CONVERSATION_IDS = "chat_deleted_conversation_ids"
    private const val PREF_PREFIX_ONLINE_STATUS = "presence_online_"
    private const val PREF_PREFIX_RECIPIENT_READ_AT = "recipient_read_at_"

    private const val KEY_PINNED_CONVERSATION_IDS = "chat_pinned_conversation_ids"
    private const val KEY_PREFIX_PINNED_AT = "chat_pinned_at_"
    private const val KEY_ARCHIVED_CONVERSATION_IDS = "chat_archived_conversation_ids"
    private const val KEY_PREFIX_ARCHIVED_AT = "chat_archived_at_"
    private const val KEY_PREFIX_CLEARED_BEFORE = "chat_cleared_before_"

    private val memoryContactCustomCache = mutableStateMapOf<String, ContactCustomInfo>()
    private val _contactCustomInfoFlow = MutableStateFlow<Map<String, ContactCustomInfo>>(emptyMap())
    val contactCustomInfoFlow: StateFlow<Map<String, ContactCustomInfo>> = _contactCustomInfoFlow.asStateFlow()

    private var memoryDeletedConvIdsCache: Set<String>? = null
    private val _deletedConversationIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    val deletedConversationIdsFlow: StateFlow<Set<String>> = _deletedConversationIdsFlow.asStateFlow()

    private val memoryOnlineStatusMap = mutableMapOf<String, Boolean>()

    private var memoryPinnedIdsCache: Set<String>? = null
    private val memoryPinnedAtCache = mutableStateMapOf<String, Long>()
    private val _pinnedConversationIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    val pinnedConversationIdsFlow: StateFlow<Set<String>> = _pinnedConversationIdsFlow.asStateFlow()

    private var memoryArchivedIdsCache: Set<String>? = null
    private val memoryArchivedAtCache = mutableStateMapOf<String, Long>()
    private val _archivedConversationIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    val archivedConversationIdsFlow: StateFlow<Set<String>> = _archivedConversationIdsFlow.asStateFlow()

    private val memoryClearedBeforeCache = mutableStateMapOf<String, Long>()

    fun getContactCustomInfo(context: Context, conversationId: String): ContactCustomInfo {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryContactCustomCache[key]
        if (cached != null) return cached

        val prefs = chatDraftPrefs(context)
        val info = try {
            val nick = prefs.getString(KEY_PREFIX_CONTACT_NICKNAME + key, "") ?: ""
            val note = prefs.getString(KEY_PREFIX_CONTACT_NOTE + key, "") ?: ""
            val blocked = prefs.getBoolean(KEY_PREFIX_CONTACT_BLOCKED + key, false)
            ContactCustomInfo(
                customNickname = nick,
                personalNote = note,
                isBlocked = blocked
            )
        } catch (_: Exception) {
            ContactCustomInfo()
        }
        memoryContactCustomCache[key] = info
        _contactCustomInfoFlow.value = memoryContactCustomCache.toMap()
        return info
    }

    fun saveContactNicknameAndNote(
        context: Context,
        conversationId: String,
        customNickname: String,
        personalNote: String
    ): ContactCustomInfo {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getContactCustomInfo(context, key)
        val updated = current.copy(
            customNickname = customNickname.trim(),
            personalNote = personalNote.trim()
        )
        memoryContactCustomCache[key] = updated
        _contactCustomInfoFlow.value = memoryContactCustomCache.toMap()
        try {
            chatDraftPrefs(context).edit()
                .putString(KEY_PREFIX_CONTACT_NICKNAME + key, updated.customNickname)
                .putString(KEY_PREFIX_CONTACT_NOTE + key, updated.personalNote)
                .apply()
        } catch (_: Exception) {}
        return updated
    }

    fun setContactBlocked(
        context: Context,
        conversationId: String,
        blocked: Boolean
    ): ContactCustomInfo {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getContactCustomInfo(context, key)
        val updated = current.copy(isBlocked = blocked)
        memoryContactCustomCache[key] = updated
        _contactCustomInfoFlow.value = memoryContactCustomCache.toMap()
        try {
            chatDraftPrefs(context).edit()
                .putBoolean(KEY_PREFIX_CONTACT_BLOCKED + key, blocked)
                .apply()
        } catch (_: Exception) {}
        return updated
    }

    fun toggleBlockContact(
        context: Context,
        conversationId: String
    ): ContactCustomInfo {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val current = getContactCustomInfo(context, key)
        return setContactBlocked(context, key, !current.isBlocked)
    }

    fun getDeletedConversationIds(context: Context): Set<String> {
        val cached = memoryDeletedConvIdsCache
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_DELETED_CONVERSATION_IDS, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryDeletedConvIdsCache = saved
        _deletedConversationIdsFlow.value = saved
        return saved
    }

    fun isConversationDeleted(context: Context, conversationId: String): Boolean {
        if (conversationId.isBlank()) return false
        return conversationId in getDeletedConversationIds(context)
    }

    fun markConversationDeletedFlag(context: Context, key: String): Set<String> {
        val currentDeleted = getDeletedConversationIds(context).toMutableSet()
        currentDeleted.add(key)
        val updated = currentDeleted.toSet()
        memoryDeletedConvIdsCache = updated
        _deletedConversationIdsFlow.value = updated
        try {
            chatDraftPrefs(context).edit()
                .putStringSet(KEY_DELETED_CONVERSATION_IDS, updated)
                .apply()
        } catch (_: Exception) {}
        return updated
    }

    fun restoreDeletedConversation(context: Context, conversationId: String): Set<String> {
        if (conversationId.isBlank()) return getDeletedConversationIds(context)
        val current = getDeletedConversationIds(context).toMutableSet()
        if (current.remove(conversationId)) {
            val updated = current.toSet()
            memoryDeletedConvIdsCache = updated
            _deletedConversationIdsFlow.value = updated
            try {
                chatDraftPrefs(context).edit()
                    .putStringSet(KEY_DELETED_CONVERSATION_IDS, updated)
                    .apply()
            } catch (_: Exception) {}
            return updated
        }
        return current
    }

    fun getConversationOnlineStatus(context: Context, conversationId: String, defaultOnline: Boolean = true): Boolean {
        if (conversationId.isBlank()) return defaultOnline
        memoryOnlineStatusMap[conversationId]?.let { return it }
        val prefs = chatDraftPrefs(context)
        val key = PREF_PREFIX_ONLINE_STATUS + conversationId
        return if (prefs.contains(key)) {
            val saved = prefs.getBoolean(key, defaultOnline)
            memoryOnlineStatusMap[conversationId] = saved
            saved
        } else {
            defaultOnline
        }
    }

    fun setConversationOnlineStatus(context: Context, conversationId: String, isOnline: Boolean) {
        if (conversationId.isBlank()) return
        memoryOnlineStatusMap[conversationId] = isOnline
        try {
            chatDraftPrefs(context).edit()
                .putBoolean(PREF_PREFIX_ONLINE_STATUS + conversationId, isOnline)
                .apply()
        } catch (_: Exception) {}
    }

    fun recordRecipientReadTimestamp(context: Context, conversationId: String, timestamp: Long = System.currentTimeMillis()) {
        if (conversationId.isBlank()) return
        try {
            chatDraftPrefs(context).edit()
                .putLong(PREF_PREFIX_RECIPIENT_READ_AT + conversationId, timestamp)
                .apply()
        } catch (_: Exception) {}
    }

    fun getRecipientReadTimestamp(context: Context, conversationId: String): Long {
        if (conversationId.isBlank()) return 0L
        return try {
            chatDraftPrefs(context).getLong(PREF_PREFIX_RECIPIENT_READ_AT + conversationId, 0L)
        } catch (_: Exception) {
            0L
        }
    }

    fun clearRecipientReadTimestamp(context: Context, key: String) {
        try {
            chatDraftPrefs(context).edit()
                .remove(PREF_PREFIX_RECIPIENT_READ_AT + key)
                .apply()
        } catch (_: Exception) {}
    }

    fun getPinnedConversationIds(context: Context): Set<String> {
        val cached = memoryPinnedIdsCache
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_PINNED_CONVERSATION_IDS, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryPinnedIdsCache = saved
        _pinnedConversationIdsFlow.value = saved
        return saved
    }

    fun getConversationPinnedAtMs(context: Context, conversationId: String): Long {
        if (conversationId.isBlank()) return 0L
        memoryPinnedAtCache[conversationId]?.let { return it }
        val saved = try {
            chatDraftPrefs(context).getLong(KEY_PREFIX_PINNED_AT + conversationId, 0L)
        } catch (_: Exception) {
            0L
        }
        memoryPinnedAtCache[conversationId] = saved
        return saved
    }

    fun setConversationPinned(
        context: Context,
        conversationId: String,
        pinned: Boolean,
        pinnedAtMs: Long = if (pinned) System.currentTimeMillis() else 0L
    ): Set<String> {
        if (conversationId.isBlank()) return getPinnedConversationIds(context)
        val current = getPinnedConversationIds(context).toMutableSet()
        if (pinned) {
            current.add(conversationId)
            memoryPinnedAtCache[conversationId] = pinnedAtMs
        } else {
            current.remove(conversationId)
            memoryPinnedAtCache[conversationId] = 0L
        }
        val updated = current.toSet()
        memoryPinnedIdsCache = updated
        _pinnedConversationIdsFlow.value = updated
        try {
            val editor = chatDraftPrefs(context).edit()
                .putStringSet(KEY_PINNED_CONVERSATION_IDS, updated)
            if (pinned) {
                editor.putLong(KEY_PREFIX_PINNED_AT + conversationId, pinnedAtMs)
            } else {
                editor.remove(KEY_PREFIX_PINNED_AT + conversationId)
            }
            editor.apply()
        } catch (_: Exception) {}
        return updated
    }

    fun getArchivedConversationIds(context: Context): Set<String> {
        val cached = memoryArchivedIdsCache
        if (cached != null) return cached
        val saved = try {
            chatDraftPrefs(context).getStringSet(KEY_ARCHIVED_CONVERSATION_IDS, emptySet())?.toSet() ?: emptySet()
        } catch (_: Exception) {
            emptySet()
        }
        memoryArchivedIdsCache = saved
        _archivedConversationIdsFlow.value = saved
        return saved
    }

    fun getConversationArchivedAtMs(context: Context, conversationId: String): Long {
        if (conversationId.isBlank()) return 0L
        memoryArchivedAtCache[conversationId]?.let { return it }
        val saved = try {
            chatDraftPrefs(context).getLong(KEY_PREFIX_ARCHIVED_AT + conversationId, 0L)
        } catch (_: Exception) {
            0L
        }
        memoryArchivedAtCache[conversationId] = saved
        return saved
    }

    fun setConversationArchived(
        context: Context,
        conversationId: String,
        archived: Boolean,
        archivedAtMs: Long = if (archived) System.currentTimeMillis() else 0L
    ): Set<String> {
        if (conversationId.isBlank()) return getArchivedConversationIds(context)
        val current = getArchivedConversationIds(context).toMutableSet()
        if (archived) {
            current.add(conversationId)
            memoryArchivedAtCache[conversationId] = archivedAtMs
        } else {
            current.remove(conversationId)
            memoryArchivedAtCache[conversationId] = 0L
        }
        val updated = current.toSet()
        memoryArchivedIdsCache = updated
        _archivedConversationIdsFlow.value = updated
        try {
            val editor = chatDraftPrefs(context).edit()
                .putStringSet(KEY_ARCHIVED_CONVERSATION_IDS, updated)
            if (archived) {
                editor.putLong(KEY_PREFIX_ARCHIVED_AT + conversationId, archivedAtMs)
            } else {
                editor.remove(KEY_PREFIX_ARCHIVED_AT + conversationId)
            }
            editor.apply()
        } catch (_: Exception) {}
        return updated
    }

    fun getClearedBeforeMs(context: Context, conversationId: String): Long {
        if (conversationId.isBlank()) return 0L
        memoryClearedBeforeCache[conversationId]?.let { return it }
        val saved = try {
            chatDraftPrefs(context).getLong(KEY_PREFIX_CLEARED_BEFORE + conversationId, 0L)
        } catch (_: Exception) {
            0L
        }
        memoryClearedBeforeCache[conversationId] = saved
        return saved
    }

    fun setClearedBeforeMs(context: Context, conversationId: String, timestampMs: Long) {
        if (conversationId.isBlank()) return
        val safeTs = timestampMs.coerceAtLeast(0L)
        memoryClearedBeforeCache[conversationId] = safeTs
        try {
            val editor = chatDraftPrefs(context).edit()
            if (safeTs > 0L) {
                editor.putLong(KEY_PREFIX_CLEARED_BEFORE + conversationId, safeTs)
            } else {
                editor.remove(KEY_PREFIX_CLEARED_BEFORE + conversationId)
            }
            editor.apply()
        } catch (_: Exception) {}
    }
}
