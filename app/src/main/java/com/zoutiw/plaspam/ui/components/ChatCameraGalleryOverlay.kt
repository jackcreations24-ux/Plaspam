package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.view.PreviewView
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.launch
import java.io.File

/**
 * Reusable full-screen general camera dialog usable from Posts, Statuses, and Chats.
 */
@Composable
fun FullScreenPlaspamCameraDialog(
    onDismiss: () -> Unit,
    onImageSelected: (Uri) -> Unit,
    onVideoCaptured: (Uri, Long) -> Unit = { uri, _ -> onImageSelected(uri) }
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ChatCameraGalleryOverlay(
            onDismiss = onDismiss,
            onImageSelected = onImageSelected,
            onVideoCaptured = onVideoCaptured,
            modifier = Modifier.fillMaxSize()
        )
    }
}

/**
 * Full-screen In-Chat Camera & Video Overlay using CameraX capture and Android Photo Picker (`PickVisualMedia`).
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
        mutableStateOf(RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA))
    }
    var hasAudioPermission by remember {
        mutableStateOf(RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO))
    }
    var hasPromptedCamera by remember { mutableStateOf(false) }
    var hasPromptedAudio by remember { mutableStateOf(false) }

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
    var cameraNoticeMessage by remember { mutableStateOf<String?>(null) }

    val imageCaptureRef = remember { mutableStateOf<ImageCapture?>(null) }
    val videoCaptureRef = remember { mutableStateOf<VideoCapture<Recorder>?>(null) }
    val activeRecordingRef = remember { mutableStateOf<Recording?>(null) }
    val activeVideoOutputFileRef = remember { mutableStateOf<File?>(null) }
    val recordingFinalizeDeferredRef = remember { mutableStateOf<CompletableDeferred<File?>?>(null) }
    val recordedVideoFrames = remember { mutableStateListOf<Bitmap>() }
    val companionVoiceSession = rememberChatVoiceRecorderSession()

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val recentGalleryItems = remember {
        cleanupLegacyTestCameraFiles(context)
        mutableStateListOf<RecentDeviceMediaItem>().apply {
            addAll(queryRealDeviceMediaSync(context))
        }
    }

    val refreshDeviceGallery: () -> Unit = {
        coroutineScope.launch {
            val loaded = loadRecentDeviceMediaItems(context)
            recentGalleryItems.clear()
            recentGalleryItems.addAll(loaded)
        }
    }

    val fullGalleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION)
            } catch (_: Exception) {}
            val mimeType = context.contentResolver.getType(uri).orEmpty()
            if (mimeType.startsWith("video/", ignoreCase = true)) {
                onVideoCaptured(uri, extractVideoDurationSeconds(context, uri))
            } else {
                onImageSelected(uri)
            }
        }
    }

    val permissionsLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { grantResults ->
        val camGranted = grantResults[Manifest.permission.CAMERA]
            ?: RuntimePermissionUtils.hasPermission(context, Manifest.permission.CAMERA)
        hasCameraPermission = camGranted
        if (camGranted) cameraFallbackMode = false

        val micGranted = grantResults[Manifest.permission.RECORD_AUDIO]
            ?: RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
        hasAudioPermission = micGranted

        val camPermDeniedPermanently = grantResults.containsKey(Manifest.permission.CAMERA) && !camGranted &&
            RuntimePermissionUtils.isPermissionPermanentlyDenied(context, Manifest.permission.CAMERA, hasPromptedCamera)
        val micPermDeniedPermanently = grantResults.containsKey(Manifest.permission.RECORD_AUDIO) && !micGranted &&
            RuntimePermissionUtils.isPermissionPermanentlyDenied(context, Manifest.permission.RECORD_AUDIO, hasPromptedAudio)

        cameraNoticeMessage = when {
            camPermDeniedPermanently -> "Otorizasyon kamera bloke. Peze Aktive Kamera pou ouvè Paramèt."
            grantResults.containsKey(Manifest.permission.CAMERA) && !camGranted ->
                "Otorizasyon kamera refize. Peze Aktive Kamera oswa chwazi nan galri a."
            micPermDeniedPermanently -> "Otorizasyon mikwo bloke nan Paramèt. Videyo ap anrejistre san son."
            grantResults.containsKey(Manifest.permission.RECORD_AUDIO) && !micGranted ->
                "Otorizasyon mikwo refize. Videyo ap anrejistre san son."
            else -> null
        }

        if (micGranted && isRecordingVideo) {
            companionVoiceSession.startHardwareMicCaptureIfPermitted()
        }
        refreshDeviceGallery()
    }

    val requestChatCameraPermissionsSafely: (List<String>) -> Unit = { perms ->
        val missing = perms.filterNot { RuntimePermissionUtils.hasPermission(context, it) }
        if (missing.isNotEmpty()) {
            val allPermanentlyDenied = missing.all { perm ->
                val prompted = when (perm) {
                    Manifest.permission.CAMERA -> hasPromptedCamera
                    Manifest.permission.RECORD_AUDIO -> hasPromptedAudio
                    else -> false
                }
                RuntimePermissionUtils.isPermissionPermanentlyDenied(context, perm, prompted)
            }
            if (allPermanentlyDenied) {
                RuntimePermissionUtils.openAppPermissionSettings(context)
                cameraNoticeMessage = "Otorize kamera/mikwo nan Paramèt telefòn nan."
            } else {
                if (Manifest.permission.CAMERA in missing) hasPromptedCamera = true
                if (Manifest.permission.RECORD_AUDIO in missing) hasPromptedAudio = true
                try {
                    permissionsLauncher.launch(missing.toTypedArray())
                } catch (_: Exception) {
                    cameraNoticeMessage = "Otorizasyon kamera nesesè pou pran foto oswa videyo."
                }
            }
        }
    }

    ChatCameraLifecycleAndRecordingEffects(
        context = context,
        lifecycleOwner = lifecycleOwner,
        previewView = previewView,
        hasCameraPermission = hasCameraPermission,
        hasAudioPermission = hasAudioPermission,
        lensFacing = lensFacing,
        flashMode = flashMode,
        activeVideoCodec = activeVideoCodec,
        isRecordingVideo = isRecordingVideo,
        recordedVideoFrames = recordedVideoFrames,
        companionVoiceSession = companionVoiceSession,
        imageCaptureRef = imageCaptureRef,
        videoCaptureRef = videoCaptureRef,
        activeRecordingRef = activeRecordingRef,
        refreshDeviceGallery = refreshDeviceGallery,
        onPermissionResumeUpdate = { camNow, audioNow, gainedCamera ->
            hasCameraPermission = camNow
            hasAudioPermission = audioNow
            if (gainedCamera) {
                cameraFallbackMode = false
                cameraNoticeMessage = null
            } else if (camNow && audioNow) {
                cameraNoticeMessage = null
            }
        },
        onCameraBound = {
            cameraReady = true
            cameraFallbackMode = false
        },
        onCameraFallback = {
            cameraFallbackMode = true
            cameraReady = false
        },
        onRecordingTick = { deltaMs ->
            recordingElapsedMs += deltaMs
            recordingSeconds = recordingElapsedMs / 1000L
        }
    )

    val startVideoRecording: () -> Unit = {
        executeStartChatVideoRecording(
            context = context,
            isRecordingVideo = isRecordingVideo,
            isCapturing = isCapturing,
            hasCameraPermission = hasCameraPermission,
            hasAudioPermission = hasAudioPermission,
            cameraReady = cameraReady,
            cameraFallbackMode = cameraFallbackMode,
            videoCaptureInstance = videoCaptureRef.value,
            previewView = previewView,
            activeVideoCodec = activeVideoCodec,
            recordedVideoFrames = recordedVideoFrames,
            companionVoiceSession = companionVoiceSession,
            activeRecordingRef = activeRecordingRef,
            activeVideoOutputFileRef = activeVideoOutputFileRef,
            recordingFinalizeDeferredRef = recordingFinalizeDeferredRef,
            onCaptureModeVideo = { captureMode = InChatCameraCaptureMode.VIDEO },
            onRequestPermissions = requestChatCameraPermissionsSafely,
            onSetNotice = { cameraNoticeMessage = it },
            onResetRecordingStats = {
                recordingSeconds = 0L
                recordingElapsedMs = 0L
                recordedBytesCount = 0L
            },
            onSetRecording = { isRecordingVideo = it },
            onUpdateAudioPermission = { hasAudioPermission = it },
            onHardwareProgress = { hwDurMs, bytesRecorded ->
                if (hwDurMs > recordingElapsedMs) {
                    recordingElapsedMs = hwDurMs
                    recordingSeconds = hwDurMs / 1000L
                }
                recordedBytesCount = bytesRecorded
            }
        )
    }

    val stopAndSendVideoRecording: () -> Unit = {
        executeStopAndSendChatVideoRecording(
            context = context,
            coroutineScope = coroutineScope,
            isRecordingVideo = isRecordingVideo,
            recordingElapsedMs = recordingElapsedMs,
            recordingSeconds = recordingSeconds,
            lensFacing = lensFacing,
            activeVideoCodec = activeVideoCodec,
            previewView = previewView,
            recordedVideoFrames = recordedVideoFrames,
            companionVoiceSession = companionVoiceSession,
            activeRecordingRef = activeRecordingRef,
            activeVideoOutputFileRef = activeVideoOutputFileRef,
            recordingFinalizeDeferredRef = recordingFinalizeDeferredRef,
            onStopRecordingFlag = { isRecordingVideo = false },
            onVideoCaptured = onVideoCaptured
        )
    }

    val capturePhotoNow: () -> Unit = {
        executeChatPhotoCapture(
            context = context,
            coroutineScope = coroutineScope,
            isCapturing = isCapturing,
            isRecordingVideo = isRecordingVideo,
            hasCameraPermission = hasCameraPermission,
            cameraReady = cameraReady,
            cameraFallbackMode = cameraFallbackMode,
            captureInstance = imageCaptureRef.value,
            onRequestPermissions = requestChatCameraPermissionsSafely,
            onSetNotice = { cameraNoticeMessage = it },
            onSetCapturing = { isCapturing = it },
            onSetShutterFlash = { shutterFlashVisible = it },
            onImageSelected = onImageSelected
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .testTag("chat_camera_gallery_overlay_root")
    ) {
        ChatCameraViewfinderSurface(
            hasCameraPermission = hasCameraPermission,
            cameraFallbackMode = cameraFallbackMode,
            previewView = previewView,
            cameraNoticeMessage = cameraNoticeMessage,
            onRequestCameraPermission = {
                requestChatCameraPermissionsSafely(listOf(Manifest.permission.CAMERA))
            }
        )

        if (shutterFlashVisible) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.White.copy(alpha = 0.65f))
            )
        }

        ChatCameraTopControlsBar(
            isRecordingVideo = isRecordingVideo,
            captureMode = captureMode,
            recordingElapsedMs = recordingElapsedMs,
            recordingSeconds = recordingSeconds,
            recordedBytesCount = recordedBytesCount,
            activeVideoCodec = activeVideoCodec,
            flashMode = flashMode,
            onCloseClick = {
                if (isRecordingVideo) stopAndSendVideoRecording() else onDismiss()
            },
            onCycleFlashMode = {
                flashMode = when (flashMode) {
                    ImageCapture.FLASH_MODE_AUTO -> ImageCapture.FLASH_MODE_ON
                    ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_OFF
                    else -> ImageCapture.FLASH_MODE_AUTO
                }
                imageCaptureRef.value?.flashMode = flashMode
            }
        )

        ChatCameraBottomDock(
            isRecordingVideo = isRecordingVideo,
            isCapturing = isCapturing,
            hasCameraPermission = hasCameraPermission,
            captureMode = captureMode,
            recentGalleryItems = recentGalleryItems,
            onGalleryItemSelected = { item ->
                if (item.isVideo) {
                    onVideoCaptured(item.uri, (item.durationMs / 1000L).coerceAtLeast(1L))
                } else {
                    onImageSelected(item.uri)
                }
            },
            onOpenFullGallery = {
                fullGalleryPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                )
            },
            onSelectPhotoMode = { if (!isRecordingVideo) captureMode = InChatCameraCaptureMode.PHOTO },
            onSelectVideoMode = { if (!isRecordingVideo) captureMode = InChatCameraCaptureMode.VIDEO },
            onShutterClick = {
                if (captureMode == InChatCameraCaptureMode.VIDEO) {
                    if (isRecordingVideo) stopAndSendVideoRecording() else startVideoRecording()
                } else {
                    capturePhotoNow()
                }
            },
            onFlipCamera = {
                if (!isRecordingVideo) {
                    lensFacing = if (lensFacing == CameraSelector.LENS_FACING_BACK) {
                        CameraSelector.LENS_FACING_FRONT
                    } else {
                        CameraSelector.LENS_FACING_BACK
                    }
                }
            }
        )
    }
}


