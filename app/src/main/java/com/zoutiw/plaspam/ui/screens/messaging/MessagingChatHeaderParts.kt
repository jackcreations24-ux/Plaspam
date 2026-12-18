package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.SoftwareKeyboardController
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
import com.zoutiw.plaspam.ui.components.ChatWallpaperHarmonyPalette
import com.zoutiw.plaspam.ui.components.ChatLongPressContextualHeader
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun ChatDetailContextualHeaderHost(
    selectedMessages: List<Message>,
    primarySelectedMessage: Message,
    activeConvId: String,
    activeBgPreset: ChatBackgroundPreset,
    favoriteMessageIds: Set<String>,
    lockedMessageIds: Set<String>,
    keyboardController: SoftwareKeyboardController?,
    onClearSelection: () -> Unit,
    onHidePanels: () -> Unit,
    onReplyToSelected: (Message) -> Unit,
    onUpdateFavoriteIds: (Set<String>) -> Unit,
    onUpdateLockedIds: (Set<String>) -> Unit,
    onDeleteUnlockedMessages: (List<String>) -> Unit,
    onOpenForwardModal: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onShowNotice: (String) -> Unit
) {
    val context = LocalContext.current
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
                    if (nowLocked) "${selectedIdsList.size} mesaj kadnase 🔒 (pwoteje kont efasman)"
                    else "${selectedIdsList.size} mesaj debloke 🔓"
                } else {
                    if (nowLocked) "Mesaj la kadnase 🔒 (pwoteje kont efasman)"
                    else "Mesaj la debloke 🔓"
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
}

@Composable
internal fun RowScope.ChatDetailPartnerHeaderInfo(
    conversation: Conversation,
    activeConvId: String,
    partnerDisplayName: String,
    isPartnerOnline: Boolean,
    isPartnerTyping: Boolean,
    isDark: Boolean,
    harmony: ChatWallpaperHarmonyPalette,
    muteConfig: ConversationMuteConfig,
    phoneNotifSyncState: PhoneNotificationSyncState,
    keyboardController: SoftwareKeyboardController?,
    onHidePanels: () -> Unit,
    onOpenContactInfo: (ContactCustomInfo) -> Unit,
    onOpenMuteModal: (ConversationMuteConfig, PhoneNotificationSyncState) -> Unit
) {
    val context = LocalContext.current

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
                onOpenContactInfo(ChatDraftLocalStore.getContactCustomInfo(context, activeConvId))
            }
            .testTag("chat_header_avatar"),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(PlaspamGlassTokens.BrandVioletGradient)
                .border(width = 2.dp, brush = PlaspamGlassTokens.GlossyVioletPinkGradient, shape = CircleShape),
            contentAlignment = Alignment.Center
        ) {
            val headerInitials = partnerDisplayName
                .trim()
                .split(" ")
                .filter { it.isNotBlank() }
                .take(2)
                .joinToString("") { it.first().uppercase() }
                .ifBlank { "?" }
            Text(text = headerInitials, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            if (conversation.participant.avatarUrl.isNotBlank()) {
                AsyncImage(
                    model = conversation.participant.avatarUrl,
                    contentDescription = conversation.participant.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(42.dp).clip(CircleShape)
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
                onOpenContactInfo(ChatDraftLocalStore.getContactCustomInfo(context, activeConvId))
            }
            .padding(vertical = 2.dp)
            .testTag("chat_header_contact_info_trigger")
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = partnerDisplayName,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold, fontSize = 15.sp),
                color = harmony.headerTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f, fill = false)
            )
            if (conversation.isVerified) {
                Spacer(modifier = Modifier.width(4.dp))
                Icon(
                    imageVector = Icons.Default.Verified,
                    contentDescription = "Verifye",
                    tint = harmony.accentColor,
                    modifier = Modifier.size(15.dp)
                )
            }
            if (muteConfig.isCurrentlyActive() || phoneNotifSyncState.effectiveMuted) {
                Spacer(modifier = Modifier.width(5.dp))
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(if (harmony.isDarkChrome) Color(0xFF3A2506) else Color(0xFFFEF3C7))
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
                        tint = if (harmony.isDarkChrome) Color(0xFFFCD34D) else Color(0xFFD97706),
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
        if (isPartnerTyping) {
            Text(
                text = "ap ekri...",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 11.5.sp),
                color = harmony.accentColor,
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
                        .background(if (isPartnerOnline) PlaspamEmerald else harmony.headerTextSecondary.copy(alpha = 0.7f), CircleShape)
                )
                Spacer(modifier = Modifier.width(4.dp))
                val lastSeenLabel = remember(isPartnerOnline, conversation.lastActiveAtMs) {
                    if (isPartnerOnline) {
                        "Sou entènèt kounye a"
                    } else if (conversation.lastActiveAtMs > 0L) {
                        val diff = (System.currentTimeMillis() - conversation.lastActiveAtMs).coerceAtLeast(0L)
                        when {
                            diff < 60_000L -> "Aktif kounye a"
                            diff < 3_600_000L -> "Aktif sa fè ${diff / 60_000L} min"
                            diff < 86_400_000L -> "Aktif sa fè ${diff / 3_600_000L} èdtan"
                            else -> "Aktif sa fè ${diff / 86_400_000L} jou"
                        }
                    } else {
                        "Dekonekte (pa anliy)"
                    }
                }
                Text(
                    text = if (muteConfig.isCurrentlyActive()) {
                        if (isPartnerOnline) "Sou entènèt • ${muteConfig.formattedStatusLabel()}" else "$lastSeenLabel • ${muteConfig.formattedStatusLabel()}"
                    } else {
                        lastSeenLabel
                    },
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium, fontSize = 11.5.sp),
                    color = harmony.headerTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
