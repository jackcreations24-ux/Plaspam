package com.zoutiw.plaspam.data.local

import android.content.Context
import androidx.compose.runtime.mutableStateMapOf
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

internal object ChatNotificationMuteStoreDelegate {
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

    fun isMutePrefsInitialized(context: Context, key: String): Boolean {
        return try {
            chatDraftPrefs(context).getBoolean(KEY_PREFIX_MUTE_INITIALIZED + key, false)
        } catch (_: Exception) {
            false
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

        val prefs = chatDraftPrefs(context)
        val raw = try {
            prefs.getString(KEY_PREFIX_MUTE_CONFIG + key, null)
        } catch (_: Exception) {
            null
        }

        val config = if (!raw.isNullOrBlank()) {
            parseMuteConfigString(raw, nowMs)
        } else {
            val wasInit = isMutePrefsInitialized(context, key)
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
        ChatAndroidNotificationBridge.syncAndroidNotificationChannel(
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

    fun setConversationMutedInstant(
        context: Context,
        conversationId: String,
        conversationTitle: String,
        muted: Boolean
    ): ConversationMuteConfig {
        return if (muted) {
            muteConversationForDuration(
                context = context,
                conversationId = conversationId,
                conversationTitle = conversationTitle,
                durationCode = "ALWAYS",
                showSilentVisualNotification = true,
                vibrateEnabled = false
            )
        } else {
            unmuteConversation(
                context = context,
                conversationId = conversationId,
                conversationTitle = conversationTitle
            )
        }
    }

    fun persistMuteConfigInternal(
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
            chatDraftPrefs(context).edit()
                .putString(KEY_PREFIX_MUTE_CONFIG + key, serialized)
                .putBoolean(KEY_PREFIX_MUTE_INITIALIZED + key, true)
                .apply()
        } catch (_: Exception) {}
    }

    fun purgeMuteConfig(context: Context, key: String) {
        memoryMuteConfigCache.remove(key)
        _muteConfigsFlow.value = memoryMuteConfigCache.toMap()
        try {
            chatDraftPrefs(context).edit()
                .remove(KEY_PREFIX_MUTE_CONFIG + key)
                .remove(KEY_PREFIX_MUTE_INITIALIZED + key)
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
}
