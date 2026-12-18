package com.zoutiw.plaspam.ui.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun BoxScope.ChatImageLabInlineTextEditor(
    pendingOverlayText: String,
    onPendingOverlayTextChange: (String) -> Unit,
    editingOverlayId: Long?,
    selectedColor: Color,
    selectedFontStyle: LabTextFontStyle,
    onDeleteOverlay: (Long) -> Unit,
    onConfirmText: () -> Unit
) {
    Box(
        modifier = Modifier
            .align(Alignment.TopCenter)
            .padding(top = 8.dp)
            .fillMaxWidth(0.90f)
            .plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 10.dp)
            .pointerInput(Unit) {
                detectTapGestures { /* consume taps inside editor box */ }
            }
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("image_lab_text_overlay_box")
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(modifier = Modifier.weight(1f)) {
                if (pendingOverlayText.isEmpty()) {
                    Text(
                        text = if (editingOverlayId != null) "Modifye tèks la..." else "Ekri sou imaj la...",
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    )
                }
                BasicTextField(
                    value = pendingOverlayText,
                    onValueChange = onPendingOverlayTextChange,
                    textStyle = TextStyle(
                        color = if (selectedColor == Color.White) PlaspamGlassTokens.PrimaryIndigo else selectedColor,
                        fontFamily = selectedFontStyle.toComposeFontFamily(),
                        fontSize = 19.sp,
                        fontWeight = selectedFontStyle.fontWeight
                    ),
                    cursorBrush = SolidColor(PlaspamGlassTokens.PrimaryIndigo),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_lab_text_overlay_input")
                )
            }

            if (editingOverlayId != null) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(
                            elevation = 4.dp,
                            isActive = false,
                            tint = Color(0xFFFFE4E6)
                        )
                        .clickable { onDeleteOverlay(editingOverlayId) }
                        .testTag("image_lab_text_delete_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = "Retire tèks sa a",
                        tint = Color(0xFFE11D48),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(38.dp)
                    .plaspam3DGlossyPill(cornerRadius = 19.dp, elevation = 4.dp)
                    .clickable { onConfirmText() }
                    .testTag("image_lab_text_confirm_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Check,
                    contentDescription = "Mete tèks la",
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
            }
        }
    }
}

@Composable
internal fun BoxScope.ChatImageLabStickerPickerSheet(
    availableStickers: List<EmojiItem>,
    onStickerPicked: (EmojiItem) -> Unit
) {
    Box(
        modifier = Modifier
            .align(Alignment.BottomCenter)
            .fillMaxWidth()
            .heightIn(max = 230.dp)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .plaspamWhiteGlassCard(cornerRadius = 24.dp, elevation = 10.dp)
            .padding(12.dp)
            .testTag("image_lab_sticker_sheet")
    ) {
        LazyVerticalGrid(
            columns = GridCells.Adaptive(minSize = 56.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            items(availableStickers, key = { it.id }) { emojiItem ->
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { onStickerPicked(emojiItem) }
                        .testTag("image_lab_sticker_item_${emojiItem.id}"),
                    contentAlignment = Alignment.Center
                ) {
                    Plaspam3DEmojiImage(
                        filePath = emojiItem.filePath,
                        contentDescription = emojiItem.name,
                        size = 46.dp,
                        eagerInlineLoad = true
                    )
                }
            }
        }
    }
}

@Composable
internal fun ChatImageLabWorkspaceStage(
    workingBitmap: Bitmap?,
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
    pendingOverlayText: String,
    editingOverlayId: Long?,
    selectedFontStyle: LabTextFontStyle,
    availableStickers: List<EmojiItem>,
    onRecordUndo: () -> Unit,
    onOpenEditOverlay: (LabOverlayItem) -> Unit,
    onRemoveOverlayById: (Long) -> Unit,
    onPendingOverlayTextChange: (String) -> Unit,
    onConfirmText: () -> Unit,
    onStickerPicked: (EmojiItem) -> Unit,
    modifier: Modifier = Modifier
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        val stageW = constraints.maxWidth.toFloat().coerceAtLeast(1f)
        val stageH = constraints.maxHeight.toFloat().coerceAtLeast(1f)
        workingBitmap?.let { bmp ->
            ChatImageLabStage(
                bmp = bmp,
                containerWidthPx = stageW,
                containerHeightPx = stageH,
                activeTool = activeTool,
                selectedColor = selectedColor,
                cropRect = cropRect,
                onCropRectChange = onCropRectChange,
                brushStrokes = brushStrokes,
                activeStrokePoints = activeStrokePoints,
                overlayItems = overlayItems,
                selectedOverlayId = selectedOverlayId,
                onSelectOverlayId = onSelectOverlayId,
                draggingOverlayId = draggingOverlayId,
                onDraggingOverlayIdChange = onDraggingOverlayIdChange,
                isHoveringTrashZone = isHoveringTrashZone,
                onHoveringTrashZoneChange = onHoveringTrashZoneChange,
                onRecordUndo = onRecordUndo,
                onOpenEditOverlay = onOpenEditOverlay,
                onRemoveOverlayById = onRemoveOverlayById
            )
        }

        if (activeTool == ImageLabToolMode.TEXT) {
            ChatImageLabInlineTextEditor(
                pendingOverlayText = pendingOverlayText,
                onPendingOverlayTextChange = onPendingOverlayTextChange,
                editingOverlayId = editingOverlayId,
                selectedColor = selectedColor,
                selectedFontStyle = selectedFontStyle,
                onDeleteOverlay = onRemoveOverlayById,
                onConfirmText = onConfirmText
            )
        }

        if (activeTool == ImageLabToolMode.STICKER) {
            ChatImageLabStickerPickerSheet(
                availableStickers = availableStickers,
                onStickerPicked = onStickerPicked
            )
        }
    }
}
