package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.toHarmonyPalette
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme

@Composable
internal fun ChatDetailTopHeader(
    conversation: Conversation?,
    activeConvId: String,
    partnerDisplayName: String,
    isPartnerOnline: Boolean,
    isPartnerTyping: Boolean,
    activeBgPreset: ChatBackgroundPreset,
    hasCustomBgImage: Boolean = false,
    selectedMessages: List<Message>,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    attachmentPanelOpen: Boolean,
    emojiSheetOpen: Boolean,
    showMenu: Boolean,
    isChatSearchActive: Boolean,
    visibleMessages: List<Message>,
    onBack: () -> Unit,
    onHidePanels: () -> Unit,
    onClearSelection: () -> Unit,
    onReplyToSelected: (Message) -> Unit,
    onUpdateFavoriteIds: (Set<String>) -> Unit,
    onUpdateLockedIds: (Set<String>) -> Unit,
    onDeleteUnlockedMessages: (List<String>) -> Unit,
    onOpenForwardModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onOpenContactInfo: (ContactCustomInfo) -> Unit,
    onOpenMuteModal: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    onShowMenuChange: (Boolean) -> Unit,
    onOpenChatSearch: () -> Unit,
    onShowChangeBgSheet: () -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    onShowNotice: (String) -> Unit,
    personalAutoReplyEnabled: Boolean = false,
    onOpenPersonalAutoReply: (() -> Unit)? = null
) {
    val isDark = LocalIsDarkTheme.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val primarySelectedMessage = selectedMessages.lastOrNull()
    val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)
    val harmony = remember(activeBgPreset, isDark, hasCustomBgImage) {
        activeBgPreset.toHarmonyPalette(isDarkTheme = isDark, hasCustomBgImage = hasCustomBgImage)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (harmony.isDarkChrome) 0.dp else 8.dp,
                shape = headerShape,
                ambientColor = harmony.accentColor.copy(alpha = 0.22f),
                spotColor = harmony.accentColor.copy(alpha = 0.22f)
            )
            .clip(headerShape)
            .background(brush = Brush.verticalGradient(colors = harmony.headerBgColors), shape = headerShape)
            .border(width = 1.dp, brush = Brush.verticalGradient(colors = harmony.headerBorderColors), shape = headerShape)
            .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                if (attachmentPanelOpen || emojiSheetOpen) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onHidePanels()
                    }
                }
            }
    ) {
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(14.dp)
                .background(brush = Brush.horizontalGradient(colors = harmony.headerGlowColors))
        )

        if (primarySelectedMessage != null && selectedMessages.isNotEmpty()) {
            ChatDetailContextualHeaderHost(
                selectedMessages = selectedMessages,
                primarySelectedMessage = primarySelectedMessage,
                activeConvId = activeConvId,
                activeBgPreset = activeBgPreset,
                favoriteMessageIds = favoriteMessageIds,
                lockedMessageIds = lockedMessageIds,
                keyboardController = keyboardController,
                onClearSelection = onClearSelection,
                onHidePanels = onHidePanels,
                onReplyToSelected = onReplyToSelected,
                onUpdateFavoriteIds = onUpdateFavoriteIds,
                onUpdateLockedIds = onUpdateLockedIds,
                onDeleteUnlockedMessages = onDeleteUnlockedMessages,
                onOpenForwardModal = onOpenForwardModal,
                onOpenQrCodeScreen = onOpenQrCodeScreen,
                onShowNotice = onShowNotice
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .clip(CircleShape)
                        .background(Brush.verticalGradient(harmony.headerOrbFillColors), CircleShape)
                        .border(1.dp, Brush.verticalGradient(harmony.headerOrbBorderColors), CircleShape)
                        .testTag("chat_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen",
                        tint = harmony.headerIconTint,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (conversation != null) {
                    ChatDetailPartnerHeaderInfo(
                        conversation = conversation,
                        activeConvId = activeConvId,
                        partnerDisplayName = partnerDisplayName,
                        isPartnerOnline = isPartnerOnline,
                        isPartnerTyping = isPartnerTyping,
                        isDark = isDark,
                        harmony = harmony,
                        muteConfig = muteConfig,
                        phoneNotifSyncState = phoneNotifSyncState,
                        keyboardController = keyboardController,
                        onHidePanels = onHidePanels,
                        onOpenContactInfo = onOpenContactInfo,
                        onOpenMuteModal = onOpenMuteModal
                    )

                    IconButton(
                        onClick = { onShowNotice("Apèl videyo nan kòmansman ak ${conversation.participant.name}...") },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(harmony.headerOrbFillColors), CircleShape)
                            .border(1.dp, Brush.verticalGradient(harmony.headerOrbBorderColors), CircleShape)
                            .testTag("chat_video_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Videofon",
                            tint = harmony.composerIconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    IconButton(
                        onClick = { onShowNotice("Apèl odyo konekte ak ${conversation.participant.name}...") },
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(Brush.verticalGradient(harmony.headerOrbFillColors), CircleShape)
                            .border(1.dp, Brush.verticalGradient(harmony.headerOrbBorderColors), CircleShape)
                            .testTag("chat_voice_call_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Apèl",
                            tint = harmony.headerIconTint,
                            modifier = Modifier.size(16.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    ChatDetailOverflowMenu(
                        conversation = conversation,
                        activeConvId = activeConvId,
                        partnerDisplayName = partnerDisplayName,
                        showMenu = showMenu,
                        onShowMenuChange = onShowMenuChange,
                        isChatSearchActive = isChatSearchActive,
                        onOpenChatSearch = onOpenChatSearch,
                        muteConfig = muteConfig,
                        phoneNotifSyncState = phoneNotifSyncState,
                        onOpenMuteModal = onOpenMuteModal,
                        visibleMessages = visibleMessages,
                        onShowChangeBgSheet = onShowChangeBgSheet,
                        onOpenContactInfo = onOpenContactInfo,
                        onShowClearAllMessagesDialog = onShowClearAllMessagesDialog,
                        onShowDeleteConversationDialog = onShowDeleteConversationDialog,
                        onHideAttachmentAndEmoji = onHidePanels,
                        onShowNotice = onShowNotice,
                        personalAutoReplyEnabled = personalAutoReplyEnabled,
                        onOpenPersonalAutoReply = onOpenPersonalAutoReply
                    )
                }
            }
        }
    }
}
