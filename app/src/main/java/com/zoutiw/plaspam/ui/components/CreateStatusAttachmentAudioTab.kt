package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.util.LocalAudioLibraryHelper
import com.zoutiw.plaspam.util.LocalAudioTrack
import com.zoutiw.plaspam.util.RuntimePermissionUtils

@Composable
internal fun CreateStatusAttachmentAudioTab(
    isDark: Boolean,
    selectedMode: String,
    customPickedAudioTracks: List<LocalAudioTrack>,
    deviceAudioTracks: List<LocalAudioTrack>,
    audioSearchQuery: String,
    onAudioSearchQueryChange: (String) -> Unit,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    selectedVoiceAudioUri: String?,
    playingPreviewAudioUri: String?,
    hasAudioPermission: Boolean,
    hasRequestedAudioPermission: Boolean,
    isLoadingDeviceAudio: Boolean,
    onLaunchSafAudioPicker: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onToggleTrackSelection: (LocalAudioTrack, Boolean, Boolean) -> Unit,
    onToggleAudioPreview: (String) -> Unit
) {
    val context = LocalContext.current
    val combinedTracks = remember(customPickedAudioTracks, deviceAudioTracks) {
        (customPickedAudioTracks + deviceAudioTracks).distinctBy { it.contentUri }
    }
    val filteredTracks = remember(combinedTracks, audioSearchQuery) {
        val q = audioSearchQuery.trim()
        if (q.isEmpty()) combinedTracks
        else combinedTracks.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.artist.contains(q, ignoreCase = true)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp)
            .testTag("status_local_audio_library_section"),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = PlaspamIndigoPrimary.copy(alpha = 0.14f),
            border = BorderStroke(1.2.dp, PlaspamCyanAccent.copy(alpha = 0.65f)),
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .clickable { onLaunchSafAudioPicker() }
                .testTag("status_local_audio_picker_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.linearGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent))
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AudioFile,
                            contentDescription = "Chwazi son lokal",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Chwazi Fichye Odyo sou Telefòn nan",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Text(
                            text = if (selectedAudioTrack.isNotBlank()) {
                                "Chwazi kounye a: $selectedAudioTrack"
                            } else {
                                "MP3, WAV, M4A, AAC oswa nòt vwa sou aparèy la"
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                fontSize = 10.sp
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Icon(
                    imageVector = Icons.Default.FolderOpen,
                    contentDescription = "Ouvri fichye odyo",
                    tint = if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.GraphicEq,
                    contentDescription = null,
                    tint = PlaspamCyanAccent,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = "Bibliyotèk Odyo Telefòn (${combinedTracks.size})",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (hasAudioPermission) {
                Box(
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(CircleShape)
                        .clickable { onRefreshLibrary() }
                        .testTag("status_audio_library_refresh_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Aktyalize lis odyo telefòn",
                        tint = if (isDark) PlaspamCyanAccent else PlaspamIndigoPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }

        if (combinedTracks.size > 3) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(16.dp)
                    )
                    BasicTextField(
                        value = audioSearchQuery,
                        onValueChange = onAudioSearchQueryChange,
                        singleLine = true,
                        cursorBrush = SolidColor(PlaspamIndigoPrimary),
                        textStyle = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurface,
                            fontWeight = FontWeight.Medium
                        ),
                        decorationBox = { inner ->
                            if (audioSearchQuery.isEmpty()) {
                                Text(
                                    text = "Chèche mizik oswa fichye odyo...",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                                )
                            }
                            inner()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .testTag("status_audio_search_input")
                    )
                    if (audioSearchQuery.isNotEmpty()) {
                        Icon(
                            imageVector = Icons.Default.Clear,
                            contentDescription = "Efase rechèch",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .size(15.dp)
                                .clip(CircleShape)
                                .clickable { onAudioSearchQueryChange("") }
                        )
                    }
                }
            }
        }

        if (!hasAudioPermission) {
            val isAudioPermBlocked = RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context,
                LocalAudioLibraryHelper.requiredAudioPermission(),
                hasRequestedAudioPermission
            )
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                border = BorderStroke(1.dp, PlaspamCyanAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_audio_permission_card")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Pèmèt aksè odyo pou wè mizik telefòn ou yo otomatikman",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    )
                    Text(
                        text = if (isAudioPermBlocked) {
                            "Pèmisyon odyo a bloke nan sistèm nan. Ouvri Paramèt pou aktive li, oswa itilize 'Chwazi Fichye Odyo' anwo a."
                        } else {
                            "Tout mizik, beat, ak anrejistreman ki nan telefòn ou ap parèt la a ak lekti dirèk."
                        },
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 10.5.sp
                        )
                    )
                    Button(
                        onClick = {
                            if (isAudioPermBlocked) {
                                RuntimePermissionUtils.openAppPermissionSettings(context)
                            } else {
                                onRequestAudioPermission()
                            }
                        },
                        shape = RoundedCornerShape(50),
                        colors = ButtonDefaults.buttonColors(containerColor = PlaspamIndigoPrimary),
                        modifier = Modifier.testTag("status_request_audio_permission_btn")
                    ) {
                        Text(
                            text = if (isAudioPermBlocked) "Ouvri Paramèt Odyo" else "Liste Mizik Telefòn Mwen",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        )
                    }
                }
            }
        }

        if (isLoadingDeviceAudio) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 12.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = PlaspamCyanAccent
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Ap chèche odyo nan telefòn nan...",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else if (filteredTracks.isNotEmpty()) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.testTag("status_real_audio_tracks_list")
            ) {
                filteredTracks.forEach { track ->
                    val isTrackSelected = selectedAudioTrackUri == track.contentUri ||
                        selectedVoiceAudioUri == track.contentUri
                    val isPlayingThisTrack = playingPreviewAudioUri == track.contentUri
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
                            .clickable {
                                onToggleTrackSelection(track, isTrackSelected, isPlayingThisTrack)
                            }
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
                                    .clickable { onToggleAudioPreview(track.contentUri) }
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
            }
        } else if (hasAudioPermission) {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.65f),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("status_audio_empty_state")
            ) {
                Text(
                    text = if (audioSearchQuery.isNotBlank()) {
                        "Pa gen okenn odyo ki koresponn ak '$audioSearchQuery'."
                    } else {
                        "Pa gen okenn fichye mizik ki jwenn nan telefòn nan. Itilize 'Chwazi Fichye Odyo' anwo a oswa anrejistre yon vwa."
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        fontSize = 11.sp
                    ),
                    modifier = Modifier.padding(12.dp)
                )
            }
        }
    }
}
