package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.content.Context
import android.database.ContentObserver
import android.graphics.Bitmap
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.MediaStore
import androidx.camera.core.ImageCapture
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay

@Composable
internal fun ChatCameraLifecycleAndRecordingEffects(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    hasCameraPermission: Boolean,
    hasAudioPermission: Boolean,
    lensFacing: Int,
    flashMode: Int,
    activeVideoCodec: HighCompressionVideoCodec,
    isRecordingVideo: Boolean,
    recordedVideoFrames: SnapshotStateList<Bitmap>,
    companionVoiceSession: ChatVoiceRecorderSession,
    imageCaptureRef: MutableState<ImageCapture?>,
    videoCaptureRef: MutableState<VideoCapture<Recorder>?>,
    activeRecordingRef: MutableState<Recording?>,
    refreshDeviceGallery: () -> Unit,
    onPermissionResumeUpdate: (camNow: Boolean, audioNow: Boolean, gainedCamera: Boolean) -> Unit,
    onCameraBound: () -> Unit,
    onCameraFallback: () -> Unit,
    onRecordingTick: (deltaMs: Long) -> Unit
) {
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val camNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
                val audioNow = RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
                onPermissionResumeUpdate(camNow, audioNow, !hasCameraPermission && camNow)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) { refreshDeviceGallery() }
    LaunchedEffect(hasCameraPermission) { if (hasCameraPermission) refreshDeviceGallery() }

    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) { refreshDeviceGallery() }
        }
        try {
            context.contentResolver.registerContentObserver(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, true, observer)
            context.contentResolver.registerContentObserver(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, true, observer)
        } catch (_: Exception) {}
        onDispose {
            try { context.contentResolver.unregisterContentObserver(observer) } catch (_: Exception) {}
        }
    }

    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            var lastTickRealtime = SystemClock.elapsedRealtime()
            while (isRecordingVideo) {
                delay(100L)
                if (isRecordingVideo) {
                    val now = SystemClock.elapsedRealtime()
                    onRecordingTick((now - lastTickRealtime).coerceIn(50L, 500L))
                    lastTickRealtime = now
                }
            }
        }
    }

    LaunchedEffect(isRecordingVideo) {
        var tick = 0
        while (isRecordingVideo) {
            delay(75L)
            companionVoiceSession.tickRecordingStep(75L, ++tick)
        }
    }

    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            while (isRecordingVideo) {
                delay(240L)
                if (isRecordingVideo) {
                    try {
                        captureRealViewfinderBitmapOrNull(previewView)?.let { frame ->
                            if (recordedVideoFrames.size >= 48) {
                                val downsampled = recordedVideoFrames.filterIndexed { index, _ -> index % 2 == 0 }
                                recordedVideoFrames.clear()
                                recordedVideoFrames.addAll(downsampled)
                            }
                            recordedVideoFrames.add(frame)
                        }
                    } catch (_: Exception) {}
                }
            }
        }
    }

    LaunchedEffect(hasCameraPermission, lensFacing) {
        if (!hasCameraPermission) return@LaunchedEffect
        bindChatCameraUseCases(
            context = context,
            lifecycleOwner = lifecycleOwner,
            previewView = previewView,
            lensFacing = lensFacing,
            flashMode = flashMode,
            activeVideoCodec = activeVideoCodec,
            onBound = { capture, videoCapture ->
                imageCaptureRef.value = capture
                videoCaptureRef.value = videoCapture
                onCameraBound()
            },
            onFallback = onCameraFallback
        )
    }

    DisposableEffect(Unit) {
        onDispose {
            try { activeRecordingRef.value?.stop(); activeRecordingRef.value = null } catch (_: Exception) {}
            try { companionVoiceSession.cancelRecording() } catch (_: Exception) {}
            try { ProcessCameraProvider.getInstance(context).get().unbindAll() } catch (_: Exception) {}
        }
    }
}
