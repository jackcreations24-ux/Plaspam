package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.Brush
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Title
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DFrostedWhitePill
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun ChatImageLabTopHeader(
    activeTool: ImageLabToolMode,
    activeTargetId: Long?,
    canUndo: Boolean,
    canRedo: Boolean,
    selectedColor: Color,
    selectedFontStyle: LabTextFontStyle,
    selectedTextOverlay: LabOverlayItem?,
    onDismiss: () -> Unit,
    onDeleteTarget: (Long) -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onToggleCrop: () -> Unit,
    onToggleSticker: () -> Unit,
    onToggleText: () -> Unit,
    onToggleBrush: () -> Unit,
    onSelectColor: (Color) -> Unit,
    onSelectFont: (LabTextFontStyle) -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 10.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("image_lab_header_row"),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .plaspam3DGlassOrb(elevation = 6.dp, isActive = false)
                    .clickable { onDismiss() }
                    .testTag("image_lab_close_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen",
                    tint = PlaspamGlassTokens.TextPrimary,
                    modifier = Modifier.size(21.dp)
                )
            }

            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (activeTargetId != null) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .plaspam3DGlassOrb(
                                elevation = 5.dp,
                                isActive = false,
                                tint = Color(0xFFFFE4E6)
                            )
                            .clickable { onDeleteTarget(activeTargetId) }
                            .testTag("image_lab_delete_selected_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = "Retire eleman sa a",
                            tint = Color(0xFFE11D48),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .alpha(if (canUndo) 1f else 0.42f)
                        .plaspam3DGlassOrb(elevation = if (canUndo) 5.dp else 2.dp, isActive = false)
                        .clickable(enabled = canUndo) { onUndo() }
                        .testTag("image_lab_undo_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Undo,
                        contentDescription = "Anile dènye aksyon (Undo)",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .alpha(if (canRedo) 1f else 0.42f)
                        .plaspam3DGlassOrb(elevation = if (canRedo) 5.dp else 2.dp, isActive = false)
                        .clickable(enabled = canRedo) { onRedo() }
                        .testTag("image_lab_redo_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Redo,
                        contentDescription = "Refè aksyon (Redo)",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                val isCropActive = activeTool == ImageLabToolMode.CROP_FREE
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = isCropActive)
                        .clickable { onToggleCrop() }
                        .testTag("image_lab_crop_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isCropActive) Icons.Default.Check else Icons.Default.Crop,
                        contentDescription = "Rekadre imaj la libman",
                        tint = if (isCropActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }

                val isStickerActive = activeTool == ImageLabToolMode.STICKER
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = isStickerActive)
                        .clickable { onToggleSticker() }
                        .testTag("image_lab_sticker_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.EmojiEmotions,
                        contentDescription = "Ajoute stikè 3D",
                        tint = if (isStickerActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                val isTextActive = activeTool == ImageLabToolMode.TEXT
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = isTextActive)
                        .clickable { onToggleText() }
                        .testTag("image_lab_text_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Title,
                        contentDescription = "Ekri tèks sou imaj la",
                        tint = if (isTextActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(21.dp)
                    )
                }

                val isBrushActive = activeTool == ImageLabToolMode.BRUSH
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .plaspam3DGlassOrb(elevation = 6.dp, isActive = isBrushActive)
                        .clickable { onToggleBrush() }
                        .testTag("image_lab_brush_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Brush,
                        contentDescription = "Desinen ak kreyon",
                        tint = if (isBrushActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }

        val showColorAndFontControls = activeTool == ImageLabToolMode.BRUSH ||
            activeTool == ImageLabToolMode.TEXT ||
            selectedTextOverlay != null

        AnimatedVisibility(
            visible = showColorAndFontControls,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("image_lab_color_strip"),
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.End),
                    contentPadding = PaddingValues(horizontal = 4.dp)
                ) {
                    items(LAB_COLOR_PALETTE) { colorItem ->
                        val activeColor = selectedTextOverlay?.textColor ?: selectedColor
                        val isSelected = activeColor == colorItem
                        val hexIdx = LAB_COLOR_PALETTE.indexOf(colorItem)
                        Box(
                            modifier = Modifier
                                .size(if (isSelected) 30.dp else 24.dp)
                                .shadow(4.dp, CircleShape)
                                .clip(CircleShape)
                                .background(colorItem, CircleShape)
                                .border(
                                    width = if (isSelected) 2.5.dp else 1.2.dp,
                                    color = if (isSelected) PlaspamGlassTokens.PrimaryIndigo else Color.White,
                                    shape = CircleShape
                                )
                                .clickable { onSelectColor(colorItem) }
                                .testTag("image_lab_color_dot_$hexIdx")
                        )
                    }
                }

                if (activeTool == ImageLabToolMode.TEXT || selectedTextOverlay != null) {
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("image_lab_font_strip"),
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        contentPadding = PaddingValues(horizontal = 4.dp)
                    ) {
                        items(LabTextFontStyle.entries) { fontOption ->
                            val currentFont = selectedTextOverlay?.fontStyle ?: selectedFontStyle
                            val isFontSelected = currentFont == fontOption
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (isFontSelected) {
                                            Modifier.plaspam3DGlossyPill(
                                                cornerRadius = 16.dp,
                                                elevation = 5.dp,
                                                gradient = PlaspamGlassTokens.BrandVioletGradient
                                            )
                                        } else {
                                            Modifier.plaspam3DFrostedWhitePill(
                                                cornerRadius = 16.dp,
                                                elevation = 3.dp
                                            )
                                        }
                                    )
                                    .clickable { onSelectFont(fontOption) }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                                    .testTag("image_lab_font_chip_${fontOption.id}"),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = fontOption.labelKreyol,
                                    fontFamily = fontOption.toComposeFontFamily(),
                                    fontWeight = fontOption.fontWeight,
                                    fontSize = 13.sp,
                                    color = if (isFontSelected) Color.White else PlaspamGlassTokens.TextPrimary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
