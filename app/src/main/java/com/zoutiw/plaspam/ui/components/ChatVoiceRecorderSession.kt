package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioRecord
import android.net.Uri
import android.os.Process
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import com.zoutiw.plaspam.data.local.VoiceDraftData
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileInputStream
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun rememberChatVoiceRecorderSession(): ChatVoiceRecorderSession {
    val context = LocalContext.current
    val session = remember { ChatVoiceRecorderSession(context.applicationContext) }
    DisposableEffect(session) {
        onDispose {
            session.releaseAll()
        }
    }
    return session
}

class ChatVoiceRecorderSession(private val context: Context) {
    var phase by mutableStateOf(VoiceRecorderPhase.IDLE)
        private set

    val isActive: Boolean
        get() = phase != VoiceRecorderPhase.IDLE

    var elapsedMillis by mutableLongStateOf(0L)
        private set

    var isViewOnce by mutableStateOf(false)
    var selectedEffect by mutableStateOf("NORMAL")
    var dragOffsetX by mutableFloatStateOf(0f)
    var dragOffsetY by mutableFloatStateOf(0f)

    var isPreviewPlaying by mutableStateOf(false)
        private set
    var previewProgress by mutableFloatStateOf(0f)
        private set

    val waveformAmplitudes = mutableStateListOf<Float>()

    private var audioRecord: AudioRecord? = null
    private var effectsBundle = HardwareAudioEffectsBundle()
    private val vocalNoiseFilter = StudioVocalNoiseFilter(VOICE_SAMPLE_RATE)
    private var captureThread: Thread? = null
    @Volatile
    private var isCaptureThreadActive: Boolean = false
    @Volatile
    private var latestMicRmsAmplitude: Float = 0f
    @Volatile
    var hasCapturedRealMicSamples: Boolean = false
        private set

    private val pcmLock = Any()
    private val pcmAccumulator = ByteArrayOutputStream()
    private var outputFile: File? = null
    private var previewPlayer: LocalWavAudioPlayer? = null

    @SuppressLint("MissingPermission")
    fun startRecording(initialLocked: Boolean = false) {
        stopPreviewPlayback()
        cleanupRecorderOnly()
        synchronized(pcmLock) { pcmAccumulator.reset() }
        hasCapturedRealMicSamples = false
        latestMicRmsAmplitude = 0f
        vocalNoiseFilter.reset()

        waveformAmplitudes.clear()
        repeat(34) { idx -> waveformAmplitudes.add(0.18f + (idx % 3) * 0.06f) }
        elapsedMillis = 0L
        dragOffsetX = 0f
        dragOffsetY = 0f
        previewProgress = 0f
        phase = if (initialLocked) VoiceRecorderPhase.LOCKED_RECORDING else VoiceRecorderPhase.HOLD_RECORDING
        outputFile = File(context.cacheDir, "plaspam_voice_${System.currentTimeMillis()}.wav")

        startHardwareMicCaptureIfPermitted()
    }

    @SuppressLint("MissingPermission")
    fun startHardwareMicCaptureIfPermitted() {
        if (!RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)) return
        if (audioRecord != null && isCaptureThreadActive) return
        try {
            val recorder = openInitializedVoiceAudioRecord() ?: return
            effectsBundle = attachHardwareVoiceEffects(recorder.audioSessionId)
            recorder.startRecording()
            if (recorder.recordingState != AudioRecord.RECORDSTATE_RECORDING) {
                recorder.release()
                effectsBundle.releaseAll()
                effectsBundle = HardwareAudioEffectsBundle()
                return
            }

            audioRecord = recorder
            isCaptureThreadActive = true
            captureThread = Thread({
                try { Process.setThreadPriority(Process.THREAD_PRIORITY_URGENT_AUDIO) } catch (_: Exception) {}
                val readShorts = ShortArray(800)
                val chunkBytes = ByteArray(readShorts.size * 2)

                while (isCaptureThreadActive) {
                    val activeRec = audioRecord ?: break
                    val readCount = try {
                        activeRec.read(readShorts, 0, readShorts.size)
                    } catch (_: Exception) {
                        -1
                    }

                    if (readCount > 0) {
                        val rmsAmp = vocalNoiseFilter.process(readShorts, readCount, chunkBytes)
                        synchronized(pcmLock) { pcmAccumulator.write(chunkBytes, 0, readCount * 2) }
                        hasCapturedRealMicSamples = true
                        latestMicRmsAmplitude = rmsAmp
                    } else {
                        try { Thread.sleep(15L) } catch (_: InterruptedException) { break }
                    }
                }
            }, "PlaspamVoiceCaptureThread").apply {
                isDaemon = true
                start()
            }
        } catch (_: SecurityException) {
            cleanupRecorderOnly()
        } catch (_: Exception) {
            cleanupRecorderOnly()
        }
    }

    fun lockRecordingHandsFree() {
        if (phase == VoiceRecorderPhase.HOLD_RECORDING) {
            dragOffsetX = 0f
            dragOffsetY = 0f
            phase = VoiceRecorderPhase.LOCKED_RECORDING
        }
    }

    fun pauseRecording() {
        if (phase == VoiceRecorderPhase.LOCKED_RECORDING || phase == VoiceRecorderPhase.HOLD_RECORDING) {
            stopPreviewPlayback()
            stopCaptureThreadAndPauseHardware()
            dragOffsetX = 0f
            dragOffsetY = 0f
            ensurePlayablePreviewFileReady()
            phase = VoiceRecorderPhase.LOCKED_PAUSED
        }
    }

    fun resumeRecording() {
        if (phase == VoiceRecorderPhase.LOCKED_PAUSED) {
            stopPreviewPlayback()
            phase = VoiceRecorderPhase.LOCKED_RECORDING
            startHardwareMicCaptureIfPermitted()
        }
    }

    fun togglePauseOrResume() {
        when (phase) {
            VoiceRecorderPhase.LOCKED_RECORDING, VoiceRecorderPhase.HOLD_RECORDING -> pauseRecording()
            VoiceRecorderPhase.LOCKED_PAUSED -> resumeRecording()
            else -> {}
        }
    }

    fun tickRecordingStep(deltaMillis: Long, tickIndex: Int) {
        if (phase != VoiceRecorderPhase.HOLD_RECORDING && phase != VoiceRecorderPhase.LOCKED_RECORDING) return
        elapsedMillis += deltaMillis

        if (!isCaptureThreadActive && !hasCapturedRealMicSamples) {
            val samplesPerTick = ((VOICE_SAMPLE_RATE * deltaMillis) / 1000L).toInt().coerceIn(160, 3200)
            val silenceBytes = ByteArray(samplesPerTick * 2)
            synchronized(pcmLock) { pcmAccumulator.write(silenceBytes) }
        }

        val micAmp = latestMicRmsAmplitude
        val animatedAmp = if (hasCapturedRealMicSamples) {
            micAmp.coerceIn(0.12f, 1f)
        } else {
            val wave1 = abs(sin(tickIndex * 0.48)).toFloat()
            val wave2 = abs(sin(tickIndex * 0.19 + 1.2)).toFloat()
            (0.18f + 0.52f * wave1 * wave2).coerceIn(0.15f, 0.96f)
        }

        if (waveformAmplitudes.size >= 40) waveformAmplitudes.removeAt(0)
        waveformAmplitudes.add(animatedAmp)
    }

    fun togglePreviewPlayback() {
        if (isPreviewPlaying) {
            previewPlayer?.pause()
            isPreviewPlaying = false
            return
        }
        if (phase == VoiceRecorderPhase.LOCKED_RECORDING || phase == VoiceRecorderPhase.HOLD_RECORDING) {
            pauseRecording()
        }

        val fileToPlay = ensurePlayablePreviewFileReady()
        val existing = previewPlayer
        if (existing != null) {
            if (previewProgress >= 0.98f) {
                existing.seekTo(0)
                previewProgress = 0f
            }
            existing.start()
            isPreviewPlaying = true
        } else {
            val player = LocalWavAudioPlayer.fromFile(fileToPlay)
            if (previewProgress > 0f && previewProgress < 0.98f) {
                player.seekTo((player.durationMs * previewProgress).roundToInt())
            }
            player.start()
            previewPlayer = player
            isPreviewPlaying = true
        }
    }

    fun seekPreviewTo(fraction: Float) {
        val clamped = fraction.coerceIn(0f, 1f)
        previewProgress = clamped
        val player = previewPlayer
        if (player != null) {
            val targetMs = (player.durationMs.coerceAtLeast(1) * clamped).roundToInt()
            player.seekTo(targetMs)
        }
    }

    fun updatePreviewProgressTick(
        deltaMillis: Long = 50L,
        targetTotalDurationMs: Long = elapsedMillis
    ) {
        if (!isPreviewPlaying) return
        val player = previewPlayer
        if (player != null && player.isPlaying) {
            val dur = player.durationMs.coerceAtLeast(1)
            val pos = player.currentPositionMs.coerceAtLeast(0)
            previewProgress = (pos.toFloat() / dur.toFloat()).coerceIn(0f, 1f)
            if (!player.isPlaying && pos >= dur - 40) {
                isPreviewPlaying = false
                previewProgress = 0f
            }
            return
        }
        val totalMs = targetTotalDurationMs.coerceAtLeast(1000L).toFloat()
        val next = previewProgress + (deltaMillis.toFloat() / totalMs)
        if (next >= 1f) {
            isPreviewPlaying = false
            previewProgress = 0f
        } else {
            previewProgress = next
        }
    }

    fun cancelRecording() {
        stopPreviewPlayback()
        cleanupRecorderOnly()
        synchronized(pcmLock) { pcmAccumulator.reset() }
        try { outputFile?.delete() } catch (_: Exception) {}
        outputFile = null
        elapsedMillis = 0L
        dragOffsetX = 0f
        dragOffsetY = 0f
        isViewOnce = false
        phase = VoiceRecorderPhase.IDLE
    }

    fun finishAndBuildResult(): RecordedVoiceNoteResult {
        stopPreviewPlayback()
        val finalFile = finalizeRecordingFile()
        val totalSeconds = ((elapsedMillis / 1000L).toInt()).coerceAtLeast(1)
        val formatted = String.format("%d:%02d", totalSeconds / 60, totalSeconds % 60)
        val uriString = Uri.fromFile(finalFile).toString()

        val result = RecordedVoiceNoteResult(
            audioUriString = uriString,
            durationSeconds = totalSeconds,
            formattedDuration = formatted,
            isViewOnce = isViewOnce,
            waveformSamples = waveformAmplitudes.toList()
        )

        synchronized(pcmLock) { pcmAccumulator.reset() }
        outputFile = null
        elapsedMillis = 0L
        dragOffsetX = 0f
        dragOffsetY = 0f
        isViewOnce = false
        phase = VoiceRecorderPhase.IDLE
        return result
    }

    fun releaseAll() {
        stopPreviewPlayback()
        cleanupRecorderOnly()
        synchronized(pcmLock) { pcmAccumulator.reset() }
    }

    fun restoreFromDraft(draft: VoiceDraftData): Boolean {
        val file = File(draft.filePath)
        if (!file.exists() || file.length() <= 44L) return false
        stopPreviewPlayback()
        cleanupRecorderOnly()
        synchronized(pcmLock) {
            pcmAccumulator.reset()
            try {
                if (file.length() > 44L) {
                    val all = FileInputStream(file).use { it.readBytes() }
                    if (all.size > 44) pcmAccumulator.write(all, 44, all.size - 44)
                }
            } catch (_: Exception) {}
        }
        outputFile = file
        elapsedMillis = draft.durationMs
        isViewOnce = draft.isViewOnce
        selectedEffect = draft.effect.ifBlank { "NORMAL" }
        waveformAmplitudes.clear()
        if (draft.waveform.isNotEmpty()) {
            waveformAmplitudes.addAll(draft.waveform)
        } else {
            repeat(34) { idx -> waveformAmplitudes.add(0.22f + (idx % 4) * 0.08f) }
        }
        dragOffsetX = 0f
        dragOffsetY = 0f
        previewProgress = 0f
        phase = VoiceRecorderPhase.LOCKED_PAUSED
        return true
    }

    fun buildVoiceDraftData(): VoiceDraftData? {
        if (phase != VoiceRecorderPhase.LOCKED_PAUSED &&
            phase != VoiceRecorderPhase.LOCKED_RECORDING &&
            phase != VoiceRecorderPhase.HOLD_RECORDING
        ) return null
        val file = try {
            ensurePlayablePreviewFileReady()
        } catch (_: Exception) {
            outputFile
        } ?: return null

        if (!file.exists() || file.length() <= 44L) return null
        return VoiceDraftData(
            filePath = file.absolutePath,
            durationMs = elapsedMillis.coerceAtLeast(600L),
            isViewOnce = isViewOnce,
            effect = selectedEffect,
            waveform = waveformAmplitudes.toList(),
            timestamp = System.currentTimeMillis()
        )
    }

    fun stopPreviewPlayback() {
        isPreviewPlaying = false
        previewPlayer?.release()
        previewPlayer = null
    }

    private fun stopCaptureThreadAndPauseHardware() {
        isCaptureThreadActive = false
        val thread = captureThread
        captureThread = null
        if (thread != null && thread.isAlive) {
            try { thread.join(250L) } catch (_: Exception) {}
        }
        try { audioRecord?.stop() } catch (_: Exception) {}
        try { audioRecord?.release() } catch (_: Exception) {}
        audioRecord = null
        effectsBundle.releaseAll()
        effectsBundle = HardwareAudioEffectsBundle()
    }

    private fun cleanupRecorderOnly() {
        stopCaptureThreadAndPauseHardware()
    }

    fun ensurePlayablePreviewFileReady(): File {
        val target = outputFile ?: File(context.cacheDir, "plaspam_voice_${System.currentTimeMillis()}.wav").also {
            outputFile = it
        }
        val recordedBytes = synchronized(pcmLock) { pcmAccumulator.toByteArray() }
        val pcmToWrite = if (recordedBytes.size >= 1200) {
            recordedBytes
        } else {
            val fallbackSec = ((elapsedMillis / 1000L).toInt()).coerceIn(1, 30)
            buildSynthesizedPcmBytes(fallbackSec)
        }
        writeWavFileFromPcm(target, pcmToWrite, VOICE_SAMPLE_RATE)
        return target
    }

    private fun finalizeRecordingFile(): File {
        cleanupRecorderOnly()
        return ensurePlayablePreviewFileReady()
    }
}
