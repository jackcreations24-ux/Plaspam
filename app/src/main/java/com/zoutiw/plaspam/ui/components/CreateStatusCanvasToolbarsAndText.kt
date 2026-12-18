package com.zoutiw.plaspam.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.FormatAlignLeft
import androidx.compose.material.icons.automirrored.filled.FormatAlignRight
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FormatAlignCenter
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
internal fun BoxScope.CreateStatusCanvasTopToolbar(
    isMediaModeActive: Boolean,
    activeGradient: StatusGradientPreset,
    animatedAccentColor: Color,
    paletteIconRotation: Float,
    onCycleBackground: () -> Unit,
    smartGestureHint: String?,
    fontStyleLabel: String,
    onCycleFontStyle: () -> Unit,
    textAlignIndex: Int,
    onCycleTextAlign: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.TopCenter)
            .padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (!isMediaModeActive) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(1.2.dp, animatedAccentColor.copy(alpha = 0.85f)),
                modifier = Modifier
                    .size(34.dp)
                    .clip(CircleShape)
                    .clickable { onCycleBackground() }
                    .testTag("status_theme_cycle_button")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Palette,
                        contentDescription = "Chanje tèm koulè ak doodle (${activeGradient.name})",
                        tint = animatedAccentColor,
                        modifier = Modifier
                            .size(18.dp)
                            .graphicsLayer { rotationZ = paletteIconRotation }
                    )
                }
            }
        } else {
            Spacer(modifier = Modifier.size(34.dp))
        }

        AnimatedVisibility(
            visible = smartGestureHint != null,
            enter = fadeIn(tween(220)) +
                slideInVertically(tween(220)) { -it / 2 } +
                scaleIn(initialScale = 0.88f, animationSpec = tween(220)),
            exit = fadeOut(tween(180)) +
                slideOutVertically(tween(180)) { -it / 2 } +
                scaleOut(targetScale = 0.90f, animationSpec = tween(180))
        ) {
            AnimatedContent(
                targetState = smartGestureHint.orEmpty(),
                transitionSpec = {
                    (fadeIn(tween(180)) + slideInVertically(tween(180)) { it / 3 })
                        .togetherWith(fadeOut(tween(140)) + slideOutVertically(tween(140)) { -it / 3 })
                },
                label = "smart_gesture_hint_transition"
            ) { hintText ->
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.Black.copy(alpha = 0.62f),
                    border = BorderStroke(0.8.dp, animatedAccentColor.copy(alpha = 0.7f))
                ) {
                    Text(
                        text = hintText,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 10.sp
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.45f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.3f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { onCycleFontStyle() }
                    .testTag("status_font_style_toggle")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.TextFields,
                        contentDescription = "Stil polis",
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = fontStyleLabel,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            if (!isMediaModeActive) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.45f),
                    border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.3f)),
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .clickable { onCycleTextAlign() }
                        .testTag("status_align_toggle")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = when (textAlignIndex) {
                                1 -> Icons.AutoMirrored.Filled.FormatAlignLeft
                                2 -> Icons.AutoMirrored.Filled.FormatAlignRight
                                else -> Icons.Default.FormatAlignCenter
                            },
                            contentDescription = "Aliyeman tèks",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BoxScope.CreateStatusTextCanvasEditor(
    content: String,
    onContentChange: (String) -> Unit,
    activeGradient: StatusGradientPreset,
    resolvedFontFamily: FontFamily,
    fontStyleIndex: Int,
    textAlignIndex: Int,
    resolvedTextAlign: TextAlign
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.Center)
            .padding(horizontal = 20.dp, vertical = 48.dp),
        horizontalAlignment = when (textAlignIndex) {
            1 -> Alignment.Start
            2 -> Alignment.End
            else -> Alignment.CenterHorizontally
        },
        verticalArrangement = Arrangement.Center
    ) {
        val dynamicFontSize = when {
            content.length <= 80 -> 21.sp
            content.length <= 180 -> 17.5.sp
            else -> 15.sp
        }
        val dynamicLineHeight = when {
            content.length <= 80 -> 27.sp
            content.length <= 180 -> 23.sp
            else -> 20.5.sp
        }

        val statusContentStyle = MaterialTheme.typography.titleMedium.copy(
            fontFamily = resolvedFontFamily,
            fontStyle = if (fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
            fontWeight = if (content.length <= 120) FontWeight.ExtraBold else FontWeight.Bold,
            fontSize = dynamicFontSize,
            lineHeight = dynamicLineHeight,
            color = Color.White,
            textAlign = resolvedTextAlign,
            shadow = if (fontStyleIndex == 3) {
                Shadow(
                    color = activeGradient.accentColor,
                    offset = Offset(0f, 0f),
                    blurRadius = 16f
                )
            } else null
        )

        val smartTagVisualTransformation = rememberStatusSmartTagVisualTransformation(
            hashtagColor = Color(0xFF7DD3FC),
            mentionColor = Color(0xFFFEF08A)
        )

        BasicTextField(
            value = content,
            onValueChange = { if (it.length <= 500) onContentChange(it) },
            maxLines = 7,
            cursorBrush = SolidColor(activeGradient.accentColor),
            visualTransformation = smartTagVisualTransformation,
            keyboardOptions = KeyboardOptions(
                capitalization = KeyboardCapitalization.Sentences,
                imeAction = ImeAction.Default
            ),
            textStyle = statusContentStyle,
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = when (textAlignIndex) {
                        1 -> Alignment.CenterStart
                        2 -> Alignment.CenterEnd
                        else -> Alignment.Center
                    }
                ) {
                    if (content.isEmpty()) {
                        Text(
                            text = "Tape kontni estati w la... (#hashtag @mention)",
                            style = statusContentStyle.copy(
                                color = Color.White.copy(alpha = 0.68f)
                            ),
                            textAlign = resolvedTextAlign,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    innerTextField()
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .testTag("status_content_input")
        )
    }
}

@Composable
internal fun BoxScope.CreateStatusCanvasBottomFooter(
    selectedMode: String,
    activeGradient: StatusGradientPreset,
    showAttachmentPanel: Boolean,
    onToggleAttachmentPanel: () -> Unit,
    onAttachmentToggleBoundsChanged: (Rect) -> Unit,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    playingPreviewAudioUri: String?,
    onToggleOrOpenAudio: () -> Unit,
    onClearAudioTrack: () -> Unit,
    content: String,
    onClearContent: () -> Unit,
    hasAnyVoiceContent: Boolean,
    onResetVoice: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .padding(horizontal = 10.dp, vertical = 9.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = if (showAttachmentPanel) {
                activeGradient.accentColor.copy(alpha = 0.92f)
            } else {
                Color.Black.copy(alpha = 0.50f)
            },
            border = BorderStroke(
                width = 1.dp,
                color = if (showAttachmentPanel) Color.White else activeGradient.accentColor.copy(alpha = 0.8f)
            ),
            modifier = Modifier
                .minimumInteractiveComponentSize()
                .onGloballyPositioned { coords -> onAttachmentToggleBoundsChanged(coords.boundsInRoot()) }
                .clip(RoundedCornerShape(50))
                .clickable { onToggleAttachmentPanel() }
                .testTag("status_attachment_toggle_btn")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = if (showAttachmentPanel) Icons.Default.KeyboardArrowDown else Icons.Default.AddCircle,
                    contentDescription = "Afiche panèl atachman",
                    tint = if (showAttachmentPanel) Color(0xFF0F172A) else activeGradient.accentColor,
                    modifier = Modifier.size(14.dp)
                )
                Text(
                    text = "Atachman",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp,
                        color = if (showAttachmentPanel) Color(0xFF0F172A) else Color.White
                    )
                )
            }
        }

        Spacer(modifier = Modifier.width(6.dp))

        val activeAudioLabel = selectedAudioTrack.ifBlank { "Ajoute son telefòn" }
        val isPlayingFooterAudio = !selectedAudioTrackUri.isNullOrBlank() &&
            playingPreviewAudioUri == selectedAudioTrackUri
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(50))
                .clickable { onToggleOrOpenAudio() }
                .padding(horizontal = 6.dp, vertical = 4.dp)
        ) {
            Icon(
                imageVector = if (isPlayingFooterAudio) Icons.Default.Pause else Icons.Default.MusicNote,
                contentDescription = if (selectedAudioTrackUri != null) "Jwe son tache" else "Ajoute son",
                tint = activeGradient.accentColor,
                modifier = Modifier.size(13.dp)
            )
            Text(
                text = activeAudioLabel,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = if (selectedAudioTrack.isNotBlank()) Color.White else Color.White.copy(alpha = 0.72f),
                    fontWeight = if (selectedAudioTrack.isNotBlank()) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 10.sp
                ),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (selectedAudioTrack.isNotBlank()) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Retire son",
                    tint = Color.White.copy(alpha = 0.75f),
                    modifier = Modifier
                        .size(14.dp)
                        .clip(CircleShape)
                        .clickable { onClearAudioTrack() }
                )
            }
        }

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            if (selectedMode != "VOICE") {
                Text(
                    text = "${content.length}/500",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = Color.White.copy(alpha = 0.75f),
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.sp
                    )
                )
            }

            if (content.isNotEmpty()) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onClearContent() },
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.38f),
                        modifier = Modifier.size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Clear,
                                contentDescription = "Efase tèks",
                                tint = Color.White.copy(alpha = 0.85f),
                                modifier = Modifier.size(12.dp)
                            )
                        }
                    }
                }
            }

            if (selectedMode == "VOICE" && hasAnyVoiceContent) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = Color.White.copy(alpha = 0.2f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(50))
                        .clickable { onResetVoice() }
                        .testTag("status_voice_reset_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Rekòmanse",
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "Rekòmanse",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White,
                                fontSize = 9.5.sp
                            )
                        )
                    }
                }
            }
        }
    }
}
