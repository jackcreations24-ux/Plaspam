package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs
import kotlin.math.sin

internal fun renderDeterministicVideoFrameBitmap(rawVideoUrl: String): Bitmap {
    val clean = VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(rawVideoUrl)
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
    val isSquareHint = lower.contains("square") || lower.contains("1_1") || lower.contains("1x1")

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

    val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(0f, 0f, width.toFloat(), height.toFloat(), palette[0], palette[1], Shader.TileMode.CLAMP)
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), bgPaint)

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
            val y = (height * 0.54f) + sin((x * 0.022f) + phase) * 26f + sin((x * 0.051f) - phase) * 12f
            lineTo(x.toFloat(), y)
        }
        lineTo(width.toFloat(), height.toFloat())
        close()
    }
    canvas.drawPath(wavePath, wavePaint)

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
        canvas.drawRoundRect(RectF(left, centerY - barH / 2f, left + 7f, centerY + barH / 2f), 3.5f, 3.5f, barPaint)
    }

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
        customThumbnailUrl.ifBlank { VideoThumbnailGenerator.parseCustomThumbnailFromMediaUrl(videoUrl) }.trim()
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
        val cleanVideoUrl = remember(videoUrl) { VideoThumbnailGenerator.stripCustomThumbnailFromMediaUrl(videoUrl) }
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
                onAspectRatioResolved?.invoke((bitmap.width.toFloat() / bitmap.height.toFloat()).coerceIn(0.45f, 2.35f))
            }
        }

        LaunchedEffect(cleanVideoUrl) {
            if (cleanVideoUrl.startsWith("http://") || cleanVideoUrl.startsWith("https://")) {
                bitmap = withContext(Dispatchers.IO) {
                    VideoThumbnailGenerator.getOrCreateVideoThumbnailBitmap(
                        context = context,
                        videoUrl = cleanVideoUrl,
                        allowNetworkFetch = true
                    )
                }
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
