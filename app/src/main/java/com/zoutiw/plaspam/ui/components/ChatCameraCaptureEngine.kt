package com.zoutiw.plaspam.ui.components

import android.content.Context
import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.core.DynamicRange
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.MirrorMode
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.CompletableDeferred
import java.io.File

internal fun bindChatCameraUseCases(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    previewView: PreviewView,
    lensFacing: Int,
    flashMode: Int,
    activeVideoCodec: HighCompressionVideoCodec,
    onBound: (ImageCapture, VideoCapture<Recorder>) -> Unit,
    onFallback: () -> Unit
) {
    try {
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)
        cameraProviderFuture.addListener(
            {
                try {
                    val cameraProvider = cameraProviderFuture.get()
                    val preview = Preview.Builder().build().also {
                        it.setSurfaceProvider(previewView.surfaceProvider)
                    }
                    val capture = ImageCapture.Builder()
                        .setFlashMode(flashMode)
                        .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                        .build()

                    val requestedSelector = CameraSelector.Builder()
                        .requireLensFacing(lensFacing)
                        .build()

                    cameraProvider.unbindAll()
                    val activeSelector = when {
                        cameraProvider.hasCamera(requestedSelector) -> requestedSelector
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_BACK_CAMERA) -> CameraSelector.DEFAULT_BACK_CAMERA
                        cameraProvider.hasCamera(CameraSelector.DEFAULT_FRONT_CAMERA) -> CameraSelector.DEFAULT_FRONT_CAMERA
                        else -> null
                    }

                    if (activeSelector != null) {
                        val qualitySelector = QualitySelector.from(
                            Quality.SD,
                            FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
                        )
                        val recorder = Recorder.Builder()
                            .setQualitySelector(qualitySelector)
                            .setTargetVideoEncodingBitRate(activeVideoCodec.targetBitRateBps)
                            .build()

                        val videoCapture = VideoCapture.Builder(recorder)
                            .setDynamicRange(DynamicRange.SDR)
                            .setMirrorMode(MirrorMode.MIRROR_MODE_ON_FRONT_ONLY)
                            .build()

                        try {
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                activeSelector,
                                preview,
                                capture,
                                videoCapture
                            )
                        } catch (_: Exception) {
                            // Fallback for legacy HALs that only allow 2 simultaneous use-cases
                            cameraProvider.unbindAll()
                            cameraProvider.bindToLifecycle(
                                lifecycleOwner,
                                activeSelector,
                                preview,
                                videoCapture
                            )
                        }
                        onBound(capture, videoCapture)
                    } else {
                        onFallback()
                    }
                } catch (_: Exception) {
                    onFallback()
                }
            },
            ContextCompat.getMainExecutor(context)
        )
    } catch (_: Exception) {
        onFallback()
    }
}

internal fun takeChatCameraPhoto(
    context: Context,
    captureInstance: ImageCapture,
    onSaved: (Uri) -> Unit,
    onError: () -> Unit
) {
    val cameraDir = File(context.cacheDir, "camera_images").apply { mkdirs() }
    val outFile = File(cameraDir, "chat_camera_${System.currentTimeMillis()}.jpg")
    val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
    captureInstance.takePicture(
        outputOptions,
        ContextCompat.getMainExecutor(context),
        object : ImageCapture.OnImageSavedCallback {
            override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                val savedUri = try {
                    FileProvider.getUriForFile(
                        context,
                        "${context.packageName}.fileprovider",
                        outFile
                    )
                } catch (_: Exception) {
                    Uri.fromFile(outFile)
                }
                onSaved(savedUri)
            }

            override fun onError(exception: ImageCaptureException) {
                onError()
            }
        }
    )
}

internal fun startChatCameraHardwareRecording(
    context: Context,
    videoCaptureInstance: VideoCapture<Recorder>,
    rawOutFile: File,
    hasAudioPerm: Boolean,
    finalizeDeferred: CompletableDeferred<File?>,
    onStatus: (recordedDurationMs: Long, bytesRecorded: Long) -> Unit,
    onFinalized: () -> Unit
): Recording? {
    return try {
        val outputOptions = FileOutputOptions.Builder(rawOutFile).build()
        var pending = videoCaptureInstance.output.prepareRecording(context, outputOptions)
        if (hasAudioPerm) {
            try {
                pending = pending.withAudioEnabled()
            } catch (_: Exception) {}
        }
        pending.start(ContextCompat.getMainExecutor(context)) { event ->
            when (event) {
                is VideoRecordEvent.Status -> {
                    val hwDurMs = event.recordingStats.recordedDurationNanos / 1_000_000L
                    onStatus(hwDurMs, event.recordingStats.numBytesRecorded)
                }
                is VideoRecordEvent.Finalize -> {
                    onFinalized()
                    finalizeDeferred.complete(rawOutFile)
                }
            }
        }
    } catch (_: Exception) {
        finalizeDeferred.complete(null)
        null
    }
}
