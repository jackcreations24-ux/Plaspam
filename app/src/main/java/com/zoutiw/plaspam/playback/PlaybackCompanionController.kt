package com.zoutiw.plaspam.playback

import android.app.Application
import com.zoutiw.plaspam.data.model.Post
import com.zoutiw.plaspam.data.model.PostType
import com.zoutiw.plaspam.ui.components.LocalWavAudioPlayer
import com.zoutiw.plaspam.ui.components.RecordedVideoBundleHelper

internal class PlaybackCompanionController(private val app: Application) {
    private var voicePlayer: LocalWavAudioPlayer? = null
    var isActivePostRecordedBundle: Boolean = false
        private set

    fun resolvePostDurationMs(post: Post): Long {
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

    fun prepareForPost(post: Post, isMuted: Boolean) {
        release()
        isActivePostRecordedBundle = runCatching {
            RecordedVideoBundleHelper.isRecordedCameraVideoUri(app, post.mediaUrl)
        }.getOrDefault(false)
        if (isActivePostRecordedBundle) {
            voicePlayer = runCatching {
                RecordedVideoBundleHelper.loadRecordedVoicePlayer(app, post.mediaUrl)
            }.getOrNull()
            if (!isMuted) {
                runCatching {
                    voicePlayer?.seekTo(0)
                    voicePlayer?.start()
                }
            }
        }
    }

    fun start() { runCatching { voicePlayer?.start() } }
    fun pause() { runCatching { voicePlayer?.pause() } }
    fun seekTo(ms: Long) { runCatching { voicePlayer?.seekTo(ms.toInt()) } }
    fun seekAndStart(ms: Long) {
        runCatching {
            voicePlayer?.seekTo(ms.toInt())
            voicePlayer?.start()
        }
    }

    fun release() {
        runCatching { voicePlayer?.release() }
        voicePlayer = null
    }
}
