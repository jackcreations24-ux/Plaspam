package com.zoutiw.plaspam.data.local

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File

internal object ChatDraftStoreDelegate {
    private const val KEY_PREFIX_DRAFT = "chat_draft_"
    private const val KEY_PREFIX_TIMESTAMP = "chat_draft_time_"

    private const val KEY_PREFIX_VOICE_PATH = "chat_voice_draft_path_"
    private const val KEY_PREFIX_VOICE_DUR = "chat_voice_draft_dur_"
    private const val KEY_PREFIX_VOICE_VIEWONCE = "chat_voice_draft_viewonce_"
    private const val KEY_PREFIX_VOICE_EFFECT = "chat_voice_draft_effect_"
    private const val KEY_PREFIX_VOICE_WAVE = "chat_voice_draft_wave_"
    private const val KEY_PREFIX_VOICE_TIME = "chat_voice_draft_time_"

    private const val KEY_PREFIX_CHAT_BG = "chat_bg_spec_"
    private const val KEY_GLOBAL_DEFAULT_CHAT_BG = "chat_bg_global_default"
    private const val KEY_PREFIX_CHAT_BG_DOODLES = "chat_bg_doodles_"

    private val memoryDraftCache = mutableStateMapOf<String, String>()
    private val _draftsFlow = MutableStateFlow<Map<String, String>>(emptyMap())
    val draftsFlow: StateFlow<Map<String, String>> = _draftsFlow.asStateFlow()

    private val memoryVoiceDraftCache = mutableStateMapOf<String, VoiceDraftData>()
    private val _voiceDraftsFlow = MutableStateFlow<Map<String, VoiceDraftData>>(emptyMap())
    val voiceDraftsFlow: StateFlow<Map<String, VoiceDraftData>> = _voiceDraftsFlow.asStateFlow()

    private val memoryChatBgCache = mutableStateMapOf<String, String>()
    private val _chatBackgroundsFlow = MutableStateFlow<Map<String, String>>(emptyMap())
    val chatBackgroundsFlow: StateFlow<Map<String, String>> = _chatBackgroundsFlow.asStateFlow()

    private val memoryChatDoodlesCache = mutableStateMapOf<String, Boolean>()

    fun getDraft(context: Context, conversationId: String): String {
        if (conversationId.isBlank()) return ""
        val cached = memoryDraftCache[conversationId]
        if (cached != null) return cached

        val saved = try {
            chatDraftPrefs(context).getString(KEY_PREFIX_DRAFT + conversationId, "") ?: ""
        } catch (_: Exception) {
            ""
        }
        memoryDraftCache[conversationId] = saved
        return saved
    }

    fun saveDraft(context: Context, conversationId: String, text: String) {
        if (conversationId.isBlank()) return
        if (text.isEmpty()) {
            clearDraft(context, conversationId)
            return
        }

        memoryDraftCache[conversationId] = text
        _draftsFlow.value = memoryDraftCache.toMap()

        try {
            chatDraftPrefs(context).edit()
                .putString(KEY_PREFIX_DRAFT + conversationId, text)
                .putLong(KEY_PREFIX_TIMESTAMP + conversationId, System.currentTimeMillis())
                .apply()
        } catch (_: Exception) {}
    }

    fun clearDraft(context: Context, conversationId: String) {
        if (conversationId.isBlank()) return
        memoryDraftCache.remove(conversationId)
        _draftsFlow.value = memoryDraftCache.toMap()

        try {
            chatDraftPrefs(context).edit()
                .remove(KEY_PREFIX_DRAFT + conversationId)
                .remove(KEY_PREFIX_TIMESTAMP + conversationId)
                .apply()
        } catch (_: Exception) {}
    }

    fun hasDraft(context: Context, conversationId: String): Boolean {
        return getDraft(context, conversationId).isNotEmpty()
    }

    fun getAllDrafts(context: Context): Map<String, String> {
        val result = mutableMapOf<String, String>()
        try {
            val all = chatDraftPrefs(context).all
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

    fun getVoiceDraft(context: Context, conversationId: String): VoiceDraftData? {
        if (conversationId.isBlank()) return null
        val cached = memoryVoiceDraftCache[conversationId]
        if (cached != null) {
            val f = File(cached.filePath)
            if (f.exists() && f.length() > 44L) {
                return cached
            } else {
                clearVoiceDraft(context, conversationId, deleteFile = false)
                return null
            }
        }

        val prefs = chatDraftPrefs(context)
        val path = try {
            prefs.getString(KEY_PREFIX_VOICE_PATH + conversationId, null)
        } catch (_: Exception) {
            null
        } ?: return null

        val audioFile = File(path)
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

    fun saveVoiceDraft(context: Context, conversationId: String, draft: VoiceDraftData) {
        if (conversationId.isBlank() || draft.filePath.isBlank()) return
        val audioFile = File(draft.filePath)
        if (!audioFile.exists() || audioFile.length() <= 44L) return

        memoryVoiceDraftCache[conversationId] = draft
        _voiceDraftsFlow.value = memoryVoiceDraftCache.toMap()

        val waveStr = draft.waveform.joinToString(",") { it.toString() }
        try {
            chatDraftPrefs(context).edit()
                .putString(KEY_PREFIX_VOICE_PATH + conversationId, draft.filePath)
                .putLong(KEY_PREFIX_VOICE_DUR + conversationId, draft.durationMs)
                .putBoolean(KEY_PREFIX_VOICE_VIEWONCE + conversationId, draft.isViewOnce)
                .putString(KEY_PREFIX_VOICE_EFFECT + conversationId, draft.effect)
                .putString(KEY_PREFIX_VOICE_WAVE + conversationId, waveStr)
                .putLong(KEY_PREFIX_VOICE_TIME + conversationId, draft.timestamp)
                .apply()
        } catch (_: Exception) {}
    }

    fun clearVoiceDraft(context: Context, conversationId: String, deleteFile: Boolean = true) {
        if (conversationId.isBlank()) return
        val removed = memoryVoiceDraftCache.remove(conversationId)
        _voiceDraftsFlow.value = memoryVoiceDraftCache.toMap()

        val path = removed?.filePath ?: try {
            chatDraftPrefs(context).getString(KEY_PREFIX_VOICE_PATH + conversationId, null)
        } catch (_: Exception) {
            null
        }

        if (deleteFile && !path.isNullOrBlank()) {
            try {
                val f = File(path)
                if (f.exists()) f.delete()
            } catch (_: Exception) {}
        }

        try {
            chatDraftPrefs(context).edit()
                .remove(KEY_PREFIX_VOICE_PATH + conversationId)
                .remove(KEY_PREFIX_VOICE_DUR + conversationId)
                .remove(KEY_PREFIX_VOICE_VIEWONCE + conversationId)
                .remove(KEY_PREFIX_VOICE_EFFECT + conversationId)
                .remove(KEY_PREFIX_VOICE_WAVE + conversationId)
                .remove(KEY_PREFIX_VOICE_TIME + conversationId)
                .apply()
        } catch (_: Exception) {}
    }

    fun hasVoiceDraft(context: Context, conversationId: String): Boolean {
        return getVoiceDraft(context, conversationId) != null
    }

    fun getChatBackground(context: Context, conversationId: String): String {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryChatBgCache[key]
        if (cached != null && cached.isNotBlank()) return cached

        val prefs = chatDraftPrefs(context)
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
            val prefs = chatDraftPrefs(context)
            val editor = prefs.edit()
                .putString(KEY_PREFIX_CHAT_BG + key, normalized)
            if (applyToAllChats) {
                editor.putString(KEY_GLOBAL_DEFAULT_CHAT_BG, normalized)
                val all = prefs.all
                for ((prefKey, _) in all) {
                    if (prefKey.startsWith(KEY_PREFIX_CHAT_BG)) {
                        editor.putString(prefKey, normalized)
                    }
                }
            }
            editor.apply()
        } catch (_: Exception) {}
    }

    fun resetChatBackground(context: Context, conversationId: String) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        memoryChatBgCache[key] = "preset:default"
        _chatBackgroundsFlow.value = memoryChatBgCache.toMap()
        try {
            chatDraftPrefs(context).edit()
                .remove(KEY_PREFIX_CHAT_BG + key)
                .apply()
        } catch (_: Exception) {}
    }

    fun getChatBackgroundDoodlesEnabled(context: Context, conversationId: String): Boolean {
        val key = conversationId.ifBlank { "global_chat_draft" }
        val cached = memoryChatDoodlesCache[key]
        if (cached != null) return cached

        val enabled = try {
            chatDraftPrefs(context).getBoolean(KEY_PREFIX_CHAT_BG_DOODLES + key, true)
        } catch (_: Exception) {
            true
        }
        memoryChatDoodlesCache[key] = enabled
        return enabled
    }

    fun setChatBackgroundDoodlesEnabled(context: Context, conversationId: String, enabled: Boolean) {
        val key = conversationId.ifBlank { "global_chat_draft" }
        memoryChatDoodlesCache[key] = enabled
        try {
            chatDraftPrefs(context).edit()
                .putBoolean(KEY_PREFIX_CHAT_BG_DOODLES + key, enabled)
                .apply()
        } catch (_: Exception) {}
    }

    fun persistGalleryImageAsChatBackground(
        context: Context,
        conversationId: String,
        sourceUri: Uri
    ): String {
        val safeConvId = conversationId.ifBlank { "global" }.replace(Regex("[^a-zA-Z0-9_-]"), "_")
        var persistedUriStr = sourceUri.toString()
        try {
            val destFile = File(context.filesDir, "chat_bg_${safeConvId}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                destFile.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                persistedUriStr = Uri.fromFile(destFile).toString()
            }
        } catch (_: Exception) {
        }
        val spec = "image:$persistedUriStr"
        saveChatBackground(context, conversationId, spec)
        return spec
    }
}
