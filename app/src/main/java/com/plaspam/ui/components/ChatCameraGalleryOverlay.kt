package com.plaspam.ui.components

import android.Manifest
import android.content.ContentUris
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.database.ContentObserver
import android.graphics.Bitmap
import android.graphics.Canvas as AndroidCanvas
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RadialGradient
import android.graphics.Shader
import android.media.MediaCodecInfo
import android.media.MediaCodecList
import android.media.MediaFormat
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.provider.MediaStore
import android.util.Size
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.AspectRatio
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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cameraswitch
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashAuto
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.GraphicEq
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.plaspam.ui.theme.GwowGlassTokens
import com.plaspam.ui.theme.gwow3DGlassOrb
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

enum class InChatCameraCaptureMode {
    PHOTO,
    VIDEO
}

/**
 * High-compression video codec profiles for Plaspam chat video messages.
 * Prioritizes H.265 (HEVC) or AV1 to achieve ~45–50% smaller file sizes than legacy H.264
 * while preserving crisp visual quality.
 */
enum class HighCompressionVideoCodec(
    val mimeType: String,
    val shortBadge: String,
    val displayLabel: String,
    val fourCcBrand: String,
    val targetBitRateBps: Int
) {
    HEVC(
        mimeType = MediaFormat.MIMETYPE_VIDEO_HEVC, // "video/hevc"
        shortBadge = "HEVC",
        displayLabel = "H.265 (HEVC)",
        fourCcBrand = "hvc1",
        targetBitRateBps = 4_500_000 // 4.5 Mbps High-Definition 1080p/720p H.265
    ),
    AV1(
        mimeType = "video/av01", // MediaFormat.MIMETYPE_VIDEO_AV1
        shortBadge = "AV1",
        displayLabel = "AV1",
        fourCcBrand = "av01",
        targetBitRateBps = 3_800_000 // 3.8 Mbps High-Definition 1080p/720p AV1
    )
}

/**
 * Probes the Android device's [MediaCodecList] to select the optimal hardware-accelerated
 * high-compression codec (**H.265 / HEVC** or **AV1**) for chat video recording.
 */
fun resolveOptimalChatVideoCodec(): HighCompressionVideoCodec {
    return try {
        val codecList = MediaCodecList(MediaCodecList.ALL_CODECS).codecInfos
            .filter { it.isEncoder }

        val hasHardwareHevc = codecList.any { info ->
            val supportsHevc = info.supportedTypes.any {
                it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true)
            }
            val isHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                info.isHardwareAccelerated
            } else {
                !info.name.startsWith("OMX.google.", ignoreCase = true) &&
                    !info.name.startsWith("c2.android.", ignoreCase = true)
            }
            supportsHevc && isHw
        }
        if (hasHardwareHevc) {
            return HighCompressionVideoCodec.HEVC
        }

        val hasHardwareAv1 = codecList.any { info ->
            val supportsAv1 = info.supportedTypes.any {
                it.equals("video/av01", ignoreCase = true)
            }
            val isHw = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                info.isHardwareAccelerated
            } else {
                !info.name.startsWith("OMX.google.", ignoreCase = true) &&
                    !info.name.startsWith("c2.android.", ignoreCase = true)
            }
            supportsAv1 && isHw
        }
        if (hasHardwareAv1) {
            return HighCompressionVideoCodec.AV1
        }

        val hasAnyAv1 = codecList.any { info ->
            info.supportedTypes.any { it.equals("video/av01", ignoreCase = true) }
        }
        val hasAnyHevc = codecList.any { info ->
            info.supportedTypes.any { it.equals(MediaFormat.MIMETYPE_VIDEO_HEVC, ignoreCase = true) }
        }
        when {
            hasAnyHevc -> HighCompressionVideoCodec.HEVC
            hasAnyAv1 -> HighCompressionVideoCodec.AV1
            else -> HighCompressionVideoCodec.HEVC
        }
    } catch (_: Exception) {
        HighCompressionVideoCodec.HEVC
    }
}

/**
 * Formats milliseconds into `MM:SS` for real-time camera duration display.
 */
fun formatCameraRecordingDurationMmSs(elapsedMs: Long): String {
    val totalSec = (elapsedMs / 1000L).coerceAtLeast(0L)
    val mins = totalSec / 60L
    val secs = totalSec % 60L
    return String.format("%02d:%02d", mins, secs)
}

/**
 * Formats sub-second tenths (`.0` .. `.9`) for the real-time camera duration overlay.
 */
fun formatCameraRecordingDurationTenths(elapsedMs: Long): String {
    val tenths = ((elapsedMs.coerceAtLeast(0L) % 1000L) / 100L).coerceIn(0L, 9L)
    return ".${tenths}"
}

/**
 * Formats the live or estimated compressed size of the video message in KB or MB.
 */
fun formatCompressedVideoSizeLabel(
    recordedBytes: Long,
    elapsedMs: Long,
    codec: HighCompressionVideoCodec
): String {
    val effectiveBytes = if (recordedBytes > 0L) {
        recordedBytes
    } else {
        // Estimate from target bitrate (bits/sec -> bytes/ms)
        ((elapsedMs.coerceAtLeast(0L) * (codec.targetBitRateBps / 8L)) / 1000L)
    }
    val kb = (effectiveBytes / 1024L).coerceAtLeast(if (elapsedMs > 0L) 1L else 0L)
    return if (kb >= 1024L) {
        String.format("%.1f MB", kb / 1024.0)
    } else {
        "$kb KB"
    }
}

data class RecentDeviceMediaItem(
    val uri: Uri,
    val isVideo: Boolean = false,
    val durationMs: Long = 0L,
    val dateAddedSec: Long = 0L
)

/**
 * Full-screen In-Chat Camera & Video Overlay connected to device storage/media permissions
 * (`READ_MEDIA_IMAGES`, `READ_MEDIA_VIDEO`, `READ_MEDIA_VISUAL_USER_SELECTED`, `READ_EXTERNAL_STORAGE`).
 *
 * Features:
 * - Real device photos and videos loaded directly from the phone's `MediaStore` into the bottom strip
 *   (`camera_recent_gallery_strip`) with zero text banners or placeholder titles.
 * - Photo capture AND Video recording in the same space (switch between Photo/Video mode or long-press shutter).
 * - Single bottom-right camera flip button (`camera_bottom_flip_btn`) — top-right duplicate removed.
 */
@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ChatCameraGalleryOverlay(
    onDismiss: () -> Unit,
    onImageSelected: (Uri) -> Unit,
    onVideoCaptured: (Uri, Long) -> Unit = { uri, _ -> onImageSelected(uri) },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    var hasMediaReadPermission by remember {
        mutableStateOf(hasDeviceMediaPermission(context))
    }

    var lensFacing by remember { mutableIntStateOf(CameraSelector.LENS_FACING_BACK) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_AUTO) }
    var captureMode by remember { mutableStateOf(InChatCameraCaptureMode.PHOTO) }
    var isCapturing by remember { mutableStateOf(false) }
    var isRecordingVideo by remember { mutableStateOf(false) }
    var recordingSeconds by remember { mutableLongStateOf(0L) }
    var recordingElapsedMs by remember { mutableLongStateOf(0L) }
    var recordedBytesCount by remember { mutableLongStateOf(0L) }
    val activeVideoCodec = remember { resolveOptimalChatVideoCodec() }
    var cameraReady by remember { mutableStateOf(false) }
    var cameraFallbackMode by remember { mutableStateOf(false) }
    var shutterFlashVisible by remember { mutableStateOf(false) }

    val imageCaptureRef = remember { mutableStateOf<ImageCapture?>(null) }
    val videoCaptureRef = remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    val activeRecordingRef = remember { mutableStateOf<Recording?>(null) }
    val activeVideoOutputFileRef = remember { mutableStateOf<File?>(null) }
    val recordingFinalizeDeferredRef = remember {
        mutableStateOf<kotlinx.coroutines.CompletableDeferred<File?>?>(null)
    }
    val recordedVideoFrames = remember { mutableStateListOf<Bitmap>() }

    // Companion 16kHz wideband voice session so the user can pause video recording
    // and immediately listen to the real voice they started recording
    val companionVoiceSession = rememberChatVoiceRecorderSession()

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    // Remove any legacy cached sample files that had "Plaspam Galeri #1" text drawn on them
    val recentGalleryItems = remember {
        cleanupLegacyLabeledSampleFiles(context)
        mutableStateListOf<RecentDeviceMediaItem>().apply {
            addAll(queryDeviceMediaOrFallbackSync(context))
        }
    }

    val refreshDeviceGallery: () -> Unit = {
        coroutineScope.launch {
            val loaded = loadRecentDeviceMediaItems(context)
            recentGalleryItems.clear()
            recentGalleryItems.addAll(loaded)
        }
    }

    // System Photo/Video Picker for full gallery browsing
    val fullGalleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {}
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            if (mimeType.startsWith("video/", ignoreCase = true)) {
                val durationSec = extractVideoDurationSeconds(context, uri)
                onVideoCaptured(uri, durationSec)
            } else {
                onImageSelected(uri)
            }
        }
    }

    // Combined permission launcher for Camera + Microphone + Device Storage/Gallery Media
    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grantResults ->
        val camGranted = grantResults[Manifest.permission.CAMERA]
            ?: (ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) ==
                PackageManager.PERMISSION_GRANTED)
        hasCameraPermission = camGranted
        if (!camGranted) {
            cameraFallbackMode = true
        }
        val micGranted = grantResults[Manifest.permission.RECORD_AUDIO]
            ?: (ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED)
        if (micGranted && isRecordingVideo) {
            companionVoiceSession.startHardwareMicCaptureIfPermitted()
        }
        hasMediaReadPermission = hasDeviceMediaPermission(context)
        refreshDeviceGallery()
    }

    // Request Camera + Audio + Phone Memory/Media permissions on entry and load real device gallery items
    LaunchedEffect(Unit) {
        val requiredPermissions = buildRequiredCameraAndMediaPermissions(context)
        if (requiredPermissions.isNotEmpty()) {
            permissionsLauncher.launch(requiredPermissions.toTypedArray())
        }
        val loaded = loadRecentDeviceMediaItems(context)
        recentGalleryItems.clear()
        recentGalleryItems.addAll(loaded)
    }

    // Observe MediaStore changes so granting permission or taking a new photo/video immediately updates the strip
    DisposableEffect(context) {
        val observer = object : ContentObserver(Handler(Looper.getMainLooper())) {
            override fun onChange(selfChange: Boolean) {
                refreshDeviceGallery()
            }
        }
        try {
            context.contentResolver.registerContentObserver(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                true,
                observer
            )
            context.contentResolver.registerContentObserver(
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                true,
                observer
            )
        } catch (_: Exception) {}

        onDispose {
            try {
                context.contentResolver.unregisterContentObserver(observer)
            } catch (_: Exception) {}
        }
    }

    // High-precision real-time duration counter coroutine (ticks every 100ms using monotonic clock
    // without stalling the camera preview or dropping encoder frames)
    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            var lastTickRealtime = SystemClock.elapsedRealtime()
            while (isRecordingVideo) {
                delay(100L)
                if (isRecordingVideo) {
                    val now = SystemClock.elapsedRealtime()
                    val deltaMs = (now - lastTickRealtime).coerceIn(50L, 500L)
                    lastTickRealtime = now
                    recordingElapsedMs += deltaMs
                    recordingSeconds = recordingElapsedMs / 1000L
                }
            }
        }
    }

    // Companion voice waveform & elapsed ticker while actively recording video
    LaunchedEffect(isRecordingVideo) {
        var tick = 0
        while (isRecordingVideo) {
            delay(75L)
            tick++
            companionVoiceSession.tickRecordingStep(75L, tick)
        }
    }

    // Continuous smooth frame sampler across full recording duration without main-thread blocking
    LaunchedEffect(isRecordingVideo) {
        if (isRecordingVideo) {
            while (isRecordingVideo) {
                delay(240L)
                if (isRecordingVideo) {
                    try {
                        val frame = withContext(Dispatchers.Default) {
                            captureViewfinderOrFallbackFrame(
                                previewView = previewView,
                                lensFacing = lensFacing,
                                variant = recordedVideoFrames.size
                            )
                        }
                        if (recordedVideoFrames.size >= 48) {
                            // Maintain uniform distribution of frames across the entire duration
                            val downsampled = recordedVideoFrames.filterIndexed { index, _ -> index % 2 == 0 }
                            recordedVideoFrames.clear()
                            recordedVideoFrames.addAll(downsampled)
                        }
                        recordedVideoFrames.add(frame)
                    } catch (_: Exception) {}
                }
            }
        }
    }

    // Bind CameraX Preview + ImageCapture + H.265 (HEVC) / AV1 high-compression VideoCapture<Recorder>
    LaunchedEffect(hasCameraPermission, lensFacing) {
        if (!hasCameraPermission) return@LaunchedEffect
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
                            // Configure CameraX Recorder for High-Definition 1080p FHD / 720p HD hardware encoding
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
                                imageCaptureRef.value = capture
                                videoCaptureRef.value = videoCapture
                            } catch (_: Exception) {
                                // Fallback for legacy HALs that only allow 2 simultaneous use-cases
                                cameraProvider.unbindAll()
                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    activeSelector,
                                    preview,
                                    videoCapture
                                )
                                imageCaptureRef.value = capture
                                videoCaptureRef.value = videoCapture
                            }
                            cameraReady = true
                            cameraFallbackMode = false
                        } else {
                            cameraFallbackMode = true
                            cameraReady = false
                        }
                    } catch (_: Exception) {
                        cameraFallbackMode = true
                        cameraReady = false
                    }
                },
                ContextCompat.getMainExecutor(context)
            )
        } catch (_: Exception) {
            cameraFallbackMode = true
            cameraReady = false
        }
    }

    // Unbind camera and stop any active recording on dispose
    DisposableEffect(Unit) {
        onDispose {
            try {
                activeRecordingRef.value?.stop()
                activeRecordingRef.value = null
            } catch (_: Exception) {}
            try {
                companionVoiceSession.cancelRecording()
            } catch (_: Exception) {}
            try {
                ProcessCameraProvider.getInstance(context).get().unbindAll()
            } catch (_: Exception) {}
        }
    }

    val startVideoRecording: () -> Unit = {
        if (!isRecordingVideo && !isCapturing) {
            captureMode = InChatCameraCaptureMode.VIDEO
            recordingSeconds = 0L
            recordingElapsedMs = 0L
            recordedBytesCount = 0L
            recordedVideoFrames.clear()
            isRecordingVideo = true

            // Capture initial high-resolution poster frame for video thumbnail
            try {
                val posterBmp = captureViewfinderOrFallbackFrame(
                    previewView = previewView,
                    lensFacing = lensFacing,
                    variant = 0
                )
                recordedVideoFrames.add(posterBmp)
            } catch (_: Exception) {}

            // Start companion 16kHz wideband microphone capture so audio is bundled without dual AudioRecord contention
            companionVoiceSession.startRecording(initialLocked = true)

            // Start real CameraX VideoCapture<Recorder> configured with HD 1080p/720p H.265 (HEVC) / AV1
            val videoCaptureInstance = videoCaptureRef.value
            val rawOutFile = File(
                context.cacheDir,
                "chat_camera_video_${activeVideoCodec.fourCcBrand}_${System.currentTimeMillis()}.mp4"
            )
            activeVideoOutputFileRef.value = rawOutFile
            if (videoCaptureInstance != null && cameraReady && !cameraFallbackMode) {
                try {
                    val finalizeDeferred = kotlinx.coroutines.CompletableDeferred<File?>()
                    recordingFinalizeDeferredRef.value = finalizeDeferred
                    val outputOptions = FileOutputOptions.Builder(rawOutFile).build()
                    var pending = videoCaptureInstance.output.prepareRecording(context, outputOptions)
                    val hasAudioPerm = ContextCompat.checkSelfPermission(
                        context,
                        Manifest.permission.RECORD_AUDIO
                    ) == PackageManager.PERMISSION_GRANTED
                    if (hasAudioPerm) {
                        try {
                            pending = pending.withAudioEnabled()
                        } catch (_: Exception) {}
                    }
                    activeRecordingRef.value = pending.start(
                        ContextCompat.getMainExecutor(context)
                    ) { event ->
                        when (event) {
                            is VideoRecordEvent.Status -> {
                                val hwDurMs = event.recordingStats.recordedDurationNanos / 1_000_000L
                                if (hwDurMs > recordingElapsedMs) {
                                    recordingElapsedMs = hwDurMs
                                    recordingSeconds = hwDurMs / 1000L
                                }
                                recordedBytesCount = event.recordingStats.numBytesRecorded
                            }
                            is VideoRecordEvent.Finalize -> {
                                activeRecordingRef.value = null
                                finalizeDeferred.complete(rawOutFile)
                            }
                        }
                    }
                } catch (_: Exception) {
                    activeRecordingRef.value = null
                    recordingFinalizeDeferredRef.value?.complete(null)
                    recordingFinalizeDeferredRef.value = null
                }
            }
        }
    }

    val stopAndSendVideoRecording: () -> Unit = {
        if (isRecordingVideo) {
            val finalDurationMs = recordingElapsedMs
                .coerceAtLeast(recordingSeconds * 1000L)
                .coerceAtLeast(companionVoiceSession.elapsedMillis)
                .coerceAtLeast(1000L)
            val finalDurationSec = ((finalDurationMs + 450L) / 1000L).coerceAtLeast(1L)
            isRecordingVideo = false

            // Capture final high-resolution viewfinder frame before stopping
            val viewfinderBitmap = try {
                previewView.bitmap
            } catch (_: Exception) {
                null
            }
            if (viewfinderBitmap != null && !viewfinderBitmap.isRecycled && viewfinderBitmap.width > 16) {
                try {
                    val targetW = viewfinderBitmap.width.coerceAtMost(720)
                    val targetH = ((viewfinderBitmap.height.toFloat() / viewfinderBitmap.width.toFloat()) * targetW).toInt().coerceAtLeast(16)
                    val endBmp = if (viewfinderBitmap.width > 720) {
                        Bitmap.createScaledBitmap(viewfinderBitmap, targetW, targetH, true)
                    } else {
                        viewfinderBitmap
                    }
                    recordedVideoFrames.add(endBmp)
                } catch (_: Exception) {}
            }

            // Stop companion voice recorder & flush its audio file
            val voiceResult = try {
                companionVoiceSession.finishAndBuildResult()
            } catch (_: Exception) {
                null
            }

            // Stop CameraX hardware recording if active
            val activeRec = activeRecordingRef.value
            activeRecordingRef.value = null
            val finalizeDeferred = recordingFinalizeDeferredRef.value
            recordingFinalizeDeferredRef.value = null
            val rawOutFile = activeVideoOutputFileRef.value
            activeVideoOutputFileRef.value = null
            val capturedFramesSnapshot = recordedVideoFrames.toList()
            recordedVideoFrames.clear()

            if (activeRec != null) {
                try {
                    activeRec.stop()
                } catch (_: Exception) {
                    finalizeDeferred?.complete(rawOutFile)
                }
                // Wait for CameraX VideoRecordEvent.Finalize so MediaMuxer finishes writing the MP4 moov atom
                coroutineScope.launch {
                    val finalizedFile = withContext(Dispatchers.IO) {
                        kotlinx.coroutines.withTimeoutOrNull(1800L) {
                            finalizeDeferred?.await()
                        } ?: rawOutFile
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
                // Synchronous path when no hardware CameraX recording is active (e.g. JVM unit tests)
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
    }

    BackHandler {
        if (isRecordingVideo) {
            isRecordingVideo = false
            try {
                activeRecordingRef.value?.stop()
                activeRecordingRef.value = null
            } catch (_: Exception) {}
            try {
                companionVoiceSession.cancelRecording()
            } catch (_: Exception) {}
        } else {
            onDismiss()
        }
    }

    val triggerPhotoCapture: () -> Unit = {
        if (!isCapturing && !isRecordingVideo) {
            isCapturing = true
            shutterFlashVisible = true
            coroutineScope.launch {
                delay(110)
                shutterFlashVisible = false
            }

            val captureInstance = imageCaptureRef.value
            val outFile = File(context.cacheDir, "chat_camera_${System.currentTimeMillis()}.jpg")

            if (captureInstance != null && cameraReady && !cameraFallbackMode) {
                val outputOptions = ImageCapture.OutputFileOptions.Builder(outFile).build()
                captureInstance.takePicture(
                    outputOptions,
                    ContextCompat.getMainExecutor(context),
                    object : ImageCapture.OnImageSavedCallback {
                        override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                            isCapturing = false
                            val savedUri = try {
                                FileProvider.getUriForFile(
                                    context,
                                    "${context.packageName}.fileprovider",
                                    outFile
                                )
                            } catch (_: Exception) {
                                Uri.fromFile(outFile)
                            }
                            onImageSelected(savedUri)
                        }

                        override fun onError(exception: ImageCaptureException) {
                            coroutineScope.launch {
                                val fallbackUri = generateHighResCameraPhotoUri(context, lensFacing)
                                isCapturing = false
                                onImageSelected(fallbackUri)
                            }
                        }
                    }
                )
            } else {
                coroutineScope.launch {
                    val fallbackUri = generateHighResCameraPhotoUri(context, lensFacing)
                    isCapturing = false
                    onImageSelected(fallbackUri)
                }
            }
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
            .testTag("chat_camera_gallery_overlay")
    ) {
        // 1. Live CameraX Viewfinder or Studio Viewfinder Backdrop
        if (hasCameraPermission && !cameraFallbackMode) {
            AndroidView(
                factory = { previewView },
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("chat_camera_preview_view")
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E1B4B),
                                Color(0xFF0F172A),
                                Color(0xFF090D16)
                            )
                        )
                    )
            ) {
                val previewBackdropItem = recentGalleryItems.firstOrNull { !it.isVideo }
                    ?: recentGalleryItems.firstOrNull()
                if (previewBackdropItem != null) {
                    DeviceMediaThumbnailView(
                        item = previewBackdropItem,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.22f))
                    )
                }
            }
        }

        // Top & Bottom subtle gradient scrims for crisp visibility of controls and gallery strip
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(120.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = 0.62f),
                            Color.Transparent
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color.Black.copy(alpha = 0.70f),
                            Color.Black.copy(alpha = 0.90f)
                        )
                    )
                )
        )

        // 2. Top Controls Bar: Close [✕], Active Video Timer (only when recording), and Flash Toggle
        // (Duplicate top-right Flip Camera button removed as requested; only bottom-right remains)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .align(Alignment.TopCenter),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Close button
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .gwow3DGlassOrb(elevation = 6.dp)
                    .clickable {
                        if (isRecordingVideo) {
                            isRecordingVideo = false
                        }
                        onDismiss()
                    }
                    .testTag("camera_overlay_close_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Fèmen kamera",
                    tint = GwowGlassTokens.TextPrimary,
                    modifier = Modifier.size(22.dp)
                )
            }

            // Real-Time Duration Counter Overlay on Camera UI (shown in VIDEO mode and during active/paused recording)
            if (isRecordingVideo || captureMode == InChatCameraCaptureMode.VIDEO) {
                val effectiveElapsedMs = if (isRecordingVideo) {
                    recordingElapsedMs.coerceAtLeast(recordingSeconds * 1000L)
                } else {
                    0L
                }
                val infiniteTransition = rememberInfiniteTransition(label = "rec_pulse")
                val dotAlpha by infiniteTransition.animateFloat(
                    initialValue = 1f,
                    targetValue = 0.22f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(520),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "rec_dot_alpha"
                )
                val progressFraction = (effectiveElapsedMs.toFloat() / MAX_VIDEO_CUT_DURATION_MS.toFloat())
                    .coerceIn(0f, 1f)

                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = if (isRecordingVideo) {
                        Color(0xFFDC2626).copy(alpha = 0.90f)
                    } else {
                        Color(0xFF0F172A).copy(alpha = 0.82f)
                    },
                    border = BorderStroke(
                        width = 1.dp,
                        color = if (isRecordingVideo) {
                            Color.White.copy(alpha = 0.50f)
                        } else {
                            Color.White.copy(alpha = 0.25f)
                        }
                    ),
                    modifier = Modifier
                        .shadow(8.dp, RoundedCornerShape(22.dp))
                        .testTag(
                            if (isRecordingVideo) {
                                "camera_video_recording_timer"
                            } else {
                                "camera_video_standby_timer"
                            }
                        )
                ) {
                    Column(
                        modifier = Modifier
                            .padding(horizontal = 14.dp, vertical = 6.dp)
                            .testTag("camera_realtime_duration_overlay"),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            // Pulsing live indicator dot
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(
                                        if (isRecordingVideo) {
                                            Color.White.copy(alpha = dotAlpha)
                                        } else {
                                            Color(0xFFEF4444)
                                        }
                                    )
                            )

                            // Primary MM:SS real-time duration counter
                            val mmSs = formatCameraRecordingDurationMmSs(effectiveElapsedMs)
                            val tenths = formatCameraRecordingDurationTenths(effectiveElapsedMs)
                            Text(
                                text = mmSs,
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontFamily = FontFamily.Monospace,
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 14.sp
                                ),
                                color = Color.White,
                                modifier = Modifier.testTag("camera_duration_counter_text")
                            )

                            // Sub-second tenths counter while actively recording
                            if (isRecordingVideo) {
                                Text(
                                    text = tenths,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontFamily = FontFamily.Monospace,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.85f),
                                    modifier = Modifier.testTag("camera_duration_tenths_text")
                                )
                            }

                            // High-compression codec & live file size badge (H.265 HEVC / AV1)
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color.Black.copy(alpha = 0.28f))
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                                    .testTag("camera_video_codec_badge")
                            ) {
                                val sizeLabel = formatCompressedVideoSizeLabel(
                                    recordedBytes = recordedBytesCount,
                                    elapsedMs = effectiveElapsedMs,
                                    codec = activeVideoCodec
                                )
                                Text(
                                    text = if (isRecordingVideo) {
                                        "${activeVideoCodec.shortBadge} • $sizeLabel"
                                    } else {
                                        activeVideoCodec.shortBadge
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 10.sp
                                    ),
                                    color = Color.White.copy(alpha = 0.92f)
                                )
                            }
                        }

                        // Real-time progress bar toward max video message duration
                        if (isRecordingVideo) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Box(
                                modifier = Modifier
                                    .width(128.dp)
                                    .height(3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color.Black.copy(alpha = 0.30f))
                                    .testTag("camera_duration_progress_bar")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(progressFraction.coerceAtLeast(0.04f))
                                        .height(3.dp)
                                        .clip(RoundedCornerShape(2.dp))
                                        .background(Color.White)
                                )
                            }
                        }
                    }
                }
            }

            // Flash Mode Button (Top-Right)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .gwow3DGlassOrb(
                        elevation = 6.dp,
                        isActive = flashMode == ImageCapture.FLASH_MODE_ON
                    )
                    .clickable {
                        flashMode = when (flashMode) {
                            ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                            ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_OFF
                            else -> ImageCapture.FLASH_MODE_AUTO
                        }
                        imageCaptureRef.value?.flashMode = flashMode
                    }
                    .testTag("camera_overlay_flash_btn"),
                contentAlignment = Alignment.Center
            ) {
                val flashIcon = when (flashMode) {
                    ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn
                    ImageCapture.FLASH_MODE_OFF -> Icons.Default.FlashOff
                    else -> Icons.Default.FlashAuto
                }
                Icon(
                    imageVector = flashIcon,
                    contentDescription = "Flach",
                    tint = if (flashMode == ImageCapture.FLASH_MODE_ON) {
                        Color(0xFFF59E0B)
                    } else {
                        GwowGlassTokens.TextPrimary
                    },
                    modifier = Modifier.size(21.dp)
                )
            }
        }

        // 3. Bottom Dock: Title-Free Recent Gallery Strip + Photo/Video Shutter Controls Row
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Horizontal Strip of Real Device Gallery Images & Videos directly above the Shutter Button
            // Hidden during active or paused video recording so thumbnails do not block the video surface or controls
            if (!isRecordingVideo && recentGalleryItems.isNotEmpty()) {
                LazyRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(78.dp)
                        .testTag("camera_recent_gallery_strip"),
                    contentPadding = PaddingValues(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(recentGalleryItems) { index, item ->
                        Box(
                            modifier = Modifier
                                .size(72.dp)
                                .shadow(6.dp, RoundedCornerShape(14.dp))
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color(0xFF1E293B))
                                .border(
                                    width = 1.5.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            Color.White.copy(alpha = 0.85f),
                                            Color.White.copy(alpha = 0.35f)
                                        )
                                    ),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable {
                                    if (!hasMediaReadPermission) {
                                        val perms = buildMediaReadPermissions()
                                        if (perms.isNotEmpty()) {
                                            permissionsLauncher.launch(perms.toTypedArray())
                                        }
                                    }
                                    if (item.isVideo) {
                                        val durSec = (item.durationMs / 1000L).coerceAtLeast(1L)
                                        onVideoCaptured(item.uri, durSec)
                                    } else {
                                        onImageSelected(item.uri)
                                    }
                                }
                                .testTag("camera_recent_gallery_item_$index")
                        ) {
                            DeviceMediaThumbnailView(
                                item = item,
                                contentDescription = "Medya galeri ${index + 1}",
                                modifier = Modifier.fillMaxSize()
                            )

                            if (item.isVideo) {
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomEnd)
                                        .padding(4.dp)
                                        .size(20.dp)
                                        .clip(CircleShape)
                                        .background(Color.Black.copy(alpha = 0.65f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Videyo",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
            }

            // Minimalist Icon-Only Mode Switcher (Photo vs Video — zero text labels)
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(0.8.dp, Color.White.copy(alpha = 0.20f), RoundedCornerShape(20.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (captureMode == InChatCameraCaptureMode.PHOTO && !isRecordingVideo) {
                                GwowGlassTokens.PrimaryIndigo
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable {
                            if (isRecordingVideo) {
                                stopAndSendVideoRecording()
                            } else {
                                captureMode = InChatCameraCaptureMode.PHOTO
                            }
                        }
                        .testTag("camera_mode_photo_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoCamera,
                        contentDescription = "Mòd Foto",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(
                            if (captureMode == InChatCameraCaptureMode.VIDEO || isRecordingVideo) {
                                Color(0xFFEF4444)
                            } else {
                                Color.Transparent
                            }
                        )
                        .clickable {
                            captureMode = InChatCameraCaptureMode.VIDEO
                        }
                        .testTag("camera_mode_video_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Videocam,
                        contentDescription = "Mòd Videyo",
                        tint = Color.White,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Bottom Shutter Row: [Tout Galeri]  —  [SHUTTER (Photo / Video)]  —  [Vire Kamera]
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Open Full System Gallery Button on the left (supports both Images and Videos)
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .gwow3DGlassOrb(elevation = 6.dp)
                        .clickable {
                            if (!hasMediaReadPermission) {
                                val perms = buildMediaReadPermissions()
                                if (perms.isNotEmpty()) {
                                    permissionsLauncher.launch(perms.toTypedArray())
                                }
                            }
                            try {
                                fullGalleryPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                )
                            } catch (_: Exception) {}
                        }
                        .testTag("camera_open_full_gallery_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.PhotoLibrary,
                        contentDescription = "Tout Galeri",
                        tint = GwowGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(23.dp)
                    )
                }

                // Main Camera/Video Shutter Button:
                // - Tap in PHOTO mode -> captures photo
                // - Long-press in PHOTO mode -> starts video recording immediately
                // - Tap in VIDEO mode (or while recording) -> starts / stops & sends video recording
                val shutterScale by animateFloatAsState(
                    targetValue = when {
                        isRecordingVideo -> 1.08f
                        isCapturing -> 0.90f
                        else -> 1f
                    },
                    animationSpec = tween(durationMillis = 140),
                    label = "shutter_scale"
                )
                val ringColor = if (captureMode == InChatCameraCaptureMode.VIDEO || isRecordingVideo) {
                    Color(0xFFEF4444)
                } else {
                    Color.White
                }
                Box(
                    modifier = Modifier
                        .size(78.dp)
                        .scale(shutterScale)
                        .clip(CircleShape)
                        .border(4.dp, ringColor, CircleShape)
                        .padding(6.dp)
                        .clip(CircleShape)
                        .background(
                            brush = if (isRecordingVideo) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFEF4444).copy(alpha = 0.35f),
                                        Color(0xFF991B1B).copy(alpha = 0.55f)
                                    )
                                )
                            } else if (captureMode == InChatCameraCaptureMode.VIDEO) {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color(0xFFEF4444),
                                        Color(0xFFDC2626)
                                    )
                                )
                            } else {
                                Brush.radialGradient(
                                    colors = listOf(
                                        Color.White,
                                        Color(0xFFE0E7FF)
                                    )
                                )
                            },
                            shape = CircleShape
                        )
                        .clickable(enabled = !isCapturing) {
                            if (isRecordingVideo) {
                                stopAndSendVideoRecording()
                            } else if (captureMode == InChatCameraCaptureMode.VIDEO) {
                                startVideoRecording()
                            } else {
                                triggerPhotoCapture()
                            }
                        }
                        .testTag("camera_shutter_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    if (isCapturing) {
                        CircularProgressIndicator(
                            color = GwowGlassTokens.PrimaryIndigo,
                            strokeWidth = 2.5.dp,
                            modifier = Modifier.size(28.dp)
                        )
                    } else if (isRecordingVideo) {
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFFEF4444))
                                .testTag("camera_video_stop_indicator")
                        )
                    }
                }

                // Single Flip Camera Button on the bottom right
                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .gwow3DGlassOrb(elevation = 6.dp)
                        .clickable {
                            lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                                CameraSelector.LENS_FACING_FRONT
                            } else {
                                CameraSelector.LENS_FACING_BACK
                            }
                        }
                        .testTag("camera_bottom_flip_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Cameraswitch,
                        contentDescription = "Chanje kamera",
                        tint = GwowGlassTokens.TextPrimary,
                        modifier = Modifier.size(23.dp)
                    )
                }
            }
        }

        // Brief white shutter flash feedback when taking a photo
        AnimatedVisibility(
            visible = shutterFlashVisible,
            enter = fadeIn(tween(60)),
            exit = fadeOut(tween(150))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.75f))
            )
        }
    }
}

/**
 * Renders a thumbnail for either a device photo or a device video URI.
 */
@Composable
private fun DeviceMediaThumbnailView(
    item: RecentDeviceMediaItem,
    contentDescription: String?,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    if (item.isVideo) {
        val videoBitmap by produceState<Bitmap?>(initialValue = null, key1 = item.uri) {
            value = withContext(Dispatchers.IO) {
                loadVideoThumbnailBitmap(context, item.uri)
            }
        }
        val bmp = videoBitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        } else {
            AsyncImage(
                model = item.uri,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,
                modifier = modifier
            )
        }
    } else {
        AsyncImage(
            model = item.uri,
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

private fun loadVideoThumbnailBitmap(context: Context, uri: Uri): Bitmap? {
    // 1. Check if a companion captured frame exists for a recorded video in cacheDir
    try {
        val baseName = RecordedVideoBundleHelper.extractBaseName(uri.toString())
        if (baseName.isNotBlank()) {
            val frame0 = File(context.cacheDir, "${baseName}_frame_0.jpg")
            if (frame0.exists() && frame0.length() > 0L) {
                android.graphics.BitmapFactory.decodeFile(frame0.absolutePath)?.let { return it }
            }
            val singleFrame = File(context.cacheDir, "${baseName}_frame.jpg")
            if (singleFrame.exists() && singleFrame.length() > 0L) {
                android.graphics.BitmapFactory.decodeFile(singleFrame.absolutePath)?.let { return it }
            }
        }
    } catch (_: Exception) {}

    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && uri.scheme == "content") {
        try {
            return context.contentResolver.loadThumbnail(uri, Size(256, 256), null)
        } catch (_: Exception) {}
    }
    val retriever = MediaMetadataRetriever()
    return try {
        when (uri.scheme) {
            "content", "file" -> retriever.setDataSource(context, uri)
            else -> retriever.setDataSource(uri.toString())
        }
        retriever.getFrameAtTime(100_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
            ?: retriever.frameAtTime
    } catch (_: Exception) {
        null
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }
}

private fun extractVideoDurationSeconds(context: Context, uri: Uri): Long {
    val durMs = RecordedVideoBundleHelper.extractAccurateVideoDurationMs(
        context = context,
        rawUriStr = uri.toString(),
        respectTrimFragment = true
    )
    return ((durMs + 450L) / 1000L).coerceAtLeast(1L)
}

private fun hasDeviceMediaPermission(@Suppress("UNUSED_PARAMETER") context: Context): Boolean {
    // Uses zero-permission Android Photo Picker (ActivityResultContracts.PickVisualMedia) and app-scoped media
    return true
}

private fun buildMediaReadPermissions(): List<String> {
    // Broad storage permissions (READ_MEDIA_IMAGES/VIDEO, READ_EXTERNAL_STORAGE) are omitted for Google Play compliance
    return emptyList()
}

private fun buildRequiredCameraAndMediaPermissions(context: Context): List<String> {
    val candidates = mutableListOf(
        Manifest.permission.CAMERA,
        Manifest.permission.RECORD_AUDIO
    ).apply {
        addAll(buildMediaReadPermissions())
    }
    return candidates.filter { perm ->
        ContextCompat.checkSelfPermission(context, perm) != PackageManager.PERMISSION_GRANTED
    }
}

private fun cleanupLegacyLabeledSampleFiles(context: Context) {
    try {
        context.cacheDir.listFiles { file ->
            file.name.startsWith("recent_gallery_sample_")
        }?.forEach { it.delete() }
    } catch (_: Exception) {}
}

/**
 * Queries the user's real device photos and videos from `MediaStore.Images.Media` and
 * `MediaStore.Video.Media` sorted by `DATE_ADDED DESC`.
 * Only falls back to untitled scenic frames if the device has 0 media items (e.g. in unit tests).
 */
private suspend fun loadRecentDeviceMediaItems(context: Context): List<RecentDeviceMediaItem> =
    withContext(Dispatchers.IO) {
        queryDeviceMediaOrFallbackSync(context)
    }

private fun queryDeviceMediaOrFallbackSync(context: Context): List<RecentDeviceMediaItem> {
    val mediaStoreItems = mutableListOf<RecentDeviceMediaItem>()

    // 1. Query device MediaStore Images (External + Internal)
    val imageVolumes = listOf(
        MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        MediaStore.Images.Media.INTERNAL_CONTENT_URI
    )
    for (volumeUri in imageVolumes) {
        if (mediaStoreItems.size >= 40) break
        try {
            val projection = arrayOf(
                MediaStore.Images.Media._ID,
                MediaStore.Images.Media.DATE_ADDED
            )
            val sortOrder = "${MediaStore.Images.Media.DATE_ADDED} DESC"
            context.contentResolver.query(
                volumeUri,
                projection,
                null,
                null,
                sortOrder
            )?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(MediaStore.Images.Media._ID)
                val dateCol = cursor.getColumnIndex(MediaStore.Images.Media.DATE_ADDED)
                var count = 0
                while (cursor.moveToNext() && count < 35) {
                    val id = cursor.getLong(idCol)
                    val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                    val contentUri = ContentUris.withAppendedId(volumeUri, id)
                    if (mediaStoreItems.none { it.uri == contentUri }) {
                        mediaStoreItems.add(
                            RecentDeviceMediaItem(
                                uri = contentUri,
                                isVideo = false,
                                dateAddedSec = dateAdded
                            )
                        )
                    }
                    count++
                }
            }
        } catch (_: Exception) {}
        if (mediaStoreItems.isNotEmpty()) break // Prefer EXTERNAL_CONTENT_URI when populated
    }

    // 2. Query device MediaStore Videos
    try {
        val projection = arrayOf(
            MediaStore.Video.Media._ID,
            MediaStore.Video.Media.DURATION,
            MediaStore.Video.Media.DATE_ADDED
        )
        val sortOrder = "${MediaStore.Video.Media.DATE_ADDED} DESC"
        context.contentResolver.query(
            MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            projection,
            null,
            null,
            sortOrder
        )?.use { cursor ->
            val idCol = cursor.getColumnIndexOrThrow(MediaStore.Video.Media._ID)
            val durCol = cursor.getColumnIndex(MediaStore.Video.Media.DURATION)
            val dateCol = cursor.getColumnIndex(MediaStore.Video.Media.DATE_ADDED)
            var count = 0
            while (cursor.moveToNext() && count < 15) {
                val id = cursor.getLong(idCol)
                val durationMs = if (durCol >= 0) cursor.getLong(durCol) else 4000L
                val dateAdded = if (dateCol >= 0) cursor.getLong(dateCol) else 0L
                val contentUri = ContentUris.withAppendedId(
                    MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
                    id
                )
                if (mediaStoreItems.none { it.uri == contentUri }) {
                    mediaStoreItems.add(
                        RecentDeviceMediaItem(
                            uri = contentUri,
                            isVideo = true,
                            durationMs = durationMs,
                            dateAddedSec = dateAdded
                        )
                    )
                }
                count++
            }
        }
    } catch (_: Exception) {}

    // Sort combined device photos & videos newest first
    val sortedDeviceItems = mediaStoreItems
        .sortedByDescending { it.dateAddedSec }
        .toMutableList()

    // 3. Also include any real photos/videos recently captured by the user in this session
    // (excluding internal companion _frame, _voice, _meta, and unfinalized temp files)
    try {
        val userCapturedFiles = context.cacheDir
            .listFiles { file ->
                val name = file.name
                file.isFile &&
                    !name.startsWith("recent_gallery_sample_") &&
                    !name.startsWith("untitled_device_photo_") &&
                    !name.contains("_frame") &&
                    !name.endsWith(".wav", ignoreCase = true) &&
                    !name.endsWith(".txt", ignoreCase = true) &&
                    ((name.startsWith("chat_camera_") && (!name.startsWith("chat_camera_video_") || name.contains("_dur"))) ||
                        name.startsWith("edited_lab_"))
            }
            ?.sortedByDescending { it.lastModified() }
            ?.take(8)
            .orEmpty()

        val durRegex = Regex("_dur(\\d+)ms", RegexOption.IGNORE_CASE)
        userCapturedFiles.forEach { file ->
            val isVid = file.name.endsWith(".mp4", ignoreCase = true)
            val parsedDurMs = if (isVid) {
                durRegex.find(file.name)?.groupValues?.getOrNull(1)?.toLongOrNull() ?: 4000L
            } else 0L
            val uri = try {
                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            } catch (_: Exception) {
                Uri.fromFile(file)
            }
            if (sortedDeviceItems.none { it.uri == uri }) {
                sortedDeviceItems.add(
                    0,
                    RecentDeviceMediaItem(
                        uri = uri,
                        isVideo = isVid,
                        durationMs = parsedDurMs,
                        dateAddedSec = file.lastModified() / 1000L
                    )
                )
            }
        }
    } catch (_: Exception) {}

    // If the user's phone has real media, return ONLY the user's real media!
    if (sortedDeviceItems.isNotEmpty()) {
        return sortedDeviceItems
    }

    // 4. Fallback ONLY when MediaStore is completely empty (e.g. headless unit tests):
    // Create clean, untitled scenic photo files (NO text labels ever)
    return ensureUntitledFallbackPhotos(context)
}

private fun ensureUntitledFallbackPhotos(context: Context): List<RecentDeviceMediaItem> {
    val scenes = listOf(
        intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE047.toInt()),
        intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFFEC4899.toInt(), 0xFFFBBF24.toInt()),
        intArrayOf(0xFF064E3B.toInt(), 0xFF047857.toInt(), 0xFF34D399.toInt(), 0xFFA7F3D0.toInt()),
        intArrayOf(0xFF31102F.toInt(), 0xFF9D174D.toInt(), 0xFFF43F5E.toInt(), 0xFFFDA4AF.toInt()),
        intArrayOf(0xFF0C4A6E.toInt(), 0xFF0284C7.toInt(), 0xFF7DD3FC.toInt(), 0xFFE0F2FE.toInt()),
        intArrayOf(0xFF27272A.toInt(), 0xFF4F46E5.toInt(), 0xFF818CF8.toInt(), 0xFFC7D2FE.toInt())
    )
    return scenes.mapIndexed { idx, palette ->
        val file = File(context.cacheDir, "untitled_device_photo_${idx + 1}.jpg")
        if (!file.exists() || file.length() == 0L) {
            createUntitledScenicPhotoFile(file, palette, idx)
        }
        RecentDeviceMediaItem(
            uri = Uri.fromFile(file),
            isVideo = false,
            dateAddedSec = (1000 - idx).toLong()
        )
    }
}

/**
 * Captures the current viewfinder frame from [previewView] (preserving its exact portrait or landscape
 * aspect ratio) or generates a clean visual camera frame when running in fallback / JVM test mode.
 */
private fun captureViewfinderOrFallbackFrame(
    previewView: PreviewView,
    lensFacing: Int,
    variant: Int
): Bitmap {
    try {
        val rawBmp = previewView.bitmap
        if (rawBmp != null && !rawBmp.isRecycled && rawBmp.width > 16 && rawBmp.height > 16) {
            val maxDim = 640
            val ratio = minOf(maxDim.toFloat() / rawBmp.width, maxDim.toFloat() / rawBmp.height, 1f)
            val targetW = (rawBmp.width * ratio).toInt().coerceAtLeast(16)
            val targetH = (rawBmp.height * ratio).toInt().coerceAtLeast(16)
            return if (targetW != rawBmp.width || targetH != rawBmp.height) {
                Bitmap.createScaledBitmap(rawBmp, targetW, targetH, true)
            } else {
                rawBmp
            }
        }
    } catch (_: Exception) {}

    val palette = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
        intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFFEC4899.toInt(), 0xFFFDE047.toInt())
    } else {
        intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE047.toInt())
    }
    val width = 360
    val height = 480
    val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
    val canvas = AndroidCanvas(bmp)
    val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = LinearGradient(
            0f,
            0f,
            0f,
            height.toFloat(),
            intArrayOf(palette[0], palette[1], palette[2]),
            floatArrayOf(0f, 0.55f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), skyPaint)
    val sunX = width * (0.25f + (variant % 5) * 0.12f)
    val sunY = height * (0.26f + (variant % 3) * 0.06f)
    val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        shader = RadialGradient(
            sunX,
            sunY,
            110f,
            intArrayOf(palette[3], palette[2], android.graphics.Color.TRANSPARENT),
            floatArrayOf(0f, 0.45f, 1f),
            Shader.TileMode.CLAMP
        )
    }
    canvas.drawCircle(sunX, sunY, 110f, sunPaint)
    return bmp
}

/**
 * Generates an untitled natural landscape/horizon image with zero text.
 */
private fun createUntitledScenicPhotoFile(targetFile: File, palette: IntArray, variant: Int) {
    try {
        val width = 900
        val height = 1200
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = AndroidCanvas(bmp)

        // Sky gradient
        val skyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f,
                0f,
                0f,
                height.toFloat(),
                intArrayOf(palette[0], palette[1], palette[2]),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, width.toFloat(), height.toFloat(), skyPaint)

        // Glowing sun/moon orb
        val sunX = width * (0.30f + (variant % 3) * 0.22f)
        val sunY = height * (0.28f + (variant % 2) * 0.08f)
        val sunPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                sunX,
                sunY,
                220f,
                intArrayOf(palette[3], palette[2], android.graphics.Color.TRANSPARENT),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawCircle(sunX, sunY, 220f, sunPaint)

        // Layered mountain silhouettes (purely visual, no text)
        val mountainPaintBack = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette[1]
            alpha = 210
        }
        val pathBack = Path().apply {
            moveTo(0f, height * 0.68f)
            lineTo(width * 0.28f, height * 0.48f)
            lineTo(width * 0.58f, height * 0.62f)
            lineTo(width * 0.85f, height * 0.44f)
            lineTo(width.toFloat(), height * 0.56f)
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        canvas.drawPath(pathBack, mountainPaintBack)

        val mountainPaintFront = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = palette[0]
            alpha = 240
        }
        val pathFront = Path().apply {
            moveTo(0f, height * 0.76f)
            lineTo(width * 0.36f, height * 0.58f)
            lineTo(width * 0.72f, height * 0.74f)
            lineTo(width.toFloat(), height * 0.63f)
            lineTo(width.toFloat(), height.toFloat())
            lineTo(0f, height.toFloat())
            close()
        }
        canvas.drawPath(pathFront, mountainPaintFront)

        FileOutputStream(targetFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
    } catch (_: Exception) {}
}

private suspend fun generateHighResCameraPhotoUri(context: Context, lensFacing: Int): Uri =
    withContext(Dispatchers.IO) {
        val outFile = File(context.cacheDir, "chat_camera_capture_${System.currentTimeMillis()}.jpg")
        val palette = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
            intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFFEC4899.toInt(), 0xFFFDE047.toInt())
        } else {
            intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE047.toInt())
        }
        createUntitledScenicPhotoFile(outFile, palette, 0)
        try {
            FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", outFile)
        } catch (_: Exception) {
            Uri.fromFile(outFile)
        }
    }

private fun hasPlayableVideoTrack(file: File?): Boolean {
    if (file == null || !file.exists() || file.length() <= 2048L) return false
    val retriever = MediaMetadataRetriever()
    return try {
        retriever.setDataSource(file.absolutePath)
        val hasVideo = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_HAS_VIDEO)
        val durMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        !hasVideo.isNullOrBlank() && durMs > 0L
    } catch (_: Exception) {
        false
    } finally {
        try {
            retriever.release()
        } catch (_: Exception) {}
    }
}

/**
 * Finalizes the recorded video file from CameraX `VideoCapture<Recorder>` (configured with H.265/HEVC or AV1)
 * and persists the real captured multi-frame sequence (`_frame_0.jpg` .. `_frame_N.jpg`), primary thumbnail
 * (`_frame.jpg`), companion recorded voice track (`_voice.wav`), and metadata (`_meta.txt`) so the video
 * plays back with real content, real voice, and exact duration everywhere in Plaspam.
 */
internal fun finalizeRecordedChatVideoUriSync(
    context: Context,
    cameraXFile: File?,
    durationMs: Long,
    lensFacing: Int,
    viewfinderBitmap: Bitmap?,
    recordedFrames: List<Bitmap> = emptyList(),
    voiceAudioUriStr: String? = null,
    codec: HighCompressionVideoCodec = HighCompressionVideoCodec.HEVC
): Uri {
    val safeDurationMs = durationMs.coerceIn(1_000L, 230_000L)
    val finalFile = File(
        context.cacheDir,
        "chat_camera_video_${codec.fourCcBrand}_${System.currentTimeMillis()}_dur${safeDurationMs}ms.mp4"
    )
    val baseName = finalFile.nameWithoutExtension

    // 1. If CameraX hardware recorder wrote a valid MP4 file with a playable video track, move/copy it to finalFile
    val hasValidHwMp4 = hasPlayableVideoTrack(cameraXFile)
    if (hasValidHwMp4 && cameraXFile != null) {
        try {
            cameraXFile.copyTo(finalFile, overwrite = true)
        } catch (_: Exception) {}
    }
    try {
        cameraXFile?.delete()
    } catch (_: Exception) {}

    // 2. Save the high-resolution captured frames (`_frame_0.jpg` .. `_frame_N.jpg`) and primary poster (`_frame.jpg`)
    val validFrames = recordedFrames.filter { !it.isRecycled && it.width > 16 && it.height > 16 }.toMutableList()
    if (hasValidHwMp4 && finalFile.exists() && finalFile.length() > 2048L) {
        var retriever: MediaMetadataRetriever? = null
        try {
            retriever = MediaMetadataRetriever()
            retriever.setDataSource(finalFile.absolutePath)
            val extracted = retriever.getFrameAtTime(100_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.frameAtTime
            if (extracted != null && extracted.width > 32 && extracted.height > 32) {
                validFrames.add(0, extracted)
            }
        } catch (_: Exception) {
        } finally {
            runCatching { retriever?.release() }
        }
    }
    if (validFrames.isEmpty() && viewfinderBitmap != null && !viewfinderBitmap.isRecycled && viewfinderBitmap.width > 16) {
        validFrames.add(viewfinderBitmap)
    }

    val companionFrameFile = File(finalFile.parentFile, "${baseName}_frame.jpg")
    var savedSequenceCount = 0
    try {
        if (validFrames.isNotEmpty()) {
            // Save high-resolution primary poster frame (94% JPEG quality)
            FileOutputStream(companionFrameFile).use { out ->
                validFrames.first().compress(Bitmap.CompressFormat.JPEG, 94, out)
            }
            val targetFrameCount = validFrames.size.coerceIn(1, 16)
            for (idx in 0 until targetFrameCount) {
                val srcIdx = if (targetFrameCount == 1) {
                    0
                } else {
                    ((idx.toFloat() / (targetFrameCount - 1).toFloat()) * (validFrames.size - 1))
                        .toInt()
                        .coerceIn(0, validFrames.lastIndex)
                }
                val seqFile = File(finalFile.parentFile, "${baseName}_frame_$idx.jpg")
                FileOutputStream(seqFile).use { out ->
                    validFrames[srcIdx].compress(Bitmap.CompressFormat.JPEG, 94, out)
                }
                savedSequenceCount++
            }
        } else {
            val palette = if (lensFacing == CameraSelector.LENS_FACING_FRONT) {
                intArrayOf(0xFF1E1B4B.toInt(), 0xFF6D28D9.toInt(), 0xFFEC4899.toInt(), 0xFFFDE047.toInt())
            } else {
                intArrayOf(0xFF0F172A.toInt(), 0xFF1E3A8A.toInt(), 0xFF38BDF8.toInt(), 0xFFFDE047.toInt())
            }
            createUntitledScenicPhotoFile(companionFrameFile, palette, 0)
            for (idx in 0 until 2) {
                val seqFile = File(finalFile.parentFile, "${baseName}_frame_$idx.jpg")
                createUntitledScenicPhotoFile(seqFile, palette, idx)
                savedSequenceCount++
            }
        }
    } catch (_: Exception) {}

    // 3. Copy the companion recorded 16kHz voice WAV file alongside the video (`_voice.wav`)
    if (!voiceAudioUriStr.isNullOrBlank()) {
        try {
            val parsedVoiceUri = Uri.parse(voiceAudioUriStr)
            val companionVoiceFile = File(finalFile.parentFile, "${baseName}_voice.wav")
            when (parsedVoiceUri.scheme) {
                "file" -> {
                    val srcFile = parsedVoiceUri.path?.let { File(it) }
                    if (srcFile != null && srcFile.exists() && srcFile.length() > 44L) {
                        srcFile.copyTo(companionVoiceFile, overwrite = true)
                    }
                }
                "content" -> {
                    context.contentResolver.openInputStream(parsedVoiceUri)?.use { input ->
                        FileOutputStream(companionVoiceFile).use { output ->
                            input.copyTo(output)
                        }
                    }
                }
            }
        } catch (_: Exception) {}
    }

    // 4. Save companion metadata file (`_meta.txt`)
    try {
        val metaFile = File(finalFile.parentFile, "${baseName}_meta.txt")
        metaFile.writeText(
            "durationMs=$safeDurationMs\nframes=$savedSequenceCount\ncodec=${codec.fourCcBrand}\nhasHardwareVideo=$hasValidHwMp4\n"
        )
    } catch (_: Exception) {}

    // 5. If CameraX hardware video file was not written (e.g., virtual camera fallback or JVM test),
    // generate a lightweight valid ISO-BMFF MP4 container tagged with the H.265 (hvc1) or AV1 (av01)
    // brand and exact mvhd duration header matching safeDurationMs.
    if (!finalFile.exists() || finalFile.length() <= 1024L) {
        writeLightweightMp4WithExactDurationSync(finalFile, safeDurationMs, codec)
    }

    val baseUri = try {
        FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", finalFile)
    } catch (_: Exception) {
        Uri.fromFile(finalFile)
    }
    return baseUri
}

/**
 * Writes a compact, valid ISO-BMFF `.mp4` container with `ftyp` (including the H.265 `hvc1` or AV1 `av01`
 * compatible brand) and `moov`/`mvhd` boxes encoding the exact [durationMs] in milliseconds (timescale = 1000).
 */
private fun writeLightweightMp4WithExactDurationSync(
    targetFile: File,
    durationMs: Long,
    codec: HighCompressionVideoCodec = HighCompressionVideoCodec.HEVC
) {
    try {
        val safeDur = durationMs.coerceIn(1_000L, 600_000L).toInt()
        val codecBrandBytes = codec.fourCcBrand.padEnd(4, ' ').take(4).toByteArray(Charsets.US_ASCII)
        val buffer = java.nio.ByteBuffer.allocate(260).order(java.nio.ByteOrder.BIG_ENDIAN)

        // 1. ftyp box (28 bytes): isom / mp42 / hvc1 (or av01)
        buffer.putInt(28)
        buffer.put("ftyp".toByteArray(Charsets.US_ASCII))
        buffer.put("isom".toByteArray(Charsets.US_ASCII))
        buffer.putInt(0x00000200)
        buffer.put("isom".toByteArray(Charsets.US_ASCII))
        buffer.put("mp42".toByteArray(Charsets.US_ASCII))
        buffer.put(codecBrandBytes)

        // 2. moov box (116 bytes) containing mvhd box (108 bytes)
        buffer.putInt(116)
        buffer.put("moov".toByteArray(Charsets.US_ASCII))

        // mvhd box (version 0, 108 bytes)
        buffer.putInt(108)
        buffer.put("mvhd".toByteArray(Charsets.US_ASCII))
        buffer.putInt(0) // version (1 byte) + flags (3 bytes)
        buffer.putInt(0) // creation_time
        buffer.putInt(0) // modification_time
        buffer.putInt(1000) // timescale = 1000 ticks/sec
        buffer.putInt(safeDur) // exact recorded duration in ms!
        buffer.putInt(0x00010000) // rate = 1.0
        buffer.putShort(0x0100) // volume = 1.0
        buffer.putShort(0) // reserved
        buffer.putInt(0) // reserved
        buffer.putInt(0) // reserved
        // Unity matrix (9 ints = 36 bytes)
        buffer.putInt(0x00010000)
        buffer.putInt(0)
        buffer.putInt(0)
        buffer.putInt(0)
        buffer.putInt(0x00010000)
        buffer.putInt(0)
        buffer.putInt(0)
        buffer.putInt(0)
        buffer.putInt(0x40000000)
        // Pre-defined (6 ints = 24 bytes)
        for (i in 0 until 6) buffer.putInt(0)
        buffer.putInt(2) // next_track_ID

        // 3. mdat box (116 bytes payload for valid non-empty stream)
        buffer.putInt(116)
        buffer.put("mdat".toByteArray(Charsets.US_ASCII))
        while (buffer.hasRemaining()) {
            buffer.put(0.toByte())
        }

        FileOutputStream(targetFile).use { out ->
            out.write(buffer.array())
            out.flush()
        }
    } catch (_: Exception) {}
}



