package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.model.EmojiItem
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun ChatImageLabBottomDock(
    imageQueue: List<LabQueuedImageEntry>,
    activeQueueIndex: Int,
    captionText: String,
    onCaptionChange: (String) -> Unit,
    labEmojiSheetOpen: Boolean,
    onToggleEmojiSheet: () -> Unit,
    onCloseEmojiSheet: () -> Unit,
    isExporting: Boolean,
    onSwitchQueueImage: (Int) -> Unit,
    onRemoveQueueImage: (Int) -> Unit,
    onAddMoreImages: () -> Unit,
    onSendClick: () -> Unit,
    onInsertEmoji: (EmojiItem) -> Unit,
    onEmojiBackspace: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("image_lab_bottom_bar")
    ) {
        // Multi-Image Batch Thumbnail Strip (visible when >1 image is selected)
        AnimatedVisibility(
            visible = imageQueue.size > 1,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 4.dp)
                    .testTag("image_lab_multi_thumb_strip"),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                itemsIndexed(imageQueue) { index, item ->
                    val isSelectedThumb = index == activeQueueIndex
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.85f))
                            .border(
                                width = if (isSelectedThumb) 2.2.dp else 1.dp,
                                color = if (isSelectedThumb) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.CoolBorder,
                                shape = RoundedCornerShape(12.dp)
                            )
                            .clickable { onSwitchQueueImage(index) }
                            .testTag("image_lab_queue_thumb_$index")
                    ) {
                        AsyncImage(
                            model = item.uri,
                            contentDescription = "Imaj ${index + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        if (imageQueue.size > 1) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(2.dp)
                                    .size(16.dp)
                                    .background(Color.Black.copy(alpha = 0.65f), CircleShape)
                                    .clickable { onRemoveQueueImage(index) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Retire imaj",
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        val composerDockShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .shadow(
                    elevation = 9.dp,
                    shape = composerDockShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(composerDockShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.94f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                        )
                    ),
                    shape = composerDockShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            Color(0xFFC7D2FE).copy(alpha = 0.65f)
                        )
                    ),
                    shape = composerDockShape
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(12.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.6f),
                                Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.6f)
                            )
                        )
                    )
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 8.dp, vertical = 6.dp),
                verticalAlignment = Alignment.Bottom
            ) {
                val inputCapsuleShape = RoundedCornerShape(20.dp)
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 38.dp, max = 120.dp)
                        .clip(inputCapsuleShape)
                        .background(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                    Color.White.copy(alpha = 0.96f)
                                )
                            ),
                            shape = inputCapsuleShape
                        )
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    PlaspamGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                    Color.White
                                )
                            ),
                            shape = inputCapsuleShape
                        )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(bottom = 1.dp)
                                .size(28.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 2.dp,
                                    isActive = imageQueue.size > 1
                                )
                                .clickable { onAddMoreImages() }
                                .testTag("image_lab_add_more_images_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AddPhotoAlternate,
                                contentDescription = "Ajoute lòt imaj nan galeri a",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(16.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .pointerInput(labEmojiSheetOpen) {
                                    if (labEmojiSheetOpen) {
                                        awaitEachGesture {
                                            awaitFirstDown(requireUnconsumed = false)
                                            onCloseEmojiSheet()
                                        }
                                    }
                                }
                                .padding(vertical = 4.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            Inline3DEmojiInputField(
                                value = captionText,
                                onValueChange = onCaptionChange,
                                placeholderText = "Tape yon mesaj...",
                                textStyle = MaterialTheme.typography.bodyMedium.copy(
                                    fontSize = 15.sp,
                                    color = PlaspamGlassTokens.TextPrimary
                                ),
                                cursorColor = PlaspamGlassTokens.PrimaryIndigo,
                                maxLines = 6,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("image_lab_caption_input")
                            )
                        }

                        Spacer(modifier = Modifier.width(4.dp))

                        Box(
                            modifier = Modifier
                                .padding(bottom = 1.dp)
                                .size(28.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp, isActive = labEmojiSheetOpen)
                                .clickable { onToggleEmojiSheet() }
                                .testTag("image_lab_emoji_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEmotions,
                                contentDescription = "Emoji 3D",
                                tint = if (labEmojiSheetOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.SecondaryViolet,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.width(6.dp))

                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlossyPill(
                            cornerRadius = 19.dp,
                            elevation = 6.dp,
                            gradient = PlaspamGlassTokens.BrandVioletGradient
                        )
                        .clickable(enabled = !isExporting) { onSendClick() }
                        .testTag("image_lab_send_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Voye imaj la",
                        tint = Color.White,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }

        AnimatedVisibility(
            visible = labEmojiSheetOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Plaspam3DEmojiPicker(
                onEmojiSelected = onInsertEmoji,
                onBackspaceClick = onEmojiBackspace
            )
        }
    }
}
