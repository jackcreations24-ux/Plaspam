package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.calculatePan
import androidx.compose.foundation.gestures.calculateRotation
import androidx.compose.foundation.gestures.calculateZoom
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.positionChanged
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlin.math.abs
import kotlin.math.min
import kotlin.math.roundToInt

@Composable
internal fun ChatImageLabStage(
    bmp: Bitmap,
    containerWidthPx: Float,
    containerHeightPx: Float,
    activeTool: ImageLabToolMode,
    selectedColor: Color,
    cropRect: CropRectNormalized,
    onCropRectChange: (CropRectNormalized) -> Unit,
    brushStrokes: SnapshotStateList<LabBrushStroke>,
    activeStrokePoints: SnapshotStateList<Offset>,
    overlayItems: SnapshotStateList<LabOverlayItem>,
    selectedOverlayId: Long?,
    onSelectOverlayId: (Long?) -> Unit,
    draggingOverlayId: Long?,
    onDraggingOverlayIdChange: (Long?) -> Unit,
    isHoveringTrashZone: Boolean,
    onHoveringTrashZoneChange: (Boolean) -> Unit,
    onRecordUndo: () -> Unit,
    onOpenEditOverlay: (LabOverlayItem) -> Unit,
    onRemoveOverlayById: (Long) -> Unit
) {
    val density = LocalDensity.current
    val bmpRatio = bmp.width.toFloat() / bmp.height.toFloat().coerceAtLeast(1f)
    val containerRatio = containerWidthPx / containerHeightPx

    val displayedWidthPx = if (bmpRatio > containerRatio) {
        containerWidthPx
    } else {
        containerHeightPx * bmpRatio
    }
    val displayedHeightPx = if (bmpRatio > containerRatio) {
        containerWidthPx / bmpRatio
    } else {
        containerHeightPx
    }

    val displayedWidthDp = with(density) { displayedWidthPx.toDp() }
    val displayedHeightDp = with(density) { displayedHeightPx.toDp() }

    val latestActiveTool by rememberUpdatedState(activeTool)
    val latestSelectedId by rememberUpdatedState(selectedOverlayId)
    val latestHoveringTrash by rememberUpdatedState(isHoveringTrashZone)

    Box(
        modifier = Modifier
            .size(width = displayedWidthDp, height = displayedHeightDp)
            .pointerInput(displayedWidthPx, displayedHeightPx) {
                // Full-stage 2-finger pinch-to-zoom & rotate anywhere on the image canvas
                awaitEachGesture {
                    awaitFirstDown(requireUnconsumed = false)
                    var recordedUndoForPinch = false
                    do {
                        val event = awaitPointerEvent()
                        val pressedCount = event.changes.count { it.pressed }
                        val toolNow = latestActiveTool
                        if (pressedCount >= 2 &&
                            toolNow != ImageLabToolMode.CROP_FREE &&
                            toolNow != ImageLabToolMode.BRUSH &&
                            overlayItems.isNotEmpty()
                        ) {
                            val targetId = latestSelectedId ?: overlayItems.last().id
                            val targetIdx = overlayItems.indexOfFirst { it.id == targetId }
                            if (targetIdx >= 0) {
                                val rawZoom = event.calculateZoom()
                                val rawRotation = event.calculateRotation()
                                val rawPan = event.calculatePan()
                                val smoothZoom = 1f + (rawZoom - 1f) * 0.92f
                                if (abs(smoothZoom - 1f) > 0.002f || abs(rawRotation) > 0.15f || rawPan != Offset.Zero) {
                                    if (!recordedUndoForPinch) {
                                        onRecordUndo()
                                        recordedUndoForPinch = true
                                    }
                                    onSelectOverlayId(targetId)
                                    val current = overlayItems[targetIdx]
                                    val updatedScale = (current.scale * smoothZoom).coerceIn(0.35f, 4.5f)
                                    val updatedRotation = if (abs(rawRotation) > 0.15f) {
                                        current.rotationDegrees + rawRotation * 0.9f
                                    } else {
                                        current.rotationDegrees
                                    }
                                    val updatedX = (current.centerXNormalized + (rawPan.x / displayedWidthPx)).coerceIn(0.05f, 0.95f)
                                    val updatedY = (current.centerYNormalized + (rawPan.y / displayedHeightPx)).coerceIn(0.05f, 0.96f)
                                    overlayItems[targetIdx] = current.copy(
                                        centerXNormalized = updatedX,
                                        centerYNormalized = updatedY,
                                        scale = updatedScale,
                                        rotationDegrees = updatedRotation
                                    )
                                    event.changes.forEach { change ->
                                        if (change.positionChanged()) change.consume()
                                    }
                                }
                            }
                        }
                    } while (event.changes.any { it.pressed })
                }
            }
            .testTag("image_lab_canvas_box")
    ) {
        // 1. Centered Source/Working Image
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = "Imaj nan laboratwa",
            contentScale = ContentScale.Fit,
            modifier = Modifier.fillMaxSize()
        )

        // 2. Freehand Brush Drawing Canvas Layer
        val latestSelectedColor by rememberUpdatedState(selectedColor)
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (activeTool == ImageLabToolMode.BRUSH) {
                        Modifier.pointerInput(Unit) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    activeStrokePoints.clear()
                                    activeStrokePoints.add(
                                        Offset(
                                            x = (offset.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f),
                                            y = (offset.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        )
                                    )
                                },
                                onDrag = { change, _ ->
                                    change.consume()
                                    activeStrokePoints.add(
                                        Offset(
                                            x = (change.position.x / size.width.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f),
                                            y = (change.position.y / size.height.toFloat().coerceAtLeast(1f)).coerceIn(0f, 1f)
                                        )
                                    )
                                },
                                onDragEnd = {
                                    if (activeStrokePoints.isNotEmpty()) {
                                        onRecordUndo()
                                        brushStrokes.add(
                                            LabBrushStroke(
                                                normalizedPoints = activeStrokePoints.toList(),
                                                color = latestSelectedColor
                                            )
                                        )
                                        activeStrokePoints.clear()
                                    }
                                },
                                onDragCancel = { activeStrokePoints.clear() }
                            )
                        }
                    } else {
                        Modifier
                    }
                )
        ) {
            val drawStrokePath = { points: List<Offset>, strokeColor: Color, strokeWidthNorm: Float ->
                if (points.size == 1) {
                    val pt = points.first()
                    drawCircle(
                        color = strokeColor,
                        radius = (min(size.width, size.height) * strokeWidthNorm) * 0.6f,
                        center = Offset(pt.x * size.width, pt.y * size.height)
                    )
                } else if (points.size > 1) {
                    val path = Path().apply {
                        val first = points.first()
                        moveTo(first.x * size.width, first.y * size.height)
                        for (i in 1 until points.size) {
                            val pt = points[i]
                            lineTo(pt.x * size.width, pt.y * size.height)
                        }
                    }
                    drawPath(
                        path = path,
                        color = strokeColor,
                        style = Stroke(
                            width = min(size.width, size.height) * strokeWidthNorm,
                            cap = StrokeCap.Round,
                            join = StrokeJoin.Round
                        )
                    )
                }
            }

            brushStrokes.forEach { stroke ->
                drawStrokePath(stroke.normalizedPoints, stroke.color, stroke.strokeWidthNormalized)
            }
            if (activeStrokePoints.isNotEmpty()) {
                drawStrokePath(activeStrokePoints, latestSelectedColor, 0.012f)
            }
        }

        // 3. Interactive 3D Stickers & Colored Text Overlays
        overlayItems.forEach { item ->
            val itemOffsetX = (item.centerXNormalized * displayedWidthPx).roundToInt()
            val itemOffsetY = (item.centerYNormalized * displayedHeightPx).roundToInt()
            val isSelected = selectedOverlayId == item.id

            Box(
                modifier = Modifier
                    .offset {
                        IntOffset(
                            x = itemOffsetX - with(density) { 48.dp.roundToPx() },
                            y = itemOffsetY - with(density) { 42.dp.roundToPx() }
                        )
                    }
                    .pointerInput(item.id, displayedWidthPx, displayedHeightPx) {
                        awaitEachGesture {
                            awaitFirstDown(requireUnconsumed = false)
                            var recordedUndoForGesture = false
                            var didMove = false
                            do {
                                val event = awaitPointerEvent()
                                val pointerCount = event.changes.count { it.pressed }
                                val canceled = event.changes.any { it.isConsumed }
                                if (!canceled && pointerCount == 1) {
                                    val panChange = event.calculatePan()
                                    if (panChange != Offset.Zero) {
                                        val currentIdx = overlayItems.indexOfFirst { it.id == item.id }
                                        if (currentIdx >= 0) {
                                            if (!recordedUndoForGesture) {
                                                onRecordUndo()
                                                recordedUndoForGesture = true
                                            }
                                            didMove = true
                                            onSelectOverlayId(item.id)
                                            onDraggingOverlayIdChange(item.id)
                                            val current = overlayItems[currentIdx]
                                            val newX = (current.centerXNormalized + (panChange.x / displayedWidthPx)).coerceIn(0.05f, 0.95f)
                                            val newY = (current.centerYNormalized + (panChange.y / displayedHeightPx)).coerceIn(0.05f, 0.96f)
                                            onHoveringTrashZoneChange(newY >= 0.87f && abs(newX - 0.5f) <= 0.24f)
                                            overlayItems[currentIdx] = current.copy(
                                                centerXNormalized = newX,
                                                centerYNormalized = newY
                                            )
                                        }
                                        event.changes.forEach { change ->
                                            if (change.positionChanged()) change.consume()
                                        }
                                    }
                                }
                            } while (event.changes.any { it.pressed })

                            if (didMove) {
                                if (latestHoveringTrash) {
                                    val idx = overlayItems.indexOfFirst { it.id == item.id }
                                    if (idx >= 0) {
                                        overlayItems.removeAt(idx)
                                        if (latestSelectedId == item.id) onSelectOverlayId(null)
                                    }
                                }
                                onDraggingOverlayIdChange(null)
                                onHoveringTrashZoneChange(false)
                            }
                        }
                    },
                contentAlignment = Alignment.Center
            ) {
                Row(
                    modifier = Modifier.graphicsLayer {
                        scaleX = item.scale
                        scaleY = item.scale
                        rotationZ = item.rotationDegrees
                    },
                    verticalAlignment = Alignment.Top,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .then(
                                if (isSelected) {
                                    Modifier
                                        .border(
                                            width = 1.2.dp,
                                            color = Color.White.copy(alpha = 0.85f),
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        .padding(6.dp)
                                } else {
                                    Modifier.padding(6.dp)
                                }
                            )
                            .clickable { onOpenEditOverlay(item) }
                            .testTag("image_lab_overlay_${item.id}"),
                        contentAlignment = Alignment.Center
                    ) {
                        if (item.isSticker) {
                            Plaspam3DEmojiImage(
                                filePath = item.stickerAssetPath,
                                contentDescription = item.stickerName,
                                size = 76.dp,
                                eagerInlineLoad = true
                            )
                        } else {
                            Text(
                                text = item.text,
                                fontFamily = item.fontStyle.toComposeFontFamily(),
                                fontWeight = item.fontStyle.fontWeight,
                                fontSize = 24.sp,
                                color = item.textColor,
                                textAlign = TextAlign.Center,
                                modifier = Modifier
                                    .background(Color.Black.copy(alpha = 0.24f), RoundedCornerShape(10.dp))
                                    .padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }

                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(26.dp)
                                .shadow(4.dp, CircleShape)
                                .background(Color(0xFFE11D48), CircleShape)
                                .border(1.2.dp, Color.White, CircleShape)
                                .clickable { onRemoveOverlayById(item.id) }
                                .testTag("image_lab_delete_overlay_${item.id}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Retire eleman sa a",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Drag-to-Trash Pill at bottom center of the image stage while dragging an item
        androidx.compose.animation.AnimatedVisibility(
            visible = draggingOverlayId != null,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 12.dp)
        ) {
            Row(
                modifier = Modifier
                    .shadow(6.dp, RoundedCornerShape(20.dp))
                    .background(
                        if (isHoveringTrashZone) Color(0xFFE11D48) else Color(0xCC111827),
                        RoundedCornerShape(20.dp)
                    )
                    .border(1.dp, Color.White.copy(alpha = 0.6f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = "Glise pou retire",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isHoveringTrashZone) "Lage pou retire l" else "Glise isit pou retire",
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // 4. Interactive Free-Form Crop Overlay (`CROP_FREE` mode)
        if (activeTool == ImageLabToolMode.CROP_FREE) {
            FreeFormCropOverlay(
                cropRect = cropRect,
                onCropRectChange = onCropRectChange,
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("image_lab_crop_overlay")
            )
        }
    }
}
