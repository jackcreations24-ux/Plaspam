package com.zoutiw.plaspam.ui.screens

import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.messaging.MessagingViewModel
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatReplyComposerBanner
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.zoutiw.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.VoiceSwipeUpLockPill
import com.zoutiw.plaspam.ui.components.toHarmonyPalette
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

/**
 * Isolated Composer Dock Section managing text input, draft persistence,
 * inline 3D emojis, voice recording gestures, attachment preview card, and emoji/attachment sheets.
 * Owning `inputText` inside this composable isolates keystroke recompositions away from the message list.
 */
@Composable
internal fun ChatComposerDockSection(
    activeConvId: String,
    partnerDisplayName: String,
    conversationIdOrEmpty: String,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean = false,
    isBlocked: Boolean,
    replyingToMessage: Message?,
    onClearReply: () -> Unit,
    pendingAttachment: PendingChatAttachment?,
    onClearPendingAttachment: () -> Unit,
    attachmentPanelOpen: Boolean,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    emojiSheetOpen: Boolean,
    onSetEmojiSheetOpen: (Boolean) -> Unit,
    showInChatCameraOverlay: Boolean,
    voiceSession: ChatVoiceRecorderSession,
    onSendRecordedVoiceNoteNow: () -> Unit,
    onTriggerCameraCapture: () -> Unit,
    onTriggerLocationShare: () -> Unit,
    onTriggerContactPick: () -> Unit,
    onUnblockContact: () -> Unit,
    onShowBlockedNotice: (String) -> Unit,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onSchedulePartnerAutoReply: () -> Unit,
    recordAudioPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    documentPickerLauncher: ManagedActivityResultLauncher<Array<String>, android.net.Uri?>,
    photoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, android.net.Uri?>,
    audioPickerLauncher: ManagedActivityResultLauncher<String, android.net.Uri?>,
    videoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, android.net.Uri?>,
    composerFocusRequester: FocusRequester = remember { FocusRequester() },
    onTypingChanged: ((Boolean) -> Unit)? = null,
    messagingViewModel: MessagingViewModel,
    modifier: Modifier = Modifier
) {
    val keyboardController = LocalSoftwareKeyboardController.current

    var inputText by remember(activeConvId) {
        mutableStateOf(messagingViewModel.getDraft(activeConvId))
    }

    LaunchedEffect(inputText, activeConvId) {
        messagingViewModel.saveDraft(activeConvId, inputText)
        if (inputText.isNotBlank()) {
            onTypingChanged?.invoke(true)
            kotlinx.coroutines.delay(3000L)
            onTypingChanged?.invoke(false)
        } else {
            onTypingChanged?.invoke(false)
        }
    }

    DisposableEffect(activeConvId) {
        onDispose {
            messagingViewModel.saveDraft(activeConvId, inputText)
            onTypingChanged?.invoke(false)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        AnimatedVisibility(
            visible = replyingToMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (replyingToMessage != null) {
                val replySnippet = remember(replyingToMessage) {
                    buildReplyBannerPreviewText(replyingToMessage)
                }
                ChatReplyComposerBanner(
                    replyTarget = replyingToMessage,
                    partnerName = partnerDisplayName,
                    bgPreset = activeBgPreset,
                    cleanPreviewText = replySnippet,
                    onCancelReply = onClearReply,
                    hasCustomBgImage = hasCustomBgImage
                )
            }
        }

        AnimatedVisibility(
            visible = pendingAttachment != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (pendingAttachment != null) {
                ChatPreSendAttachmentPreviewCard(
                    attachment = pendingAttachment,
                    onCancel = onClearPendingAttachment,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .testTag("chat_attachment_preview_card")
                )
            }
        }

        AnimatedVisibility(
            visible = voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically(),
            modifier = Modifier
                .align(Alignment.End)
                .padding(end = 10.dp, bottom = 4.dp)
        ) {
            VoiceSwipeUpLockPill(
                dragOffsetY = voiceSession.dragOffsetY,
                onTapLock = { voiceSession.lockRecordingHandsFree() }
            )
        }

        val isDark = LocalIsDarkTheme.current
        val harmony = remember(activeBgPreset, isDark, hasCustomBgImage) {
            activeBgPreset.toHarmonyPalette(isDarkTheme = isDark, hasCustomBgImage = hasCustomBgImage)
        }
        if (isBlocked) {
            ChatComposerBlockedBanner(
                partnerDisplayName = partnerDisplayName,
                harmony = harmony,
                onUnblockContact = onUnblockContact
            )
        }

        val composerDockShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .shadow(
                    elevation = if (harmony.isDarkChrome) 0.dp else 9.dp,
                    shape = composerDockShape,
                    ambientColor = harmony.accentColor.copy(alpha = 0.22f),
                    spotColor = harmony.accentColor.copy(alpha = 0.22f)
                )
                .clip(composerDockShape)
                .background(
                    brush = Brush.verticalGradient(colors = harmony.composerDockBgColors),
                    shape = composerDockShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(colors = harmony.composerDockBorderColors),
                    shape = composerDockShape
                )
                .testTag("chat_composer_dock")
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(12.dp)
                    .background(brush = Brush.horizontalGradient(colors = harmony.composerDockGlowColors))
            )

            if (
                voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING ||
                voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED
            ) {
                LockedVoiceRecorderStudioDock(
                    session = voiceSession,
                    onCancel = {
                        voiceSession.cancelRecording()
                        messagingViewModel.clearVoiceDraft(activeConvId, deleteFile = true)
                    },
                    onSend = onSendRecordedVoiceNoteNow
                )
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                        HoldVoiceRecordingInlineBar(
                            elapsedMillis = voiceSession.elapsedMillis,
                            waveformAmplitudes = voiceSession.waveformAmplitudes,
                            dragOffsetX = voiceSession.dragOffsetX,
                            onCancelClick = {
                                voiceSession.cancelRecording()
                                messagingViewModel.clearVoiceDraft(activeConvId, deleteFile = true)
                            },
                            onPauseClick = { voiceSession.pauseRecording() },
                            modifier = Modifier.weight(1f)
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(brush = Brush.verticalGradient(harmony.composerOrbFillColors), shape = CircleShape)
                                .border(
                                    width = if (attachmentPanelOpen) 1.5.dp else 1.dp,
                                    brush = Brush.verticalGradient(
                                        if (attachmentPanelOpen) listOf(harmony.accentColor, harmony.composerIconTint)
                                        else harmony.composerOrbBorderColors
                                    ),
                                    shape = CircleShape
                                )
                                .clickable {
                                    keyboardController?.hide()
                                    onSetEmojiSheetOpen(false)
                                    onSetAttachmentPanelOpen(!attachmentPanelOpen)
                                }
                                .testTag("chat_attachment_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Atachman",
                                tint = if (attachmentPanelOpen) harmony.composerIconTint else harmony.composerSecondaryIconTint,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        ChatComposerInputCapsule(
                            inputText = inputText,
                            onInputTextChanged = { inputText = it },
                            partnerDisplayName = partnerDisplayName,
                            pendingAttachment = pendingAttachment,
                            attachmentPanelOpen = attachmentPanelOpen,
                            emojiSheetOpen = emojiSheetOpen,
                            harmony = harmony,
                            composerFocusRequester = composerFocusRequester,
                            keyboardController = keyboardController,
                            onSetAttachmentPanelOpen = onSetAttachmentPanelOpen,
                            onSetEmojiSheetOpen = onSetEmojiSheetOpen,
                            onTriggerCameraCapture = onTriggerCameraCapture,
                            onSendMessage = onSendMessage,
                            onSchedulePartnerAutoReply = onSchedulePartnerAutoReply
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    ChatComposerSendOrMicButton(
                        partnerDisplayName = partnerDisplayName,
                        inputText = inputText,
                        onClearInputText = { inputText = "" },
                        onClearDraft = { messagingViewModel.clearDraft(activeConvId) },
                        isBlocked = isBlocked,
                        replyingToMessage = replyingToMessage,
                        onClearReply = onClearReply,
                        pendingAttachment = pendingAttachment,
                        onClearPendingAttachment = onClearPendingAttachment,
                        onSetAttachmentPanelOpen = onSetAttachmentPanelOpen,
                        onSetEmojiSheetOpen = onSetEmojiSheetOpen,
                        voiceSession = voiceSession,
                        harmony = harmony,
                        keyboardController = keyboardController,
                        recordAudioPermissionLauncher = recordAudioPermissionLauncher,
                        onShowBlockedNotice = onShowBlockedNotice,
                        onSendMessage = onSendMessage,
                        onSchedulePartnerAutoReply = onSchedulePartnerAutoReply,
                        onTypingChanged = onTypingChanged
                    )
                }
            }
        }

        ChatComposerAttachmentAndEmojiSheets(
            emojiSheetOpen = emojiSheetOpen,
            attachmentPanelOpen = attachmentPanelOpen,
            activeBgPreset = activeBgPreset,
            hasCustomBgImage = hasCustomBgImage,
            inputText = inputText,
            onInputTextChanged = { inputText = it },
            onSetAttachmentPanelOpen = onSetAttachmentPanelOpen,
            onTriggerCameraCapture = onTriggerCameraCapture,
            onTriggerLocationShare = onTriggerLocationShare,
            onTriggerContactPick = onTriggerContactPick,
            documentPickerLauncher = documentPickerLauncher,
            photoPickerLauncher = photoPickerLauncher,
            audioPickerLauncher = audioPickerLauncher,
            videoPickerLauncher = videoPickerLauncher
        )
    }
}
