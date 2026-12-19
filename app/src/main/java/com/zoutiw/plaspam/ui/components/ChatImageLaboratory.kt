package com.zoutiw.plaspam.ui.components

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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.catalog.rememberAssetCatalogViewModel
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
fun ChatImageLaboratory(
    imageUri: Uri,
    onDismiss: () -> Unit,
    onSendEditedImage: (editedImageUri: String, caption: String) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val emojiRepository = rememberAssetCatalogViewModel().emojiRepository
    val availableStickers = remember(emojiRepository) {
        emojiRepository.getUniqueEmojis().take(48)
    }
    val state = rememberChatImageLabState(context = context, imageUri = imageUri)

    val addMoreImagesLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        state.appendPickedUris(uris)
    }

    BackHandler {
        when {
            state.labEmojiSheetOpen -> state.labEmojiSheetOpen = false
            state.activeTool != ImageLabToolMode.NONE -> {
                if (state.activeTool == ImageLabToolMode.CROP_FREE) {
                    state.cropRect = CropRectNormalized()
                } else if (state.activeTool == ImageLabToolMode.TEXT) {
                    state.pendingOverlayText = ""
                    state.editingOverlayId = null
                }
                state.activeTool = ImageLabToolMode.NONE
            }
            state.selectedOverlayId != null -> state.selectedOverlayId = null
            else -> onDismiss()
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White.copy(alpha = 0.82f))
            .pointerInput(Unit) {
                detectTapGestures {
                    state.selectedOverlayId = null
                    state.labEmojiSheetOpen = false
                    if (state.activeTool == ImageLabToolMode.STICKER) state.activeTool = ImageLabToolMode.NONE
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
                activeTool = state.activeTool,
                activeTargetId = state.editingOverlayId ?: state.selectedOverlayId,
                canUndo = state.undoStack.isNotEmpty(),
                canRedo = state.redoStack.isNotEmpty(),
                selectedColor = state.selectedColor,
                selectedFontStyle = state.selectedFontStyle,
                selectedTextOverlay = state.overlayItems.firstOrNull { it.id == state.selectedOverlayId && !it.isSticker },
                onDismiss = onDismiss,
                onDeleteTarget = state::removeSpecificOverlayById,
                onUndo = state::performUndo,
                onRedo = state::performRedo,
                onToggleCrop = {
                    state.labEmojiSheetOpen = false
                    if (state.activeTool == ImageLabToolMode.CROP_FREE) {
                        state.applyCurrentFreeCrop()
                        state.activeTool = ImageLabToolMode.NONE
                    } else {
                        if (state.cropRect.isFullImage) {
                            state.cropRect = CropRectNormalized(0.06f, 0.06f, 0.94f, 0.94f)
                        }
                        state.activeTool = ImageLabToolMode.CROP_FREE
                    }
                },
                onToggleSticker = {
                    state.labEmojiSheetOpen = false
                    if (state.activeTool == ImageLabToolMode.CROP_FREE) state.applyCurrentFreeCrop()
                    state.activeTool = if (state.activeTool == ImageLabToolMode.STICKER) ImageLabToolMode.NONE else ImageLabToolMode.STICKER
                },
                onToggleText = {
                    state.labEmojiSheetOpen = false
                    if (state.activeTool == ImageLabToolMode.CROP_FREE) state.applyCurrentFreeCrop()
                    if (state.activeTool == ImageLabToolMode.TEXT) {
                        state.commitPendingTextOverlay()
                        state.activeTool = ImageLabToolMode.NONE
                    } else {
                        state.editingOverlayId = null
                        state.pendingOverlayText = ""
                        state.activeTool = ImageLabToolMode.TEXT
                    }
                },
                onToggleBrush = {
                    state.labEmojiSheetOpen = false
                    if (state.activeTool == ImageLabToolMode.CROP_FREE) state.applyCurrentFreeCrop()
                    state.activeTool = if (state.activeTool == ImageLabToolMode.BRUSH) ImageLabToolMode.NONE else ImageLabToolMode.BRUSH
                },
                onSelectColor = state::updateActiveTextColor,
                onSelectFont = state::updateActiveTextFont
            )

            ChatImageLabWorkspaceStage(
                workingBitmap = state.workingBitmap,
                activeTool = state.activeTool,
                selectedColor = state.selectedColor,
                cropRect = state.cropRect,
                onCropRectChange = { state.cropRect = it },
                brushStrokes = state.brushStrokes,
                activeStrokePoints = state.activeStrokePoints,
                overlayItems = state.overlayItems,
                selectedOverlayId = state.selectedOverlayId,
                onSelectOverlayId = { state.selectedOverlayId = it },
                draggingOverlayId = state.draggingOverlayId,
                onDraggingOverlayIdChange = { state.draggingOverlayId = it },
                isHoveringTrashZone = state.isHoveringTrashZone,
                onHoveringTrashZoneChange = { state.isHoveringTrashZone = it },
                pendingOverlayText = state.pendingOverlayText,
                editingOverlayId = state.editingOverlayId,
                selectedFontStyle = state.selectedFontStyle,
                availableStickers = availableStickers,
                onRecordUndo = state::recordUndoState,
                onOpenEditOverlay = { item ->
                    state.editingOverlayId = item.id
                    state.pendingOverlayText = item.text
                    state.selectedColor = item.textColor
                    state.selectedFontStyle = item.fontStyle
                    state.activeTool = ImageLabToolMode.TEXT
                },
                onRemoveOverlayById = state::removeSpecificOverlayById,
                onPendingOverlayTextChange = { state.pendingOverlayText = it },
                onConfirmText = {
                    state.commitPendingTextOverlay()
                    state.activeTool = ImageLabToolMode.NONE
                    keyboardController?.hide()
                },
                onStickerPicked = state::addStickerOverlay,
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
            )

            ChatImageLabBottomDock(
                imageQueue = state.imageQueue,
                activeQueueIndex = state.activeQueueIndex,
                captionText = state.captionText,
                onCaptionChange = { state.captionText = it },
                labEmojiSheetOpen = state.labEmojiSheetOpen,
                onToggleEmojiSheet = {
                    if (!state.labEmojiSheetOpen) keyboardController?.hide()
                    state.labEmojiSheetOpen = !state.labEmojiSheetOpen
                },
                onCloseEmojiSheet = { state.labEmojiSheetOpen = false },
                isExporting = state.isExporting,
                onSwitchQueueImage = state::switchActiveQueueImage,
                onRemoveQueueImage = state::removeQueueImage,
                onAddMoreImages = {
                    addMoreImagesLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                onSendClick = {
                    if (!state.isExporting) {
                        state.isExporting = true
                        if (state.activeTool == ImageLabToolMode.CROP_FREE) state.applyCurrentFreeCrop()
                        if (state.activeTool == ImageLabToolMode.TEXT && state.pendingOverlayText.isNotBlank()) state.commitPendingTextOverlay()
                        state.syncCurrentToQueue()
                        val trimmedCaption = state.captionText.trim()
                        state.imageQueue.forEachIndexed { idx, entry ->
                            val exportedUri = exportEditedLabBitmap(context, entry.uri, entry.bitmap, entry.brushStrokes, entry.overlayItems)
                            onSendEditedImage(exportedUri, if (idx == 0) trimmedCaption else "")
                        }
                        state.isExporting = false
                    }
                },
                onInsertEmoji = { emoji -> state.captionText += "[3d:${emoji.id}]" },
                onEmojiBackspace = { if (state.captionText.isNotEmpty()) state.captionText = state.captionText.dropLast(1) }
            )
        }
    }
}
