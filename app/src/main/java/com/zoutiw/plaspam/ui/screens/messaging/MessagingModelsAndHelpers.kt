package com.zoutiw.plaspam.ui.screens

import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import com.zoutiw.plaspam.data.local.PlaspamChatStateStore
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.components.encodeQuotedReplyPrefix
import com.zoutiw.plaspam.ui.components.extractForwardedMessagePrefix
import com.zoutiw.plaspam.ui.components.extractQuotedReplyPrefix

sealed class MessagingSubScreen {
    object Conversations : MessagingSubScreen()
    object Contacts : MessagingSubScreen()
    object AddContact : MessagingSubScreen()
    object GroupSelectMembers : MessagingSubScreen()
    data class GroupFinalize(val selectedIds: Set<String>) : MessagingSubScreen()
}

/**
 * Pre-send staged attachment for Private Chat (Document, Audio with live playback preview, or Contact).
 */
sealed class PendingChatAttachment {
    data class Document(
        val uri: Uri,
        val name: String,
        val formattedSize: String,
        val mimeType: String
    ) : PendingChatAttachment()

    data class Audio(
        val uri: Uri,
        val name: String,
        val formattedSize: String
    ) : PendingChatAttachment()

    data class Contact(
        val name: String,
        val phone: String,
        val avatarUrl: String? = null
    ) : PendingChatAttachment()
}

data class ConversationMediaGalleryItem(
    val url: String,
    val type: String,
    val messageId: String = ""
)

data class ReplyMediaPreviewInfo(
    val mediaType: String,
    val mediaUrl: String
)

fun encodeReplyMediaPrefix(mediaType: String, mediaUrl: String, text: String): String {
    val normalizedType = if (mediaType.equals("VIDEO", ignoreCase = true)) "VIDEO" else "IMAGE"
    return "[reply_media:$normalizedType|$mediaUrl]$text"
}

fun extractReplyMediaPrefix(rawText: String): Pair<ReplyMediaPreviewInfo?, String> {
    if (!rawText.startsWith("[reply_media:")) return null to rawText
    val closingBracketIndex = rawText.indexOf(']')
    if (closingBracketIndex <= "[reply_media:".length) return null to rawText
    val metaContent = rawText.substring("[reply_media:".length, closingBracketIndex)
    val pipeIndex = metaContent.indexOf('|')
    if (pipeIndex <= 0 || pipeIndex >= metaContent.length - 1) return null to rawText
    val mediaType = metaContent.substring(0, pipeIndex).trim().uppercase()
    val mediaUrl = metaContent.substring(pipeIndex + 1).trim()
    val cleanText = rawText.substring(closingBracketIndex + 1)
    return ReplyMediaPreviewInfo(mediaType = mediaType, mediaUrl = mediaUrl) to cleanText
}

fun buildReplyTargetSnippet(target: Message): String {
    val clean = extractSearchableMessageText(target)
    if (clean.isNotBlank()) return clean
    return when (target.mediaType?.uppercase()) {
        "IMAGE", "PHOTO" -> "📷 Foto"
        "VIDEO" -> "🎥 Videyo"
        "AUDIO", "VOICE" -> "🎤 Nòt vwa"
        "DOCUMENT" -> "📄 Dokiman"
        "LOCATION" -> "📍 Lokalizasyon"
        "CONTACT" -> "👤 Kontak"
        "EMOJI_3D" -> "✨ Emoji 3D"
        else -> "Mesaj"
    }
}

fun buildReplyBannerPreviewText(target: Message): String {
    val clean = extractSearchableMessageText(target)
        .replace("📷 Foto", "")
        .replace("📸 Foto Kamera", "")
        .replace("📷", "")
        .trim()
    if (clean.isNotBlank()) return clean
    return when (target.mediaType?.uppercase()) {
        "IMAGE", "PHOTO" -> ""
        "VIDEO" -> if (!target.mediaUrl.isNullOrBlank()) "" else "Videyo"
        "AUDIO", "VOICE" -> "Nòt vwa"
        "DOCUMENT" -> "Dokiman"
        "LOCATION" -> "Lokalizasyon"
        "CONTACT" -> "Kontak"
        "EMOJI_3D" -> "Emoji 3D"
        else -> ""
    }
}

fun encodeSyncedReplyPayload(
    replyTarget: Message?,
    partnerDisplayName: String,
    rawBodyText: String
): String {
    if (replyTarget == null) return rawBodyText
    val replyAuthor = if (replyTarget.isOutgoing) {
        "Ou menm"
    } else {
        partnerDisplayName.ifBlank { "Patnè" }
    }
    val replySnippet = buildReplyTargetSnippet(replyTarget)
    val mediaTypeUpper = replyTarget.mediaType?.uppercase()
    val mediaUrl = replyTarget.mediaUrl?.takeIf { it.isNotBlank() }
    val bodyWithOptionalMedia = if ((mediaTypeUpper == "IMAGE" || mediaTypeUpper == "VIDEO") && mediaUrl != null) {
        encodeReplyMediaPrefix(
            mediaType = mediaTypeUpper,
            mediaUrl = mediaUrl,
            text = rawBodyText
        )
    } else {
        rawBodyText
    }
    return encodeQuotedReplyPrefix(
        messageId = replyTarget.id,
        senderName = replyAuthor,
        snippet = replySnippet,
        text = bodyWithOptionalMedia
    )
}

fun extractSearchableMessageText(message: Message): String {
    val (_, withoutFwdPrefix) = extractForwardedMessagePrefix(message.text)
    val (_, withoutQuotePrefix) = extractQuotedReplyPrefix(withoutFwdPrefix)
    val (_, withoutReplyPrefix) = extractReplyMediaPrefix(withoutQuotePrefix)
    val without3DTags = withoutReplyPrefix.replace(Regex("\\[3d:[^\\]]+\\]"), " ")
    val cleanBuilder = StringBuilder(without3DTags.length)
    for (ch in without3DTags) {
        if (ch.code !in 0xE000..0xF8FF) {
            cleanBuilder.append(ch)
        }
    }
    val rawClean = cleanBuilder.toString()
    return when (message.mediaType) {
        "CONTACT" -> {
            val parsedContact = parseContactAttachmentPayload(rawClean, message.mediaUrl)
            "${parsedContact.name} ${parsedContact.phone}".trim()
        }
        "DOCUMENT", "LOCATION" -> rawClean.replace("|", " ")
        else -> rawClean
    }.trim()
}

data class SharedContactPayload(
    val name: String,
    val phone: String,
    val avatarUrl: String? = null
)

fun encodeContactAttachmentPayload(
    name: String,
    phone: String,
    avatarUrl: String? = null
): String {
    val cleanName = name.replace("|", " ").replace("👤", "").trim().ifBlank { "Kontak" }
    val cleanPhone = phone.replace("|", " ").replace("📞", "").trim()
    val cleanAvatar = avatarUrl?.trim()?.takeIf { it.isNotBlank() }
    return if (cleanAvatar != null) {
        "$cleanName|$cleanPhone|$cleanAvatar"
    } else {
        "$cleanName|$cleanPhone"
    }
}

fun parseContactAttachmentPayload(
    rawText: String,
    mediaUrl: String? = null
): SharedContactPayload {
    val parts = rawText.split("|")
    val contactName = parts.getOrNull(0)
        ?.replace("👤", "")
        ?.trim()
        ?.ifBlank { "Kontak" }
        ?: "Kontak"
    val contactPhone = parts.getOrNull(1)
        ?.replace("📞", "")
        ?.trim()
        ?.ifBlank { mediaUrl?.removePrefix("tel:")?.trim().orEmpty() }
        ?: (mediaUrl?.removePrefix("tel:")?.trim().orEmpty())
    val avatarUrl = parts.getOrNull(2)
        ?.trim()
        ?.takeIf { it.isNotBlank() }
    return SharedContactPayload(
        name = contactName,
        phone = contactPhone,
        avatarUrl = avatarUrl
    )
}

fun resolveSharedContactUser(
    name: String,
    phone: String,
    knownUsers: List<User>
): User? {
    val cleanName = name.replace("👤", "").trim()
    val normalizedNameKey = cleanName.lowercase().replace(" ", "").replace(".", "").replace("_", "")
    val cleanDigits = phone.filter { it.isDigit() }

    return knownUsers.find { user ->
        user.name.equals(cleanName, ignoreCase = true) ||
            user.username.equals(cleanName.removePrefix("@"), ignoreCase = true) ||
            (normalizedNameKey.isNotEmpty() &&
                user.username.lowercase().replace(".", "").replace("_", "") == normalizedNameKey) ||
            (cleanDigits.length >= 7 && user.bio.filter { it.isDigit() }.endsWith(cleanDigits))
    }
}

fun resolveSharedContactAvatarUrl(
    name: String,
    phone: String,
    payloadAvatarUrl: String?,
    knownUsers: List<User>
): String? {
    val matchedProfile = resolveSharedContactUser(name = name, phone = phone, knownUsers = knownUsers)
    return matchedProfile?.avatarUrl?.trim()?.takeIf { it.isNotBlank() }
        ?: payloadAvatarUrl?.trim()?.takeIf { it.isNotBlank() }
}

fun resolveOrCreateSharedContactUser(
    name: String,
    phone: String,
    payloadAvatarUrl: String? = null,
    knownUsers: List<User> = emptyList(),
    phoneContacts: List<PlaspamChatStateStore.PhoneContact> = emptyList()
): Pair<User, Boolean> {
    val cleanName = name.replace("👤", "").trim().ifBlank { "Kontak" }
    val cleanPhone = phone.replace("📞", "").trim()
    val cleanDigits = cleanPhone.filter { it.isDigit() }
    val resolvedAvatar = resolveSharedContactAvatarUrl(
        name = cleanName,
        phone = cleanPhone,
        payloadAvatarUrl = payloadAvatarUrl,
        knownUsers = knownUsers
    )

    val existing = resolveSharedContactUser(
        name = cleanName,
        phone = cleanPhone,
        knownUsers = knownUsers
    )
    if (existing != null) {
        val enriched = if (existing.avatarUrl.isBlank() && !resolvedAvatar.isNullOrBlank()) {
            existing.copy(avatarUrl = resolvedAvatar)
        } else {
            existing
        }
        return enriched to false
    }

    val phoneContact = phoneContacts.find {
        it.name.equals(cleanName, ignoreCase = true) ||
            (cleanDigits.isNotEmpty() && it.phoneNumber.filter { c -> c.isDigit() } == cleanDigits)
    }
    val slug = cleanName.lowercase().replace(Regex("[^a-z0-9]+"), "_").trim('_')
    val deterministicId = if (cleanDigits.isNotEmpty()) {
        "contact_$cleanDigits"
    } else {
        "contact_${slug.ifBlank { kotlin.math.abs(cleanName.hashCode()).toString() }}"
    }
    val effectivePhone = phoneContact?.phoneNumber ?: cleanPhone
    val newUser = User(
        id = deterministicId,
        name = cleanName,
        username = slug.ifBlank { deterministicId },
        avatarUrl = resolvedAvatar.orEmpty(),
        bio = if (effectivePhone.isNotBlank()) "Manm Plaspam · $effectivePhone" else "Manm Plaspam",
        isVerified = false
    )
    return newUser to true
}

fun buildSearchHighlightedAnnotatedString(
    text: String,
    query: String,
    highlightBackground: Color = Color(0xFFFDE047),
    highlightTextColor: Color = Color(0xFF0F172A)
): AnnotatedString {
    val trimmedQuery = query.trim()
    if (trimmedQuery.isEmpty() || text.isEmpty()) {
        return AnnotatedString(text)
    }
    return buildAnnotatedString {
        var searchStart = 0
        while (searchStart < text.length) {
            val matchIndex = text.indexOf(trimmedQuery, startIndex = searchStart, ignoreCase = true)
            if (matchIndex < 0) {
                append(text.substring(searchStart))
                break
            }
            if (matchIndex > searchStart) {
                append(text.substring(searchStart, matchIndex))
            }
            val matchEnd = (matchIndex + trimmedQuery.length).coerceAtMost(text.length)
            withStyle(
                SpanStyle(
                    background = highlightBackground,
                    color = highlightTextColor,
                    fontWeight = FontWeight.ExtraBold
                )
            ) {
                append(text.substring(matchIndex, matchEnd))
            }
            searchStart = matchEnd
        }
    }
}
