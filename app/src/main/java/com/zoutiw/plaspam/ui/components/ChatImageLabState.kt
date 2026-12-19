package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import com.zoutiw.plaspam.data.model.EmojiItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt

@Stable
internal class ChatImageLabStateHolder(
    private val context: Context,
    initialUri: Uri,
    initialDecodedBitmap: Bitmap?
) {
    var workingBitmap by mutableStateOf(initialDecodedBitmap)
    val imageQueue = mutableStateListOf(LabQueuedImageEntry(uri = initialUri, bitmap = initialDecodedBitmap))
    var activeQueueIndex by mutableIntStateOf(0)

    var activeTool by mutableStateOf(ImageLabToolMode.NONE)
    var selectedColor by mutableStateOf(LAB_COLOR_PALETTE[0])
    var selectedFontStyle by mutableStateOf(LabTextFontStyle.MODERN)
    var captionText by mutableStateOf("")
    var labEmojiSheetOpen by mutableStateOf(false)
    var isExporting by mutableStateOf(false)

    var cropRect by mutableStateOf(CropRectNormalized())
    val brushStrokes = mutableStateListOf<LabBrushStroke>()
    val activeStrokePoints = mutableStateListOf<Offset>()
    val overlayItems = mutableStateListOf<LabOverlayItem>()
    var nextOverlayId by mutableIntStateOf(1)
    var selectedOverlayId by mutableStateOf<Long?>(null)
    var pendingOverlayText by mutableStateOf("")
    var editingOverlayId by mutableStateOf<Long?>(null)
    var draggingOverlayId by mutableStateOf<Long?>(null)
    var isHoveringTrashZone by mutableStateOf(false)
    val undoStack = mutableStateListOf<LabHistorySnapshot>()
    val redoStack = mutableStateListOf<LabHistorySnapshot>()

    fun syncCurrentToQueue() {
        if (activeQueueIndex in imageQueue.indices) {
            val currentEntry = imageQueue[activeQueueIndex]
            imageQueue[activeQueueIndex] = currentEntry.copy(
                bitmap = workingBitmap,
                cropRect = cropRect,
                brushStrokes = brushStrokes.toList(),
                overlayItems = overlayItems.toList()
            )
        }
    }

    fun switchActiveQueueImage(targetIndex: Int) {
        if (targetIndex in imageQueue.indices && targetIndex != activeQueueIndex) {
            syncCurrentToQueue()
            activeQueueIndex = targetIndex
            val nextEntry = imageQueue[targetIndex]
            workingBitmap = nextEntry.bitmap ?: decodeUriPreservingOrientation(context, nextEntry.uri)
            cropRect = nextEntry.cropRect
            brushStrokes.clear()
            brushStrokes.addAll(nextEntry.brushStrokes)
            overlayItems.clear()
            overlayItems.addAll(nextEntry.overlayItems)
            selectedOverlayId = null
            editingOverlayId = null
            pendingOverlayText = ""
            undoStack.clear()
            redoStack.clear()
        }
    }

    fun appendPickedUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        syncCurrentToQueue()
        uris.forEach { pickedUri ->
            try {
                context.contentResolver.takePersistableUriPermission(
                    pickedUri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val decoded = decodeUriPreservingOrientation(context, pickedUri)
            imageQueue.add(LabQueuedImageEntry(uri = pickedUri, bitmap = decoded))
        }
        switchActiveQueueImage(imageQueue.lastIndex)
    }

    fun removeQueueImage(idx: Int) {
        if (imageQueue.size > 1 && idx in imageQueue.indices) {
            imageQueue.removeAt(idx)
            val nextIdx = activeQueueIndex.coerceIn(0, imageQueue.lastIndex)
            activeQueueIndex = -1
            switchActiveQueueImage(nextIdx)
        }
    }

    fun captureSnapshot(): LabHistorySnapshot = LabHistorySnapshot(
        bitmap = workingBitmap,
        cropRect = cropRect,
        brushStrokes = brushStrokes.toList(),
        overlayItems = overlayItems.toList()
    )

    fun recordUndoState() {
        undoStack.add(captureSnapshot())
        if (undoStack.size > 30) undoStack.removeAt(0)
        redoStack.clear()
    }

    private fun restoreSnapshot(snap: LabHistorySnapshot) {
        workingBitmap = snap.bitmap
        cropRect = snap.cropRect
        brushStrokes.clear()
        brushStrokes.addAll(snap.brushStrokes)
        overlayItems.clear()
        overlayItems.addAll(snap.overlayItems)
        if (selectedOverlayId != null && overlayItems.none { it.id == selectedOverlayId }) {
            selectedOverlayId = null
        }
    }

    fun performUndo() {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.removeAt(undoStack.lastIndex)
            redoStack.add(captureSnapshot())
            restoreSnapshot(previous)
        }
    }

    fun performRedo() {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.lastIndex)
            undoStack.add(captureSnapshot())
            restoreSnapshot(next)
        }
    }

    fun removeSpecificOverlayById(targetId: Long) {
        val idx = overlayItems.indexOfFirst { it.id == targetId }
        if (idx >= 0) {
            recordUndoState()
            overlayItems.removeAt(idx)
            if (selectedOverlayId == targetId) selectedOverlayId = null
            if (editingOverlayId == targetId) {
                editingOverlayId = null
                pendingOverlayText = ""
                if (activeTool == ImageLabToolMode.TEXT) activeTool = ImageLabToolMode.NONE
            }
        }
    }

    fun applyCurrentFreeCrop() {
        val currentBmp = workingBitmap ?: return
        if (cropRect.isFullImage) return
        val w = currentBmp.width
        val h = currentBmp.height
        val x = (cropRect.left * w).roundToInt().coerceIn(0, (w - 1).coerceAtLeast(0))
        val y = (cropRect.top * h).roundToInt().coerceIn(0, (h - 1).coerceAtLeast(0))
        val cropW = ((cropRect.right - cropRect.left) * w).roundToInt().coerceIn(1, (w - x).coerceAtLeast(1))
        val cropH = ((cropRect.bottom - cropRect.top) * h).roundToInt().coerceIn(1, (h - y).coerceAtLeast(1))
        try {
            recordUndoState()
            workingBitmap = Bitmap.createBitmap(currentBmp, x, y, cropW, cropH)
            cropRect = CropRectNormalized()
        } catch (_: Exception) {
            cropRect = CropRectNormalized()
        }
    }

    fun commitPendingTextOverlay() {
        val trimmed = pendingOverlayText.trim()
        val targetEditId = editingOverlayId
        if (targetEditId != null) {
            val existingIdx = overlayItems.indexOfFirst { it.id == targetEditId }
            if (existingIdx >= 0) {
                recordUndoState()
                if (trimmed.isNotEmpty()) {
                    overlayItems[existingIdx] = overlayItems[existingIdx].copy(
                        text = trimmed,
                        textColor = selectedColor,
                        fontStyle = selectedFontStyle
                    )
                    selectedOverlayId = targetEditId
                } else {
                    overlayItems.removeAt(existingIdx)
                    if (selectedOverlayId == targetEditId) selectedOverlayId = null
                }
            }
        } else if (trimmed.isNotEmpty()) {
            recordUndoState()
            val newId = (nextOverlayId++).toLong()
            overlayItems.add(
                LabOverlayItem(
                    id = newId,
                    isSticker = false,
                    text = trimmed,
                    textColor = selectedColor,
                    fontStyle = selectedFontStyle,
                    centerXNormalized = 0.5f,
                    centerYNormalized = (0.38f + (overlayItems.size % 4) * 0.12f).coerceIn(0.20f, 0.78f)
                )
            )
            selectedOverlayId = newId
        }
        pendingOverlayText = ""
        editingOverlayId = null
    }

    fun addStickerOverlay(emojiItem: EmojiItem) {
        recordUndoState()
        val newId = (nextOverlayId++).toLong()
        overlayItems.add(
            LabOverlayItem(
                id = newId,
                isSticker = true,
                stickerAssetPath = emojiItem.filePath,
                stickerName = emojiItem.name,
                centerXNormalized = 0.5f,
                centerYNormalized = 0.5f
            )
        )
        selectedOverlayId = newId
        activeTool = ImageLabToolMode.NONE
    }

    fun updateActiveTextColor(newColor: Color) {
        selectedColor = newColor
        val targetId = editingOverlayId ?: selectedOverlayId ?: return
        val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
        if (idx >= 0 && overlayItems[idx].textColor != newColor) {
            recordUndoState()
            overlayItems[idx] = overlayItems[idx].copy(textColor = newColor)
        }
    }

    fun updateActiveTextFont(styleOption: LabTextFontStyle) {
        selectedFontStyle = styleOption
        val targetId = editingOverlayId ?: selectedOverlayId ?: return
        val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
        if (idx >= 0 && overlayItems[idx].fontStyle != styleOption) {
            recordUndoState()
            overlayItems[idx] = overlayItems[idx].copy(fontStyle = styleOption)
        }
    }
}

@Composable
internal fun rememberChatImageLabState(
    context: Context,
    imageUri: Uri
): ChatImageLabStateHolder {
    val initialDecodedBmp = remember(imageUri) {
        decodeUriPreservingOrientation(context, imageUri)
    }
    val state = remember(imageUri) {
        ChatImageLabStateHolder(context, imageUri, initialDecodedBmp)
    }
    LaunchedEffect(imageUri) {
        if (state.workingBitmap == null) {
            state.workingBitmap = withContext(Dispatchers.IO) {
                decodeUriPreservingOrientation(context, imageUri)
            }
        }
    }
    return state
}
