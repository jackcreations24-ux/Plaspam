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
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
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

    var hasRenderedHardwareFrame: Boolean = false
        private set

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private var activePlayerView: PlayerView? = null
    private var rememberedMuteState: Boolean = true
    private var activeCompanionVoicePlayer: LocalWavAudioPlayer? = null
    private var isActivePostRecordedBundle: Boolean = false

    private val playerListener = PlaybackMediaHelpers.createPlayerListener(
        playerProvider = { _exoPlayer },
        isRecordedBundle = { isActivePostRecordedBundle },
        hasRenderedFrame = { hasRenderedHardwareFrame },
        onFirstFrameRendered = { hasRenderedHardwareFrame = true },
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
                            } else if (isActivePostRecordedBundle && _uiState.value.isPlaying) {
                                val dur = _uiState.value.durationMs.coerceAtLeast(1000L)
                                val nextPos = _uiState.value.currentPositionMs + 200L
                                if (nextPos >= dur) {
                                    if (_uiState.value.isInlineFeedPlayback) {
                                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                                        if (!_uiState.value.isMuted) {
                                            runCatching {
                                                activeCompanionVoicePlayer?.seekTo(0)
                                                activeCompanionVoicePlayer?.start()
                                            }
                                        }
                                    } else {
                                        _uiState.value = _uiState.value.copy(isPlaying = false, currentPositionMs = dur)
                                        runCatching { activeCompanionVoicePlayer?.pause() }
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

    private fun prepareCompanionVoiceForPost(post: Post) {
        runCatching { activeCompanionVoicePlayer?.release() }
        activeCompanionVoicePlayer = null
        hasRenderedHardwareFrame = false
        val app = getApplication<Application>()
        isActivePostRecordedBundle = runCatching {
            RecordedVideoBundleHelper.isRecordedCameraVideoUri(app, post.mediaUrl)
        }.getOrDefault(false)
        if (isActivePostRecordedBundle) {
            activeCompanionVoicePlayer = runCatching {
                RecordedVideoBundleHelper.loadRecordedVoicePlayer(app, post.mediaUrl)
            }.getOrNull()
            if (!rememberedMuteState) {
                runCatching {
                    activeCompanionVoicePlayer?.seekTo(0)
                    activeCompanionVoicePlayer?.start()
                }
            }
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
        runCatching { activeCompanionVoicePlayer?.pause() }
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

        prepareCompanionVoiceForPost(post)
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
            runCatching { activeCompanionVoicePlayer?.pause() }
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
            runCatching {
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                if (!effectiveMute) activeCompanionVoicePlayer?.start() else activeCompanionVoicePlayer?.pause()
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

        prepareCompanionVoiceForPost(post)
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
            if (!effectiveMute) {
                activeCompanionVoicePlayer?.start()
            }
        }
    }

    fun togglePlayPause() {
        runCatching {
            val player = _exoPlayer
            val isCurrentlyPlaying = if (isActivePostRecordedBundle || player == null) {
                _uiState.value.isPlaying
            } else {
                player.isPlaying || (player.playWhenReady && player.playbackState == Player.STATE_BUFFERING)
            }
            if (isCurrentlyPlaying) {
                player?.playWhenReady = false
                player?.pause()
                runCatching { activeCompanionVoicePlayer?.pause() }
                _uiState.value = _uiState.value.copy(isPlaying = false, isBuffering = false)
            } else {
                val p = ensurePlayer()
                if (p != null) {
                    val dur = if (p.duration > 0L) p.duration else _uiState.value.durationMs
                    val isAtEnd = p.playbackState == Player.STATE_ENDED ||
                        (dur > 0L && _uiState.value.currentPositionMs >= dur - 150L)
                    if (isAtEnd) {
                        p.seekTo(0L)
                        runCatching { activeCompanionVoicePlayer?.seekTo(0) }
                        _uiState.value = _uiState.value.copy(currentPositionMs = 0L)
                    } else if (p.playbackState == Player.STATE_IDLE) {
                        p.prepare()
                    }
                    p.playWhenReady = true
                    p.play()
                }
                if (!_uiState.value.isMuted) {
                    runCatching { activeCompanionVoicePlayer?.start() }
                }
                _uiState.value = _uiState.value.copy(isPlaying = true)
            }
        }
    }

    fun seekTo(positionMs: Long) {
        runCatching {
            _exoPlayer?.seekTo(positionMs)
            activeCompanionVoicePlayer?.seekTo(positionMs.toInt())
            _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
        }
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        rememberedMuteState = newMuted
        runCatching {
            _exoPlayer?.volume = if (newMuted) 0f else 1f
            if (newMuted) {
                activeCompanionVoicePlayer?.pause()
            } else if (_uiState.value.isPlaying) {
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                activeCompanionVoicePlayer?.start()
            }
        }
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
            runCatching {
                player?.volume = 1f
                activeCompanionVoicePlayer?.seekTo(_uiState.value.currentPositionMs.toInt())
                activeCompanionVoicePlayer?.start()
            }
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
                if (!newMuted) activeCompanionVoicePlayer?.start()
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
        runCatching { activeCompanionVoicePlayer?.release() }
        activeCompanionVoicePlayer = null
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
        runCatching { activeCompanionVoicePlayer?.release() }
        activeCompanionVoicePlayer = null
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
