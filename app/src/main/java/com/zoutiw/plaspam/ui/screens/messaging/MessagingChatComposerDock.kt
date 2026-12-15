package com.zoutiw.plaspam.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.activity.compose.ManagedActivityResultLauncher
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.data.repository.EmojiRepository
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatReplyComposerBanner
import com.zoutiw.plaspam.ui.components.ChatVoiceRecorderSession
import com.zoutiw.plaspam.ui.components.Plaspam3DEmojiPicker
import com.zoutiw.plaspam.ui.components.PlaspamVirtualGiftBottomSheet
import com.zoutiw.plaspam.ui.components.HoldVoiceRecordingInlineBar
import com.zoutiw.plaspam.ui.components.Inline3DEmojiInputField
import com.zoutiw.plaspam.ui.components.LockedVoiceRecorderStudioDock
import com.zoutiw.plaspam.ui.components.VoiceRecorderPhase
import com.zoutiw.plaspam.ui.components.VoiceSwipeUpLockPill
import com.zoutiw.plaspam.ui.components.WhatsAppAttachmentPanel
import com.zoutiw.plaspam.ui.components.deleteLastGraphemeOr3DEmoji
import com.zoutiw.plaspam.ui.components.encodeQuotedReplyPrefix
import com.zoutiw.plaspam.ui.components.insertInline3DEmojiInText
import com.zoutiw.plaspam.ui.components.normalizeInline3DEmojisForStorage
import com.zoutiw.plaspam.ui.components.parseTextAnd3DEmojis
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill
import kotlin.math.abs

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
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    var inputText by remember(activeConvId) {
        mutableStateOf(ChatDraftLocalStore.getDraft(context, activeConvId))
    }

    // Automatically persist draft whenever inputText or active chat changes
    LaunchedEffect(inputText, activeConvId) {
        ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
    }

    DisposableEffect(activeConvId) {
        onDispose {
            ChatDraftLocalStore.saveDraft(context, activeConvId, inputText)
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
    ) {
        // Quoted Reply Banner above composer when user taps Reply in the long-press contextual header
        AnimatedVisibility(
            visible = replyingToMessage != null,
            enter = fadeIn() + expandVertically(),
            exit = fadeOut() + shrinkVertically()
        ) {
            if (replyingToMessage != null) {
                val replySnippet = remember(replyingToMessage) {
                    extractSearchableMessageText(replyingToMessage).ifBlank {
                        when (replyingToMessage.mediaType) {
                            "IMAGE" -> "📷 Foto"
                            "VIDEO" -> "🎥 Videyo"
                            "AUDIO" -> "🎤 Nòt vwa"
                            "DOCUMENT" -> "📄 Dokiman"
                            "LOCATION" -> "📍 Lokalizasyon"
                            "CONTACT" -> "👤 Kontak"
                            else -> "Mesaj"
                        }
                    }
                }
                ChatReplyComposerBanner(
                    replyTarget = replyingToMessage,
                    partnerName = partnerDisplayName,
                    bgPreset = activeBgPreset,
                    cleanPreviewText = replySnippet,
                    onCancelReply = onClearReply
                )
            }
        }

        // 3D Glass Pre-Send Preview Card for Document, Audio (with Play/Pause), and Contact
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

        // Floating Swipe-Up-To-Lock Pill above the mic button when hold-recording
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
        if (isBlocked) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 3.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(if (isDark) Color(0xFF3F1219).copy(alpha = 0.95f) else Color(0xFFFEE2E2).copy(alpha = 0.95f))
                    .border(1.dp, Color(0xFFEF4444).copy(alpha = 0.45f), RoundedCornerShape(16.dp))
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
                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                )
                Text(
                    text = "Debloke",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 11.5.sp
                    ),
                    color = PlaspamGlassTokens.PrimaryIndigo
                )
            }
        }

        val composerDockShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp)
                .shadow(
                    elevation = if (isDark) 0.dp else 9.dp,
                    shape = composerDockShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
                )
                .clip(composerDockShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF0B1120).copy(alpha = 0.98f),
                                Color(0xFF0F172A).copy(alpha = 0.96f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.94f),
                                PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.90f)
                            )
                        }
                    ),
                    shape = composerDockShape
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF334155).copy(alpha = 0.72f),
                                Color(0xFF1E293B),
                                Color(0xFF818CF8).copy(alpha = 0.25f)
                            )
                        } else {
                            listOf(
                                Color.White,
                                PlaspamGlassTokens.CoolBorder,
                                Color(0xFFC7D2FE).copy(alpha = 0.65f)
                            )
                        }
                    ),
                    shape = composerDockShape
                )
        ) {
            // Subtle backdrop blur inside the composer dock
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .blur(12.dp)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF0B1120).copy(alpha = 0.65f),
                                    Color(0xFF1E1B4B).copy(alpha = 0.28f),
                                    Color(0xFF0B1120).copy(alpha = 0.65f)
                                )
                            } else {
                                listOf(
                                    Color.White.copy(alpha = 0.6f),
                                    Color(0xFFEEF2FF).copy(alpha = 0.3f),
                                    Color.White.copy(alpha = 0.6f)
                                )
                            }
                        )
                    )
            )

            if (
                voiceSession.phase == VoiceRecorderPhase.LOCKED_RECORDING ||
                voiceSession.phase == VoiceRecorderPhase.LOCKED_PAUSED
            ) {
                // Hands-free Locked Voice Studio Mode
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
                        // Attachment Button (+) on the left styled as a 3D Glass Orb
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .plaspam3DGlassOrb(elevation = 4.dp, isActive = attachmentPanelOpen)
                                .clickable {
                                    keyboardController?.hide()
                                    onSetEmojiSheetOpen(false)
                                    onSetAttachmentPanelOpen(!attachmentPanelOpen)
                                },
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

                        // Auto-expanding Translucent White 3D Glass TextField
                        val inputCapsuleShape = RoundedCornerShape(20.dp)
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 36.dp, max = 120.dp)
                                .clip(inputCapsuleShape)
                                .background(
                                    brush = Brush.verticalGradient(
                                        colors = if (isDark) {
                                            listOf(
                                                Color(0xFF0F172A),
                                                Color(0xFF131D31)
                                            )
                                        } else {
                                            listOf(
                                                PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f),
                                                Color.White.copy(alpha = 0.96f)
                                            )
                                        }
                                    ),
                                    shape = inputCapsuleShape
                                )
                                .border(
                                    width = 1.dp,
                                    brush = Brush.verticalGradient(
                                        colors = if (isDark) {
                                            listOf(
                                                Color(0xFF334155),
                                                Color(0xFF1E293B)
                                            )
                                        } else {
                                            listOf(
                                                PlaspamGlassTokens.CoolBorder.copy(alpha = 0.9f),
                                                Color.White
                                            )
                                        }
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
                                            inputText = it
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
                                            .testTag("chat_text_input")
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                var showChatVirtualGiftSheet by remember { mutableStateOf(false) }

                                // 3D Virtual Gift Orb inside the Private Chat message input field
                                Box(
                                    modifier = Modifier
                                        .padding(bottom = 1.dp)
                                        .size(28.dp)
                                        .plaspam3DGlassOrb(elevation = 2.dp, isActive = showChatVirtualGiftSheet)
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
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }

                                if (showChatVirtualGiftSheet) {
                                    PlaspamVirtualGiftBottomSheet(
                                        surface = VirtualGiftSurface.PRIVATE_CHAT,
                                        recipientName = partnerDisplayName,
                                        recipientId = conversationIdOrEmpty,
                                        onGiftSent = { gift, qty ->
                                            onSendMessage(
                                                "🎁 ${gift.name} x$qty (${gift.coinValue * qty} 💎) [3d:${gift.id}]",
                                                gift.filePath,
                                                "EMOJI_3D",
                                                true
                                            )
                                            showChatVirtualGiftSheet = false
                                        },
                                        onDismiss = { showChatVirtualGiftSheet = false }
                                    )
                                }

                                Spacer(modifier = Modifier.width(4.dp))

                                // Emoji / Sticker 3D Glass Orb Button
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
                                        .testTag("chat_emoji_button"),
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

                        // Camera quick shortcut 3D Glass Orb
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .plaspam3DGlassOrb(elevation = 4.dp, isActive = showInChatCameraOverlay)
                                .clickable { onTriggerCameraCapture() }
                                .testTag("chat_camera_button"),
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

                    // Dynamic Microphone or Send button styled as a 3D Glossy Violet-Blue Orb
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
                                    PlaspamGlassTokens.BrandVioletGradient
                                } else if (voiceSession.phase == VoiceRecorderPhase.HOLD_RECORDING) {
                                    Brush.linearGradient(listOf(Color(0xFFEF4444), Color(0xFFEC4899)))
                                } else {
                                    PlaspamGlassTokens.GlossyVioletPinkGradient
                                }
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

                                        // 1. Send staged Document / Audio / Contact attachment if present
                                        if (pendingAttachment != null) {
                                            when (pendingAttachment) {
                                                is PendingChatAttachment.Document -> {
                                                    onSendMessage(
                                                        "${pendingAttachment.name}|${pendingAttachment.formattedSize}|${pendingAttachment.mimeType}",
                                                        pendingAttachment.uri.toString(),
                                                        "DOCUMENT",
                                                        true
                                                    )
                                                }
                                                is PendingChatAttachment.Audio -> {
                                                    onSendMessage(
                                                        "🎵 ${pendingAttachment.name} (${pendingAttachment.formattedSize})",
                                                        pendingAttachment.uri.toString(),
                                                        "AUDIO",
                                                        true
                                                    )
                                                }
                                                is PendingChatAttachment.Contact -> {
                                                    onSendMessage(
                                                        encodeContactAttachmentPayload(
                                                            name = pendingAttachment.name,
                                                            phone = pendingAttachment.phone,
                                                            avatarUrl = pendingAttachment.avatarUrl
                                                        ),
                                                        "tel:${pendingAttachment.phone}",
                                                        "CONTACT",
                                                        true
                                                    )
                                                }
                                            }
                                            onClearPendingAttachment()
                                        }

                                        // 2. Also send any typed text / 3D emoji message
                                        if (hasText) {
                                            val normalizedMsg = normalizeInline3DEmojisForStorage(inputText, emojiRepo)
                                            val (plainPart, emojisPart) = parseTextAnd3DEmojis(normalizedMsg, emojiRepo)
                                            if (plainPart.isBlank() && emojisPart.size == 1 && replyingToMessage == null) {
                                                val singleEmoji = emojisPart.first()
                                                onSendMessage(singleEmoji.name, singleEmoji.filePath, "EMOJI_3D", true)
                                            } else {
                                                val payloadToSend = if (replyingToMessage != null) {
                                                    val replyAuthor = if (replyingToMessage.isOutgoing) {
                                                        "Ou menm"
                                                    } else {
                                                        partnerDisplayName
                                                    }
                                                    val replySnippet = extractSearchableMessageText(replyingToMessage).ifBlank {
                                                        when (replyingToMessage.mediaType) {
                                                            "IMAGE" -> "📷 Foto"
                                                            "VIDEO" -> "🎥 Videyo"
                                                            "AUDIO" -> "🎤 Nòt vwa"
                                                            "DOCUMENT" -> "📄 Dokiman"
                                                            "LOCATION" -> "📍 Lokalizasyon"
                                                            "CONTACT" -> "👤 Kontak"
                                                            else -> "Mesaj"
                                                        }
                                                    }
                                                    encodeQuotedReplyPrefix(
                                                        messageId = replyingToMessage.id,
                                                        senderName = replyAuthor,
                                                        snippet = replySnippet,
                                                        text = normalizedMsg
                                                    )
                                                } else {
                                                    normalizedMsg
                                                }
                                                onSendMessage(payloadToSend, null, null, true)
                                            }
                                            onClearReply()
                                            inputText = ""
                                            ChatDraftLocalStore.clearDraft(context, activeConvId)
                                        }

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
            }
        }

        // 4. Premium Edge-to-Edge 3D Emoji Sheet or 3D Glass Attachment Panel
        AnimatedVisibility(
            visible = emojiSheetOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            val emojiRepo = remember { EmojiRepository.getInstance(context) }
            Plaspam3DEmojiPicker(
                onEmojiSelected = { emojiItem ->
                    inputText = insertInline3DEmojiInText(inputText, emojiItem, emojiRepo)
                },
                onBackspaceClick = {
                    if (inputText.isNotEmpty()) {
                        inputText = deleteLastGraphemeOr3DEmoji(inputText)
                    }
                }
            )
        }

        AnimatedVisibility(
            visible = attachmentPanelOpen,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            WhatsAppAttachmentPanel(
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
}
