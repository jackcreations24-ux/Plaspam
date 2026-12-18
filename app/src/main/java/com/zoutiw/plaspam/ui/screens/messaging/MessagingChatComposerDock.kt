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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatReplyComposerBanner
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.zoutiw.plaspam.ui.components.Inline3DEmojiInputField
import com.zoutiw.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.zoutiw.plaspam.ui.components.PlaspamVirtualGiftBottomSheet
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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var inputText by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getDraft(context, activeConvId))
    }

    LaunchedEffect(inputText, activeConvId) {
        ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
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
            ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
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
                        ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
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
                                ChatDraftLocalStore.clearVoiceDraft(context, activeConvId, deleteFile = true)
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

                        val inputCapsuleShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 36.dp, max = 120.dp)
                                .clip(inputCapsuleShape)
                                .background(brush = Brush.verticalGradient(colors = harmony.composerInputBgColors), shape = inputCapsuleShape)
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(colors = harmony.composerInputBorderColors),
                                    shape = inputCapsuleShape
                                )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                                            if (attachmentPanelOpen || emojiSheetOpen) {
                                                awaitEachGesture {
                                                    awaitFirstDown(requireUnconsumed = false)
                                                    onSetAttachmentPanelOpen(false)
                                                    onSetEmojiSheetOpen(false)
                                                }
                                            }
                                        }
                                        .padding(vertical = 4.dp),
                                    contentAlignment = Alignment.CenterStart
                                ) {
                                    Inline3DEmojiInputField(
                                        value = inputText,
                                        onValueChange = {
                                            inputText = it
                                            if (it.isNotBlank()) onSetAttachmentPanelOpen(false)
                                        },
                                        placeholderText = "Tape yon mesaj...",
                                        placeholderColor = harmony.composerPlaceholderColor,
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = harmony.composerTextColor
                                        ),
                                        cursorColor = harmony.composerCursorColor,
                                        maxLines = 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .focusRequester(composerFocusRequester)
                                            .testTag("chat_text_input")
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                var showChatVirtualGiftSheet by remember { mutableStateOf(false) }

                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .background(brush = Brush.verticalGradient(harmony.composerOrbFillColors), shape = CircleShape)
                                        .border(
                                            width = if (showChatVirtualGiftSheet) 1.4.dp else 1.dp,
                                            brush = Brush.verticalGradient(
                                                if (showChatVirtualGiftSheet) listOf(harmony.composerGiftIconTint, harmony.accentColor)
                                                else harmony.composerOrbBorderColors
                                            ),
                                            shape = CircleShape
                                        )
                                        .clickable {
                                            keyboardController?.hide()
                                            onSetAttachmentPanelOpen(false)
                                            onSetEmojiSheetOpen(false)
                                            showChatVirtualGiftSheet = true
                                        }
                                        .testTag("chat_virtual_gift_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CardGiftcard,
                                        contentDescription = "Voye Kado 3D",
                                        tint = harmony.composerGiftIconTint,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }

                                if (showChatVirtualGiftSheet) {
                                    PlaspamVirtualGiftBottomSheet(
                                        surface = VirtualGiftSurface.PRIVATE_CHAT,
                                        recipientName = partnerDisplayName,
                                        onDismiss = { showChatVirtualGiftSheet = false },
                                        onGiftSent = { gift, qty ->
                                            showChatVirtualGiftSheet = false
                                            val label = if (qty > 1) "${gift.name} x$qty" else gift.name
                                            onSendMessage(label, gift.filePath, "EMOJI_3D", true)
                                            onSchedulePartnerAutoReply()
                                        }
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .clip(CircleShape)
                                        .clickable {
                                            keyboardController?.hide()
                                            onSetAttachmentPanelOpen(false)
                                            onSetEmojiSheetOpen(!emojiSheetOpen)
                                        }
                                        .testTag("chat_emoji_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEmotions,
                                        contentDescription = "Emoji 3D",
                                        tint = if (emojiSheetOpen) harmony.accentColor else harmony.composerSecondaryIconTint,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }

                                if (inputText.isBlank() && pendingAttachment == null) {
                                    Spacer(modifier = Modifier.width(2.dp))
                                    Box(
                                        modifier = Modifier
                                            .padding(bottom = 1.dp)
                                            .size(28.dp)
                                            .clip(CircleShape)
                                            .clickable {
                                                keyboardController?.hide()
                                                onSetAttachmentPanelOpen(false)
                                                onSetEmojiSheetOpen(false)
                                                onTriggerCameraCapture()
                                            }
                                            .testTag("chat_camera_button"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PhotoCamera,
                                            contentDescription = "Kamera",
                                            tint = harmony.composerSecondaryIconTint,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    ChatComposerSendOrMicButton(
                        activeConvId = activeConvId,
                        partnerDisplayName = partnerDisplayName,
                        inputText = inputText,
                        onClearInputText = { inputText = "" },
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
