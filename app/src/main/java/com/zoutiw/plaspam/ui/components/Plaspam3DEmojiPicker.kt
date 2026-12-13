package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.border
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.style.TextOverflow
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-speed in-memory LRU cache for decoded 3D Emoji Bitmaps from Android Assets.
 */
object EmojiBitmapCache {
    private val cache = object : LruCache<String, ImageBitmap>(120) {}

    fun normalizeAssetPath(rawPath: String): String {
        return rawPath.trim()
            .removePrefix("file:///android_asset/")
            .removePrefix("public/")
            .removePrefix("/")
    }

    fun get(rawPath: String): ImageBitmap? {
        val key = normalizeAssetPath(rawPath)
        return synchronized(cache) { cache.get(key) }
    }

    fun loadOrDecode(context: Context, rawPath: String): ImageBitmap? {
        val cleanPath = normalizeAssetPath(rawPath)
        if (cleanPath.isBlank()) return null
        synchronized(cache) {
            cache.get(cleanPath)?.let { return it }
        }
        return try {
            context.assets.open(cleanPath).use { stream ->
                val bmp = BitmapFactory.decodeStream(stream)?.asImageBitmap()
                if (bmp != null) {
                    synchronized(cache) {
                        cache.put(cleanPath, bmp)
                    }
                }
                bmp
            }
        } catch (oom: OutOfMemoryError) {
            synchronized(cache) { cache.evictAll() }
            null
        } catch (_: Throwable) {
            null
        }
    }
}

/**
 * Renders a 3D Emoji PNG directly from Android assets (`app/src/main/assets/emojis/...`)
 * with instant in-memory LRU caching. Supports synchronous decode for small inline tokens
 * so inline emojis never flicker inside text fields or chat bubbles.
 */
@Composable
fun Plaspam3DEmojiImage(
    filePath: String,
    contentDescription: String,
    size: Dp = 44.dp,
    eagerInlineLoad: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val cleanPath = remember(filePath) { EmojiBitmapCache.normalizeAssetPath(filePath) }
    var bitmap by remember(cleanPath) {
        val cached = EmojiBitmapCache.get(cleanPath)
        val initial = if (cached == null && eagerInlineLoad && cleanPath.isNotBlank()) {
            EmojiBitmapCache.loadOrDecode(context, cleanPath)
        } else {
            cached
        }
        mutableStateOf(initial)
    }

    LaunchedEffect(cleanPath) {
        if (bitmap == null && cleanPath.isNotBlank()) {
            bitmap = withContext(Dispatchers.IO) {
                EmojiBitmapCache.loadOrDecode(context, cleanPath)
            }
        }
    }

    val currentBitmap = bitmap
    if (currentBitmap != null) {
        Image(
            bitmap = currentBitmap,
            contentDescription = contentDescription,
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
    } else {
        Box(
            modifier = modifier
                .size(size)
                .background(
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.08f),
                    CircleShape
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.45f),
                modifier = Modifier.size(size * 0.5f)
            )
        }
    }
}

// ============================================================================
// INLINE 3D EMOJI TOKEN & PUA CHARACTER ENGINE
// Maps each 3D Emoji to a single Private Use Area (PUA) Unicode char (\uE100..\uE4E7)
// so that inside BasicTextField it behaves 100% like a single letter (1-tap Backspace,
// smooth cursor movement, identity OffsetMapping), while converting to/from [3d:id] tags.
// ============================================================================

private const val PUA_START = 0xE100
private const val PUA_END = 0xE5FF
private val EMOJI_3D_TAG_REGEX = Regex("""\[3d:([a-zA-Z0-9_]+)]""", RegexOption.IGNORE_CASE)

fun isPua3DEmojiChar(ch: Char): Boolean = ch.code in PUA_START..PUA_END

fun emojiToInlineChar(emoji: EmojiItem, repository: EmojiRepository): Char {
    val all = repository.getAllEmojis()
    val idx = all.indexOfFirst { it.id == emoji.id }.takeIf { it >= 0 } ?: 0
    return (PUA_START + (idx.coerceIn(0, PUA_END - PUA_START))).toChar()
}

fun resolveEmojiFromInlineChar(ch: Char, repository: EmojiRepository): EmojiItem? {
    if (!isPua3DEmojiChar(ch)) return null
    val idx = ch.code - PUA_START
    val all = repository.getAllEmojis()
    return all.getOrNull(idx)
}

/**
 * Converts any `[3d:emoji_id]` tags in [text] to their 1-character PUA representation
 * for seamless editing inside a text field.
 */
fun convertTagsToInlineChars(text: String, repository: EmojiRepository): String {
    if (!text.contains("[3d:", ignoreCase = true)) return text
    return EMOJI_3D_TAG_REGEX.replace(text) { match ->
        val id = match.groupValues[1]
        val item = repository.getEmojiById(id)
        if (item != null) emojiToInlineChar(item, repository).toString() else ""
    }
}

/**
 * Converts any 1-character PUA tokens in [text] into standard `[3d:emoji_id]` tags
 * when sending/saving a message, comment, or post.
 */
fun normalizeInline3DEmojisForStorage(text: String, repository: EmojiRepository): String {
    val sb = StringBuilder(text.length + 16)
    for (ch in text) {
        if (isPua3DEmojiChar(ch)) {
            val item = resolveEmojiFromInlineChar(ch, repository)
            if (item != null) {
                sb.append("[3d:").append(item.id).append("]")
            }
        } else {
            sb.append(ch)
        }
    }
    return sb.toString()
}

/**
 * Maps a 3D EmojiItem to a corresponding crisp Unicode emoji representation so that
 * text fields (which lack inline composable rendering) display the proper emoji instead
 * of an empty PUA tofu missing-glyph box.
 */
fun getFallbackUnicodeForEmoji(item: EmojiItem): String {
    val id = item.id.lowercase()
    val name = item.name.lowercase()
    return when {
        id.contains("diamond") || name.contains("diamond") || id.contains("crystal") -> "💎"
        id.contains("flaming") || id.contains("heart_on_fire") -> "❤️‍🔥"
        id.contains("fire") || id.contains("flame") || name.contains("fire") -> "🔥"
        id.contains("heart") || id.contains("love") || name.contains("heart") -> "❤️"
        id.contains("star") || name.contains("star") -> "💎"
        id.contains("crown") || name.contains("crown") -> "👑"
        id.contains("laugh") || name.contains("laugh") || id.contains("tears") -> "😂"
        id.contains("kiss") || name.contains("kiss") -> "😘"
        id.contains("cool") || name.contains("sunglasses") -> "😎"
        id.contains("cake") || name.contains("birthday") -> "🎂"
        id.contains("gift") || name.contains("box") -> "🎁"
        id.contains("rose") || name.contains("flower") -> "🌹"
        id.contains("lips") -> "💋"
        id.contains("thumbs_up") || id.contains("like") -> "👍"
        id.contains("peace") || name.contains("victory") -> "✌️"
        id.contains("clap") || name.contains("applause") -> "👏"
        id.contains("bear") || name.contains("teddy") -> "🧸"
        id.contains("bunny") || name.contains("rabbit") -> "🐰"
        id.contains("strawberry") -> "🍓"
        id.contains("coffee") || name.contains("latte") -> "☕"
        id.contains("butterfly") -> "🦋"
        id.contains("bow") || name.contains("ribbon") -> "🎀"
        id.contains("handbag") || name.contains("bag") -> "👜"
        item.category == EmojiCategory.LOVE -> "❤️"
        item.category == EmojiCategory.LUXURY -> "💎"
        item.category == EmojiCategory.GESTURES -> "👍"
        item.category == EmojiCategory.ANIMALS -> "🐾"
        item.category == EmojiCategory.FOOD -> "🍰"
        else -> "💎"
    }
}

/**
 * VisualTransformation that dynamically maps 1-char PUA 3D emojis into crisp standard emojis
 * inside editable text fields, eliminating missing glyphs while maintaining precise cursor offset mapping.
 */
class PuaEmojiVisualTransformation(
    private val repository: EmojiRepository
) : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val original = text.text
        if (!original.any { isPua3DEmojiChar(it) }) {
            return TransformedText(text, OffsetMapping.Identity)
        }

        val transformedBuilder = StringBuilder()
        val originalToTransformed = IntArray(original.length + 1)
        val transformedToOriginal = ArrayList<Int>(original.length * 2)

        var tOffset = 0
        for (i in original.indices) {
            originalToTransformed[i] = tOffset
            val ch = original[i]
            if (isPua3DEmojiChar(ch)) {
                val emojiItem = resolveEmojiFromInlineChar(ch, repository)
                val fallback = if (emojiItem != null) getFallbackUnicodeForEmoji(emojiItem) else "💎"
                for (fc in fallback) {
                    transformedToOriginal.add(i)
                }
                transformedBuilder.append(fallback)
                tOffset += fallback.length
            } else {
                transformedToOriginal.add(i)
                transformedBuilder.append(ch)
                tOffset += 1
            }
        }
        originalToTransformed[original.length] = tOffset
        transformedToOriginal.add(original.length)

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return originalToTransformed[offset.coerceIn(0, original.length)]
            }

            override fun transformedToOriginal(offset: Int): Int {
                return transformedToOriginal[offset.coerceIn(0, transformedToOriginal.size - 1)]
            }
        }

        return TransformedText(AnnotatedString(transformedBuilder.toString()), offsetMapping)
    }
}


/**
 * Deletes the last character or the last `[3d:emoji_id]` / PUA token atomically,
 * so pressing Backspace removes an entire 3D emoji in one tap just like a letter.
 */
fun deleteLastGraphemeOr3DEmoji(text: String, repository: EmojiRepository? = null): String {
    if (text.isEmpty()) return ""
    val trailingTagMatch = Regex("""\s*\[3d:[a-zA-Z0-9_]+]\s*$""", RegexOption.IGNORE_CASE).find(text)
    if (trailingTagMatch != null) {
        return text.removeRange(trailingTagMatch.range)
    }
    return text.dropLast(1)
}

/**
 * Deletes the character or `[3d:emoji_id]` / PUA token immediately before the cursor in [value].
 */
fun deleteBeforeCursorOr3DEmoji(value: TextFieldValue, repository: EmojiRepository? = null): TextFieldValue {
    val text = value.text
    if (text.isEmpty()) return value
    val cursor = value.selection.start.coerceIn(0, text.length)
    if (cursor == 0) return value
    val prefix = text.substring(0, cursor)
    val suffix = text.substring(cursor)
    val updatedPrefix = deleteLastGraphemeOr3DEmoji(prefix, repository)
    return TextFieldValue(
        text = updatedPrefix + suffix,
        selection = TextRange(updatedPrefix.length)
    )
}

/**
 * Inserts a 3D emoji inline as a single PUA character at the current cursor position.
 */
fun insertInline3DEmojiInText(currentText: String, emoji: EmojiItem, repository: EmojiRepository): String {
    val ch = emojiToInlineChar(emoji, repository)
    return currentText + ch
}

fun insertInline3DEmojiInTextFieldValue(
    current: TextFieldValue,
    emoji: EmojiItem,
    repository: EmojiRepository
): TextFieldValue {
    val ch = emojiToInlineChar(emoji, repository).toString()
    val text = current.text
    val sel = current.selection.start.coerceIn(0, text.length)
    val newText = text.substring(0, sel) + ch + text.substring(sel)
    return TextFieldValue(text = newText, selection = TextRange(sel + ch.length))
}

/**
 * Parses text containing either `[3d:emoji_id]` tags or PUA inline characters,
 * returning the stripped plain text (without emoji tokens) and the ordered list of `EmojiItem`s.
 */
fun parseTextAnd3DEmojis(text: String, repository: EmojiRepository): Pair<String, List<EmojiItem>> {
    val emojis = mutableListOf<EmojiItem>()
    val normalized = convertTagsToInlineChars(text, repository)
    val plainBuilder = StringBuilder(normalized.length)
    for (ch in normalized) {
        if (isPua3DEmojiChar(ch)) {
            resolveEmojiFromInlineChar(ch, repository)?.let { emojis.add(it) }
        } else {
            plainBuilder.append(ch)
        }
    }
    return plainBuilder.toString().trim() to emojis
}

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

// ============================================================================
// EXPRESSION-MATCHED 60FPS ANIMATED 3D STICKER ENGINE (FOR SINGLE EMOJI MESSAGES)
// When a user sends a single 3D emoji with no text, it renders as a large 96.dp
// frameless sticker with a rich Lottie-style motion + particle animation matching
// its exact facial expression or object category!
// ============================================================================

enum class EmojiAnimationArchetype {
    HEART_LOVE,       // Rhythmic lub-dub heartbeat + floating mini hearts & pink aura
    LAUGH_JOY,        // Bouncing laugh + playful head tilt & golden joy sparks
    SAD_TEARS,        // Gentle shiver + falling glowing teardrops
    ANGRY_FIRE,       // Rapid fiery shake + rising flame embers
    LUXURY_SPARKLE,   // Weightless levitation + rotating 4-point diamond prism sparkles
    GESTURE_PARTY     // Expressive wave/clap swing + celebratory confetti stars
}

fun resolveEmojiAnimationArchetype(
    filePathOrId: String,
    name: String = ""
): EmojiAnimationArchetype {
    val key = "$filePathOrId $name".lowercase()
    return when {
        key.contains("heart") || key.contains("love") || key.contains("kiss") ||
            key.contains("rose") || key.contains("lips") || key.contains("hug") ||
            key.contains("bunny") || key.contains("teddy") || key.contains("penguin") ||
            key.contains("kitty") || key.contains("panda") -> EmojiAnimationArchetype.HEART_LOVE

        key.contains("cry") || key.contains("sad") || key.contains("plead") ||
            key.contains("broken") -> EmojiAnimationArchetype.SAD_TEARS

        key.contains("angry") || key.contains("fire") || key.contains("flame") ->
            EmojiAnimationArchetype.ANGRY_FIRE

        key.contains("diamond") || key.contains("crystal") || key.contains("crown") ||
            key.contains("ring") || key.contains("butterfly") || key.contains("angel") ||
            key.contains("bow") || key.contains("handbag") || key.contains("car") ||
            key.contains("blossom") || key.contains("clover") -> EmojiAnimationArchetype.LUXURY_SPARKLE

        key.contains("laugh") || key.contains("smile") || key.contains("wink") ||
            key.contains("yummy") || key.contains("cool") || key.contains("star_struck") ||
            key.contains("blush") || key.contains("crazy") || key.contains("think") ||
            key.contains("shush") || key.contains("grimac") || key.contains("unamused") ->
            EmojiAnimationArchetype.LAUGH_JOY

        else -> EmojiAnimationArchetype.GESTURE_PARTY
    }
}

@Composable
fun Animated3DEmojiSticker(
    emojiItem: EmojiItem,
    stickerSize: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    Animated3DEmojiSticker(
        filePath = emojiItem.filePath,
        contentDescription = emojiItem.name,
        size = stickerSize,
        modifier = modifier
    )
}

@Composable
fun Animated3DEmojiSticker(
    filePath: String,
    contentDescription: String,
    size: Dp = 96.dp,
    modifier: Modifier = Modifier
) {
    val archetype = remember(filePath, contentDescription) {
        resolveEmojiAnimationArchetype(filePath, contentDescription)
    }
    val infiniteTransition = rememberInfiniteTransition(label = "3d_emoji_sticker_anim")

    // 1. Primary Scale (lub-dub heartbeat for LOVE, bouncy squash for LAUGH, breathing for LUXURY)
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.14f,
        animationSpec = when (archetype) {
            EmojiAnimationArchetype.HEART_LOVE -> infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1250
                    1.00f at 0 using FastOutSlowInEasing
                    1.18f at 220 using FastOutSlowInEasing
                    0.97f at 420 using FastOutSlowInEasing
                    1.13f at 640 using FastOutSlowInEasing
                    1.00f at 1050 using FastOutSlowInEasing
                    1.00f at 1250
                },
                repeatMode = RepeatMode.Restart
            )
            EmojiAnimationArchetype.LAUGH_JOY -> infiniteRepeatable(
                animation = tween(460, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
            EmojiAnimationArchetype.ANGRY_FIRE -> infiniteRepeatable(
                animation = tween(320, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
            else -> infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            )
        },
        label = "sticker_scale"
    )

    // 2. Rotation / Tilt (waving/clapping swing, laughing tilt, angry shake)
    val rotationZ by infiniteTransition.animateFloat(
        initialValue = when (archetype) {
            EmojiAnimationArchetype.LAUGH_JOY -> -8f
            EmojiAnimationArchetype.GESTURE_PARTY -> -11f
            EmojiAnimationArchetype.ANGRY_FIRE -> -6f
            EmojiAnimationArchetype.SAD_TEARS -> -3f
            else -> -4f
        },
        targetValue = when (archetype) {
            EmojiAnimationArchetype.LAUGH_JOY -> 8f
            EmojiAnimationArchetype.GESTURE_PARTY -> 11f
            EmojiAnimationArchetype.ANGRY_FIRE -> 6f
            EmojiAnimationArchetype.SAD_TEARS -> 3f
            else -> 4f
        },
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = when (archetype) {
                    EmojiAnimationArchetype.ANGRY_FIRE -> 180
                    EmojiAnimationArchetype.LAUGH_JOY -> 380
                    EmojiAnimationArchetype.GESTURE_PARTY -> 520
                    else -> 1300
                },
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sticker_rotation"
    )

    // 3. Vertical Bobbing / Levitation
    val bobOffsetDp by infiniteTransition.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = if (archetype == EmojiAnimationArchetype.LAUGH_JOY) 360 else 950,
                easing = FastOutSlowInEasing
            ),
            repeatMode = RepeatMode.Reverse
        ),
        label = "sticker_bob"
    )

    // 4. Continuous 0..1 phase for Lottie-style expressive particles around the 3D sticker
    val particlePhase by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(1800, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "particle_phase"
    )

    Box(
        modifier = modifier.size(size + 22.dp),
        contentAlignment = Alignment.Center
    ) {
        // Lottie-style expressive particle layer behind & around the 3D object
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = this.size.width / 2f
            val cy = this.size.height / 2f
            val baseR = this.size.minDimension * 0.40f

            when (archetype) {
                EmojiAnimationArchetype.HEART_LOVE -> {
                    // Soft pulsing pink aura + 4 rising mini hearts
                    drawCircle(
                        color = Color(0xFFFF2E93).copy(alpha = 0.14f * (1f - particlePhase * 0.5f)),
                        radius = baseR * (0.85f + particlePhase * 0.35f),
                        center = Offset(cx, cy)
                    )
                    val angles = listOf(-45f, 35f, -135f, 140f)
                    angles.forEachIndexed { idx, deg ->
                        val p = (particlePhase + idx * 0.25f) % 1f
                        val rad = Math.toRadians(deg.toDouble())
                        val dist = baseR * (0.65f + p * 0.45f)
                        val px = cx + (cos(rad) * dist).toFloat()
                        val py = cy + (sin(rad) * dist).toFloat() - (p * 18f)
                        drawCircle(
                            color = Color(0xFFFF4D8D).copy(alpha = (1f - p) * 0.85f),
                            radius = 4.5.dp.toPx() * (1f - p * 0.3f),
                            center = Offset(px, py)
                        )
                    }
                }

                EmojiAnimationArchetype.LAUGH_JOY,
                EmojiAnimationArchetype.GESTURE_PARTY -> {
                    // Celebratory golden & cyan burst sparkles
                    val colors = listOf(Color(0xFFFFD700), Color(0xFF00E5FF), Color(0xFFFF4081), Color(0xFF69F0AE))
                    for (i in 0 until 6) {
                        val p = (particlePhase + i * 0.16f) % 1f
                        val angle = Math.toRadians((i * 60.0) + p * 25.0)
                        val dist = baseR * (0.72f + p * 0.38f)
                        val sx = cx + (cos(angle) * dist).toFloat()
                        val sy = cy + (sin(angle) * dist).toFloat()
                        drawCircle(
                            color = colors[i % colors.size].copy(alpha = (1f - p) * 0.9f),
                            radius = 3.8.dp.toPx() * (1f - p * 0.4f),
                            center = Offset(sx, sy)
                        )
                    }
                }

                EmojiAnimationArchetype.LUXURY_SPARKLE -> {
                    // Four-point diamond prism sparkles around the crystal/crown/butterfly
                    val offsets = listOf(
                        Offset(-baseR * 0.78f, -baseR * 0.62f),
                        Offset(baseR * 0.82f, -baseR * 0.48f),
                        Offset(-baseR * 0.70f, baseR * 0.68f),
                        Offset(baseR * 0.75f, baseR * 0.60f)
                    )
                    offsets.forEachIndexed { idx, off ->
                        val p = kotlin.math.abs(((particlePhase * 2f + idx * 0.35f) % 2f) - 1f)
                        val starR = 7.dp.toPx() * p
                        val sx = cx + off.x
                        val sy = cy + off.y
                        val starPath = Path().apply {
                            moveTo(sx, sy - starR)
                            quadraticTo(sx, sy, sx + starR, sy)
                            quadraticTo(sx, sy, sx, sy + starR)
                            quadraticTo(sx, sy, sx - starR, sy)
                            quadraticTo(sx, sy, sx, sy - starR)
                            close()
                        }
                        drawPath(
                            path = starPath,
                            color = Color(0xFFE0F7FA).copy(alpha = p * 0.95f)
                        )
                    }
                }

                EmojiAnimationArchetype.SAD_TEARS -> {
                    // Falling glowing sky-blue teardrops
                    val xOffsets = listOf(-baseR * 0.48f, baseR * 0.48f)
                    xOffsets.forEachIndexed { idx, dx ->
                        val p = (particlePhase + idx * 0.5f) % 1f
                        val tx = cx + dx
                        val ty = cy + (p * baseR * 0.95f)
                        drawCircle(
                            color = Color(0xFF38BDF8).copy(alpha = (1f - p) * 0.85f),
                            radius = 4.dp.toPx(),
                            center = Offset(tx, ty)
                        )
                    }
                }

                EmojiAnimationArchetype.ANGRY_FIRE -> {
                    // Fiery orange-red glow + rising embers
                    drawCircle(
                        color = Color(0xFFFF5722).copy(alpha = 0.16f),
                        radius = baseR * 0.95f,
                        center = Offset(cx, cy)
                    )
                    for (i in 0 until 4) {
                        val p = (particlePhase + i * 0.25f) % 1f
                        val ex = cx + ((i - 1.5f) * baseR * 0.45f)
                        val ey = cy + baseR * 0.3f - (p * baseR * 1.1f)
                        drawCircle(
                            color = Color(0xFFFF9800).copy(alpha = (1f - p) * 0.9f),
                            radius = 4.dp.toPx() * (1f - p * 0.3f),
                            center = Offset(ex, ey)
                        )
                    }
                }
            }
        }

        // The 3D Glossy Emoji Image with expression-matched 60FPS transform
        Plaspam3DEmojiImage(
            filePath = filePath,
            contentDescription = contentDescription,
            size = size,
            eagerInlineLoad = true,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
                this.rotationZ = rotationZ
                translationY = bobOffsetDp.dp.toPx()
            }
        )
    }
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

/**
 * Redesigned Full-Width Edge-to-Edge 3D Emoji Picker Sheet:
 * - Zero horizontal outer padding (spans edge-to-edge across the screen)
 * - "Klasik & Lottie" tab completely removed (100% dedicated to the new glossy 3D Emoji library)
 * - 5-column airy grid (`GridCells.Fixed(5)`) with NO dark background boxes behind emojis
 * - Displays only unique, cleanly isolated 3D emojis without side-by-side duplicates
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Plaspam3DEmojiPicker(
    onEmojiSelected: (EmojiItem) -> Unit,
    onStickerSelected: ((EmojiItem) -> Unit)? = null,
    onLegacyEmojiSelected: ((String) -> Unit)? = null,
    onLegacyStickerSelected: ((AnimatedSticker) -> Unit)? = null,
    onBackspaceClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val repository = remember { EmojiRepository.getInstance(context) }
    val virtualGiftRepository = remember { com.zoutiw.plaspam.data.repository.VirtualGiftRepository.getInstance(context) }
    val allEmojis by repository.emojis.collectAsState()
    val virtualGifts by virtualGiftRepository.gifts.collectAsState()
    val recentIds by repository.recentEmojiIds.collectAsState()

    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(EmojiCategory.ALL) }
    var selectedVirtualGiftSubCategory by remember { mutableStateOf<com.zoutiw.plaspam.data.model.VirtualGiftCategory?>(null) }

    val virtualGiftById = remember(virtualGifts) {
        virtualGifts.associateBy { it.id }
    }

    val displayedEmojis = remember(searchQuery, selectedCategory, selectedVirtualGiftSubCategory, allEmojis, virtualGifts, recentIds) {
        val base = if (searchQuery.isNotBlank()) {
            repository.searchEmojis(searchQuery, selectedCategory)
        } else {
            repository.getByCategory(selectedCategory)
        }
        if (selectedCategory == EmojiCategory.GIFTS) {
            val subCat = selectedVirtualGiftSubCategory
            val matchingGiftEmojis = virtualGifts
                .filter { subCat == null || it.category == subCat }
                .filter { gift ->
                    if (searchQuery.isBlank()) true
                    else gift.name.contains(searchQuery, ignoreCase = true) ||
                        gift.subtitle.contains(searchQuery, ignoreCase = true) ||
                        gift.keywords.any { it.contains(searchQuery, ignoreCase = true) }
                }
                .map { it.toEmojiItem() }
            if (subCat != null) {
                matchingGiftEmojis
            } else {
                val giftIds = matchingGiftEmojis.map { it.id }.toSet()
                matchingGiftEmojis + base.filter { it.id !in giftIds }
            }
        } else {
            base
        }
    }

    var isSearchFocused by remember { mutableStateOf(false) }
    val sheetShape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp)

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .shadow(
                elevation = 10.dp,
                shape = sheetShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(sheetShape)
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color.White,
                        PlaspamGlassTokens.CoolBorder,
                        Color(0xFFC7D2FE).copy(alpha = 0.65f)
                    )
                ),
                shape = sheetShape
            )
            .testTag("plaspam_3d_emoji_picker"),
        shape = sheetShape,
        color = PlaspamGlassTokens.PrimaryWhite,
        tonalElevation = 0.dp
    ) {
        // ZERO horizontal side padding on the outer Column so the sheet spans edge-to-edge
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.98f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.94f),
                            PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.92f)
                        )
                    )
                )
                .padding(top = 6.dp, bottom = 4.dp)
        ) {
            // Top Row: Precision-Sized 3D Glass Search Capsule (zero vertical clipping) + 3D Glass Backspace Orb
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val searchCapsuleShape = RoundedCornerShape(18.dp)
                val isSearchActive = isSearchFocused || searchQuery.isNotEmpty()

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(36.dp)
                        .shadow(
                            elevation = if (isSearchActive) 3.dp else 1.5.dp,
                            shape = searchCapsuleShape,
                            ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                            spotColor = PlaspamGlassTokens.SoftIndigoShadow
                        )
                        .clip(searchCapsuleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    Color.White,
                                    PlaspamGlassTokens.SubtleIceSurface
                                )
                            ),
                            shape = searchCapsuleShape
                        )
                        .border(
                            width = if (isSearchActive) 1.3.dp else 1.dp,
                            brush = if (isSearchActive) {
                                PlaspamGlassTokens.BrandVioletGradient
                            } else {
                                Brush.verticalGradient(
                                    colors = listOf(
                                        PlaspamGlassTokens.CoolBorder,
                                        Color(0xFFCBD5E1).copy(alpha = 0.75f)
                                    )
                                )
                            },
                            shape = searchCapsuleShape
                        ),
                    contentAlignment = Alignment.CenterStart
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 11.dp, end = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = "Search",
                            modifier = Modifier.size(16.dp),
                            tint = if (isSearchActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary
                        )

                        Spacer(modifier = Modifier.width(7.dp))

                        BasicTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            singleLine = true,
                            textStyle = TextStyle(
                                fontSize = 13.sp,
                                lineHeight = 16.sp,
                                fontWeight = FontWeight.Medium,
                                color = PlaspamGlassTokens.TextPrimary
                            ),
                            cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                            modifier = Modifier
                                .weight(1f)
                                .onFocusChanged { isSearchFocused = it.isFocused }
                                .testTag("emoji_search_input"),
                            decorationBox = { innerTextField ->
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    if (searchQuery.isEmpty()) {
                                        Text(
                                            text = "Chèche emoji 3D (kè, ri, wòz, kado, dyaman...)",
                                            style = TextStyle(
                                                fontSize = 12.5.sp,
                                                lineHeight = 15.sp,
                                                fontWeight = FontWeight.Normal,
                                                color = PlaspamGlassTokens.TextSecondary.copy(alpha = 0.85f)
                                            ),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    innerTextField()
                                }
                            }
                        )

                        if (searchQuery.isNotEmpty()) {
                            Spacer(modifier = Modifier.width(4.dp))
                            Box(
                                modifier = Modifier
                                    .size(22.dp)
                                    .clip(CircleShape)
                                    .background(PlaspamGlassTokens.SubtleIceSurface, CircleShape)
                                    .clickable { searchQuery = "" },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = "Clear",
                                    tint = PlaspamGlassTokens.TextSecondary,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }
                    }
                }

                if (onBackspaceClick != null) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .plaspam3DGlassOrb(elevation = 3.dp)
                            .clickable(onClick = onBackspaceClick)
                            .testTag("emoji_picker_backspace_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Backspace,
                            contentDescription = "Efase",
                            tint = PlaspamGlassTokens.TextSecondary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(5.dp))

            // Edge-to-Edge Horizontal Category Filter Chips with 3D Glass Pill Styling
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("emoji_category_chips_row"),
                contentPadding = PaddingValues(horizontal = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val categories = EmojiCategory.entries.filter { it != EmojiCategory.RECENT || recentIds.isNotEmpty() }
                items(categories) { cat ->
                    val isSelected = selectedCategory == cat
                    Box(
                        modifier = Modifier
                            .height(30.dp)
                            .then(
                                if (isSelected) {
                                    Modifier.plaspam3DGlossyPill(
                                        cornerRadius = 11.dp,
                                        elevation = 4.dp,
                                        gradient = PlaspamGlassTokens.BrandVioletGradient
                                    )
                                } else {
                                    Modifier.plaspam3DFrostedWhitePill(
                                        cornerRadius = 11.dp,
                                        elevation = 1.5.dp
                                    )
                                }
                            )
                            .clickable {
                                selectedCategory = cat
                                if (cat != EmojiCategory.GIFTS) {
                                    selectedVirtualGiftSubCategory = null
                                }
                            }
                            .padding(horizontal = 10.dp)
                            .testTag("emoji_cat_chip_${cat.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = cat.icon,
                                contentDescription = null,
                                tint = if (isSelected) Color.White else PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(13.5.dp)
                            )
                            Text(
                                text = cat.displayNameKreyol,
                                fontSize = 11.5.sp,
                                lineHeight = 14.sp,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                color = if (isSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }
            }

            // Sub-filter row for the 6 official Virtual Gift Categories when EmojiCategory.GIFTS is selected
            if (selectedCategory == EmojiCategory.GIFTS) {
                Spacer(modifier = Modifier.height(4.dp))
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("emoji_virtual_gift_subcategories_row"),
                    contentPadding = PaddingValues(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    item {
                        val isAllGifts = selectedVirtualGiftSubCategory == null
                        Box(
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isAllGifts) Color(0xFF4F46E5) else PlaspamGlassTokens.SubtleIceSurface,
                                    RoundedCornerShape(9.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isAllGifts) Color(0xFF4338CA) else PlaspamGlassTokens.CoolBorder,
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { selectedVirtualGiftSubCategory = null }
                                .padding(horizontal = 9.dp)
                                .testTag("emoji_gift_subcat_all"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "Tout Kado 3D (${virtualGifts.size})",
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isAllGifts) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                    items(com.zoutiw.plaspam.data.model.VirtualGiftCategory.entries) { giftCat ->
                        val isSubSelected = selectedVirtualGiftSubCategory == giftCat
                        Box(
                            modifier = Modifier
                                .height(26.dp)
                                .clip(RoundedCornerShape(9.dp))
                                .background(
                                    if (isSubSelected) Color(giftCat.accentColorHex) else Color.White,
                                    RoundedCornerShape(9.dp)
                                )
                                .border(
                                    1.dp,
                                    if (isSubSelected) Color(giftCat.accentColorHex) else PlaspamGlassTokens.CoolBorder,
                                    RoundedCornerShape(9.dp)
                                )
                                .clickable { selectedVirtualGiftSubCategory = giftCat }
                                .padding(horizontal = 9.dp)
                                .testTag("emoji_gift_subcat_${giftCat.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = giftCat.displayTitle,
                                fontSize = 10.5.sp,
                                fontWeight = if (isSubSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                                color = if (isSubSelected) Color.White else PlaspamGlassTokens.TextPrimary
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            // 5-Column Edge-to-Edge 3D Emoji Grid (No dark cell boxes, airy spacing)
            if (displayedEmojis.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(195.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "Pa gen rezilta pou '$searchQuery'",
                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Eseye mo kle tankou: kè, ri, flè, kristal, zannimo",
                            style = MaterialTheme.typography.bodySmall,
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(5),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(225.dp)
                        .testTag("emoji_3d_grid"),
                    contentPadding = PaddingValues(horizontal = 4.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(displayedEmojis, key = { it.id }) { emojiItem ->
                        val virtualGift = virtualGiftById[emojiItem.id]
                        EmojiGridItem(
                            emoji = emojiItem,
                            coinValue = virtualGift?.coinValue,
                            onClick = {
                                repository.recordRecentEmoji(emojiItem.id)
                                onEmojiSelected(emojiItem)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun EmojiGridItem(
    emoji: EmojiItem,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    coinValue: Int? = null
) {
    // Clean, frameless 3D emoji/gift cell without any dark box behind it
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = ripple(bounded = false, radius = 28.dp),
                onClick = onClick
            )
            .testTag("emoji_item_${emoji.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(52.dp),
            contentAlignment = Alignment.Center
        ) {
            Plaspam3DEmojiImage(
                filePath = emoji.filePath,
                contentDescription = emoji.name,
                size = 48.dp
            )
        }
        if (coinValue != null) {
            Text(
                text = "💎$coinValue",
                fontSize = 9.5.sp,
                lineHeight = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                color = Color(0xFFD97706),
                maxLines = 1
            )
        }
    }
}
