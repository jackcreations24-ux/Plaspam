package com.zoutiw.plaspam.playback

import android.app.Application
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper

internal class PlaybackCompanionVoiceController(
    private val application: Application
) {
    private var activeCompanionVoicePlayer: LocalWavAudioPlayer? = null
    var isActivePostRecordedBundle: Boolean = false
        private set
    var hasRenderedHardwareFrame: Boolean = false

    fun prepareForPost(post: Post, isMuted: Boolean) {
        release()
        hasRenderedHardwareFrame = false
        isActivePostRecordedBundle = runCatching {
            RecordedVideoBundleHelper.isRecordedCameraVideoUri(application, post.mediaUrl)
        }.getOrDefault(false)
        if (isActivePostRecordedBundle) {
            activeCompanionVoicePlayer = runCatching {
                RecordedVideoBundleHelper.loadRecordedVoicePlayer(application, post.mediaUrl)
            }.getOrNull()
            if (!isMuted) {
                runCatching {
                    activeCompanionVoicePlayer?.seekTo(0)
                    activeCompanionVoicePlayer?.start()
                }
            }
        }
    }

    fun startFrom(positionMs: Long? = null) {
        runCatching {
            if (positionMs != null) {
                activeCompanionVoicePlayer?.seekTo(positionMs.toInt())
            }
            activeCompanionVoicePlayer?.start()
        }
    }

    fun restartIfUnmuted(isMuted: Boolean) {
        if (!isMuted) {
            runCatching {
                activeCompanionVoicePlayer?.seekTo(0)
                activeCompanionVoicePlayer?.start()
            }
        }
    }

    fun seekTo(positionMs: Long) {
        runCatching { activeCompanionVoicePlayer?.seekTo(positionMs.toInt()) }
    }

    fun pause() {
        runCatching { activeCompanionVoicePlayer?.pause() }
    }

    fun syncMute(isMuted: Boolean, isPlaying: Boolean, currentPositionMs: Long) {
        runCatching {
            if (isMuted) {
                activeCompanionVoicePlayer?.pause()
            } else if (isPlaying) {
                activeCompanionVoicePlayer?.seekTo(currentPositionMs.toInt())
                activeCompanionVoicePlayer?.start()
            }
        }
    }

    fun release() {
        runCatching { activeCompanionVoicePlayer?.release() }
        activeCompanionVoicePlayer = null
    }
}
