package com.zoutiw.plaspam.ui.components

import androidx.compose.ui.graphics.Color
import com.zoutiw.plaspam.data.model.EmojiItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Represents a selectable 3D emoji reaction for a Post in the Feed.
 */
data class PostReactionOption(
    val id: String,
    val label: String,
    val filePath: String,
    val accentHex: Long
) {
    val accentColor: Color
        get() = Color(accentHex)
}

/**
 * Reactive store for per-post custom emoji reactions selected via the long-press picker overlay
 * or quick tap, synchronized with the existing Like system.
 */
object PostReactionStore {
    val defaultQuickReactions: List<PostReactionOption> = listOf(
        PostReactionOption(
            id = "gestures_thumbs_up_gloss_001",
            label = "Renmen",
            filePath = "emojis/gestures/thumbs_up_gloss_standard_001.png",
            accentHex = 0xFF1877F2
        ),
        PostReactionOption(
            id = "love_ruby_red_heart_001",
            label = "Adore",
            filePath = "emojis/love/ruby_red_heart_standard_001.png",
            accentHex = 0xFFE11D48
        ),
        PostReactionOption(
            id = "emotions_laughing_tears_001",
            label = "Ri",
            filePath = "emojis/emotions/laughing_tears_standard_001.png",
            accentHex = 0xFFD97706
        ),
        PostReactionOption(
            id = "entertainment_blazing_hype_fire_002",
            label = "Dife",
            filePath = "emojis/entertainment/blazing_hype_fire_standard_002.png",
            accentHex = 0xFFEA580C
        ),
        PostReactionOption(
            id = "gestures_clapping_applause_005",
            label = "Bravo",
            filePath = "emojis/gestures/clapping_applause_standard_005.png",
            accentHex = 0xFF059669
        ),
        PostReactionOption(
            id = "emotions_star_struck_016",
            label = "Wòw",
            filePath = "emojis/emotions/star_struck_standard_016.png",
            accentHex = 0xFF7C3AED
        )
    )

    private val _reactionsMap = MutableStateFlow<Map<String, PostReactionOption>>(emptyMap())
    val reactionsMap: StateFlow<Map<String, PostReactionOption>> = _reactionsMap.asStateFlow()

    fun setReaction(postId: String, option: PostReactionOption) {
        val updated = _reactionsMap.value.toMutableMap()
        updated[postId] = option
        _reactionsMap.value = updated
    }

    fun clearReaction(postId: String) {
        if (_reactionsMap.value.containsKey(postId)) {
            val updated = _reactionsMap.value.toMutableMap()
            updated.remove(postId)
            _reactionsMap.value = updated
        }
    }

    fun clearAllForTesting() {
        _reactionsMap.value = emptyMap()
    }

    fun fromEmojiItem(item: EmojiItem): PostReactionOption {
        defaultQuickReactions.find {
            it.id.equals(item.id, ignoreCase = true) ||
                it.filePath.equals(item.filePath, ignoreCase = true)
        }?.let { return it }

        val key = "${item.id} ${item.name}".lowercase()
        val (label, hex) = when {
            key.contains("heart") || key.contains("love") || key.contains("kiss") || key.contains("rose") ->
                "Adore" to 0xFFE11D48L
            key.contains("laugh") || key.contains("tears") || key.contains("smile") ->
                "Ri" to 0xFFD97706L
            key.contains("fire") || key.contains("flame") || key.contains("hype") ->
                "Dife" to 0xFFEA580CL
            key.contains("clap") || key.contains("applause") || key.contains("peace") ->
                "Bravo" to 0xFF059669L
            key.contains("thumbs_up") || key.contains("like") ->
                "Renmen" to 0xFF1877F2L
            key.contains("star") || key.contains("crown") || key.contains("diamond") || key.contains("crystal") ->
                "Wòw" to 0xFF7C3AEDL
            else -> {
                val shortName = item.name.split(" ").firstOrNull()?.take(8)?.ifBlank { "Reyaksyon" } ?: "Reyaksyon"
                shortName to 0xFF4F46E5L
            }
        }
        return PostReactionOption(
            id = item.id,
            label = label,
            filePath = item.filePath,
            accentHex = hex
        )
    }
}

/**
 * Developer Launch & Feature Announcement Store for the Futuristic Audio Capsule ("Kapsil Odyo Fitiris 2.0").
 * Allows the platform developer to announce, preview, and toggle the official "Nouvo Fonksyon"
 * launch badge and release notes across Audio Posts when the platform takes off.
 */
object SonicAudioAnnouncementStore {
    private val _isAnnouncementBannerEnabled = MutableStateFlow(true)
    val isAnnouncementBannerEnabled: StateFlow<Boolean> = _isAnnouncementBannerEnabled.asStateFlow()

    private val _launchVersionTag = MutableStateFlow("SONIC AI 2.0 • NOUVO FONKSYON")
    val launchVersionTag: StateFlow<String> = _launchVersionTag.asStateFlow()

    fun setAnnouncementBannerEnabled(enabled: Boolean) {
        _isAnnouncementBannerEnabled.value = enabled
    }

    fun resetForTesting() {
        _isAnnouncementBannerEnabled.value = true
    }
}

internal fun truncateRawCaptionPreserving3DTokens(raw: String, maxVisibleChars: Int): String {
    val tokenRegex = Regex("""\[3d:([a-zA-Z0-9_]+)]""")
    val sb = StringBuilder()
    var visibleCount = 0
    var cursor = 0
    for (match in tokenRegex.findAll(raw)) {
        if (match.range.first > cursor) {
            val plainSegment = raw.substring(cursor, match.range.first)
            for (ch in plainSegment) {
                if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
                sb.append(ch)
                visibleCount++
            }
        }
        if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
        sb.append(match.value)
        visibleCount++
        cursor = match.range.last + 1
    }
    if (cursor < raw.length) {
        val remaining = raw.substring(cursor)
        for (ch in remaining) {
            if (visibleCount >= maxVisibleChars) return sb.toString().trimEnd()
            sb.append(ch)
            visibleCount++
        }
    }
    return sb.toString()
}

/**
 * Format relative timestamps (e.g., "2h", "15m", "1j", "kounye a")
 */
fun formatRelativeTimestamp(timestamp: Long): String {
    val now = System.currentTimeMillis()
    val diff = (now - timestamp).coerceAtLeast(0L)
    if (diff < 60_000L) return "kounye a"
    val minutes = diff / 60_000L
    if (minutes < 60) return "${minutes}m"
    val hours = minutes / 60
    if (hours < 24) return "${hours}h"
    val days = hours / 24
    if (days < 7) return "${days}j"
    val weeks = days / 7
    return "${weeks}sm"
}

/**
 * Format numeric counts into human-readable compact notation (e.g. 1.2K, 2.4M)
 */
fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0).replace(".0M", "M")
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0).replace(".0K", "K")
        else -> count.toString()
    }
}

/**
 * Format media duration in minutes:seconds
 */
fun formatDuration(ms: Long): String {
    if (ms <= 0L) return "0:00"
    val totalSec = ms / 1000
    val min = totalSec / 60
    val sec = totalSec % 60
    return String.format("%d:%02d", min, sec)
}
