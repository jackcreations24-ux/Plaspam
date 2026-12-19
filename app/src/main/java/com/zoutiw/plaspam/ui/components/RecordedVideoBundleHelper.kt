package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.SeekParameters
import java.io.File
import kotlin.math.max
import kotlin.math.roundToInt

// Maximum allowable video duration: 3 minutes 50 seconds (230,000 ms)
const val MAX_VIDEO_CUT_DURATION_MS = 230_000L

/**
 * Helper to format milliseconds to MM:SS
 */
fun formatDurationMs(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format("%02d:%02d", minutes, seconds)
}

/**
 * Shared helper for resolving recorded camera video bundles (captured multi-frame sequences,
 * companion 12kHz PCM/WAV voice tracks, `#t=start,end` trim bounds, and exact `_dur<N>ms` metadata)
 * across VideoLaboratoryTrimmer, MessagingScreen, PostCard, and WatchModeScreen.
 */
object RecordedVideoBundleHelper {

    fun extractBaseName(uriStr: String): String {
        val clean = cleanUriPath(uriStr)
        val fileName = try {
            Uri.parse(clean).lastPathSegment.orEmpty().ifBlank { clean.substringAfterLast("/") }
        } catch (_: Exception) {
            clean.substringAfterLast("/")
        }
        return fileName.substringBeforeLast(".")
    }

    private fun resolveCompanionCacheFile(context: Context, fileName: String): File? {
        val scoped = File(File(context.cacheDir, "camera_images"), fileName)
        if (scoped.exists()) return scoped
        val legacy = File(context.cacheDir, fileName)
        return if (legacy.exists()) legacy else null
    }

    fun isRecordedCameraVideoUri(context: Context, uriStr: String): Boolean {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return false
        if (baseName.startsWith("chat_camera_video_", ignoreCase = true)) return true
        return resolveCompanionCacheFile(context, "${baseName}_frame_0.jpg") != null ||
            resolveCompanionCacheFile(context, "${baseName}_frame.jpg") != null
    }

    fun extractTrimWindowMs(uriStr: String, totalDurationMs: Long): Pair<Long, Long> {
        val safeTotal = totalDurationMs.coerceAtLeast(1000L)
        if (uriStr.contains("#t=")) {
            val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val rawStart = parts[0].toDoubleOrNull() ?: 0.0
                val rawEnd = parts[1].toDoubleOrNull() ?: 0.0
                if (rawEnd > rawStart) {
                    val startMs = if (rawEnd > 1000.0) rawStart.toLong() else (rawStart * 1000.0).toLong()
                    val endMs = if (rawEnd > 1000.0) rawEnd.toLong() else (rawEnd * 1000.0).toLong()
                    val clampedStart = startMs.coerceIn(0L, (safeTotal - 500L).coerceAtLeast(0L))
                    val clampedEnd = endMs.coerceIn(clampedStart + 500L, max(safeTotal, endMs))
                    return clampedStart to clampedEnd
                }
            }
        }
        return 0L to safeTotal
    }

    fun hasTrimSegment(uriStr: String): Boolean {
        if (!uriStr.contains("#t=")) return false
        val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
        if (parts.size < 2) return false
        val rawStart = parts[0].toDoubleOrNull() ?: return false
        val rawEnd = parts[1].toDoubleOrNull() ?: return false
        return rawEnd > rawStart
    }

    fun formatTrimSegmentLabel(uriStr: String): String {
        if (!hasTrimSegment(uriStr)) return ""
        val parts = uriStr.substringAfter("#t=").substringBefore("&").split(",")
        val rawStart = parts.getOrNull(0)?.toDoubleOrNull() ?: 0.0
        val rawEnd = parts.getOrNull(1)?.toDoubleOrNull() ?: 0.0
        val startMs = if (rawEnd > 1000.0) rawStart.toLong() else (rawStart * 1000.0).toLong()
        val endMs = if (rawEnd > 1000.0) rawEnd.toLong() else (rawEnd * 1000.0).toLong()
        return "${formatDurationMs(startMs)} - ${formatDurationMs(endMs)}"
    }

    fun buildTrimmedUri(
        rawUriStr: String,
        startTrimMs: Long,
        endTrimMs: Long
    ): String {
        val cleanBase = rawUriStr.substringBefore("#")
        val existingThumb = VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(rawUriStr)
        val safeStartMs = startTrimMs.coerceAtLeast(0L)
        val safeEndMs = max(safeStartMs + 1000L, endTrimMs)
        val startSec = safeStartMs / 1000L
        val endSec = max(startSec + 1L, (safeEndMs + 500L) / 1000L)
        val trimmedWithFragment = "$cleanBase#t=$startSec,$endSec"
        return if (existingThumb.isNotBlank()) {
            VideoThumbnailGenerator.attachCustomThumbnailToMediaUrl(trimmedWithFragment, existingThumb)
        } else {
            trimmedWithFragment
        }
    }

    fun buildClippedMediaItem(
        rawUriStr: String,
        resolvedPlayableUriStr: String,
        explicitStartMs: Long = -1L,
        explicitEndMs: Long = -1L
    ): MediaItem {
        var clipStartMs = 0L
        var clipEndMs = 0L
        if (explicitStartMs >= 0L && explicitEndMs > explicitStartMs) {
            clipStartMs = explicitStartMs
            clipEndMs = explicitEndMs
        } else if (rawUriStr.contains("#t=")) {
            val parts = rawUriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val s = parts[0].toDoubleOrNull() ?: 0.0
                val e = parts[1].toDoubleOrNull() ?: 0.0
                if (e > s) {
                    clipStartMs = if (e > 1000.0) s.toLong() else (s * 1000.0).toLong()
                    clipEndMs = if (e > 1000.0) e.toLong() else (e * 1000.0).toLong()
                }
            }
        }
        val builder = MediaItem.Builder().setUri(resolvedPlayableUriStr)
        if (clipEndMs > clipStartMs) {
            builder.setClippingConfiguration(
                MediaItem.ClippingConfiguration.Builder()
                    .setStartPositionMs(clipStartMs)
                    .setEndPositionMs(clipEndMs)
                    .build()
            )
        }
        return builder.build()
    }

    fun extractAccurateVideoDurationMs(
        context: Context,
        rawUriStr: String,
        resolvedUriStr: String = rawUriStr,
        respectTrimFragment: Boolean = false
    ): Long {
        if (respectTrimFragment && rawUriStr.contains("#t=")) {
            val parts = rawUriStr.substringAfter("#t=").substringBefore("&").split(",")
            if (parts.size >= 2) {
                val rawStart = parts[0].toDoubleOrNull() ?: 0.0
                val rawEnd = parts[1].toDoubleOrNull() ?: 0.0
                if (rawEnd > rawStart) {
                    val durMs = if (rawEnd > 1000.0) {
                        (rawEnd - rawStart).toLong()
                    } else {
                        ((rawEnd - rawStart) * 1000.0).toLong()
                    }
                    if (durMs >= 1000L) return durMs
                }
            }
        }

        val durRegex = Regex("_dur(\\d+)ms", RegexOption.IGNORE_CASE)
        val match = durRegex.find(rawUriStr) ?: durRegex.find(resolvedUriStr)
        val encodedDurMs = match?.groupValues?.getOrNull(1)?.toLongOrNull()

        val baseName = extractBaseName(rawUriStr)
        val metaDurMs = try {
            val metaFile = resolveCompanionCacheFile(context, "${baseName}_meta.txt")
            if (metaFile != null && metaFile.exists()) {
                metaFile.readLines()
                    .firstOrNull { it.startsWith("durationMs=") }
                    ?.substringAfter("durationMs=")
                    ?.trim()
                    ?.toLongOrNull()
            } else null
        } catch (_: Exception) {
            null
        }

        val fallbackDuration = when {
            encodedDurMs != null && encodedDurMs > 0L -> encodedDurMs
            metaDurMs != null && metaDurMs > 0L -> metaDurMs
            else -> 15_000L
        }
        val cleanRaw = cleanUriPath(rawUriStr)
        val cleanResolved = cleanUriPath(resolvedUriStr)
        if (encodedDurMs != null && encodedDurMs > 0L) return encodedDurMs
        if (metaDurMs != null && metaDurMs > 0L) return metaDurMs
        // Avoid blocking network calls via MediaMetadataRetriever on HTTP(S) URLs
        val isMainThread = android.os.Looper.myLooper() == android.os.Looper.getMainLooper()
        if (isMainThread && (cleanRaw.startsWith("http://") || cleanRaw.startsWith("https://") ||
                cleanResolved.startsWith("http://") || cleanResolved.startsWith("https://"))
        ) {
            return fallbackDuration
        }

        val retriever = MediaMetadataRetriever()
        return try {
            val configured = configureRetrieverForVideoUri(context, retriever, cleanRaw, cleanResolved)
            val dur = if (configured) {
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } else 0L
            if (dur > 0L) dur else fallbackDuration
        } catch (_: Exception) {
            fallbackDuration
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {}
        }
    }

    private val framesMemoryCache = LruCache<String, List<Bitmap>>(12)

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    fun createZeroLatencyExoPlayer(context: Context): ExoPlayer {
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                1_500,
                15_000,
                80,
                160
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()
        return ExoPlayer.Builder(context.applicationContext)
            .setLoadControl(loadControl)
            .setSeekParameters(SeekParameters.CLOSEST_SYNC)
            .build()
    }

    fun loadRecordedVideoFrames(context: Context, uriStr: String): List<Bitmap> {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return emptyList()
        framesMemoryCache.get(baseName)?.takeIf { it.isNotEmpty() }?.let { return it }

        val frames = mutableListOf<Bitmap>()
        try {
            for (idx in 0 until 24) {
                val frameFile = resolveCompanionCacheFile(context, "${baseName}_frame_$idx.jpg")
                if (frameFile == null || frameFile.length() == 0L) break
                val decoded = android.graphics.BitmapFactory.decodeFile(frameFile.absolutePath)
                if (decoded != null) {
                    frames.add(decoded)
                }
            }
            if (frames.isEmpty()) {
                val singleFrameFile = resolveCompanionCacheFile(context, "${baseName}_frame.jpg")
                if (singleFrameFile != null && singleFrameFile.length() > 0L) {
                    val decoded = android.graphics.BitmapFactory.decodeFile(singleFrameFile.absolutePath)
                    if (decoded != null) {
                        frames.add(decoded)
                    }
                }
            }
        } catch (_: Exception) {}
        if (frames.isNotEmpty()) {
            framesMemoryCache.put(baseName, frames)
        }
        return frames
    }

    fun loadRecordedVoicePlayer(context: Context, uriStr: String): LocalWavAudioPlayer? {
        val baseName = extractBaseName(uriStr)
        if (baseName.isBlank()) return null
        return try {
            val voiceFile = resolveCompanionCacheFile(context, "${baseName}_voice.wav")
            if (voiceFile != null && voiceFile.length() > 44L) {
                LocalWavAudioPlayer.fromFile(voiceFile)
            } else {
                null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun frameForPosition(
        frames: List<Bitmap>,
        positionMs: Long,
        startMs: Long = 0L,
        endMs: Long
    ): Bitmap? {
        if (frames.isEmpty()) return null
        if (frames.size == 1) return frames.first()
        val span = (endMs - startMs).coerceAtLeast(1L)
        val relative = (positionMs - startMs).coerceIn(0L, span)
        val fraction = relative.toFloat() / span.toFloat()
        val index = (fraction * (frames.size - 1)).roundToInt().coerceIn(0, frames.lastIndex)
        return frames[index]
    }
}

internal fun configureRetrieverForVideoUri(
    context: Context,
    retriever: MediaMetadataRetriever,
    rawUriStr: String,
    resolvedUriStr: String
): Boolean {
    val candidates = listOf(rawUriStr, resolvedUriStr).distinct()
    for (candidate in candidates) {
        try {
            when {
                candidate.startsWith("file:///android_asset/") -> {
                    val assetPath = candidate.removePrefix("file:///android_asset/")
                    context.assets.openFd(assetPath).use { afd ->
                        retriever.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
                    }
                    return true
                }
                candidate.startsWith("file://") -> {
                    val parsed = Uri.parse(candidate)
                    val path = parsed.path
                    if (!path.isNullOrBlank()) {
                        retriever.setDataSource(path)
                    } else {
                        retriever.setDataSource(context, parsed)
                    }
                    return true
                }
                candidate.startsWith("content://") || candidate.startsWith("android.resource://") -> {
                    retriever.setDataSource(context, Uri.parse(candidate))
                    return true
                }
                candidate.startsWith("http://") || candidate.startsWith("https://") -> {
                    retriever.setDataSource(candidate, HashMap())
                    return true
                }
                else -> {
                    retriever.setDataSource(context, Uri.parse(candidate))
                    return true
                }
            }
        } catch (_: Exception) {
            // Try next candidate
        }
    }
    return false
}

internal fun extractVideoTotalDurationMs(
    context: Context,
    rawUriStr: String,
    resolvedUriStr: String
): Long = RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
    context = context,
    rawUriStr = rawUriStr,
    resolvedUriStr = resolvedUriStr,
    respectTrimFragment = false
)

internal fun extractVideoFilmstripFrames(
    context: Context,
    rawUriStr: String,
    resolvedUriStr: String,
    durationMs: Long,
    frameCount: Int
): List<Bitmap> {
    val recordedFrames = RecordedVideoBundleHelper.loadRecordedVideoFrames(context, rawUriStr)
    if (recordedFrames.isNotEmpty()) {
        val results = mutableListOf<Bitmap>()
        for (i in 0 until frameCount) {
            val fraction = i.toFloat() / (frameCount - 1).coerceAtLeast(1).toFloat()
            val idx = (fraction * (recordedFrames.size - 1)).roundToInt().coerceIn(0, recordedFrames.lastIndex)
            val src = recordedFrames[idx]
            val scaled = Bitmap.createScaledBitmap(src, 120, 160, true)
            results.add(scaled)
        }
        return results
    }

    val results = mutableListOf<Bitmap>()
    val retriever = MediaMetadataRetriever()
    try {
        val configured = configureRetrieverForVideoUri(context, retriever, rawUriStr, resolvedUriStr)
        if (configured) {
            val safeDurationUs = (durationMs.coerceAtLeast(1000L)) * 1000L
            for (i in 0 until frameCount) {
                val fraction = i.toFloat() / (frameCount - 1).coerceAtLeast(1).toFloat()
                val timeUs = (safeDurationUs * fraction).toLong()
                val rawFrame = retriever.getFrameAtTime(timeUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                    ?: retriever.frameAtTime
                if (rawFrame != null) {
                    val scaled = Bitmap.createScaledBitmap(rawFrame, 120, 160, true)
                    results.add(scaled)
                }
            }
        }
    } catch (_: Exception) {
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }

    if (results.isEmpty()) {
        for (i in 0 until frameCount) {
            results.add(createFallbackFilmstripFrame(i, frameCount))
        }
    }
    return results
}

private fun cleanUriPath(uriStr: String): String = uriStr.substringBefore("#").substringBefore("?")

private fun createFallbackFilmstripFrame(index: Int, total: Int): Bitmap {
    val bmp = Bitmap.createBitmap(96, 128, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val progress = index.toFloat() / total.coerceAtLeast(1).toFloat()
    val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f,
            0f,
            0f,
            128f,
            intArrayOf(
                0xFF1E1B4B.toInt(),
                0xFF4F46E5.toInt(),
                0xFF0EA5E9.toInt()
            ),
            floatArrayOf(0f, 0.5f + progress * 0.25f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, 96f, 128f, paint)
    return bmp
}
