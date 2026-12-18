package com.zoutiw.plaspam.ui.components

import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.roundToInt
@Composable
fun ChatImageLaboratory(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onSendEditedImage: (editedImageUri: String, caption: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val emojiRepository = remember {
        EmojiRepository.getInstance(context).apply { attachContextIfNeeded(context) }
    }
    val availableStickers = remember(emojiRepository) {
        emojiRepository.getUniqueEmojis().take(48)
    }

    val initialDecodedBmp = remember(imageUri) {
        decodeUriPreservingOrientation(context, imageUri)
    }
    var workingBitmap by remember(imageUri) {
        mutableStateOf<Bitmap?>(initialDecodedBmp)
    }

    val imageQueue = remember(imageUri) {
        mutableStateListOf(LabQueuedImageEntry(uri = imageUri, bitmap = initialDecodedBmp))
    }
    var activeQueueIndex by remember(imageUri) { mutableIntStateOf(0) }

    var activeTool by remember { mutableStateOf(ImageLabToolMode.NONE) }
    var selectedColor by remember { mutableStateOf(LAB_COLOR_PALETTE[0]) }
    var selectedFontStyle by remember { mutableStateOf(LabTextFontStyle.MODERN) }
    var captionText by remember { mutableStateOf("") }
    var labEmojiSheetOpen by remember { mutableStateOf(false) }
    var isExporting by remember { mutableStateOf(false) }

    var cropRect by remember { mutableStateOf(CropRectNormalized()) }
    val brushStrokes = remember { mutableStateListOf<LabBrushStroke>() }
    val activeStrokePoints = remember { mutableStateListOf<Offset>() }
    val overlayItems = remember { mutableStateListOf<LabOverlayItem>() }
    var nextOverlayId by remember { mutableIntStateOf(1) }
    var selectedOverlayId by remember { mutableStateOf<Long?>(null) }
    var pendingOverlayText by remember { mutableStateOf("") }
    var editingOverlayId by remember { mutableStateOf<Long?>(null) }
    var draggingOverlayId by remember { mutableStateOf<Long?>(null) }
    var isHoveringTrashZone by remember { mutableStateOf(false) }
    val undoStack = remember { mutableStateListOf<LabHistorySnapshot>() }
    val redoStack = remember { mutableStateListOf<LabHistorySnapshot>() }

    val syncCurrentToQueue: () -> Unit = {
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

    val switchActiveQueueImage: (Int) -> Unit = { targetIndex ->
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

    val addMoreImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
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
    }

    val captureSnapshot: () -> LabHistorySnapshot = {
        LabHistorySnapshot(
            bitmap = workingBitmap,
            cropRect = cropRect,
            brushStrokes = brushStrokes.toList(),
            overlayItems = overlayItems.toList()
        )
    }

    val recordUndoState: () -> Unit = {
        undoStack.add(captureSnapshot())
        if (undoStack.size > 30) undoStack.removeAt(0)
        redoStack.clear()
    }

    val restoreSnapshot: (LabHistorySnapshot) -> Unit = { snap ->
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

    val performUndo: () -> Unit = {
        if (undoStack.isNotEmpty()) {
            val previous = undoStack.removeAt(undoStack.lastIndex)
            redoStack.add(captureSnapshot())
            restoreSnapshot(previous)
        }
    }

    val performRedo: () -> Unit = {
        if (redoStack.isNotEmpty()) {
            val next = redoStack.removeAt(redoStack.lastIndex)
            undoStack.add(captureSnapshot())
            restoreSnapshot(next)
        }
    }

    val removeSpecificOverlayById: (Long) -> Unit = { targetId ->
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

    LaunchedEffect(imageUri) {
        if (workingBitmap == null) {
            workingBitmap = withContext(Dispatchers.IO) {
                decodeUriPreservingOrientation(context, imageUri)
            }
        }
    }

    val applyCurrentFreeCrop: () -> Unit = {
        val currentBmp = workingBitmap
        if (currentBmp != null && !cropRect.isFullImage) {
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
    }

    val commitPendingTextOverlay: () -> Unit = {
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

    BackHandler {
        when {
            labEmojiSheetOpen -> labEmojiSheetOpen = false
            activeTool != ImageLabToolMode.NONE -> {
                if (activeTool == ImageLabToolMode.CROP_FREE) {
                    cropRect = CropRectNormalized()
                } else if (activeTool == ImageLabToolMode.TEXT) {
                    pendingOverlayText = ""
                    editingOverlayId = null
                }
                activeTool = ImageLabToolMode.NONE
            }
            selectedOverlayId != null -> selectedOverlayId = null
            else -> onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.82f))
            .pointerInput(Unit) {
                detectTapGestures {
                    selectedOverlayId = null
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.STICKER) activeTool = ImageLabToolMode.NONE
                }
            }
            .testTag("chat_image_laboratory_root")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .blur(18.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.55f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.45f),
                            Color.White.copy(alpha = 0.65f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            ChatImageLabTopHeader(
                activeTool = activeTool,
                activeTargetId = editingOverlayId ?: selectedOverlayId,
                canUndo = undoStack.isNotEmpty(),
                canRedo = redoStack.isNotEmpty(),
                selectedColor = selectedColor,
                selectedFontStyle = selectedFontStyle,
                selectedTextOverlay = overlayItems.firstOrNull { it.id == selectedOverlayId && !it.isSticker },
                onDismiss = onDismiss,
                onDeleteTarget = removeSpecificOverlayById,
                onUndo = performUndo,
                onRedo = performRedo,
                onToggleCrop = {
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.CROP_FREE) {
                        applyCurrentFreeCrop()
                        activeTool = ImageLabToolMode.NONE
                    } else {
                        if (cropRect.isFullImage) {
                            cropRect = CropRectNormalized(0.06f, 0.06f, 0.94f, 0.94f)
                        }
                        activeTool = ImageLabToolMode.CROP_FREE
                    }
                },
                onToggleSticker = {
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                    activeTool = if (activeTool == ImageLabToolMode.STICKER) ImageLabToolMode.NONE else ImageLabToolMode.STICKER
                },
                onToggleText = {
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                    if (activeTool == ImageLabToolMode.TEXT) {
                        commitPendingTextOverlay()
                        activeTool = ImageLabToolMode.NONE
                    } else {
                        editingOverlayId = null
                        pendingOverlayText = ""
                        activeTool = ImageLabToolMode.TEXT
                    }
                },
                onToggleBrush = {
                    labEmojiSheetOpen = false
                    if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                    activeTool = if (activeTool == ImageLabToolMode.BRUSH) ImageLabToolMode.NONE else ImageLabToolMode.BRUSH
                },
                onSelectColor = { newColor ->
                    selectedColor = newColor
                    val targetId = editingOverlayId ?: selectedOverlayId
                    if (targetId != null) {
                        val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
                        if (idx >= 0 && overlayItems[idx].textColor != newColor) {
                            recordUndoState()
                            overlayItems[idx] = overlayItems[idx].copy(textColor = newColor)
                        }
                    }
                },
                onSelectFont = { styleOption ->
                    selectedFontStyle = styleOption
                    val targetId = editingOverlayId ?: selectedOverlayId
                    if (targetId != null) {
                        val idx = overlayItems.indexOfFirst { it.id == targetId && !it.isSticker }
                        if (idx >= 0 && overlayItems[idx].fontStyle != styleOption) {
                            recordUndoState()
                            overlayItems[idx] = overlayItems[idx].copy(fontStyle = styleOption)
                        }
                    }
                }
            )

            ChatImageLabWorkspaceStage(
                workingBitmap = workingBitmap,
                activeTool = activeTool,
                selectedColor = selectedColor,
                cropRect = cropRect,
                onCropRectChange = { cropRect = it },
                brushStrokes = brushStrokes,
                activeStrokePoints = activeStrokePoints,
                overlayItems = overlayItems,
                selectedOverlayId = selectedOverlayId,
                onSelectOverlayId = { selectedOverlayId = it },
                draggingOverlayId = draggingOverlayId,
                onDraggingOverlayIdChange = { draggingOverlayId = it },
                isHoveringTrashZone = isHoveringTrashZone,
                onHoveringTrashZoneChange = { isHoveringTrashZone = it },
                pendingOverlayText = pendingOverlayText,
                editingOverlayId = editingOverlayId,
                selectedFontStyle = selectedFontStyle,
                availableStickers = availableStickers,
                onRecordUndo = recordUndoState,
                onOpenEditOverlay = { item ->
                    editingOverlayId = item.id
                    pendingOverlayText = item.text
                    selectedColor = item.textColor
                    selectedFontStyle = item.fontStyle
                    activeTool = ImageLabToolMode.TEXT
                },
                onRemoveOverlayById = removeSpecificOverlayById,
                onPendingOverlayTextChange = { pendingOverlayText = it },
                onConfirmText = {
                    commitPendingTextOverlay()
                    activeTool = ImageLabToolMode.NONE
                    keyboardController?.hide()
                },
                onStickerPicked = { emojiItem ->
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
                },
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            ChatImageLabBottomDock(
                imageQueue = imageQueue,
                activeQueueIndex = activeQueueIndex,
                captionText = captionText,
                onCaptionChange = { captionText = it },
                labEmojiSheetOpen = labEmojiSheetOpen,
                onToggleEmojiSheet = {
                    if (!labEmojiSheetOpen) keyboardController?.hide()
                    labEmojiSheetOpen = !labEmojiSheetOpen
                },
                onCloseEmojiSheet = { labEmojiSheetOpen = false },
                isExporting = isExporting,
                onSwitchQueueImage = switchActiveQueueImage,
                onRemoveQueueImage = { idx ->
                    if (imageQueue.size > 1 && idx in imageQueue.indices) {
                        imageQueue.removeAt(idx)
                        val nextIdx = activeQueueIndex.coerceIn(0, imageQueue.lastIndex)
                        activeQueueIndex = -1
                        switchActiveQueueImage(nextIdx)
                    }
                },
                onAddMoreImages = {
                    addMoreImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onSendClick = {
                    if (!isExporting) {
                        isExporting = true
                        if (activeTool == ImageLabToolMode.CROP_FREE) applyCurrentFreeCrop()
                        if (activeTool == ImageLabToolMode.TEXT && pendingOverlayText.isNotBlank()) commitPendingTextOverlay()
                        syncCurrentToQueue()
                        val trimmedCaption = captionText.trim()
                        imageQueue.forEachIndexed { idx, entry ->
                            val exportedUri = exportEditedLabBitmap(context, entry.uri, entry.bitmap, entry.brushStrokes, entry.overlayItems)
                            onSendEditedImage(exportedUri, if (idx == 0) trimmedCaption else "")
                        }
                        isExporting = false
                    }
                },
                onInsertEmoji = { emoji -> captionText += "[3d:${emoji.id}]" },
                onEmojiBackspace = { if (captionText.isNotEmpty()) captionText = captionText.dropLast(1) }
            )
        }
    }
}
