package com.zoutiw.plaspam.util

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.provider.OpenableColumns
import android.webkit.MimeTypeMap
import java.io.File
import java.util.Locale

data class LocalAudioTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationMs: Long,
    val contentUri: String,
    val mimeType: String = "audio/mpeg"
) {
    val displayLabel: String
        get() = if (artist.isNotBlank() &&
            !artist.equals("<unknown>", ignoreCase = true) &&
            !artist.equals("Odyo Telefòn", ignoreCase = true)
        ) {
            "$title • $artist"
        } else {
            title
        }

    val formattedDuration: String
        get() = LocalAudioLibraryHelper.formatDurationMs(durationMs)
}

object LocalAudioLibraryHelper {

    fun requiredAudioPermission(): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }
    }

    fun hasAudioLibraryPermission(context: Context): Boolean {
        return RuntimePermissionUtils.hasPermission(context, requiredAudioPermission())
    }

    fun formatDurationMs(durationMs: Long): String {
        val totalSeconds = (durationMs.coerceAtLeast(0L) / 1000L).toInt()
        val mins = totalSeconds / 60
        val secs = totalSeconds % 60
        return String.format(Locale.US, "%d:%02d", mins, secs)
    }

    fun queryDeviceAudioTracks(context: Context, limit: Int = 150): List<LocalAudioTrack> {
        if (!hasAudioLibraryPermission(context)) return emptyList()
        val tracks = mutableListOf<LocalAudioTrack>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.DISPLAY_NAME,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.MIME_TYPE
        )
        val selection = "${MediaStore.Audio.Media.DURATION} >= ?"
        val selectionArgs = arrayOf("500")
        val sortOrder = "${MediaStore.Audio.Media.DATE_ADDED} DESC, ${MediaStore.Audio.Media.TITLE} ASC"

        runCatching {
            context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                selectionArgs,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndex(MediaStore.Audio.Media._ID)
                val titleCol = cursor.getColumnIndex(MediaStore.Audio.Media.TITLE)
                val nameCol = cursor.getColumnIndex(MediaStore.Audio.Media.DISPLAY_NAME)
                val artistCol = cursor.getColumnIndex(MediaStore.Audio.Media.ARTIST)
                val durationCol = cursor.getColumnIndex(MediaStore.Audio.Media.DURATION)
                val mimeCol = cursor.getColumnIndex(MediaStore.Audio.Media.MIME_TYPE)

                while (cursor.moveToNext() && tracks.size < limit) {
                    val id = if (idCol >= 0) cursor.getLong(idCol) else continue
                    val rawTitle = if (titleCol >= 0) cursor.getString(titleCol).orEmpty().trim() else ""
                    val rawName = if (nameCol >= 0) cursor.getString(nameCol).orEmpty().trim() else ""
                    val rawArtist = if (artistCol >= 0) cursor.getString(artistCol).orEmpty().trim() else ""
                    val durationMs = if (durationCol >= 0) cursor.getLong(durationCol).coerceAtLeast(0L) else 0L
                    val mimeType = if (mimeCol >= 0) {
                        cursor.getString(mimeCol)?.takeIf { it.isNotBlank() } ?: "audio/mpeg"
                    } else {
                        "audio/mpeg"
                    }

                    val cleanTitle = rawTitle
                        .ifBlank { rawName.substringBeforeLast('.') }
                        .ifBlank { "Odyo #${tracks.size + 1}" }
                    val cleanArtist = if (rawArtist.isBlank() || rawArtist.equals("<unknown>", ignoreCase = true)) {
                        "Odyo Telefòn"
                    } else {
                        rawArtist
                    }
                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                        id
                    ).toString()

                    tracks.add(
                        LocalAudioTrack(
                            id = id.toString(),
                            title = cleanTitle,
                            artist = cleanArtist,
                            durationMs = durationMs,
                            contentUri = contentUri,
                            mimeType = mimeType
                        )
                    )
                }
            }
        }
        return tracks
    }

    fun resolveAudioTrackFromUri(context: Context, uri: Uri): LocalAudioTrack {
        val displayName = runCatching {
            context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameIndex >= 0 && cursor.moveToFirst()) {
                    cursor.getString(nameIndex)
                } else null
            }
        }.getOrNull()?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
            ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')?.takeIf { it.isNotBlank() }
            ?: "Odyo Telefòn"

        var metaTitle: String? = null
        var metaArtist: String? = null
        var durationMs = 0L

        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            metaTitle = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                ?.trim()?.takeIf { it.isNotBlank() }
            metaArtist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST)
                ?.trim()?.takeIf { it.isNotBlank() && !it.equals("<unknown>", ignoreCase = true) }
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull()?.coerceAtLeast(0L) ?: 0L
        } catch (_: Exception) {
        } finally {
            runCatching { retriever.release() }
        }

        val mimeType = runCatching { context.contentResolver.getType(uri) }.getOrNull() ?: "audio/mpeg"
        return LocalAudioTrack(
            id = "saf_${uri.toString().hashCode()}",
            title = metaTitle ?: displayName,
            artist = metaArtist ?: "Odyo Telefòn",
            durationMs = durationMs,
            contentUri = uri.toString(),
            mimeType = mimeType
        )
    }

    fun resolveAudioExtension(context: Context, uri: Uri): String {
        val pathLower = uri.toString().substringBefore("?").substringBefore("#").lowercase(Locale.US)
        val knownExts = listOf("wav", "mp3", "m4a", "aac", "ogg", "flac", "opus", "amr", "3gp")
        val pathExt = pathLower.substringAfterLast('.', "")
        if (pathExt in knownExts) return pathExt

        val mime = runCatching { context.contentResolver.getType(uri) }.getOrNull().orEmpty()
        val mimeExt = MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.lowercase(Locale.US)
        if (!mimeExt.isNullOrBlank()) return mimeExt

        return when {
            mime.contains("wav", ignoreCase = true) -> "wav"
            mime.contains("ogg", ignoreCase = true) -> "ogg"
            mime.contains("mpeg", ignoreCase = true) || mime.contains("mp3", ignoreCase = true) -> "mp3"
            else -> "m4a"
        }
    }

    fun persistAudioUriToInternalStorage(
        context: Context,
        rawUri: String,
        prefix: String = "plaspam_status_audio"
    ): String {
        val trimmed = rawUri.trim()
        if (trimmed.isEmpty()) return trimmed
        if (trimmed.startsWith("http://") || trimmed.startsWith("https://")) return trimmed

        val parsed = runCatching { Uri.parse(trimmed) }.getOrNull() ?: return trimmed
        if (trimmed.startsWith("file://")) {
            val sourcePath = parsed.path ?: return trimmed
            val sourceFile = File(sourcePath)
            if (!sourceFile.exists() || sourceFile.length() == 0L) return trimmed
            val filesDirPath = context.filesDir.absolutePath
            if (sourceFile.absolutePath.startsWith(filesDirPath)) {
                return trimmed
            }
            return runCatching {
                val ext = resolveAudioExtension(context, parsed)
                val destFile = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.$ext")
                sourceFile.inputStream().use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    Uri.fromFile(destFile).toString()
                } else {
                    trimmed
                }
            }.getOrDefault(trimmed)
        }

        if (trimmed.startsWith("content://")) {
            return runCatching {
                val ext = resolveAudioExtension(context, parsed)
                val destFile = File(context.filesDir, "${prefix}_${System.currentTimeMillis()}.$ext")
                context.contentResolver.openInputStream(parsed)?.use { input ->
                    destFile.outputStream().use { output ->
                        input.copyTo(output)
                    }
                }
                if (destFile.exists() && destFile.length() > 0L) {
                    Uri.fromFile(destFile).toString()
                } else {
                    trimmed
                }
            }.getOrDefault(trimmed)
        }

        return trimmed
    }
}
