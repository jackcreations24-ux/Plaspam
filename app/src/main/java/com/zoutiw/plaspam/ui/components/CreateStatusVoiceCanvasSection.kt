package com.zoutiw.plaspam.ui.components

import android.Manifest
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.util.RuntimePermissionUtils

@Composable
internal fun BoxScope.CreateStatusVoiceCanvasContent(
    activeGradient: StatusGradientPreset,
    voiceSession: ChatVoiceRecorderSession,
    isVoiceCapturing: Boolean,
    hasAnyVoiceContent: Boolean,
    hasReadyRecordedVoice: Boolean,
    selectedVoiceAudioUri: String?,
    selectedVoiceAudioTitle: String,
    recordedVoiceSeconds: Int,
    playingPreviewAudioUri: String?,
    hasMicPermission: Boolean,
    hasRequestedMicPermission: Boolean,
    content: String,
    onContentChange: (String) -> Unit,
    onToggleRecord: (String) -> Unit,
    onTogglePlayback: () -> Unit,
    onOpenAudioLibrary: () -> Unit,
    onLaunchSafAudioPicker: () -> Unit
) {
    val context = LocalContext.current
    val infiniteWave = rememberInfiniteTransition(label = "voice_wave")
    val wavePhase by infiniteWave.animateFloat(
        initialValue = 0.3f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "wave_phase"
    )

    val isPlayingPickedVoiceAudio = selectedVoiceAudioUri != null &&
        playingPreviewAudioUri == selectedVoiceAudioUri
    val isPlayingActiveVoice = voiceSession.isPreviewPlaying || isPlayingPickedVoiceAudio
    val displayVoiceSecs = if (selectedVoiceAudioUri != null) {
        recordedVoiceSeconds.coerceAtLeast(1)
    } else {
        (voiceSession.elapsedMillis / 1000L).toInt().coerceAtLeast(recordedVoiceSeconds)
    }
    val timerFormatted = String.format("%02d:%02d", displayVoiceSecs / 60, displayVoiceSecs % 60)

    Column(
        modifier = Modifier
            .align(Alignment.Center)
            .padding(horizontal = 18.dp, vertical = 44.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = if (isVoiceCapturing) PlaspamRose else activeGradient.accentColor,
                shadowElevation = 6.dp,
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .clickable { onToggleRecord(timerFormatted) }
                    .testTag("status_voice_record_btn")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isVoiceCapturing) Icons.Default.Stop else Icons.Default.Mic,
                        contentDescription = if (isVoiceCapturing) "Kanpe anrejistreman" else "Anrejistre yon nouvo vwa",
                        tint = Color(0xFF0F172A),
                        modifier = Modifier.size(25.dp)
                    )
                }
            }

            if (!isVoiceCapturing && hasAnyVoiceContent) {
                Surface(
                    shape = CircleShape,
                    color = Color.Black.copy(alpha = 0.56f),
                    border = BorderStroke(1.2.dp, activeGradient.accentColor),
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .clickable { onTogglePlayback() }
                        .testTag("status_voice_play_btn")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = if (isPlayingActiveVoice) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (isPlayingActiveVoice) "Poz lekti vwa" else "Koute vwa",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f, fill = false),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.5.dp),
                    modifier = Modifier.height(30.dp)
                ) {
                    val liveBars = if (voiceSession.waveformAmplitudes.isNotEmpty() && selectedVoiceAudioUri == null) {
                        voiceSession.waveformAmplitudes.takeLast(14)
                    } else {
                        listOf(0.4f, 0.75f, 1f, 0.6f, 0.9f, 0.5f, 0.85f, 1f, 0.65f, 0.45f, 0.8f, 0.55f)
                    }
                    liveBars.forEachIndexed { idx, baseWeight ->
                        val animatedFactor = if (isVoiceCapturing || isPlayingActiveVoice) {
                            ((baseWeight * wavePhase) + ((idx % 3) * 0.12f)).coerceIn(0.22f, 1f)
                        } else {
                            baseWeight.coerceIn(0.22f, 1f) * 0.55f
                        }
                        Box(
                            modifier = Modifier
                                .width(4.dp)
                                .height((28f * animatedFactor).dp)
                                .clip(CircleShape)
                                .background(
                                    if (isVoiceCapturing) PlaspamRose else activeGradient.accentColor
                                )
                        )
                    }
                }

                Text(
                    text = when {
                        isVoiceCapturing -> "🔴 Ap anrejistre... $timerFormatted"
                        isPlayingActiveVoice -> "🔊 Ap jwe vwa / odyo a ($timerFormatted)"
                        !selectedVoiceAudioUri.isNullOrBlank() ->
                            "🎵 ${selectedVoiceAudioTitle.ifBlank { "Odyo chwazi" }} ($timerFormatted)"
                        hasReadyRecordedVoice -> "✅ Vwa anrejistre ($timerFormatted) • Peze pou tande"
                        else -> "Anrejistre yon nouvo vwa oswa chwazi yon odyo"
                    },
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.48f),
                border = BorderStroke(1.dp, activeGradient.accentColor.copy(alpha = 0.8f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onOpenAudioLibrary() }
                    .testTag("status_voice_pick_audio_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.LibraryMusic,
                        contentDescription = "Chwazi yon odyo",
                        tint = activeGradient.accentColor,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Chwazi Odyo",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = Color.Black.copy(alpha = 0.42f),
                border = BorderStroke(0.8.dp, Color.White.copy(alpha = 0.35f)),
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .clip(RoundedCornerShape(50))
                    .clickable { onLaunchSafAudioPicker() }
                    .testTag("status_voice_saf_audio_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.FolderOpen,
                        contentDescription = "Enpòte fichye odyo",
                        tint = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Fichye Telefòn",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 11.sp
                        )
                    )
                }
            }
        }

        if (!hasMicPermission && RuntimePermissionUtils.isPermissionPermanentlyDenied(
                context,
                Manifest.permission.RECORD_AUDIO,
                hasRequestedMicPermission
            )
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = PlaspamRose.copy(alpha = 0.25f),
                border = BorderStroke(1.dp, PlaspamRose.copy(alpha = 0.8f)),
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .clickable { RuntimePermissionUtils.openAppPermissionSettings(context) }
                    .testTag("status_voice_mic_settings_btn")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Settings,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = "Aktive Mikwo nan Paramèt",
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            fontSize = 10.5.sp
                        )
                    )
                }
            }
        }

        BasicTextField(
            value = content,
            onValueChange = { if (it.length <= 500) onContentChange(it) },
            maxLines = 3,
            cursorBrush = SolidColor(activeGradient.accentColor),
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            ),
            decorationBox = { innerTextField ->
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center
                ) {
                    if (content.isEmpty()) {
                        Text(
                            text = "Tape kontni estati vokal ou a isit la...",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White.copy(alpha = 0.65f),
                                textAlign = TextAlign.Center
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
}
