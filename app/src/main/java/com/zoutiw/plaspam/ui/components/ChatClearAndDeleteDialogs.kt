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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.Icon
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.zoutiw.plaspam.ui.theme.LocalIsDarkTheme
import com.zoutiw.plaspam.ui.theme.PlaspamGlassTokens
import com.zoutiw.plaspam.ui.theme.PlaspamRose
import com.zoutiw.plaspam.ui.theme.plaspam3DGlassOrb
import com.zoutiw.plaspam.ui.theme.plaspam3DGlossyPill

@Composable
fun ChatClearAllMessagesConfirmDialog(
    partnerName: String,
    totalVisibleMessages: Int,
    lockedMessagesCount: Int,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onConfirmClearAll: (keepLockedMessages: Boolean) -> Unit
) {
    var keepLocked by remember { mutableStateOf(lockedMessagesCount > 0) }

    Dialog(onDismissRequest = onDismiss) {
        val isDark = LocalIsDarkTheme.current
        val cardShape = RoundedCornerShape(26.dp)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .shadow(
                    elevation = 16.dp,
                    shape = cardShape,
                    ambientColor = PlaspamGlassTokens.SoftIndigoShadow,
                    spotColor = PlaspamGlassTokens.SoftIndigoShadow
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
                            PlaspamRose.copy(alpha = 0.35f)
                        )
                    ),
                    shape = cardShape
                )
                .padding(20.dp)
                .testTag("chat_clear_all_messages_dialog")
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .plaspam3DGlassOrb(
                            elevation = 4.dp,
                            tint = if (isDark) Color(0xFF3F1219) else Color(0xFFFCE7F3)
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = null,
                        tint = PlaspamRose,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Text(
                    text = "Netwaye tout mesaj yo?",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 17.sp
                    ),
                    color = PlaspamGlassTokens.TextPrimary,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Èske ou sèten ou vle netwaye tout mesaj ($totalVisibleMessages) nan konvèsasyon prive ou avèk $partnerName?",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontWeight = FontWeight.Medium,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary,
                    textAlign = TextAlign.Center
                )

                if (lockedMessagesCount > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(if (isDark) Color(0xFF3A2506) else Color(0xFFFEF3C7).copy(alpha = 0.65f))
                            .border(
                                width = 1.dp,
                                color = Color(0xFFF59E0B).copy(alpha = 0.45f),
                                shape = RoundedCornerShape(14.dp)
                            )
                            .clickable { keepLocked = !keepLocked }
                            .padding(horizontal = 12.dp, vertical = 9.dp)
                            .testTag("chat_clear_all_keep_locked_toggle"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFFCD34D) else Color(0xFFD97706),
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Konsève mesaj ki kadnase yo ($lockedMessagesCount)",
                                style = MaterialTheme.typography.labelMedium.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.sp
                                ),
                                color = if (isDark) Color(0xFFFDE68A) else Color(0xFF92400E)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(
                                    if (keepLocked) Color(0xFFD97706) else PlaspamGlassTokens.SubtleIceSurface
                                )
                                .border(1.dp, Color(0xFFD97706), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            if (keepLocked) {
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

                Spacer(modifier = Modifier.height(4.dp))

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
                            .testTag("chat_cancel_clear_all_btn"),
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
                                    colors = listOf(PlaspamRose, Color(0xFFEC4899))
                                )
                            )
                            .clickable {
                                onConfirmClearAll(keepLocked && lockedMessagesCount > 0)
                            }
                            .testTag("chat_confirm_clear_all_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Netwaye tout",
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

@Composable
fun ChatDeleteConversationConfirmDialog(
    partnerName: String,
    totalVisibleMessages: Int,
    bgPreset: ChatBackgroundPreset,
    onDismiss: () -> Unit,
    onConfirmDeleteConversation: (resetCustomBackground: Boolean) -> Unit
) {
    var resetBackgroundToo by remember { mutableStateOf(false) }

    val isDark = LocalIsDarkTheme.current
    Dialog(onDismissRequest = onDismiss) {
        val cardShape = RoundedCornerShape(26.dp)
        Surface(
            shape = cardShape,
            color = if (isDark) Color(0xFF0B1120) else Color.White,
            shadowElevation = 18.dp,
            border = BorderStroke(
                width = 1.2.dp,
                brush = Brush.verticalGradient(
                    colors = listOf(
                        if (isDark) Color(0xFF1E293B) else Color.White,
                        PlaspamGlassTokens.HighlightPink.copy(alpha = 0.55f),
                        PlaspamGlassTokens.CoolBorder
                    )
                )
            ),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("chat_delete_conversation_dialog")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        brush = Brush.verticalGradient(
                            colors = if (isDark) {
                                listOf(
                                    Color(0xFF0B1120),
                                    Color(0xFF1A0D16),
                                    Color(0xFF0F172A)
                                )
                            } else {
                                listOf(
                                    Color.White,
                                    Color(0xFFFFF1F2).copy(alpha = 0.85f),
                                    PlaspamGlassTokens.SubtleIceSurface.copy(alpha = 0.90f)
                                )
                            }
                        )
                    )
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .plaspam3DGlassOrb(
                                elevation = 4.dp,
                                isActive = true,
                                tint = if (isDark) Color(0xFF3F1219) else Color(0xFFFEE2E2)
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFFCA5A5) else Color(0xFFDC2626),
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Efase konvèsasyon sa a?",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 16.5.sp
                            ),
                            color = PlaspamGlassTokens.TextPrimary
                        )
                        Text(
                            text = "Diskisyon ak $partnerName ($totalVisibleMessages mesaj)",
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 12.sp
                            ),
                            color = PlaspamGlassTokens.TextSecondary
                        )
                    }
                }

                Text(
                    text = "Èske ou sèten ou vle efase tout konvèsasyon sa a ak $partnerName? Konvèsasyon an ak tout mesaj li yo ap retire nan lis chat ou.",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = 13.sp,
                        lineHeight = 18.5.sp
                    ),
                    color = PlaspamGlassTokens.TextSecondary
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(if (isDark) Color(0xFF0F172A) else Color.White.copy(alpha = 0.85f))
                        .border(0.8.dp, PlaspamGlassTokens.CoolBorder, RoundedCornerShape(14.dp))
                        .clickable { resetBackgroundToo = !resetBackgroundToo }
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                        .testTag("chat_delete_conv_reset_bg_toggle"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Reyinisyalize background pèsonalize chat la tou",
                        style = MaterialTheme.typography.labelMedium.copy(
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        ),
                        color = PlaspamGlassTokens.TextPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(if (resetBackgroundToo) bgPreset.accentColor else PlaspamGlassTokens.SubtleIceSurface)
                            .border(1.2.dp, bgPreset.accentColor, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        if (resetBackgroundToo) {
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
                            .testTag("chat_cancel_delete_conv_btn"),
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
                                        Color(0xFFEF4444),
                                        PlaspamGlassTokens.HighlightPink
                                    )
                                )
                            )
                            .clickable {
                                onConfirmDeleteConversation(resetBackgroundToo)
                            }
                            .testTag("chat_confirm_delete_conv_btn"),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Efase konvèsasyon",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            ),
                            color = Color.White
                        )
                    }
                }
            }
        }
    }
}
