package com.zoutiw.plaspam.ui.components

import android.Manifest
import android.net.Uri
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.LayoutCoordinates
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.User
import com.zoutiw.plaspam.util.LocalAudioLibraryHelper
import com.zoutiw.plaspam.util.LocalAudioTrack

@Composable
internal fun CreateStatusSheetBodyContent(
    currentUser: User,
    isDark: Boolean,
    audienceOptions: List<String>,
    audienceIndex: Int,
    onCycleAudience: () -> Unit,
    durationOptions: List<Int>,
    durationIndex: Int,
    onCycleDuration: () -> Unit,
    canPublish: Boolean,
    onPublish: () -> Unit,
    selectedMode: String,
    onSelectMode: (String) -> Unit,
    selectedMediaType: String,
    selectedMediaUrl: String?,
    onClearMedia: () -> Unit,
    showAttachmentPanel: Boolean,
    onSetShowAttachmentPanel: (Boolean) -> Unit,
    attachmentTabIndex: Int,
    onSelectAttachmentTab: (Int) -> Unit,
    attachmentPanelBounds: Rect?,
    onPanelBoundsChanged: (Rect) -> Unit,
    attachmentToggleBounds: Rect?,
    onToggleBoundsChanged: (Rect) -> Unit,
    previewCardScaleValue: Float,
    activeGradient: StatusGradientPreset,
    bgTransitionDirection: Int,
    animatedAccentColor: Color,
    paletteIconRotation: Float,
    smartGestureHint: String?,
    onSmartGestureHint: (String) -> Unit,
    fontStyleIndex: Int,
    fontStyleLabel: String,
    textAlignIndex: Int,
    resolvedFontFamily: FontFamily,
    resolvedTextAlign: TextAlign,
    content: String,
    onContentChange: (String) -> Unit,
    onCycleFontStyle: (String) -> Unit,
    onCycleTextAlign: () -> Unit,
    onSwitchBackgroundDelta: (Int) -> Unit,
    selectedAudioTrack: String,
    selectedAudioTrackUri: String?,
    playingPreviewAudioUri: String?,
    onToggleAudioPreview: (String) -> Unit,
    onClearAudioTrack: () -> Unit,
    voiceSession: ChatVoiceRecorderSession,
    isVoiceCapturing: Boolean,
    hasAnyVoiceContent: Boolean,
    hasReadyRecordedVoice: Boolean,
    selectedVoiceAudioUri: String?,
    selectedVoiceAudioTitle: String,
    recordedVoiceSeconds: Int,
    hasMicPermission: Boolean,
    hasRequestedMicPermission: Boolean,
    onToggleRecord: (String) -> Unit,
    onTogglePlayback: () -> Unit,
    onResetVoice: () -> Unit,
    smartTagFilterMode: Int,
    onSmartTagFilterModeChange: (Int) -> Unit,
    customPickedAudioTracks: List<LocalAudioTrack>,
    deviceAudioTracks: List<LocalAudioTrack>,
    audioSearchQuery: String,
    onAudioSearchQueryChange: (String) -> Unit,
    hasAudioPermission: Boolean,
    hasRequestedAudioPermission: Boolean,
    isLoadingDeviceAudio: Boolean,
    onLaunchMediaPicker: () -> Unit,
    onOpenCamera: () -> Unit,
    onOpenImageLab: (Uri) -> Unit,
    onOpenVideoTrimmer: (Uri) -> Unit,
    onLaunchSafAudioPicker: () -> Unit,
    onRefreshLibrary: () -> Unit,
    onRequestAudioPermission: () -> Unit,
    onToggleTrackSelection: (LocalAudioTrack, Boolean, Boolean) -> Unit
) {
    var sheetContentCoords by remember { mutableStateOf<LayoutCoordinates?>(null) }
    val isMediaModeActive = selectedMode == "PHOTO" || selectedMode == "VIDEO"
    val isVideoAttachment = selectedMediaType == "VIDEO" || selectedMode == "VIDEO"

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .onGloballyPositioned { sheetContentCoords = it }
            .pointerInput(showAttachmentPanel) {
                if (!showAttachmentPanel) return@pointerInput
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                    val rootDownPos = sheetContentCoords?.localToRoot(down.position) ?: down.position
                    val inPanel = attachmentPanelBounds?.contains(rootDownPos) == true
                    val inToggle = attachmentToggleBounds?.contains(rootDownPos) == true
                    if (!inPanel && !inToggle) {
                        val up = waitForUpOrCancellation(pass = PointerEventPass.Initial)
                        if (up != null) onSetShowAttachmentPanel(false)
                    }
                }
            }
            .navigationBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(top = 6.dp, bottom = if (showAttachmentPanel) 0.dp else 14.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        CreateStatusStudioHeader(
            currentUser = currentUser,
            isDark = isDark,
            audienceOptions = audienceOptions,
            audienceIndex = audienceIndex,
            onCycleAudience = onCycleAudience,
            durationOptions = durationOptions,
            durationIndex = durationIndex,
            onCycleDuration = onCycleDuration,
            canPublish = canPublish,
            onPublish = onPublish
        )

        CreateStatusModeSelector(
            isDark = isDark,
            selectedMode = selectedMode,
            onSelectMode = onSelectMode
        )

        CreateStatusPreviewCanvasBox(
            selectedMode = selectedMode,
            isMediaModeActive = isMediaModeActive,
            isVideoAttachment = isVideoAttachment,
            showAttachmentPanel = showAttachmentPanel,
            previewCardScaleValue = previewCardScaleValue,
            activeGradient = activeGradient,
            bgTransitionDirection = bgTransitionDirection,
            animatedAccentColor = animatedAccentColor,
            paletteIconRotation = paletteIconRotation,
            smartGestureHint = smartGestureHint,
            fontStyleIndex = fontStyleIndex,
            fontStyleLabel = fontStyleLabel,
            textAlignIndex = textAlignIndex,
            resolvedFontFamily = resolvedFontFamily,
            resolvedTextAlign = resolvedTextAlign,
            content = content,
            selectedMediaUrl = selectedMediaUrl,
            selectedAudioTrack = selectedAudioTrack,
            selectedAudioTrackUri = selectedAudioTrackUri,
            playingPreviewAudioUri = playingPreviewAudioUri,
            voiceSession = voiceSession,
            isVoiceCapturing = isVoiceCapturing,
            hasAnyVoiceContent = hasAnyVoiceContent,
            hasReadyRecordedVoice = hasReadyRecordedVoice,
            selectedVoiceAudioUri = selectedVoiceAudioUri,
            selectedVoiceAudioTitle = selectedVoiceAudioTitle,
            recordedVoiceSeconds = recordedVoiceSeconds,
            hasMicPermission = hasMicPermission,
            hasRequestedMicPermission = hasRequestedMicPermission,
            onContentChange = onContentChange,
            onCycleFontStyle = onCycleFontStyle,
            onCycleTextAlign = onCycleTextAlign,
            onSwitchBackgroundDelta = onSwitchBackgroundDelta,
            onLaunchMediaPicker = onLaunchMediaPicker,
            onOpenCamera = onOpenCamera,
            onOpenVideoTrimmer = onOpenVideoTrimmer,
            onToggleRecord = onToggleRecord,
            onTogglePlayback = onTogglePlayback,
            onOpenAudioLibrary = {
                onSelectAttachmentTab(1)
                onSetShowAttachmentPanel(true)
            },
            onLaunchSafAudioPicker = onLaunchSafAudioPicker,
            onToggleAttachmentPanel = { onSetShowAttachmentPanel(!showAttachmentPanel) },
            onAttachmentToggleBoundsChanged = onToggleBoundsChanged,
            onToggleOrOpenAudio = {
                if (!selectedAudioTrackUri.isNullOrBlank()) onToggleAudioPreview(selectedAudioTrackUri)
                else {
                    onSelectAttachmentTab(1)
                    onSetShowAttachmentPanel(true)
                }
            },
            onClearAudioTrack = onClearAudioTrack,
            onResetVoice = onResetVoice
        )

        CreateStatusMediaCaptionSection(
            visible = isMediaModeActive,
            isDark = isDark,
            selectedMediaUrl = selectedMediaUrl,
            isVideoAttachment = isVideoAttachment,
            content = content,
            onContentChange = onContentChange,
            resolvedFontFamily = resolvedFontFamily,
            fontStyleIndex = fontStyleIndex,
            showAttachmentPanel = showAttachmentPanel,
            onToggleAttachmentPanel = { onSetShowAttachmentPanel(!showAttachmentPanel) },
            onAttachmentToggleBoundsChanged = onToggleBoundsChanged,
            selectedAudioTrack = selectedAudioTrack,
            selectedAudioTrackUri = selectedAudioTrackUri,
            playingPreviewAudioUri = playingPreviewAudioUri,
            onToggleAudioPreview = onToggleAudioPreview,
            onClearAudioTrack = onClearAudioTrack,
            onOpenVideoTrimmer = onOpenVideoTrimmer,
            onOpenImageLab = onOpenImageLab,
            onClearMedia = onClearMedia
        )

        CreateStatusAttachmentPanel(
            visible = showAttachmentPanel,
            isDark = isDark,
            selectedMode = selectedMode,
            attachmentTabIndex = attachmentTabIndex,
            onSelectAttachmentTab = onSelectAttachmentTab,
            onClosePanel = { onSetShowAttachmentPanel(false) },
            onPanelBoundsChanged = onPanelBoundsChanged,
            content = content,
            onContentChange = onContentChange,
            smartTagFilterMode = smartTagFilterMode,
            onSmartTagFilterModeChange = onSmartTagFilterModeChange,
            onSmartGestureHint = onSmartGestureHint,
            customPickedAudioTracks = customPickedAudioTracks,
            deviceAudioTracks = deviceAudioTracks,
            audioSearchQuery = audioSearchQuery,
            onAudioSearchQueryChange = onAudioSearchQueryChange,
            selectedAudioTrack = selectedAudioTrack,
            selectedAudioTrackUri = selectedAudioTrackUri,
            selectedVoiceAudioUri = selectedVoiceAudioUri,
            playingPreviewAudioUri = playingPreviewAudioUri,
            hasAudioPermission = hasAudioPermission,
            hasRequestedAudioPermission = hasRequestedAudioPermission,
            isLoadingDeviceAudio = isLoadingDeviceAudio,
            onLaunchSafAudioPicker = onLaunchSafAudioPicker,
            onRefreshLibrary = onRefreshLibrary,
            onRequestAudioPermission = onRequestAudioPermission,
            onToggleTrackSelection = onToggleTrackSelection,
            onToggleAudioPreview = onToggleAudioPreview
        )
    }
}
