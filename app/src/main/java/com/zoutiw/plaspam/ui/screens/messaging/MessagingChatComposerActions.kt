package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.ChatWallpaperHarmonyPalette
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiPicker
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.WhatsAppAttachmentPanel
import com.zoutiw.plaspam.ui.components.deleteLastGraphemeOr3DEmoji
import com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText
import com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlin.math.abs

@Composable
internal fun ChatComposerBlockedBanner(
    partnerDisplayName: String,
    harmony: ChatWallpaperHarmonyPalette,
    onUnblockContact: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 3.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(if (harmony.isDarkChrome) Color(0xFF3F1219).copy(alpha = 0.95f) else Color(0xFFFEE2E2).copy(alpha = 0.95f))
            .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f), RoundedCornerShape(16.dp))
            .clickable { onUnblockContact() }
            .padding(horizontal = 12.dp, vertical = 7.dp)
            .testTag("chat_blocked_contact_banner"),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = "🚫 Ou bloke $partnerDisplayName",
            style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 12.sp
            ),
            color = if (harmony.isDarkChrome) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
        )
        Text(
            text = "Debloke",
            style = MaterialTheme.typography.labelSmall.copy(
                fontWeight = FontWeight.ExtraBold,
                fontSize = 11.5.sp
            ),
            color = harmony.accentColor
        )
    }
}

@Composable
internal fun ChatComposerSendOrMicButton(
    activeConvId: String,
    partnerDisplayName: String,
    inputText: String,
    onClearInputText: () -> Unit,
    isBlocked: Boolean,
    replyingToMessage: Message?,
    onClearReply: () -> Unit,
    pendingAttachment: PendingChatAttachment?,
    onClearPendingAttachment: () -> Unit,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    onSetEmojiSheetOpen: (Boolean) -> Unit,
    voiceSession: ChatVoiceRecorderSession,
    harmony: ChatWallpaperHarmonyPalette,
    keyboardController: SoftwareKeyboardController?,
    recordAudioPermissionLauncher: ManagedActivityResultLauncher<String, Boolean>,
    onShowBlockedNotice: (String) -> Unit,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onSchedulePartnerAutoReply: () -> Unit,
    onTypingChanged: ((Boolean) -> Unit)?
) {
    val context = LocalContext.current
    val emojiRepo = remember { EmojiRepository.getInstance(context) }
    val hasText = inputText.isNotBlank()
    val hasPendingAttachment = pendingAttachment != null
    val canSend = hasText || hasPendingAttachment

    val startVoiceCaptureWithPermissionCheck: (Boolean) -> Unit = { initialLocked ->
        onSetAttachmentPanelOpen(false)
        onSetEmojiSheetOpen(false)
        keyboardController?.hide()
        val hasAudioPerm = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED
        if (hasAudioPerm) {
            voiceSession.startRecording(initialLocked = initialLocked)
        } else {
            try {
                recordAudioPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
            } catch (_: Exception) {
                onShowBlockedNotice("Otorizasyon mikwo nesesè pou anrejistre nòt vwa.")
            }
        }
    }

    Box(
        modifier = Modifier
            .size(if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 42.dp else 36.dp)
            .plaspam3DGlossyPill(
                cornerRadius = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 21.dp else 18.dp,
                elevation = if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) 9.dp else 6.dp,
                gradient = if (canSend) {
                    Brush.linearGradient(colors = harmony.composerSendColors)
                } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                } else {
                    Brush.linearGradient(colors = harmony.composerMicColors)
                },
                shadowColor = harmony.accentColor.copy(alpha = 0.35f)
            )
            .then(
                if (canSend) {
                    Modifier.clickable {
                        if (isBlocked) {
                            onShowBlockedNotice("🚫 Debloke $partnerDisplayName anvan ou voye mesaj.")
                            return@clickable
                        }
                        onSetEmojiSheetOpen(false)
                        onSetAttachmentPanelOpen(false)

                        if (pendingAttachment != null) {
                            val activeReplyForAttachment = if (!hasText) replyingToMessage else null
                            when (pendingAttachment) {
                                is PendingChatAttachment.Document -> {
                                    val rawDoc = "${pendingAttachment.name}|${pendingAttachment.formattedSize}|${pendingAttachment.mimeType}"
                                    onSendMessage(
                                        encodeSyncedReplyPayload(activeReplyForAttachment, partnerDisplayName, rawDoc),
                                        pendingAttachment.uri.toString(),
                                        "DOCUMENT",
                                        true
                                    )
                                }
                                is PendingChatAttachment.Audio -> {
                                    val rawAudio = "🎵 ${pendingAttachment.name} (${pendingAttachment.formattedSize})"
                                    onSendMessage(
                                        encodeSyncedReplyPayload(activeReplyForAttachment, partnerDisplayName, rawAudio),
                                        pendingAttachment.uri.toString(),
                                        "AUDIO",
                                        true
                                    )
                                }
                                is PendingChatAttachment.Contact -> {
                                    val rawContact = encodeContactAttachmentPayload(
                                        name = pendingAttachment.name,
                                        phone = pendingAttachment.phone,
                                        avatarUrl = pendingAttachment.avatarUrl
                                    )
                                    onSendMessage(
                                        encodeSyncedReplyPayload(activeReplyForAttachment, partnerDisplayName, rawContact),
                                        "tel:${pendingAttachment.phone}",
                                        "CONTACT",
                                        true
                                    )
                                }
                            }
                            onClearPendingAttachment()
                            if (!hasText) {
                                onClearReply()
                            }
                        }

                        if (hasText) {
                            val normalizedMsg = normalizeInline3DEmojisForStorage(inputText, emojiRepo)
                            val (plainPart, emojisPart) = parseTextAnd3DEmojis(normalizedMsg, emojiRepo)
                            if (plainPart.isBlank() && emojisPart.size == 1 && replyingToMessage == null) {
                                val singleEmoji = emojisPart.first()
                                onSendMessage(singleEmoji.name, singleEmoji.filePath, "EMOJI_3D", true)
                            } else {
                                val payloadToSend = encodeSyncedReplyPayload(
                                    replyTarget = replyingToMessage,
                                    partnerDisplayName = partnerDisplayName,
                                    rawBodyText = normalizedMsg
                                )
                                onSendMessage(payloadToSend, null, null, true)
                            }
                            onClearReply()
                            onClearInputText()
                            ChatDraftLocalStore.clearDraft(context, activeConvId)
                        }

                        onTypingChanged?.invoke(false)
                        onSchedulePartnerAutoReply()
                    }
                } else {
                    Modifier.pointerInput(Unit) {
                        val lockSwipeThresholdPx = -58.dp.toPx()
                        val cancelSwipeThresholdPx = -110.dp.toPx()

                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            val downTimeMs = System.currentTimeMillis()
                            startVoiceCaptureWithPermissionCheck(false)

                            var totalDx = 0f
                            var totalDy = 0f
                            var gestureEndedBySwipe = false

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id } ?: event.changes.firstOrNull()
                                if (change == null || !change.pressed) {
                                    break
                                }
                                val delta = change.position - change.previousPosition
                                totalDx += delta.x
                                totalDy += delta.y
                                change.consume()

                                voiceSession.dragOffsetX = totalDx.coerceAtMost(0f)
                                voiceSession.dragOffsetY = totalDy.coerceAtMost(0f)

                                if (totalDy <= lockSwipeThresholdPx && abs(totalDy) > abs(totalDx)) {
                                    voiceSession.lockRecordingHandsFree()
                                    gestureEndedBySwipe = true
                                    break
                                }

                                if (totalDx <= cancelSwipeThresholdPx && abs(totalDx) > abs(totalDy)) {
                                    voiceSession.cancelRecording()
                                    gestureEndedBySwipe = true
                                    break
                                }
                            }

                            if (!gestureEndedBySwipe && voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                val pressDurationMs = System.currentTimeMillis() - downTimeMs
                                if (pressDurationMs < 500L) {
                                    voiceSession.lockRecordingHandsFree()
                                } else {
                                    voiceSession.lockRecordingHandsFree()
                                    voiceSession.pauseRecording()
                                }
                            }
                        }
                    }
                }
            )
            .testTag(if (canSend) "chat_send_button" else "chat_mic_button"),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = if (canSend) Icons.AutoMirrored.Filled.Send else Icons.Default.Mic,
            contentDescription = if (canSend) "Voye" else "Voye vwa",
            tint = Color.White,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
internal fun ChatComposerAttachmentAndEmojiSheets(
    emojiSheetOpen: Boolean,
    attachmentPanelOpen: Boolean,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean,
    inputText: String,
    onInputTextChanged: (String) -> Unit,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    onTriggerCameraCapture: () -> Unit,
    onTriggerLocationShare: () -> Unit,
    onTriggerContactPick: () -> Unit,
    documentPickerLauncher: ManagedActivityResultLauncher<Array<String>, android.net.Uri?>,
    photoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, android.net.Uri?>,
    audioPickerLauncher: ManagedActivityResultLauncher<String, android.net.Uri?>,
    videoPickerLauncher: ManagedActivityResultLauncher<PickVisualMediaRequest, android.net.Uri?>
) {
    val context = LocalContext.current

    AnimatedVisibility(
        visible = emojiSheetOpen,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        val emojiRepo = remember { EmojiRepository.getInstance(context) }
        Plaspam3DEmojiPicker(
            onEmojiSelected = { emojiItem ->
                onInputTextChanged(insertInline3DEmojiInText(inputText, emojiItem, emojiRepo))
            },
            onBackspaceClick = {
                if (inputText.isNotEmpty()) {
                    onInputTextChanged(deleteLastGraphemeOr3DEmoji(inputText))
                }
            },
            bgPreset = activeBgPreset,
            hasCustomBgImage = hasCustomBgImage
        )
    }

    AnimatedVisibility(
        visible = attachmentPanelOpen,
        enter = fadeIn(),
        exit = fadeOut()
    ) {
        WhatsAppAttachmentPanel(
            bgPreset = activeBgPreset,
            hasCustomBgImage = hasCustomBgImage,
            onPickDocument = {
                onSetAttachmentPanelOpen(false)
                try {
                    documentPickerLauncher.launch(
                        arrayOf(
                            "application/pdf",
                            "application/msword",
                            "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
                            "text/plain",
                            "application/zip"
                        )
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Erè dokiman: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            onLaunchCamera = {
                onSetAttachmentPanelOpen(false)
                onTriggerCameraCapture()
            },
            onPickGallery = {
                onSetAttachmentPanelOpen(false)
                try {
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Erè galeri: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            onPickAudio = {
                onSetAttachmentPanelOpen(false)
                try {
                    audioPickerLauncher.launch("audio/*")
                } catch (e: Exception) {
                    Toast.makeText(context, "Erè odyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            },
            onShareLocation = {
                onSetAttachmentPanelOpen(false)
                onTriggerLocationShare()
            },
            onShareContact = {
                onSetAttachmentPanelOpen(false)
                onTriggerContactPick()
            },
            onPickVideo = {
                onSetAttachmentPanelOpen(false)
                try {
                    videoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                    )
                } catch (e: Exception) {
                    Toast.makeText(context, "Erè videyo: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }
}
