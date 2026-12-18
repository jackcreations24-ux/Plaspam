package com.zoutiw.plaspam.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextDecoration

/**
 * Smart Hashtag (#) & Mention (@) item for Status Studio.
 */
data class SmartStatusTagItem(
    val token: String,
    val isMention: Boolean,
    val badgeLabel: String,
    val keywords: List<String>,
    val accentHex: Long
)

val SmartStatusTagCatalog = listOf(
    // Smart Hashtags (#)
    SmartStatusTagItem("#Plaspam", false, "🔥 24.5k", listOf("plaspam", "app", "estati", "nouvo", "kominote"), 0xFF38BDF8),
    SmartStatusTagItem("#KreyatèVIP", false, "👑 VIP", listOf("vip", "kreyate", "kado", "rekonpans", "elit", "pro"), 0xFFF59E0B),
    SmartStatusTagItem("#TechAyiti", false, "⚡ Tandans", listOf("tech", "kod", "code", "dev", "android", "compose", "ai", "pwoje"), 0xFF22D3EE),
    SmartStatusTagItem("#VibeMizik", false, "🎵 Beat", listOf("mizik", "son", "odyo", "beat", "konpa", "vibe", "chante"), 0xFFEC4899),
    SmartStatusTagItem("#Inovasyon", false, "🚀 18.2k", listOf("ide", "inovasyon", "lansman", "futur", " solisyon", "kreyativite"), 0xFF818CF8),
    SmartStatusTagItem("#BiznisPro", false, "💼 Biznis", listOf("biznis", "saas", "kliyan", "sikse", "lajan", " kwasans", "travay"), 0xFF10B981),
    SmartStatusTagItem("#Motivasyon", false, "🔥 ChakJou", listOf("motivasyon", "disiplin", "fos", " objektif", "vizyon", "kontinye"), 0xFFF97316),
    SmartStatusTagItem("#DesignUI", false, "🎨 Studio", listOf("design", "ui", "ux", "koule", "foto", "videyo", "bel"), 0xFFA855F7),
    SmartStatusTagItem("#LansmanOfisyèl", false, "📢 Live", listOf("lansman", "anons", "ofisyel", "nouvel", "deploye"), 0xFFFBBF24),
    SmartStatusTagItem("#SiksèJodia", false, "Top", listOf("sikse", "jodia", "laviktwa", " rekonesans", "benediksyon"), 0xFF34D399),
    // Smart Mentions (@)
    SmartStatusTagItem("@PlaspamOfficial", true, "✓ Ofisyèl", listOf("plaspam", "app", "ofisyel", "ekip", "studio"), 0xFF38BDF8),
    SmartStatusTagItem("@JeanTech", true, "👨‍💻 Lead Dev", listOf("tech", "kod", "code", "dev", "android", "jean", "achitekti"), 0xFF6366F1),
    SmartStatusTagItem("@MarieDesign", true, "🎨 UI/UX Pro", listOf("design", "ui", "ux", "marie", "koule", "foto", "art"), 0xFFEC4899),
    SmartStatusTagItem("@AlexBeats", true, "🎧 Pwodiktè", listOf("mizik", "son", "odyo", "beat", "alex", "vwa"), 0xFFF59E0B),
    SmartStatusTagItem("@SophieVIP", true, "💎 Ambassadeur", listOf("vip", "kado", "sophie", "luks", "rekonpans"), 0xFFA855F7),
    SmartStatusTagItem("@KominotePlaspam", true, "🌍 Tout Moun", listOf("kominote", "tout", "zanmi", "gwoup", "pataje", "plaspam"), 0xFF10B981),
    SmartStatusTagItem("@KreyatèPro", true, "⚡ Kreyatè", listOf("kreyate", "pro", "video", "vwa", "estati"), 0xFF22D3EE),
    SmartStatusTagItem("@ToutZanmi", true, "👥 Kontak", listOf("zanmi", "kontak", "fanmi", "ekip"), 0xFFF43F5E)
)

internal val SmartTagRegex = Regex("(#[A-Za-z0-9_À-ÿ]+|@[A-Za-z0-9_À-ÿ]+)")

/**
 * Highlights #Hashtags and @Mentions with luminous accent styling inside Status Preview & Feed.
 */
fun buildStatusSmartStyledText(
    rawText: String,
    hashtagColor: Color = Color(0xFF7DD3FC),
    mentionColor: Color = Color(0xFFFDE047)
): AnnotatedString {
    if (rawText.isEmpty()) return AnnotatedString("")
    return buildAnnotatedString {
        append(rawText)
        SmartTagRegex.findAll(rawText).forEach { matchResult ->
            val token = matchResult.value
            val isMention = token.startsWith("@")
            addStyle(
                style = SpanStyle(
                    color = if (isMention) mentionColor else hashtagColor,
                    fontWeight = FontWeight.ExtraBold,
                    textDecoration = if (isMention) TextDecoration.Underline else TextDecoration.None
                ),
                start = matchResult.range.first,
                end = matchResult.range.last + 1
            )
        }
    }
}

@Composable
fun rememberStatusSmartTagVisualTransformation(
    hashtagColor: Color = Color(0xFF7DD3FC),
    mentionColor: Color = Color(0xFFFDE047)
): VisualTransformation {
    return remember(hashtagColor, mentionColor) {
        VisualTransformation { text ->
            TransformedText(
                text = buildStatusSmartStyledText(
                    rawText = text.text,
                    hashtagColor = hashtagColor,
                    mentionColor = mentionColor
                ),
                offsetMapping = OffsetMapping.Identity
            )
        }
    }
}

/**
 * Smart insertion/completion of a #Hashtag or @Mention token into the status content.
 * - If the user is currently typing a trailing `#prefix` or `@prefix`, it completes that token in-place.
 * - If the token is already present in `currentText`, tapping it removes it cleanly.
 * - Otherwise, appends the token cleanly with spacing.
 */
fun applySmartStatusTagToken(currentText: String, token: String, maxLength: Int = 500): String {
    val trimmed = currentText.trimEnd()
    val lastSpaceIdx = currentText.lastIndexOfAny(charArrayOf(' ', '\n', '\t'))
    val trailingWord = if (lastSpaceIdx == -1) currentText else currentText.substring(lastSpaceIdx + 1)

    // 1. Check if user is actively typing an incomplete # or @ prefix at the end
    if ((trailingWord.startsWith("#") || trailingWord.startsWith("@")) &&
        !trailingWord.equals(token, ignoreCase = true) &&
        token.startsWith(trailingWord.first())
    ) {
        val prefixPart = if (lastSpaceIdx == -1) "" else currentText.substring(0, lastSpaceIdx + 1)
        val completed = "$prefixPart$token "
        return if (completed.length <= maxLength) completed else currentText
    }

    // 2. Toggle off if already present as a full token
    val existingRegex = Regex("(?<=^|\\s)${Regex.escape(token)}(?=\\s|$)", RegexOption.IGNORE_CASE)
    if (existingRegex.containsMatchIn(currentText)) {
        return currentText.replace(existingRegex, "").replace(Regex("\\s{2,}"), " ").trim()
    }

    // 3. Append cleanly
    val separator = if (trimmed.isEmpty()) "" else " "
    val candidate = "$trimmed$separator$token"
    return if (candidate.length <= maxLength) candidate else currentText
}
