package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import com.zoutiw.plaspam.playback.PlaybackViewModel
import java.io.File
import java.net.URLDecoder
import java.net.URLEncoder

/**
 * Centralized Video Thumbnail Architecture for Plaspam.
 */
object VideoThumbnailGenerator {

    private val memoryCache = LruCache<String, Bitmap>(24)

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
            clean.contains("chat_cam_vid_")
    }

    fun attachCustomThumbnailToMediaUrl(rawVideoUrl: String, customThumbnailUri: String): String {
        val cleanVideoUrl = stripCustomThumbnailFromMediaUrl(rawVideoUrl)
        if (customThumbnailUri.isBlank()) return cleanVideoUrl
        val encodedThumb = try {
            URLEncoder.encode(customThumbnailUri, Charsets.UTF_8.name())
        } catch (_: Exception) {
            customThumbnailUri
        }
        return if (cleanVideoUrl.contains("#")) "$cleanVideoUrl&thumb=$encodedThumb"
        else "$cleanVideoUrl#thumb=$encodedThumb"
    }

    fun parseCustomThumbnailFromMediaUrl(rawMediaUrl: String): String {
        if (!rawMediaUrl.contains("#")) return ""
        val fragment = rawMediaUrl.substringAfter("#")
        for (part in fragment.split("&")) {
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

    fun stripCustomThumbnailFromMediaUrl(rawMediaUrl: String): String {
        if (!rawMediaUrl.contains("#")) return rawMediaUrl
        val base = rawMediaUrl.substringBefore("#")
        val fragment = rawMediaUrl.substringAfter("#")
        val keptParts = fragment.split("&").filter { !it.startsWith("thumb=") && it.isNotBlank() }
        return if (keptParts.isEmpty()) base else "$base#${keptParts.joinToString("&")}"
    }

    fun parseTrimStartTimeUs(rawVideoUrl: String): Long {
        if (!rawVideoUrl.contains("#t=")) return 500_000L
        val fragment = rawVideoUrl.substringAfter("#t=").substringBefore("&")
        val startVal = fragment.substringBefore(",").toDoubleOrNull() ?: return 500_000L
        if (startVal <= 0.0) return 200_000L
        return if (startVal > 1000.0) (startVal * 1_000.0).toLong() else (startVal * 1_000_000.0).toLong()
    }

    private fun buildCacheKey(videoUrl: String): String {
        return stripCustomThumbnailFromMediaUrl(videoUrl).trim().ifBlank { "default_video_thumb" }
    }

    private fun getDiskCacheFile(context: Context, cacheKey: String): File {
        val hashHex = cacheKey.hashCode().toUInt().toString(16)
        return File(context.cacheDir, "plaspam_vthumb_$hashHex.jpg")
    }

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
                    synchronized(memoryCache) { memoryCache.put(cacheKey, diskBitmap) }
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

        synchronized(memoryCache) { memoryCache.put(cacheKey, finalBitmap) }
        try {
            diskFile.outputStream().use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
        } catch (_: Exception) {
        }
        return finalBitmap
    }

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
        if (isRemote && !allowNetworkFetch) return null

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
        } catch (_: OutOfMemoryError) {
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

    fun generateDeterministicVideoFrameBitmap(videoUrl: String): Bitmap =
        renderDeterministicVideoFrameBitmap(videoUrl)

    fun getVideoAspectRatio(context: Context, videoUrl: String): Float {
        if (videoUrl.isBlank()) return 16f / 9f
        return try {
            val bmp = getOrCreateVideoThumbnailBitmap(
                context = context,
                videoUrl = videoUrl,
                allowNetworkFetch = false
            )
            if (bmp.width > 0 && bmp.height > 0) {
                (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.45f, 2.35f)
            } else 16f / 9f
        } catch (_: Exception) {
            16f / 9f
        }
    }

    fun resolveOrGenerateVideoThumbnailUri(
        context: Context,
        rawVideoUrl: String,
        customThumbnailUrl: String = "",
        postId: String = "vid_${System.currentTimeMillis()}"
    ): String {
        val effectiveCustom = customThumbnailUrl.ifBlank { parseCustomThumbnailFromMediaUrl(rawVideoUrl) }.trim()
        if (effectiveCustom.isNotBlank() && !isLikelyVideoUri(effectiveCustom)) {
            if (effectiveCustom.startsWith("content://")) {
                try {
                    val destFile = File(context.filesDir, "custom_thumb_$postId.jpg")
                    context.contentResolver.openInputStream(Uri.parse(effectiveCustom))?.use { input ->
                        destFile.outputStream().use { output -> input.copyTo(output) }
                    }
                    if (destFile.exists() && destFile.length() > 0L) {
                        return Uri.fromFile(destFile).toString()
                    }
                } catch (_: Exception) {
                }
            }
            return effectiveCustom
        }

        val bitmap = getOrCreateVideoThumbnailBitmap(
            context = context,
            videoUrl = stripCustomThumbnailFromMediaUrl(rawVideoUrl),
            allowNetworkFetch = true
        )
        return try {
            val outFile = File(context.filesDir, "auto_thumb_$postId.jpg")
            outFile.outputStream().use { out -> bitmap.compress(Bitmap.CompressFormat.JPEG, 88, out) }
            if (outFile.exists() && outFile.length() > 0L) Uri.fromFile(outFile).toString() else ""
        } catch (_: Exception) {
            ""
        }
    }
}
