package com.zoutiw.plaspam.playback

import com.zoutiw.plaspam.data.model.Post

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
