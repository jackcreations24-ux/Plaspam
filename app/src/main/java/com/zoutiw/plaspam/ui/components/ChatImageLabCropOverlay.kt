package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.hypot

private const val CROP_HANDLE_NONE = 0
private const val CROP_HANDLE_TL = 1
private const val CROP_HANDLE_TR = 2
private const val CROP_HANDLE_BL = 3
private const val CROP_HANDLE_BR = 4
private const val CROP_HANDLE_TOP = 5
private const val CROP_HANDLE_BOTTOM = 6
private const val CROP_HANDLE_LEFT = 7
private const val CROP_HANDLE_RIGHT = 8
private const val CROP_HANDLE_MOVE = 9

/**
 * Silky-smooth, zero-jitter Free-Form Crop (`Crop Free`) overlay directly on the centered image.
 * Supports 4 corners, 4 edges, and interior pan with pixel-accurate touch targets and live state accumulation.
 */
@Composable
internal fun FreeFormCropOverlay(
    cropRect: CropRectNormalized,
    onCropRectChange: (CropRectNormalized) -> Unit,
    modifier: Modifier = Modifier
) {
    val latestCropRect by rememberUpdatedState(cropRect)
    val latestOnCropChange by rememberUpdatedState(onCropRectChange)

    Canvas(
        modifier = modifier
            .pointerInput(Unit) {
                val minSpan = 0.12f
                val cornerTouchRadiusPx = 38.dp.toPx()
                val edgeTouchRadiusPx = 28.dp.toPx()

                var activeHandle = CROP_HANDLE_NONE
                var liveRect = latestCropRect

                detectDragGestures(
                    onDragStart = { startOffset ->
                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        liveRect = latestCropRect

                        val leftPx = liveRect.left * w
                        val topPx = liveRect.top * h
                        val rightPx = liveRect.right * w
                        val bottomPx = liveRect.bottom * h

                        val distTL = hypot(startOffset.x - leftPx, startOffset.y - topPx)
                        val distTR = hypot(startOffset.x - rightPx, startOffset.y - topPx)
                        val distBL = hypot(startOffset.x - leftPx, startOffset.y - bottomPx)
                        val distBR = hypot(startOffset.x - rightPx, startOffset.y - bottomPx)

                        val minCornerDist = minOf(distTL, distTR, distBL, distBR)

                        activeHandle = when {
                            minCornerDist <= cornerTouchRadiusPx -> {
                                when (minCornerDist) {
                                    distTL -> CROP_HANDLE_TL
                                    distTR -> CROP_HANDLE_TR
                                    distBL -> CROP_HANDLE_BL
                                    else -> CROP_HANDLE_BR
                                }
                            }
                            abs(startOffset.y - topPx) <= edgeTouchRadiusPx && startOffset.x in leftPx..rightPx -> CROP_HANDLE_TOP
                            abs(startOffset.y - bottomPx) <= edgeTouchRadiusPx && startOffset.x in leftPx..rightPx -> CROP_HANDLE_BOTTOM
                            abs(startOffset.x - leftPx) <= edgeTouchRadiusPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_LEFT
                            abs(startOffset.x - rightPx) <= edgeTouchRadiusPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_RIGHT
                            startOffset.x in leftPx..rightPx && startOffset.y in topPx..bottomPx -> CROP_HANDLE_MOVE
                            else -> CROP_HANDLE_NONE
                        }
                    },
                    onDrag = { change, dragAmount ->
                        if (activeHandle == CROP_HANDLE_NONE) return@detectDragGestures
                        change.consume()

                        val w = size.width.toFloat().coerceAtLeast(1f)
                        val h = size.height.toFloat().coerceAtLeast(1f)
                        val dx = dragAmount.x / w
                        val dy = dragAmount.y / h

                        liveRect = when (activeHandle) {
                            CROP_HANDLE_TL -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(left = newLeft, top = newTop)
                            }
                            CROP_HANDLE_TR -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(right = newRight, top = newTop)
                            }
                            CROP_HANDLE_BL -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(left = newLeft, bottom = newBottom)
                            }
                            CROP_HANDLE_BR -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(right = newRight, bottom = newBottom)
                            }
                            CROP_HANDLE_TOP -> {
                                val newTop = (liveRect.top + dy).coerceIn(0f, liveRect.bottom - minSpan)
                                liveRect.copy(top = newTop)
                            }
                            CROP_HANDLE_BOTTOM -> {
                                val newBottom = (liveRect.bottom + dy).coerceIn(liveRect.top + minSpan, 1f)
                                liveRect.copy(bottom = newBottom)
                            }
                            CROP_HANDLE_LEFT -> {
                                val newLeft = (liveRect.left + dx).coerceIn(0f, liveRect.right - minSpan)
                                liveRect.copy(left = newLeft)
                            }
                            CROP_HANDLE_RIGHT -> {
                                val newRight = (liveRect.right + dx).coerceIn(liveRect.left + minSpan, 1f)
                                liveRect.copy(right = newRight)
                            }
                            CROP_HANDLE_MOVE -> {
                                val widthSpan = liveRect.right - liveRect.left
                                val heightSpan = liveRect.bottom - liveRect.top
                                val newLeft = (liveRect.left + dx).coerceIn(0f, 1f - widthSpan)
                                val newTop = (liveRect.top + dy).coerceIn(0f, 1f - heightSpan)
                                CropRectNormalized(
                                    left = newLeft,
                                    top = newTop,
                                    right = newLeft + widthSpan,
                                    bottom = newTop + heightSpan
                                )
                            }
                            else -> liveRect
                        }
                        latestOnCropChange(liveRect)
                    },
                    onDragEnd = { activeHandle = CROP_HANDLE_NONE },
                    onDragCancel = { activeHandle = CROP_HANDLE_NONE }
                )
            }
    ) {
        val leftPx = cropRect.left * size.width
        val topPx = cropRect.top * size.height
        val rightPx = cropRect.right * size.width
        val bottomPx = cropRect.bottom * size.height
        val cropW = (rightPx - leftPx).coerceAtLeast(1f)
        val cropH = (bottomPx - topPx).coerceAtLeast(1f)

        // Subtle dim outside the crop area
        val dimColor = Color.Black.copy(alpha = 0.38f)
        drawRect(color = dimColor, topLeft = Offset(0f, 0f), size = Size(size.width, topPx))
        drawRect(color = dimColor, topLeft = Offset(0f, bottomPx), size = Size(size.width, size.height - bottomPx))
        drawRect(color = dimColor, topLeft = Offset(0f, topPx), size = Size(leftPx, cropH))
        drawRect(color = dimColor, topLeft = Offset(rightPx, topPx), size = Size(size.width - rightPx, cropH))

        // Crisp 3D Glass Crop Border + Rule-of-Thirds Grid
        drawRect(
            color = Color.White,
            topLeft = Offset(leftPx, topPx),
            size = Size(cropW, cropH),
            style = Stroke(width = 2.dp.toPx())
        )

        val gridColor = Color.White.copy(alpha = 0.45f)
        val thirdW = cropW / 3f
        val thirdH = cropH / 3f
        for (i in 1..2) {
            drawLine(
                color = gridColor,
                start = Offset(leftPx + thirdW * i, topPx),
                end = Offset(leftPx + thirdW * i, bottomPx),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = gridColor,
                start = Offset(leftPx, topPx + thirdH * i),
                end = Offset(rightPx, topPx + thirdH * i),
                strokeWidth = 1.dp.toPx()
            )
        }

        // 4 Glossy Corner Handles + 4 Edge Pill Handles for effortless Free-Form Cropping
        val handleRadius = 9.dp.toPx()
        val corners = listOf(
            Offset(leftPx, topPx),
            Offset(rightPx, topPx),
            Offset(leftPx, bottomPx),
            Offset(rightPx, bottomPx)
        )
        corners.forEach { corner ->
            drawCircle(
                color = Color(0xFF6366F1),
                radius = handleRadius,
                center = corner
            )
            drawCircle(
                color = Color.White,
                radius = handleRadius * 0.55f,
                center = corner
            )
        }

        val pillLong = 22.dp.toPx()
        val pillShort = 5.dp.toPx()
        val midX = (leftPx + rightPx) / 2f
        val midY = (topPx + bottomPx) / 2f
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(midX - pillLong / 2f, topPx - pillShort / 2f),
            size = Size(pillLong, pillShort),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(midX - pillLong / 2f, bottomPx - pillShort / 2f),
            size = Size(pillLong, pillShort),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(leftPx - pillShort / 2f, midY - pillLong / 2f),
            size = Size(pillShort, pillLong),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(rightPx - pillShort / 2f, midY - pillLong / 2f),
            size = Size(pillShort, pillLong),
            cornerRadius = CornerRadius(pillShort, pillShort)
        )
    }
}
