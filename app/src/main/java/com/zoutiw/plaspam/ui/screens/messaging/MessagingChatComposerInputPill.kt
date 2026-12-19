package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CardGiftcard
import androidx.compose.material.icons.filled.EmojiEmotions
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.VirtualGiftSurface
import com.zoutiw.plaspam.ui.components.ChatWallpaperHarmonyPalette
import com.zoutiw.plaspam.ui.components.Inline3DEmojiInputField
import com.zoutiw.plaspam.ui.components.PlaspamVirtualGiftBottomSheet

@Composable
internal fun RowScope.ChatComposerInputCapsule(
    inputText: String,
    onInputTextChanged: (String) -> Unit,
    partnerDisplayName: String,
    pendingAttachment: PendingChatAttachment?,
    attachmentPanelOpen: Boolean,
    emojiSheetOpen: Boolean,
    harmony: ChatWallpaperHarmonyPalette,
    composerFocusRequester: FocusRequester,
    keyboardController: SoftwareKeyboardController?,
    onSetAttachmentPanelOpen: (Boolean) -> Unit,
    onSetEmojiSheetOpen: (Boolean) -> Unit,
    onTriggerCameraCapture: () -> Unit,
    onSendMessage: (text: String, mediaUrl: String?, mediaType: String?, isOutgoing: Boolean) -> Unit,
    onSchedulePartnerAutoReply: () -> Unit
) {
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
                        onInputTextChanged(it)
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
