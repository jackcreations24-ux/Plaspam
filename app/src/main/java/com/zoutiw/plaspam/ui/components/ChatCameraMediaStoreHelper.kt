package com.zoutiw.plaspam.ui.components

import android.content.ContentUris
import android.content.Context
import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.util.Size
import androidx.camera.view.PreviewView
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File

internal fun loadVideoThumbnailBitmap(context: Context, uri: Uri): Bitmap? {
    // 1. Check if a companion captured frame exists for a recorded video in cacheDir
    try {
        val baseName = RecordedVideoBundleHelper.extractBaseName(uri.toString())
        if (baseName.isNotBlank()) {
            val frame0 = File(context.cacheDir, "${baseName}_frame_0.jpg")
            if (frame0.exists() && frame0.length() > 0L) {
                android.graphics.BitmapFactory.decodeFile(frame0.absolutePath)?.let { return it }
            }
            val singleFrame = File(context.cacheDir, "${baseName}_frame.jpg")
            if (singleFrame.exists() && singleFrame.length() > 0L) {
                android.graphics.BitmapFactory.decodeFile(singleFrame.absolutePath)?.let { return it }
            }
        }
    } catch (_: Exception) {}

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
        try {
            return context.contentResolver.loadThumbnail(uri, Size(256, 256), null)
        } catch (_: Exception) {}
    }
    val retriever = MediaMetadataRetriever()
    return try {
        when (uri.scheme) {
            "content", "file" -> retriever.setDataSource(context, uri)
            else -> retriever.setDataSource(uri.toString())
        }
        retriever.getFrameAtTime(100_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.frameAtTime
    } catch (_: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }
}

internal fun extractVideoDurationSeconds(context: Context, uri: Uri): Long {
    val durMs = RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
        context = context,
        rawUriStr = uri.toString(),
        respectTrimFragment = true
    )
    return ((durMs + 450L) / 1000L).coerceAtLeast(1L)
}

internal fun hasDeviceMediaPermission(@Suppress("UNUSED_PARAMETER") context: Context): Boolean {
    // Uses zero-permission Android Photo Picker (ActivityResultContracts.PickVisualMedia) and app-scoped media
    return true
}

internal fun buildMediaReadPermissions(): List<String> {
    // Broad storage permissions (READ_MEDIA_IMAGES/VIDEO, READ_EXTERNAL_STORAGE) are omitted for Google Play compliance
    return emptyList()
}

internal fun cleanupLegacyTestCameraFiles(context: Context) {
    try {
        context.cacheDir.listFiles { file ->
            file.name.startsWith("recent_gallery_sample_") ||
                file.name.startsWith("untitled_device_photo_")
        }?.forEach { it.delete() }
    } catch (_: Exception) {}
}

/**
 * Queries ONLY real device photos and videos from MediaStore and real user captures in session.
 * Zero test or generated fallback images are created.
 */
internal suspend fun loadRecentDeviceMediaItems(context: Context): List<RecentDeviceMediaItem> =
    withContext(Dispatchers.IO) {
        queryRealDeviceMediaSync(context)
    }

internal fun queryRealDeviceMediaSync(context: Context): List<RecentDeviceMediaItem> {
    val mediaStoreItems = mutableListOf<RecentDeviceMediaItem>()

    // 1. Query device MediaStore Images (External + Internal)
    val imageVolumes = listOf(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        MediaStore.Images.Media.INTERNAL_CONTENT_URI
    )
    for (volumeUri in imageVolumes) {
        if (mediaStoreItems.size >= 40) break
        try {
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_ADDED
            )
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
            context.contentResolver.query(
                volumeUri,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val dateCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                var count = 0
                while (cursor.moveToNext() && count < 35) {
                    val id = cursor.getLong(idCol)
                    val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                    val contentUri = ContentUris.withAppendedId(volumeUri, id)
                    if (mediaStoreItems.none { it.uri == contentUri }) {
                        mediaStoreItems.add(
                            RecentDeviceMediaItem(
                                uri = contentUri,
                                isVideo = false,
                                dateAddedSec = dateAdded
                            )
                        )
                    }
                    count++
                }
            }
        } catch (_: Exception) {}
        if (mediaStoreItems.isNotEmpty()) break // Prefer EXTERNAL_CONTENT_URI when populated
    }

    // 2. Query device MediaStore Videos
    try {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DATE_ADDED
        )
        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
            val dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
            var count = 0
            while (cursor.moveToNext() && count < 15) {
                val id = cursor.getLong(idCol)
                val durationMs = if (durCol >= 0) cursor.getLong(durCol) else 4000L
                val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                if (mediaStoreItems.none { it.uri == contentUri }) {
                    mediaStoreItems.add(
                        RecentDeviceMediaItem(
                            uri = contentUri,
                            isVideo = true,
                            durationMs = durationMs,
                            dateAddedSec = dateAdded
                        )
                    )
                }
                count++
            }
        }
    } catch (_: Exception) {}

    // Sort combined device photos & videos newest first
    val sortedDeviceItems = mediaStoreItems
        .sortedByDescending { it.dateAddedSec }
        .toMutableList()

    // 3. Also include any real photos/videos recently captured by the user in this session
    try {
        val cameraDir = File(context.cacheDir, "camera_images")
        val cameraFiles = buildList {
            cameraDir.listFiles()?.let { addAll(it) }
            context.cacheDir.listFiles()?.let { addAll(it) }
        }
        val userCapturedFiles = cameraFiles
            .filter { file ->
                val name = file.name
                file.isFile &&
                    !name.startsWith("recent_gallery_sample_") &&
                    !name.startsWith("untitled_device_photo_") &&
                    !name.contains("_frame") &&
                    !name.endsWith(".wav", ignoreCase = true) &&
                    !name.endsWith(".txt", ignoreCase = true) &&
                    ((name.startsWith("chat_camera_") && (!name.startsWith("chat_camera_video_") || name.contains("_dur"))) ||
                        name.startsWith("edited_lab_"))
            }
            .distinctBy { it.name }
            .sortedByDescending { it.lastModified() }
            .take(8)

        val durRegex = Regex("_dur(\\d+)ms", RegexOption.IGNORE_CASE)
        userCapturedFiles.forEach { file ->
            val isVid = file.name.endsWith(".mp4", ignoreCase = true)
            val parsedDurMs = if (isVid) {
                durRegex.find(file.name)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 4000L
            } else 0L
            val uri = try {
                if (file.parentFile?.name == "camera_images" || file.parentFile?.name == "shared_lab_media") {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                } else {
                    Uri.fromFile(file)
                }
            } catch (_: Exception) {
                Uri.fromFile(file)
            }
            if (sortedDeviceItems.none { it.uri == uri }) {
                sortedDeviceItems.add(
                    0,
                    RecentDeviceMediaItem(
                        uri = uri,
                        isVideo = isVid,
                        durationMs = parsedDurMs,
                        dateAddedSec = file.lastModified() / 1000L
                    )
                )
            }
        }
    } catch (_: Exception) {}

    // 3b. Include real images & videos imported into Plaspam's scoped media directory
    try {
        val sharedMediaDir = File(context.filesDir, "shared_media")
        val importedCandidates = buildList {
            sharedMediaDir.listFiles()?.let { addAll(it) }
            context.filesDir.listFiles()?.let { addAll(it) }
        }
        val importedMediaFiles = importedCandidates
            .filter { file ->
                val name = file.name
                file.isFile &&
                    (name.startsWith("plaspam_media_") || name.startsWith("status_media_")) &&
                    (name.endsWith(".jpg", ignoreCase = true) ||
                        name.endsWith(".jpeg", ignoreCase = true) ||
                        name.endsWith(".png", ignoreCase = true) ||
                        name.endsWith(".mp4", ignoreCase = true))
            }
            .distinctBy { it.name }
            .sortedByDescending { it.lastModified() }
            .take(10)

        importedMediaFiles.forEach { file ->
            val isVid = file.name.endsWith(".mp4", ignoreCase = true)
            val uri = try {
                if (file.parentFile?.name == "shared_media") {
                    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                } else {
                    Uri.fromFile(file)
                }
            } catch (_: Exception) {
                Uri.fromFile(file)
            }
            if (sortedDeviceItems.none { it.uri == uri }) {
                sortedDeviceItems.add(
                    RecentDeviceMediaItem(
                        uri = uri,
                        isVideo = isVid,
                        durationMs = if (isVid) 4000L else 0L,
                        dateAddedSec = file.lastModified() / 1000L
                    )
                )
            }
        }
    } catch (_: Exception) {}

    return sortedDeviceItems.sortedByDescending { it.dateAddedSec }
}

/**
 * Captures the real current viewfinder frame from [previewView] if available,
 * or returns null without generating any synthetic/test fallback image.
 */
internal fun captureRealViewfinderBitmapOrNull(previewView: PreviewView): Bitmap? {
    return try {
        val rawBmp = previewView.bitmap
        if (rawBmp != null && !rawBmp.isRecycled && rawBmp.width > 16 && rawBmp.height > 16) {
            val maxDim = 640
            val ratio = minOf(maxDim.toFloat() / rawBmp.width, maxDim.toFloat() / rawBmp.height, 1f)
            val targetW = (rawBmp.width * ratio).toInt().coerceAtLeast(16)
            val targetH = (rawBmp.height * ratio).toInt().coerceAtLeast(16)
            if (targetW != rawBmp.width || targetH != rawBmp.height) {
                Bitmap.createScaledBitmap(rawBmp, targetW, targetH, true)
            } else {
                rawBmp
            }
        } else {
            null
        }
    } catch (_: Exception) {
        null
    }
}
