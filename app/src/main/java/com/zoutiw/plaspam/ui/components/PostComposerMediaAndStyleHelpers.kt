package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import java.io.File

/**
 * Copies a picker URI into internal app storage so media remains accessible across lifecycles.
 */
fun copyPickerUriToInternalStorage(context: Context, uri: Uri, isVideo: Boolean): String {
    val raw = uri.toString()
    if (raw.startsWith("file://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://") ||
        raw.contains("chat_camera_video_", ignoreCase = true) ||
        uri.authority?.contains(context.packageName, ignoreCase = true) == true
    ) {
        return raw
    }
    return try {
        val ext = if (isVideo) "mp4" else "jpg"
        val sharedMediaDir = File(context.filesDir, "shared_media").apply { mkdirs() }
        val destFile = File(sharedMediaDir, "plaspam_media_${System.currentTimeMillis()}.$ext")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (destFile.exists() && destFile.length() > 0L) {
            Uri.fromFile(destFile).toString()
        } else {
            raw
        }
    } catch (_: Exception) {
        raw
    }
}

fun copyAudioUriToInternalStorage(context: Context, uri: Uri): String {
    val raw = uri.toString()
    if (raw.startsWith("file://") ||
        raw.startsWith("http://") ||
        raw.startsWith("https://") ||
        uri.authority?.contains(context.packageName, ignoreCase = true) == true
    ) {
        return raw
    }
    return try {
        val sharedMediaDir = File(context.filesDir, "shared_media").apply { mkdirs() }
        val destFile = File(sharedMediaDir, "plaspam_audio_${System.currentTimeMillis()}.m4a")
        context.contentResolver.openInputStream(uri)?.use { input ->
            destFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        if (destFile.exists() && destFile.length() > 0L) {
            Uri.fromFile(destFile).toString()
        } else {
            raw
        }
    } catch (_: Exception) {
        raw
    }
}

/**
 * Detects whether a video is in Portrait orientation (vertical aspect ratio).
 * Handles device rotation metadata (90° / 270°) and aspect ratio calculation.
 */
fun detectVideoOrientation(context: Context, videoUriString: String): Boolean {
    if (videoUriString.isBlank()) return false
    val strippedThumb = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(videoUriString)
    val cleanUriStr = strippedThumb.substringBefore("#")
    var retriever: MediaMetadataRetriever? = null
    return try {
        val uri = Uri.parse(cleanUriStr)
        retriever = MediaMetadataRetriever()
        when {
            cleanUriStr.startsWith("file://") -> {
                val path = uri.path
                if (!path.isNullOrBlank() && File(path).exists()) {
                    retriever.setDataSource(path)
                } else {
                    retriever.setDataSource(context, uri)
                }
            }
            cleanUriStr.startsWith("content://") || cleanUriStr.startsWith("android.resource://") -> {
                retriever.setDataSource(context, uri)
            }
            cleanUriStr.startsWith("http://") || cleanUriStr.startsWith("https://") -> {
                retriever.setDataSource(cleanUriStr, HashMap<String, String>())
            }
            else -> {
                retriever.setDataSource(context, uri)
            }
        }

        val widthStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_WIDTH)
        val heightStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
        val rotationStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_ROTATION)

        var width = widthStr?.toIntOrNull() ?: 0
        var height = heightStr?.toIntOrNull() ?: 0
        val rotation = rotationStr?.toIntOrNull() ?: 0

        if (width <= 0 || height <= 0) {
            val frame = try {
                retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            } catch (_: Exception) {
                null
            }
            if (frame != null) {
                width = frame.width
                height = frame.height
            }
        }

        val effectiveWidth = if ((rotation == 90 || rotation == 270) && width > 0 && height > 0) height else width
        val effectiveHeight = if ((rotation == 90 || rotation == 270) && width > 0 && height > 0) width else height

        if (effectiveWidth > 0 && effectiveHeight > 0) {
            effectiveHeight > effectiveWidth
        } else {
            cleanUriStr.contains("portrait", ignoreCase = true) ||
                cleanUriStr.contains("vertical", ignoreCase = true) ||
                cleanUriStr.contains("reel", ignoreCase = true) ||
                cleanUriStr.contains("story", ignoreCase = true)
        }
    } catch (_: Exception) {
        cleanUriStr.contains("portrait", ignoreCase = true) ||
            cleanUriStr.contains("vertical", ignoreCase = true) ||
            cleanUriStr.contains("reel", ignoreCase = true) ||
            cleanUriStr.contains("story", ignoreCase = true)
    } finally {
        runCatching { retriever?.release() }
    }
}

/**
 * Curated Vibrant Background Gradient Presets for Studio Piblikasyon
 */
data class StudioBgPreset(
    val id: String,
    val name: String,
    val colors: List<Color>,
    val isCleanGlass: Boolean = false
)

val StudioBgGradientPresets = listOf(
    StudioBgPreset(
        id = "clean_glass",
        name = "Blan Glass",
        colors = listOf(Color.White, Color(0xFFF8FAFC)),
        isCleanGlass = true
    ),
    StudioBgPreset(
        id = "gold",
        name = "Jòn Lò",
        colors = listOf(Color(0xFFFFD700), Color(0xFFFFA000), Color(0xFFD4AF37))
    ),
    StudioBgPreset(
        id = "yellow",
        name = "Jòn",
        colors = listOf(Color(0xFFFFEA00), Color(0xFFFF9100))
    ),
    StudioBgPreset(
        id = "blue_glow",
        name = "Blu Glow",
        colors = listOf(Color(0xFF00E5FF), Color(0xFF0091EA), Color(0xFF0D47A1))
    ),
    StudioBgPreset(
        id = "vert",
        name = "Vèt",
        colors = listOf(Color(0xFF00E676), Color(0xFF00B0FF), Color(0xFF1B5E20))
    ),
    StudioBgPreset(
        id = "mix_pink_purple_blue",
        name = "Woz / Mòv / Ble / Glow",
        colors = listOf(Color(0xFFFF007F), Color(0xFF7C3AED), Color(0xFF00E5FF))
    ),
    StudioBgPreset(
        id = "blue_glow_pink",
        name = "Ble Glow / Woz",
        colors = listOf(Color(0xFF00F0FF), Color(0xFFFF1493), Color(0xFF7928CA))
    ),
    StudioBgPreset(
        id = "sunset_coral",
        name = "Sunset Coral",
        colors = listOf(Color(0xFFFF5722), Color(0xFFFF9800), Color(0xFFFFEB3B))
    ),
    StudioBgPreset(
        id = "midnight_neon",
        name = "Midnight Neon",
        colors = listOf(Color(0xFF1E1B4B), Color(0xFF312E81), Color(0xFF4F46E5))
    )
)

/**
 * Parsed styling metadata for a Text Post created in Studio Piblikasyon (Background preset, Font, Italic, Alignment).
 */
data class ParsedStudioTextPostStyle(
    val preset: StudioBgPreset,
    val presetIndex: Int,
    val hasColoredBg: Boolean,
    val fontIndex: Int,
    val fontEnum: LabTextFontStyle,
    val isItalic: Boolean,
    val textAlignCode: Int,
    val textAlign: TextAlign
)

fun encodeStudioTextPostMediaUrl(
    presetId: String,
    fontIndex: Int,
    isItalic: Boolean,
    textAlign: TextAlign
): String {
    val alignCode = when (textAlign) {
        TextAlign.Center -> 1
        TextAlign.End -> 2
        else -> 0
    }
    val italicCode = if (isItalic) 1 else 0
    return "BG_PRESET_${presetId}#font=${fontIndex}&align=${alignCode}&italic=${italicCode}"
}

fun parseStudioTextPostStyle(mediaUrl: String?): ParsedStudioTextPostStyle? {
    if (mediaUrl.isNullOrBlank() || !mediaUrl.startsWith("BG_PRESET_")) return null
    val rawPresetId = mediaUrl.removePrefix("BG_PRESET_").substringBefore("#")
    val matchedIdx = StudioBgGradientPresets.indexOfFirst { it.id.equals(rawPresetId, ignoreCase = true) }
        .let { idx ->
            if (idx >= 0) idx
            else rawPresetId.toIntOrNull()?.takeIf { it in StudioBgGradientPresets.indices } ?: 0
        }
    val preset = StudioBgGradientPresets[matchedIdx]
    val fragment = mediaUrl.substringAfter("#", "")
    var fontIdx = 0
    var alignCode = if (!preset.isCleanGlass) 1 else 0
    var italic = false
    if (fragment.isNotBlank()) {
        fragment.split("&").forEach { param ->
            val parts = param.split("=")
            if (parts.size == 2) {
                when (parts[0]) {
                    "font" -> fontIdx = parts[1].toIntOrNull() ?: 0
                    "align" -> alignCode = parts[1].toIntOrNull() ?: alignCode
                    "italic" -> italic = (parts[1] == "1" || parts[1].equals("true", ignoreCase = true))
                }
            }
        }
    }
    val fontCount = LabTextFontStyle.entries.size
    val normalizedFontIdx = ((fontIdx % fontCount) + fontCount) % fontCount
    val fontEnum = LabTextFontStyle.entries[normalizedFontIdx]
    val resolvedAlign = when (alignCode) {
        1 -> TextAlign.Center
        2 -> TextAlign.End
        else -> TextAlign.Start
    }
    return ParsedStudioTextPostStyle(
        preset = preset,
        presetIndex = matchedIdx,
        hasColoredBg = !preset.isCleanGlass,
        fontIndex = normalizedFontIdx,
        fontEnum = fontEnum,
        isItalic = italic,
        textAlignCode = alignCode,
        textAlign = resolvedAlign
    )
}
