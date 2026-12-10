package com.zoutiw.plaspam.playback

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.zoutiw.plaspam.data.model.Post
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class PlaybackUiState(
    val activePost: Post? = null,
    val isPlaying: Boolean = false,
    val isBuffering: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val isMuted: Boolean = true,
    val isMiniPlayerActive: Boolean = false,
    val isInWatchMode: Boolean = false,
    val isInlineFeedPlayback: Boolean = false
)

class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    // Single source of truth zero-latency ExoPlayer instance (resilient to device media init errors)
    val exoPlayer: ExoPlayer? = try {
        com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
            .createZeroLatencyExoPlayer(application.applicationContext)
            .apply {
                volume = 0f
            }
    } catch (t: Throwable) {
        android.util.Log.e("PlaybackViewModel", "Failed to initialize ExoPlayer", t)
        null
    }

    var hasRenderedHardwareFrame: Boolean = false
        private set

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private var hasRetriedFallback = false
    private var activePlayerView: PlayerView? = null
    // Starts muted by default on Feed auto-play and remembers user's Mute/Unmute choice
    private var rememberedMuteState: Boolean = true
    private var activeCompanionVoicePlayer: com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer? = null
    private var isActivePostRecordedBundle: Boolean = false

    private fun resolvePostDurationMs(post: Post): Long {
        val resolvedPlayable = resolvePlayableMediaUrl(
            rawUrl = post.mediaUrl,
            isAudio = post.type == com.zoutiw.plaspam.data.model.PostType.AUDIO
        )
        if (com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.hasTrimSegment(post.mediaUrl)) {
            return try {
                com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                    context = getApplication(),
                    rawUriStr = post.mediaUrl,
                    resolvedUriStr = resolvedPlayable,
                    respectTrimFragment = true
                ).coerceAtLeast(1000L)
            } catch (_: Throwable) {
                post.durationMs.coerceAtLeast(1000L)
            }
        }
        if (post.durationMs > 1000L && post.durationMs != 30_000L && post.durationMs != 180_000L) {
            return post.durationMs
        }
        // Avoid synchronous MediaMetadataRetriever over remote HTTP/HTTPS on the Main UI Thread
        if (resolvedPlayable.startsWith("http://") || resolvedPlayable.startsWith("https://")) {
            return post.durationMs.takeIf { it > 1000L } ?: 15_000L
        }
        return try {
            com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
                context = getApplication(),
                rawUriStr = post.mediaUrl,
                resolvedUriStr = resolvedPlayable,
                respectTrimFragment = true
            ).coerceAtLeast(post.durationMs.coerceAtLeast(1000L))
        } catch (_: Throwable) {
            post.durationMs.coerceAtLeast(5000L)
        }
    }

    private fun prepareCompanionVoiceForPost(post: Post) {
        try {
            activeCompanionVoicePlayer?.release()
        } catch (_: Exception) {}
        activeCompanionVoicePlayer = null
        hasRenderedHardwareFrame = false
        val app = getApplication<Application>()
        isActivePostRecordedBundle = try {
            com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.isRecordedCameraVideoUri(app, post.mediaUrl)
        } catch (_: Exception) {
            false
        }
        if (isActivePostRecordedBundle) {
            activeCompanionVoicePlayer = try {
                com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.loadRecordedVoicePlayer(app, post.mediaUrl)
            } catch (_: Exception) {
                null
            }
            if (!rememberedMuteState) {
                try {
                    activeCompanionVoicePlayer?.seekTo(0)
                    activeCompanionVoicePlayer?.start()
                } catch (_: Exception) {}
            }
        }
    }

    private val playerListener = object : Player.Listener {
        override fun onRenderedFirstFrame() {
            hasRenderedHardwareFrame = true
        }

        override fun onIsPlayingChanged(isPlaying: Boolean) {
            if (isActivePostRecordedBundle && !hasRenderedHardwareFrame) return
            val player = exoPlayer
            val effectivePlaying = isPlaying ||
                (player != null && player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)
            _uiState.value = _uiState.value.copy(isPlaying = effectivePlaying)
        }

        override fun onPlayWhenReadyChanged(playWhenReady: Boolean, reason: Int) {
            if (isActivePostRecordedBundle && !hasRenderedHardwareFrame) return
            val player = exoPlayer
            if (!playWhenReady) {
                _uiState.value = _uiState.value.copy(isPlaying = false)
            } else if (player != null && (player.playbackState == Player.STATE_READY || player.playbackState == Player.STATE_BUFFERING)) {
                _uiState.value = _uiState.value.copy(isPlaying = true)
            }
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            if (isActivePostRecordedBundle && !hasRenderedHardwareFrame) return
            val player = exoPlayer ?: return
            val isBuffering = playbackState == Player.STATE_BUFFERING
            val playerDur = player.duration
            val effectiveDur = if (playerDur > 0L) playerDur else _uiState.value.durationMs
            if (playbackState == Player.STATE_ENDED) {
                player.playWhenReady = false
                _uiState.value = _uiState.value.copy(
                    isBuffering = false,
                    isPlaying = false,
                    durationMs = effectiveDur,
                    currentPositionMs = effectiveDur
                )
            } else {
                val effectivePlaying = player.isPlaying || (player.playWhenReady && isBuffering)
                _uiState.value = _uiState.value.copy(
                    isBuffering = isBuffering,
                    isPlaying = effectivePlaying,
                    durationMs = effectiveDur
                )
            }
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            super.onPlayerError(error)
            hasRenderedHardwareFrame = false
            if (isActivePostRecordedBundle) {
                // Keep recorded camera video bundle playing via its captured frame sequence & companion voice
                _uiState.value = _uiState.value.copy(
                    isBuffering = false,
                    isPlaying = true
                )
                return
            }
            _uiState.value = _uiState.value.copy(
                isBuffering = false,
                isPlaying = false
            )
            val player = exoPlayer ?: return
            if (!hasRetriedFallback) {
                hasRetriedFallback = true
                try {
                    val isAudio = _uiState.value.activePost?.type == com.zoutiw.plaspam.data.model.PostType.AUDIO
                    val fallbackUrl = if (isAudio) LOCAL_SAMPLE_AUDIO_1 else LOCAL_SAMPLE_VIDEO_1
                    player.setMediaItem(MediaItem.fromUri(fallbackUrl))
                    player.prepare()
                    player.playWhenReady = true
                    player.play()
                } catch (_: Throwable) {
                }
            }
        }
    }

    init {
        exoPlayer?.addListener(playerListener)
        // Position updater loop (backs off when idle to avoid waking CPU unnecessarily)
        viewModelScope.launch {
            while (true) {
                var isActivelyPlaying = false
                try {
                    val player = exoPlayer
                    if (player != null && player.isPlaying) {
                        isActivelyPlaying = true
                        val pos = player.currentPosition.coerceAtLeast(0L)
                        val dur = player.duration
                        _uiState.value = _uiState.value.copy(
                            currentPositionMs = pos,
                            durationMs = if (dur > 0L) dur else _uiState.value.durationMs
                        )
                    } else if (isActivePostRecordedBundle && _uiState.value.isPlaying) {
                        isActivelyPlaying = true
                        val dur = _uiState.value.durationMs.coerceAtLeast(1000L)
                        val nextPos = _uiState.value.currentPositionMs + 200L
                        if (nextPos >= dur) {
                            if (_uiState.value.isInlineFeedPlayback) {
                                _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                                if (!_uiState.value.isMuted) {
                                    try {
                                        activeCompanionVoicePlayer?.seekTo(0)
                                        activeCompanionVoicePlayer?.start()
                                    } catch (_: Exception) {}
                                }
                            } else {
                                _uiState.value = _uiState.value.copy(
                                    isPlaying = false,
                                    currentPositionMs = dur
                                )
                                try { activeCompanionVoicePlayer?.pause() } catch (_: Exception) {}
                            }
                        } else {
                            _uiState.value = _uiState.value.copy(currentPositionMs = nextPos)
                        }
                    }
                } catch (_: Throwable) {
                }
                delay(if (isActivelyPlaying) 200L else 750L)
            }
        }
    }

    @androidx.annotation.OptIn(androidx.media3.common.util.UnstableApi::class)
    fun attachPlayerView(playerView: PlayerView) {
        val player = exoPlayer ?: return
        try {
            if (activePlayerView !== playerView) {
                PlayerView.switchTargetView(player, activePlayerView, playerView)
                activePlayerView = playerView
            } else if (playerView.player !== player) {
                playerView.player = player
            }
            if (_uiState.value.isPlaying && !player.isPlaying && player.playbackState != Player.STATE_ENDED) {
                if (player.playbackState == Player.STATE_IDLE) {
                    player.prepare()
                }
                player.playWhenReady = true
                player.play()
            }
        } catch (_: Throwable) {
        }
    }

    fun detachPlayerView(playerView: PlayerView) {
        try {
            if (activePlayerView === playerView) {
                playerView.player = null
                activePlayerView = null
            }
        } catch (_: Throwable) {
        }
    }

    private fun buildMediaItemForPost(post: Post): MediaItem {
        val rawUrl = post.mediaUrl
            .replace("soundhelix.com.gwows/mp3/", "soundhelix.com/examples/mp3/")
        val cleanUrl = rawUrl.substringBefore("#")

        val url = resolvePlayableMediaUrl(
            rawUrl = cleanUrl,
            isAudio = post.type == com.zoutiw.plaspam.data.model.PostType.AUDIO
        )

        return com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper.buildClippedMediaItem(
            rawUriStr = rawUrl,
            resolvedPlayableUriStr = url
        )
    }

    /**
     * Automatic inline playback when a video post enters the active Feed reading zone.
     * Starts muted by default and remembers the user's Mute/Unmute preference across the Feed.
     */
    fun playFeedInline(post: Post) {
        if (_uiState.value.isInWatchMode || _uiState.value.isMiniPlayerActive) {
            return
        }
        if (_uiState.value.activePost?.id == post.id) {
            try {
                exoPlayer?.let { player ->
                    player.repeatMode = Player.REPEAT_MODE_ONE
                    player.volume = if (rememberedMuteState) 0f else 1f
                    if (!player.isPlaying) {
                        if (player.playbackState == Player.STATE_ENDED ||
                            (player.duration > 0L && player.currentPosition >= player.duration - 150L)
                        ) {
                            player.seekTo(0L)
                            _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                        } else if (player.playbackState == Player.STATE_IDLE) {
                            player.prepare()
                        }
                        player.playWhenReady = true
                        player.play()
                    }
                }
            } catch (_: Throwable) {
            }
            _uiState.value = _uiState.value.copy(
                activePost = post,
                isPlaying = true,
                isMuted = rememberedMuteState,
                isInlineFeedPlayback = true,
                isInWatchMode = false,
                isMiniPlayerActive = false
            )
            return
        }

        hasRetriedFallback = false
        prepareCompanionVoiceForPost(post)
        val resolvedDur = resolvePostDurationMs(post)

        _uiState.value = _uiState.value.copy(
            activePost = post,
            isPlaying = true,
            isMuted = rememberedMuteState,
            isInlineFeedPlayback = true,
            isMiniPlayerActive = false,
            isInWatchMode = false,
            currentPositionMs = 0L,
            durationMs = resolvedDur
        )

        try {
            exoPlayer?.let { player ->
                player.repeatMode = Player.REPEAT_MODE_ONE
                player.volume = if (rememberedMuteState) 0f else 1f
                player.setMediaItem(buildMediaItemForPost(post))
                player.prepare()
                player.playWhenReady = true
                player.play()
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    /**
     * Pauses inline Feed playback when no video post is in the active Feed reading zone
     * or when navigating away from the Feed tab (without disturbing WatchMode or MiniPlayer PiP).
     */
    fun stopFeedInlinePlayback() {
        if (_uiState.value.isInlineFeedPlayback && !_uiState.value.isInWatchMode && !_uiState.value.isMiniPlayerActive) {
            try {
                activeCompanionVoicePlayer?.pause()
            } catch (_: Exception) {}
            try {
                exoPlayer?.playWhenReady = false
                exoPlayer?.pause()
            } catch (_: Throwable) {
            }
            _uiState.value = _uiState.value.copy(
                isInlineFeedPlayback = false,
                isPlaying = false
            )
        }
    }

    fun playPost(post: Post, startInWatchMode: Boolean = true) {
        val effectiveMute = if (startInWatchMode) false else rememberedMuteState
        if (startInWatchMode) {
            rememberedMuteState = false
        }
        if (_uiState.value.activePost?.id == post.id) {
            // Already active (e.g. from Feed inline auto-play) -> continue seamlessly at exact same millisecond!
            try {
                exoPlayer?.let { player ->
                    player.repeatMode = Player.REPEAT_MODE_OFF
                    player.volume = if (effectiveMute) 0f else 1f
                    if (!player.isPlaying) {
                        if (player.playbackState == Player.STATE_ENDED ||
                            (player.duration > 0L && player.currentPosition >= player.duration - 150L)
                        ) {
                            player.seekTo(0L)
                            _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                        } else if (player.playbackState == Player.STATE_IDLE) {
                            player.prepare()
                        }
                        player.playWhenReady = true
                        player.play()
                    }
                }
            } catch (_: Throwable) {
            }
            try {
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                if (!effectiveMute) {
                    activeCompanionVoicePlayer?.start()
                } else {
                    activeCompanionVoicePlayer?.pause()
                }
            } catch (_: Exception) {}
            _uiState.value = _uiState.value.copy(
                activePost = post,
                isPlaying = true,
                isMuted = effectiveMute,
                isInlineFeedPlayback = false,
                isInWatchMode = startInWatchMode,
                isMiniPlayerActive = !startInWatchMode
            )
            return
        }

        hasRetriedFallback = false
        prepareCompanionVoiceForPost(post)
        val resolvedDur = resolvePostDurationMs(post)

        // New media item
        _uiState.value = _uiState.value.copy(
            activePost = post,
            isPlaying = true,
            isMuted = effectiveMute,
            isInlineFeedPlayback = false,
            isMiniPlayerActive = !startInWatchMode,
            isInWatchMode = startInWatchMode,
            currentPositionMs = 0L,
            durationMs = resolvedDur
        )

        try {
            exoPlayer?.let { player ->
                player.repeatMode = Player.REPEAT_MODE_OFF
                player.volume = if (effectiveMute) 0f else 1f
                player.setMediaItem(buildMediaItemForPost(post))
                player.prepare()
                player.playWhenReady = true
                player.play()
            }
            if (!effectiveMute) {
                try {
                    activeCompanionVoicePlayer?.start()
                } catch (_: Exception) {}
            }
        } catch (e: Throwable) {
            e.printStackTrace()
        }
    }

    fun togglePlayPause() {
        try {
            val player = exoPlayer
            val isCurrentlyPlaying = if (isActivePostRecordedBundle || player == null) {
                _uiState.value.isPlaying
            } else {
                player.isPlaying ||
                    (player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)
            }
            if (isCurrentlyPlaying) {
                player?.playWhenReady = false
                player?.pause()
                try { activeCompanionVoicePlayer?.pause() } catch (_: Exception) {}
                _uiState.value = _uiState.value.copy(isPlaying = false, isBuffering = false)
            } else {
                if (player != null) {
                    val dur = if (player.duration > 0L) player.duration else _uiState.value.durationMs
                    val isAtEnd = player.playbackState == Player.STATE_ENDED ||
                        (dur > 0L && _uiState.value.currentPositionMs >= dur - 150L)
                    if (isAtEnd) {
                        player.seekTo(0L)
                        try { activeCompanionVoicePlayer?.seekTo(0) } catch (_: Exception) {}
                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                    } else if (player.playbackState == Player.STATE_IDLE) {
                        player.prepare()
                    }
                    player.playWhenReady = true
                    player.play()
                }
                if (!_uiState.value.isMuted) {
                    try { activeCompanionVoicePlayer?.start() } catch (_: Exception) {}
                }
                _uiState.value = _uiState.value.copy(isPlaying = true)
            }
        } catch (_: Throwable) {
        }
    }

    fun seekTo(positionMs: Long) {
        try {
            exoPlayer?.seekTo(positionMs)
            try { activeCompanionVoicePlayer?.seekTo(positionMs.toInt()) } catch (_: Exception) {}
            _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
        } catch (_: Throwable) {
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        rememberedMuteState = newMuted
        try {
            exoPlayer?.volume = if (newMuted) 0f else 1f
            if (newMuted) {
                activeCompanionVoicePlayer?.pause()
            } else if (_uiState.value.isPlaying) {
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                activeCompanionVoicePlayer?.start()
            }
        } catch (_: Throwable) {
        }
        _uiState.value = _uiState.value.copy(isMuted = newMuted)
    }

    fun setMiniPlayerVisible(visible: Boolean) {
        // Only show miniplayer if there is an active post and video is playing/paused
        if (_uiState.value.activePost != null) {
            _uiState.value = _uiState.value.copy(isMiniPlayerActive = visible)
        }
    }

    fun setInWatchMode(inWatchMode: Boolean) {
        val hasPost = _uiState.value.activePost != null
        val player = exoPlayer
        val shouldKeepPlaying = _uiState.value.isPlaying || (player != null && (player.isPlaying || player.playWhenReady))

        var newMuted = _uiState.value.isMuted
        if (inWatchMode && newMuted) {
            newMuted = false
            rememberedMuteState = false
            try {
                player?.volume = 1f
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                activeCompanionVoicePlayer?.start()
            } catch (_: Throwable) {}
        }

        _uiState.value = _uiState.value.copy(
            isInWatchMode = inWatchMode,
            isInlineFeedPlayback = false,
            isMiniPlayerActive = !inWatchMode && hasPost,
            isMuted = newMuted
        )
        if (hasPost && shouldKeepPlaying) {
            try {
                if (player != null) {
                    if (player.playbackState == Player.STATE_IDLE) {
                        player.prepare()
                    }
                    player.playWhenReady = true
                    player.play()
                }
                if (!newMuted) {
                    activeCompanionVoicePlayer?.start()
                }
            } catch (_: Throwable) {
            }
        }
    }

    fun minimizeToMiniPlayer(forcePlay: Boolean = false) {
        if (_uiState.value.activePost != null) {
            val player = exoPlayer
            val shouldPlay = forcePlay || _uiState.value.isPlaying || (player != null && (player.isPlaying || player.playWhenReady))
            if (shouldPlay && player != null) {
                try {
                    val dur = player.duration
                    if (player.playbackState == Player.STATE_ENDED ||
                        (dur > 0L && player.currentPosition >= dur - 150L)
                    ) {
                        player.seekTo(0L)
                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                    } else if (player.playbackState == Player.STATE_IDLE) {
                        player.prepare()
                    }
                    player.playWhenReady = true
                    player.play()
                } catch (_: Throwable) {
                }
            }
            _uiState.value = _uiState.value.copy(
                isInWatchMode = false,
                isInlineFeedPlayback = false,
                isMiniPlayerActive = true,
                isPlaying = shouldPlay
            )
        } else {
            _uiState.value = _uiState.value.copy(
                isInWatchMode = false,
                isInlineFeedPlayback = false
            )
        }
    }

    fun closeMiniPlayer() {
        try {
            activeCompanionVoicePlayer?.release()
        } catch (_: Exception) {}
        activeCompanionVoicePlayer = null
        try {
            exoPlayer?.playWhenReady = false
            exoPlayer?.pause()
        } catch (_: Throwable) {
        }
        _uiState.value = _uiState.value.copy(
            isMiniPlayerActive = false,
            isInWatchMode = false,
            isInlineFeedPlayback = false,
            activePost = null,
            isPlaying = false
        )
    }

    fun updateActivePost(updater: (Post) -> Post) {
        val current = _uiState.value.activePost ?: return
        _uiState.value = _uiState.value.copy(activePost = updater(current))
    }

    override fun onCleared() {
        super.onCleared()
        try { activeCompanionVoicePlayer?.release() } catch (_: Exception) {}
        activeCompanionVoicePlayer = null
        activePlayerView = null
        runCatching {
            exoPlayer?.removeListener(playerListener)
            exoPlayer?.release()
        }
    }

    companion object {
        const val LOCAL_SAMPLE_VIDEO_1 = "file:///android_asset/videos/sample_video_1.mp4"
        const val LOCAL_SAMPLE_VIDEO_2 = "file:///android_asset/videos/sample_video_2.mp4"
        const val LOCAL_SAMPLE_VIDEO_3 = "file:///android_asset/videos/sample_video_3.mp4"
        const val LOCAL_SAMPLE_AUDIO_1 = "file:///android_asset/videos/sample_audio_1.m4a"

        /**
         * Maps remote demo URLs that return HTTP 403 Forbidden (such as commondatastorage.googleapis.com
         * and soundhelix.com) to bundled local media assets while preserving real user local URIs
         * (file://, content://, android.resource://) and valid external URLs.
         */
        fun resolvePlayableMediaUrl(rawUrl: String, isAudio: Boolean = false): String {
            val cleanUrl = rawUrl.substringBefore("#").trim()
            if (cleanUrl.isBlank()) {
                return if (isAudio) LOCAL_SAMPLE_AUDIO_1 else LOCAL_SAMPLE_VIDEO_1
            }
            if (cleanUrl.startsWith("content://") ||
                cleanUrl.startsWith("file://") ||
                cleanUrl.startsWith("asset://") ||
                cleanUrl.startsWith("android.resource://")
            ) {
                return cleanUrl
            }
            val lower = cleanUrl.lowercase()
            if (lower.contains("soundhelix.com") || (isAudio && lower.endsWith(".mp3"))) {
                return LOCAL_SAMPLE_AUDIO_1
            }
            if (lower.contains("commondatastorage.googleapis.com") ||
                lower.contains("gtv-videos-bucket") ||
                lower.contains("unsplash.com")
            ) {
                return when {
                    lower.contains("elephantsdream") -> LOCAL_SAMPLE_VIDEO_2
                    lower.contains("forbigger") || lower.contains("bullrun") -> LOCAL_SAMPLE_VIDEO_3
                    else -> LOCAL_SAMPLE_VIDEO_1
                }
            }
            return cleanUrl
        }
    }
}
