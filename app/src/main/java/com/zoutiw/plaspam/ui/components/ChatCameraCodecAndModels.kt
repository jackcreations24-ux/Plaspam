package com.zoutiw.plaspam.ui.components

import android.media.MediaCodecList
import android.media.MediaFormat
import android.net.Uri
import android.os.Build

enum class InChatCameraCaptureMode {
    PHOTO,
    VIDEO
}

/**
 * High-compression video codec profiles for Plaspam chat video messages.
 * Prioritizes H.265 (HEVC) or AV1 to achieve ~45–50% smaller file sizes than legacy H.264
 * while preserving crisp visual quality.
 */
enum class HighCompressionVideoCodec(
    val mimeType: String,
    val shortBadge: String,
    val displayLabel: String,
    val fourCcBrand: String,
    val targetBitRateBps: Int
) {
    HEVC(
        mimeType = MediaFormat.MIMETYPE_VIDEO_HEVC, // "video/hevc"
        shortBadge = "HEVC",
        displayLabel = "H.265 (HEVC)",
        fourCcBrand = "hvc1",
        targetBitRateBps = 4_500_000 // 4.5 Mbps High-Definition 1080p/720p H.265
    ),
    AV1(
        mimeType = "video/av01", // MediaFormat.MIMETYPE_VIDEO_AV1
        shortBadge = "AV1",
        displayLabel = "AV1",
        fourCcBrand = "av01",
        targetBitRateBps = 3_800_000 // 3.8 Mbps High-Definition 1080p/720p AV1
    )
}

/**
 * Probes the Android device's [MediaCodecList] to select the optimal hardware-accelerated
 * high-compression codec (**H.265 / HEVC** or **AV1**) for chat video recording.
 */
fun resolveOptimalChatVideoCodec(): HighCompressionVideoCodec {
    return try {
        val codecList = MediaCodecList(MediaCodecList.ALL_CODECS).codecInfos
            .filter { it.isEncoder }

        val hasHardwareHevc = codecList.any { info ->
            val supportsHevc = info.supportedTypes.any {
                it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true)
            }
            val isHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                info.isHardwareAccelerated
            } else {
                !info.name.startsWith("OMX.google.", ignoreCase = true) &&
                    !info.name.startsWith("c2.android.", ignoreCase = true)
            }
            supportsHevc && isHw
        }
        if (hasHardwareHevc) {
            return HighCompressionVideoCodec.HEVC
        }

        val hasHardwareAv1 = codecList.any { info ->
            val supportsAv1 = info.supportedTypes.any {
                it.equals("video/av01", ignoreCase = true)
            }
            val isHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                info.isHardwareAccelerated
            } else {
                !info.name.startsWith("OMX.google.", ignoreCase = true) &&
                    !info.name.startsWith("c2.android.", ignoreCase = true)
            }
            supportsAv1 && isHw
        }
        if (hasHardwareAv1) {
            return HighCompressionVideoCodec.AV1
        }

        val hasAnyAv1 = codecList.any { info ->
            info.supportedTypes.any { it.equals("video/av01", ignoreCase = true) }
        }
        val hasAnyHevc = codecList.any { info ->
            info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true) }
        }
        when {
            hasAnyHevc -> HighCompressionVideoCodec.HEVC
            hasAnyAv1 -> HighCompressionVideoCodec.AV1
            else -> HighCompressionVideoCodec.HEVC
        }
    } catch (_: Exception) {
        HighCompressionVideoCodec.HEVC
    }
}

/**
 * Formats milliseconds into `MM:SS` for real-time camera duration display.
 */
fun formatCameraRecordingDurationMmSs(elapsedMs: Long): String {
    val totalSec = (elapsedMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d", mins, secs)
}

/**
 * Formats sub-second tenths (`.0` .. `.9`) for the real-time camera duration overlay.
 */
fun formatCameraRecordingDurationTenths(elapsedMs: Long): String {
    val tenths = ((elapsedMs.coerceAtLeast(0L) % 1000L) / 100L).coerceIn(0L, 9L)
    return ".${tenths}"
}

/**
 * Formats the live or estimated compressed size of the video message in KB or MB.
 */
fun formatCompressedVideoSizeLabel(
    recordedBytes: Long,
    elapsedMs: Long,
    codec: HighCompressionVideoCodec
): String {
    val effectiveBytes = if (recordedBytes > 0L) {
        recordedBytes
    } else {
        // Estimate from target bitrate (bits/sec -> bytes/ms)
        ((elapsedMs.coerceAtLeast(0L) * (codec.targetBitRateBps / 8L)) / 1000L)
    }
    val kb = (effectiveBytes / 1024L).coerceAtLeast(if (elapsedMs > 0L) 1L else 0L)
    return if (kb >= 1024L) {
        String.format("%.1f MB", kb / 1024.0)
    } else {
        "$kb KB"
    }
}

data class RecentDeviceMediaItem(
    val uri: Uri,
    val isVideo: Boolean = false,
    val durationMs: Long = 0L,
    val dateAddedSec: Long = 0L
)
