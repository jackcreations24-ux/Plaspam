package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.content.Context
import android.net.Uri
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshots.SnapshotStateList
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import com.zoutiw.plaspam.util.LocalAudioLibraryHelper
import com.zoutiw.plaspam.util.LocalAudioTrack
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

internal data class CreateStatusMediaLaunchers(
    val audioPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    val micPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    val mediaPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, Uri?>,
    val localAudioPickerLauncher: ManagedActivityResultLauncher<String, Uri?>
)

@Composable
internal fun CreateStatusLifecycleAndVoiceEffects(
    context: Context,
    lifecycleOwner: LifecycleOwner,
    hasAudioPermission: Boolean,
    audioLibraryRefreshNonce: Int,
    voiceSession: ChatVoiceRecorderSession,
    isVoiceCapturing: Boolean,
    onUpdateAudioPermission: (Boolean) -> Unit,
    onBumpAudioLibraryNonce: () -> Unit,
    onUpdateMicPermission: (Boolean) -> Unit,
    onSetLoadingDeviceAudio: (Boolean) -> Unit,
    onSetDeviceAudioTracks: (List<LocalAudioTrack>) -> Unit,
    onSetRecordedVoiceSeconds: (Int) -> Unit,
    onSetRecordedVoiceFileUri: (String?) -> Unit,
    onSmartGestureHint: (String) -> Unit
) {
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                val nowAudio = LocalAudioLibraryHelper.hasAudioLibraryPermission(context)
                if (nowAudio != hasAudioPermission) {
                    onUpdateAudioPermission(nowAudio)
                    onBumpAudioLibraryNonce()
                }
                onUpdateMicPermission(RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO))
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(hasAudioPermission, audioLibraryRefreshNonce) {
        if (hasAudioPermission) {
            onSetLoadingDeviceAudio(true)
            val tracks = withContext(Dispatchers.IO) { LocalAudioLibraryHelper.queryDeviceAudioTracks(context) }
            onSetDeviceAudioTracks(tracks)
            onSetLoadingDeviceAudio(false)
        } else {
            onSetDeviceAudioTracks(emptyList())
            onSetLoadingDeviceAudio(false)
        }
    }

    LaunchedEffect(voiceSession.phase) {
        if (isVoiceCapturing) {
            var tick = 0
            while (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
                voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING
            ) {
                delay(100L)
                tick++
                voiceSession.tickRecordingStep(100L, tick)
                onSetRecordedVoiceSeconds((voiceSession.elapsedMillis / 1000L).toInt())
                if (voiceSession.elapsedMillis >= 60_000L) {
                    voiceSession.pauseRecording()
                    onSetRecordedVoiceFileUri(
                        runCatching {
                            Uri.fromFile(voiceSession.ensurePlayablePreviewFileReady()).toString()
                        }.getOrNull()
                    )
                    onSmartGestureHint("✅ Anrejistreman max 60s konplete")
                    break
                }
            }
        }
    }

    LaunchedEffect(voiceSession.isPreviewPlaying) {
        while (voiceSession.isPreviewPlaying) {
            delay(50L)
            voiceSession.updatePreviewProgressTick(50L)
        }
    }
}

@Composable
internal fun rememberCreateStatusMediaLaunchers(
    context: Context,
    coroutineScope: CoroutineScope,
    voiceSession: ChatVoiceRecorderSession,
    audioController: StatusPreviewAudioController,
    customPickedAudioTracks: SnapshotStateList<LocalAudioTrack>,
    getVoicePickContextIsVoiceTab: () -> Boolean,
    onResetVoicePickContext: () -> Unit,
    onAudioPermissionResult: (Boolean) -> Unit,
    onMicPermissionResult: (Boolean) -> Unit,
    onMediaPicked: (localUri: String, isVideo: Boolean) -> Unit,
    onAudioTrackPicked: (LocalAudioTrack, Boolean) -> Unit
): CreateStatusMediaLaunchers {
    val audioPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        onAudioPermissionResult(granted || LocalAudioLibraryHelper.hasAudioLibraryPermission(context))
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val hasMic = granted || RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO)
        if (hasMic) {
            audioController.stop()
            voiceSession.startRecording(initialLocked = true)
        }
        onMicPermissionResult(hasMic)
    }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val mime = context.contentResolver.getType(uri) ?: ""
            val isVid = mime.startsWith("video") || isStatusVideoMediaUrl(uri.toString(), "")
            coroutineScope.launch {
                val localUriStr = withContext(Dispatchers.IO) { copyPickerUriToInternalStorage(context, uri, isVid) }
                onMediaPicked(localUriStr, isVid)
            }
        }
    }

    val localAudioPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val resolvedTrack = withContext(Dispatchers.IO) {
                    val info = LocalAudioLibraryHelper.resolveAudioTrackFromUri(context, uri)
                    val persisted = LocalAudioLibraryHelper.persistAudioUriToInternalStorage(
                        context = context,
                        rawUri = info.contentUri,
                        prefix = "status_picked_audio"
                    )
                    info.copy(contentUri = persisted)
                }
                customPickedAudioTracks.removeAll { it.contentUri == resolvedTrack.contentUri }
                customPickedAudioTracks.add(0, resolvedTrack)
                onAudioTrackPicked(resolvedTrack, getVoicePickContextIsVoiceTab())
                onResetVoicePickContext()
            }
        } else {
            onResetVoicePickContext()
        }
    }

    return CreateStatusMediaLaunchers(
        audioPermissionLauncher = audioPermissionLauncher,
        micPermissionLauncher = micPermissionLauncher,
        mediaPickerLauncher = mediaPickerLauncher,
        localAudioPickerLauncher = localAudioPickerLauncher
    )
}
