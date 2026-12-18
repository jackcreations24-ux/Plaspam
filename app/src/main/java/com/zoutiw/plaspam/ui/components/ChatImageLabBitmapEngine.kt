package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Typeface
import android.media.ExifInterface
import android.net.Uri
import android.provider.MediaStore
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.graphics.toArgb
import androidx.core.content.FileProvider
import androidx.core.content.res.ResourcesCompat
import java.io.File
import java.io.FileOutputStream
import kotlin.math.min

/**
 * Decodes a Bitmap from [uri] supporting all image formats (JPEG, PNG, WebP, HEIC, BMP, GIF)
 * while strictly reading EXIF and MediaStore orientation metadata so portrait images NEVER
 * rotate sideways into landscape mode.
 */
internal fun decodeUriPreservingOrientation(context: Context, uri: Uri): Bitmap {
    return try {
        val exifOrientation = try {
            context.contentResolver.openInputStream(uri)?.use { exifStream ->
                val exif = ExifInterface(exifStream)
                exif.getAttributeInt(
                    ExifInterface.TAG_ORIENTATION,
                    ExifInterface.ORIENTATION_UNDEFINED
                )
            } ?: ExifInterface.ORIENTATION_UNDEFINED
        } catch (_: Exception) {
            ExifInterface.ORIENTATION_UNDEFINED
        }

        val mediaStoreRotationDegrees = if (
            exifOrientation == ExifInterface.ORIENTATION_UNDEFINED ||
            exifOrientation == ExifInterface.ORIENTATION_NORMAL
        ) {
            queryMediaStoreOrientationDegrees(context, uri)
        } else {
            0
        }

        val boundsOptions = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        context.contentResolver.openInputStream(uri)?.use { boundsStream ->
            BitmapFactory.decodeStream(boundsStream, null, boundsOptions)
        }

        val decodeOptions = BitmapFactory.Options().apply {
            inSampleSize = calculateSafeSampleSize(boundsOptions.outWidth, boundsOptions.outHeight, 2048)
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }

        val rawBitmap = context.contentResolver.openInputStream(uri)?.use { decodeStream ->
            BitmapFactory.decodeStream(decodeStream, null, decodeOptions)
        } ?: return createFallbackStudioBitmap()

        applyUprightOrientationMatrix(rawBitmap, exifOrientation, mediaStoreRotationDegrees)
    } catch (_: Exception) {
        createFallbackStudioBitmap()
    }
}

private fun queryMediaStoreOrientationDegrees(context: Context, uri: Uri): Int {
    return try {
        context.contentResolver.query(
            uri,
            arrayOf(MediaStore.Images.ImageColumns.ORIENTATION),
            null,
            null,
            null
        )?.use { cursor ->
            if (cursor.moveToFirst()) {
                cursor.getInt(0)
            } else {
                0
            }
        } ?: 0
    } catch (_: Exception) {
        0
    }
}

private fun calculateSafeSampleSize(width: Int, height: Int, maxDimension: Int): Int {
    var inSampleSize = 1
    if (width > maxDimension || height > maxDimension) {
        val halfW = width / 2
        val halfH = height / 2
        while ((halfW / inSampleSize) >= maxDimension || (halfH / inSampleSize) >= maxDimension) {
            inSampleSize *= 2
        }
    }
    return inSampleSize.coerceAtLeast(1)
}

internal fun applyUprightOrientationMatrix(
    bitmap: Bitmap,
    exifOrientation: Int,
    mediaStoreDegrees: Int = 0
): Bitmap {
    val matrix = Matrix()
    when (exifOrientation) {
        ExifInterface.ORIENTATION_ROTATE_90 -> matrix.postRotate(90f)
        ExifInterface.ORIENTATION_ROTATE_180 -> matrix.postRotate(180f)
        ExifInterface.ORIENTATION_ROTATE_270 -> matrix.postRotate(270f)
        ExifInterface.ORIENTATION_FLIP_HORIZONTAL -> matrix.postScale(-1f, 1f)
        ExifInterface.ORIENTATION_FLIP_VERTICAL -> matrix.postScale(1f, -1f)
        ExifInterface.ORIENTATION_TRANSPOSE -> {
            matrix.postRotate(90f)
            matrix.postScale(-1f, 1f)
        }
        ExifInterface.ORIENTATION_TRANSVERSE -> {
            matrix.postRotate(270f)
            matrix.postScale(-1f, 1f)
        }
        else -> {
            if (mediaStoreDegrees != 0 && mediaStoreDegrees % 360 != 0) {
                matrix.postRotate(mediaStoreDegrees.toFloat())
            } else {
                return bitmap
            }
        }
    }
    return try {
        Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
    } catch (_: Exception) {
        bitmap
    }
}

private fun createFallbackStudioBitmap(): Bitmap {
    val bmp = Bitmap.createBitmap(720, 900, Bitmap.Config.ARGB_8888)
    val canvas = android.graphics.Canvas(bmp)
    canvas.drawColor(android.graphics.Color.parseColor("#F4F7FB"))
    return bmp
}

/**
 * Renders all Freehand Brush Strokes, 3D Stickers, and Colored/Custom-Font Text overlays
 * onto the cropped Bitmap and writes the composed image to cache.
 */
internal fun exportEditedLabBitmap(
    context: Context,
    fallbackUri: Uri,
    baseBitmap: Bitmap?,
    brushStrokes: List<LabBrushStroke>,
    overlays: List<LabOverlayItem>
): String {
    val source = baseBitmap ?: return fallbackUri.toString()
    return try {
        val mutableBmp = source.copy(Bitmap.Config.ARGB_8888, true)
        val canvas = android.graphics.Canvas(mutableBmp)
        val w = mutableBmp.width.toFloat().coerceAtLeast(1f)
        val h = mutableBmp.height.toFloat().coerceAtLeast(1f)
        val minDim = min(w, h)

        // 1. Draw all Freehand Brush Strokes
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeCap = Paint.Cap.ROUND
            strokeJoin = Paint.Join.ROUND
        }
        brushStrokes.forEach { stroke ->
            paint.color = stroke.color.toArgb()
            paint.strokeWidth = minDim * stroke.strokeWidthNormalized
            val pts = stroke.normalizedPoints
            if (pts.size == 1) {
                paint.style = Paint.Style.FILL
                canvas.drawCircle(pts[0].x * w, pts[0].y * h, paint.strokeWidth * 0.6f, paint)
                paint.style = Paint.Style.STROKE
            } else if (pts.size > 1) {
                val androidPath = android.graphics.Path().apply {
                    moveTo(pts[0].x * w, pts[0].y * h)
                    for (i in 1 until pts.size) {
                        lineTo(pts[i].x * w, pts[i].y * h)
                    }
                }
                canvas.drawPath(androidPath, paint)
            }
        }

        // 2. Draw all 3D Stickers & Colored Text Overlays with their custom Typeface
        overlays.forEach { item ->
            val cx = item.centerXNormalized * w
            val cy = item.centerYNormalized * h
            canvas.save()
            canvas.translate(cx, cy)
            canvas.rotate(item.rotationDegrees)
            canvas.scale(item.scale, item.scale)

            if (item.isSticker) {
                val stickerBmp = EmojiBitmapCache.loadOrDecode(context, item.stickerAssetPath)?.asAndroidBitmap()
                if (stickerBmp != null) {
                    val targetSize = minDim * 0.18f
                    val half = targetSize / 2f
                    val dstRect = android.graphics.RectF(-half, -half, half, half)
                    canvas.drawBitmap(stickerBmp, null, dstRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                }
            } else if (item.text.isNotBlank()) {
                val customTypeface = try {
                    ResourcesCompat.getFont(context, item.fontStyle.fontResId)
                } catch (_: Exception) {
                    null
                } ?: Typeface.create(Typeface.DEFAULT, Typeface.BOLD)

                val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = item.textColor.toArgb()
                    textSize = minDim * 0.06f
                    typeface = customTypeface
                    textAlign = Paint.Align.CENTER
                    setShadowLayer(6f, 0f, 2f, android.graphics.Color.argb(120, 0, 0, 0))
                }
                canvas.drawText(item.text, 0f, textPaint.textSize * 0.35f, textPaint)
            }
            canvas.restore()
        }

        val hasTransparency = mutableBmp.hasAlpha() && fallbackUri.toString().lowercase().endsWith(".png")
        val ext = if (hasTransparency) "png" else "jpg"
        val labDir = File(context.cacheDir, "shared_lab_media").apply { mkdirs() }
        val outFile = File(labDir, "plaspam_lab_img_${System.currentTimeMillis()}.$ext")
        FileOutputStream(outFile).use { out ->
            if (hasTransparency) {
                mutableBmp.compress(Bitmap.CompressFormat.PNG, 100, out)
            } else {
                mutableBmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
        }
        try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                outFile
            ).toString()
        } catch (_: Exception) {
            Uri.fromFile(outFile).toString()
        }
    } catch (_: Exception) {
        fallbackUri.toString()
    }
}
