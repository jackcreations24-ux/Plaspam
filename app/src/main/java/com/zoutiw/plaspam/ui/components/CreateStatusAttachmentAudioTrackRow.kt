package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.util.LocalAudioTrack

@Composable
internal fun CreateStatusAudioTrackRow(
    track: LocalAudioTrack,
    isDark: Boolean,
    isTrackSelected: Boolean,
    isPlayingThisTrack: Boolean,
    onSelectTrack: () -> Unit,
    onToggleAudioPreview: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(13.dp),
        color = if (isTrackSelected) {
            PlaspamCyanAccent.copy(alpha = 0.16f)
        } else {
            MaterialTheme.colorScheme.surface.copy(alpha = 0.78f)
        },
        border = BorderStroke(
            width = if (isTrackSelected) 1.2.dp else 0.8.dp,
            color = if (isTrackSelected) PlaspamCyanAccent else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(13.dp))
            .clickable(onClick = onSelectTrack)
            .testTag("status_audio_track_row_${track.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(CircleShape)
                    .clickable(onClick = onToggleAudioPreview)
                    .testTag("status_audio_preview_play_${track.id}"),
                contentAlignment = Alignment.Center
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (isPlayingThisTrack) {
                        PlaspamCyanAccent
                    } else {
                        PlaspamIndigoPrimary.copy(alpha = 0.16f)
                    },
                    modifier = Modifier.size(32.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlayingThisTrack) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlayingThisTrack) "Poz odyo" else "Jwe odyo",
                            tint = if (isPlayingThisTrack) Color(0xFF0F172A) else (if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = track.title,
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = if (isTrackSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        color = if (isTrackSelected) {
                            if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary
                        } else {
                            MaterialTheme.colorScheme.onSurface
                        }
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = if (track.durationMs > 0L) {
                        "${track.artist} • ${track.formattedDuration}"
                    } else {
                        track.artist
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (isTrackSelected) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Chwazi",
                    tint = PlaspamCyanAccent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
