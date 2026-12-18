package com.zoutiw.plaspam.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun PostComposerStep1Canvas(
    contentText: String,
    onContentTextChange: (String) -> Unit,
    canContinue: Boolean,
    isLiveModeActive: Boolean,
    liveTopicTag: String,
    onSelectLiveTopicTag: (String) -> Unit,
    activePreset: StudioBgPreset,
    hasColoredBg: Boolean,
    currentBgIndex: Int,
    canvasTextColor: Color,
    activeFontFamily: FontFamily,
    currentFontStyle: FontStyle,
    currentFontWeight: FontWeight,
    currentTextAlign: TextAlign,
    attachedMediaUrl: String,
    attachedMediaType: String,
    attachedAudioLabel: String,
    customVideoThumbnailUrl: String,
    isDark: Boolean,
    isTextCustomizationOpen: Boolean,
    isComposerEmojiPickerOpen: Boolean,
    emojiRepository: EmojiRepository,
    onDismiss: () -> Unit,
    onContinue: () -> Unit,
    onEditImage: (Uri) -> Unit,
    onEditVideo: (Uri) -> Unit,
    onRemoveMedia: () -> Unit,
    onPickCustomThumbnail: () -> Unit,
    onClearCustomThumbnail: () -> Unit,
    onEditCoverInLab: (Uri) -> Unit,
    onPickAudioFile: () -> Unit,
    onCloseTextCustomization: () -> Unit,
    onOpenTextCustomization: () -> Unit,
    onCycleFont: () -> Unit,
    onCycleAlignment: () -> Unit,
    onCycleBgPreset: () -> Unit,
    onToggleEmojiPicker: () -> Unit,
    onToggleLiveMode: () -> Unit,
    onToggleAudioMode: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenGallery: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 8.dp)
            .padding(bottom = 6.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDismiss,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Text(
                text = "Studio Piblikasyon",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 17.sp
                ),
                color = MaterialTheme.colorScheme.onSurface
            )

            Button(
                onClick = { if (canContinue) onContinue() },
                enabled = canContinue,
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isLiveModeActive) Color(0xFFFF1E8A) else PlaspamIndigoPrimary,
                    contentColor = Color.White
                ),
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                modifier = Modifier
                    .height(36.dp)
                    .testTag("composer_kontinye_btn")
            ) {
                Text(
                    text = "Kontinye",
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp
                )
            }
        }

        AnimatedVisibility(
            visible = isLiveModeActive,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFF16082C),
                border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp, vertical = 4.dp)
            ) {
                Column(modifier = Modifier.padding(10.dp)) {
                    Text(
                        text = "🎯 Sijè Live la :",
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(6.dp))

                    val categories = listOf(
                        "Teknoloji & AI",
                        "Biznis & Finans",
                        "Design & Kreyativite",
                        "Kilti & Mizik",
                        "Sante & Byennèt",
                        "Deba & Sosyete"
                    )

                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(categories.size) { i ->
                            val tag = categories[i]
                            val isSelected = liveTopicTag == tag
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.08f),
                                border = BorderStroke(1.dp, if (isSelected) Color(0xFFFF1E8A) else Color.White.copy(alpha = 0.12f)),
                                modifier = Modifier.clickable { onSelectLiveTopicTag(tag) }
                            ) {
                                Text(
                                    text = tag,
                                    color = Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.Medium,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .then(
                    if (hasColoredBg) {
                        Modifier.background(Brush.linearGradient(activePreset.colors))
                    } else {
                        Modifier.plaspamWhiteGlassCard(cornerRadius = 22.dp, elevation = 6.dp)
                    }
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                val currentAlignment = when (currentTextAlign) {
                    TextAlign.Center -> Alignment.TopCenter
                    TextAlign.End -> Alignment.TopEnd
                    else -> Alignment.TopStart
                }
                BasicTextField(
                    value = contentText,
                    onValueChange = onContentTextChange,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = canvasTextColor,
                        fontFamily = activeFontFamily,
                        fontStyle = currentFontStyle,
                        fontWeight = if (hasColoredBg) FontWeight.Bold else currentFontWeight,
                        fontSize = if (hasColoredBg) 18.sp else 16.sp,
                        textAlign = currentTextAlign,
                        lineHeight = 24.sp
                    ),
                    cursorBrush = SolidColor(canvasTextColor),
                    visualTransformation = remember(emojiRepository) { PuaEmojiVisualTransformation(emojiRepository) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .defaultMinSize(minHeight = 210.dp)
                        .testTag("composer_single_textarea"),
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier.fillMaxWidth(),
                            contentAlignment = currentAlignment
                        ) {
                            if (contentText.isEmpty()) {
                                Text(
                                    text = if (isLiveModeActive) {
                                        "Ki tèm ou pral abòde nan emisyon live ou a?..."
                                    } else if (hasColoredBg) {
                                        "Ekri yon bèl panse enstriktif ki ka ede moun reflechi yon lòt fason..."
                                    } else {
                                        "Kisa w ap panse jodi a? Pataje yon lide, analiz, oswa istwa..."
                                    },
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = canvasTextColor.copy(alpha = 0.65f),
                                        fontFamily = activeFontFamily,
                                        textAlign = currentTextAlign,
                                        fontSize = if (hasColoredBg) 17.sp else 16.sp
                                    ),
                                    textAlign = currentTextAlign,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Box(
                                modifier = Modifier.fillMaxWidth(),
                                contentAlignment = currentAlignment
                            ) {
                                innerTextField()
                            }
                        }
                    }
                )

                AnimatedVisibility(
                    visible = attachedMediaUrl.isNotBlank() && attachedMediaType != "AUDIO",
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    PostComposerMediaPreviewStrip(
                        attachedMediaUrl = attachedMediaUrl,
                        attachedMediaType = attachedMediaType,
                        customVideoThumbnailUrl = customVideoThumbnailUrl,
                        hasColoredBg = hasColoredBg,
                        isDark = isDark,
                        onEditImage = onEditImage,
                        onEditVideo = onEditVideo,
                        onRemoveMedia = onRemoveMedia,
                        onPickCustomThumbnail = onPickCustomThumbnail,
                        onClearCustomThumbnail = onClearCustomThumbnail
                    )
                }

                AnimatedVisibility(
                    visible = attachedMediaType == "AUDIO",
                    enter = fadeIn(),
                    exit = fadeOut()
                ) {
                    PostComposerAudioBannerCard(
                        customVideoThumbnailUrl = customVideoThumbnailUrl,
                        attachedAudioLabel = attachedAudioLabel,
                        isDark = isDark,
                        onPickCoverBanner = onPickCustomThumbnail,
                        onEditCoverInLab = onEditCoverInLab,
                        onClearCoverBanner = onClearCustomThumbnail,
                        onPickAudioFile = onPickAudioFile,
                        onRemoveAudioPost = onRemoveMedia
                    )
                }

                PostComposerActionToolBar(
                    isTextCustomizationOpen = isTextCustomizationOpen,
                    hasColoredBg = hasColoredBg,
                    currentBgIndex = currentBgIndex,
                    currentTextAlign = currentTextAlign,
                    attachedMediaUrl = attachedMediaUrl,
                    attachedMediaType = attachedMediaType,
                    isComposerEmojiPickerOpen = isComposerEmojiPickerOpen,
                    isLiveModeActive = isLiveModeActive,
                    onCloseTextCustomization = onCloseTextCustomization,
                    onOpenTextCustomization = onOpenTextCustomization,
                    onCycleFont = onCycleFont,
                    onCycleAlignment = onCycleAlignment,
                    onCycleBgPreset = onCycleBgPreset,
                    onToggleEmojiPicker = onToggleEmojiPicker,
                    onToggleLiveMode = onToggleLiveMode,
                    onToggleAudioMode = onToggleAudioMode,
                    onOpenCamera = onOpenCamera,
                    onOpenGallery = onOpenGallery
                )
            }
        }

        AnimatedVisibility(
            visible = isComposerEmojiPickerOpen,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 8.dp)
                .testTag("post_composer_emoji_picker")
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 280.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surface)
                    .border(
                        1.dp,
                        MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f),
                        RoundedCornerShape(20.dp)
                    )
            ) {
                Plaspam3DEmojiPicker(
                    onEmojiSelected = { emojiItem ->
                        onContentTextChange(insertInline3DEmojiInText(contentText, emojiItem, emojiRepository))
                    },
                    onLegacyEmojiSelected = { unicodeEmoji ->
                        onContentTextChange(contentText + unicodeEmoji)
                    },
                    onBackspaceClick = {
                        if (contentText.isNotEmpty()) {
                            onContentTextChange(deleteLastGraphemeOr3DEmoji(contentText, emojiRepository))
                        }
                    }
                )
            }
        }
    }
}
