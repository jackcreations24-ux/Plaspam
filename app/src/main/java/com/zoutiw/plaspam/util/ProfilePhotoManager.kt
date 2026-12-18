package com.zoutiw.plaspam.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.util.Base64
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream

/**
 * Unified Profile Photo Manager for Plaspam.
 * Works identically for users authenticated via Google Sign-In or Phone Number (SMS OTP),
 * persisting picked gallery images and camera captures into app-internal storage so URIs
 * never expire across app restarts or cause conflicts between auth providers.
 */
object ProfilePhotoManager {

    const val DEFAULT_AVATAR_URL = ""

    fun persistPickedUriToInternalStorage(
        context: Context,
        sourceUri: Uri,
        uid: String?
    ): String {
        val rawUriString = sourceUri.toString()
        if (rawUriString.startsWith("http://") || rawUriString.startsWith("https://") || rawUriString.startsWith("file://")) {
            return rawUriString
        }
        return try {
            val safeUid = (uid ?: "user").replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
            val dir = File(context.filesDir, "profile_photos").apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "avatar_${safeUid}_${System.currentTimeMillis()}.jpg")
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(destFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (destFile.exists() && destFile.length() > 0L) {
                Uri.fromFile(destFile).toString()
            } else {
                rawUriString
            }
        } catch (_: Exception) {
            rawUriString
        }
    }

    fun persistCapturedBitmapToInternalStorage(
        context: Context,
        bitmap: Bitmap,
        uid: String?
    ): String {
        return try {
            val safeUid = (uid ?: "user").replace(Regex("[^a-zA-Z0-9_\\-]"), "_").take(36)
            val dir = File(context.filesDir, "profile_photos").apply {
                if (!exists()) mkdirs()
            }
            val destFile = File(dir, "camera_${safeUid}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(destFile).use { output ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, output)
            }
            if (destFile.exists() && destFile.length() > 0L) {
                Uri.fromFile(destFile).toString()
            } else {
                DEFAULT_AVATAR_URL
            }
        } catch (_: Exception) {
            DEFAULT_AVATAR_URL
        }
    }

    fun compressAvatarToDataUri(
        context: Context,
        sourceUri: Uri
    ): String? = compressImageUriToDataUri(
        context = context,
        sourceUri = sourceUri,
        maxDimensionPx = 280,
        maxOutputChars = 60_000
    )

    fun compressCoverToDataUri(
        context: Context,
        sourceUri: Uri
    ): String? = compressImageUriToDataUri(
        context = context,
        sourceUri = sourceUri,
        maxDimensionPx = 720,
        maxOutputChars = 135_000
    )

    fun compressBitmapToDataUri(
        bitmap: Bitmap,
        maxDimensionPx: Int = 280,
        maxOutputChars: Int = 60_000
    ): String? {
        return try {
            val maxDim = maxOf(bitmap.width, bitmap.height)
            val scaled = if (maxDim > maxDimensionPx && maxDim > 0) {
                val ratio = maxDimensionPx.toFloat() / maxDim.toFloat()
                Bitmap.createScaledBitmap(
                    bitmap,
                    (bitmap.width * ratio).toInt().coerceAtLeast(1),
                    (bitmap.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
            } else {
                bitmap
            }
            var bestDataUri: String? = null
            for (quality in listOf(84, 72, 60, 48, 36)) {
                val baos = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, baos)
                val encoded = "data:image/jpeg;base64," + Base64.encodeToString(baos.toByteArray(), Base64.NO_WRAP)
                bestDataUri = encoded
                if (encoded.length <= maxOutputChars) break
            }
            if (scaled !== bitmap) scaled.recycle()
            bestDataUri?.takeIf { it.length <= maxOutputChars }
        } catch (_: Exception) {
            null
        }
    }

    fun compressImageUriToDataUri(
        context: Context,
        sourceUri: Uri,
        maxDimensionPx: Int,
        maxOutputChars: Int
    ): String? {
        val raw = sourceUri.toString().trim()
        if (raw.startsWith("data:image", ignoreCase = true) && raw.length <= maxOutputChars) {
            return raw
        }
        return try {
            val openStream: () -> java.io.InputStream? = {
                when (sourceUri.scheme?.lowercase()) {
                    "file" -> sourceUri.path?.let { File(it) }?.takeIf { it.exists() }?.inputStream()
                    else -> context.contentResolver.openInputStream(sourceUri)
                }
            }
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            openStream()?.use { BitmapFactory.decodeStream(it, null, bounds) } ?: return null
            val rawW = bounds.outWidth
            val rawH = bounds.outHeight
            if (rawW <= 0 || rawH <= 0) return null

            var sampleSize = 1
            while ((rawW / sampleSize) > maxDimensionPx * 2 || (rawH / sampleSize) > maxDimensionPx * 2) {
                sampleSize *= 2
            }
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = openStream()?.use { BitmapFactory.decodeStream(it, null, decodeOpts) } ?: return null

            val orientation = runCatching {
                openStream()?.use { stream ->
                    ExifInterface(stream).getAttributeInt(
                        ExifInterface.TAG_ORIENTATION,
                        ExifInterface.ORIENTATION_NORMAL
                    )
                }
            }.getOrNull() ?: ExifInterface.ORIENTATION_NORMAL

            val rotated = when (orientation) {
                ExifInterface.ORIENTATION_ROTATE_90 -> rotateBitmap(decoded, 90f)
                ExifInterface.ORIENTATION_ROTATE_180 -> rotateBitmap(decoded, 180f)
                ExifInterface.ORIENTATION_ROTATE_270 -> rotateBitmap(decoded, 270f)
                else -> decoded
            }
            val result = compressBitmapToDataUri(rotated, maxDimensionPx, maxOutputChars)
            if (rotated !== decoded) decoded.recycle()
            if (rotated !== decoded && !rotated.isRecycled) rotated.recycle()
            result
        } catch (_: Exception) {
            null
        }
    }

    private fun rotateBitmap(source: Bitmap, degrees: Float): Bitmap {
        val matrix = Matrix().apply { postRotate(degrees) }
        return Bitmap.createBitmap(source, 0, 0, source.width, source.height, matrix, true)
    }

    fun resolveDisplayAvatar(photoUrl: String?): String {
        return photoUrl?.trim()?.takeIf { it.isNotEmpty() } ?: DEFAULT_AVATAR_URL
    }
}
