package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens

@Composable
internal fun ChatMutePhoneSyncBanner(
    phoneSyncState: PhoneNotificationSyncState,
    bgPreset: ChatBackgroundPreset,
    isDark: Boolean,
    onOpenPhoneNotificationSettings: () -> Unit
) {
    val syncCardShape = RoundedCornerShape(16.dp)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(syncCardShape)
            .background(
                brush = Brush.horizontalGradient(
                    colors = listOf(
                        bgPreset.accentColor.copy(alpha = 0.10f),
                        PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = bgPreset.accentColor.copy(alpha = 0.30f),
                shape = syncCardShape
            )
            .padding(horizontal = 12.dp, vertical = 10.dp)
            .testTag("chat_phone_sync_status_card"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.PhoneAndroid,
                    contentDescription = null,
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "Senkwo Paramèt Telefòn",
                    style = MaterialTheme.typography.labelMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary
                )
            }

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(
                        if (phoneSyncState.effectiveMuted) {
                            if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
                        } else {
                            if (isDark) Color(0xFF064E3B) else Color(0xFFD1FAE5)
                        }
                    )
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = if (phoneSyncState.effectiveMuted) "An Silans" else "Son Aktif",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.sp
                    ),
                    color = if (phoneSyncState.effectiveMuted) {
                        if (isDark) Color(0xFFFCD34D) else Color(0xFFB45309)
                    } else {
                        if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                    }
                )
            }
        }

        Text(
            text = phoneSyncState.syncSummaryLabel,
            style = MaterialTheme.typography.bodySmall.copy(
                fontWeight = FontWeight.SemiBold,
                fontSize = 11.5.sp
            ),
            color = PlaspamGlassTokens.TextSecondary
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mòd telefòn: ${phoneSyncState.phoneRingerLabel}" +
                    if (phoneSyncState.isDoNotDisturbActive) " • DND Aktif" else "",
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Medium,
                    fontSize = 11.sp
                ),
                color = PlaspamGlassTokens.TextSecondary
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(10.dp))
                    .background(if (isDark) Color(0xFF1E293B) else Color.White.copy(alpha = 0.85f))
                    .border(0.8.dp, bgPreset.accentColor.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
                    .clickable(onClick = onOpenPhoneNotificationSettings)
                    .padding(horizontal = 8.dp, vertical = 4.dp)
                    .testTag("chat_open_phone_notif_settings_btn"),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = null,
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(12.dp)
                )
                Text(
                    text = "Paramèt Android",
                    style = MaterialTheme.typography.labelSmall.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 10.5.sp
                    ),
                    color = bgPreset.accentColor
                )
            }
        }
    }
}

@Composable
internal fun ChatMuteChannelToggles(
    showSilentVisual: Boolean,
    onToggleSilentVisual: () -> Unit,
    vibrateEnabled: Boolean,
    onToggleVibrate: () -> Unit,
    bgPreset: ChatBackgroundPreset
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.65f))
                .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleSilentVisual)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("chat_mute_silent_visual_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.NotificationsOff,
                    contentDescription = null,
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = "Afiche notifikasyon san son",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = "Parèt nan ba telefòn nan san son ni pop-up",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (showSilentVisual) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                    .border(1.2.dp, bgPreset.accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (showSilentVisual) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.65f))
                .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                .clickable(onClick = onToggleVibrate)
                .padding(horizontal = 12.dp, vertical = 8.dp)
                .testTag("chat_mute_vibrate_toggle"),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Vibration,
                    contentDescription = null,
                    tint = bgPreset.accentColor,
                    modifier = Modifier.size(16.dp)
                )
                Column {
                    Text(
                        text = "Vibrasyon telefòn",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )
                    Text(
                        text = " Senkronize vibrasyon sou kanal Android la",
                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.5.sp),
                        color = PlaspamGlassTokens.TextSecondary
                    )
                }
            }

            Box(
                modifier = Modifier
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (vibrateEnabled) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                    .border(1.2.dp, bgPreset.accentColor, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                if (vibrateEnabled) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(12.dp)
                    )
                }
            }
        }
    }
}
