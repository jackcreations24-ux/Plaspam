package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.BitmapFactory
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.EmojiCategory
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.data.repository.EmojiRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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
