package com.zoutiw.plaspam.ui.screens

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.zoutiw.plaspam.playback.PlaybackViewModel

@Composable
internal fun PlaspamStatusPageAudioEffects(
    statusId: String,
    voiceContext: Context,
    isCurrentPage: Boolean,
    readingModeStatusId: String?,
    isOverlayModalOpen: Boolean,
    isPlayingVoice: Boolean,
    isBgAudioMuted: Boolean,
    voiceAudioUri: String?,
    bgAudioUri: String?,
    onVoicePlaybackStopped: () -> Unit
) {
    val shouldPlayVoiceAudio = (isCurrentPage || readingModeStatusId == statusId) &&
        !isOverlayModalOpen && isPlayingVoice && !voiceAudioUri.isNullOrBlank()

    DisposableEffect(shouldPlayVoiceAudio, voiceAudioUri, statusId) {
        val player = if (shouldPlayVoiceAudio && voiceAudioUri != null) {
            try {
                val resolvedUri = PlaybackViewModel.resolvePlayableMediaUrl(voiceAudioUri)
                ExoPlayer.Builder(voiceContext.applicationContext).build().apply {
                    repeatMode = Player.REPEAT_MODE_OFF
                    setMediaItem(MediaItem.fromUri(resolvedUri))
                    prepare()
                    playWhenReady = true
                }
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                if (playbackState == Player.STATE_ENDED) onVoicePlaybackStopped()
            }

            override fun onPlayerError(error: PlaybackException) {
                onVoicePlaybackStopped()
            }
        }
        if (player != null) player.addListener(listener)
        else if (shouldPlayVoiceAudio) onVoicePlaybackStopped()
        onDispose {
            try {
                player?.removeListener(listener)
                player?.stop()
                player?.release()
            } catch (_: Throwable) {}
        }
    }

    val shouldPlayBgAudio = isCurrentPage && readingModeStatusId == null &&
        !isOverlayModalOpen && !isPlayingVoice && !isBgAudioMuted && !bgAudioUri.isNullOrBlank()

    DisposableEffect(shouldPlayBgAudio, bgAudioUri, statusId) {
        val bgPlayer = if (shouldPlayBgAudio && bgAudioUri != null) {
            try {
                val resolvedUri = PlaybackViewModel.resolvePlayableMediaUrl(bgAudioUri)
                ExoPlayer.Builder(voiceContext.applicationContext).build().apply {
                    repeatMode = Player.REPEAT_MODE_ONE
                    setMediaItem(MediaItem.fromUri(resolvedUri))
                    prepare()
                    playWhenReady = true
                }
            } catch (_: Throwable) {
                null
            }
        } else {
            null
        }
        onDispose {
            try {
                bgPlayer?.stop()
                bgPlayer?.release()
            } catch (_: Throwable) {}
        }
    }
}
