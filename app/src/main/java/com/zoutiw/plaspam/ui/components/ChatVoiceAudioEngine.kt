package com.zoutiw.plaspam.ui.components

import android.annotation.SuppressLint
import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.AudioTrack
import android.media.MediaRecorder
import android.media.audiofx.AcousticEchoCanceler
import android.media.audiofx.AutomaticGainControl
import android.media.audiofx.NoiseSuppressor
import android.net.Uri
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.abs

const val VOICE_SAMPLE_RATE = 16000

class StudioVocalNoiseFilter(sampleRate: Int = VOICE_SAMPLE_RATE) {
    private val alphaHp: Double
    private var prevX: Double = 0.0
    private var prevY: Double = 0.0

    private var noiseFloorRms: Double = 220.0
    private var currentGain: Double = 0.35
    private val hpBuffer = DoubleArray(1024)

    init {
        val fc = 85.0
        val rc = 1.0 / (2.0 * Math.PI * fc)
        val dt = 1.0 / sampleRate.toDouble()
        alphaHp = rc / (rc + dt)
    }

    fun reset() {
        prevX = 0.0
        prevY = 0.0
        noiseFloorRms = 220.0
        currentGain = 0.35
    }

    fun process(
        inputSamples: ShortArray,
        sampleCount: Int,
        outputBytes: ByteArray
    ): Float {
        if (sampleCount <= 0) return 0f
        val safeCount = sampleCount.coerceAtMost(hpBuffer.size)

        var sumSquaresHp = 0.0
        for (i in 0 until safeCount) {
            val raw = inputSamples[i].toDouble()
            val hp = alphaHp * (prevY + raw - prevX)
            prevX = raw
            prevY = hp
            hpBuffer[i] = hp
            sumSquaresHp += hp * hp
        }

        val chunkRms = Math.sqrt(sumSquaresHp / safeCount)
        if (chunkRms < noiseFloorRms) {
            noiseFloorRms = noiseFloorRms * 0.92 + chunkRms * 0.08
        } else {
            noiseFloorRms = noiseFloorRms * 0.9985 + chunkRms * 0.0015
        }
        val clampedFloor = noiseFloorRms.coerceIn(80.0, 3200.0)
        val snr = chunkRms / clampedFloor

        val targetGain = when {
            snr < 1.75 -> 0.20
            snr > 3.20 -> 1.35
            else -> {
                val t = (snr - 1.75) / (3.20 - 1.75)
                0.20 + t * (1.35 - 0.20)
            }
        }

        val gainStep = (targetGain - currentGain) / safeCount.toDouble()
        var processedSumSquares = 0.0

        for (i in 0 until safeCount) {
            currentGain += gainStep
            val sampleVal = hpBuffer[i] * currentGain
            val limited = when {
                sampleVal > 30000.0 -> 30000.0 + (sampleVal - 30000.0) * 0.25
                sampleVal < -30000.0 -> -30000.0 + (sampleVal + 30000.0) * 0.25
                else -> sampleVal
            }.coerceIn(Short.MIN_VALUE.toDouble() + 64.0, Short.MAX_VALUE.toDouble() - 64.0).toInt()

            processedSumSquares += limited.toDouble() * limited.toDouble()
            outputBytes[i * 2] = (limited and 0xFF).toByte()
            outputBytes[i * 2 + 1] = ((limited shr 8) and 0xFF).toByte()
        }

        val processedRms = Math.sqrt(processedSumSquares / safeCount)
        return (processedRms / 6500.0).toFloat().coerceIn(0f, 1f)
    }
}

enum class VoiceRecorderPhase {
    IDLE,
    HOLD_RECORDING,
    LOCKED_RECORDING,
    LOCKED_PAUSED
}

data class RecordedVoiceNoteResult(
    val audioUriString: String,
    val durationSeconds: Int,
    val formattedDuration: String,
    val isViewOnce: Boolean,
    val waveformSamples: List<Float>
)

internal data class HardwareAudioEffectsBundle(
    val noiseSuppressor: NoiseSuppressor? = null,
    val echoCanceler: AcousticEchoCanceler? = null,
    val gainControl: AutomaticGainControl? = null
) {
    fun releaseAll() {
        try { noiseSuppressor?.release() } catch (_: Exception) {}
        try { echoCanceler?.release() } catch (_: Exception) {}
        try { gainControl?.release() } catch (_: Exception) {}
    }
}

@SuppressLint("MissingPermission")
internal fun openInitializedVoiceAudioRecord(): AudioRecord? {
    val minBuf = AudioRecord.getMinBufferSize(
        VOICE_SAMPLE_RATE,
        AudioFormat.CHANNEL_IN_MONO,
        AudioFormat.ENCODING_PCM_16BIT
    )
    if (minBuf <= 0) return null

    val sources = intArrayOf(
        MediaRecorder.AudioSource.CAMCORDER,
        MediaRecorder.AudioSource.MIC,
        MediaRecorder.AudioSource.VOICE_RECOGNITION,
        MediaRecorder.AudioSource.VOICE_COMMUNICATION
    )
    for (source in sources) {
        try {
            val candidate = AudioRecord(
                source,
                VOICE_SAMPLE_RATE,
                AudioFormat.CHANNEL_IN_MONO,
                AudioFormat.ENCODING_PCM_16BIT,
                (minBuf * 4).coerceAtLeast(8192)
            )
            if (candidate.state == AudioRecord.STATE_INITIALIZED) {
                return candidate
            }
            candidate.release()
        } catch (_: Exception) {}
    }
    return null
}

internal fun attachHardwareVoiceEffects(audioSession: Int): HardwareAudioEffectsBundle {
    if (audioSession == 0) return HardwareAudioEffectsBundle()
    var ns: NoiseSuppressor? = null
    var aec: AcousticEchoCanceler? = null
    var agc: AutomaticGainControl? = null
    try {
        if (NoiseSuppressor.isAvailable()) {
            ns = NoiseSuppressor.create(audioSession)?.apply { enabled = true }
        }
        if (AcousticEchoCanceler.isAvailable()) {
            aec = AcousticEchoCanceler.create(audioSession)?.apply { enabled = true }
        }
        if (AutomaticGainControl.isAvailable()) {
            agc = AutomaticGainControl.create(audioSession)?.apply { enabled = true }
        }
    } catch (_: Exception) {}
    return HardwareAudioEffectsBundle(ns, aec, agc)
}

class LocalWavAudioPlayer(
    private val pcmData: ByteArray,
    private val sampleRate: Int = VOICE_SAMPLE_RATE
) {
    private var audioTrack: AudioTrack? = null
    private val totalFrames: Int = (pcmData.size / 2).coerceAtLeast(1)
    val durationMs: Int = ((totalFrames * 1000L) / sampleRate.coerceAtLeast(8000)).toInt().coerceAtLeast(500)

    private var playStartWallTimeMs: Long = 0L
    private var pausedOffsetMs: Int = 0
    var isPlaying: Boolean = false
        private set

    val currentPositionMs: Int
        get() {
            if (!isPlaying) return pausedOffsetMs.coerceIn(0, durationMs)
            val elapsedSinceStart = (System.currentTimeMillis() - playStartWallTimeMs).toInt().coerceAtLeast(0)
            val pos = pausedOffsetMs + elapsedSinceStart
            if (pos >= durationMs) {
                isPlaying = false
                pausedOffsetMs = durationMs
                try { audioTrack?.pause() } catch (_: Exception) {}
                return durationMs
            }
            return pos
        }

    fun start() {
        if (pausedOffsetMs >= durationMs - 80) pausedOffsetMs = 0
        try {
            val track = audioTrack ?: createAudioTrack().also { audioTrack = it }
            if (track != null && track.state == AudioTrack.STATE_INITIALIZED) {
                val targetFrame = ((pausedOffsetMs.toLong() * sampleRate) / 1000L).toInt()
                    .coerceIn(0, (totalFrames - 1).coerceAtLeast(0))
                try {
                    if (track.playState == AudioTrack.PLAYSTATE_PLAYING) track.pause()
                    track.setPlaybackHeadPosition(targetFrame)
                } catch (_: Exception) {}
                track.play()
            }
        } catch (_: Exception) {}
        playStartWallTimeMs = System.currentTimeMillis()
        isPlaying = true
    }

    fun pause() {
        if (isPlaying) {
            pausedOffsetMs = currentPositionMs
            isPlaying = false
        }
        try {
            if (audioTrack?.playState == AudioTrack.PLAYSTATE_PLAYING) audioTrack?.pause()
        } catch (_: Exception) {}
    }

    fun seekTo(positionMs: Int) {
        val clampedMs = positionMs.coerceIn(0, durationMs)
        if (abs(clampedMs - pausedOffsetMs) < 25 && !isPlaying) return
        pausedOffsetMs = clampedMs
        playStartWallTimeMs = System.currentTimeMillis()
        try {
            val track = audioTrack
            if (track != null && track.state == AudioTrack.STATE_INITIALIZED) {
                val targetFrame = ((clampedMs.toLong() * sampleRate) / 1000L).toInt()
                    .coerceIn(0, (totalFrames - 1).coerceAtLeast(0))
                val wasPlaying = isPlaying && track.playState == AudioTrack.PLAYSTATE_PLAYING
                if (wasPlaying) track.pause()
                track.setPlaybackHeadPosition(targetFrame)
                if (wasPlaying) track.play()
            }
        } catch (_: Exception) {}
    }

    fun stop() {
        isPlaying = false
        pausedOffsetMs = 0
        try { audioTrack?.stop() } catch (_: Exception) {}
    }

    fun release() {
        isPlaying = false
        try { audioTrack?.stop() } catch (_: Exception) {}
        try { audioTrack?.release() } catch (_: Exception) {}
        audioTrack = null
    }

    private fun createAudioTrack(): AudioTrack? {
        if (pcmData.size < 4) return null
        return try {
            val track = AudioTrack.Builder()
                .setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
                        .build()
                )
                .setAudioFormat(
                    AudioFormat.Builder()
                        .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                        .setSampleRate(sampleRate)
                        .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                        .build()
                )
                .setBufferSizeInBytes(pcmData.size.coerceAtLeast(2048))
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(pcmData, 0, pcmData.size)
            track
        } catch (_: Exception) {
            null
        }
    }

    companion object {
        private fun parseWavHeaderAndPcm(rawBytes: ByteArray?, fallbackDurationSec: Int): Pair<ByteArray, Int> {
            if (rawBytes != null && rawBytes.size > 44 &&
                rawBytes[0] == 'R'.code.toByte() &&
                rawBytes[1] == 'I'.code.toByte() &&
                rawBytes[2] == 'F'.code.toByte() &&
                rawBytes[3] == 'F'.code.toByte()
            ) {
                val detectedRate = try {
                    ByteBuffer.wrap(rawBytes, 24, 4).order(ByteOrder.LITTLE_ENDIAN).int
                        .coerceIn(8000, 48000)
                } catch (_: Exception) {
                    VOICE_SAMPLE_RATE
                }
                return rawBytes.copyOfRange(44, rawBytes.size) to detectedRate
            }
            return buildSynthesizedPcmBytes(fallbackDurationSec) to VOICE_SAMPLE_RATE
        }

        fun fromFile(file: File): LocalWavAudioPlayer {
            val (pcm, rate) = try {
                if (file.exists() && file.length() > 44L) {
                    val all = FileInputStream(file).use { it.readBytes() }
                    parseWavHeaderAndPcm(all, 2)
                } else {
                    buildSynthesizedPcmBytes(2) to VOICE_SAMPLE_RATE
                }
            } catch (_: Exception) {
                buildSynthesizedPcmBytes(2) to VOICE_SAMPLE_RATE
            }
            return LocalWavAudioPlayer(pcm, rate)
        }

        fun fromUri(context: Context, uri: Uri, fallbackDurationSec: Int = 4): LocalWavAudioPlayer {
            val (pcm, rate) = try {
                val rawBytes = when (uri.scheme) {
                    "file" -> uri.path?.let { File(it) }?.takeIf { it.exists() }?.readBytes()
                    "content" -> context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
                    else -> null
                }
                parseWavHeaderAndPcm(rawBytes, fallbackDurationSec)
            } catch (_: Exception) {
                buildSynthesizedPcmBytes(fallbackDurationSec) to VOICE_SAMPLE_RATE
            }
            return LocalWavAudioPlayer(pcm, rate)
        }
    }
}

fun buildSynthesizedPcmBytes(durationSeconds: Int): ByteArray {
    val numSamples = VOICE_SAMPLE_RATE * durationSeconds.coerceIn(1, 30)
    return ByteArray(numSamples * 2)
}

fun writeWavFileFromPcm(targetFile: File, pcmBytes: ByteArray, sampleRate: Int) {
    try {
        val totalDataLen = pcmBytes.size + 36
        val byteRate = sampleRate * 2
        val header = ByteBuffer.allocate(44).order(ByteOrder.LITTLE_ENDIAN).apply {
            put("RIFF".toByteArray(Charsets.US_ASCII))
            putInt(totalDataLen)
            put("WAVE".toByteArray(Charsets.US_ASCII))
            put("fmt ".toByteArray(Charsets.US_ASCII))
            putInt(16)
            putShort(1)
            putShort(1)
            putInt(sampleRate)
            putInt(byteRate)
            putShort(2)
            putShort(16)
            put("data".toByteArray(Charsets.US_ASCII))
            putInt(pcmBytes.size)
        }.array()

        FileOutputStream(targetFile).use { out ->
            out.write(header)
            out.write(pcmBytes)
        }
    } catch (_: Exception) {}
}
