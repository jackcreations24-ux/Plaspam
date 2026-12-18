package com.zoutiw.plaspam.util

/**
 * Shared formatter that converts raw internal message payloads (including chained prefixes like
 * `[fwd_meta:...]`, `[reply_quote:...]`, `[reply_media:...]`, inline `[3d:...]`, and structured
 * document/location/contact payloads) into clean, human-readable conversation list previews.
 */
object ChatMessagePreviewFormatter {

    fun formatConversationLastMessagePreview(
        rawText: String,
        mediaType: String? = null
    ): String {
        var current = rawText.trim()
        var isReply = false
        var isForwarded = false
        var replyMediaType: String? = null

        var changed = true
        var iterations = 0
        while (changed && iterations < 6) {
            changed = false
            iterations++
            when {
                current.startsWith("[fwd_meta:") -> {
                    val closeIdx = current.indexOf(']')
                    if (closeIdx > "[fwd_meta:".length) {
                        isForwarded = true
                        current = current.substring(closeIdx + 1)
                        changed = true
                    }
                }
                current.startsWith("[reply_quote:") -> {
                    val closeIdx = current.indexOf(']')
                    if (closeIdx > "[reply_quote:".length) {
                        isReply = true
                        current = current.substring(closeIdx + 1)
                        changed = true
                    } else {
                        // Guard against malformed or truncated unclosed reply_quote tag
                        isReply = true
                        current = ""
                    }
                }
                current.startsWith("[reply_media:") -> {
                    val closeIdx = current.indexOf(']')
                    if (closeIdx > "[reply_media:".length) {
                        isReply = true
                        val meta = current.substring("[reply_media:".length, closeIdx)
                        replyMediaType = meta.substringBefore("|")
                            .trim()
                            .uppercase()
                            .takeIf { it.isNotBlank() }
                        current = current.substring(closeIdx + 1)
                        changed = true
                    } else {
                        isReply = true
                        current = ""
                    }
                }
            }
        }

        val had3DEmoji = Regex("\\[3d:[^\\]]+\\]").containsMatchIn(current) ||
            current.any { it.code in 0xE000..0xF8FF }

        val stripped3D = current
            .replace(Regex("\\[3d:[^\\]]+\\]"), " ")
            .map { ch -> if (ch.code in 0xE000..0xF8FF) ' ' else ch }
            .joinToString("")
            .replace(Regex("\\s+"), " ")
            .trim()

        val normalizedType = mediaType?.trim()?.uppercase()
        val formattedBody = when (normalizedType) {
            "DOCUMENT" -> stripped3D.substringBefore("|").trim().ifBlank { "📄 Dokiman" }
            "LOCATION" -> {
                val place = stripped3D.substringBefore("|").trim()
                if (place.isNotBlank()) {
                    if (place.startsWith("📍")) place else "📍 $place"
                } else {
                    "📍 Pozisyon"
                }
            }
            "CONTACT" -> {
                val name = stripped3D.substringBefore("|").replace("👤", "").trim()
                if (name.isNotBlank()) "👤 $name" else "👤 Kontak"
            }
            else -> stripped3D
        }

        val resolvedText = if (formattedBody.isNotBlank()) {
            formattedBody
        } else {
            when (normalizedType) {
                "IMAGE", "PHOTO" -> "📷 Foto"
                "VIDEO" -> "🎥 Videyo"
                "AUDIO", "VOICE" -> "🎤 Nòt vwa"
                "DOCUMENT" -> "📄 Dokiman"
                "LOCATION" -> "📍 Pozisyon"
                "CONTACT" -> "👤 Kontak"
                "EMOJI_3D" -> "✨ Emoji 3D"
                else -> when {
                    had3DEmoji -> "✨ Emoji 3D"
                    replyMediaType == "VIDEO" -> "🎥 Videyo"
                    replyMediaType == "IMAGE" -> "📷 Foto"
                    isForwarded -> "Mesaj transfere"
                    else -> if (isReply) "" else "Mesaj"
                }
            }
        }

        return if (isReply) {
            when {
                resolvedText.isBlank() -> "Repons"
                resolvedText.startsWith("Repons:", ignoreCase = true) -> resolvedText
                else -> "Repons: $resolvedText"
            }
        } else {
            resolvedText
        }
    }
}
