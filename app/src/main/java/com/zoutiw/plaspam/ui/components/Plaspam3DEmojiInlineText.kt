package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.repository.EmojiRepository

/**
 * Builds an `AnnotatedString` and matching `Map<String, InlineTextContent>` so that 3D emojis
 * render directly inline on the exact same line as words and letters!
 */
@Composable
fun rememberInline3DEmojiAnnotatedContent(
    rawText: String,
    repository: EmojiRepository,
    emojiSizeSp: TextUnit = 21.sp,
    emojiSizeDp: Dp = 21.dp,
    highlightMentionsAndTags: Boolean = false,
    mentionColor: Color = Color(0xFF06B6D4),
    hashtagColor: Color = Color(0xFF1877F2),
    searchHighlightQuery: String = ""
): Pair<AnnotatedString, Map<String, InlineTextContent>> {
    val normalized = remember(rawText) { convertTagsToInlineChars(rawText, repository) }
    val trimmedQuery = searchHighlightQuery.trim()

    return remember(normalized, emojiSizeSp, emojiSizeDp, highlightMentionsAndTags, trimmedQuery) {
        val inlineMap = mutableMapOf<String, InlineTextContent>()
        val appendSegmentWithSearchHighlight: AnnotatedString.Builder.(String, SpanStyle?) -> Unit = { textChunk, baseStyle ->
            if (trimmedQuery.isEmpty() || textChunk.isEmpty()) {
                if (baseStyle != null) {
                    withStyle(baseStyle) { append(textChunk) }
                } else {
                    append(textChunk)
                }
            } else {
                var idx = 0
                while (idx < textChunk.length) {
                    val matchStart = textChunk.indexOf(trimmedQuery, startIndex = idx, ignoreCase = true)
                    if (matchStart < 0) {
                        val rem = textChunk.substring(idx)
                        if (baseStyle != null) withStyle(baseStyle) { append(rem) } else append(rem)
                        break
                    }
                    if (matchStart > idx) {
                        val prefix = textChunk.substring(idx, matchStart)
                        if (baseStyle != null) withStyle(baseStyle) { append(prefix) } else append(prefix)
                    }
                    val matchEnd = (matchStart + trimmedQuery.length).coerceAtMost(textChunk.length)
                    withStyle(
                        SpanStyle(
                            background = Color(0xFFFDE047),
                            color = Color(0xFF0F172A),
                            fontWeight = FontWeight.ExtraBold
                        )
                    ) {
                        append(textChunk.substring(matchStart, matchEnd))
                    }
                    idx = matchEnd
                }
            }
        }
        val annotated = buildAnnotatedString {
            var i = 0
            while (i < normalized.length) {
                val ch = normalized[i]
                if (isPua3DEmojiChar(ch)) {
                    val item = resolveEmojiFromInlineChar(ch, repository)
                    if (item != null) {
                        val inlineKey = "emoji3d_${item.id}"
                        if (!inlineMap.containsKey(inlineKey)) {
                            inlineMap[inlineKey] = InlineTextContent(
                                placeholder = Placeholder(
                                    width = emojiSizeSp,
                                    height = emojiSizeSp,
                                    placeholderVerticalAlign = PlaceholderVerticalAlign.Center
                                )
                            ) {
                                Plaspam3DEmojiImage(
                                    filePath = item.filePath,
                                    contentDescription = item.name,
                                    size = emojiSizeDp,
                                    eagerInlineLoad = true
                                )
                            }
                        }
                        appendInlineContent(inlineKey, ch.toString())
                    }
                    i++
                } else {
                    val start = i
                    while (i < normalized.length && !isPua3DEmojiChar(normalized[i])) {
                        i++
                    }
                    val segment = normalized.substring(start, i)
                    if (highlightMentionsAndTags) {
                        val tokens = segment.split(Regex("(?<=\\s)|(?=\\s)"))
                        for (tok in tokens) {
                            when {
                                tok.startsWith("#") && tok.length > 1 -> {
                                    appendSegmentWithSearchHighlight(
                                        tok,
                                        SpanStyle(color = hashtagColor, fontWeight = FontWeight.SemiBold)
                                    )
                                }
                                tok.startsWith("@") && tok.length > 1 -> {
                                    appendSegmentWithSearchHighlight(
                                        tok,
                                        SpanStyle(color = mentionColor, fontWeight = FontWeight.SemiBold)
                                    )
                                }
                                tok.startsWith("http://") || tok.startsWith("https://") -> {
                                    appendSegmentWithSearchHighlight(
                                        tok,
                                        SpanStyle(color = hashtagColor, fontWeight = FontWeight.Medium)
                                    )
                                }
                                else -> appendSegmentWithSearchHighlight(tok, null)
                            }
                        }
                    } else {
                        appendSegmentWithSearchHighlight(segment, null)
                    }
                }
            }
        }
        annotated to inlineMap
    }
}

/**
 * Renders rich text with inline 3D emojis flowing seamlessly alongside words on the same line,
 * or larger side-by-side 3D emojis when the text contains 2+ emojis and no words.
 */
@Composable
fun InlineRich3DEmojiText(
    text: String,
    style: TextStyle,
    color: Color,
    modifier: Modifier = Modifier,
    inlineEmojiSize: TextUnit? = null,
    maxLines: Int = Int.MAX_VALUE,
    highlightMentionsAndTags: Boolean = false,
    searchHighlightQuery: String = ""
) {
    val context = LocalContext.current
    val repository = remember { EmojiRepository.getInstance(context) }
    val (plainText, emojis) = remember(text) { parseTextAnd3DEmojis(text, repository) }

    val isEmojiOnlyCluster = plainText.isBlank() && emojis.isNotEmpty()
    val inlineSp = inlineEmojiSize ?: if (isEmojiOnlyCluster) 32.sp else 21.sp
    val inlineDp = inlineSp.value.dp

    val (annotated, inlineMap) = rememberInline3DEmojiAnnotatedContent(
        rawText = text,
        repository = repository,
        emojiSizeSp = inlineSp,
        emojiSizeDp = inlineDp,
        highlightMentionsAndTags = highlightMentionsAndTags,
        searchHighlightQuery = searchHighlightQuery
    )

    Text(
        text = annotated,
        inlineContent = inlineMap,
        style = style.copy(
            lineHeight = if (isEmojiOnlyCluster) (inlineSp.value + 6f).sp else maxOf(style.lineHeight.value, 23f).sp
        ),
        color = color,
        textAlign = style.textAlign,
        maxLines = maxLines,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
    )
}

/**
 * Rich Inline 3D Emoji Input Field (WhatsApp / Telegram / iOS grade):
 * Renders 3D emojis directly inline with letters inside the message input box as the user types
 * or selects emojis from the sheet. Pressing Backspace deletes a 3D emoji in a single tap.
 */
@Composable
fun Inline3DEmojiInputField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholderText: String = "",
    placeholder: String = placeholderText,
    placeholderColor: Color? = null,
    textStyle: TextStyle,
    cursorColor: Color = Color.Unspecified,
    cursorBrush: SolidColor? = null,
    inlineEmojiSize: TextUnit = 20.sp,
    modifier: Modifier = Modifier,
    maxLines: Int = 6,
    textFieldTestTag: String? = null
) {
    val context = LocalContext.current
    val repository = remember { EmojiRepository.getInstance(context) }
    val normalizedValue = remember(value) { convertTagsToInlineChars(value, repository) }
    val effectivePlaceholder = placeholder.ifEmpty { placeholderText }
    val effectivePlaceholderColor = placeholderColor ?: MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
    val effectiveCursorBrush = cursorBrush ?: SolidColor(
        if (cursorColor != Color.Unspecified) cursorColor else MaterialTheme.colorScheme.primary
    )

    val (annotated, inlineMap) = rememberInline3DEmojiAnnotatedContent(
        rawText = normalizedValue,
        repository = repository,
        emojiSizeSp = inlineEmojiSize,
        emojiSizeDp = inlineEmojiSize.value.dp
    )

    // VisualTransformation with Identity OffsetMapping so 1 PUA char == 1 cursor step (never crashes!)
    val puaSizingTransformation = remember(inlineEmojiSize) {
        VisualTransformation { original ->
            val styled = buildAnnotatedString {
                for (ch in original.text) {
                    if (isPua3DEmojiChar(ch)) {
                        withStyle(SpanStyle(color = Color.Transparent, fontSize = (inlineEmojiSize.value - 2f).sp)) {
                            append('\u3000') // Ideographic space matching inline emoji width
                        }
                    } else {
                        withStyle(SpanStyle(color = Color.Transparent)) {
                            append(ch)
                        }
                    }
                }
            }
            TransformedText(styled, OffsetMapping.Identity)
        }
    }

    val fieldModifier = if (textFieldTestTag != null) {
        modifier.testTag(textFieldTestTag)
    } else {
        modifier
    }

    BasicTextField(
        value = normalizedValue,
        onValueChange = { updated ->
            onValueChange(updated)
        },
        textStyle = textStyle.copy(
            color = Color.Transparent,
            lineHeight = 22.sp
        ),
        cursorBrush = effectiveCursorBrush,
        visualTransformation = puaSizingTransformation,
        singleLine = false,
        maxLines = maxLines,
        decorationBox = { innerTextField ->
            Box(contentAlignment = Alignment.CenterStart) {
                if (normalizedValue.isEmpty()) {
                    Text(
                        text = effectivePlaceholder,
                        style = textStyle.copy(
                            color = effectivePlaceholderColor
                        )
                    )
                } else {
                    Text(
                        text = annotated,
                        inlineContent = inlineMap,
                        style = textStyle.copy(lineHeight = 22.sp),
                        color = textStyle.color,
                        maxLines = maxLines
                    )
                }
                innerTextField()
            }
        },
        modifier = fieldModifier
    )
}

/**
 * Legacy helper kept for backward compatibility if any screen references `Selected3DEmojisPreviewBar`
 * or `Inline3DEmojisCluster`.
 */
@Composable
fun Selected3DEmojisPreviewBar(
    text: String,
    onRemoveEmojiTag: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    // No-op when inline input rendering is active; kept so callers compile cleanly.
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun Inline3DEmojisCluster(
    emojis: List<EmojiItem>,
    emojiSize: Dp = 40.dp,
    modifier: Modifier = Modifier
) {
    if (emojis.isEmpty()) return
    FlowRow(
        modifier = modifier.padding(top = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        emojis.forEach { item ->
            Plaspam3DEmojiImage(
                filePath = item.filePath,
                contentDescription = item.name,
                size = emojiSize,
                modifier = Modifier.testTag("inline_3d_emoji_${item.id}")
            )
        }
    }
}
