package com.zoutiw.plaspam.data.local


import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.content.SharedPreferences
import android.content.pm.PackageManager
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.runtime.mutableStateMapOf
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Represents per-conversation mute notification preferences synchronized with Android system channels.
 * [muteUntilTimestamp]:
 *  - `-1L` = Muted Always ("Toujou")
 *  - `0L`  = Unmuted
 *  - `>0L` = Muted until specific epoch timestamp in milliseconds ("8H", "1W")
 */
data class ConversationMuteConfig(
    val isMuted: Boolean = false,
    val muteUntilTimestamp: Long = 0L,
    val durationCode: String = "NONE",
    val showSilentVisualNotification: Boolean = true,
    val vibrateEnabled: Boolean = false
) {
    fun isCurrentlyActive(nowMs: Long = System.currentTimeMillis()): Boolean {
        if (!isMuted) return false
        return muteUntilTimestamp == -1L || muteUntilTimestamp > nowMs
    }

    fun formattedStatusLabel(nowMs: Long = System.currentTimeMillis()): String {
        if (!isCurrentlyActive(nowMs)) return "Notifikasyon aktif"
        return when (durationCode) {
            "8H" -> "An silans pou 8 èdtan"
            "1W" -> "An silans pou 1 semèn"
            else -> "An silans pou toujou"
        }
    }
}

/**
 * Snapshot of the user's real Android phone notification, ringer, DND, and channel settings
 * for a specific conversation.
 */
data class PhoneNotificationSyncState(
    val appNotificationsEnabled: Boolean = true,
    val postNotificationsPermissionGranted: Boolean = true,
    val phoneRingerMode: Int = AudioManager.RINGER_MODE_NORMAL,
    val phoneRingerLabel: String = "Son aktif",
    val isDoNotDisturbActive: Boolean = false,
    val channelId: String = "",
    val isChannelBlockedInSystem: Boolean = false,
    val isConversationMuted: Boolean = false,
    val effectiveMuted: Boolean = false,
    val syncSummaryLabel: String = "Senkronize ak paramèt telefòn"
)

/**
 * Represents per-conversation contact customization & privacy state
 * (custom nickname, personal note, and blocked state).
 */
data class ContactCustomInfo(
    val customNickname: String = "",
    val personalNote: String = "",
    val isBlocked: Boolean = false
) {
    fun effectiveDisplayName(defaultName: String): String {
        return customNickname.trim().ifBlank { defaultName }
    }
}

/**
 * Represents an unsent draft voice recording with its local audio file, duration,
 * waveform data, view-once state, and vocal filter effect.
 */
data class VoiceDraftData(
    val filePath: String,
    val durationMs: Long,
    val isViewOnce: Boolean = false,
    val effect: String = "NORMAL",
    val waveform: List<Float> = emptyList(),
    val timestamp: Long = System.currentTimeMillis()
)

/**
 * Robust, lightweight, persistent local store for chat message text and voice drafts.
 * Backed by Android SharedPreferences for synchronous zero-latency loading on screen enter,
 * seamless autosave on every keystroke/voice pause, and durability across process death or app restarts.
 */
object ChatDraftLocalStore {
    private const val PREFS_NAME = "plaspam_chat_drafts_store"
    private const val LEGACY_PREFS_NAME = "gwow_chat_drafts_store"
    private const val KEY_PREFIX_DRAFT = "chat_draft_"
    private const val KEY_PREFIX_TIMESTAMP = "chat_draft_time_"

    // Voice draft key prefixes
    private const val KEY_PREFIX_VOICE_PATH = "chat_voice_draft_path_"
    private const val KEY_PREFIX_VOICE_DUR = "chat_voice_draft_dur_"
    private const val KEY_PREFIX_VOICE_VIEWONCE = "chat_voice_draft_viewonce_"
    private const val KEY_PREFIX_VOICE_EFFECT = "chat_voice_draft_effect_"
    private const val KEY_PREFIX_VOICE_WAVE = "chat_voice_draft_wave_"
    private const val KEY_PREFIX_VOICE_TIME = "chat_voice_draft_time_"

    // In-memory snapshot map for immediate Compose reactivity
    private val memoryDraftCache = mutableStateMapOf<String, String>()
    private val _draftsFlow = MutableStateFlow<Map<String, String>>(emptyMap())
    val draftsFlow: StateFlow<Map<String, String>> = _draftsFlow.asStateFlow()

    // In-memory snapshot map for voice drafts
    private val memoryVoiceDraftCache = mutableStateMapOf<String, VoiceDraftData>()
    private val _voiceDraftsFlow = MutableStateFlow<Map<String, VoiceDraftData>>(emptyMap())
    val voiceDraftsFlow: StateFlow<Map<String, VoiceDraftData>> = _voiceDraftsFlow.asStateFlow()

    private fun getPrefs(context: Context): SharedPreferences {
        val appCtx = context.applicationContext ?: context
        val prefs = appCtx.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        PlaspamLegacyPrefsMigrator.migrateIfNeeded(appCtx, LEGACY_PREFS_NAME, prefs)
        return prefs
    }

    /**
     * Retrieve the currently saved draft text for a given [conversationId].
     * Returns empty string if no draft exists.
     */
    fun getDraft(context: Context, conversationId: String): String {
        if (conversationId.isBlank()) return ""
        val cached = memoryDraftCache[conversationId]
        if (cached != null) return cached

        val saved = try {
            getPrefs(context).getString(KEY_PREFIX_DRAFT + conversationId, "") ?: ""
        } catch (_: Exception) {
            ""
        }
        memoryDraftCache[conversationId] = saved
        return saved
    }

    /**
     * Autosave [text] for [conversationId].
     * If [text] is blank, automatically cleans up the key from disk.
     */
    fun saveDraft(context: Context, conversationId: String, text: String) {
        if (conversationId.isBlank()) return
        val trimmed = text
        if (trimmed.isEmpty()) {
            clearDraft(context, conversationId)
            return
        }

        memoryDraftCache[conversationId] = trimmed
        _draftsFlow.value = memoryDraftCache.toMap()

        try {
            getPrefs(context).edit()
                .putString(KEY_PREFIX_DRAFT + conversationId, trimmed)
                .putLong(KEY_PREFIX_TIMESTAMP + conversationId, System.currentTimeMillis())
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Clear and delete draft for [conversationId] (called when message is sent or manually emptied).
     */
    fun clearDraft(context: Context, conversationId: String) {
        if (conversationId.isBlank()) return
        memoryDraftCache.remove(conversationId)
        _draftsFlow.value = memoryDraftCache.toMap()

        try {
            getPrefs(context).edit()
                .remove(KEY_PREFIX_DRAFT + conversationId)
                .remove(KEY_PREFIX_TIMESTAMP + conversationId)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Check if a conversation has an unsent text draft.
     */
    fun hasDraft(context: Context, conversationId: String): Boolean {
        return getDraft(context, conversationId).isNotEmpty()
    }

    // ==========================================
    // VOICE MESSAGE DRAFT AUTOSAVE & PERSISTENCE
    // ==========================================

    /**
     * Retrieve the currently saved voice note draft for a given [conversationId].
     * Validates that the underlying audio file still exists on disk.
     */
    fun getVoiceDraft(context: Context, conversationId: String): VoiceDraftData? {
        if (conversationId.isBlank()) return null
        val cached = memoryVoiceDraftCache[conversationId]
        if (cached != null) {
            val f = java.io.File(cached.filePath)
            if (f.exists() && f.length() > 44L) {
                return cached
            } else {
                clearVoiceDraft(context, conversationId, deleteFile = false)
                return null
            }
        }

        val prefs = getPrefs(context)
        val path = try {
            prefs.getString(KEY_PREFIX_VOICE_PATH + conversationId, null)
        } catch (_: Exception) {
            null
        } ?: return null

        val audioFile = java.io.File(path)
        if (!audioFile.exists() || audioFile.length() <= 44L) {
            clearVoiceDraft(context, conversationId, deleteFile = false)
            return null
        }

        val dur = prefs.getLong(KEY_PREFIX_VOICE_DUR + conversationId, 0L).coerceAtLeast(600L)
        val viewOnce = prefs.getBoolean(KEY_PREFIX_VOICE_VIEWONCE + conversationId, false)
        val effect = prefs.getString(KEY_PREFIX_VOICE_EFFECT + conversationId, "NORMAL") ?: "NORMAL"
        val waveStr = prefs.getString(KEY_PREFIX_VOICE_WAVE + conversationId, "") ?: ""
        val timestamp = prefs.getLong(KEY_PREFIX_VOICE_TIME + conversationId, System.currentTimeMillis())

        val waveList = if (waveStr.isNotBlank()) {
            try {
                waveStr.split(",").mapNotNull { it.trim().toFloatOrNull() }
            } catch (_: Exception) {
                emptyList()
            }
        } else {
            emptyList()
        }

        val draft = VoiceDraftData(
            filePath = path,
            durationMs = dur,
            isViewOnce = viewOnce,
            effect = effect,
            waveform = waveList,
            timestamp = timestamp
        )
        memoryVoiceDraftCache[conversationId] = draft
        _voiceDraftsFlow.value = memoryVoiceDraftCache.toMap()
        return draft
    }

    /**
     * Autosave a [VoiceDraftData] for [conversationId].
     */
    fun saveVoiceDraft(context: Context, conversationId: String, draft: VoiceDraftData) {
        if (conversationId.isBlank() || draft.filePath.isBlank()) return
        val audioFile = java.io.File(draft.filePath)
        if (!audioFile.exists() || audioFile.length() <= 44L) return

        memoryVoiceDraftCache[conversationId] = draft
        _voiceDraftsFlow.value = memoryVoiceDraftCache.toMap()

        val waveStr = draft.waveform.joinToString(",") { it.toString() }
        try {
            getPrefs(context).edit()
                .putString(KEY_PREFIX_VOICE_PATH + conversationId, draft.filePath)
                .putLong(KEY_PREFIX_VOICE_DUR + conversationId, draft.durationMs)
                .putBoolean(KEY_PREFIX_VOICE_VIEWONCE + conversationId, draft.isViewOnce)
                .putString(KEY_PREFIX_VOICE_EFFECT + conversationId, draft.effect)
                .putString(KEY_PREFIX_VOICE_WAVE + conversationId, waveStr)
                .putLong(KEY_PREFIX_VOICE_TIME + conversationId, draft.timestamp)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Clear and delete voice draft for [conversationId].
     * If [deleteFile] is true, deletes the cached audio file from disk.
     */
    fun clearVoiceDraft(context: Context, conversationId: String, deleteFile: Boolean = true) {
        if (conversationId.isBlank()) return
        val removed = memoryVoiceDraftCache.remove(conversationId)
        _voiceDraftsFlow.value = memoryVoiceDraftCache.toMap()

        val path = removed?.filePath ?: try {
            getPrefs(context).getString(KEY_PREFIX_VOICE_PATH + conversationId, null)
        } catch (_: Exception) {
            null
        }

        if (deleteFile && !path.isNullOrBlank()) {
            try {
                val f = java.io.File(path)
                if (f.exists()) f.delete()
            } catch (_: Exception) {}
        }

        try {
            getPrefs(context).edit()
                .remove(KEY_PREFIX_VOICE_PATH + conversationId)
                .remove(KEY_PREFIX_VOICE_DUR + conversationId)
                .remove(KEY_PREFIX_VOICE_VIEWONCE + conversationId)
                .remove(KEY_PREFIX_VOICE_EFFECT + conversationId)
                .remove(KEY_PREFIX_VOICE_WAVE + conversationId)
                .remove(KEY_PREFIX_VOICE_TIME + conversationId)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Check if a conversation has an unsent voice draft.
     */
    fun hasVoiceDraft(context: Context, conversationId: String): Boolean {
        return getVoiceDraft(context, conversationId) != null
    }

    // Chat background key prefixes
    private const val KEY_PREFIX_CHAT_BG = "chat_bg_spec_"
    private const val KEY_GLOBAL_DEFAULT_CHAT_BG = "chat_bg_global_default"
    private const val KEY_PREFIX_CHAT_BG_DOODLES = "chat_bg_doodles_"

    // In-memory snapshot map for chat backgrounds
    private val memoryChatBgCache = mutableStateMapOf<String, String>()
    private val _chatBackgroundsFlow = MutableStateFlow<Map<String, String>>(emptyMap())
    val chatBackgroundsFlow: StateFlow<Map<String, String>> = _chatBackgroundsFlow.asStateFlow()

    private val memoryChatDoodlesCache = mutableStateMapOf<String, Boolean>()

    /**
     * Retrieve the saved background spec for [conversationId].
     * Format examples:
     * - "preset:default"
     * - "preset:royal_gold"
     * - "image:file:///..." or "image:content://..."
     */
    fun getChatBackground(context: Context, conversationId: String): String {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryChatBgCache[key]
        if (cached != null && cached.isNotBlank()) return cached

        val prefs = getPrefs(context)
        val saved = try {
            prefs.getString(KEY_PREFIX_CHAT_BG + key, null)
                ?: prefs.getString(KEY_GLOBAL_DEFAULT_CHAT_BG, null)
                ?: "preset:default"
        } catch (_: Exception) {
            "preset:default"
        }
        memoryChatBgCache[key] = saved
        return saved
    }

    /**
     * Save the selected background spec ([bgSpec]) for [conversationId].
     */
    fun saveChatBackground(
        context: Context,
        conversationId: String,
        bgSpec: String,
        applyToAllChats: Boolean = false
    ) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val normalized = bgSpec.ifBlank { "preset:default" }
        memoryChatBgCache[key] = normalized
        if (applyToAllChats) {
            for (existingKey in memoryChatBgCache.keys.toList()) {
                memoryChatBgCache[existingKey] = normalized
            }
        }
        _chatBackgroundsFlow.value = memoryChatBgCache.toMap()

        try {
            val editor = getPrefs(context).edit()
                .putString(KEY_PREFIX_CHAT_BG + key, normalized)
            if (applyToAllChats) {
                editor.putString(KEY_GLOBAL_DEFAULT_CHAT_BG, normalized)
                val all = getPrefs(context).all
                for ((prefKey, _) in all) {
                    if (prefKey.startsWith(KEY_PREFIX_CHAT_BG)) {
                        editor.putString(prefKey, normalized)
                    }
                }
            }
            editor.apply()
        } catch (_: Exception) {}
    }

    /**
     * Reset the background for [conversationId] back to "preset:default".
     */
    fun resetChatBackground(context: Context, conversationId: String) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        memoryChatBgCache[key] = "preset:default"
        _chatBackgroundsFlow.value = memoryChatBgCache.toMap()
        try {
            getPrefs(context).edit()
                .remove(KEY_PREFIX_CHAT_BG + key)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Retrieve whether doodle motifs are enabled on the background for [conversationId].
     */
    fun getChatBackgroundDoodlesEnabled(context: Context, conversationId: String): Boolean {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryChatDoodlesCache[key]
        if (cached != null) return cached

        val enabled = try {
            getPrefs(context).getBoolean(KEY_PREFIX_CHAT_BG_DOODLES + key, true)
        } catch (_: Exception) {
            true
        }
        memoryChatDoodlesCache[key] = enabled
        return enabled
    }

    /**
     * Save whether doodle motifs are enabled on the background for [conversationId].
     */
    fun setChatBackgroundDoodlesEnabled(context: Context, conversationId: String, enabled: Boolean) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        memoryChatDoodlesCache[key] = enabled
        try {
            getPrefs(context).edit()
                .putBoolean(KEY_PREFIX_CHAT_BG_DOODLES + key, enabled)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Copies a selected gallery image URI to internal storage so the custom chat wallpaper
     * remains permanently available across app restarts, then saves it as "image:<uri>".
     */
    fun persistGalleryImageAsChatBackground(
        context: Context,
        conversationId: String,
        sourceUri: android.net.Uri
    ): String {
        val safeConvId = conversationId.ifBlank { "global" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        var persistedUriStr = sourceUri.toString()
        try {
            val destFile = java.io.File(context.filesDir, "chat_bg_${safeConvId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                persistedUriStr = android.net.Uri.fromFile(destFile).toString()
            }
        } catch (_: Exception) {
        }
        val spec = "image:$persistedUriStr"
        saveChatBackground(context, conversationId, spec)
        return spec
    }

    /**
     * Retrieve all saved drafts mapped by conversation ID.
     */
    fun getAllDrafts(context: Context): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val all = getPrefs(context).all
            for ((key, value) in all) {
                if (key.startsWith(KEY_PREFIX_DRAFT) && value is String && value.isNotEmpty()) {
                    val convId = key.removePrefix(KEY_PREFIX_DRAFT)
                    result[convId] = value
                    memoryDraftCache[convId] = value
                }
            }
        } catch (_: Exception) {}
        _draftsFlow.value = result.toMap()
        return result
    }

    // ==========================================
    // FAVORITE (STAR), LOCKED, DELETED & REACTIONS
    // ==========================================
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
            getPrefs(context).getStringSet(KEY_PREFIX_FAV_MSGS + key, emptySet())?.toSet() ?: emptySet()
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
            getPrefs(context).edit().putStringSet(KEY_PREFIX_FAV_MSGS + key, updated).apply()
        } catch (_: Exception) {}
        return nowFavorited
    }

    fun getLockedMessageIds(context: Context, conversationId: String): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryLockedMsgsCache[key]
        if (cached != null) return cached
        val saved = try {
            getPrefs(context).getStringSet(KEY_PREFIX_LOCKED_MSGS + key, emptySet())?.toSet() ?: emptySet()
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
            getPrefs(context).edit().putStringSet(KEY_PREFIX_LOCKED_MSGS + key, updated).apply()
        } catch (_: Exception) {}
        return nowLocked
    }

    fun getDeletedMessageIds(context: Context, conversationId: String): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryDeletedMsgsCache[key]
        if (cached != null) return cached
        val saved = try {
            getPrefs(context).getStringSet(KEY_PREFIX_DELETED_MSGS + key, emptySet())?.toSet() ?: emptySet()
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
            getPrefs(context).edit().putStringSet(KEY_PREFIX_DELETED_MSGS + key, updated).apply()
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

        // Clean up favorites, locks (if not keeping locked), and reactions for deleted messages
        val updatedFavs = getFavoriteMessageIds(context, key).filter { it !in idsToDelete }.toSet()
        memoryFavMsgsCache[key] = updatedFavs

        val updatedLocks = if (keepLockedMessages) {
            lockedIds
        } else {
            emptySet()
        }
        memoryLockedMsgsCache[key] = updatedLocks

        val updatedReactions = getMessageReactions(context, key).filterKeys { it !in idsToDelete }
        memoryReactionsCache[key] = updatedReactions

        try {
            val serializedReactions = updatedReactions.entries
                .map { "${it.key}|${it.value}" }
                .toSet()
            getPrefs(context).edit()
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
            getPrefs(context).getStringSet(KEY_PREFIX_REACTIONS + key, emptySet()) ?: emptySet()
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

    private fun persistReactionsMap(
        context: Context,
        key: String,
        map: Map<String, String>
    ): Map<String, String> {
        val immutable = map.toMap()
        memoryReactionsCache[key] = immutable
        try {
            val serialized = immutable.entries.map { "${it.key}|${it.value}" }.toSet()
            getPrefs(context).edit().putStringSet(KEY_PREFIX_REACTIONS + key, serialized).apply()
        } catch (_: Exception) {}
        return immutable
    }

    // ==========================================
    // MUTE NOTIFICATIONS & PHONE SETTINGS SYNC
    // ==========================================
    private const val KEY_PREFIX_MUTE_CONFIG = "chat_mute_cfg_"
    private const val KEY_PREFIX_MUTE_INITIALIZED = "chat_mute_init_"

    private val memoryMuteConfigCache = mutableStateMapOf<String, ConversationMuteConfig>()
    private val _muteConfigsFlow = MutableStateFlow<Map<String, ConversationMuteConfig>>(emptyMap())
    val muteConfigsFlow: StateFlow<Map<String, ConversationMuteConfig>> = _muteConfigsFlow.asStateFlow()

    fun getChannelIdForConversation(
        conversationId: String,
        config: ConversationMuteConfig? = null
    ): String {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val safeId = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val effectiveConfig = config ?: memoryMuteConfigCache[key]
        return when {
            effectiveConfig == null || !effectiveConfig.isCurrentlyActive() ->
                "plaspam_chat_conv_${safeId}_active"
            effectiveConfig.showSilentVisualNotification ->
                "plaspam_chat_conv_${safeId}_silent"
            else ->
                "plaspam_chat_conv_${safeId}_muted"
        }
    }

    fun getConversationMuteConfig(
        context: Context,
        conversationId: String,
        defaultMuted: Boolean = false
    ): ConversationMuteConfig {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val nowMs = System.currentTimeMillis()
        val cached = memoryMuteConfigCache[key]
        if (cached != null) {
            if (cached.isMuted && cached.muteUntilTimestamp > 0L && nowMs >= cached.muteUntilTimestamp) {
                val expired = ConversationMuteConfig(
                    isMuted = false,
                    muteUntilTimestamp = 0L,
                    durationCode = "NONE",
                    showSilentVisualNotification = cached.showSilentVisualNotification,
                    vibrateEnabled = cached.vibrateEnabled
                )
                persistMuteConfigInternal(context, key, expired)
                return expired
            }
            return cached
        }

        val prefs = getPrefs(context)
        val raw = try {
            prefs.getString(KEY_PREFIX_MUTE_CONFIG + key, null)
        } catch (_: Exception) {
            null
        }

        val config = if (!raw.isNullOrBlank()) {
            parseMuteConfigString(raw, nowMs)
        } else {
            val wasInit = try {
                prefs.getBoolean(KEY_PREFIX_MUTE_INITIALIZED + key, false)
            } catch (_: Exception) {
                false
            }
            if (!wasInit && defaultMuted) {
                ConversationMuteConfig(
                    isMuted = true,
                    muteUntilTimestamp = -1L,
                    durationCode = "ALWAYS",
                    showSilentVisualNotification = true,
                    vibrateEnabled = false
                )
            } else {
                ConversationMuteConfig()
            }
        }

        memoryMuteConfigCache[key] = config
        _muteConfigsFlow.value = memoryMuteConfigCache.toMap()
        return config
    }

    fun setConversationMuteConfig(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        config: ConversationMuteConfig
    ): ConversationMuteConfig {
        val key = conversationId.ifBlank { "global_chat_draft" }
        persistMuteConfigInternal(context, key, config)
        syncAndroidNotificationChannel(
            context = context,
            conversationId = key,
            conversationTitle = conversationTitle,
            config = config
        )
        return config
    }

    fun muteConversationForDuration(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        durationCode: String,
        showSilentVisualNotification: Boolean = true,
        vibrateEnabled: Boolean = false
    ): ConversationMuteConfig {
        val nowMs = System.currentTimeMillis()
        val untilMs = when (durationCode.uppercase()) {
            "8H" -> nowMs + 8L * 60L * 60L * 1000L
            "1W" -> nowMs + 7L * 24L * 60L * 60L * 1000L
            else -> -1L
        }
        val normalizedCode = when (durationCode.uppercase()) {
            "8H" -> "8H"
            "1W" -> "1W"
            else -> "ALWAYS"
        }
        val config = ConversationMuteConfig(
            isMuted = true,
            muteUntilTimestamp = untilMs,
            durationCode = normalizedCode,
            showSilentVisualNotification = showSilentVisualNotification,
            vibrateEnabled = vibrateEnabled
        )
        return setConversationMuteConfig(
            context = context,
            conversationId = conversationId,
            conversationTitle = conversationTitle,
            config = config
        )
    }

    fun unmuteConversation(
        context: Context,
        conversationId: String,
        conversationTitle: String
    ): ConversationMuteConfig {
        val existing = getConversationMuteConfig(context, conversationId)
        val unmuted = existing.copy(
            isMuted = false,
            muteUntilTimestamp = 0L,
            durationCode = "NONE"
        )
        return setConversationMuteConfig(
            context = context,
            conversationId = conversationId,
            conversationTitle = conversationTitle,
            config = unmuted
        )
    }

    /**
     * Synchronizes the conversation's mute configuration with the user's real Android phone settings
     * (NotificationManager, NotificationChannel, AudioManager ringer mode, and Do Not Disturb).
     * Also reconciles if the user manually muted/blocked the conversation's channel in Android OS settings.
     */
    fun syncConversationMuteWithPhoneSettings(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): Pair<ConversationMuteConfig, PhoneNotificationSyncState> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        var currentConfig = getConversationMuteConfig(context, key, defaultMuted)
        val channelId = getChannelIdForConversation(key)

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        var isChannelBlockedInSystem = false

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            val existingChannel = try {
                notificationManager.getNotificationChannel(channelId)
            } catch (_: Exception) {
                null
            }

            if (existingChannel == null) {
                syncAndroidNotificationChannel(context, key, conversationTitle, currentConfig)
            } else {
                val channelImportance = existingChannel.importance
                val channelSound = existingChannel.sound
                val channelVibrate = existingChannel.shouldVibrate()
                isChannelBlockedInSystem = channelImportance == NotificationManager.IMPORTANCE_NONE

                val channelIsSilentInOs =
                    channelImportance == NotificationManager.IMPORTANCE_NONE ||
                        channelImportance <= NotificationManager.IMPORTANCE_LOW ||
                        channelSound == null

                val prefsInitialized = try {
                    getPrefs(context).getBoolean(KEY_PREFIX_MUTE_INITIALIZED + key, false)
                } catch (_: Exception) {
                    false
                }

                // If user changed channel importance directly in Android system settings, reconcile app config
                if (prefsInitialized && isChannelBlockedInSystem && !currentConfig.isCurrentlyActive()) {
                    currentConfig = ConversationMuteConfig(
                        isMuted = true,
                        muteUntilTimestamp = -1L,
                        durationCode = "ALWAYS",
                        showSilentVisualNotification = false,
                        vibrateEnabled = channelVibrate
                    )
                    persistMuteConfigInternal(context, key, currentConfig)
                } else if (prefsInitialized && !channelIsSilentInOs && currentConfig.isCurrentlyActive()) {
                    // Ensure the OS channel matches the app's active mute state
                    syncAndroidNotificationChannel(context, key, conversationTitle, currentConfig)
                }
            }
        }

        val syncState = getPhoneNotificationSyncState(
            context = context,
            conversationId = key,
            conversationTitle = conversationTitle,
            defaultMuted = defaultMuted
        )
        return currentConfig to syncState
    }

    fun getPhoneNotificationSyncState(
        context: Context,
        conversationId: String,
        conversationTitle: String = "Konvèsasyon Plaspam",
        defaultMuted: Boolean = false
    ): PhoneNotificationSyncState {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val config = getConversationMuteConfig(context, key, defaultMuted)
        val isConvMuted = config.isCurrentlyActive()
        val channelId = getChannelIdForConversation(key)

        val appNotificationsEnabled = try {
            NotificationManagerCompat.from(context).areNotificationsEnabled()
        } catch (_: Exception) {
            true
        }

        val postNotifGranted = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

        val audioManager = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringerMode = try {
            audioManager?.ringerMode ?: AudioManager.RINGER_MODE_NORMAL
        } catch (_: Exception) {
            AudioManager.RINGER_MODE_NORMAL
        }
        val ringerLabel = when (ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Mòd Silans telefòn"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrasyon sèlman"
            else -> "Son aktif"
        }

        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        val isDndActive = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M && notificationManager != null) {
            try {
                val filter = notificationManager.currentInterruptionFilter
                filter != NotificationManager.INTERRUPTION_FILTER_ALL &&
                    filter != NotificationManager.INTERRUPTION_FILTER_UNKNOWN
            } catch (_: Exception) {
                false
            }
        } else {
            false
        }

        var isChannelBlocked = false
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O && notificationManager != null) {
            try {
                val ch = notificationManager.getNotificationChannel(channelId)
                if (ch != null) {
                    isChannelBlocked = ch.importance == NotificationManager.IMPORTANCE_NONE
                }
            } catch (_: Exception) {}
        }

        val effectiveMuted = isConvMuted ||
            isChannelBlocked ||
            !appNotificationsEnabled ||
            isDndActive ||
            ringerMode == AudioManager.RINGER_MODE_SILENT

        val summary = when {
            !appNotificationsEnabled -> "Notifikasyon bloke nan paramèt telefòn nan"
            isDndActive -> "Mòd 'Pa Deranje' (DND) telefòn nan aktif"
            isChannelBlocked -> "Kanal chat la bloke nan paramèt Android"
            isConvMuted -> "${config.formattedStatusLabel()} • Senkronize ak Android"
            ringerMode == AudioManager.RINGER_MODE_SILENT -> "Telefòn nan sou mòd Silans • Son koupe"
            ringerMode == AudioManager.RINGER_MODE_VIBRATE -> "Telefòn nan sou mòd Vibrasyon • Senkronize"
            else -> "Notifikasyon & son aktif • Senkronize ak telefòn"
        }

        return PhoneNotificationSyncState(
            appNotificationsEnabled = appNotificationsEnabled,
            postNotificationsPermissionGranted = postNotifGranted,
            phoneRingerMode = ringerMode,
            phoneRingerLabel = ringerLabel,
            isDoNotDisturbActive = isDndActive,
            channelId = channelId,
            isChannelBlockedInSystem = isChannelBlocked,
            isConversationMuted = isConvMuted,
            effectiveMuted = effectiveMuted,
            syncSummaryLabel = summary
        )
    }

    /**
     * Opens the Android system notification channel settings for this specific conversation,
     * falling back gracefully to the app-level notification settings screen.
     */
    fun openSystemNotificationSettingsForConversation(
        context: Context,
        conversationId: String,
        conversationTitle: String
    ) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val config = getConversationMuteConfig(context, key)
        syncAndroidNotificationChannel(context, key, conversationTitle, config)
        val channelId = getChannelIdForConversation(key)

        try {
            val intent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                Intent(Settings.ACTION_CHANNEL_NOTIFICATION_SETTINGS).apply {
                    putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                    putExtra(Settings.EXTRA_CHANNEL_ID, channelId)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            } else {
                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = Uri.fromParts("package", context.packageName, null)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val fallbackIntent = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).apply {
                        putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                } else {
                    Intent(Settings.ACTION_SETTINGS).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                }
                context.startActivity(fallbackIntent)
            } catch (_: Exception) {}
        }
    }

    /**
     * Dispatches or suppresses an Android system notification for an incoming conversation message
     * in strict accordance with the conversation's mute configuration and phone settings.
     * Returns true if a notification was posted, or false if suppressed by mute / phone settings.
     */
    fun dispatchIncomingChatNotificationIfAllowed(
        context: Context,
        conversationId: String,
        senderName: String,
        messagePreview: String
    ): Boolean {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val (config, phoneState) = syncConversationMuteWithPhoneSettings(
            context = context,
            conversationId = key,
            conversationTitle = senderName
        )

        if (!phoneState.appNotificationsEnabled || !phoneState.postNotificationsPermissionGranted || phoneState.isChannelBlockedInSystem) {
            return false
        }

        val isMutedNow = config.isCurrentlyActive()
        if (isMutedNow && !config.showSilentVisualNotification) {
            return false
        }

        val channelId = getChannelIdForConversation(key)
        try {
            val priority = if (isMutedNow) {
                NotificationCompat.PRIORITY_LOW
            } else {
                NotificationCompat.PRIORITY_HIGH
            }
            val builder = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.sym_action_chat)
                .setContentTitle(senderName)
                .setContentText(messagePreview)
                .setPriority(priority)
                .setAutoCancel(true)
                .setSilent(isMutedNow || phoneState.isDoNotDisturbActive || phoneState.phoneRingerMode == AudioManager.RINGER_MODE_SILENT)

            if (isMutedNow && !config.vibrateEnabled) {
                builder.setVibrate(longArrayOf(0L))
            }

            NotificationManagerCompat.from(context).notify(key.hashCode(), builder.build())
            return true
        } catch (_: SecurityException) {
            return false
        } catch (_: Exception) {
            return false
        }
    }

    private fun syncAndroidNotificationChannel(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        config: ConversationMuteConfig
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val notificationManager =
            context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val key = conversationId.ifBlank { "global_chat_draft" }
        val safeId = key.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        val channelId = getChannelIdForConversation(key, config)
        val isMutedActive = config.isCurrentlyActive()

        try {
            // Remove inactive mode channels for this conversation so only the active state channel is registered in Android Settings
            val allVariants = listOf(
                "plaspam_chat_conv_${safeId}_active",
                "plaspam_chat_conv_${safeId}_silent",
                "plaspam_chat_conv_${safeId}_muted",
                "gwow_chat_conv_${safeId}_active",
                "gwow_chat_conv_${safeId}_silent",
                "gwow_chat_conv_${safeId}_muted"
            )
            allVariants.filter { it != channelId }.forEach { staleId ->
                try {
                    notificationManager.deleteNotificationChannel(staleId)
                } catch (_: Exception) {}
            }

            val importance = when {
                !isMutedActive -> NotificationManager.IMPORTANCE_HIGH
                config.showSilentVisualNotification -> NotificationManager.IMPORTANCE_LOW
                else -> NotificationManager.IMPORTANCE_MIN
            }

            val channelName = "Chat: ${conversationTitle.ifBlank { "Konvèsasyon Prive" }}"
            val channel = NotificationChannel(channelId, channelName, importance).apply {
                description = if (isMutedActive) {
                    "Notifikasyon an silans (${config.formattedStatusLabel()})"
                } else {
                    "Notifikasyon konvèsasyon prive Plaspam"
                }
                if (isMutedActive) {
                    setSound(null, null)
                    enableVibration(config.vibrateEnabled)
                    if (!config.vibrateEnabled) {
                        vibrationPattern = longArrayOf(0L)
                    }
                } else {
                    val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
                    val audioAttrs = AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_NOTIFICATION_COMMUNICATION_INSTANT)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                        .build()
                    setSound(defaultSoundUri, audioAttrs)
                    enableVibration(true)
                }
            }
            notificationManager.createNotificationChannel(channel)
        } catch (_: Exception) {}
    }

    private fun persistMuteConfigInternal(
        context: Context,
        key: String,
        config: ConversationMuteConfig
    ) {
        memoryMuteConfigCache[key] = config
        _muteConfigsFlow.value = memoryMuteConfigCache.toMap()
        val serialized = listOf(
            config.isMuted.toString(),
            config.muteUntilTimestamp.toString(),
            config.durationCode,
            config.showSilentVisualNotification.toString(),
            config.vibrateEnabled.toString()
        ).joinToString("|")
        try {
            getPrefs(context).edit()
                .putString(KEY_PREFIX_MUTE_CONFIG + key, serialized)
                .putBoolean(KEY_PREFIX_MUTE_INITIALIZED + key, true)
                .apply()
        } catch (_: Exception) {}
    }

    private fun parseMuteConfigString(raw: String, nowMs: Long): ConversationMuteConfig {
        return try {
            val parts = raw.split("|")
            val isMuted = parts.getOrNull(0)?.toBooleanStrictOrNull() ?: false
            val untilMs = parts.getOrNull(1)?.toLongOrNull() ?: 0L
            val code = parts.getOrNull(2)?.ifBlank { "NONE" } ?: "NONE"
            val silentVisual = parts.getOrNull(3)?.toBooleanStrictOrNull() ?: true
            val vibrate = parts.getOrNull(4)?.toBooleanStrictOrNull() ?: false
            if (isMuted && untilMs > 0L && nowMs >= untilMs) {
                ConversationMuteConfig(
                    isMuted = false,
                    muteUntilTimestamp = 0L,
                    durationCode = "NONE",
                    showSilentVisualNotification = silentVisual,
                    vibrateEnabled = vibrate
                )
            } else {
                ConversationMuteConfig(
                    isMuted = isMuted,
                    muteUntilTimestamp = untilMs,
                    durationCode = code,
                    showSilentVisualNotification = silentVisual,
                    vibrateEnabled = vibrate
                )
            }
        } catch (_: Exception) {
            ConversationMuteConfig()
        }
    }

    // ==========================================
    // CONTACT INFO CUSTOMIZATION & BLOCKING
    // ==========================================
    private const val KEY_PREFIX_CONTACT_NICKNAME = "chat_contact_nick_"
    private const val KEY_PREFIX_CONTACT_NOTE = "chat_contact_note_"
    private const val KEY_PREFIX_CONTACT_BLOCKED = "chat_contact_blocked_"

    private val memoryContactCustomCache = mutableStateMapOf<String, ContactCustomInfo>()
    private val _contactCustomInfoFlow = MutableStateFlow<Map<String, ContactCustomInfo>>(emptyMap())
    val contactCustomInfoFlow: StateFlow<Map<String, ContactCustomInfo>> = _contactCustomInfoFlow.asStateFlow()

    fun getContactCustomInfo(context: Context, conversationId: String): ContactCustomInfo {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryContactCustomCache[key]
        if (cached != null) return cached

        val prefs = getPrefs(context)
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
            getPrefs(context).edit()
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
            getPrefs(context).edit()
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

    // ==========================================
    // DELETE ENTIRE CONVERSATION PERSISTENCE
    // ==========================================
    private const val KEY_DELETED_CONVERSATION_IDS = "chat_deleted_conversation_ids"
    private var memoryDeletedConvIdsCache: Set<String>? = null
    private val _deletedConversationIdsFlow = MutableStateFlow<Set<String>>(emptySet())
    val deletedConversationIdsFlow: StateFlow<Set<String>> = _deletedConversationIdsFlow.asStateFlow()

    fun getDeletedConversationIds(context: Context): Set<String> {
        val cached = memoryDeletedConvIdsCache
        if (cached != null) return cached
        val saved = try {
            getPrefs(context).getStringSet(KEY_DELETED_CONVERSATION_IDS, emptySet())?.toSet() ?: emptySet()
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

    /**
     * Permanently deletes the conversation from the active conversation list, cleans up drafts,
     * messages, reactions, favorites, locks, and optionally resets custom wallpaper.
     */
    fun deleteEntireConversation(
        context: Context,
        conversationId: String,
        allMessageIds: Collection<String> = emptyList(),
        resetCustomBackground: Boolean = false
    ): Set<String> {
        val key = conversationId.ifBlank { "global_chat_draft" }
        clearDraft(context, key)
        clearVoiceDraft(context, key, deleteFile = true)
        clearAllConversationMessages(
            context = context,
            conversationId = key,
            allMessageIds = allMessageIds,
            keepLockedMessages = false
        )
        if (resetCustomBackground) {
            resetChatBackground(context, key)
        }

        val currentDeleted = getDeletedConversationIds(context).toMutableSet()
        currentDeleted.add(key)
        val updated = currentDeleted.toSet()
        memoryDeletedConvIdsCache = updated
        _deletedConversationIdsFlow.value = updated
        try {
            getPrefs(context).edit()
                .putStringSet(KEY_DELETED_CONVERSATION_IDS, updated)
                .apply()
        } catch (_: Exception) {}
        return updated
    }

    /**
     * Restores a previously deleted conversation ID when the user starts a fresh conversation
     * with that contact or forwards a new message to them.
     */
    fun restoreDeletedConversation(context: Context, conversationId: String): Set<String> {
        if (conversationId.isBlank()) return getDeletedConversationIds(context)
        val current = getDeletedConversationIds(context).toMutableSet()
        if (current.remove(conversationId)) {
            val updated = current.toSet()
            memoryDeletedConvIdsCache = updated
            _deletedConversationIdsFlow.value = updated
            try {
                getPrefs(context).edit()
                    .putStringSet(KEY_DELETED_CONVERSATION_IDS, updated)
                    .apply()
            } catch (_: Exception) {}
            return updated
        }
        return current
    }

    // ==================== READ RECEIPTS & PRESENCE STATE ====================

    private const val PREF_PREFIX_ONLINE_STATUS = "presence_online_"
    private const val PREF_PREFIX_RECIPIENT_READ_AT = "recipient_read_at_"

    private val memoryOnlineStatusMap = mutableMapOf<String, Boolean>()

    /**
     * Retrieves whether the contact in [conversationId] is connected / online.
     * Checks memory cache, SharedPreferences override, or falls back to [defaultOnline].
     */
    fun getConversationOnlineStatus(context: Context, conversationId: String, defaultOnline: Boolean = true): Boolean {
        if (conversationId.isBlank()) return defaultOnline
        memoryOnlineStatusMap[conversationId]?.let { return it }
        val prefs = getPrefs(context)
        val key = PREF_PREFIX_ONLINE_STATUS + conversationId
        return if (prefs.contains(key)) {
            val saved = prefs.getBoolean(key, defaultOnline)
            memoryOnlineStatusMap[conversationId] = saved
            saved
        } else {
            defaultOnline
        }
    }

    /**
     * Persists the online presence state of the contact in [conversationId].
     */
    fun setConversationOnlineStatus(context: Context, conversationId: String, isOnline: Boolean) {
        if (conversationId.isBlank()) return
        memoryOnlineStatusMap[conversationId] = isOnline
        try {
            getPrefs(context).edit()
                .putBoolean(PREF_PREFIX_ONLINE_STATUS + conversationId, isOnline)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Records the epoch timestamp when the recipient opened and read the conversation.
     */
    fun recordRecipientReadTimestamp(context: Context, conversationId: String, timestamp: Long = System.currentTimeMillis()) {
        if (conversationId.isBlank()) return
        try {
            getPrefs(context).edit()
                .putLong(PREF_PREFIX_RECIPIENT_READ_AT + conversationId, timestamp)
                .apply()
        } catch (_: Exception) {}
    }

    /**
     * Gets the last epoch timestamp when the recipient read the conversation, or 0L if none.
     */
    fun getRecipientReadTimestamp(context: Context, conversationId: String): Long {
        if (conversationId.isBlank()) return 0L
        return try {
            getPrefs(context).getLong(PREF_PREFIX_RECIPIENT_READ_AT + conversationId, 0L)
        } catch (_: Exception) {
            0L
        }
    }
}



