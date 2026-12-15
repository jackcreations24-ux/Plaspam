package com.zoutiw.plaspam.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.components.ChatBackgroundPreset
import com.zoutiw.plaspam.ui.components.ChatLongPressContextualHeader
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun ChatDetailTopHeader(
    conversation: Conversation?,
    activeConvId: String,
    partnerDisplayName: String,
    isPartnerOnline: Boolean,
    isPartnerTyping: Boolean,
    activeBgPreset: ChatBackgroundPreset,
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
    onSetPartnerOnline: (Boolean) -> Unit,
    onSimulatePartnerRead: (() -> Unit)?,
    onShowChangeBgSheet: () -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    val isDark = LocalIsDarkTheme.current
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current
    val primarySelectedMessage = selectedMessages.lastOrNull()
    val headerShape = RoundedCornerShape(bottomStart = 22.dp, bottomEnd = 22.dp)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(
                elevation = if (isDark) 0.dp else 8.dp,
                shape = headerShape,
                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                spotColor = PlaspamGlassTokens.SoftIndigoShadow
            )
            .clip(headerShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF0B1120).copy(alpha = 0.98f),
                            Color(0xFF0F172A).copy(alpha = 0.96f)
                        )
                    } else {
                        listOf(
                            Color.White.copy(alpha = 0.96f),
                            PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.92f)
                        )
                    }
                ),
                shape = headerShape
            )
            .border(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (isDark) {
                        listOf(
                            Color(0xFF1E293B),
                            Color(0xFF334155).copy(alpha = 0.65f),
                            Color(0xFF818CF8).copy(alpha = 0.25f)
                        )
                    } else {
                        listOf(
                            Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            Color(0xFFC7D2FE).copy(alpha = 0.55f)
                        )
                    }
                ),
                shape = headerShape
            )
            .pointerInput(attachmentPanelOpen, emojiSheetOpen) {
                if (attachmentPanelOpen || emojiSheetOpen) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false)
                        onHidePanels()
                    }
                }
            }
    ) {
        // Subtle backdrop blur glow inside the header
        Box(
            modifier = Modifier
                .matchParentSize()
                .blur(14.dp)
                .background(
                    brush = Brush.horizontalGradient(
                        colors = if (isDark) {
                            listOf(
                                Color(0xFF0B1120).copy(alpha = 0.65f),
                                Color(0xFF1E1B4B).copy(alpha = 0.35f),
                                Color(0xFF0F172A).copy(alpha = 0.45f)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.6f),
                                Color(0xFFEEF2FF).copy(alpha = 0.35f),
                                Color(0xFFFDF2F8).copy(alpha = 0.25f)
                            )
                        }
                    )
                )
        )

        if (primarySelectedMessage != null && selectedMessages.isNotEmpty()) {
            val selectedIdsList = selectedMessages.map { it.id }
            val allFav = selectedIdsList.all { it in favoriteMessageIds }
            val allLocked = selectedIdsList.all { it in lockedMessageIds }
            ChatLongPressContextualHeader(
                selectedMessage = primarySelectedMessage,
                selectedCount = selectedMessages.size,
                isFavorited = allFav,
                isLocked = allLocked,
                bgPreset = activeBgPreset,
                onClearSelection = onClearSelection,
                onReplyClick = {
                    onReplyToSelected(primarySelectedMessage)
                    onClearSelection()
                },
                onToggleFavoriteClick = {
                    val nowFav = ChatDraftLocalStore.toggleFavoriteMessages(
                        context = context,
                        conversationId = activeConvId,
                        messageIds = selectedIdsList
                    )
                    onUpdateFavoriteIds(
                        ChatDraftLocalStore.getFavoriteMessageIds(
                            context = context,
                            conversationId = activeConvId
                        )
                    )
                    onShowNotice(
                        if (selectedIdsList.size > 1) {
                            if (nowFav) "${selectedIdsList.size} mesaj ajoute nan favori ⭐" else "${selectedIdsList.size} mesaj retire nan favori"
                        } else {
                            if (nowFav) "Mesaj la ajoute nan favori ⭐" else "Mesaj la retire nan favori"
                        }
                    )
                    onClearSelection()
                },
                onDeleteClick = {
                    val unlockedIds = selectedIdsList.filter { it !in lockedMessageIds }
                    val lockedCount = selectedIdsList.size - unlockedIds.size
                    if (unlockedIds.isEmpty()) {
                        onShowNotice(
                            if (selectedIdsList.size > 1) {
                                "Mesaj sa yo kadnase 🔒. Debloke yo nan meni (⋮) anvan ou efase yo."
                            } else {
                                "Mesaj sa a kadnase 🔒. Debloke l nan meni (⋮) anvan ou efase l."
                            }
                        )
                        onClearSelection()
                    } else {
                        onDeleteUnlockedMessages(unlockedIds)
                        ChatDraftLocalStore.markMessagesDeleted(
                            context = context,
                            conversationId = activeConvId,
                            messageIds = unlockedIds
                        )
                        onShowNotice(
                            when {
                                lockedCount > 0 -> "${unlockedIds.size} mesaj efase ($lockedCount mesaj kadnase konsève 🔒)"
                                unlockedIds.size > 1 -> "${unlockedIds.size} mesaj ki seleksyone yo efase"
                                else -> "Mesaj ki seleksyone a efase"
                            }
                        )
                        onClearSelection()
                    }
                },
                onShareForwardClick = {
                    keyboardController?.hide()
                    onHidePanels()
                    onOpenForwardModal()
                },
                onToggleLockClick = {
                    val nowLocked = ChatDraftLocalStore.toggleLockMessages(
                        context = context,
                        conversationId = activeConvId,
                        messageIds = selectedIdsList
                    )
                    onUpdateLockedIds(
                        ChatDraftLocalStore.getLockedMessageIds(
                            context = context,
                            conversationId = activeConvId
                        )
                    )
                    onShowNotice(
                        if (selectedIdsList.size > 1) {
                            if (nowLocked) {
                                "${selectedIdsList.size} mesaj kadnase 🔒 (pwoteje kont efasman)"
                            } else {
                                "${selectedIdsList.size} mesaj debloke 🔓"
                            }
                        } else {
                            if (nowLocked) {
                                "Mesaj la kadnase 🔒 (pwoteje kont efasman)"
                            } else {
                                "Mesaj la debloke 🔓"
                            }
                        }
                    )
                    onClearSelection()
                },
                onOpenQrCodeScreen = {
                    onClearSelection()
                    keyboardController?.hide()
                    onOpenQrCodeScreen()
                }
            )
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // 3D Glass Orb Back Button
                IconButton(
                    onClick = onBack,
                    modifier = Modifier
                        .size(38.dp)
                        .plaspam3DGlassOrb(elevation = 4.dp)
                        .testTag("chat_back_btn")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Tounen",
                        tint = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.size(19.dp)
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                if (conversation != null) {
                    // 3D Framed Avatar with Glossy Ring & Online Status Orb
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .shadow(
                                elevation = 4.dp,
                                shape = CircleShape,
                                ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                                spotColor = PlaspamGlassTokens.SoftIndigoShadow
                            )
                            .clip(CircleShape)
                            .clickable {
                                keyboardController?.hide()
                                onHidePanels()
                                val customInfo = ChatDraftLocalStore.getContactCustomInfo(
                                    context = context,
                                    conversationId = activeConvId
                                )
                                onOpenContactInfo(customInfo)
                            }
                            .testTag("chat_header_avatar"),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(PlaspamGlassTokens.BrandVioletGradient)
                                .border(
                                    width = 2.dp,
                                    brush = PlaspamGlassTokens.GlossyVioletPinkGradient,
                                    shape = CircleShape
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            val headerInitials = partnerDisplayName
                                .trim()
                                .split(" ")
                                .filter { it.isNotBlank() }
                                .take(2)
                                .joinToString("") { it.first().uppercase() }
                                .ifBlank { "?" }
                            Text(
                                text = headerInitials,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp
                            )
                            if (conversation.participant.avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = conversation.participant.avatarUrl,
                                    contentDescription = conversation.participant.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                )
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(11.dp)
                                .background(if (isPartnerOnline) PlaspamEmerald else Color(0xFF94A3B8), CircleShape)
                                .border(2.dp, if (isDark) Color(0xFF0B1120) else Color.White, CircleShape)
                                .align(Alignment.BottomEnd)
                                .testTag("chat_header_avatar_presence_dot")
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                keyboardController?.hide()
                                onHidePanels()
                                val customInfo = ChatDraftLocalStore.getContactCustomInfo(
                                    context = context,
                                    conversationId = activeConvId
                                )
                                onOpenContactInfo(customInfo)
                            }
                            .padding(vertical = 2.dp)
                            .testTag("chat_header_contact_info_trigger")
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = partnerDisplayName,
                                style = MaterialTheme.typography.titleSmall.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 15.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f, fill = false)
                            )
                            if (conversation.isVerified) {
                                Spacer(modifier = Modifier.width(4.dp))
                                Icon(
                                    imageVector = Icons.Default.Verified,
                                    contentDescription = "Verifye",
                                    tint = PlaspamGlassTokens.PrimaryIndigo,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            if (muteConfig.isCurrentlyActive() || phoneNotifSyncState.effectiveMuted) {
                                Spacer(modifier = Modifier.width(5.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7))
                                        .border(0.8.dp, Color(0xFFF59E0B).copy(alpha = 0.6f), CircleShape)
                                        .clickable {
                                            val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                                                context = context,
                                                conversationId = activeConvId,
                                                conversationTitle = partnerDisplayName,
                                                defaultMuted = conversation.isMuted
                                            )
                                            onOpenMuteModal(syncedCfg, syncedPhone)
                                        }
                                        .padding(horizontal = 5.dp, vertical = 2.dp)
                                        .testTag("chat_header_muted_badge"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.VolumeOff,
                                        contentDescription = "Notifikasyon an silans",
                                        tint = if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706),
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                        if (isPartnerTyping) {
                            Text(
                                text = "ap ekri...",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 11.5.sp
                                ),
                                color = PlaspamGlassTokens.PrimaryIndigo,
                                modifier = Modifier.testTag("chat_partner_typing_status")
                            )
                        } else {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.testTag("chat_header_presence_row")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(if (isPartnerOnline) PlaspamEmerald else Color(0xFF94A3B8), CircleShape)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (muteConfig.isCurrentlyActive()) {
                                        if (isPartnerOnline) "Sou entènèt • ${muteConfig.formattedStatusLabel()}" else "Dekonekte • ${muteConfig.formattedStatusLabel()}"
                                    } else {
                                        if (isPartnerOnline) "Sou entènèt kounye a" else "Dekonekte (pa anliy)"
                                    },
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 11.5.sp
                                    ),
                                    color = if (isPartnerOnline) PlaspamGlassTokens.TextSecondary else Color(0xFF94A3B8),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }

                    // Video Call 3D Glass Orb Action
                    IconButton(
                        onClick = {
                            onShowNotice("Apèl videyo nan kòmansman ak ${conversation.participant.name}...")
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Videocam,
                            contentDescription = "Videofon",
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(19.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    // Voice Call 3D Glass Orb Action
                    IconButton(
                        onClick = {
                            onShowNotice("Apèl odyo konekte ak ${conversation.participant.name}...")
                        },
                        modifier = Modifier
                            .size(38.dp)
                            .plaspam3DGlassOrb(elevation = 4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Call,
                            contentDescription = "Apèl",
                            tint = PlaspamGlassTokens.SecondaryViolet,
                            modifier = Modifier.size(18.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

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
                        isPartnerOnline = isPartnerOnline,
                        onSetPartnerOnline = onSetPartnerOnline,
                        onSimulatePartnerRead = onSimulatePartnerRead,
                        visibleMessages = visibleMessages,
                        onShowChangeBgSheet = onShowChangeBgSheet,
                        onOpenContactInfo = onOpenContactInfo,
                        onShowClearAllMessagesDialog = onShowClearAllMessagesDialog,
                        onShowDeleteConversationDialog = onShowDeleteConversationDialog,
                        onHideAttachmentAndEmoji = onHidePanels,
                        onShowNotice = onShowNotice
                    )
                }
            }
        }
    }
}
