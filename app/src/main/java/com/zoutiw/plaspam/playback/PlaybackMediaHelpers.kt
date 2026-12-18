package com.zoutiw.plaspam.playback

import android.app.Application
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper

internal object PlaybackMediaHelpers {

    fun resolvePostDurationMs(app: Application, post: Post): Long {
        val resolvedPlayable = PlaybackViewModel.resolvePlayableMediaUrl(
            rawUrl = post.mediaUrl,
            isAudio = post.type == PostType.AUDIO
        )
        if (RecordedVideoBundleHelper.hasTrimSegment(post.mediaUrl)) {
            return runCatching {
                RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                    context = app,
                    rawUriStr = post.mediaUrl,
                    resolvedUriStr = resolvedPlayable,
                    respectTrimFragment = true
                ).coerceAtLeast(1000L)
            }.getOrElse { post.durationMs.coerceAtLeast(1000L) }
        }
        if (post.durationMs > 1000L && post.durationMs != 30_000L && post.durationMs != 180_000L) {
            return post.durationMs
        }
        if (resolvedPlayable.startsWith("http://") || resolvedPlayable.startsWith("https://")) {
            return post.durationMs.takeIf { it > 1000L } ?: 15_000L
        }
        return runCatching {
            RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                context = app,
                rawUriStr = post.mediaUrl,
                resolvedUriStr = resolvedPlayable,
                respectTrimFragment = true
            ).coerceAtLeast(post.durationMs.coerceAtLeast(1000L))
        }.getOrElse { post.durationMs.coerceAtLeast(5000L) }
    }

    fun buildMediaItemForPost(post: Post): MediaItem {
        val rawUrl = post.mediaUrl
        val cleanUrl = rawUrl.substringBefore("#")
        val url = PlaybackViewModel.resolvePlayableMediaUrl(rawUrl = cleanUrl, isAudio = post.type == PostType.AUDIO)
        return RecordedVideoBundleHelper.buildClippedMediaItem(rawUriStr = rawUrl, resolvedPlayableUriStr = url)
    }

    fun createPlayerListener(
        playerProvider: () -> ExoPlayer?,
        isRecordedBundle: () -> Boolean,
        hasRenderedFrame: () -> Boolean,
        onFirstFrameRendered: () -> Unit,
        currentState: () -> PlaybackUiState,
        onUpdateState: (PlaybackUiState) -> Unit
    ): Player.Listener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            onFirstFrameRendered()
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isRecordedBundle() && !hasRenderedFrame()) return
            val player = playerProvider()
            val effectivePlaying = isPlaying ||
                (player != null && player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)
            onUpdateState(currentState().copy(isPlaying = effectivePlaying))
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            if (isRecordedBundle() && !hasRenderedFrame()) return
            val player = playerProvider()
            if (!playWhenReady) {
                onUpdateState(currentState().copy(isPlaying = false))
            } else if (player != null && (player.playbackState == Player.STATE_READY || player.playbackState == Player.STATE_BUFFERING)) {
                onUpdateState(currentState().copy(isPlaying = true))
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (isRecordedBundle() && !hasRenderedFrame()) return
            val player = playerProvider() ?: return
            val isBuffering = playbackState == Player.STATE_BUFFERING
            val playerDur = player.duration
            val state = currentState()
            val effectiveDur = if (playerDur > 0L) playerDur else state.durationMs
            if (playbackState == Player.STATE_ENDED) {
                player.playWhenReady = false
                onUpdateState(
                    state.copy(
                        isBuffering = false,
                        isPlaying = false,
                        durationMs = effectiveDur,
                        currentPositionMs = effectiveDur
                    )
                )
            } else {
                val effectivePlaying = player.isPlaying || (player.playWhenReady && isBuffering)
                onUpdateState(
                    state.copy(
                        isBuffering = isBuffering,
                        isPlaying = effectivePlaying,
                        durationMs = effectiveDur
                    )
                )
            }
        }

        override fun onPlayerError(error: PlaybackException) {
            super.onPlayerError(error)
            val state = currentState()
            if (isRecordedBundle()) {
                onUpdateState(state.copy(isBuffering = false, isPlaying = true))
                return
            }
            onUpdateState(state.copy(isBuffering = false, isPlaying = false))
        }
    }
}
