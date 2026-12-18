package com.zoutiw.plaspam.data.local

import android.content.Context
import android.content.SharedPreferences
import android.media.AudioManager

internal const val CHAT_DRAFT_PREFS_NAME = "plaspam_chat_drafts_store"

internal fun chatDraftPrefs(context: Context): SharedPreferences {
    val appCtx = context.applicationContext ?: context
    return appCtx.getSharedPreferences(CHAT_DRAFT_PREFS_NAME, Context.MODE_PRIVATE)
}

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
