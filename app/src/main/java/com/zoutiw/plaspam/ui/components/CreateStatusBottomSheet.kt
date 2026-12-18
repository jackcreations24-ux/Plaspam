package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.ui.theme.PlaspamCyanAccent
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamIndigoPrimary
import com.zoutiw.plaspam.util.LocalAudioLibraryHelper
import com.zoutiw.plaspam.util.LocalAudioTrack
import com.zoutiw.plaspam.util.RuntimePermissionUtils
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateStatusBottomSheet(
    currentUser: User,
    onDismiss: () -> Unit,
    onPostStatus: (StatusSubmissionPayload) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val coroutineScope = rememberCoroutineScope()
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f

    var selectedMode by remember { mutableStateOf("TEXT") }
    var content by remember { mutableStateOf("") }
    var selectedGradientIndex by remember { mutableIntStateOf(0) }
    var smartTagFilterMode by remember { mutableIntStateOf(0) }
    var selectedMediaUrl by remember { mutableStateOf<String?>(null) }
    var selectedMediaType by remember { mutableStateOf("PHOTO") }
    var activeEditingImageUri by remember { mutableStateOf<Uri?>(null) }
    var activeEditingVideoUri by remember { mutableStateOf<Uri?>(null) }

    var selectedAudioTrack by remember { mutableStateOf("") }
    var selectedAudioTrackUri by remember { mutableStateOf<String?>(null) }

    var hasAudioPermission by remember { mutableStateOf(LocalAudioLibraryHelper.hasAudioLibraryPermission(context)) }
    var hasRequestedAudioPermission by remember { mutableStateOf(false) }
    var deviceAudioTracks by remember { mutableStateOf<List<LocalAudioTrack>>(emptyList()) }
    val customPickedAudioTracks = remember { mutableStateListOf<LocalAudioTrack>() }
    var isLoadingDeviceAudio by remember { mutableStateOf(false) }
    var audioLibraryRefreshNonce by remember { mutableIntStateOf(0) }
    var audioSearchQuery by remember { mutableStateOf("") }

    var fontStyleIndex by remember { mutableIntStateOf(0) }
    var textAlignIndex by remember { mutableIntStateOf(0) }

    var showAttachmentPanel by remember { mutableStateOf(false) }
    var attachmentTabIndex by remember { mutableIntStateOf(0) }
    var attachmentPanelBounds by remember { mutableStateOf<Rect?>(null) }
    var attachmentToggleBounds by remember { mutableStateOf<Rect?>(null) }
    var smartGestureHint by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(smartGestureHint) {
        if (smartGestureHint != null) {
            delay(1800L)
            smartGestureHint = null
        }
    }

    val audienceOptions = remember { listOf("Tout kontak", "Zanmi Pwòch", "Kominote Plaspam") }
    var audienceIndex by remember { mutableIntStateOf(0) }
    val durationOptions = remember { listOf(24, 48, 168) }
    var durationIndex by remember { mutableIntStateOf(0) }

    val voiceSession = rememberChatVoiceRecorderSession()
    var hasMicPermission by remember {
        mutableStateOf(RuntimePermissionUtils.hasPermission(context, Manifest.permission.RECORD_AUDIO))
    }
    var hasRequestedMicPermission by remember { mutableStateOf(false) }
    var recordedVoiceFileUri by remember { mutableStateOf<String?>(null) }
    var recordedVoiceSeconds by remember { mutableIntStateOf(0) }
    var selectedVoiceAudioUri by remember { mutableStateOf<String?>(null) }
    var selectedVoiceAudioTitle by remember { mutableStateOf("") }
    var voicePickContextIsVoiceTab by remember { mutableStateOf(false) }

    val audioController = rememberStatusPreviewAudioController(
        context = context,
        voiceSession = voiceSession,
        onVoicePausedFileReady = { recordedVoiceFileUri = it },
        onErrorHint = { smartGestureHint = it }
    )

    val isVoiceCapturing = voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING ||
        voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING

    CreateStatusLifecycleAndVoiceEffects(
        context = context,
        lifecycleOwner = lifecycleOwner,
        hasAudioPermission = hasAudioPermission,
        audioLibraryRefreshNonce = audioLibraryRefreshNonce,
        voiceSession = voiceSession,
        isVoiceCapturing = isVoiceCapturing,
        onUpdateAudioPermission = { hasAudioPermission = it },
        onBumpAudioLibraryNonce = { audioLibraryRefreshNonce++ },
        onUpdateMicPermission = { hasMicPermission = it },
        onSetLoadingDeviceAudio = { isLoadingDeviceAudio = it },
        onSetDeviceAudioTracks = { deviceAudioTracks = it },
        onSetRecordedVoiceSeconds = { recordedVoiceSeconds = it },
        onSetRecordedVoiceFileUri = { recordedVoiceFileUri = it },
        onSmartGestureHint = { smartGestureHint = it }
    )

    var isStatusCameraOverlayOpen by remember { mutableStateOf(false) }

    val applySelectedAudioTrack: (LocalAudioTrack, Boolean) -> Unit = { track, forVoiceMode ->
        if (forVoiceMode || selectedMode == "VOICE") {
            if (voiceSession.isActive) voiceSession.cancelRecording()
            recordedVoiceFileUri = null
            selectedVoiceAudioUri = track.contentUri
            selectedVoiceAudioTitle = track.displayLabel
            recordedVoiceSeconds = (track.durationMs / 1000L).toInt().coerceAtLeast(1)
            selectedAudioTrack = track.displayLabel
            selectedAudioTrackUri = track.contentUri
            smartGestureHint = "🎵 Odyo vokal chwazi: ${track.title}"
        } else {
            selectedAudioTrack = track.displayLabel
            selectedAudioTrackUri = track.contentUri
            smartGestureHint = "🎵 Son ajoute: ${track.title}"
        }
    }

    val mediaLaunchers = rememberCreateStatusMediaLaunchers(
        context = context,
        coroutineScope = coroutineScope,
        voiceSession = voiceSession,
        audioController = audioController,
        customPickedAudioTracks = customPickedAudioTracks,
        getVoicePickContextIsVoiceTab = { voicePickContextIsVoiceTab },
        onResetVoicePickContext = { voicePickContextIsVoiceTab = false },
        onAudioPermissionResult = { granted ->
            hasRequestedAudioPermission = true
            hasAudioPermission = granted
            if (granted) {
                audioLibraryRefreshNonce++
                smartGestureHint = "🎵 Bibliyotèk odyo telefòn aktif"
            } else {
                smartGestureHint = "Ou ka itilize 'Chwazi Fichye Odyo' san pèmisyon"
            }
        },
        onMicPermissionResult = { granted ->
            hasRequestedMicPermission = true
            hasMicPermission = granted
            if (granted) {
                selectedVoiceAudioUri = null
                selectedVoiceAudioTitle = ""
                recordedVoiceFileUri = null
                recordedVoiceSeconds = 0
                smartGestureHint = "🎙️ Anrejistreman vokal demare"
            } else {
                smartGestureHint = "Pèmisyon mikwofòn nesesè pou anrejistre vwa"
            }
        },
        onMediaPicked = { localUriStr, isVid ->
            selectedMediaType = if (isVid) "VIDEO" else "PHOTO"
            selectedMode = if (isVid) "VIDEO" else "PHOTO"
            selectedMediaUrl = localUriStr
            smartGestureHint = if (isVid) "🎬 Videyo enpòte avèk siksè" else "🖼️ Foto enpòte avèk siksè"
        },
        onAudioTrackPicked = applySelectedAudioTrack
    )
    val audioPermissionLauncher = mediaLaunchers.audioPermissionLauncher
    val micPermissionLauncher = mediaLaunchers.micPermissionLauncher
    val mediaPickerLauncher = mediaLaunchers.mediaPickerLauncher
    val localAudioPickerLauncher = mediaLaunchers.localAudioPickerLauncher

    val activeGradient = StatusGradientPresets[selectedGradientIndex.coerceIn(0, StatusGradientPresets.lastIndex)]
    var bgTransitionDirection by remember { mutableIntStateOf(1) }
    var bgSwitchStepCount by remember { mutableIntStateOf(0) }

    val switchBackgroundTheme: (Int, Int) -> Unit = { rawTargetIndex, direction ->
        val normalizedIndex =
            ((rawTargetIndex % StatusGradientPresets.size) + StatusGradientPresets.size) % StatusGradientPresets.size
        bgTransitionDirection = if (direction >= 0) 1 else -1
        bgSwitchStepCount += if (direction >= 0) 1 else -1
        selectedGradientIndex = normalizedIndex
        smartGestureHint = "🎨 ${StatusGradientPresets[normalizedIndex].name}"
    }

    val animatedAccentColor by animateColorAsState(
        targetValue = activeGradient.accentColor,
        animationSpec = tween(durationMillis = 320, easing = FastOutSlowInEasing),
        label = "status_preview_accent_color"
    )
    val paletteIconRotation by animateFloatAsState(
        targetValue = bgSwitchStepCount * 45f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "palette_icon_rotation"
    )
    val previewCardScale = remember { Animatable(1f) }
    var hasInitializedPreview by remember { mutableStateOf(false) }
    LaunchedEffect(selectedGradientIndex) {
        if (hasInitializedPreview) {
            previewCardScale.snapTo(0.982f)
            previewCardScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium)
            )
        } else {
            hasInitializedPreview = true
        }
    }

    val resolvedTextAlign = when (textAlignIndex) {
        1 -> TextAlign.Start
        2 -> TextAlign.End
        else -> TextAlign.Center
    }
    val resolvedFontFamily = when (fontStyleIndex) {
        1 -> FontFamily.Serif
        2 -> FontFamily.Monospace
        else -> FontFamily.SansSerif
    }
    val fontStyleLabel = when (fontStyleIndex) {
        1 -> "Editorial"
        2 -> "Tech Code"
        3 -> "Neon Glow"
        else -> "Modèn Bold"
    }

    val hasReadyRecordedVoice = (voiceSession.isActive || recordedVoiceFileUri != null) &&
        (voiceSession.elapsedMillis >= 500L || recordedVoiceSeconds > 0)
    val hasAnyVoiceContent = hasReadyRecordedVoice || !selectedVoiceAudioUri.isNullOrBlank()
    val canPublish = when {
        selectedMode == "PHOTO" || selectedMode == "VIDEO" -> !selectedMediaUrl.isNullOrBlank() || content.isNotBlank()
        selectedMode == "VOICE" -> hasAnyVoiceContent
        else -> content.isNotBlank()
    }
    val detectedSmartTagBadge = remember(content, selectedMode) {
        SmartTagRegex.find(content)?.value ?: if (selectedMode == "VOICE") "#VwaStudio" else "#Plaspam"
    }

    val triggerPublishStatus = {
        audioController.stop()
        val payload = buildStatusSubmissionPayload(
            selectedMode = selectedMode,
            content = content,
            selectedMediaUrl = selectedMediaUrl,
            selectedMediaType = selectedMediaType,
            selectedGradientIndex = selectedGradientIndex,
            selectedAudioTrack = selectedAudioTrack,
            selectedAudioTrackUri = selectedAudioTrackUri,
            detectedSmartTagBadge = detectedSmartTagBadge,
            privacyAudience = audienceOptions[audienceIndex],
            durationHours = durationOptions[durationIndex],
            fontStyleIndex = fontStyleIndex,
            textAlignIndex = textAlignIndex,
            selectedVoiceAudioUri = selectedVoiceAudioUri,
            selectedVoiceAudioTitle = selectedVoiceAudioTitle,
            recordedVoiceSeconds = recordedVoiceSeconds,
            voiceSession = voiceSession
        )
        onPostStatus(payload)
        Toast.makeText(context, "Estati w la pibliye avèk siksè!", Toast.LENGTH_SHORT).show()
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
        containerColor = PlaspamGlassTokens.SheetSurface,
        tonalElevation = 0.dp,
        scrimColor = PlaspamGlassTokens.SheetScrim,
        contentWindowInsets = { WindowInsets(0, 0, 0, 0) },
        dragHandle = {
            Column(
                modifier = Modifier.fillMaxWidth().padding(top = 10.dp, bottom = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .width(46.dp)
                        .height(5.dp)
                        .clip(CircleShape)
                        .background(Brush.horizontalGradient(listOf(PlaspamIndigoPrimary, PlaspamCyanAccent, PlaspamEmerald)))
                )
            }
        },
        modifier = Modifier.testTag("create_status_bottom_sheet")
    ) {
        CreateStatusSheetBodyContent(
            currentUser = currentUser,
            isDark = isDark,
            audienceOptions = audienceOptions,
            audienceIndex = audienceIndex,
            onCycleAudience = { audienceIndex = (audienceIndex + 1) % audienceOptions.size },
            durationOptions = durationOptions,
            durationIndex = durationIndex,
            onCycleDuration = { durationIndex = (durationIndex + 1) % durationOptions.size },
            canPublish = canPublish,
            onPublish = triggerPublishStatus,
            selectedMode = selectedMode,
            onSelectMode = { selectedMode = it },
            selectedMediaType = selectedMediaType,
            selectedMediaUrl = selectedMediaUrl,
            onClearMedia = { selectedMediaUrl = null },
            showAttachmentPanel = showAttachmentPanel,
            onSetShowAttachmentPanel = { showAttachmentPanel = it },
            attachmentTabIndex = attachmentTabIndex,
            onSelectAttachmentTab = { attachmentTabIndex = it },
            attachmentPanelBounds = attachmentPanelBounds,
            onPanelBoundsChanged = { attachmentPanelBounds = it },
            attachmentToggleBounds = attachmentToggleBounds,
            onToggleBoundsChanged = { attachmentToggleBounds = it },
            previewCardScaleValue = previewCardScale.value,
            activeGradient = activeGradient,
            bgTransitionDirection = bgTransitionDirection,
            animatedAccentColor = animatedAccentColor,
            paletteIconRotation = paletteIconRotation,
            smartGestureHint = smartGestureHint,
            onSmartGestureHint = { smartGestureHint = it },
            fontStyleIndex = fontStyleIndex,
            fontStyleLabel = fontStyleLabel,
            textAlignIndex = textAlignIndex,
            resolvedFontFamily = resolvedFontFamily,
            resolvedTextAlign = resolvedTextAlign,
            content = content,
            onContentChange = { content = it },
            onCycleFontStyle = { hint ->
                fontStyleIndex = (fontStyleIndex + 1) % 4
                smartGestureHint = hint
            },
            onCycleTextAlign = { textAlignIndex = (textAlignIndex + 1) % 3 },
            onSwitchBackgroundDelta = { delta -> switchBackgroundTheme(selectedGradientIndex + delta, delta) },
            selectedAudioTrack = selectedAudioTrack,
            selectedAudioTrackUri = selectedAudioTrackUri,
            playingPreviewAudioUri = audioController.playingUri,
            onToggleAudioPreview = { audioController.toggle(it) },
            onClearAudioTrack = { audioController.stop(); selectedAudioTrack = ""; selectedAudioTrackUri = null },
            voiceSession = voiceSession,
            isVoiceCapturing = isVoiceCapturing,
            hasAnyVoiceContent = hasAnyVoiceContent,
            hasReadyRecordedVoice = hasReadyRecordedVoice,
            selectedVoiceAudioUri = selectedVoiceAudioUri,
            selectedVoiceAudioTitle = selectedVoiceAudioTitle,
            recordedVoiceSeconds = recordedVoiceSeconds,
            hasMicPermission = hasMicPermission,
            hasRequestedMicPermission = hasRequestedMicPermission,
            onToggleRecord = { hint ->
                if (!hasMicPermission) {
                    micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                } else if (isVoiceCapturing) {
                    voiceSession.pauseRecording()
                } else {
                    voiceSession.startRecording(initialLocked = true)
                    smartGestureHint = hint
                }
            },
            onTogglePlayback = {
                val uri = selectedVoiceAudioUri ?: recordedVoiceFileUri
                if (!uri.isNullOrBlank()) audioController.toggle(uri)
            },
            onResetVoice = {
                audioController.stop()
                if (voiceSession.isActive) voiceSession.cancelRecording()
                recordedVoiceFileUri = null; recordedVoiceSeconds = 0
                selectedVoiceAudioUri = null; selectedVoiceAudioTitle = ""
            },
            smartTagFilterMode = smartTagFilterMode,
            onSmartTagFilterModeChange = { smartTagFilterMode = it },
            customPickedAudioTracks = customPickedAudioTracks,
            deviceAudioTracks = deviceAudioTracks,
            audioSearchQuery = audioSearchQuery,
            onAudioSearchQueryChange = { audioSearchQuery = it },
            hasAudioPermission = hasAudioPermission,
            hasRequestedAudioPermission = hasRequestedAudioPermission,
            isLoadingDeviceAudio = isLoadingDeviceAudio,
            onLaunchMediaPicker = {
                mediaPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
            },
            onOpenCamera = { isStatusCameraOverlayOpen = true },
            onOpenImageLab = { activeEditingImageUri = it },
            onOpenVideoTrimmer = { activeEditingVideoUri = it },
            onLaunchSafAudioPicker = {
                voicePickContextIsVoiceTab = selectedMode == "VOICE"
                localAudioPickerLauncher.launch("audio/*")
            },
            onRefreshLibrary = { audioLibraryRefreshNonce++ },
            onRequestAudioPermission = {
                audioPermissionLauncher.launch(LocalAudioLibraryHelper.requiredAudioPermission())
            },
            onToggleTrackSelection = { track, isSelected, forVoice ->
                if (isSelected) {
                    audioController.stop(); selectedAudioTrack = ""; selectedAudioTrackUri = null
                    if (forVoice) { selectedVoiceAudioUri = null; selectedVoiceAudioTitle = "" }
                } else applySelectedAudioTrack(track, forVoice)
            }
        )
    }

    CreateStatusEditorModalsHost(
        activeEditingImageUri = activeEditingImageUri,
        activeEditingVideoUri = activeEditingVideoUri,
        isStatusCameraOverlayOpen = isStatusCameraOverlayOpen,
        coroutineScope = coroutineScope,
        onDismissImageLab = { activeEditingImageUri = null },
        onImageEdited = { editedUri -> selectedMediaUrl = editedUri; activeEditingImageUri = null },
        onDismissVideoTrimmer = { activeEditingVideoUri = null },
        onVideoTrimmed = { trimmedUri -> selectedMediaUrl = trimmedUri; activeEditingVideoUri = null },
        onDismissCamera = { isStatusCameraOverlayOpen = false },
        onCameraMediaCaptured = { localUri, isVid ->
            selectedMediaType = if (isVid) "VIDEO" else "PHOTO"
            selectedMode = if (isVid) "VIDEO" else "PHOTO"
            selectedMediaUrl = localUri
        }
    )
}

