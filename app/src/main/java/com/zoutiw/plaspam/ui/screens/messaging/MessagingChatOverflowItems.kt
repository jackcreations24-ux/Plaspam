package com.zoutiw.plaspam.ui.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.SoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.model.Message
import com.zoutiw.plaspam.ui.theme.PlaspamEmerald
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb

@Composable
internal fun ChatOverflowGlassMenuItem(
    label: String,
    icon: ImageVector,
    labelColor: Color,
    iconTint: Color,
    testTag: String,
    onClick: () -> Unit,
    isActiveOrb: Boolean = false,
    fontWeight: FontWeight = FontWeight.SemiBold,
    orbTint: Color? = null
) {
    DropdownMenuItem(
        text = {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontWeight = fontWeight,
                    fontSize = 13.5.sp
                ),
                color = labelColor
            )
        },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .plaspam3DGlassOrb(elevation = 2.dp, isActive = isActiveOrb, tint = orbTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(15.dp)
                )
            }
        },
        onClick = onClick,
        colors = MenuDefaults.itemColors(textColor = labelColor),
        modifier = Modifier
            .padding(horizontal = 6.dp, vertical = 2.dp)
            .clip(RoundedCornerShape(14.dp))
            .testTag(testTag)
    )
}

@Composable
internal fun ChatOverflowAutoReplyAndDestructiveItems(
    personalAutoReplyEnabled: Boolean,
    onOpenPersonalAutoReply: (() -> Unit)?,
    visibleMessages: List<Message>,
    onShowMenuChange: (Boolean) -> Unit,
    onHideAttachmentAndEmoji: () -> Unit,
    onShowNotice: (String) -> Unit,
    onShowClearAllMessagesDialog: () -> Unit,
    onShowDeleteConversationDialog: () -> Unit,
    keyboardController: SoftwareKeyboardController?
) {
    if (onOpenPersonalAutoReply != null) {
        DropdownMenuItem(
            text = {
                Column {
                    Text(
                        text = "Repons otomatik pèsonèl",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 13.5.sp
                        ),
                        color = if (personalAutoReplyEnabled) PlaspamEmerald else PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = if (personalAutoReplyEnabled) {
                            "Aktif — Tape pou pèsonalize oswa dezaktive"
                        } else {
                            "Dezaktive — Aktive si w vle repons otomatik"
                        },
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            },
            leadingIcon = {
                Box(
                    modifier = Modifier
                        .size(30.dp)
                        .plaspam3DGlassOrb(
                            elevation = 2.dp,
                            tint = if (personalAutoReplyEnabled) Color(0xFFDCFCE7) else Color(0xFFEEF2FF)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DoneAll,
                        contentDescription = null,
                        tint = if (personalAutoReplyEnabled) PlaspamEmerald else PlaspamGlassTokens.PrimaryIndigo,
                        modifier = Modifier.size(15.dp)
                    )
                }
            },
            onClick = {
                onShowMenuChange(false)
                onHideAttachmentAndEmoji()
                onOpenPersonalAutoReply()
            },
            colors = MenuDefaults.itemColors(
                textColor = if (personalAutoReplyEnabled) PlaspamEmerald else PlaspamGlassTokens.TextPrimary
            ),
            modifier = Modifier
                .padding(horizontal = 6.dp, vertical = 2.dp)
                .clip(RoundedCornerShape(14.dp))
                .testTag("chat_menu_personal_auto_reply")
        )
    }

    HorizontalDivider(
        modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp),
        thickness = 0.6.dp,
        color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f)
    )

    ChatOverflowGlassMenuItem(
        label = "Netwaye tout mesaj",
        icon = Icons.Default.DeleteOutline,
        labelColor = PlaspamGlassTokens.HighlightPink,
        iconTint = PlaspamGlassTokens.HighlightPink,
        fontWeight = FontWeight.Bold,
        orbTint = Color(0xFFFCE7F3),
        testTag = "chat_menu_clear_all_messages",
        onClick = {
            onShowMenuChange(false)
            keyboardController?.hide()
            onHideAttachmentAndEmoji()
            if (visibleMessages.isEmpty()) {
                onShowNotice("Konvèsasyon sa a deja vid.")
            } else {
                onShowClearAllMessagesDialog()
            }
        }
    )

    ChatOverflowGlassMenuItem(
        label = "Efase konvèsasyon",
        icon = Icons.Default.Delete,
        labelColor = PlaspamGlassTokens.HighlightPink,
        iconTint = PlaspamGlassTokens.HighlightPink,
        fontWeight = FontWeight.Bold,
        orbTint = Color(0xFFFCE7F3),
        testTag = "chat_menu_delete_conversation",
        onClick = {
            onShowMenuChange(false)
            keyboardController?.hide()
            onHideAttachmentAndEmoji()
            onShowDeleteConversationDialog()
        }
    )
}
