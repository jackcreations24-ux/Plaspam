package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import coil.compose.AsyncImage
import com.zoutiw.plaspam.playback.PlaybackViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder
import kotlin.math.abs
import kotlin.math.sin

/**
 * Centralized Video Thumbnail Architecture for Plaspam:
 *
 * - **System 1 (Automatic Video Frame Extraction & Generation)**:
 *   Extracts the real video frame from any video URI (respecting `#t=start,end` trim bounds)
 *   or deterministically generates a unique, high-contrast video frame thumbnail if the video
 *   stream does not contain an embedded/decodable frame in the current runtime.
 *   Used in Private Chat video bubbles, Studio Piblikasyon 48.dp & Step 2 previews, Feed Video Cards,
 *   and Profile Video Grids.
 *
 * - **System 2 (User-Imported Custom Personalized Thumbnail for Video Posts)**:
 *   Allows creators in Studio Piblikasyon (and Studio Board) to import their own custom cover
 *   image from the device gallery for a video post. When a custom thumbnail URI is provided,
 *   it takes priority as the post's cover while keeping the underlying video stream untouched.
 */
object VideoThumbnailGenerator {

    private val memoryCache = LruCache<String, Bitmap>(24)

    /**
     * Checks whether a URL/URI points to a video resource rather than a static image.
     */
    fun isLikelyVideoUri(url: String): Boolean {
        if (url.isBlank()) return false
        val clean = url.substringBefore("#").substringBefore("?").lowercase()
        return clean.endsWith(".mp4") ||
            clean.endsWith(".mov") ||
            clean.endsWith(".mkv") ||
            clean.endsWith(".webm") ||
            clean.endsWith(".3gp") ||
            clean.contains("/video/") ||
            clean.contains("plaspam_picked_vid_") ||
            clean.contains("gwow_picked_vid_") ||
            clean.contains("chat_cam_vid_")
    }

    /**
     * Attaches a user-imported custom thumbnail URI to a video mediaUrl fragment (`#...&thumb=...`)
     * so it travels seamlessly through post creation callbacks while remaining distinct from the video stream.
     */
    fun attachCustomThumbnailToMediaUrl(rawVideoUrl: String, customThumbnailUri: String): String {
        val cleanVideoUrl = stripCustomThumbnailFromMediaUrl(rawVideoUrl)
        if (customThumbnailUri.isBlank()) return cleanVideoUrl
        val encodedThumb = try {
            URLEncoder.encode(customThumbnailUri, Charsets.UTF_8.name())
        } catch (_: Exception) {
            customThumbnailUri
        }
        return if (cleanVideoUrl.contains("#")) {
            "$cleanVideoUrl&thumb=$encodedThumb"
        } else {
            "$cleanVideoUrl#thumb=$encodedThumb"
        }
    }

    /**
     * Extracts a user-imported custom thumbnail URI from a mediaUrl fragment if present.
     */
    fun parseCustomThumbnailFromMediaUrl(rawMediaUrl: String): String {
        if (!rawMediaUrl.contains("#")) return ""
        val fragment = rawMediaUrl.substringAfter("#")
        val parts = fragment.split("&")
        for (part in parts) {
            if (part.startsWith("thumb=")) {
                val rawVal = part.removePrefix("thumb=")
                if (rawVal.isNotBlank()) {
                    return try {
                        URLDecoder.decode(rawVal, Charsets.UTF_8.name())
                    } catch (_: Exception) {
                        rawVal
                    }
                }
            }
        }
        return ""
    }

    /**
     * Removes any `#thumb=...` or `&thumb=...` metadata from a mediaUrl while preserving `#t=start,end` trim ranges.
     */
    fun stripCustomThumbnailFromMediaUrl(rawMediaUrl: String): String {
        if (!rawMediaUrl.contains("#")) return rawMediaUrl
        val base = rawMediaUrl.substringBefore("#")
        val fragment = rawMediaUrl.substringAfter("#")
        val keptParts = fragment.split("&").filter { !it.startsWith("thumb=") && it.isNotBlank() }
        return if (keptParts.isEmpty()) {
            base
        } else {
            "$base#${keptParts.joinToString("&")}"
        }
    }

    /**
     * Parses the start time in microseconds from a `#t=start,end` fragment, defaulting to 500,000 us (0.5s).
     */
    fun parseTrimStartTimeUs(rawVideoUrl: String): Long {
        if (!rawVideoUrl.contains("#t=")) return 500_000L
        val fragment = rawVideoUrl.substringAfter("#t=").substringBefore("&")
        val startStr = fragment.substringBefore(",")
        val startVal = startStr.toDoubleOrNull() ?: return 500_000L
        if (startVal <= 0.0) return 200_000L
        // Support both seconds (e.g. 2.5) and milliseconds (if > 1000)
        return if (startVal > 1000.0) {
            (startVal * 1_000.0).toLong()
        } else {
            (startVal * 1_000_000.0).toLong()
        }
    }

    private fun buildCacheKey(videoUrl: String): String {
        val normalized = stripCustomThumbnailFromMediaUrl(videoUrl).trim()
        return normalized.ifBlank { "default_video_thumb" }
    }

    private fun getDiskCacheFile(context: Context, cacheKey: String): File {
        val hashHex = cacheKey.hashCode().toUInt().toString(16)
        return File(context.cacheDir, "plaspam_vthumb_$hashHex.jpg")
    }

    /**
     * Returns a cached or newly extracted/generated thumbnail Bitmap for [videoUrl].
     * For local/asset/content URIs this executes quickly and caches in memory + disk.
     */
    fun getOrCreateVideoThumbnailBitmap(
        context: Context,
        videoUrl: String,
        allowNetworkFetch: Boolean = false
    ): Bitmap {
        val cacheKey = buildCacheKey(videoUrl)
        synchronized(memoryCache) {
            memoryCache.get(cacheKey)?.let { cached ->
                if (!cached.isRecycled) return cached
            }
        }

        val diskFile = getDiskCacheFile(context, cacheKey)
        if (diskFile.exists() && diskFile.length() > 0L) {
            try {
                val diskBitmap = BitmapFactory.decodeFile(diskFile.absolutePath)
                if (diskBitmap != null) {
                    synchronized(memoryCache) {
                        memoryCache.put(cacheKey, diskBitmap)
                    }
                    return diskBitmap
                }
            } catch (_: Exception) {
            }
        }

        val extracted = extractRealVideoFrameBitmap(
            context = context,
            videoUrl = videoUrl,
            allowNetworkFetch = allowNetworkFetch
        )
        val finalBitmap = extracted ?: generateDeterministicVideoFrameBitmap(videoUrl)

        synchronized(memoryCache) {
            memoryCache.put(cacheKey, finalBitmap)
        }
        try {
            diskFile.outputStream().use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
        } catch (_: Exception) {
        }
        return finalBitmap
    }

    /**
     * Attempts to extract a real video frame using [MediaMetadataRetriever].
     */
    private fun extractRealVideoFrameBitmap(
        context: Context,
        videoUrl: String,
        allowNetworkFetch: Boolean
    ): Bitmap? {
        val stripped = stripCustomThumbnailFromMediaUrl(videoUrl)
        val cleanBase = stripped.substringBefore("#")
        if (cleanBase.isBlank()) return null

        val resolvedUrl = try {
            PlaybackViewModel.resolvePlayableMediaUrl(cleanBase).substringBefore("#")
        } catch (_: Exception) {
            cleanBase
        }

        val isRemote = resolvedUrl.startsWith("http://") || resolvedUrl.startsWith("https://")
        if (isRemote && !allowNetworkFetch) {
            return null
        }

        val targetTimeUs = parseTrimStartTimeUs(stripped)
        val retriever = MediaMetadataRetriever()
        return try {
            val uri = Uri.parse(resolvedUrl)
            var configured = false
            when {
                resolvedUrl.startsWith("file:///android_asset/") -> {
                    val assetPath = resolvedUrl.removePrefix("file:///android_asset/")
                    context.assets.openFd(assetPath).use { afd ->
                        retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                        configured = true
                    }
                }
                resolvedUrl.startsWith("file://") -> {
                    val path = uri.path
                    if (!path.isNullOrBlank() && File(path).exists() && File(path).length() > 0L) {
                        retriever.setDataSource(path)
                        configured = true
                    }
                }
                resolvedUrl.startsWith("content://") || resolvedUrl.startsWith("android.resource://") -> {
                    retriever.setDataSource(context, uri)
                    configured = true
                }
                isRemote -> {
                    retriever.setDataSource(resolvedUrl, HashMap())
                    configured = true
                }
                else -> {
                    val directFile = File(resolvedUrl)
                    if (directFile.exists() && directFile.length() > 0L) {
                        retriever.setDataSource(directFile.absolutePath)
                        configured = true
                    }
                }
            }

            if (!configured) return null

            val rawFrame = retriever.getFrameAtTime(targetTimeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime()

            if (rawFrame != null && rawFrame.width > 0 && rawFrame.height > 0) {
                val safeFrame = if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.O &&
                    rawFrame.config == Bitmap.Config.HARDWARE
                ) {
                    rawFrame.copy(Bitmap.Config.ARGB_8888, false) ?: rawFrame
                } else {
                    rawFrame
                }
                val maxDim = 480
                val ratio = minOf(maxDim.toFloat() / safeFrame.width, maxDim.toFloat() / safeFrame.height, 1f)
                val targetW = (safeFrame.width * ratio).toInt().coerceAtLeast(64)
                val targetH = (safeFrame.height * ratio).toInt().coerceAtLeast(64)
                if (targetW != safeFrame.width || targetH != safeFrame.height) {
                    Bitmap.createScaledBitmap(safeFrame, targetW, targetH, true)
                } else {
                    safeFrame
                }
            } else {
                loadCompanionCameraFrameIfPresent(context, cleanBase)
            }
        } catch (oom: OutOfMemoryError) {
            synchronized(memoryCache) { memoryCache.evictAll() }
            null
        } catch (_: Throwable) {
            loadCompanionCameraFrameIfPresent(context, cleanBase)
        } finally {
            try {
                retriever.release()
            } catch (_: Throwable) {
            }
        }
    }

    private fun loadCompanionCameraFrameIfPresent(context: Context, cleanVideoUri: String): Bitmap? {
        return try {
            val fileName = Uri.parse(cleanVideoUri.substringBefore("?")).lastPathSegment.orEmpty()
            if (fileName.endsWith(".mp4", ignoreCase = true)) {
                val baseName = fileName.substringBeforeLast(".")
                val companionFile = File(context.cacheDir, "${baseName}_frame.jpg")
                if (companionFile.exists() && companionFile.length() > 0L) {
                    BitmapFactory.decodeFile(companionFile.absolutePath)
                } else null
            } else null
        } catch (_: Exception) {
            null
        }
    }

    /**
     * Generates a rich, deterministic video frame thumbnail bitmap when a video stream has no
     * embedded/decodable frame in the current environment, preserving natural portrait (9:16),
     * square (1:1), or landscape (16:9) aspect ratios.
     */
    fun generateDeterministicVideoFrameBitmap(videoUrl: String): Bitmap {
        val clean = stripCustomThumbnailFromMediaUrl(videoUrl)
        val lower = clean.lowercase()
        val isPortraitHint = lower.contains("portrait") ||
            lower.contains("9_16") ||
            lower.contains("9x16") ||
            lower.contains("vertical") ||
            lower.contains("estati") ||
            lower.contains("story") ||
            lower.contains("reel") ||
            lower.contains("short") ||
            lower.contains("chat_camera_video")
        val isSquareHint = lower.contains("square") ||
            lower.contains("1_1") ||
            lower.contains("1x1")

        val width = when {
            isPortraitHint -> 240
            isSquareHint -> 300
            else -> 384
        }
        val height = when {
            isPortraitHint -> 426
            isSquareHint -> 300
            else -> 216
        }
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        val seed = abs(clean.hashCode().takeIf { it != Int.MIN_VALUE } ?: 1337)

        val palettes = arrayOf(
            intArrayOf(0xFF1E1B4B.toInt(), 0xFF4F46E5.toInt(), 0xFF06B6D4.toInt()),
            intArrayOf(0xFF0F172A.toInt(), 0xFF7C3AED.toInt(), 0xFFEC4899.toInt()),
            intArrayOf(0xFF111827.toInt(), 0xFF2563EB.toInt(), 0xFF10B981.toInt()),
            intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFF38BDF8.toInt()),
            intArrayOf(0xFF090D16.toInt(), 0xFF4338CA.toInt(), 0xFFF59E0B.toInt())
        )
        val palette = palettes[seed % palettes.size]

        // 1. Deep 3D cinema gradient background
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                palette[0], palette[1],
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

        // 2. Ambient glowing horizon wave unique to this video's seed
        val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, height * 0.25f, width.toFloat(), height.toFloat(),
                palette[2] and 0x66FFFFFF,
                palette[1] and 0x22FFFFFF,
                Shader.TileMode.CLAMP
            )
            style = Paint.Style.FILL
        }
        val wavePath = Path().apply {
            moveTo(0f, height.toFloat())
            val phase = (seed % 360) * 0.03f
            for (x in 0..width step 12) {
                val y = (height * 0.54f) +
                    sin((x * 0.022f) + phase) * 26f +
                    sin((x * 0.051f) - phase) * 12f
                lineTo(x.toFloat(), y)
            }
            lineTo(width.toFloat(), height.toFloat())
            close()
        }
        canvas.drawPath(wavePath, wavePaint)

        // 3. Subtle filmstrip sprocket markers along top & bottom edges
        val sprocketPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x28FFFFFF
            style = Paint.Style.FILL
        }
        var sx = 14f
        while (sx < width - 14f) {
            canvas.drawRoundRect(RectF(sx, 8f, sx + 14f, 15f), 3f, 3f, sprocketPaint)
            canvas.drawRoundRect(RectF(sx, height - 15f, sx + 14f, height - 8f), 3f, 3f, sprocketPaint)
            sx += 26f
        }

        // 4. Center cinema frame reticle & waveform bars
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x88FFFFFF.toInt()
            style = Paint.Style.FILL
        }
        val barCount = if (isPortraitHint) 11 else 15
        val totalBarsWidth = barCount * 8f + (barCount - 1) * 5f
        val startX = (width - totalBarsWidth) / 2f
        val centerY = height * 0.50f
        for (i in 0 until barCount) {
            val factor = abs(sin((i * 0.65f) + (seed % 17)))
            val barH = 14f + (factor * 42f).toFloat()
            val left = startX + i * 13f
            canvas.drawRoundRect(
                RectF(left, centerY - barH / 2f, left + 7f, centerY + barH / 2f),
                3.5f,
                3.5f,
                barPaint
            )
        }

        // 5. Trim / Timecode badge in bottom-left corner if trimmed
        if (clean.contains("#t=")) {
            val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xAA0F172A.toInt()
                style = Paint.Style.FILL
            }
            canvas.drawRoundRect(RectF(14f, height - 44f, 108f, height - 22f), 11f, 11f, pillPaint)
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFFFFFFF.toInt()
                textSize = 13f
                isFakeBoldText = true
            }
            val trimLabel = clean.substringAfter("#t=").substringBefore("&")
            canvas.drawText("✂ ${trimLabel}s", 22f, height - 28f, textPaint)
        }

        return bitmap
    }

    /**
     * Resolves the natural width/height aspect ratio of a video (e.g. ~0.5625f for 9:16 portrait,
     * ~0.75f for 3:4 portrait, ~1.0f for 1:1 square, or ~1.777f for 16:9 landscape) from its
     * extracted or generated frame bitmap so UI containers can adapt without forcing a fixed shape.
     */
    fun getVideoAspectRatio(
        context: Context,
        videoUrl: String
    ): Float {
        if (videoUrl.isBlank()) return 16f / 9f
        return try {
            val bmp = getOrCreateVideoThumbnailBitmap(
                context = context,
                videoUrl = videoUrl,
                allowNetworkFetch = false
            )
            if (bmp.width > 0 && bmp.height > 0) {
                (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.45f, 2.35f)
            } else {
                16f / 9f
            }
        } catch (_: Exception) {
            16f / 9f
        }
    }

    /**
     * Resolves a persisted thumbnail URI for a video post:
     * - If [customThumbnailUrl] (or `#thumb=` in [rawVideoUrl]) is provided by the user (System 2),
     *   persists it to internal storage if needed and returns the custom thumbnail URI.
     * - Otherwise (System 1), extracts a real frame or generates a deterministic video thumbnail
     *   bitmap, saves it as a `.jpg` file in `context.filesDir`, and returns its `file://` URI.
     */
    fun resolveOrGenerateVideoThumbnailUri(
        context: Context,
        rawVideoUrl: String,
        customThumbnailUrl: String = "",
        postId: String = "vid_${System.currentTimeMillis()}"
    ): String {
        val effectiveCustom = customThumbnailUrl.ifBlank {
            parseCustomThumbnailFromMediaUrl(rawVideoUrl)
        }.trim()

        // System 2: User-imported custom personalized thumbnail
        if (effectiveCustom.isNotBlank() && !isLikelyVideoUri(effectiveCustom)) {
            if (effectiveCustom.startsWith("content://")) {
                try {
                    val destFile = File(context.filesDir, "custom_thumb_$postId.jpg")
                    context.contentResolver.openInputStream(Uri.parse(effectiveCustom))?.use { input ->
                        destFile.outputStream().use { output ->
                            input.copyTo(output)
                        }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        return Uri.fromFile(destFile).toString()
                    }
                } catch (_: Exception) {
                }
            }
            return effectiveCustom
        }

        // System 1: Automatic video frame extraction or generation
        val bitmap = getOrCreateVideoThumbnailBitmap(
            context = context,
            videoUrl = stripCustomThumbnailFromMediaUrl(rawVideoUrl),
            allowNetworkFetch = true
        )
        return try {
            val outFile = File(context.filesDir, "auto_thumb_$postId.jpg")
            outFile.outputStream().use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (outFile.exists() && outFile.length() > 0L) {
                Uri.fromFile(outFile).toString()
            } else {
                ""
            }
        } catch (_: Exception) {
            ""
        }
    }
}

/**
 * Composable that renders a video's thumbnail:
 * - If [customThumbnailUrl] (or `#thumb=` inside [videoUrl]) is a valid image URL/URI (System 2),
 *   displays the user's personalized thumbnail image.
 * - Otherwise (System 1), displays the video's own extracted frame or generated thumbnail bitmap.
 */
@Composable
fun SmartVideoThumbnailImage(
    videoUrl: String,
    modifier: Modifier = Modifier,
    customThumbnailUrl: String = "",
    contentDescription: String? = "Minyati videyo",
    contentScale: ContentScale = ContentScale.Crop,
    onAspectRatioResolved: ((Float) -> Unit)? = null
) {
    val context = LocalContext.current
    val effectiveCustomThumb = remember(videoUrl, customThumbnailUrl) {
        customThumbnailUrl.ifBlank {
            VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(videoUrl)
        }.trim()
    }

    val hasValidCustomImageThumb = remember(effectiveCustomThumb) {
        effectiveCustomThumb.isNotBlank() && !VideoThumbnailGenerator.isLikelyVideoUri(effectiveCustomThumb)
    }

    if (hasValidCustomImageThumb) {
        AsyncImage(
            model = effectiveCustomThumb,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        val cleanVideoUrl = remember(videoUrl) {
            VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(videoUrl)
        }
        var bitmap by remember(cleanVideoUrl) {
            mutableStateOf(
                VideoThumbnailGenerator.getOrCreateVideoThumbnailBitmap(
                    context = context,
                    videoUrl = cleanVideoUrl,
                    allowNetworkFetch = false
                )
            )
        }

        LaunchedEffect(bitmap) {
            if (bitmap.width > 0 && bitmap.height > 0) {
                val ratio = (bitmap.width.toFloat() / bitmap.height.toFloat()).coerceIn(0.45f, 2.35f)
                onAspectRatioResolved?.invoke(ratio)
            }
        }

        LaunchedEffect(cleanVideoUrl) {
            if (cleanVideoUrl.startsWith("http://") || cleanVideoUrl.startsWith("https://")) {
                val updated = withContext(Dispatchers.IO) {
                    VideoThumbnailGenerator.getOrCreateVideoThumbnailBitmap(
                        context = context,
                        videoUrl = cleanVideoUrl,
                        allowNetworkFetch = true
                    )
                }
                bitmap = updated
            }
        }

        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    }
}
