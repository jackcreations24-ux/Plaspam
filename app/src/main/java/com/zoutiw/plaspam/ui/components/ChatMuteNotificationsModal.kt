package com.zoutiw.plaspam.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zoutiw.plaspam.data.local.ConversationMuteConfig
import com.zoutiw.plaspam.data.local.PhoneNotificationSyncState
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
fun ChatMuteNotificationsModal(
    partnerName: String,
    currentConfig: ConversationMuteConfig,
    phoneSyncState: PhoneNotificationSyncState,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onApplyMute: (durationCode: String, showSilentVisual: Boolean, vibrate: Boolean) -> Unit,
    onUnmute: () -> Unit,
    onOpenPhoneNotificationSettings: () -> Unit
) {
    val isCurrentlyMuted = currentConfig.isCurrentlyActive()
    var selectedDuration by remember(currentConfig) {
        mutableStateOf(
            if (isCurrentlyMuted && currentConfig.durationCode in listOf("8H", "1W", "ALWAYS")) {
                currentConfig.durationCode
            } else {
                "8H"
            }
        )
    }
    var showSilentVisual by remember(currentConfig) {
        mutableStateOf(currentConfig.showSilentVisualNotification)
    }
    var vibrateEnabled by remember(currentConfig) {
        mutableStateOf(currentConfig.vibrateEnabled)
    }

    val durationOptions = remember {
        listOf(
            Triple("8H", "8 èdtan", "Silans pandan 8 èdtan epi re-aktive otomatikman"),
            Triple("1W", "1 semèn", "Silans pandan 7 jou konplè"),
            Triple("ALWAYS", "Toujou", "Silans jiskaske ou re-aktive l manyèlman")
        )
    }

    val isDark = LocalIsDarkTheme.current
    Dialog(onDismissRequest = onDismiss) {
        val cardShape = RoundedCornerShape(28.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 18.dp,
                    shape = cardShape,
                    ambientColor = bgPreset.accentColor.copy(alpha = 0.25f),
                    spotColor = bgPreset.accentColor.copy(alpha = 0.30f)
                )
                .clip(cardShape)
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF0B1120).copy(alpha = 0.99f) else Color.White.copy(alpha = 0.98f),
                            if (isDark) Color(0xFF111827).copy(alpha = 0.97f) else PlaspamGlassTokens.SecondaryPearl.copy(alpha = 0.95f)
                        )
                    ),
                    shape = cardShape
                )
                .border(
                    width = 1.2.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            if (isDark) Color(0xFF1E293B) else Color.White,
                            bgPreset.accentColor.copy(alpha = 0.45f),
                            PlaspamGlassTokens.CoolBorder
                        )
                    ),
                    shape = cardShape
                )
                .padding(18.dp)
                .testTag("chat_mute_notifications_modal")
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .plaspam3DGlassOrb(
                                    elevation = 4.dp,
                                    isActive = true,
                                    tint = if (phoneSyncState.effectiveMuted) {
                                        if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7)
                                    } else {
                                        bgPreset.accentColor.copy(alpha = 0.14f)
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (phoneSyncState.effectiveMuted) {
                                    Icons.AutoMirrored.Filled.VolumeOff
                                } else {
                                    Icons.Default.NotificationsActive
                                },
                                contentDescription = null,
                                tint = if (phoneSyncState.effectiveMuted) {
                                    if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706)
                                } else {
                                    bgPreset.accentColor
                                },
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        Column {
                            Text(
                                text = "Silansye notifikasyon",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 16.5.sp
                                ),
                                color = PlaspamGlassTokens.TextPrimary
                            )
                            Text(
                                text = "Konvèsasyon ak $partnerName",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Medium,
                                    fontSize = 11.5.sp
                                ),
                                color = PlaspamGlassTokens.TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(32.dp)
                            .plaspam3DGlassOrb(elevation = 2.dp)
                            .testTag("chat_mute_modal_close_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Fèmen",
                            tint = PlaspamGlassTokens.TextPrimary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                ChatMutePhoneSyncBanner(
                    phoneSyncState = phoneSyncState,
                    bgPreset = bgPreset,
                    isDark = isDark,
                    onOpenPhoneNotificationSettings = onOpenPhoneNotificationSettings
                )

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Chwazi dire silans la",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary
                    )

                    durationOptions.forEach { (code, title, subtitle) ->
                        val isSelected = selectedDuration == code
                        Surface(
                            onClick = { selectedDuration = code },
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) {
                                bgPreset.accentColor.copy(alpha = 0.12f)
                            } else {
                                PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.7f)
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.4.dp else 0.8.dp,
                                color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.CoolBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("chat_mute_duration_$code")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = title,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontWeight = FontWeight.ExtraBold,
                                            fontSize = 13.5.sp
                                        ),
                                        color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.TextPrimary
                                    )
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = PlaspamGlassTokens.TextSecondary
                                    )
                                }

                                Box(
                                    modifier = Modifier
                                        .size(22.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                                        .border(
                                            width = 1.5.dp,
                                            color = if (isSelected) bgPreset.accentColor else PlaspamGlassTokens.CoolBorder,
                                            shape = CircleShape
                                        ),
                                    contentAlignment = Alignment.Center
                                ) {
                                    if (isSelected) {
                                        Icon(
                                            imageVector = Icons.Default.Check,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(13.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                ChatMuteChannelToggles(
                    showSilentVisual = showSilentVisual,
                    onToggleSilentVisual = { showSilentVisual = !showSilentVisual },
                    vibrateEnabled = vibrateEnabled,
                    onToggleVibrate = { vibrateEnabled = !vibrateEnabled },
                    bgPreset = bgPreset
                )

                if (isCurrentlyMuted) {
                    Surface(
                        onClick = onUnmute,
                        shape = RoundedCornerShape(14.dp),
                        color = if (isDark) Color(0xFF064E3B) else Color(0xFFECFDF5),
                        border = BorderStroke(1.dp, Color(0xFF10B981).copy(alpha = 0.55f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("chat_unmute_now_btn")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.VolumeUp,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857),
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Retire silans kounye a (Re-aktive son)",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    fontWeight = FontWeight.ExtraBold,
                                    fontSize = 12.5.sp
                                ),
                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF047857)
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                            .clickable { onDismiss() }
                            .testTag("chat_cancel_mute_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Anile",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .plaspam3DGlossyPill(
                                cornerRadius = 14.dp,
                                elevation = 4.dp,
                                gradient = Brush.linearGradient(
                                    colors = listOf(
                                        bgPreset.accentColor,
                                        PlaspamGlassTokens.PrimaryIndigo
                                    )
                                )
                            )
                            .clickable {
                                onApplyMute(selectedDuration, showSilentVisual, vibrateEnabled)
                            }
                            .testTag("chat_confirm_mute_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Silansye",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
