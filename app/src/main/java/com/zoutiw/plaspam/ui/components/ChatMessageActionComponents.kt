package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp

data class ForwardedMessageMeta(
    val bgSpec: String,
    val originalSenderName: String
)

data class QuotedReplyMessageMeta(
    val messageId: String,
    val senderName: String,
    val snippet: String
)

fun encodeForwardedMessagePrefix(
    bgSpec: String,
    originalSenderName: String,
    text: String
): String {
    val (_, strippedExistingFwd) = extractForwardedMessagePrefix(text)
    val safeBg = bgSpec.ifBlank { "preset:default" }.replace("|", "").replace("]", "")
    val safeSender = originalSenderName.ifBlank { "Plaspam" }.replace("|", " ").replace("]", "")
    return "[fwd_meta:$safeBg|$safeSender]$strippedExistingFwd"
}

fun extractForwardedMessagePrefix(rawText: String): Pair<ForwardedMessageMeta?, String> {
    if (!rawText.startsWith("[fwd_meta:")) return null to rawText
    val closingBracket = rawText.indexOf(']')
    if (closingBracket <= "[fwd_meta:".length) return null to rawText
    val metaStr = rawText.substring("[fwd_meta:".length, closingBracket)
    val parts = metaStr.split("|")
    val bgSpec = parts.getOrNull(0)?.trim().orEmpty().ifBlank { "preset:default" }
    val senderName = parts.getOrNull(1)?.trim().orEmpty().ifBlank { "Kontak" }
    val cleanBody = rawText.substring(closingBracket + 1)
    return ForwardedMessageMeta(bgSpec = bgSpec, originalSenderName = senderName) to cleanBody
}

fun encodeQuotedReplyPrefix(
    messageId: String,
    senderName: String,
    snippet: String,
    text: String
): String {
    val safeId = messageId.replace("|", "").replace("]", "")
    val safeSender = senderName.replace("|", " ").replace("]", "")
    val safeSnippet = snippet
        .replace(Regex("\\[3d:[^\\]]+\\]"), " ")
        .replace("|", " ")
        .replace("]", "")
        .replace("\n", " ")
        .trim()
        .take(90)
        .ifBlank { "Mesaj medya" }
    return "[reply_quote:$safeId|$safeSender|$safeSnippet]$text"
}

fun extractQuotedReplyPrefix(rawText: String): Pair<QuotedReplyMessageMeta?, String> {
    if (!rawText.startsWith("[reply_quote:")) return null to rawText
    val closingBracket = rawText.indexOf(']')
    if (closingBracket <= "[reply_quote:".length) return null to rawText
    val metaStr = rawText.substring("[reply_quote:".length, closingBracket)
    val parts = metaStr.split("|")
    if (parts.size < 3) return null to rawText
    val msgId = parts[0].trim()
    val sender = parts[1].trim()
    val snippet = parts.subList(2, parts.size).joinToString(" ").trim()
    val cleanBody = rawText.substring(closingBracket + 1)
    return QuotedReplyMessageMeta(
        messageId = msgId,
        senderName = sender,
        snippet = snippet
    ) to cleanBody
}

@Composable
fun CurvedTurnArrowIcon(
    turnLeft: Boolean,
    tint: Color,
    modifier: Modifier = Modifier.size(19.dp)
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val strokePx = 2.1.dp.toPx()
        val path = Path()
        val headPath = Path()

        if (turnLeft) {
            val tipX = w * 0.16f
            val tipY = h * 0.36f
            headPath.moveTo(tipX + w * 0.26f, tipY - h * 0.22f)
            headPath.lineTo(tipX, tipY)
            headPath.lineTo(tipX + w * 0.26f, tipY + h * 0.22f)

            path.moveTo(tipX + w * 0.04f, tipY)
            path.cubicTo(
                w * 0.62f, tipY,
                w * 0.88f, h * 0.38f,
                w * 0.82f, h * 0.82f
            )
        } else {
            val tipX = w * 0.84f
            val tipY = h * 0.36f
            headPath.moveTo(tipX - w * 0.26f, tipY - h * 0.22f)
            headPath.lineTo(tipX, tipY)
            headPath.lineTo(tipX - w * 0.26f, tipY + h * 0.22f)

            path.moveTo(tipX - w * 0.04f, tipY)
            path.cubicTo(
                w * 0.38f, tipY,
                w * 0.12f, h * 0.38f,
                w * 0.18f, h * 0.82f
            )
        }

        drawPath(
            path = path,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        drawPath(
            path = headPath,
            color = tint,
            style = Stroke(width = strokePx, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}
