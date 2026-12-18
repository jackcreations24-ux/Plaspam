package com.zoutiw.plaspam.ui.components

import android.net.Uri
import android.widget.Toast
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
internal fun CreateStatusPreviewCanvasBox(
    selectedMode: String,
    isMediaModeActive: Boolean,
    isVideoAttachment: Boolean,
    showAttachmentPanel: Boolean,
    previewCardScaleValue: Float,
    activeGradient: StatusGradientPreset,
    bgTransitionDirection: Int,
    animatedAccentColor: Color,
    paletteIconRotation: Float,
    smartGestureHint: String?,
    fontStyleIndex: Int,
    fontStyleLabel: String,
    textAlignIndex: Int,
    resolvedFontFamily: FontFamily,
    resolvedTextAlign: TextAlign,
    content: String,
    selectedMediaUrl: String?,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    playingPreviewAudioUri: String?,
    voiceSession: ChatVoiceRecorderSession,
    isVoiceCapturing: Boolean,
    hasAnyVoiceContent: Boolean,
    hasReadyRecordedVoice: Boolean,
    selectedVoiceAudioUri: String?,
    selectedVoiceAudioTitle: String,
    recordedVoiceSeconds: Int,
    hasMicPermission: Boolean,
    hasRequestedMicPermission: Boolean,
    onContentChange: (String) -> Unit,
    onCycleFontStyle: (String) -> Unit,
    onCycleTextAlign: () -> Unit,
    onSwitchBackgroundDelta: (Int) -> Unit,
    onLaunchMediaPicker: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenVideoTrimmer: (Uri) -> Unit,
    onToggleRecord: (String) -> Unit,
    onTogglePlayback: () -> Unit,
    onOpenAudioLibrary: () -> Unit,
    onLaunchSafAudioPicker: () -> Unit,
    onToggleAttachmentPanel: () -> Unit,
    onAttachmentToggleBoundsChanged: (Rect) -> Unit,
    onToggleOrOpenAudio: () -> Unit,
    onClearAudioTrack: () -> Unit,
    onResetVoice: () -> Unit
) {
    var dragAccumX by remember { mutableFloatStateOf(0f) }
    var dragAccumY by remember { mutableFloatStateOf(0f) }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = if (showAttachmentPanel) 232.dp else 284.dp)
            .graphicsLayer {
                scaleX = previewCardScaleValue
                scaleY = previewCardScaleValue
            }
            .pointerInput(isMediaModeActive) {
                if (isMediaModeActive) return@pointerInput
                detectTapGestures(
                    onDoubleTap = {
                        val nextIdx = (fontStyleIndex + 1) % 4
                        val newFontName = when (nextIdx) {
                            1 -> "Editorial"
                            2 -> "Tech Code"
                            3 -> "Neon Glow"
                            else -> "Modèn Bold"
                        }
                        onCycleFontStyle("Stil polis: $newFontName")
                    }
                )
            }
            .pointerInput(isMediaModeActive) {
                if (isMediaModeActive) return@pointerInput
                detectDragGestures(
                    onDragStart = { dragAccumX = 0f; dragAccumY = 0f },
                    onDrag = { _, dragAmount -> dragAccumX += dragAmount.x; dragAccumY += dragAmount.y },
                    onDragEnd = {
                        val absX = kotlin.math.abs(dragAccumX)
                        val absY = kotlin.math.abs(dragAccumY)
                        if (absX > 65f && absX > absY * 1.2f) {
                            onSwitchBackgroundDelta(if (dragAccumX < 0f) 1 else -1)
                        }
                    }
                )
            }
            .testTag("status_live_preview_canvas")
    ) {
        if (!isMediaModeActive) {
            AnimatedContent(
                targetState = activeGradient,
                transitionSpec = {
                    val dir = bgTransitionDirection
                    val isChangingPatternFamily = initialState.bgType != targetState.bgType
                    val enterSlideFraction = if (isChangingPatternFamily) 0.34f else 0.26f
                    val exitSlideFraction = if (isChangingPatternFamily) 0.30f else 0.22f
                    val enterInitialScale = when (targetState.bgType) {
                        StatusBackgroundType.DOODLE_WALLPAPER -> 0.91f
                        StatusBackgroundType.MULTICOLOR_SOFT_LIGHT -> 0.93f
                        StatusBackgroundType.SIMPLE_SOLID -> 0.95f
                    }
                    (
                        fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                            slideInHorizontally(spring(Spring.DampingRatioNoBouncy, Spring.StiffnessMediumLow)) { (it * enterSlideFraction * dir).toInt() } +
                            scaleIn(animationSpec = spring(Spring.DampingRatioLowBouncy, Spring.StiffnessMediumLow), initialScale = enterInitialScale)
                        ).togetherWith(
                        fadeOut(tween(240, easing = FastOutSlowInEasing)) +
                            slideOutHorizontally(tween(260, easing = FastOutSlowInEasing)) { (-it * exitSlideFraction * dir).toInt() } +
                            scaleOut(animationSpec = tween(260, easing = FastOutSlowInEasing), targetScale = 1.05f)
                    ).using(SizeTransform(clip = true))
                },
                contentKey = { it.id },
                label = "status_preview_bg_transition",
                modifier = Modifier.matchParentSize().testTag("status_preview_bg_animated_content")
            ) { presetState ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .statusDoodleWallpaper(presetState)
                        .testTag("status_preview_bg_layer_${presetState.id}")
                )
            }
        } else {
            CreateStatusMediaPreviewContent(
                selectedMediaUrl = selectedMediaUrl,
                isVideoAttachment = isVideoAttachment,
                onLaunchMediaPicker = onLaunchMediaPicker,
                onOpenCamera = onOpenCamera,
                onOpenVideoTrimmer = onOpenVideoTrimmer
            )
        }

        CreateStatusCanvasTopToolbar(
            isMediaModeActive = isMediaModeActive,
            activeGradient = activeGradient,
            animatedAccentColor = animatedAccentColor,
            paletteIconRotation = paletteIconRotation,
            onCycleBackground = { onSwitchBackgroundDelta(1) },
            smartGestureHint = smartGestureHint,
            fontStyleLabel = fontStyleLabel,
            onCycleFontStyle = { onCycleFontStyle("") },
            textAlignIndex = textAlignIndex,
            onCycleTextAlign = onCycleTextAlign
        )

        if (selectedMode == "VOICE") {
            CreateStatusVoiceCanvasContent(
                activeGradient = activeGradient,
                voiceSession = voiceSession,
                isVoiceCapturing = isVoiceCapturing,
                hasAnyVoiceContent = hasAnyVoiceContent,
                hasReadyRecordedVoice = hasReadyRecordedVoice,
                selectedVoiceAudioUri = selectedVoiceAudioUri,
                selectedVoiceAudioTitle = selectedVoiceAudioTitle,
                recordedVoiceSeconds = recordedVoiceSeconds,
                playingPreviewAudioUri = playingPreviewAudioUri,
                hasMicPermission = hasMicPermission,
                hasRequestedMicPermission = hasRequestedMicPermission,
                content = content,
                onContentChange = onContentChange,
                onToggleRecord = onToggleRecord,
                onTogglePlayback = onTogglePlayback,
                onOpenAudioLibrary = onOpenAudioLibrary,
                onLaunchSafAudioPicker = onLaunchSafAudioPicker
            )
        } else if (!isMediaModeActive) {
            CreateStatusTextCanvasEditor(
                content = content,
                onContentChange = onContentChange,
                activeGradient = activeGradient,
                resolvedFontFamily = resolvedFontFamily,
                fontStyleIndex = fontStyleIndex,
                textAlignIndex = textAlignIndex,
                resolvedTextAlign = resolvedTextAlign
            )
        }

        if (!isMediaModeActive) {
            CreateStatusCanvasBottomFooter(
                selectedMode = selectedMode,
                activeGradient = activeGradient,
                showAttachmentPanel = showAttachmentPanel,
                onToggleAttachmentPanel = onToggleAttachmentPanel,
                onAttachmentToggleBoundsChanged = onAttachmentToggleBoundsChanged,
                selectedAudioTrack = selectedAudioTrack,
                selectedAudioTrackUri = selectedAudioTrackUri,
                playingPreviewAudioUri = playingPreviewAudioUri,
                onToggleOrOpenAudio = onToggleOrOpenAudio,
                onClearAudioTrack = onClearAudioTrack,
                content = content,
                onClearContent = { onContentChange("") },
                hasAnyVoiceContent = hasAnyVoiceContent,
                onResetVoice = onResetVoice
            )
        }
    }
}

@Composable
internal fun CreateStatusEditorModalsHost(
    activeEditingImageUri: Uri?,
    activeEditingVideoUri: Uri?,
    isStatusCameraOverlayOpen: Boolean,
    coroutineScope: CoroutineScope,
    onDismissImageLab: () -> Unit,
    onImageEdited: (String) -> Unit,
    onDismissVideoTrimmer: () -> Unit,
    onVideoTrimmed: (String) -> Unit,
    onDismissCamera: () -> Unit,
    onCameraMediaCaptured: (localUri: String, isVideo: Boolean) -> Unit
) {
    val context = LocalContext.current

    if (activeEditingImageUri != null) {
        ChatImageLaboratory(
            imageUri = activeEditingImageUri,
            onDismiss = onDismissImageLab,
            onSendEditedImage = { editedUri, _ ->
                onImageEdited(editedUri)
                Toast.makeText(context, "Imaj modifye avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (activeEditingVideoUri != null) {
        VideoLaboratoryTrimmer(
            videoUri = activeEditingVideoUri,
            onDismiss = onDismissVideoTrimmer,
            onApplyTrim = { trimmedUri, _, _ ->
                onVideoTrimmed(trimmedUri)
                Toast.makeText(context, "Videyo koupe avèk siksè nan Laboratwa a!", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (isStatusCameraOverlayOpen) {
        FullScreenPlaspamCameraDialog(
            onDismiss = onDismissCamera,
            onImageSelected = { uri ->
                onDismissCamera()
                coroutineScope.launch {
                    val localUri = withContext(Dispatchers.IO) { copyPickerUriToInternalStorage(context, uri, false) }
                    onCameraMediaCaptured(localUri, false)
                }
            },
            onVideoCaptured = { uri, _ ->
                onDismissCamera()
                coroutineScope.launch {
                    val localUri = withContext(Dispatchers.IO) { copyPickerUriToInternalStorage(context, uri, true) }
                    onCameraMediaCaptured(localUri, true)
                }
            }
        )
    }
}
