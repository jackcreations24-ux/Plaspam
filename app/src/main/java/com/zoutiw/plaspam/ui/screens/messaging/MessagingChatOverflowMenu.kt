package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.local.ChatDraftLocalStore
import com.zoutiw.plaspam.data.local.ContactCustomInfo
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.data.model.Conversation
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun ChatDetailOverflowMenu(
    conversation: Conversation,
    activeConvId: String,
    partnerDisplayName: String,
    showMenu: Boolean,
    onShowMenuChange: (Boolean) -> Unit,
    isChatSearchActive: Boolean,
    onOpenChatSearch: () -> Unit,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    onOpenMuteModal: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit,
    isPartnerOnline: Boolean,
    onSetPartnerOnline: (Boolean) -> Unit,
    onSimulatePartnerRead: (() -> Unit)?,
    visibleMessages: List<Message>,
    onShowChangeBgSheet: () -> Unit,
    onOpenContactInfo: (ContactCustomInfo) -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    onHideAttachmentAndEmoji: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    val context = LocalContext.current
    val keyboardController = LocalSoftwareKeyboardController.current

    Box {
        IconButton(
            onClick = { onShowMenuChange(true) },
            modifier = Modifier
                .size(38.dp)
                .plaspam3DGlassOrb(elevation = 4.dp, isActive = showMenu)
                .testTag("chat_more_menu_btn")
        ) {
            Icon(
                imageVector = Icons.Default.MoreVert,
                contentDescription = "Plis opsyon",
                tint = if (showMenu) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                modifier = Modifier.size(19.dp)
            )
        }

        val isDarkMenu = com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme.current
        val menuShape = RoundedCornerShape(22.dp)
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { onShowMenuChange(false) },
            shape = menuShape,
            containerColor = if (isDarkMenu) Color(0xF50B1120) else Color.White.copy(alpha = 0.94f),
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (isDarkMenu) {
                        listOf(
                            Color(0xFF334155),
                            Color(0xFF1E293B),
                            Color(0xFF312E81)
                        )
                    } else {
                        listOf(
                            Color.White,
                            PlaspamGlassTokens.CoolBorder,
                            Color(0xFFC7D2FE).copy(alpha = 0.7f)
                        )
                    }
                )
            ),
            modifier = Modifier
                .widthIn(min = 240.dp, max = 280.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDarkMenu) {
                            listOf(
                                Color(0xFA0F172A),
                                Color(0xF50B1120),
                                Color(0xF2070B14)
                            )
                        } else {
                            listOf(
                                Color.White.copy(alpha = 0.95f),
                                PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.91f),
                                PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.89f)
                            )
                        }
                    ),
                    shape = menuShape
                )
        ) {
            // Top specular reflection bar
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 24.dp, vertical = 4.dp)
                    .height(2.dp)
                    .clip(CircleShape)
                    .background(
                        brush = Brush.horizontalGradient(
                            colors = listOf(
                                Color.Transparent,
                                PlaspamGlassTokens.PrimaryIndigo.copy(alpha = 0.30f),
                                PlaspamGlassTokens.SecondaryViolet.copy(alpha = 0.35f),
                                Color.Transparent
                            )
                        )
                    )
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Chanje background",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.PrimaryIndigo
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Image,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    onShowChangeBgSheet()
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.PrimaryIndigo),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_change_bg_item")
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Enfòmasyon kontak",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.SecondaryViolet,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    val customInfo = ChatDraftLocalStore.getContactCustomInfo(
                        context = context,
                        conversationId = activeConvId
                    )
                    onOpenContactInfo(customInfo)
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_contact_info")
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Chèche nan chat la",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = if (isChatSearchActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = if (isChatSearchActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp, isActive = isChatSearchActive),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    onHideAttachmentAndEmoji()
                    onOpenChatSearch()
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_search_item")
            )

            val isConvMutedActive = muteConfig.isCurrentlyActive()
            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = if (isConvMutedActive) {
                                "Retire silans notifikasyon"
                            } else {
                                "Silansye notifikasyon"
                            },
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isConvMutedActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isConvMutedActive) Color(0xFFD97706) else PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = phoneNotifSyncState.syncSummaryLabel,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontSize = 10.5.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(
                                elevation = 2.dp,
                                isActive = isConvMutedActive,
                                tint = if (isConvMutedActive) Color(0xFFFEF3C7) else Color.White
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (isConvMutedActive) {
                                Icons.AutoMirrored.Filled.VolumeOff
                            } else {
                                Icons.AutoMirrored.Filled.VolumeUp
                            },
                            contentDescription = null,
                            tint = if (isConvMutedActive) Color(0xFFD97706) else PlaspamGlassTokens.PrimaryIndigo,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    val (syncedCfg, syncedPhone) = ChatDraftLocalStore.syncConversationMuteWithPhoneSettings(
                        context = context,
                        conversationId = activeConvId,
                        conversationTitle = partnerDisplayName,
                        defaultMuted = conversation.isMuted
                    )
                    onOpenMuteModal(syncedCfg, syncedPhone)
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_mute_notifications")
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                thickness = 0.6.dp,
                color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f)
            )

            if (isPartnerOnline) {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "Mete $partnerDisplayName dekonekte",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "Mesaj voye yo ap rete sou 1 sèl ba (✓)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = null,
                                tint = Color(0xFF94A3B8),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        onShowMenuChange(false)
                        ChatDraftLocalStore.setConversationOnlineStatus(context, activeConvId, false)
                        onSetPartnerOnline(false)
                        onShowNotice("$partnerDisplayName dekonekte. Mesaj ki voye yo ap rete sou yon sèl ba (✓) jiskaske li konekte.")
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.TextPrimary),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_menu_toggle_presence_offline")
                )
            } else {
                DropdownMenuItem(
                    text = {
                        Column {
                            Text(
                                text = "Mete $partnerDisplayName sou entènèt",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.5.sp
                                ),
                                color = PlaspamEmerald
                            )
                            Text(
                                text = "Mesaj voye yo ap distribye sou 2 ba (✓✓)",
                                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                                color = PlaspamGlassTokens.TextSecondary
                            )
                        }
                    },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .plaspam3DGlassOrb(elevation = 2.dp, tint = Color(0xFFDCFCE7)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = PlaspamEmerald,
                                modifier = Modifier.size(15.dp)
                            )
                        }
                    },
                    onClick = {
                        onShowMenuChange(false)
                        ChatDraftLocalStore.setConversationOnlineStatus(context, activeConvId, true)
                        onSetPartnerOnline(true)
                        onShowNotice("$partnerDisplayName konekte sou entènèt! Mesaj ki te an atant yo distribye (2 ba ✓✓).")
                    },
                    colors = MenuDefaults.itemColors(textColor = PlaspamEmerald),
                    modifier = Modifier
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .testTag("chat_menu_toggle_presence_online")
                )
            }

            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = "Simile lekti mesaj (Louvri chat)",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color(0xFF0284C7)
                        )
                        Text(
                            text = "Siy lekti yo ap monte an ble (✓✓)",
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp, tint = Color(0xFFE0F2FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DoneAll,
                            contentDescription = null,
                            tint = Color(0xFF0284C7),
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    onSimulatePartnerRead?.invoke()
                    ChatDraftLocalStore.recordRecipientReadTimestamp(context, activeConvId)
                    onShowNotice("$partnerDisplayName louvri chat la kounye a! Siy lekti monte an ble (✓✓).")
                },
                colors = MenuDefaults.itemColors(textColor = Color(0xFF0284C7)),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_simulate_read_receipts")
            )

            HorizontalDivider(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
                thickness = 0.6.dp,
                color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f)
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Netwaye tout mesaj",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.HighlightPink
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp, tint = Color(0xFFFCE7F3)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.HighlightPink,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    if (visibleMessages.isEmpty()) {
                        onShowNotice("Konvèsasyon sa a deja vid.")
                    } else {
                        onShowClearAllMessagesDialog()
                    }
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.HighlightPink),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_clear_all_messages")
            )

            DropdownMenuItem(
                text = {
                    Text(
                        text = "Efase konvèsasyon",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        ),
                        color = PlaspamGlassTokens.HighlightPink
                    )
                },
                leadingIcon = {
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp, tint = Color(0xFFFCE7F3)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = PlaspamGlassTokens.HighlightPink,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                },
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    onShowDeleteConversationDialog()
                },
                colors = MenuDefaults.itemColors(textColor = PlaspamGlassTokens.HighlightPink),
                modifier = Modifier
                    .padding(horizontal = 6.dp, vertical = 2.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .testTag("chat_menu_delete_conversation")
            )
        }
    }
}
