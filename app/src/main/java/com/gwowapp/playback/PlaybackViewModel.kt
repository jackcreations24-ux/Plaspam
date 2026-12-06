package com.gwowapp.playback

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.exoplayer.ExoPlayer
import com.gwowapp.data.model.Post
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
    val isMuted: Boolean = false,
    val isMiniPlayerActive: Boolean = false,
    val isInWatchMode: Boolean = false
)

class PlaybackViewModel(application: Application) : AndroidViewModel(application) {

    // Single source of truth ExoPlayer instance
    val exoPlayer: ExoPlayer = ExoPlayer.Builder(application.applicationContext).build()

    private val _uiState = MutableStateFlow(PlaybackUiState())
    val uiState: StateFlow<PlaybackUiState> = _uiState.asStateFlow()

    private val playerListener = object : Player.Listener {
        override fun onIsPlayingChanged(isPlaying: Boolean) {
            _uiState.value = _uiState.value.copy(isPlaying = isPlaying)
        }

        override fun onPlaybackStateChanged(playbackState: Int) {
            val isBuffering = playbackState == Player.STATE_BUFFERING
            val duration = exoPlayer.duration.coerceAtLeast(0L)
            _uiState.value = _uiState.value.copy(
                isBuffering = isBuffering,
                durationMs = duration
            )
        }

        override fun onPlayerError(error: androidx.media3.common.PlaybackException) {
            super.onPlayerError(error)
            try {
                val fallbackUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
                val mediaItem = MediaItem.fromUri(fallbackUrl)
                exoPlayer.setMediaItem(mediaItem)
                exoPlayer.prepare()
                exoPlayer.play()
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    init {
        exoPlayer.addListener(playerListener)
        // Position updater loop
        viewModelScope.launch {
            while (true) {
                if (exoPlayer.isPlaying) {
                    val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
                    val dur = exoPlayer.duration.coerceAtLeast(0L)
                    _uiState.value = _uiState.value.copy(
                        currentPositionMs = pos,
                        durationMs = dur
                    )
                }
                delay(400)
            }
        }
    }

    fun playPost(post: Post, startInWatchMode: Boolean = true) {
        if (_uiState.value.activePost?.id == post.id) {
            // Already active, just ensure playing & set watch mode
            if (!exoPlayer.isPlaying) {
                exoPlayer.play()
            }
            _uiState.value = _uiState.value.copy(
                isInWatchMode = startInWatchMode,
                isMiniPlayerActive = false
            )
            return
        }

        // New media item
        _uiState.value = _uiState.value.copy(
            activePost = post,
            isPlaying = true,
            isMiniPlayerActive = false,
            isInWatchMode = startInWatchMode,
            currentPositionMs = 0L
        )

        try {
            val rawUrl = post.mediaUrl
            val url = if (rawUrl.isBlank() || rawUrl.contains("soundhelix") || rawUrl.contains("unsplash") || !rawUrl.startsWith("http")) {
                "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            } else {
                rawUrl
            }
            val mediaItem = MediaItem.fromUri(url)
            exoPlayer.setMediaItem(mediaItem)
            exoPlayer.prepare()
            exoPlayer.play()
        } catch (e: Exception) {
            // Fallback for demo media
            e.printStackTrace()
        }
    }

    fun togglePlayPause() {
        if (exoPlayer.isPlaying) {
            exoPlayer.pause()
            _uiState.value = _uiState.value.copy(isPlaying = false)
        } else {
            exoPlayer.play()
            _uiState.value = _uiState.value.copy(isPlaying = true)
        }
    }

    fun seekTo(positionMs: Long) {
        exoPlayer.seekTo(positionMs)
        _uiState.value = _uiState.value.copy(currentPositionMs = positionMs)
    }

    fun toggleMute() {
        val newMuted = !_uiState.value.isMuted
        exoPlayer.volume = if (newMuted) 0f else 1f
        _uiState.value = _uiState.value.copy(isMuted = newMuted)
    }

    fun setMiniPlayerVisible(visible: Boolean) {
        // Only show miniplayer if there is an active post and video is playing/paused
        if (_uiState.value.activePost != null) {
            _uiState.value = _uiState.value.copy(isMiniPlayerActive = visible)
        }
    }

    fun setInWatchMode(inWatchMode: Boolean) {
        _uiState.value = _uiState.value.copy(
            isInWatchMode = inWatchMode,
            // If leaving Watch Mode, keep miniplayer active if there is an active post
            isMiniPlayerActive = if (!inWatchMode && _uiState.value.activePost != null) true else _uiState.value.isMiniPlayerActive
        )
    }

    fun minimizeToMiniPlayer() {
        if (_uiState.value.activePost != null) {
            _uiState.value = _uiState.value.copy(
                isInWatchMode = false,
                isMiniPlayerActive = true
            )
        } else {
            _uiState.value = _uiState.value.copy(
                isInWatchMode = false
            )
        }
    }

    fun closeMiniPlayer() {
        exoPlayer.pause()
        _uiState.value = _uiState.value.copy(
            isMiniPlayerActive = false,
            isInWatchMode = false,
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
        exoPlayer.removeListener(playerListener)
        exoPlayer.release()
    }
}
