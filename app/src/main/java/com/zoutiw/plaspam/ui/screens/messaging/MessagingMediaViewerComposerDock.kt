package com.zoutiw.plaspam.ui.screens

import android.content.Context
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AttachFile
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.zoutiw.plaspam.ui.components.Inline3DEmojiInputField
import com.zoutiw.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiPicker
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.VoiceSwipeUpLockPill
import com.zoutiw.plaspam.ui.components.WhatsAppAttachmentPanel
import com.zoutiw.plaspam.ui.components.deleteLastGraphemeOr3DEmoji
import com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText
import com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
internal fun MessagingMediaViewerComposerDock(
    context: Context,
    activeConvId: String,
    inputText: String,
    onInputTextChange: (String) -> Unit,
    pendingAttachment: PendingChatAttachment?,
    onClearPendingAttachment: () -> Unit,
    attachmentPanelOpen: Boolean,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    emojiSheetOpen: Boolean,
    onSetEmojiSheetOpen: (Boolean) -> Unit,
    voiceSession: ChatVoiceRecorderSession,
    keyboardController: SoftwareKeyboardController?,
    onStartVoiceCapture: (Boolean) -> Unit,
    onSendRecordedVoiceNote: () -> Unit,
    onDispatchReply: (rawMessageText: String, attachmentUrl: String?, attachmentType: String?) -> Unit,
    onOpenCameraFromViewer: () -> Unit,
    onPickDocument: () -> Unit,
    onPickGallery: () -> Unit,
    onPickAudio: () -> Unit,
    onShareLocation: () -> Unit,
    onShareContact: () -> Unit,
    onPickVideo: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .testTag("media_viewer_system_composer_dock")
    ) {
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
                        .testTag("media_viewer_attachment_preview_card")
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

        val composerDockShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .shadow(
                    elevation = 9.dp,
                    shape = composerDockShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(composerDockShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.94f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                        )
                    ),
                    shape = composerDockShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            Color(0xFFC7D2FE).copy(alpha = 0.65f)
                        )
                    ),
                    shape = composerDockShape
                )
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(12.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.6f),
                                Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.6f)
                            )
                        )
                    )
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
                    onSend = onSendRecordedVoiceNote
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
                                .plaspam3DGlassOrb(elevation = 4.dp, isActive = attachmentPanelOpen)
                                .clickable {
                                    keyboardController?.hide()
                                    onSetEmojiSheetOpen(false)
                                    onSetAttachmentPanelOpen(!attachmentPanelOpen)
                                }
                                .testTag("media_viewer_attach_btn"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.AttachFile,
                                contentDescription = "Atachman",
                                tint = if (attachmentPanelOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextSecondary,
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
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                            Color.White.copy(alpha = 0.96f)
                                        )
                                    ),
                                    shape = inputCapsuleShape
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = listOf(
                                            PlaspamGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                            Color.White
                                        )
                                    ),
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
                                            onInputTextChange(it)
                                            if (it.isNotBlank()) {
                                                onSetAttachmentPanelOpen(false)
                                            }
                                        },
                                        placeholderText = "Tape yon mesaj...",
                                        textStyle = MaterialTheme.typography.bodyMedium.copy(
                                            fontSize = 15.sp,
                                            color = PlaspamGlassTokens.TextPrimary
                                        ),
                                        cursorColor = PlaspamGlassTokens.PrimaryIndigo,
                                        maxLines = 6,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("media_viewer_reply_input")
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .plaspam3DGlassOrb(elevation = 2.dp, isActive = emojiSheetOpen)
                                        .clickable {
                                            keyboardController?.hide()
                                            onSetAttachmentPanelOpen(false)
                                            onSetEmojiSheetOpen(!emojiSheetOpen)
                                        }
                                        .testTag("media_viewer_emoji_button"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.EmojiEmotions,
                                        contentDescription = "Emoji ak stickers",
                                        tint = if (emojiSheetOpen) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.SecondaryViolet,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.width(6.dp))

                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .plaspam3DGlassOrb(elevation = 4.dp, isActive = false)
                                .clickable {
                                    keyboardController?.hide()
                                    onSetAttachmentPanelOpen(false)
                                    onSetEmojiSheetOpen(false)
                                    onOpenCameraFromViewer()
                                }
                                .testTag("media_viewer_camera_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoCamera,
                                contentDescription = "Kamera",
                                tint = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    val emojiRepo = remember { EmojiRepository.getInstance(context) }
                    val hasText = inputText.isNotBlank()
                    val canSend = hasText || pendingAttachment != null

                    Box(
                        modifier = Modifier
                            .size(if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 42.dp else 36.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 21.dp else 18.dp,
                                elevation = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 9.dp else 6.dp,
                                gradient = if (canSend) {
                                    PlaspamGlassTokens.BrandVioletGradient
                                } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                                } else {
                                    PlaspamGlassTokens.GlossyVioletPinkGradient
                                }
                            )
                            .clickable(enabled = canSend) {
                                onSetEmojiSheetOpen(false)
                                onSetAttachmentPanelOpen(false)
                                keyboardController?.hide()

                                if (pendingAttachment != null) {
                                    when (pendingAttachment) {
                                        is PendingChatAttachment.Document -> {
                                            onDispatchReply(
                                                "${pendingAttachment.name}|${pendingAttachment.formattedSize}|${pendingAttachment.mimeType}",
                                                pendingAttachment.uri.toString(),
                                                "DOCUMENT"
                                            )
                                        }
                                        is PendingChatAttachment.Audio -> {
                                            onDispatchReply(inputText.trim(), pendingAttachment.uri.toString(), "AUDIO")
                                        }
                                        is PendingChatAttachment.Contact -> {
                                            onDispatchReply("${pendingAttachment.name}|${pendingAttachment.phone}", null, "CONTACT")
                                        }
                                    }
                                } else {
                                    onDispatchReply(inputText.trim(), null, null)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Send,
                            contentDescription = "Voye",
                            tint = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }
    }
}
