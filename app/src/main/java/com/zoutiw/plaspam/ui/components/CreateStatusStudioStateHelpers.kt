package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.net.Uri
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer

internal class StatusPreviewAudioController(
    private val player: ExoPlayer?,
    private val voiceSession: ChatVoiceRecorderSession,
    private val onVoicePausedFileReady: (String?) -> Unit,
    private val onErrorHint: (String) -> Unit
) {
    var playingUri by mutableStateOf<String?>(null)
        private set

    fun stop() {
        playingUri = null
        try {
            player?.playWhenReady = false
            player?.pause()
            player?.stop()
        } catch (_: Exception) {}
    }

    fun toggle(uriString: String) {
        if (playingUri == uriString) {
            stop()
            return
        }
        if (voiceSession.isPreviewPlaying) {
            voiceSession.stopPreviewPlayback()
        }
        if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
            voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
        ) {
            voiceSession.pauseRecording()
            val pausedUri = runCatching {
                Uri.fromFile(voiceSession.ensurePlayablePreviewFileReady()).toString()
            }.getOrNull()
            onVoicePausedFileReady(pausedUri)
        }
        val activePlayer = player ?: return
        try {
            activePlayer.stop()
            activePlayer.setMediaItem(MediaItem.fromUri(uriString))
            activePlayer.prepare()
            activePlayer.playWhenReady = true
            activePlayer.play()
            playingUri = uriString
        } catch (_: Exception) {
            playingUri = null
            onErrorHint("Enposib pou jwe fichye odyo sa a")
        }
    }

    internal fun clearPlayingState() {
        playingUri = null
    }

    internal fun release() {
        try {
            player?.stop()
            player?.release()
        } catch (_: Exception) {}
        voiceSession.releaseAll()
    }
}

@Composable
internal fun rememberStatusPreviewAudioController(
    context: Context,
    voiceSession: ChatVoiceRecorderSession,
    onVoicePausedFileReady: (String?) -> Unit,
    onErrorHint: (String) -> Unit
): StatusPreviewAudioController {
    val player = remember {
        try {
            ExoPlayer.Builder(context.applicationContext).build()
        } catch (_: Throwable) {
            null
        }
    }
    val controller = remember(player, voiceSession) {
        StatusPreviewAudioController(
            player = player,
            voiceSession = voiceSession,
            onVoicePausedFileReady = onVoicePausedFileReady,
            onErrorHint = onErrorHint
        )
    }
    DisposableEffect(player) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) {
                    controller.clearPlayingState()
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                controller.clearPlayingState()
            }
        }
        player?.addListener(listener)
        onDispose {
            try {
                player?.removeListener(listener)
            } catch (_: Exception) {}
            controller.release()
        }
    }
    return controller
}

internal fun isStatusVideoMediaUrl(mediaUrl: String?, mediaType: String): Boolean {
    if (mediaUrl == null) return false
    val lower = mediaUrl.lowercase()
    return mediaType == "VIDEO" ||
        lower.contains("video") ||
        lower.endsWith(".mp4") ||
        lower.endsWith(".mov") ||
        lower.endsWith(".webm") ||
        lower.endsWith(".mkv")
}

internal fun buildStatusSubmissionPayload(
    selectedMode: String,
    content: String,
    selectedMediaUrl: String?,
    selectedMediaType: String,
    selectedGradientIndex: Int,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    detectedSmartTagBadge: String,
    privacyAudience: String,
    durationHours: Int,
    fontStyleIndex: Int,
    textAlignIndex: Int,
    selectedVoiceAudioUri: String?,
    selectedVoiceAudioTitle: String,
    recordedVoiceSeconds: Int,
    voiceSession: ChatVoiceRecorderSession
): StatusSubmissionPayload {
    val trimmedContent = content.trim()
    var resolvedMediaUrl = selectedMediaUrl
    var resolvedAudioUri = selectedAudioTrackUri
    var resolvedAudioTitle = selectedAudioTrack
    var resolvedVoiceDuration = 0

    if (selectedMode == "VOICE") {
        if (!selectedVoiceAudioUri.isNullOrBlank()) {
            resolvedMediaUrl = selectedVoiceAudioUri
            resolvedAudioUri = selectedVoiceAudioUri
            if (resolvedAudioTitle.isBlank()) {
                resolvedAudioTitle = selectedVoiceAudioTitle
            }
            resolvedVoiceDuration = recordedVoiceSeconds.coerceAtLeast(1)
        } else {
            val result = voiceSession.finishAndBuildResult()
            resolvedMediaUrl = result.audioUriString
            resolvedVoiceDuration = result.durationSeconds.coerceAtLeast(1)
        }
    }

    val finalContent = if (selectedMode == "PHOTO" || selectedMode == "VIDEO") {
        trimmedContent
    } else {
        trimmedContent.ifBlank {
            if (selectedMode == "VOICE") {
                if (selectedVoiceAudioTitle.isNotBlank()) "🎙️ $selectedVoiceAudioTitle"
                else "🎙️ Nòt vokal sou Estati #Plaspam"
            } else {
                detectedSmartTagBadge
            }
        }
    }

    val isVideoMedia = selectedMode != "VOICE" &&
        isStatusVideoMediaUrl(resolvedMediaUrl, selectedMediaType)
    val finalMediaType = when {
        selectedMode == "VOICE" -> "VOICE"
        resolvedMediaUrl != null -> if (isVideoMedia) "VIDEO" else "PHOTO"
        else -> selectedMode
    }

    return StatusSubmissionPayload(
        title = detectedSmartTagBadge,
        content = finalContent,
        mediaUrl = resolvedMediaUrl,
        mediaType = finalMediaType,
        backgroundGradientIndex = selectedGradientIndex,
        audioTrackTitle = resolvedAudioTitle,
        audioTrackUri = resolvedAudioUri,
        categoryBadge = detectedSmartTagBadge,
        privacyAudience = privacyAudience,
        durationHours = durationHours,
        fontStyleIndex = fontStyleIndex,
        textAlignIndex = textAlignIndex,
        giftId = null,
        stickerId = null,
        voiceDurationSeconds = resolvedVoiceDuration
    )
}
