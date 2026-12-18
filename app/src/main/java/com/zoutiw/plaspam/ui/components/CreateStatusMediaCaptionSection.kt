package com.zoutiw.plaspam.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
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
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary

@Composable
internal fun CreateStatusMediaCaptionSection(
    visible: Boolean,
    isDark: Boolean,
    selectedMediaUrl: String?,
    isVideoAttachment: Boolean,
    content: String,
    onContentChange: (String) -> Unit,
    resolvedFontFamily: FontFamily,
    fontStyleIndex: Int,
    showAttachmentPanel: Boolean,
    onToggleAttachmentPanel: () -> Unit,
    onAttachmentToggleBoundsChanged: (Rect) -> Unit,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    playingPreviewAudioUri: String?,
    onToggleAudioPreview: (String) -> Unit,
    onClearAudioTrack: () -> Unit,
    onOpenVideoTrimmer: (Uri) -> Unit,
    onOpenImageLab: (Uri) -> Unit,
    onClearMedia: () -> Unit
) {
    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (!selectedMediaUrl.isNullOrBlank()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isVideoAttachment) {
                        val isSegmentTrimmed = RecordedVideoBundleHelper.hasTrimSegment(selectedMediaUrl)
                        val trimRangeText = RecordedVideoBundleHelper.formatTrimSegmentLabel(selectedMediaUrl)
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Color(0xFFFF1E8A).copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, Color(0xFFFF1E8A).copy(alpha = 0.55f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenVideoTrimmer(Uri.parse(selectedMediaUrl)) }
                                .testTag("status_open_video_trimmer_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCut,
                                    contentDescription = "Koupe videyo",
                                    tint = Color(0xFFFF1E8A),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isSegmentTrimmed) "✂ $trimRangeText" else "Koupe Videyo",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFFF1E8A),
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = PlaspamCyanAccent.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, PlaspamCyanAccent.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .clickable { onOpenImageLab(Uri.parse(selectedMediaUrl)) }
                                .testTag("status_open_image_lab_btn")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Laboratwa Imaj",
                                    tint = if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = "Laboratwa Imaj",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary,
                                        fontSize = 11.5.sp
                                    )
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Box(
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable { onClearMedia() }
                            .testTag("status_remove_media_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Retire medya",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                        }
                    }
                }
            }

            val smartTagVisualTransformation = rememberStatusSmartTagVisualTransformation(
                hashtagColor = PlaspamIndigoPrimary,
                mentionColor = Color(0xFFD97706)
            )
            val descriptionTextStyle = MaterialTheme.typography.bodyMedium.copy(
                color = MaterialTheme.colorScheme.onSurface,
                fontFamily = resolvedFontFamily,
                fontStyle = if (fontStyleIndex == 1) FontStyle.Italic else FontStyle.Normal,
                fontWeight = if (fontStyleIndex == 0 || fontStyleIndex == 3) FontWeight.SemiBold else FontWeight.Medium,
                fontSize = 14.sp,
                shadow = if (fontStyleIndex == 3) {
                    Shadow(
                        color = PlaspamCyanAccent.copy(alpha = 0.65f),
                        offset = Offset(0f, 0f),
                        blurRadius = 10f
                    )
                } else null
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (isDark) Color(0xFF162032) else Color.White,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                BasicTextField(
                    value = content,
                    onValueChange = { if (it.length <= 500) onContentChange(it) },
                    maxLines = 4,
                    cursorBrush = SolidColor(PlaspamIndigoPrimary),
                    visualTransformation = smartTagVisualTransformation,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Sentences,
                        imeAction = ImeAction.Default
                    ),
                    textStyle = descriptionTextStyle,
                    decorationBox = { innerTextField ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (content.isEmpty()) {
                                Text(
                                    text = "Ajoute yon deskripsyon pou foto/videyo w la... (#hashtag @mention)",
                                    style = descriptionTextStyle.copy(
                                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f),
                                        fontSize = 13.5.sp,
                                        shadow = null
                                    )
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

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (showAttachmentPanel) {
                        PlaspamIndigoPrimary
                    } else if (isDark) {
                        Color(0xFF162032)
                    } else {
                        Color.White
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (showAttachmentPanel) PlaspamCyanAccent else PlaspamIndigoPrimary.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .onGloballyPositioned { coords -> onAttachmentToggleBoundsChanged(coords.boundsInRoot()) }
                        .clip(RoundedCornerShape(50))
                        .clickable { onToggleAttachmentPanel() }
                        .testTag("status_attachment_toggle_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = if (showAttachmentPanel) Icons.Default.KeyboardArrowDown else Icons.Default.AddCircle,
                            contentDescription = "Afiche panèl atachman",
                            tint = if (showAttachmentPanel) Color.White else (if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary),
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = "Atachman",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 11.5.sp,
                                color = if (showAttachmentPanel) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }

                if (selectedAudioTrack.isNotBlank()) {
                    val isPlayingAttached = !selectedAudioTrackUri.isNullOrBlank() &&
                        playingPreviewAudioUri == selectedAudioTrackUri
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = PlaspamCyanAccent.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, PlaspamCyanAccent.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(50))
                            .clickable { selectedAudioTrackUri?.let { onToggleAudioPreview(it) } }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = if (isPlayingAttached) Icons.Default.Pause else Icons.Default.MusicNote,
                                contentDescription = "Jwe son tache",
                                tint = if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = selectedAudioTrack,
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                ),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Retire son",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier
                                    .size(14.dp)
                                    .clip(CircleShape)
                                    .clickable { onClearAudioTrack() }
                            )
                        }
                    }
                } else {
                    Spacer(modifier = Modifier.weight(1f))
                }

                Text(
                    text = "${content.length}/500",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 10.5.sp
                    )
                )
            }
        }
    }
}
