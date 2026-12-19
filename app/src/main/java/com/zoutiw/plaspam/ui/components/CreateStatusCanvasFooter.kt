package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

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
