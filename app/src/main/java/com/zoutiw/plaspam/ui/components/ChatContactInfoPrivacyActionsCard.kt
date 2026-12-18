package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspamWhiteGlassCard

@Composable
internal fun ChatContactPrivacyActionsCard(
    effectiveName: String,
    contactPhone: String,
    avatarUrl: String,
    isBlocked: Boolean,
    visibleMessagesCount: Int,
    bgPreset: ChatBackgroundPreset,
    isDark: Boolean,
    onDismiss: () -> Unit,
    onOpenQrCodeScreen: () -> Unit,
    onOpenChangeBackground: () -> Unit,
    onShareContactToChatOrExternal: (name: String, phone: String, avatarUrl: String) -> Unit,
    onToggleBlockContact: () -> Unit,
    onRequestClearMessages: () -> Unit,
    onRequestDeleteConversation: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .plaspamWhiteGlassCard(cornerRadius = 20.dp, elevation = 4.dp)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Surface(
            onClick = {
                onDismiss()
                onOpenQrCodeScreen()
            },
            shape = RoundedCornerShape(14.dp),
            color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
            border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Shield,
                    contentDescription = null,
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chifreman bout-an-bout Plaspam",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.8.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Mesaj ak apèl yo chifre. Peze pou verifye Kòd QR sekirite a.",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }
        }

        Surface(
            onClick = {
                onDismiss()
                onOpenChangeBackground()
            },
            shape = RoundedCornerShape(14.dp),
            color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
            border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Image,
                    contentDescription = null,
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Chanje background chat la",
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.8.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Tèm aktif: ${bgPreset.label}",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                        color = bgPreset.accentColor
                    )
                }
            }
        }

        Surface(
            onClick = {
                onDismiss()
                onShareContactToChatOrExternal(effectiveName, contactPhone, avatarUrl)
            },
            shape = RoundedCornerShape(14.dp),
            color = PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f),
            border = BorderStroke(0.8.dp, PlaspamGlassTokens.CoolBorder),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_contact_info_share_contact_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Share,
                    contentDescription = null,
                    tint = PlaspamGlassTokens.PrimaryIndigo,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Pataje kontak $effectiveName",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.8.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
            }
        }

        HorizontalDivider(
            thickness = 0.6.dp,
            color = PlaspamGlassTokens.CoolBorder.copy(alpha = 0.7f),
            modifier = Modifier.padding(vertical = 2.dp)
        )

        Surface(
            onClick = onToggleBlockContact,
            shape = RoundedCornerShape(14.dp),
            color = if (isBlocked) {
                if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5)
            } else {
                if (isDark) Color(0xFF3F1219) else Color(0xFFFEF2F2)
            },
            border = BorderStroke(
                width = 0.9.dp,
                color = if (isBlocked) Color(0xFF10B981).copy(alpha = 0.5f)
                else Color(0xFFEF4444).copy(alpha = 0.45f)
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_contact_info_block_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = if (isBlocked) Icons.Default.LockOpen else Icons.Default.Block,
                    contentDescription = null,
                    tint = if (isBlocked) {
                        if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                    } else {
                        if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                    },
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = if (isBlocked) "Debloke $effectiveName" else "Bloke $effectiveName",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = if (isBlocked) {
                        if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                    } else {
                        if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                    }
                )
            }
        }

        Surface(
            onClick = {
                onDismiss()
                onRequestClearMessages()
            },
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color(0xFF2B1020) else Color(0xFFFFF1F2),
            border = BorderStroke(0.9.dp, PlaspamGlassTokens.HighlightPink.copy(alpha = 0.45f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.DeleteOutline,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFF472B6) else PlaspamGlassTokens.HighlightPink,
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Netwaye tout mesaj ($visibleMessagesCount)",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.8.sp
                    ),
                    color = if (isDark) Color(0xFFF472B6) else PlaspamGlassTokens.HighlightPink
                )
            }
        }

        Surface(
            onClick = {
                onDismiss()
                onRequestDeleteConversation()
            },
            shape = RoundedCornerShape(14.dp),
            color = if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2),
            border = BorderStroke(1.dp, Color(0xFFEF4444).copy(alpha = 0.55f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_contact_info_delete_conv_btn")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = null,
                    tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = "Efase konvèsasyon sa a",
                    style = MaterialTheme.typography.labelLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp
                    ),
                    color = if (isDark) Color(0xFFFCA5A5) else Color(0xFFB91C1C)
                )
            }
        }
    }
}
