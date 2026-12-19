package com.zoutiw.plaspam.playback

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    @Volatile
    private var _exoPlayer: ExoPlayer? = null

    val exoPlayer: ExoPlayer?
        get() = _exoPlayer

    private val companionVoiceController = PlaybackCompanionVoiceController(application)

    val hasRenderedHardwareFrame: Boolean
        get() = companionVoiceController.hasRenderedHardwareFrame

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private var activePlayerView: PlayerView? = null
    private var rememberedMuteState: Boolean = true

    private val playerListener = PlaybackMediaHelpers.createPlayerListener(
        playerProvider = { _exoPlayer },
        isRecordedBundle = { companionVoiceController.isActivePostRecordedBundle },
        hasRenderedFrame = { companionVoiceController.hasRenderedHardwareFrame },
        onFirstFrameRendered = { companionVoiceController.hasRenderedHardwareFrame = true },
        currentState = { _uiState.value },
        onUpdateState = { _uiState.value = it }
    )

    init {
        viewModelScope.launch {
            _uiState
                .map { it.isPlaying }
                .distinctUntilChanged()
                .collectLatest { playing ->
                    if (!playing) return@collectLatest
                    while (true) {
                        runCatching {
                            val player = _exoPlayer
                            if (player != null && player.isPlaying) {
                                val pos = player.currentPosition.coerceAtLeast(0L)
                                val dur = player.duration
                                _uiState.value = _uiState.value.copy(
                                    currentPositionMs = pos,
                                    durationMs = if (dur > 0L) dur else _uiState.value.durationMs
                                )
                            } else if (companionVoiceController.isActivePostRecordedBundle && _uiState.value.isPlaying) {
                                val dur = _uiState.value.durationMs.coerceAtLeast(1000L)
                                val nextPos = _uiState.value.currentPositionMs + 200L
                                if (nextPos >= dur) {
                                    if (_uiState.value.isInlineFeedPlayback) {
                                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                                        companionVoiceController.restartIfUnmuted(_uiState.value.isMuted)
                                    } else {
                                        _uiState.value = _uiState.value.copy(isPlaying = false, currentPositionMs = dur)
                                        companionVoiceController.pause()
                                    }
                                } else {
                                    _uiState.value = _uiState.value.copy(currentPositionMs = nextPos)
                                }
                            }
                        }
                        delay(200L)
                    }
                }
        }
    }

    @Synchronized
    private fun ensurePlayer(): ExoPlayer? {
        _exoPlayer?.let { return it }
        return try {
            RecordedVideoBundleHelper
                .createZeroLatencyExoPlayer(getApplication<Application>().applicationContext)
                .apply {
                    volume = if (rememberedMuteState) 0f else 1f
                    addListener(playerListener)
                }
                .also { _exoPlayer = it }
        } catch (t: Throwable) {
            Log.e("PlaybackViewModel", "Failed to initialize ExoPlayer", t)
            null
        }
    }

    @androidx.annotation.OptIn(UnstableApi::class)
    fun attachPlayerView(playerView: PlayerView) {
        val player = ensurePlayer() ?: return
        runCatching {
            val prev = activePlayerView
            if (prev !== playerView) {
                if (prev != null && !prev.isAttachedToWindow) {
                    prev.player = null
                    playerView.player = player
                } else {
                    PlayerView.switchTargetView(player, prev, playerView)
                }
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
        }
    }

    fun detachPlayerView(playerView: PlayerView) {
        runCatching {
            if (activePlayerView === playerView) {
                playerView.player = null
                activePlayerView = null
            }
        }
    }

    fun onAppBackgrounded() {
        companionVoiceController.pause()
        runCatching {
            _exoPlayer?.playWhenReady = false
            _exoPlayer?.pause()
            activePlayerView?.player = null
            activePlayerView = null
        }
        if (_uiState.value.isPlaying) {
            _uiState.value = _uiState.value.copy(isPlaying = false, isBuffering = false)
        }
    }

    fun onAppForegrounded() {
        val player = _exoPlayer ?: return
        if (_uiState.value.activePost != null && _uiState.value.isPlaying && player.playbackState == Player.STATE_IDLE) {
            runCatching { player.prepare() }
        }
    }

    fun playFeedInline(post: Post) {
        if (_uiState.value.isInWatchMode || _uiState.value.isMiniPlayerActive) return
        val player = ensurePlayer()
        if (_uiState.value.activePost?.id == post.id) {
            runCatching {
                player?.let { p ->
                    p.repeatMode = Player.REPEAT_MODE_ONE
                    p.volume = if (rememberedMuteState) 0f else 1f
                    if (!p.isPlaying) {
                        if (p.playbackState == Player.STATE_ENDED ||
                            (p.duration > 0L && p.currentPosition >= p.duration - 150L)
                        ) {
                            p.seekTo(0L)
                            _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                        } else if (p.playbackState == Player.STATE_IDLE) {
                            p.prepare()
                        }
                        p.playWhenReady = true
                        p.play()
                    }
                }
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

        companionVoiceController.prepareForPost(post, rememberedMuteState)
        val resolvedDur = PlaybackMediaHelpers.resolvePostDurationMs(getApplication(), post)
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
        runCatching {
            player?.let { p ->
                p.repeatMode = Player.REPEAT_MODE_ONE
                p.volume = if (rememberedMuteState) 0f else 1f
                p.setMediaItem(PlaybackMediaHelpers.buildMediaItemForPost(post))
                p.prepare()
                p.playWhenReady = true
                p.play()
            }
        }
    }

    fun stopFeedInlinePlayback() {
        if (_uiState.value.isInlineFeedPlayback && !_uiState.value.isInWatchMode && !_uiState.value.isMiniPlayerActive) {
            companionVoiceController.pause()
            runCatching {
                _exoPlayer?.playWhenReady = false
                _exoPlayer?.pause()
            }
            _uiState.value = _uiState.value.copy(isInlineFeedPlayback = false, isPlaying = false)
        }
    }

    fun playPost(post: Post, startInWatchMode: Boolean = true) {
        val player = ensurePlayer()
        val effectiveMute = if (startInWatchMode) false else rememberedMuteState
        if (startInWatchMode) rememberedMuteState = false
        if (_uiState.value.activePost?.id == post.id) {
            runCatching {
                player?.let { p ->
                    p.repeatMode = Player.REPEAT_MODE_OFF
                    p.volume = if (effectiveMute) 0f else 1f
                    if (!p.isPlaying) {
                        if (p.playbackState == Player.STATE_ENDED ||
                            (p.duration > 0L && p.currentPosition >= p.duration - 150L)
                        ) {
                            p.seekTo(0L)
                            _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                        } else if (p.playbackState == Player.STATE_IDLE) {
                            p.prepare()
                        }
                        p.playWhenReady = true
                        p.play()
                    }
                }
            }
            if (!effectiveMute) {
                companionVoiceController.startFrom(_uiState.value.currentPositionMs)
            } else {
                companionVoiceController.seekTo(_uiState.value.currentPositionMs)
                companionVoiceController.pause()
            }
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

        companionVoiceController.prepareForPost(post, effectiveMute)
        val resolvedDur = PlaybackMediaHelpers.resolvePostDurationMs(getApplication(), post)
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
        runCatching {
            player?.let { p ->
                p.repeatMode = Player.REPEAT_MODE_OFF
                p.volume = if (effectiveMute) 0f else 1f
                p.setMediaItem(PlaybackMediaHelpers.buildMediaItemForPost(post))
                p.prepare()
                p.playWhenReady = true
                p.play()
            }
            if (!effectiveMute) companionVoiceController.startFrom()
        }
    }

    fun togglePlayPause() {
        runCatching {
            val player = _exoPlayer
            val isCurrentlyPlaying = if (companionVoiceController.isActivePostRecordedBundle || player == null) {
                _uiState.value.isPlaying
            } else {
                player.isPlaying || (player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)
            }
            if (isCurrentlyPlaying) {
                player?.playWhenReady = false
                player?.pause()
                companionVoiceController.pause()
                _uiState.value = _uiState.value.copy(isPlaying = false, isBuffering = false)
            } else {
                val p = ensurePlayer()
                if (p != null) {
                    val dur = if (p.duration > 0L) p.duration else _uiState.value.durationMs
                    val isAtEnd = p.playbackState == Player.STATE_ENDED ||
                        (dur > 0L && _uiState.value.currentPositionMs >= dur - 150L)
                    if (isAtEnd) {
                        p.seekTo(0L)
                        companionVoiceController.seekTo(0L)
                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                    } else if (p.playbackState == Player.STATE_IDLE) {
                        p.prepare()
                    }
                    p.playWhenReady = true
                    p.play()
                }
                if (!_uiState.value.isMuted) companionVoiceController.startFrom()
                _uiState.value = _uiState.value.copy(isPlaying = true)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        runCatching {
            _exoPlayer?.seekTo(positionMs)
            companionVoiceController.seekTo(positionMs)
            _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        rememberedMuteState = newMuted
        runCatching { _exoPlayer?.volume = if (newMuted) 0f else 1f }
        companionVoiceController.syncMute(newMuted, _uiState.value.isPlaying, _uiState.value.currentPositionMs)
        _uiState.value = _uiState.value.copy(isMuted = newMuted)
    }

    fun setMiniPlayerVisible(visible: Boolean) {
        if (_uiState.value.activePost != null) {
            _uiState.value = _uiState.value.copy(isMiniPlayerActive = visible)
        }
    }

    fun setInWatchMode(inWatchMode: Boolean) {
        val hasPost = _uiState.value.activePost != null
        val player = _exoPlayer
        val shouldKeepPlaying = _uiState.value.isPlaying || (player != null && (player.isPlaying || player.playWhenReady))
        var newMuted = _uiState.value.isMuted
        if (inWatchMode && newMuted) {
            newMuted = false
            rememberedMuteState = false
            runCatching { player?.volume = 1f }
            companionVoiceController.startFrom(_uiState.value.currentPositionMs)
        }
        _uiState.value = _uiState.value.copy(
            isInWatchMode = inWatchMode,
            isInlineFeedPlayback = false,
            isMiniPlayerActive = !inWatchMode && hasPost,
            isMuted = newMuted
        )
        if (hasPost && shouldKeepPlaying) {
            runCatching {
                if (player != null) {
                    if (player.playbackState == Player.STATE_IDLE) player.prepare()
                    player.playWhenReady = true
                    player.play()
                }
                if (!newMuted) companionVoiceController.startFrom()
            }
        }
    }

    fun minimizeToMiniPlayer(forcePlay: Boolean = false) {
        if (_uiState.value.activePost != null) {
            val player = _exoPlayer
            val shouldPlay = forcePlay || _uiState.value.isPlaying || (player != null && (player.isPlaying || player.playWhenReady))
            if (shouldPlay && player != null) {
                runCatching {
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
                }
            }
            _uiState.value = _uiState.value.copy(
                isInWatchMode = false,
                isInlineFeedPlayback = false,
                isMiniPlayerActive = true,
                isPlaying = shouldPlay
            )
        } else {
            _uiState.value = _uiState.value.copy(isInWatchMode = false, isInlineFeedPlayback = false)
        }
    }

    fun closeMiniPlayer() {
        companionVoiceController.release()
        runCatching {
            _exoPlayer?.playWhenReady = false
            _exoPlayer?.pause()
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
        companionVoiceController.release()
        activePlayerView?.player = null
        activePlayerView = null
        runCatching {
            _exoPlayer?.removeListener(playerListener)
            _exoPlayer?.release()
            _exoPlayer = null
        }
    }

    companion object {
        fun resolvePlayableMediaUrl(rawUrl: String, isAudio: Boolean = false): String {
            return rawUrl.substringBefore("#").trim()
        }
    }
}
