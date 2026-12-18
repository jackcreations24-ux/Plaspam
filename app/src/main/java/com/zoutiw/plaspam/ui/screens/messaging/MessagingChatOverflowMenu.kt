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
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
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
    visibleMessages: List<Message>,
    onShowChangeBgSheet: () -> Unit,
    onOpenContactInfo: (ContactCustomInfo) -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    onHideAttachmentAndEmoji: () -> Unit,
    onShowNotice: (String) -> Unit,
    personalAutoReplyEnabled: Boolean = false,
    onOpenPersonalAutoReply: (() -> Unit)? = null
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

        val isDarkMenu = LocalIsDarkTheme.current
        val menuShape = RoundedCornerShape(22.dp)
        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { onShowMenuChange(false) },
            shape = menuShape,
            containerColor = if (isDarkMenu) Color(0xFA0E1626) else Color.White.copy(alpha = 0.94f),
            tonalElevation = 0.dp,
            shadowElevation = 14.dp,
            border = BorderStroke(
                width = 1.dp,
                brush = Brush.verticalGradient(
                    colors = if (isDarkMenu) {
                        listOf(Color(0xFF475A77), Color(0xFF334155), Color(0xFF818CF8).copy(alpha = 0.48f))
                    } else {
                        listOf(Color.White, PlaspamGlassTokens.CoolBorder, Color(0xFFC7D2FE).copy(alpha = 0.7f))
                    }
                )
            ),
            modifier = Modifier
                .widthIn(min = 240.dp, max = 280.dp)
                .background(
                    brush = Brush.verticalGradient(
                        colors = if (isDarkMenu) {
                            listOf(Color(0xFC142036), Color(0xFA0E1626), Color(0xFA0A111F))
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

            ChatOverflowGlassMenuItem(
                label = "Chanje background",
                icon = Icons.Default.Image,
                labelColor = PlaspamGlassTokens.PrimaryIndigo,
                iconTint = PlaspamGlassTokens.PrimaryIndigo,
                fontWeight = FontWeight.ExtraBold,
                testTag = "chat_menu_change_bg_item",
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    onShowChangeBgSheet()
                }
            )

            ChatOverflowGlassMenuItem(
                label = "Enfòmasyon kontak",
                icon = Icons.Default.Info,
                labelColor = PlaspamGlassTokens.TextPrimary,
                iconTint = PlaspamGlassTokens.SecondaryViolet,
                testTag = "chat_menu_contact_info",
                onClick = {
                    onShowMenuChange(false)
                    keyboardController?.hide()
                    onHideAttachmentAndEmoji()
                    val customInfo = ChatDraftLocalStore.getContactCustomInfo(
                        context = context,
                        conversationId = activeConvId
                    )
                    onOpenContactInfo(customInfo)
                }
            )

            ChatOverflowGlassMenuItem(
                label = "Chèche nan chat la",
                icon = Icons.Default.Search,
                labelColor = if (isChatSearchActive) PlaspamGlassTokens.PrimaryIndigo else PlaspamGlassTokens.TextPrimary,
                iconTint = PlaspamGlassTokens.PrimaryIndigo,
                isActiveOrb = isChatSearchActive,
                fontWeight = if (isChatSearchActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                testTag = "chat_menu_search_item",
                onClick = {
                    onShowMenuChange(false)
                    onHideAttachmentAndEmoji()
                    onOpenChatSearch()
                }
            )

            val isConvMutedActive = muteConfig.isCurrentlyActive()
            DropdownMenuItem(
                text = {
                    Column {
                        Text(
                            text = if (isConvMutedActive) "Retire silans notifikasyon" else "Silansye notifikasyon",
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = if (isConvMutedActive) FontWeight.ExtraBold else FontWeight.SemiBold,
                                fontSize = 13.5.sp
                            ),
                            color = if (isConvMutedActive) Color(0xFFD97706) else PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = phoneNotifSyncState.syncSummaryLabel,
                            style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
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
                            imageVector = if (isConvMutedActive) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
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

            ChatOverflowAutoReplyAndDestructiveItems(
                personalAutoReplyEnabled = personalAutoReplyEnabled,
                onOpenPersonalAutoReply = onOpenPersonalAutoReply,
                visibleMessages = visibleMessages,
                onShowMenuChange = onShowMenuChange,
                onHideAttachmentAndEmoji = onHideAttachmentAndEmoji,
                onShowNotice = onShowNotice,
                onShowClearAllMessagesDialog = onShowClearAllMessagesDialog,
                onShowDeleteConversationDialog = onShowDeleteConversationDialog,
                keyboardController = keyboardController
            )
        }
    }
}
