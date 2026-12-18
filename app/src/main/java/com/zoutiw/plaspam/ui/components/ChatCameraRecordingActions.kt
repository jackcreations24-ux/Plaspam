package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.camera.core.ImageCapture
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.core.content.ContextCompat
import java.io.File
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

internal fun executeStartChatVideoRecording(
    context: Context,
    isRecordingVideo: Boolean,
    isCapturing: Boolean,
    hasCameraPermission: Boolean,
    hasAudioPermission: Boolean,
    cameraReady: Boolean,
    cameraFallbackMode: Boolean,
    videoCaptureInstance: VideoCapture<Recorder>?,
    previewView: PreviewView,
    activeVideoCodec: HighCompressionVideoCodec,
    recordedVideoFrames: SnapshotStateList<Bitmap>,
    companionVoiceSession: ChatVoiceRecorderSession,
    activeRecordingRef: MutableState<Recording?>,
    activeVideoOutputFileRef: MutableState<File?>,
    recordingFinalizeDeferredRef: MutableState<CompletableDeferred<File?>?>,
    onCaptureModeVideo: () -> Unit,
    onRequestPermissions: (List<String>) -> Unit,
    onSetNotice: (String?) -> Unit,
    onResetRecordingStats: () -> Unit,
    onSetRecording: (Boolean) -> Unit,
    onUpdateAudioPermission: (Boolean) -> Unit,
    onHardwareProgress: (hwDurMs: Long, bytesRecorded: Long) -> Unit
) {
    if (isRecordingVideo || isCapturing) return
    onCaptureModeVideo()
    if (!hasCameraPermission) {
        val missingPerms = mutableListOf(Manifest.permission.CAMERA)
        if (!hasAudioPermission) missingPerms.add(Manifest.permission.RECORD_AUDIO)
        onRequestPermissions(missingPerms)
        return
    }
    if (videoCaptureInstance == null || !cameraReady || cameraFallbackMode) {
        onSetNotice("Kamera videyo a poko pare. Eseye ankò oswa chwazi nan galri a.")
        return
    }
    onSetNotice(null)
    onResetRecordingStats()
    recordedVideoFrames.clear()
    onSetRecording(true)
    captureRealViewfinderBitmapOrNull(previewView)?.let { recordedVideoFrames.add(it) }

    val hasAudioPerm = ContextCompat.checkSelfPermission(
        context,
        Manifest.permission.RECORD_AUDIO
    ) == PackageManager.PERMISSION_GRANTED
    onUpdateAudioPermission(hasAudioPerm)
    if (hasAudioPerm) companionVoiceSession.startRecording(initialLocked = true)

    val rawOutFile = File(
        context.cacheDir,
        "chat_camera_video_${activeVideoCodec.fourCcBrand}_${System.currentTimeMillis()}.mp4"
    )
    activeVideoOutputFileRef.value = rawOutFile
    val finalizeDeferred = CompletableDeferred<File?>()
    recordingFinalizeDeferredRef.value = finalizeDeferred
    val started = startChatCameraHardwareRecording(
        context = context,
        videoCaptureInstance = videoCaptureInstance,
        rawOutFile = rawOutFile,
        hasAudioPerm = hasAudioPerm,
        finalizeDeferred = finalizeDeferred,
        onStatus = onHardwareProgress,
        onFinalized = { activeRecordingRef.value = null }
    )
    if (started != null) {
        activeRecordingRef.value = started
    } else {
        activeRecordingRef.value = null
        recordingFinalizeDeferredRef.value = null
        onSetRecording(false)
        companionVoiceSession.cancelRecording()
        onSetNotice("Pa t kapab demarre anrejistreman videyo a.")
    }
}

internal fun executeStopAndSendChatVideoRecording(
    context: Context,
    coroutineScope: CoroutineScope,
    isRecordingVideo: Boolean,
    recordingElapsedMs: Long,
    recordingSeconds: Long,
    lensFacing: Int,
    activeVideoCodec: HighCompressionVideoCodec,
    previewView: PreviewView,
    recordedVideoFrames: SnapshotStateList<Bitmap>,
    companionVoiceSession: ChatVoiceRecorderSession,
    activeRecordingRef: MutableState<Recording?>,
    activeVideoOutputFileRef: MutableState<File?>,
    recordingFinalizeDeferredRef: MutableState<CompletableDeferred<File?>?>,
    onStopRecordingFlag: () -> Unit,
    onVideoCaptured: (Uri, Long) -> Unit
) {
    if (!isRecordingVideo) return
    val finalDurationMs = recordingElapsedMs
        .coerceAtLeast(recordingSeconds * 1000L)
        .coerceAtLeast(companionVoiceSession.elapsedMillis)
        .coerceAtLeast(1000L)
    val finalDurationSec = ((finalDurationMs + 450L) / 1000L).coerceAtLeast(1L)
    onStopRecordingFlag()

    val viewfinderBitmap = try { previewView.bitmap } catch (_: Exception) { null }
    if (viewfinderBitmap != null && !viewfinderBitmap.isRecycled && viewfinderBitmap.width > 16) {
        try {
            val targetW = viewfinderBitmap.width.coerceAtMost(720)
            val targetH = ((viewfinderBitmap.height.toFloat() / viewfinderBitmap.width.toFloat()) * targetW)
                .toInt().coerceAtLeast(16)
            val endBmp = if (viewfinderBitmap.width > 720) {
                Bitmap.createScaledBitmap(viewfinderBitmap, targetW, targetH, true)
            } else {
                viewfinderBitmap
            }
            recordedVideoFrames.add(endBmp)
        } catch (_: Exception) {}
    }

    val voiceResult = try { companionVoiceSession.finishAndBuildResult() } catch (_: Exception) { null }
    val activeRec = activeRecordingRef.value
    activeRecordingRef.value = null
    val finalizeDeferred = recordingFinalizeDeferredRef.value
    recordingFinalizeDeferredRef.value = null
    val rawOutFile = activeVideoOutputFileRef.value
    activeVideoOutputFileRef.value = null
    val capturedFramesSnapshot = recordedVideoFrames.toList()
    recordedVideoFrames.clear()

    if (activeRec != null) {
        try { activeRec.stop() } catch (_: Exception) { finalizeDeferred?.complete(rawOutFile) }
        coroutineScope.launch {
            val finalizedFile = withContext(Dispatchers.IO) {
                withTimeoutOrNull(1800L) { finalizeDeferred?.await() } ?: rawOutFile
            }
            val videoUri = withContext(Dispatchers.IO) {
                finalizeRecordedChatVideoUriSync(
                    context = context,
                    cameraXFile = finalizedFile,
                    durationMs = finalDurationMs,
                    lensFacing = lensFacing,
                    viewfinderBitmap = viewfinderBitmap,
                    recordedFrames = capturedFramesSnapshot,
                    voiceAudioUriStr = voiceResult?.audioUriString,
                    codec = activeVideoCodec
                )
            }
            onVideoCaptured(videoUri, finalDurationSec)
        }
    } else {
        val videoUri = finalizeRecordedChatVideoUriSync(
            context = context,
            cameraXFile = rawOutFile,
            durationMs = finalDurationMs,
            lensFacing = lensFacing,
            viewfinderBitmap = viewfinderBitmap,
            recordedFrames = capturedFramesSnapshot,
            voiceAudioUriStr = voiceResult?.audioUriString,
            codec = activeVideoCodec
        )
        onVideoCaptured(videoUri, finalDurationSec)
    }
}

internal fun executeChatPhotoCapture(
    context: Context,
    coroutineScope: CoroutineScope,
    isCapturing: Boolean,
    isRecordingVideo: Boolean,
    hasCameraPermission: Boolean,
    cameraReady: Boolean,
    cameraFallbackMode: Boolean,
    captureInstance: ImageCapture?,
    onRequestPermissions: (List<String>) -> Unit,
    onSetNotice: (String?) -> Unit,
    onSetCapturing: (Boolean) -> Unit,
    onSetShutterFlash: (Boolean) -> Unit,
    onImageSelected: (Uri) -> Unit
) {
    if (isCapturing || isRecordingVideo) return
    if (!hasCameraPermission) {
        onRequestPermissions(listOf(Manifest.permission.CAMERA))
        return
    }
    if (captureInstance != null && cameraReady && !cameraFallbackMode) {
        onSetNotice(null)
        onSetCapturing(true)
        onSetShutterFlash(true)
        coroutineScope.launch { delay(110); onSetShutterFlash(false) }
        takeChatCameraPhoto(
            context = context,
            captureInstance = captureInstance,
            onSaved = { savedUri ->
                onSetCapturing(false)
                onImageSelected(savedUri)
            },
            onError = {
                onSetCapturing(false)
                onSetShutterFlash(false)
                onSetNotice("Pa t kapab pran foto a. Eseye ankò oswa chwazi nan galri a.")
            }
        )
    } else {
        onSetNotice("Kamera a poko pare. Eseye ankò oswa ouvè Tout Galeri.")
    }
}
